package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyLog
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefHelpers
import com.example.data.model.PeriodPerformanceSummary
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassMacroBar
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

enum class HistoryFilterRange(val arLabel: String, val enLabel: String) {
    ALL("الكل", "All"),
    TODAY("اليوم", "Today"),
    WEEK("7 أيام", "7D"),
    MONTH("30 يوماً", "30D")
}

@Composable
fun PerformancePeriodSwitcher(
    selectedDaysWindow: Int,
    isArabic: Boolean,
    onSelectDaysWindow: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_period_switcher"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlassChip(
            label = if (isArabic) "يومي" else "Daily (1D)",
            selected = selectedDaysWindow == 1,
            onClick = { onSelectDaysWindow(1) },
            modifier = Modifier
                .weight(1f)
                .testTag("perf_period_daily")
        )
        GlassChip(
            label = if (isArabic) "أسبوعي (7 أيام)" else "Weekly (7D)",
            selected = selectedDaysWindow == 7,
            onClick = { onSelectDaysWindow(7) },
            modifier = Modifier
                .weight(1f)
                .testTag("perf_period_weekly")
        )
        GlassChip(
            label = if (isArabic) "شهري (30 يوم)" else "Monthly (30D)",
            selected = selectedDaysWindow == 30,
            onClick = { onSelectDaysWindow(30) },
            modifier = Modifier
                .weight(1f)
                .testTag("perf_period_monthly")
        )
    }
}

@Composable
fun PerformanceWeightCard(
    summary: PeriodPerformanceSummary,
    dailyLogs: List<DailyLog>,
    isArabic: Boolean,
    onOpenLogWeight: () -> Unit
) {
    val glass = LocalGlassColors.current
    val weightPoints = remember(dailyLogs, summary.daysWindow) {
        dailyLogs
            .filter { it.weightKg != null }
            .sortedBy { it.dateKey }
            .takeLast(summary.daysWindow)
            .mapNotNull { log -> log.weightKg?.let { log.dateKey to it } }
    }
    val deltaText = summary.weightDeltaKg?.let { d ->
        val sign = if (d > 0) "+" else ""
        "$sign$d kg"
    }

    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_weight_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(glass.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MonitorWeight, contentDescription = null, tint = glass.accent)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isArabic) "الوزن وتغيّره" else "Weight Tracking",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summary.latestWeightKg?.let { kg ->
                            val kgStr = "${((kg * 10.0).toInt() / 10.0)} ${if (isArabic) "كجم" else "kg"}"
                            if (deltaText != null) "$kgStr ($deltaText)" else kgStr
                        } ?: if (isArabic) "لم يُسجّل وزن بعد" else "No weight recorded yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (summary.latestWeightKg != null) glass.accent else glass.textSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            GlassOutlinedButton(
                text = if (isArabic) "تسجيل" else "Log Weight",
                icon = Icons.Rounded.Edit,
                onClick = onOpenLogWeight,
                testTag = "perf_log_weight_btn"
            )
        }

        Spacer(Modifier.height(10.dp))
        if (weightPoints.size >= 2) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.accentSoft.copy(alpha = 0.32f))
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                val values = weightPoints.map { it.second }
                val minW = (values.minOrNull() ?: 0.0) - 0.5
                val maxW = (values.maxOrNull() ?: 1.0) + 0.5
                val span = (maxW - minW).coerceAtLeast(1.0)
                val path = Path()
                val stepX = if (values.size > 1) size.width / (values.size - 1) else 0f

                values.forEachIndexed { idx, w ->
                    val x = idx * stepX
                    val ratio = ((w - minW) / span).toFloat().coerceIn(0f, 1f)
                    val y = size.height * (1f - ratio)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(color = PrimaryBlue, radius = 4.dp.toPx(), center = Offset(x, y))
                }
                drawPath(
                    path = path,
                    color = SkyBlue,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        } else {
            Text(
                text = if (isArabic) {
                    "سجّل وزنين في يومين مختلفين ليظهر منحنى تغيّر الوزن هنا."
                } else {
                    "Log weight on 2+ days to display your real weight trend curve."
                },
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        }
    }
}

@Composable
fun PerformanceActivityCard(
    todayActiveMinutes: Int,
    summary: PeriodPerformanceSummary,
    isArabic: Boolean,
    onQuickAddMinutes: (Int) -> Unit,
    onOpenLogActivity: () -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_activity_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = SuccessGreen)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isArabic) "النشاط البدني اليومي" else "Daily Activity & Movement",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) {
                            "اليوم: $todayActiveMinutes دقيقة • المجموع (${summary.daysWindow}ي): ${summary.totalActiveMinutes} د"
                        } else {
                            "Today: $todayActiveMinutes min • Total (${summary.daysWindow}D): ${summary.totalActiveMinutes} min"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
            IconButton(
                onClick = onOpenLogActivity,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(glass.accentSoft)
                    .testTag("perf_log_activity_btn")
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = if (isArabic) "تعديل دقائق النشاط" else "Edit active minutes",
                    tint = glass.accent
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassOutlinedButton(
                text = if (isArabic) "+15 دقيقة" else "+15 min",
                icon = Icons.Rounded.Add,
                onClick = { onQuickAddMinutes(15) },
                testTag = "perf_activity_add_15",
                modifier = Modifier.weight(1f)
            )
            GlassOutlinedButton(
                text = if (isArabic) "+30 دقيقة" else "+30 min",
                icon = Icons.Rounded.Add,
                onClick = { onQuickAddMinutes(30) },
                testTag = "perf_activity_add_30",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun PerformanceTrendAnalyticsCard(
    summary: PeriodPerformanceSummary,
    targetCalories: Int,
    isArabic: Boolean
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val points = summary.dailyPoints
    val maxVal = (points.maxOfOrNull { it.calories } ?: targetCalories).coerceAtLeast(targetCalories).toFloat()
    val animFraction by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(if (reducedMotion) 0 else 650),
        label = "periodChartReveal"
    )

    GlassCard(
        elevated = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("performance_metrics_card")
    ) {
        Text(
            text = if (isArabic) {
                "تحليل الأداء (${summary.daysWindow} يوماً)"
            } else {
                "Performance Analytics (${summary.daysWindow} Days)"
            },
            style = MaterialTheme.typography.titleMedium,
            color = glass.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PerfStatTile(
                title = if (isArabic) "متوسط السعرات" else "Avg kcal",
                value = "${summary.averageCalories}",
                modifier = Modifier.weight(1f)
            )
            PerfStatTile(
                title = if (isArabic) "الالتزام" else "Adherence",
                value = "${summary.adherencePercent}%",
                modifier = Modifier.weight(1f)
            )
            PerfStatTile(
                title = if (isArabic) "متوسط الماء" else "Avg Water",
                value = "${summary.averageWaterCups}",
                modifier = Modifier.weight(1f)
            )
            PerfStatTile(
                title = if (isArabic) "متوسط النشاط" else "Avg Active",
                value = "${summary.averageActiveMinutes}m",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))
        if (summary.totalMealsCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.accentSoft.copy(alpha = 0.45f))
                    .padding(14.dp)
            ) {
                Text(
                    text = if (isArabic) {
                        "لا توجد وجبات مسجلة في هذه الفترة بعد. أضف وجبة أو امسح طعاماً ليبدأ الرسم البياني."
                    } else {
                        "No meals recorded in this period yet. Log or scan a meal to populate your calorie trend."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
            ) {
                val count = points.size.coerceAtLeast(1)
                val slotW = size.width / count
                val barW = (slotW * if (count > 12) 0.6f else 0.46f).coerceAtLeast(3.dp.toPx())
                val targetY = size.height * (1f - (targetCalories / maxVal).coerceIn(0f, 1f))

                drawLine(
                    color = SkyBlue.copy(alpha = 0.6f),
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 1.5.dp.toPx()
                )

                points.forEachIndexed { index, pt ->
                    val ratio = if (pt.calories <= 0) 0.02f else ((pt.calories / maxVal) * animFraction).coerceIn(0.04f, 1f)
                    val barH = size.height * ratio
                    val x = index * slotW + (slotW - barW) / 2f
                    val y = size.height - barH
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(SkyBlue, PrimaryBlue)),
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
            if (points.size <= 7) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    points.forEach { pt ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(pt.shortLabel, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                            Text(
                                text = if (pt.calories > 0) "${pt.calories}" else "-",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(points.first().dateKey, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text(
                        text = if (isArabic) "الهدف: $targetCalories سعرة" else "Target: $targetCalories kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.accent
                    )
                    Text(points.last().dateKey, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                }
            }
        }
    }
}

@Composable
fun PerformanceConsistencyAndMacrosCard(
    summary: PeriodPerformanceSummary,
    totalProtein: Double,
    totalCarbs: Double,
    totalFat: Double,
    isArabic: Boolean
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_consistency_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "الاستمرارية وتوازن المغذيات" else "Consistency & Macro Balance",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(glass.accentSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isArabic) "${summary.currentStreakDays} يوم متتالي" else "${summary.currentStreakDays}d streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(glass.accentSoft.copy(alpha = 0.45f))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PerfMiniStat(
                label = if (isArabic) "أيام التسجيل" else "Logged Days",
                value = "${summary.activeDaysCount} / ${summary.daysWindow}"
            )
            PerfMiniStat(
                label = if (isArabic) "إجمالي الوجبات" else "Total Meals",
                value = "${summary.totalMealsCount}"
            )
            PerfMiniStat(
                label = if (isArabic) "معدل إتمام الهدف" else "Goal Match",
                value = "${summary.adherencePercent}%"
            )
        }

        Spacer(Modifier.height(12.dp))
        val macroMax = (totalProtein + totalCarbs + totalFat).toInt().coerceAtLeast(1)
        GlassMacroBar(if (isArabic) "البروتين" else "Protein", totalProtein, macroMax, "g", PrimaryBlue)
        Spacer(Modifier.height(8.dp))
        GlassMacroBar(if (isArabic) "الكربوهيدرات" else "Carbs", totalCarbs, macroMax, "g", SkyBlue)
        Spacer(Modifier.height(8.dp))
        GlassMacroBar(if (isArabic) "الدهون" else "Fat", totalFat, macroMax, "g", WarningAmber)

        val nonEmptyTypes = summary.mealTypeBreakdown.filter { it.count > 0 }
        if (nonEmptyTypes.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (isArabic) "توزيع الوجبات حسب النوع" else "Meal Type Breakdown",
                style = MaterialTheme.typography.labelLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                nonEmptyTypes.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) item.mealType.arLabel else item.mealType.enLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textPrimary
                        )
                        Text(
                            text = "${item.count}x • ${item.totalCalories} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PerformanceInsightsCard(
    insights: List<String>,
    isArabic: Boolean
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_insights_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.accent)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isArabic) "استنتاجات مبنية على بياناتك" else "Data-Driven Insights",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            insights.forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(glass.accentSoft.copy(alpha = 0.4f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "• $line",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun PerformanceNutritionHistoryCard(
    meals: List<MealEntry>,
    todayDateKey: String,
    last7Keys: Set<String>,
    last30Keys: Set<String>,
    isArabic: Boolean,
    onDeleteMeal: (String) -> Unit
) {
    val glass = LocalGlassColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HistoryFilterRange.ALL) }

    val filteredMeals = remember(meals, query, filter, todayDateKey, last7Keys, last30Keys) {
        val cleanQ = query.trim().lowercase()
        meals
            .asSequence()
            .filter { meal ->
                when (filter) {
                    HistoryFilterRange.ALL -> true
                    HistoryFilterRange.TODAY -> meal.dateKey == todayDateKey
                    HistoryFilterRange.WEEK -> meal.dateKey in last7Keys
                    HistoryFilterRange.MONTH -> meal.dateKey in last30Keys
                }
            }
            .filter { meal ->
                cleanQ.isBlank() ||
                    meal.title.lowercase().contains(cleanQ) ||
                    meal.dateKey.contains(cleanQ)
            }
            .sortedByDescending { it.dateKey }
            .take(25)
            .toList()
    }

    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("perf_history_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = glass.accent)
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isArabic) "سجل التغذية الكامل (${meals.size})" else "Nutrition History (${meals.size})",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(8.dp))
        GlassTextField(
            value = query,
            onValueChange = { query = it },
            label = if (isArabic) "ابحث باسم الوجبة أو التاريخ (yyyy-MM-dd)" else "Search meal name or date",
            leadingIcon = Icons.Rounded.Search,
            testTag = "perf_history_search"
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(HistoryFilterRange.entries) { range ->
                GlassChip(
                    label = if (isArabic) range.arLabel else range.enLabel,
                    selected = filter == range,
                    onClick = { filter = range },
                    modifier = Modifier.testTag("perf_history_filter_${range.name.lowercase()}")
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        if (filteredMeals.isEmpty()) {
            Text(
                text = if (isArabic) "لا توجد وجبات مطابقة لخيارات البحث الحالية." else "No meals match the selected filter.",
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredMeals.forEach { meal ->
                    val typeLabel = MealType.fromRaw(meal.mealType).let {
                        if (isArabic) it.arLabel else it.enLabel
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(glass.accentSoft.copy(alpha = 0.4f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meal.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${meal.dateKey} • $typeLabel • ${meal.calories} kcal (P ${meal.proteinG.toInt()}g)",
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
                                contentDescription = if (isArabic) "حذف من السجل" else "Delete history entry",
                                tint = glass.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LogWeightDialog(
    initialWeightKg: Double?,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var weightText by remember { mutableStateOf(initialWeightKg?.toString().orEmpty()) }
    val parsed = NawashefHelpers.parseNormalizedDouble(weightText)
    val valid = parsed != null && parsed in 30.0..300.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "تسجيل الوزن الحالي" else "Log Current Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextField(
                    value = weightText,
                    onValueChange = { weightText = NawashefHelpers.sanitizeDecimalInput(it, 6) },
                    label = if (isArabic) "الوزن (كجم)" else "Weight (kg)",
                    placeholder = "70.5",
                    isError = weightText.isNotBlank() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    testTag = "perf_weight_input"
                )
                if (weightText.isNotBlank() && !valid) {
                    Text(
                        text = if (isArabic) "أدخل وزناً صحيحاً بين 30 و 300 كجم" else "Enter a valid weight between 30 and 300 kg",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalGlassColors.current.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { if (parsed != null) onConfirm(parsed) }
            ) {
                Text(if (isArabic) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}

@Composable
fun LogActivityDialog(
    initialMinutes: Int,
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var minutesText by remember { mutableStateOf(initialMinutes.toString()) }
    val parsed = minutesText.toIntOrNull()
    val valid = parsed != null && parsed in 0..1440

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "دقائق النشاط اليوم" else "Today's Active Minutes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextField(
                    value = minutesText,
                    onValueChange = { minutesText = NawashefHelpers.sanitizeIntegerInput(it, 4) },
                    label = if (isArabic) "الدقائق (0 - 1440)" else "Minutes (0 - 1440)",
                    placeholder = "45",
                    isError = minutesText.isNotBlank() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    testTag = "perf_activity_input"
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { if (parsed != null) onConfirm(parsed) }
            ) {
                Text(if (isArabic) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إلغاء" else "Cancel")
            }
        }
    )
}

@Composable
private fun PerfStatTile(title: String, value: String, modifier: Modifier = Modifier) {
    val glass = LocalGlassColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(glass.accentSoft.copy(alpha = 0.5f))
            .border(1.dp, glass.glassBorderBottom, RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(title, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PerfMiniStat(label: String, value: String) {
    val glass = LocalGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PerformanceHealthConnectCard(
    snapshot: com.example.data.health.HealthConnectSnapshot,
    isArabic: Boolean,
    onRequestPermissions: () -> Unit,
    onSyncNow: () -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = true,
        selectedGlow = snapshot.hasPermissions,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("health_connect_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = PrimaryBlue)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isArabic) "بيانات Health Connect" else "Health Connect Sync",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            snapshot.availability == com.example.data.health.HealthConnectAvailability.NOT_SUPPORTED ->
                                if (isArabic) "غير مدعوم على هذا الجهاز" else "Not supported on this device"
                            snapshot.availability == com.example.data.health.HealthConnectAvailability.NOT_INSTALLED_OR_UPDATE_REQUIRED ->
                                if (isArabic) "يتطلب تثبيت أو تحديث تطبيق Health Connect" else "Health Connect app install or update required"
                            snapshot.hasPermissions ->
                                if (isArabic) "متصل بالبيانات الحقيقية للجهاز" else "Connected to real device activity records"
                            else ->
                                if (isArabic) "امنح الصلاحية لقراءة الخطوات والسعرات المحروقة" else "Grant permission to read real steps & active calories"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        when {
            snapshot.availability == com.example.data.health.HealthConnectAvailability.NOT_SUPPORTED -> {
                Text(
                    text = if (isArabic) {
                        "لا تتوفر خدمة Health Connect على هذا الجهاز حالياً. يمكنك تسجيل نشاطك يدوياً من البطاقة أعلاه."
                    } else {
                        "Health Connect is not available on this device. You can log active minutes manually above."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    modifier = Modifier.testTag("health_connect_unavailable")
                )
            }
            snapshot.availability == com.example.data.health.HealthConnectAvailability.NOT_INSTALLED_OR_UPDATE_REQUIRED -> {
                Text(
                    text = if (isArabic) {
                        "يرجى تثبيت أو تحديث Health Connect من متجر التطبيقات لتتمكن من مزامنة الخطوات والتمارين."
                    } else {
                        "Please install or update Health Connect from the Play Store to sync steps and workouts."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    modifier = Modifier.testTag("health_connect_install_needed")
                )
            }
            !snapshot.hasPermissions -> {
                GlassOutlinedButton(
                    text = if (isArabic) "ربط ومزامنة Health Connect" else "Connect Health Connect",
                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                    onClick = onRequestPermissions,
                    testTag = "health_connect_connect_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PerfStatTile(
                        title = if (isArabic) "الخطوات اليوم" else "Steps Today",
                        value = snapshot.stepsToday?.toString() ?: "0",
                        modifier = Modifier.weight(1f)
                    )
                    PerfStatTile(
                        title = if (isArabic) "سعرات محروقة" else "Burned kcal",
                        value = snapshot.activeCaloriesToday?.toString() ?: "0",
                        modifier = Modifier.weight(1f)
                    )
                    PerfStatTile(
                        title = if (isArabic) "دقائق التمرين" else "Exercise",
                        value = "${snapshot.exerciseMinutesToday ?: 0}m",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                GlassOutlinedButton(
                    text = if (snapshot.isLoading) (if (isArabic) "جاري المزامنة..." else "Syncing...")
                    else (if (isArabic) "تحديث من Health Connect" else "Sync Now"),
                    onClick = onSyncNow,
                    testTag = "health_connect_sync_btn",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

