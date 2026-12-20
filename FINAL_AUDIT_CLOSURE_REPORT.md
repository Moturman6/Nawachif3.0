# تقرير الإغلاق النهائي لمشروع Nawashef 3.0

**تاريخ التدقيق**: 2026-12-15 (التحقق النهائي من نظافة البناء: 2026-12-16 UTC)  
**المعرّف الحزمي (`applicationId`)**: `com.aistudio.nawashef.krmxvp` (`namespace: com.example`)  
**المالك الأساسي (`Super Admin`)**: `mohammad1212445@gmail.com`  
**معرّف قاعدة Firestore**: `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`

---

## 1. ما تم تنفيذه والتحقق منه فعلياً (دون أي تعديل على التطبيق أو التصميم)

1. تم فحص مسارات البناء؛ وعند عدم وجود `app/build/outputs/apk/debug/app-debug.apk` و`apk/app-debug.apk` على القرص، تم تنفيذ الأمر المطلوب حرفياً:
   `./gradlew clean testDebugUnitTest assembleDebug`
   ونجح البناء بالكامل (`BUILD SUCCESSFUL`).
2. تم حفظ نسخة APK في المسارين `apk/app-debug.apk` و`.build-outputs/app-debug.apk` مطابقةً بالبايت والبصمة لملف `app/build/outputs/apk/debug/app-debug.apk`.
3. تم فحص توقيع الملف باستخدام أداة Android `apksigner` الرسمية (`/opt/android/sdk/build-tools/36.0.0/apksigner`).
4. تم تشغيل جميع حزم الاختبارات المتاحة فعلياً (Backend Node Tests، Firestore Rules Emulator، واختبارات Android Unit + Robolectric).
5. تم فحص إعدادات `BACKEND_BASE_URL`، وجاهزية التكاملات الخارجية (Vercel، Firebase، PayTabs)، وحالة مفتاح التوقيع للإصدار النهائي (`my-upload-key.jks`).

---

## 2. تفاصيل APK وبصمة SHA-256 ونتيجة `apksigner`

| البند | القيمة الفعلية المُتحقَّق منها |
| :--- | :--- |
| **مسار الحفظ الرئيسي** | `apk/app-debug.apk` (مطابق لـ `app/build/outputs/apk/debug/app-debug.apk`) |
| **الحجم الفعلي** | `38,023,149` بايت (`36.26 MiB`) |
| **بصمة `SHA-256`** | `15c175d05b59987aac215bc0a43dc411281fd72cecc1927a6bae73b7e9dd0c6e` |
| **أمر التحقق من التوقيع** | `/opt/android/sdk/build-tools/36.0.0/apksigner verify --verbose --print-certs apk/app-debug.apk` |
| **حالة التوقيع** | `Verifies` — Verified using v2 scheme (`APK Signature Scheme v2: true`) |
| **بيانات الشهادة** | `CN=Android Debug, O=Android, C=US` (`RSA 2048-bit`) |
| **بصمة شهادة التوقيع** | `SHA-256: bfedc3593d657aee178585f08ca9cc3a9ad383cd96914d409392224e6995b0d9` / `SHA-1: e79a98973a58b9a454165e5430fc1380406b2003` |

---

## 3. أوامر الاختبار ونتائج التنفيذ الفعلية

| الحزمة | الأمر المُنفَّذ فعلياً | النتيجة | التفاصيل |
| :--- | :--- | :---: | :--- |
| **اختبارات Backend** | `node --experimental-strip-types --test backend/backend.test.mjs` | **نجح `16/16`** | `tests 16, pass 16, fail 0` (فحص الصور، PayTabs HMAC والاسترداد، الحصة اليومية للماسح، Rate Limiting، التحليلات، صحة الخدمات، وRBAC). |
| **اختبارات Firestore Rules** | `firebase emulators:exec --only firestore "FIRESTORE_EMULATOR_HOST=127.0.0.1:8085 node --test firestore.test.js"` | **نجح `12/12`** | `tests 12, pass 12, fail 0` (عزل `/users` عن المشرفين، فصل `/adminUserSummaries`، صلاحيات الأدوار الـ5، منع موافقة الاسترداد من العميل، وقفل `/rateLimits`). |
| **اختبارات وبناء Android** | `./gradlew clean testDebugUnitTest assembleDebug` | **نجح (`BUILD SUCCESSFUL`)** | `64/64` اختبار Unit وRobolectric دون أخطاء أو تجاهل (`ExampleUnitTest: 1`, `ExampleRobolectricTest: 1`, `NawashefFoodCatalogTest: 4`, `NawashefHelpersTest: 14`, `NutritionCalculatorTest: 5`, `NawashefUiRobolectricTest: 36`, `ScannerAndAdminRemediationTest: 3`). |

---

## 4. فحص `BACKEND_BASE_URL` وجاهزية الخدمات والأسرار الخارجية

### أ. إعداد `BACKEND_BASE_URL`
- القيمة المترجمة حالياً داخل `app/build/generated/source/buildConfig/debug/com/example/BuildConfig.java` و`release/.../BuildConfig.java`:
  ```java
  public static final String BACKEND_BASE_URL = "";
  ```
- ملف `.env` غير موجود في مساحة العمل (`DOTENV_ABSENT`) ولا يوجد متغير `BACKEND_BASE_URL` في البيئة؛ لم تُوضع أي قيمة وهمية.

### ب. جاهزية Firebase
- **جاهز على مستوى التطبيق والقواعد**: `app/google-services.json` مضبوط للمشروع `gen-lang-client-0571508182` مع عميل Android للحزمة `com.aistudio.nawashef.krmxvp` وبصمة Debug SHA-1 مطابقة تماماً للشهادة (`e79a98973a58b9a454165e5430fc1380406b2003`)، ومعرّف قاعدة Firestore مضبوط في `firebase_applet_config.xml` و`firebase.json`، وقواعد `firestore.rules` تم التحقق منها في المحاكي (`12/12`).
- **ما يتطلب أسراراً خارجية**: ملف `FIREBASE_SERVICE_ACCOUNT_JSON` و`FIREBASE_STORAGE_BUCKET` و`FIRESTORE_DATABASE_ID` على خادم Vercel لتشغيل وظائف Admin SDK والرفع الآمن وحذف الحساب.

### ج. جاهزية Vercel Backend (`backend/`)
- **جاهز برمجياً**: `backend/vercel.json` يربط جميع المسارات الـ10 (`/api/paytabs/*`, `/api/upload`, `/api/shifo`, `/api/scanner/quota`, `/api/admin/*`, `/api/account/delete`).
- **ما يتطلب أسراراً وإجراءً خارجياً**: لم يتم نشر `backend/` على Vercel من داخل بيئة البناء، ويتطلب إضافة متغيرات `backend/.env.example`:
  - `FIREBASE_SERVICE_ACCOUNT_JSON`, `FIRESTORE_DATABASE_ID`, `FIREBASE_STORAGE_BUCKET`
  - `ADMIN_BOOTSTRAP_SECRET`, `ADMIN_ALLOWED_EMAILS`
  - `AI_GATEWAY_API_KEY`, `PUBLIC_BACKEND_URL`
  - (اختياري) `UPSTASH_REDIS_REST_URL`, `UPSTASH_REDIS_REST_TOKEN` للـ Rate Limiting عبر Redis بدل معاملات Firestore.

### د. جاهزية PayTabs
- **جاهز برمجياً**: منطق إنشاء الدفع، والتحقق عبر الخادم، والتحقق من توقيع HMAC، وتنفيذ الاسترداد في `backend/api/paytabs/*` و`backend/api/admin/actions.ts`، ولا توجد أي مفاتيح سرية لـ PayTabs داخل Android.
- **ما يتطلب أسراراً خارجية**: ضبط `PAYTABS_PROFILE_ID`, `PAYTABS_SERVER_KEY`, `PAYTABS_CALLBACK_URL`, `PAYTABS_RETURN_URL`, `PAYTABS_BASE_URL=https://secure-jordan.paytabs.com` على Vercel، وتعيين `BACKEND_BASE_URL` في تطبيق Android.

---

## 5. ما لم يكتمل وسبب عدم اكتماله

1. **إنتاج نسخة Release APK/AAB موقعة للمتجر**: غير مكتمل بسبب عدم وجود ملف مفتاح التوقيع الأصلي الخاص بالمالك (`my-upload-key.jks`) ومتغيري `STORE_PASSWORD` و`KEY_PASSWORD` في مساحة العمل (مع الالتزام التام بعدم إنشاء Keystore وهمي). يُذكر أن مهام التحضير وتصليص الشيفرة `minifyReleaseWithR8` و`lintVitalRelease` قد تحققت برمجياً بنجاح.
2. **التشغيل الحي لنقاط نهاية Vercel وPayTabs واختبار الدفع الفعلي على جهاز حقيقي**: غير ممكن من داخل بيئة البناء المغلقة لغياب نشر Vercel الحي وأسرار التاجر الحية وعدم تعيين `BACKEND_BASE_URL` بعد (وتعطل الميزات المعتمدة على الخادم مثل دفع/استرداد PayTabs وحذف الحساب الكامل وتعيين Custom Claims حتى يُضبط `BACKEND_BASE_URL`).

---

## 6. خطوات النشر المتبقية للمالك

1. نشر مجلد `backend/` على **Vercel** وإدخال كافة متغيرات البيئة المذكورة في `backend/.env.example`.
2. نسخ رابط Vercel المنشور (HTTPS) وإضافته باسم `BACKEND_BASE_URL` في لوحة **Secrets** (أو `.env` المحلي أثناء البناء) ثم إعادة بناء APK لتفعيله داخل `BuildConfig.BACKEND_BASE_URL`.
3. توفير ملف `my-upload-key.jks` وكلمتي مرور `STORE_PASSWORD` و`KEY_PASSWORD` وتشغيل `./gradlew assembleRelease bundleRelease` لإخراج نسخة النشر الرسمية على Google Play.
4. إضافة بصمة **SHA-1** الخاصة بشهادة Release في Firebase Console (OAuth Android Client للحزمة `com.aistudio.nawashef.krmxvp`) قبل التوزيع على المتجر، ثم اختبار تسجيل الدخول، ترقية Admin Center لحساب `mohammad1212445@gmail.com`، ودورة دفع/استرداد PayTabs على جهاز فعلي.
