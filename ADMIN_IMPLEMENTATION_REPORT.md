# NAWASHEF 3.0 (`nawachif`) — Nawashef Admin Center Implementation Report

**Date:** 2026-12-14  
**Sole Primary Owner (`SUPER_ADMIN`):** `mohammad1212445@gmail.com`  
**Theme & Identity:** Nawashef Glassmorphic Design System (`#103B5C`, `#1685AC`, `#70BCE0`, `#EAF5FA`, `#F2F6F9`, `#25865B`), bilingual Arabic (RTL) & English (LTR), Light/Dark adaptive themes.

---

## 1. Role-Based Access Control (RBAC) Hierarchy

| Role | Entry Access | Analytics / Users / Billing / AI / System | Community Moderation | Role Assignment & Broadcasts |
| :--- | :---: | :---: | :---: | :--- |
| **`SUPER_ADMIN`** (`mohammad1212445@gmail.com` only) | Yes | Yes | Yes | Full RBAC role assignment (`ADMIN`, `MODERATOR`, `ANALYST`, `MEMBER`), global notifications, PayTabs refund review & verification |
| **`ADMIN`** | Yes | Yes | Yes | Can assign `MODERATOR` / `ANALYST` / `MEMBER`; cannot modify `SUPER_ADMIN` or `ADMIN` accounts or promote to `SUPER_ADMIN` |
| **`MODERATOR`** | Yes | Hidden | Yes (`DASHBOARD` summary + `MODERATION`) | Can resolve moderation reports and hide/restore community posts |
| **`ANALYST`** | Yes | Read-only analytics (`DASHBOARD`, `USERS`, `SUBSCRIPTIONS`, `AI_MONITOR`, `SYSTEM`) | Hidden | Read-only views; operational mutation controls hidden and rejected server-side |
| **`MEMBER`** | Denied (`admin_access_denied_card`) | Denied | Denied | Standard member |

---

## 2. Backend RBAC & Telemetry Endpoints (`backend/api/`)
- **`backend/api/_adminRbac.ts`**:
  - Enforces `PRIMARY_OWNER_EMAIL = "mohammad1212445@gmail.com"` as the sole eligible `SUPER_ADMIN`.
  - Verifies Firebase ID tokens and Firebase Auth Custom Claims (`adminRole`, `admin`) via `requireAdminContext(req, requiredCapability)`.
  - Enforces hierarchy checks for user moderation (`canModerateTargetUser`) and role delegation (`canAssignRole`).
- **`backend/api/admin/set-claim.ts`**:
  - Supports **one-time self-only `SUPER_ADMIN` bootstrap** using timing-safe `ADMIN_BOOTSTRAP_SECRET` + Firestore lock document `systemConfig/adminBootstrap`, restricted strictly to verified `mohammad1212445@gmail.com`.
  - Supports `SUPER_ADMIN`/`ADMIN` role delegation with `auditLogs` and `systemEvents` recording.
- **`backend/api/admin/overview.ts`**:
  - Aggregates real Firestore collections (`users`, `subscriptions`, `paymentTransactions`, `refundRequests`, `moderationReports`, `aiUsageLogs`, `apiErrorLogs`, `systemEvents`, `globalBroadcasts`, `auditLogs`) across `daily`, `weekly`, and `monthly` ranges, computing active users (`DAU`/`MAU`), JOD revenue totals, conversion rate, AI requests/tokens/estimated cost/latency/paid-vs-free split, daily chart metrics, and real server env configuration flags.
- **`backend/api/admin/actions.ts`**:
  - `setUserStatus`: Updates `accountStatus` (`ACTIVE`, `SUSPENDED`, `BANNED`), `suspendedUntil`, and `banReason`, revokes refresh tokens (`auth.revokeRefreshTokens`) for suspended/banned users, and protects `SUPER_ADMIN` from modification.
  - `verifyPayTabsTransaction`: Re-queries PayTabs server-side (`PAYTABS_SERVER_KEY`) and syncs `paymentTransactions` + `subscriptions`.
  - `reviewRefund`: Approves or rejects `refundRequests` with audit trail and status updates.
  - `togglePostHidden`: Server-side community post hide/restore with audit logging.
  - `broadcastNotification`: Persists to `globalBroadcasts` and fans out notification documents in batches into `users/{uid}/notifications`.
- **`backend/api/shifo.ts`, `backend/api/upload.ts`, `backend/api/scanner/quota.ts`**:
  - Instrumented to log real `aiUsageLogs` and `apiErrorLogs` without blocking primary user operations.
  - Fixed `scanner/quota.ts` to support both `GET` and `POST` quota queries plus `scanToken` refunds.

---

## 3. Android Architecture & UI Implementation (`app/src/main/java/com/example/`)
- **Models (`data/model/AdminModels.kt` & `NawashefModels.kt`)**:
  - Added `AdminRole`, `AccountStatus`, `AdminTimeRange`, `AdminCenterTab`, `AdminOverviewData`, `AdminUserSummary`, `AdminUserDetail`, `SystemHealthSnapshot`, `AiUsageLog`, `ApiErrorLog`, `SystemEventLog`, `RefundRequest`, `GlobalBroadcast`, and `UserAccount` status fields (`accountStatus`, `suspendedUntil`, `banReason`, `adminRole`).
- **Repositories (`data/firebase/NawashefAdminRepository.kt` & `NawashefRepository.kt`)**:
  - `NawashefAdminRepository`: Resolves server claims from `getIdTokenResult()`, calls backend `/api/admin/*` when `BACKEND_BASE_URL` is configured, and performs safe Firestore admin reads/queries within `firestore.rules` permissions when operating offline from Vercel.
  - `NawashefRepository`: Added `resolveAdminRole()`, `submitRefundRequest()`, `recordAiUsageLog()`, and `recordApiErrorLog()`.
- **ViewModel (`ui/NawashefViewModel.kt`)**:
  - Replaced binary admin boolean with `adminRoleState: StateFlow<AdminRole>` (deriving `isAdminState`).
  - Added telemetry instrumentation to `runFavoritesAnalysis`, `analyzeFoodOrLabel`, `analyzeIngredientsFromPhoto`, `matchRecipesFromConfirmedIngredients`, `sendShifoMessage`, and PayTabs failure handlers.
  - Added full Admin Center action methods (`loadAdminCenter`, `searchAdminUsers`, `loadAdminUserDetail`, `updateAdminUserStatus`, `assignAdminUserRole`, `verifyPayTabsTransactionAdmin`, `reviewRefundRequest`, `togglePostHidden`, `sendGlobalBroadcast`, `refreshAdminClaims`, `activateOwnerBootstrap`, `submitRefundRequest`).
- **UI Screens & Gates**:
  - **`AdminCenterScreen.kt` & `AdminCenterTabs.kt`**: Full 6-module bilingual glassmorphic console (`Dashboard` with KPI cards & Compose `Canvas` bar chart, `Users` with search + filters + detail/suspend/ban/role dialogs, `Billing & Subscriptions` with JOD metrics + PayTabs verify + refund review, `Moderation` with reports + posts hide/restore + audit logs, `AI Monitor` with token/cost/latency/error/paid-vs-free breakdown, `System & Broadcast` with live health checks + global broadcast composer + API error/system event logs).
  - **`NawashefApp.kt`**: Wired `ROUTE_ADMIN_CENTER`, RBAC access denial card, and `AccountLockoutGateCard` blocking `SUSPENDED` (while `suspendedUntil` is active) and `BANNED` users before main navigation with reason, expiry timestamp, and sign-out action.
  - **`ProfileScreen.kt` & `SettingsScreen.kt`**: Added `Nawashef Admin Center` entrypoints gated by `adminRole.canAccessAdminCenter`, plus an owner claim helper card (`settings_owner_claim_card`) for `mohammad1212445@gmail.com` when Custom Claims have not yet been refreshed or bootstrapped.
  - **`SubscriptionScreen.kt`**: Added `Request Refund` button on `PAID` billing history items with a glassmorphic `ModalBottomSheet` (`subscription_refund_reason_input`) submitting `refundRequests` to Firestore.

---

## 4. Additional Fixes Delivered
- **Arabic RTL Floating Bottom Pill Alignment (`NextGenNavigation.kt`)**: Removed double RTL inversion (`(tabCount - 1f) - smoothIndicatorPos`) so `Modifier.offset` aligns `floating_pill_indicator` directly over the active tab in both Arabic RTL and English LTR.
- **Onboarding Mascot Removal (`OnboardingVisualSteps.kt`)**: Removed `ShifoMascotOrb` from `ShifoHelperBubbleRow` outside the Shifo chat/FAB surfaces.
- **Build Configuration (`app/build.gradle.kts`)**: Conditional `BACKEND_BASE_URL` default so `Secrets Gradle Plugin` / `.env` values override cleanly without duplicate `BuildConfig` errors.
