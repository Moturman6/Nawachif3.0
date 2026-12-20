# NAWASHEF (`nawachif`) — Implementation Report

## 1. Executive Summary
Completed the full production UI/UX overhaul and feature implementation of **NAWASHEF (`nawachif`)** across all 10 redesigned views, backend endpoints, Firestore security rules, Android Health Connect integration, and automated test suites while preserving all existing Firebase Auth/Firestore, PayTabs JOD billing, Gemini AI (`Firebase.ai`), Arabic RTL / English LTR, and Light/Dark glassmorphism capabilities.

---

## 2. Implemented Screens & Core Architecture

### 2.1 Branded Launch & Onboarding
- **`SplashScreen.kt`**: Dedicated animated dark navy (`#051624`–`#103B5C`) launch screen featuring the `nawachif` circular emblem, bottom food photography (`img_hero_meal`), slogan, and reduced-motion-safe progress transition.
- **Onboarding & Numeric Safeguards (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `ProfileEditDialog.kt`, `NawashefHelpers.kt`, `NawashefApp.kt`)**:
  - Updated Step 2 dietary styles with the 6-card visual grid (`بحري`, `لحوم`, `نباتي`, `كيتو`, `صحي`, `متوازن`) matching the reference design, optional step skip button, and removed mascot overlays from onboarding/home/guest screens.
  - Enforced `KeyboardType.Number` / decimal-filtered input (`sanitizeIntegerInput` / `sanitizeDecimalInput` with Arabic-Indic numeral normalization) on Age, Height, and Weight fields.
  - Fixed the post-onboarding bounce-back race condition in `AuthenticatedNawashefShell` (`NawashefApp.kt`) using `localOnboardingCompleted` + DataStore persistence so stale Firestore emissions cannot revert the user back to Question 1.

### 2.2 5-Tab Pill Navigation & Shifo Chef-Hat Floating Overlay
- **`GlassComponents.kt`, `NextGenNavigation.kt`, `MainTabsPagerHost.kt`, `GuestPreviewShell.kt`**:
  - Implemented the 5-tab floating pill navigation bar (`MainNavTab`: `HOME`, `PERFORMANCE`, `SCANNER`, `COMMUNITY`, `PROFILE`) synchronized with a unified `HorizontalPager`, compact screen width scaling, and long-press tab shortcuts.
- **`ExpandableActionMenu.kt`**:
  - Replaced the previous multi-button dock with the single **Shifo Chef-Hat FAB** (`shifo_chef_fab`) that expands the translucent **Smart Cooking Assistant** overlay (`"مساعد الطبخ الذكي"`), providing direct actions for **Prep Ingredients**, **Start Cooking Mode**, **When is it done? (Shifo AI)**, **View Details**, **Open Full Shifo Chat**, and **+ Log Meal**.

### 2.3 Home Discovery, Interactive Recipe Details & Cooking Mode
- **`HomeScreen.kt`, `HomeDashboardSections.kt`**:
  - Added curved featured hero recipe banner (`"وصفات صحية ولذيذة مخصصة لك"`), overlapping search pill wired to `GlobalSmartSearchOverlay`, 2-column `"اقتراحات لك"` allergy-filtered suggestions grid with ratings, and `"الأكثر رواجاً هذا الأسبوع"` horizontal carousel while preserving Daily Nutrition Overview, Hydration Tracker, Today's Progress tiles, Preferences Analysis banner, Meal Timeline CRUD, Food Explorer, Community Preview, and Tip of the Day.
  - Upgraded `RecipeDetailsBottomSheet` with `1x–4x` servings scaling, allergy conflict warning banners, Android Share intent, live Firestore recipe ratings & comments (`recipes/{recipeId}/reviews`), and one-tap **Start Cooking** launch.
- **`CookingModeSheet.kt`**:
  - Built step-by-step interactive cooking mode with `1x–4x` serving scaling, checkable Ingredients vs Steps tabs, allergen-safe swap banner, per-step countdown timer (`Start / Pause / Reset`), contextual **"Ask Shifo about this step"**, and **"Mark Cooked & Log Meal"** directly into Firestore.

### 2.4 Profile, Standalone Settings & Community Repost/Share
- **`ProfileScreen.kt`**:
  - Redesigned around cover/avatar upload preview with EXIF-stripping backend validation, server-verified badge strictly gated on `ACTIVE` subscription, 3 primary metrics (`Following`, `Followers`, `Recipes & Posts`), `"Edit Profile"` pill, 2-tab **Posts / Photos** grid populated exclusively from real user posts/recipes, top Settings gear icon, and preserved Library tools.
- **`SettingsScreen.kt`**:
  - Created standalone grouped settings screen (`ROUTE_SETTINGS`) with `BackHandler`, Account edit dialog, Privacy (AI health consent `allowHealthDataInAi`, `POST_NOTIFICATIONS` runtime check, water/meal reminders, Legal/Privacy sheet), Dietary Preferences editor, PayTabs Payment Settings, Appearance/Language/Reduced Motion controls, JSON Data Export, Account Deletion confirmation, Admin Console access (`isAdmin`), and Sign Out (`CredentialManager`).
- **`CommunityScreen.kt`**:
  - Added **Trending / Latest Posts / Following** feed chips, **Repost** action with `repostsCount` and `"Reposted from ..."` attribution banner, and Android `Intent.ACTION_SEND` post sharing.

### 2.5 AI Scanner (24h Quota + Mode A/B/C) & Performance Health Connect
- **`ScannerScreen.kt`, `NawashefAiService.kt`, `NawashefViewModel.kt`, `NawashefRepository.kt`**:
  - Added dark viewfinder frame with white corner brackets, circular shutter + Photo Picker gallery button, live 24h free quota banner (`"استخدام مجاني واحد كل 24 ساعة"` / Unlimited for active Premium), **Mode A** (`INGREDIENTS`) AI detection -> editable confirmation chips + manual ingredient input -> allergy-safe tailored recipe matching (`Save` / `Cook`), **Mode B** food estimation with low-confidence (<60%) warning banner, and **Mode C** nutrition label OCR.
- **`PerformanceScreen.kt`, `PerformanceAnalyticsComponents.kt`, `HealthConnectManager.kt`, `AndroidManifest.xml`, `MainActivity.kt`**:
  - Added `"التغذية"` / `"النشاط البدني"` dual top tabs, real `androidx.health.connect:connect-client` integration (`StepsRecord`, `ActiveCaloriesBurnedRecord`, `TotalCaloriesBurnedRecord`, `ExerciseSessionRecord`), `PermissionController` runtime permission flow, privacy rationale `<activity-alias>` for Android 13/14+ Health Connect permissions, and honest Connected / Install-Needed / Unsupported states with zero fabricated metrics.
- **`SubscriptionScreen.kt`**:
  - Updated to the Crown Hero card with `16 JD/year` (Most Popular) & `1.5 JD/month` side-by-side JOD cards, feature comparison, PayTabs checkout launch, pending verification banner, payment history, and clear error/cancelled/expired states.

---

## 3. Backend & Firestore Schema Additions
- **`backend/api/_scannerQuota.ts` & `backend/api/scanner/quota.ts`**: Server-authoritative 24h quota `check`, `reserve`, and `refund` endpoints backed by Firestore `scannerUsage/{uid}` and active `subscriptions/{uid}` validation, preventing client-clock spoofing and refunding free quota if AI analysis fails.
- **`backend/vercel.json` & `backend/.env.example`**: Added `/api/scanner/quota` route and documented `PUBLIC_BACKEND_URL`.
- **`firestore.rules` & `firebase-blueprint.json`**: Added validated rules for `repostsCount` / `/communityPosts/{postId}/reposts/{userId}`, `/recipes/{recipeId}/reviews/{userId}`, and `/scannerUsage/{userId}` with atomic batch enforcement and strict owner scoping.
