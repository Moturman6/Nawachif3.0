package com.example

import com.example.data.model.ActivityLevel
import com.example.data.model.Gender
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.NutritionCalculator
import com.example.data.model.NutritionGoal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionCalculatorTest {

    @Test
    fun `calculateTargets enforces safe calorie floor for weight loss`() {
        val targets = NutritionCalculator.calculateTargets(
            age = 35,
            heightCm = 152.0,
            weightKg = 45.0,
            gender = Gender.FEMALE,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = NutritionGoal.LOSE_WEIGHT
        )
        assertTrue(targets.calories >= 1200)
        assertTrue(targets.waterCups in 6..16)
        assertTrue(targets.proteinG >= 45)
        assertTrue(targets.fatG >= 30)
        assertTrue(targets.carbsG >= 50)
    }

    @Test
    fun `calculateTargets increases calories and protein for muscle gain`() {
        val maintain = NutritionCalculator.calculateTargets(
            age = 27,
            heightCm = 178.0,
            weightKg = 74.0,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = NutritionGoal.MAINTAIN
        )
        val gain = NutritionCalculator.calculateTargets(
            age = 27,
            heightCm = 178.0,
            weightKg = 74.0,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = NutritionGoal.GAIN_MUSCLE
        )
        assertTrue(gain.calories > maintain.calories)
        assertTrue(gain.proteinG > maintain.proteinG)
    }

    @Test
    fun `calculateTargetsOptional returns general non-personalized baseline when body metrics omitted`() {
        val baseline = NutritionCalculator.calculateTargetsOptional(
            age = null,
            heightCm = null,
            weightKg = null,
            gender = Gender.UNSPECIFIED,
            activityLevel = ActivityLevel.MODERATE,
            goal = NutritionGoal.EAT_HEALTHY
        )
        assertEquals(false, baseline.isPersonalized)
        assertEquals(2000, baseline.calories)
        assertEquals(8, baseline.waterCups)

        val loseWeight = NutritionCalculator.calculateTargetsOptional(
            age = 28,
            heightCm = null,
            weightKg = 70.0,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.LIGHT,
            goal = NutritionGoal.LOSE_WEIGHT
        )
        assertEquals(false, loseWeight.isPersonalized)
        assertTrue(loseWeight.calories < baseline.calories)
    }

    @Test
    fun `calculateTargetsOptional returns personalized targets when all valid metrics provided`() {
        val personalized = NutritionCalculator.calculateTargetsOptional(
            age = 29,
            heightCm = 176.0,
            weightKg = 78.0,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = NutritionGoal.MAINTAIN
        )
        assertTrue(personalized.isPersonalized)
        assertTrue(personalized.calories in 2100..2800)
    }

    @Test
    fun `enum safe parsers gracefully handle unknown raw values`() {
        assertEquals(Gender.UNSPECIFIED, Gender.fromRaw("UNKNOWN_GENDER"))
        assertEquals(NutritionGoal.EAT_HEALTHY, NutritionGoal.fromRaw(null))
        assertEquals(ActivityLevel.MODERATE, ActivityLevel.fromRaw("INVALID"))
        assertEquals(MealType.LUNCH, MealType.fromRaw(""))
        assertEquals(MealSource.MANUAL, MealSource.fromRaw("LEGACY_SOURCE"))
    }

    @Test
    fun `calculateTargets activates minor safety mode under age 18 and computes fiber target`() {
        val minorLose = NutritionCalculator.calculateTargets(
            age = 15,
            heightCm = 160.0,
            weightKg = 55.0,
            gender = Gender.FEMALE,
            activityLevel = ActivityLevel.LIGHT,
            goal = NutritionGoal.LOSE_WEIGHT
        )
        assertTrue(minorLose.isMinorSafeMode)
        assertTrue(minorLose.calories >= 1600)
        assertTrue(minorLose.fiberG in 22..45)
        assertTrue(minorLose.safetyAdvisoryEn.isNotBlank())
        assertTrue(minorLose.safetyAdvisoryAr.isNotBlank())
    }

    @Test
    fun `healthConditionAdvisory returns tailored advice for recorded conditions`() {
        val advisoryAr = NutritionCalculator.healthConditionAdvisory(listOf("Diabetes", "Hypertension"), isArabic = true)
        val advisoryEn = NutritionCalculator.healthConditionAdvisory(listOf("Diabetes"), isArabic = false)
        assertTrue(!advisoryAr.isNullOrBlank())
        assertTrue(!advisoryEn.isNullOrBlank())
        assertEquals(null, NutritionCalculator.healthConditionAdvisory(emptyList(), isArabic = false))
    }
}
