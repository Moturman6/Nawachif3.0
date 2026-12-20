import type { VercelRequest, VercelResponse } from '@vercel/node';
import type admin from 'firebase-admin';
import {
  applyApiSecurityHeaders,
  checkRateLimit,
  extractClientIp,
  getFirebaseAdmin,
  getFirestoreDb,
  verifyBearerUser,
} from '../_firebaseAdmin.js';

const REAUTH_MAX_AGE_SECONDS = 15 * 60;
const BATCH_CHUNK_SIZE = 400;

async function deleteQueryInBatches(
  db: admin.firestore.Firestore,
  query: admin.firestore.Query
): Promise<number> {
  let deleted = 0;
  while (true) {
    const snap = await query.limit(BATCH_CHUNK_SIZE).get();
    if (snap.empty) break;
    const batch = db.batch();
    for (const doc of snap.docs) {
      batch.delete(doc.ref);
    }
    await batch.commit();
    deleted += snap.size;
    if (snap.size < BATCH_CHUNK_SIZE) break;
  }
  return deleted;
}

export default async function handler(req: VercelRequest, res: VercelResponse) {
  applyApiSecurityHeaders(res);

  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'METHOD_NOT_ALLOWED' });
  }

  try {
    const ip = extractClientIp(req);
    const decoded = await verifyBearerUser(req);
    const uid = decoded.uid;

    if (!(await checkRateLimit(`account_delete:${uid}:${ip}`, 5, 60_000))) {
      return res.status(429).json({ error: 'RATE_LIMITED' });
    }

    const body = typeof req.body === 'object' && req.body !== null ? req.body : {};
    if (body.confirm !== 'DELETE_MY_ACCOUNT') {
      return res.status(400).json({ error: 'CONFIRMATION_REQUIRED' });
    }

    const nowSec = Math.floor(Date.now() / 1000);
    if (typeof decoded.auth_time === 'number' && nowSec - decoded.auth_time > REAUTH_MAX_AGE_SECONDS) {
      return res.status(401).json({ error: 'REAUTH_REQUIRED' });
    }

    const adm = getFirebaseAdmin();
    const db = getFirestoreDb();
    const userRef = db.collection('users').doc(uid);

    // 1. Delete user-owned private subcollections (paginated)
    const subcollections = [
      'meals',
      'dailyLogs',
      'savedRecipes',
      'shifoMessages',
      'notifications',
      'blockedUsers',
    ];
    for (const sub of subcollections) {
      await deleteQueryInBatches(db, userRef.collection(sub));
    }

    // 2. Delete follow edges in both directions
    await deleteQueryInBatches(db, db.collection('follows').where('followerId', '==', uid));
    await deleteQueryInBatches(db, db.collection('follows').where('targetId', '==', uid));

    // 3. Delete all posts authored by user along with nested comments and reactions
    while (true) {
      const postsSnap = await db
        .collection('communityPosts')
        .where('authorId', '==', uid)
        .limit(50)
        .get();
      if (postsSnap.empty) break;

      for (const postDoc of postsSnap.docs) {
        await deleteQueryInBatches(db, postDoc.ref.collection('comments'));
        await deleteQueryInBatches(db, postDoc.ref.collection('reactions'));
        await postDoc.ref.delete();
      }
      if (postsSnap.size < 50) break;
    }

    // 4. Delete user's comments on other posts and decrement parent commentsCount safely
    while (true) {
      const commentsSnap = await db
        .collectionGroup('comments')
        .where('authorId', '==', uid)
        .limit(100)
        .get();
      if (commentsSnap.empty) break;

      for (const commentDoc of commentsSnap.docs) {
        const postRef = commentDoc.ref.parent.parent;
        await db.runTransaction(async (tx) => {
          tx.delete(commentDoc.ref);
          if (postRef) {
            const postSnap = await tx.get(postRef);
            if (postSnap.exists) {
              const current = Number(postSnap.get('commentsCount') || 0);
              tx.update(postRef, {
                commentsCount: Math.max(0, current - 1),
                updatedAt: adm.firestore.FieldValue.serverTimestamp(),
              });
            }
          }
        });
      }
      if (commentsSnap.size < 100) break;
    }

    // 5. Delete user's reactions on other posts and decrement parent likesCount safely
    while (true) {
      const reactionsSnap = await db
        .collectionGroup('reactions')
        .where('userId', '==', uid)
        .limit(100)
        .get();
      if (reactionsSnap.empty) break;

      for (const reactionDoc of reactionsSnap.docs) {
        const postRef = reactionDoc.ref.parent.parent;
        await db.runTransaction(async (tx) => {
          tx.delete(reactionDoc.ref);
          if (postRef) {
            const postSnap = await tx.get(postRef);
            if (postSnap.exists) {
              const current = Number(postSnap.get('likesCount') || 0);
              tx.update(postRef, {
                likesCount: Math.max(0, current - 1),
                updatedAt: adm.firestore.FieldValue.serverTimestamp(),
              });
            }
          }
        });
      }
      if (reactionsSnap.size < 100) break;
    }

    // 6. De-identify reports filed by user while keeping moderation trail intact
    while (true) {
      const reportsSnap = await db
        .collection('reports')
        .where('reporterId', '==', uid)
        .limit(BATCH_CHUNK_SIZE)
        .get();
      if (reportsSnap.empty) break;
      const batch = db.batch();
      for (const reportDoc of reportsSnap.docs) {
        batch.update(reportDoc.ref, {
          reporterId: 'deleted_user',
          updatedAt: adm.firestore.FieldValue.serverTimestamp(),
        });
      }
      await batch.commit();
      if (reportsSnap.size < BATCH_CHUNK_SIZE) break;
    }

    // 7. Cancel active subscription record & legally retain financial transactions with PII stripped
    const subRef = db.collection('subscriptions').doc(uid);
    const subSnap = await subRef.get();
    if (subSnap.exists) {
      await subRef.update({
        status: 'CANCELLED',
        accountDeleted: true,
        updatedAt: adm.firestore.FieldValue.serverTimestamp(),
      });
    }

    const txSnap = await db.collection('paymentTransactions').where('userId', '==', uid).get();
    if (!txSnap.empty) {
      for (let i = 0; i < txSnap.docs.length; i += BATCH_CHUNK_SIZE) {
        const slice = txSnap.docs.slice(i, i + BATCH_CHUNK_SIZE);
        const batch = db.batch();
        for (const txDoc of slice) {
          batch.update(txDoc.ref, {
            accountDeleted: true,
            retainedForLegalCompliance: true,
            buyerEmail: adm.firestore.FieldValue.delete(),
            buyerName: adm.firestore.FieldValue.delete(),
            anonymizedAt: adm.firestore.FieldValue.serverTimestamp(),
          });
        }
        await batch.commit();
      }
    }

    // 8. Delete user files from Firebase Storage if configured
    try {
      const bucket = adm.storage().bucket();
      if (bucket?.name) {
        await Promise.all([
          bucket.deleteFiles({ prefix: `uploads/${uid}/` }),
          bucket.deleteFiles({ prefix: `users/${uid}/` }),
        ]);
      }
    } catch {
      // Storage bucket may be unprovisioned in non-media setups; Firestore & Auth deletion proceeds
    }

    // 9. Delete profile & admin summary documents + legacy admin doc
    await Promise.all([
      db.collection('publicProfiles').doc(uid).delete(),
      db.collection('adminUserSummaries').doc(uid).delete(),
      userRef.delete(),
      db.collection('admins').doc(uid).delete(),
    ]);

    // 10. Record immutable deletion audit log (zero PII) & revoke/delete Firebase Auth account
    await db.collection('auditLogs').add({
      actorId: 'system_account_deletion',
      action: 'ACCOUNT_DELETED_SERVER',
      targetType: 'USER',
      targetId: uid,
      details: `Account deleted; ${txSnap.size} payment ledger record(s) legally retained`,
      createdAt: adm.firestore.FieldValue.serverTimestamp(),
    });

    try {
      await adm.auth().revokeRefreshTokens(uid);
      await adm.auth().deleteUser(uid);
    } catch (authErr: any) {
      if (authErr?.code !== 'auth/user-not-found') {
        throw authErr;
      }
    }

    return res.status(200).json({
      ok: true,
      retainedFinancialTransactions: txSnap.size,
    });
  } catch (err: any) {
    const msg = err?.message || 'INTERNAL_ERROR';
    if (msg.startsWith('UNAUTHORIZED')) {
      return res.status(401).json({ error: msg });
    }
    return res.status(500).json({ error: 'ACCOUNT_DELETION_FAILED' });
  }
}
