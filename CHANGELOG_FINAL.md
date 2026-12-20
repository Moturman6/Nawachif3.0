# Nawashef 3.0 — Final Master Changelog

## UX Redesign, Onboarding & Discovery Experience
- **Bundled Editorial Visual Assets (`app/src/main/res/drawable/`)**:
  - Generated 7 bundled visual assets (`img_slide_welcome.jpg`, `img_slide_scanner.jpg`, `img_slide_dashboard.jpg`, `img_slide_recipes.jpg`, `img_slide_shifo.jpg`, `img_slide_community.jpg`, `img_recipe_salmon.jpg`) alongside transparent mascot `img_shifo_mascot.png`.
- **Welcome & Auth Showcase (`AuthScreen.kt`, `SplashArtwork.kt`)**:
  - Upgraded `ShifoMascotOrb` with `ContentScale.Fit` padding (never cropping/stretching the fox mascot), halo rings, breathing scale/bob, and `reactiveKey` slide bounce.
  - Aligned Welcome Screen to Reference 1: Nawashef Navy/Cyan/SuccessGreen visual identity, Shifo standing with floating salad bowl, 4 frosted feature tiles (`ماسك غذائي ذكي`, `وصفات شهية ومغذية`, `تتبع التغذية والسعرات`, `مجتمع صحي ومفيد`), auto-advancing `HorizontalPager` (4.0s interval, manual drag/tap pause, 5.5s inactivity resume), dot indicators, `"ابدأ رحلتك الآن"` CTA, prominent top **"Try as Guest" / "تصفح كضيف"** button, Google Sign-In, `Nawashef Premium` preview sheet, and Privacy & Terms link.
- **7-Step Visual Preferences Onboarding (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `UserPreferencesStore.kt`, `NawashefHelpers.kt`)**:
  - Aligned Q1–Q7 visual flow (`X من 7`) with animated Shifo speech bubble, `detailedGoal` & `onboardingStatus` state tracking, mandatory checks on Q1/Q2/Q3/Q6, skip option strictly on Q5, optional body metrics with transparent explanation, `detectDietAllergyConflicts(...)` conflict banners, `allowHealthDataInAi = false` privacy default, DataStore per-UID draft persistence (`OnboardingDraft`), and `BackHandler` exit from profile edit mode.
- **Separated Home Discovery (`HomeScreen.kt`, `NawashefDiscoveryCatalog.kt`) & Performance (`PerformanceScreen.kt`)**:
  - Aligned `HomeDashboardScreen` (`home_discovery_list`) to Reference 2 Left: welcome hero with Shifo holding salad bowl, live `"ابحث عن وصفة أو مكون..."` search bar (`searchRecipes`), 6 frosted shortcut grid tiles, `"نصيحة اليوم"` Tip of the Day card, Goal & Category filter chips, sorted Latest Recipes carousel with Save toggle, Recipe of the Day hero card, allergy-filtered Shifo Suggests card, Community preview, and interactive `RecipeDetailsBottomSheet`.
  - Kept strictly 4 bottom navigation tabs (`ملفي`, `المجتمع`, `الماسح`, `أدائي`) and the 3-button floating top bar.
- **Dedicated Favorites Analysis & Subscription Screens (`FavoritesAnalysisScreen.kt`, `SubscriptionScreen.kt`, `ProfileScreen.kt`, `ProfileEditDialog.kt`, `GuestPreviewShell.kt`, `NawashefApp.kt`)**:
  - Upgraded `FavoritesAnalysisScreen` (`ROUTE_FAVORITES_ANALYSIS`) to Reference 2 Right: animated profile completeness & match ring (`calculateProfileCompletenessPercent`), stacked personal summary cards with edit shortcut, circular visual thumbnails (`foodImageForId`) + excluded food chips, clickable recommendation photo cards, conflict alerts, AI deep analysis, `"اسأل شيفو"` handoff, and `"عرض وصفاتي المخصصة"` CTA.
  - Added `SubscriptionScreen` (`ROUTE_SUBSCRIPTION`) displaying active plan tier/expiry, Verified Pro badge status, `1.5 JOD/mo` & `16 JOD/yr` PayTabs checkout cards, pending verification banner, Restore/Sync & Cancel actions, Free vs. Premium comparison, and billing invoice history.
  - Refined `ProfileScreen` & `ProfileEditDialog` with compact cover (`96.dp`), clean `86.dp` overlapping avatar, explicit high-contrast text colors, active-tier-only `Verified` badge, and clean bottom padding clearing the 4-tab floating navigation bar.

## Security, Backend & Infrastructure
- **Image Sanitization (`storage.rules`, `backend/api/_imageSanitizer.ts`, `backend/api/upload.ts`)**:
  - Locked direct Firebase Storage client access (`allow read, write: if false`).
  - Added magic-byte validation, header decoding, dimension/pixel bounds, EXIF/XMP/comment stripping, PNG zlib re-encoding, and size limits on backend upload.
- **PayTabs Hardening (`backend/api/_paytabs.ts`, `backend/api/paytabs/*.ts`)**:
  - Enforced raw-body HMAC-SHA256 verification, server-side PayTabs transaction query validation, JOD pricing (`1.5 JOD` monthly / `16 JOD` yearly), renewal expiry stacking, and server-side subscription cancel/sync endpoints.
- **Reminders, Deep Links & R8 Rules (`AndroidManifest.xml`, `NotificationHelper.kt`, `proguard-rules.pro`)**:
  - Added `RECORD_AUDIO`, `RECEIVE_BOOT_COMPLETED`, TTS/STT `<queries>`, singleTop launch mode, `NawashefReminderJobService`, and production ProGuard keep rules.

## UX/UI Design System Overhaul, 8-Step Onboarding Review & Complete Performance Analytics
- **Editorial Typography & Design Tokens (`Type.kt`, `Color.kt`, `Theme.kt`, `GlassComponents.kt`)**:
  - Bundled `IBM Plex Sans Arabic` and `Plus Jakarta Sans` locally (`app/src/main/res/font/`) and removed `cairo.ttf`.
  - Refined Light/Dark surface contrast, hairline glass borders, and calmed decorative shadows across cards, bars, and atmospheric backdrops.
- **Navigation Restructure (`GlassComponents.kt`, `NawashefApp.kt`, `GuestPreviewShell.kt`, `ProfileScreen.kt`)**:
  - Enforced strictly **4 bottom tabs** (`ملفي`, `المجتمع`, `الماسح`, `أدائي`) with `ROUTE_HOME` accessible as `startDestination` via the clickable Nawashef logo (`nawashef_home_logo`) in the top bar.
  - Restored `ROUTE_PERFORMANCE` (`أدائي`) as a primary bottom-bar destination rather than a back-button overlay.
- **8-Step Onboarding with Final Review (`OnboardingScreen.kt`, `OnboardingVisualSteps.kt`, `UserPreferencesStore.kt`)**:
  - Expanded questionnaire to 8 steps (`X من 8`) adding `OnboardingQ8ReviewStep` with live macro preview, privacy summary, and direct Jump-to-Edit buttons for Q1–Q7 backed by `DataStore` draft persistence (`coerceIn(0, 7)`).
- **Rebuilt Home Dashboard (`HomeScreen.kt`, `HomeDashboardSections.kt`)**:
  - Organized hierarchical dashboard: Personalized Greeting & Alerts -> Daily Nutrition Overview (Calorie ring + P/C/F) -> Today's Meals -> Daily Hydration -> 6 Quick Shortcuts -> Personalized Recommendations -> Live Recipe Search & Category/Goal Discovery -> Featured Recipe of the Day -> Nutrition Insight -> Community Highlights.
- **Complete Data-Driven "My Performance" Analytics (`PerformanceScreen.kt`, `PerformanceAnalyticsComponents.kt`, `NawashefHelpers.kt`, `NawashefRepository.kt`, `NawashefViewModel.kt`)**:
  - Built Weekly (`7D`) / Monthly (`30D`) switcher (`calculatePeriodPerformance`), real Firestore-backed Weight logging + trend chart (`logDailyWeight`), daily Activity Minutes tracking (`updateActiveMinutes` with `+15`/`+30` quick buttons & edit dialog), logging streak & adherence metrics, meal-type breakdown, data-driven insights (`buildPerformanceInsights`), and searchable/filterable Nutrition History with zero hardcoded/mock values.

