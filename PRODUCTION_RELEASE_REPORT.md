# NAWASHEF 3.0 — Production Release Report

**Application ID**: `com.aistudio.nawashef.krmxvp`  
**Namespace**: `com.example`  
**Primary Owner**: `mohammad1212445@gmail.com`

---

## 1. Debug APK Artifact & Signature Verification
- **Build Command**: `./gradlew assembleDebug` — **BUILD SUCCESSFUL**
- **Artifact Paths**:
  - `app/build/outputs/apk/debug/app-debug.apk`
  - `.build-outputs/app-debug.apk`
  - `apk/app-debug.apk`
- **File Size**: `38,023,149` bytes (`36.26 MiB`)
- **Artifact SHA-256**: `15c175d05b59987aac215bc0a43dc411281fd72cecc1927a6bae73b7e9dd0c6e`
- **APK Signature Verification** (`/opt/android/sdk/build-tools/36.0.0/apksigner verify --verbose --print-certs apk/app-debug.apk`):
  - **APK Signature Scheme v2**: `true` (Verifies)
  - **Signer #1 DN**: `CN=Android Debug, O=Android, C=US`
  - **Signer Cert SHA-256**: `bfedc3593d657aee178585f08ca9cc3a9ad383cd96914d409392224e6995b0d9`
  - **Signer Cert SHA-1**: `e79a98973a58b9a454165e5430fc1380406b2003`

---

## 2. R8 Release Minification & Vital Lint Verification
- **Command**: `./gradlew :app:minifyReleaseWithR8 :app:lintVitalRelease` — **BUILD SUCCESSFUL**
- Verified ProGuard/R8 code shrinking (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), release Kotlin compilation, and vital release lint pass with zero errors.

---

## 3. Release Packaging (`assembleRelease bundleRelease`) & Transparent Blockers
- **Command**: `./gradlew assembleRelease bundleRelease`
- **Outcome**: All release compilation, R8 minification, resource optimization, and pre-bundle tasks succeeded; packaging failed strictly at `:app:packageRelease` because the owner's release signing keystore does not exist in the build workspace:
  - Missing file: `/app/applet/my-upload-key.jks`
  - Referenced by `app/build.gradle.kts` (`signingConfigs.release`).
- No upload keystore or fake signed release APK/AAB was fabricated.

---

## 4. Production Deployment Prerequisites (Owner Action Required)
1. **Release Signing Keystore**: Place your release upload keystore at `my-upload-key.jks` and configure `STORE_PASSWORD` and `KEY_PASSWORD` in CI/environment secrets before running `./gradlew assembleRelease bundleRelease`.
2. **Vercel Backend Deployment & Environment Variables**:
   - Deploy `/backend` to Vercel (`BACKEND_BASE_URL` / `BuildConfig.BACKEND_BASE_URL`).
   - Configure required secrets on Vercel: `FIREBASE_SERVICE_ACCOUNT_JSON`, `FIRESTORE_DATABASE_ID`, `AI_GATEWAY_API_KEY`, `PAYTABS_PROFILE_ID`, `PAYTABS_SERVER_KEY`, `FIREBASE_STORAGE_BUCKET`, and optionally `UPSTASH_REDIS_REST_URL` + `UPSTASH_REDIS_REST_TOKEN` for Redis-backed distributed rate limiting.
3. **Firebase Rules**: Verified deployed (`deploy_firebase` completed against database `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`).
4. **Device & Live Payment End-to-End Check**: Verify Google Sign-In, Admin Center Bootstrap (`mohammad1212445@gmail.com`), and live PayTabs checkout/refund flows on a physical Android device against the deployed Vercel backend.
