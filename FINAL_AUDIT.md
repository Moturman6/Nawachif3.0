# NAWASHEF 3.0 (`nawachif`) — Final Engineering Audit Report

**Audit Date:** 2026-12-14  
**Package / Application ID:** `com.aistudio.nawashef.krmxvp` (namespace `com.example`)  
**Designated Primary Owner (`SUPER_ADMIN`):** `mohammad1212445@gmail.com`  
**Audit Scope:** Full Android Kotlin/Compose client, Firestore rules & schema, Vercel TypeScript serverless backend, AI integration, PayTabs billing flow, and attached Arabic RTL bottom navigation video defect (`Screen_Recording_20261213_120612_5a4d56f5.mp4`).

---

## 1. Existing Architecture Overview
- **Android Client (`app/src/main/java/com/example/`)**:
  - Single-activity Jetpack Compose M3 application (`MainActivity.kt`) with Edge-to-Edge insets, `FirebaseAppCheck` (`PlayIntegrity` / `Debug`), and `CredentialManager` Google Sign-In (`NawashefRepository.kt`).
  - `NawashefApp.kt`: Root auth gate, Guest Preview mode (`GuestPreviewShell.kt`), 8-step visual Onboarding (`OnboardingScreen.kt` + `OnboardingVisualSteps.kt`), 5-tab `HorizontalPager` shell (`MainTabsPagerHost.kt`), custom floating bottom pill (`ShrinkingFloatingPillNav`), floating expandable AI/log FAB (`ExpandableActionMenu.kt`), and dedicated overlay routes (`Shifo`, `FavoritesAnalysis`, `Subscription`, `Settings`, `Notifications`, `Paywall`, `CookingMode`).
  - **AI Layer (`NawashefAiService.kt`)**: Uses Firebase AI Logic (`Firebase.ai`) across 5 pipelines (Shifo Coaching Chat, Food Nutrition Scanner, Label OCR Scanner, Pantry Ingredients Detector + Recipe Matcher, and Favorites Nutrition Profiler) with optional Vercel Shifo Gateway fallback.
- **Firestore & Storage (`firestore.rules`, `storage.rules`, `firebase-blueprint.json`)**:
  - Named Enterprise Firestore database (`ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`).
  - Cloud Storage direct client reads/writes locked (`allow read, write: if false;`), routing uploads through Vercel `/api/upload`.
- **Vercel Serverless Backend (`backend/api/`)**:
  - Endpoints: `/api/paytabs/create`, `/api/paytabs/callback`, `/api/paytabs/verify`, `/api/upload`, `/api/shifo`, `/api/scanner/quota`, `/api/admin/set-claim`, `/api/account/delete`.

---

## 2. Verified Defects & Gaps Identified

### Critical Bug #1 — Arabic RTL Bottom Navigation Indicator Desync (Video Defect)
- **Root Cause:** `ShrinkingFloatingPillNav` in `app/src/main/java/com/example/ui/components/NextGenNavigation.kt` (lines 242–255) laid tabs out inside a standard `Row` (which Compose automatically reverses in RTL: index `0` on the right, index `4` on the left), and **also** wrapped `Modifier.offset { IntOffset(x = ..., y = 0) }` around an explicit `visualSlot = (tabCount - 1f) - smoothIndicatorPos` inversion in RTL. Because `Modifier.offset` in Compose already applies `layoutDirection == Rtl` mirroring to positive `x` values, subtracting from `tabCount - 1` caused **double reversal**—selecting `Profile (4)` lit up `Home (0)` on the right, and selecting `Performance (1)` lit up `Community (3)` on the left.

### High Bug #2 — Shifo Mascot Policy Leak in Onboarding
- **Location:** `app/src/main/java/com/example/ui/screens/OnboardingVisualSteps.kt:1011` (`ShifoHelperBubbleRow`).
- **Issue:** Rendered `ShifoMascotOrb` outside the Shifo Chat and Floating Shifo FAB screens.

### Critical Bug #3 — Scanner Quota API Contract & Refund Desync
- **Location:** `backend/api/scanner/quota.ts` vs `app/src/main/java/com/example/data/firebase/NawashefRepository.kt`.
- **Issues:**
  1. Android client calls `GET /api/scanner/quota` (`getScannerQuotaStatus`) expecting `{ canScan, remainingFreeScans, isPremium, nextResetAt }`, while `backend/api/scanner/quota.ts:28` rejected `GET` with HTTP `405` and returned only `{ allowed, isPremium, remainingSeconds, nextAllowedAtMs }`.
  2. Android `refundScannerQuota()` omitted `scanToken` in the JSON body (`{ "action": "refund" }`), which `canRefundScannerToken()` on the server rejected with `refunded: false`.

### Critical Security Gap #4 — Admin Privilege Model, Bootstrap Lock & Firestore Over-Permissioning
- **Issues in `backend/api/admin/set-claim.ts` & `backend/api/_firebaseAdmin.ts`:**
  1. Binary `admin: boolean` claim with no RBAC hierarchy (`SUPER_ADMIN`, `ADMIN`, `MODERATOR`, `ANALYST`, `MEMBER`).
  2. `set-claim.ts` allowed an authorized bootstrap caller to specify **any arbitrary `targetUid`**, and had no one-time Firestore lock (`systemConfig/adminBootstrap`), leaving the bootstrap secret permanently replayable for privilege escalation.
  3. Primary owner `mohammad1212445@gmail.com` could not be strictly enforced as sole `SUPER_ADMIN` at claim issuance time.
- **Issues in `firestore.rules`:**
  1. `users/{userId}` line 354 allowed `isAdmin()` unrestricted `update` on any user document, exposing user `subscriptionStatus`, `subscriptionPlan`, and private nutrition profile fields to admin document tampering.
  2. No Firestore collection rules or client/backend tracking existed for `aiUsageLogs`, `apiErrorLogs`, `systemEvents`, `refundRequests`, or `globalBroadcasts`.
  3. No `accountStatus` (`ACTIVE` / `SUSPENDED` / `BANNED`) lockout enforcement existed in Android or backend/rules.

### Functional Gap #5 — Missing Dedicated `Nawashef Admin Center`
- Only a compact read/report bottom sheet (`AdminDashboardSheet` in `ProfileSubSheets.kt`) existed, lacking full Dashboard metrics + charts, User search/detail/suspend/ban/RBAC role control, PayTabs verification + Refund Request management, Full Community Moderation, AI Usage & Cost monitoring, System Health diagnostics, and Global Notification Broadcasting.

### Configuration Defect #6 — Release Signing & Runtime Backend URL
- `app/build.gradle.kts` hardcoded `buildConfigField("String", "BACKEND_BASE_URL", "\"\"")`, risking build field conflict if `BACKEND_BASE_URL` is provided in `.env` / AI Studio Secrets via the Secrets Gradle Plugin.
- Environment verification shows no `my-upload-key.jks` upload keystore, no `.env`, and no local Vercel/Node `node_modules` installed in the build sandbox (documented honestly in `APK_BUILD_REPORT.md` & `REMAINING_ISSUES.md`).

---

## 3. Remediation Plan Executed
1. Remove the double RTL inversion from `ShrinkingFloatingPillNav` (`NextGenNavigation.kt`) and add explicit Robolectric UI geometry tests verifying RTL & LTR pill alignment across all 5 tabs.
2. Replace `ShifoMascotOrb` in `OnboardingVisualSteps.kt` with a glassmorphic icon badge.
3. Upgrade `backend/api/` with 5-tier RBAC (`SUPER_ADMIN`, `ADMIN`, `MODERATOR`, `ANALYST`, `MEMBER`), one-time self-only `SUPER_ADMIN` bootstrap lock, `/api/admin/overview`, `/api/admin/actions`, AI/error/system telemetry, and unified `GET`/`POST` scanner quota + `scanToken` refund support.
4. Harden `firestore.rules` & `firebase-blueprint.json` with RBAC checks, user field protection (preventing client admin edits to private meal logs or financial subscription status), `refundRequests`, `aiUsageLogs`, `apiErrorLogs`, `systemEvents`, and `globalBroadcasts`, validated against the local Firestore emulator and deployed live.
5. Build the dedicated bilingual glassmorphic `AdminCenterScreen` (`ROUTE_ADMIN_CENTER`), enforce `SUSPENDED`/`BANNED` session lockout in `NawashefApp.kt`, and instrument live AI telemetry in `NawashefViewModel.kt`.
