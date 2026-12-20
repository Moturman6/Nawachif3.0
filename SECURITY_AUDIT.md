# NAWASHEF 3.0 (`nawachif`) — Security & RBAC Audit Report

**Audit Date:** 2026-12-14  
**Primary Owner (`SUPER_ADMIN`):** `mohammad1212445@gmail.com`

---

## 1. Authentication, Custom Claims & Privilege Escalation Controls
- **Zero Client-Side Email Trust:** Android client code never grants admin authorization based on `firebaseUser.email`. Admin access requires server-issued Firebase Auth Custom Claims (`adminRole` in `['SUPER_ADMIN', 'ADMIN', 'MODERATOR', 'ANALYST']`, or `admin == true`), verified via `tokenResult.claims` on Android, `verifyIdToken()` on Vercel backend, and `request.auth.token` inside `firestore.rules`.
- **Primary Owner Isolation:** `backend/api/_adminRbac.ts` and `backend/api/admin/set-claim.ts` enforce that **only** a verified Google account matching `mohammad1212445@gmail.com` (`email_verified === true`) can ever hold `SUPER_ADMIN` claims.
- **One-Time Bootstrap Lock:** `POST /api/admin/set-claim` checks Firestore document `systemConfig/adminBootstrap`. Once `mohammad1212445@gmail.com` activates the `SUPER_ADMIN` claim with timing-safe `ADMIN_BOOTSTRAP_SECRET` (self-only), the bootstrap path locks permanently (`BOOTSTRAP_ALREADY_CONSUMED`), preventing secret replay or cross-user elevation.
- **Role Hierarchy Protection:** `ADMIN` cannot modify `SUPER_ADMIN` or peer `ADMIN` accounts, cannot assign `SUPER_ADMIN` or `ADMIN`, and cannot override PayTabs/refund operations reserved for authorized handlers.
- **Account Lockout Enforcement:** Suspended/banned users (`accountStatus` = `SUSPENDED` / `BANNED`) have refresh tokens revoked server-side (`revokeRefreshTokens`), are blocked in `firestore.rules` (`isAccountNotRestricted()`), and are intercepted immediately on Android (`AccountLockoutGateCard` in `NawashefApp.kt`).

---

## 2. Firestore Security Rules Hardening (`firestore.rules`)
Live rules were validated against the Firestore Emulator (`firestore.test.js` — **12/12 passing**) and deployed live to Firebase (`ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`):
- **Owner-Only Private Data:** Meals, daily logs, saved recipes, and Shifo messages under `users/{userId}/...` remain strictly readable/writable only by the authenticated owner (`isOwner(userId)`), never exposed to admins on the client.
- **Protected Financial & Privilege Fields on `users/{userId}`:** Clients cannot modify `subscriptionStatus`, `subscriptionPlan`, `accountStatus`, `suspendedUntil`, `banReason`, `adminRole`, `userId`, or `email`. Operations admins (`canManageOperations()`) may only update account moderation fields (`accountStatus`, `suspendedUntil`, `banReason`, `updatedAt`) when target is not `mohammad1212445@gmail.com`, while `users` analytics queries allow read-only inspection for `canViewAnalytics()`.
- **Server-Only Financial Collections:** `subscriptions/{userId}` and `paymentTransactions/{txId}` block all client writes (`allow write: if false`). Analytics admins (`canViewAnalytics()`) have read-only access for dashboard auditing.
- **Refund Requests (`refundRequests/{requestId}`):** Authenticated users can create a `PENDING` refund request strictly for their own existing `PAID` transaction (`get(.../paymentTransactions/$(transactionId)).data.status == 'PAID'`) with bounded reason length; only `canManageOperations()` admins (or server Admin SDK) can transition `status` to `APPROVED` / `REJECTED`.
- **Telemetry & Audit Collections:**
  - `aiUsageLogs/{logId}` & `apiErrorLogs/{logId}`: Clients can create bounded self-attributed telemetry records (`userId == request.auth.uid`, valid field bounds), readable by `canViewAnalytics()` admins, immutable afterwards (`allow update, delete: if false`).
  - `auditLogs/{logId}`, `systemEvents/{eventId}`, `globalBroadcasts/{broadcastId}`, `systemConfig/{docId}`: Client writes disabled (`systemConfig` blocked completely; `auditLogs`/`systemEvents`/`globalBroadcasts` read-only for scoped admins, written via server Admin SDK / verified operations rules).
- **Community & Recipe Reviews:** Resolved the previously reported `PERMISSION_DENIED` on `recipes/{recipeId}/reviews` (`allow read: if isSignedIn();`) while preserving strict owner-only create/delete and `1..5` bounded ratings.

---

## 3. Payment, Upload, AI & Secrets Hygiene
- **PayTabs JOD Integrity:** Checkout initiation (`/api/paytabs/create`), webhook verification (`/api/paytabs/callback` with raw-body HMAC-SHA256 `signature` check via `PAYTABS_SERVER_KEY`), and query verification (`/api/paytabs/verify`) verify exact merchant profile, currency (`JOD`), plan amount (`1.5` / `16`), and `"A"` response status on the server.
- **Upload Sanitization (`backend/api/upload.ts`):** Validates magic bytes, decodes image buffers, strips EXIF/tEXt/COM metadata, enforces maximum dimensions and byte limits, and locks direct client Firebase Storage writes (`storage.rules`).
- **Scanner Quota Anti-Tampering (`backend/api/scanner/quota.ts`):** Tracks 24-hour free cooldown server-side in `scannerUsage/{uid}`, exempts active Premium subscribers, and binds one-shot refunds to `scanToken`.
- **No Hardcoded Secrets:** `.env` is absent/ignored; API keys and secrets (`PAYTABS_SERVER_KEY`, `PAYTABS_PROFILE_ID`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `ADMIN_BOOTSTRAP_SECRET`, `GEMINI_API_KEY`) live only in Vercel / AI Studio server secrets and `BuildConfig` placeholders.
