# NAWASHEF 3.0 (`nawachif`) — Phase 1 Complete Project Audit

Generated strictly before modifying any application source file, based on direct inspection of the codebase, Firestore security rules, Vercel backend endpoints, Gradle build setup, and existing Robolectric/unit test suite.

---

## 1. Project Architecture & Structure

- **Platform & Toolchain**: Android Kotlin 2.4.21, Jetpack Compose BOM `2024.09.00`, AGP `9.1.1`, `compileSdk = 36` (minor 1), `minSdk = 24`, `targetSdk = 36`, `namespace = "com.example"`, `applicationId = "com.aistudio.nawashef.krmxvp"`.
- **Entry & State Layer**:
  - `app/src/main/java/com/example/MainActivity.kt` — edge-to-edge host & deep-link forwarding.
  - `app/src/main/java/com/example/ui/NawashefApp.kt` — auth state switching (`GuestPreviewShell` vs `AuthenticatedNawashefShell`), onboarding gate, `NavHost` + `HorizontalPager`, global search & drawers.
  - `app/src/main/java/com/example/ui/NawashefViewModel.kt` — MVVM state flows (`userState`, `mealsState`, `dailyLogsState`, `savedRecipesState`, `shifoMessagesState`, `notificationsState`, `communityPostsState`, `publicProfilesState`, `followsState`, `blockedUsersState`, `subscriptionState`, `paymentTransactionsState`, `scannerState`, `favoritesAnalysisState`).
- **Data & AI Layer**:
  - `app/src/main/java/com/example/data/model/NawashefModels.kt`, `NawashefHelpers.kt`, `DiscoveryCatalog.kt` — domain entities, BMR/TDEE calculator, allergen/diet conflict checks, food & recipe catalogs.
  - `app/src/main/java/com/example/data/firebase/NawashefRepository.kt` — Firestore CRUD, Google Sign-In via `CredentialManager`, PayTabs & Upload & Delete REST calls.
  - `app/src/main/java/com/example/data/ai/NawashefAiService.kt` — Firebase AI Logic (`Firebase.ai`) for Gemini food/label scanning, Shifo streaming assistant, and favorites analysis.
  - `app/src/main/java/com/example/data/local/UserPreferencesStore.kt` & `NotificationHelper.kt` — DataStore settings/drafts, `JobScheduler` reminders.
- **UI Screens & Shared Glass System**:
  - `ui/theme/` (`Color.kt`, `Theme.kt`, `Type.kt`) — Nawashef palette (`NavyBlue #103B5C`, `PrimaryBlue #1685AC`, `SkyBlue #70BCE0`, `IceBlue #EAF5FA`, `SuccessGreen #25865B`), RTL + Light/Dark glass tokens.
  - `ui/components/` (`GlassComponents.kt`, `NextGenNavigation.kt`, `MainTabsPagerHost.kt`, `ExpandableActionMenu.kt`, `GlobalSmartSearchSheet.kt`, `ProfilePushDrawer.kt`, `ShifoMascot.kt`, `NawashefMotion.kt`).
  - `ui/screens/` (19 files covering `AuthScreen`, `OnboardingScreen`, `OnboardingVisualSteps`, `FavoritesAnalysisScreen`, `HomeScreen`, `HomeHeroAndNutrition`, `HomeDashboardSections`, `HomeTimelineAndDiscovery`, `PerformanceScreen`, `PerformanceAnalyticsComponents`, `ScannerScreen`, `CommunityScreen`, `ProfileScreen`, `ProfileEditDialog`, `ProfileSubSheets`, `SubscriptionScreen`, `ShifoScreen`, `NotificationsScreen`, `GuestPreviewShell`).
- **Backend & Security Rules**:
  - `firestore.rules` (635 lines), `firebase-blueprint.json`, `firestore.test.js`, `storage.rules` (closed).
  - `backend/api/` (`paytabs/create.ts`, `paytabs/callback.ts`, `paytabs/verify.ts`, `upload.ts`, `shifo.ts`, `account/delete.ts`, `admin/set-claim.ts`, `_firebaseAdmin.ts`, `_paytabs.ts`, `_imageSanitizer.ts`), `backend/vercel.json`, `backend/backend.test.mjs`.

---

## 2. Preserved Features & What Already Works

- Real Firebase Auth via Google `CredentialManager` (`GetSignInWithGoogleOption`), zero anonymous sign-in.
- Real Firestore listeners & CRUD for meals, daily logs (water cups, active minutes, weight), saved recipes, notifications, community posts, nested comments/replies, likes with atomic batch rules, follows, blocks, reports, admin moderation console, JSON data export, and server-side account deletion.
- Real PayTabs JOD checkout (`1.5 JD` monthly / `16 JD` yearly), server-side raw-body HMAC verification, `/payment/query` verification, cancellation, and expiry sync; verified badge strictly gated behind `ACTIVE` server subscription.
- `AuthScreen.kt` already carries `nawachif` branding (without `3.0`), automatic 2.5s slide advance without prev/next arrows, and single `"ابدأ رحلتك الآن"` CTA.
- Real `NutritionCalculator` (no fake body defaults), allergy & diet conflict checks, Arabic RTL + English LTR, Light & Dark glassmorphic theming, Photo Picker (`PickVisualMedia`) instead of broad storage permissions, and backend EXIF-stripping image validation.

---

## 3. Critical Bugs, UX Gaps & Discrepancies Identified

1. **Onboarding Bounce-Back Bug on Completion (`NawashefApp.kt` lines 239–249, 308–347)**:
   - `LaunchedEffect(userState)` unconditionally assigns `cachedAccount = loaded` whenever a Firestore snapshot emits. If an offline/queued write or intermediate `users/{uid}` snapshot temporarily still carries `onboardingCompleted = false`, it overwrites the optimistic completed `cachedAccount` (or interacts awkwardly before `persistedOnboardingCompleted` emits), risking bouncing users back into `OnboardingScreen` step 0 right after pressing `"عرض تحليلي الشخصي"`.
   - Fix required: Preserve completed state once completed in session (`localOnboardingCompleted` + DataStore), and prevent stale snapshots with `onboardingCompleted == false` from clobbering a completed `cachedAccount`.
2. **Mascot Artwork (`ShifoMascotOrb`) Appearing Outside Shifo Assistant**:
   - Appears in `OnboardingVisualSteps.kt` L901 (`ShifoHelperBubbleRow`), `GuestPreviewShell.kt` L391 (`GuestFeatureGateContent`), and `HomeDashboardSections.kt` L224 (`HomeGreetingHeroCard`).
   - Must be removed from Onboarding, Home, and Guest gate screens so Shifo mascot/chef-hat art appears exclusively on the Floating Shifo FAB & Shifo Assistant UI.
3. **Navigation Bar & FAB Architecture Mismatch vs Target Design**:
   - `MainNavTab` (`GlassComponents.kt` L138) only contains 4 tabs (`PROFILE`, `COMMUNITY`, `SCANNER`, `PERFORMANCE`), leaving `Home` outside the bottom bar. Target requires **5 fixed bottom navigation tabs (`الرئيسية`, `أدائي`, `الماسح`, `المجتمع`, `ملفي`)**.
   - `FloatingDockOverlayCluster` (`ExpandableActionMenu.kt`) renders a `+` expandable Quick Actions menu, a dock Global Search orb, and a bottom-start Shifo orb. Target requires **strictly one Floating Shifo Chef-Hat FAB** opening a dark translucent **Shifo Quick Cooking Overlay Card** (`"مساعد الطبخ الذكي"`).
4. **Missing Dedicated Splash Screen (`SplashScreen.kt`)**:
   - App jumps directly from cold launch into `AuthScreen` or `AuthenticatedNawashefShell` without the branded dark navy/salad splash screen shown in Reference Mockup #1.
5. **Onboarding Visual Fidelity & Numeric Input Safeguards (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `NawashefHelpers.kt`)**:
   - Step 2 Dietary Styles should present a clean 6-card visual grid matching Mockup #2 (`بحري / لحوم / نباتي / كيتو / صحي / متوازن`) plus a top `"تخطي"` action on optional steps without mascot bubbles.
   - All age, height, weight inputs across Onboarding and Profile Edit must strictly accept digits/decimal separator only and enforce numeric-only keyboard (`KeyboardType.Number`), including rejecting non-digit clipboard/soft-key characters cleanly via `NawashefHelpers`.
6. **Home Screen Hierarchy & Recipe Details / Interactive Cooking Mode Gaps**:
   - `HomeScreen` / `HomeDashboardSections.kt` need alignment with Mockup #4: curved navy glass header (`AR/EN`, Notifications bell, Profile drawer avatar, Light/Dark toggle), Featured Recipe Hero (`"وصفات صحية ولذيذة مخصصة لك"` + `"عرض"`), overlapping rounded search pill -> `GlobalSmartSearchOverlay`, 2-column `"اقتراحات لك"` recipe cards with star ratings, and `"الأكثر رواجاً هذا الأسبوع"`, while preserving nutrition overview, hydration tracker, daily meal timeline CRUD, allergy-safe food explorer, and tip of the day.
   - `RecipeDetailsBottomSheet` lacks serving size scaler (`1x..4x`), explicit allergen warning banner for user allergies, Share intent, Firestore recipe ratings/comments (`recipes/{recipeId}/reviews`), and **Step-by-Step Interactive Cooking Mode** (`CookingModeSheet.kt` with timers, ingredient checklist, safe swaps, and `"Ask Shifo"`).
7. **Profile 2-Tab Grid & Missing Standalone `SettingsScreen.kt`**:
   - Target Mockup #5 requires Profile cover + overlapping avatar + verified badge (`ACTIVE` only) + `@handle` + 3 primary stats (`متابَع` / `متابِع` / `وصفة مشاركة`) + `"تعديل الملف الشخصي"` pill + 2 tabs (`المنشورات` / `الصور`) + top corner Settings gear icon navigating to a **Standalone `SettingsScreen.kt`** (Mockup #6: Account, Privacy & AI Health Consent & Blocked Users, Preferences Editor, Payment Settings, Download Data JSON, Delete Account, Sign Out, Theme/Language/Reduced Motion/Reminders, Admin console when `isAdmin`).
   - Current `ProfileScreen.kt` mixes settings inline into the profile scroll view and lacks the 2-tab Posts/Photos grid and Reposts display.
8. **Community Screen Missing Repost & Share Flows (`CommunityScreen.kt`, `NawashefModels.kt`, `firestore.rules`)**:
   - Lacks Android Share Intent button and `"إعادة النشر"` (Repost) action + `repostsCount` tracking + attribution banner on reposted cards.
   - `firestore.rules` L486-520 must be updated to support `repostsCount`, `lastRepostId`, `repostOfPostId`, `repostOriginalAuthorId`, `repostOriginalAuthorName`, and `/communityPosts/{postId}/reposts/{userId}` with atomic transaction integrity matching `/reactions/{userId}`.
9. **Scanner Screen Missing 24h Quota Server Enforcement, Viewfinder Polish & Mode A Ingredient Confirmation**:
   - No 24-hour free quota (`scannerUsage/{userId}` + `/api/scanner/quota.ts`) exists yet; free users are unthrottled and failed AI calls have no refund/non-deduction path.
   - Mode A (`INGREDIENTS`) goes straight to a `FoodScanResult` card without allowing users to review/confirm/add/remove detected ingredients **before** matching allergy-safe recipes and highlighting avoided items.
   - UI needs the full dark viewfinder frame with corner brackets, flash/torch or mode selector, usage-limit banner (`"استخدام مجاني واحد كل 24 ساعة"`), circular shutter + gallery picker, Mode B confidence warning (<60%) + disclaimer, and Mode C Label OCR.
10. **Performance Screen Dual Tabs & Real Health Connect Integration (`PerformanceScreen.kt`)**:
    - Needs `"التغذية"` / `"النشاط البدني"` dual tab layout matching Mockup #9.
    - Missing real `androidx.health.connect:connect-client` integration (`HealthConnectManager.kt`), AndroidManifest permissions/overrideLibrary/rationale activity, and honest Connected / Permission Needed / Unavailable UI states (with zero fabricated metrics).
11. **Backend `.env.example` Gap**:
    - `backend/api/paytabs/create.ts` L39 depends on `PUBLIC_BACKEND_URL`, which is currently omitted from `backend/.env.example`.

---

## 4. Security, Privacy & Performance Audit Summary

- **Auth & Access Control**: Admin privileges check server-signed custom claims (`admin == true` or `role == 'admin'`); `/subscriptions` and `/paymentTransactions` are strictly server-write (`allow write: if false`). Keep this zero-trust boundary and extend it to `scannerUsage/{userId}` and `/api/scanner/quota.ts` (never trusting client clocks for 24h cooldowns).
- **AI Health Privacy**: `allowHealthDataInAi` defaults to `false` across `UserAccount`, `OnboardingScreen`, and `ProfileScreen`/`SettingsScreen`.
- **Media & Permissions**: Keep `ActivityResultContracts.PickVisualMedia` (zero storage permissions), `CAMERA`, `RECORD_AUDIO`, `POST_NOTIFICATIONS`, plus Health Connect read permissions guarded gracefully at runtime with `minSdk = 24` intact via `<uses-sdk tools:overrideLibrary="androidx.health.connect.client" />`.
- **Subscriptions & Quotas**: Never mark a subscription `ACTIVE` client-side; explicitly handle PayTabs `CANCELLED`, `EXPIRED`, `FAILED`/declined, and offline verification failures; never deduct free scanner quota when AI inference fails.
- **Performance**: `HorizontalPager(beyondViewportPageCount = 2)`, `remember` / `derivedStateOf` in feed & catalog filtering, Coil image decoding, no main-thread blocking calls.

---

## 5. Remediation Plan (Executed in Steps 2–6)

1. Harden backend & Firestore rules (`/api/scanner/quota.ts`, `backend/.env.example`, `backend/vercel.json`, `firestore.rules`, `firebase-blueprint.json`, `firestore.test.js`, `backend.test.mjs`).
2. Add Health Connect dependency & Manifest configuration (`libs.versions.toml`, `app/build.gradle.kts`, `AndroidManifest.xml`), build `SplashScreen.kt`, fix `AuthenticatedNawashefShell` onboarding bounce-back bug, polish `OnboardingScreen` / `OnboardingVisualSteps`, and redesign `SubscriptionScreen.kt`.
3. Upgrade 5-tab navigation (`HOME`, `PERFORMANCE`, `SCANNER`, `COMMUNITY`, `PROFILE`), single Floating Shifo FAB + dark Quick Cooking Overlay Card, `HomeScreen` + `HomeDashboardSections`, `RecipeDetailsBottomSheet` + `CookingModeSheet.kt`.
4. Redesign `ProfileScreen.kt` (2 tabs Posts/Photos + top Settings gear), create standalone `SettingsScreen.kt`, and add Share + Repost (`repostsCount`) to `CommunityScreen.kt`.
5. Upgrade `ScannerScreen.kt` + `NawashefViewModel` + `NawashefAiService` (dark viewfinder, 24h server quota w/ error non-deduction, Mode A editable ingredient confirmation + allergy-safe recipe matcher, Mode B confidence + disclaimer, Mode C Label OCR) and `PerformanceScreen.kt` + `HealthConnectManager.kt` (`التغذية` / `النشاط البدني` dual tabs + real Health Connect SDK).
6. Update & expand Robolectric & unit tests, run all Node/Firestore/Gradle tests & APK build, copy APK(s) to `.build-outputs/`, and author `/IMPLEMENTATION_REPORT.md`, `/TEST_REPORT.md`, `/SECURITY_REPORT.md`, and `/RELEASE_NOTES.md`.
