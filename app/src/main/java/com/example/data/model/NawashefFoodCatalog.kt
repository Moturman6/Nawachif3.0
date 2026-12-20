package com.example.data.model

import com.example.R

enum class FoodIngredientCategory(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    PROTEIN("بروتينات صافية", "Lean Proteins"),
    WHOLE_GRAIN("حبوب وبقوليات", "Grains & Legumes"),
    HEALTHY_FAT("دهون صحية", "Healthy Fats"),
    VEGETABLE_FRUIT("خضار وفواكه", "Produce & Berries"),
    DAIRY("ألبان وبروبيوتيك", "Cultured Dairy")
}

data class FoodIngredientItem(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val category: FoodIngredientCategory,
    val servingAr: String,
    val servingEn: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val benefitsAr: List<String>,
    val benefitsEn: List<String>,
    val nutritionHighlightAr: String,
    val nutritionHighlightEn: String,
    val allergenTag: String? = null,
    val relatedRecipeIds: List<String> = emptyList(),
    val imageResId: Int
) {
    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    fun serving(isArabic: Boolean): String = if (isArabic) servingAr else servingEn
    fun benefits(isArabic: Boolean): List<String> = if (isArabic) benefitsAr else benefitsEn
    fun highlight(isArabic: Boolean): String = if (isArabic) nutritionHighlightAr else nutritionHighlightEn
}

enum class SearchCategory(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    FOODS("الأطعمة", "Foods"),
    INGREDIENTS("المكونات", "Ingredients"),
    NUTRITION("القيم الغذائية", "Nutrition"),
    RECIPES("الوصفات", "Recipes"),
    COMMUNITY("المجتمع", "Community"),
    USERS("الأعضاء", "Users")
}

data class GlobalSearchResults(
    val foods: List<FoodIngredientItem> = emptyList(),
    val recipes: List<DiscoveryRecipe> = emptyList(),
    val savedRecipes: List<SavedRecipe> = emptyList(),
    val posts: List<CommunityPost> = emptyList(),
    val users: List<PublicProfile> = emptyList()
) {
    val isEmpty: Boolean
        get() = foods.isEmpty() && recipes.isEmpty() && savedRecipes.isEmpty() && posts.isEmpty() && users.isEmpty()
}

object NawashefFoodCatalog {
    val ingredients: List<FoodIngredientItem> = listOf(
        FoodIngredientItem(
            id = "ing_salmon",
            nameAr = "فيليه سلمون أطلسي",
            nameEn = "Wild Atlantic Salmon",
            category = FoodIngredientCategory.PROTEIN,
            servingAr = "150 غ مشوي",
            servingEn = "150g grilled",
            calories = 280,
            proteinG = 34.0,
            carbsG = 0.0,
            fatG = 15.0,
            fiberG = 0.0,
            benefitsAr = listOf(
                "غني بأحماض أوميغا 3 (EPA & DHA) لدعم صحة القلب والتركيز.",
                "مصدر متكامل للبروتين سريع الامتصاص للاستشفاء العضلي.",
                "يحتوي على فيتامين D والسيلينيوم طبيعياً."
            ),
            benefitsEn = listOf(
                "Rich in Omega-3 EPA & DHA supporting cardiovascular health.",
                "Complete bioavailable protein for muscle recovery and satiety.",
                "Naturally high in Vitamin D, B12, and selenium."
            ),
            nutritionHighlightAr = "أوميغا 3 • 34غ بروتين",
            nutritionHighlightEn = "Omega-3 • 34g Protein",
            allergenTag = "Fish",
            relatedRecipeIds = listOf("disc_salmon_quinoa"),
            imageResId = R.drawable.img_recipe_salmon
        ),
        FoodIngredientItem(
            id = "ing_chicken_breast",
            nameAr = "صدر دجاج مشوي متبل",
            nameEn = "Herb-Grilled Chicken Breast",
            category = FoodIngredientCategory.PROTEIN,
            servingAr = "150 غ مطبوخ",
            servingEn = "150g cooked",
            calories = 235,
            proteinG = 43.0,
            carbsG = 0.0,
            fatG = 5.0,
            fiberG = 0.0,
            benefitsAr = listOf(
                "أعلى نسبة بروتين صافي مقابل سعرات منخفضة.",
                "غني بفيتامين B6 والنياسين لتنشيط استقلاب الطاقة.",
                "مثالي لوجبات إنقاص الوزن وبناء الكتلة العضلية."
            ),
            benefitsEn = listOf(
                "High protein density with minimal saturated fat.",
                "Packed with Vitamin B6 and niacin to support energy metabolism.",
                "Ideal staple for fat-loss and lean muscle meal plans."
            ),
            nutritionHighlightAr = "43غ بروتين • دهون منخفضة",
            nutritionHighlightEn = "43g Protein • Ultra Lean",
            relatedRecipeIds = listOf("disc_chicken_quinoa"),
            imageResId = R.drawable.food_grilled_bowl_1796849263737
        ),
        FoodIngredientItem(
            id = "ing_quinoa",
            nameAr = "كينوا مطبوخة ثلاثية الألوان",
            nameEn = "Tri-Color Cooked Quinoa",
            category = FoodIngredientCategory.WHOLE_GRAIN,
            servingAr = "1 كوب (185 غ)",
            servingEn = "1 cup (185g)",
            calories = 222,
            proteinG = 8.1,
            carbsG = 39.4,
            fatG = 3.5,
            fiberG = 5.2,
            benefitsAr = listOf(
                "حبوب كاملة خالية من الغلوتين تحتوي على الأحماض الأمينية التسعة.",
                "ألياف بطيئة الهضم تمنح طاقة مستقرة دون ارتفاع مفاجئ للسكر.",
                "مصدر ممتاز للمغنيسيوم والحديد والزنك."
            ),
            benefitsEn = listOf(
                "Naturally gluten-free complete plant protein with all 9 essential amino acids.",
                "Slow-digesting complex fiber stabilizes blood sugar and satiety.",
                "Strong plant source of magnesium, iron, and folate."
            ),
            nutritionHighlightAr = "خالي غلوتين • 5.2غ ألياف",
            nutritionHighlightEn = "Gluten-Free • 5.2g Fiber",
            relatedRecipeIds = listOf("disc_salmon_quinoa", "disc_chicken_quinoa"),
            imageResId = R.drawable.food_grilled_bowl_1796849263737
        ),
        FoodIngredientItem(
            id = "ing_avocado",
            nameAr = "أفوكادو طازج",
            nameEn = "Fresh Hass Avocado",
            category = FoodIngredientCategory.HEALTHY_FAT,
            servingAr = "نصف حبة (75 غ)",
            servingEn = "1/2 fruit (75g)",
            calories = 120,
            proteinG = 1.5,
            carbsG = 6.4,
            fatG = 11.0,
            fiberG = 5.0,
            benefitsAr = listOf(
                "دهون أحادية غير مشبعة تعزز امتصاص الفيتامينات A و D و E.",
                "بوتاسيوم أعلى من الموز نسبياً لتوازن السوائل وضغط الدم.",
                "يمنح قواماً كريمياً طبيعياً يغني عن الصلصات المصنعة."
            ),
            benefitsEn = listOf(
                "Monounsaturated oleic fats boost absorption of fat-soluble vitamins.",
                "Rich in potassium to support hydration and recovery.",
                "High prebiotic fiber promotes fullness without processed dressings."
            ),
            nutritionHighlightAr = "دهون أحادية • 5غ ألياف",
            nutritionHighlightEn = "Monounsaturated • 5g Fiber",
            relatedRecipeIds = listOf("disc_salmon_quinoa", "disc_jordanian_zaatar_labneh"),
            imageResId = R.drawable.food_avocado_labneh_1796849255502
        ),
        FoodIngredientItem(
            id = "ing_greek_yogurt",
            nameAr = "زبادي يوناني مصفى",
            nameEn = "Strained Greek Yogurt (2%)",
            category = FoodIngredientCategory.DAIRY,
            servingAr = "1 كوب (170 غ)",
            servingEn = "1 cup (170g)",
            calories = 135,
            proteinG = 18.0,
            carbsG = 7.0,
            fatG = 3.5,
            fiberG = 0.0,
            benefitsAr = listOf(
                "بروبيوتيك حي طبيعي يدعم صحة الأمعاء والمناعة.",
                "بروتين كازين ومصل طبيعي يبقيك شبعاناً لساعات.",
                "غني بالكالسيوم والفوسفور لصحة العظام."
            ),
            benefitsEn = listOf(
                "Live probiotic cultures support gut microbiome balance.",
                "Dense dual-action whey & casein protein prolongs fullness.",
                "Bioavailable calcium supports bone density and recovery."
            ),
            nutritionHighlightAr = "بروبيوتيك • 18غ بروتين",
            nutritionHighlightEn = "Probiotic • 18g Protein",
            allergenTag = "Dairy",
            relatedRecipeIds = listOf("disc_berry_yogurt_parfait"),
            imageResId = R.drawable.food_berry_parfait_1796849255564
        ),
        FoodIngredientItem(
            id = "ing_labneh_zaatar",
            nameAr = "لبنة بلدية وزعتر أردني",
            nameEn = "Jordanian Labneh & Wild Za'atar",
            category = FoodIngredientCategory.DAIRY,
            servingAr = "ملعقتان كبيرتان (60 غ)",
            servingEn = "2 tbsp (60g)",
            calories = 115,
            proteinG = 6.2,
            carbsG = 3.1,
            fatG = 8.4,
            fiberG = 0.6,
            benefitsAr = listOf(
                "وجبة تراثية خفيفة سهلة الهضم غنية بالكالسيوم والبكتيريا النافعة.",
                "الزعتر البري غني بمضادات الأكسدة والثيمول والسمسم المحمص."
            ),
            benefitsEn = listOf(
                "Creamy cultured Levantine dairy offering gut-friendly probiotics.",
                "Wild oregano & sumac deliver potent polyphenols and mineral support."
            ),
            nutritionHighlightAr = "كالسيوم • مضادات أكسدة",
            nutritionHighlightEn = "Probiotic • Polyphenols",
            allergenTag = "Dairy",
            relatedRecipeIds = listOf("disc_jordanian_zaatar_labneh"),
            imageResId = R.drawable.food_avocado_labneh_1796849255502
        ),
        FoodIngredientItem(
            id = "ing_chickpeas",
            nameAr = "حمص حب مسلوق",
            nameEn = "Steamed Chickpeas",
            category = FoodIngredientCategory.WHOLE_GRAIN,
            servingAr = "نصف كوب (82 غ)",
            servingEn = "1/2 cup (82g)",
            calories = 134,
            proteinG = 7.3,
            carbsG = 22.5,
            fatG = 2.1,
            fiberG = 6.2,
            benefitsAr = listOf(
                "بروتين نباتي متوازن وألياف ذائبة تخفض الكوليسترول الضار.",
                "مؤشر جلايسيمي منخفض يمنح طاقة ممتدة خلال اليوم."
            ),
            benefitsEn = listOf(
                "Sustained plant protein paired with 6g of soluble prebiotic fiber.",
                "Low glycemic release provides steady afternoon energy."
            ),
            nutritionHighlightAr = "بروتين نباتي • 6.2غ ألياف",
            nutritionHighlightEn = "Plant Protein • 6.2g Fiber",
            relatedRecipeIds = listOf("disc_chicken_quinoa", "disc_hummus_veggie_snack"),
            imageResId = R.drawable.img_slide_community
        ),
        FoodIngredientItem(
            id = "ing_berries",
            nameAr = "توت أزرق وأحمر طازج",
            nameEn = "Fresh Mixed Berries",
            category = FoodIngredientCategory.VEGETABLE_FRUIT,
            servingAr = "1 كوب (140 غ)",
            servingEn = "1 cup (140g)",
            calories = 75,
            proteinG = 1.2,
            carbsG = 17.5,
            fatG = 0.5,
            fiberG = 5.4,
            benefitsAr = listOf(
                "أغنى الفواكه بالأنثوسيانين ومضادات الأكسدة المحاربة للالتهابات.",
                "سكريات طبيعية منخفضة السعرات مقابل فيتامين C عالٍ."
            ),
            benefitsEn = listOf(
                "Concentrated anthocyanin antioxidants protect cellular health.",
                "Low net sugar paired with high Vitamin C and 5.4g natural fiber."
            ),
            nutritionHighlightAr = "مضادات أكسدة • 75 سعرة",
            nutritionHighlightEn = "Antioxidants • 75 kcal",
            relatedRecipeIds = listOf("disc_berry_yogurt_parfait"),
            imageResId = R.drawable.food_berry_parfait_1796849255564
        ),
        FoodIngredientItem(
            id = "ing_spinach_chia",
            nameAr = "سبانخ صغيرة وبذور الشيا",
            nameEn = "Baby Spinach & Chia Seeds",
            category = FoodIngredientCategory.VEGETABLE_FRUIT,
            servingAr = "كوب سبانخ + ملعقة شيا",
            servingEn = "1 cup spinach + 1 tbsp chia",
            calories = 68,
            proteinG = 2.9,
            carbsG = 6.2,
            fatG = 3.8,
            fiberG = 4.9,
            benefitsAr = listOf(
                "يمتص 10 أضعاف وزنه ماءً لدعم الترطيب وصحة الهضم.",
                "مزيج غني بالحديد والفولات وأوميغا 3 النباتية (ALA)."
            ),
            benefitsEn = listOf(
                "Gel-forming soluble fiber locks in hydration and satiety.",
                "Delivers folate, iron, and plant-based ALA Omega-3 fatty acids."
            ),
            nutritionHighlightAr = "أوميغا 3 نباتية • حديد",
            nutritionHighlightEn = "Plant ALA • Iron & Fiber",
            relatedRecipeIds = listOf("disc_green_chia_smoothie", "disc_berry_yogurt_parfait"),
            imageResId = R.drawable.food_grilled_bowl_1796849263737
        )
    )

    fun isAllergyConflict(allergenOrList: List<String>, userAllergies: List<String>): Boolean {
        if (allergenOrList.isEmpty() || userAllergies.isEmpty()) return false
        return allergenOrList.any { item ->
            userAllergies.any { ua ->
                val cleanUa = ua.trim()
                val cleanItem = item.trim()
                cleanUa.isNotEmpty() && (
                    cleanItem.contains(cleanUa, ignoreCase = true) ||
                        cleanUa.contains(cleanItem, ignoreCase = true) ||
                        (cleanUa.contains("milk", true) && cleanItem.equals("Dairy", true)) ||
                        (cleanUa.contains("حليب", true) && cleanItem.equals("Dairy", true)) ||
                        (cleanUa.contains("سمك", true) && cleanItem.equals("Fish", true)) ||
                        (cleanUa.contains("غلوتين", true) && cleanItem.contains("Gluten", true)) ||
                        (cleanUa.contains("سمسم", true) && cleanItem.equals("Sesame", true))
                    )
            }
        }
    }

    fun safeRecipesForAccount(
        account: UserAccount?,
        goalFilter: DiscoverGoalFilter,
        categoryFilter: FoodCategoryFilter,
        isArabic: Boolean,
        cuisineRegion: RecipeCuisineRegion = RecipeCuisineRegion.ALL
    ): List<DiscoveryRecipe> {
        val allergies = account?.allergies.orEmpty()
        val avoided = account?.avoidedFoods.orEmpty()
        return NawashefDiscoveryCatalog.allRecipes
            .filterNot { recipe -> isAllergyConflict(recipe.allergens, allergies) }
            .filter { recipe ->
                val matchesGoal = goalFilter == DiscoverGoalFilter.ALL || recipe.goalTags.contains(goalFilter)
                val matchesCat = categoryFilter == FoodCategoryFilter.ALL || recipe.category == categoryFilter
                val matchesRegion = cuisineRegion == RecipeCuisineRegion.ALL || recipe.cuisineRegion == cuisineRegion
                matchesGoal && matchesCat && matchesRegion
            }
            .sortedByDescending { recipe ->
                var score = 0
                val userGoal = NutritionGoal.fromRaw(account?.nutritionGoal)
                val targetDiscover = when (userGoal) {
                    NutritionGoal.LOSE_WEIGHT -> DiscoverGoalFilter.LOSE_WEIGHT
                    NutritionGoal.GAIN_MUSCLE -> DiscoverGoalFilter.GAIN_MUSCLE
                    NutritionGoal.MAINTAIN -> DiscoverGoalFilter.MAINTAIN
                    NutritionGoal.EAT_HEALTHY -> DiscoverGoalFilter.EAT_HEALTHY
                }
                if (recipe.goalTags.contains(targetDiscover)) score += 3
                val ingText = recipe.ingredients(isArabic).joinToString(" ").lowercase()
                if (account?.favoriteFoods.orEmpty().any { fav -> ingText.contains(fav.lowercase()) }) score += 2
                if (avoided.any { av -> ingText.contains(av.lowercase()) || recipe.title(isArabic).lowercase().contains(av.lowercase()) }) {
                    score -= 4
                }
                score
            }
    }

    fun searchAll(
        query: String,
        category: SearchCategory,
        account: UserAccount?,
        savedRecipes: List<SavedRecipe>,
        communityPosts: List<CommunityPost>,
        publicProfiles: List<PublicProfile>,
        isArabic: Boolean
    ): GlobalSearchResults {
        val q = query.trim().lowercase()
        val allergies = account?.allergies.orEmpty()

        val allSafeFoods = ingredients.filterNot { item ->
            item.allergenTag != null && isAllergyConflict(listOf(item.allergenTag), allergies)
        }
        val matchedFoods = if (category in listOf(SearchCategory.ALL, SearchCategory.FOODS, SearchCategory.INGREDIENTS, SearchCategory.NUTRITION)) {
            if (q.isBlank()) allSafeFoods.take(6)
            else allSafeFoods.filter { item ->
                val matchesText = item.nameAr.lowercase().contains(q) ||
                    item.nameEn.lowercase().contains(q) ||
                    item.category.arLabel.lowercase().contains(q) ||
                    item.category.enLabel.lowercase().contains(q) ||
                    item.nutritionHighlightAr.lowercase().contains(q) ||
                    item.nutritionHighlightEn.lowercase().contains(q) ||
                    item.benefitsAr.any { it.lowercase().contains(q) } ||
                    item.benefitsEn.any { it.lowercase().contains(q) }
                val matchesNutrientKeyword = category == SearchCategory.NUTRITION && (
                    q in listOf("protein", "omega", "fiber", "kcal", "بروتين", "ألياف", "أوميغا", "سعرات") ||
                        matchesText
                    )
                matchesText || matchesNutrientKeyword
            }
        } else emptyList()

        val safeRecipes = NawashefDiscoveryCatalog.allRecipes.filterNot { recipe ->
            isAllergyConflict(recipe.allergens, allergies)
        }
        val matchedRecipes = if (category in listOf(SearchCategory.ALL, SearchCategory.RECIPES, SearchCategory.FOODS, SearchCategory.NUTRITION)) {
            if (q.isBlank()) safeRecipes.take(5)
            else safeRecipes.filter { recipe ->
                recipe.titleAr.lowercase().contains(q) ||
                    recipe.titleEn.lowercase().contains(q) ||
                    recipe.nativeName.lowercase().contains(q) ||
                    recipe.cuisineAr.lowercase().contains(q) ||
                    recipe.cuisineEn.lowercase().contains(q) ||
                    recipe.countryAr.lowercase().contains(q) ||
                    recipe.countryEn.lowercase().contains(q) ||
                    recipe.worldRegion.arLabel.lowercase().contains(q) ||
                    recipe.worldRegion.enLabel.lowercase().contains(q) ||
                    recipe.dietaryTags.any { it.lowercase().contains(q) } ||
                    recipe.summaryAr.lowercase().contains(q) ||
                    recipe.summaryEn.lowercase().contains(q) ||
                    recipe.ingredientsAr.any { it.lowercase().contains(q) } ||
                    recipe.ingredientsEn.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val matchedSaved = if (category in listOf(SearchCategory.ALL, SearchCategory.RECIPES)) {
            if (q.isBlank()) savedRecipes.take(4)
            else savedRecipes.filter { r ->
                r.title.lowercase().contains(q) ||
                    r.cuisine.lowercase().contains(q) ||
                    r.ingredients.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val matchedPosts = if (category in listOf(SearchCategory.ALL, SearchCategory.COMMUNITY)) {
            val visible = communityPosts.filter { !it.hidden }
            if (q.isBlank()) visible.take(4)
            else visible.filter { post ->
                post.content.lowercase().contains(q) ||
                    post.authorName.lowercase().contains(q) ||
                    post.tags.any { it.lowercase().contains(q) }
            }
        } else emptyList()

        val matchedUsers = if (category in listOf(SearchCategory.ALL, SearchCategory.USERS)) {
            if (q.isBlank()) publicProfiles.take(5)
            else publicProfiles.filter { p ->
                p.displayName.lowercase().contains(q) || p.bio.lowercase().contains(q)
            }
        } else emptyList()

        return GlobalSearchResults(
            foods = matchedFoods,
            recipes = matchedRecipes,
            savedRecipes = matchedSaved,
            posts = matchedPosts,
            users = matchedUsers
        )
    }

    fun smartSearchSuggestions(account: UserAccount?, isArabic: Boolean): List<String> {
        val goal = NutritionGoal.fromRaw(account?.nutritionGoal)
        val allergies = account?.allergies.orEmpty()
        val base = mutableListOf<String>()
        if (isArabic) {
            when (goal) {
                NutritionGoal.GAIN_MUSCLE -> base += listOf("بروتين", "صدر دجاج", "كينوا", "سلمون")
                NutritionGoal.LOSE_WEIGHT -> base += listOf("قليل السعرات", "سلطة", "بارفيه", "شيا")
                NutritionGoal.MAINTAIN -> base += listOf("أردني", "متوازن", "أفوكادو")
                NutritionGoal.EAT_HEALTHY -> base += listOf("أوميغا 3", "لبنة", "توت", "حمص")
            }
        } else {
            when (goal) {
                NutritionGoal.GAIN_MUSCLE -> base += listOf("Protein", "Chicken", "Quinoa", "Salmon")
                NutritionGoal.LOSE_WEIGHT -> base += listOf("Low calorie", "Parfait", "Spinach", "Chia")
                NutritionGoal.MAINTAIN -> base += listOf("Jordanian", "Balanced", "Avocado")
                NutritionGoal.EAT_HEALTHY -> base += listOf("Omega-3", "Labneh", "Berries", "Hummus")
            }
        }
        return base.filterNot { term ->
            (term.contains("salmon", true) || term.contains("سلمون")) && isAllergyConflict(listOf("Fish"), allergies) ||
                (term.contains("labneh", true) || term.contains("لبنة") || term.contains("parfait", true) || term.contains("بارفيه")) &&
                isAllergyConflict(listOf("Dairy"), allergies)
        }.distinct()
    }

    fun thumbnailForMeal(meal: MealEntry): Int {
        val text = (meal.title + " " + meal.ingredients.joinToString(" ")).lowercase()
        return when {
            text.contains("salmon") || text.contains("سلمون") || text.contains("سمك") -> R.drawable.img_recipe_salmon
            text.contains("labneh") || text.contains("لبنة") || text.contains("za'atar") || text.contains("زعتر") || text.contains("avocado") || text.contains("أفوكادو") ->
                R.drawable.food_avocado_labneh_1796849255502
            text.contains("yogurt") || text.contains("زبادي") || text.contains("berry") || text.contains("توت") || text.contains("oat") || text.contains("شوفان") ->
                R.drawable.food_berry_parfait_1796849255564
            text.contains("chicken") || text.contains("دجاج") || text.contains("quinoa") || text.contains("كينوا") || text.contains("turkey") ->
                R.drawable.food_grilled_bowl_1796849263737
            text.contains("hummus") || text.contains("حمص") -> R.drawable.img_slide_community
            else -> when (MealType.fromRaw(meal.mealType)) {
                MealType.BREAKFAST -> R.drawable.food_avocado_labneh_1796849255502
                MealType.LUNCH -> R.drawable.food_grilled_bowl_1796849263737
                MealType.DINNER -> R.drawable.img_recipe_salmon
                MealType.SNACK -> R.drawable.food_berry_parfait_1796849255564
            }
        }
    }
}
