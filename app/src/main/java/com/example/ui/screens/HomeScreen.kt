package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.DailyLog
import com.example.data.model.DiscoverGoalFilter
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.FoodIngredientItem
import com.example.data.model.GlobalCuisine
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefFoodCatalog
import com.example.data.model.NutritionGoal
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.RecipeCuisineRegion
import com.example.data.model.RecipeReview
import com.example.data.model.SavedRecipe
import com.example.data.model.UserAccount
import com.example.data.model.toDiscoveryRecipe
import com.example.ui.UiState
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.PrimaryBlue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    userState: UiState<UserAccount?>,
    savedRecipesState: UiState<List<SavedRecipe>>,
    communityPostsState: UiState<List<CommunityPost>> = UiState.Success(emptyList()),
    publicProfilesState: UiState<List<PublicProfile>> = UiState.Success(emptyList()),
    mealsState: UiState<List<MealEntry>> = UiState.Success(emptyList()),
    dailyLogsState: UiState<List<DailyLog>> = UiState.Success(emptyList()),
    favoritesAnalysisState: UiState<FavoritesAnalysisSummary>? = null,
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    todayDateKey: String = "",
    isGuest: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    onAdjustWater: (Int, Int) -> Unit = { _, _ -> },
    onAddManualMeal: (String, MealType, String, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _, _ -> },
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onUpdateMeal: (MealEntry) -> Unit = {},
    onDeleteMeal: (String) -> Unit = {},
    onSaveDiscoveryRecipe: (DiscoveryRecipe) -> Unit = {},
    onLogDiscoveryRecipe: (DiscoveryRecipe) -> Unit = {},
    observeRecipeReviews: (String) -> Flow<List<RecipeReview>> = { flowOf(emptyList()) },
    onSubmitRecipeReview: (recipeId: String, rating: Int, comment: String) -> Unit = { _, _, _ -> },
    onStartCooking: (DiscoveryRecipe, Int) -> Unit = { _, _ -> },
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null,
    onOpenGlobalSearch: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onNavigateToScanner: () -> Unit,
    onNavigateToShifo: () -> Unit,
    onNavigateToPerformance: () -> Unit,
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToFavoritesAnalysis: () -> Unit = {},
    onNavigateToSubscription: () -> Unit = {},
    onOpenNotifications: () -> Unit = {}
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val listState = rememberLazyListState()

    val account = (userState as? UiState.Success)?.data
    val savedRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()
    val savedTitleSet = remember(savedRecipes) { savedRecipes.map { it.title.lowercase() }.toSet() }
    val allMeals = (mealsState as? UiState.Success)?.data.orEmpty()
    val dailyLogs = (dailyLogsState as? UiState.Success)?.data.orEmpty()

    val effectiveTodayKey = remember(todayDateKey) {
        todayDateKey.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time) }
    }
    val todayMeals = remember(allMeals, effectiveTodayKey) {
        allMeals.filter { it.dateKey == effectiveTodayKey }
    }
    val todayLog = remember(dailyLogs, effectiveTodayKey) {
        dailyLogs.firstOrNull { it.dateKey == effectiveTodayKey }
    }
    val todayWaterCups = todayLog?.waterCups ?: 0

    val consumedCalories = todayMeals.sumOf { it.calories }
    val consumedProtein = todayMeals.sumOf { it.proteinG }
    val consumedCarbs = todayMeals.sumOf { it.carbsG }
    val consumedFat = todayMeals.sumOf { it.fatG }

    val targetCal = account?.dailyCalorieTarget ?: 2000
    val targetProtein = account?.dailyProteinTarget ?: 100
    val targetCarbs = account?.dailyCarbsTarget ?: 250
    val targetFat = account?.dailyFatTarget ?: 65
    val waterTarget = account?.dailyWaterTargetCups ?: 8

    val goal = NutritionGoal.fromRaw(account?.nutritionGoal)
    val userAllergies = account?.allergies.orEmpty()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGoalFilter by remember { mutableStateOf(DiscoverGoalFilter.ALL) }
    var selectedCategoryFilter by remember { mutableStateOf(FoodCategoryFilter.ALL) }
    var selectedCuisineRegion by remember { mutableStateOf(RecipeCuisineRegion.ALL) }
    var selectedRecipeForSheet by remember { mutableStateOf<DiscoveryRecipe?>(null) }
    var selectedCuisineForSheet by remember { mutableStateOf<GlobalCuisine?>(null) }
    var selectedIngredientForSheet by remember { mutableStateOf<FoodIngredientItem?>(null) }
    var showRecipesCatalogSheet by remember { mutableStateOf(false) }
    var showSavedFavoritesSheet by remember { mutableStateOf(false) }
    var mealDialogState by remember { mutableStateOf<Pair<MealEntry?, MealType>?>(null) }

    val safeFilteredRecipes = remember(account, selectedGoalFilter, selectedCategoryFilter, selectedCuisineRegion, isArabic) {
        NawashefFoodCatalog.safeRecipesForAccount(
            account = account,
            goalFilter = selectedGoalFilter,
            categoryFilter = selectedCategoryFilter,
            cuisineRegion = selectedCuisineRegion,
            isArabic = isArabic
        )
    }
    val allSafeRecipes = remember(account, isArabic) {
        NawashefFoodCatalog.safeRecipesForAccount(
            account = account,
            goalFilter = DiscoverGoalFilter.ALL,
            categoryFilter = FoodCategoryFilter.ALL,
            cuisineRegion = RecipeCuisineRegion.ALL,
            isArabic = isArabic
        )
    }
    val safeRecipeOfDay = remember(account, safeFilteredRecipes, allSafeRecipes) {
        val candidate = NawashefDiscoveryCatalog.recipeOfTheDay()
        if (!NawashefFoodCatalog.isAllergyConflict(candidate.allergens, userAllergies)) {
            candidate
        } else {
            safeFilteredRecipes.firstOrNull() ?: allSafeRecipes.firstOrNull() ?: candidate
        }
    }

    val inlineSearchResults = remember(searchQuery, account, isArabic) {
        if (searchQuery.isBlank()) emptyList()
        else NawashefDiscoveryCatalog.searchRecipes(searchQuery, account, isArabic)
            .filterNot { NawashefFoodCatalog.isAllergyConflict(it.allergens, userAllergies) }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_discovery_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 156.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (isGuest) {
            item {
                GuestSignInBannerStrip(
                    isArabic = isArabic,
                    onRequestSignIn = onRequestSignIn
                )
            }
        }

        // Mockup #4 Hero Featured Recipe + Overlapping Search Pill
        item {
            HomeCurvedHeroFeaturedBanner(
                featuredRecipe = safeRecipeOfDay,
                isArabic = isArabic,
                onViewFeatured = { selectedRecipeForSheet = safeRecipeOfDay },
                onOpenGlobalSearch = onOpenGlobalSearch
            )
        }

        // Mockup #4 "اقتراحات لك" 2-Column Recipe Grid
        item {
            HomeTwoColumnSuggestionsSection(
                recipes = safeFilteredRecipes.ifEmpty { allSafeRecipes },
                savedTitleSet = savedTitleSet,
                isArabic = isArabic,
                onSelectRecipe = { selectedRecipeForSheet = it },
                onSaveRecipe = { recipe -> if (isGuest) onRequestSignIn() else onSaveDiscoveryRecipe(recipe) },
                onOpenAllRecipes = { showRecipesCatalogSheet = true }
            )
        }

        // Mockup #4 "الأكثر رواجاً هذا الأسبوع" Trending Row
        item {
            HomeTrendingWeekSection(
                recipes = safeFilteredRecipes.ifEmpty { allSafeRecipes },
                isArabic = isArabic,
                onSelectRecipe = { selectedRecipeForSheet = it },
                onOpenAllRecipes = { showRecipesCatalogSheet = true }
            )
        }

        // 1. Reference Section: Today's Summary (ملخصك اليوم)
        item {
            EditorialNutritionOverview(
                account = account,
                consumedCalories = consumedCalories,
                targetCalories = targetCal,
                consumedProtein = consumedProtein,
                targetProtein = targetProtein,
                consumedCarbs = consumedCarbs,
                targetCarbs = targetCarbs,
                consumedFat = consumedFat,
                targetFat = targetFat,
                goal = goal,
                isGuest = isGuest,
                isArabic = isArabic,
                onOpenLogMeal = {
                    if (isGuest) onRequestSignIn() else mealDialogState = null to MealType.LUNCH
                },
                onOpenAnalytics = onNavigateToPerformance
            )
        }

        // 2. Preferences Analysis Luminous Banner (تحليل تفضيلاتي)
        item {
            PreferencesAnalysisHeroBanner(
                isArabic = isArabic,
                onOpenFavoritesAnalysis = onNavigateToFavoritesAnalysis
            )
        }

        // 3. Today's Pick (اقتراح اليوم)
        item {
            TodayPickHorizontalCard(
                recipeOfDay = safeRecipeOfDay,
                isArabic = isArabic,
                onSelectRecipe = { selectedRecipeForSheet = it },
                onLogRecipe = { recipe -> if (isGuest) onRequestSignIn() else onLogDiscoveryRecipe(recipe) }
            )
        }

        // 4. Quick Live Recipe & Food Filter Input
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = if (isArabic) "فلترة سريعة للوصفات هنا..." else "Quick filter recipes here...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = glass.textSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = glass.glassBorderTop,
                        focusedContainerColor = glass.glassSurfaceElevated,
                        unfocusedContainerColor = glass.glassSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                if (searchQuery.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_search_results"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (inlineSearchResults.isEmpty()) {
                            Text(
                                text = if (isArabic) "لا توجد وصفات مطابقة — اضغط على شريط البحث الشامل أعلاه." else "No recipe matches — try Global Smart Search above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        } else {
                            inlineSearchResults.take(4).forEach { rec ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(glass.glassSurfaceElevated)
                                        .clickable { selectedRecipeForSheet = rec }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = rec.imageResId),
                                        contentDescription = rec.title(isArabic),
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rec.title(isArabic), style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                                        Text("${rec.calories} kcal • ${rec.proteinG.toInt()}g P", style = MaterialTheme.typography.labelSmall, color = glass.accent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Allergy-Safe Personalized Recipe Discovery (Eastern & Western across all categories)
        item {
            EditorialRecipeDiscoverySection(
                account = account,
                recipes = safeFilteredRecipes,
                recipeOfDay = safeRecipeOfDay,
                savedTitleSet = savedTitleSet,
                selectedGoalFilter = selectedGoalFilter,
                selectedCategoryFilter = selectedCategoryFilter,
                selectedCuisineRegion = selectedCuisineRegion,
                isArabic = isArabic,
                isGuest = isGuest,
                onGoalFilterChange = { selectedGoalFilter = it },
                onCategoryFilterChange = { selectedCategoryFilter = it },
                onCuisineRegionChange = { selectedCuisineRegion = it },
                onSelectRecipe = { selectedRecipeForSheet = it },
                onSaveRecipe = { recipe -> if (isGuest) onRequestSignIn() else onSaveDiscoveryRecipe(recipe) },
                onLogRecipe = { recipe -> if (isGuest) onRequestSignIn() else onLogDiscoveryRecipe(recipe) },
                onOpenAllRecipes = { showRecipesCatalogSheet = true }
            )
        }

        // 5B. World Cuisines Explorer (55 Countries / 6 Regions)
        item {
            HomeWorldCuisinesSection(
                account = account,
                isArabic = isArabic,
                onSelectCuisine = { selectedCuisineForSheet = it }
            )
        }

        // 6. Smart Food & Ingredient Explorer
        item {
            FoodIngredientDiscoverySection(
                account = account,
                isArabic = isArabic,
                onSelectIngredient = { selectedIngredientForSheet = it }
            )
        }

        // 7. Personalized AI Insights (Strictly Real User Data)
        item {
            EditorialInsightsSection(
                account = account,
                todayMeals = todayMeals,
                allMeals = allMeals,
                consumedCalories = consumedCalories,
                targetCalories = targetCal,
                consumedProtein = consumedProtein,
                targetProtein = targetProtein,
                waterCups = todayWaterCups,
                waterTarget = waterTarget,
                isArabic = isArabic,
                onOpenFavoritesAnalysis = onNavigateToFavoritesAnalysis
            )
        }

        // 8. YANSON Technology Company Copyright Notice
        item {
            Text(
                text = stringResource(R.string.yanson_copyright_notice),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .testTag("home_yanson_copyright")
            )
        }
    }

    selectedRecipeForSheet?.let { recipe ->
        val isSaved = recipe.title(isArabic).lowercase() in savedTitleSet
        RecipeDetailsBottomSheet(
            recipe = recipe,
            userAllergies = userAllergies,
            reviewsFlow = observeRecipeReviews(recipe.id),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = isGuest,
            isSaved = isSaved,
            onLoadRecipeHelp = { onLoadRecipeHelp(recipe) },
            onAskShifoAboutRecipe = { rec ->
                selectedRecipeForSheet = null
                onClearRecipeHelp()
                if (isGuest) onRequestSignIn()
                else onAskShifoAboutRecipe?.invoke(rec) ?: onNavigateToShifo()
            },
            onSave = { if (isGuest) onRequestSignIn() else onSaveDiscoveryRecipe(recipe) },
            onLogAsMeal = {
                if (isGuest) onRequestSignIn() else onLogDiscoveryRecipe(recipe)
                selectedRecipeForSheet = null
            },
            onStartCooking = { servings ->
                selectedRecipeForSheet = null
                onStartCooking(recipe, servings)
            },
            onSubmitReview = { rating, comment ->
                if (isGuest) onRequestSignIn() else onSubmitRecipeReview(recipe.id, rating, comment)
            },
            onOpenCuisine = { cuisine ->
                selectedRecipeForSheet = null
                onClearRecipeHelp()
                selectedCuisineForSheet = cuisine
            },
            onDismiss = {
                selectedRecipeForSheet = null
                onClearRecipeHelp()
            }
        )
    }

    selectedCuisineForSheet?.let { cuisine ->
        CuisineDetailSheet(
            cuisine = cuisine,
            account = account,
            isArabic = isArabic,
            onSelectRecipe = { rec ->
                selectedCuisineForSheet = null
                selectedRecipeForSheet = rec
            },
            onAskShifoAboutCuisine = { _ ->
                selectedCuisineForSheet = null
                if (isGuest) onRequestSignIn() else onNavigateToShifo()
            },
            onDismiss = { selectedCuisineForSheet = null }
        )
    }

    selectedIngredientForSheet?.let { ing ->
        FoodIngredientDetailSheet(
            item = ing,
            userAllergies = userAllergies,
            isArabic = isArabic,
            isGuest = isGuest,
            onLogFood = { food ->
                if (isGuest) onRequestSignIn()
                else onAddManualMeal(
                    food.name(isArabic),
                    MealType.SNACK,
                    food.serving(isArabic),
                    food.calories,
                    food.proteinG,
                    food.carbsG,
                    food.fatG
                )
            },
            onOpenRecipe = { rec ->
                selectedIngredientForSheet = null
                selectedRecipeForSheet = rec
            },
            onDismiss = { selectedIngredientForSheet = null }
        )
    }

    if (showRecipesCatalogSheet) {
        RecipesCatalogModalSheet(
            recipes = allSafeRecipes,
            savedTitleSet = savedTitleSet,
            isArabic = isArabic,
            onSelectRecipe = {
                showRecipesCatalogSheet = false
                selectedRecipeForSheet = it
            },
            onDismiss = { showRecipesCatalogSheet = false }
        )
    }

    if (showSavedFavoritesSheet) {
        SavedFavoritesModalSheet(
            savedRecipes = savedRecipes,
            isArabic = isArabic,
            isGuest = isGuest,
            onSelectSavedRecipe = { saved ->
                showSavedFavoritesSheet = false
                selectedRecipeForSheet = saved.toDiscoveryRecipe(isArabic)
            },
            onOpenFavoritesAnalysis = {
                showSavedFavoritesSheet = false
                onNavigateToFavoritesAnalysis()
            },
            onRequestSignIn = {
                showSavedFavoritesSheet = false
                onRequestSignIn()
            },
            onDismiss = { showSavedFavoritesSheet = false }
        )
    }

    mealDialogState?.let { (editingMeal, defaultSlot) ->
        AddOrEditMealDialog(
            initialMeal = editingMeal,
            defaultSlot = defaultSlot,
            isArabic = isArabic,
            onAutoEstimateMeal = onAutoEstimateMeal,
            onDismiss = { mealDialogState = null },
            onSave = { title, type, serving, cal, pro, carbs, fat ->
                if (editingMeal != null) {
                    onUpdateMeal(
                        editingMeal.copy(
                            title = title,
                            mealType = type.name,
                            servingSize = serving,
                            calories = cal,
                            proteinG = pro,
                            carbsG = carbs,
                            fatG = fat
                        )
                    )
                } else {
                    onAddManualMeal(title, type, serving, cal, pro, carbs, fat)
                }
                mealDialogState = null
            }
        )
    }
}
