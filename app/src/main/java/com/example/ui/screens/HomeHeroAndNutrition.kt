package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MealEntry
import com.example.data.model.NutritionGoal
import com.example.data.model.UserAccount
import com.example.ui.components.AnimatedCalorieRing
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassMacroBar
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@Composable
fun GuestSignInBannerStrip(
    isArabic: Boolean,
    onRequestSignIn: () -> Unit
) {
    val glass = LocalGlassColors.current
    Surface(
        onClick = onRequestSignIn,
        shape = RoundedCornerShape(18.dp),
        color = glass.accentSoft.copy(alpha = if (glass.isDark) 0.72f else 0.85f),
        border = BorderStroke(1.dp, glass.glassBorderTop),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("guest_sign_in_cta")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
            Text(
                text = if (isArabic) "تتصفح كضيف — سجّل الدخول عبر Google لحفظ التقدم"
                else "Browsing as Guest — Sign in with Google to save progress",
                style = MaterialTheme.typography.labelMedium,
                color = glass.textPrimary,
                maxLines = 2
            )
        }
    }
}

/**
 * Reference Section 1: "ملخصك اليوم" / "Today's Summary"
 * Frosted glass card containing glowing flame calorie ring on one side and
 * icon-paired macro progress bars on the opposite side, plus expandable breakdown.
 */
@Composable
fun EditorialNutritionOverview(
    account: UserAccount?,
    consumedCalories: Int,
    targetCalories: Int,
    consumedProtein: Double,
    targetProtein: Int,
    consumedCarbs: Double,
    targetCarbs: Int,
    consumedFat: Double,
    targetFat: Int,
    goal: NutritionGoal,
    isGuest: Boolean,
    isArabic: Boolean,
    onOpenLogMeal: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    val glass = LocalGlassColors.current
    var expanded by remember { mutableStateOf(false) }

    val remainingCalories = (targetCalories - consumedCalories).coerceAtLeast(0)
    val isPersonalized = account?.age != null && account.heightCm != null && account.weightKg != null
    val unitLabel = if (isArabic) "غ" else "g"

    GlassCard(
        elevated = true,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_nutrition_overview_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isArabic) "ملخصك اليوم" else "Today's Summary",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onOpenLogMeal,
                        shape = RoundedCornerShape(50),
                        color = PrimaryBlue,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_log_meal_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                            Text(
                                text = if (isArabic) "تسجيل" else "Log",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_nutrition_expand_btn")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isArabic) "تفاصيل السعرات" else "Expand details",
                            tint = glass.accent
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassMacroBar(
                        label = if (isArabic) "البروتين" else "Protein",
                        current = consumedProtein,
                        target = targetProtein,
                        unit = unitLabel,
                        color = PrimaryBlue,
                        icon = Icons.Rounded.FitnessCenter,
                        iconTint = SkyBlue
                    )
                    GlassMacroBar(
                        label = if (isArabic) "الكربوهيدرات" else "Carbs",
                        current = consumedCarbs,
                        target = targetCarbs,
                        unit = unitLabel,
                        color = PrimaryBlue,
                        icon = Icons.Rounded.Eco,
                        iconTint = GoldPremium
                    )
                    GlassMacroBar(
                        label = if (isArabic) "الدهون" else "Fat",
                        current = consumedFat,
                        target = targetFat,
                        unit = unitLabel,
                        color = PrimaryBlue,
                        icon = Icons.Rounded.WaterDrop,
                        iconTint = SkyBlue
                    )
                }

                Spacer(Modifier.width(12.dp))

                AnimatedCalorieRing(
                    consumed = consumedCalories,
                    target = targetCalories,
                    modifier = Modifier.size(138.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .testTag("home_nutrition_expanded_details"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.55f), thickness = 0.7.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "المتبقي: $remainingCalories سعرة" else "Remaining: $remainingCalories kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) goal.arLabel else goal.enLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    val totalMacroCal = ((consumedProtein * 4.0) + (consumedCarbs * 4.0) + (consumedFat * 9.0)).coerceAtLeast(1.0)
                    val pShare = ((consumedProtein * 4.0 / totalMacroCal) * 100).roundToInt()
                    val cShare = ((consumedCarbs * 4.0 / totalMacroCal) * 100).roundToInt()
                    val fShare = (100 - pShare - cShare).coerceAtLeast(0)
                    Text(
                        text = if (consumedCalories == 0) {
                            if (isArabic) "سجّل وجبتك الأولى لعرض نسب السعرات من البروتين والكربوهيدرات والدهون."
                            else "Log a meal to reveal live macro energy distribution."
                        } else if (isArabic) {
                            "توزيع الطاقة الفعلي: بروتين $pShare% • كارب $cShare% • دهون $fShare%"
                        } else {
                            "Energy Split Logged: Protein $pShare% • Carbs $cShare% • Fat $fShare%"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    val targetFiber = account?.dailyFiberTargetG ?: 28
                    val isMinor = (account?.age ?: 99) < 18
                    val healthNote = com.example.data.model.NutritionCalculator.healthConditionAdvisory(
                        account?.healthConditions.orEmpty(),
                        isArabic
                    )
                    Text(
                        text = if (isArabic) "هدف الألياف اليومي: $targetFiber جم" else "Daily Fiber Target: ${targetFiber}g",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (isMinor) {
                        Text(
                            text = if (isArabic) {
                                "وضع أمان اليافعين (< 18): بدون عجز حاد بالسعرات لحماية النمو."
                            } else {
                                "Youth Safety Mode (< 18): Aggressive calorie deficits disabled."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPremium
                        )
                    }
                    if (!healthNote.isNullOrBlank()) {
                        Text(
                            text = healthNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.accent
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                isGuest || !isPersonalized -> if (isArabic) "تقدير مبدئي — حدّث مقاساتك لتخصيص أدق."
                                else "Baseline estimate — update measurements for precision."
                                else -> if (isArabic) "محسوب بناءً على العمر والطول والوزن والنشاط."
                                else "Calculated from your age, height, weight & activity."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "أدائي ←" else "Analytics →",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenAnalytics)
                                .padding(vertical = 4.dp)
                                .testTag("home_nutrition_analytics_btn")
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reference Section 2: "تقدمك اليوم" / "Today's Progress"
 * Three symmetrical frosted glass tiles: Meals logged, Active minutes, and Water cups with +/- controls.
 */
@Composable
fun TodayProgressTilesSection(
    mealsCount: Int,
    activeMinutes: Int,
    waterCups: Int,
    waterTarget: Int,
    isArabic: Boolean,
    onOpenAddMeal: () -> Unit,
    onOpenPerformance: () -> Unit,
    onAdjustWater: (Int) -> Unit
) {
    val glass = LocalGlassColors.current
    val safeWaterTarget = waterTarget.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_today_progress_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isArabic) "تقدمك اليوم" else "Today's Progress",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tile 1: Meals
            GlassCard(
                cornerRadius = 20.dp,
                onClick = onOpenAddMeal,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("home_progress_meals_tile")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$mealsCount / 5",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "وجبات" else "Meals",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Tile 2: Active Minutes
            GlassCard(
                cornerRadius = 20.dp,
                onClick = onOpenPerformance,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("home_progress_activity_tile")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$activeMinutes / 60",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isArabic) "دقيقة نشاط" else "Active min",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Tile 3: Water Cups with integrated - / + controls
            GlassCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("home_hydration_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "$waterCups / $safeWaterTarget",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (isArabic) "أكواب ماء" else "Water cups",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onAdjustWater(-1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_water_minus_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(glass.glassSurfaceElevated)
                                    .border(1.dp, glass.glassBorderTop, CircleShape)
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = if (isArabic) "إنقاص كوب" else "Decrease cup",
                                    tint = glass.textPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onAdjustWater(1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_water_plus_btn")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = if (isArabic) "إضافة كوب" else "Add cup",
                                    tint = PureWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reference Section 3: "تحليل تفضيلاتي" / "Preferences Analysis" luminous glass banner
 */
@Composable
fun PreferencesAnalysisHeroBanner(
    isArabic: Boolean,
    onOpenFavoritesAnalysis: () -> Unit
) {
    val glass = LocalGlassColors.current
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = if (glass.isDark) {
                        listOf(
                            Color(0xFF155786).copy(alpha = 0.72f),
                            Color(0xFF1E75AD).copy(alpha = 0.66f),
                            Color(0xFF144B73).copy(alpha = 0.78f)
                        )
                    } else {
                        listOf(
                            Color(0xFFD5EEFA),
                            Color(0xFFEAF7FD),
                            Color(0xFFCDE9F7)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        SkyBlue.copy(alpha = if (glass.isDark) 0.55f else 0.75f),
                        glass.glassBorderBottom
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onOpenFavoritesAnalysis)
            .testTag("home_preferences_analysis_banner")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SkyBlue.copy(alpha = if (glass.isDark) 0.22f else 0.24f), Color.Transparent),
                    center = Offset(w * 0.5f, 0f),
                    radius = w * 0.52f
                ),
                center = Offset(w * 0.5f, 0f),
                radius = w * 0.52f
            )
            // Subtle concentric rings behind target badge
            drawCircle(
                color = SkyBlue.copy(alpha = if (glass.isDark) 0.14f else 0.22f),
                radius = h * 0.55f,
                center = Offset(w * 0.90f, h * 0.5f),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = SkyBlue.copy(alpha = if (glass.isDark) 0.10f else 0.16f),
                radius = h * 0.78f,
                center = Offset(w * 0.90f, h * 0.5f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = if (glass.isDark) 0.45f else 0.16f))
                    .border(1.dp, SkyBlue.copy(alpha = 0.55f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.QueryStats,
                    contentDescription = null,
                    tint = if (glass.isDark) PureWhite else PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isArabic) "تحليل تفضيلاتي" else "Preferences Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isArabic) "وجّه اقتراحاتك حسب هدفك وذوقك"
                    else "Tailor recommendations to your goals & tastes",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    onClick = onOpenFavoritesAnalysis,
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4AD3FF), PrimaryBlue)
                            )
                        )
                        .testTag("home_preferences_analysis_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isArabic) "عرض التحليل" else "View Analysis",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bullseye archery target canvas badge
            Canvas(modifier = Modifier.size(52.dp)) {
                val c = Offset(size.width * 0.5f, size.height * 0.54f)
                val r = size.minDimension * 0.44f
                drawCircle(color = PrimaryBlue, radius = r, center = c)
                drawCircle(color = PureWhite, radius = r * 0.72f, center = c)
                drawCircle(color = Color(0xFF289AD1), radius = r * 0.45f, center = c)
                drawCircle(color = Color(0xFF4AD3FF), radius = r * 0.20f, center = c)
                // Dart shaft + fletching
                drawLine(
                    color = Color(0xFF5AE2FF),
                    start = c,
                    end = Offset(size.width * 0.88f, size.height * 0.14f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = PureWhite,
                    start = Offset(size.width * 0.76f, size.height * 0.26f),
                    end = Offset(size.width * 0.88f, size.height * 0.08f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Compact Utility Strip placed below the 5 hero reference sections:
 * Drawer/Profile quick access, Global Smart Search, Ask Chiefo, Scan Meal, and Premium status.
 */
@Composable
fun HomeUtilityAndAiStrip(
    account: UserAccount?,
    todayMeals: List<MealEntry>,
    consumedCalories: Int,
    targetCalories: Int,
    waterCups: Int,
    waterTarget: Int,
    isGuest: Boolean,
    isArabic: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenGlobalSearch: () -> Unit,
    onNavigateToShifo: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onRequestSignIn: () -> Unit
) {
    val glass = LocalGlassColors.current
    val safeTarget = targetCalories.coerceAtLeast(1)
    val calorieRatio = (consumedCalories.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val waterRatio = (waterCups.toFloat() / waterTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val completionPct = (((calorieRatio * 0.7f) + (waterRatio * 0.3f)) * 100f).roundToInt().coerceIn(0, 100)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hero_header"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(glass.glassSurfaceElevated)
                    .border(1.2.dp, SkyBlue.copy(alpha = 0.55f), CircleShape)
                    .clickable(onClick = if (isGuest) onRequestSignIn else onOpenDrawer)
                    .testTag("home_open_drawer_btn"),
                contentAlignment = Alignment.Center
            ) {
                if (!account?.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = account.photoUrl,
                        contentDescription = account.displayName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = if (isGuest) Icons.Rounded.Person else Icons.Rounded.Menu,
                        contentDescription = if (isArabic) "القائمة والملف" else "Profile Drawer",
                        tint = glass.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = onOpenGlobalSearch,
                shape = RoundedCornerShape(24.dp),
                color = glass.glassSurfaceElevated,
                border = BorderStroke(1.dp, glass.glassBorderTop),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("home_global_search_trigger")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "ابحث عن طعام، مكون أو وصفة..." else "Search foods, recipes, members...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = SkyBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                onClick = onNavigateToSubscription,
                shape = RoundedCornerShape(50),
                color = if (account?.subscriptionStatus == "ACTIVE") glass.accentSoft else glass.glassSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (account?.subscriptionStatus == "ACTIVE") GoldPremium.copy(alpha = 0.7f) else glass.glassBorderTop
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("home_premium_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (account?.subscriptionStatus == "ACTIVE") GoldPremium else glass.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$completionPct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = if (isGuest) onRequestSignIn else onNavigateToShifo,
                shape = RoundedCornerShape(20.dp),
                color = PrimaryBlue.copy(alpha = if (glass.isDark) 0.28f else 0.10f),
                border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("home_quick_shifo")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(PrimaryBlue, SkyBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) "المساعد الذكي" else "AI Nutritionist",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (isArabic) "${todayMeals.size} وجبات اليوم" else "Voice & Chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.accent,
                            maxLines = 1
                        )
                    }
                }
            }

            Surface(
                onClick = onNavigateToScanner,
                shape = RoundedCornerShape(20.dp),
                color = SuccessGreen.copy(alpha = if (glass.isDark) 0.25f else 0.10f),
                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.42f)),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("home_quick_scanner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isArabic) "الماسح الذكي" else "Scan Meal",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (isArabic) "صورة أو ملصق" else "Photo & OCR",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialQuickActionsStrip(
    shortcuts: List<HomeShortcutItem>,
    isArabic: Boolean
) {
    val glass = LocalGlassColors.current
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_shortcuts_grid"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(shortcuts, key = { it.id }) { item ->
            Surface(
                onClick = item.onClick,
                shape = RoundedCornerShape(18.dp),
                color = glass.glassSurfaceElevated,
                border = BorderStroke(1.dp, glass.glassBorderTop.copy(alpha = 0.7f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(item.tag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = if (glass.isDark) item.accentTint else PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = (if (isArabic) item.titleAr else item.titleEn).replace("\n", " "),
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
