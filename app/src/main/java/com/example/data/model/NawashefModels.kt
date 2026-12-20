package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ThemeMode { LIGHT, DARK, SYSTEM }
enum class AppLanguage { ARABIC, ENGLISH, SYSTEM }

enum class Gender(val arLabel: String, val enLabel: String) {
    MALE("ذكر", "Male"),
    FEMALE("أنثى", "Female"),
    UNSPECIFIED("غير محدد", "Prefer not to say");

    companion object {
        fun fromRaw(raw: String?): Gender =
            entries.firstOrNull { it.name == raw } ?: UNSPECIFIED
    }
}

enum class NutritionGoal(val arLabel: String, val enLabel: String) {
    LOSE_WEIGHT("إنقاص الوزن", "Lose Weight"),
    MAINTAIN("الحفاظ على الوزن", "Maintain Weight"),
    GAIN_MUSCLE("بناء العضلات", "Build Muscle"),
    EAT_HEALTHY("تغذية صحية متوازنة", "Eat Healthy");

    companion object {
        fun fromRaw(raw: String?): NutritionGoal =
            entries.firstOrNull { it.name == raw } ?: EAT_HEALTHY
    }
}

enum class ActivityLevel(val factor: Double, val arLabel: String, val enLabel: String) {
    SEDENTARY(1.2, "خامل", "Sedentary"),
    LIGHT(1.375, "نشاط خفيف", "Lightly Active"),
    MODERATE(1.55, "نشاط متوسط", "Moderately Active"),
    ACTIVE(1.725, "نشيط", "Active"),
    ATHLETE(1.9, "رياضي محترف", "Athlete");

    companion object {
        fun fromRaw(raw: String?): ActivityLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class MealType(val arLabel: String, val enLabel: String) {
    BREAKFAST("إفطار", "Breakfast"),
    LUNCH("غداء", "Lunch"),
    DINNER("عشاء", "Dinner"),
    SNACK("وجبة خفيفة", "Snack");

    companion object {
        fun fromRaw(raw: String?): MealType =
            entries.firstOrNull { it.name == raw } ?: LUNCH
    }
}

enum class MealSource {
    MANUAL, SCANNER_FOOD, SCANNER_LABEL, SHIFO;

    companion object {
        fun fromRaw(raw: String?): MealSource =
            entries.firstOrNull { it.name == raw } ?: MANUAL
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val coverUrl: String = "",
    val age: Int? = null,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val gender: String = Gender.UNSPECIFIED.name,
    val nutritionGoal: String = NutritionGoal.EAT_HEALTHY.name,
    val detailedGoal: String = "",
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val dailyCalorieTarget: Int = 2000,
    val dailyProteinTarget: Int = 100,
    val dailyCarbsTarget: Int = 250,
    val dailyFatTarget: Int = 65,
    val dailyFiberTargetG: Int = 28,
    val dailyWaterTargetCups: Int = 8,
    val allergies: List<String> = emptyList(),
    val healthConditions: List<String> = emptyList(),
    val favoriteFoods: List<String> = emptyList(),
    val avoidedFoods: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList(),
    val dietaryStyle: String = "BALANCED",
    val notificationsEnabled: Boolean = true,
    val waterRemindersEnabled: Boolean = true,
    val mealRemindersEnabled: Boolean = true,
    val allowHealthDataInAi: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val onboardingStatus: String = "not_started",
    val subscriptionStatus: String = "FREE",
    val subscriptionPlan: String = "NONE",
    val accountStatus: String = "ACTIVE",
    val suspendedUntil: Timestamp? = null,
    val banReason: String = "",
    val adminRole: String = "MEMBER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val subscriptionTier: String = "FREE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = MealType.LUNCH.name,
    val title: String = "",
    val servingSize: String = "1 serving",
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val source: String = MealSource.MANUAL.name,
    val confidencePercent: Int = 100,
    val ingredients: List<String> = emptyList(),
    val allergenWarnings: List<String> = emptyList(),
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val waterCups: Int = 0,
    val activeMinutes: Int = 0,
    val weightKg: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRecipe(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val cuisine: String = "",
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val prepMinutes: Int = 20,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val source: String = "CATALOG",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ShifoMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "model",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "SYSTEM",
    val title: String = "",
    val body: String = "",
    val readFlag: Boolean = false,
    val actorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class ScannerMode {
    FOOD,
    INGREDIENTS,
    LABEL
}

data class ScannerQuotaStatus(
    val canScan: Boolean = true,
    val remainingFreeScans: Int = 1,
    val isPremiumUnlimited: Boolean = false,
    val nextResetEpochMs: Long? = null,
    val source: String = "CLIENT"
)

data class IngredientDetectionResult(
    val detectedIngredients: List<String>,
    val summaryNote: String,
    val confidencePercent: Int
)

data class IngredientRecipeMatch(
    val recipes: List<SavedRecipe>,
    val conflictWarnings: List<String>,
    val nutritionNote: String
)

@Keep
@IgnoreExtraProperties
data class RecipeReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val recipeId: String = "",
    val authorName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CookingSessionState(
    val recipeId: String = "",
    val recipeTitle: String = "",
    val servings: Int = 1,
    val prepMinutes: Int = 15,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val currentStepIndex: Int = 0,
    val checkedIngredients: Set<Int> = emptySet(),
    val timerSecondsRemaining: Int = 0,
    val timerRunning: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val mealCalories: Int? = null,
    val tags: List<String> = emptyList(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val repostsCount: Int = 0,
    val repostOfPostId: String = "",
    val repostOriginalAuthorId: String = "",
    val repostOriginalAuthorName: String = "",
    val hidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatarUrl: String = "",
    val parentCommentId: String = "",
    val text: String = "",
    val hidden: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowEdge(
    @DocumentId val id: String = "",
    val followerId: String = "",
    val targetId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blockedUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "POST",
    val targetId: String = "",
    val postId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubscriptionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val plan: String = "FREE",
    val status: String = "FREE",
    val amountJod: Double = 0.0,
    val transactionRef: String = "",
    val startedAt: Timestamp? = null,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val plan: String = "",
    val amountJod: Double = 0.0,
    val currency: String = "JOD",
    val status: String = "",
    val paytabsTranRef: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class FoodScanResult(
    val foodName: String,
    val servingSize: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val confidencePercent: Int,
    val ingredients: List<String>,
    val allergenWarnings: List<String>,
    val extractedLabelText: String,
    val nutritionTip: String,
    val isLabelScan: Boolean,
    val fiberG: Double = 0.0
)

data class ManualMealEstimate(
    val normalizedTitle: String,
    val servingSize: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val detectedIngredients: List<String> = emptyList(),
    val allergenWarnings: List<String> = emptyList(),
    val nutritionTip: String = "",
    val fiberG: Double = 0.0
)

data class RecipeCookingHelp(
    val summary: String,
    val chefTips: List<String>,
    val timingCues: String,
    val smartSwaps: List<String>
)

data class FavoritesAnalysisSummary(
    val preferenceSummary: String,
    val topIngredients: List<String>,
    val suitableCuisines: List<String>,
    val suggestedRecipes: List<String>,
    val healthyAlternatives: List<String>,
    val conflictWarnings: List<String>,
    val hasRecordedData: Boolean,
    val macroInsight: String = "",
    val timingPatterns: String = "",
    val confidenceNote: String = ""
)

object NutritionCalculator {
    data class DailyTargets(
        val calories: Int,
        val proteinG: Int,
        val carbsG: Int,
        val fatG: Int,
        val waterCups: Int,
        val isPersonalized: Boolean = true,
        val fiberG: Int = 28,
        val isMinorSafeMode: Boolean = false,
        val safetyAdvisoryAr: String = "",
        val safetyAdvisoryEn: String = ""
    )

    fun calculateTargetsOptional(
        age: Int?,
        heightCm: Double?,
        weightKg: Double?,
        gender: Gender,
        activityLevel: ActivityLevel,
        goal: NutritionGoal
    ): DailyTargets {
        if (age != null && heightCm != null && weightKg != null &&
            age in 12..100 && heightCm in 110.0..240.0 && weightKg in 30.0..300.0
        ) {
            return calculateTargets(age, heightCm, weightKg, gender, activityLevel, goal)
        }
        val baseCalories = when (goal) {
            NutritionGoal.LOSE_WEIGHT -> 1750
            NutritionGoal.GAIN_MUSCLE -> 2350
            NutritionGoal.MAINTAIN -> 2000
            NutritionGoal.EAT_HEALTHY -> 2000
        }
        val proteinRatio = if (goal == NutritionGoal.GAIN_MUSCLE) 0.28 else 0.24
        val fatRatio = 0.27
        val carbsRatio = 1.0 - proteinRatio - fatRatio
        val fiberG = kotlin.math.round((baseCalories / 1000.0) * 14.0).toInt().coerceIn(22, 45)
        return DailyTargets(
            calories = baseCalories,
            proteinG = ((baseCalories * proteinRatio) / 4.0).toInt(),
            carbsG = ((baseCalories * carbsRatio) / 4.0).toInt(),
            fatG = ((baseCalories * fatRatio) / 9.0).toInt(),
            waterCups = 8,
            isPersonalized = false,
            fiberG = fiberG
        )
    }

    fun calculateTargets(
        age: Int,
        heightCm: Double,
        weightKg: Double,
        gender: Gender,
        activityLevel: ActivityLevel,
        goal: NutritionGoal
    ): DailyTargets {
        val safeAge = age.coerceIn(12, 100)
        val safeHeight = heightCm.coerceIn(110.0, 240.0)
        val safeWeight = weightKg.coerceIn(30.0, 300.0)
        val isMinor = safeAge < 18

        val genderOffset = when (gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
            Gender.UNSPECIFIED -> -78.0
        }
        val bmr = (10.0 * safeWeight) + (6.25 * safeHeight) - (5.0 * safeAge) + genderOffset
        val tdee = bmr * activityLevel.factor
        val adjustedCalories = when {
            isMinor && goal == NutritionGoal.LOSE_WEIGHT -> tdee.coerceAtLeast(1600.0)
            goal == NutritionGoal.LOSE_WEIGHT -> (tdee - 450.0).coerceAtLeast(1200.0)
            goal == NutritionGoal.GAIN_MUSCLE -> tdee + 320.0
            else -> tdee
        }.toInt().coerceIn(if (isMinor) 1600 else 1200, 5000)

        val proteinRatio = if (goal == NutritionGoal.GAIN_MUSCLE) 0.28 else 0.24
        val fatRatio = 0.27
        val carbsRatio = 1.0 - proteinRatio - fatRatio

        val proteinG = ((adjustedCalories * proteinRatio) / 4.0).toInt().coerceIn(45, 350)
        val fatG = ((adjustedCalories * fatRatio) / 9.0).toInt().coerceIn(30, 200)
        val carbsG = ((adjustedCalories * carbsRatio) / 4.0).toInt().coerceIn(50, 650)
        val fiberG = kotlin.math.round((adjustedCalories / 1000.0) * 14.0).toInt().coerceIn(22, 45)
        val waterCups = ((safeWeight * 0.033) / 0.25).toInt().coerceIn(6, 16)

        val advisoryAr = if (isMinor) {
            "وضع أمان اليافعين مفعّل (أقل من 18 سنة): تم تعطيل العجز الحاد للسعرات لحماية النمو، استشر طبيب أطفال أو أخصائي تغذية."
        } else ""
        val advisoryEn = if (isMinor) {
            "Youth Safety Mode (under 18): Aggressive calorie deficits are disabled to support healthy growth; consult a pediatrician or dietitian."
        } else ""

        return DailyTargets(
            calories = adjustedCalories,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            waterCups = waterCups,
            isPersonalized = true,
            fiberG = fiberG,
            isMinorSafeMode = isMinor,
            safetyAdvisoryAr = advisoryAr,
            safetyAdvisoryEn = advisoryEn
        )
    }

    fun healthConditionAdvisory(healthConditions: List<String>, isArabic: Boolean): String? {
        if (healthConditions.isEmpty()) return null
        val joined = healthConditions.joinToString(" ").lowercase()
        val notes = mutableListOf<String>()
        if ("diabet" in joined || "سكر" in joined) {
            notes += if (isArabic) "توازن السكري: يُفضّل الألياف العالية والكربوهيدرات المعقدة مع مراقبة طبيبك." else "Glycemic care: prioritize high-fiber complex carbs alongside clinician guidance."
        }
        if ("hypertens" in joined || "ضغط" in joined || "pressure" in joined) {
            notes += if (isArabic) "ضغط الدم: احرص على تقليل الصوديوم والصلصات المالحة." else "Blood pressure care: prefer low-sodium herbs & fresh spices."
        }
        if ("kidney" in joined || "كلى" in joined || "renal" in joined) {
            notes += if (isArabic) "صحة الكلى: التزم بحصص البروتين الموصى بها طبياً." else "Renal care: follow your clinician's protein and electrolyte limits."
        }
        if (notes.isEmpty()) {
            notes += if (isArabic) "الحسابات الغذائية إرشادية؛ يرجى مراجعة طبيبك للحالات الصحية المسجلة." else "Nutrition targets are informational; consult your physician for recorded conditions."
        }
        return notes.joinToString(" • ")
    }
}
