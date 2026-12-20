# NAWASHEF (`nawachif`) — Security & Privacy Report

## 1. Authentication & Authorization Boundaries
- **Google Identity via Jetpack `CredentialManager`**: All authenticated routes use Firebase Authentication backed by `GetSignInWithGoogleOption`. Anonymous auth (`signInAnonymously()`) is completely absent and disabled.
- **Admin Custom Claims Enforcement (`firestore.rules`, `backend/api/admin/set-claim.ts`)**: Admin privileges are verified strictly via signed Firebase custom claims (`request.auth.token.admin == true || request.auth.token.role == 'admin'`), never via hardcoded email strings in rules.
- **Financial & Account Deletion Lockdown**:
  - `subscriptions/{userId}` and `paymentTransactions/{txId}` disallow all client writes (`allow create, update, delete: if false`). Updates occur exclusively via server Admin SDK after PayTabs raw-body HMAC verification and server-to-server `/payment/query` validation.
  - Client-side deletion of `users/{userId}` is blocked in Firestore rules; account deletion runs through authenticated `/api/account/delete` using Firebase Admin SDK.

---

## 2. Scanner 24-Hour Free Quota & Abuse Prevention
- **Server-Side Quota Ledger (`backend/api/scanner/quota.ts`, `backend/api/_scannerQuota.ts`)**:
  - Enforces 24-hour cooldowns on `scannerUsage/{uid}` using server timestamps, preventing client clock manipulation.
  - Exempts users only after verifying server-written `subscriptions/{uid}` (`status == 'ACTIVE'` and `expiresAt > now`).
  - Supports single-shot quota `refund` keyed by `scanToken` if Gemini inference fails before producing an analysis result, preventing duplicate refunds (`refunded == true` lock).
- **Firestore Client Fallback Hardening (`firestore.rules` L683–721)**:
  - Fallback `create`/`update` requires `request.time` alignment (`lastUsedAt == request.time`, `updatedAt == request.time`), enforces the `duration.value(24, 'h')` cooldown or single-shot 3-minute refund window, and blocks cross-user reads/writes or client deletion.

---

## 3. Data Integrity, Input Validation & Community Safety
- **Atomic Social Counters (`firestore.rules`)**:
  - Community post `likesCount`, `commentsCount`, and `repostsCount` cannot be incremented independently; updates require matching `getAfter(...)` creation of `/reactions/{uid}`, `/comments/{commentId}`, or `/reposts/{uid}` inside an atomic `WriteBatch`.
- **Bounded Lists & Numeric Sanitization**:
  - Profile arrays (`allergies`, `healthConditions`, `favoriteFoods`, `avoidedFoods`, `preferredCuisines`) and recipe lists validate element types, non-empty strings, string length limits, and array bounds across all indices.
  - Onboarding and Profile body metric fields (`age`, `heightCm`, `weightKg`) strip non-numeric characters and normalize Arabic-Indic digits (`٠–٩`) safely in `NawashefHelpers`.
- **Recipe Reviews**: Ratings are strictly validated (`int && rating >= 1 && rating <= 5`), user-scoped (`docId == request.auth.uid`), and non-spoofable.

---

## 4. Media, Health Privacy & Permissions Compliance
- **Zero Broad Storage Permissions**: Photo uploads (`ProfileScreen`, `CommunityScreen`, `ScannerScreen`) exclusively use the system Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), avoiding `READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, and `READ_MEDIA_VIDEO`.
- **Server-Side Image Sanitization (`backend/api/_imageSanitizer.ts`, `backend/api/upload.ts`)**: Validates magic bytes, rejects oversized payloads/dimensions, re-encodes pixels cleanly, and strips all EXIF/GPS/COM metadata before persisting.
- **Health & AI Consent (`allowHealthDataInAi`)**: Defaults strictly to `false` across onboarding, profile creation, and settings; users must explicitly opt in before allergies or health goals are included in Gemini prompts.
- **Android Health Connect Least-Privilege (`AndroidManifest.xml`, `HealthConnectManager.kt`)**: Requests only read permissions for `Steps`, `ActiveCaloriesBurned`, `TotalCaloriesBurned`, and `ExerciseSession`, exposes the required `ACTION_SHOW_PERMISSIONS_RATIONALE` / `VIEW_PERMISSION_USAGE` handlers, and gracefully reports unavailable/ungranted states with zero simulated fallback values.
- **Secrets Management**: API keys and PayTabs/Firebase Admin credentials live exclusively in backend environment variables (documented in `backend/.env.example`, including `PUBLIC_BACKEND_URL`) and AI Studio Secrets; no secrets are hardcoded in Kotlin source or `metadata.json`.
