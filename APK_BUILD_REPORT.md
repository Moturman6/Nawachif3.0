# NAWASHEF 3.0 (`nawachif`) — APK Build & Signing Report

**Build Date:** 2026-12-14  
**Application ID:** `com.aistudio.nawashef.krmxvp`  
**Namespace:** `com.example`

---

## 1. Debug APK Build (`assembleDebug`) — SUCCEEDED
- **Command:** `./gradlew assembleDebug`
- **Status:** `BUILD SUCCESSFUL` (after clean `compile_applet` and `lintDebug` with 0 errors)
- **Source Output:** `app/build/outputs/apk/debug/app-debug.apk`
- **Copied Artifact:** `.build-outputs/app-debug.apk`
- **Exact File Size:** `39,383,321` bytes (~37.56 MB)
- **SHA-256 Checksum:** `de9906c335b91150c152275975371e7a1911eb5c768267cd70179bb396082f6d`

---

## 2. Release APK Build (`assembleRelease`) — CODE/R8/LINT PASSED, PACKAGING BLOCKED BY MISSING KEYSTORE
- **Command:** `./gradlew assembleRelease`
- **Tasks Executed & Passed:**
  - `:app:compileReleaseKotlin` — **PASSED**
  - `:app:optimizeReleaseResources` (R8 / resource shrinking) — **PASSED**
  - `:app:mergeDexRelease` — **PASSED**
  - `:app:lintVitalAnalyzeRelease` & `:app:lintVitalReportRelease` — **PASSED** (0 fatal lint errors)
- **Failure Point (`:app:packageRelease`):**
  ```
  Type 'com.android.build.gradle.tasks.PackageApplication' property
  'signingConfigData$gradle_core.signingConfigData.storeFile' specifies file
  '/app/applet/my-upload-key.jks' which doesn't exist.
  ```
- **Policy Compliance:** Existing `signingConfigs` in `app/build.gradle.kts` (`my-upload-key.jks`) were preserved untouched and no synthetic/dummy release keystore was generated. Providing the production upload keystore at `/app/applet/my-upload-key.jks` (or setting the signing credentials via the secure release pipeline) unblocks `:app:packageRelease` and `bundleRelease`.
