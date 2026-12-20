# NAWASHEF 3.0 (`nawachif`) — Remaining Issues & Production Deployment Checklist

**Date:** 2026-12-14

The codebase, Admin Center UI, backend RBAC/API endpoints, Firestore security rules, and Debug APK are complete and verified by automated suites. The following **environment/operational items** sit outside the build sandbox and require your live project credentials before production release:

---

## 1. Vercel Serverless Backend Deployment & Runtime Secrets
- `BACKEND_BASE_URL` in the Android build defaults to `""` unless injected via `.env` / AI Studio **Secrets** panel. Until `backend/` is deployed to Vercel and `BACKEND_BASE_URL` is configured:
  - Client-side Admin Center falls back cleanly to authenticated Firestore queries (`source = "FIRESTORE"`) where permitted by `firestore.rules`.
  - Server-only actions—one-time `SUPER_ADMIN` Custom Claim bootstrap (`/api/admin/set-claim`), RBAC role assignments, server token revocation on suspend/ban, PayTabs checkout/verify (`/api/paytabs/*`), image upload (`/api/upload`), server-backed 24h scanner quota (`/api/scanner/quota`), and global notification fan-out (`/api/admin/actions`)—require the live Vercel deployment.
- **Required Vercel Environment Variables:**
  - `FIREBASE_SERVICE_ACCOUNT_JSON`
  - `FIRESTORE_DATABASE_ID` (`ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`)
  - `ADMIN_BOOTSTRAP_SECRET` (high-entropy secret used **once** by `mohammad1212445@gmail.com` via `Settings -> Owner Admin Claim Verification -> Activate Owner` to mint the permanent `SUPER_ADMIN` Firebase Custom Claim)
  - `PAYTABS_PROFILE_ID`, `PAYTABS_SERVER_KEY`, `PAYTABS_CLIENT_KEY` (if used by PayTabs config), `PAYTABS_REGION`
  - `GEMINI_API_KEY` (optional, for `/api/shifo` server fallback)
- Note: Also install `backend/` dependencies (`npm install`) in CI / Vercel deployment (TypeScript SDK packages such as `firebase-admin`, `@vercel/node`, `sharp`, `@google/genai` are resolved during Vercel build; local sandbox `backend.test.mjs` covers the standalone Node/TS security & logic modules).

---

## 2. Production Release Signing Keystore
- `app/build.gradle.kts` configures release signing with `my-upload-key.jks` at the repository root.
- Because `my-upload-key.jks` is not present in the build sandbox, `./gradlew assembleRelease` passed compilation, R8 resource optimization, and `lintVitalRelease`, then failed honestly at `:app:packageRelease`.
- **Action Required:** Place your real Play App Signing upload keystore (`my-upload-key.jks`) and credentials in your release environment before running `./gradlew assembleRelease` or `./gradlew bundleRelease`.

---

## 3. Initial Owner Claim Activation (`mohammad1212445@gmail.com`)
1. Deploy `backend/` to Vercel with `FIREBASE_SERVICE_ACCOUNT_JSON` and `ADMIN_BOOTSTRAP_SECRET`.
2. Set `BACKEND_BASE_URL` in AI Studio **Secrets** panel and rebuild the Android app.
3. Sign in on the device as `mohammad1212445@gmail.com` via Google Sign-In.
4. Open **Settings → Owner Admin Claim Verification → Activate Owner** and enter `ADMIN_BOOTSTRAP_SECRET` (one-time use). Once verified, the app refreshes the Firebase ID token and unlocks the full **Nawashef Admin Center (`SUPER_ADMIN`)** permanently across sessions.
