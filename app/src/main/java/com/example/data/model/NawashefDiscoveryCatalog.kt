package com.example.data.model

import com.example.R

enum class FoodCategoryFilter(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    BREAKFAST("فطور", "Breakfast"),
    LUNCH("غداء", "Lunch"),
    DINNER("عشاء", "Dinner"),
    DESSERTS("حلويات صحية", "Healthy Desserts"),
    DRINKS("مشروبات", "Drinks"),
    SNACKS("سناكات", "Snacks")
}

enum class DiscoverGoalFilter(val arLabel: String, val enLabel: String) {
    ALL("جميع الأهداف", "All Goals"),
    LOSE_WEIGHT("إنقاص الوزن", "Lose Weight"),
    GAIN_MUSCLE("بناء العضلات", "Build Muscle"),
    MAINTAIN("الحفاظ على الوزن", "Maintain Weight"),
    EAT_HEALTHY("تغذية صحية", "Eat Healthy"),
    QUICK_HEALTHY("وجبات سريعة صحية", "Quick Healthy Meals"),
    HIGH_PROTEIN("عالي البروتين", "High Protein")
}

enum class RecipeCuisineRegion(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    EASTERN("شرقي", "Eastern"),
    WESTERN("غربي", "Western")
}

enum class RecipeDifficulty(val arLabel: String, val enLabel: String) {
    EASY("سهل", "Easy"),
    MEDIUM("متوسط", "Medium")
}

enum class DietaryStyleOption(
    val code: String,
    val arLabel: String,
    val enLabel: String,
    val arDesc: String,
    val enDesc: String
) {
    SEAFOOD("SEAFOOD", "بحري", "Seafood", "غني بأوميغا 3 والأسماك الطازجة", "Rich in omega-3 & fresh seafood"),
    HIGH_PROTEIN("HIGH_PROTEIN", "لحوم", "High Protein", "دعم مثالي لبناء العضلات والشبع", "Optimized for lean meat, protein & satiety"),
    VEGAN("VEGAN", "نباتي", "Vegan", "مكونات نباتية 100% خالية من المنتجات الحيوانية", "100% plant-based, zero animal ingredients"),
    KETO("KETO", "كيتو", "Keto", "كربوهيدرات منخفضة جداً ودهون صحية", "Very low carb & healthy fats"),
    LOW_CARB("LOW_CARB", "صحي", "Healthy Low Carb", "تركيز على البروتين والخضار والدهون الصحية", "Clean eating with veggies & healthy fats"),
    BALANCED("BALANCED", "متوازن", "Balanced", "توزيع متوازن للبروتين والكربوهيدرات والدهون", "Balanced protein, carbs, and healthy fats"),
    VEGETARIAN("VEGETARIAN", "نباتي مرن", "Vegetarian", "خيارات نباتية غنية بالبيض والألبان والبقوليات", "Plant-forward with eggs, dairy & legumes"),
    NO_PREFERENCE("NO_PREFERENCE", "لا يوجد تفضيل", "No Preference", "مفتوح لجميع الخيارات الغذائية الصحية", "Open to all healthy nutrition options");

    companion object {
        val onboardingGridOptions: List<DietaryStyleOption> = listOf(
            SEAFOOD, HIGH_PROTEIN, VEGAN, KETO, LOW_CARB, BALANCED
        )

        fun fromRaw(raw: String?): DietaryStyleOption =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) } ?: BALANCED
    }
}

data class DetailedGoalOption(
    val code: String,
    val arLabel: String,
    val enLabel: String,
    val mappedGoal: NutritionGoal
)

data class PreferenceChoice(
    val id: String,
    val arLabel: String,
    val enLabel: String,
    val emoji: String,
    val imageResId: Int = R.drawable.img_hero_meal
)

data class DiscoveryRecipe(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val cuisineAr: String,
    val cuisineEn: String,
    val category: FoodCategoryFilter,
    val goalTags: List<DiscoverGoalFilter>,
    val difficulty: RecipeDifficulty,
    val prepMinutes: Int,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val imageResId: Int,
    val publishedAtEpochMs: Long,
    val ingredientsAr: List<String>,
    val ingredientsEn: List<String>,
    val stepsAr: List<String>,
    val stepsEn: List<String>,
    val allergens: List<String> = emptyList(),
    val isFeaturedDayRecipe: Boolean = false,
    val cuisineRegion: RecipeCuisineRegion = RecipeCuisineRegion.WESTERN,
    val nativeName: String = "",
    val countryCode: String = "",
    val countryAr: String = cuisineAr,
    val countryEn: String = cuisineEn,
    val worldRegion: WorldRegion = if (cuisineRegion == RecipeCuisineRegion.EASTERN) WorldRegion.ARAB else WorldRegion.OTHER,
    val cuisineId: String = "",
    val originHistoryAr: String = "",
    val originHistoryEn: String = "",
    val cookMinutes: Int = 0,
    val servings: Int = 1,
    val fiberG: Double = 4.0,
    val toolsAr: List<String> = emptyList(),
    val toolsEn: List<String> = emptyList(),
    val cookingMethods: List<CookingMethod> = emptyList(),
    val dietaryTags: List<String> = emptyList(),
    val substitutionsAr: String = "",
    val substitutionsEn: String = "",
    val veganOptionAr: String = "",
    val veganOptionEn: String = "",
    val glutenFreeOptionAr: String = "",
    val glutenFreeOptionEn: String = "",
    val recipeSource: String = "Nawashef Culinary Editorial",
    val nutritionSource: String = "USDA FoodData Central & Regional Tables",
    val reliabilityGrade: ReliabilityGrade = ReliabilityGrade.CALCULATED,
    val verificationStatus: VerificationStatus = VerificationStatus.REVIEWED,
    val structuredIngredients: List<StructuredIngredient> = emptyList()
) {
    fun title(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
    fun summary(isArabic: Boolean): String = if (isArabic) summaryAr else summaryEn
    fun cuisine(isArabic: Boolean): String = if (isArabic) cuisineAr else cuisineEn
    fun ingredients(isArabic: Boolean): List<String> = if (isArabic) ingredientsAr else ingredientsEn
    fun steps(isArabic: Boolean): List<String> = if (isArabic) stepsAr else stepsEn
    fun originHistory(isArabic: Boolean): String = if (isArabic) originHistoryAr else originHistoryEn
    fun tools(isArabic: Boolean): List<String> = if (isArabic) toolsAr else toolsEn
    fun substitutions(isArabic: Boolean): String = if (isArabic) substitutionsAr else substitutionsEn
    fun veganOption(isArabic: Boolean): String = if (isArabic) veganOptionAr else veganOptionEn
    fun glutenFreeOption(isArabic: Boolean): String = if (isArabic) glutenFreeOptionAr else glutenFreeOptionEn
    fun resolvedCuisineId(): String =
        cuisineId.ifBlank { GlobalCuisinesCatalog.findByIdOrName(cuisineEn)?.id ?: GlobalCuisinesCatalog.findByIdOrName(cuisineAr)?.id ?: "" }

    fun toSavedRecipe(isArabic: Boolean): SavedRecipe = SavedRecipe(
        id = id,
        title = title(isArabic),
        cuisine = cuisine(isArabic),
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        fiberG = fiberG,
        prepMinutes = prepMinutes,
        ingredients = ingredients(isArabic),
        steps = steps(isArabic),
        tags = goalTags.map { if (isArabic) it.arLabel else it.enLabel },
        source = "DISCOVERY"
    )
}

object NawashefDiscoveryCatalog {
    val detailedGoalChoices: List<DetailedGoalOption> = listOf(
        DetailedGoalOption("LOSE_WEIGHT", "خسارة الوزن", "Lose weight", NutritionGoal.LOSE_WEIGHT),
        DetailedGoalOption("GAIN_WEIGHT", "زيادة الوزن", "Gain weight healthily", NutritionGoal.GAIN_MUSCLE),
        DetailedGoalOption("GAIN_MUSCLE", "بناء العضلات", "Build muscle", NutritionGoal.GAIN_MUSCLE),
        DetailedGoalOption("MAINTAIN", "المحافظة على الوزن", "Maintain my weight", NutritionGoal.MAINTAIN),
        DetailedGoalOption("IMPROVE_HEALTH", "تحسين الصحة العامة", "Improve overall health", NutritionGoal.EAT_HEALTHY),
        DetailedGoalOption("ORGANIZE_NUTRITION", "تنظيم التغذية", "Organize nutrition & daily meals", NutritionGoal.EAT_HEALTHY),
        DetailedGoalOption("LIVE_HEALTHIER", "أعيش حياة صحية أكثر", "Live a healthier lifestyle", NutritionGoal.EAT_HEALTHY),
        DetailedGoalOption("BOOST_ENERGY", "زيادة الطاقة والنشاط", "Boost daily energy", NutritionGoal.EAT_HEALTHY)
    )

    val allergyChoices: List<PreferenceChoice> = listOf(
        PreferenceChoice("Dairy", "الحليب ومشتقاته", "Dairy / Milk", "🥛", R.drawable.img_slide_recipes),
        PreferenceChoice("Wheat/Gluten", "الغلوتين والقمح", "Gluten / Wheat", "🌾", R.drawable.img_slide_recipes),
        PreferenceChoice("Tree Nuts", "المكسرات", "Tree Nuts", "🌰", R.drawable.food_berry_parfait_1796849255564),
        PreferenceChoice("Peanuts", "الفول السوداني", "Peanuts", "🥜", R.drawable.food_berry_parfait_1796849255564),
        PreferenceChoice("Eggs", "البيض", "Eggs", "🥚", R.drawable.img_hero_meal),
        PreferenceChoice("Fish", "الأسماك", "Fish", "🐟", R.drawable.img_recipe_salmon),
        PreferenceChoice("Shellfish", "المأكولات البحرية", "Shellfish", "🦐", R.drawable.img_recipe_salmon),
        PreferenceChoice("Soy", "الصويا", "Soy", "🫘", R.drawable.img_slide_community),
        PreferenceChoice("Sesame", "السمسم", "Sesame", "⚪", R.drawable.img_slide_community)
    )

    val favoriteFoodChoices: List<PreferenceChoice> = listOf(
        PreferenceChoice("Vegetables", "الخضروات", "Vegetables", "🥗", R.drawable.img_hero_meal),
        PreferenceChoice("Fruits", "الفواكه", "Fruits", "🍓", R.drawable.img_slide_recipes),
        PreferenceChoice("Grains", "الحبوب الكاملة", "Whole Grains", "🌾", R.drawable.food_avocado_labneh_1796849255502),
        PreferenceChoice("Meat", "اللحوم", "Lean Meat", "🥩", R.drawable.img_slide_scanner),
        PreferenceChoice("Chicken", "الدجاج", "Chicken", "🍗", R.drawable.img_hero_meal),
        PreferenceChoice("Fish", "الأسماك", "Fish & Seafood", "🐟", R.drawable.img_recipe_salmon),
        PreferenceChoice("Dairy", "منتجات الألبان", "Dairy", "🧀", R.drawable.img_slide_recipes),
        PreferenceChoice("Legumes", "البقوليات", "Legumes", "🫘", R.drawable.img_slide_community),
        PreferenceChoice("Nuts", "المكسرات", "Nuts & Seeds", "🥜", R.drawable.food_berry_parfait_1796849255564)
    )

    val dislikedFoodChoices: List<PreferenceChoice> = listOf(
        PreferenceChoice("Fried Food", "الأطعمة المقلية", "Fried Foods", "🍟", R.drawable.img_slide_scanner),
        PreferenceChoice("Added Sugar", "السكريات المضافة", "Added Sugars", "🧁", R.drawable.img_slide_recipes),
        PreferenceChoice("Spicy Food", "الأطعمة الحارة", "Spicy Foods", "🌶️", R.drawable.img_hero_meal),
        PreferenceChoice("Red Meat", "اللحوم الحمراء", "Red Meat", "🥩", R.drawable.img_slide_scanner),
        PreferenceChoice("Seafood", "المأكولات البحرية", "Seafood", "🦐", R.drawable.img_recipe_salmon),
        PreferenceChoice("Heavy Dairy", "الألبان كاملة الدسم", "Heavy Dairy", "🧀", R.drawable.img_slide_recipes),
        PreferenceChoice("Legumes", "البقوليات", "Legumes", "🫘", R.drawable.img_slide_community),
        PreferenceChoice("Raw Onion", "البصل والثوم النيء", "Raw Onion & Garlic", "🧅", R.drawable.img_hero_meal)
    )

    val cuisineChoices: List<PreferenceChoice> = listOf(
        PreferenceChoice("Jordanian", "الأردني", "Jordanian", "🇯🇴", R.drawable.img_slide_recipes),
        PreferenceChoice("Arabic", "العربي", "Arabic / Levantine", "🫒", R.drawable.img_slide_community),
        PreferenceChoice("Mediterranean", "المتوسطي", "Mediterranean", "🍋", R.drawable.img_hero_meal),
        PreferenceChoice("Italian", "الإيطالي", "Italian", "🍝", R.drawable.img_recipe_salmon),
        PreferenceChoice("Asian", "الآسيوي", "Asian", "🥢", R.drawable.img_slide_scanner),
        PreferenceChoice("Indian", "الهندي", "Indian", "🍛", R.drawable.food_grilled_bowl_1796849263737),
        PreferenceChoice("Mexican", "المكسيكي", "Mexican", "🥑", R.drawable.img_hero_meal),
        PreferenceChoice("ALL_CUISINES", "جميع المطابخ", "All Cuisines", "🌍", R.drawable.img_slide_recipes)
    )

    fun foodImageForId(idOrLabel: String): Int {
        val key = idOrLabel.trim()
        return favoriteFoodChoices.firstOrNull {
            it.id.equals(key, true) || it.arLabel.equals(key, true) || it.enLabel.equals(key, true)
        }?.imageResId ?: R.drawable.img_hero_meal
    }

    fun foodLabelForId(idOrLabel: String, isArabic: Boolean): String {
        val key = idOrLabel.trim()
        val match = (favoriteFoodChoices + dislikedFoodChoices + allergyChoices + cuisineChoices).firstOrNull {
            it.id.equals(key, true) || it.arLabel.equals(key, true) || it.enLabel.equals(key, true)
        }
        return if (match != null) (if (isArabic) match.arLabel else match.enLabel) else key
    }

    private val coreBuiltInRecipes: List<DiscoveryRecipe> = listOf(
        DiscoveryRecipe(
            id = "disc_salmon_quinoa",
            titleAr = "فيليه سلمون مشوي مع كينوا وأفوكادو",
            titleEn = "Grilled Salmon, Sweet Potato & Quinoa Bowl",
            summaryAr = "وجبة غنية بأوميغا 3 وبروتين عالي وتوازن مثالي للأحماض الدهنية الصحية.",
            summaryEn = "Omega-3 rich grilled salmon over herb quinoa, sweet potato, and fresh arugula.",
            cuisineAr = "متوسطي",
            cuisineEn = "Mediterranean",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(
                DiscoverGoalFilter.GAIN_MUSCLE,
                DiscoverGoalFilter.HIGH_PROTEIN,
                DiscoverGoalFilter.EAT_HEALTHY
            ),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 25,
            calories = 540,
            proteinG = 42.0,
            carbsG = 44.0,
            fatG = 21.0,
            imageResId = R.drawable.img_recipe_salmon,
            publishedAtEpochMs = 1796750000000L,
            ingredientsAr = listOf("160 غ فيليه سلمون", "كوب كينوا مطبوخة", "100 غ بطاطا حلوة مشوية", "نصف أفوكادو", "جرجير وليمون"),
            ingredientsEn = listOf("160g salmon fillet", "1 cup cooked quinoa", "100g roasted sweet potato", "1/2 avocado", "Arugula & lemon"),
            stepsAr = listOf(
                "تبّل السلمون بالليمون والثوم والأعشاب واشوِه 10 دقائق على حرارة متوسطة.",
                "اشوِ مكعبات البطاطا الحلوة بملعقة صغيرة زيت زيتون حتى تنضج.",
                "رتّب الكينوا والجرجير في الوعاء ثم ضع السلمون والأفوكادو وعصرة ليمون."
            ),
            stepsEn = listOf(
                "Season salmon fillet with lemon, garlic, and herbs, then grill 10 minutes.",
                "Roast sweet potato cubes lightly brushed with olive oil until tender.",
                "Layer quinoa and arugula in a bowl, top with salmon, sliced avocado, and fresh lemon."
            ),
            allergens = listOf("Fish"),
            isFeaturedDayRecipe = true,
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_chicken_quinoa",
            titleAr = "سلطة دجاج مشوي مع الحمص والكينوا",
            titleEn = "Mediterranean Grilled Chicken & Chickpea Bowl",
            summaryAr = "مزيج شامي متوسطي عالي البروتين قليل الدهون المشبعة ومثالي للغداء.",
            summaryEn = "Lean herb-grilled chicken breast paired with roasted chickpeas, greens, and lemon dressing.",
            cuisineAr = "متوسطي",
            cuisineEn = "Mediterranean",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(
                DiscoverGoalFilter.LOSE_WEIGHT,
                DiscoverGoalFilter.HIGH_PROTEIN,
                DiscoverGoalFilter.EAT_HEALTHY
            ),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 15,
            calories = 395,
            proteinG = 35.0,
            carbsG = 33.0,
            fatG = 12.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796740000000L,
            ingredientsAr = listOf("150 غ صدر دجاج مشوي", "نصف كوب حمص مسلوق", "نصف كوب كينوا", "طماطم كرزية وخيار", "ليمون وزيت زيتون"),
            ingredientsEn = listOf("150g grilled chicken breast", "1/2 cup boiled chickpeas", "1/2 cup quinoa", "Cherry tomatoes & cucumber", "Lemon & olive oil"),
            stepsAr = listOf(
                "اشوِ شرائح الدجاج المتبلة بالأوريغانو والليمون.",
                "اخلط الكينوا مع الخضروات المقطعة والحمص.",
                "أضف تتبيلة الليمون وزيت الزيتون وقدّمها طازجة."
            ),
            stepsEn = listOf(
                "Grill chicken breast seasoned with oregano and lemon.",
                "Toss cooked quinoa with chopped tomatoes, cucumber, and chickpeas.",
                "Finish with lemon-olive oil dressing and serve fresh."
            ),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_jordanian_zaatar_labneh",
            titleAr = "فطور لبنة وزعتر أردني مع أفوكادو وخبز حبوب كاملة",
            titleEn = "Jordanian Za'atar & Labneh Avocado Flatbread",
            summaryAr = "فطور أردني أصيل بمغذيات متكاملة وبروبيوتيك طبيعي وبداية يوم مشبعة.",
            summaryEn = "Authentic Jordanian strained labneh and wild za'atar topped with avocado on whole-grain bread.",
            cuisineAr = "أردني",
            cuisineEn = "Jordanian",
            category = FoodCategoryFilter.BREAKFAST,
            goalTags = listOf(
                DiscoverGoalFilter.MAINTAIN,
                DiscoverGoalFilter.EAT_HEALTHY,
                DiscoverGoalFilter.QUICK_HEALTHY
            ),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 7,
            calories = 340,
            proteinG = 16.0,
            carbsG = 34.0,
            fatG = 15.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796730000000L,
            ingredientsAr = listOf("ملعقتان كبيرتان لبنة لايت", "ملعقة زعتر أردني بالسمسم", "رغيف خبز قمح كامل صغير", "شرائح أفوكادو وخيار", "نعناع طازج"),
            ingredientsEn = listOf("2 tbsp light labneh", "1 tbsp Jordanian za'atar", "1 small whole-wheat flatbread", "Sliced avocado & cucumber", "Fresh mint"),
            stepsAr = listOf(
                "حمّص خبز القمح الكامل لمدة دقيقتين.",
                "افرد اللبنة وأضف شرائح الأفوكادو ورشة الزعتر.",
                "قدّمه مع الخيار والنعناع الطازج."
            ),
            stepsEn = listOf(
                "Toast whole-wheat flatbread lightly for 2 minutes.",
                "Spread strained labneh, layer avocado slices, and sprinkle za'atar.",
                "Serve alongside crisp cucumber and fresh mint."
            ),
            allergens = listOf("Dairy", "Wheat/Gluten", "Sesame"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_berry_yogurt_parfait",
            titleAr = "بارفيه الزبادي اليوناني بالتوت وبذور الشيا",
            titleEn = "Greek Yogurt, Berry & Chia Energy Parfait",
            summaryAr = "فطور أو تحلية صحية عالية البروتين غنية بمضادات الأكسدة والألياف.",
            summaryEn = "Protein-packed creamy yogurt layered with antioxidant berries, rolled oats, and chia seeds.",
            cuisineAr = "عالمي صحي",
            cuisineEn = "Healthy Classic",
            category = FoodCategoryFilter.DESSERTS,
            goalTags = listOf(
                DiscoverGoalFilter.LOSE_WEIGHT,
                DiscoverGoalFilter.QUICK_HEALTHY,
                DiscoverGoalFilter.HIGH_PROTEIN
            ),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 6,
            calories = 285,
            proteinG = 22.0,
            carbsG = 31.0,
            fatG = 7.0,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796720000000L,
            ingredientsAr = listOf("كوب زبادي يوناني قليل الدسم", "نصف كوب توت مشكل", "ملعقتان شوفان محمص", "ملعقة بذور شيا", "ملعقة عسل طبيعي صغيرة"),
            ingredientsEn = listOf("1 cup low-fat Greek yogurt", "1/2 cup mixed berries", "2 tbsp toasted oats", "1 tbsp chia seeds", "1 tsp raw honey"),
            stepsAr = listOf(
                "رتّب الزبادي اليوناني والشوفان والتوت على طبقات في كوب التقديم.",
                "رش بذور الشيا وقطرة عسل طبيعي وقدّمها باردة."
            ),
            stepsEn = listOf(
                "Layer Greek yogurt, toasted oats, and berries in a tall glass.",
                "Top with chia seeds and a light drizzle of honey."
            ),
            allergens = listOf("Dairy")
        ),
        DiscoveryRecipe(
            id = "disc_green_chia_smoothie",
            titleAr = "سموذي السبانخ الأخضر بالنعناع والشيا",
            titleEn = "Emerald Spinach, Mint & Chia Smoothie",
            summaryAr = "مشروب منعش يرفع الترطيب والفيتامينات في 5 دقائق فقط.",
            summaryEn = "Refreshing green hydration booster packed with leafy greens, mint, banana, and chia.",
            cuisineAr = "عصائر صحية",
            cuisineEn = "Fresh Drinks",
            category = FoodCategoryFilter.DRINKS,
            goalTags = listOf(
                DiscoverGoalFilter.EAT_HEALTHY,
                DiscoverGoalFilter.LOSE_WEIGHT,
                DiscoverGoalFilter.QUICK_HEALTHY
            ),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 5,
            calories = 190,
            proteinG = 6.0,
            carbsG = 32.0,
            fatG = 4.5,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796710000000L,
            ingredientsAr = listOf("كوب أوراق سبانخ", "نصف موزة مجمدة", "أوراق نعناع طازجة", "كوب ماء جوز الهند أو ماء بارد", "ملعقة صغيرة بذور شيا"),
            ingredientsEn = listOf("1 cup baby spinach", "1/2 frozen banana", "Fresh mint leaves", "1 cup cold water or coconut water", "1 tsp chia seeds"),
            stepsAr = listOf(
                "ضع جميع المكونات في الخلاط لمدة 45 ثانية حتى يصبح القوام ناعماً.",
                "اسكبه في كوب وقدّمه مع بذور الشيا على الوجه."
            ),
            stepsEn = listOf(
                "Blend spinach, frozen banana, mint, and water for 45 seconds until silky.",
                "Pour chilled and sprinkle chia seeds on top."
            )
        ),
        DiscoveryRecipe(
            id = "disc_hummus_veggie_snack",
            titleAr = "طبق حمص بالطحينة وخضار مقرمشة",
            titleEn = "Levantine Hummus & Crisp Garden Veggies",
            summaryAr = "سناك نباتي صرف غني بالألياف والبروتين النباتي مناسب لأي وقت.",
            summaryEn = "100% plant-based snack pairing velvety chickpea hummus with crisp vegetable sticks.",
            cuisineAr = "شامي",
            cuisineEn = "Levantine",
            category = FoodCategoryFilter.SNACKS,
            goalTags = listOf(
                DiscoverGoalFilter.EAT_HEALTHY,
                DiscoverGoalFilter.MAINTAIN,
                DiscoverGoalFilter.QUICK_HEALTHY
            ),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 8,
            calories = 245,
            proteinG = 9.0,
            carbsG = 28.0,
            fatG = 10.5,
            imageResId = R.drawable.img_slide_community,
            publishedAtEpochMs = 1796700000000L,
            ingredientsAr = listOf("نصف كوب حمص مطحون", "ملعقة طحينة وعصير ليمون", "أصابع جزر وخيار وفلفل ملون", "رشة سماق وبابريكا", "ملعقة صغيرة زيت زيتون"),
            ingredientsEn = listOf("1/2 cup whipped hummus", "1 tsp tahini & lemon juice", "Carrot, cucumber & pepper sticks", "Pinch of sumac & paprika", "1 tsp olive oil"),
            stepsAr = listOf(
                "ضع الحمص في طبق التقديم وزينه بالسماق وزيت الزيتون.",
                "قدّمه مع أصابع الخضار الطازجة المقطعة."
            ),
            stepsEn = listOf(
                "Swirl hummus onto a small plate and garnish with sumac and olive oil.",
                "Serve alongside fresh crunchy vegetable sticks."
            ),
            allergens = listOf("Sesame"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_light_herb_steak_dinner",
            titleAr = "شرائح ديك رومي مشوية مع خضار سوتيه",
            titleEn = "Herb-Grilled Turkey Fillet & Steamed Greens",
            summaryAr = "عشاء خفيف عالي البروتين ومنخفض الكربوهيدرات لاستشفاء العضلات ليلاً.",
            summaryEn = "Light low-carb evening meal rich in lean protein and crisp steamed broccoli.",
            cuisineAr = "غربي صحي",
            cuisineEn = "Western Lean Kitchen",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(
                DiscoverGoalFilter.GAIN_MUSCLE,
                DiscoverGoalFilter.LOSE_WEIGHT,
                DiscoverGoalFilter.HIGH_PROTEIN
            ),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 20,
            calories = 350,
            proteinG = 39.0,
            carbsG = 14.0,
            fatG = 13.0,
            imageResId = R.drawable.img_slide_scanner,
            publishedAtEpochMs = 1796690000000L,
            ingredientsAr = listOf("160 غ فيليه ديك رومي أو دجاج", "كوب بروكلي وفاصولياء خضراء", "ثوم وإكليل الجبل", "ملعقة صغيرة زيت زيتون", "ملح بحري وفلفل أسود"),
            ingredientsEn = listOf("160g turkey or chicken fillet", "1 cup broccoli & green beans", "Garlic & rosemary", "1 tsp olive oil", "Sea salt & black pepper"),
            stepsAr = listOf(
                "اشوِ الفيليه المتبل بالثوم وإكليل الجبل على مقلاة غير لاصقة.",
                "اطهِ الخضروات على البخار 5 دقائق وقدّمها دافئة."
            ),
            stepsEn = listOf(
                "Sear marinated fillet with garlic and rosemary until golden and cooked through.",
                "Steam greens for 5 minutes and plate together warm."
            ),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        // --- EASTERN EXPANSION ---
        DiscoveryRecipe(
            id = "disc_foul_mudammas",
            titleAr = "فول مدمس شامي بالكمون والليمون وزيت الزيتون",
            titleEn = "Levantine Foul Mudammas with Lemon & Olive Oil",
            summaryAr = "فطور شرقي غني بالألياف والبروتين النباتي يمنح شبعاً طويلاً وطاقة متوازنة.",
            summaryEn = "Hearty Eastern fava bean breakfast dressed with cumin, garlic, parsley, and cold-pressed olive oil.",
            cuisineAr = "شرقي شامي",
            cuisineEn = "Levantine Eastern",
            category = FoodCategoryFilter.BREAKFAST,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.LOSE_WEIGHT),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 10,
            calories = 310,
            proteinG = 15.0,
            carbsG = 38.0,
            fatG = 10.0,
            imageResId = R.drawable.img_slide_community,
            publishedAtEpochMs = 1796688000000L,
            ingredientsAr = listOf("كوب فول مدمس مسلوق", "ملعقة كبيرة زيت زيتون بكر", "فص ثوم مهروس وعصير ليمونة", "نصف ملعقة كمون", "طماطم وبقدونس مفروم"),
            ingredientsEn = listOf("1 cup simmered fava beans", "1 tbsp extra-virgin olive oil", "1 crushed garlic clove & juice of 1 lemon", "1/2 tsp ground cumin", "Diced tomato & fresh parsley"),
            stepsAr = listOf(
                "سخّن الفول مع القليل من مائه واهرسه جزئياً مع الكمون والثوم.",
                "اسكبه في طبق التقديم وأضف عصير الليمون والطماطم والبقدونس وزيت الزيتون."
            ),
            stepsEn = listOf(
                "Warm fava beans gently and mash partially with cumin and garlic.",
                "Top with diced tomato, fresh parsley, lemon juice, and olive oil."
            ),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_shakshuka_spinach",
            titleAr = "شكشوكة عربية بالبيض والسبانخ والفلفل المشوي",
            titleEn = "Spiced Arabic Shakshuka with Spinach & Roasted Peppers",
            summaryAr = "فطور شرقي دافئ غني بالبروتين والليكوبين والحديد في مقلاة واحدة.",
            summaryEn = "Warm single-pan Eastern spiced tomato and spinach shakshuka with poached eggs.",
            cuisineAr = "شرقي أردني",
            cuisineEn = "Arabic Eastern",
            category = FoodCategoryFilter.BREAKFAST,
            goalTags = listOf(DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.LOSE_WEIGHT),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 14,
            calories = 295,
            proteinG = 19.0,
            carbsG = 16.0,
            fatG = 17.0,
            imageResId = R.drawable.img_hero_meal,
            publishedAtEpochMs = 1796686000000L,
            ingredientsAr = listOf("بيضتان طازجتان", "كوب طماطم مفرومة وفلفل أحمر", "كوب سبانخ طازجة", "كمون وبابريكا وثوم", "ملعقة صغيرة زيت زيتون"),
            ingredientsEn = listOf("2 farm eggs", "1 cup crushed tomato & bell pepper", "1 cup baby spinach", "Cumin, paprika & garlic", "1 tsp olive oil"),
            stepsAr = listOf(
                "شوّح الفلفل والثوم والبهارات في زيت الزيتون دقيقتين ثم أضف الطماطم والسبانخ.",
                "اصنع فجوتين في الصلصة واكسر البيض وغطّ المقلاة 5 دقائق حتى ينضج."
            ),
            stepsEn = listOf(
                "Saute peppers, garlic, and spices in olive oil, then simmer tomato sauce and fold in spinach.",
                "Make two wells, crack eggs gently, cover and cook 5 minutes until set."
            ),
            allergens = listOf("Eggs"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_healthy_maqluba",
            titleAr = "مقلوبة دجاج وخضار مشوية بالفرن صحية",
            titleEn = "Oven-Roasted Healthy Chicken & Eggplant Maqluba",
            summaryAr = "نسخة خفيفة وشهية من المقلوبة الأردنية بشوي الخضار بدل القلي مع الأرز البسمتي.",
            summaryEn = "Beloved Jordanian classic lightened by oven-roasting eggplant and cauliflower with spiced chicken.",
            cuisineAr = "أردني شرقي",
            cuisineEn = "Jordanian Eastern",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.HIGH_PROTEIN),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 35,
            calories = 465,
            proteinG = 36.0,
            carbsG = 48.0,
            fatG = 13.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796684000000L,
            ingredientsAr = listOf("150 غ صدر دجاج مسلوق متبل", "شرائح باذنجان وزهرة مشوية بالفرن", "نصف كوب أرز بسمتي", "بهارات مقلوبة وهيل وقرفة", "رشة لوز محمص"),
            ingredientsEn = listOf("150g spiced chicken breast", "Oven-roasted eggplant & cauliflower slices", "1/2 cup basmati rice", "Allspice, cardamom & cinnamon", "Light toasted almonds"),
            stepsAr = listOf(
                "اشوِ شرائح الباذنجان والزهرة في الفرن برشة زيت زيتون بدل القلي العميق.",
                "رتّب الدجاج والخضار والأرز المتبل بالهيل والقرفة في قدر واضغطها برفق.",
                "اطهِها على نار هادئة 18 دقيقة واقلبها ساخنة مع سلطة لبن وخيار."
            ),
            stepsEn = listOf(
                "Roast sliced eggplant and cauliflower lightly brushed with olive oil instead of deep frying.",
                "Layer spiced chicken, roasted vegetables, and basmati rice seasoned with cardamom and cinnamon.",
                "Simmer covered 18 minutes, invert to serve, and top with toasted almonds."
            ),
            allergens = listOf("Tree Nuts"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_healthy_kabsa",
            titleAr = "كبسة دجاج خليجية صحية بالأرز البسمتي الكامل",
            titleEn = "Lean Gulf Chicken Kabsa with Brown Basmati",
            summaryAr = "غداء خليجي أصيل بتوابل اللومي والقرنفل وبسعرات مضبوطة وبروتين مرتفع.",
            summaryEn = "Fragrant Gulf-style lean chicken kabsa infused with dried lime, saffron, and whole basmati rice.",
            cuisineAr = "خليجي شرقي",
            cuisineEn = "Gulf Eastern",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.MAINTAIN),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 32,
            calories = 485,
            proteinG = 38.0,
            carbsG = 52.0,
            fatG = 12.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796682000000L,
            ingredientsAr = listOf("160 غ صدر دجاج منزوع الجلد", "نصف كوب أرز بسمتي بني", "حبة لومي مجفف وقرفة وهيل", "طماطم مبشورة وثوم وزنجبيل", "ملعقة صغيرة زيت زيتون"),
            ingredientsEn = listOf("160g skinless chicken breast", "1/2 cup brown basmati rice", "Dried black lime, cinnamon & cardamom", "Grated tomato, garlic & ginger", "1 tsp olive oil"),
            stepsAr = listOf(
                "حمّر البصل والثوم وبهارات الكبسة الصحيحة ثم أضف الدجاج والطماطم المبشورة.",
                "أضف الأرز والماء المغلي واتركه على نار هادئة حتى ينضج الأرز والدجاج تماماً."
            ),
            stepsEn = listOf(
                "Aromatically sear onion, garlic, dried lime, and whole spices, then simmer chicken with tomato.",
                "Add soaked brown basmati and broth, cover and simmer until fluffy."
            ),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_shish_tawook_tabbouleh",
            titleAr = "شيش طاووق مشوي مع تبولة الكينوا",
            titleEn = "Grilled Shish Tawook Skewers & Quinoa Tabbouleh",
            summaryAr = "أسياخ دجاج متبلة بالزبادي والليمون مع تبولة عالية البروتين خفيفة السعرات.",
            summaryEn = "Yogurt-lemon marinated chicken skewers paired with vibrant parsley and quinoa tabbouleh.",
            cuisineAr = "شامي شرقي",
            cuisineEn = "Levantine Eastern",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 22,
            calories = 410,
            proteinG = 40.0,
            carbsG = 31.0,
            fatG = 13.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796680000000L,
            ingredientsAr = listOf("160 غ مكعبات صدر دجاج", "ملعقتان زبادي وثوم وليمون وبابريكا", "حزمة بقدونس مفروم ونعناع", "نصف كوب كينوا مطبوخة", "طماطم وبصل أخضر"),
            ingredientsEn = listOf("160g cubed chicken breast", "2 tbsp yogurt, garlic, lemon & paprika", "Finely chopped parsley & mint", "1/2 cup cooked quinoa", "Diced tomato & scallions"),
            stepsAr = listOf(
                "تبّل مكعبات الدجاج بالزبادي والثوم والليمون واشوِها في الأسياخ 12 دقيقة.",
                "اخلط البقدونس والطماطم والنعناع مع الكينوا وعصير الليمون وقدّمها مع الأسياخ."
            ),
            stepsEn = listOf(
                "Marinate chicken cubes in yogurt, garlic, lemon, and paprika, then grill 12 minutes.",
                "Toss fresh parsley, mint, tomato, and quinoa with lemon juice and olive oil."
            ),
            allergens = listOf("Dairy"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_mujadara_lentils",
            titleAr = "مجدرة برغل بالعدس البني والبصل المكرمل",
            titleEn = "Levantine Bulgur & Brown Lentil Mujadara",
            summaryAr = "طبق شرقي نباتي غني بالألياف والحديد والبروتين الكامل من الحبوب والبقوليات.",
            summaryEn = "Comforting plant-protein classic combining slow-simmered lentils, coarse bulgur, and caramelized onions.",
            cuisineAr = "شرقي شامي",
            cuisineEn = "Levantine Eastern",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.LOSE_WEIGHT),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 25,
            calories = 370,
            proteinG = 16.5,
            carbsG = 54.0,
            fatG = 9.0,
            imageResId = R.drawable.img_slide_community,
            publishedAtEpochMs = 1796678000000L,
            ingredientsAr = listOf("نصف كوب عدس بني", "نصف كوب برغل خشن", "بصلة كبيرة مقطعة شرائح", "ملعقة زيت زيتون وكمون", "سلطة خيار ولبن اختيارية"),
            ingredientsEn = listOf("1/2 cup brown lentils", "1/2 cup coarse bulgur", "1 large sliced onion", "1 tbsp olive oil & cumin", "Optional cucumber yogurt side"),
            stepsAr = listOf(
                "اسلق العدس نصف سلقة ثم أضف البرغل والكمون والملح واطهِهم على نار هادئة.",
                "كرمل شرائح البصل في مقلاة مع زيت الزيتون حتى تصبح ذهبية وزيّن بها الطبق."
            ),
            stepsEn = listOf(
                "Simmer lentils until half-tender, stir in bulgur and cumin, and cook covered until fluffy.",
                "Slow-caramelize sliced onions in olive oil and scatter generously over the dish."
            ),
            allergens = listOf("Wheat/Gluten"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_kofta_tahini_salad",
            titleAr = "كفتة دجاج ولحم مشوية بالطحينة الخفيفة",
            titleEn = "Baked Herb Kofta with Light Lemon Tahini",
            summaryAr = "عشاء شرقي عالي البروتين مخبوز بالفرن دون دهون زائدة.",
            summaryEn = "Lean parsley-onion spiced kofta baked crisp and finished with light lemon-tahini sauce.",
            cuisineAr = "شرقي عربي",
            cuisineEn = "Arabic Eastern",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 25,
            calories = 390,
            proteinG = 34.0,
            carbsG = 15.0,
            fatG = 20.0,
            imageResId = R.drawable.img_slide_scanner,
            publishedAtEpochMs = 1796676000000L,
            ingredientsAr = listOf("150 غ لحم عجل قليل الدهن أو دجاج مفروم", "بقدونس وبصل وبهارات سبعة", "ملعقة طحينة ممزوجة بليمون وماء", "شرائح طماطم وفلفل أخضر"),
            ingredientsEn = listOf("150g lean minced beef or chicken", "Parsley, onion & seven-spice", "1 tbsp tahini whisked with lemon & water", "Sliced tomato & green pepper"),
            stepsAr = listOf(
                "شكّل الكفتة المتبلة في صينية فرن واخبزها 15 دقيقة على حرارة 200 مئوية.",
                "اسكب صوص الطحينة والليمون الخفيف واتركها بالفرن 5 دقائق إضافية."
            ),
            stepsEn = listOf(
                "Shape herb-spiced kofta patties and bake 15 minutes at 200C.",
                "Drizzle with whisked lemon-tahini sauce and roast 5 more minutes until bubbling."
            ),
            allergens = listOf("Sesame"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_arabic_lentil_soup",
            titleAr = "شوربة عدس أصفر بالكمون والليمون",
            titleEn = "Golden Cumin Arabic Lentil Soup",
            summaryAr = "عشاء خفيف دافئ ومريح للمعدة غني بالألياف والبروتين النباتي.",
            summaryEn = "Silky golden yellow lentil soup brightened with roasted cumin, carrots, and fresh lemon.",
            cuisineAr = "شرقي تقليدي",
            cuisineEn = "Traditional Eastern",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 18,
            calories = 240,
            proteinG = 14.0,
            carbsG = 36.0,
            fatG = 4.5,
            imageResId = R.drawable.img_hero_meal,
            publishedAtEpochMs = 1796674000000L,
            ingredientsAr = listOf("نصف كوب عدس أصفر مجروش", "جزرة صغيرة وبصلة وثوم", "ملعقة صغيرة كمون وكركم", "عصرة ليمون طازجة"),
            ingredientsEn = listOf("1/2 cup split yellow lentils", "1 small carrot, onion & garlic", "1 tsp ground cumin & turmeric", "Fresh lemon wedge"),
            stepsAr = listOf(
                "اسلق العدس مع الجزر والبصل والكمون 15 دقيقة حتى تنضج المكونات.",
                "اهرس الشوربة بالخلاط اليدوي وقدّمها ساخنة مع عصير الليمون."
            ),
            stepsEn = listOf(
                "Simmer yellow lentils with carrot, onion, cumin, and turmeric for 15 minutes.",
                "Blend until velvety smooth and serve steaming with fresh lemon."
            ),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_pistachio_chia_mahalabia",
            titleAr = "مهلبية شوفان وبذور شيا بالفستق وماء الزهر",
            titleEn = "Light Orange-Blossom Mahalabia with Chia & Pistachio",
            summaryAr = "تحلية شرقية صحية خالية من السكر المكرر غنية بالكالسيوم والألياف.",
            summaryEn = "Classic Eastern milk pudding lightened with chia seeds, orange blossom water, and crushed pistachios.",
            cuisineAr = "حلويات شرقية صحية",
            cuisineEn = "Eastern Healthy Sweets",
            category = FoodCategoryFilter.DESSERTS,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.LOSE_WEIGHT),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 10,
            calories = 235,
            proteinG = 11.0,
            carbsG = 26.0,
            fatG = 9.0,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796672000000L,
            ingredientsAr = listOf("كوب حليب قليل الدسم أو حليب لوز", "ملعقة نشا وملعقة بذور شيا", "نصف ملعقة صغيرة ماء زهر", "ملعقة عسل طبيعي صغيرة", "فستق حلبي مجروش"),
            ingredientsEn = listOf("1 cup low-fat or almond milk", "1 tbsp cornstarch & 1 tbsp chia seeds", "1/2 tsp orange blossom water", "1 tsp raw honey", "Crushed pistachios"),
            stepsAr = listOf(
                "حرّك الحليب والنشا على نار هادئة حتى يثقل القوام ثم أضف ماء الزهر والعسل.",
                "بردها ساعتين وقدّمها مع بذور الشيا والفستق الحلبي."
            ),
            stepsEn = listOf(
                "Whisk milk and starch over low heat until thick, then stir in orange blossom water and honey.",
                "Chill and garnish with chia seeds and crushed pistachios."
            ),
            allergens = listOf("Dairy", "Tree Nuts"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_stuffed_dates_walnut",
            titleAr = "تمر مجدول محشي بالجوز والقرفة والسمسم",
            titleEn = "Cinnamon Walnut-Stuffed Medjool Dates",
            summaryAr = "حلى شرقي طبيعي سريع قبل التمرين غني بالبوتاسيوم والأوميغا 3 النباتية.",
            summaryEn = "Quick pre-workout natural Eastern sweet made from Medjool dates, crisp walnuts, and tahini drizzle.",
            cuisineAr = "حلويات شرقية",
            cuisineEn = "Eastern Classic",
            category = FoodCategoryFilter.DESSERTS,
            goalTags = listOf(DiscoverGoalFilter.QUICK_HEALTHY, DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 5,
            calories = 220,
            proteinG = 4.5,
            carbsG = 34.0,
            fatG = 8.5,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796670000000L,
            ingredientsAr = listOf("3 حبات تمر مجدول منزوع النوى", "6 أنصاف جوز نيء", "رشة قرفة وسمسم محمص"),
            ingredientsEn = listOf("3 pitted Medjool dates", "6 raw walnut halves", "Pinch of cinnamon & toasted sesame"),
            stepsAr = listOf(
                "احشُ كل تمرة بأنصاف الجوز ورش فوقها القرفة والسمسم."
            ),
            stepsEn = listOf(
                "Stuff pitted Medjool dates with walnut halves and dust with cinnamon and sesame."
            ),
            allergens = listOf("Tree Nuts", "Sesame"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_hibiscus_berry_cooler",
            titleAr = "كركديه مثلج بالتوت والنعناع بدون سكر",
            titleEn = "Iced Hibiscus Berry & Mint Refresher",
            summaryAr = "مشروب شرقي منعش مضاد للأكسدة وخالٍ تماماً من السكر المضاف.",
            summaryEn = "Zero-added-sugar chilled ruby hibiscus infusion muddled with berries and fresh mint.",
            cuisineAr = "مشروبات شرقية",
            cuisineEn = "Eastern Drinks",
            category = FoodCategoryFilter.DRINKS,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 6,
            calories = 55,
            proteinG = 0.8,
            carbsG = 12.5,
            fatG = 0.2,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796668000000L,
            ingredientsAr = listOf("كوب منقوع كركديه بارد", "نصف كوب توت طازج أو فراولة", "أوراق نعناع وقطعة ثلج", "عصرة ليمون"),
            ingredientsEn = listOf("1 cup chilled brewed hibiscus tea", "1/2 cup fresh berries", "Fresh mint leaves & ice", "Squeeze of lime"),
            stepsAr = listOf(
                "اهرس التوت والنعناع برفق في الكوب وأضف الثلج ثم اسكب الكركديه البارد."
            ),
            stepsEn = listOf(
                "Lightly muddle berries and mint over ice, pour chilled hibiscus tea, and finish with lime."
            ),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_mint_ayran_kefir",
            titleAr = "شنينة عيران بالخيار والنعناع البارد",
            titleEn = "Chilled Cucumber & Mint Probiotic Ayran",
            summaryAr = "مشروب شرقي مرطب يعوض الأملاح ويدعم صحة الهضم في أيام الحر.",
            summaryEn = "Classic salted yogurt cooler blended with crisp cucumber and garden mint for instant hydration.",
            cuisineAr = "مشروبات شرقية",
            cuisineEn = "Eastern Drinks",
            category = FoodCategoryFilter.DRINKS,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 4,
            calories = 115,
            proteinG = 7.5,
            carbsG = 9.0,
            fatG = 5.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796666000000L,
            ingredientsAr = listOf("نصف كوب لبن زبادي طازج", "نصف كوب ماء بارد وثلج", "أوراق نعناع وخيار مفروم ناعم", "رشة ملح بحري"),
            ingredientsEn = listOf("1/2 cup fresh natural yogurt", "1/2 cup cold water & ice", "Fresh mint & finely diced cucumber", "Pinch of sea salt"),
            stepsAr = listOf(
                "اخفق الزبادي والماء والنعناع والملح في الخلاط 20 ثانية وقدّمه مع الخيار المبشور."
            ),
            stepsEn = listOf(
                "Blend yogurt, cold water, mint, and sea salt for 20 seconds and pour over diced cucumber."
            ),
            allergens = listOf("Dairy"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        DiscoveryRecipe(
            id = "disc_grilled_halloumi_mint",
            titleAr = "شرائح جبن حلومي لايت مشوية بالطماطم والزعتر",
            titleEn = "Grilled Light Halloumi, Tomato & Mint Skewers",
            summaryAr = "سناك شرقي دافئ عالي البروتين والكالسيوم في أقل من 8 دقائق.",
            summaryEn = "Savory Mediterranean-Eastern snack pairing golden grilled light halloumi with cherry tomatoes and mint.",
            cuisineAr = "شرقي شامي",
            cuisineEn = "Levantine Eastern",
            category = FoodCategoryFilter.SNACKS,
            goalTags = listOf(DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.QUICK_HEALTHY, DiscoverGoalFilter.MAINTAIN),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 8,
            calories = 230,
            proteinG = 16.0,
            carbsG = 5.0,
            fatG = 16.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796664000000L,
            ingredientsAr = listOf("70 غ جبن حلومي قليل الدسم", "طماطم كرزية وأوراق نعناع", "رشة زعتر بري وأوريغانو"),
            ingredientsEn = listOf("70g light halloumi cheese", "Cherry tomatoes & fresh mint", "Pinch of wild za'atar & oregano"),
            stepsAr = listOf(
                "اشوِ شرائح الحلومي على مقلاة ساخنة دقيقتين لكل جهة وقدّمها مع الطماطم والنعناع."
            ),
            stepsEn = listOf(
                "Sear sliced light halloumi 2 minutes per side until golden and pair with tomatoes and mint."
            ),
            allergens = listOf("Dairy"),
            cuisineRegion = RecipeCuisineRegion.EASTERN
        ),
        // --- WESTERN EXPANSION ---
        DiscoveryRecipe(
            id = "disc_eggwhite_mushroom_omelette",
            titleAr = "أومليت بياض البيض والفطر والسبانخ على الطريقة الغربية",
            titleEn = "Western Spinach, Mushroom & Herb Egg White Omelette",
            summaryAr = "فطور غربي فائق البروتين وقليل السعرات مثالي للتنشيف وبناء العضل.",
            summaryEn = "Fluffy cafe-style egg white omelette folded around sauteed mushrooms, spinach, and fresh chives.",
            cuisineAr = "غربي أوروبي",
            cuisineEn = "Western Cafe",
            category = FoodCategoryFilter.BREAKFAST,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 10,
            calories = 225,
            proteinG = 28.0,
            carbsG = 7.0,
            fatG = 9.0,
            imageResId = R.drawable.img_hero_meal,
            publishedAtEpochMs = 1796662000000L,
            ingredientsAr = listOf("4 بياض بيض + بيضة كاملة", "نصف كوب فطر طازج مقطع", "كوب سبانخ صغيرة", "ملعقة صغيرة زيت زيتون", "فلفل أسود وأعشاب"),
            ingredientsEn = listOf("4 egg whites + 1 whole egg", "1/2 cup sliced mushrooms", "1 cup baby spinach", "1 tsp olive oil", "Black pepper & chives"),
            stepsAr = listOf(
                "شوّح الفطر والسبانخ دقيقتين ثم اسكب مزيج البيض المخفوق فوقها.",
                "اطهِ الأومليت على نار متوسطة حتى يتماسك واطوِه برفق عند التقديم."
            ),
            stepsEn = listOf(
                "Saute mushrooms and spinach for 2 minutes, then pour whisked eggs evenly into the skillet.",
                "Cook gently until edges set, fold cleanly, and season with black pepper."
            ),
            allergens = listOf("Eggs"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_banana_oat_pancakes",
            titleAr = "بانكيك الشوفان والموز الأمريكي عالي البروتين",
            titleEn = "American High-Protein Banana Oat Pancakes",
            summaryAr = "فطور غربي كلاسيكي خالٍ من الدقيق الأبيض والسكر المضاف.",
            summaryEn = "Golden blender oat pancakes naturally sweetened with ripe banana and boosted with Greek yogurt.",
            cuisineAr = "غربي أمريكي",
            cuisineEn = "American Healthy",
            category = FoodCategoryFilter.BREAKFAST,
            goalTags = listOf(DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 12,
            calories = 360,
            proteinG = 24.0,
            carbsG = 46.0,
            fatG = 8.5,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796660000000L,
            ingredientsAr = listOf("نصف كوب شوفان مطحون", "موزة ناضجة وبيضة", "ملعقتان زبادي يوناني", "رشة قرفة وفانيليا", "توت طازج للتزيين"),
            ingredientsEn = listOf("1/2 cup rolled oats", "1 ripe banana & 1 egg", "2 tbsp Greek yogurt", "Cinnamon & vanilla dash", "Fresh berries on top"),
            stepsAr = listOf(
                "اخلط الشوفان والموز والبيض والزبادي في الخلاط حتى يصبح الخليط متجانساً.",
                "اسكب دوائر صغيرة على مقلاة ساخنة دقيقتين لكل وجه وقدّمها مع التوت."
            ),
            stepsEn = listOf(
                "Blend oats, banana, egg, yogurt, and cinnamon until smooth.",
                "Cook small pancakes 2 minutes per side on a non-stick griddle and top with berries."
            ),
            allergens = listOf("Eggs", "Dairy"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_caesar_chicken_wrap",
            titleAr = "راب سيزر الدجاج المشوي بصوص الزبادي اليوناني",
            titleEn = "Western Grilled Chicken Greek-Yogurt Caesar Wrap",
            summaryAr = "غداء غربي سريع وخفيف يستبدل المايونيز بصوص زبادي وليمون صحي.",
            summaryEn = "Crisp romaine and juicy herb chicken rolled in a whole-wheat wrap with light yogurt-garlic dressing.",
            cuisineAr = "غربي كلاسيكي",
            cuisineEn = "Western Classic",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.QUICK_HEALTHY, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.LOSE_WEIGHT),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 12,
            calories = 385,
            proteinG = 37.0,
            carbsG = 32.0,
            fatG = 11.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796658000000L,
            ingredientsAr = listOf("140 غ شرائح دجاج مشوي", "خبز تورتيلا حبوب كاملة", "خس روماني مقرمش", "ملعقتان زبادي يوناني بالثوم والليمون والبارميزان"),
            ingredientsEn = listOf("140g sliced grilled chicken", "1 whole-wheat tortilla wrap", "Crisp romaine lettuce", "2 tbsp Greek yogurt-garlic-lemon dressing & parmesan"),
            stepsAr = listOf(
                "قلّب الخس والدجاج المشوي مع تتبيلة الزبادي والليمون والبارميزان.",
                "افرد المزيج على خبز التورتيلا ولفّه بإحكام ثم قطّعه من المنتصف."
            ),
            stepsEn = listOf(
                "Toss chopped romaine and sliced chicken with light yogurt-garlic Caesar dressing.",
                "Roll tightly in a warm whole-wheat wrap and slice diagonally."
            ),
            allergens = listOf("Dairy", "Wheat/Gluten"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_caprese_quinoa_salad",
            titleAr = "وعاء كابريزي الإيطالي بالكينوا والموزاريلا اللايت",
            titleEn = "Italian Caprese Quinoa & Mozzarella Bowl",
            summaryAr = "غداء إيطالي منعش غني بالريحان والطماطم الكرزية والبروتين المتوازن.",
            summaryEn = "Sun-ripened cherry tomatoes, basil, light mozzarella pearls, and fluffy quinoa dressed in balsamic glaze.",
            cuisineAr = "إيطالي غربي",
            cuisineEn = "Italian Western",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.MAINTAIN, DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 12,
            calories = 390,
            proteinG = 21.0,
            carbsG = 40.0,
            fatG = 15.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796656000000L,
            ingredientsAr = listOf("كوب كينوا مطبوخة باردة", "كوب طماطم كرزية مقطعة", "60 غ كرات موزاريلا لايت", "أوراق ريحان طازج وخل بلسميك", "ملعقة زيت زيتون بكر"),
            ingredientsEn = listOf("1 cup chilled cooked quinoa", "1 cup halved cherry tomatoes", "60g light mozzarella pearls", "Fresh basil leaves & balsamic vinegar", "1 tbsp extra-virgin olive oil"),
            stepsAr = listOf(
                "اخلط الكينوا مع الطماطم الكرزية والريحان الطازج وكرات الموزاريلا.",
                "تبّلها بخل البلسميك وزيت الزيتون البكر وقدّمها طازجة."
            ),
            stepsEn = listOf(
                "Combine cooled quinoa, cherry tomatoes, basil ribbons, and mozzarella pearls.",
                "Drizzle with balsamic vinegar and olive oil before serving."
            ),
            allergens = listOf("Dairy"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_mexican_turkey_bowl",
            titleAr = "وعاء التاكو المكسيكي بالديك الرومي والفاصولياء السوداء",
            titleEn = "Mexican Spiced Turkey & Black Bean Taco Bowl",
            summaryAr = "غداء غربي مشبع وعالي البروتين والألياف بنكهة الكمون والأفوكادو.",
            summaryEn = "Zesty lean ground turkey simmered with cumin and paprika over black beans, sweet corn, and avocado.",
            cuisineAr = "مكسيكي غربي",
            cuisineEn = "Mexican Western",
            category = FoodCategoryFilter.LUNCH,
            goalTags = listOf(DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.MEDIUM,
            prepMinutes = 20,
            calories = 455,
            proteinG = 38.0,
            carbsG = 41.0,
            fatG = 15.0,
            imageResId = R.drawable.food_grilled_bowl_1796849263737,
            publishedAtEpochMs = 1796654000000L,
            ingredientsAr = listOf("150 غ لحم ديك رومي مفروم قليل الدهن", "نصف كوب فاصولياء سوداء مسلوقة", "ملعقتان ذرة حلوة ونصف أفوكادو", "بابريكا وكمون وعصرة لايم"),
            ingredientsEn = listOf("150g lean ground turkey", "1/2 cup black beans", "2 tbsp sweet corn & 1/2 avocado", "Paprika, cumin & fresh lime juice"),
            stepsAr = listOf(
                "اطهِ الديك الرومي المفروم مع البابريكا والكمون حتى ينضج تماماً.",
                "رتّب الفاصولياء والذرة والأفوكادو والديك الرومي في الوعاء مع عصرة الليمون."
            ),
            stepsEn = listOf(
                "Brown lean ground turkey with cumin, smoked paprika, and garlic until cooked through.",
                "Assemble over black beans and corn, then finish with sliced avocado and fresh lime."
            ),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_mediterranean_cod_asparagus",
            titleAr = "فيليه سمك أبيض مشوي بالليمون والهليون",
            titleEn = "Lemon-Herb Baked Cod & Roasted Asparagus",
            summaryAr = "عشاء غربي خفيف للغاية غني باليود والبروتين وسريع الهضم ليلاً.",
            summaryEn = "Flaky oven-baked white cod fillet infused with garlic lemon zest alongside crisp roasted asparagus.",
            cuisineAr = "غربي أوروبي",
            cuisineEn = "European Coastal",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.EAT_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 16,
            calories = 285,
            proteinG = 36.0,
            carbsG = 8.0,
            fatG = 11.0,
            imageResId = R.drawable.img_recipe_salmon,
            publishedAtEpochMs = 1796652000000L,
            ingredientsAr = listOf("170 غ فيليه سمك قد أو هامور", "8 أعواد هليون طازج", "برش وعصير ليمون وثوم", "ملعقة زيت زيتون وبقدونس"),
            ingredientsEn = listOf("170g white cod or sea bass fillet", "8 fresh asparagus spears", "Lemon zest, juice & garlic", "1 tbsp olive oil & parsley"),
            stepsAr = listOf(
                "ضع السمك والهليون في صينية مدهونة بزيت الزيتون وتبّلها بالثوم والليمون.",
                "اخبزها 12-14 دقيقة على حرارة 200 مئوية حتى يتقشر السمك بسهولة."
            ),
            stepsEn = listOf(
                "Arrange cod and trimmed asparagus on a baking sheet brushed with olive oil, garlic, and lemon.",
                "Bake at 200C for 12-14 minutes until the fish flakes effortlessly."
            ),
            allergens = listOf("Fish"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_zoodles_walnut_pesto",
            titleAr = "نودلز الكوسا الإيطالية ببيستو الريحان والجوز",
            titleEn = "Zucchini Noodles with Walnut Basil Pesto & Chicken",
            summaryAr = "عشاء غربي منخفض الكربوهيدرات يحاكي الباستا الإيطالية بسعرات خفيفة.",
            summaryEn = "Low-carb spiralized zucchini tossed in fresh walnut-basil pesto and topped with grilled chicken strips.",
            cuisineAr = "إيطالي غربي",
            cuisineEn = "Italian Western",
            category = FoodCategoryFilter.DINNER,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 15,
            calories = 345,
            proteinG = 31.0,
            carbsG = 11.0,
            fatG = 19.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796650000000L,
            ingredientsAr = listOf("حبتان كوسا مبشورة شرائط طويلة", "120 غ شرائح دجاج مشوية", "ملعقتان بيستو ريحان وجوز", "طماطم كرزية"),
            ingredientsEn = listOf("2 spiralized medium zucchinis", "120g grilled chicken strips", "2 tbsp basil walnut pesto", "Cherry tomatoes"),
            stepsAr = listOf(
                "سخّن نودلز الكوسا في مقلاة ساخنة دقيقتين فقط دون إضافة ماء حتى لا تذبل.",
                "ارفعها عن النار واخلطها مع البيستو وشرائح الدجاج المشوي والطماطم."
            ),
            stepsEn = listOf(
                "Flash-toss zucchini noodles in a warm dry pan for 2 minutes so they stay crisp-tender.",
                "Remove from heat and fold in basil walnut pesto, grilled chicken, and cherry tomatoes."
            ),
            allergens = listOf("Tree Nuts", "Dairy"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_dark_choco_almond_bites",
            titleAr = "كرات الشوكولاتة الداكنة واللوز البروتينية",
            titleEn = "Dark Chocolate 70% & Almond Oat Energy Bites",
            summaryAr = "حلى غربي صحي خالي من الخبز يرضي رغبة الحلويات بسعرات محسوبة.",
            summaryEn = "No-bake protein-rich dark cacao, oat, and almond butter truffles ideal for clean sweet cravings.",
            cuisineAr = "حلويات غربية صحية",
            cuisineEn = "Western Healthy Treats",
            category = FoodCategoryFilter.DESSERTS,
            goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 10,
            calories = 210,
            proteinG = 7.5,
            carbsG = 21.0,
            fatG = 11.0,
            imageResId = R.drawable.food_berry_parfait_1796849255564,
            publishedAtEpochMs = 1796648000000L,
            ingredientsAr = listOf("نصف كوب شوفان ناعم", "ملعقتان زبدة لوز طبيعية", "ملعقة كاكاو خام داكن", "ملعقة عسل طبيعي أو شراب تمر"),
            ingredientsEn = listOf("1/2 cup quick oats", "2 tbsp natural almond butter", "1 tbsp unsweetened dark cacao", "1 tbsp raw honey"),
            stepsAr = listOf(
                "اخلط جميع المكونات حتى تتكون عجينة متماسكة ثم شكّلها إلى 4 كرات متساوية وضعها بالثلاجة 15 دقيقة."
            ),
            stepsEn = listOf(
                "Mix oats, almond butter, dark cacao, and honey until firm, roll into 4 bites, and chill 15 minutes."
            ),
            allergens = listOf("Tree Nuts"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_matcha_almond_latte",
            titleAr = "ماتشا لاتيه بارد بحليب اللوز الطبيعي",
            titleEn = "Iced Ceremonial Matcha Almond Latte",
            summaryAr = "مشروب غربي يمنح تركيزاً هادئاً ومضادات أكسدة قوية دون ارتفاع السكر.",
            summaryEn = "Smooth antioxidant matcha whisked over chilled unsweetened almond milk for clean steady focus.",
            cuisineAr = "مشروبات غربية",
            cuisineEn = "Western Drinks",
            category = FoodCategoryFilter.DRINKS,
            goalTags = listOf(DiscoverGoalFilter.LOSE_WEIGHT, DiscoverGoalFilter.EAT_HEALTHY, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 4,
            calories = 85,
            proteinG = 2.5,
            carbsG = 6.0,
            fatG = 5.0,
            imageResId = R.drawable.food_avocado_labneh_1796849255502,
            publishedAtEpochMs = 1796646000000L,
            ingredientsAr = listOf("ملعقة صغيرة بودرة ماتشا يابانية", "ربع كوب ماء دافئ للخفق", "كوب حليب لوز غير محلى", "مكعبات ثلج ورشة فانيليا"),
            ingredientsEn = listOf("1 tsp matcha green tea powder", "1/4 cup warm water", "1 cup unsweetened almond milk", "Ice cubes & dash of vanilla"),
            stepsAr = listOf(
                "اخفق بودرة الماتشا مع الماء الدافئ جيداً ثم اسكبها فوق كوب ثلج وحليب اللوز البارد."
            ),
            stepsEn = listOf(
                "Whisk matcha with warm water until frothy, then pour over iced unsweetened almond milk."
            ),
            allergens = listOf("Tree Nuts"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        ),
        DiscoveryRecipe(
            id = "disc_roasted_edamame_almonds",
            titleAr = "إدامامي محمص بالثوم مع لوز نيء مقرمش",
            titleEn = "Garlic-Roasted Edamame & Raw Almonds",
            summaryAr = "سناك غربي غني بالبروتين النباتي والألياف والدهون المفيدة.",
            summaryEn = "Crunchy high-protein snack combining sea-salted roasted edamame beans with raw whole almonds.",
            cuisineAr = "سناكات غربية",
            cuisineEn = "Western Snacks",
            category = FoodCategoryFilter.SNACKS,
            goalTags = listOf(DiscoverGoalFilter.HIGH_PROTEIN, DiscoverGoalFilter.GAIN_MUSCLE, DiscoverGoalFilter.QUICK_HEALTHY),
            difficulty = RecipeDifficulty.EASY,
            prepMinutes = 8,
            calories = 225,
            proteinG = 17.0,
            carbsG = 12.0,
            fatG = 12.5,
            imageResId = R.drawable.img_slide_community,
            publishedAtEpochMs = 1796644000000L,
            ingredientsAr = listOf("نصف كوب حبوب إدامامي مقشرة", "15 حبة لوز نيء", "رشة بودرة ثوم وملح بحري"),
            ingredientsEn = listOf("1/2 cup shelled edamame beans", "15 whole raw almonds", "Pinch of garlic powder & sea salt"),
            stepsAr = listOf(
                "حمّص حبوب الإدامامي في المقلاة الهوائية أو الفرن 7 دقائق مع رشة ثوم وقدّمها مع اللوز."
            ),
            stepsEn = listOf(
                "Air-fry or roast seasoned edamame for 7 minutes until lightly crisp, then toss with raw almonds."
            ),
            allergens = listOf("Soy", "Tree Nuts"),
            cuisineRegion = RecipeCuisineRegion.WESTERN
        )
    )

    @Volatile
    private var remoteOverlayRecipes: List<DiscoveryRecipe> = emptyList()

    fun updateRemoteRecipes(remoteDocs: List<GlobalRecipeDoc>) {
        remoteOverlayRecipes = remoteDocs.map { it.toDiscoveryRecipe() }
    }

    val allRecipes: List<DiscoveryRecipe>
        get() {
            val base = coreBuiltInRecipes +
                GlobalRecipesArabCatalog.recipes +
                GlobalRecipesAsiaEuropeCatalog.recipes +
                GlobalRecipesAmericasAfricaCatalog.recipes
            if (remoteOverlayRecipes.isEmpty()) {
                return base.sortedByDescending { it.publishedAtEpochMs }
            }
            val merged = linkedMapOf<String, DiscoveryRecipe>()
            base.forEach { merged[it.id] = it }
            remoteOverlayRecipes.forEach { if (it.id.isNotBlank()) merged[it.id] = it }
            return merged.values.sortedByDescending { it.publishedAtEpochMs }
        }

    fun recipeOfTheDay(): DiscoveryRecipe =
        allRecipes.firstOrNull { it.isFeaturedDayRecipe } ?: allRecipes.first()

    fun filterRecipes(
        goalFilter: DiscoverGoalFilter,
        categoryFilter: FoodCategoryFilter,
        userAllergies: List<String> = emptyList(),
        cuisineRegion: RecipeCuisineRegion = RecipeCuisineRegion.ALL
    ): List<DiscoveryRecipe> {
        return allRecipes.filter { recipe ->
            val matchesGoal = goalFilter == DiscoverGoalFilter.ALL || recipe.goalTags.contains(goalFilter)
            val matchesCat = categoryFilter == FoodCategoryFilter.ALL || recipe.category == categoryFilter
            val matchesRegion = cuisineRegion == RecipeCuisineRegion.ALL || recipe.cuisineRegion == cuisineRegion
            matchesGoal && matchesCat && matchesRegion
        }.sortedBy { recipe ->
            val hasConflict = recipe.allergens.any { allergen ->
                userAllergies.any { it.contains(allergen, ignoreCase = true) || allergen.contains(it, ignoreCase = true) }
            }
            if (hasConflict) 1 else 0
        }
    }

    fun personalizedSuggestions(
        account: UserAccount?,
        savedRecipes: List<SavedRecipe>,
        isArabic: Boolean
    ): List<DiscoveryRecipe> {
        val goal = NutritionGoal.fromRaw(account?.nutritionGoal)
        val targetDiscoverGoal = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> DiscoverGoalFilter.LOSE_WEIGHT
            NutritionGoal.GAIN_MUSCLE -> DiscoverGoalFilter.GAIN_MUSCLE
            NutritionGoal.MAINTAIN -> DiscoverGoalFilter.MAINTAIN
            NutritionGoal.EAT_HEALTHY -> DiscoverGoalFilter.EAT_HEALTHY
        }
        val allergies = account?.allergies.orEmpty()
        val cuisines = account?.preferredCuisines.orEmpty()
        val favorites = account?.favoriteFoods.orEmpty()
        val savedTitles = savedRecipes.map { it.title.lowercase() }.toSet()

        return allRecipes
            .filterNot { recipe ->
                recipe.allergens.any { allergen ->
                    allergies.any { it.equals(allergen, ignoreCase = true) || allergen.contains(it, ignoreCase = true) }
                }
            }
            .sortedByDescending { recipe ->
                var score = 0
                if (recipe.goalTags.contains(targetDiscoverGoal)) score += 4
                if (cuisines.any { c ->
                        c.equals("ALL_CUISINES", ignoreCase = true) ||
                            recipe.cuisine(isArabic).contains(c, ignoreCase = true) ||
                            recipe.cuisineEn.contains(c, ignoreCase = true) ||
                            (c.equals("Arabic", true) && (recipe.cuisineEn.contains("Levantine", true) || recipe.cuisineEn.contains("Jordanian", true)))
                    }
                ) score += 3
                val ingJoined = recipe.ingredients(isArabic).joinToString(" ").lowercase()
                if (favorites.any { f -> ingJoined.contains(f.lowercase()) || ingJoined.contains(foodLabelForId(f, isArabic).lowercase()) }) score += 2
                val avoided = account?.avoidedFoods.orEmpty()
                if (avoided.any { av -> ingJoined.contains(av.lowercase()) || recipe.title(isArabic).lowercase().contains(av.lowercase()) }) score -= 5
                if (recipe.title(isArabic).lowercase() !in savedTitles) score += 1
                score
            }
            .take(4)
    }

    fun searchRecipes(
        query: String,
        account: UserAccount?,
        isArabic: Boolean
    ): List<DiscoveryRecipe> {
        val clean = query.trim().lowercase()
        if (clean.isBlank()) return allRecipes
        val allergies = account?.allergies.orEmpty()
        return allRecipes.filter { recipe ->
            recipe.titleAr.lowercase().contains(clean) ||
                recipe.titleEn.lowercase().contains(clean) ||
                recipe.nativeName.lowercase().contains(clean) ||
                recipe.cuisineAr.lowercase().contains(clean) ||
                recipe.cuisineEn.lowercase().contains(clean) ||
                recipe.countryAr.lowercase().contains(clean) ||
                recipe.countryEn.lowercase().contains(clean) ||
                recipe.worldRegion.arLabel.lowercase().contains(clean) ||
                recipe.worldRegion.enLabel.lowercase().contains(clean) ||
                recipe.summaryAr.lowercase().contains(clean) ||
                recipe.summaryEn.lowercase().contains(clean) ||
                recipe.dietaryTags.any { it.lowercase().contains(clean) } ||
                recipe.ingredientsAr.any { it.lowercase().contains(clean) } ||
                recipe.ingredientsEn.any { it.lowercase().contains(clean) } ||
                recipe.category.arLabel.lowercase().contains(clean) ||
                recipe.category.enLabel.lowercase().contains(clean)
        }.sortedBy { recipe ->
            val hasConflict = recipe.allergens.any { allergen ->
                allergies.any { it.contains(allergen, ignoreCase = true) || allergen.contains(it, ignoreCase = true) }
            }
            if (hasConflict) 1 else 0
        }
    }
}

fun SavedRecipe.toDiscoveryRecipe(isArabic: Boolean): DiscoveryRecipe {
    val matched = NawashefDiscoveryCatalog.allRecipes.firstOrNull {
        it.id == id || it.titleAr.equals(title, ignoreCase = true) || it.titleEn.equals(title, ignoreCase = true)
    }
    if (matched != null) return matched
    val lower = "$title $cuisine ${ingredients.joinToString(" ")}".lowercase()
    val thumb = when {
        lower.contains("salmon") || lower.contains("سلمون") || lower.contains("سمك") -> R.drawable.img_recipe_salmon
        lower.contains("labneh") || lower.contains("لبنة") || lower.contains("avocado") || lower.contains("أفوكادو") ->
            R.drawable.food_avocado_labneh_1796849255502
        lower.contains("berry") || lower.contains("توت") || lower.contains("oat") || lower.contains("شوفان") || lower.contains("parfait") ->
            R.drawable.food_berry_parfait_1796849255564
        else -> R.drawable.food_grilled_bowl_1796849263737
    }
    val isEastern = lower.contains("أردن") || lower.contains("شام") || lower.contains("شرق") ||
        lower.contains("خليج") || lower.contains("عرب") || lower.contains("jordan") ||
        lower.contains("levant") || lower.contains("middle east") || lower.contains("arabic")
    return DiscoveryRecipe(
        id = id.ifBlank { "saved_${title.hashCode()}" },
        titleAr = title,
        titleEn = title,
        summaryAr = if (cuisine.isNotBlank()) "وصفة محفوظة • $cuisine" else "وصفة صحية محفوظة من مفضلاتك",
        summaryEn = if (cuisine.isNotBlank()) "Saved Recipe • $cuisine" else "Saved healthy recipe from your library",
        cuisineAr = cuisine.ifBlank { if (isArabic) "وصفة محفوظة" else "Saved Recipe" },
        cuisineEn = cuisine.ifBlank { "Saved Recipe" },
        category = FoodCategoryFilter.ALL,
        goalTags = listOf(DiscoverGoalFilter.EAT_HEALTHY),
        difficulty = RecipeDifficulty.EASY,
        prepMinutes = prepMinutes.coerceAtLeast(5),
        calories = calories,
        proteinG = proteinG,
        carbsG = carbsG,
        fatG = fatG,
        imageResId = thumb,
        publishedAtEpochMs = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
        ingredientsAr = ingredients.ifEmpty { listOf(title) },
        ingredientsEn = ingredients.ifEmpty { listOf(title) },
        stepsAr = steps.ifEmpty { listOf("تُجهز المكونات الطازجة وتُطهى حسب تفضيلاتك.") },
        stepsEn = steps.ifEmpty { listOf("Prepare fresh ingredients and cook according to your taste.") },
        cuisineRegion = if (isEastern) RecipeCuisineRegion.EASTERN else RecipeCuisineRegion.WESTERN
    )
}

