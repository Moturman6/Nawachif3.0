package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.NawashefAiService
import com.example.data.billing.NawashefBillingManager
import com.example.data.billing.findActivity
import com.example.data.firebase.NawashefAdminRepository
import com.example.data.firebase.NawashefGlobalCatalogRepository
import com.example.data.firebase.NawashefRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.local.LocalAppSettings
import com.example.data.local.NotificationHelper
import com.example.data.local.OnboardingDraft
import com.example.data.local.UserPreferencesStore
import com.example.data.model.AccountStatus
import com.example.data.model.ActivityLevel
import com.example.data.model.AppLanguage
import com.example.data.model.CookingSessionState
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FoodIngredientItem
import com.example.data.model.Gender
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionCalculator
import com.example.data.model.NutritionGoal
import com.example.data.model.PublicProfile
import com.example.data.model.SavedRecipe
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.components.FloatingDockOverlayCluster
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassSkeletonCard
import com.example.ui.components.MainNavTab
import com.example.ui.components.NavShortcutAction
import com.example.ui.components.NawashefAtmosphericBackground
import com.example.ui.components.NawashefFloatingTopBar
import com.example.ui.components.ProfilePushDrawerHost
import com.example.ui.components.QuickActionType
import com.example.ui.components.ShrinkingFloatingPillNav
import com.example.ui.components.rememberNawashefBottomNavScrollBehavior
import com.example.ui.components.rememberNawashefTopBarScrollBehavior
import com.example.ui.screens.AdminCenterScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CookingModeSheet
import com.example.ui.screens.FavoritesAnalysisScreen
import com.example.ui.screens.GuestPreviewShell
import com.example.ui.screens.LoginGateScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShifoScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

const val ROUTE_HOME = "home"
const val ROUTE_MAIN_TABS = "main_tabs"
const val ROUTE_PROFILE = "profile"
const val ROUTE_COMMUNITY = "community"
const val ROUTE_SCANNER = "scanner"
const val ROUTE_PERFORMANCE = "performance"
const val ROUTE_SETTINGS = "settings"
const val ROUTE_SHIFO = "shifo"
const val ROUTE_NOTIFICATIONS = "notifications"
const val ROUTE_SUBSCRIPTION = "subscription"
const val ROUTE_FAVORITES_ANALYSIS = "favorites_analysis"
const val ROUTE_ADMIN_CENTER = "admin_center"
const val ROUTE_LOGIN_GATE = "login_gate"
const val ROUTE_PRE_ENTRY_QUESTIONNAIRE = "pre_entry_questionnaire"
const val ROUTE_PRE_ENTRY_ANALYSIS = "pre_entry_analysis"
private const val GUEST_PREFS_ID = "guest_local"

@Composable
fun NawashefApp(
    prefsStore: UserPreferencesStore,
    settings: LocalAppSettings,
    pendingDeepLinkRoute: String? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isArabic = LocalIsArabic.current
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var guestRoute by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPlayBillingPlan by rememberSaveable { mutableStateOf<String?>(null) }
    var openPreferencesAfterSignIn by rememberSaveable { mutableStateOf(false) }
    var preEntryActionState by remember { mutableStateOf<ActionState>(ActionState.Idle) }
    var preEntryAccount by remember { mutableStateOf<UserAccount?>(null) }

    LaunchedEffect(Unit) {
        val savedSnap = prefsStore.loadCompletedPreferencesSnapshot(GUEST_PREFS_ID)
        if (savedSnap != null && preEntryAccount == null) {
            val goal = NutritionGoal.fromRaw(savedSnap.nutritionGoal)
            val gender = Gender.fromRaw(savedSnap.gender)
            val activity = ActivityLevel.fromRaw(savedSnap.activityLevel)
            val targets = NutritionCalculator.calculateTargetsOptional(
                age = NawashefHelpers.parseNormalizedInt(savedSnap.age),
                heightCm = NawashefHelpers.parseNormalizedDouble(savedSnap.heightCm),
                weightKg = NawashefHelpers.parseNormalizedDouble(savedSnap.weightKg),
                gender = gender,
                activityLevel = activity,
                goal = goal
            )
            preEntryAccount = UserAccount(
                userId = GUEST_PREFS_ID,
                age = NawashefHelpers.parseNormalizedInt(savedSnap.age),
                heightCm = NawashefHelpers.parseNormalizedDouble(savedSnap.heightCm),
                weightKg = NawashefHelpers.parseNormalizedDouble(savedSnap.weightKg),
                gender = gender.name,
                nutritionGoal = goal.name,
                detailedGoal = savedSnap.detailedGoal,
                activityLevel = activity.name,
                dietaryStyle = savedSnap.dietaryStyle,
                allergies = if (savedSnap.noKnownAllergies) emptyList() else savedSnap.allergies,
                healthConditions = savedSnap.conditionsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                favoriteFoods = savedSnap.favoriteFoods,
                avoidedFoods = savedSnap.dislikedFoods,
                preferredCuisines = savedSnap.preferredCuisines,
                dailyCalorieTarget = targets.calories,
                dailyProteinTarget = targets.proteinG,
                dailyCarbsTarget = targets.carbsG,
                dailyFatTarget = targets.fatG,
                dailyWaterTargetCups = targets.waterCups,
                allowHealthDataInAi = savedSnap.allowHealthDataInAi,
                onboardingCompleted = true,
                onboardingStatus = "completed"
            )
        }
    }

    val onThemeChange: (ThemeMode) -> Unit = { mode ->
        scope.launch { prefsStore.setThemeMode(mode) }
    }
    val onLanguageChange: (AppLanguage) -> Unit = { lang ->
        scope.launch { prefsStore.setLanguage(lang) }
    }
    val onReducedMotionChange: (Boolean) -> Unit = { enabled ->
        scope.launch { prefsStore.setReducedMotion(enabled) }
    }

    fun startGoogleAuthFromPreEntry(planAfterAuth: String? = null, openPrefsAfterAuth: Boolean = false) {
        pendingPlayBillingPlan = planAfterAuth
        if (openPrefsAfterAuth) openPreferencesAfterSignIn = true
        preEntryActionState = ActionState.Loading
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                preEntryActionState = ActionState.Idle
                guestRoute = null
            },
            onAuthError = { msg ->
                openPreferencesAfterSignIn = false
                preEntryActionState = ActionState.Error(msg)
            },
            scope = scope,
            onAuthCancelled = {
                openPreferencesAfterSignIn = false
                preEntryActionState = ActionState.Error(
                    if (isArabic) "تم إلغاء تسجيل الدخول عبر Google." else "Google sign-in was cancelled."
                )
            }
        )
    }

    val signedInUser = currentUser
    if (signedInUser == null) {
        val activeGuestRoute = guestRoute
        when (activeGuestRoute) {
            null -> {
                AuthScreen(
                    themeMode = settings.themeMode,
                    language = settings.language,
                    onThemeChange = onThemeChange,
                    onLanguageChange = onLanguageChange,
                    onBrowseAsGuest = {
                        guestRoute = if (preEntryAccount != null) ROUTE_HOME else ROUTE_LOGIN_GATE
                    },
                    onOpenPremiumPreview = {
                        guestRoute = if (preEntryAccount != null) ROUTE_SUBSCRIPTION else ROUTE_LOGIN_GATE
                    },
                    onCompleteOnboardingSlides = {
                        guestRoute = ROUTE_LOGIN_GATE
                    },
                    onAuthSuccess = { guestRoute = null }
                )
            }
            ROUTE_LOGIN_GATE -> {
                BackHandler { guestRoute = null }
                LoginGateScreen(
                    themeMode = settings.themeMode,
                    language = settings.language,
                    actionState = preEntryActionState,
                    onBack = { guestRoute = null },
                    onThemeChange = onThemeChange,
                    onLanguageChange = onLanguageChange,
                    onGoogleSignIn = { startGoogleAuthFromPreEntry(planAfterAuth = null, openPrefsAfterAuth = true) },
                    onContinueAsGuest = { guestRoute = ROUTE_PRE_ENTRY_QUESTIONNAIRE }
                )
            }
            ROUTE_PRE_ENTRY_QUESTIONNAIRE -> {
                BackHandler { guestRoute = ROUTE_LOGIN_GATE }
                OnboardingScreen(
                    account = preEntryAccount ?: UserAccount(userId = GUEST_PREFS_ID),
                    themeMode = settings.themeMode,
                    language = settings.language,
                    isSaving = false,
                    prefsStore = prefsStore,
                    isEditing = preEntryAccount != null,
                    onBackExit = { guestRoute = ROUTE_LOGIN_GATE },
                    onThemeToggle = {
                        onThemeChange(if (settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
                    },
                    onLanguageSelect = onLanguageChange,
                    onCompleteOnboarding = { completedAccount ->
                        val finalized = completedAccount.copy(
                            userId = GUEST_PREFS_ID,
                            onboardingCompleted = true,
                            onboardingStatus = "completed"
                        )
                        preEntryAccount = finalized
                        scope.launch {
                            prefsStore.setOnboardingCompleted(GUEST_PREFS_ID, true)
                            prefsStore.saveCompletedPreferencesSnapshot(
                                GUEST_PREFS_ID,
                                OnboardingDraft(
                                    step = 7,
                                    detailedGoal = finalized.detailedGoal,
                                    nutritionGoal = finalized.nutritionGoal,
                                    dietaryStyle = finalized.dietaryStyle,
                                    allergies = finalized.allergies,
                                    noKnownAllergies = finalized.allergies.isEmpty(),
                                    favoriteFoods = finalized.favoriteFoods,
                                    dislikedFoods = finalized.avoidedFoods,
                                    preferredCuisines = finalized.preferredCuisines,
                                    activityLevel = finalized.activityLevel,
                                    age = finalized.age?.toString().orEmpty(),
                                    heightCm = finalized.heightCm?.toString().orEmpty(),
                                    weightKg = finalized.weightKg?.toString().orEmpty(),
                                    gender = finalized.gender,
                                    conditionsText = finalized.healthConditions.joinToString(", "),
                                    allowHealthDataInAi = finalized.allowHealthDataInAi
                                )
                            )
                        }
                        guestRoute = ROUTE_PRE_ENTRY_ANALYSIS
                    }
                )
            }
            ROUTE_PRE_ENTRY_ANALYSIS -> {
                val activePreEntry = preEntryAccount ?: UserAccount(userId = GUEST_PREFS_ID, onboardingCompleted = true)
                BackHandler { guestRoute = ROUTE_PRE_ENTRY_QUESTIONNAIRE }
                NawashefAtmosphericBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0),
                        topBar = {
                            NawashefFloatingTopBar(
                                brandTitle = if (isArabic) "تحليل تفضيلاتي" else "Preferences Analysis",
                                subtitle = if (isArabic) "ملفك الغذائي المخصص" else "Personalized profile summary",
                                showBack = true,
                                themeMode = settings.themeMode,
                                language = settings.language,
                                unreadNotificationsCount = 0,
                                onBack = { guestRoute = ROUTE_PRE_ENTRY_QUESTIONNAIRE },
                                onLogoClick = { guestRoute = ROUTE_SUBSCRIPTION },
                                onLanguageSelect = onLanguageChange,
                                onThemeToggle = {
                                    onThemeChange(if (settings.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK)
                                },
                                onNotificationsClick = { guestRoute = ROUTE_SUBSCRIPTION }
                            )
                        }
                    ) { postPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = postPadding.calculateTopPadding()),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                                FavoritesAnalysisScreen(
                                    account = activePreEntry,
                                    savedRecipes = emptyList(),
                                    meals = emptyList(),
                                    favoritesAnalysisState = null,
                                    isPostOnboardingFlow = true,
                                    onReanalyzePreferences = { _, _ -> },
                                    onAskShifoWithPrompt = { startGoogleAuthFromPreEntry(null) },
                                    onEditPreferences = { guestRoute = ROUTE_PRE_ENTRY_QUESTIONNAIRE },
                                    onShowPersonalizedRecipes = { guestRoute = ROUTE_SUBSCRIPTION },
                                    onSaveDiscoveryRecipe = { startGoogleAuthFromPreEntry(null) },
                                    onLogDiscoveryRecipe = { startGoogleAuthFromPreEntry(null) }
                                )
                            }
                        }
                    }
                }
            }
            ROUTE_SUBSCRIPTION -> {
                BackHandler {
                    guestRoute = if (preEntryAccount != null) ROUTE_PRE_ENTRY_ANALYSIS else ROUTE_PRE_ENTRY_QUESTIONNAIRE
                }
                NawashefAtmosphericBackground {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                            SubscriptionScreen(
                                account = preEntryAccount,
                                subscription = null,
                                paymentTransactionsState = UiState.Success(emptyList()),
                                payTabsCheckout = null,
                                actionState = preEntryActionState,
                                isGuest = true,
                                applySafeInsets = true,
                                onRequestSignIn = { startGoogleAuthFromPreEntry(null) },
                                onLaunchPlayBilling = { plan -> startGoogleAuthFromPreEntry(plan) },
                                onStartCheckout = { plan -> startGoogleAuthFromPreEntry(plan) },
                                onVerifyPayment = {},
                                onSyncSubscription = {},
                                onCancelSubscription = {},
                                onClearCheckout = {},
                                onDismiss = { guestRoute = ROUTE_HOME }
                            )
                        }
                    }
                }
            }
            else -> {
                GuestPreviewShell(
                    prefsStore = prefsStore,
                    settings = settings,
                    initialRoute = activeGuestRoute,
                    preEntryAccount = preEntryAccount,
                    onThemeChange = onThemeChange,
                    onLanguageChange = onLanguageChange,
                    onRequestSignIn = { startGoogleAuthFromPreEntry(null) }
                )
            }
        }
    } else {
        key(signedInUser.uid) {
            AuthenticatedNawashefShell(
                firebaseUser = signedInUser,
                prefsStore = prefsStore,
                settings = settings,
                pendingDeepLinkRoute = pendingDeepLinkRoute,
                pendingPlayBillingPlan = pendingPlayBillingPlan,
                openPreferencesOnSignIn = openPreferencesAfterSignIn,
                pendingPreEntryAccount = preEntryAccount,
                onPreEntryAccountConsumed = {
                    preEntryAccount = null
                    scope.launch {
                        prefsStore.clearCompletedPreferencesSnapshot(GUEST_PREFS_ID)
                        prefsStore.setOnboardingCompleted(GUEST_PREFS_ID, false)
                    }
                },
                onPreferencesOnSignInConsumed = { openPreferencesAfterSignIn = false },
                onPendingPlayBillingConsumed = { pendingPlayBillingPlan = null },
                onDeepLinkConsumed = onDeepLinkConsumed,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onReducedMotionChange = onReducedMotionChange
            )
        }
    }
}

@Composable
private fun AuthenticatedNawashefShell(
    firebaseUser: FirebaseUser,
    prefsStore: UserPreferencesStore,
    settings: LocalAppSettings,
    pendingDeepLinkRoute: String?,
    pendingPlayBillingPlan: String?,
    openPreferencesOnSignIn: Boolean,
    pendingPreEntryAccount: UserAccount?,
    onPreEntryAccountConsumed: () -> Unit,
    onPreferencesOnSignInConsumed: () -> Unit,
    onPendingPlayBillingConsumed: () -> Unit,
    onDeepLinkConsumed: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: NawashefViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val coreRepo = NawashefRepository(app)
                val billingMgr = NawashefBillingManager(app) { purchaseToken, productId, plan, orderId ->
                    coreRepo.verifyGooglePlayPurchase(
                        purchaseToken = purchaseToken,
                        productId = productId,
                        plan = plan,
                        orderId = orderId
                    )
                }
                NawashefViewModel(
                    repository = coreRepo,
                    aiService = NawashefAiService(),
                    currentUserId = firebaseUser.uid,
                    firebaseUser = firebaseUser,
                    adminRepository = NawashefAdminRepository(app, coreRepo),
                    billingManager = billingMgr,
                    globalCatalogRepository = NawashefGlobalCatalogRepository()
                )
            }
        }
    )

    val userState by vm.userState.collectAsStateWithLifecycle()
    val mealsState by vm.mealsState.collectAsStateWithLifecycle()
    val dailyLogsState by vm.dailyLogsState.collectAsStateWithLifecycle()
    val savedRecipesState by vm.savedRecipesState.collectAsStateWithLifecycle()
    val shifoMessagesState by vm.shifoMessagesState.collectAsStateWithLifecycle()
    val notificationsState by vm.notificationsState.collectAsStateWithLifecycle()
    val communityPostsState by vm.communityPostsState.collectAsStateWithLifecycle()
    val publicProfilesState by vm.publicProfilesState.collectAsStateWithLifecycle()
    val followsState by vm.followsState.collectAsStateWithLifecycle()
    val blockedUsersState by vm.blockedUsersState.collectAsStateWithLifecycle()
    val subscriptionState by vm.subscriptionState.collectAsStateWithLifecycle()
    val playCatalogByPlan by vm.playCatalogByPlan.collectAsStateWithLifecycle()
    val playEntitlement by vm.playEntitlement.collectAsStateWithLifecycle()
    val paymentTransactionsState by vm.paymentTransactionsState.collectAsStateWithLifecycle()
    val likedPostIds by vm.likedPostIds.collectAsStateWithLifecycle()
    val shifoStreamingText by vm.shifoStreamingText.collectAsStateWithLifecycle()
    val shifoThinking by vm.shifoThinking.collectAsStateWithLifecycle()
    val shifoError by vm.shifoError.collectAsStateWithLifecycle()
    val scannerState by vm.scannerState.collectAsStateWithLifecycle()
    val scannerQuota by vm.scannerQuota.collectAsStateWithLifecycle()
    val ingredientDetectionState by vm.ingredientDetectionState.collectAsStateWithLifecycle()
    val confirmedIngredients by vm.confirmedIngredients.collectAsStateWithLifecycle()
    val ingredientRecipesState by vm.ingredientRecipesState.collectAsStateWithLifecycle()
    val healthConnectState by vm.healthConnectState.collectAsStateWithLifecycle()
    val activeCookingSession by vm.activeCookingSession.collectAsStateWithLifecycle()
    val favoritesAnalysisState by vm.favoritesAnalysisState.collectAsStateWithLifecycle()
    val recipeHelpState by vm.recipeHelpState.collectAsStateWithLifecycle()
    val actionState by vm.actionState.collectAsStateWithLifecycle()
    val payTabsCheckout by vm.payTabsCheckout.collectAsStateWithLifecycle()
    val exportedJson by vm.exportedJson.collectAsStateWithLifecycle()
    val adminStats by vm.adminStats.collectAsStateWithLifecycle()
    val adminReports by vm.adminReports.collectAsStateWithLifecycle()
    val adminAuditLogs by vm.adminAuditLogs.collectAsStateWithLifecycle()
    val adminTransactions by vm.adminTransactions.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdminState.collectAsStateWithLifecycle()
    val adminRole by vm.adminRoleState.collectAsStateWithLifecycle()
    val adminOverview by vm.adminOverview.collectAsStateWithLifecycle()
    val adminUsers by vm.adminUsers.collectAsStateWithLifecycle()
    val adminSelectedUserDetail by vm.adminSelectedUserDetail.collectAsStateWithLifecycle()
    val adminRefunds by vm.adminRefunds.collectAsStateWithLifecycle()
    val adminAiLogs by vm.adminAiLogs.collectAsStateWithLifecycle()
    val adminErrorLogs by vm.adminErrorLogs.collectAsStateWithLifecycle()
    val adminSystemEvents by vm.adminSystemEvents.collectAsStateWithLifecycle()
    val adminBroadcasts by vm.adminBroadcasts.collectAsStateWithLifecycle()
    val adminLoading by vm.adminLoading.collectAsStateWithLifecycle()
    val adminError by vm.adminError.collectAsStateWithLifecycle()
    val globalCuisines by vm.globalCuisinesState.collectAsStateWithLifecycle()
    val globalRecipes by vm.globalRecipesState.collectAsStateWithLifecycle()
    val bulkImportResult by vm.bulkRecipeImportResult.collectAsStateWithLifecycle()
    val recentSearches by prefsStore.recentSearchesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    val persistedOnboardingCompleted by prefsStore
        .isOnboardingCompletedFlow(firebaseUser.uid)
        .collectAsStateWithLifecycle(initialValue = false)

    val shellScope = rememberCoroutineScope()
    var localOnboardingCompleted by rememberSaveable(firebaseUser.uid) { mutableStateOf(false) }
    var showPostOnboardingAnalysis by rememberSaveable(firebaseUser.uid) { mutableStateOf(false) }
    var isEditingPreferences by rememberSaveable(firebaseUser.uid) { mutableStateOf(false) }
    var pendingPostAnalysisRoute by rememberSaveable(firebaseUser.uid) { mutableStateOf<String?>(null) }
    var cachedAccount by remember(firebaseUser.uid) {
        mutableStateOf<com.example.data.model.UserAccount?>(null)
    }

    // Bounce-back guard: once onboarding is completed locally or persisted, never let a stale snapshot revert it to false.
    LaunchedEffect(userState, persistedOnboardingCompleted) {
        val loaded = (userState as? UiState.Success)?.data
        if (loaded != null) {
            val completedAnywhere = localOnboardingCompleted ||
                persistedOnboardingCompleted ||
                loaded.onboardingCompleted ||
                loaded.onboardingStatus == "completed"
            cachedAccount = if (completedAnywhere && !loaded.onboardingCompleted) {
                loaded.copy(onboardingCompleted = true, onboardingStatus = "completed")
            } else {
                loaded
            }
            if (loaded.onboardingCompleted || loaded.onboardingStatus == "completed") {
                localOnboardingCompleted = true
                if (!persistedOnboardingCompleted) {
                    prefsStore.setOnboardingCompleted(firebaseUser.uid, true)
                }
            }
        }
    }

    val toggleThemeOpposite: () -> Unit = {
        onThemeChange(if (glass.isDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    LaunchedEffect(firebaseUser.uid) {
        vm.syncSubscription()
        vm.refreshScannerQuota()
    }

    val resolvedAccount = (userState as? UiState.Success)?.data ?: cachedAccount
    if (resolvedAccount == null) {
        when (val uState = userState) {
            is UiState.Error -> {
                NawashefAtmosphericBackground {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassCard(elevated = true, modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (isArabic) "تعذر تحميل ملفك الشخصي" else "Could not load your profile",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = uState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.error
                                )
                                Spacer(Modifier.height(4.dp))
                                GlassActionButton(
                                    text = if (isArabic) "تسجيل الخروج" else "Sign Out",
                                    onClick = { signOutUser(credentialManager, shellScope) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                return
            }
            else -> {
                NawashefAtmosphericBackground {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSkeletonCard(height = 180.dp, modifier = Modifier.widthIn(max = 460.dp))
                    }
                }
                return
            }
        }
    }

    val loadedAccount = resolvedAccount
    LaunchedEffect(loadedAccount.userId, pendingPreEntryAccount) {
        if (pendingPreEntryAccount != null &&
            !loadedAccount.onboardingCompleted &&
            loadedAccount.onboardingStatus != "completed" &&
            !localOnboardingCompleted
        ) {
            val merged = loadedAccount.copy(
                age = pendingPreEntryAccount.age ?: loadedAccount.age,
                heightCm = pendingPreEntryAccount.heightCm ?: loadedAccount.heightCm,
                weightKg = pendingPreEntryAccount.weightKg ?: loadedAccount.weightKg,
                gender = pendingPreEntryAccount.gender,
                nutritionGoal = pendingPreEntryAccount.nutritionGoal,
                detailedGoal = pendingPreEntryAccount.detailedGoal,
                activityLevel = pendingPreEntryAccount.activityLevel,
                dietaryStyle = pendingPreEntryAccount.dietaryStyle,
                allergies = pendingPreEntryAccount.allergies,
                healthConditions = pendingPreEntryAccount.healthConditions,
                favoriteFoods = pendingPreEntryAccount.favoriteFoods,
                avoidedFoods = pendingPreEntryAccount.avoidedFoods,
                preferredCuisines = pendingPreEntryAccount.preferredCuisines,
                dailyCalorieTarget = pendingPreEntryAccount.dailyCalorieTarget,
                dailyProteinTarget = pendingPreEntryAccount.dailyProteinTarget,
                dailyCarbsTarget = pendingPreEntryAccount.dailyCarbsTarget,
                dailyFatTarget = pendingPreEntryAccount.dailyFatTarget,
                dailyWaterTargetCups = pendingPreEntryAccount.dailyWaterTargetCups,
                allowHealthDataInAi = pendingPreEntryAccount.allowHealthDataInAi,
                onboardingCompleted = true,
                onboardingStatus = "completed"
            )
            cachedAccount = merged
            localOnboardingCompleted = true
            prefsStore.setOnboardingCompleted(firebaseUser.uid, true)
            vm.updateUserProfile(
                updated = merged,
                successMsg = if (isArabic) "تم مزامنة خطتك الغذائية" else "Nutrition plan synced"
            )
            onPreEntryAccountConsumed()
        }
    }

    val accountStatus = AccountStatus.fromRaw(loadedAccount.accountStatus)
    val isSuspendedActive = accountStatus == AccountStatus.SUSPENDED &&
        (loadedAccount.suspendedUntil == null || loadedAccount.suspendedUntil.toDate().time > System.currentTimeMillis())
    if (accountStatus == AccountStatus.BANNED || isSuspendedActive) {
        AccountLockoutGateCard(
            account = loadedAccount,
            status = accountStatus,
            isArabic = isArabic,
            onSignOut = { signOutUser(credentialManager, shellScope) }
        )
        return
    }
    var showPreferencesImmediatelyAfterSignIn by rememberSaveable(firebaseUser.uid) {
        mutableStateOf(openPreferencesOnSignIn)
    }
    LaunchedEffect(openPreferencesOnSignIn) {
        if (openPreferencesOnSignIn) {
            showPreferencesImmediatelyAfterSignIn = true
            onPreferencesOnSignInConsumed()
        }
    }

    val isOnboardingDone = localOnboardingCompleted ||
        persistedOnboardingCompleted ||
        loadedAccount.onboardingCompleted ||
        loadedAccount.onboardingStatus == "completed"
    val needsQuestionnaire = !isOnboardingDone
    if (needsQuestionnaire || isEditingPreferences || showPreferencesImmediatelyAfterSignIn) {
        val currentRecipesForAnalysis = (savedRecipesState as? UiState.Success)?.data.orEmpty()
        val canExitEditing = isEditingPreferences || (showPreferencesImmediatelyAfterSignIn && isOnboardingDone)
        OnboardingScreen(
            account = loadedAccount,
            themeMode = settings.themeMode,
            language = settings.language,
            isSaving = actionState is ActionState.Loading,
            prefsStore = prefsStore,
            isEditing = canExitEditing,
            onBackExit = if (canExitEditing) {
                {
                    isEditingPreferences = false
                    showPreferencesImmediatelyAfterSignIn = false
                }
            } else null,
            onThemeToggle = toggleThemeOpposite,
            onLanguageSelect = onLanguageChange,
            onCompleteOnboarding = { completedAccount ->
                val finalized = completedAccount.copy(
                    onboardingCompleted = true,
                    onboardingStatus = "completed"
                )
                cachedAccount = finalized
                localOnboardingCompleted = true
                isEditingPreferences = false
                showPreferencesImmediatelyAfterSignIn = false
                showPostOnboardingAnalysis = true
                shellScope.launch {
                    prefsStore.setOnboardingCompleted(firebaseUser.uid, true)
                    prefsStore.clearOnboardingDraft(firebaseUser.uid)
                }
                vm.runFavoritesAnalysis(finalized, currentRecipesForAnalysis, isArabic)
                vm.updateUserProfile(
                    updated = finalized,
                    successMsg = if (isArabic) "تم حفظ خطتك الغذائية بنجاح" else "Nutrition plan saved"
                )
            }
        )
        return
    }
    if (showPostOnboardingAnalysis) {
        val postMeals = (mealsState as? UiState.Success)?.data.orEmpty()
        val postRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()
        BackHandler {
            showPostOnboardingAnalysis = false
        }
        NawashefAtmosphericBackground {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                topBar = {
                    NawashefFloatingTopBar(
                        brandTitle = if (isArabic) "تحليل تفضيلاتي" else "Favorites Analysis",
                        subtitle = if (isArabic) "ملفك الغذائي المخصص" else "Personalized profile summary",
                        showBack = true,
                        themeMode = settings.themeMode,
                        language = settings.language,
                        unreadNotificationsCount = 0,
                        onBack = { showPostOnboardingAnalysis = false },
                        onLogoClick = { showPostOnboardingAnalysis = false },
                        onLanguageSelect = onLanguageChange,
                        onThemeToggle = toggleThemeOpposite,
                        onNotificationsClick = {
                            pendingPostAnalysisRoute = ROUTE_NOTIFICATIONS
                            showPostOnboardingAnalysis = false
                        }
                    )
                }
            ) { postPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = postPadding.calculateTopPadding()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                        FavoritesAnalysisScreen(
                            account = loadedAccount,
                            savedRecipes = postRecipes,
                            meals = postMeals,
                            favoritesAnalysisState = favoritesAnalysisState,
                            recipeHelpState = recipeHelpState,
                            isPostOnboardingFlow = true,
                            onReanalyzePreferences = { acc, recipes ->
                                vm.runFavoritesAnalysis(acc, recipes, isArabic, postMeals)
                            },
                            onAutoAnalyzeOnOpen = {
                                vm.runFavoritesAnalysis(loadedAccount, postRecipes, isArabic, postMeals)
                            },
                            onAskShifoWithPrompt = {
                                pendingPostAnalysisRoute = ROUTE_SHIFO
                                showPostOnboardingAnalysis = false
                            },
                            onEditPreferences = {
                                showPostOnboardingAnalysis = false
                                isEditingPreferences = true
                            },
                            onShowPersonalizedRecipes = { showPostOnboardingAnalysis = false },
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
                            onLoadRecipeHelp = { rec ->
                                vm.loadRecipeCookingHelp(
                                    title = rec.title(isArabic),
                                    cuisine = rec.cuisine(isArabic),
                                    ingredients = rec.ingredients(isArabic),
                                    steps = rec.steps(isArabic),
                                    isArabic = isArabic
                                )
                            },
                            onClearRecipeHelp = { vm.clearRecipeHelp() },
                            onAskShifoAboutRecipe = { rec ->
                                val prompt = if (isArabic) {
                                    "أريد مساعدتك في طبخ وصفة «${rec.title(true)}» (${rec.cuisine(true)}). المكونات: ${rec.ingredients(true).joinToString("، ")}. ما أهم النصائح والخطوات لنضج مثالي؟"
                                } else {
                                    "Help me cook \"${rec.title(false)}\" (${rec.cuisine(false)}). Ingredients: ${rec.ingredients(false).joinToString(", ")}. What are the key chef tips and doneness cues?"
                                }
                                vm.sendShifoMessage(prompt, isArabic)
                                pendingPostAnalysisRoute = ROUTE_SHIFO
                                showPostOnboardingAnalysis = false
                            }
                        )
                    }
                }
            }
        }
        return
    }

    // Pre-Entry Subscriptions Gate right before entering the Main App
    val subscriptionLoaded = subscriptionState !is UiState.Loading
    val currentSubRecord = (subscriptionState as? UiState.Success)?.data
    val hasActiveSubscription = currentSubRecord?.status == "ACTIVE" ||
        loadedAccount.subscriptionStatus == "ACTIVE" ||
        playEntitlement.isActive
    var dismissedPreEntrySubscription by rememberSaveable(firebaseUser.uid) { mutableStateOf(false) }

    LaunchedEffect(pendingPlayBillingPlan, activity) {
        if (!pendingPlayBillingPlan.isNullOrBlank() && activity != null) {
            val targetPlan = pendingPlayBillingPlan
            onPendingPlayBillingConsumed()
            vm.launchGooglePlaySubscription(activity, targetPlan, isArabic)
        }
    }

    if (!hasActiveSubscription && subscriptionLoaded && !dismissedPreEntrySubscription && pendingDeepLinkRoute == null) {
        val gateTransactions = paymentTransactionsState
        BackHandler { dismissedPreEntrySubscription = true }
        NawashefAtmosphericBackground {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                    SubscriptionScreen(
                        account = loadedAccount,
                        subscription = currentSubRecord,
                        paymentTransactionsState = gateTransactions,
                        payTabsCheckout = payTabsCheckout,
                        playCatalogByPlan = playCatalogByPlan,
                        actionState = actionState,
                        isGuest = false,
                        applySafeInsets = true,
                        onLaunchPlayBilling = { plan ->
                            vm.launchGooglePlaySubscription(activity, plan, isArabic)
                        },
                        onStartCheckout = { plan -> vm.startPayTabsCheckout(plan) },
                        onVerifyPayment = { tranRef -> vm.verifyPayTabsPayment(tranRef) },
                        onSyncSubscription = { vm.syncSubscription() },
                        onCancelSubscription = { vm.cancelSubscription(isArabic) },
                        onClearCheckout = { vm.clearPayTabsCheckout() },
                        onRequestRefund = { tx, reason ->
                            vm.submitRefundRequest(
                                tx = tx,
                                reason = reason,
                                successMsg = if (isArabic) "تم إرسال طلب الاسترداد للمراجعة" else "Refund request submitted"
                            )
                        },
                        onDismiss = { dismissedPreEntrySubscription = true }
                    )
                }
            }
        }
        return
    }

    LaunchedEffect(
        loadedAccount.notificationsEnabled,
        loadedAccount.waterRemindersEnabled,
        loadedAccount.mealRemindersEnabled,
        isArabic
    ) {
        NotificationHelper.syncScheduledReminders(
            context = context,
            notificationsEnabled = loadedAccount.notificationsEnabled,
            waterRemindersEnabled = loadedAccount.waterRemindersEnabled,
            mealRemindersEnabled = loadedAccount.mealRemindersEnabled,
            isArabic = isArabic
        )
    }

    val unreadCount = remember(notificationsState) {
        (notificationsState as? UiState.Success)?.data?.count { !it.readFlag } ?: 0
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionState) {
        when (val state = actionState) {
            is ActionState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                vm.clearActionState()
            }
            is ActionState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                vm.clearActionState()
            }
            else -> Unit
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_MAIN_TABS
    val pagerState = rememberPagerState(initialPage = 0) { MainNavTab.entries.size }

    val topBarScrollBehavior = rememberNawashefTopBarScrollBehavior()
    val bottomNavScrollBehavior = rememberNawashefBottomNavScrollBehavior()

    LaunchedEffect(currentRoute, pagerState.currentPage) {
        topBarScrollBehavior.expand(settings.reducedMotion)
        bottomNavScrollBehavior.expand()
    }

    var expandedActionMenu by remember { mutableStateOf(false) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var shortcutSignal by remember { mutableStateOf<Pair<Long, NavShortcutAction>?>(null) }

    var showQuickLogMealDialog by remember { mutableStateOf(false) }
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var searchSelectedFood by remember { mutableStateOf<FoodIngredientItem?>(null) }
    var searchSelectedRecipe by remember { mutableStateOf<DiscoveryRecipe?>(null) }
    var searchSelectedSavedRecipe by remember { mutableStateOf<SavedRecipe?>(null) }
    var searchSelectedUser by remember { mutableStateOf<PublicProfile?>(null) }
    var cookingInitialPrep by remember { mutableStateOf(false) }
    var lastCookingCalories by remember { mutableStateOf(420) }
    var lastCookingProtein by remember { mutableStateOf(28.0) }
    var lastCookingCarbs by remember { mutableStateOf(42.0) }
    var lastCookingFat by remember { mutableStateOf(14.0) }

    val navigateToTab: (MainNavTab, NavShortcutAction?) -> Unit = { tab, shortcut ->
        expandedActionMenu = false
        if (shortcut == NavShortcutAction.HOME_SEARCH) {
            isSearchOpen = true
        } else if (shortcut == NavShortcutAction.HOME_WATER) {
            val currentCups = (dailyLogsState as? UiState.Success)?.data
                ?.firstOrNull { it.dateKey == vm.todayDateKey() }?.waterCups ?: 0
            vm.adjustWaterCups(currentCups, 1, context, isArabic)
        } else if (shortcut != null) {
            shortcutSignal = System.nanoTime() to shortcut
        }
        val wasOnTabs = currentRoute == ROUTE_MAIN_TABS
        if (!wasOnTabs) {
            navController.popBackStack(ROUTE_MAIN_TABS, inclusive = false)
        }
        shellScope.launch {
            if (wasOnTabs && !settings.reducedMotion) {
                pagerState.animateScrollToPage(tab.ordinal)
            } else {
                pagerState.scrollToPage(tab.ordinal)
            }
        }
    }

    val navigateHome: () -> Unit = { navigateToTab(MainNavTab.HOME, null) }

    val navigateToOverlay: (String) -> Unit = { route ->
        expandedActionMenu = false
        if (currentRoute != route) {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val autoEstimateMeal: suspend (String, String, MealType) -> Result<com.example.data.model.ManualMealEstimate> = { title, serving, type ->
        vm.estimateManualMealSuspend(title, serving, type, isArabic)
    }

    val loadRecipeHelp: (DiscoveryRecipe) -> Unit = { rec ->
        vm.loadRecipeCookingHelp(
            title = rec.title(isArabic),
            cuisine = rec.cuisine(isArabic),
            ingredients = rec.ingredients(isArabic),
            steps = rec.steps(isArabic),
            isArabic = isArabic
        )
    }

    val clearRecipeHelp: () -> Unit = { vm.clearRecipeHelp() }

    val askShifoAboutRecipe: (DiscoveryRecipe) -> Unit = { rec ->
        val prompt = if (isArabic) {
            "أريد مساعدتك في طبخ وصفة «${rec.title(true)}» (${rec.cuisine(true)}). المكونات: ${rec.ingredients(true).joinToString("، ")}. ما أهم النصائح والخطوات لنضج مثالي؟"
        } else {
            "Help me cook \"${rec.title(false)}\" (${rec.cuisine(false)}). Ingredients: ${rec.ingredients(false).joinToString(", ")}. What are the key chef tips and doneness cues?"
        }
        vm.sendShifoMessage(prompt, isArabic)
        navigateToOverlay(ROUTE_SHIFO)
    }

    fun launchCookingFromDiscovery(recipe: DiscoveryRecipe, servings: Int = 1, prepOnly: Boolean = false) {
        cookingInitialPrep = prepOnly
        lastCookingCalories = recipe.calories
        lastCookingProtein = recipe.proteinG
        lastCookingCarbs = recipe.carbsG
        lastCookingFat = recipe.fatG
        vm.startCookingSession(
            CookingSessionState(
                recipeId = recipe.id,
                recipeTitle = recipe.title(isArabic),
                servings = servings,
                prepMinutes = recipe.prepMinutes,
                ingredients = recipe.ingredients(isArabic),
                steps = recipe.steps(isArabic)
            )
        )
    }

    fun launchCookingFromSaved(saved: SavedRecipe, prepOnly: Boolean = false) {
        cookingInitialPrep = prepOnly
        lastCookingCalories = saved.calories
        lastCookingProtein = saved.proteinG
        lastCookingCarbs = saved.carbsG
        lastCookingFat = saved.fatG
        vm.startCookingSession(
            CookingSessionState(
                recipeId = saved.id.ifBlank { saved.title },
                recipeTitle = saved.title,
                servings = 1,
                prepMinutes = saved.prepMinutes,
                ingredients = saved.ingredients,
                steps = saved.steps
            )
        )
    }

    LaunchedEffect(pendingDeepLinkRoute, pendingPostAnalysisRoute) {
        val target = pendingDeepLinkRoute ?: pendingPostAnalysisRoute
        if (!target.isNullOrBlank()) {
            val overlayRoutes = setOf(
                ROUTE_SHIFO,
                ROUTE_NOTIFICATIONS,
                ROUTE_SUBSCRIPTION,
                ROUTE_FAVORITES_ANALYSIS,
                ROUTE_SETTINGS,
                ROUTE_ADMIN_CENTER
            )
            val matchedTab = MainNavTab.entries.firstOrNull { it.route == target }
            when {
                target in overlayRoutes -> navigateToOverlay(target)
                matchedTab != null -> navigateToTab(matchedTab, null)
                target == ROUTE_HOME -> navigateHome()
            }
            if (pendingDeepLinkRoute != null) onDeepLinkConsumed()
            pendingPostAnalysisRoute = null
        }
    }

    val selectedTab = if (currentRoute == ROUTE_MAIN_TABS) {
        MainNavTab.entries.getOrElse(pagerState.currentPage) { MainNavTab.HOME }
    } else null

    val pagerPosition = if (currentRoute == ROUTE_MAIN_TABS) {
        pagerState.currentPage + pagerState.currentPageOffsetFraction
    } else null

    val isDedicatedOverlay = currentRoute == ROUTE_SHIFO ||
        currentRoute == ROUTE_NOTIFICATIONS ||
        currentRoute == ROUTE_SUBSCRIPTION ||
        currentRoute == ROUTE_FAVORITES_ANALYSIS ||
        currentRoute == ROUTE_SETTINGS ||
        currentRoute == ROUTE_ADMIN_CENTER

    val topBarTitle = when {
        currentRoute == ROUTE_SHIFO -> if (isArabic) "شيفو الذكي" else "Shifo AI"
        currentRoute == ROUTE_NOTIFICATIONS -> if (isArabic) "الإشعارات" else "Notifications"
        currentRoute == ROUTE_SUBSCRIPTION -> "nawachif Premium"
        currentRoute == ROUTE_FAVORITES_ANALYSIS -> if (isArabic) "تحليل تفضيلاتي" else "Favorites Analysis"
        currentRoute == ROUTE_SETTINGS -> if (isArabic) "الإعدادات" else "Settings"
        currentRoute == ROUTE_ADMIN_CENTER -> if (isArabic) "مركز إدارة نواشف" else "Nawashef Admin Center"
        selectedTab == MainNavTab.PERFORMANCE -> if (isArabic) "أدائي" else "My Performance"
        else -> "nawachif"
    }

    val topBarSubtitle = when {
        currentRoute == ROUTE_SHIFO -> if (isArabic) "مساعد التغذية والوصفات الصحية" else "AI Nutrition & Recipe Assistant"
        currentRoute == ROUTE_NOTIFICATIONS -> if (isArabic) "تذكيرات الماء والوجبات والمجتمع" else "Hydration, meals & community"
        currentRoute == ROUTE_SUBSCRIPTION -> if (isArabic) "الاشتراك الشهري والسنوي عبر Google Play" else "Google Play Monthly & Yearly Plans"
        currentRoute == ROUTE_FAVORITES_ANALYSIS -> if (isArabic) "تفضيلاتك وتنبيهات الحساسية" else "Tastes, cuisines & allergen alerts"
        currentRoute == ROUTE_SETTINGS -> if (isArabic) "الحساب، الخصوصية، التفضيلات والدفع" else "Account, privacy, preferences & billing"
        currentRoute == ROUTE_ADMIN_CENTER -> if (isArabic) adminRole.arLabel else adminRole.enLabel
        selectedTab == MainNavTab.PERFORMANCE -> if (isArabic) "متابعة السعرات والوزن والنشاط" else "Calories, weight, activity & history"
        else -> null
    }

    val account = (userState as? UiState.Success)?.data
    val subscription = (subscriptionState as? UiState.Success)?.data
    val meals = (mealsState as? UiState.Success)?.data.orEmpty()
    val dailyLogs = (dailyLogsState as? UiState.Success)?.data.orEmpty()
    val savedRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()
    val communityPosts = (communityPostsState as? UiState.Success)?.data.orEmpty()
    val publicProfiles = (publicProfilesState as? UiState.Success)?.data.orEmpty()
    val todayWaterCups = remember(dailyLogs, vm.todayDateKey()) {
        dailyLogs.firstOrNull { it.dateKey == vm.todayDateKey() }?.waterCups ?: 0
    }

    val topBarGreeting = remember(account?.displayName, isArabic) {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val salutation = when {
            hour < 12 -> if (isArabic) "صباح الخير" else "Good Morning"
            hour < 18 -> if (isArabic) "طاب يومك" else "Good Afternoon"
            else -> if (isArabic) "مساء الخير" else "Good Evening"
        }
        val firstName = account?.displayName?.trim()
            ?.substringBefore(" ")
            ?.takeIf { it.isNotBlank() }
            ?: if (isArabic) "صديقنا" else "Friend"
        if (isArabic) "$salutation، $firstName" else "$salutation, $firstName"
    }
    val topBarGreetingSubtitle = if (isArabic) "جاهز ليوم صحي؟" else "Ready for a healthy day?"

    val featuredRecipe = remember(account, savedRecipes, isArabic) {
        NawashefDiscoveryCatalog.personalizedSuggestions(
            account = account,
            savedRecipes = savedRecipes,
            isArabic = isArabic
        ).firstOrNull() ?: NawashefDiscoveryCatalog.recipeOfTheDay()
    }

    NawashefAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            ProfilePushDrawerHost(
                isOpen = isDrawerOpen,
                account = account,
                themeMode = settings.themeMode,
                language = settings.language,
                onDismiss = { isDrawerOpen = false },
                onOpenAccountSettings = { navigateToOverlay(ROUTE_SETTINGS) },
                onOpenDietaryPreferences = { isEditingPreferences = true },
                onOpenAllergiesEditor = { isEditingPreferences = true },
                onLanguageChange = onLanguageChange,
                onThemeChange = onThemeChange,
                onOpenSubscription = { navigateToOverlay(ROUTE_SUBSCRIPTION) },
                onOpenPrivacyAndExport = { navigateToOverlay(ROUTE_SETTINGS) },
                onOpenShifoHelp = { navigateToOverlay(ROUTE_SHIFO) },
                onSignOut = { signOutUser(credentialManager, shellScope) }
            ) {
                Scaffold(
                    modifier = Modifier
                        .nestedScroll(topBarScrollBehavior.nestedScrollConnection)
                        .nestedScroll(bottomNavScrollBehavior.nestedScrollConnection),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0),
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = if (glass.isDark) glass.glassSurfaceElevated else PrimaryBlue,
                                contentColor = PureWhite
                            )
                        }
                    },
                    topBar = {
                        NawashefFloatingTopBar(
                            brandTitle = topBarTitle,
                            subtitle = topBarSubtitle,
                            greetingTitle = if (!isDedicatedOverlay && selectedTab == MainNavTab.HOME) topBarGreeting else null,
                            greetingSubtitle = if (!isDedicatedOverlay && selectedTab == MainNavTab.HOME) topBarGreetingSubtitle else null,
                            showBack = isDedicatedOverlay,
                            themeMode = settings.themeMode,
                            language = settings.language,
                            scrollBehavior = topBarScrollBehavior,
                            unreadNotificationsCount = unreadCount,
                            onBack = { navController.popBackStack() },
                            onLogoClick = navigateHome,
                            onLanguageSelect = onLanguageChange,
                            onThemeToggle = toggleThemeOpposite,
                            onNotificationsClick = { navigateToOverlay(ROUTE_NOTIFICATIONS) }
                        )
                    },
                    bottomBar = {
                        if (!isDedicatedOverlay && !isSearchOpen) {
                            ShrinkingFloatingPillNav(
                                selectedTab = selectedTab,
                                pagerPosition = pagerPosition,
                                scrollBehavior = bottomNavScrollBehavior,
                                onTabSelected = { tab -> navigateToTab(tab, null) },
                                onShortcutSelected = { action -> navigateToTab(action.parentTab, action) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding()),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
                            NavHost(
                                navController = navController,
                                startDestination = ROUTE_MAIN_TABS,
                                enterTransition = { fadeIn() },
                                exitTransition = { fadeOut() }
                            ) {
                                composable(ROUTE_MAIN_TABS) {
                                    BackHandler(
                                        enabled = pagerState.currentPage != 0 &&
                                            !isDrawerOpen &&
                                            !isSearchOpen &&
                                            !expandedActionMenu &&
                                            !showQuickLogMealDialog &&
                                            !showCreateRecipeDialog &&
                                            searchSelectedFood == null &&
                                            searchSelectedRecipe == null &&
                                            searchSelectedSavedRecipe == null &&
                                            searchSelectedUser == null
                                    ) {
                                        navigateHome()
                                    }
                                    MainTabsPagerHost(
                                        pagerState = pagerState,
                                        firebaseUser = firebaseUser,
                                        vm = vm,
                                        settings = settings,
                                        userState = userState,
                                        mealsState = mealsState,
                                        dailyLogsState = dailyLogsState,
                                        savedRecipesState = savedRecipesState,
                                        followsState = followsState,
                                        communityPostsState = communityPostsState,
                                        publicProfilesState = publicProfilesState,
                                        blockedUsersState = blockedUsersState,
                                        likedPostIds = likedPostIds,
                                        subscriptionState = subscriptionState,
                                        paymentTransactionsState = paymentTransactionsState,
                                        favoritesAnalysisState = favoritesAnalysisState,
                                        scannerState = scannerState,
                                        scannerQuota = scannerQuota,
                                        ingredientDetectionState = ingredientDetectionState,
                                        confirmedIngredients = confirmedIngredients,
                                        ingredientRecipesState = ingredientRecipesState,
                                        healthConnectState = healthConnectState,
                                        isAdmin = isAdmin,
                                        adminStats = adminStats,
                                        adminReports = adminReports,
                                        adminAuditLogs = adminAuditLogs,
                                        adminTransactions = adminTransactions,
                                        payTabsCheckout = payTabsCheckout,
                                        exportedJson = exportedJson,
                                        shortcutSignal = shortcutSignal,
                                        onThemeChange = onThemeChange,
                                        onLanguageChange = onLanguageChange,
                                        onReducedMotionChange = onReducedMotionChange,
                                        onOpenEditPreferences = { isEditingPreferences = true },
                                        onOpenDrawer = { isDrawerOpen = true },
                                        onOpenGlobalSearch = { isSearchOpen = true },
                                        onStartCookingDiscovery = { recipe, servings ->
                                            launchCookingFromDiscovery(recipe, servings, prepOnly = false)
                                        },
                                        onStartCookingSaved = { saved ->
                                            launchCookingFromSaved(saved, prepOnly = false)
                                        },
                                        onNavigateToOverlay = navigateToOverlay,
                                        onNavigateToTab = { tab -> navigateToTab(tab, null) },
                                        adminRole = adminRole,
                                        onOpenAdminCenter = { navigateToOverlay(ROUTE_ADMIN_CENTER) },
                                        recipeHelpState = recipeHelpState,
                                        onAutoEstimateMeal = autoEstimateMeal,
                                        onLoadRecipeHelp = loadRecipeHelp,
                                        onClearRecipeHelp = clearRecipeHelp,
                                        onAskShifoAboutRecipe = askShifoAboutRecipe
                                    )
                                }

                                composable(ROUTE_SETTINGS) {
                                    SettingsScreen(
                                        account = account,
                                        themeMode = settings.themeMode,
                                        language = settings.language,
                                        reducedMotion = settings.reducedMotion,
                                        isAdmin = isAdmin,
                                        adminStats = adminStats,
                                        adminReports = adminReports,
                                        adminAuditLogs = adminAuditLogs,
                                        adminTransactions = adminTransactions,
                                        exportedJson = exportedJson,
                                        onBack = { navController.popBackStack() },
                                        onThemeChange = onThemeChange,
                                        onLanguageChange = onLanguageChange,
                                        onReducedMotionChange = onReducedMotionChange,
                                        onSaveProfile = { updated ->
                                            vm.updateUserProfile(
                                                updated = updated,
                                                successMsg = if (isArabic) "تم حفظ الإعدادات" else "Settings saved"
                                            )
                                        },
                                        onOpenEditPreferences = { isEditingPreferences = true },
                                        onOpenSubscriptionScreen = { navigateToOverlay(ROUTE_SUBSCRIPTION) },
                                        onExportData = { vm.exportUserData() },
                                        onClearExport = { vm.clearExportedJson() },
                                        onDeleteAccount = { vm.deleteAccount(onDeleted = { }) },
                                        onLoadAdminPanel = { vm.loadAdminPanel() },
                                        onResolveReport = { report, hide, status ->
                                            vm.resolveReport(report, hide, status)
                                        },
                                        adminRole = adminRole,
                                        onOpenAdminCenter = { navigateToOverlay(ROUTE_ADMIN_CENTER) },
                                        onRefreshAdminClaims = { vm.refreshAdminClaims() },
                                        onActivateOwnerBootstrap = { secret ->
                                            vm.activateOwnerBootstrap(
                                                secret = secret,
                                                successMsg = if (isArabic) "تم تفعيل صلاحية المالك بنجاح" else "Owner Admin Claim activated"
                                            )
                                        }
                                    )
                                }

                                composable(ROUTE_FAVORITES_ANALYSIS) {
                                    FavoritesAnalysisScreen(
                                        account = account,
                                        savedRecipes = savedRecipes,
                                        meals = meals,
                                        favoritesAnalysisState = favoritesAnalysisState,
                                        recipeHelpState = recipeHelpState,
                                        onReanalyzePreferences = { acc, recipes ->
                                            vm.runFavoritesAnalysis(acc, recipes, isArabic, meals)
                                        },
                                        onAutoAnalyzeOnOpen = {
                                            account?.let { acc ->
                                                vm.runFavoritesAnalysis(acc, savedRecipes, isArabic, meals)
                                            }
                                        },
                                        onAskShifoWithPrompt = { navigateToOverlay(ROUTE_SHIFO) },
                                        onEditPreferences = { isEditingPreferences = true },
                                        onShowPersonalizedRecipes = navigateHome,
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
                                        onLoadRecipeHelp = loadRecipeHelp,
                                        onClearRecipeHelp = clearRecipeHelp,
                                        onAskShifoAboutRecipe = askShifoAboutRecipe
                                    )
                                }

                                composable(ROUTE_SUBSCRIPTION) {
                                    SubscriptionScreen(
                                        account = account,
                                        subscription = subscription,
                                        paymentTransactionsState = paymentTransactionsState,
                                        payTabsCheckout = payTabsCheckout,
                                        playCatalogByPlan = playCatalogByPlan,
                                        actionState = actionState,
                                        isGuest = false,
                                        onLaunchPlayBilling = { plan ->
                                            vm.launchGooglePlaySubscription(activity, plan, isArabic)
                                        },
                                        onStartCheckout = { plan -> vm.startPayTabsCheckout(plan) },
                                        onVerifyPayment = { tranRef -> vm.verifyPayTabsPayment(tranRef) },
                                        onSyncSubscription = { vm.syncSubscription() },
                                        onCancelSubscription = { vm.cancelSubscription(isArabic) },
                                        onClearCheckout = { vm.clearPayTabsCheckout() },
                                        onRequestRefund = { tx, reason ->
                                            vm.submitRefundRequest(
                                                tx = tx,
                                                reason = reason,
                                                successMsg = if (isArabic) "تم إرسال طلب الاسترداد للمراجعة" else "Refund request submitted"
                                            )
                                        },
                                        onDismiss = { navController.popBackStack() }
                                    )
                                }

                                composable(ROUTE_ADMIN_CENTER) {
                                    if (adminRole.canAccessAdminCenter) {
                                        AdminCenterScreen(
                                            adminRole = adminRole,
                                            overview = adminOverview,
                                            users = adminUsers,
                                            selectedUserDetail = adminSelectedUserDetail,
                                            reports = adminReports,
                                            communityPosts = communityPosts,
                                            transactions = adminTransactions,
                                            refunds = adminRefunds,
                                            auditLogs = adminAuditLogs,
                                            aiLogs = adminAiLogs,
                                            errorLogs = adminErrorLogs,
                                            systemEvents = adminSystemEvents,
                                            broadcasts = adminBroadcasts,
                                            isLoading = adminLoading,
                                            errorMessage = adminError,
                                            onBack = { navController.popBackStack() },
                                            onLoadAdminCenter = { range -> vm.loadAdminCenter(range) },
                                            onSearchUsers = { query, statusFilter ->
                                                vm.searchAdminUsers(query, statusFilter)
                                            },
                                            onLoadUserDetail = { summary -> vm.loadAdminUserDetail(summary) },
                                            onClearSelectedUser = { vm.clearSelectedAdminUser() },
                                            onSetUserStatus = { user, status, reason, hours, range, query, filter ->
                                                vm.updateAdminUserStatus(
                                                    targetUid = user.uid,
                                                    targetEmail = user.email,
                                                    status = status,
                                                    reason = reason,
                                                    suspendHours = hours,
                                                    range = range,
                                                    searchQuery = query,
                                                    statusFilter = filter,
                                                    successMsg = if (isArabic) "تم تحديث حالة الحساب" else "Account status updated"
                                                )
                                            },
                                            onAssignRole = { user, role, range, query, filter ->
                                                vm.assignAdminUserRole(
                                                    targetUid = user.uid,
                                                    desiredRole = role,
                                                    range = range,
                                                    searchQuery = query,
                                                    statusFilter = filter,
                                                    successMsg = if (isArabic) "تم تحديث الدور الإداري" else "Admin role updated"
                                                )
                                            },
                                            onVerifyTransaction = { tranRef, range ->
                                                vm.verifyPayTabsTransactionAdmin(tranRef, range)
                                            },
                                            onReviewRefund = { refundId, decision, note, range ->
                                                vm.reviewRefundRequest(
                                                    refundId = refundId,
                                                    decision = decision,
                                                    adminNote = note,
                                                    range = range,
                                                    successMsg = if (isArabic) "تم تحديث طلب الاسترداد" else "Refund request updated"
                                                )
                                            },
                                            onResolveReport = { report, hide, status ->
                                                vm.resolveReport(report, hide, status)
                                            },
                                            onTogglePostHidden = { postId, hide, range ->
                                                vm.togglePostHidden(
                                                    postId = postId,
                                                    hide = hide,
                                                    range = range,
                                                    successMsg = if (isArabic) "تم تحديث حالة المنشور" else "Post moderation updated"
                                                )
                                            },
                                            onSendBroadcast = { titleAr, titleEn, msgAr, msgEn, range ->
                                                vm.sendGlobalBroadcast(titleAr, titleEn, msgAr, msgEn, range, isArabic)
                                            },
                                            remoteRecipes = globalRecipes,
                                            remoteCuisines = globalCuisines,
                                            lastBulkImportResult = bulkImportResult,
                                            onUpsertGlobalRecipe = { vm.upsertGlobalRecipe(it, isArabic) },
                                            onDeleteGlobalRecipe = { vm.deleteGlobalRecipe(it, isArabic) },
                                            onApproveGlobalRecipe = { vm.approveGlobalRecipe(it, isArabic) },
                                            onUpsertGlobalCuisine = { vm.upsertGlobalCuisine(it, isArabic) },
                                            onBulkImportRecipes = { vm.bulkImportGlobalRecipes(it, isArabic) }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize().padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            GlassCard(
                                                elevated = true,
                                                modifier = Modifier
                                                    .widthIn(max = 460.dp)
                                                    .fillMaxWidth()
                                                    .testTag("admin_access_denied_card")
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Text(
                                                        text = if (isArabic) "صلاحية إدارية مطلوبة" else "Admin Access Required",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = glass.textPrimary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = if (isArabic) {
                                                            "لا يملك هذا الحساب مطالبة إدارية موثقة من الخادم."
                                                        } else {
                                                            "This account does not hold a verified server-side Admin Custom Claim."
                                                        },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = glass.textSecondary
                                                    )
                                                    GlassActionButton(
                                                        text = if (isArabic) "رجوع" else "Back",
                                                        onClick = { navController.popBackStack() },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                composable(ROUTE_SHIFO) {
                                    ShifoScreen(
                                        messagesState = shifoMessagesState,
                                        streamingText = shifoStreamingText,
                                        isThinking = shifoThinking,
                                        shifoError = shifoError,
                                        onSendMessage = { text -> vm.sendShifoMessage(text, isArabic) },
                                        onClearHistory = { vm.clearShifoHistory() },
                                        onSaveMessageAsRecipe = { replyText ->
                                            val parsed = NawashefHelpers.parseShifoRecipe(
                                                rawText = replyText,
                                                fallbackTitle = if (isArabic) "وصفة شيفو" else "Shifo Recipe"
                                            )
                                            vm.saveRecipe(
                                                title = parsed.title,
                                                cuisine = if (isArabic) "صحي" else "Healthy",
                                                calories = parsed.calories,
                                                proteinG = parsed.proteinG,
                                                carbsG = parsed.carbsG,
                                                fatG = parsed.fatG,
                                                ingredients = parsed.ingredients,
                                                steps = parsed.steps,
                                                tags = listOf("Shifo"),
                                                source = "SHIFO",
                                                successMsg = if (isArabic) "تم حفظ الوصفة في وصفاتك" else "Recipe saved"
                                            )
                                        }
                                    )
                                }

                                composable(ROUTE_NOTIFICATIONS) {
                                    NotificationsScreen(
                                        notificationsState = notificationsState,
                                        onMarkRead = { id -> vm.markNotificationRead(id) },
                                        onSendTestWaterReminder = {
                                            vm.sendWaterReminderNow(context, isArabic)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!isDedicatedOverlay && !isDrawerOpen && !isSearchOpen) {
                FloatingDockOverlayCluster(
                    expandedMenu = expandedActionMenu,
                    bottomNavCollapsed = bottomNavScrollBehavior.isCollapsed,
                    activeRecipeTitle = activeCookingSession?.recipeTitle ?: featuredRecipe.title(isArabic),
                    onToggleMenu = { expandedActionMenu = it },
                    onQuickAction = { action ->
                        when (action) {
                            QuickActionType.LOG_MEAL -> showQuickLogMealDialog = true
                            QuickActionType.SCAN_FOOD -> navigateToTab(MainNavTab.SCANNER, NavShortcutAction.SCANNER_FOOD)
                            QuickActionType.ADD_WATER -> vm.adjustWaterCups(todayWaterCups, 1, context, isArabic)
                            QuickActionType.CREATE_RECIPE -> showCreateRecipeDialog = true
                        }
                    },
                    onOpenShifo = { navigateToOverlay(ROUTE_SHIFO) },
                    onOpenGlobalSearch = { isSearchOpen = true },
                    onPrepIngredients = {
                        if (activeCookingSession != null) {
                            cookingInitialPrep = true
                        } else {
                            launchCookingFromDiscovery(featuredRecipe, servings = 1, prepOnly = true)
                        }
                    },
                    onStartCookingMode = {
                        if (activeCookingSession != null) {
                            cookingInitialPrep = false
                        } else {
                            launchCookingFromDiscovery(featuredRecipe, servings = 1, prepOnly = false)
                        }
                    },
                    onAskShifoTiming = {
                        val title = activeCookingSession?.recipeTitle ?: featuredRecipe.title(isArabic)
                        val prompt = if (isArabic) {
                            "متى تنضج وصفة «$title»؟ وما علامات النضج الصحيحة؟"
                        } else {
                            "When is \"$title\" done cooking and what are the visual cues?"
                        }
                        vm.sendShifoMessage(prompt, isArabic)
                        navigateToOverlay(ROUTE_SHIFO)
                    },
                    onOpenRecipeDetails = {
                        searchSelectedRecipe = featuredRecipe
                    }
                )
            }

            activeCookingSession?.let { session ->
                CookingModeSheet(
                    session = session,
                    userAllergies = account?.allergies.orEmpty(),
                    isArabic = isArabic,
                    initialTabPrep = cookingInitialPrep,
                    onAskShifoStep = { prompt ->
                        vm.dismissCookingSession()
                        vm.sendShifoMessage(prompt, isArabic)
                        navigateToOverlay(ROUTE_SHIFO)
                    },
                    onMarkCookedAndLogMeal = { servings ->
                        vm.addMeal(
                            title = session.recipeTitle,
                            mealType = MealType.LUNCH,
                            servingSize = if (servings > 1) "${servings}x" else "1 serving",
                            calories = lastCookingCalories * servings,
                            proteinG = lastCookingProtein * servings,
                            carbsG = lastCookingCarbs * servings,
                            fatG = lastCookingFat * servings,
                            source = MealSource.SHIFO,
                            ingredients = session.ingredients,
                            successMsg = if (isArabic) "بالعافية! تم تسجيل الوجبة في أدائك" else "Cooked & logged!"
                        )
                        vm.dismissCookingSession()
                    },
                    onDismiss = { vm.dismissCookingSession() }
                )
            }

            AuthenticatedOverlaysHost(
                isSearchOpen = isSearchOpen,
                account = account,
                savedRecipes = savedRecipes,
                communityPosts = communityPosts,
                publicProfiles = publicProfiles,
                recentSearches = recentSearches,
                showQuickLogMealDialog = showQuickLogMealDialog,
                showCreateRecipeDialog = showCreateRecipeDialog,
                searchSelectedFood = searchSelectedFood,
                searchSelectedRecipe = searchSelectedRecipe,
                searchSelectedSavedRecipe = searchSelectedSavedRecipe,
                searchSelectedUser = searchSelectedUser,
                observeRecipeReviews = { recipeId -> vm.observeRecipeReviews(recipeId) },
                onSubmitRecipeReview = { recipeId, rating, comment ->
                    vm.submitRecipeReview(
                        recipeId = recipeId,
                        rating = rating,
                        comment = comment,
                        successMsg = if (isArabic) "تم نشر تقييمك للوصفة" else "Review submitted"
                    )
                },
                onStartCookingDiscovery = { recipe, servings ->
                    launchCookingFromDiscovery(recipe, servings, prepOnly = false)
                },
                onCloseSearch = { isSearchOpen = false },
                onSaveRecentSearch = { q -> shellScope.launch { prefsStore.addRecentSearch(q) } },
                onRemoveRecentSearch = { q -> shellScope.launch { prefsStore.removeRecentSearch(q) } },
                onClearRecentSearches = { shellScope.launch { prefsStore.clearRecentSearches() } },
                onSelectSearchFood = { searchSelectedFood = it },
                onSelectSearchRecipe = { searchSelectedRecipe = it },
                onSelectSearchSavedRecipe = { searchSelectedSavedRecipe = it },
                onSelectSearchUser = { searchSelectedUser = it },
                onOpenCommunity = { navigateToTab(MainNavTab.COMMUNITY, null) },
                onAskShifoQuery = { prompt ->
                    vm.sendShifoMessage(prompt, isArabic)
                    navigateToOverlay(ROUTE_SHIFO)
                },
                onDismissQuickLogMeal = { showQuickLogMealDialog = false },
                onDismissCreateRecipe = { showCreateRecipeDialog = false },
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
                onCreateCustomRecipe = { title, cuisine, cal, pro, carbs, fat, ingredients, steps ->
                    vm.saveRecipe(
                        title = title,
                        cuisine = cuisine,
                        calories = cal,
                        proteinG = pro,
                        carbsG = carbs,
                        fatG = fat,
                        ingredients = ingredients,
                        steps = steps,
                        tags = listOf("Custom"),
                        source = "CUSTOM",
                        successMsg = if (isArabic) "تم إنشاء الوصفة وحفظها" else "Custom recipe saved"
                    )
                },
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
                onLogSavedRecipe = { saved ->
                    vm.addMeal(
                        title = saved.title,
                        mealType = MealType.LUNCH,
                        servingSize = "1 serving",
                        calories = saved.calories,
                        proteinG = saved.proteinG,
                        carbsG = saved.carbsG,
                        fatG = saved.fatG,
                        source = MealSource.SHIFO,
                        ingredients = saved.ingredients,
                        successMsg = if (isArabic) "تمت إضافة الوصفة لوجبات اليوم" else "Recipe logged"
                    )
                },
                recipeHelpState = recipeHelpState,
                onAutoEstimateMeal = autoEstimateMeal,
                onLoadRecipeHelp = loadRecipeHelp,
                onClearRecipeHelp = clearRecipeHelp,
                onAskShifoAboutRecipe = askShifoAboutRecipe
            )
        }
    }
}

@Composable
fun AccountLockoutGateCard(
    account: UserAccount,
    status: AccountStatus,
    isArabic: Boolean,
    onSignOut: () -> Unit
) {
    val glass = LocalGlassColors.current
    val untilText = remember(account.suspendedUntil) {
        account.suspendedUntil?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(it)
        }.orEmpty()
    }
    NawashefAtmosphericBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("account_lockout_screen"),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                elevated = true,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = glass.error,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = when (status) {
                            AccountStatus.BANNED -> if (isArabic) "تم حظر هذا الحساب" else "Account Permanently Banned"
                            AccountStatus.SUSPENDED -> if (isArabic) "هذا الحساب موقوف مؤقتاً" else "Account Temporarily Suspended"
                            AccountStatus.ACTIVE -> if (isArabic) "تقييد الحساب" else "Account Restricted"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (account.banReason.isNotBlank()) {
                        Text(
                            text = if (isArabic) "السبب: ${account.banReason}" else "Reason: ${account.banReason}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (status == AccountStatus.SUSPENDED && untilText.isNotBlank()) {
                        Text(
                            text = if (isArabic) "ينتهي الإيقاف في: $untilText" else "Suspension ends: $untilText",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textSecondary
                        )
                    }
                    Text(
                        text = if (isArabic) {
                            "للمراجعة أو الاعتراض، يمكنك تسجيل الخروج أو التواصل مع إدارة نواشف."
                        } else {
                            "Please sign out or contact Nawashef support for review."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    GlassActionButton(
                        text = if (isArabic) "تسجيل الخروج" else "Sign Out",
                        onClick = onSignOut,
                        testTag = "lockout_sign_out_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

