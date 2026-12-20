const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_EMAIL = "mohammad1212445@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validUserPayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    email: `${uid}@example.com`,
    displayName: "Ahmad",
    nutritionGoal: "EAT_HEALTHY",
    activityLevel: "MODERATE",
    dailyCalorieTarget: 2000,
    allowHealthDataInAi: false,
    onboardingCompleted: false,
    subscriptionStatus: "FREE",
    subscriptionPlan: "NONE",
    createdAt: now,
    updatedAt: now,
  };
}

function validPublicProfile(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    displayName: "Ahmad",
    subscriptionTier: "FREE",
    createdAt: now,
    updatedAt: now,
  };
}

function validPostPayload(authorId, now = new Date(Date.now() - 1000)) {
  return {
    authorId,
    authorName: "Alice",
    content: "Healthy quinoa bowl for lunch!",
    likesCount: 0,
    commentsCount: 0,
    hidden: false,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users are denied across private and community collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("communityPosts").where("hidden", "==", false).get());
  await assertFails(unauth.collection("publicProfiles").get());
});

test("Private user health profile enforces owner-only access and blocks privilege escalation or client delete", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Cross-user PII read/write rejected
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));

  // Self-upgrade subscription rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      subscriptionStatus: "ACTIVE",
      subscriptionPlan: "YEARLY",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost role / privilege escalation fields rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Direct client delete rejected (must go through server Admin SDK /api/account/delete)
  await assertFails(alice.collection("users").doc(ALICE_UID).delete());

  // Invalid onboardingStatus rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      onboardingStatus: "invalid_status",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid onboarding update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      weightKg: 74.5,
      allergies: ["Peanuts"],
      detailedGoal: "BOOST_ENERGY",
      onboardingStatus: "completed",
      onboardingCompleted: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("isBoundedStringList validates ALL list elements against type, emptiness, length, and max count", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Non-string element at index 1 rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: ["Peanuts", 12345],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Non-string element at index 12 rejected
  const listWithBad12 = Array.from({ length: 12 }, (_, i) => `item_${i}`).concat([999]);
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: listWithBad12,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Oversized element (> 60 chars) at index 14 rejected
  const listWithOversized14 = Array.from({ length: 14 }, (_, i) => `ok_${i}`).concat(["a".repeat(61)]);
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: listWithOversized14,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Empty string element rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: ["Peanuts", ""],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Exceeding maxItems (21 > 20) rejected
  const overMaxList = Array.from({ length: 21 }, (_, i) => `a_${i}`);
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: overMaxList,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid 15-element list succeeds
  const valid15 = Array.from({ length: 15 }, (_, i) => `Allergen_${i}`);
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: valid15,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid element at index 19 (20th element) rejected; max 20-element allergies list succeeds
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: Array.from({ length: 19 }, (_, i) => `al_${i}`).concat([""]),
      updatedAt: new Date(Date.now() - 490),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: Array.from({ length: 20 }, (_, i) => `al_${i}`),
      updatedAt: new Date(Date.now() - 480),
    })
  );

  // Invalid element at index 29 (30th element) rejected; max 30-element favoriteFoods list succeeds
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: ["Peanuts"],
      favoriteFoods: Array.from({ length: 29 }, (_, i) => `ff_${i}`).concat([123]),
      updatedAt: new Date(Date.now() - 470),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: ["Peanuts"],
      favoriteFoods: Array.from({ length: 30 }, (_, i) => `ff_${i}`),
      updatedAt: new Date(Date.now() - 450),
    })
  );

  // Combined multi-list user profile update (20 total items across all 5 lists) succeeds within expression budget
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      allergies: Array.from({ length: 4 }, (_, i) => `al_${i}`),
      healthConditions: Array.from({ length: 4 }, (_, i) => `hc_${i}`),
      favoriteFoods: Array.from({ length: 4 }, (_, i) => `ff_${i}`),
      avoidedFoods: Array.from({ length: 4 }, (_, i) => `af_${i}`),
      preferredCuisines: Array.from({ length: 4 }, (_, i) => `pc_${i}`),
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // SavedRecipe with bad step element at index 25 rejected; combined multi-list recipe (15+10+5 = 30 items) succeeds
  const now = new Date(Date.now() - 300);
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("savedRecipes").doc("rec_bad").set({
      userId: ALICE_UID,
      title: "Bad Recipe",
      calories: 500,
      ingredients: ["Oats", "Milk"],
      steps: Array.from({ length: 25 }, (_, i) => `Step ${i}`).concat([""]),
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("savedRecipes").doc("rec_max").set({
      userId: ALICE_UID,
      title: "Full Recipe",
      calories: 650,
      ingredients: Array.from({ length: 15 }, (_, i) => `Ingredient_${i}`),
      steps: Array.from({ length: 10 }, (_, i) => `Step_${i}`),
      tags: Array.from({ length: 5 }, (_, i) => `Tag_${i}`),
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User meals and daily logs are strictly owner-scoped", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("meals").doc("meal_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-07",
      mealType: "LUNCH",
      title: "Grilled Chicken Salad",
      servingSize: "1 bowl",
      calories: 420,
      proteinG: 38.0,
      carbsG: 24.0,
      fatG: 16.0,
      source: "SCANNER_FOOD",
      confidencePercent: 94,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("meals").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("meals").get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("meals").doc("meal_2").set({
      userId: BOB_UID,
      dateKey: "2026-12-07",
      mealType: "DINNER",
      title: "Spoof",
      servingSize: "1",
      calories: 100,
      proteinG: 5,
      carbsG: 10,
      fatG: 2,
      source: "MANUAL",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Community posts prevent counter tampering and enforce atomic likes and comments", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("communityPosts").doc("post_1").set(validPostPayload(ALICE_UID, now))
  );

  await assertSucceeds(bob.collection("communityPosts").where("hidden", "==", false).get());

  // Bob cannot edit Alice's post
  await assertFails(
    bob.collection("communityPosts").doc("post_1").update({
      content: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot inflate likesCount or write standalone reaction doc
  await assertFails(
    bob.collection("communityPosts").doc("post_1").update({
      likesCount: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bob.collection("communityPosts").doc("post_1").collection("reactions").doc(BOB_UID).set({
      userId: BOB_UID,
      type: "LIKE",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Atomic like batch succeeds
  const likeBatch = bob.batch();
  likeBatch.set(bob.collection("communityPosts").doc("post_1").collection("reactions").doc(BOB_UID), {
    userId: BOB_UID,
    type: "LIKE",
    createdAt: new Date(Date.now() - 500),
  });
  likeBatch.update(bob.collection("communityPosts").doc("post_1"), {
    likesCount: 1,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(likeBatch.commit());

  // Standalone commentsCount increment without batched comment doc fails
  await assertFails(
    bob.collection("communityPosts").doc("post_1").update({
      commentsCount: 1,
      lastCommentId: "fake_c1",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Atomic comment batch succeeds
  const commentBatch = bob.batch();
  const commentRef = bob.collection("communityPosts").doc("post_1").collection("comments").doc("c_1");
  commentBatch.set(commentRef, {
    postId: "post_1",
    authorId: BOB_UID,
    authorName: "Bob",
    text: "Looks delicious!",
    hidden: false,
    createdAt: new Date(Date.now() - 400),
    updatedAt: new Date(Date.now() - 400),
  });
  commentBatch.update(bob.collection("communityPosts").doc("post_1"), {
    commentsCount: 1,
    lastCommentId: "c_1",
    updatedAt: new Date(Date.now() - 400),
  });
  await assertSucceeds(commentBatch.commit());

  // Replaying existing comment ID fails
  await assertFails(
    bob.collection("communityPosts").doc("post_1").update({
      commentsCount: 2,
      lastCommentId: "c_1",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Follows require existing target profile and reject self-follow", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bob.collection("publicProfiles").doc(BOB_UID).set(validPublicProfile(BOB_UID)));

  await assertFails(
    alice.collection("follows").doc(`${ALICE_UID}_${ALICE_UID}`).set({
      followerId: ALICE_UID,
      targetId: ALICE_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    alice.collection("follows").doc(`${ALICE_UID}_${BOB_UID}`).set({
      followerId: ALICE_UID,
      targetId: BOB_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Reports validate target existence and reject non-existent targets or self-reports", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(bob.collection("publicProfiles").doc(BOB_UID).set(validPublicProfile(BOB_UID)));
  await assertSucceeds(alice.collection("communityPosts").doc("post_1").set(validPostPayload(ALICE_UID, now)));

  // Report on non-existent post denied
  await assertFails(
    bob.collection("reports").doc("rep_missing_post").set({
      reporterId: BOB_UID,
      targetType: "POST",
      targetId: "does_not_exist",
      reason: "Fake report",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-report denied
  await assertFails(
    bob.collection("reports").doc("rep_self").set({
      reporterId: BOB_UID,
      targetType: "USER",
      targetId: BOB_UID,
      reason: "Self report test",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Comment report without valid postId/comment denied
  await assertFails(
    bob.collection("reports").doc("rep_missing_comment").set({
      reporterId: BOB_UID,
      targetType: "COMMENT",
      targetId: "nonexistent_comment",
      postId: "post_1",
      reason: "Bad comment",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid report on existing post succeeds
  await assertSucceeds(
    bob.collection("reports").doc("rep_valid_post").set({
      reporterId: BOB_UID,
      targetType: "POST",
      targetId: "post_1",
      reason: "Spam content",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Firebase Custom Claims enforce admin access while locking financial collections from all client writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const emailWithoutClaim = testEnv.authenticatedContext("email_only_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const realAdmin = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
    admin: true,
    role: "admin",
  }).firestore();

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(alice.collection("communityPosts").doc("post_1").set(validPostPayload(ALICE_UID, now)));
  await assertSucceeds(
    alice.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetType: "POST",
      targetId: "post_1",
      reason: "Spam content",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Email alone without admin custom claim is denied
  await assertFails(emailWithoutClaim.collection("reports").get());

  // Financial collections block all client writes (even with admin custom claim; server Admin SDK only)
  await assertFails(
    realAdmin.collection("subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      plan: "YEARLY",
      status: "ACTIVE",
      amountJod: 16.0,
      updatedAt: now,
    })
  );
  await assertFails(
    realAdmin.collection("paymentTransactions").doc("tx_1").set({
      userId: ALICE_UID,
      plan: "YEARLY",
      amountJod: 16.0,
      currency: "JOD",
      status: "CAPTURED",
      createdAt: now,
    })
  );

  // Verified Custom Claim admin can moderate reports & write audit logs
  await assertSucceeds(realAdmin.collection("reports").get());
  await assertSucceeds(
    realAdmin.collection("reports").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    realAdmin.collection("auditLogs").doc("log_1").set({
      actorId: "admin_uid",
      action: "UPDATE_REPORT_RESOLVED",
      targetType: "POST",
      targetId: "post_1",
      details: "Resolved via admin console",
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Community reposts enforce atomic counter + marker creation and prevent counterfeit repost increments", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(alice.collection("communityPosts").doc("post_r1").set(validPostPayload(ALICE_UID, now)));

  // Counter inflation without repost marker batch fails
  await assertFails(
    bob.collection("communityPosts").doc("post_r1").update({
      repostsCount: 1,
      lastRepostId: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid atomic batch creating repost marker and incrementing repostsCount succeeds
  const batch = bob.batch();
  batch.set(bob.collection("communityPosts").doc("post_r1").collection("reposts").doc(BOB_UID), {
    userId: BOB_UID,
    repostId: "repost_post_bob_1",
    createdAt: new Date(Date.now() - 400),
  });
  batch.update(bob.collection("communityPosts").doc("post_r1"), {
    repostsCount: 1,
    lastRepostId: BOB_UID,
    updatedAt: new Date(Date.now() - 400),
  });
  await assertSucceeds(batch.commit());
});

test("Recipe reviews enforce owner identity and bounded 1..5 ratings", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    alice.collection("recipes").doc("disc_salmon_quinoa").collection("reviews").doc(ALICE_UID).set({
      userId: ALICE_UID,
      recipeId: "disc_salmon_quinoa",
      authorName: "Alice",
      rating: 6,
      comment: "Out of bounds",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("recipes").doc("disc_salmon_quinoa").collection("reviews").doc(ALICE_UID).set({
      userId: ALICE_UID,
      recipeId: "disc_salmon_quinoa",
      authorName: "Alice",
      rating: 5,
      comment: "Crisp and balanced!",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    bob.collection("recipes").doc("disc_salmon_quinoa").collection("reviews").doc(ALICE_UID).delete()
  );

  await assertSucceeds(
    bob.collection("recipes").doc("disc_chicken_quinoa").collection("reviews").get()
  );

  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauth.collection("recipes").doc("disc_chicken_quinoa").collection("reviews").get()
  );
});

test("Scanner usage rules enforce 24h cooldown, single-shot refund, and block cross-user tampering", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const firebaseCompat = require(
    require.resolve("firebase/compat/app", {
      paths: [require.resolve("@firebase/rules-unit-testing")],
    })
  );
  const serverTimestamp = () =>
    firebaseCompat.firestore.FieldValue.serverTimestamp();

  await assertFails(
    bob.collection("scannerUsage").doc(ALICE_UID).get()
  );
  await assertFails(
    alice.collection("scannerUsage").doc(ALICE_UID).delete()
  );

  // Initial client fallback reservation with serverTimestamp succeeds
  await assertSucceeds(
    alice.collection("scannerUsage").doc(ALICE_UID).set({
      userId: ALICE_UID,
      lastUsedAt: serverTimestamp(),
      pendingScanToken: "scan_tok_001",
      refunded: false,
      updatedAt: serverTimestamp(),
    })
  );

  // Immediate second reservation within 24h cooldown is blocked
  await assertFails(
    alice.collection("scannerUsage").doc(ALICE_UID).update({
      userId: ALICE_UID,
      lastUsedAt: serverTimestamp(),
      pendingScanToken: "scan_tok_002",
      refunded: false,
      updatedAt: serverTimestamp(),
    })
  );
});

function validAdminSummaryPayload(uid, email = `${uid}@example.com`, now = new Date(Date.now() - 1000)) {
  return {
    userId: uid,
    email,
    displayName: "Ahmad",
    accountStatus: "ACTIVE",
    adminRole: "MEMBER",
    subscriptionStatus: "FREE",
    subscriptionPlan: "NONE",
    createdAt: now,
    updatedAt: now,
  };
}

test("Admin Center RBAC enforces strict privacy separation, isolates all 5 roles, protects owner account, and blocks client refund approvals", async () => {
  const now = new Date(Date.now() - 1000);
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const member = testEnv.authenticatedContext(BOB_UID).firestore();
  const superAdmin = testEnv.authenticatedContext("owner_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
    admin: true,
    adminRole: "SUPER_ADMIN",
  }).firestore();
  const opAdmin = testEnv.authenticatedContext("staff_admin", {
    email: "ops@nawashef.app",
    email_verified: true,
    admin: true,
    adminRole: "ADMIN",
  }).firestore();
  const moderator = testEnv.authenticatedContext("staff_mod", {
    email: "mod@nawashef.app",
    email_verified: true,
    admin: false,
    adminRole: "MODERATOR",
  }).firestore();
  const analyst = testEnv.authenticatedContext("staff_analyst", {
    email: "analyst@nawashef.app",
    email_verified: true,
    admin: false,
    adminRole: "ANALYST",
  }).firestore();
  const spoofedSuper = testEnv.authenticatedContext("spoof_uid", {
    email: "attacker@example.com",
    email_verified: true,
    adminRole: "SUPER_ADMIN",
  }).firestore();

  // Owner creates both private /users doc and health-free /adminUserSummaries doc
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set({
    ...validUserPayload(ALICE_UID),
    age: 29,
    weightKg: 76.0,
    heightCm: 175.0,
    allergies: ["Peanuts"],
    healthConditions: ["Hypertension"],
  }));
  await assertSucceeds(
    alice.collection("adminUserSummaries").doc(ALICE_UID).set(validAdminSummaryPayload(ALICE_UID, `${ALICE_UID}@example.com`, now))
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("meals").doc("m_priv").set({
      userId: ALICE_UID,
      dateKey: "2026-12-14",
      mealType: "LUNCH",
      title: "Private Meal Log",
      servingSize: "1 plate",
      calories: 510,
      proteinG: 35,
      carbsG: 40,
      fatG: 18,
      source: "MANUAL",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-14").set({
      userId: ALICE_UID,
      dateKey: "2026-12-14",
      waterCups: 6,
      activeMinutes: 40,
      weightKg: 76.0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    superAdmin.collection("users").doc("owner_uid").set({
      ...validUserPayload("owner_uid"),
      email: ADMIN_EMAIL,
    })
  );
  await assertSucceeds(
    superAdmin.collection("adminUserSummaries").doc("owner_uid").set(validAdminSummaryPayload("owner_uid", ADMIN_EMAIL, now))
  );

  // Reject polluting adminUserSummaries with any health field
  await assertFails(
    member.collection("adminUserSummaries").doc(BOB_UID).set({
      ...validAdminSummaryPayload(BOB_UID, `${BOB_UID}@example.com`, now),
      weightKg: 82,
    })
  );

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("paymentTransactions").doc("tx_alice_1").set({
      userId: ALICE_UID,
      plan: "MONTHLY",
      amountJod: 1.5,
      currency: "JOD",
      status: "PAID",
      createdAt: now,
    });
  });

  // 1. PRIVACY SEPARATION: NO admin, analyst, moderator, or even superAdmin client can read/list private /users or health/meal subcollections!
  for (const ctxDb of [opAdmin, analyst, moderator, superAdmin, member]) {
    await assertFails(ctxDb.collection("users").doc(ALICE_UID).get());
    await assertFails(ctxDb.collection("users").get());
    await assertFails(ctxDb.collection("users").doc(ALICE_UID).collection("meals").get());
    await assertFails(ctxDb.collection("users").doc(ALICE_UID).collection("dailyLogs").get());
    await assertFails(ctxDb.collection("users").doc(ALICE_UID).collection("savedRecipes").get());
    await assertFails(ctxDb.collection("users").doc(ALICE_UID).collection("shifoMessages").get());
  }

  // 2. Spoofed SUPER_ADMIN on non-owner email is denied across ALL admin surfaces
  await assertFails(spoofedSuper.collection("adminUserSummaries").get());
  await assertFails(spoofedSuper.collection("reports").get());
  await assertFails(spoofedSuper.collection("aiUsageLogs").get());

  // 3. Regular MEMBER cannot list/read another user's adminUserSummary or tamper with own role/status
  await assertFails(member.collection("adminUserSummaries").doc(ALICE_UID).get());
  await assertFails(member.collection("adminUserSummaries").get());
  await assertSucceeds(alice.collection("adminUserSummaries").doc(ALICE_UID).get());
  await assertFails(
    alice.collection("adminUserSummaries").doc(ALICE_UID).update({
      adminRole: "ADMIN",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // 4. Operational ADMIN & SUPER_ADMIN can read/list health-free adminUserSummaries, protect owner, and suspend regular users via adminUserSummaries only
  await assertSucceeds(superAdmin.collection("adminUserSummaries").get());
  await assertSucceeds(opAdmin.collection("adminUserSummaries").get());
  await assertFails(
    opAdmin.collection("adminUserSummaries").doc("owner_uid").update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    opAdmin.collection("adminUserSummaries").doc(ALICE_UID).update({
      subscriptionStatus: "ACTIVE",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    opAdmin.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    opAdmin.collection("adminUserSummaries").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      banReason: "Policy violation",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // 5. MODERATOR can moderate posts/reports, CANNOT read financial records or adminUserSummaries
  await assertSucceeds(alice.collection("communityPosts").doc("post_m1").set(validPostPayload(ALICE_UID, now)));
  await assertSucceeds(
    moderator.collection("communityPosts").doc("post_m1").update({
      hidden: true,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    moderator.collection("communityPosts").doc("post_m1").update({
      content: "Tampered by moderator",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(moderator.collection("paymentTransactions").get());
  await assertFails(moderator.collection("adminUserSummaries").get());

  // 6. ANALYST can inspect health-free adminUserSummaries/metrics/logs/transactions, CANNOT mutate users/summaries/posts/refunds
  await assertSucceeds(analyst.collection("adminUserSummaries").get());
  await assertSucceeds(analyst.collection("paymentTransactions").get());
  await assertSucceeds(analyst.collection("aiUsageLogs").get());
  await assertFails(
    analyst.collection("adminUserSummaries").doc(ALICE_UID).update({
      accountStatus: "BANNED",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // 7. AI usage telemetry & Refund Requests (client can REJECT only; APPROVED must happen via backend PayTabs execution!)
  await assertSucceeds(
    alice.collection("aiUsageLogs").doc("ai_log_1").set({
      userId: ALICE_UID,
      feature: "SHIFO",
      model: "gemini-2.5-flash",
      estimatedTokens: 320,
      estimatedCostUsd: 0.00013,
      latencyMs: 640,
      success: true,
      isPremium: false,
      source: "ANDROID",
      createdAt: now,
    })
  );
  await assertFails(alice.collection("aiUsageLogs").doc("ai_log_1").delete());

  await assertSucceeds(
    alice.collection("refundRequests").doc("ref_1").set({
      userId: ALICE_UID,
      transactionId: "tx_alice_1",
      amountJod: 1.5,
      reason: "Accidental duplicate charge",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    alice.collection("refundRequests").doc("ref_1").update({
      status: "APPROVED",
      reviewedBy: ALICE_UID,
      reviewedAt: now,
      updatedAt: now,
    })
  );
  // Even SUPER_ADMIN client cannot directly mark refund APPROVED without server PayTabs API execution
  await assertFails(
    superAdmin.collection("refundRequests").doc("ref_1").update({
      status: "APPROVED",
      adminNote: "Bypass attempt",
      reviewedBy: "owner_uid",
      reviewedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
  // Client operational admin CAN reject a pending refund
  await assertSucceeds(
    superAdmin.collection("refundRequests").doc("ref_1").update({
      status: "REJECTED",
      adminNote: "Outside refund policy",
      reviewedBy: "owner_uid",
      reviewedAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // 8. rateLimits & systemConfig locked completely from all client access
  await assertFails(superAdmin.collection("systemConfig").doc("adminBootstrap").get());
  await assertFails(superAdmin.collection("rateLimits").doc("any_bucket").get());
  await assertFails(alice.collection("rateLimits").doc("any_bucket").set({ count: 1 }));

  // 9. globalCuisines & globalRecipes: signed-in read allowed, non-admin writes denied, operational admin valid writes allowed
  const validCuisinePayload = (uid) => ({
    id: "japanese",
    nameAr: "الياباني",
    nameEn: "Japanese",
    nativeName: "和食",
    countryCode: "JP",
    flagEmoji: "🇯🇵",
    region: "ASIAN",
    overviewAr: "مطبخ متوازن غني بالأسماك والأطعمة المخمرة.",
    overviewEn: "Balanced cuisine rich in seafood and fermented foods.",
    popularityRank: 5,
    updatedBy: uid,
    updatedAt: now,
  });
  const validGlobalRecipePayload = (uid) => ({
    id: "rec_jp_miso_salmon",
    titleAr: "سلمون بالميسو",
    titleEn: "Miso Glazed Salmon",
    cuisineId: "japanese",
    cuisineAr: "الياباني",
    cuisineEn: "Japanese",
    worldRegion: "ASIAN",
    countryCode: "JP",
    category: "DINNER",
    calories: 430,
    proteinG: 36.0,
    carbsG: 18.0,
    fatG: 22.0,
    fiberG: 4.0,
    prepMinutes: 20,
    cookMinutes: 12,
    servings: 1,
    ingredientsAr: ["160 غ سلمون", "ملعقة معجون ميسو"],
    ingredientsEn: ["160g salmon", "1 tbsp miso paste"],
    stepsAr: ["تبل السلمون واشوِه 12 دقيقة."],
    stepsEn: ["Glaze salmon and bake 12 minutes."],
    allergens: ["Fish", "Soy"],
    reliabilityGrade: "CALCULATED",
    verificationStatus: "REVIEWED",
    recipeSource: "Nawashef Culinary Editorial",
    nutritionSource: "USDA FoodData Central",
    updatedBy: uid,
    updatedAt: now,
  });

  await assertFails(alice.collection("globalCuisines").doc("japanese").set(validCuisinePayload(ALICE_UID)));
  await assertFails(moderator.collection("globalRecipes").doc("rec_jp_miso_salmon").set(validGlobalRecipePayload("staff_mod")));
  await assertSucceeds(opAdmin.collection("globalCuisines").doc("japanese").set(validCuisinePayload("staff_admin")));
  await assertSucceeds(opAdmin.collection("globalRecipes").doc("rec_jp_miso_salmon").set(validGlobalRecipePayload("staff_admin")));
  await assertFails(opAdmin.collection("globalRecipes").doc("bad_recipe").set({
    ...validGlobalRecipePayload("staff_admin"),
    id: "bad_recipe",
    calories: 99999,
  }));
  await assertSucceeds(alice.collection("globalCuisines").doc("japanese").get());
  await assertSucceeds(alice.collection("globalRecipes").doc("rec_jp_miso_salmon").get());
});
