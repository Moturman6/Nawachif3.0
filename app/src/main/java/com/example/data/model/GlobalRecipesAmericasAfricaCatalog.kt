package com.example.data.model

import com.example.R

object GlobalRecipesAmericasAfricaCatalog {
    val recipes: List<DiscoveryRecipe> = listOf(
        // --- AMERICAS ---
        worldRecipe(
            id = "global_us_turkey_sweetpotato",
            cuisineId = "american",
            titleAr = "وعاء ديك رومي أمريكي مع بطاطا حلوة وأفوكادو",
            titleEn = "American Fit Turkey, Sweet Potato & Avocado Bowl",
            nativeName = "Turkey Power Bowl",
            summaryAr = "وجبة رياضية متوازنة عالية البروتين مع كربوهيدرات بطيئة الامتصاص من البطاطا الحلوة.",
            summaryEn = "Lean seasoned ground turkey paired with roasted sweet potato cubes, kale, and fresh avocado.",
            originHistoryAr = "من أشهر أوعية اللياقة الأمريكية المصممة لدعم الاستشفاء العضلي بعد التمرين.",
            originHistoryEn = "Modern US sports-nutrition bowl engineered for clean post-workout glycogen and protein.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 18,
            publishedAtEpochMs = 1796600000000L,
            structuredIngredients = listOf(
                si("لحم ديك رومي مفروم قليل الدهن", "93% lean ground turkey", 145.0, "145 غ", "145g", 215, 36.0, 0.0, 7.5, 0.0),
                si("بطاطا حلوة مشوية", "Roasted cubed sweet potato", 130.0, "3/4 كوب", "3/4 cup", 112, 2.0, 26.0, 0.2, 3.9),
                si("أفوكادو وكرنب كايل", "Fresh avocado & baby kale", 90.0, "ربع حبة + كوب", "1/4 fruit + 1 cup", 92, 2.1, 6.2, 7.4, 4.1)
            ),
            stepsAr = listOf(
                "اشوِ مكعبات البطاطا الحلوة بالفرن 18 دقيقة مع رشة بابريكا.",
                "شوّح لحم الديك الرومي بالكمون والثوم وقدمه مع البطاطا والكرنب والأفوكادو."
            ),
            stepsEn = listOf(
                "Roast paprika-dusted sweet potato cubes at 210°C for 18 minutes.",
                "Brown lean turkey with cumin and garlic; assemble bowl with massaged kale and sliced avocado."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.BAKED, CookingMethod.SAUTEED)
        ),
        worldRecipe(
            id = "global_mx_blackbean_fajita",
            cuisineId = "mexican",
            titleAr = "وعاء فاهيتا مكسيكي بالفاصولياء السوداء والأفوكادو",
            titleEn = "Mexican Chicken Fajita & Black Bean Quinoa Bowl",
            nativeName = "Tazón Fajita",
            summaryAr = "دجاج مشوي بالفلفل الملون والكمون مع الفاصولياء السوداء والبيكو دي غالو الطازج.",
            summaryEn = "Zesty lime-cumin chicken strips, charred bell peppers, black beans, and fresh pico de gallo.",
            originHistoryAr = "يمزج خيرات المكسيك من الفاصولياء والأفوكادو والليمون في وجبة خفيفة مشبعة.",
            originHistoryEn = "Combines classic Mexican black beans, lime, chili, and avocado with high-protein chicken.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 12,
            publishedAtEpochMs = 1796599000000L,
            structuredIngredients = listOf(
                si("شرائح دجاج متبلة بالكمون والليمون", "Lime-cumin chicken strips", 140.0, "140 غ", "140g", 220, 40.0, 0.5, 4.6, 0.2),
                si("فاصولياء سوداء مطبوخة", "Steamed black beans", 90.0, "نصف كوب", "1/2 cup", 114, 7.6, 20.4, 0.5, 7.5),
                si("فلفل ملون مشوي وطماطم كزبرة", "Charred peppers & pico de gallo", 120.0, "كوب", "1 cup", 34, 1.4, 7.2, 0.2, 2.5),
                si("أفوكادو طازج", "Sliced avocado", 40.0, "ربع حبة", "1/4 avocado", 64, 0.8, 3.4, 5.9, 2.7)
            ),
            stepsAr = listOf(
                "شوّح الدجاج والفلفل الملون والكمون في مقلاة ساخنة 9 دقائق.",
                "قدمه مع الفاصولياء السوداء الساخنة والأفوكادو وعصرة ليمون وكزبرة."
            ),
            stepsEn = listOf(
                "Sear cumin-lime chicken and sliced bell peppers in a hot skillet 9 minutes.",
                "Assemble with warm black beans, fresh tomato-cilantro pico, and sliced avocado."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.SAUTEED)
        ),
        worldRecipe(
            id = "global_ca_wildrice_salmon",
            cuisineId = "canadian",
            titleAr = "سلمون كندي بالأرز البري والتوت الأزرق",
            titleEn = "Canadian Atlantic Salmon & Wild Rice Pilaf",
            nativeName = "Wild Rice & Salmon",
            summaryAr = "مزيج كندي أصيل يجمع السلمون مع الأرز البري الغني بالألياف والتوت البري.",
            summaryEn = "Pan-seared Atlantic salmon served over toasted northern wild rice and antioxidant berries.",
            originHistoryAr = "يعكس المطبخ الكندي الأصيل باستخدام الأرز البري المحصود طبيعياً من البحيرات الشمالية.",
            originHistoryEn = "Celebrates indigenous northern wild rice alongside omega-3 cold-water Atlantic salmon.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 20,
            publishedAtEpochMs = 1796598000000L,
            structuredIngredients = listOf(
                si("فيليه سلمون أطلسي", "Atlantic salmon fillet", 145.0, "145 غ", "145g", 270, 33.0, 0.0, 14.5, 0.0),
                si("أرز بري كندي مطبوخ", "Cooked northern wild rice", 120.0, "2/3 كوب", "2/3 cup", 122, 4.8, 25.5, 0.4, 2.2),
                si("سبانخ وتوت أزرق وبذور", "Baby spinach & wild blueberries", 85.0, "كوب", "1 cup", 40, 1.5, 8.6, 0.3, 2.4)
            ),
            stepsAr = listOf(
                "اطهُ الأرز البري في مرق خفيف حتى تتفتح الحبوب (20 دقيقة).",
                "اشوِ السلمون 4 دقائق لكل جانب وقدمه مع السبانخ وحبات التوت الأزرق."
            ),
            stepsEn = listOf(
                "Simmer northern wild rice until tender and split (~20 minutes).",
                "Pan-sear salmon 4 minutes per side and plate over spinach, wild rice, and fresh blueberries."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Omega-3"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.BOILED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_br_acai_protein",
            cuisineId = "brazilian",
            titleAr = "وعاء آساي برازيلي طبيعي بدون سكر بالزبادي وبذور الشيا",
            titleEn = "Brazilian Unsweetened Açaí & Greek Yogurt Bowl",
            nativeName = "Tigela de Açaí Fit",
            summaryAr = "توت الآساي الأمازوني الغني بمضادات الأكسدة مع البروتين والفواكه الاستوائية.",
            summaryEn = "Antioxidant Amazonian açaí blended thick with strained yogurt, chia seeds, and sliced berries.",
            originHistoryAr = "غذاء تقليدي من حوض الأمازون يتحول لوجبة طاقة منعشة دون سكريات مضافة.",
            originHistoryEn = "Pure unsweetened Amazonian superfood bowl balanced with protein to prevent sugar spikes.",
            category = FoodCategoryFilter.DESSERTS,
            prepMinutes = 6,
            cookMinutes = 0,
            publishedAtEpochMs = 1796597000000L,
            structuredIngredients = listOf(
                si("بيوريه آساي طبيعي غير محلى", "Unsweetened pure açaí puree", 100.0, "عبوة 100 غ", "100g pack", 70, 1.5, 4.0, 5.0, 3.0),
                si("زبادي يوناني مصفى", "Greek yogurt", 120.0, "نصف كوب", "1/2 cup", 96, 12.8, 4.9, 2.4, 0.0),
                si("موز وتوت وفراولة وبذور شيا", "Banana, berries & chia seeds", 105.0, "3/4 كوب + ملعقة", "3/4 cup + 1 tbsp", 112, 3.0, 21.0, 3.4, 5.8)
            ),
            stepsAr = listOf(
                "اخفق بيوريه الآساي المجمد مع نصف الموزة والزبادي اليوناني حتى يصبح كريمياً.",
                "اسكبه في وعاء وزينه بالفراولة وبذور الشيا."
            ),
            stepsEn = listOf(
                "Blend frozen unsweetened açaí with Greek yogurt and half a banana until thick.",
                "Pour into a chilled bowl and top with berries and chia seeds."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Gluten-Free", "Vegetarian", "No-Cook"),
            cookingMethods = listOf(CookingMethod.RAW_FRESH),
            imageResId = R.drawable.food_berry_parfait_1796849255564
        ),
        worldRecipe(
            id = "global_ar_chimichurri_steak",
            cuisineId = "argentine",
            titleAr = "شريحة لحم أرجنتينية مشوية مع صلصة التشيميشوري",
            titleEn = "Argentine Grilled Lean Steak & Herb Chimichurri",
            nativeName = "Bife con Chimichurri",
            summaryAr = "لحم صافي مشوي مع صلصة البقدونس والأوريغانو والثوم والخل الغنية بمضادات الأكسدة.",
            summaryEn = "Charred lean sirloin sliced with bright parsley-oregano-garlic chimichurri and roasted greens.",
            originHistoryAr = "تغني صلصة التشيميشوري الأرجنتينية عن الزبدة والصلصات الدسمة بوفرة الأعشاب.",
            originHistoryEn = "Pampas grilling icon pairing lean sirloin with vinegar-herb chimichurri.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 10,
            publishedAtEpochMs = 1796596000000L,
            structuredIngredients = listOf(
                si("شريحة سيرلوين صافية", "Lean beef sirloin", 145.0, "145 غ", "145g", 242, 39.5, 0.0, 8.2, 0.0),
                si("صلصة تشيميشوري بالبقدونس والزيت", "Parsley-oregano chimichurri", 25.0, "ملعقتان", "2 tbsp", 74, 0.4, 1.2, 7.6, 0.4),
                si("فلفل مشوي وبروكلي", "Charred peppers & broccoli", 130.0, "كوب", "1 cup", 44, 3.2, 8.5, 0.4, 3.2)
            ),
            stepsAr = listOf(
                "اشوِ شريحة اللحم المتبلة بالملح والفلفل 4 دقائق لكل جانب ثم اتركها ترتاح.",
                "وزع صلصة التشيميشوري الطازجة وقدّمها مع الخضار المشوية."
            ),
            stepsEn = listOf(
                "Sear lean sirloin 4 minutes per side on a hot grill pan and rest 5 minutes.",
                "Spoon fresh parsley-oregano chimichurri over sliced beef alongside charred veggies."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Low Carb"),
            cookingMethods = listOf(CookingMethod.GRILLED)
        ),
        worldRecipe(
            id = "global_pe_quinoa_ceviche",
            cuisineId = "peruvian",
            titleAr = "طبق بيروفي بالسمك الحمضي والكينوا والبطاطا الحلوة",
            titleEn = "Peruvian Citrus Sea Bass, Quinoa & Sweet Potato",
            nativeName = "Pescado a la Limeña",
            summaryAr = "مزيج بيروفي منعش من السمك المتبل بالليمون والزنجبيل مع كينوا الأنديز.",
            summaryEn = "Zesty lime-ginger white fish served alongside Andean quinoa, sweet potato, and cilantro.",
            originHistoryAr = "يحتفي بالمكونين البيروفيين الأشهر: الكينوا الجبلية والمأكولات البحرية الساحلية.",
            originHistoryEn = "Celebrates Peru's superfood pairing of coastal Pacific fish and heirloom Andean quinoa.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 14,
            publishedAtEpochMs = 1796595000000L,
            structuredIngredients = listOf(
                si("فيليه سمك قاروص بالليمون", "Lime-seared sea bass", 150.0, "150 غ", "150g", 188, 35.0, 0.0, 4.4, 0.0),
                si("كينوا الأنديز مطبوخة", "Cooked Andean quinoa", 105.0, "نصف كوب + ملعقة", "2/3 cup", 126, 4.6, 22.3, 2.0, 2.9),
                si("بطاطا حلوة مسلوقة وذرة", "Steamed sweet potato & corn", 95.0, "نصف كوب", "1/2 cup", 86, 2.0, 19.8, 0.4, 2.6)
            ),
            stepsAr = listOf(
                "تبل السمك بعصير الليمون والزنجبيل والكزبرة واشوه سريعاً 8 دقائق.",
                "قدمه مع الكينوا وشرائح البطاطا الحلوة وحبوب الذرة."
            ),
            stepsEn = listOf(
                "Sear sea bass rubbed with lime zest, ginger, and cumin for 4 minutes per side.",
                "Plate alongside warm Andean quinoa, sweet potato medallions, and sweet corn."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.STEAMED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_co_ajiaco_soup",
            cuisineId = "colombian",
            titleAr = "حساء أياكو كولومبي خفيف بالدجاج والذرة والأفوكادو",
            titleEn = "Colombian Herb Chicken & Sweet Corn Ajiaco",
            nativeName = "Ajiaco Ligero",
            summaryAr = "شوربة دجاج وأعشاب دافئة مع الذرة وشرائح الأفوكادو الكولومبية.",
            summaryEn = "Fragrant Bogotá chicken soup simmered with sweet corn, herbs, and fresh avocado slices.",
            originHistoryAr = "طبق بوغوتا الكلاسيكي الذي يجمع الدفء والفيتامينات في وجبة غداء متوازنة.",
            originHistoryEn = "Bogotá highland classic offering comforting chicken protein and creamy avocado fats.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 20,
            publishedAtEpochMs = 1796594000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مفتت", "Shredded poached chicken", 130.0, "130 غ", "130g", 204, 37.5, 0.0, 4.3, 0.0),
                si("ذرة حلوة وبطاطا صغيرة", "Sweet corn & baby potato", 140.0, "كوب", "1 cup", 118, 3.6, 26.2, 0.8, 3.2),
                si("أفوكادو وكزبرة", "Sliced avocado & cilantro", 45.0, "ربع حبة", "1/4 avocado", 72, 0.9, 3.8, 6.6, 3.0)
            ),
            stepsAr = listOf(
                "اسلق الدجاج مع الذرة والبطاطا والكزبرة والأوريغانو 18 دقيقة.",
                "فتت الدجاج وأعده للحساء وقدمه مع شرائح الأفوكادو."
            ),
            stepsEn = listOf(
                "Simmer chicken breast, sweet corn rounds, baby potatoes, and cilantro 18 minutes.",
                "Shred chicken into the bowl and garnish with fresh avocado slices."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.BOILED)
        ),
        worldRecipe(
            id = "global_jm_jerk_mango",
            cuisineId = "caribbean",
            titleAr = "دجاج جيرك كاريبي مشوي مع سالسا المانجو والكزبرة",
            titleEn = "Caribbean Jerk Grilled Chicken & Fresh Mango Salsa",
            nativeName = "Jerk Chicken & Mango",
            summaryAr = "دجاج مشوي بالزعتر والبهار الحلو والقرفة مع سالسا مانجو وفلفل منعشة.",
            summaryEn = "Allspice and thyme-rubbed grilled chicken breast balanced by bright diced mango salsa.",
            originHistoryAr = "تمزج تقنية الجيرك الكاريبية التوابل الدافئة مع الفواكه الاستوائية لهضم خفيف.",
            originHistoryEn = "Island grilling craft tempering warm allspice heat with refreshing tropical fruit salsa.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 12,
            publishedAtEpochMs = 1796593000000L,
            structuredIngredients = listOf(
                si("صدر دجاج بتتبيلة الجيرك", "Jerk-spiced chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 1.0, 4.8, 0.2),
                si("مانجو طازجة وفلفل وكزبرة", "Diced mango, bell pepper & cilantro", 120.0, "3/4 كوب", "3/4 cup", 64, 1.0, 15.8, 0.4, 2.2),
                si("فاصولياء حمراء وأرز بني", "Red beans & brown rice", 95.0, "نصف كوب", "1/2 cup", 124, 5.2, 23.8, 0.8, 4.1)
            ),
            stepsAr = listOf(
                "تبل الدجاج بالبهار الحلو والزعتر والثوم والليمون واشوه 6 دقائق لكل جانب.",
                "اخلط مكعبات المانجو والفلفل والكزبرة والليمون وقدّمها على الوجه."
            ),
            stepsEn = listOf(
                "Season chicken with allspice, thyme, garlic, and lime; grill 6 minutes per side.",
                "Top with chilled diced mango-cilantro salsa beside rice and beans."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.GRILLED)
        ),
        // --- AFRICAN ---
        worldRecipe(
            id = "global_et_misir_wat",
            cuisineId = "ethiopian",
            titleAr = "يخنة العدس الإثيوبي ميسير وات بالبربري والسبانخ",
            titleEn = "Ethiopian Berbere Red Lentils (Misir Wat) & Greens",
            nativeName = "ምስር ወጥ",
            summaryAr = "طبق نباتي غني بالحديد والبروتين من العدس الأحمر والتوابل الإثيوبية الدافئة.",
            summaryEn = "Spiced Ethiopian red lentil stew simmered with garlic, ginger, berbere, and sautéed greens.",
            originHistoryAr = "من أهم أطباق المطبخ الإثيوبي الغني بالحديد والألياف والبهارات العطرية.",
            originHistoryEn = "Beloved Addis Ababa plant-protein staple infused with aromatic berbere spices.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 20,
            publishedAtEpochMs = 1796592000000L,
            structuredIngredients = listOf(
                si("عدس أحمر مطبوخ", "Simmered red lentils", 180.0, "كوب مطبوخ", "1 cup", 208, 16.2, 36.0, 0.7, 9.0),
                si("سبانخ وكرنب مفروم", "Collard greens & spinach", 120.0, "كوب ونصف", "1.5 cups", 34, 3.2, 5.4, 0.5, 3.6),
                si("طماطم وبصل وزيت زيتون", "Tomato, ginger, garlic & olive oil", 80.0, "نصف كوب + ملعقة صغيرة", "1/2 cup + 1 tsp", 68, 1.1, 6.2, 4.7, 1.4)
            ),
            stepsAr = listOf(
                "شوّح البصل والزنجبيل مع ملعقة صغيرة بهارات البربري والطماطم.",
                "أضف العدس الأحمر والماء واطهه 18 دقيقة وقدمه مع السبانخ المطهوة."
            ),
            stepsEn = listOf(
                "Sauté diced onion, ginger, garlic, and berbere spice mix with tomato paste.",
                "Simmer red lentils in water for 18 minutes until velvety; serve with sautéed greens."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Vegan", "Gluten-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED)
        ),
        worldRecipe(
            id = "global_ng_jollof_chicken",
            cuisineId = "nigerian",
            titleAr = "أرز جولوف نيجيري صحي بالبني والدجاج المشوي",
            titleEn = "Nigerian Light Brown-Rice Jollof & Herb Chicken",
            nativeName = "Jollof Rice",
            summaryAr = "أرز بني مطهو بصلصة الفلفل الأحمر المشوي والطماطم مع صدر دجاج بالزعتر.",
            summaryEn = "Smoky roasted red-pepper and tomato-simmered brown rice served with thyme-grilled chicken.",
            originHistoryAr = "أيقونة غرب أفريقيا الاحتفالية، مطهوة هنا بالأرز البني وزيت مقنن.",
            originHistoryEn = "West African pride prepared with whole brown rice and roasted pepper purée for extra fiber.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 22,
            publishedAtEpochMs = 1796591000000L,
            structuredIngredients = listOf(
                si("صدر دجاج بالزعتر والزنجبيل", "Thyme-ginger grilled chicken", 140.0, "140 غ", "140g", 220, 40.0, 0.0, 4.6, 0.0),
                si("أرز جولوف بني بصلصة الفلفل", "Brown rice in roasted tomato-pepper", 145.0, "3/4 كوب", "3/4 cup", 162, 3.8, 33.0, 1.8, 3.1),
                si("طماطم وفلفل رومي أحمر", "Tomato & red bell pepper base", 70.0, "ثلث كوب", "1/3 cup", 22, 0.8, 4.8, 0.2, 1.4)
            ),
            stepsAr = listOf(
                "اخلط الطماطم والفلفل المشوي والبصل واطهها حتى تتكثف ثم أضف الأرز البني والزعتر.",
                "قدمه ساخناً بجانب شرائح الدجاج المشوي."
            ),
            stepsEn = listOf(
                "Reduce blended tomato and red bell pepper base, then simmer brown rice with thyme until fluffy.",
                "Slice thyme-grilled chicken over top."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.SLOW_COOKED)
        ),
        worldRecipe(
            id = "global_za_chakalaka_beef",
            cuisineId = "south_african",
            titleAr = "تشاكالاكا جنوب أفريقية مع مشوي اللحم الصافي",
            titleEn = "South African Spicy Bean Chakalaka & Lean Beef",
            nativeName = "Chakalaka",
            summaryAr = "توليفة ملونة من الفاصولياء والجزر والفلفل بالكاري مع شرائح اللحم المشوي.",
            summaryEn = "Curried carrot, pepper, and bean Chakalaka relish paired with flame-grilled lean beef.",
            originHistoryAr = "طبق جنوب أفريقي حيوي ابتكر ليزيد القيمة الغذائية للأطباق المشوية.",
            originHistoryEn = "Johannesburg vegetable-bean relish bringing crunch, fiber, and warm curry aroma to grills.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 14,
            publishedAtEpochMs = 1796590000000L,
            structuredIngredients = listOf(
                si("شرائح لحم صافي مشوي", "Grilled lean beef strips", 130.0, "130 غ", "130g", 216, 35.0, 0.0, 7.2, 0.0),
                si("فاصولياء بيضاء وجزر وفلفل بالكاري", "Bean, carrot & pepper chakalaka", 145.0, "3/4 كوب", "3/4 cup", 128, 7.2, 23.0, 1.1, 6.2),
                si("زيت زيتون", "Olive oil", 4.0, "ملعقة صغيرة", "1 tsp", 35, 0.0, 0.0, 4.0, 0.0)
            ),
            stepsAr = listOf(
                "شوّح الجزر المبشور والفلفل مع بودرة الكاري والزنجبيل 5 دقائق ثم أضف الفاصولياء.",
                "قدّم التشاكالاكا الدافئة بجانب شرائح اللحم المشوي."
            ),
            stepsEn = listOf(
                "Sauté grated carrots and bell pepper with mild curry spice 5 minutes; fold in white beans.",
                "Serve warm Chakalaka beside sliced grilled beef."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.SAUTEED)
        ),
        worldRecipe(
            id = "global_sn_yassa_fish",
            cuisineId = "senegalese",
            titleAr = "سمك ياسا سنغالي بالليمون والبصل المكرمل",
            titleEn = "Senegalese Citrus-Onion Yassa Fish Bowl",
            nativeName = "Poisson Yassa",
            summaryAr = "سمك متبل بعصير الليمون والخردل الفرنسي وبصل مكرمل خفيف فوق أرز بني.",
            summaryEn = "Atlantic fish braised in caramelized onion, bright lemon juice, and Dijon mustard sauce.",
            originHistoryAr = "من أشهر أطباق داكار ويستمد مذاقه الفريد من وفرة البصل المكرمل والحمضيات.",
            originHistoryEn = "Casamance and Dakar signature dish achieving deep savoriness from lemon and sweet onions.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 12,
            cookMinutes = 16,
            publishedAtEpochMs = 1796589000000L,
            structuredIngredients = listOf(
                si("فيليه سمك أطلسي", "Atlantic fish fillet", 155.0, "155 غ", "155g", 205, 34.5, 0.0, 6.4, 0.0),
                si("بصل مكرمل بالليمون والخردل", "Lemon-mustard caramelized onions", 110.0, "3/4 كوب", "3/4 cup", 62, 1.5, 11.2, 1.4, 1.9),
                si("أرز بني مطبوخ", "Steamed brown rice", 95.0, "نصف كوب", "1/2 cup", 116, 2.6, 24.5, 0.9, 1.8)
            ),
            stepsAr = listOf(
                "شوح شرائح البصل حتى تتحول للون الذهبي ثم أضف عصير الليمون وملعقة خردل ديجون.",
                "اشوِ السمك وأغمره بصلصة البصل والليمون 5 دقائق وقدمه مع الأرز."
            ),
            stepsEn = listOf(
                "Caramelize sliced onions slowly with thyme, then stir in fresh lemon juice and Dijon mustard.",
                "Sear fish fillet and simmer gently in the citrus-onion sauce 5 minutes before serving."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.SLOW_COOKED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        // --- OCEANIA ---
        worldRecipe(
            id = "global_au_avocado_dukkah",
            cuisineId = "australian",
            titleAr = "توست أسترالي بالأفوكادو والبيض والدقة المصرية",
            titleEn = "Australian Café Smashed Avocado, Eggs & Dukkah",
            nativeName = "Aussie Avo Smash",
            summaryAr = "فطور مقاهي سيدني وملبورن الشهير: أفوكادو بالليمون وبيض مسلوق وبذور الدقة.",
            summaryEn = "Toasted sourdough topped with lemon-smashed avocado, two poached eggs, and toasted dukkah seeds.",
            originHistoryAr = "انطلق فطور الأفوكادو الأسترالي من ملبورن وسيدني ليصبح أيقونة عالمية للإفطار المغذي.",
            originHistoryEn = "Melbourne & Sydney brunch icon elevating whole-grain toast with healthy fats and eggs.",
            category = FoodCategoryFilter.BREAKFAST,
            prepMinutes = 8,
            cookMinutes = 4,
            publishedAtEpochMs = 1796588000000L,
            structuredIngredients = listOf(
                si("بيض مسلوق أو بوشيه", "Poached eggs", 110.0, "بيضتان", "2 eggs", 144, 12.6, 0.8, 10.0, 0.0),
                si("أفوكادو مهروس بالليمون", "Smashed avocado & lemon", 65.0, "نصف حبة", "1/2 avocado", 104, 1.3, 5.5, 9.5, 4.3),
                si("خبز ساوردو حبة كاملة", "Whole-grain sourdough slice", 50.0, "شريحة", "1 slice", 120, 4.8, 22.8, 0.9, 2.8),
                si("بذور دقة بالسمسم والكزبرة", "Seed & sesame dukkah", 10.0, "ملعقة صغيرة", "1 tsp", 45, 1.5, 1.5, 3.8, 0.9)
            ),
            stepsAr = listOf(
                "اهرس الأفوكادو مع عصير الليمون ورشة ملح بحري وافرده على التوست المحمص.",
                "ضع البيض فوقه ورش بذور الدقة والسمسم والجرجير."
            ),
            stepsEn = listOf(
                "Mash ripe avocado with fresh lemon juice over toasted sourdough.",
                "Top with two poached eggs and a crunch of toasted sesame-coriander dukkah."
            ),
            allergens = listOf("Eggs", "Wheat/Gluten", "Sesame"),
            dietaryTags = listOf("Vegetarian", "High Fiber", "Quick"),
            cookingMethods = listOf(CookingMethod.BOILED, CookingMethod.RAW_FRESH),
            imageResId = R.drawable.food_avocado_labneh_1796849255502
        ),
        worldRecipe(
            id = "global_nz_king_salmon_kumara",
            cuisineId = "new_zealand",
            titleAr = "سلمون نيوزيلندي مع البطاطا الحلوة كومارا والكيوي",
            titleEn = "New Zealand King Salmon & Roasted Kumara Bowl",
            nativeName = "Salmon & Kumara",
            summaryAr = "سلمون المحيط الهادئ مع بطاطا كومارا المشوية وسلطة الكيوي والسبانخ المنعشة.",
            summaryEn = "Glazed king salmon paired with golden roasted kumara sweet potato, spinach, and fresh kiwi.",
            originHistoryAr = "يمزج بين مكونات أوتياروا النقية الغنية بأوميغا 3 وفيتامين C.",
            originHistoryEn = "Highlights Aotearoa's clean coastal ingredients—king salmon, golden kumara, and tangy kiwi.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 16,
            publishedAtEpochMs = 1796587000000L,
            structuredIngredients = listOf(
                si("فيليه سلمون نيوزيلندي", "New Zealand king salmon", 145.0, "145 غ", "145g", 275, 33.0, 0.0, 15.0, 0.0),
                si("بطاطا حلوة كومارا مشوية", "Roasted kumara sweet potato", 120.0, "3/4 كوب", "3/4 cup", 104, 1.9, 24.0, 0.2, 3.6),
                si("كيوي طازج وسبانخ وبذور يقطين", "Sliced kiwi, spinach & pumpkin seeds", 95.0, "حبة كيوي + كوب سبانخ", "1 kiwi + 1 cup spinach", 68, 2.8, 12.0, 2.0, 3.4)
            ),
            stepsAr = listOf(
                "اشوِ مكعبات بطاطا كومارا والسلمون بالفرن 15 دقيقة.",
                "قدمهما مع السبانخ الطازجة وشرائح الكيوي وبذور اليقطين."
            ),
            stepsEn = listOf(
                "Roast kumara wedges and seasoned king salmon fillet in a single sheet pan for 15 minutes.",
                "Toss baby spinach with fresh kiwi slices and pumpkin seeds on the side."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Omega-3"),
            cookingMethods = listOf(CookingMethod.BAKED),
            imageResId = R.drawable.img_recipe_salmon
        )
    )
}
