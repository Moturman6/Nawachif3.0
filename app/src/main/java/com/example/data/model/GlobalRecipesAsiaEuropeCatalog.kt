package com.example.data.model

import com.example.R

object GlobalRecipesAsiaEuropeCatalog {
    val recipes: List<DiscoveryRecipe> = listOf(
        // --- ASIAN ---
        worldRecipe(
            id = "global_jp_miso_salmon",
            cuisineId = "japanese",
            titleAr = "سلمون ياباني مشوي بالميسو مع إدامامي وبروكلي",
            titleEn = "Japanese Miso-Glazed Salmon with Edamame & Rice",
            nativeName = "鮭の味噌焼き",
            summaryAr = "أسلوب واشوكو المتوازن الغني بأوميغا 3 وبروبيوتيك الميسو وألياف الإدامامي.",
            summaryEn = "Umami miso-brushed salmon fillet over steamed rice, shelled edamame, and sesame greens.",
            originHistoryAr = "يمثل أسلوب واشوكو الياباني المُدرج في التراث العالمي بتوازنه بين السمك والتخمر الطبيعي.",
            originHistoryEn = "Rooted in Japan's Washoku heritage pairing fermented miso umami with omega-rich salmon.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 14,
            publishedAtEpochMs = 1796620000000L,
            structuredIngredients = listOf(
                si("فيليه سلمون بالميسو", "Salmon fillet & white miso", 145.0, "145 غ + نص ملعقة ميسو", "145g + 1/2 tbsp miso", 278, 33.5, 2.5, 14.5, 0.4),
                si("حبوب إدامامي وبروكلي", "Steamed edamame & broccoli", 110.0, "كوب", "1 cup", 92, 8.2, 8.4, 3.0, 4.5),
                si("أرز سوشي أو بني مطبوخ", "Steamed short-grain brown rice", 95.0, "نصف كوب", "1/2 cup", 116, 2.6, 24.5, 0.9, 1.8)
            ),
            stepsAr = listOf(
                "ادهن السلمون بخليط الميسو والزنجبيل واشوه في الفرن أو المقلاة الهوائية 12 دقيقة.",
                "قدمه مع أرز دافئ وبروكلي وإدامامي مطهوة على البخار."
            ),
            stepsEn = listOf(
                "Brush salmon with light miso-ginger glaze and air-fry or roast 12 minutes.",
                "Serve alongside steamed edamame, broccoli, and warm brown rice."
            ),
            allergens = listOf("Fish", "Soy"),
            dietaryTags = listOf("High Protein", "Dairy-Free", "Omega-3"),
            cookingMethods = listOf(CookingMethod.AIR_FRIED, CookingMethod.STEAMED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_cn_ginger_chicken",
            cuisineId = "chinese",
            titleAr = "دجاج صيني بالزنجبيل والبوك تشوي وفطر شيتاكي",
            titleEn = "Chinese Ginger-Scallion Chicken & Bok Choy Stir-Fry",
            nativeName = "姜葱鸡扒青菜",
            summaryAr = "تشويح سريع بالووك مع الزنجبيل والثوم والبوك تشوي يحفظ الفيتامينات بأقل زيت.",
            summaryEn = "Quick high-heat wok chicken tossed with crisp bok choy, shiitake mushrooms, and fresh ginger.",
            originHistoryAr = "تقنية الووك الصينية السريعة تحافظ على قرمشة الخضار وتقلل الحاجة للدهون.",
            originHistoryEn = "Classic Cantonese ginger-scallion wok method keeping greens crisp and sodium balanced.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 10,
            publishedAtEpochMs = 1796619000000L,
            structuredIngredients = listOf(
                si("شرائح صدر دجاج", "Sliced chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 0.0, 4.8, 0.0),
                si("بوك تشوي وفطر شيتاكي", "Bok choy & shiitake mushrooms", 160.0, "كوب ونصف", "1.5 cups", 38, 3.0, 6.8, 0.4, 2.6),
                si("زنجبيل وصلصة صويا منخفضة الصوديوم", "Ginger, garlic & tamari", 20.0, "ملعقة كبيرة", "1 tbsp", 18, 1.4, 2.5, 0.1, 0.2),
                si("زيت سمسم خفيف", "Toasted sesame oil", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0)
            ),
            stepsAr = listOf(
                "شوّح الزنجبيل والثوم والدجاج في مقلاة ووك ساخنة 6 دقائق.",
                "أضف البوك تشوي والفطر وملعقة التاماري 3 دقائق وقدمها ساخنة."
            ),
            stepsEn = listOf(
                "Sear chicken strips with fresh ginger and scallions in a hot wok for 6 minutes.",
                "Toss in bok choy, shiitake, and light tamari for 3 minutes until crisp-tender."
            ),
            allergens = listOf("Soy", "Sesame"),
            dietaryTags = listOf("Low Carb", "High Protein", "Quick"),
            cookingMethods = listOf(CookingMethod.SAUTEED),
            glutenFreeOptionAr = "استخدم صلصة تاماري خالية من الغلوتين.",
            glutenFreeOptionEn = "Use certified gluten-free tamari instead of regular soy sauce."
        ),
        worldRecipe(
            id = "global_kr_bibimbap_bowl",
            cuisineId = "korean",
            titleAr = "بيبيمباب كوري متوازن بالكيمتشي والبيض",
            titleEn = "Korean Rainbow Bibimbap with Kimchi & Poached Egg",
            nativeName = "비빔밥",
            summaryAr = "وعاء ألوان غني بالسبانخ والجزر والفطر والكيمتشي المخمر لدعم صحة الأمعاء.",
            summaryEn = "Warm rice bowl layered with sautéed spinach, mushrooms, probiotic kimchi, egg, and lean beef.",
            originHistoryAr = "كلمة بيبيمباب تعني الأرز المخلوط، وتجسد مبدأ خمسة ألوان وخمس نكهات في الطبخ الكوري.",
            originHistoryEn = "Bibimbap ('mixed rice') harmonizes fermented probiotic kimchi with crisp seasoned vegetables.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 12,
            publishedAtEpochMs = 1796618000000L,
            structuredIngredients = listOf(
                si("شرائح لحم بقري قليل الدهن", "Lean beef strips", 100.0, "100 غ", "100g", 165, 26.0, 0.0, 6.2, 0.0),
                si("بيضة واحدة", "Large egg", 55.0, "بيضة", "1 egg", 72, 6.3, 0.4, 5.0, 0.0),
                si("كيمتشي وسبانخ وجزر وفطر", "Kimchi, spinach, carrot & shiitake", 150.0, "كوب وربع", "1.25 cups", 48, 2.8, 9.2, 0.5, 3.6),
                si("أرز مطبوخ وجوتشوجانغ", "Cooked rice & mild gochujang", 95.0, "نصف كوب", "1/2 cup", 122, 2.6, 26.2, 0.5, 1.1)
            ),
            stepsAr = listOf(
                "شوّح السبانخ والجزر واللحم بخفة كل على حدة مع لمسة ثوم.",
                "رتب المكونات فوق الأرز الدافئ مع الكيمتشي والبيضة وملعقة صغيرة جوتشوجانغ."
            ),
            stepsEn = listOf(
                "Lightly wilt spinach, julienned carrots, and sear lean beef strips in a hot skillet.",
                "Arrange over warm rice with probiotic kimchi, soft egg, and 1 tsp gochujang."
            ),
            allergens = listOf("Eggs", "Soy", "Sesame"),
            dietaryTags = listOf("High Protein", "Probiotic", "Dairy-Free"),
            cookingMethods = listOf(CookingMethod.SAUTEED, CookingMethod.STEAMED)
        ),
        worldRecipe(
            id = "global_th_lemongrass_shrimp",
            cuisineId = "thai",
            titleAr = "روبيان تايلاندي بعشب الليمون والريحان",
            titleEn = "Thai Lemongrass & Holy Basil Shrimp Bowl",
            nativeName = "กุ้งผัดตะไคร้โหระพา",
            summaryAr = "روبيان خفيف السعرات متبل بالزنجبيل والليمون وعشب الليمون والفلفل الملون.",
            summaryEn = "Zesty aromatic shrimp stir-fried with lemongrass, Thai basil, bell peppers, and lime.",
            originHistoryAr = "يمزج المطبخ التايلاندي الأعشاب العطرية الطازجة لإطلاق نكهة قوية دون دهون ثقيلة.",
            originHistoryEn = "Relies on pounded lemongrass, lime zest, and fresh Thai basil for vibrant low-calorie flavor.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 8,
            publishedAtEpochMs = 1796617000000L,
            structuredIngredients = listOf(
                si("روبيان مقشر طازج", "Wild shrimp / prawns", 160.0, "160 غ", "160g", 158, 34.0, 1.2, 1.6, 0.0),
                si("فلفل ملون وبازلاء خضراء", "Bell pepper & snap peas", 130.0, "كوب", "1 cup", 44, 2.0, 9.2, 0.3, 3.0),
                si("أرز ياسمين بني مطبوخ", "Steamed brown jasmine rice", 100.0, "نصف كوب", "1/2 cup", 122, 2.7, 25.6, 0.9, 1.9),
                si("عشب ليمون وريحان وزيت", "Lemongrass, basil & 1 tsp oil", 15.0, "ملعقة", "1 tbsp", 42, 0.3, 1.2, 4.5, 0.3)
            ),
            stepsAr = listOf(
                "اقلب عشب الليمون والثوم في مقلاة ساخنة دقيقة واحدة ثم أضف الروبيان والخضار 5 دقائق.",
                "ارفع عن النار وأضف أوراق الريحان وعصير الليمون وقدمه مع الأرز."
            ),
            stepsEn = listOf(
                "Sauté minced lemongrass and garlic for 1 minute; toss in shrimp and crisp veggies for 5 minutes.",
                "Finish off-heat with fresh Thai basil and lime juice over steamed jasmine brown rice."
            ),
            allergens = listOf("Shellfish"),
            dietaryTags = listOf("Quick", "Dairy-Free", "Low Fat"),
            cookingMethods = listOf(CookingMethod.SAUTEED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_vn_pho_chicken",
            cuisineId = "vietnamese",
            titleAr = "شوربة فو فيتنامية خفيفة بالدجاج والأعشاب",
            titleEn = "Vietnamese Aromatic Chicken Pho Noodle Soup",
            nativeName = "Phở Gà",
            summaryAr = "مرق صافٍ باليانسون النجمي والقرفة والزنجبيل مع نودلز الأرز وأوراق النعناع.",
            summaryEn = "Clear star-anise & ginger simmered broth with rice noodles, poached chicken, and fresh herbs.",
            originHistoryAr = "يُعد حساء الفو من أشهر الأطباق الفيتنامية الخفيفة والمرطبة للجسم.",
            originHistoryEn = "Northern Vietnam's soothing comfort soup balancing spiced clear broth and leafy herbs.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 18,
            publishedAtEpochMs = 1796616000000L,
            structuredIngredients = listOf(
                si("شرائح صدر دجاج مسلوق", "Poached chicken breast", 135.0, "135 غ", "135g", 212, 38.5, 0.0, 4.4, 0.0),
                si("نودلز أرز مطبوخة", "Cooked flat rice noodles", 110.0, "كوب مطبوخ", "1 cup cooked", 120, 2.0, 27.0, 0.2, 1.1),
                si("مرق أعشاب وبراعم فاصولياء", "Spiced broth, bean sprouts & mint", 280.0, "كوب وربع", "1.25 cups", 32, 2.4, 5.1, 0.3, 1.8)
            ),
            stepsAr = listOf(
                "اغْلِ المرق مع اليانسون النجمي وعود قرفة وشرائح زنجبيل مشوي 12 دقيقة.",
                "اسكب المرق الساخن فوق نودلز الأرز وشرائح الدجاج والنعناع والكزبرة والليمون."
            ),
            stepsEn = listOf(
                "Simmer clear chicken broth with toasted star anise, cinnamon stick, and charred ginger 12 minutes.",
                "Ladle piping-hot broth over rice noodles, sliced chicken, mint, cilantro, and lime wedges."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.BOILED)
        ),
        worldRecipe(
            id = "global_in_tandoori_bowl",
            cuisineId = "indian",
            titleAr = "دجاج تندوري هندي مع عدس الدال الأصفر",
            titleEn = "Indian Tandoori Chicken & Turmeric Yellow Dal",
            nativeName = "तंदूरी चिकन व दाल",
            summaryAr = "تتبيلة الزبادي والكركم والكمون والزنجبيل مع عدس الدال الغني بالألياف.",
            summaryEn = "Spiced yogurt-roasted chicken paired with comforting turmeric-cumin red lentil dal.",
            originHistoryAr = "يمزج بين الشوي الجاف في التندور وبروتين العدس المضاد للأكسدة في المطبخ الهندي.",
            originHistoryEn = "Pairs clay-oven yogurt marinade with anti-inflammatory turmeric lentil stew.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 20,
            publishedAtEpochMs = 1796615000000L,
            structuredIngredients = listOf(
                si("صدر دجاج تندوري", "Tandoori yogurt-spiced chicken", 140.0, "140 غ", "140g", 224, 40.5, 1.8, 4.8, 0.2),
                si("عدس أصفر دال مطبوخ", "Turmeric yellow lentil dal", 135.0, "نصف كوب + ملعقة", "2/3 cup", 145, 9.8, 24.0, 1.2, 6.2),
                si("سبانخ وكزبرة وليمون", "Wilted spinach & cilantro", 60.0, "كوب طازج", "1 cup", 16, 1.8, 2.2, 0.2, 1.5)
            ),
            stepsAr = listOf(
                "تبل الدجاج بالزبادي والجارام ماسالا والكركم واشوه بالفرن 18 دقيقة.",
                "اطهُ العدس مع الكمون والثوم والسبانخ وقدمهما مع رشة كزبرة طازجة."
            ),
            stepsEn = listOf(
                "Marinate chicken in spiced yogurt and garam masala; roast 18 minutes at 210°C.",
                "Simmer split lentils with turmeric, garlic, and spinach until creamy and plate together."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Gluten-Free", "High Protein", "High Fiber"),
            cookingMethods = listOf(CookingMethod.BAKED, CookingMethod.SLOW_COOKED),
            veganOptionAr = "استبدل الدجاج بالقرنبيط المشوي والتوفو المتبل.",
            veganOptionEn = "Substitute roasted cauliflower florets and spiced tofu."
        ),
        worldRecipe(
            id = "global_pk_chana_tikka",
            cuisineId = "pakistani",
            titleAr = "شيش تكا باكستاني مع سلطة حمص وكزبرة",
            titleEn = "Pakistani Chicken Tikka & Spiced Chickpea Salad",
            nativeName = "چکن تکہ اور چنا چاٹ",
            summaryAr = "دجاج مشوي بتوابل التكّا مع حمص وخيار وطماطم وصلصة النعناع الخفيفة.",
            summaryEn = "Charred tikka chicken skewers tossed with crisp chickpea-cucumber chaat and mint chutney.",
            originHistoryAr = "نكهات لاهور الشهيرة المجمعة بين المشاوي ووجبات الحمص المتبل المنعشة.",
            originHistoryEn = "Combines Lahore's smoky grill tradition with refreshing spiced chickpea chaat.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 12,
            cookMinutes = 14,
            publishedAtEpochMs = 1796614000000L,
            structuredIngredients = listOf(
                si("أسياخ تكا دجاج", "Chicken tikka skewers", 145.0, "145 غ", "145g", 230, 41.5, 1.5, 4.9, 0.3),
                si("حمص مسلوق وخيار وطماطم", "Chickpea, cucumber & tomato chaat", 125.0, "3/4 كوب", "3/4 cup", 122, 6.2, 20.4, 1.7, 5.4),
                si("صلصة زبادي ونعناع", "Mint-yogurt raita", 45.0, "3 ملاعق كبيرة", "3 tbsp", 34, 2.8, 2.5, 1.2, 0.2)
            ),
            stepsAr = listOf(
                "اشوِ مكعبات الدجاج المتبلة بالكمون والليمون والزنجبيل 12 دقيقة.",
                "اخلط الحمص مع الطماطم والخيار وعصير الليمون وقدمها مع صلصة النعناع."
            ),
            stepsEn = listOf(
                "Grill ginger-cumin chicken tikka skewers for 12 minutes until smoky.",
                "Toss chickpeas, cucumber, tomato, and lime juice; drizzle with fresh mint raita."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Gluten-Free", "High Protein", "High Fiber"),
            cookingMethods = listOf(CookingMethod.GRILLED)
        ),
        worldRecipe(
            id = "global_id_gado_tempeh",
            cuisineId = "indonesian",
            titleAr = "جادو جادو إندونيسي بالتمبيه المشوي وصلصة خفيفة",
            titleEn = "Indonesian Grilled Tempeh Gado-Gado Salad",
            nativeName = "Gado-Gado Tempe",
            summaryAr = "طبق نباتي عالي البروتين بالتمبيه المخمر والفاصولياء الخضراء وصلصة الفول السوداني.",
            summaryEn = "Protein-rich Indonesian warm salad combining crisp tempeh, green beans, egg, and peanut lime drizzle.",
            originHistoryAr = "جادو جادو طبق إندونيسي شهير يعني خليط الخضار الطازجة والبروتين المخمر.",
            originHistoryEn = "Jakarta favorite blending blanched garden vegetables, probiotic fermented tempeh, and peanut sauce.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 10,
            publishedAtEpochMs = 1796613000000L,
            structuredIngredients = listOf(
                si("شرائح تمبيه صويا مخمر مشوي", "Pan-seared fermented tempeh", 110.0, "110 غ", "110g", 210, 21.0, 9.5, 11.2, 5.5),
                si("بيضة مسلوقة", "Hard-boiled egg", 55.0, "بيضة", "1 egg", 72, 6.3, 0.4, 5.0, 0.0),
                si("فاصولياء خضراء وملفوف وخيار", "Steamed green beans, cabbage & cucumber", 150.0, "كوب ونصف", "1.5 cups", 45, 2.5, 9.5, 0.3, 3.8),
                si("صلصة فول سوداني بالليمون", "Light peanut-lime dressing", 20.0, "ملعقة كبيرة", "1 tbsp", 95, 3.8, 3.5, 7.6, 1.1)
            ),
            stepsAr = listOf(
                "اسلق الفاصولياء الخضراء 4 دقائق وحمّر شرائح التمبيه في مقلاة غير لاصقة.",
                "رتب الخضار مع البيضة والتمبيه واسكب صلصة الفول السوداني بالليمون."
            ),
            stepsEn = listOf(
                "Blanch green beans 4 minutes and pan-sear tempeh slices until golden.",
                "Assemble greens, beans, tempeh, and boiled egg with light lime-peanut sauce."
            ),
            allergens = listOf("Soy", "Peanuts", "Eggs"),
            dietaryTags = listOf("Vegetarian", "High Protein", "High Fiber"),
            cookingMethods = listOf(CookingMethod.STEAMED, CookingMethod.SAUTEED),
            veganOptionAr = "احذف البيضة لإعداد وصفة نباتية صرفة 100%.",
            veganOptionEn = "Omit the boiled egg for a 100% plant-based vegan meal."
        ),
        // --- EUROPEAN ---
        worldRecipe(
            id = "global_it_caprese_chicken",
            cuisineId = "italian",
            titleAr = "دجاج كابريزي إيطالي بالطماطم والريحان والكينوا",
            titleEn = "Italian Balsamic Caprese Chicken & Quinoa",
            nativeName = "Pollo alla Caprese",
            summaryAr = "صدر دجاج مشوي مغطى بالطماطم الكرزية والريحان وجبن الموزاريلا الخفيف والبلسميك.",
            summaryEn = "Seared chicken breast topped with cherry tomatoes, fresh basil, light mozzarella, and balsamic.",
            originHistoryAr = "يستلهم ألوان جزيرة كابري الإيطالية الطازجة مع موازنة البروتين والكربوهيدرات.",
            originHistoryEn = "Captures the bright basil-tomato profile of Capri in a balanced high-protein skillet.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 8,
            cookMinutes = 14,
            publishedAtEpochMs = 1796612000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مشوي", "Herb-seared chicken breast", 145.0, "145 غ", "145g", 228, 41.5, 0.0, 4.8, 0.0),
                si("طماطم كرزية وريحان وبلسميك", "Cherry tomatoes, basil & balsamic", 110.0, "3/4 كوب", "3/4 cup", 34, 1.1, 6.8, 0.3, 1.5),
                si("موزاريلا خفيفة", "Part-skim fresh mozzarella", 35.0, "35 غ", "35g", 88, 7.8, 1.0, 5.6, 0.0),
                si("كينوا أو معكرونة قمح كامل", "Cooked quinoa or whole-wheat pasta", 75.0, "نصف كوب", "1/2 cup", 92, 3.3, 16.5, 1.3, 2.2)
            ),
            stepsAr = listOf(
                "اشوِ الدجاج 5 دقائق لكل جهة ثم أضف شرائح الموزاريلا والطماطم الكرزية دقيقتين حتى تذوب.",
                "زين بالريحان الطازج وقطرات الخل البلسمي وقدمه مع الكينوا."
            ),
            stepsEn = listOf(
                "Sear seasoned chicken breast 5 minutes per side; melt light mozzarella with cherry tomatoes on top.",
                "Finish with torn fresh basil leaves and balsamic reduction alongside quinoa."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Gluten-Free", "High Protein", "Mediterranean"),
            cookingMethods = listOf(CookingMethod.GRILLED, CookingMethod.SAUTEED)
        ),
        worldRecipe(
            id = "global_fr_nicoise_salad",
            cuisineId = "french",
            titleAr = "سلطة نيسواز الفرنسية بالتونة والفاصولياء الخضراء",
            titleEn = "French Provençal Salade Niçoise Bowl",
            nativeName = "Salade Niçoise",
            summaryAr = "وجبة متوسطية أنيقة تجمع التونة والبيض والفاصولياء الخضراء والخردل الفرنسي.",
            summaryEn = "Classic Côte d'Azur platter of tuna, crisp green beans, egg, olives, and Dijon mustard vinaigrette.",
            originHistoryAr = "من أشهر أطباق مدينة نيس الفرنسية الغنية بالأوميغا 3 والبروتين دون أي كريمة.",
            originHistoryEn = "Provençal Riviera classic delivering lean protein and olive polyphenols with zero heavy cream.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 12,
            cookMinutes = 6,
            publishedAtEpochMs = 1796611000000L,
            structuredIngredients = listOf(
                si("تونة مصفاة بالماء أو مشوية", "Albacore tuna steak / water-packed", 130.0, "130 غ", "130g", 162, 35.0, 0.0, 1.8, 0.0),
                si("بيضة مسلوقة", "Soft-boiled egg", 55.0, "بيضة", "1 egg", 72, 6.3, 0.4, 5.0, 0.0),
                si("فاصولياء خضراء وخس وطماطم", "Haricots verts, lettuce & tomatoes", 160.0, "كوب ونصف", "1.5 cups", 46, 2.4, 9.5, 0.3, 3.6),
                si("زيت زيتون وخردل ديجون وزيتون", "Dijon vinaigrette & olives", 20.0, "ملعقة + 5 زيتونات", "1 tbsp + 5 olives", 76, 0.2, 0.8, 7.8, 0.4)
            ),
            stepsAr = listOf(
                "اسلق الفاصولياء الخضراء 4 دقائق وبردها بالماء المثلج للحفاظ على لونها الأخضر.",
                "رتب الخس والطماطم والتونة والبيضة والفاصولياء واسكب تتبيلة خردل ديجون بالليمون."
            ),
            stepsEn = listOf(
                "Blanch haricots verts for 4 minutes and shock in cold water.",
                "Arrange crisp greens, tomato, tuna, halved boiled egg, olives, and whisked Dijon-lemon dressing."
            ),
            allergens = listOf("Fish", "Eggs"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Low Carb"),
            cookingMethods = listOf(CookingMethod.RAW_FRESH, CookingMethod.STEAMED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_es_seafood_paella",
            cuisineId = "spanish",
            titleAr = "باييا إسبانية خفيفة بالزعفران والمأكولات البحرية",
            titleEn = "Spanish Saffron Seafood & Chickpea Light Paella",
            nativeName = "Paella Ligera",
            summaryAr = "روبيان وبازلاء وفلفل أحمر مطهو بالزعفران والبابريكا المدخنة.",
            summaryEn = "Smoked paprika and saffron rice pan loaded with shrimp, sweet peas, and roasted bell peppers.",
            originHistoryAr = "نشأت في فالنسيا لتجمع خيرات الساحل والحقول في مقلاة مسطحة واحدة.",
            originHistoryEn = "Valencian skillet tradition uniting aromatic saffron broth, sweet peas, and fresh seafood.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 12,
            cookMinutes = 20,
            publishedAtEpochMs = 1796610000000L,
            structuredIngredients = listOf(
                si("روبيان وبلح بحر أو دجاج", "Shrimp & seafood medley", 150.0, "150 غ", "150g", 148, 31.8, 1.1, 1.5, 0.0),
                si("أرز بالزعفران والبابريكا", "Saffron-infused rice", 115.0, "نصف كوب + ملعقة", "2/3 cup cooked", 148, 3.1, 32.0, 0.6, 0.8),
                si("بازلاء خضراء وفلفل أحمر وحمص", "Green peas, red pepper & chickpeas", 100.0, "3/4 كوب", "3/4 cup", 92, 5.1, 16.0, 0.9, 4.4),
                si("زيت زيتون إسباني", "Spanish olive oil", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0)
            ),
            stepsAr = listOf(
                "شوّح الفلفل والثوم والبابريكا المدخنة ثم أضف الأرز والبازلاء ومرق الزعفران 15 دقيقة.",
                "وزع الروبيان على السطح واتركه 5 دقائق حتى ينضج وقدمه بالليمون."
            ),
            stepsEn = listOf(
                "Sauté peppers, garlic, and smoked paprika; simmer rice and peas in saffron broth 15 minutes.",
                "Nestle shrimp on top for the final 5 minutes until pink and serve with lemon wedges."
            ),
            allergens = listOf("Shellfish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.SAUTEED, CookingMethod.SLOW_COOKED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_gr_souvlaki_tzatziki",
            cuisineId = "greek",
            titleAr = "سوفلاكي يوناني مشوي مع صلصة تزاتزيكي خفيفة",
            titleEn = "Greek Oregano Chicken Souvlaki & Tzatziki Bowl",
            nativeName = "Σουβλάκι κοτόπουλο",
            summaryAr = "دجاج بالأوريغانو والليمون يقدم مع سلطة الخيار والطماطم والزبادي اليوناني.",
            summaryEn = "Lemon-oregano grilled chicken skewers paired with cucumber tzatziki and tomato-olive salad.",
            originHistoryAr = "نموذج حي لغذاء البحر الأبيض المتوسط الغني بالبروتين والبروبيوتيك والألياف.",
            originHistoryEn = "Mediterranean staple showcasing probiotics from strained Greek yogurt and heart-healthy herbs.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 12,
            publishedAtEpochMs = 1796609000000L,
            structuredIngredients = listOf(
                si("أسياخ دجاج بالأوريغانو", "Oregano-lemon grilled chicken", 145.0, "145 غ", "145g", 228, 41.5, 0.0, 4.8, 0.0),
                si("زبادي يوناني وخيار وشبت", "Greek yogurt cucumber tzatziki", 85.0, "ثلث كوب", "1/3 cup", 68, 8.2, 3.8, 1.8, 0.5),
                si("طماطم وخيار وزيتون كالاماتا", "Tomato, cucumber & olives", 130.0, "كوب", "1 cup", 58, 1.2, 5.5, 3.8, 1.8),
                si("خبز بيتا أسمر صغير", "Small whole-wheat pita", 40.0, "نصف رغيف", "1/2 pita", 96, 3.5, 19.0, 0.8, 2.8)
            ),
            stepsAr = listOf(
                "اشوِ الدجاج المتبل بالليمون والأوريغانو والثوم 10 دقائق.",
                "امزج الزبادي مع الخيار المبشور المصفى والشبت وقدمه مع السلطة والبيتا الأسمر."
            ),
            stepsEn = listOf(
                "Grill oregano-lemon chicken skewers 10 minutes until golden.",
                "Serve with strained yogurt-cucumber-dill tzatziki, Kalamata salad, and warm whole-wheat pita."
            ),
            allergens = listOf("Dairy", "Wheat/Gluten"),
            dietaryTags = listOf("High Protein", "Mediterranean", "Probiotic"),
            cookingMethods = listOf(CookingMethod.GRILLED)
        ),
        worldRecipe(
            id = "global_tr_menemen_eggs",
            cuisineId = "turkish",
            titleAr = "منمن تركي بالبيض والطماطم والفلفل المشوي",
            titleEn = "Turkish Herb-Spiced Menemen Breakfast Skillet",
            nativeName = "Sebzeli Menemen",
            summaryAr = "فطور تركي سريع غني بالخضار والبيض والتوابل الدافئة والنعناع.",
            summaryEn = "Soft scrambled farm eggs folded into sautéed Turkish peppers, tomatoes, and Aleppo pepper.",
            originHistoryAr = "من أشهر وجبات الإفطار في إسطنبول وأنطاليا، مثالي وسريع في مقلاة واحدة.",
            originHistoryEn = "Beloved Anatolian one-pan breakfast packed with antioxidants and quality egg protein.",
            category = FoodCategoryFilter.BREAKFAST,
            prepMinutes = 6,
            cookMinutes = 10,
            publishedAtEpochMs = 1796608000000L,
            structuredIngredients = listOf(
                si("بيض طازج", "Whole eggs", 110.0, "بيضتان", "2 eggs", 144, 12.6, 0.8, 10.0, 0.0),
                si("طماطم مفرومة وفلفل أخضر", "Diced tomatoes & green pepper", 160.0, "كوب وربع", "1.25 cups", 40, 1.8, 8.6, 0.3, 2.3),
                si("زيت زيتون وسماق ونعناع", "Olive oil & Anatolian herbs", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0),
                si("جبن قريش أو أبيض قليل الدسم", "Low-fat white cheese", 30.0, "30 غ", "30g", 45, 5.2, 1.0, 2.2, 0.0)
            ),
            stepsAr = listOf(
                "شوّح الفلفل والطماطم في زيت الزيتون 6 دقائق حتى تتبخر السوائل الزائدة.",
                "أضف البيض وقلبه برفق 3 دقائق ثم رُش السماق والجبن والنعناع."
            ),
            stepsEn = listOf(
                "Soften diced green pepper and ripe tomatoes in olive oil for 6 minutes until thickened.",
                "Gently fold in beaten eggs until silky curds form; finish with sumac, white cheese, and mint."
            ),
            allergens = listOf("Eggs", "Dairy"),
            dietaryTags = listOf("Vegetarian", "Gluten-Free", "Low Carb"),
            cookingMethods = listOf(CookingMethod.SAUTEED),
            imageResId = R.drawable.food_avocado_labneh_1796849255502
        ),
        worldRecipe(
            id = "global_de_rye_mustard_salmon",
            cuisineId = "german",
            titleAr = "سلمون ألماني بالخردل والشبت مع سلطة الملفوف المخمر",
            titleEn = "German Mustard-Dill Salmon & Kraut Rye Plate",
            nativeName = "Senflachs mit Vollkornbrot",
            summaryAr = "مزيج البروبيوتيك في الساوركراوت مع أوميغا 3 وخبز الجاودار المشبع.",
            summaryEn = "Grain-mustard crusted salmon served with probiotic sauerkraut and crisp whole-grain rye.",
            originHistoryAr = "يوفر الملفوف المخمر الألماني بكتيريا نافعة ممتازة للأمعاء مع الجاودار الكامل.",
            originHistoryEn = "Harnesses traditional German fermented sauerkraut and whole rye alongside Nordic fish.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 8,
            cookMinutes = 14,
            publishedAtEpochMs = 1796607000000L,
            structuredIngredients = listOf(
                si("فيليه سلمون بالخردل والشبت", "Mustard-dill baked salmon", 145.0, "145 غ", "145g", 268, 33.0, 1.0, 14.2, 0.2),
                si("ملفوف مخمر ساوركراوت وتفاح", "Raw sauerkraut & diced apple", 110.0, "3/4 كوب", "3/4 cup", 44, 1.2, 9.8, 0.2, 3.6),
                si("شريحة خبز جاودار كامل", "Whole-grain dark rye slice", 45.0, "شريحة واحدة", "1 slice", 112, 3.8, 21.2, 1.1, 3.8)
            ),
            stepsAr = listOf(
                "امزج الخردل الخشن والشبت وادهن به السلمون واخبزه 13 دقيقة.",
                "قدمه بجانب الساوركراوت الطازج غير المبستر وخبز الجاودار الكامل."
            ),
            stepsEn = listOf(
                "Coat salmon with grainy mustard and chopped dill; bake at 200°C for 13 minutes.",
                "Plate with crisp probiotic sauerkraut, apple slices, and toasted dark rye bread."
            ),
            allergens = listOf("Fish", "Wheat/Gluten"),
            dietaryTags = listOf("High Protein", "Probiotic", "Omega-3"),
            cookingMethods = listOf(CookingMethod.BAKED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_gb_herb_cod_peas",
            cuisineId = "british",
            titleAr = "سمك قد بريطاني مخبوز بالأعشاب مع بازلاء النعناع",
            titleEn = "British Oven-Baked Herb Cod & Minted Crushed Peas",
            nativeName = "Herb Cod & Minted Peas",
            summaryAr = "بديل صحي خفيف للفيش آند تشيبس: سمك مخبوز بقشرة ليمون وأعشاب مع بازلاء مهروسة.",
            summaryEn = "Crisp lemon-herb baked Atlantic cod paired with vibrant crushed mint peas and roasted wedges.",
            originHistoryAr = "إعادة صياغة صحية للوجبة الساحلية البريطانية توفر 60% من السعرات الحرارية.",
            originHistoryEn = "Healthy coastal British remake trimming deep-fried batter in favor of clean oven-baking.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 10,
            cookMinutes = 16,
            publishedAtEpochMs = 1796606000000L,
            structuredIngredients = listOf(
                si("فيليه سمك قد أبيض", "Wild Atlantic cod fillet", 170.0, "170 غ", "170g", 165, 36.0, 0.0, 1.4, 0.0),
                si("بازلاء خضراء مهروسة بالنعناع", "Crushed green peas & mint", 110.0, "3/4 كوب", "3/4 cup", 89, 5.9, 15.6, 0.4, 5.5),
                si("بطاطا مشوية بالفرن", "Oven-roasted potato wedges", 130.0, "حبة صغيرة", "1 small potato", 115, 2.8, 25.0, 0.8, 2.8)
            ),
            stepsAr = listOf(
                "اخبز شرائح البطاطا مع رشة إكليل جبل، ثم أضف سمك القد بالليمون آخر 12 دقيقة.",
                "اهرس البازلاء المسلوقة سريعاً مع أوراق النعناع وعصرة ليمون."
            ),
            stepsEn = listOf(
                "Roast rosemary potato wedges, adding lemon-dusted cod fillet for the final 12 minutes.",
                "Lightly crush steamed green peas with fresh mint leaves and black pepper."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.BAKED, CookingMethod.STEAMED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_pt_caldo_verde_fish",
            cuisineId = "portuguese",
            titleAr = "شوربة كالدو فيردي البرتغالية بالكرنب والسمك المشوي",
            titleEn = "Portuguese Caldo Verde Kale Soup & Garlic Fish",
            nativeName = "Caldo Verde",
            summaryAr = "مرق دافئ بالكرنب الأخضر والثوم وزيت الزيتون مع فيليه أبيض متبل بالكزبرة.",
            summaryEn = "Velvety kale-garlic broth alongside coriander-seared Atlantic white fish.",
            originHistoryAr = "تعتبر شوربة كالدو فيردي من أكثر الأطباق البرتغالية الغنية بمضادات الأكسدة والحديد.",
            originHistoryEn = "Northern Portugal's iconic comforting soup showcasing curly kale and heart-healthy olive oil.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 10,
            cookMinutes = 18,
            publishedAtEpochMs = 1796605000000L,
            structuredIngredients = listOf(
                si("فيليه سمك بالكزبرة والثوم", "Garlic-cilantro white fish", 150.0, "150 غ", "150g", 190, 34.0, 0.0, 5.4, 0.0),
                si("كرنب كايل وفاصولياء بيضاء", "Shredded kale & white beans", 140.0, "كوب وربع", "1.25 cups", 108, 7.0, 18.5, 0.7, 5.4),
                si("زيت زيتون برتغالي", "Portuguese olive oil", 5.0, "ملعقة صغيرة", "1 tsp", 40, 0.0, 0.0, 4.5, 0.0)
            ),
            stepsAr = listOf(
                "اطهُ الفاصولياء البيضاء والثوم ثم أضف شرائح الكرنب الرفيعة 6 دقائق.",
                "اشوِ السمك بالكزبرة والليمون وقدمه بجانب الحساء."
            ),
            stepsEn = listOf(
                "Simmer garlicky white bean broth and fold in thinly ribboned kale leaves for 6 minutes.",
                "Serve beside pan-seared cilantro-garlic fish fillet."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED, CookingMethod.SAUTEED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_ch_bircher_muesli",
            cuisineId = "swiss",
            titleAr = "بيرشر موسلي سويسري بالشوفان والتفاح والتوت",
            titleEn = "Original Swiss Bircher Overnight Oats & Berries",
            nativeName = "Birchermüesli",
            summaryAr = "الوصفة السويسرية الأصلية بالشوفان المنقوع والتفاح المبشور والزبادي واللوز.",
            summaryEn = "Dr. Bircher's Swiss alpine soaked oats with grated crisp apple, berries, yogurt, and almonds.",
            originHistoryAr = "ابتكره الطبيب السويسري ماكسيميليان بيرشر عام 1900 لتعزيز صحة المرضى بالألياف الحية.",
            originHistoryEn = "Developed around 1900 in Zurich by Dr. Maximilian Bircher-Benner as a whole-food vitality breakfast.",
            category = FoodCategoryFilter.BREAKFAST,
            prepMinutes = 8,
            cookMinutes = 0,
            publishedAtEpochMs = 1796604000000L,
            structuredIngredients = listOf(
                si("شوفان حبة كاملة", "Rolled whole oats", 45.0, "نصف كوب", "1/2 cup", 170, 5.8, 30.0, 3.0, 4.5),
                si("زبادي يوناني مصفى", "Plain strained Greek yogurt", 110.0, "نصف كوب", "1/2 cup", 88, 11.5, 4.5, 2.2, 0.0),
                si("تفاح مبشور وتوت أزرق", "Grated apple & blueberries", 100.0, "3/4 كوب", "3/4 cup", 54, 0.6, 13.8, 0.3, 2.8),
                si("شرائح لوز وبذور شيا", "Sliced almonds & chia", 12.0, "ملعقة كبيرة", "1 tbsp", 68, 2.4, 2.5, 5.6, 2.0)
            ),
            stepsAr = listOf(
                "انقع الشوفان مع التفاح المبشور والزبادي وعصير الليمون طوال الليل أو 30 دقيقة.",
                "زين الوجه بالتوت وشرائح اللوز والقرفة وقدمه بارداً."
            ),
            stepsEn = listOf(
                "Soak rolled oats with grated apple, yogurt, and lemon splash overnight or 30 minutes.",
                "Top with fresh blueberries, cinnamon, chia, and sliced almonds."
            ),
            allergens = listOf("Dairy", "Tree Nuts"),
            dietaryTags = listOf("Vegetarian", "High Fiber", "No-Cook"),
            cookingMethods = listOf(CookingMethod.RAW_FRESH),
            imageResId = R.drawable.food_berry_parfait_1796849255564
        ),
        worldRecipe(
            id = "global_se_dill_salmon_rye",
            cuisineId = "swedish",
            titleAr = "سلمون إسكندنافي سويدي بالشبت والبطاطا الجديدة",
            titleEn = "Swedish Dill-Roasted Salmon & Baby Potatoes",
            nativeName = "Ugnsbakad lax med dill",
            summaryAr = "سلمون مشوي بالفرن مع الشبت والليمون والبطاطا المسلوقة والتوت.",
            summaryEn = "Scandinavian oven-roasted salmon with fresh dill, baby potatoes, and pickled cucumber.",
            originHistoryAr = "يجسد النظام الغذائي الإسكندنافي الشهير لصحة القلب وصفاء الذهن.",
            originHistoryEn = "Reflects the Nordic diet emphasizing cold-water omega-3 salmon, root veggies, and fresh dill.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 8,
            cookMinutes = 16,
            publishedAtEpochMs = 1796603000000L,
            structuredIngredients = listOf(
                si("فيليه سلمون بالشبت والليمون", "Dill & lemon salmon fillet", 150.0, "150 غ", "150g", 280, 34.0, 0.0, 15.0, 0.0),
                si("بطاطا صغيرة مسلوقة", "Steamed baby potatoes", 120.0, "4 حبات صغيرة", "4 baby potatoes", 98, 2.4, 22.0, 0.2, 2.2),
                si("خيار مخلل سريع وشبت", "Quick cucumber & dill salad", 90.0, "نصف كوب", "1/2 cup", 16, 0.6, 3.2, 0.1, 0.9)
            ),
            stepsAr = listOf(
                "اشوِ السلمون مع شرائح الليمون والشبت الطازج 14 دقيقة.",
                "اسلق البطاطا الصغيرة وقدّمها مع سلطة الخيار والخل الخفيف."
            ),
            stepsEn = listOf(
                "Roast salmon topped with lemon slices and fresh dill fronds for 14 minutes.",
                "Serve beside steamed dill baby potatoes and crisp vinegar cucumber ribbons."
            ),
            allergens = listOf("Fish"),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "Omega-3"),
            cookingMethods = listOf(CookingMethod.BAKED, CookingMethod.STEAMED),
            imageResId = R.drawable.img_recipe_salmon
        ),
        worldRecipe(
            id = "global_ru_buckwheat_kefir",
            cuisineId = "russian",
            titleAr = "وعاء الحنطة السوداء الروسي مع الفطر والدجاج",
            titleEn = "Russian Grechka Buckwheat & Mushroom Skillet",
            nativeName = "Гречка с грибами",
            summaryAr = "حبوب الحنطة السوداء المحمصة الخالية من الغلوتين مع فطر البوتون والبصل والشبت.",
            summaryEn = "Nutty roasted buckwheat groats sautéed with forest mushrooms, dill, and grilled chicken.",
            originHistoryAr = "الحنطة السوداء (غريتشيكا) غذاء رئيسي في أوروبا الشرقية لغناها بالروتين والمغنيسيوم.",
            originHistoryEn = "Eastern European staple grain prized for its nutty aroma, rutin antioxidants, and zero gluten.",
            category = FoodCategoryFilter.LUNCH,
            prepMinutes = 8,
            cookMinutes = 16,
            publishedAtEpochMs = 1796602000000L,
            structuredIngredients = listOf(
                si("صدر دجاج مشوي", "Sliced grilled chicken", 130.0, "130 غ", "130g", 204, 37.5, 0.0, 4.3, 0.0),
                si("حنطة سوداء مطبوخة غريتشيكا", "Cooked roasted buckwheat", 135.0, "3/4 كوب", "3/4 cup", 125, 4.6, 26.8, 0.8, 3.7),
                si("فطر طازج وشبت وبصل", "Sautéed mushrooms & fresh dill", 110.0, "كوب", "1 cup", 34, 3.0, 5.1, 0.5, 1.8)
            ),
            stepsAr = listOf(
                "اطهُ الحنطة السوداء في ماء مملح خفيف 14 دقيقة حتى تتفتح الحبوب.",
                "شوّح الفطر والبصل وأضفه فوق الحنطة والدجاج المشوي مع الشبت."
            ),
            stepsEn = listOf(
                "Simmer toasted buckwheat groats in lightly salted water for 14 minutes.",
                "Fold in caramelized mushrooms and onions; serve topped with sliced chicken and fresh dill."
            ),
            allergens = emptyList(),
            dietaryTags = listOf("Gluten-Free", "Dairy-Free", "High Protein"),
            cookingMethods = listOf(CookingMethod.BOILED, CookingMethod.SAUTEED)
        ),
        worldRecipe(
            id = "global_ua_beet_bean_borscht",
            cuisineId = "ukrainian",
            titleAr = "حساء بورشت أوكراني غني بالشمندر والفاصولياء",
            titleEn = "Ukrainian Hearty Beet & Kidney Bean Borscht",
            nativeName = "Український борщ",
            summaryAr = "شوربة الشمندر والملفوف والفاصولياء الحمراء المفعمة بمضادات الأكسدة والألياف.",
            summaryEn = "Ruby-red heritage soup simmered with beets, cabbage, kidney beans, dill, and light yogurt.",
            originHistoryAr = "طبق مدرج في قائمة اليونسكو للتراث الثقافي الأوكراني، مليء بالخضار الجذرية.",
            originHistoryEn = "UNESCO-recognized Ukrainian culinary treasure packed with nitrate-rich beets and legumes.",
            category = FoodCategoryFilter.DINNER,
            prepMinutes = 14,
            cookMinutes = 24,
            publishedAtEpochMs = 1796601000000L,
            structuredIngredients = listOf(
                si("شمندر وملفوف وجزر", "Grated beets, cabbage & carrots", 190.0, "كوب ونصف", "1.5 cups", 68, 2.5, 15.2, 0.3, 5.0),
                si("فاصولياء حمراء مسلوقة", "Cooked red kidney beans", 110.0, "نصف كوب + ملعقة", "2/3 cup", 140, 9.6, 25.0, 0.5, 7.2),
                si("زبادي خفيف وشبت", "Light yogurt dollop & dill", 35.0, "ملعقتان", "2 tbsp", 26, 2.8, 1.5, 0.8, 0.0)
            ),
            stepsAr = listOf(
                "اطهُ الشمندر والجزر والملفوف مع معجون الطماطم والثوم في المرق 18 دقيقة.",
                "أضف الفاصولياء الحمراء 5 دقائق ثم قدّمه دافئاً مع ملعقة زبادي وشبت."
            ),
            stepsEn = listOf(
                "Simmer shredded beets, carrots, cabbage, and tomato paste in broth for 18 minutes.",
                "Stir in kidney beans for 5 minutes; serve topped with fresh dill and cool yogurt."
            ),
            allergens = listOf("Dairy"),
            dietaryTags = listOf("Vegetarian", "Gluten-Free", "High Fiber"),
            cookingMethods = listOf(CookingMethod.SLOW_COOKED),
            veganOptionAr = "استبدل الزبادي برشة خل تفاح وشبت ليكون نباتياً 100%.",
            veganOptionEn = "Omit yogurt dollop for a 100% plant-based vegan borscht."
        )
    )
}
