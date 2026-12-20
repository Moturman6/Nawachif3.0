# NAWASHEF 3.0 — Final Project Closure, Global Recipe Expansion & Production Release Audit Report

**Copyright:** جميع الحقوق محفوظة لشركة يانسون التقنية — **YANSON Technology Company**  
**Application ID:** `com.aistudio.nawashef.krmxvp`  
**Firebase Project ID:** `gen-lang-client-0571508182`  
**Firestore Named Database:** `ai-studio-android-nawashef-c05866b9-8b45-42db-8c0e-4e908912b7cf`

---

## 1. ملخص ما تم تنفيذه فعلياً (Implemented Deliverables)

1. **إغلاق Backend وقواعد الأمان والمخطط السحابي (Backend, Firestore Rules & Schema):**
   - تحديث `backend/vercel.json` بإضافة مسار `{ "src": "/api/play/verify", "dest": "/api/play/verify.ts" }` ليغطي جميع نقاط النهاية الـ 11 على Vercel، مع تأكيد تغطية المسار في `backend/backend.test.mjs`.
   - تحديث `firestore.rules` و`firebase-blueprint.json` لدعم:
     - حقل `dailyFiberTargetG` الاختياري (15–80 غ) على مستند المستخدم `users/{userId}`.
     - حقل `fiberG` الاختياري (0–150 غ) على `meals` و`savedRecipes`.
     - مجموعتي `/globalCuisines/{cuisineId}` و`/globalRecipes/{recipeId}` بصلاحية قراءة للمستخدمين المسجلين وصلاحية كتابة مقيدة بـ `isOperationalAdmin()` مع تحقق صارم من الحقول.
   - توسيع `firestore.test.js` بالقسم 9 لاختبار صلاحيات `globalCuisines` و`globalRecipes` فعلياً عبر محاكي Firestore.

2. **حماية التغذية والحساسية والصحة (Nutrition & Allergy Safety Hardening):**
   - تحديث `NawashefModels.kt` لإضافة `dailyFiberTargetG` و`fiberG` ووضع حماية القُصّر `< 18` سنة في `NutritionCalculator.DailyTargets` (حد أدنى آمن للسعرات `>= 1600 kcal` عند أهداف خفض الوزن + `isMinorSafeMode` + `safetyAdvisoryAr/En`) مع `healthConditionAdvisory(...)`.
   - عرض هدف الألياف اليومي وتنبيهات السلامة للقُصّر والحالات الصحية المسجلة داخل `HomeHeroAndNutrition.kt` (`EditorialNutritionOverview`).
   - معالجة ثغرة التراجع في فلترة الحساسية داخل `HomeScreen.kt` (`safeRecipeOfDay`, `HomeTwoColumnSuggestionsSection`, `HomeTrendingWeekSection`, `RecipesCatalogModalSheet`) وربط قسم مطابخ العالم `HomeWorldCuisinesSection` بنافذة `CuisineDetailSheet`.
   - تحديث `NawashefRepository.kt` لحفظ `fiberG` عند تسجيل الوجبات وحفظ الوصفات في Firestore.

3. **موسوعة المطابخ العالمية والوصفات ومحرك البحث الذكي (Global Cuisines & Recipes Expansion):**
   - بناء نماذج `GlobalCuisineModels.kt` (`WorldRegion`, `ReliabilityGrade`, `VerificationStatus`, `CookingMethod`, `StructuredIngredient`, `calculateIngredientNutritionTotals`, `GlobalCuisine`, `GlobalRecipeDoc`, `CuisineCoverageItem`, `BulkRecipeImportResult`).
   - إضافة `GlobalCuisinesCatalog.kt` يضم **55 مطبخاً عالمياً مصنفة عبر 6 أقاليم** (14 عربياً، 11 آسيوياً، 13 أوروبياً، 9 في الأمريكتين، 6 أفريقياً، 2 أوقيانوسيا) مع دعم التحديث السحابي `updateDynamicCuisines(...)`.
   - توسيع الوصفات عبر `GlobalRecipeBuilder.kt`، `GlobalRecipesArabCatalog.kt` (14 وصفة عربية)، `GlobalRecipesAsiaEuropeCatalog.kt` (17 وصفة آسيوية وأوروبية)، و`GlobalRecipesAmericasAfricaCatalog.kt` (14 وصفة للأمريكتين وأفريقيا وأوقيانوسيا) بحسابات دقيقة من المكونات المهيكلة.
   - توحيد الكتالوج في `NawashefDiscoveryCatalog.kt` مع دعم `updateRemoteRecipes(...)` وتوسيع `NawashefFoodCatalog.kt` و`GlobalRecipeSearchEngine.kt` (بحث متعدد المعايير يحترم الحساسية الصفرية + استرجاع السياق لـ Shifo + تحليل فجوات تغطية المطابخ + استيراد JSON مجمّع).
   - تطوير واجهة `CuisineDetailSheet.kt` (تفاصيل المطبخ والدولة، التراث، المكونات الأساسية، الفلاتر الآمنة من الحساسية، زر سؤال شيفو) وتحديث `GlobalSmartSearchSheet.kt` و`HomeDashboardSections.kt` (`RecipeDetailsBottomSheet` و`HomeWorldCuisinesSection`).

4. **ربط شيفو ببيانات الكتالوج وإدارة الوصفات للمشرفين (Shifo AI Grounding & Admin Governance):**
   - تحديث `NawashefAiService.kt` في `streamShifoReply` لاسترجاع أفضل 4 وصفات مطابقة وآمنة من الحساسية عبر `GlobalRecipeSearchEngine.retrieveGroundingRecipes(...)` وحقنها في التوجيه مع الإلزام الصارم بوضع علامة `[تقديري]` / `[ESTIMATED]` للأطباق غير المفهرسة.
   - إنشاء `NawashefGlobalCatalogRepository.kt` لمزامنة `/globalCuisines` و`/globalRecipes` مع عمليات CRUD والاعتماد والاستيراد المجمّع الآمن من التكرار.
   - إضافة تبويب `AdminCenterTab.RECIPES` (`role.canManageOperations`) وواجهة `AdminRecipesTab.kt` وربطهما في `AdminModels.kt`، `AdminCenterScreen.kt`، `NawashefViewModel.kt`، و`NawashefApp.kt`.

5. **تعزيز الاختبارات المؤتمتة (Automated Unit & Robolectric Tests):**
   - إضافة `GlobalRecipeExpansionTest.kt` (6 اختبارات Robolectric).
   - توسيع `NutritionCalculatorTest.kt` باختبارين لحماية القُصّر والألياف وتنبيهات الحالات الصحية.

---

## 2. أوامر البناء والاختبار ونتائجها الفعلية (Verified Build & Test Results)

| # | الأمر المنفّذ فعلياً | النتيجة الفعلية | التفاصيل |
|---|---|---|---|
| 1 | `node --test backend/backend.test.mjs` | **PASSED (Exit 0)** | **18 / 18** اختباراً ناجحاً (0 فشل، 413ms) — تشمل تغطية جميع المسارات بما فيها `/api/play/verify`. |
| 2 | `firebase emulators:exec --only firestore "node firestore.test.js"` | **PASSED (Exit 0)** | **12 / 12** اختبار قواعد أمان Firestore ناجحاً عبر محاكي Firestore الحقيقي (18.4s) — تشمل القسم 9 (`globalCuisines & globalRecipes`). |
| 3 | `./gradlew clean testDebugUnitTest assembleDebug` | **PASSED (Exit 0)** | `BUILD SUCCESSFUL in 1m 11s` — **82 / 82** اختباراً ناجحاً (0 فشل، 0 أخطاء، 0 تخطي) عبر 9 مجموعات اختبار (`ExampleRobolectricTest`: 1، `ExampleUnitTest`: 1، `GlobalRecipeExpansionTest`: 6، `NawashefFoodCatalogTest`: 4، `NawashefHelpersTest`: 14، `NawashefRedesignFlowRobolectricTest`: 4، `NawashefUiRobolectricTest`: 42، `NutritionCalculatorTest`: 7، `ScannerAndAdminRemediationTest`: 3). |
| 4 | `compile_applet` | **PASSED** | `Build succeeded - the applet is compiled`. |

---

## 3. حزمة APK الناتجة وبصمتها وتوقيعها (APK Artifact & Signature Verification)

- **مسار APK المحفوظ:** `apk/app-debug.apk`
- **الحجم الفعلي:** `44816562` بايت (~42.74 MB)
- **بصمة SHA-256 (`sha256sum apk/app-debug.apk`):**
  `e0d58354249f8095bf56b19194b3af1ca85bcea70769175d3c54b73c8ba86d9b`
- **التحقق عبر `apksigner` (`/opt/android/sdk/build-tools/36.0.0/apksigner verify --verbose --print-certs apk/app-debug.apk`):**
  - **الحالة:** `Verifies` (Exit code `0`)
  - **APK Signature Scheme:** `v2 = true` (`v1 = false`, `v3 = false`)
  - **Signer #1 DN:** `CN=Android Debug, O=Android, C=US`
  - **Signer #1 Certificate SHA-256:** `bfedc3593d657aee178585f08ca9cc3a9ad383cd96914d409392224e6995b0d9`
  - **خوارزمية المفتاح:** `RSA 2048` (`debug.keystore` محفوظ كما هو دون تعديل أو استبدال، ولم يتم إنشاء أي keystore وهمي).

---

## 4. فحص `BACKEND_BASE_URL` وجاهزية الإطلاق والأسرار الخارجية

### أ. فحص `BACKEND_BASE_URL`
- تم التحقق من جذر المشروع: ملف `.env` غير موجود فعلياً، ويوجد فقط `.env.example` مع سطر معطّل للتوثيق (`# BACKEND_BASE_URL=https://your-nawashef-backend.vercel.app`).
- في `app/build.gradle.kts`، تُقرأ قيمة `BACKEND_BASE_URL` من `.env` أو متغيرات البيئة في النظام/CI، وإلا تُضبط افتراضياً إلى سلسلة فارغة `""` (`BuildConfig.BACKEND_BASE_URL = ""`). لم يتم حقن أي رابط وهمي.

### ب. جاهزية التوقيع لإصدار Play Store (`release`)
- ملف `my-upload-key.jks` غير موجود في الجذر (الموجود فقط `debug.keystore` الأصلي).
- لبناء `assembleRelease` / `bundleRelease` للإنتاج دون أخطاء، يلزم توفير أسرار التوقيع الحقيقية عبر متغيرات البيئة:
  - `KEYSTORE_PATH` (أو وضع `my-upload-key.jks` الحقيقي في الجذر)
  - `STORE_PASSWORD`
  - `KEY_PASSWORD`
  - مع `keyAlias = "upload"` كما هو محدد في `app/build.gradle.kts`.

### ج. جاهزية Firebase
- `app/google-services.json` مضبوط على المشروع `gen-lang-client-0571508182` ويشمل حزمة التطبيق `com.aistudio.nawashef.krmxvp`.
- `firebase.json` و`firestore.rules` و`firebase-blueprint.json` محدثة ومُختبرة ضد المحاكي.
- **المطلوب خارجياً عند النشر:**
  - نشر قواعد الأمان الحية إلى المشروع السحابي عبر `firebase deploy --only firestore:rules`.
  - إضافة بصمة SHA-1 / SHA-256 الخاصة بشهادة Release Upload Key في Firebase Console لعمل Google Sign-In وApp Check على نسخة الإنتاج.

### د. جاهزية Vercel وPayTabs وGoogle Play Billing (الأسرار الخارجية المطلوبة في Vercel)
ملف `backend/vercel.json` جاهز ويربط المسارات الـ 11 كاملة (بما فيها `/api/play/verify`)، لكن التشغيل الإنتاجي الفعلي يتطلب ضبط الأسرار التالية في إعدادات مشروع Vercel (`Environment Variables`):
- **Firebase Admin & Storage:** `FIREBASE_SERVICE_ACCOUNT_JSON`, `FIRESTORE_DATABASE_ID`, `FIREBASE_STORAGE_BUCKET`
- **Admin Bootstrap & RBAC:** `ADMIN_BOOTSTRAP_SECRET`, `ADMIN_ALLOWED_EMAILS`
- **PayTabs:** `PAYTABS_PROFILE_ID`, `PAYTABS_SERVER_KEY`, `PAYTABS_BASE_URL` (مقترح `https://secure-jordan.paytabs.com`), `PAYTABS_CALLBACK_URL`, `PAYTABS_RETURN_URL`, `PUBLIC_BACKEND_URL`
- **Google Play Billing Verification (`backend/api/play/verify.ts`):** `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` (أو مشاركة `FIREBASE_SERVICE_ACCOUNT_JSON` مع منح صلاحية Android Publisher API في Google Play Console)، إضافةً إلى `ANDROID_PACKAGE_NAME` (الافتراضي `com.aistudio.nawashef.krmxvp`).
- **AI Gateway / Rate Limiter:** `AI_GATEWAY_API_KEY` واختيارياً `UPSTASH_REDIS_REST_URL` و`UPSTASH_REDIS_REST_TOKEN`.
- **تطبيق Android (`.env` أو Secrets):** ضبط `BACKEND_BASE_URL` ليشير إلى رابط نشر Vercel الفعلي بعد نشره.
