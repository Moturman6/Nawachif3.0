# NAWASHEF 3.0 — Final Security Remediation Report

**Status**: Verified on Firebase Rules Emulator, Deployed to Firebase Rules, Backend Tests & Android Unit/Robolectric Suite Passing  
**Primary Owner / Super Admin**: `mohammad1212445@gmail.com`  
**Firestore Database ID**: `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`  

---

## 1. Firebase Privacy Separation (`firestore.rules` + `firebase-blueprint.json`)
- **Separated Collection `/adminUserSummaries/{userId}`**:
  - Stores strictly non-medical administrative metadata (`userId`, `email`, `displayName`, `accountStatus`, `adminRole`, `subscriptionStatus`, `subscriptionPlan`, `banReason`, `suspendedUntil`, `hasUploadedMedia`, `createdAt`, `updatedAt`).
  - `isValidAdminUserSummary()` explicitly rejects any private health or dietary keys (`age`, `heightCm`, `weightKg`, `gender`, `nutritionGoal`, `detailedGoal`, `activityLevel`, `dailyCalorieTarget`, `allergies`, `healthConditions`, `dietaryStyle`, `favoriteFoods`, `avoidedFoods`, `preferredCuisines`).
  - Access control: `get` allowed for owner, operational admin (`SUPER_ADMIN` / `ADMIN`), or `ANALYST`; `list` allowed for operational admin or `ANALYST`; `update` by operational admins restricted to non-owner targets and limited to `['accountStatus', 'suspendedUntil', 'banReason', 'updatedAt']`; `delete: if false`.
- **Locked Down Private User Profiles (`/users/{userId}`)**:
  - `allow get: if isOwner(userId); allow list: if false;` — removed all `ADMIN`, `ANALYST`, and `SUPER_ADMIN` direct client read/update access to private health attributes, meal logs, weight/height, allergies, and health conditions.
- **Hardened Financial & Rate-Limit Collections**:
  - `/refundRequests/{reqId}`: client `update` strictly limited to `existing().status == 'PENDING' && incoming().status == 'REJECTED'` by an operational admin. Client-side `APPROVED` writes are blocked; PayTabs refund execution is exclusively handled server-side in `backend/api/admin/actions.ts`.
  - `/rateLimits/{bucketId}`: `allow read, write: if false;` (Admin SDK server-only).
- **Rules Deployment**: Executed `deploy_firebase` (`Firestore rules deploy completed`).

---

## 2. Distributed Backend Rate Limiting (`backend/api/_rateLimit.ts`)
- Replaced the volatile in-memory `Map` in `backend/api/_firebaseAdmin.ts` with `enforceDistributedRateLimit()`.
- Uses atomic **Upstash Redis REST** (`INCR` + conditional `PEXPIRE`) when `UPSTASH_REDIS_REST_URL` and `UPSTASH_REDIS_REST_TOKEN` are configured, with transactional **Firestore `rateLimits/{hash}` fallback** using SHA-256 key digests and explicit reset windows.
- Applied across `/api/shifo`, `/api/scanner/quota`, `/api/upload`, `/api/paytabs/create`, `/api/paytabs/verify`, `/api/admin/overview`, `/api/admin/actions`, `/api/admin/set-claim`, and `/api/account/delete`.

---

## 3. Real PayTabs Refund Execution & Financial Integrity (`backend/api/_paytabs.ts`, `backend/api/admin/actions.ts`)
- `reviewRefundRequest` (`APPROVED`):
  - Enforces server-side `PAYTABS_PROFILE_ID` and `PAYTABS_SERVER_KEY` (returns HTTP `503` if unconfigured).
  - Validates refund eligibility via `validateRefundEligibility()` (must be `PENDING`, original transaction must exist, belong to the user, have status `PAID`, currency `JOD`, non-empty `paytabsTranRef`, and `refundAmountJod <= transactionAmountJod`).
  - Acquires an atomic 30-second in-flight transaction lock (`refundProcessingUntilMs`) to prevent concurrent double refunds.
  - Sends a real `tran_type: "refund"` request to PayTabs `/payment/request` and verifies `payment_result.response_status == 'A'` and a non-empty `refundTranRef` via `validatePayTabsRefundResult()`.
  - Only after gateway approval atomically marks `/refundRequests/{id}` as `APPROVED`, `/paymentTransactions/{txId}` as `REFUNDED`, cancels matching active `/subscriptions/{uid}`, syncs `/users/{uid}`, `/adminUserSummaries/{uid}`, `/publicProfiles/{uid}`, and writes an immutable `/auditLogs` entry.
  - Supports idempotent retries cleanly when `status == 'APPROVED'` and `refundTranRef` already exists.
- Android `NawashefAdminRepository.kt`: removed client Firestore fallback for `APPROVED` refunds so approvals strictly invoke the server API.

---

## 4. Scanner Quota & Client Reliability (`app/src/main/java/com/example/data/firebase/NawashefRepository.kt`)
- Added `parseUtcIsoTimestampMillis()` explicitly pinned to `TimeZone.getTimeZone("UTC")` for deterministic cooldown calculation across all device timezones (`minSdk = 24` safe).
- Required non-blank server-issued `scanToken` during free quota reservation and strictly verified `refunded == true` via `isRefundConfirmedInScannerResponse()` before clearing local cooldown state.

---

## 5. Android Build Hardening (`app/build.gradle.kts`, `app/proguard-rules.pro`)
- Enabled `isMinifyEnabled = true` and `isShrinkResources = true` on `buildTypes.release` while keeping `debug` signing/config and `signingConfigs` intact.
- Added R8 keep rules for Kotlin Coroutines, Compose, Firebase AI Logic, App Check, Health Connect, OkHttp, and `org.json`.
- Zero Firebase Admin SDK credentials or PayTabs server keys reside in Android source or resources.
