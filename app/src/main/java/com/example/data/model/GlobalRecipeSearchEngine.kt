package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class RecipeSearchFilter(
    val query: String = "",
    val worldRegion: WorldRegion? = null,
    val cuisineId: String? = null,
    val category: FoodCategoryFilter = FoodCategoryFilter.ALL,
    val goalFilter: DiscoverGoalFilter = DiscoverGoalFilter.ALL,
    val dietaryStyle: DietaryStyleOption? = null,
    val maxCalories: Int? = null,
    val minProteinG: Double? = null,
    val maxTotalMinutes: Int? = null,
    val difficulty: RecipeDifficulty? = null,
    val cookingMethod: CookingMethod? = null,
    val requiredIngredient: String = "",
    val reliabilityFilter: ReliabilityGrade? = null
) {
    val hasActiveCriteria: Boolean
        get() = query.isNotBlank() ||
            worldRegion != null ||
            !cuisineId.isNullOrBlank() ||
            category != FoodCategoryFilter.ALL ||
            goalFilter != DiscoverGoalFilter.ALL ||
            dietaryStyle != null ||
            maxCalories != null ||
            minProteinG != null ||
            maxTotalMinutes != null ||
            difficulty != null ||
            cookingMethod != null ||
            requiredIngredient.isNotBlank() ||
            reliabilityFilter != null
}

object GlobalRecipeSearchEngine {
    fun search(
        filter: RecipeSearchFilter,
        account: UserAccount?,
        isArabic: Boolean,
        recipes: List<DiscoveryRecipe> = NawashefDiscoveryCatalog.allRecipes
    ): List<DiscoveryRecipe> {
        val allergies = account?.allergies.orEmpty()
        val avoided = account?.avoidedFoods.orEmpty()
        val favorites = account?.favoriteFoods.orEmpty()
        val q = filter.query.trim().lowercase()
        val reqIng = filter.requiredIngredient.trim().lowercase()
        val targetCuisineId = filter.cuisineId?.trim()?.lowercase().orEmpty()

        return recipes
            .asSequence()
            .filterNot { recipe -> NawashefFoodCatalog.isAllergyConflict(recipe.allergens, allergies) }
            .filter { recipe ->
                val matchesRegion = filter.worldRegion == null || recipe.worldRegion == filter.worldRegion
                val matchesCuisine = targetCuisineId.isEmpty() ||
                    recipe.resolvedCuisineId().equals(targetCuisineId, ignoreCase = true) ||
                    recipe.cuisineEn.lowercase().contains(targetCuisineId) ||
                    recipe.cuisineAr.lowercase().contains(targetCuisineId)
                val matchesCategory = filter.category == FoodCategoryFilter.ALL || recipe.category == filter.category
                val matchesGoal = filter.goalFilter == DiscoverGoalFilter.ALL || recipe.goalTags.contains(filter.goalFilter)
                val matchesCal = filter.maxCalories == null || recipe.calories <= filter.maxCalories
                val matchesProt = filter.minProteinG == null || recipe.proteinG >= filter.minProteinG
                val matchesTime = filter.maxTotalMinutes == null || recipe.prepMinutes <= filter.maxTotalMinutes
                val matchesDiff = filter.difficulty == null || recipe.difficulty == filter.difficulty
                val matchesMethod = filter.cookingMethod == null || recipe.cookingMethods.contains(filter.cookingMethod)
                val matchesRel = filter.reliabilityFilter == null || recipe.reliabilityGrade == filter.reliabilityFilter
                val matchesDiet = when (filter.dietaryStyle) {
                    null, DietaryStyleOption.NO_PREFERENCE, DietaryStyleOption.BALANCED -> true
                    DietaryStyleOption.SEAFOOD ->
                        "Fish" in recipe.allergens || "Shellfish" in recipe.allergens ||
                            recipe.dietaryTags.any { it.contains("Omega", true) || it.contains("Seafood", true) }
                    DietaryStyleOption.HIGH_PROTEIN -> recipe.proteinG >= 25.0
                    DietaryStyleOption.VEGAN ->
                        recipe.dietaryTags.any { it.equals("Vegan", true) } || recipe.veganOptionEn.isNotBlank()
                    DietaryStyleOption.VEGETARIAN ->
                        recipe.dietaryTags.any { it.equals("Vegetarian", true) || it.equals("Vegan", true) }
                    DietaryStyleOption.KETO -> recipe.carbsG <= 15.0
                    DietaryStyleOption.LOW_CARB -> recipe.carbsG <= 25.0
                }
                val matchesRequiredIng = reqIng.isEmpty() ||
                    recipe.ingredientsAr.any { it.lowercase().contains(reqIng) } ||
                    recipe.ingredientsEn.any { it.lowercase().contains(reqIng) }
                val matchesQuery = q.isEmpty() ||
                    recipe.titleAr.lowercase().contains(q) ||
                    recipe.titleEn.lowercase().contains(q) ||
                    recipe.nativeName.lowercase().contains(q) ||
                    recipe.cuisineAr.lowercase().contains(q) ||
                    recipe.cuisineEn.lowercase().contains(q) ||
                    recipe.countryAr.lowercase().contains(q) ||
                    recipe.countryEn.lowercase().contains(q) ||
                    recipe.worldRegion.arLabel.lowercase().contains(q) ||
                    recipe.worldRegion.enLabel.lowercase().contains(q) ||
                    recipe.summaryAr.lowercase().contains(q) ||
                    recipe.summaryEn.lowercase().contains(q) ||
                    recipe.dietaryTags.any { it.lowercase().contains(q) } ||
                    recipe.ingredientsAr.any { it.lowercase().contains(q) } ||
                    recipe.ingredientsEn.any { it.lowercase().contains(q) }

                matchesRegion && matchesCuisine && matchesCategory && matchesGoal &&
                    matchesCal && matchesProt && matchesTime && matchesDiff &&
                    matchesMethod && matchesRel && matchesDiet && matchesRequiredIng && matchesQuery
            }
            .sortedByDescending { recipe ->
                var score = 0
                if (q.isNotEmpty()) {
                    if (recipe.titleAr.lowercase().contains(q) || recipe.titleEn.lowercase().contains(q)) score += 6
                    if (recipe.cuisineEn.lowercase().contains(q) || recipe.cuisineAr.lowercase().contains(q)) score += 4
                }
                val userGoal = NutritionGoal.fromRaw(account?.nutritionGoal)
                val mappedGoal = when (userGoal) {
                    NutritionGoal.LOSE_WEIGHT -> DiscoverGoalFilter.LOSE_WEIGHT
                    NutritionGoal.GAIN_MUSCLE -> DiscoverGoalFilter.GAIN_MUSCLE
                    NutritionGoal.MAINTAIN -> DiscoverGoalFilter.MAINTAIN
                    NutritionGoal.EAT_HEALTHY -> DiscoverGoalFilter.EAT_HEALTHY
                }
                if (recipe.goalTags.contains(mappedGoal)) score += 3
                val ingJoined = recipe.ingredients(isArabic).joinToString(" ").lowercase()
                if (favorites.any { fav -> ingJoined.contains(fav.lowercase()) }) score += 2
                if (avoided.any { av -> ingJoined.contains(av.lowercase()) || recipe.title(isArabic).lowercase().contains(av.lowercase()) }) {
                    score -= 5
                }
                score
            }
            .toList()
    }

    fun retrieveGroundingRecipes(
        query: String,
        account: UserAccount?,
        isArabic: Boolean,
        limit: Int = 4,
        recipes: List<DiscoveryRecipe> = NawashefDiscoveryCatalog.allRecipes
    ): List<DiscoveryRecipe> {
        val clean = query.trim().lowercase()
        val matchedCuisine = GlobalCuisinesCatalog.allCuisines.firstOrNull { c ->
            clean.contains(c.nameAr.lowercase()) || clean.contains(c.nameEn.lowercase()) || clean.contains(c.id)
        }
        val tokens = clean.split(" ", "،", ",", "؟", "?")
            .map { it.trim() }
            .filter { it.length >= 3 }

        val candidates = if (matchedCuisine != null) {
            search(RecipeSearchFilter(cuisineId = matchedCuisine.id), account, isArabic, recipes)
        } else {
            val safe = search(RecipeSearchFilter(), account, isArabic, recipes)
            val tokenScored = if (tokens.isEmpty()) safe else {
                safe.sortedByDescending { r ->
                    val hay = "${r.titleAr} ${r.titleEn} ${r.cuisineAr} ${r.cuisineEn} ${r.ingredientsAr.joinToString(" ")} ${r.ingredientsEn.joinToString(" ")} ${r.dietaryTags.joinToString(" ")}".lowercase()
                    tokens.count { tok -> hay.contains(tok) }
                }
            }
            tokenScored
        }
        return candidates.take(limit)
    }

    fun computeCuisineCoverage(
        cuisines: List<GlobalCuisine> = GlobalCuisinesCatalog.allCuisines,
        recipes: List<DiscoveryRecipe> = NawashefDiscoveryCatalog.allRecipes
    ): List<CuisineCoverageItem> {
        return cuisines.map { cuisine ->
            val count = recipes.count { recipe ->
                val rid = recipe.resolvedCuisineId()
                rid.equals(cuisine.id, ignoreCase = true) ||
                    recipe.cuisineEn.equals(cuisine.nameEn, ignoreCase = true) ||
                    recipe.cuisineAr.equals(cuisine.nameAr, ignoreCase = true)
            }
            CuisineCoverageItem(
                cuisine = cuisine,
                recipeCount = count,
                isLowCoverage = count < 2
            )
        }
    }

    fun parseRecipesBulkJson(
        jsonText: String,
        updatedBy: String,
        existingRecipes: List<DiscoveryRecipe> = NawashefDiscoveryCatalog.allRecipes
    ): BulkRecipeImportResult {
        val trimmed = jsonText.trim()
        if (trimmed.isEmpty()) {
            return BulkRecipeImportResult(emptyList(), emptyList(), listOf("JSON payload is empty."))
        }
        val existingIds = existingRecipes.map { it.id.trim().lowercase() }.toMutableSet()
        val existingTitles = existingRecipes.flatMap {
            listOf(it.titleEn.trim().lowercase(), it.titleAr.trim().lowercase())
        }.filter { it.isNotEmpty() }.toMutableSet()

        val ready = mutableListOf<GlobalRecipeDoc>()
        val skippedDuplicates = mutableListOf<String>()
        val errors = mutableListOf<String>()

        try {
            val array = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                root.optJSONArray("recipes") ?: JSONArray().put(root)
            }
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val titleEn = obj.optString("titleEn").trim()
                val titleAr = obj.optString("titleAr").trim()
                val cuisineId = obj.optString("cuisineId").trim()
                if (id.isEmpty() || (titleEn.isEmpty() && titleAr.isEmpty())) {
                    errors += "Item #$i missing id or titleAr/titleEn."
                    continue
                }
                val normId = id.lowercase()
                val normEn = titleEn.lowercase()
                val normAr = titleAr.lowercase()
                if (normId in existingIds || (normEn.isNotEmpty() && normEn in existingTitles) || (normAr.isNotEmpty() && normAr in existingTitles)) {
                    skippedDuplicates += id
                    continue
                }
                val matchedCuisine = GlobalCuisinesCatalog.findByIdOrName(cuisineId)
                val calories = obj.optInt("calories", 350).coerceIn(20, 4000)
                val proteinG = obj.optDouble("proteinG", 25.0).coerceIn(0.0, 250.0)
                val carbsG = obj.optDouble("carbsG", 35.0).coerceIn(0.0, 400.0)
                val fatG = obj.optDouble("fatG", 10.0).coerceIn(0.0, 200.0)
                val fiberG = obj.optDouble("fiberG", 4.0).coerceIn(0.0, 100.0)

                val doc = GlobalRecipeDoc(
                    id = id,
                    titleAr = titleAr.ifBlank { titleEn },
                    titleEn = titleEn.ifBlank { titleAr },
                    nativeName = obj.optString("nativeName"),
                    summaryAr = obj.optString("summaryAr"),
                    summaryEn = obj.optString("summaryEn"),
                    cuisineId = matchedCuisine?.id ?: cuisineId.ifBlank { "jordanian" },
                    cuisineAr = obj.optString("cuisineAr").ifBlank { matchedCuisine?.nameAr ?: "عالمي" },
                    cuisineEn = obj.optString("cuisineEn").ifBlank { matchedCuisine?.nameEn ?: "Global" },
                    worldRegion = obj.optString("worldRegion").ifBlank { matchedCuisine?.region ?: WorldRegion.OTHER.name },
                    countryCode = obj.optString("countryCode").ifBlank { matchedCuisine?.countryCode.orEmpty() },
                    category = obj.optString("category").ifBlank { FoodCategoryFilter.LUNCH.name },
                    calories = calories,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    fiberG = fiberG,
                    prepMinutes = obj.optInt("prepMinutes", 10).coerceAtLeast(1),
                    cookMinutes = obj.optInt("cookMinutes", 15).coerceAtLeast(0),
                    servings = obj.optInt("servings", 1).coerceAtLeast(1),
                    ingredientsAr = jsonStringList(obj.optJSONArray("ingredientsAr")),
                    ingredientsEn = jsonStringList(obj.optJSONArray("ingredientsEn")),
                    stepsAr = jsonStringList(obj.optJSONArray("stepsAr")),
                    stepsEn = jsonStringList(obj.optJSONArray("stepsEn")),
                    allergens = jsonStringList(obj.optJSONArray("allergens")),
                    dietaryTags = jsonStringList(obj.optJSONArray("dietaryTags")),
                    cookingMethods = jsonStringList(obj.optJSONArray("cookingMethods")),
                    toolsAr = jsonStringList(obj.optJSONArray("toolsAr")),
                    toolsEn = jsonStringList(obj.optJSONArray("toolsEn")),
                    substitutionsAr = obj.optString("substitutionsAr"),
                    substitutionsEn = obj.optString("substitutionsEn"),
                    veganOptionAr = obj.optString("veganOptionAr"),
                    veganOptionEn = obj.optString("veganOptionEn"),
                    glutenFreeOptionAr = obj.optString("glutenFreeOptionAr"),
                    glutenFreeOptionEn = obj.optString("glutenFreeOptionEn"),
                    reliabilityGrade = obj.optString("reliabilityGrade").ifBlank { ReliabilityGrade.CALCULATED.name },
                    verificationStatus = obj.optString("verificationStatus").ifBlank { VerificationStatus.REVIEWED.name },
                    recipeSource = obj.optString("recipeSource").ifBlank { "Admin Bulk Import" },
                    nutritionSource = obj.optString("nutritionSource").ifBlank { "USDA FoodData Central" },
                    updatedBy = updatedBy
                )
                existingIds += normId
                if (normEn.isNotEmpty()) existingTitles += normEn
                if (normAr.isNotEmpty()) existingTitles += normAr
                ready += doc
            }
        } catch (ex: Exception) {
            errors += (ex.message ?: "Invalid JSON format.")
        }

        return BulkRecipeImportResult(
            readyToImport = ready,
            skippedDuplicateIds = skippedDuplicates,
            errors = errors
        )
    }

    private fun jsonStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }
}
