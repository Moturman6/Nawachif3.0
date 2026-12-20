package com.example.data.model

import com.example.R

internal fun si(
    nameAr: String,
    nameEn: String,
    amountG: Double,
    unitAr: String,
    unitEn: String,
    calories: Int,
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    fiberG: Double
): StructuredIngredient = StructuredIngredient(
    nameAr = nameAr,
    nameEn = nameEn,
    amountG = amountG,
    unitAr = unitAr,
    unitEn = unitEn,
    calories = calories,
    proteinG = proteinG,
    carbsG = carbsG,
    fatG = fatG,
    fiberG = fiberG
)

internal fun worldRecipe(
    id: String,
    cuisineId: String,
    titleAr: String,
    titleEn: String,
    nativeName: String,
    summaryAr: String,
    summaryEn: String,
    originHistoryAr: String,
    originHistoryEn: String,
    category: FoodCategoryFilter,
    prepMinutes: Int,
    cookMinutes: Int,
    servings: Int = 1,
    publishedAtEpochMs: Long,
    structuredIngredients: List<StructuredIngredient>,
    stepsAr: List<String>,
    stepsEn: List<String>,
    allergens: List<String> = emptyList(),
    dietaryTags: List<String> = emptyList(),
    cookingMethods: List<CookingMethod> = listOf(CookingMethod.GRILLED),
    toolsAr: List<String> = listOf("مقلاة غير لاصقة", "سكين مطبخ"),
    toolsEn: List<String> = listOf("Non-stick skillet", "Chef knife"),
    substitutionsAr: String = "",
    substitutionsEn: String = "",
    veganOptionAr: String = "",
    veganOptionEn: String = "",
    glutenFreeOptionAr: String = "",
    glutenFreeOptionEn: String = "",
    imageResId: Int? = null,
    recipeSource: String = "Nawashef Global Culinary Editorial",
    nutritionSource: String = "USDA FoodData Central & Regional Tables"
): DiscoveryRecipe {
    val cuisine = GlobalCuisinesCatalog.findByIdOrName(cuisineId)
    val totals = calculateIngredientNutritionTotals(structuredIngredients)
    val totalMinutes = (prepMinutes + cookMinutes).coerceAtLeast(1)
    val goals = buildList {
        if (totals.calories <= 390) add(DiscoverGoalFilter.LOSE_WEIGHT)
        if (totals.proteinG >= 24.0) add(DiscoverGoalFilter.HIGH_PROTEIN)
        if (totals.proteinG >= 27.0 && totals.calories >= 350) add(DiscoverGoalFilter.GAIN_MUSCLE)
        if (totalMinutes <= 20) add(DiscoverGoalFilter.QUICK_HEALTHY)
        if (totals.calories in 300..490) add(DiscoverGoalFilter.MAINTAIN)
        add(DiscoverGoalFilter.EAT_HEALTHY)
    }.distinct()

    val resolvedImage = imageResId ?: when (category) {
        FoodCategoryFilter.BREAKFAST -> R.drawable.food_avocado_labneh_1796849255502
        FoodCategoryFilter.DESSERTS, FoodCategoryFilter.DRINKS -> R.drawable.food_berry_parfait_1796849255564
        FoodCategoryFilter.SNACKS -> R.drawable.img_slide_community
        else -> if ("Fish" in allergens || "Shellfish" in allergens) R.drawable.img_recipe_salmon else R.drawable.food_grilled_bowl_1796849263737
    }

    val worldRegion = cuisine?.worldRegion ?: WorldRegion.OTHER
    return DiscoveryRecipe(
        id = id,
        titleAr = titleAr,
        titleEn = titleEn,
        summaryAr = summaryAr,
        summaryEn = summaryEn,
        cuisineAr = cuisine?.nameAr ?: cuisineId,
        cuisineEn = cuisine?.nameEn ?: cuisineId,
        category = category,
        goalTags = goals,
        difficulty = if (totalMinutes <= 25) RecipeDifficulty.EASY else RecipeDifficulty.MEDIUM,
        prepMinutes = totalMinutes,
        calories = totals.calories,
        proteinG = totals.proteinG,
        carbsG = totals.carbsG,
        fatG = totals.fatG,
        imageResId = resolvedImage,
        publishedAtEpochMs = publishedAtEpochMs.coerceAtMost(1796635000000L),
        ingredientsAr = structuredIngredients.map { it.displayText(isArabic = true) },
        ingredientsEn = structuredIngredients.map { it.displayText(isArabic = false) },
        stepsAr = stepsAr,
        stepsEn = stepsEn,
        allergens = allergens,
        isFeaturedDayRecipe = false,
        cuisineRegion = if (worldRegion == WorldRegion.ARAB) RecipeCuisineRegion.EASTERN else RecipeCuisineRegion.WESTERN,
        nativeName = nativeName,
        countryCode = cuisine?.countryCode.orEmpty(),
        countryAr = cuisine?.nameAr ?: cuisineId,
        countryEn = cuisine?.nameEn ?: cuisineId,
        worldRegion = worldRegion,
        cuisineId = cuisine?.id ?: cuisineId,
        originHistoryAr = originHistoryAr,
        originHistoryEn = originHistoryEn,
        cookMinutes = cookMinutes,
        servings = servings.coerceAtLeast(1),
        fiberG = totals.fiberG,
        toolsAr = toolsAr,
        toolsEn = toolsEn,
        cookingMethods = cookingMethods,
        dietaryTags = dietaryTags,
        substitutionsAr = substitutionsAr,
        substitutionsEn = substitutionsEn,
        veganOptionAr = veganOptionAr,
        veganOptionEn = veganOptionEn,
        glutenFreeOptionAr = glutenFreeOptionAr,
        glutenFreeOptionEn = glutenFreeOptionEn,
        recipeSource = recipeSource,
        nutritionSource = nutritionSource,
        reliabilityGrade = ReliabilityGrade.CALCULATED,
        verificationStatus = VerificationStatus.REVIEWED,
        structuredIngredients = structuredIngredients
    )
}
