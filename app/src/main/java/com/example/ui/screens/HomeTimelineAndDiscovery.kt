package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CommunityPost
import com.example.data.model.DiscoverGoalFilter
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.FoodIngredientCategory
import com.example.data.model.FoodIngredientItem
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefFoodCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeCuisineRegion
import com.example.data.model.UserAccount
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DailyMealTimelineSection(
    todayMeals: List<MealEntry>,
    isGuest: Boolean,
    isArabic: Boolean,
    onAddMealForSlot: (MealType) -> Unit,
    onEditMeal: (MealEntry) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onScanMeal: () -> Unit
) {
    val glass = LocalGlassColors.current
    val timeFormatter = remember(isArabic) {
        SimpleDateFormat("HH:mm", if (isArabic) Locale("ar") else Locale.US)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_meal_timeline"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isArabic) "الخط الزمني لوجبات اليوم" else "Daily Meal Timeline",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) "فطور • غداء • عشاء • سناك" else "Breakfast • Lunch • Dinner • Snacks",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
            TextButton(
                onClick = { onAddMealForSlot(MealType.LUNCH) },
                modifier = Modifier.testTag("timeline_quick_add_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isArabic) "إضافة وجبة" else "Add Meal", color = glass.accent, fontWeight = FontWeight.Bold)
            }
        }

        if (todayMeals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(glass.glassSurface)
                    .padding(18.dp)
                    .testTag("home_timeline_empty_state"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isGuest) {
                        if (isArabic) "سجّل الدخول لتسجيل وجباتك اليومية وتنظيمها زمنياً."
                        else "Sign in with Google to organize Breakfast, Lunch, Dinner & Snacks on your timeline."
                    } else if (isArabic) {
                        "لا توجد وجبات مسجلة اليوم بعد. ابدأ بتصوير وجبتك أو تسجيل أول وجبة."
                    } else {
                        "No meals logged today yet. Snap your plate or log your first meal to build today's timeline."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassActionButton(
                        text = if (isArabic) "تسجيل أول وجبة" else "Log First Meal",
                        icon = Icons.Rounded.Restaurant,
                        onClick = { onAddMealForSlot(MealType.BREAKFAST) },
                        modifier = Modifier.weight(1f),
                        testTag = "timeline_empty_add_btn"
                    )
                    GlassOutlinedButton(
                        text = if (isArabic) "مسح بالكاميرا" else "Scan Plate",
                        onClick = onScanMeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            MealType.entries.forEach { slot ->
                val slotMeals = todayMeals.filter { MealType.fromRaw(it.mealType) == slot }
                val slotTotalKcal = slotMeals.sumOf { it.calories }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timeline_slot_${slot.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (slotMeals.isNotEmpty()) SuccessGreen else glass.glassBorderBottom)
                            )
                            Text(
                                text = if (isArabic) slot.arLabel else slot.enLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (slotTotalKcal > 0) {
                                Text(
                                    text = "$slotTotalKcal kcal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        TextButton(
                            onClick = { onAddMealForSlot(slot) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("timeline_add_${slot.name.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = glass.accent, modifier = Modifier.size(16.dp))
                            Text(if (isArabic) "أضف" else "Add", color = glass.accent, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (slotMeals.isEmpty()) {
                        Text(
                            text = if (isArabic) "لم يُسجل شيء لهذه الفترة بعد" else "Nothing logged for ${slot.enLabel} yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                            modifier = Modifier.padding(start = 18.dp)
                        )
                    } else {
                        slotMeals.forEach { meal ->
                            val thumbRes = remember(meal.title, meal.mealType) {
                                NawashefFoodCatalog.thumbnailForMeal(meal)
                            }
                            val formattedTime = remember(meal.createdAt) {
                                meal.createdAt?.toDate()?.let { timeFormatter.format(it) }
                                    ?: if (isArabic) "مسجل" else "Logged"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(glass.glassSurfaceElevated)
                                    .padding(10.dp)
                                    .testTag("timeline_meal_item_${meal.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = thumbRes),
                                    contentDescription = meal.title,
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(12.dp))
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
                                        text = "$formattedTime • ${meal.servingSize} • ${meal.calories} kcal",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = glass.accent
                                    )
                                    Text(
                                        text = "P ${meal.proteinG.toInt()}g • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onEditMeal(meal) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("meal_edit_${meal.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = if (isArabic) "تعديل الوجبة" else "Edit meal", tint = glass.accent, modifier = Modifier.size(19.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteMeal(meal.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("meal_delete_${meal.id}")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = if (isArabic) "حذف الوجبة" else "Delete meal", tint = glass.error, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.35f), thickness = 0.6.dp)
                }
            }
        }
    }
}

/**
 * Reference Section 4: "اقتراح اليوم" / "Today's Pick"
 * Horizontal frosted glass recipe spotlight with gradient-blended dish photography.
 */
@Composable
fun TodayPickHorizontalCard(
    recipeOfDay: DiscoveryRecipe,
    isArabic: Boolean,
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onLogRecipe: (DiscoveryRecipe) -> Unit
) {
    val glass = LocalGlassColors.current
    val layoutDirection = LocalLayoutDirection.current
    val shape = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isArabic) "اقتراح اليوم" else "Today's Pick",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(shape)
                .background(glass.glassSurfaceElevated)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                    shape = shape
                )
                .clickable { onSelectRecipe(recipeOfDay) }
                .testTag("home_recipe_of_day_card")
        ) {
            // Dish photograph on the End side (Left in RTL, Right in LTR)
            Image(
                painter = painterResource(id = recipeOfDay.imageResId),
                contentDescription = recipeOfDay.title(isArabic),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.56f)
                    .fillMaxHeight(),
                contentScale = ContentScale.Crop
            )

            // Smooth horizontal editorial fade from text side into the food photograph
            val fadeStartColor = glass.glassSurfaceElevated
            val fadeColors = if (layoutDirection == LayoutDirection.Rtl) {
                listOf(
                    Color.Transparent,
                    fadeStartColor.copy(alpha = 0.65f),
                    fadeStartColor.copy(alpha = 0.96f),
                    fadeStartColor
                )
            } else {
                listOf(
                    fadeStartColor,
                    fadeStartColor.copy(alpha = 0.96f),
                    fadeStartColor.copy(alpha = 0.65f),
                    Color.Transparent
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(fadeColors))
            )

            // Subtle leaf watermark behind text
            Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = SuccessGreen.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
                    .size(44.dp)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.64f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = recipeOfDay.title(isArabic),
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isArabic) {
                            "${recipeOfDay.calories} سعرة • ${recipeOfDay.proteinG.toInt()} غ بروتين"
                        } else {
                            "${recipeOfDay.calories} kcal • ${recipeOfDay.proteinG.toInt()}g protein"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textSecondary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { onSelectRecipe(recipeOfDay) },
                        shape = RoundedCornerShape(50),
                        color = PrimaryBlue.copy(alpha = if (glass.isDark) 0.42f else 0.14f),
                        border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("recipe_of_day_details_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (isArabic) "التفاصيل" else "Details",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = { onLogRecipe(recipeOfDay) },
                        shape = RoundedCornerShape(50),
                        color = PrimaryBlue,
                        modifier = Modifier.testTag("recipe_of_day_log_btn")
                    ) {
                        Text(
                            text = if (isArabic) "+ تسجيل" else "+ Log",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialRecipeDiscoverySection(
    account: UserAccount?,
    recipes: List<DiscoveryRecipe>,
    recipeOfDay: DiscoveryRecipe,
    savedTitleSet: Set<String>,
    selectedGoalFilter: DiscoverGoalFilter,
    selectedCategoryFilter: FoodCategoryFilter,
    selectedCuisineRegion: RecipeCuisineRegion = RecipeCuisineRegion.ALL,
    isArabic: Boolean,
    isGuest: Boolean,
    onGoalFilterChange: (DiscoverGoalFilter) -> Unit,
    onCategoryFilterChange: (FoodCategoryFilter) -> Unit,
    onCuisineRegionChange: (RecipeCuisineRegion) -> Unit = {},
    onSelectRecipe: (DiscoveryRecipe) -> Unit,
    onSaveRecipe: (DiscoveryRecipe) -> Unit,
    onLogRecipe: (DiscoveryRecipe) -> Unit,
    onOpenAllRecipes: () -> Unit
) {
    val glass = LocalGlassColors.current
    val allergies = account?.allergies.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_recipe_discovery"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "وصفات مختارة لك" else "Curated Recipes For You",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (allergies.isEmpty()) {
                        if (isArabic) "مفلترة حسب هدفك وتفضيلاتك" else "Filtered to match your goals & taste"
                    } else if (isArabic) {
                        "خالية تلقائياً من: ${allergies.joinToString("، ")}"
                    } else {
                        "Safely excludes: ${allergies.joinToString(", ")}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Medium
                )
            }
            TextButton(onClick = onOpenAllRecipes) {
                Text(if (isArabic) "الكل" else "All", color = glass.accent, fontWeight = FontWeight.Bold)
            }
        }

        // Eastern / Western / All Cuisine Region Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecipeCuisineRegion.entries.forEach { region ->
                GlassChip(
                    label = if (isArabic) region.arLabel else region.enLabel,
                    selected = selectedCuisineRegion == region,
                    onClick = { onCuisineRegionChange(region) },
                    modifier = Modifier.testTag("recipe_region_${region.name.lowercase()}")
                )
            }
        }

        // Goal & Meal Category Filter Pills (All 6 Food Categories)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                listOf(
                    DiscoverGoalFilter.ALL,
                    DiscoverGoalFilter.HIGH_PROTEIN,
                    DiscoverGoalFilter.LOSE_WEIGHT,
                    DiscoverGoalFilter.QUICK_HEALTHY
                )
            ) { goalItem ->
                GlassChip(
                    label = if (isArabic) goalItem.arLabel else goalItem.enLabel,
                    selected = selectedGoalFilter == goalItem,
                    onClick = { onGoalFilterChange(goalItem) }
                )
            }
            items(
                listOf(
                    FoodCategoryFilter.BREAKFAST,
                    FoodCategoryFilter.LUNCH,
                    FoodCategoryFilter.DINNER,
                    FoodCategoryFilter.DESSERTS,
                    FoodCategoryFilter.DRINKS,
                    FoodCategoryFilter.SNACKS
                )
            ) { catItem ->
                GlassChip(
                    label = if (isArabic) catItem.arLabel else catItem.enLabel,
                    selected = selectedCategoryFilter == catItem,
                    onClick = {
                        onCategoryFilterChange(if (selectedCategoryFilter == catItem) FoodCategoryFilter.ALL else catItem)
                    },
                    modifier = Modifier.testTag("recipe_cat_${catItem.name.lowercase()}")
                )
            }
        }

        if (recipes.isEmpty()) {
            Text(
                text = if (isArabic) "لا توجد وصفات مطابقة لهذا التصفية مع استبعاد مسببات الحساسية." else "No recipes match that filter after applying your allergy protections.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(recipes, key = { it.id }) { recipe ->
                    val isSaved = recipe.title(isArabic).lowercase() in savedTitleSet
                    Column(
                        modifier = Modifier
                            .width(248.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(glass.glassSurfaceElevated)
                            .clickable { onSelectRecipe(recipe) }
                            .testTag("editorial_recipe_card_${recipe.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                        ) {
                            Image(
                                painter = painterResource(id = recipe.imageResId),
                                contentDescription = recipe.title(isArabic),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                onClick = onSaveRecipe.let { fn -> { fn(recipe) } },
                                shape = CircleShape,
                                color = DeepNavy.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                                        contentDescription = if (isArabic) "حفظ" else "Save",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = recipe.title(isArabic),
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = glass.accent, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${recipe.prepMinutes}m • ${recipe.calories} kcal • ${recipe.proteinG.toInt()}g P",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodIngredientDiscoverySection(
    account: UserAccount?,
    isArabic: Boolean,
    onSelectIngredient: (FoodIngredientItem) -> Unit
) {
    val glass = LocalGlassColors.current
    val allergies = account?.allergies.orEmpty()
    var selectedCat by remember { mutableStateOf(FoodIngredientCategory.ALL) }

    val itemsList = remember(selectedCat, allergies) {
        NawashefFoodCatalog.ingredients
            .filterNot { it.allergenTag != null && NawashefFoodCatalog.isAllergyConflict(listOf(it.allergenTag), allergies) }
            .filter { selectedCat == FoodIngredientCategory.ALL || it.category == selectedCat }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_food_discovery"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (isArabic) "اكتشف الأطعمة والمكونات" else "Smart Food & Ingredient Explorer",
            style = MaterialTheme.typography.titleLarge,
            color = glass.textPrimary,
            fontWeight = FontWeight.Bold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FoodIngredientCategory.entries) { cat ->
                GlassChip(
                    label = if (isArabic) cat.arLabel else cat.enLabel,
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat }
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(itemsList, key = { it.id }) { food ->
                Column(
                    modifier = Modifier
                        .width(176.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(glass.glassSurfaceElevated)
                        .clickable { onSelectIngredient(food) }
                        .testTag("food_explorer_item_${food.id}")
                ) {
                    Image(
                        painter = painterResource(id = food.imageResId),
                        contentDescription = food.name(isArabic),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = food.name(isArabic),
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${food.calories} kcal • ${food.highlight(isArabic)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = food.serving(isArabic),
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditorialInsightsSection(
    account: UserAccount?,
    todayMeals: List<MealEntry>,
    allMeals: List<MealEntry>,
    consumedCalories: Int,
    targetCalories: Int,
    consumedProtein: Double,
    targetProtein: Int,
    waterCups: Int,
    waterTarget: Int,
    isArabic: Boolean,
    onOpenFavoritesAnalysis: () -> Unit
) {
    val glass = LocalGlassColors.current
    val goal = NutritionGoal.fromRaw(account?.nutritionGoal)

    val proteinLeft = (targetProtein - consumedProtein.toInt()).coerceAtLeast(0)
    val missingSlots = remember(todayMeals) {
        val loggedTypes = todayMeals.map { MealType.fromRaw(it.mealType) }.toSet()
        MealType.entries.filter { it != MealType.SNACK && it !in loggedTypes }
    }

    val insightsList = remember(
        todayMeals.size,
        allMeals.size,
        consumedCalories,
        targetCalories,
        proteinLeft,
        waterCups,
        waterTarget,
        missingSlots,
        goal,
        isArabic
    ) {
        val list = mutableListOf<Pair<String, String>>()
        if (todayMeals.isEmpty()) {
            list += (if (isArabic) "بداية اليوم" else "Recorded Intake") to (
                if (isArabic) "لا توجد وجبات مسجلة اليوم بعد؛ ابدأ بوجبة متوازنة ليتم حساب تقدمك الفعلي."
                else "No meals logged yet today; add your first meal to unlock live calorie & macro coaching."
                )
        } else {
            if (proteinLeft > 15) {
                list += (if (isArabic) "توازن البروتين" else "Protein Pacing") to (
                    if (isArabic) "متبقي $proteinLeft غ بروتين لهدف اليوم (${targetProtein} غ)."
                    else "${proteinLeft}g protein remaining to reach your ${targetProtein}g daily goal."
                    )
            } else {
                list += (if (isArabic) "توازن البروتين" else "Protein Target") to (
                    if (isArabic) "ممتاز! غطيت هدف البروتين اليومي بشكل رائع."
                    else "Strong protein progress — right near today's target!"
                    )
            }
            if (missingSlots.isNotEmpty()) {
                val nextSlotLabel = if (isArabic) missingSlots.first().arLabel else missingSlots.first().enLabel
                list += (if (isArabic) "الوجبة القادمة" else "Next Meal Slot") to (
                    if (isArabic) "لم تُسجل وجبة $nextSlotLabel بعد — اختر وصفة متوازنة من المقترحات."
                    else "$nextSlotLabel isn't logged yet — pick a profile-safe dish above."
                    )
            }
        }
        if (waterCups < waterTarget) {
            list += (if (isArabic) "تذكير الترطيب" else "Hydration Guidance") to (
                if (isArabic) "تحتاج ${(waterTarget - waterCups)} أكواب إضافية لإتمام هدف الماء ($waterTarget أكواب)."
                else "${waterTarget - waterCups} cup(s) left to hit today's $waterTarget-cup water goal."
                )
        }
        list += (if (isArabic) "ملخص التقدير" else "Nutrition Note") to NawashefHelpers.tipOfTheDay(account, isArabic)
        list
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(glass.accentSoft.copy(alpha = if (glass.isDark) 0.4f else 0.7f))
            .padding(16.dp)
            .testTag("home_tip_of_day_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = GoldPremium, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "رؤى غذائية ذكية" else "Personalized Nutrition Insights",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (isArabic) "التحليل ←" else "Analysis →",
                style = MaterialTheme.typography.labelLarge,
                color = glass.accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onOpenFavoritesAnalysis)
            )
        }

        insightsList.forEach { (label, body) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = glass.accent, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
fun EditorialCommunityPreviewSection(
    communityPosts: List<CommunityPost>,
    publicProfiles: List<PublicProfile>,
    isGuest: Boolean,
    isArabic: Boolean,
    onOpenCommunity: () -> Unit
) {
    val glass = LocalGlassColors.current
    val profileMap = remember(publicProfiles) { publicProfiles.associateBy { it.userId } }
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_community_preview_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
                Text(
                    text = if (isArabic) "من مجتمع nawachif" else "From nawachif Community",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onOpenCommunity) {
                Text(if (isArabic) "استكشف" else "Explore", color = glass.accent, fontWeight = FontWeight.Bold)
            }
        }

        if (communityPosts.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(glass.glassSurfaceElevated)
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                        cardShape
                    )
                    .clickable(onClick = onOpenCommunity)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(glass.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = glass.accent, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isArabic) "مجتمع nawachif الصحي" else "nawachif Healthy Community",
                        style = MaterialTheme.typography.titleSmall,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGuest) {
                            if (isArabic) "انضم عبر Google لمشاهدة تجارب الأعضاء ومشاركة وجباتك."
                            else "Sign in with Google to follow members and share healthy plates."
                        } else if (isArabic) {
                            "لا توجد منشورات جديدة بعد — شارك وجبتك الأولى في المجتمع!"
                        } else {
                            "No community highlights yet — share your first healthy plate!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = glass.accent
                )
            }
        } else {
            val leadPost = communityPosts.first()
            val authorProfile = profileMap[leadPost.authorId]
            val isVerified = authorProfile?.subscriptionTier in listOf("MONTHLY", "YEARLY")
            val avatarUrl = leadPost.authorAvatarUrl.ifBlank { authorProfile?.avatarUrl.orEmpty() }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(glass.glassSurfaceElevated)
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                        cardShape
                    )
                    .clickable(onClick = onOpenCommunity)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(glass.accentSoft)
                                .border(1.dp, glass.glassBorderTop, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = avatarUrl,
                                    contentDescription = leadPost.authorName,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent, modifier = Modifier.size(19.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = leadPost.authorName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isVerified) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = SkyBlue, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = if (leadPost.likesCount > 0) "${leadPost.likesCount} ❤ • ${leadPost.commentsCount} 💬"
                                else if (isArabic) "مشاركة جديدة" else "Recent post",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = leadPost.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = glass.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (leadPost.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = leadPost.imageUrl,
                        contentDescription = leadPost.content,
                        modifier = Modifier
                            .width(106.dp)
                            .height(82.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodIngredientDetailSheet(
    item: FoodIngredientItem,
    userAllergies: List<String>,
    isArabic: Boolean,
    isGuest: Boolean,
    onLogFood: (FoodIngredientItem) -> Unit,
    onOpenRecipe: (DiscoveryRecipe) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    val relatedRecipes = remember(item.relatedRecipeIds, userAllergies) {
        NawashefDiscoveryCatalog.allRecipes
            .filter { it.id in item.relatedRecipeIds }
            .filterNot { NawashefFoodCatalog.isAllergyConflict(it.allergens, userAllergies) }
    }
    val hasAllergyWarning = item.allergenTag != null &&
        NawashefFoodCatalog.isAllergyConflict(listOf(item.allergenTag), userAllergies)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("food_ingredient_detail_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = item.imageResId),
                contentDescription = item.name(isArabic),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
            Text(
                text = item.name(isArabic),
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${item.serving(isArabic)} • ${item.calories} kcal • P ${item.proteinG}g • C ${item.carbsG}g • F ${item.fatG}g • Fiber ${item.fiberG}g",
                style = MaterialTheme.typography.labelLarge,
                color = glass.accent
            )

            if (hasAllergyWarning) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(glass.error.copy(alpha = 0.14f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = glass.error)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تنبيه: يطابق حساسية مسجلة في ملفك" else "Alert: Matches a registered allergy",
                        color = glass.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = if (isArabic) "الفوائد الغذائية" else "Nutritional Benefits",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            item.benefits(isArabic).forEach { b ->
                Text("• $b", style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
            }

            if (relatedRecipes.isNotEmpty()) {
                Text(
                    text = if (isArabic) "وصفات تحتوي على هذا المكون" else "Recipes Using This Ingredient",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                relatedRecipes.forEach { rec ->
                    Surface(
                        onClick = { onOpenRecipe(rec) },
                        shape = RoundedCornerShape(14.dp),
                        color = glass.accentSoft.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rec.title(isArabic), style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${rec.calories} kcal", style = MaterialTheme.typography.labelMedium, color = glass.accent)
                        }
                    }
                }
            }

            GlassActionButton(
                text = if (isGuest) (if (isArabic) "سجل الدخول للتسجيل" else "Sign in to Log")
                else if (isArabic) "إضافة لوجبات اليوم" else "Log This Food",
                icon = Icons.Rounded.Restaurant,
                onClick = {
                    onLogFood(item)
                    onDismiss()
                },
                testTag = "log_food_ing_btn",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditMealDialog(
    initialMeal: MealEntry?,
    defaultSlot: MealType,
    isArabic: Boolean,
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onDismiss: () -> Unit,
    onSave: (String, MealType, String, Int, Double, Double, Double) -> Unit
) {
    val glass = LocalGlassColors.current
    val scope = rememberCoroutineScope()
    val isEdit = initialMeal != null
    var title by remember(initialMeal) { mutableStateOf(initialMeal?.title.orEmpty()) }
    var serving by remember(initialMeal) {
        mutableStateOf(initialMeal?.servingSize?.ifBlank { null } ?: if (isArabic) "حصة واحدة" else "1 serving")
    }
    var caloriesText by remember(initialMeal) { mutableStateOf(initialMeal?.calories?.toString().orEmpty()) }
    var proteinText by remember(initialMeal) { mutableStateOf(initialMeal?.proteinG?.toInt()?.toString().orEmpty()) }
    var carbsText by remember(initialMeal) { mutableStateOf(initialMeal?.carbsG?.toInt()?.toString().orEmpty()) }
    var fatText by remember(initialMeal) { mutableStateOf(initialMeal?.fatG?.toInt()?.toString().orEmpty()) }
    var selectedType by remember(initialMeal, defaultSlot) {
        mutableStateOf(if (initialMeal != null) MealType.fromRaw(initialMeal.mealType) else defaultSlot)
    }
    var userEditedMacros by remember(initialMeal) { mutableStateOf(isEdit) }
    var isEstimating by remember(initialMeal) { mutableStateOf(false) }
    var aiEstimate by remember(initialMeal) { mutableStateOf<ManualMealEstimate?>(null) }
    var aiError by remember(initialMeal) { mutableStateOf<String?>(null) }

    LaunchedEffect(title, serving, selectedType) {
        if (isEdit || onAutoEstimateMeal == null) return@LaunchedEffect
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

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isEdit) (if (isArabic) "تعديل الوجبة" else "Edit Meal")
                else (if (isArabic) "تسجيل وجبة" else "Log Meal"),
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            GlassTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (!isEdit && it.isBlank()) {
                        aiEstimate = null
                        userEditedMacros = false
                    }
                },
                label = if (isArabic) "اسم الوجبة (يُحلل تلقائياً بالذكاء الاصطناعي)" else "Meal name (auto-analyzed by AI)",
                testTag = "manual_meal_title_input"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MealType.entries.forEach { type ->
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
                label = if (isArabic) "حجم الحصة" else "Serving size"
            )

            if (onAutoEstimateMeal != null && !isEdit) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(glass.accentSoft.copy(alpha = if (glass.isDark) 0.45f else 0.75f))
                        .border(1.dp, SkyBlue.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(10.dp)
                        .testTag("manual_meal_ai_status"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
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
                            if (isEstimating) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = glass.accent)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = when {
                                    isEstimating -> if (isArabic) "جارٍ التحليل التلقائي للسعرات..." else "Analyzing nutrition with AI..."
                                    aiEstimate != null -> if (isArabic) "تم التحليل تلقائياً بواسطة Gemini AI" else "Auto-estimated with Gemini AI"
                                    !aiError.isNullOrBlank() -> aiError!!
                                    else -> if (isArabic) "اكتب اسم الوجبة لتقدير القيم الغذائية تلقائياً" else "Enter meal name for automatic AI macro estimate"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (!aiError.isNullOrBlank() && aiEstimate == null) glass.error else glass.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (title.trim().length >= 2 && !isEstimating) {
                            TextButton(
                                onClick = {
                                    val cleanTitle = title.trim()
                                    userEditedMacros = false
                                    scope.launch {
                                        isEstimating = true
                                        aiError = null
                                        onAutoEstimateMeal(cleanTitle, serving, selectedType).fold(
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
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("manual_meal_ai_estimate_btn")
                            ) {
                                Text(if (isArabic) "تحليل الآن" else "Analyze", color = glass.accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    aiEstimate?.let { est ->
                        if (est.nutritionTip.isNotBlank()) {
                            Text(
                                text = est.nutritionTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                        if (est.allergenWarnings.isNotEmpty()) {
                            Text(
                                text = if (isArabic) "تنبيه حساسية: ${est.allergenWarnings.joinToString("، ")}" else "Allergy Alert: ${est.allergenWarnings.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = caloriesText,
                    onValueChange = {
                        userEditedMacros = true
                        caloriesText = NawashefHelpers.sanitizeIntegerInput(it, 5)
                    },
                    label = if (isArabic) "سعرات" else "kcal",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f),
                    testTag = "manual_meal_calories_input"
                )
                GlassTextField(
                    value = proteinText,
                    onValueChange = {
                        userEditedMacros = true
                        proteinText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                    },
                    label = if (isArabic) "بروتين" else "Protein",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f),
                    testTag = "manual_meal_protein_input"
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = carbsText,
                    onValueChange = {
                        userEditedMacros = true
                        carbsText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                    },
                    label = if (isArabic) "كارب" else "Carbs",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
                GlassTextField(
                    value = fatText,
                    onValueChange = {
                        userEditedMacros = true
                        fatText = NawashefHelpers.sanitizeDecimalInput(it, 6)
                    },
                    label = if (isArabic) "دهون" else "Fat",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassOutlinedButton(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                GlassActionButton(
                    text = if (isArabic) "حفظ" else "Save",
                    onClick = {
                        val cal = NawashefHelpers.parseNormalizedInt(caloriesText) ?: 0
                        val pro = NawashefHelpers.parseNormalizedDouble(proteinText) ?: 0.0
                        val carbs = NawashefHelpers.parseNormalizedDouble(carbsText) ?: 0.0
                        val fat = NawashefHelpers.parseNormalizedDouble(fatText) ?: 0.0
                        if (title.isNotBlank()) {
                            onSave(title.trim(), selectedType, serving.ifBlank { "1 serving" }, cal, pro, carbs, fat)
                        }
                    },
                    testTag = "meal_dialog_save_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCustomRecipeDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit,
    onCreate: (title: String, cuisine: String, calories: Int, protein: Double, carbs: Double, fat: Double, ingredients: List<String>, steps: List<String>) -> Unit
) {
    val glass = LocalGlassColors.current
    var title by remember { mutableStateOf("") }
    var cuisine by remember { mutableStateOf(if (isArabic) "صحي منزلي" else "Home Healthy") }
    var caloriesText by remember { mutableStateOf("420") }
    var proteinText by remember { mutableStateOf("28") }
    var ingredientsText by remember { mutableStateOf("") }
    var stepsText by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isArabic) "إنشاء وصفة صحية" else "Create Custom Recipe",
                style = MaterialTheme.typography.titleLarge,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            GlassTextField(
                value = title,
                onValueChange = { title = it },
                label = if (isArabic) "اسم الوصفة" else "Recipe title",
                testTag = "create_recipe_title_input"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = cuisine,
                    onValueChange = { cuisine = it },
                    label = if (isArabic) "المطبخ" else "Cuisine",
                    modifier = Modifier.weight(1f)
                )
                GlassTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = NawashefHelpers.sanitizeIntegerInput(it, 5) },
                    label = if (isArabic) "السعرات" else "kcal",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
            }
            GlassTextField(
                value = proteinText,
                onValueChange = { proteinText = NawashefHelpers.sanitizeDecimalInput(it, 6) },
                label = if (isArabic) "البروتين (g)" else "Protein (g)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)
            )
            GlassTextField(
                value = ingredientsText,
                onValueChange = { ingredientsText = it },
                label = if (isArabic) "المكونات (افصل بفاصلة)" else "Ingredients (comma-separated)"
            )
            GlassTextField(
                value = stepsText,
                onValueChange = { stepsText = it },
                label = if (isArabic) "الخطوات (اختياري)" else "Steps (optional)"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassOutlinedButton(
                    text = if (isArabic) "إلغاء" else "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                GlassActionButton(
                    text = if (isArabic) "حفظ الوصفة" else "Save Recipe",
                    onClick = {
                        if (title.isNotBlank()) {
                            val ings = ingredientsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                .ifEmpty { listOf(title.trim()) }
                            val stps = stepsText.split("\n", ".").map { it.trim() }.filter { it.isNotBlank() }
                                .ifEmpty { listOf(if (isArabic) "تُخلط المكونات وتُقدم طازجة." else "Prepare fresh and serve balanced.") }
                            onCreate(
                                title.trim(),
                                cuisine.trim().ifBlank { "Healthy" },
                                NawashefHelpers.parseNormalizedInt(caloriesText) ?: 400,
                                NawashefHelpers.parseNormalizedDouble(proteinText) ?: 25.0,
                                35.0,
                                12.0,
                                ings,
                                stps
                            )
                        }
                    },
                    testTag = "create_recipe_save_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
