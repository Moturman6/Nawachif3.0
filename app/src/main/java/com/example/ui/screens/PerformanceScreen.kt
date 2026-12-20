package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.example.data.health.HealthConnectManager
import com.example.data.health.HealthConnectSnapshot
import com.example.data.model.DailyLog
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.SavedRecipe
import com.example.data.model.UserAccount
import com.example.data.model.toDiscoveryRecipe
import com.example.ui.UiState
import com.example.ui.components.AnimatedCalorieRing
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassMacroBar
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PerformanceScreen(
    userState: UiState<UserAccount?>,
    mealsState: UiState<List<MealEntry>>,
    dailyLogsState: UiState<List<DailyLog>>,
    savedRecipesState: UiState<List<SavedRecipe>>,
    favoritesAnalysisState: UiState<FavoritesAnalysisSummary>?,
    healthConnectState: HealthConnectSnapshot = HealthConnectSnapshot(),
    todayDateKey: String = "",
    shortcutSignal: Pair<Long, com.example.ui.components.NavShortcutAction>? = null,
    onAdjustWater: (Int, Int) -> Unit = { _, _ -> },
    onSendWaterReminder: () -> Unit = {},
    onAddManualMeal: (String, MealType, String, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteMeal: (String) -> Unit = {},
    onUpdateActiveMinutes: (Int) -> Unit = {},
    onLogWeight: (Double) -> Unit = {},
    onRefreshHealthConnect: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onOpenFavoritesAnalysis: () -> Unit = {},
    onRunFavoritesAnalysis: (UserAccount, List<SavedRecipe>) -> Unit,
    onDeleteSavedRecipe: (String) -> Unit,
    onLogRecipeAsMeal: (SavedRecipe) -> Unit,
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null
) {
    val context = LocalContext.current
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    var selectedTopTab by remember { mutableIntStateOf(0) } // 0 = Nutrition, 1 = Physical Activity
    var showAddMealDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var selectedDaysWindow by remember { mutableIntStateOf(7) }
    var selectedSavedRecipeForSheet by remember { mutableStateOf<SavedRecipe?>(null) }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        onRefreshHealthConnect()
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        onRefreshHealthConnect()
    }

    androidx.compose.runtime.LaunchedEffect(shortcutSignal) {
        when (shortcutSignal?.second) {
            com.example.ui.components.NavShortcutAction.PERF_DAILY -> selectedDaysWindow = 1
            com.example.ui.components.NavShortcutAction.PERF_WEEKLY -> selectedDaysWindow = 7
            com.example.ui.components.NavShortcutAction.PERF_MONTHLY -> selectedDaysWindow = 30
            else -> Unit
        }
    }

    val account = (userState as? UiState.Success)?.data
    val meals = (mealsState as? UiState.Success)?.data.orEmpty()
    val dailyLogs = (dailyLogsState as? UiState.Success)?.data.orEmpty()
    val savedRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()

    val effectiveTodayKey = remember(todayDateKey) {
        todayDateKey.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time) }
    }
    val todayMeals = remember(meals, effectiveTodayKey) {
        meals.filter { it.dateKey == effectiveTodayKey }
    }
    val todayLog = remember(dailyLogs, effectiveTodayKey) {
        dailyLogs.firstOrNull { it.dateKey == effectiveTodayKey }
    }
    val todayWaterCups = todayLog?.waterCups ?: 0
    val todayActiveMinutes = todayLog?.activeMinutes ?: 0

    val consumedCalories = todayMeals.sumOf { it.calories }
    val consumedProtein = todayMeals.sumOf { it.proteinG }
    val consumedCarbs = todayMeals.sumOf { it.carbsG }
    val consumedFat = todayMeals.sumOf { it.fatG }
    val targetCal = account?.dailyCalorieTarget ?: 2000
    val remainingCalories = (targetCal - consumedCalories).coerceAtLeast(0)
    val waterTarget = account?.dailyWaterTargetCups ?: 8
    val goal = NutritionGoal.fromRaw(account?.nutritionGoal)

    val last7KeySet = remember(effectiveTodayKey) {
        NawashefHelpers.dateKeyRangeEndingAt(effectiveTodayKey, 7).toSet()
    }
    val last30KeySet = remember(effectiveTodayKey) {
        NawashefHelpers.dateKeyRangeEndingAt(effectiveTodayKey, 30).toSet()
    }

    val periodSummary = remember(effectiveTodayKey, selectedDaysWindow, meals, dailyLogs, targetCal, account?.weightKg) {
        NawashefHelpers.calculatePeriodPerformance(
            todayDateKey = effectiveTodayKey,
            daysWindow = selectedDaysWindow,
            meals = meals,
            dailyLogs = dailyLogs,
            targetCalories = targetCal,
            profileWeightKg = account?.weightKg
        )
    }

    val insights = remember(periodSummary, consumedCalories, targetCal, todayWaterCups, waterTarget, goal, isArabic) {
        NawashefHelpers.buildPerformanceInsights(
            summary = periodSummary,
            todayCalories = consumedCalories,
            targetCalories = targetCal,
            todayWaterCups = todayWaterCups,
            targetWaterCups = waterTarget,
            goal = goal,
            isArabic = isArabic
        )
    }

    val windowKeySet = when (selectedDaysWindow) {
        1 -> setOf(effectiveTodayKey)
        7 -> last7KeySet
        else -> last30KeySet
    }
    val periodMeals = remember(meals, windowKeySet) { meals.filter { it.dateKey in windowKeySet } }
    val totalProtein = periodMeals.sumOf { it.proteinG }
    val totalCarbs = periodMeals.sumOf { it.carbsG }
    val totalFat = periodMeals.sumOf { it.fatG }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("performance_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 132.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Mockup #9 Dual Top Tabs (Nutrition vs Physical Activity)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(glass.glassSurface)
                    .border(1.dp, glass.glassBorderBottom, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PerfDualTabPill(
                    label = if (isArabic) "التغذية" else "Nutrition",
                    selected = selectedTopTab == 0,
                    onClick = { selectedTopTab = 0 },
                    testTag = "perf_tab_nutrition",
                    modifier = Modifier.weight(1f)
                )
                PerfDualTabPill(
                    label = if (isArabic) "النشاط البدني" else "Physical Activity",
                    selected = selectedTopTab == 1,
                    onClick = { selectedTopTab = 1 },
                    testTag = "perf_tab_activity",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (selectedTopTab == 1) {
            item {
                PerformanceHealthConnectCard(
                    snapshot = healthConnectState,
                    isArabic = isArabic,
                    onRequestPermissions = {
                        try {
                            healthPermissionLauncher.launch(HealthConnectManager.requiredPermissions)
                        } catch (_: Exception) {
                            onRefreshHealthConnect()
                        }
                    },
                    onSyncNow = onRefreshHealthConnect
                )
            }
            item {
                PerformanceActivityCard(
                    todayActiveMinutes = todayActiveMinutes,
                    summary = periodSummary,
                    isArabic = isArabic,
                    onQuickAddMinutes = { delta ->
                        onUpdateActiveMinutes((todayActiveMinutes + delta).coerceIn(0, 1440))
                    },
                    onOpenLogActivity = { showActivityDialog = true }
                )
            }
            item {
                PerformanceWeightCard(
                    summary = periodSummary,
                    dailyLogs = dailyLogs,
                    isArabic = isArabic,
                    onOpenLogWeight = { showWeightDialog = true }
                )
            }
            item {
                PerformanceTrendAnalyticsCard(
                    summary = periodSummary,
                    targetCalories = targetCal,
                    isArabic = isArabic
                )
            }
        } else {
        // 1. Personal Daily Calorie Ring & Macros
        if (userState is UiState.Loading || mealsState is UiState.Loading) {
            item { GlassSkeletonCard(height = 200.dp) }
        } else {
            item {
                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("performance_daily_ring_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = glass.accent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isArabic) "أدائي اليومي" else "My Daily Performance",
                                style = MaterialTheme.typography.titleLarge,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isArabic) goal.arLabel else goal.enLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AnimatedCalorieRing(consumed = consumedCalories, target = targetCal)
                        Spacer(Modifier.width(14.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassMacroBar(
                                label = if (isArabic) "البروتين" else "Protein",
                                current = consumedProtein,
                                target = account?.dailyProteinTarget ?: 120,
                                unit = "g",
                                color = PrimaryBlue
                            )
                            GlassMacroBar(
                                label = if (isArabic) "الكربوهيدرات" else "Carbs",
                                current = consumedCarbs,
                                target = account?.dailyCarbsTarget ?: 220,
                                unit = "g",
                                color = SkyBlue
                            )
                            GlassMacroBar(
                                label = if (isArabic) "الدهون" else "Fat",
                                current = consumedFat,
                                target = account?.dailyFatTarget ?: 65,
                                unit = "g",
                                color = WarningAmber
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(glass.accentSoft.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricMiniCol(if (isArabic) "المستهلك" else "Consumed", "$consumedCalories kcal")
                        MetricMiniCol(if (isArabic) "المتبقي" else "Remaining", "$remainingCalories kcal")
                        MetricMiniCol(if (isArabic) "وجبات اليوم" else "Meals", "${todayMeals.size}")
                    }
                }
            }
        }

        // 2. Quick Scan & Log Meal Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionButton(
                    text = if (isArabic) "الماسح الغذائي" else "Scan Food",
                    icon = Icons.Rounded.QrCodeScanner,
                    onClick = onNavigateToScanner,
                    testTag = "perf_quick_scanner",
                    modifier = Modifier.weight(1f)
                )
                GlassOutlinedButton(
                    text = if (isArabic) "+ إضافة وجبة" else "+ Log Meal",
                    icon = Icons.Rounded.Restaurant,
                    onClick = { showAddMealDialog = true },
                    testTag = "perf_add_meal_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Daily Water Tracker
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "شرب الماء اليوم" else "Today's Water",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "$todayWaterCups / $waterTarget أكواب" else "$todayWaterCups / $waterTarget cups",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.accent
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onSendWaterReminder,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(glass.accentSoft)
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = if (isArabic) "تذكير الماء" else "Water Reminder",
                                tint = glass.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onAdjustWater(todayWaterCups, -1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(glass.glassSurfaceElevated)
                                .border(1.dp, glass.glassBorderBottom, CircleShape)
                                .testTag("water_minus_btn")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease water", tint = glass.textPrimary)
                        }
                        IconButton(
                            onClick = { onAdjustWater(todayWaterCups, 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue)
                                .testTag("water_plus_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add water cup", tint = PureWhite)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassMacroBar(
                    label = if (isArabic) "تقدم الترطيب" else "Hydration Progress",
                    current = todayWaterCups.toDouble(),
                    target = waterTarget,
                    unit = if (isArabic) " كوب" else " cups",
                    color = PrimaryBlue
                )
            }
        }

        // 4. Today's Logged Meals
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "وجبات اليوم" else "Today's Meals",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showAddMealDialog = true }) {
                        Text(if (isArabic) "+ تسجيل" else "+ Add", color = glass.accent)
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (todayMeals.isEmpty()) {
                    Text(
                        text = if (isArabic) {
                            "لم تسجل وجبات اليوم بعد. صوّر وجبتك بالماسح أو أضفها يدوياً."
                        } else {
                            "No meals logged today yet. Scan a meal or add one manually."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        todayMeals.forEach { meal ->
                            val typeLabel = MealType.fromRaw(meal.mealType).let {
                                if (isArabic) it.arLabel else it.enLabel
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(glass.accentSoft.copy(alpha = 0.45f))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${meal.title} ($typeLabel)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${meal.calories} kcal • P ${meal.proteinG.toInt()}g • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteMeal(meal.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = if (isArabic) "حذف الوجبة" else "Delete meal",
                                        tint = glass.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Weekly / Monthly Switcher + Analytics Chart
        item {
            PerformancePeriodSwitcher(
                selectedDaysWindow = selectedDaysWindow,
                isArabic = isArabic,
                onSelectDaysWindow = { selectedDaysWindow = it }
            )
        }
        item {
            PerformanceTrendAnalyticsCard(
                summary = periodSummary,
                targetCalories = targetCal,
                isArabic = isArabic
            )
        }

        // 6. Real Weight & Activity Tracking
        item {
            PerformanceWeightCard(
                summary = periodSummary,
                dailyLogs = dailyLogs,
                isArabic = isArabic,
                onOpenLogWeight = { showWeightDialog = true }
            )
        }
        item {
            PerformanceActivityCard(
                todayActiveMinutes = todayActiveMinutes,
                summary = periodSummary,
                isArabic = isArabic,
                onQuickAddMinutes = { delta ->
                    onUpdateActiveMinutes((todayActiveMinutes + delta).coerceIn(0, 1440))
                },
                onOpenLogActivity = { showActivityDialog = true }
            )
        }

        // 7. Streak, Consistency, Macro Balance & Meal Breakdown
        item {
            PerformanceConsistencyAndMacrosCard(
                summary = periodSummary,
                totalProtein = totalProtein,
                totalCarbs = totalCarbs,
                totalFat = totalFat,
                isArabic = isArabic
            )
        }

        // 8. Data-Driven Insights
        item {
            PerformanceInsightsCard(insights = insights, isArabic = isArabic)
        }

        // 9. Searchable & Filterable Nutrition History
        item {
            PerformanceNutritionHistoryCard(
                meals = meals,
                todayDateKey = effectiveTodayKey,
                last7Keys = last7KeySet,
                last30Keys = last30KeySet,
                isArabic = isArabic,
                onDeleteMeal = onDeleteMeal
            )
        }

        // 10. Dedicated Favorites Analysis Link Card
        item {
            GlassCard(
                elevated = true,
                onClick = {
                    if (account != null && favoritesAnalysisState == null) {
                        onRunFavoritesAnalysis(account, savedRecipes)
                    }
                    onOpenFavoritesAnalysis()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("perf_open_favorites_analysis")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "تحليل المفضلات والتفضيلات الغذائية" else "Favorites & Preferences Analysis",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (favoritesAnalysisState is UiState.Success) {
                                favoritesAnalysisState.data.preferenceSummary
                            } else if (isArabic) {
                                "رسوم بيانية لتفضيلاتك، المطابخ، المكونات المتكررة وتنبيهات الحساسية"
                            } else {
                                "Visual charts of your foods, cuisines, recurring ingredients & safety checks"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            maxLines = 2
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.accent)
                }
            }
        }

        // 11. Saved Recipes Section
        item {
            Text(
                text = if (isArabic) "الوصفات المحفوظة (${savedRecipes.size})" else "Saved Recipes (${savedRecipes.size})",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (savedRecipes.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) {
                            "لا توجد وصفات محفوظة بعد. احفظ أي وصفة من الرئيسية أو من شيفو."
                        } else {
                            "No saved recipes yet. Save dishes from Discovery or Shifo AI."
                        },
                        color = glass.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(savedRecipes, key = { it.id }) { recipe ->
                GlassCard(
                    onClick = { selectedSavedRecipeForSheet = recipe },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = recipe.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${recipe.calories} kcal • ${recipe.cuisine.ifBlank { "nawachif" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onLogRecipeAsMeal(recipe) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Restaurant, contentDescription = "Log recipe", tint = SuccessGreen)
                            }
                            IconButton(
                                onClick = { onDeleteSavedRecipe(recipe.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete recipe", tint = glass.error)
                            }
                        }
                    }
                    if (recipe.ingredients.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = recipe.ingredients.take(5).joinToString(" • "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )
                    }
                }
            }
        }
        } // end Nutrition tab
    }

    if (showAddMealDialog) {
        AddManualMealDialog(
            isArabic = isArabic,
            onAutoEstimateMeal = onAutoEstimateMeal,
            onDismiss = { showAddMealDialog = false },
            onConfirm = { title, type, serving, cal, pro, carbs, fat ->
                onAddManualMeal(title, type, serving, cal, pro, carbs, fat)
                showAddMealDialog = false
            }
        )
    }

    selectedSavedRecipeForSheet?.let { saved ->
        RecipeDetailsBottomSheet(
            recipe = saved.toDiscoveryRecipe(isArabic),
            userAllergies = account?.allergies.orEmpty(),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = account == null,
            isSaved = true,
            onSave = {
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            },
            onLogAsMeal = {
                onLogRecipeAsMeal(saved)
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            },
            onLoadRecipeHelp = onLoadRecipeHelp,
            onAskShifoAboutRecipe = if (onAskShifoAboutRecipe != null) {
                { rec ->
                    onClearRecipeHelp()
                    selectedSavedRecipeForSheet = null
                    onAskShifoAboutRecipe(rec)
                }
            } else null,
            onDismiss = {
                onClearRecipeHelp()
                selectedSavedRecipeForSheet = null
            }
        )
    }

    if (showWeightDialog) {
        LogWeightDialog(
            initialWeightKg = periodSummary.latestWeightKg ?: account?.weightKg,
            isArabic = isArabic,
            onDismiss = { showWeightDialog = false },
            onConfirm = { kg ->
                onLogWeight(kg)
                showWeightDialog = false
            }
        )
    }

    if (showActivityDialog) {
        LogActivityDialog(
            initialMinutes = todayActiveMinutes,
            isArabic = isArabic,
            onDismiss = { showActivityDialog = false },
            onConfirm = { mins ->
                onUpdateActiveMinutes(mins)
                showActivityDialog = false
            }
        )
    }
}

@Composable
private fun PerfDualTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) PrimaryBlue else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) PureWhite else glass.textSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun MetricMiniCol(label: String, value: String) {
    val glass = LocalGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
    }
}
