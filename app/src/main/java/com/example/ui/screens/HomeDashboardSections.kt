package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalCuisinesCatalog
import com.example.data.model.GlobalRecipeSearchEngine
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefFoodCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.RecipeCuisineRegion
import com.example.data.model.RecipeReview
import com.example.data.model.SavedRecipe
import com.example.data.model.UserAccount
import com.example.data.model.WorldRegion
import com.example.ui.UiState
import com.example.ui.components.AnimatedCalorieRing
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassMacroBar
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class HomeShortcutItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val icon: ImageVector,
    val accentTint: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeGreetingHeroCard(
    account: UserAccount?,
    goal: NutritionGoal,
    isGuest: Boolean,
    isArabic: Boolean,
    onNavigateToSubscription: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigateToShifo: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onRequestSignIn: () -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = true,
        selectedGlow = true,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onNavigateToSubscription,
                        shape = RoundedCornerShape(50),
                        color = glass.accentSoft,
                        border = BorderStroke(1.dp, GoldPremium.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("home_premium_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldPremium,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Premium",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenNotifications,
                        shape = RoundedCornerShape(50),
                        color = glass.accentSoft.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, glass.glassBorderTop),
                        modifier = Modifier.testTag("home_notifications_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Notifications,
                                contentDescription = if (isArabic) "التنبيهات" else "Alerts",
                                tint = glass.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (isArabic) "التنبيهات" else "Alerts",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                val memberName = account?.displayName?.trim().orEmpty()
                Text(
                    text = if (!isGuest && memberName.isNotBlank()) {
                        if (isArabic) "أهلاً، $memberName" else "Hello, $memberName"
                    } else {
                        if (isArabic) "مرحباً بك في nawachif" else "Welcome to nawachif"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isArabic) "${goal.arLabel} • معاً نحو تغذية أذكى" else "${goal.enLabel} • Smarter nutrition every day",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }

            Box(
                modifier = Modifier.size(width = 86.dp, height = 86.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .shadow(4.dp, CircleShape, ambientColor = NavyBlue, spotColor = SkyBlue)
                        .clip(CircleShape)
                        .border(1.5.dp, SkyBlue.copy(alpha = 0.85f), CircleShape)
                        .background(DeepNavy)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_meal),
                        contentDescription = if (isArabic) "طبق صحي" else "Healthy Bowl",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassActionButton(
                text = if (isArabic) "اسأل شيفو" else "Ask Shifo",
                icon = Icons.Rounded.Mic,
                onClick = onNavigateToShifo,
                testTag = "home_quick_shifo",
                modifier = Modifier.weight(1f)
            )
            GlassOutlinedButton(
                text = if (isArabic) "الماسح الغذائي" else "Scan Food",
                icon = Icons.Rounded.QrCodeScanner,
                onClick = onNavigateToScanner,
                testTag = "home_quick_scanner",
                modifier = Modifier.weight(1f)
            )
        }

        if (isGuest) {
            Spacer(Modifier.height(8.dp))
            GlassActionButton(
                text = if (isArabic) "سجّل الدخول عبر Google لحفظ تقدمك" else "Sign in with Google to Save Progress",
                icon = Icons.Rounded.Lock,
                containerColor = PrimaryBlue,
                onClick = onRequestSignIn,
                testTag = "guest_sign_in_cta",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun HomeDailyNutritionCard(
    consumedCalories: Int,
    targetCalories: Int,
    consumedProtein: Double,
    targetProtein: Int,
    consumedCarbs: Double,
    targetCarbs: Int,
    consumedFat: Double,
    targetFat: Int,
    todayMealsCount: Int,
    isGuest: Boolean,
    isArabic: Boolean,
    onOpenPerformance: () -> Unit
) {
    val glass = LocalGlassColors.current
    val remaining = (targetCalories - consumedCalories).coerceAtLeast(0)
    GlassCard(
        elevated = true,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_nutrition_overview_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "ملخص التغذية اليومي" else "Daily Nutrition Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isGuest) {
                        if (isArabic) "معاينة • سجّل دخولك لتتبع سعراتك" else "Preview • Sign in to track calories"
                    } else if (isArabic) {
                        "المتبقي $remaining سعرة • $todayMealsCount وجبات اليوم"
                    } else {
                        "$remaining kcal left • $todayMealsCount meals logged"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
            TextButton(onClick = onOpenPerformance) {
                Text(
                    text = if (isArabic) "التفاصيل" else "Analytics",
                    color = glass.accent,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedCalorieRing(
                consumed = consumedCalories,
                target = targetCalories,
                modifier = Modifier.size(134.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassMacroBar(
                    label = if (isArabic) "البروتين" else "Protein",
                    current = consumedProtein,
                    target = targetProtein,
                    unit = "g",
                    color = PrimaryBlue
                )
                GlassMacroBar(
                    label = if (isArabic) "الكربوهيدرات" else "Carbs",
                    current = consumedCarbs,
                    target = targetCarbs,
                    unit = "g",
                    color = SkyBlue
                )
                GlassMacroBar(
                    label = if (isArabic) "الدهون" else "Fat",
                    current = consumedFat,
                    target = targetFat,
                    unit = "g",
                    color = WarningAmber
                )
            }
        }
    }
}

@Composable
fun HomeTodaysMealsCard(
    todayMeals: List<MealEntry>,
    isGuest: Boolean,
    isArabic: Boolean,
    onLogMealClick: () -> Unit,
    onOpenPerformance: () -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_todays_meals_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isArabic) "وجبات اليوم (${todayMeals.size})" else "Today's Meals (${todayMeals.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(
                onClick = onLogMealClick,
                modifier = Modifier.testTag("home_log_meal_btn")
            ) {
                Text(
                    text = if (isArabic) "+ تسجيل وجبة" else "+ Log Meal",
                    color = glass.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (todayMeals.isEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isGuest) {
                    if (isArabic) "سجّل دخولك عبر Google لتسجيل وجباتك اليومية وتتبع الماكروز." else "Sign in with Google to log your daily meals and macros."
                } else if (isArabic) {
                    "لم تسجل وجبات اليوم بعد. اضغط «+ تسجيل وجبة» أو استخدم الماسح الغذائي."
                } else {
                    "No meals logged today yet. Tap \"+ Log Meal\" or use the Food Scanner."
                },
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        } else {
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                todayMeals.take(3).forEach { meal ->
                    val typeLabel = MealType.fromRaw(meal.mealType).let { if (isArabic) it.arLabel else it.enLabel }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.accentSoft.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${meal.title} • $typeLabel",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "P ${meal.proteinG.toInt()}g • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary
                            )
                        }
                        Text(
                            text = "${meal.calories} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (todayMeals.size > 3) {
                    TextButton(onClick = onOpenPerformance, modifier = Modifier.align(Alignment.End)) {
                        Text(
                            text = if (isArabic) "عرض الكل (${todayMeals.size})" else "View all (${todayMeals.size})",
                            color = glass.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHydrationCard(
    waterCups: Int,
    waterTarget: Int,
    isGuest: Boolean,
    isArabic: Boolean,
    onAdjustWater: (Int) -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hydration_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.LocalDrink, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isArabic) "الترطيب اليومي" else "Daily Hydration",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGuest) {
                            if (isArabic) "سجّل لتتبع $waterTarget أكواب يومياً" else "Sign in to track $waterTarget cups/day"
                        } else if (isArabic) {
                            "$waterCups / $waterTarget أكواب"
                        } else {
                            "$waterCups / $waterTarget cups"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.accent
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onAdjustWater(-1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(glass.glassSurfaceElevated)
                        .border(1.dp, glass.glassBorderBottom, CircleShape)
                        .testTag("home_water_minus_btn")
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = if (isArabic) "إنقاص كوب ماء" else "Decrease water", tint = glass.textPrimary)
                }
                IconButton(
                    onClick = { onAdjustWater(1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue)
                        .testTag("home_water_plus_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "إضافة كوب ماء" else "Add water cup", tint = PureWhite)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        GlassMacroBar(
            label = if (isArabic) "الهدف اليومي" else "Daily Goal",
            current = waterCups.toDouble(),
            target = waterTarget,
            unit = if (isArabic) " كوب" else " cups",
            color = PrimaryBlue
        )
    }
}

@Composable
fun HomeShortcutTile(
    item: HomeShortcutItem,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    GlassCard(
        elevated = true,
        cornerRadius = 20.dp,
        onClick = item.onClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
        modifier = modifier
            .height(102.dp)
            .minimumInteractiveComponentSize()
            .testTag(item.tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.accentTint.copy(alpha = if (glass.isDark) 0.18f else 0.14f))
                    .border(1.dp, item.accentTint.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = if (isArabic) item.titleAr else item.titleEn,
                    tint = if (glass.isDark) item.accentTint else PrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isArabic) item.titleAr else item.titleEn,
                style = MaterialTheme.typography.labelMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DiscoveryRecipeCard(
    recipe: DiscoveryRecipe,
    isArabic: Boolean,
    isSaved: Boolean,
    onViewDetails: () -> Unit,
    onSave: () -> Unit
) {
    val glass = LocalGlassColors.current
    GlassCard(
        onClick = onViewDetails,
        modifier = Modifier
            .width(244.dp)
            .testTag("home_recipe_card_${recipe.id}"),
        contentPadding = PaddingValues(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DeepNavy)
        ) {
            Image(
                painter = painterResource(id = recipe.imageResId),
                contentDescription = recipe.title(isArabic),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = DeepNavy.copy(alpha = 0.84f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${recipe.prepMinutes}m • ${if (isArabic) recipe.difficulty.arLabel else recipe.difficulty.enLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = recipe.title(isArabic),
            style = MaterialTheme.typography.titleSmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            minLines = 2
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${recipe.calories} kcal • P ${recipe.proteinG.toInt()}g",
            style = MaterialTheme.typography.labelMedium,
            color = glass.accent,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GlassOutlinedButton(
                text = if (isArabic) "التفاصيل" else "Details",
                onClick = onViewDetails,
                modifier = Modifier.weight(1f)
            )
            GlassActionButton(
                text = if (isSaved) (if (isArabic) "محفوظ" else "Saved") else (if (isArabic) "حفظ" else "Save"),
                icon = if (isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                containerColor = if (isSaved) SuccessGreen else PrimaryBlue,
                onClick = onSave,
                testTag = "home_save_recipe_${recipe.id}",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesCatalogModalSheet(
    recipes: List<DiscoveryRecipe>,
    savedTitleSet: Set<String>,
    isArabic: Boolean,
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    var selectedRegion by remember { mutableStateOf(RecipeCuisineRegion.ALL) }
    var selectedCategory by remember { mutableStateOf(FoodCategoryFilter.ALL) }
    val filteredRecipes = remember(recipes, selectedRegion, selectedCategory) {
        recipes.filter { rec ->
            (selectedRegion == RecipeCuisineRegion.ALL || rec.cuisineRegion == selectedRegion) &&
                (selectedCategory == FoodCategoryFilter.ALL || rec.category == selectedCategory)
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("home_recipes_catalog_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isArabic) "كتالوج الوصفات الصحية (${filteredRecipes.size})" else "Healthy Recipes Catalog (${filteredRecipes.size})",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RecipeCuisineRegion.entries.forEach { region ->
                    GlassChip(
                        label = if (isArabic) region.arLabel else region.enLabel,
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        modifier = Modifier.testTag("catalog_region_${region.name.lowercase()}")
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FoodCategoryFilter.entries.forEach { category ->
                    GlassChip(
                        label = if (isArabic) category.arLabel else category.enLabel,
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        modifier = Modifier.testTag("catalog_cat_${category.name.lowercase()}")
                    )
                }
            }
            filteredRecipes.forEach { rec ->
                val saved = rec.title(isArabic).lowercase() in savedTitleSet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glass.accentSoft.copy(alpha = 0.5f))
                        .clickable { onSelectRecipe(rec) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = rec.imageResId),
                        contentDescription = rec.title(isArabic),
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rec.title(isArabic),
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                        Text(
                            text = "${rec.calories} kcal • P ${rec.proteinG.toInt()}g • ${rec.cuisine(isArabic)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.accent
                        )
                    }
                    if (saved) {
                        Icon(Icons.Rounded.BookmarkAdded, contentDescription = null, tint = SuccessGreen)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedFavoritesModalSheet(
    savedRecipes: List<SavedRecipe>,
    isArabic: Boolean,
    isGuest: Boolean,
    onOpenFavoritesAnalysis: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSelectSavedRecipe: ((SavedRecipe) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("home_favorites_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isArabic) "مفضلاتي ووصفاتي" else "My Favorites & Saved Recipes",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            if (isGuest) {
                Text(
                    text = if (isArabic) "سجّل الدخول عبر Google لحفظ الوصفات ومزامنتها." else "Sign in with Google to save and sync your favorite recipes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
                GlassActionButton(
                    text = if (isArabic) "تسجيل الدخول عبر Google" else "Sign in with Google",
                    onClick = onRequestSignIn,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (savedRecipes.isEmpty()) {
                Text(
                    text = if (isArabic) "لا توجد وصفات محفوظة بعد. احفظ أي وصفة من الرئيسية أو من شيفو لتظهر هنا!" else "No saved recipes yet. Save any dish from Discovery or Shifo!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
            } else {
                savedRecipes.forEach { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(glass.accentSoft.copy(alpha = 0.45f))
                            .let { mod ->
                                if (onSelectSavedRecipe != null) {
                                    mod.clickable { onSelectSavedRecipe(rec) }
                                } else mod
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldPremium)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            Text("${rec.calories} kcal • P ${rec.proteinG.toInt()}g • ${rec.cuisine}", style = MaterialTheme.typography.labelSmall, color = glass.accent)
                        }
                    }
                }
            }
            GlassOutlinedButton(
                text = if (isArabic) "فتح تحليل تفضيلاتي" else "Open Preferences Analysis",
                icon = Icons.Rounded.AutoAwesome,
                onClick = onOpenFavoritesAnalysis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun HomeCurvedHeroFeaturedBanner(
    featuredRecipe: DiscoveryRecipe,
    isArabic: Boolean,
    onViewFeatured: () -> Unit,
    onOpenGlobalSearch: () -> Unit
) {
    val glass = LocalGlassColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp, topStart = 24.dp, topEnd = 24.dp))
                .background(NavyBlue)
                .clickable(onClick = onViewFeatured)
                .testTag("home_featured_hero_card")
        ) {
            Image(
                painter = painterResource(id = featuredRecipe.imageResId),
                contentDescription = featuredRecipe.title(isArabic),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to DeepNavy.copy(alpha = 0.35f),
                            0.55f to NavyBlue.copy(alpha = 0.72f),
                            1f to DeepNavy.copy(alpha = 0.92f)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isArabic) "وصفات صحية ولذيذة\nمخصصة لك" else "Healthy & Delicious\nRecipes For You",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2
                    )
                    Text(
                        text = "${featuredRecipe.title(isArabic)} • ${featuredRecipe.calories} kcal",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyBlue,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onViewFeatured,
                    shape = CircleShape,
                    color = PureWhite.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.6f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = if (isArabic) "عرض الوصفة" else "View Recipe",
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        // Overlapping Glass Search Pill matching Mockup #4
        Surface(
            onClick = onOpenGlobalSearch,
            shape = RoundedCornerShape(26.dp),
            color = glass.glassSurfaceElevated,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, glass.glassBorderTop),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .offset(y = (-22).dp)
                .minimumInteractiveComponentSize()
                .testTag("home_featured_search_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isArabic) "ابحث عن وصفة أو مكون..." else "Search for a recipe or ingredient...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun HomeTwoColumnSuggestionsSection(
    recipes: List<DiscoveryRecipe>,
    savedTitleSet: Set<String>,
    isArabic: Boolean,
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onSaveRecipe: (DiscoveryRecipe) -> Unit,
    onOpenAllRecipes: () -> Unit
) {
    val glass = LocalGlassColors.current
    val gridItems = recipes.take(4)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_suggestions_grid"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "اقتراحات لك" else "Suggestions For You",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onOpenAllRecipes) {
                Text(if (isArabic) "عرض الكل" else "View All", color = glass.accent, fontWeight = FontWeight.Bold)
            }
        }

        gridItems.chunked(2).forEach { rowRecipes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowRecipes.forEach { rec ->
                    val saved = rec.title(isArabic).lowercase() in savedTitleSet
                    val starRating = remember(rec.id) {
                        val score = (4.6 + (rec.id.hashCode().let { if (it < 0) -it else it } % 4) * 0.1)
                        String.format(java.util.Locale.US, "%.1f", score.coerceAtMost(4.9))
                    }
                    GlassCard(
                        elevated = true,
                        cornerRadius = 20.dp,
                        onClick = { onSelectRecipe(rec) },
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_suggestion_card_${rec.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(108.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                painter = painterResource(id = rec.imageResId),
                                contentDescription = rec.title(isArabic),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = { onSaveRecipe(rec) },
                                shape = CircleShape,
                                color = DeepNavy.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (saved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                                        contentDescription = if (isArabic) "حفظ" else "Save",
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = rec.title(isArabic),
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            minLines = 2
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldPremium, modifier = Modifier.size(14.dp))
                                Text(starRating, style = MaterialTheme.typography.labelMedium, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "${rec.calories} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (rowRecipes.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun HomeTrendingWeekSection(
    recipes: List<DiscoveryRecipe>,
    isArabic: Boolean,
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onOpenAllRecipes: () -> Unit
) {
    val glass = LocalGlassColors.current
    val trending = recipes.drop(2).ifEmpty { recipes }.take(5)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_trending_week_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "الأكثر رواجاً هذا الأسبوع" else "Trending This Week",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onOpenAllRecipes) {
                Text(if (isArabic) "عرض الكل" else "View All", color = glass.accent, fontWeight = FontWeight.Bold)
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(trending, key = { "trending_${it.id}" }) { rec ->
                GlassCard(
                    elevated = true,
                    cornerRadius = 18.dp,
                    onClick = { onSelectRecipe(rec) },
                    contentPadding = PaddingValues(10.dp),
                    modifier = Modifier.width(210.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = rec.imageResId),
                            contentDescription = rec.title(isArabic),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = rec.title(isArabic),
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rec.prepMinutes}m • ${rec.calories} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsBottomSheet(
    recipe: DiscoveryRecipe,
    userAllergies: List<String> = emptyList(),
    reviewsFlow: Flow<List<RecipeReview>> = flowOf(emptyList()),
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    isArabic: Boolean,
    isGuest: Boolean,
    isSaved: Boolean,
    onSave: () -> Unit,
    onLogAsMeal: () -> Unit,
    onStartCooking: (servings: Int) -> Unit = {},
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null,
    onSubmitReview: (rating: Int, comment: String) -> Unit = { _, _ -> },
    onOpenCuisine: ((GlobalCuisine) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    val matchedCuisine = remember(recipe.id, recipe.cuisineId, recipe.cuisineEn) {
        GlobalCuisinesCatalog.findByIdOrName(recipe.resolvedCuisineId().ifBlank { recipe.cuisineEn })
    }
    val context = LocalContext.current
    var servings by remember(recipe.id) { mutableIntStateOf(1) }
    var reviewRating by remember(recipe.id) { mutableIntStateOf(5) }
    var reviewComment by remember(recipe.id) { mutableStateOf("") }
    val reviews by reviewsFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(recipe.id) {
        if (!isGuest) {
            onLoadRecipeHelp(recipe)
        }
    }

    val hasAllergyConflict = remember(recipe.allergens, userAllergies) {
        NawashefFoodCatalog.isAllergyConflict(recipe.allergens, userAllergies)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("recipe_details_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = recipe.imageResId),
                    contentDescription = recipe.title(isArabic),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    onClick = {
                        val shareBody = buildString {
                            append(recipe.title(isArabic)).append("\n")
                            append("${recipe.calories * servings} kcal (${servings}x) • ")
                            append("P ${(recipe.proteinG * servings).roundToInt()}g\n\n")
                            append(if (isArabic) "المكونات:\n" else "Ingredients:\n")
                            recipe.ingredients(isArabic).forEach { append("• $it\n") }
                            append("\n").append(if (isArabic) "الخطوات:\n" else "Steps:\n")
                            recipe.steps(isArabic).forEachIndexed { idx, s -> append("${idx + 1}. $s\n") }
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, recipe.title(isArabic))
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                        }
                        context.startActivity(Intent.createChooser(intent, if (isArabic) "مشاركة الوصفة" else "Share Recipe"))
                    },
                    shape = CircleShape,
                    color = DeepNavy.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("recipe_share_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Share, contentDescription = if (isArabic) "مشاركة" else "Share", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Text(
                text = recipe.title(isArabic),
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            if (recipe.nativeName.isNotBlank()) {
                Text(
                    text = recipe.nativeName,
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textSecondary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${recipe.cuisine(isArabic)} • ${recipe.prepMinutes} ${if (isArabic) "دقيقة" else "min"} • ${if (isArabic) recipe.difficulty.arLabel else recipe.difficulty.enLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.accent,
                    modifier = Modifier.weight(1f)
                )
                if (matchedCuisine != null && onOpenCuisine != null) {
                    GlassChip(
                        label = "${matchedCuisine.flagEmoji} ${matchedCuisine.name(isArabic)}",
                        selected = true,
                        onClick = { onOpenCuisine(matchedCuisine) },
                        modifier = Modifier.testTag("recipe_open_cuisine_chip")
                    )
                }
            }

            if (hasAllergyConflict) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WarningAmber.copy(alpha = 0.16f))
                        .border(1.dp, WarningAmber.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                        .testTag("recipe_allergy_warning_banner")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarningAmber)
                        Text(
                            text = if (isArabic) {
                                "تنبيه حساسية: قد تحتوي هذه الوصفة على مكونات من حساسيتك (${recipe.allergens.joinToString("، ")})."
                            } else {
                                "Allergen Alert: May contain ingredients matching your allergies (${recipe.allergens.joinToString(", ")})."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textPrimary
                        )
                    }
                }
            }

            // Servings Multiplier 1x .. 4x
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "الحصص:" else "Servings:",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..4).forEach { mult ->
                        GlassChip(
                            label = "${mult}x",
                            selected = servings == mult,
                            onClick = { servings = mult },
                            modifier = Modifier.testTag("recipe_servings_${mult}x")
                        )
                    }
                }
            }

            Text(
                text = "${recipe.calories * servings} kcal • P ${(recipe.proteinG * servings).roundToInt()}g • C ${(recipe.carbsG * servings).roundToInt()}g • F ${(recipe.fatG * servings).roundToInt()}g • ${if (isArabic) "ألياف" else "Fiber"} ${(recipe.fiberG * servings).roundToInt()}g",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(recipe.summary(isArabic), style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)

            if (recipe.originHistory(isArabic).isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(glass.accentSoft.copy(alpha = 0.35f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = recipe.originHistory(isArabic),
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textPrimary
                    )
                }
            }

            if (recipe.tools(isArabic).isNotEmpty() || recipe.cookingMethods.isNotEmpty()) {
                val methodsLabel = recipe.cookingMethods.joinToString(" • ") { if (isArabic) it.arLabel else it.enLabel }
                val toolsLabel = recipe.tools(isArabic).joinToString("، ")
                Text(
                    text = buildString {
                        if (methodsLabel.isNotBlank()) append(if (isArabic) "طريقة الطهي: $methodsLabel" else "Method: $methodsLabel")
                        if (toolsLabel.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(if (isArabic) "الأدوات: $toolsLabel" else "Tools: $toolsLabel")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }

            Text(
                text = if (isArabic) "المكونات" else "Ingredients",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            recipe.ingredients(isArabic).forEach { ing ->
                val scaled = if (servings > 1) "• $ing (×$servings)" else "• $ing"
                Text(scaled, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
            }

            Text(
                text = if (isArabic) "طريقة التحضير" else "Preparation Steps",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            recipe.steps(isArabic).forEachIndexed { idx, stepText ->
                Text("${idx + 1}. $stepText", style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
            }

            if (recipe.substitutions(isArabic).isNotBlank() || recipe.veganOption(isArabic).isNotBlank() || recipe.glutenFreeOption(isArabic).isNotBlank()) {
                GlassCard(
                    elevated = false,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isArabic) "البدائل والخيارات الغذائية" else "Substitutions & Dietary Options",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold
                        )
                        if (recipe.substitutions(isArabic).isNotBlank()) {
                            Text("• ${recipe.substitutions(isArabic)}", style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                        }
                        if (recipe.veganOption(isArabic).isNotBlank()) {
                            Text(
                                text = (if (isArabic) "• الخيار النباتي: " else "• Vegan option: ") + recipe.veganOption(isArabic),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textPrimary
                            )
                        }
                        if (recipe.glutenFreeOption(isArabic).isNotBlank()) {
                            Text(
                                text = (if (isArabic) "• خالٍ من الغلوتين: " else "• Gluten-free: ") + recipe.glutenFreeOption(isArabic),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textPrimary
                            )
                        }
                    }
                }
            }

            // Provenance & Nutrition Reliability Note
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(glass.glassSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isArabic) {
                            "الموثوقية: ${recipe.reliabilityGrade.arLabel} (${recipe.verificationStatus.arLabel})"
                        } else {
                            "Reliability: ${recipe.reliabilityGrade.enLabel} (${recipe.verificationStatus.enLabel})"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${recipe.recipeSource} • ${recipe.nutritionSource}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }
            }

            // Shifo AI Live Cooking Assistance inside Recipe Details
            GlassCard(
                elevated = true,
                selectedGlow = true,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipe_shifo_help_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isArabic) "مساعدة شيفو في طبخ الوصفة" else "Shifo Cooking Help",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    when {
                        isGuest -> {
                            Text(
                                text = if (isArabic) {
                                    "سجّل الدخول ليمنحك شيفو نصائح الشيف الدقيقة وعلامات النضج والبدائل المناسبة لحساسيتك."
                                } else {
                                    "Sign in to unlock Shifo's live chef tips, doneness cues, and allergy-safe ingredient swaps."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                        recipeHelpState is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = glass.accent
                                )
                                Text(
                                    text = if (isArabic) "شيفو يجهز نصائح الطهي للوصفة..." else "Shifo is preparing chef cooking help...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                        recipeHelpState is UiState.Success -> {
                            val help = recipeHelpState.data
                            Text(
                                text = help.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            if (help.chefTips.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isArabic) "نصائح الشيف:" else "Chef Tips:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    help.chefTips.forEach { tip ->
                                        Text("• $tip", style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                                    }
                                }
                            }
                            if (help.timingCues.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isArabic) "علامات النضج والتوقيت:" else "Timing & Doneness Cues:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(help.timingCues, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                                }
                            }
                            if (help.smartSwaps.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (isArabic) "بدائل ذكية:" else "Smart Swaps:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    help.smartSwaps.forEach { swap ->
                                        Text("• $swap", style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                                    }
                                }
                            }
                        }
                        recipeHelpState is UiState.Error -> {
                            Text(
                                text = recipeHelpState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.error
                            )
                            GlassOutlinedButton(
                                text = if (isArabic) "إعادة المحاولة" else "Retry Help",
                                onClick = { onLoadRecipeHelp(recipe) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            Text(
                                text = if (isArabic) "احصل على نصائح شيفو الفورية لطبخ هذا الطبق بإتقان." else "Get instant chef tips and swaps from Shifo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                            GlassOutlinedButton(
                                text = if (isArabic) "عرض نصائح شيفو" else "Load Shifo Tips",
                                onClick = { onLoadRecipeHelp(recipe) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    if (onAskShifoAboutRecipe != null) {
                        GlassActionButton(
                            text = if (isArabic) "اسأل شيفو عن طبخ هذه الوصفة" else "Ask Shifo About This Recipe",
                            icon = Icons.Rounded.AutoAwesome,
                            containerColor = PrimaryBlue,
                            onClick = { onAskShifoAboutRecipe(recipe) },
                            testTag = "recipe_ask_shifo_btn",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            GlassActionButton(
                text = if (isArabic) "بدء الطهي التفاعلي" else "Start Interactive Cooking",
                icon = Icons.Rounded.PlayArrow,
                containerColor = NavyBlue,
                onClick = { onStartCooking(servings) },
                testTag = "recipe_start_cooking_button",
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassOutlinedButton(
                    text = if (isGuest) (if (isArabic) "سجل للحفظ" else "Sign in to Save") else if (isSaved) (if (isArabic) "محفوظة" else "Saved") else (if (isArabic) "حفظ الوصفة" else "Save Recipe"),
                    icon = Icons.Rounded.BookmarkAdd,
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                )
                GlassActionButton(
                    text = if (isGuest) (if (isArabic) "سجل للتسجيل" else "Sign in") else (if (isArabic) "تسجيل كوجبة" else "Log as Meal"),
                    icon = Icons.Rounded.Restaurant,
                    onClick = onLogAsMeal,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.5f))

            // Real Firestore Recipe Ratings & Comments
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val avgText = if (reviews.isNotEmpty()) {
                    val avg = reviews.map { it.rating }.average()
                    String.format(java.util.Locale.US, "%.1f (%d)", avg, reviews.size)
                } else {
                    if (isArabic) "لا توجد تقييمات بعد" else "No reviews yet"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "التقييمات والتعليقات" else "Ratings & Reviews",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = avgText,
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldPremium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isGuest) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(
                                onClick = { reviewRating = star },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (star <= reviewRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$star stars",
                                    tint = GoldPremium
                                )
                            }
                        }
                    }
                    GlassTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = if (isArabic) "أضف رأيك في الوصفة..." else "Share your review...",
                        testTag = "recipe_review_input"
                    )
                    GlassOutlinedButton(
                        text = if (isArabic) "إرسال التقييم" else "Submit Review",
                        onClick = {
                            if (reviewComment.isNotBlank()) {
                                onSubmitReview(reviewRating, reviewComment.trim())
                                reviewComment = ""
                            }
                        },
                        testTag = "recipe_submit_review_btn",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                reviews.take(5).forEach { rev ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.accentSoft.copy(alpha = 0.4f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rev.authorName.ifBlank { "Member" }, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            Text("★ ${rev.rating}/5", style = MaterialTheme.typography.labelMedium, color = GoldPremium)
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AddManualMealDialog(
    isArabic: Boolean,
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onDismiss: () -> Unit,
    onConfirm: (String, MealType, String, Int, Double, Double, Double) -> Unit
) {
    val glass = LocalGlassColors.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf(if (isArabic) "حصة واحدة" else "1 serving") }
    var caloriesText by remember { mutableStateOf(if (onAutoEstimateMeal != null) "" else "400") }
    var proteinText by remember { mutableStateOf(if (onAutoEstimateMeal != null) "" else "25") }
    var carbsText by remember { mutableStateOf(if (onAutoEstimateMeal != null) "" else "40") }
    var fatText by remember { mutableStateOf(if (onAutoEstimateMeal != null) "" else "14") }
    var selectedType by remember { mutableStateOf(MealType.LUNCH) }
    var userEditedMacros by remember { mutableStateOf(false) }
    var isEstimating by remember { mutableStateOf(false) }
    var aiEstimate by remember { mutableStateOf<ManualMealEstimate?>(null) }
    var aiError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(title, serving, selectedType) {
        if (onAutoEstimateMeal == null) return@LaunchedEffect
        val trimmed = title.trim()
        if (trimmed.length < 3 || userEditedMacros) return@LaunchedEffect
        delay(650)
        isEstimating = true
        aiError = null
        onAutoEstimateMeal(trimmed, serving, selectedType).fold(
            onSuccess = { est ->
                isEstimating = false
                aiEstimate = est
                if (!userEditedMacros) {
                    caloriesText = est.calories.toString()
                    proteinText = est.proteinG.toInt().toString()
                    carbsText = est.carbsG.toInt().toString()
                    fatText = est.fatG.toInt().toString()
                }
            },
            onFailure = { err ->
                isEstimating = false
                aiError = err.localizedMessage
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "إضافة وجبة" else "Log Meal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isBlank()) {
                            aiEstimate = null
                            userEditedMacros = false
                        }
                    },
                    label = if (isArabic) "اسم الوجبة (يُحلل تلقائياً)" else "Meal name (auto-analyzed)",
                    testTag = "manual_meal_title_input"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MealType.entries) { type ->
                        GlassChip(
                            label = if (isArabic) type.arLabel else type.enLabel,
                            selected = selectedType == type,
                            onClick = { selectedType = type }
                        )
                    }
                }
                GlassTextField(
                    value = serving,
                    onValueChange = { serving = it },
                    label = if (isArabic) "الحصة" else "Serving size"
                )

                if (onAutoEstimateMeal != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.accentSoft.copy(alpha = if (glass.isDark) 0.45f else 0.75f))
                            .border(1.dp, SkyBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(8.dp)
                            .testTag("manual_meal_ai_status"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isEstimating) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = glass.accent)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.accent, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = when {
                                        isEstimating -> if (isArabic) "جارٍ التحليل التلقائي..." else "Estimating with AI..."
                                        aiEstimate != null -> if (isArabic) "تم التقدير تلقائياً بـ Gemini" else "Auto-estimated with Gemini"
                                        !aiError.isNullOrBlank() -> aiError!!
                                        else -> if (isArabic) "تحليل تلقائي عند كتابة اسم الوجبة" else "Auto-analyzes when meal is typed"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (!aiError.isNullOrBlank() && aiEstimate == null) glass.error else glass.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (title.trim().length >= 2 && !isEstimating) {
                                TextButton(
                                    onClick = {
                                        val clean = title.trim()
                                        userEditedMacros = false
                                        scope.launch {
                                            isEstimating = true
                                            aiError = null
                                            onAutoEstimateMeal(clean, serving, selectedType).fold(
                                                onSuccess = { est ->
                                                    isEstimating = false
                                                    aiEstimate = est
                                                    caloriesText = est.calories.toString()
                                                    proteinText = est.proteinG.toInt().toString()
                                                    carbsText = est.carbsG.toInt().toString()
                                                    fatText = est.fatG.toInt().toString()
                                                },
                                                onFailure = { err ->
                                                    isEstimating = false
                                                    aiError = err.localizedMessage
                                                }
                                            )
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("manual_meal_ai_estimate_btn")
                                ) {
                                    Text(if (isArabic) "تحليل" else "Analyze", color = glass.accent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        aiEstimate?.let { est ->
                            if (est.nutritionTip.isNotBlank()) {
                                Text(est.nutritionTip, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                            }
                            if (est.allergenWarnings.isNotEmpty()) {
                                Text(
                                    text = if (isArabic) "تحذير حساسية: ${est.allergenWarnings.joinToString("، ")}"
                                    else "Allergen warning: ${est.allergenWarnings.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarningAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextField(
                        value = caloriesText,
                        onValueChange = {
                            caloriesText = NawashefHelpers.sanitizeIntegerInput(it, 5)
                            userEditedMacros = true
                        },
                        label = if (isArabic) "سعرات" else "kcal",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        testTag = "manual_meal_calories_input",
                        modifier = Modifier.weight(1f)
                    )
                    GlassTextField(
                        value = proteinText,
                        onValueChange = {
                            proteinText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                            userEditedMacros = true
                        },
                        label = if (isArabic) "بروتين" else "Protein",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        testTag = "manual_meal_protein_input",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextField(
                        value = carbsText,
                        onValueChange = {
                            carbsText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                            userEditedMacros = true
                        },
                        label = if (isArabic) "كارب" else "Carbs",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1f)
                    )
                    GlassTextField(
                        value = fatText,
                        onValueChange = {
                            fatText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                            userEditedMacros = true
                        },
                        label = if (isArabic) "دهون" else "Fat",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cal = NawashefHelpers.parseNormalizedInt(caloriesText) ?: 0
                    val pro = NawashefHelpers.parseNormalizedDouble(proteinText) ?: 0.0
                    val carbs = NawashefHelpers.parseNormalizedDouble(carbsText) ?: 0.0
                    val fat = NawashefHelpers.parseNormalizedDouble(fatText) ?: 0.0
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), selectedType, serving.ifBlank { "1 serving" }, cal, pro, carbs, fat)
                    }
                },
                modifier = Modifier.testTag("manual_meal_save_button")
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
fun HomeWorldCuisinesSection(
    account: UserAccount?,
    isArabic: Boolean,
    onSelectCuisine: (GlobalCuisine) -> Unit
) {
    val glass = LocalGlassColors.current
    var selectedRegion by remember { mutableStateOf<WorldRegion?>(null) }

    val coverageList = remember(account, selectedRegion) {
        val cuisines = GlobalCuisinesCatalog.cuisinesByRegion(selectedRegion)
        GlobalRecipeSearchEngine.computeCuisineCoverage(cuisines, NawashefDiscoveryCatalog.allRecipes)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_world_cuisines_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isArabic) "مكتبة مطابخ العالم (${GlobalCuisinesCatalog.allCuisines.size})" else "Global World Cuisines (${GlobalCuisinesCatalog.allCuisines.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) "استكشف أطباق الدول الآمنة لحساسيتك" else "Explore allergy-safe dishes across world regions",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.textSecondary
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                GlassChip(
                    label = if (isArabic) "🌐 الكل" else "🌐 All",
                    selected = selectedRegion == null,
                    onClick = { selectedRegion = null },
                    modifier = Modifier.testTag("world_region_all")
                )
            }
            items(WorldRegion.entries.filter { it != WorldRegion.OTHER }) { region ->
                GlassChip(
                    label = "${region.emoji} ${if (isArabic) region.arLabel else region.enLabel}",
                    selected = selectedRegion == region,
                    onClick = { selectedRegion = region },
                    modifier = Modifier.testTag("world_region_${region.name.lowercase()}")
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(coverageList, key = { it.cuisine.id }) { item ->
                val cuisine = item.cuisine
                GlassCard(
                    elevated = true,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .width(164.dp)
                        .clickable { onSelectCuisine(cuisine) }
                        .testTag("world_cuisine_card_${cuisine.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(cuisine.flagEmoji, fontSize = 26.sp)
                            Text(
                                text = "${item.recipeCount} ${if (isArabic) "وصفة" else "dishes"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = cuisine.name(isArabic),
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = cuisine.overview(isArabic),
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
