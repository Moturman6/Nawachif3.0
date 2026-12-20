# Nawashef 3.0 — Code Audit & Production Readiness Log

## 0. Project Architecture Audit (Baseline)
- **Framework**: Kotlin + Jetpack Compose + Material 3 + Navigation Compose (`com.aistudio.nawashef.krmxvp`).
- **Firebase**: Auth (Google Sign-In via Credential Manager), Cloud Firestore (`ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`), AI Logic (`gemini-4-hydrogen` / `gemini-3.5-flash-lite`), App Check (`DebugAppCheckProviderFactory` / `RecaptchaAppCheckProviderFactory`).
- **Backend (`/backend`)**: Vercel TypeScript endpoints authored (`paytabs/create.ts`, `paytabs/callback.ts`, `paytabs/verify.ts`, `upload.ts`, `shifo.ts`) — **BLOCKED** externally until deployed to Vercel with live secrets.

### Issues Identified During Code Audit
#### Phase 1 Targets
1. **Default/Fabricated Registration Data**:
   - *Cause*: `NawashefRepository.ensureUserBootstrapped` populated `age = 26`, `heightCm = 172.0`, `weightKg = 72.0`, `dailyCalorieTarget = 2100`, and `allowHealthDataInAi = true`. `UserAccount` defaulted `allowHealthDataInAi = true` and lacked `onboardingCompleted`.
   - *Fix*: Made `age`, `heightCm`, `weightKg` nullable (`null` until explicitly entered), defaulted `allowHealthDataInAi = false` & `onboardingCompleted = false`, gated `NawashefAiService` (`streamShifoReply`, `analyzeFoodImage`, `analyzeFavorites`) so `allergies` and `healthConditions` are omitted unless `allowHealthDataInAi == true` (while preserving local privacy-safe allergy string match in scanner), and implemented multi-step validated `OnboardingScreen` + `NutritionCalculator.calculateTargetsOptional(...)` returning non-personalized baseline when body metrics are omitted. Updated `firestore.rules` & `firestore.test.js` for `onboardingCompleted`.
2. **Top Navbar Redesign & Scroll Behavior**:
   - *Cause*: Previous `NawashefTopBar` was non-floating, included `Shifo AI` among top-right buttons, lacked AR/EN sliding capsule toggle, lacked 360°-rotating Sun/Moon toggle, lacked pulsing red unread dot + bell haptic/shake, and lacked nested-scroll shrink behavior.
   - *Fix*: Implemented `NawashefFloatingTopBar` + `rememberNawashefTopBarScrollBehavior()` (`NestedScrollConnection` shrinking smoothly on scroll down, expanding on scroll up & on route changes without stealing scroll or causing content jumps). Start shows clickable Nawashef logo (`ROUTE_HOME`) or Back + title on overlay routes; End strictly contains **3 buttons**:
     1. `LanguagePillToggle` (`AR` / `EN` smooth sliding indicator, RTL/LTR safe, persists via `DataStore`, 48dp touch target)
     2. `ThemeCircleToggle` (Sun/Moon circular toggle with 360° rotation + smooth color transition; switches to the opposite of effective theme when `ThemeMode.SYSTEM`, keeping `System` setting intact in Profile)
     3. `NotificationsBellButton` (small pulsing red dot ONLY when `unreadCount > 0` and `!reducedMotion`, shake animation + haptic feedback on tap, clears red dot when read).
   - Shifo remains accessible via Home card (`home_quick_shifo`). Floating bottom bar remains strictly **4 tabs** (`ملفي`, `المجتمع`, `الماسح`, `أدائي`).
3. **Glassmorphism & Platform Blur**:
   - *Cause*: `GlassCard` lacked specular inner top highlight and isolated background frost layer.
   - *Fix*: Added `GlassBackdropLayer` inside `GlassCard`, `NawashefFloatingTopBar`, and `FloatingGlassBottomBar` with top hairline specular highlight (`1.dp`) and `Modifier.blur(12.dp)` on **Android 12+ (`API 31+`)** applied **only** to the isolated backdrop layer (never to foreground text or icons).
   - **Android < 12 Fallback Note**: On API levels below `Build.VERSION_CODES.S` (API < 31), `GlassBackdropLayer` skips `RenderEffect` blur cleanly and uses a 3-stop translucent gradient frost surface (`glassSurface` / `navBarBackground`) paired with top-to-bottom border gradients (`glassBorderTop` -> `glassBorderBottom`) and elevation shadows so text readability stays crisp across API 24–30 without runtime overhead.

#### Queued for Later Phases (Not Executed in Phase 1)
- **Phase 2**: Firestore rules `isBoundedStringList` full-element validation + Firebase Custom Claims admin migration, resumable server-side account deletion, Storage security rules + EXIF stripping/dimension verification in `upload.ts`.
- **Phase 3**: PayTabs raw-body HMAC verification + idempotency + rate limits/timeouts on Vercel backend, FCM background/foreground service + WorkManager water/meal reminders + notification deep-linking, offline/on-device ML Kit OCR parity check.
- **Phase 4**: Community moderation hardening, Compose UI & responsive width tests (`360dp`, `393dp`, `430dp`, Tablet), `gradlew` Unix permission check, Release build verification.

---

## 1. Phase 1 Progress Log (Completed & Verified)
- [x] Project structure & Phase 1 root causes audited.
- [x] Fixed registration defaults, privacy opt-in (`allowHealthDataInAi = false` by default), `OnboardingScreen`, `ProfileScreen`, `NawashefAiService`, and `firestore.rules` + `firestore.test.js` parity.
- [x] Redesigned `NawashefFloatingTopBar` (strictly 3 utility buttons, shrink-on-scroll, haptics, bell shake, pulsing unread dot, sliding AR/EN pill, 360° Sun/Moon toggle, `AuthScreen` header toggle parity).
- [x] Polished `GlassCard` / `GlassBackdropLayer` (specular top highlight, API 31+ backdrop-only blur + API < 12 layered frost fallback), RTL/LTR parity, and `NawashefApp` onboarding & loading/error gating.
- [x] **Verification Results (Observed)**:
  - `./gradlew :app:testDebugUnitTest --tests "com.example.NutritionCalculatorTest" --tests "com.example.ExampleUnitTest"`: **BUILD SUCCESSFUL** — `NutritionCalculatorTest`: **5 passed / 0 failed**, `ExampleUnitTest`: **1 passed / 0 failed**.
  - `FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js`: **6 passed / 0 failed** (including unauthenticated denial, owner-scoped private profile + `onboardingCompleted` update, subscription tamper block, meal/log scoping, community counter protection, self-follow block, admin spoofing block).
  - `compile_applet`: **Build succeeded - the applet is compiled**.
  - `DeployRules` (`fax` RPC): Deployed updated `firestore.rules` to Firebase project.

### Files Modified in Phase 1
- `/docs/PROGRESS.md`
- `/firestore.rules`
- `/firestore.test.js`
- `/app/src/main/java/com/example/data/model/NawashefModels.kt`
- `/app/src/main/java/com/example/data/firebase/NawashefRepository.kt`
- `/app/src/main/java/com/example/data/ai/NawashefAiService.kt`
- `/app/src/main/java/com/example/ui/screens/OnboardingScreen.kt`
- `/app/src/main/java/com/example/ui/screens/ProfileScreen.kt`
- `/app/src/main/java/com/example/ui/screens/AuthScreen.kt`
- `/app/src/main/java/com/example/ui/components/GlassComponents.kt`
- `/app/src/main/java/com/example/ui/NawashefApp.kt`
- `/app/src/test/java/com/example/NutritionCalculatorTest.kt`

---

## 2. Phase 2 Progress Log (Completed & Verified — Firestore Security, Custom Claims, Account Deletion)

### Issues Identified & Fixed in Phase 2
1. **`isBoundedStringList` Partial Validation**:
   - *Cause*: Prior list validation only sampled initial indices rather than verifying every element up to the collection cap, and naive unrolled validation exceeded Firestore CEL's 1000-expression runtime limit on multi-list updates (`users` 20/30 items, `savedRecipes` 40/30/15 items).
   - *Fix*: Replaced partial list checks in `/firestore.rules` with full-element validators `isBoundedList10`, `isBoundedList15`, `isBoundedList20`, `isBoundedList30`, and `isBoundedList40` using binary-split size checks, `let`-cached list/diff bindings, literal index slices (`f5`, `t4`), and RE2 length/non-empty pattern validation, paired with `affectedKeys()` diff filtering in `isValidUpdatedUserCore` and `isValidUpdatedUserLists`. Added client-side list truncation/sanitization (`sanitizeBoundedStrings`) in `NawashefRepository`.
2. **Reports Target Existence, Self-Reporting, & Counter Tampering**:
   - *Cause*: `reports` needed strict existence checks against target documents (`communityPosts`, `publicProfiles`, `communityPosts/.../comments`) and prevention of self-reports; community post/comment updates needed strict `likesCount` (+1/-1 delta via `likes/{uid}` existence flip) and `commentsCount` (+1/-1 delta coupled with `lastCommentId` / existing comment proof) rules.
   - *Fix*: Enforced `reportTargetExists` and self-report denial (`targetId != request.auth.uid`), added atomic comment counter + `lastCommentId` synchronization (`NawashefRepository.addComment`), and added `adminResolveReport` with server-enforced status transitions (`RESOLVED` / `DISMISSED`).
3. **Hardcoded Client Admin Email & Client-Side Deletion**:
   - *Cause*: Admin checks previously relied on a hardcoded `ADMIN_EMAIL` / writable client marker, and account deletion was incomplete on the client (unable to delete auth accounts, subcollections, or legally retained financial logs safely).
   - *Fix*:
     - Locked `/admins/{userId}` (`allow read, write: if false`) and enforced server-signed Firebase Custom Claims (`request.auth.token.admin == true` / `role == 'admin'`) in `firestore.rules` and `NawashefRepository.hasAdminCustomClaim()`.
     - Added `/backend/api/_firebaseAdmin.ts` and `/backend/api/admin/set-claim.ts` to grant/revoke Custom Claims server-side via Firebase Admin SDK.
     - Locked client `users/{userId}` `allow delete: if false`, locked financial collections (`subscriptions`, `paymentTransactions`) from all client writes, and implemented full cascading server deletion in `/backend/api/account/delete.ts` (deleting subcollections, posts, comments, likes, follows, storage assets, profile docs, and Auth user while scrubbing PII and retaining anonymized `paymentTransactions` for legal compliance). Wired `NawashefRepository.deleteAccountData()` to `$BACKEND_BASE_URL/api/account/delete`.

### Verification Results (Observed)
- `firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"`: **8 passed / 0 failed** (including unauthenticated denial, owner-only profile + privilege escalation block, full-element `isBoundedStringList` negative/boundary tests at indices 1, 12, 14, 19, 25, 29 and max-cap updates, owner-scoped meals/logs, community counter/atomic like/comment rules, follow target existence + self-follow block, report target existence + self-report block, and Custom Claims admin enforcement + financial collection write-lock).
- `compile_applet`: **Build succeeded - the applet is compiled**.
- `./gradlew :app:testDebugUnitTest --tests "com.example.NutritionCalculatorTest" --tests "com.example.ExampleUnitTest"`: **BUILD SUCCESSFUL**.
- `DeployRules` (`fax` RPC): Deployed hardened `firestore.rules` to Firebase project (`{}`).

### External Dependencies (`BLOCKED` Outside Android/Firestore)
- Vercel endpoints (`/backend/api/admin/set-claim.ts`, `/backend/api/account/delete.ts`) are authored and wired from the Android client, but live execution against production Firebase requires deploying `/backend` to Vercel with `FIREBASE_SERVICE_ACCOUNT_JSON`, `ADMIN_BOOTSTRAP_SECRET`, and `FIRESTORE_DATABASE_ID` set, and configuring `BACKEND_BASE_URL` in AI Studio Secrets.

### Files Modified in Phase 2
- `/firestore.rules`
- `/firestore.test.js`
- `/backend/api/_firebaseAdmin.ts`
- `/backend/api/admin/set-claim.ts`
- `/backend/api/account/delete.ts`
- `/backend/vercel.json`
- `/backend/.env.example`
- `/app/src/main/java/com/example/data/firebase/NawashefRepository.kt`
- `/app/src/main/java/com/example/ui/NawashefViewModel.kt`
- `/app/src/main/java/com/example/ui/NawashefApp.kt`
- `/docs/PROGRESS.md`

---

## 3. Phase 3–4 & Final Master Redesign Log (Completed & Verified)

### Key Improvements Completed
1. **Backend Security, Image Sanitization, & PayTabs Hardening**:
   - Locked Firebase Storage (`storage.rules`: `allow read, write: if false;`) so all image uploads flow strictly through authenticated backend sanitization.
   - Implemented pure-Node image validator & EXIF/metadata stripper (`/backend/api/_imageSanitizer.ts`, wired into `/backend/api/upload.ts`) enforcing auth, size cap, magic bytes, JPEG/PNG/WebP header decoding, dimension bounds (`16..4096`), pixel caps, and zlib PNG re-encoding / JPEG segment stripping.
   - Hardened PayTabs server flows (`/backend/api/_paytabs.ts`, `/backend/api/paytabs/{create,callback,verify}.ts`, `/backend/api/paytabs/cancel.ts`) with raw-body HMAC-SHA256 signature verification, PayTabs query reconciliation (`1.5 JOD` / `16 JOD`), renewal expiry extension, and server-verified cancellation (`syncSubscriptionStatus`, `cancelSubscriptionServer`).
   - Hardened `/backend/api/shifo.ts` and `/backend/api/account/delete.ts` (cleans both `uploads/${uid}/` and `users/${uid}/`).
2. **Official Shifo Mascot, Splash/Auth, Guest Preview, & Home Redesign**:
   - Replaced mascot drawable with official transparent asset `/app/src/main/res/drawable/img_shifo_mascot.png` and created `SplashArtwork.kt` (`ShifoMascotOrb`, `FloatingShifoQuickButton`, `SplashFloatingAccents`).
   - Redesigned `AuthScreen.kt` with bilingual feature showcase, Google Sign-In, safe uninitialized `FirebaseApp` guard in `AuthHelper.kt`, and `"Browse as Guest"` flow routed to local read-only `GuestPreviewShell.kt` (4-tab bottom bar + top navbar + offline goal preview calculator + starter recipes, strictly zero Firebase/anonymous calls).
   - Redesigned `HomeScreen.kt` with circular profile avatar & monogram fallback, animated calorie ring + macro bars, Shifo voice banner, scanner/log shortcuts, water tracker + persisted `JobScheduler` reminders + deep-link navigation (`NotificationHelper.kt` & `MainActivity.kt`), weekly adherence summary via `NawashefHelpers.calculateWeeklyPerformance`, today's meals, goal-aligned recipe suggestions carousel, and favorites analysis card.
3. **Profile, Shifo Female Voice AI, & Secondary Screen Audits**:
   - Updated `ProfileScreen.kt` & `ProfileSubSheets.kt` with `@handle`, `Verified` badge strictly gated by `ACTIVE` subscription, 4-stat bar, image upload preview confirmation, `EditProfileDialog` unsaved-changes confirmation + body metrics validation, Saved Recipes / Meal History / Subscription & PayTabs billing history + expiry + Cancel Subscription dialog.
   - Added `VoiceConversationManager.kt` (`SpeechRecognizer` STT, female voice matching preference in `TextToSpeech`, RMS waveform, 6 voice states, interrupt/mute/replay, honest capability status) and integrated into `ShifoScreen.kt` with `RECORD_AUDIO` runtime permission flow and `NawashefHelpers.parseShifoRecipe`.
   - Audited `ScannerScreen.kt` (added low-confidence `< 60%` warning banner + retake/clear action), `CommunityScreen.kt` (gated `Verified` badge by `publicProfiles` active paid tier + empty-following filter reset), `PerformanceScreen.kt` (unified weekly stats with `NawashefHelpers.calculateWeeklyPerformance`), `NotificationsScreen.kt` (category-specific icons), and `app/proguard-rules.pro` (comprehensive R8 keep rules).

### Verification Results (Observed)
- `node --experimental-strip-types --test backend/backend.test.mjs`: **7 passed / 0 failed**.
- `firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"`: **8 passed / 0 failed**.
- `./gradlew :app:testDebugUnitTest --rerun-tasks`: **23 passed / 0 failed** (`ExampleUnitTest`, `NutritionCalculatorTest`, `NawashefHelpersTest`, `ExampleRobolectricTest`, `NawashefUiRobolectricTest` across `360dp`, `393dp`, `840dp` tablet, Light/Dark, AR/EN).
- `./gradlew assembleDebug`: **BUILD SUCCESSFUL** (`app/build/outputs/apk/debug/app-debug.apk`, `31M`).
- `compile_applet`: **Build succeeded - the applet is compiled**.
- **Release Signing Status (`BLOCKED`)**: `KEYSTORE_PATH` / `my-upload-key.jks`, `STORE_PASSWORD`, and `KEY_PASSWORD` are not present in this environment; `assembleRelease` cannot produce a signed Play release APK without maintainer keystore secrets.

---

## 4. UX Redesign, Onboarding Experience, Home Discovery & Subscription Log (Completed & Verified)

### Key Improvements Completed
1. **Welcome & Auth Screen Redesign (`AuthScreen.kt`, `SplashArtwork.kt`)**:
   - Generated bundled artwork in `app/src/main/res/drawable/` (`img_slide_welcome.jpg`, `img_slide_scanner.jpg`, `img_slide_dashboard.jpg`, `img_slide_recipes.jpg`, `img_slide_shifo.jpg`, `img_slide_community.jpg`, `img_recipe_salmon.jpg`).
   - Upgraded `ShifoMascotOrb` with `ContentScale.Fit` padding (no fox cropping/distortion), concentric glowing rings, `reactiveKey` slide-change bounce, breathing scale, and `SplashFloatingAccents`.
   - Rebuilt `AuthScreen.kt` with a prominent top **"Try as Guest" / "جرّب التطبيق كضيف"** button (`guest_browse_button`), compact AR/EN toggle & Sun/Moon toggle, 6-slide `HorizontalPager` (`4000ms` auto-advance, pauses on drag/tap, resumes after `5500ms`), dot indicators + Prev/Skip/Next controls, Google Sign-In (`google_sign_in_button`), `Nawashef Premium` preview trigger, and Legal & Privacy sheet.
2. **7-Step Interactive Preferences Onboarding (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `NawashefHelpers.kt`)**:
   - Implemented visual step-by-step flow: Personal Info & optional body metrics -> 4 Visual Goal Cards (`LOSE_WEIGHT`, `GAIN_MUSCLE`, `MAINTAIN`, `EAT_HEALTHY`) with live calorie/macro calculation -> Food Allergies multi-select + "No known allergies" + custom adder -> Favorite Foods multi-select -> Preferred Cuisines (Jordanian, Levantine, Mediterranean, etc.) -> `DietaryStyleOption` cards + `detectDietAllergyConflicts(...)` banner + optional health conditions + AI privacy switch (`allowHealthDataInAi = false` default) -> Review Summary with Jump-to-Edit steps and **"إنشاء خطتي الغذائية" / "Create My Nutrition Plan"**.
3. **Separated Home Discovery & Performance Analytics (`HomeScreen.kt`, `PerformanceScreen.kt`, `NawashefDiscoveryCatalog.kt`)**:
   - Dedicated `HomeDashboardScreen` (`home_discovery_list`) strictly to food/nutrition discovery: welcome header, `Nawashef Premium` pill, quick shortcuts, Discover by Goal filter chips, Food Category filter chips, sorted Latest Recipes carousel with Save toggle, Recipe of the Day hero card, allergy-safe Shifo Suggests card, Community preview, and interactive `RecipeDetailsBottomSheet` + `AddManualMealDialog`.
   - Dedicated `PerformanceScreen` (`أدائي`) to Daily Calories Ring & Macros, Water Tracker (`water_plus_btn`/`water_minus_btn`), Today's Meals, Weekly Adherence Analytics & 7-day bar chart, Cumulative Macros, Favorites Analysis link, and Saved Recipes.
4. **Dedicated Favorites Analysis & Nawashef Premium Screens (`FavoritesAnalysisScreen.kt`, `SubscriptionScreen.kt`, `ProfileScreen.kt`, `ProfileEditDialog.kt`, `GuestPreviewShell.kt`, `NawashefApp.kt`)**:
   - Created `FavoritesAnalysisScreen` (`ROUTE_FAVORITES_ANALYSIS`) with real empty state (`favorites_empty_state`), preference alignment metrics, ingredient breakdown bars, conflict warnings, AI analysis trigger (`favorites_reanalyze_button`), and Shifo ask shortcut.
   - Created `SubscriptionScreen` (`ROUTE_SUBSCRIPTION`) displaying active plan status, JOD pricing (`1.5 JOD/mo`, `16 JOD/yr`), pending PayTabs verification card, Restore/Sync & Cancel Subscription controls, Free vs Premium comparison, billing history, and Guest Sign-In prompt.
   - Refined `ProfileScreen` & `ProfileEditDialog` with compact cover (`96.dp`), cleanly overlapping `86.dp` avatar, explicit high-contrast text tokens across Light/Dark themes, verified badge strictly gated on `ACTIVE` subscription, and clean hub navigation to `FavoritesAnalysisScreen`, `PerformanceScreen`, and `SubscriptionScreen` while preserving the 4-tab bottom bar and 3-button floating top bar.

### Verification Results (Observed)
- `./gradlew :app:testDebugUnitTest assembleDebug --rerun-tasks`: **BUILD SUCCESSFUL — 30 tests executed, 30 passed, 0 failed** (`ExampleUnitTest`: 1, `NutritionCalculatorTest`: 5, `NawashefHelpersTest`: 9, `ExampleRobolectricTest`: 1, `NawashefUiRobolectricTest`: 14).
- **APK Output**: `.build-outputs/app-debug.apk` (**23 MB**).
- `node --experimental-strip-types --test backend/backend.test.mjs`: **7 passed / 0 failed**.
- `firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"`: **8 passed / 0 failed**.
- `compile_applet`: **Build succeeded - the applet is compiled**.
- **Device Screenshot QA Status**: Real-device/ADB UI screenshot capture is unavailable in this headless container (no Android Emulator/ADB attached); layout responsiveness verified via Compose Robolectric tests at `360dp`, `393dp`, and `840dp` tablet widths in Dark & Light modes and AR & EN locales.

---

## 5. Four Connected Screens Visual Redesign & Onboarding Completion Log (Completed & Verified)

### Key Improvements Completed
1. **Connected Screen 1 — Welcome / Landing (`AuthScreen.kt`)**:
   - Replicated Reference 1 visual composition preserving Nawashef's original Navy/PrimaryBlue/SkyBlue/IceBlue/SuccessGreen/GoldPremium palette, AR/EN language toggle, Dark/Light theme toggle, Nawashef brand mark, `"نواشف / Nawashef"`, tagline, glowing Shifo illustration with floating salad bowl, 4 frosted feature tiles (`ماسك غذائي ذكي`, `وصفات شهية ومغذية`, `تتبع التغذية والسعرات`, `مجتمع صحي ومفيد`), dot-indicated auto-advancing feature captions, `"ابدأ رحلتك الآن"` gradient CTA, Google Sign-In via Credential Manager, and top `"تصفح كضيف"` Guest entry routed to `GuestPreviewShell.kt`.
2. **Connected Screen 2 — Home Discovery (`HomeScreen.kt`, `GlassComponents.kt`, `NawashefDiscoveryCatalog.kt`)**:
   - Replicated Reference 2 Left layout preserving strictly 4 bottom tabs (`HOME`, `SCANNER` center glowing orb, `COMMUNITY`, `PROFILE`) and the 3-button floating top bar (`LanguagePillToggle`, `ThemeCircleToggle`, `NotificationsBellButton`).
   - Built welcome hero banner with Shifo mascot holding salad bowl, live `"ابحث عن وصفة أو مكون..."` search bar (`NawashefDiscoveryCatalog.searchRecipes`), 6 frosted shortcut grid tiles (Scanner, Recipes, Favorites Analysis, Community, Performance, Favorites), `"نصيحة اليوم"` Tip of the Day card (`NawashefHelpers.tipOfTheDay`), goal/category filters, Recipe of the Day, allergy-filtered Shifo Suggests carousel, and Community preview.
3. **Connected Screen 3 — Preference Questionnaire Q1–Q7 (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `UserPreferencesStore.kt`, `NawashefModels.kt`, `NawashefRepository.kt`)**:
   - Replicated Reference 2 Middle layout with Q1–Q7 step indicator (`X من 7`), animated Shifo speech bubble (`ShifoMascotOrb`), single/multi-select cards with glowing active selection, mandatory guards on Q1 (`detailedGoal`), Q2 (`dietaryStyle`), Q3 (`allergies`), and Q6 (`preferredCuisines`), skip option strictly on Q5 (`avoidedFoods`), optional body metrics (`age`, `heightCm`, `weightKg`) with transparent target-calculation explanation, `allowHealthDataInAi = false` privacy default, DataStore per-UID draft persistence (`OnboardingDraft`), and `BackHandler` exit when editing preferences.
   - Persists `detailedGoal` and `onboardingStatus` (`not_started` / `in_progress` / `completed`) to Firestore (`users/{uid}`) and `firebase-blueprint.json`.
4. **Connected Screen 4 — Personalized Analysis (`FavoritesAnalysisScreen.kt`, `NawashefHelpers.kt`, `NawashefApp.kt`)**:
   - Replicated Reference 2 Right layout featuring an animated profile completeness & compatibility ring (`NawashefHelpers.calculateProfileCompletenessPercent`), stacked personal summary cards with `"تعديل التفضيلات"` jump action, visual favorite-food circular thumbnails (`foodImageForId`) and excluded-food chips, clickable personalized recommendation photo cards, diet-allergy conflict notices, Gemini deep analysis, `"اسأل شيفو"` handoff (`pendingPostAnalysisRoute`), and `"عرض وصفاتي المخصصة"` CTA.
5. **Firestore Security Rules Update & Verification (`firestore.rules`)**:
   - Added `detailedGoal` and `onboardingStatus` to allowed `users/{uid}` schema keys and optimized `f5`/`t4`/list checks & `isValidUpdatedUserCore` short-circuiting so full 30-element `favoriteFoods` / 40-element `ingredients` rules evaluate comfortably under Firestore's 1000 CEL expression ceiling. Deployed via `deploy_firebase`.

### Verification Results (Observed)
- `./gradlew :app:testDebugUnitTest assembleDebug --rerun-tasks`: **BUILD SUCCESSFUL — 33 tests executed, 33 passed, 0 failed** (`ExampleUnitTest`: 1, `NutritionCalculatorTest`: 5, `NawashefHelpersTest`: 12, `ExampleRobolectricTest`: 1, `NawashefUiRobolectricTest`: 14).
- **APK Output**: `.build-outputs/app-debug.apk` (**35 MB**).
- `node --experimental-strip-types --test backend/backend.test.mjs`: **7 tests executed, 7 passed, 0 failed**.
- `firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"`: **8 tests executed, 8 passed, 0 failed**.
- `deploy_firebase`: **Firestore rules deploy completed**.
- **Release Signing & Physical Device QA Status (`BLOCKED` in Sandbox)**: `KEYSTORE_PATH` / `my-upload-key.jks`, `STORE_PASSWORD`, and `KEY_PASSWORD` are absent for `assembleRelease`, and real-device/ADB UI screenshot capture is unavailable in this headless container.

---

## 6. Complete UX/UI Overhaul, 8-Step Onboarding Review & Performance Analytics (Completed & Verified)

### Key Improvements Completed
1. **Design System & Typography (`Type.kt`, `Color.kt`, `Theme.kt`, `GlassComponents.kt`)**:
   - Replaced `cairo.ttf` with bundled local **IBM Plex Sans Arabic** (`res/font/ibm_plex_sans_arabic.ttf`) and **Plus Jakarta Sans** (`res/font/plus_jakarta_sans.ttf`).
   - Harmonized crisp Light/Dark surface contrast, hairline borders, and toned-down shadows/glows.
2. **Bottom Navigation & Top Bar Flow (`GlassComponents.kt`, `NawashefApp.kt`, `GuestPreviewShell.kt`)**:
   - Preserved strictly **4 bottom tabs** (`PROFILE`, `COMMUNITY`, `SCANNER`, `PERFORMANCE` -> `ملفي`, `المجتمع`, `الماسح`, `أدائي`). `ROUTE_HOME` remains `startDestination` via the clickable top-bar Nawashef logo (`nawashef_home_logo`), and `ROUTE_PERFORMANCE` retains the bottom bar & Shifo FAB.
3. **8-Step Dietary Onboarding + Final Review (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `UserPreferencesStore.kt`)**:
   - Added Step 8 (`OnboardingQ8ReviewStep`) displaying calculated nutrition targets, privacy setting, and direct `review_edit_step_0..6` Jump-to-Edit links with `DataStore` draft save/resume (`coerceIn(0, 7)`).
4. **Rebuilt Personalized Home Dashboard (`HomeScreen.kt`, `HomeDashboardSections.kt`)**:
   - Modularized into `HomeDashboardSections.kt` and wired live `mealsState`, `dailyLogsState`, `favoritesAnalysisState`, water quick-adjust, manual meal logging, and notification bell navigation into `HomeDashboardScreen`.
5. **Real Data-Driven "My Performance" Screen (`PerformanceScreen.kt`, `PerformanceAnalyticsComponents.kt`, `NawashefHelpers.kt`, `NawashefRepository.kt`, `NawashefViewModel.kt`)**:
   - Added Weekly (7D) / Monthly (30D) analytics toggle, Firestore-backed daily Weight logging (`logDailyWeight`) + Canvas curve (2+ logs), daily Activity Minutes tracking (`updateActiveMinutes`), streak & meal-type distribution, real `buildPerformanceInsights`, and searchable/filterable Nutrition History with zero synthetic/mock data.

### Verification Results (Observed)
- **`./gradlew :app:testDebugUnitTest assembleDebug --rerun-tasks`**: **BUILD SUCCESSFUL — 35 tests executed, 35 passed, 0 failed** (`ExampleUnitTest`: 1, `NutritionCalculatorTest`: 5, `NawashefHelpersTest`: 14, `ExampleRobolectricTest`: 1, `NawashefUiRobolectricTest`: 14).
- **APK Output**: `.build-outputs/app-debug.apk` (**35 MB**).
- **`node --experimental-strip-types --test backend/backend.test.mjs`**: **7 passed / 0 failed**.
- **`compile_applet`**: **Build succeeded - the applet is compiled**.


