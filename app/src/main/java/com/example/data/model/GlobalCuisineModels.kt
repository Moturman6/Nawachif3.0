package com.example.data.model

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlin.math.roundToInt

enum class WorldRegion(val arLabel: String, val enLabel: String, val emoji: String) {
    ARAB("العربي", "Arab World", "🕌"),
    ASIAN("الآسيوي", "Asian", "🥢"),
    EUROPEAN("الأوروبي", "European", "🏛️"),
    AMERICAS("الأمريكتان", "Americas", "🌎"),
    AFRICAN("الأفريقي", "African", "🌍"),
    OCEANIA("أوقيانوسيا", "Oceania", "🌏"),
    OTHER("عالمي", "Global Other", "🌐");

    companion object {
        fun fromRaw(raw: String?): WorldRegion =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: OTHER
    }
}

enum class ReliabilityGrade(val arLabel: String, val enLabel: String) {
    VERIFIED("موثّق", "Verified"),
    CALCULATED("محسوب", "Calculated"),
    ESTIMATED("تقديري", "Estimated");

    companion object {
        fun fromRaw(raw: String?): ReliabilityGrade =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CALCULATED
    }
}

enum class VerificationStatus(val arLabel: String, val enLabel: String) {
    REVIEWED("مراجع", "Reviewed"),
    AI_SUGGESTED("مقترح بالذكاء", "AI Suggested");

    companion object {
        fun fromRaw(raw: String?): VerificationStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: REVIEWED
    }
}

enum class CookingMethod(val arLabel: String, val enLabel: String) {
    GRILLED("شوي", "Grilled"),
    BAKED("خبز بالفرن", "Baked"),
    STEAMED("على البخار", "Steamed"),
    AIR_FRIED("مقلاة هوائية", "Air-Fried"),
    SAUTEED("تشويح خفيف", "Sautéed"),
    RAW_FRESH("طازج بدون طهي", "Fresh / No-Cook"),
    SLOW_COOKED("طهي بطيء", "Slow-Cooked"),
    BOILED("سلق", "Simmered / Boiled");

    companion object {
        fun fromRaw(raw: String?): CookingMethod? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
    }
}

@Keep
@IgnoreExtraProperties
data class StructuredIngredient(
    val nameAr: String = "",
    val nameEn: String = "",
    val amountG: Double = 0.0,
    val unitAr: String = "",
    val unitEn: String = "",
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0
) {
    fun displayText(isArabic: Boolean): String {
        val unit = if (isArabic) unitAr else unitEn
        val name = if (isArabic) nameAr else nameEn
        return if (unit.isNotBlank()) "$unit $name".trim() else name
    }
}

data class IngredientMacroTotals(
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double
)

fun calculateIngredientNutritionTotals(ingredients: List<StructuredIngredient>): IngredientMacroTotals {
    if (ingredients.isEmpty()) return IngredientMacroTotals(0, 0.0, 0.0, 0.0, 0.0)
    fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
    return IngredientMacroTotals(
        calories = ingredients.sumOf { it.calories },
        proteinG = round1(ingredients.sumOf { it.proteinG }),
        carbsG = round1(ingredients.sumOf { it.carbsG }),
        fatG = round1(ingredients.sumOf { it.fatG }),
        fiberG = round1(ingredients.sumOf { it.fiberG })
    )
}

@Keep
@IgnoreExtraProperties
data class GlobalCuisine(
    val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val nativeName: String = "",
    val countryCode: String = "",
    val flagEmoji: String = "🍽️",
    val region: String = WorldRegion.OTHER.name,
    val overviewAr: String = "",
    val overviewEn: String = "",
    val cultureAr: String = "",
    val cultureEn: String = "",
    val signatureStaplesAr: List<String> = emptyList(),
    val signatureStaplesEn: List<String> = emptyList(),
    val popularityRank: Int = 50,
    val updatedBy: String = "",
    val updatedAt: Timestamp? = null
) {
    val worldRegion: WorldRegion
        get() = WorldRegion.fromRaw(region)

    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    fun overview(isArabic: Boolean): String = if (isArabic) overviewAr else overviewEn
    fun culture(isArabic: Boolean): String = if (isArabic) cultureAr else cultureEn
    fun staples(isArabic: Boolean): List<String> = if (isArabic) signatureStaplesAr else signatureStaplesEn
}

@Keep
@IgnoreExtraProperties
data class GlobalRecipeDoc(
    val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val nativeName: String = "",
    val summaryAr: String = "",
    val summaryEn: String = "",
    val cuisineId: String = "",
    val cuisineAr: String = "",
    val cuisineEn: String = "",
    val worldRegion: String = WorldRegion.OTHER.name,
    val countryCode: String = "",
    val category: String = FoodCategoryFilter.LUNCH.name,
    val calories: Int = 350,
    val proteinG: Double = 25.0,
    val carbsG: Double = 35.0,
    val fatG: Double = 10.0,
    val fiberG: Double = 5.0,
    val prepMinutes: Int = 15,
    val cookMinutes: Int = 15,
    val servings: Int = 1,
    val ingredientsAr: List<String> = emptyList(),
    val ingredientsEn: List<String> = emptyList(),
    val stepsAr: List<String> = emptyList(),
    val stepsEn: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val dietaryTags: List<String> = emptyList(),
    val cookingMethods: List<String> = emptyList(),
    val toolsAr: List<String> = emptyList(),
    val toolsEn: List<String> = emptyList(),
    val substitutionsAr: String = "",
    val substitutionsEn: String = "",
    val veganOptionAr: String = "",
    val veganOptionEn: String = "",
    val glutenFreeOptionAr: String = "",
    val glutenFreeOptionEn: String = "",
    val reliabilityGrade: String = ReliabilityGrade.CALCULATED.name,
    val verificationStatus: String = VerificationStatus.REVIEWED.name,
    val recipeSource: String = "Nawashef Global Culinary Editorial",
    val nutritionSource: String = "USDA FoodData Central & Regional Tables",
    val updatedBy: String = "",
    val updatedAt: Timestamp? = null
) {
    fun toDiscoveryRecipe(): DiscoveryRecipe {
        val regionEnum = WorldRegion.fromRaw(worldRegion)
        val catEnum = FoodCategoryFilter.entries.firstOrNull { it.name == category } ?: FoodCategoryFilter.LUNCH
        val methods = cookingMethods.mapNotNull { CookingMethod.fromRaw(it) }.ifEmpty { listOf(CookingMethod.GRILLED) }
        val goals = buildList {
            if (calories <= 380) add(DiscoverGoalFilter.LOSE_WEIGHT)
            if (proteinG >= 25.0) add(DiscoverGoalFilter.HIGH_PROTEIN)
            if (proteinG >= 28.0 && calories >= 360) add(DiscoverGoalFilter.GAIN_MUSCLE)
            if ((prepMinutes + cookMinutes) <= 20) add(DiscoverGoalFilter.QUICK_HEALTHY)
            add(DiscoverGoalFilter.EAT_HEALTHY)
        }.distinct()
        val thumb = when (catEnum) {
            FoodCategoryFilter.BREAKFAST -> R.drawable.food_avocado_labneh_1796849255502
            FoodCategoryFilter.DESSERTS -> R.drawable.food_berry_parfait_1796849255564
            FoodCategoryFilter.DRINKS -> R.drawable.food_berry_parfait_1796849255564
            FoodCategoryFilter.SNACKS -> R.drawable.img_slide_community
            else -> if ("Fish" in allergens) R.drawable.img_recipe_salmon else R.drawable.food_grilled_bowl_1796849263737
        }
        return DiscoveryRecipe(
            id = id,
            titleAr = titleAr,
            titleEn = titleEn,
            summaryAr = summaryAr.ifBlank { "وصفة عالمية من المطبخ $cuisineAr" },
            summaryEn = summaryEn.ifBlank { "Global dish from $cuisineEn cuisine" },
            cuisineAr = cuisineAr,
            cuisineEn = cuisineEn,
            category = catEnum,
            goalTags = goals,
            difficulty = if (prepMinutes + cookMinutes <= 25) RecipeDifficulty.EASY else RecipeDifficulty.MEDIUM,
            prepMinutes = (prepMinutes + cookMinutes).coerceAtLeast(1),
            calories = calories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            imageResId = thumb,
            publishedAtEpochMs = updatedAt?.toDate()?.time?.coerceAtMost(1796630000000L) ?: 1796620000000L,
            ingredientsAr = ingredientsAr.ifEmpty { ingredientsEn },
            ingredientsEn = ingredientsEn.ifEmpty { ingredientsAr },
            stepsAr = stepsAr.ifEmpty { stepsEn },
            stepsEn = stepsEn.ifEmpty { stepsAr },
            allergens = allergens,
            isFeaturedDayRecipe = false,
            cuisineRegion = if (regionEnum == WorldRegion.ARAB) RecipeCuisineRegion.EASTERN else RecipeCuisineRegion.WESTERN,
            nativeName = nativeName,
            countryCode = countryCode,
            countryAr = cuisineAr,
            countryEn = cuisineEn,
            worldRegion = regionEnum,
            cuisineId = cuisineId,
            cookMinutes = cookMinutes,
            servings = servings.coerceAtLeast(1),
            fiberG = fiberG,
            toolsAr = toolsAr,
            toolsEn = toolsEn,
            cookingMethods = methods,
            dietaryTags = dietaryTags,
            substitutionsAr = substitutionsAr,
            substitutionsEn = substitutionsEn,
            veganOptionAr = veganOptionAr,
            veganOptionEn = veganOptionEn,
            glutenFreeOptionAr = glutenFreeOptionAr,
            glutenFreeOptionEn = glutenFreeOptionEn,
            recipeSource = recipeSource,
            nutritionSource = nutritionSource,
            reliabilityGrade = ReliabilityGrade.fromRaw(reliabilityGrade),
            verificationStatus = VerificationStatus.fromRaw(verificationStatus)
        )
    }
}

data class CuisineCoverageItem(
    val cuisine: GlobalCuisine,
    val recipeCount: Int,
    val isLowCoverage: Boolean
)

data class BulkRecipeImportResult(
    val readyToImport: List<GlobalRecipeDoc>,
    val skippedDuplicateIds: List<String>,
    val errors: List<String>
)
