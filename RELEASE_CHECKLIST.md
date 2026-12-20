# Nawashef 3.0 — Production Release Checklist

## Completed in Codebase
- [x] **Unique `applicationId`**: `com.aistudio.nawashef.krmxvp` preserved; `namespace` remains `com.example`.
- [x] **Custom Adaptive Launcher Icon & Editorial Drawables**: Configured custom adaptive icon (`mipmap-*`) alongside transparent mascot `img_shifo_mascot.png` and 7 bundled showcase/recipe drawables.
- [x] **Privacy-First Defaults**: Body metrics default to `null`; `allowHealthDataInAi` defaults to `false`; authentication uses Jetpack `CredentialManager` Google Sign-In (`signInAnonymously()` absent).
- [x] **Navigation & Core Experience**: Preserved 4-tab floating bottom bar (`ملفي`, `المجتمع`, `الماسح`, `أدائي`), 3-button floating top bar (AR/EN, Light/Dark, Notifications bell) with Nawashef Home logo returning to `ROUTE_HOME`, 6-slide Welcome pager with prominent top Guest mode, 8-step visual Onboarding with Review & Jump-to-Edit confirmation, rebuilt Home Discovery dashboard (nutrition overview, today's meals, hydration, discovery & search), full data-driven `PerformanceScreen` (`أدائي`) with 7D/30D analytics, weight & activity logging, streak & searchable history, and dedicated `FavoritesAnalysisScreen` & `SubscriptionScreen`.
- [x] **Least-Privilege Android Permissions**: Only `INTERNET`, `CAMERA`, `POST_NOTIFICATIONS`, `RECORD_AUDIO`, and `RECEIVE_BOOT_COMPLETED` declared; Photo Picker (`PickVisualMedia`) used for gallery images.
- [x] **Zero-Trust Security Rules**: `firestore.rules` (updated for `detailedGoal` & `onboardingStatus`, deployed via `deploy_firebase`, & emulator-tested 8/8) and `storage.rules` (`allow read, write: if false`).
- [x] **No Embedded Secrets**: Zero hardcoded API keys or admin credentials in Android source or Git; `.env.example` / `BuildConfig.BACKEND_BASE_URL` used cleanly.
- [x] **ProGuard / R8 Rules**: `app/proguard-rules.pro` populated for Firestore models, `@Keep` / `@IgnoreExtraProperties`, `NawashefReminderJobService`, `VoiceConversationManager`, Credential Manager, and OkHttp.
- [x] **Automated Test Suites Green**: `35/35` Android unit + Robolectric UI tests, `7/7` backend Node tests, prior `8/8` Firestore Emulator tests, and `.build-outputs/app-debug.apk` (`35 MB`).

## Required Operator Actions Prior to Play Store Upload (`BLOCKED` Externally)
- [ ] **Deploy `/backend` to Vercel**: Set environment variables (`FIREBASE_SERVICE_ACCOUNT_JSON`, `FIRESTORE_DATABASE_ID`, `PAYTABS_PROFILE_ID`, `PAYTABS_SERVER_KEY`, `PAYTABS_CLIENT_KEY`, `OPENAI_API_KEY`, `ADMIN_BOOTSTRAP_SECRET`).
- [ ] **Set `BACKEND_BASE_URL`**: Configure deployed HTTPS Vercel base URL in AI Studio Secrets / `.env` before generating production artifacts.
- [ ] **Bootstrap Admin Claim**: Call `/api/admin/set-claim` using `ADMIN_BOOTSTRAP_SECRET` for moderator accounts rather than any hardcoded email.
- [ ] **Configure Release Keystore & Build Signed AAB/APK**: Provide `KEYSTORE_PATH` (or `my-upload-key.jks`), `STORE_PASSWORD`, and `KEY_PASSWORD`, then run `./gradlew bundleRelease` / `./gradlew assembleRelease`.
- [ ] **Physical Device Final QA**: Verify camera scan, voice mic + female TTS playback, persisted reminder notifications after reboot, visual polish, and live PayTabs `1.5 JOD` / `16 JOD` checkout round-trip on physical Android hardware.
