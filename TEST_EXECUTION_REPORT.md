# NAWASHEF 3.0 (`nawachif`) — Test Execution Report

**Execution Date:** 2026-12-14  
**Status:** Android Unit/Robolectric (`61/61`), Backend Node (`11/11`), and Android Lint (`lintDebug` — `0` errors) **PASSED**.

---

## 1. Android Unit, Robolectric & Lint Suite
- **Commands:** `./gradlew :app:testDebugUnitTest`, `./gradlew lintDebug` (`lint_applet`), and `compile_applet`
- **Result:** `BUILD SUCCESSFUL` — **61 tests run, 0 failed, 0 skipped**; **0 Lint errors** (fixed 7 `NewApi` errors in `HealthConnectManager`)

| Test Suite | Tests | Passed | Failed | Notes / Coverage |
| :--- | :---: | :---: | :---: | :--- |
| `com.example.NawashefUiRobolectricTest` | 36 | 36 | 0 | Auth/Welcome (`nawachif` branding, no `3.0`, auto-carousel, no arrows/Google/Guest), Onboarding 8-step draft & mascot removal, Home Dashboard (meals, nutrition expand, allergy filtering, discovery), Performance & Health Connect card, Scanner + Ingredients confirmation + 24h quota banner, Community (Trending, repost attribution, repost CTA), Profile showcase & Settings gear, `ShrinkingFloatingPillNav` collapse/long-press shortcuts **plus RTL Arabic & LTR English pill indicator alignment**, **`AdminCenterScreen` (`SUPER_ADMIN` 6 modules, `MODERATOR` RBAC tab isolation on `w840dp` tablet, `MEMBER` denial)**, **`AccountLockoutGateCard`**, **`SubscriptionScreen` PayTabs + refund bottom sheet**, **`SettingsScreen` owner claim verification & Admin Center launch** |
| `com.example.NawashefHelpersTest` | 14 | 14 | 0 | Recipe parsing, handle formatting, dietary/allergy helpers |
| `com.example.NutritionCalculatorTest` | 5 | 5 | 0 | BMR, TDEE, macro splits, and optional fallback targets |
| `com.example.NawashefFoodCatalogTest` | 4 | 4 | 0 | Bilingual discovery catalog filtering and allergen matching |
| `com.example.ExampleRobolectricTest` | 1 | 1 | 0 | Application context smoke test |
| `com.example.ExampleUnitTest` | 1 | 1 | 0 | Arithmetic baseline check |
| **Total** | **61** | **61** | **0** | **100% Pass Rate** |

---

## 2. Backend Security, PayTabs, Quota & Admin RBAC Suite
- **Command:** `node --experimental-strip-types --test backend/backend.test.mjs`
- **Result:** **11 tests run, 11 passed, 0 failed**
- **Verified Behaviors:**
  1. Image sanitizer rejects forged magic bytes and mismatched payloads.
  2. Image sanitizer rejects oversized payloads and invalid dimensions.
  3. PNG sanitizer strips EXIF/tEXt metadata and re-encodes valid PNG.
  4. JPEG sanitizer validates dimensions and strips APP1 EXIF & COM segments.
  5. PayTabs raw-body HMAC-SHA256 webhook verification requires exact raw bytes & valid key.
  6. PayTabs server query validation rejects currency/amount/ref spoofing.
  7. Subscription expiry & storage lock rules parity check.
  8. PayTabs rejects declined, cancelled, error statuses and expired subscriptions.
  9. Scanner 24h free quota enforces cooldown, exempts active Premium, and prevents duplicate `scanToken` refunds.
  10. Admin RBAC enforces `mohammad1212445@gmail.com` as sole verified `SUPER_ADMIN` owner and strict role hierarchy (`ADMIN` vs `MODERATOR` vs `ANALYST` vs `MEMBER`).
  11. Regression checks verifying Node Admin `.doc()` usage in `/api/account/delete`, bootstrap/self-claim token preservation in `/api/admin/set-claim`, and nested `communityPosts/{postId}/comments/{commentId}` targeting in `/api/admin/actions`.

---

## 3. Firestore Security Rules Emulator Suite
- **Command:** `FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js`
- **Result:** **12 tests run, 12 passed, 0 failed**
- **Verified Rules & Live Deployment:**
  - Confirmed all 12 rules suites pass against the local Firestore Emulator (`127.0.0.1:8085`), including user self-ownership, restriction of privilege/subscription/moderation fields, community counter integrity, follow/report target validation, recipe review owner/bounds checks, scanner quota cooldown/refund bounds, and **RBAC isolation (`SUPER_ADMIN`, `MODERATOR`, `ANALYST`, `MEMBER`) for `users`, `refundRequests`, `aiUsageLogs`, `apiErrorLogs`, `systemEvents`, `globalBroadcasts`, and `systemConfig`**.
  - Live `firestore.rules` were deployed to project `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`.

---

## 4. Environment Constraints on Live Device / E2E Testing
- Physical ADB / streaming emulator interaction is unavailable directly inside the build container (`environment_constraints`), so end-to-end Compose UI, RTL/LTR pixel bounds, RBAC screen isolation, and Firestore rules were verified via Robolectric (`sdk = 36`, `w393dp` & `w840dp`) and the local Firestore Emulator (`127.0.0.1:8085`). Live end-to-end backend HTTP calls require configuring `BACKEND_BASE_URL` and Vercel runtime secrets (detailed in `REMAINING_ISSUES.md`).
