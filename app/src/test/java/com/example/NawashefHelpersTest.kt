package com.example

import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NawashefHelpersTest {

    @Test
    fun `formatHandle sanitizes email local part and falls back cleanly`() {
        assertEquals("@sara.alifit", NawashefHelpers.formatHandle("Sara.Ali+fit@gmail.com", "Sara"))
        assertEquals("@nawashef_coach", NawashefHelpers.formatHandle("", "Nawashef_Coach!"))
        assertEquals("@nawashef_member", NawashefHelpers.formatHandle("", "   "))
    }

    @Test
    fun `calculateDailyProgress handles normal over and zero target safely`() {
        val normal = NawashefHelpers.calculateDailyProgress(
            consumedCalories = 1000,
            targetCalories = 2000,
            proteinG = 50.0,
            targetProteinG = 100,
            carbsG = 125.0,
            targetCarbsG = 250,
            fatG = 30.0,
            targetFatG = 60,
            waterCups = 4,
            targetWaterCups = 8
        )
        assertEquals(0.5f, normal.calorieRatio, 0.01f)
        assertEquals(1000, normal.remainingCalories)
        assertEquals(0, normal.overCalories)
        assertEquals(0.5f, normal.waterRatio, 0.01f)

        val over = NawashefHelpers.calculateDailyProgress(
            consumedCalories = 2450,
            targetCalories = 2000,
            proteinG = 120.0,
            targetProteinG = 100,
            carbsG = 300.0,
            targetCarbsG = 250,
            fatG = 80.0,
            targetFatG = 60,
            waterCups = 10,
            targetWaterCups = 8
        )
        assertEquals(0, over.remainingCalories)
        assertEquals(450, over.overCalories)
        assertEquals(1f, over.proteinRatio, 0.01f)
        assertEquals(1f, over.waterRatio, 0.01f)

        val zeroTarget = NawashefHelpers.calculateDailyProgress(
            consumedCalories = 100,
            targetCalories = 0,
            proteinG = 0.0,
            targetProteinG = 0,
            carbsG = 0.0,
            targetCarbsG = 0,
            fatG = 0.0,
            targetFatG = 0,
            waterCups = 0,
            targetWaterCups = 0
        )
        assertTrue(zeroTarget.calorieRatio in 0f..1.5f)
    }

    @Test
    fun `calculateWeeklyPerformance handles empty and partial active days`() {
        val empty = NawashefHelpers.calculateWeeklyPerformance(
            dayCalories = listOf(0, 0, 0, 0, 0, 0, 0),
            targetCalories = 2000,
            dailyWaterCups = emptyList()
        )
        assertEquals(0, empty.activeDaysCount)
        assertEquals(0, empty.averageCalories)
        assertEquals(0, empty.adherencePercent)
        assertEquals(0, empty.averageWaterCups)

        // Two within [1400..2300] and one out of range (900) => 2/3 = 66%
        val partial = NawashefHelpers.calculateWeeklyPerformance(
            dayCalories = listOf(0, 1800, 2100, 900, 0, 0, 0),
            targetCalories = 2000,
            dailyWaterCups = listOf(8, 6, 10)
        )
        assertEquals(3, partial.activeDaysCount)
        assertEquals(1600, partial.averageCalories)
        assertEquals(66, partial.adherencePercent)
        assertEquals(8, partial.averageWaterCups)
    }

    @Test
    fun `validateBodyMetrics enforces realistic ranges when non blank`() {
        assertNull(NawashefHelpers.validateBodyMetrics("", "", ""))
        assertNull(NawashefHelpers.validateBodyMetrics("28", "174", "72.5"))
        assertEquals("INVALID_AGE", NawashefHelpers.validateBodyMetrics("9", "170", "65"))
        assertEquals("INVALID_HEIGHT", NawashefHelpers.validateBodyMetrics("25", "95", "65"))
        assertEquals("INVALID_WEIGHT", NawashefHelpers.validateBodyMetrics("25", "170", "18"))
    }

    @Test
    fun `parseShifoRecipe extracts bilingual macros and ingredients`() {
        val arabicReply = """
            ## سلطة سلمون بالأفوكادو
            السعرات: 480 سعرة
            البروتين: 36 جم | الكربوهيدرات: 18 جم | الدهون: 28 جم
            - 150 جم سلمون مشوي
            - نصف حبة أفوكادو
            - خضار ورقية وعصير ليمون
        """.trimIndent()
        val parsedAr = NawashefHelpers.parseShifoRecipe(arabicReply, "وصفة")
        assertTrue(parsedAr.hasParsedMacros)
        assertEquals("سلطة سلمون بالأفوكادو", parsedAr.title)
        assertEquals(480, parsedAr.calories)
        assertEquals(36.0, parsedAr.proteinG, 0.1)
        assertEquals(18.0, parsedAr.carbsG, 0.1)
        assertEquals(28.0, parsedAr.fatG, 0.1)
        assertEquals(3, parsedAr.ingredients.size)

        val englishReply = """
            Grilled Halloumi Quinoa Bowl
            520 kcal total
            Protein: 29g, Carbs: 44g, Fat: 21g
            • Grilled halloumi slices
            • Cooked quinoa
        """.trimIndent()
        val parsedEn = NawashefHelpers.parseShifoRecipe(englishReply, "Shifo Recipe")
        assertEquals(520, parsedEn.calories)
        assertEquals(29.0, parsedEn.proteinG, 0.1)
        assertEquals(44.0, parsedEn.carbsG, 0.1)
        assertEquals(21.0, parsedEn.fatG, 0.1)
        assertEquals(2, parsedEn.ingredients.size)

        val plainReply = "مرحبا! يمكنك شرب المزيد من الماء."
        val noMacros = NawashefHelpers.parseShifoRecipe(plainReply, "Fallback Title")
        assertFalse(noMacros.hasParsedMacros)
        assertEquals("Fallback Title", noMacros.title)
    }

    @Test
    fun `cleanTextForSpeech strips markdown and caps length`() {
        val dirty = "**Healthy Bowl** ## Recipe\n> Enjoy `quinoa`   with herbs!"
        assertEquals("Healthy Bowl Recipe Enjoy quinoa with herbs!", NawashefHelpers.cleanTextForSpeech(dirty))

        val huge = "A".repeat(2000)
        assertEquals(1400, NawashefHelpers.cleanTextForSpeech(huge).length)
    }

    @Test
    fun `buildGoalSuggestedRecipes returns goal-specific bilingual suggestions`() {
        NutritionGoal.entries.forEach { goal ->
            val arList = NawashefHelpers.buildGoalSuggestedRecipes(goal, isArabic = true)
            val enList = NawashefHelpers.buildGoalSuggestedRecipes(goal, isArabic = false)
            assertTrue(arList.isNotEmpty())
            assertTrue(enList.isNotEmpty())
            assertTrue(arList.all { it.calories > 0 && it.ingredients.isNotEmpty() })
            assertTrue(enList.all { it.calories > 0 && it.ingredients.isNotEmpty() })
        }
    }

    @Test
    fun `detectDietAllergyConflicts flags vegan keto and high protein incompatibilities`() {
        val noConflicts = NawashefHelpers.detectDietAllergyConflicts("BALANCED", emptyList(), isArabic = false)
        assertTrue(noConflicts.isEmpty())

        val veganDairy = NawashefHelpers.detectDietAllergyConflicts("VEGAN", listOf("Dairy", "Soy"), isArabic = false)
        assertTrue(veganDairy.isNotEmpty())
        assertTrue(veganDairy.any { it.contains("Soy", ignoreCase = true) || it.contains("Vegan", ignoreCase = true) })

        val ketoDairyNuts = NawashefHelpers.detectDietAllergyConflicts("KETO", listOf("Dairy", "Tree Nuts"), isArabic = true)
        assertTrue(ketoDairyNuts.isNotEmpty())
    }

    @Test
    fun `NawashefDiscoveryCatalog sorts descending and excludes user allergies in personalized suggestions`() {
        val sortedTimestamps = com.example.data.model.NawashefDiscoveryCatalog.allRecipes.map { it.publishedAtEpochMs }
        assertEquals(sortedTimestamps.sortedDescending(), sortedTimestamps)

        val lunchMuscle = com.example.data.model.NawashefDiscoveryCatalog.filterRecipes(
            goalFilter = com.example.data.model.DiscoverGoalFilter.GAIN_MUSCLE,
            categoryFilter = com.example.data.model.FoodCategoryFilter.LUNCH
        )
        assertTrue(lunchMuscle.isNotEmpty())
        assertTrue(lunchMuscle.all {
            it.category == com.example.data.model.FoodCategoryFilter.LUNCH &&
                it.goalTags.contains(com.example.data.model.DiscoverGoalFilter.GAIN_MUSCLE)
        })

        val fishAllergicUser = com.example.data.model.UserAccount(
            userId = "u_fish",
            nutritionGoal = NutritionGoal.GAIN_MUSCLE.name,
            allergies = listOf("Fish", "Dairy")
        )
        val safeSuggestions = com.example.data.model.NawashefDiscoveryCatalog.personalizedSuggestions(
            account = fishAllergicUser,
            savedRecipes = emptyList(),
            isArabic = false
        )
        assertTrue(safeSuggestions.isNotEmpty())
        assertFalse(safeSuggestions.any { recipe -> recipe.allergens.any { it.equals("Fish", true) || it.equals("Dairy", true) } })
    }

    @Test
    fun `calculateProfileCompletenessPercent scales dynamically from profile records`() {
        assertEquals(0, NawashefHelpers.calculateProfileCompletenessPercent(null, emptyList(), emptyList()))

        val minimal = com.example.data.model.UserAccount(
            userId = "u_min",
            nutritionGoal = "",
            dietaryStyle = "",
            activityLevel = ""
        )
        assertEquals(0, NawashefHelpers.calculateProfileCompletenessPercent(minimal, emptyList(), emptyList()))

        val full = com.example.data.model.UserAccount(
            userId = "u_full",
            detailedGoal = "LIVE_HEALTHIER",
            nutritionGoal = NutritionGoal.EAT_HEALTHY.name,
            dietaryStyle = "BALANCED",
            allergies = emptyList(),
            onboardingCompleted = true,
            onboardingStatus = "completed",
            favoriteFoods = listOf("Chicken", "Vegetables"),
            preferredCuisines = listOf("Jordanian"),
            activityLevel = "MODERATE",
            age = 27,
            heightCm = 175.0,
            weightKg = 70.0
        )
        assertEquals(92, NawashefHelpers.calculateProfileCompletenessPercent(full, emptyList(), emptyList()))
        assertEquals(
            100,
            NawashefHelpers.calculateProfileCompletenessPercent(
                full,
                savedRecipes = listOf(com.example.data.model.SavedRecipe(id = "r1", title = "Bowl")),
                meals = listOf(com.example.data.model.MealEntry(id = "m1", title = "Meal"))
            )
        )
    }

    @Test
    fun `detailedGoalLabel and tipOfTheDay return localized non-empty strings`() {
        assertEquals("أعيش حياة صحية أكثر", NawashefHelpers.detailedGoalLabel("LIVE_HEALTHIER", null, isArabic = true))
        assertEquals("Build muscle", NawashefHelpers.detailedGoalLabel("GAIN_MUSCLE", null, isArabic = false))
        assertEquals("Eat Healthy", NawashefHelpers.detailedGoalLabel("", "EAT_HEALTHY", isArabic = false))

        val acc = com.example.data.model.UserAccount(userId = "u1", nutritionGoal = NutritionGoal.LOSE_WEIGHT.name)
        assertTrue(NawashefHelpers.tipOfTheDay(acc, isArabic = true, daySeed = 2).isNotBlank())
        assertTrue(NawashefHelpers.tipOfTheDay(acc, isArabic = false, daySeed = 2).isNotBlank())
    }

    @Test
    fun `NawashefDiscoveryCatalog searchRecipes matches bilingual titles ingredients and sorts allergens safely`() {
        val salmonResults = com.example.data.model.NawashefDiscoveryCatalog.searchRecipes("سلمون", null, isArabic = true)
        assertTrue(salmonResults.any { it.id == "disc_salmon_quinoa" })

        val quinoaResults = com.example.data.model.NawashefDiscoveryCatalog.searchRecipes("quinoa", null, isArabic = false)
        assertTrue(quinoaResults.size >= 2)
    }

    @Test
    fun `calculatePeriodPerformance computes real 7D and 30D metrics weight delta streak and empty states`() {
        val today = "2026-12-08"
        val emptySummary = NawashefHelpers.calculatePeriodPerformance(
            todayDateKey = today,
            daysWindow = 7,
            meals = emptyList(),
            dailyLogs = emptyList(),
            targetCalories = 2000,
            profileWeightKg = null
        )
        assertEquals(7, emptySummary.daysWindow)
        assertEquals(0, emptySummary.activeDaysCount)
        assertEquals(0, emptySummary.totalMealsCount)
        assertEquals(0, emptySummary.currentStreakDays)
        assertNull(emptySummary.latestWeightKg)
        assertNull(emptySummary.weightDeltaKg)

        val meals = listOf(
            com.example.data.model.MealEntry(id = "m1", dateKey = "2026-12-06", mealType = "BREAKFAST", calories = 500),
            com.example.data.model.MealEntry(id = "m2", dateKey = "2026-12-07", mealType = "LUNCH", calories = 1800),
            com.example.data.model.MealEntry(id = "m3", dateKey = "2026-12-08", mealType = "DINNER", calories = 1900)
        )
        val logs = listOf(
            com.example.data.model.DailyLog(id = "2026-12-06", dateKey = "2026-12-06", waterCups = 6, activeMinutes = 30, weightKg = 75.0),
            com.example.data.model.DailyLog(id = "2026-12-07", dateKey = "2026-12-07", waterCups = 8, activeMinutes = 45, weightKg = 74.6),
            com.example.data.model.DailyLog(id = "2026-12-08", dateKey = "2026-12-08", waterCups = 7, activeMinutes = 25, weightKg = 74.2)
        )
        val summary7 = NawashefHelpers.calculatePeriodPerformance(
            todayDateKey = today,
            daysWindow = 7,
            meals = meals,
            dailyLogs = logs,
            targetCalories = 2000,
            profileWeightKg = 76.0
        )
        assertEquals(7, summary7.dailyPoints.size)
        assertEquals(3, summary7.activeDaysCount)
        assertEquals(3, summary7.totalMealsCount)
        assertEquals(4200, summary7.totalCalories)
        assertEquals(1400, summary7.averageCalories)
        assertEquals(3, summary7.currentStreakDays)
        assertEquals(100, summary7.totalActiveMinutes)
        assertEquals(74.2, summary7.latestWeightKg ?: 0.0, 0.01)
        assertEquals(-0.8, summary7.weightDeltaKg ?: 0.0, 0.01)

        val summary30 = NawashefHelpers.calculatePeriodPerformance(
            todayDateKey = today,
            daysWindow = 30,
            meals = meals,
            dailyLogs = logs,
            targetCalories = 2000,
            profileWeightKg = 76.0
        )
        assertEquals(30, summary30.dailyPoints.size)
        assertEquals(3, summary30.totalMealsCount)
    }

    @Test
    fun `buildPerformanceInsights produces empty onboarding hint or real intake insights`() {
        val empty = NawashefHelpers.calculatePeriodPerformance("2026-12-08", 7, emptyList(), emptyList(), 2000, null)
        val emptyInsights = NawashefHelpers.buildPerformanceInsights(empty, 0, 2000, 0, 8, NutritionGoal.MAINTAIN, isArabic = false)
        assertEquals(1, emptyInsights.size)
        assertTrue(emptyInsights.first().contains("Log your first meal", ignoreCase = true))

        val filled = NawashefHelpers.calculatePeriodPerformance(
            todayDateKey = "2026-12-08",
            daysWindow = 7,
            meals = listOf(com.example.data.model.MealEntry(id = "m1", dateKey = "2026-12-08", calories = 1950)),
            dailyLogs = listOf(
                com.example.data.model.DailyLog(id = "2026-12-01", dateKey = "2026-12-01", weightKg = 76.0),
                com.example.data.model.DailyLog(id = "2026-12-08", dateKey = "2026-12-08", waterCups = 8, weightKg = 75.2)
            ),
            targetCalories = 2000,
            profileWeightKg = 76.0
        )
        val insightsAr = NawashefHelpers.buildPerformanceInsights(filled, 1950, 2000, 8, 8, NutritionGoal.LOSE_WEIGHT, isArabic = true)
        assertTrue(insightsAr.size >= 3)
    }
}


