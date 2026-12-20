# NAWASHEF (`nawachif`) — Test Execution Report

All tests below were executed locally against the final code on disk in this verification run.

---

## 1. Summary Matrix

| Suite | Command | Total | Passed | Failed | Skipped | Exit Code |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| Android Compilation | `compile_applet` (Gradle Debug Kotlin + Resources) | — | Pass | 0 | 0 | `0` |
| Android Unit & Robolectric UI Tests | `./gradlew :app:testDebugUnitTest` | 54 | 54 | 0 | 0 | `0` |
| Backend Security & Quota Tests | `node --test backend/backend.test.mjs` | 9 | 9 | 0 | 0 | `0` |
| Firestore Rules Emulator Suite | `NODE_PATH=/usr/local/lib/node_modules firebase emulators:exec --only firestore "node --test firestore.test.js"` | 11 | 11 | 0 | 0 | `0` |
| Debug APK Assembly | `./gradlew assembleDebug` | — | Pass | 0 | 0 | `0` |

**Overall Automated Pass Rate**: **74 / 74 tests passing (100%)**

---

## 2. Android Unit & Robolectric Breakdown (`app/build/test-results/testDebugUnitTest/`)

| Test Class | Tests | Passed | Failed | Highlights Covered |
| :--- | :---: | :---: | :---: | :--- |
| `ExampleUnitTest` | 1 | 1 | 0 | Baseline JVM test sanity |
| `ExampleRobolectricTest` | 1 | 1 | 0 | Application context `app_name = nawachif` resolution |
| `NutritionCalculatorTest` | 5 | 5 | 0 | Optional vs personalized BMR/TDEE macros, bounds clamping |
| `NawashefHelpersTest` | 14 | 14 | 0 | Shifo markdown parsing, email/handle formatting, Arabic-Indic digit normalization, allergy conflicts, period performance summaries |
| `NawashefFoodCatalogTest` | 4 | 4 | 0 | Food explorer allergy flags, personalized recipe scoring, search |
| `NawashefUiRobolectricTest` | 29 | 29 | 0 | `SplashScreen`, `AuthScreen`, `GuestPreviewShell` (5 tabs & horizontal swipe), `OnboardingScreen` (Q1–Q8 + Arabic-Indic digits + no bounce-back), `HomeDashboardScreen` (suggestions, search pill, meal CRUD, allergy exclusion, RTL), `CookingModeSheet` (1x–4x, ingredients/steps, timer, Ask Shifo, log cooked), `ScannerScreen` (Mode A quota/chips/recipes + low confidence banner), `PerformanceScreen` (dual tabs, Health Connect unavailable/supported states, 360dp & 840dp tablet layouts), `FavoritesAnalysisScreen`, `SubscriptionScreen` (JOD plans & pending PayTabs), `ProfileScreen` (verified badge gate, Settings gear, Posts/Photos tabs), `SettingsScreen`, `CommunityScreen` (Trending filter & Repost attribution), `ShifoScreen`, `NotificationsScreen`, `FloatingDockOverlayCluster` (Chef-Hat FAB & Quick Cooking Overlay), `GlobalSmartSearchOverlay`, `ProfilePushDrawerHost` |

> **Environment Note**: Because the container runs as `root` while the pre-cached Robolectric SDK 36 artifact resides under `/home/appuser/.m2/...`, `app/build.gradle.kts` conditionally sets `robolectric.offline=true` and `robolectric.dependency.dir` only when that pre-cached local directory exists and `${user.home}/.m2` lacks it, allowing deterministic offline Robolectric execution without altering CI/developer setups.

---

## 3. Backend Unit & Security Tests (`node --test backend/backend.test.mjs`)

- **9 / 9 passed** (`duration_ms ~527ms`):
  1. Image sanitizer rejects forged magic bytes & mismatched payloads
  2. Image sanitizer rejects oversized payloads & invalid dimensions
  3. PNG sanitizer decodes pixels, strips EXIF/tEXt metadata, and re-encodes valid PNG
  4. JPEG sanitizer validates dimensions and strips APP1 EXIF & COM segments
  5. PayTabs raw-body HMAC verification requires exact raw bytes and valid key
  6. PayTabs server query validation rejects currency/amount/ref spoofing
  7. Subscription expiry & storage lock rules sanity
  8. PayTabs rejects declined, cancelled, or error statuses and expired subscriptions
  9. Scanner 24h free quota enforces cooldown, exempts active Premium, and prevents duplicate refunds

---

## 4. Firestore Security Rules Emulator Tests (`firestore.test.js`)

- **11 / 11 passed** against live Firebase Firestore Emulator (`firebase-tools@15.39.0`):
  1. Unauthenticated read/query denial across private & community collections
  2. Owner-only private profile access & privilege escalation / client-delete blocks
  3. `isBoundedStringList` full-list validation (type, empty string, length, item limits)
  4. Owner-scoped user `meals` & `dailyLogs` enforcement
  5. Community posts anti-counter-tampering & atomic batch likes/comments
  6. Follow edge validation & self-follow rejection
  7. Moderation report target validation & self-report block
  8. Firebase Custom Claims admin isolation & complete financial write lockdown (`subscriptions`, `paymentTransactions`)
  9. Community reposts atomic counter + marker creation & counterfeit increment prevention
  10. Recipe reviews owner identity & bounded `1..5` rating validation
  11. Scanner usage 24h cooldown, single-shot refund, and cross-user denial

---

## 5. Build Artifacts Produced
- `app/build/outputs/apk/debug/app-debug.apk` (`37 MB`)
- Copied to `/.build-outputs/app-debug.apk` (`37 MB`)
