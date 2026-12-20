package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityLevel
import com.example.data.model.DietaryStyleOption
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.MealEntry
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.SavedRecipe
import com.example.data.model.UserAccount
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.components.Soft3DGlassIconBadge
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesAnalysisScreen(
    account: UserAccount?,
    savedRecipes: List<SavedRecipe>,
    meals: List<MealEntry>,
    favoritesAnalysisState: UiState<FavoritesAnalysisSummary>?,
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    isPostOnboardingFlow: Boolean = false,
    onReanalyzePreferences: (UserAccount, List<SavedRecipe>) -> Unit,
    onAutoAnalyzeOnOpen: (() -> Unit)? = null,
    onAskShifoWithPrompt: () -> Unit,
    onEditPreferences: () -> Unit = {},
    onShowPersonalizedRecipes: () -> Unit = {},
    onSaveDiscoveryRecipe: (DiscoveryRecipe) -> Unit = {},
    onLogDiscoveryRecipe: (DiscoveryRecipe) -> Unit = {},
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    var revealReady by remember(account?.userId) { mutableStateOf(reducedMotion) }
    LaunchedEffect(account?.userId) { revealReady = true }

    val hasAnyRecordedData = remember(account, savedRecipes, meals) {
        savedRecipes.isNotEmpty() ||
            !account?.favoriteFoods.isNullOrEmpty() ||
            !account?.preferredCuisines.isNullOrEmpty() ||
            !account?.allergies.isNullOrEmpty() ||
            !account?.detailedGoal.isNullOrBlank() ||
            account?.onboardingCompleted == true ||
            meals.isNotEmpty()
    }

    LaunchedEffect(account?.userId, favoritesAnalysisState == null, meals.size, savedRecipes.size) {
        if (hasAnyRecordedData && favoritesAnalysisState == null && account != null) {
            onAutoAnalyzeOnOpen?.invoke()
        }
    }

    val completenessPercent = remember(account, savedRecipes, meals) {
        NawashefHelpers.calculateProfileCompletenessPercent(account, savedRecipes, meals)
    }

    val topIngredientsCounts = remember(savedRecipes, account?.favoriteFoods) {
        val counts = linkedMapOf<String, Int>()
        savedRecipes.flatMap { it.ingredients }.forEach { ing ->
            val key = ing.trim().take(28)
            if (key.isNotBlank()) counts[key] = (counts[key] ?: 0) + 1
        }
        account?.favoriteFoods.orEmpty().forEach { fav ->
            val label = NawashefDiscoveryCatalog.foodLabelForId(fav, isArabic)
            if (label.isNotBlank() && label !in counts) counts[label] = 1
        }
        counts.entries.sortedByDescending { it.value }.take(6)
    }

    val detailedGoalLabel = remember(account?.detailedGoal, account?.nutritionGoal, isArabic) {
        NawashefHelpers.detailedGoalLabel(account?.detailedGoal, account?.nutritionGoal, isArabic)
    }
    val dietaryOption = DietaryStyleOption.fromRaw(account?.dietaryStyle)
    val activityOption = ActivityLevel.fromRaw(account?.activityLevel)
    val localConflicts = remember(account?.dietaryStyle, account?.allergies, isArabic) {
        NawashefHelpers.detectDietAllergyConflicts(
            dietaryStyleCode = account?.dietaryStyle ?: "BALANCED",
            allergies = account?.allergies.orEmpty(),
            isArabic = isArabic
        )
    }

    val recommendedRecipes = remember(account, savedRecipes, isArabic) {
        NawashefDiscoveryCatalog.personalizedSuggestions(account, savedRecipes, isArabic).take(3)
    }
    val savedTitleSet = remember(savedRecipes) { savedRecipes.map { it.title.lowercase() }.toSet() }
    var selectedRecipeForSheet by remember { mutableStateOf<DiscoveryRecipe?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("favorites_analysis_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!hasAnyRecordedData) {
            item {
                GlassCard(
                    elevated = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("favorites_empty_state")
                ) {
                    Icon(Icons.Rounded.RestaurantMenu, contentDescription = null, tint = glass.accent)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isArabic) "لا توجد بيانات كافية للتحليل بعد" else "Not Enough Recorded Data Yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) {
                            "أجب على أسئلة التفضيلات أو احفظ وصفاتك المفضلة ليظهر تحليلك الغذائي الشخصي هنا بدقة."
                        } else {
                            "Complete the preference questions or save favorite recipes to unlock your personal analysis here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    GlassActionButton(
                        text = if (isArabic) "تحديث تفضيلاتي" else "Set My Preferences",
                        icon = Icons.Rounded.Edit,
                        onClick = onEditPreferences,
                        testTag = "analysis_edit_preferences_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // 1. Animated Personalization Reveal Ring + Transparency Card
            item {
                AnimatedVisibility(
                    visible = revealReady,
                    enter = fadeIn(tween(if (reducedMotion) 0 else 420)) +
                        slideInVertically(tween(if (reducedMotion) 0 else 420)) { if (reducedMotion) 0 else it / 12 }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileMatchRing(
                            percent = completenessPercent,
                            isArabic = isArabic,
                            modifier = Modifier.testTag("analysis_match_ring")
                        )
                        Text(
                            text = if (isPostOnboardingFlow) {
                                if (isArabic) "تم تحليل تفضيلاتك بنجاح" else "Your Personal Profile is Ready"
                            } else {
                                if (isArabic) "ملفك الغذائي الشخصي" else "Your Personal Nutrition Profile"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isArabic) {
                                "تُستخدم هذه البيانات حصرياً لتخصيص وصفاتك اليومية وتنبيهات الحساسية ومساعدة شيفو لك."
                            } else {
                                "Used specifically to personalize your recipes, allergen filters, and Shifo coaching."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            textAlign = TextAlign.Center
                        )

                        if (account != null) {
                            GlassCard(
                                elevated = true,
                                selectedGlow = isPostOnboardingFlow,
                                cornerRadius = 20.dp,
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analysis_personalization_banner")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Soft3DGlassIconBadge(
                                        icon = Icons.Rounded.LocalFireDepartment,
                                        accentColor = GoldPremium,
                                        size = 46.dp,
                                        iconSize = 22.dp,
                                        cornerRadius = 15.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isArabic) "ميزانيتك اليومية المبدئية" else "Baseline Daily Nutrition Plan",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = glass.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isArabic) {
                                                "${account.dailyCalorieTarget} سعرة • بروتين ${account.dailyProteinTarget}g • كارب ${account.dailyCarbsTarget}g • دهون ${account.dailyFatTarget}g"
                                            } else {
                                                "${account.dailyCalorieTarget} kcal • P ${account.dailyProteinTarget}g • C ${account.dailyCarbsTarget}g • F ${account.dailyFatTarget}g"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glass.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Reference 2 Right Stacked Personal Nutrition Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileSummaryRowCard(
                        label = if (isArabic) "هدفك الرئيسي" else "Main Goal",
                        value = detailedGoalLabel,
                        icon = Icons.Rounded.Person,
                        accentTint = SkyBlue
                    )
                    ProfileSummaryRowCard(
                        label = if (isArabic) "نمط الغذاء المفضل" else "Dietary Style",
                        value = if (isArabic) dietaryOption.arLabel else dietaryOption.enLabel,
                        icon = Icons.Rounded.Eco,
                        accentTint = SuccessMint
                    )
                    val allergySummary = if (account?.allergies.isNullOrEmpty()) {
                        if (isArabic) "لا توجد حساسيات معروفة" else "No known allergies"
                    } else {
                        account!!.allergies.joinToString(" • ") {
                            NawashefDiscoveryCatalog.foodLabelForId(it, isArabic)
                        }
                    }
                    ProfileSummaryRowCard(
                        label = if (isArabic) "أبرز الحساسيات" else "Allergies & Restrictions",
                        value = allergySummary,
                        icon = Icons.Rounded.Block,
                        accentTint = if (account?.allergies.isNullOrEmpty()) SuccessMint else WarningAmber
                    )
                    val cuisinesText = account?.preferredCuisines.orEmpty()
                        .joinToString(" • ") { NawashefDiscoveryCatalog.foodLabelForId(it, isArabic) }
                        .ifBlank { if (isArabic) "متنوع" else "Varied" }
                    ProfileSummaryRowCard(
                        label = if (isArabic) "النشاط والمطابخ" else "Activity & Cuisines",
                        value = "${if (isArabic) activityOption.arLabel else activityOption.enLabel} • $cuisinesText",
                        icon = Icons.Rounded.VerifiedUser,
                        accentTint = PrimaryBlue
                    )

                    GlassOutlinedButton(
                        text = if (isArabic) "تعديل التفضيلات" else "Edit Preferences",
                        icon = Icons.Rounded.Edit,
                        onClick = onEditPreferences,
                        testTag = "analysis_edit_preferences_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. Reference 2 Right "تحليل الأطعمة" / Favorite Foods Circular Thumbnails + Disliked Chips
            if (!account?.favoriteFoods.isNullOrEmpty() || !account?.avoidedFoods.isNullOrEmpty()) {
                item {
                    GlassCard(
                        elevated = true,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isArabic) "تحليل الأطعمة" else "Food Preferences Analysis",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))

                        if (!account?.favoriteFoods.isNullOrEmpty()) {
                            Text(
                                text = if (isArabic) "أطعمة مفضلة" else "Favorite Foods",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(8.dp))
                            val favItems = account!!.favoriteFoods.take(4)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                favItems.forEach { favId ->
                                    val label = NawashefDiscoveryCatalog.foodLabelForId(favId, isArabic)
                                    val img = NawashefDiscoveryCatalog.foodImageForId(favId)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Image(
                                            painter = painterResource(id = img),
                                            contentDescription = label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .border(1.5.dp, SkyBlue.copy(alpha = 0.65f), CircleShape)
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                repeat((4 - favItems.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }

                        if (!account?.avoidedFoods.isNullOrEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (isArabic) "أطعمة مستبعدة من اقتراحاتك" else "Excluded Foods",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarningAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                account!!.avoidedFoods.forEach { disId ->
                                    GlassChip(
                                        label = NawashefDiscoveryCatalog.foodLabelForId(disId, isArabic),
                                        selected = false,
                                        onClick = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Reference 2 Right "اقتراحاتنا لك" — Healthy & balanced recipe thumbnails
            if (recommendedRecipes.isNotEmpty()) {
                item {
                    GlassCard(
                        elevated = true,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analysis_recommendations_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SkyBlue)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "اقتراحاتنا لك" else "Our Recommendations for You",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) "وصفات صحية ومتوازنة تناسب أهدافك" else "Balanced healthy dishes tailored to your profile",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recommendedRecipes.forEach { rec ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedRecipeForSheet = rec }
                                        .testTag("analysis_rec_recipe_${rec.id}")
                                ) {
                                    Image(
                                        painter = painterResource(id = rec.imageResId),
                                        contentDescription = rec.title(isArabic),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(78.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(1.dp, glass.glassBorderTop, RoundedCornerShape(14.dp))
                                    )
                                    Text(
                                        text = rec.title(isArabic),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Ingredient / Saved Recipes Frequency Bars (when recipes exist)
            if (topIngredientsCounts.isNotEmpty()) {
                item {
                    val maxCount = (topIngredientsCounts.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isArabic) "المكونات والأطعمة الأكثر تكراراً" else "Top Ingredients & Favorite Foods",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            topIngredientsCounts.forEach { (name, count) ->
                                val ratio = (count.toFloat() / maxCount.toFloat()).coerceIn(0.18f, 1f)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(name, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                                        Text("${count}x", style = MaterialTheme.typography.labelMedium, color = glass.accent, fontWeight = FontWeight.Bold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(glass.accentSoft)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(ratio)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(Brush.horizontalGradient(listOf(PrimaryBlue, SkyBlue)))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. AI Deep Analysis + Conflict Alerts
            item {
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "التحليل الذكي والتوصيات" else "AI Recommendations & Alternatives",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    when (favoritesAnalysisState) {
                        is UiState.Loading -> GlassSkeletonCard(height = 110.dp)
                        is UiState.Error -> Text(favoritesAnalysisState.message, color = glass.error)
                        is UiState.Success -> {
                            val data = favoritesAnalysisState.data
                            Text(data.preferenceSummary, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)

                            if (data.macroInsight.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(glass.accentSoft.copy(alpha = 0.55f))
                                        .padding(10.dp)
                                        .testTag("favorites_macro_insight"),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "تحليل الماكروز الفعلي:" else "Macro Balance Insight:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(data.macroInsight, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                                }
                            }

                            if (data.timingPatterns.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(glass.accentSoft.copy(alpha = 0.4f))
                                        .padding(10.dp)
                                        .testTag("favorites_timing_patterns"),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "أنماط التوقيت والالتزام:" else "Timing & Adherence Patterns:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(data.timingPatterns, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                                }
                            }

                            if (data.suggestedRecipes.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (isArabic) "وصفات جديدة مقترحة:" else "Suggested Recipes:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                data.suggestedRecipes.forEach { rec ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.height(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(rec, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                                    }
                                }
                            }

                            if (data.healthyAlternatives.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (isArabic) "بدائل صحية ذكية:" else "Healthy Alternatives:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                data.healthyAlternatives.forEach { alt ->
                                    Text("• $alt", style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                                }
                            }

                            val combinedWarnings = (data.conflictWarnings + localConflicts).distinct()
                            if (combinedWarnings.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                ConflictWarningBox(warnings = combinedWarnings)
                            }

                            if (data.confidenceNote.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = data.confidenceNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                        null -> {
                            Text(
                                text = if (isArabic) {
                                    "اضغط على «إعادة تحليل تفضيلاتي» لتوليد توصيات ذكية متوافقة مع هدفك وحساسياتك."
                                } else {
                                    "Tap \"Re-analyze My Preferences\" for smart tailored recipe suggestions & healthy swaps."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                            if (localConflicts.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                ConflictWarningBox(warnings = localConflicts)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (account != null) {
                            GlassOutlinedButton(
                                text = if (isArabic) "إعادة التحليل" else "Re-analyze",
                                icon = Icons.Rounded.AutoAwesome,
                                onClick = { onReanalyzePreferences(account, savedRecipes) },
                                testTag = "favorites_reanalyze_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        GlassActionButton(
                            text = if (isArabic) "اسأل شيفو" else "Ask Shifo",
                            icon = Icons.Rounded.AutoAwesome,
                            containerColor = PrimaryBlue,
                            onClick = onAskShifoWithPrompt,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 7. Primary Continuation CTA (Post-onboarding advances to Subscriptions; In-app returns to Personalized Recipes)
            item {
                val ctaBrush = Brush.horizontalGradient(listOf(SuccessGreen, PrimaryBlue, SkyBlue))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isPostOnboardingFlow) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier)
                        .height(54.dp)
                        .minimumInteractiveComponentSize()
                        .shadow(6.dp, RoundedCornerShape(28.dp), ambientColor = PrimaryBlue.copy(alpha = 0.25f), spotColor = PrimaryBlue.copy(alpha = 0.25f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(ctaBrush)
                        .clickable(onClick = onShowPersonalizedRecipes)
                        .testTag("analysis_show_recipes_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (isPostOnboardingFlow) {
                                if (isArabic) "متابعة لاختيار خطتك" else "Continue to Plans"
                            } else {
                                if (isArabic) "عرض وصفاتي المخصصة" else "View My Personalized Recipes"
                            },
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    selectedRecipeForSheet?.let { recipe ->
        RecipeDetailsBottomSheet(
            recipe = recipe,
            userAllergies = account?.allergies.orEmpty(),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = account == null,
            isSaved = recipe.title(isArabic).lowercase() in savedTitleSet,
            onSave = {
                onSaveDiscoveryRecipe(recipe)
                onClearRecipeHelp()
                selectedRecipeForSheet = null
            },
            onLogAsMeal = {
                onLogDiscoveryRecipe(recipe)
                onClearRecipeHelp()
                selectedRecipeForSheet = null
            },
            onLoadRecipeHelp = onLoadRecipeHelp,
            onAskShifoAboutRecipe = if (onAskShifoAboutRecipe != null) {
                { rec ->
                    onClearRecipeHelp()
                    selectedRecipeForSheet = null
                    onAskShifoAboutRecipe(rec)
                }
            } else null,
            onDismiss = {
                onClearRecipeHelp()
                selectedRecipeForSheet = null
            }
        )
    }
}

@Composable
private fun ProfileMatchRing(
    percent: Int,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val safePercent = percent.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = safePercent / 100f,
        animationSpec = tween(if (reducedMotion) 0 else 800, easing = FastOutSlowInEasing),
        label = "completenessProgress"
    )
    val animatedNum by animateIntAsState(
        targetValue = safePercent,
        animationSpec = tween(if (reducedMotion) 0 else 750),
        label = "completenessInt"
    )

    val matchBadgeText = when {
        safePercent >= 80 -> if (isArabic) "تطابق عالٍ" else "High Match"
        safePercent >= 50 -> if (isArabic) "تطابق جيد" else "Good Match"
        else -> if (isArabic) "أكمل بياناتك" else "In Progress"
    }

    Box(
        modifier = modifier.size(148.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)

            drawArc(
                color = glass.accentSoft.copy(alpha = if (glass.isDark) 0.45f else 0.9f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(SuccessMint, SkyBlue, PrimaryBlue, SuccessMint)),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$animatedNum%",
                style = MaterialTheme.typography.headlineMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = matchBadgeText,
                style = MaterialTheme.typography.labelMedium,
                color = SuccessMint,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GoldPremium,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ProfileSummaryRowCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentTint: Color
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Soft3DGlassIconBadge(
                    icon = icon,
                    accentColor = accentTint,
                    size = 42.dp,
                    iconSize = 20.dp,
                    cornerRadius = 13.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                    Text(value, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ConflictWarningBox(warnings: List<String>) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(glass.warning.copy(alpha = 0.14f))
            .border(1.dp, glass.warning.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = glass.warning)
        Spacer(Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            warnings.forEach { warn ->
                Text(warn, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
            }
        }
    }
}
