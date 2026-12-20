package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AdminDashboardStats
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.health.HealthConnectSnapshot
import com.example.data.local.LocalAppSettings
import com.example.data.model.AdminRole
import com.example.data.model.AppLanguage
import com.example.data.model.BlockedUser
import com.example.data.model.CommunityPost
import com.example.data.model.CookingSessionState
import com.example.data.model.DailyLog
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.FollowEdge
import com.example.data.model.FoodIngredientItem
import com.example.data.model.FoodScanResult
import com.example.data.model.IngredientDetectionResult
import com.example.data.model.IngredientRecipeMatch
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.ModerationReport
import com.example.data.model.PaymentTransaction
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.RecipeReview
import com.example.data.model.SavedRecipe
import com.example.data.model.ScannerQuotaStatus
import com.example.data.model.SubscriptionRecord
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.data.model.toDiscoveryRecipe
import com.example.ui.components.GlobalSmartSearchOverlay
import com.example.ui.components.MainNavTab
import com.example.ui.components.NavShortcutAction
import com.example.ui.screens.AddOrEditMealDialog
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CreateCustomRecipeDialog
import com.example.ui.screens.FoodIngredientDetailSheet
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecipeDetailsBottomSheet
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.SkyBlue
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

@Composable
fun MainTabsPagerHost(
    pagerState: PagerState,
    firebaseUser: FirebaseUser,
    vm: NawashefViewModel,
    settings: LocalAppSettings,
    userState: UiState<UserAccount?>,
    mealsState: UiState<List<MealEntry>>,
    dailyLogsState: UiState<List<DailyLog>>,
    savedRecipesState: UiState<List<SavedRecipe>>,
    followsState: UiState<List<FollowEdge>>,
    communityPostsState: UiState<List<CommunityPost>>,
    publicProfilesState: UiState<List<PublicProfile>>,
    blockedUsersState: UiState<List<BlockedUser>>,
    likedPostIds: Set<String>,
    subscriptionState: UiState<SubscriptionRecord?>,
    paymentTransactionsState: UiState<List<PaymentTransaction>>,
    favoritesAnalysisState: UiState<FavoritesAnalysisSummary>?,
    scannerState: UiState<FoodScanResult>?,
    scannerQuota: ScannerQuotaStatus = ScannerQuotaStatus(),
    ingredientDetectionState: UiState<IngredientDetectionResult>? = null,
    confirmedIngredients: List<String> = emptyList(),
    ingredientRecipesState: UiState<IngredientRecipeMatch>? = null,
    healthConnectState: HealthConnectSnapshot = HealthConnectSnapshot(),
    isAdmin: Boolean,
    adminStats: AdminDashboardStats?,
    adminReports: List<ModerationReport>,
    adminAuditLogs: List<com.example.data.model.AuditLog>,
    adminTransactions: List<PaymentTransaction>,
    payTabsCheckout: PayTabsCheckoutResponse?,
    exportedJson: String?,
    shortcutSignal: Pair<Long, NavShortcutAction>?,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onOpenEditPreferences: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onStartCookingDiscovery: (DiscoveryRecipe, Int) -> Unit = { _, _ -> },
    onStartCookingSaved: (SavedRecipe) -> Unit = {},
    onNavigateToOverlay: (String) -> Unit,
    onNavigateToTab: (MainNavTab) -> Unit,
    adminRole: AdminRole = if (isAdmin) AdminRole.ADMIN else AdminRole.MEMBER,
    onOpenAdminCenter: () -> Unit = {},
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null
) {
    val context = LocalContext.current
    val isArabic = LocalIsArabic.current

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_tabs_pager")
    ) { pageIndex ->
        val tab = MainNavTab.entries.getOrElse(pageIndex) { MainNavTab.HOME }
        val tabShortcut = shortcutSignal?.takeIf { it.second.parentTab == tab }

        when (tab) {
            MainNavTab.HOME -> {
                HomeDashboardScreen(
                    userState = userState,
                    savedRecipesState = savedRecipesState,
                    communityPostsState = communityPostsState,
                    publicProfilesState = publicProfilesState,
                    mealsState = mealsState,
                    dailyLogsState = dailyLogsState,
                    favoritesAnalysisState = favoritesAnalysisState,
                    recipeHelpState = recipeHelpState,
                    todayDateKey = vm.todayDateKey(),
                    isGuest = false,
                    onAdjustWater = { current, delta ->
                        vm.adjustWaterCups(current, delta, context, isArabic)
                    },
                    onAddManualMeal = { title, type, serving, cal, p, c, f ->
                        vm.addMeal(
                            title = title,
                            mealType = type,
                            servingSize = serving,
                            calories = cal,
                            proteinG = p,
                            carbsG = c,
                            fatG = f,
                            source = MealSource.MANUAL,
                            successMsg = if (isArabic) "تم تسجيل الوجبة بنجاح" else "Meal logged",
                            isArabic = isArabic
                        )
                    },
                    onAutoEstimateMeal = onAutoEstimateMeal,
                    onUpdateMeal = { meal ->
                        vm.updateMeal(
                            entry = meal,
                            successMsg = if (isArabic) "تم تعديل الوجبة" else "Meal updated"
                        )
                    },
                    onDeleteMeal = { mealId -> vm.deleteMeal(mealId) },
                    onSaveDiscoveryRecipe = { recipe ->
                        val saved = recipe.toSavedRecipe(isArabic)
                        vm.saveRecipe(
                            title = saved.title,
                            cuisine = saved.cuisine,
                            calories = saved.calories,
                            proteinG = saved.proteinG,
                            carbsG = saved.carbsG,
                            fatG = saved.fatG,
                            ingredients = saved.ingredients,
                            steps = saved.steps,
                            tags = saved.tags,
                            source = saved.source,
                            successMsg = if (isArabic) "تم حفظ الوصفة في مفضلاتك" else "Recipe saved"
                        )
                    },
                    onLogDiscoveryRecipe = { recipe ->
                        val saved = recipe.toSavedRecipe(isArabic)
                        vm.addMeal(
                            title = saved.title,
                            mealType = MealType.LUNCH,
                            servingSize = "1 serving",
                            calories = saved.calories,
                            proteinG = saved.proteinG,
                            carbsG = saved.carbsG,
                            fatG = saved.fatG,
                            source = MealSource.MANUAL,
                            ingredients = saved.ingredients,
                            successMsg = if (isArabic) "تم تسجيل الوصفة ضمن وجبات اليوم" else "Meal logged"
                        )
                    },
                    observeRecipeReviews = { recipeId -> vm.observeRecipeReviews(recipeId) },
                    onSubmitRecipeReview = { recipeId, rating, comment ->
                        vm.submitRecipeReview(
                            recipeId = recipeId,
                            rating = rating,
                            comment = comment,
                            successMsg = if (isArabic) "تم نشر تقييمك للوصفة" else "Review submitted"
                        )
                    },
                    onStartCooking = onStartCookingDiscovery,
                    onLoadRecipeHelp = onLoadRecipeHelp,
                    onClearRecipeHelp = onClearRecipeHelp,
                    onAskShifoAboutRecipe = onAskShifoAboutRecipe,
                    onOpenGlobalSearch = onOpenGlobalSearch,
                    onOpenDrawer = onOpenDrawer,
                    onNavigateToScanner = { onNavigateToTab(MainNavTab.SCANNER) },
                    onNavigateToShifo = { onNavigateToOverlay(ROUTE_SHIFO) },
                    onNavigateToPerformance = { onNavigateToTab(MainNavTab.PERFORMANCE) },
                    onNavigateToCommunity = { onNavigateToTab(MainNavTab.COMMUNITY) },
                    onNavigateToFavoritesAnalysis = { onNavigateToOverlay(ROUTE_FAVORITES_ANALYSIS) },
                    onNavigateToSubscription = { onNavigateToOverlay(ROUTE_SUBSCRIPTION) },
                    onOpenNotifications = { onNavigateToOverlay(ROUTE_NOTIFICATIONS) }
                )
            }

            MainNavTab.PERFORMANCE -> {
                PerformanceScreen(
                    userState = userState,
                    mealsState = mealsState,
                    dailyLogsState = dailyLogsState,
                    savedRecipesState = savedRecipesState,
                    favoritesAnalysisState = favoritesAnalysisState,
                    healthConnectState = healthConnectState,
                    todayDateKey = vm.todayDateKey(),
                    shortcutSignal = tabShortcut,
                    onAdjustWater = { current, delta ->
                        vm.adjustWaterCups(current, delta, context, isArabic)
                    },
                    onSendWaterReminder = {
                        vm.sendWaterReminderNow(context, isArabic)
                    },
                    onAddManualMeal = { title, type, serving, cal, p, c, f ->
                        vm.addMeal(
                            title = title,
                            mealType = type,
                            servingSize = serving,
                            calories = cal,
                            proteinG = p,
                            carbsG = c,
                            fatG = f,
                            source = MealSource.MANUAL,
                            successMsg = if (isArabic) "تم تسجيل الوجبة بنجاح" else "Meal logged",
                            isArabic = isArabic
                        )
                    },
                    onDeleteMeal = { mealId -> vm.deleteMeal(mealId) },
                    onUpdateActiveMinutes = { mins ->
                        vm.updateActiveMinutes(
                            minutes = mins,
                            successMsg = if (isArabic) "تم تحديث دقائق النشاط" else "Activity minutes updated"
                        )
                    },
                    onLogWeight = { kg ->
                        vm.logWeight(
                            weightKg = kg,
                            successMsg = if (isArabic) "تم حفظ الوزن وتحديث التقدّم" else "Weight logged"
                        )
                    },
                    onRefreshHealthConnect = { vm.refreshHealthConnect(context) },
                    onNavigateToScanner = { onNavigateToTab(MainNavTab.SCANNER) },
                    onOpenFavoritesAnalysis = { onNavigateToOverlay(ROUTE_FAVORITES_ANALYSIS) },
                    onRunFavoritesAnalysis = { acc, recipes ->
                        vm.runFavoritesAnalysis(acc, recipes, isArabic)
                    },
                    onDeleteSavedRecipe = { id -> vm.deleteSavedRecipe(id) },
                    onLogRecipeAsMeal = { recipe ->
                        vm.addMeal(
                            title = recipe.title,
                            mealType = MealType.LUNCH,
                            servingSize = "1 serving",
                            calories = recipe.calories,
                            proteinG = recipe.proteinG,
                            carbsG = recipe.carbsG,
                            fatG = recipe.fatG,
                            source = MealSource.SHIFO,
                            ingredients = recipe.ingredients,
                            successMsg = if (isArabic) "تمت إضافة الوصفة لوجبات اليوم" else "Recipe logged to today's meals"
                        )
                    },
                    recipeHelpState = recipeHelpState,
                    onAutoEstimateMeal = onAutoEstimateMeal,
                    onLoadRecipeHelp = onLoadRecipeHelp,
                    onClearRecipeHelp = onClearRecipeHelp,
                    onAskShifoAboutRecipe = onAskShifoAboutRecipe
                )
            }

            MainNavTab.SCANNER -> {
                ScannerScreen(
                    scannerState = scannerState,
                    scannerQuota = scannerQuota,
                    ingredientDetectionState = ingredientDetectionState,
                    confirmedIngredients = confirmedIngredients,
                    ingredientRecipesState = ingredientRecipesState,
                    shortcutSignal = tabShortcut,
                    onAnalyzeBitmap = { bmp, isLabel ->
                        vm.analyzeFoodOrLabel(bmp, isLabel, isArabic)
                    },
                    onAnalyzeIngredients = { bmp ->
                        vm.analyzeIngredientsFromPhoto(bmp, isArabic)
                    },
                    onToggleConfirmedIngredient = { vm.toggleConfirmedIngredient(it) },
                    onAddConfirmedIngredient = { vm.addConfirmedIngredient(it) },
                    onMatchIngredientsToRecipes = { vm.matchRecipesFromConfirmedIngredients(isArabic) },
                    onSaveMatchedRecipe = { rec ->
                        vm.saveRecipe(
                            title = rec.title,
                            cuisine = rec.cuisine,
                            calories = rec.calories,
                            proteinG = rec.proteinG,
                            carbsG = rec.carbsG,
                            fatG = rec.fatG,
                            ingredients = rec.ingredients,
                            steps = rec.steps,
                            tags = rec.tags,
                            source = "SCANNER_INGREDIENTS",
                            successMsg = if (isArabic) "تم حفظ الوصفة المقترحة" else "Suggested recipe saved"
                        )
                    },
                    onCookMatchedRecipe = onStartCookingSaved,
                    onSaveScannedMeal = { title, type, serving, cal, p, c, f, source, conf, ingredients, warnings ->
                        vm.addMeal(
                            title = title,
                            mealType = type,
                            servingSize = serving,
                            calories = cal,
                            proteinG = p,
                            carbsG = c,
                            fatG = f,
                            source = source,
                            confidencePercent = conf,
                            ingredients = ingredients,
                            allergenWarnings = warnings,
                            successMsg = if (isArabic) "تم حفظ الوجبة الممسوحة" else "Scanned meal saved"
                        )
                    },
                    onClearResult = { vm.clearScannerResult() },
                    onCloseScanner = { onNavigateToTab(MainNavTab.HOME) }
                )
            }

            MainNavTab.COMMUNITY -> {
                CommunityScreen(
                    currentUserId = firebaseUser.uid,
                    postsState = communityPostsState,
                    publicProfilesState = publicProfilesState,
                    followsState = followsState,
                    blockedUsersState = blockedUsersState,
                    likedPostIds = likedPostIds,
                    shortcutSignal = tabShortcut,
                    onRefreshLikes = { posts -> vm.refreshLikedPosts(posts) },
                    onCreatePost = { content, bitmap, calories, tags ->
                        vm.createCommunityPost(
                            content = content,
                            imageBitmap = bitmap,
                            mealCalories = calories,
                            tags = tags,
                            successMsg = if (isArabic) "تم نشر المنشور بنجاح" else "Post published"
                        )
                    },
                    onEditPost = { postId, content, tags ->
                        vm.editCommunityPost(
                            postId = postId,
                            content = content,
                            tags = tags,
                            successMsg = if (isArabic) "تم تعديل المنشور" else "Post updated"
                        )
                    },
                    onDeletePost = { postId -> vm.deleteCommunityPost(postId) },
                    onToggleLike = { postId -> vm.togglePostLike(postId) },
                    observeComments = { postId -> vm.observeComments(postId) },
                    onAddComment = { postId, text, parentId ->
                        vm.addComment(postId, text, parentId)
                    },
                    onToggleFollow = { targetId, isFollowing ->
                        vm.toggleFollow(targetId, isFollowing)
                    },
                    onBlockUser = { targetId ->
                        vm.blockUser(
                            targetUserId = targetId,
                            successMsg = if (isArabic) "تم حظر المستخدم" else "User blocked"
                        )
                    },
                    onSubmitReport = { type, id, postId, reason ->
                        vm.submitReport(
                            targetType = type,
                            targetId = id,
                            postId = postId,
                            reason = reason,
                            successMsg = if (isArabic) "تم إرسال البلاغ للمراجعة" else "Report submitted"
                        )
                    },
                    onRepostPost = { post ->
                        vm.repostCommunityPost(
                            post = post,
                            successMsg = if (isArabic) "تمت إعادة نشر المنشور في المجتمع" else "Post reposted to community",
                            alreadyRepostedMsg = if (isArabic) "قمت بإعادة نشر هذا المنشور مسبقاً" else "Already reposted"
                        )
                    }
                )
            }

            MainNavTab.PROFILE -> {
                ProfileScreen(
                    currentUserId = firebaseUser.uid,
                    userState = userState,
                    mealsState = mealsState,
                    savedRecipesState = savedRecipesState,
                    followsState = followsState,
                    postsState = communityPostsState,
                    subscriptionState = subscriptionState,
                    paymentTransactionsState = paymentTransactionsState,
                    favoritesAnalysisState = favoritesAnalysisState,
                    themeMode = settings.themeMode,
                    language = settings.language,
                    reducedMotion = settings.reducedMotion,
                    isAdmin = isAdmin,
                    adminStats = adminStats,
                    adminReports = adminReports,
                    adminAuditLogs = adminAuditLogs,
                    adminTransactions = adminTransactions,
                    payTabsCheckout = payTabsCheckout,
                    exportedJson = exportedJson,
                    shortcutSignal = tabShortcut,
                    onThemeChange = onThemeChange,
                    onLanguageChange = onLanguageChange,
                    onReducedMotionChange = onReducedMotionChange,
                    onSaveProfile = { updated ->
                        vm.updateUserProfile(
                            updated = updated,
                            successMsg = if (isArabic) "تم حفظ الملف الشخصي" else "Profile saved"
                        )
                    },
                    onUploadProfileImage = { bmp, isCover, acc ->
                        vm.uploadImageForProfile(
                            bitmap = bmp,
                            isCover = isCover,
                            account = acc,
                            successMsg = if (isArabic) "تم تحديث الصورة" else "Photo updated"
                        )
                    },
                    onDeleteSavedRecipe = { id -> vm.deleteSavedRecipe(id) },
                    onLogRecipeAsMeal = { recipe ->
                        vm.addMeal(
                            title = recipe.title,
                            mealType = MealType.LUNCH,
                            servingSize = "1 serving",
                            calories = recipe.calories,
                            proteinG = recipe.proteinG,
                            carbsG = recipe.carbsG,
                            fatG = recipe.fatG,
                            source = MealSource.SHIFO,
                            ingredients = recipe.ingredients,
                            successMsg = if (isArabic) "تمت إضافة الوصفة لوجبات اليوم" else "Recipe logged"
                        )
                    },
                    onRunFavoritesAnalysis = { acc, recipes ->
                        vm.runFavoritesAnalysis(acc, recipes, isArabic)
                    },
                    onOpenFavoritesAnalysis = { onNavigateToOverlay(ROUTE_FAVORITES_ANALYSIS) },
                    onOpenSubscriptionScreen = { onNavigateToOverlay(ROUTE_SUBSCRIPTION) },
                    onOpenPerformance = { onNavigateToTab(MainNavTab.PERFORMANCE) },
                    onOpenEditPreferences = onOpenEditPreferences,
                    onOpenDrawer = onOpenDrawer,
                    onOpenSettings = { onNavigateToOverlay(ROUTE_SETTINGS) },
                    onOpenCommunity = { onNavigateToTab(MainNavTab.COMMUNITY) },
                    onExportData = { vm.exportUserData() },
                    onClearExport = { vm.clearExportedJson() },
                    onDeleteAccount = { vm.deleteAccount(onDeleted = { }) },
                    onStartCheckout = { plan -> vm.startPayTabsCheckout(plan) },
                    onVerifyPayment = { tranRef -> vm.verifyPayTabsPayment(tranRef) },
                    onCancelSubscription = { vm.cancelSubscription(isArabic) },
                    onClearCheckout = { vm.clearPayTabsCheckout() },
                    onLoadAdminPanel = { vm.loadAdminPanel() },
                    onResolveReport = { report, hide, status ->
                        vm.resolveReport(report, hide, status)
                    },
                    adminRole = adminRole,
                    onOpenAdminCenter = onOpenAdminCenter,
                    recipeHelpState = recipeHelpState,
                    onLoadRecipeHelp = onLoadRecipeHelp,
                    onClearRecipeHelp = onClearRecipeHelp,
                    onAskShifoAboutRecipe = onAskShifoAboutRecipe
                )
            }
        }
    }
}

@Composable
fun AuthenticatedOverlaysHost(
    isSearchOpen: Boolean,
    account: UserAccount?,
    savedRecipes: List<SavedRecipe>,
    communityPosts: List<CommunityPost>,
    publicProfiles: List<PublicProfile>,
    recentSearches: List<String>,
    showQuickLogMealDialog: Boolean,
    showCreateRecipeDialog: Boolean,
    searchSelectedFood: FoodIngredientItem?,
    searchSelectedRecipe: DiscoveryRecipe?,
    searchSelectedSavedRecipe: SavedRecipe?,
    searchSelectedUser: PublicProfile?,
    observeRecipeReviews: (String) -> Flow<List<RecipeReview>> = { flowOf(emptyList()) },
    onSubmitRecipeReview: (String, Int, String) -> Unit = { _, _, _ -> },
    onStartCookingDiscovery: (DiscoveryRecipe, Int) -> Unit = { _, _ -> },
    onCloseSearch: () -> Unit,
    onSaveRecentSearch: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onSelectSearchFood: (FoodIngredientItem?) -> Unit,
    onSelectSearchRecipe: (DiscoveryRecipe?) -> Unit,
    onSelectSearchSavedRecipe: (SavedRecipe?) -> Unit,
    onSelectSearchUser: (PublicProfile?) -> Unit,
    onOpenCommunity: () -> Unit,
    onAskShifoQuery: (String) -> Unit,
    onDismissQuickLogMeal: () -> Unit,
    onDismissCreateRecipe: () -> Unit,
    onAddManualMeal: (String, MealType, String, Int, Double, Double, Double) -> Unit,
    onCreateCustomRecipe: (String, String, Int, Double, Double, Double, List<String>, List<String>) -> Unit,
    onSaveDiscoveryRecipe: (DiscoveryRecipe) -> Unit,
    onLogDiscoveryRecipe: (DiscoveryRecipe) -> Unit,
    onLogSavedRecipe: (SavedRecipe) -> Unit,
    recipeHelpState: UiState<RecipeCookingHelp>? = null,
    onAutoEstimateMeal: (suspend (String, String, MealType) -> Result<ManualMealEstimate>)? = null,
    onLoadRecipeHelp: (DiscoveryRecipe) -> Unit = {},
    onClearRecipeHelp: () -> Unit = {},
    onAskShifoAboutRecipe: ((DiscoveryRecipe) -> Unit)? = null
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val savedTitleSet = savedRecipes.map { it.title.lowercase() }.toSet()

    GlobalSmartSearchOverlay(
        visible = isSearchOpen,
        account = account,
        savedRecipes = savedRecipes,
        communityPosts = communityPosts,
        publicProfiles = publicProfiles,
        recentSearches = recentSearches,
        onClose = onCloseSearch,
        onSaveRecentSearch = onSaveRecentSearch,
        onRemoveRecentSearch = onRemoveRecentSearch,
        onClearRecentSearches = onClearRecentSearches,
        onSelectFood = { food -> onSelectSearchFood(food) },
        onSelectRecipe = { rec -> onSelectSearchRecipe(rec) },
        onSelectSavedRecipe = { saved -> onSelectSearchSavedRecipe(saved) },
        onSelectPost = {
            onCloseSearch()
            onOpenCommunity()
        },
        onSelectUser = { user -> onSelectSearchUser(user) },
        onAskShifoQuery = { prompt ->
            onCloseSearch()
            onAskShifoQuery(prompt)
        }
    )

    if (showQuickLogMealDialog) {
        AddOrEditMealDialog(
            initialMeal = null,
            defaultSlot = MealType.LUNCH,
            isArabic = isArabic,
            onAutoEstimateMeal = onAutoEstimateMeal,
            onDismiss = onDismissQuickLogMeal,
            onSave = { title, type, serving, cal, pro, carbs, fat ->
                onAddManualMeal(title, type, serving, cal, pro, carbs, fat)
                onDismissQuickLogMeal()
            }
        )
    }

    if (showCreateRecipeDialog) {
        CreateCustomRecipeDialog(
            isArabic = isArabic,
            onDismiss = onDismissCreateRecipe,
            onCreate = { title, cuisine, cal, pro, carbs, fat, ingredients, steps ->
                onCreateCustomRecipe(title, cuisine, cal, pro, carbs, fat, ingredients, steps)
                onDismissCreateRecipe()
            }
        )
    }

    searchSelectedFood?.let { food ->
        FoodIngredientDetailSheet(
            item = food,
            userAllergies = account?.allergies.orEmpty(),
            isArabic = isArabic,
            isGuest = false,
            onLogFood = { item ->
                onAddManualMeal(
                    item.name(isArabic),
                    MealType.SNACK,
                    item.serving(isArabic),
                    item.calories,
                    item.proteinG,
                    item.carbsG,
                    item.fatG
                )
            },
            onOpenRecipe = { rec ->
                onSelectSearchFood(null)
                onSelectSearchRecipe(rec)
            },
            onDismiss = { onSelectSearchFood(null) }
        )
    }

    searchSelectedRecipe?.let { rec ->
        RecipeDetailsBottomSheet(
            recipe = rec,
            userAllergies = account?.allergies.orEmpty(),
            reviewsFlow = observeRecipeReviews(rec.id),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = false,
            isSaved = rec.title(isArabic).lowercase() in savedTitleSet,
            onSave = { onSaveDiscoveryRecipe(rec) },
            onLogAsMeal = {
                onLogDiscoveryRecipe(rec)
                onClearRecipeHelp()
                onSelectSearchRecipe(null)
            },
            onStartCooking = { servings ->
                onClearRecipeHelp()
                onSelectSearchRecipe(null)
                onStartCookingDiscovery(rec, servings)
            },
            onLoadRecipeHelp = onLoadRecipeHelp,
            onAskShifoAboutRecipe = if (onAskShifoAboutRecipe != null) {
                { recipeItem ->
                    onClearRecipeHelp()
                    onSelectSearchRecipe(null)
                    onCloseSearch()
                    onAskShifoAboutRecipe(recipeItem)
                }
            } else null,
            onSubmitReview = { rating, comment ->
                onSubmitRecipeReview(rec.id, rating, comment)
            },
            onDismiss = {
                onClearRecipeHelp()
                onSelectSearchRecipe(null)
            }
        )
    }

    searchSelectedSavedRecipe?.let { saved ->
        val savedDiscovery = saved.toDiscoveryRecipe(isArabic)
        RecipeDetailsBottomSheet(
            recipe = savedDiscovery,
            userAllergies = account?.allergies.orEmpty(),
            reviewsFlow = observeRecipeReviews(savedDiscovery.id),
            recipeHelpState = recipeHelpState,
            isArabic = isArabic,
            isGuest = false,
            isSaved = true,
            onSave = {
                onClearRecipeHelp()
                onSelectSearchSavedRecipe(null)
            },
            onLogAsMeal = {
                onLogSavedRecipe(saved)
                onClearRecipeHelp()
                onSelectSearchSavedRecipe(null)
            },
            onStartCooking = { servings ->
                onClearRecipeHelp()
                onSelectSearchSavedRecipe(null)
                onStartCookingDiscovery(savedDiscovery, servings)
            },
            onLoadRecipeHelp = onLoadRecipeHelp,
            onAskShifoAboutRecipe = if (onAskShifoAboutRecipe != null) {
                { recipeItem ->
                    onClearRecipeHelp()
                    onSelectSearchSavedRecipe(null)
                    onCloseSearch()
                    onAskShifoAboutRecipe(recipeItem)
                }
            } else null,
            onSubmitReview = { rating, comment ->
                onSubmitRecipeReview(savedDiscovery.id, rating, comment)
            },
            onDismiss = {
                onClearRecipeHelp()
                onSelectSearchSavedRecipe(null)
            }
        )
    }

    searchSelectedUser?.let { profile ->
        AlertDialog(
            onDismissRequest = { onSelectSearchUser(null) },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(profile.displayName.ifBlank { "Member" }, fontWeight = FontWeight.Bold)
                    if (profile.subscriptionTier in listOf("MONTHLY", "YEARLY")) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.Verified, contentDescription = "Premium", tint = SkyBlue, modifier = Modifier.size(18.dp))
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = profile.bio.ifBlank {
                            if (isArabic) "عضو في مجتمع نواشف الصحي" else "Active member in Nawashef community"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSelectSearchUser(null)
                        onCloseSearch()
                        onOpenCommunity()
                    }
                ) {
                    Text(if (isArabic) "عرض في المجتمع" else "View in Community")
                }
            },
            dismissButton = {
                TextButton(onClick = { onSelectSearchUser(null) }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }
}
