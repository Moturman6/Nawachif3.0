package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class DailyMetricPoint(
    val dateKey: String,
    val shortLabel: String,
    val calories: Int,
    val waterCups: Int,
    val activeMinutes: Int,
    val weightKg: Double?,
    val mealsCount: Int
)

data class MealTypeDistribution(
    val mealType: MealType,
    val count: Int,
    val totalCalories: Int
)

data class PeriodPerformanceSummary(
    val daysWindow: Int,
    val activeDaysCount: Int,
    val totalMealsCount: Int,
    val totalCalories: Int,
    val averageCalories: Int,
    val adherencePercent: Int,
    val totalWaterCups: Int,
    val averageWaterCups: Int,
    val totalActiveMinutes: Int,
    val averageActiveMinutes: Int,
    val latestWeightKg: Double?,
    val startWeightKg: Double?,
    val weightDeltaKg: Double?,
    val currentStreakDays: Int,
    val dailyPoints: List<DailyMetricPoint>,
    val mealTypeBreakdown: List<MealTypeDistribution>
)

data class ParsedShifoRecipe(
    val title: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val ingredients: List<String>,
    val steps: List<String>,
    val hasParsedMacros: Boolean
)

data class GoalProgressMetrics(
    val calorieRatio: Float,
    val remainingCalories: Int,
    val overCalories: Int,
    val proteinRatio: Float,
    val carbsRatio: Float,
    val fatRatio: Float,
    val waterRatio: Float
)

data class WeeklyPerformanceStats(
    val activeDaysCount: Int,
    val averageCalories: Int,
    val adherencePercent: Int,
    val averageWaterCups: Int
)

object NawashefHelpers {
    private val CALORIES_REGEX = Regex("""(\d{2,4})\s*(?:kcal|cal|سعرة|سعرات|سعره)""", RegexOption.IGNORE_CASE)
    private val PROTEIN_REGEX = Regex("""(?:protein|بروتين|البروتين)\D{0,10}(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val CARBS_REGEX = Regex("""(?:carbs?|carbohydrates?|كربوهيدرات|كارب)\D{0,10}(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val FAT_REGEX = Regex("""(?:fats?|الدهون|دهون)\D{0,10}(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)

    fun formatHandle(email: String, displayName: String): String {
        val localPart = email.substringBefore("@").trim()
        val seed = localPart.ifBlank { displayName.trim() }
            .lowercase(Locale.US)
            .replace(Regex("""[^a-z0-9_.]"""), "")
            .take(24)
        return if (seed.isNotBlank()) "@$seed" else "@nawashef_member"
    }

    fun calculateDailyProgress(
        consumedCalories: Int,
        targetCalories: Int,
        proteinG: Double,
        targetProteinG: Int,
        carbsG: Double,
        targetCarbsG: Int,
        fatG: Double,
        targetFatG: Int,
        waterCups: Int,
        targetWaterCups: Int
    ): GoalProgressMetrics {
        val safeCalTarget = targetCalories.coerceAtLeast(1)
        val safeWaterTarget = targetWaterCups.coerceAtLeast(1)
        return GoalProgressMetrics(
            calorieRatio = (consumedCalories.toFloat() / safeCalTarget.toFloat()).coerceIn(0f, 1.5f),
            remainingCalories = (safeCalTarget - consumedCalories).coerceAtLeast(0),
            overCalories = (consumedCalories - safeCalTarget).coerceAtLeast(0),
            proteinRatio = (proteinG / targetProteinG.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f),
            carbsRatio = (carbsG / targetCarbsG.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f),
            fatRatio = (fatG / targetFatG.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f),
            waterRatio = (waterCups.toFloat() / safeWaterTarget.toFloat()).coerceIn(0f, 1f)
        )
    }

    fun calculateWeeklyPerformance(
        dayCalories: List<Int>,
        targetCalories: Int,
        dailyWaterCups: List<Int>
    ): WeeklyPerformanceStats {
        val nonZeroDays = dayCalories.filter { it > 0 }
        val activeDays = nonZeroDays.size
        val avgCal = if (activeDays == 0) 0 else nonZeroDays.sum() / activeDays
        val safeTarget = targetCalories.coerceAtLeast(1)
        val lowBound = (safeTarget * 0.70).toInt()
        val highBound = (safeTarget * 1.15).toInt()
        val adherence = if (activeDays == 0) {
            0
        } else {
            val withinRange = nonZeroDays.count { it in lowBound..highBound }
            ((withinRange.toFloat() / activeDays.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }
        val avgWater = if (dailyWaterCups.isEmpty()) 0 else dailyWaterCups.sum() / dailyWaterCups.size
        return WeeklyPerformanceStats(
            activeDaysCount = activeDays,
            averageCalories = avgCal,
            adherencePercent = adherence,
            averageWaterCups = avgWater
        )
    }

    fun dateKeyRangeEndingAt(todayDateKey: String, daysCount: Int): List<String> {
        val safeDays = daysCount.coerceIn(1, 90)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val baseCal = Calendar.getInstance(Locale.US).apply {
            val parsed = try { fmt.parse(todayDateKey) } catch (_: Exception) { null }
            if (parsed != null) time = parsed
        }
        val keys = ArrayList<String>(safeDays)
        for (offset in (safeDays - 1) downTo 0) {
            val c = baseCal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            keys += fmt.format(c.time)
        }
        return keys
    }

    fun calculatePeriodPerformance(
        todayDateKey: String,
        daysWindow: Int,
        meals: List<MealEntry>,
        dailyLogs: List<DailyLog>,
        targetCalories: Int,
        profileWeightKg: Double?
    ): PeriodPerformanceSummary {
        val keys = dateKeyRangeEndingAt(todayDateKey, daysWindow)
        val keySet = keys.toSet()
        val mealsByDay = meals.filter { it.dateKey in keySet }.groupBy { it.dateKey }
        val logsByDay = dailyLogs.associateBy { it.dateKey }

        val dailyPoints = keys.map { dk ->
            val dayMeals = mealsByDay[dk].orEmpty()
            val dayLog = logsByDay[dk]
            val cals = dayMeals.sumOf { it.calories }
            val shortLabel = dk.takeLast(2)
            DailyMetricPoint(
                dateKey = dk,
                shortLabel = shortLabel,
                calories = cals,
                waterCups = dayLog?.waterCups ?: 0,
                activeMinutes = dayLog?.activeMinutes ?: 0,
                weightKg = dayLog?.weightKg,
                mealsCount = dayMeals.size
            )
        }

        val weeklyStats = calculateWeeklyPerformance(
            dayCalories = dailyPoints.map { it.calories },
            targetCalories = targetCalories,
            dailyWaterCups = dailyPoints.filter { it.waterCups > 0 }.map { it.waterCups }
        )

        val windowMeals = meals.filter { it.dateKey in keySet }
        val breakdown = MealType.entries.map { type ->
            val matching = windowMeals.filter { MealType.fromRaw(it.mealType) == type }
            MealTypeDistribution(
                mealType = type,
                count = matching.size,
                totalCalories = matching.sumOf { it.calories }
            )
        }

        val waterDays = dailyPoints.filter { it.waterCups > 0 }
        val totalWater = dailyPoints.sumOf { it.waterCups }
        val avgWater = if (waterDays.isEmpty()) 0 else totalWater / waterDays.size

        val activeLogDays = dailyPoints.filter { it.activeMinutes > 0 }
        val totalMinutes = dailyPoints.sumOf { it.activeMinutes }
        val avgMinutes = if (activeLogDays.isEmpty()) 0 else totalMinutes / activeLogDays.size

        val recordedWeightsAll = dailyLogs
            .filter { it.weightKg != null }
            .sortedBy { it.dateKey }
            .mapNotNull { it.weightKg }
        val periodWeights = dailyPoints.mapNotNull { it.weightKg }
        val latestWeight = periodWeights.lastOrNull() ?: recordedWeightsAll.lastOrNull() ?: profileWeightKg
        val startWeight = periodWeights.firstOrNull() ?: recordedWeightsAll.firstOrNull()
        val weightDelta = if (latestWeight != null && startWeight != null && recordedWeightsAll.size >= 2) {
            ((latestWeight - startWeight) * 10.0).roundToInt() / 10.0
        } else {
            null
        }

        var streak = 0
        for (idx in dailyPoints.indices.reversed()) {
            val pt = dailyPoints[idx]
            val hasActivity = pt.mealsCount > 0 || pt.waterCups > 0 || pt.activeMinutes > 0
            if (hasActivity) {
                streak += 1
            } else if (idx == dailyPoints.lastIndex) {
                // Today has not been logged yet; allow continuing yesterday's streak
                continue
            } else {
                break
            }
        }

        return PeriodPerformanceSummary(
            daysWindow = keys.size,
            activeDaysCount = weeklyStats.activeDaysCount,
            totalMealsCount = windowMeals.size,
            totalCalories = windowMeals.sumOf { it.calories },
            averageCalories = weeklyStats.averageCalories,
            adherencePercent = weeklyStats.adherencePercent,
            totalWaterCups = totalWater,
            averageWaterCups = avgWater,
            totalActiveMinutes = totalMinutes,
            averageActiveMinutes = avgMinutes,
            latestWeightKg = latestWeight,
            startWeightKg = startWeight,
            weightDeltaKg = weightDelta,
            currentStreakDays = streak,
            dailyPoints = dailyPoints,
            mealTypeBreakdown = breakdown
        )
    }

    fun buildPerformanceInsights(
        summary: PeriodPerformanceSummary,
        todayCalories: Int,
        targetCalories: Int,
        todayWaterCups: Int,
        targetWaterCups: Int,
        goal: NutritionGoal,
        isArabic: Boolean
    ): List<String> {
        if (summary.totalMealsCount == 0 && summary.totalWaterCups == 0 && summary.totalActiveMinutes == 0) {
            return listOf(
                if (isArabic) {
                    "ابدأ بتسجيل وجبتك الأولى أو أكواب الماء اليوم لتظهر لك تحليلات دقيقة ومبنية على نشاطك الفعلي."
                } else {
                    "Log your first meal or water glass today to unlock real trend insights tailored to your intake."
                }
            )
        }
        val insights = mutableListOf<String>()
        val safeTarget = targetCalories.coerceAtLeast(1)
        if (todayCalories > 0) {
            val pct = ((todayCalories.toFloat() / safeTarget) * 100).toInt()
            insights += if (isArabic) {
                when {
                    pct < 65 -> "استهلاكك اليوم ($pct%) ما يزال منخفضاً عن هدفك اليومي ($safeTarget سعرة)؛ أضف وجبة مغذية متوازنة."
                    pct <= 110 -> "سعراتك اليوم في النطاق المثالي ($pct% من هدف $safeTarget سعرة)."
                    else -> "تجاوزت هدف السعرات اليومي بمقدار ${todayCalories - safeTarget} سعرة؛ اختر وجبة عشاء خفيفة."
                }
            } else {
                when {
                    pct < 65 -> "Today's intake is at $pct% of your $safeTarget kcal target — consider a balanced meal."
                    pct <= 110 -> "Calories today are right on target ($pct% of $safeTarget kcal)."
                    else -> "Intake is ${todayCalories - safeTarget} kcal above target today; keep your next meal light."
                }
            }
        }
        if (summary.activeDaysCount > 0) {
            insights += if (isArabic) {
                "التزامك الغذائي خلال آخر ${summary.daysWindow} يوماً بلغ ${summary.adherencePercent}% بمعدل ${summary.averageCalories} سعرة/يوم."
            } else {
                "Over the last ${summary.daysWindow} days, calorie adherence is ${summary.adherencePercent}% (avg ${summary.averageCalories} kcal/day)."
            }
        }
        if (todayWaterCups < targetWaterCups) {
            val left = (targetWaterCups - todayWaterCups).coerceAtLeast(1)
            insights += if (isArabic) {
                "متبقي لك $left أكواب ماء اليوم للوصول إلى هدفك ($targetWaterCups أكواب)."
            } else {
                "$left more water cup(s) will complete today's $targetWaterCups-cup hydration goal."
            }
        } else if (todayWaterCups >= targetWaterCups) {
            insights += if (isArabic) {
                "حافظت على ترطيب ممتاز اليوم بـ $todayWaterCups أكواب ماء."
            } else {
                "Great hydration today with $todayWaterCups cups logged."
            }
        }
        summary.weightDeltaKg?.let { delta ->
            val sign = if (delta > 0) "+" else ""
            insights += if (isArabic) {
                when (goal) {
                    NutritionGoal.LOSE_WEIGHT -> "تغير الوزن المسجل في الفترة: ${sign}${delta} كجم."
                    NutritionGoal.GAIN_MUSCLE -> "تغير الوزن المسجل لدعم البناء: ${sign}${delta} كجم."
                    else -> "متوسط استقرار الوزن المسجل: ${sign}${delta} كجم."
                }
            } else {
                "Recorded weight change in this period: ${sign}${delta} kg."
            }
        }
        return insights.take(4)
    }

    fun parseNormalizedInt(raw: String): Int? =
        sanitizeIntegerInput(raw, maxLen = 9).toIntOrNull()

    fun parseNormalizedDouble(raw: String): Double? =
        sanitizeDecimalInput(raw, maxLen = 12).toDoubleOrNull()

    fun validateBodyMetrics(ageText: String, heightText: String, weightText: String): String? {
        if (ageText.isNotBlank()) {
            val a = parseNormalizedInt(ageText)
            if (a == null || a !in 12..100) return "INVALID_AGE"
        }
        if (heightText.isNotBlank()) {
            val h = parseNormalizedDouble(heightText)
            if (h == null || h !in 110.0..240.0) return "INVALID_HEIGHT"
        }
        if (weightText.isNotBlank()) {
            val w = parseNormalizedDouble(weightText)
            if (w == null || w !in 30.0..300.0) return "INVALID_WEIGHT"
        }
        return null
    }

    fun parseShifoRecipe(rawText: String, fallbackTitle: String): ParsedShifoRecipe {
        val cleanLines = rawText.lines()
            .map { it.replace("**", "").replace("##", "").replace("#", "").trim() }
            .filter { it.isNotBlank() }

        val title = cleanLines.firstOrNull { line ->
            line.length in 3..80 &&
                !line.startsWith("-") &&
                !line.startsWith("•") &&
                !line.lowercase().startsWith("مرحبا")
        }?.take(70) ?: fallbackTitle

        val parsedCal = CALORIES_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(40, 3500)
        val parsedPro = PROTEIN_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.coerceIn(0.0, 250.0)
        val parsedCarbs = CARBS_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.coerceIn(0.0, 450.0)
        val parsedFat = FAT_REGEX.find(rawText)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.coerceIn(0.0, 200.0)

        val bulletLines = cleanLines
            .filter { it.startsWith("-") || it.startsWith("•") || it.startsWith("*") }
            .map { it.trimStart('-', '•', '*', ' ').take(120) }
            .filter { it.isNotBlank() }
            .take(20)

        return ParsedShifoRecipe(
            title = title,
            calories = parsedCal ?: 0,
            proteinG = parsedPro ?: 0.0,
            carbsG = parsedCarbs ?: 0.0,
            fatG = parsedFat ?: 0.0,
            ingredients = bulletLines,
            steps = cleanLines.take(12).map { it.take(280) },
            hasParsedMacros = parsedCal != null || parsedPro != null
        )
    }

    fun cleanTextForSpeech(raw: String): String {
        return raw
            .replace(Regex("""[*_`#>~]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(1400)
    }

    fun buildGoalSuggestedRecipes(goal: NutritionGoal, isArabic: Boolean): List<SavedRecipe> {
        return when (goal) {
            NutritionGoal.LOSE_WEIGHT -> listOf(
                SavedRecipe(
                    id = "starter_lw_1",
                    title = if (isArabic) "سلطة دجاج مشوي مع كينوا" else "Grilled Chicken Quinoa Bowl",
                    cuisine = if (isArabic) "متوسطي" else "Mediterranean",
                    calories = 380,
                    proteinG = 34.0,
                    carbsG = 32.0,
                    fatG = 11.0,
                    prepMinutes = 15,
                    ingredients = if (isArabic) listOf("صدر دجاج مشوي", "كينوا", "خيار", "طماطم", "ليمون")
                    else listOf("Grilled chicken breast", "Quinoa", "Cucumber", "Tomato", "Lemon")
                ),
                SavedRecipe(
                    id = "starter_lw_2",
                    title = if (isArabic) "تونة مع خضار ورقية وأفوكادو" else "Tuna Greens & Avocado Salad",
                    cuisine = if (isArabic) "صحي سريع" else "Light Fresh",
                    calories = 320,
                    proteinG = 29.0,
                    carbsG = 14.0,
                    fatG = 16.0,
                    prepMinutes = 10,
                    ingredients = if (isArabic) listOf("تونة بالماء", "جرجير", "أفوكادو", "رمان")
                    else listOf("Water-packed tuna", "Arugula", "Avocado", "Pomegranate")
                )
            )
            NutritionGoal.GAIN_MUSCLE -> listOf(
                SavedRecipe(
                    id = "starter_gm_1",
                    title = if (isArabic) "سلمون مشوي مع بطاطا حلوة" else "Baked Salmon & Sweet Potato",
                    cuisine = if (isArabic) "عالي البروتين" else "High Protein",
                    calories = 590,
                    proteinG = 42.0,
                    carbsG = 48.0,
                    fatG = 22.0,
                    prepMinutes = 25,
                    ingredients = if (isArabic) listOf("فيليه سلمون", "بطاطا حلوة", "بروكلي", "زيت زيتون")
                    else listOf("Salmon fillet", "Sweet potato", "Broccoli", "Olive oil")
                ),
                SavedRecipe(
                    id = "starter_gm_2",
                    title = if (isArabic) "شوفان بالزبادي اليوناني والتوت" else "Greek Yogurt Protein Oats",
                    cuisine = if (isArabic) "فطور طاقة" else "Power Breakfast",
                    calories = 460,
                    proteinG = 32.0,
                    carbsG = 54.0,
                    fatG = 11.0,
                    prepMinutes = 8,
                    ingredients = if (isArabic) listOf("شوفان", "زبادي يوناني", "توت", "بذور شيا")
                    else listOf("Rolled oats", "Greek yogurt", "Berries", "Chia seeds")
                )
            )
            NutritionGoal.MAINTAIN, NutritionGoal.EAT_HEALTHY -> listOf(
                SavedRecipe(
                    id = "starter_eh_1",
                    title = if (isArabic) "مجبوس دجاج خفيف بالخضار" else "Light Spiced Chicken & Herb Rice",
                    cuisine = if (isArabic) "شامي/خليجي" else "Middle Eastern",
                    calories = 470,
                    proteinG = 33.0,
                    carbsG = 52.0,
                    fatG = 13.0,
                    prepMinutes = 30,
                    ingredients = if (isArabic) listOf("صدر دجاج", "أرز بسمتي", "جزر", "بهارات دافئة")
                    else listOf("Chicken breast", "Basmati rice", "Carrot", "Warm spices")
                ),
                SavedRecipe(
                    id = "starter_eh_2",
                    title = if (isArabic) "حمص بالطحينة وخضار مشوية" else "Chickpea Bowl & Roasted Veggies",
                    cuisine = if (isArabic) "نباتي متوازن" else "Plant Balanced",
                    calories = 410,
                    proteinG = 18.0,
                    carbsG = 50.0,
                    fatG = 14.0,
                    prepMinutes = 20,
                    ingredients = if (isArabic) listOf("حمص مسلوق", "باذنجان مشوي", "فلفل ملون", "طحينة")
                    else listOf("Chickpeas", "Roasted eggplant", "Bell pepper", "Tahini")
                )
            )
        }
    }

    fun detectDietAllergyConflicts(
        dietaryStyleCode: String,
        allergies: List<String>,
        isArabic: Boolean
    ): List<String> {
        if (allergies.isEmpty()) return emptyList()
        val lower = allergies.map { it.lowercase(Locale.US) }
        fun hasAny(vararg keys: String): Boolean = lower.any { a -> keys.any { a.contains(it) } }

        val warnings = mutableListOf<String>()
        val style = DietaryStyleOption.fromRaw(dietaryStyleCode)
        val hasDairy = hasAny("dairy", "milk", "لبن", "ألبان", "حليب")
        val hasEggs = hasAny("egg", "بيض")
        val hasNuts = hasAny("nut", "peanut", "مكسرات", "سوداني")
        val hasFish = hasAny("fish", "shellfish", "سمك", "بحر")
        val hasSoy = hasAny("soy", "صويا")
        val hasGluten = hasAny("gluten", "wheat", "قمح", "جلوتين")

        if (style == DietaryStyleOption.VEGAN && (hasDairy || hasEggs || hasFish)) {
            warnings += if (isArabic) {
                "ملاحظة: النظام النباتي الصرف يستبعد الألبان والبيض والأسماك تلقائياً."
            } else {
                "Note: A Vegan dietary style automatically excludes dairy, eggs, and fish."
            }
        }
        if (style == DietaryStyleOption.VEGAN && (hasSoy || hasNuts)) {
            warnings += if (isArabic) {
                "تنبيه: وجود حساسية الصويا أو المكسرات مع النظام النباتي الصرف يتطلب التركيز على البقوليات والبذور كمصدر بروتين نباتي."
            } else {
                "Heads-up: With Vegan + Soy/Nut allergy, prioritize legumes and seeds for plant protein."
            }
        }
        if (style == DietaryStyleOption.KETO && (hasDairy || hasNuts)) {
            warnings += if (isArabic) {
                "تنبيه تعارض: خطة الكيتو غالباً تعتمد على الألبان أو دقيق اللوز؛ سيتم استبدالها بالزيتون والأفوكادو وبذور الشيا."
            } else {
                "Plan alert: Classic Keto relies heavily on dairy or nuts; we will prioritize olive oil, avocado, and seeds."
            }
        }
        if (style == DietaryStyleOption.HIGH_PROTEIN && (hasDairy || hasEggs || hasFish)) {
            warnings += if (isArabic) {
                "تنبيه التخصيص: بما أن النظام عالي البروتين مع حساسية الألبان/البيض/السمك، سيعتمد شيفو على الدواجن واللحوم والبقوليات."
            } else {
                "Adaptation alert: High-protein meals will avoid dairy, eggs, or fish and focus on poultry, meat, or legumes."
            }
        }
        if (style == DietaryStyleOption.VEGETARIAN && (hasEggs && hasDairy && hasSoy)) {
            warnings += if (isArabic) {
                "تعارض محتمل: حساسية البيض والألبان والصويا مع النظام النباتي تحتاج تخطيطاً دقيقاً للبروتين."
            } else {
                "Potential conflict: Vegetarian style combined with egg, dairy, and soy allergies requires careful protein planning."
            }
        }
        if (style == DietaryStyleOption.SEAFOOD && hasFish) {
            warnings += if (isArabic) {
                "تنبيه تعارض: اختيار النمط البحري يتعارض مع حساسية الأسماك أو المأكولات البحرية المسجلة."
            } else {
                "Conflict alert: Seafood dietary style conflicts with your recorded fish/shellfish allergy."
            }
        }
        if (hasGluten && (style == DietaryStyleOption.BALANCED || style == DietaryStyleOption.NO_PREFERENCE)) {
            warnings += if (isArabic) {
                "سيتم استبعاد وصفات القمح والجلوتين من اقتراحاتك وتفضيل الكينوا والأرز."
            } else {
                "Wheat/Gluten dishes will be filtered out in favor of quinoa and rice."
            }
        }
        return warnings.distinct()
    }

    fun calculateProfileCompletenessPercent(
        account: UserAccount?,
        savedRecipes: List<SavedRecipe>,
        meals: List<MealEntry>
    ): Int {
        if (account == null) return 0
        var score = 0
        if (account.nutritionGoal.isNotBlank() || account.detailedGoal.isNotBlank()) score += 16
        if (account.dietaryStyle.isNotBlank()) score += 16
        if (account.onboardingCompleted || account.onboardingStatus == "completed" || account.allergies.isNotEmpty()) score += 14
        if (account.favoriteFoods.isNotEmpty()) score += 16
        if (account.preferredCuisines.isNotEmpty()) score += 12
        if (account.activityLevel.isNotBlank()) score += 10
        if (account.age != null && account.heightCm != null && account.weightKg != null) score += 8
        if (savedRecipes.isNotEmpty()) score += 4
        if (meals.isNotEmpty()) score += 4
        return score.coerceIn(0, 100)
    }

    fun detailedGoalLabel(detailedGoalCode: String?, nutritionGoalRaw: String?, isArabic: Boolean): String {
        val code = detailedGoalCode?.trim().orEmpty()
        val match = NawashefDiscoveryCatalog.detailedGoalChoices.firstOrNull { it.code.equals(code, ignoreCase = true) }
        if (match != null) return if (isArabic) match.arLabel else match.enLabel
        val fallback = NutritionGoal.fromRaw(nutritionGoalRaw)
        return if (isArabic) fallback.arLabel else fallback.enLabel
    }

    fun tipOfTheDay(account: UserAccount?, isArabic: Boolean, daySeed: Int = (System.currentTimeMillis() / 86_400_000L).toInt()): String {
        val goal = NutritionGoal.fromRaw(account?.nutritionGoal)
        val arTips = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> listOf(
                "ابدأ وجبتك بطبق غني بالخضروات الورقية والألياف لتعزيز الشبع وضبط السعرات.",
                "اشرب كوب ماء قبل الوجبات بـ 15 دقيقة لدعم الهضم وتوازن الشهية.",
                "اختر البروتين الصافي في كل وجبة رئيسية للحفاظ على الكتلة العضلية."
            )
            NutritionGoal.GAIN_MUSCLE -> listOf(
                "وزّع البروتين على 3 إلى 4 وجبات خلال اليوم لتحفيز البناء والاستشفاء العضلي.",
                "ادمج الكربوهيدرات المعقدة كالشوفان أو البطاطا الحلوة قبل التمرين لطاقة مستدامة.",
                "لا تهمل شرب الماء بعد التمرين لتعويض السوائل ودعم الأداء الرياضي."
            )
            NutritionGoal.MAINTAIN -> listOf(
                "تناول المزيد من الخضروات الملونة يومياً لصحة أفضل وطاقة أعلى طوال اليوم.",
                "اجعل نصف طبقك من الخضار وربعه من البروتين وربعه من الحبوب الكاملة.",
                "الانتظام في أوقات الوجبات يساعد على استقرار الطاقة والتركيز."
            )
            NutritionGoal.EAT_HEALTHY -> listOf(
                "تناول المزيد من الخضروات لصحة أفضل وطاقة أعلى طوال يومك.",
                "استبدل المشروبات المحلاة بالماء المنكه بالنعناع والليمون أو السموذي الأخضر.",
                "أضف مصدراً للدهون الصحية مثل زيت الزيتون أو الأفوكادو لامتصاص الفيتامينات."
            )
        }
        val enTips = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> listOf(
                "Start lunch and dinner with crisp leafy vegetables to boost fullness naturally.",
                "Drink a glass of water 15 minutes before meals to support steady portion control.",
                "Include lean protein at every meal to keep energy high and protect muscle."
            )
            NutritionGoal.GAIN_MUSCLE -> listOf(
                "Spread protein evenly across 3–4 meals to maximize recovery and muscle synthesis.",
                "Pair complex carbs like oats or sweet potato before training for sustained power.",
                "Rehydrate consistently after workouts to keep endurance and strength sharp."
            )
            NutritionGoal.MAINTAIN -> listOf(
                "Eat more colorful vegetables daily for stronger health and steady all-day energy.",
                "Aim for half a plate of greens, a quarter lean protein, and a quarter whole grains.",
                "Consistent meal timing helps keep blood sugar and afternoon focus balanced."
            )
            NutritionGoal.EAT_HEALTHY -> listOf(
                "Eat more fresh vegetables today for better health and higher natural energy.",
                "Swap sugary drinks for chilled mint-lemon water or an emerald green smoothie.",
                "Pair salads with healthy fats like olive oil or avocado for vitamin absorption."
            )
        }
        val pool = if (isArabic) arTips else enTips
        val idx = ((daySeed % pool.size) + pool.size) % pool.size
        return pool[idx]
    }

    fun normalizeAsciiDigit(ch: Char): Char? = when (ch) {
        in '0'..'9' -> ch
        in '\u0660'..'\u0669' -> ('0' + (ch - '\u0660'))
        in '\u06F0'..'\u06F9' -> ('0' + (ch - '\u06F0'))
        else -> null
    }

    fun sanitizeIntegerInput(raw: String, maxLen: Int = 4): String {
        val sb = StringBuilder()
        for (ch in raw) {
            val d = normalizeAsciiDigit(ch) ?: continue
            sb.append(d)
            if (sb.length >= maxLen) break
        }
        return sb.toString()
    }

    fun sanitizeDecimalInput(raw: String, maxLen: Int = 6): String {
        val sb = StringBuilder()
        var hasDot = false
        for (ch in raw) {
            val d = normalizeAsciiDigit(ch)
            when {
                d != null -> sb.append(d)
                (ch == '.' || ch == '\u066B' || ch == ',') && !hasDot -> {
                    if (sb.isEmpty()) sb.append('0')
                    sb.append('.')
                    hasDot = true
                }
            }
            if (sb.length >= maxLen) break
        }
        return sb.toString()
    }
}
