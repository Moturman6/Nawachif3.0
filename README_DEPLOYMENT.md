# Nawashef 3.0 — Deployment & Required Environment Variables

## Working Out of the Box (Provisioned & Verified)
- **Firebase Authentication**: Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption`).
- **Cloud Firestore (`ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`)**: Hardened zero-trust `firestore.rules` deployed and verified with local emulator tests (`firestore.test.js`).
- **Firebase AI Logic + App Check**: Real multimodal food/label scanning (`ScannerScreen`), Shifo AI streaming assistant (`ShifoScreen`), and grounded Favorites Analysis (`NutritionCalculator` + `NawashefAiService`).
- **Admin Moderation Panel**: Strictly restricted in both client UI and Firestore rules to verified email `mohammad1212445@gmail.com`.

## BLOCKED Until External Deployment & Credentials Are Configured
No mock payments, fake uploads, or hardcoded keys exist anywhere in the Android app. To activate the remaining server-backed features, deploy `/backend` to **Vercel** and set the following environment variables:

### 1. Android Build Secret (in AI Studio Secrets Panel)
- `BACKEND_BASE_URL` = Your deployed Vercel project URL (e.g. `https://nawashef-backend.vercel.app`)

### 2. Vercel Server Environment Variables (`vercel env add`)
- `PUBLIC_BACKEND_URL` = Same deployed Vercel URL
- `FIREBASE_SERVICE_ACCOUNT_JSON` = Full JSON contents of your Firebase Admin SDK private key
- `FIRESTORE_DATABASE_ID` = `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`
- `FIREBASE_STORAGE_BUCKET` = Your Firebase Storage bucket name (enable Firebase Storage in Firebase Console)
- `PAYTABS_PROFILE_ID` = Your PayTabs Jordan merchant profile ID
- `PAYTABS_SERVER_KEY` = Your PayTabs server secret key (server-only, never placed in Android APK)
- `AI_GATEWAY_API_KEY` = Your Vercel AI Gateway key for `openai/gpt-4.1-mini` (`/api/shifo`)
