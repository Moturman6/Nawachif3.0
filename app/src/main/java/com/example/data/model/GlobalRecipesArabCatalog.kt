package com.example.data.model

import com.example.R

object GlobalRecipesArabCatalog {
    val recipes: List<DiscoveryRecipe> = listOf(
        worldRecipe(
            id = "global_jo_freekeh_chicken",
            cuisineId = "jordanian",
            titleAr = "فريكة أردنية خضراء مع دجاج مشوي بالزعتر",
            titleEn = "Jordanian Roasted Freekeh & Wild Za'atar Chicken",
            nativeName = "فريكة بالدجاج",
            summaryAr = "حبوب القمح الأخضر المحمصة غنية بالألياف مع صدر دجاج مشوي بتوابل الهيل والزعتر.",
            summaryEn = "Smoky roasted green wheat topped with cardamom-za'atar grilled chicken breast and toasted pine nuts.",
            originHistoryAr = "طبق شامي وأردني عريق يعتمد على القمح المحصود مبكراً والمحمص على الحطب لرفع الألياف والبروتين.",
            originHistoryEn = "Heritage Levantine grain dish harvesting young roasted green wheat for high mineral and fiber density.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 22,
            publishedAtEpochMs = 1796634000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مشوي", "Grilled chicken breast", 150.0, "150 غ", "150g", 235, 43.0, 0.0, 5.0, 0.0),
                si("فريكة خضراء مطبوخة", "Cooked roasted freekeh", 140.0, "3/4 كوب مطبوخ", "3/4 cup cooked", 168, 6.2, 33.0, 1.2, 5.8),
                si("زيت زيتون بكر وهيل", "Extra-virgin olive oil & spices", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0),
                si("بقدونس وصنوبر محمص", "Fresh parsley & pine nuts", 12.0, "ملعقة كبيرة", "1 tbsp", 34, 0.9, 1.0, 3.0, 0.5)
            ),
            stepsAr = listOf(
                "اغسل الفريكة جيداً واطهها في مرق خفيف مع حبة هيل وورق غار 18 دقيقة.",
                "تبل صدر الدجاج بالزعتر البري والليمون واشوه 6 دقائق لكل جانب وقدمه فوق الفريكة."
            ),
            stepsEn = listOf(
                "Simmer rinsed freekeh in light herb broth with cardamom and bay leaf for 18 minutes.",
                "Grill za'atar-lemon chicken breast 6 minutes per side and slice over warm freekeh."
            ),
            allergens = listOf("Wheat/Gluten", "Tree Nuts"),
            dietaryTags = listOf("High Protein", "High Fiber", "Halal"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.BOILED),
            toolsAr = listOf("قدر ستانلس", "شواية أو مقلاة مضلعة"),
            toolsEn = listOf("Saucepan", "Grill pan"),
            glutenFreeOptionAr = "استبدل الفريكة بالكينوا الثلاثية للحصول على وصفة خالية من الغلوتين.",
            glutenFreeOptionEn = "Swap freekeh for tri-color quinoa for a 100% gluten-free bowl.",
            veganOptionAr = "استبدل الدجاج بـ 160 غ حمص محمص بالكمون.",
            veganOptionEn = "Replace chicken with 160g cumin-roasted chickpeas.",
            imageResId = R.drawable.food_grilled_bowl_1796849263737
        ),
        worldRecipe(
            id = "global_ps_msakhan_fit",
            cuisineId = "palestinian",
            titleAr = "لفائف مسخن فلسطيني صحي بالسماق والخبز الأسمر",
            titleEn = "Palestinian Light Sumac Musakhan Wraps",
            nativeName = "مسخن بالسماق",
            summaryAr = "دجاج مفتت مطهو بزيت الزيتون البكر والبصل المكرمل والسماق الجبلي على خبز حبوب كاملة.",
            summaryEn = "Sumac-spiced shredded chicken & caramelized onions wrapped in thin whole-wheat flatbread.",
            originHistoryAr = "من أشهر أطباق موسم قطف الزيتون في فلسطين، مطور هنا بخبز رقيق وكمية زيت زيتون مدروسة.",
            originHistoryEn = "Inspired by Palestinian olive-harvest feasts, portion-balanced with light virgin olive oil and whole grain wrap.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 15,
            cookMinutes = 20,
            publishedAtEpochMs = 1796633000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مسلوق ومفتت", "Shredded poached chicken", 140.0, "140 غ", "140g", 218, 40.0, 0.0, 4.6, 0.0),
                si("بصل أبيض وسماق جبلي", "Caramelized onion & wild sumac", 90.0, "نصف كوب", "1/2 cup", 44, 1.1, 9.2, 0.2, 2.0),
                si("خبز شراك أسمر رقيق", "Whole-wheat flatbread", 55.0, "رغيف رقيق", "1 thin wrap", 132, 4.8, 25.0, 1.4, 3.8),
                si("زيت زيتون فلسطيني بكر", "Virgin olive oil", 7.0, "ملعقة صغيرة ونصف", "1.5 tsp", 60, 0.0, 0.0, 6.7, 0.0)
            ),
            stepsAr = listOf(
                "شوّح البصل بزيت الزيتون والماء برفق حتى يذبل، ثم أضف الدجاج المفتت وملعقة سماق.",
                "لف الخليط داخل خبز القمح الكامل وحمّصه بالفرن 6 دقائق وقدمه مع لبن خفيف."
            ),
            stepsEn = listOf(
                "Slowly soften sliced onions in olive oil and splash of broth, toss with shredded chicken and sumac.",
                "Roll tightly inside whole-wheat flatbread and bake 6 minutes until crisp."
            ),
            allergens = listOf("Wheat/Gluten"),
            dietaryTags = listOf("High Protein", "Mediterranean", "Halal"),
            cookingMethods = listOf(CookingMethod.BAKED, CookingMethod.SAUTEED),
            glutenFreeOptionAr = "استخدم خبز الحنطة السوداء أو لفائف الخس المقرمش.",
            glutenFreeOptionEn = "Use gluten-free buckwheat wrap or crisp romaine leaves."
        ),
        worldRecipe(
            id = "global_lb_shish_tabbouleh",
            cuisineId = "lebanese",
            titleAr = "أسياخ شيش طاووق لبناني مع تبولة الكينوا",
            titleEn = "Lebanese Shish Tawook Skewers & Quinoa Tabbouleh",
            nativeName = "شيش طاووق وتبولة",
            summaryAr = "دجاج متبل باللبن والثوم والليمون مع تبولة البقدونس الطازج الغنية بفيتامين C.",
            summaryEn = "Lemon-yogurt marinated chicken skewers served alongside parsley-rich quinoa tabbouleh.",
            originHistoryAr = "يمزج بين المشاوي اللبنانية الخفيفة وسلطة البقدونس التي تُعد أيقونة المائدة المتوسطية.",
            originHistoryEn = "Pairs classic Lebanese garlic-lemon skewers with an herb-packed gluten-free quinoa tabbouleh.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 15,
            cookMinutes = 12,
            publishedAtEpochMs = 1796632000000L,
            structuredIngredients = listOf(
                si("أسياخ صدر دجاج باللبن", "Yogurt-marinated chicken breast", 150.0, "150 غ", "150g", 240, 42.5, 2.0, 5.2, 0.0),
                si("بقدونس ونعناع وطماطم", "Fresh parsley, mint & tomato", 95.0, "كوب مفروم", "1 cup chopped", 28, 1.8, 5.0, 0.4, 2.4),
                si("كينوا مطبوخة وليمون", "Cooked quinoa & lemon juice", 80.0, "نصف كوب", "1/2 cup", 96, 3.5, 17.0, 1.5, 2.3),
                si("زيت زيتون", "Olive oil", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0)
            ),
            stepsAr = listOf(
                "تبل مكعبات الدجاج باللبن والثوم والبابريكا واشوها على الجريل 10 دقائق.",
                "اخلط البقدونس المفروم مع الطماطم والكينوا والليمون وزيت الزيتون وقدّمها بجانب الأسياخ."
            ),
            stepsEn = listOf(
                "Grill yogurt-garlic chicken skewers for 10 minutes until lightly charred.",
                "Toss finely chopped parsley, mint, diced tomato, cooked quinoa, and lemon-olive oil dressing."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Gluten-Free", "High Protein", "Mediterranean"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.RAW_FRESH)
        ),
        worldRecipe(
            id = "global_sy_muhammara_chicken",
            cuisineId = "syrian",
            titleAr = "شرائح دجاج حلبي مع صلصة محمرة خفيفة",
            titleEn = "Aleppo-Spiced Grilled Chicken with Light Muhammara",
            nativeName = "محمرة حلبية",
            summaryAr = "نكهة الفلفل الأحمر المشوي ودبس الرمان والجوز المطحون باعتدال مع بروتين مشوي.",
            summaryEn = "Charred red-pepper & pomegranate-molasses relish paired with lean herb-grilled chicken.",
            originHistoryAr = "تشتهر حلب بصلصة المحمرة المتوازنة بين الحلاوة الطبيعية لدبس الرمان والفلفل المشوي.",
            originHistoryEn = "Celebrates Aleppo's signature roasted bell pepper and walnut spread in a high-protein meal.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 14,
            publishedAtEpochMs = 1796631000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مشوي بالبهار الحلبي", "Aleppo-peppered chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 0.5, 4.8, 0.2),
                si("فلفل أحمر مشوي ودبس رمان", "Roasted red pepper & pomegranate", 90.0, "نصف كوب", "1/2 cup", 58, 1.4, 12.0, 0.4, 2.1),
                si("جوز مفروم", "Crushed walnuts", 15.0, "ملعقة كبيرة", "1 tbsp", 98, 2.3, 2.1, 9.8, 1.0)
            ),
            stepsAr = listOf(
                "اهرُس الفلفل المشوي مع الجوز وملعقة صغيرة دبس رمان وكمون.",
                "اشوِ الدجاج المتبل وقدمه مع صلصة المحمرة والخيار الطازج."
            ),
            stepsEn = listOf(
                "Blend roasted red peppers with walnuts, 1 tsp pomegranate molasses, and cumin.",
                "Serve sliced grilled chicken over light muhammara spread with cucumber."
            ),
            allergens = listOf("Tree Nuts"),
            dietaryTags = listOf("Low Carb", "High Protein", "Gluten-Free"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.BAKED)
        ),
        worldRecipe(
            id = "global_iq_masgouf_bowl",
            cuisineId = "iraqi",
            titleAr = "سمك مسكوف عراقي مشوي بالنومي بصرة والسماق",
            titleEn = "Iraqi Masgouf-Style Black Lime Grilled Fish",
            nativeName = "مسكوف عراقي",
            summaryAr = "فيليه سمك مشوي بتتبيلة التمر الهندي الخفيف والليمون الأسود والكركم.",
            summaryEn = "River-style grilled fish rubbed with Iraqi black lime (noomi basra), turmeric, and sumac.",
            originHistoryAr = "يُعد المسكوف على ضفاف دجلة من أقدم تقنيات شواء السمك في العالم.",
            originHistoryEn = "Modern kitchen adaptation of Baghdad's iconic Tigris riverside open-fire grilled fish.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 18,
            publishedAtEpochMs = 1796630000000L,
            structuredIngredients = listOf(
                si("فيليه سمك أبيض أو سلمون", "Grilled fish fillet", 160.0, "160 غ", "160g", 265, 35.0, 0.0, 12.5, 0.0),
                si("طماطم وبصل ونومي بصرة", "Tomato, onion & dried black lime", 100.0, "حبة متوسطة", "1 medium", 32, 1.3, 7.0, 0.2, 1.8),
                si("أرز بسمتي مطبوخ بالزعفران", "Saffron basmati rice", 95.0, "نصف كوب مطبوخ", "1/2 cup cooked", 118, 2.5, 25.5, 0.4, 0.6)
            ),
            stepsAr = listOf(
                "تبل السمك بالكركم ونومي بصرة المطحون والليمون واشوه في الفرن 16 دقيقة.",
                "أضف خلطة الطماطم والبصل والسماق على الوجه في الدقائق الثلاث الأخيرة."
            ),
            stepsEn = listOf(
                "Season fish fillet with crushed black lime, turmeric, and lemon; roast 16 minutes.",
                "Top with spiced diced tomato-onion salsa for the final 3 minutes and plate with saffron basmati."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Omega-3"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.BAKED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_sa_kabsa_light",
            cuisineId = "saudi",
            titleAr = "كبسة دجاج سعودية خفيفة بالأرز البني والبهار",
            titleEn = "Light Saudi Spiced Chicken Brown-Rice Kabsa",
            nativeName = "كبسة صحية",
            summaryAr = "نكهة الهيل والقرنفل والقرفة والليمون الأسود مع دجاج منزوع الجلد وأرز كامل الحبة.",
            summaryEn = "Aromatic cardamom-cinnamon-black lime braised chicken over fiber-rich brown basmati rice.",
            originHistoryAr = "وجبة الضيافة السعودية المحبوبة، معاد توازنها بدهون صحية مخفضة وبروتين صافٍ.",
            originHistoryEn = "Balanced healthy evolution of Saudi Arabia's national dish keeping whole-spice aroma intact.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 25,
            publishedAtEpochMs = 1796629000000L,
            structuredIngredients = listOf(
                si("صدر دجاج منزوع الجلد", "Skinless chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 0.0, 4.8, 0.0),
                si("أرز بسمتي بني مطبوخ", "Cooked brown basmati rice", 120.0, "نصف كوب + ملعقة", "2/3 cup cooked", 145, 3.2, 30.0, 1.1, 2.2),
                si("طماطم وهيل ولومي", "Tomato puree, cardamom & black lime", 85.0, "نصف كوب", "1/2 cup", 24, 1.0, 5.0, 0.2, 1.4),
                si("جزر مبشور ولوز محمص", "Grated carrot & slivered almonds", 25.0, "ملعقتان", "2 tbsp", 48, 1.4, 3.6, 3.2, 1.2)
            ),
            stepsAr = listOf(
                "اطهُ الدجاج في صلصة الطماطم والبهارات الصحيحة 15 دقيقة ثم ارفع الدجاج للتحمير بالفرن.",
                "اطهُ الأرز البني في المرق المتبّل مع الجزر وقدّمه مع رشة لوز."
            ),
            stepsEn = listOf(
                "Simmer chicken in crushed tomato, cardamom, cinnamon, and black lime broth, then crisp in oven.",
                "Cook brown basmati and grated carrot directly in the aromatic broth and garnish with almonds."
            ),
            allergens = listOf("Tree Nuts"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED, CookingMethod.BAKED)
        ),
        worldRecipe(
            id = "global_ae_khaleeji_machboos_fish",
            cuisineId = "gulf",
            titleAr = "مجبوس سمك خليجي بالبزار والزعفران",
            titleEn = "Khaleeji Bezar-Spiced Fish Machboos",
            nativeName = "مجبوس سمك",
            summaryAr = "سمك هامور أو قاروص متبل ببهار البزار الخليجي فوق أرز متبل باللومي.",
            summaryEn = "Gulf white fish pan-seared in bezar spice rub served over fragrant saffron-lime rice.",
            originHistoryAr = "يعكس تراث الخليج العربي البحري وبهارات التجارة التاريخية بالزعفران والكزبرة.",
            originHistoryEn = "Showcases Arabian Gulf coastal fish craft with warm bezar spice aromatics.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 12,
            cookMinutes = 20,
            publishedAtEpochMs = 1796628000000L,
            structuredIngredients = listOf(
                si("فيليه سمك هامور مشوي", "Grilled white sea fish", 160.0, "160 غ", "160g", 215, 36.0, 0.0, 7.2, 0.0),
                si("أرز بسمتي بالزعفران واللومي", "Saffron & black lime rice", 115.0, "2/3 كوب مطبوخ", "2/3 cup cooked", 142, 3.0, 31.0, 0.5, 0.7),
                si("بصل وكزبرة وشبت طازج", "Herbed caramelized onion", 60.0, "ربع كوب", "1/4 cup", 34, 0.9, 6.2, 0.8, 1.3)
            ),
            stepsAr = listOf(
                "تبل السمك ببهار البزار والكركم والملح واشوه 5 دقائق لكل جهة.",
                "قدمه فوق أرز الزعفران المزود بشبت وكزبرة طازجة."
            ),
            stepsEn = listOf(
                "Rub fish with Gulf bezar spice and turmeric; sear or air-fry 5 minutes per side.",
                "Plate over saffron rice folded with fresh dill and cilantro."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.AIR_FRIED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_ye_saltah_chicken",
            cuisineId = "yemeni",
            titleAr = "سلتة يمنية خفيفة بالحلبة والخضار والدجاج",
            titleEn = "Yemeni Light Saltah with Whipped Fenugreek",
            nativeName = "سلتة يمنية",
            summaryAr = "طاجن يمني دافئ بالحوائج والطماطم والبطاطا والدجاج مع رغوة الحلبة المغذية.",
            summaryEn = "Spiced Yemeni clay-pot chicken & vegetable stew crowned with airy whipped hulbah fenugreek.",
            originHistoryAr = "الطبق الوطني اليمني المشهور بحفظ الحرارة في مقلى الحجر وفوائد الحلبة للهضم.",
            originHistoryEn = "Beloved Yemeni stone-pot stew featuring gut-soothing whipped fenugreek.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 18,
            publishedAtEpochMs = 1796627000000L,
            structuredIngredients = listOf(
                si("مكعبات صدر دجاج", "Lean diced chicken", 130.0, "130 غ", "130g", 204, 37.5, 0.0, 4.3, 0.0),
                si("خضار مطهوة بالطماطم والحوائج", "Tomato, zucchini & hawaij stew", 140.0, "كوب", "1 cup", 58, 2.2, 11.5, 0.6, 3.1),
                si("صلصة حلبة مخفوقة بالكزبرة", "Whipped fenugreek hulbah", 40.0, "3 ملاعق كبيرة", "3 tbsp", 32, 2.0, 4.2, 0.8, 1.9),
                si("بطاطا حلوة أو عادية مسلوقة", "Diced potato", 70.0, "نصف كوب", "1/2 cup", 61, 1.5, 14.0, 0.1, 1.4)
            ),
            stepsAr = listOf(
                "اطهُ الدجاج والخضار مع بهار الحوائج والطماطم 15 دقيقة حتى يتجانس المرق.",
                "أضف رغوة الحلبة المخفوقة بالكزبرة والثوم على الوجه عند التقديم."
            ),
            stepsEn = listOf(
                "Simmer chicken, potato, and zucchini with hawaij spices and tomatoes for 15 minutes.",
                "Crown sizzling bowl with whipped fenugreek-cilantro hulbah foam just before serving."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED)
        ),
        worldRecipe(
            id = "global_eg_koshari_protein",
            cuisineId = "egyptian",
            titleAr = "كشري مصري بروتيني بالعدس الأسود والحمص",
            titleEn = "Egyptian High-Fiber Lentil & Chickpea Koshari",
            nativeName = "كشري مصري",
            summaryAr = "توليفة مصرية غنية بالبروتين النباتي من العدس بجبة والحمص وصلصة الطماطم بالكمون.",
            summaryEn = "Protein-packed Egyptian pantry classic layering black lentils, chickpeas, and spiced tomato sauce.",
            originHistoryAr = "وجبة شعبية مصرية تجمع الحبوب والبقوليات في بروتين نباتي مكتمل الأحماض الأمينية.",
            originHistoryEn = "Iconic Egyptian street classic combining grains and legumes for complete plant protein.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 20,
            publishedAtEpochMs = 1796626000000L,
            structuredIngredients = listOf(
                si("عدس أسود مسلوق", "Cooked black lentils", 100.0, "نصف كوب", "1/2 cup", 116, 9.0, 20.1, 0.4, 7.9),
                si("حمص مسلوق", "Steamed chickpeas", 75.0, "نصف كوب", "1/2 cup", 123, 6.7, 20.5, 1.9, 5.7),
                si("أرز بني ومعكرونة قمح كامل", "Brown rice & whole-wheat pasta", 95.0, "نصف كوب", "1/2 cup", 128, 3.8, 26.2, 0.9, 2.8),
                si("صلصة طماطم بالكمون والخل", "Garlic-cumin tomato sauce", 80.0, "ثلث كوب", "1/3 cup", 38, 1.2, 7.4, 0.5, 1.5)
            ),
            stepsAr = listOf(
                "اسلق العدس والحمص والأرز البني بالتوابل كل على حدة مع كمون وملح خفيف.",
                "رتب الطبقات واسكب فوقها صلصة الطماطم بالثوم ودقة الليمون والكمون."
            ),
            stepsEn = listOf(
                "Cook black lentils, chickpeas, and brown rice-pasta blend with mild cumin.",
                "Layer in a warm bowl and spoon garlic-vinegar tomato sauce over top."
            ),
            allergens = listOf("Wheat/Gluten"),
            dietaryTags = listOf("Vegan", "High Fiber", "Dairy-Free"),
            cookingMethods = listOf(CookingMethod.BOILED),
            glutenFreeOptionAr = "استبدل المعكرونة بكامل الحصة من الأرز البني أو الكينوا.",
            glutenFreeOptionEn = "Omit whole-wheat pasta and double the brown rice or quinoa."
        ),
        worldRecipe(
            id = "global_ma_lemon_tagine",
            cuisineId = "moroccan",
            titleAr = "طاجين مغربي بالدجاج والليمون المخلل والزيتون",
            titleEn = "Moroccan Saffron Chicken & Preserved Lemon Tagine",
            nativeName = "طاجين مغربي",
            summaryAr = "طهي بطيء بالزنجبيل والكركم والزعفران والكزبرة مع ألياف الجزر والكوسا.",
            summaryEn = "Fragrant slow-simmered chicken breast with ginger, saffron, olives, and preserved lemon.",
            originHistoryAr = "يعتمد الطاجين الفخاري على البخار المتصاعد ليطهى الطعام بأقل دهون مضافة.",
            originHistoryEn = "Traditional conical clay tagine cooking locks in citrus-spice aromatics with minimal fat.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 12,
            cookMinutes = 25,
            publishedAtEpochMs = 1796625000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مقطع", "Skinless chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 0.0, 4.8, 0.0),
                si("كوسا وجزر وليمون مخلل", "Zucchini, carrots & preserved lemon", 130.0, "كوب", "1 cup", 44, 1.5, 9.2, 0.3, 2.8),
                si("زيتون أخضر وزيت زيتون", "Green olives & olive oil", 25.0, "6 زيتونات + نص ملعقة", "6 olives + 1/2 tsp", 52, 0.3, 1.0, 5.4, 0.7),
                si("كسكس قمح كامل مطبوخ", "Whole-wheat couscous", 85.0, "نصف كوب", "1/2 cup", 95, 3.4, 19.8, 0.3, 2.2)
            ),
            stepsAr = listOf(
                "تبّل الدجاج بالزنجبيل والكركم والزعفران واطهه مع الجزر والكوسا على نار هادئة 22 دقيقة.",
                "أضف الزيتون وقشر الليمون المخلل والكزبرة وقدمه مع كسكس القمح الكامل."
            ),
            stepsEn = listOf(
                "Simmer spiced chicken with carrots and zucchini in a covered pan for 22 minutes.",
                "Finish with preserved lemon peel, olives, and cilantro alongside whole-wheat couscous."
            ),
            allergens = listOf("Wheat/Gluten"),
            dietaryTags = listOf("High Protein", "Mediterranean", "Halal"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED),
            glutenFreeOptionAr = "قدمه مع الكينوا أو البطاطا الحلوة بدلاً من الكسكس.",
            glutenFreeOptionEn = "Serve over quinoa or roasted sweet potato instead of couscous."
        ),
        worldRecipe(
            id = "global_tn_shakshuka_tuna",
            cuisineId = "tunisian",
            titleAr = "شكشوكة تونسية خفيفة بالبيض والهريسة",
            titleEn = "Tunisian Harissa-Spiced Vegetable Shakshuka",
            nativeName = "شكشوكة تونسية",
            summaryAr = "فطور متوسطي غني بالليكوبين والبروتين من البيض والطماطم والفلفل والكمون.",
            summaryEn = "Poached farm eggs nestled in smoky Tunisian roasted-pepper, tomato, and caraway sauce.",
            originHistoryAr = "انطلقت الشكشوكة من المطبخ المغاربي والتونسي لتصبح من أشهر وجبات الفطور الصحية عالمياً.",
            originHistoryEn = "North African culinary export blending caraway-harissa tomato stew with poached eggs.",
            category = FoodCategoryFilter.BREAKFAST,
            prepMinutes = 8,
            cookMinutes = 12,
            publishedAtEpochMs = 1796624000000L,
            structuredIngredients = listOf(
                si("بيض بلدي", "Whole eggs", 110.0, "بيضتان", "2 large eggs", 144, 12.6, 0.8, 10.0, 0.0),
                si("طماطم وفلفل رومي وكراوية", "Tomato, bell pepper & caraway", 160.0, "كوب وربع", "1.25 cups", 46, 1.8, 9.8, 0.4, 2.7),
                si("جبن فيتا قليل الدسم وزيت زيتون", "Light feta & olive oil", 25.0, "20 غ + نص ملعقة", "20g + 1/2 tsp", 72, 3.2, 0.8, 6.2, 0.0),
                si("توست قمح كامل", "Whole-grain toast", 35.0, "شريحة", "1 slice", 82, 3.8, 14.5, 1.1, 2.4)
            ),
            stepsAr = listOf(
                "اطهُ الطماطم والفلفل مع الثوم والكراوية والهريسة الخفيفة 7 دقائق.",
                "اصنع فجوتين واكسر البيض داخلهما وغطّ المقلاة 5 دقائق حتى ينضج البياض."
            ),
            stepsEn = listOf(
                "Simmer crushed tomatoes, peppers, garlic, caraway, and mild harissa for 7 minutes.",
                "Crack eggs into wells, cover for 5 minutes until whites set, crumble feta over top."
            ),
            allergens = listOf("Eggs", "Dairy", "Wheat/Gluten"),
            dietaryTags = listOf("Vegetarian", "High Protein", "Mediterranean"),
            cookingMethods = listOf(CookingMethod.SAUTEED),
            imageResId = R.drawable.food_avocado_labneh_1796849255502
        ),
        worldRecipe(
            id = "global_dz_chorba_freekeh",
            cuisineId = "algerian",
            titleAr = "شربة فريك جزائرية بالدجاج والحمص والكزبرة",
            titleEn = "Algerian Chorba Freekeh with Chickpeas & Herbs",
            nativeName = "شربة فريك",
            summaryAr = "حساء جزائري دافئ غني بالألياف والمغنيسيوم بلمسة النعناع المجفف والقرفة.",
            summaryEn = "Aromatic Algerian green-wheat soup simmered with chickpeas, lean chicken, and mint.",
            originHistoryAr = "طبق أساسي على الموائد الجزائرية يوازن السوائل والألياف والبروتين بلطف على الهضم.",
            originHistoryEn = "Beloved Algerian staple prized for comforting hydration, fiber, and aromatic fresh herbs.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 22,
            publishedAtEpochMs = 1796623000000L,
            structuredIngredients = listOf(
                si("دجاج خالي الدهن مفروم", "Lean diced chicken", 110.0, "110 غ", "110g", 172, 31.5, 0.0, 3.6, 0.0),
                si("فريك جزائري مطبوخ", "Toasted green wheat freekeh", 80.0, "نصف كوب", "1/2 cup", 96, 3.5, 19.0, 0.7, 3.3),
                si("حمص حب وكرفس وطماطم", "Chickpeas, celery & tomato broth", 140.0, "كوب", "1 cup", 94, 4.8, 16.5, 1.2, 4.2)
            ),
            stepsAr = listOf(
                "اطهُ الدجاج مع البصل والطماطم والكرفس والقرفة والكزبرة 12 دقيقة.",
                "أضف الفريك والحمص واغمرهم بالماء الساخن لمدة 15 دقيقة مع النعناع عند التقديم."
            ),
            stepsEn = listOf(
                "Sweat celery, onion, tomato, cilantro, and diced chicken with a pinch of cinnamon.",
                "Add toasted freekeh, chickpeas, and hot water; simmer 15 minutes and finish with mint."
            ),
            allergens = listOf("Wheat/Gluten"),
            dietaryTags = listOf("High Fiber", "Dairy-Free", "Low Calorie"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED)
        ),
        worldRecipe(
            id = "global_ly_barley_fish_soup",
            cuisineId = "libyan",
            titleAr = "حساء السمك الليبي بالشعير والكمون",
            titleEn = "Libyan Coastal Barley & Cumin Fish Bowl",
            nativeName = "شربة سمك بالشعير",
            summaryAr = "سمك متوسطي مطهو في مرق الطماطم والكمون مع حبوب الشعير الكاملة الغنية ببيتا جلوكان.",
            summaryEn = "Mediterranean fish simmered with pearl barley, garlic, cumin, and lemon.",
            originHistoryAr = "يعكس ارتباط المطبخ الليبي بالساحل المتوسطي والشعير المغذي.",
            originHistoryEn = "Reflects Tripoli's coastal seafood culture fused with heart-healthy whole barley.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 20,
            publishedAtEpochMs = 1796622000000L,
            structuredIngredients = listOf(
                si("فيليه سمك متوسطي", "Mediterranean sea fish", 150.0, "150 غ", "150g", 205, 34.0, 0.0, 6.8, 0.0),
                si("شعير كامل مسلوق", "Cooked whole barley", 100.0, "نصف كوب", "1/2 cup", 123, 2.3, 28.2, 0.4, 3.8),
                si("طماطم وكمون وثوم وليمون", "Tomato-cumin broth & lemon", 110.0, "نصف كوب", "1/2 cup", 34, 1.1, 6.5, 0.6, 1.5)
            ),
            stepsAr = listOf(
                "اسلق الشعير في مرق الطماطم والكمون والثوم 15 دقيقة.",
                "أضف مكعبات السمك في آخر 6 دقائق مع عصرة ليمون طازج."
            ),
            stepsEn = listOf(
                "Simmer soaked barley in cumin-garlic tomato broth for 15 minutes.",
                "Fold in diced fish fillets for the final 6 minutes and finish with fresh lemon."
            ),
            allergens = listOf("Fish", "Wheat/Gluten"),
            dietaryTags = listOf("High Protein", "Dairy-Free", "Mediterranean"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_sd_peanut_lentils",
            cuisineId = "sudanese",
            titleAr = "يخنة عدس وبامية سودانية بلمسة دكوة خفيفة",
            titleEn = "Sudanese Lentil & Okra Stew with Light Peanut Dakwa",
            nativeName = "عدس بالدكوة",
            summaryAr = "طبق سوداني مغذي يجمع العدس الأحمر والبامية الطازجة والفول السوداني والليمون.",
            summaryEn = "Nile-inspired creamy red lentil and okra bowl swirled with roasted peanut dakwa and lime.",
            originHistoryAr = "تشتهر الدكوة السودانية بمنح قوام غني وبروتين عالٍ دون أي كريمة أو زبدة.",
            originHistoryEn = "Sudanese roasted peanut paste naturally enriches lentil and vegetable stews without dairy.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 18,
            publishedAtEpochMs = 1796621000000L,
            structuredIngredients = listOf(
                si("عدس أحمر مطبوخ", "Cooked red lentils", 140.0, "ثلثي كوب", "2/3 cup", 162, 12.6, 28.0, 0.6, 7.0),
                si("بامية وطماطم وكزبرة", "Fresh okra & tomato", 120.0, "كوب", "1 cup", 40, 2.2, 8.4, 0.3, 3.6),
                si("زبدة فول سوداني طبيعية دكوة", "Natural peanut dakwa", 18.0, "ملعقة كبيرة", "1 tbsp", 108, 4.5, 3.5, 9.0, 1.4),
                si("ليمون وثوم", "Lime & garlic", 15.0, "ملعقة كبيرة", "1 tbsp", 6, 0.2, 1.4, 0.0, 0.1)
            ),
            stepsAr = listOf(
                "اطهُ العدس مع البامية المقطعة والطماطم والثوم والكزبرة 15 دقيقة.",
                "خفف ملعقة الدكوة بعصير الليمون وأضفها في النهاية مع تقليب سريع."
            ),
            stepsEn = listOf(
                "Simmer red lentils, sliced okra, tomatoes, and garlic until tender (~15 minutes).",
                "Whisk peanut dakwa with fresh lime juice and swirl into the bowl before serving."
            ),
            allergens = listOf("Peanuts"),
            dietaryTags = listOf("Vegan", "Gluten-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED)
        )
    )
}
