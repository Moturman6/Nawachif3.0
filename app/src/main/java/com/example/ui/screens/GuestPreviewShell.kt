package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalAppSettings
import com.example.data.local.UserPreferencesStore
import com.example.data.model.AppLanguage
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FoodIngredientItem
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.ROUTE_COMMUNITY
import com.example.ui.ROUTE_FAVORITES_ANALYSIS
import com.example.ui.ROUTE_HOME
import com.example.ui.ROUTE_MAIN_TABS
import com.example.ui.ROUTE_NOTIFICATIONS
import com.example.ui.ROUTE_PERFORMANCE
import com.example.ui.ROUTE_PROFILE
import com.example.ui.ROUTE_SCANNER
import com.example.ui.ROUTE_SHIFO
import com.example.ui.ROUTE_SUBSCRIPTION
import com.example.ui.UiState
import com.example.ui.components.FloatingDockOverlayCluster
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlobalSmartSearchOverlay
import com.example.ui.components.MainNavTab
import com.example.ui.components.NawashefAtmosphericBackground
import com.example.ui.components.NawashefFloatingTopBar
import com.example.ui.components.QuickActionType
import com.example.ui.components.ShrinkingFloatingPillNav
import com.example.ui.components.rememberNawashefBottomNavScrollBehavior
import com.example.ui.components.rememberNawashefTopBarScrollBehavior
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import kotlinx.coroutines.launch

@Composable
fun GuestPreviewShell(
    prefsStore: UserPreferencesStore? = null,
    settings: LocalAppSettings,
    initialRoute: String = ROUTE_HOME,
    preEntryAccount: UserAccount? = null,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRequestSignIn: () -> Unit
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val scope = rememberCoroutineScope()

    val initialTab = MainNavTab.entries.firstOrNull { it.route == initialRoute }
    val isOverlayStart = initialRoute == ROUTE_SHIFO ||
        initialRoute == ROUTE_NOTIFICATIONS ||
        initialRoute == ROUTE_SUBSCRIPTION ||
        initialRoute == ROUTE_FAVORITES_ANALYSIS
    var currentRoute by remember {
        mutableStateOf(if (isOverlayStart) initialRoute else ROUTE_MAIN_TABS)
    }
    val pagerState = rememberPagerState(initialPage = initialTab?.ordinal ?: 0) { MainNavTab.entries.size }

    var expandedActionMenu by remember { mutableStateOf(false) }
    var isSearchOpen by remember { mutableStateOf(false) }
    var searchSelectedFood by remember { mutableStateOf<FoodIngredientItem?>(null) }
    var searchSelectedRecipe by remember { mutableStateOf<DiscoveryRecipe?>(null) }
    var localRecentSearches by remember { mutableStateOf<List<String>>(emptyList()) }

    val persistedRecentSearches by (prefsStore?.recentSearchesFlow
        ?.collectAsStateWithLifecycle(initialValue = emptyList())
        ?: remember { mutableStateOf(emptyList()) })
    val recentSearches = if (prefsStore != null) persistedRecentSearches else localRecentSearches

    val topBarScrollBehavior = rememberNawashefTopBarScrollBehavior()
    val bottomNavScrollBehavior = rememberNawashefBottomNavScrollBehavior()

    LaunchedEffect(currentRoute, pagerState.currentPage) {
        topBarScrollBehavior.expand(settings.reducedMotion)
        bottomNavScrollBehavior.expand()
    }

    val activeTab = if (currentRoute == ROUTE_MAIN_TABS) {
        MainNavTab.entries.getOrElse(pagerState.currentPage) { MainNavTab.HOME }
    } else null
    val pagerPosition = if (currentRoute == ROUTE_MAIN_TABS) {
        pagerState.currentPage + pagerState.currentPageOffsetFraction
    } else null

    val isOverlay = currentRoute == ROUTE_SHIFO ||
        currentRoute == ROUTE_NOTIFICATIONS ||
        currentRoute == ROUTE_SUBSCRIPTION ||
        currentRoute == ROUTE_FAVORITES_ANALYSIS

    val navigateToTab: (MainNavTab) -> Unit = { tab ->
        expandedActionMenu = false
        val wasOnTabs = currentRoute == ROUTE_MAIN_TABS
        currentRoute = ROUTE_MAIN_TABS
        scope.launch {
            if (wasOnTabs && !settings.reducedMotion) {
                pagerState.animateScrollToPage(tab.ordinal)
            } else {
                pagerState.scrollToPage(tab.ordinal)
            }
        }
    }

    BackHandler(
        enabled = (currentRoute != ROUTE_MAIN_TABS || pagerState.currentPage != 0) &&
            !expandedActionMenu &&
            !isSearchOpen &&
            searchSelectedFood == null &&
            searchSelectedRecipe == null
    ) {
        navigateToTab(MainNavTab.HOME)
    }

    NawashefAtmosphericBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier
                    .nestedScroll(topBarScrollBehavior.nestedScrollConnection)
                    .nestedScroll(bottomNavScrollBehavior.nestedScrollConnection),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                topBar = {
                    NawashefFloatingTopBar(
                        brandTitle = when {
                            currentRoute == ROUTE_SUBSCRIPTION -> "nawachif Premium"
                            activeTab == MainNavTab.PERFORMANCE -> if (isArabic) "أدائي وتقدمي" else "My Performance"
                            else -> "nawachif"
                        },
                        subtitle = if (isOverlay) (if (isArabic) "معاينة الضيف" else "Guest Preview") else null,
                        greetingTitle = if (!isOverlay && activeTab == MainNavTab.HOME) {
                            if (isArabic) "أهلاً، ضيفنا" else "Welcome, Guest"
                        } else null,
                        greetingSubtitle = if (!isOverlay && activeTab == MainNavTab.HOME) {
                            if (isArabic) "جاهز ليوم صحي؟" else "Ready for a healthy day?"
                        } else null,
                        showBack = isOverlay,
                        themeMode = settings.themeMode,
                        language = settings.language,
                        scrollBehavior = topBarScrollBehavior,
                        unreadNotificationsCount = 0,
                        onBack = { navigateToTab(MainNavTab.HOME) },
                        onLogoClick = { navigateToTab(MainNavTab.HOME) },
                        onLanguageSelect = onLanguageChange,
                        onThemeToggle = {
                            onThemeChange(if (glass.isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                        },
                        onNotificationsClick = { currentRoute = ROUTE_NOTIFICATIONS }
                    )
                },
                bottomBar = {
                    if (!isOverlay && !isSearchOpen) {
                        ShrinkingFloatingPillNav(
                            selectedTab = activeTab,
                            pagerPosition = pagerPosition,
                            scrollBehavior = bottomNavScrollBehavior,
                            onTabSelected = navigateToTab,
                            onShortcutSelected = { action -> navigateToTab(action.parentTab) }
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
                        when (currentRoute) {
                            ROUTE_MAIN_TABS -> {
                                HorizontalPager(
                                    state = pagerState,
                                    beyondViewportPageCount = 1,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("guest_tabs_pager")
                                ) { page ->
                                    val tab = MainNavTab.entries.getOrElse(page) { MainNavTab.HOME }
                                    if (tab == MainNavTab.HOME) {
                                        HomeDashboardScreen(
                                            userState = UiState.Success(preEntryAccount),
                                            savedRecipesState = UiState.Success(emptyList()),
                                            communityPostsState = UiState.Success(emptyList()),
                                            isGuest = true,
                                            onRequestSignIn = onRequestSignIn,
                                            onOpenGlobalSearch = { isSearchOpen = true },
                                            onOpenDrawer = onRequestSignIn,
                                            onNavigateToScanner = { navigateToTab(MainNavTab.SCANNER) },
                                            onNavigateToShifo = { currentRoute = ROUTE_SHIFO },
                                            onNavigateToPerformance = { navigateToTab(MainNavTab.PERFORMANCE) },
                                            onNavigateToCommunity = { navigateToTab(MainNavTab.COMMUNITY) },
                                            onNavigateToFavoritesAnalysis = { currentRoute = ROUTE_FAVORITES_ANALYSIS },
                                            onNavigateToSubscription = { currentRoute = ROUTE_SUBSCRIPTION }
                                        )
                                    } else {
                                        GuestFeatureGateContent(
                                            route = tab.route,
                                            isArabic = isArabic,
                                            isActivePage = (page == pagerState.currentPage),
                                            onRequestSignIn = onRequestSignIn,
                                            onBackHome = { navigateToTab(MainNavTab.HOME) }
                                        )
                                    }
                                }
                            }
                            ROUTE_SUBSCRIPTION -> {
                                SubscriptionScreen(
                                    account = null,
                                    subscription = null,
                                    paymentTransactionsState = UiState.Success(emptyList()),
                                    payTabsCheckout = null,
                                    isGuest = true,
                                    onRequestSignIn = onRequestSignIn,
                                    onStartCheckout = {},
                                    onVerifyPayment = {},
                                    onSyncSubscription = {},
                                    onCancelSubscription = {},
                                    onClearCheckout = {},
                                    onDismiss = { navigateToTab(MainNavTab.HOME) }
                                )
                            }
                            else -> {
                                GuestFeatureGateContent(
                                    route = currentRoute,
                                    isArabic = isArabic,
                                    onRequestSignIn = onRequestSignIn,
                                    onBackHome = { navigateToTab(MainNavTab.HOME) }
                                )
                            }
                        }
                    }
                }
            }

            if (!isOverlay && !isSearchOpen) {
                FloatingDockOverlayCluster(
                    expandedMenu = expandedActionMenu,
                    bottomNavCollapsed = bottomNavScrollBehavior.isCollapsed,
                    onToggleMenu = { expandedActionMenu = it },
                    onQuickAction = { action ->
                        when (action) {
                            QuickActionType.SCAN_FOOD -> navigateToTab(MainNavTab.SCANNER)
                            QuickActionType.LOG_MEAL,
                            QuickActionType.ADD_WATER,
                            QuickActionType.CREATE_RECIPE -> onRequestSignIn()
                        }
                    },
                    onOpenShifo = { currentRoute = ROUTE_SHIFO },
                    onOpenGlobalSearch = { isSearchOpen = true },
                    onPrepIngredients = { onRequestSignIn() },
                    onStartCookingMode = { onRequestSignIn() },
                    onAskShifoTiming = { currentRoute = ROUTE_SHIFO },
                    onOpenRecipeDetails = { navigateToTab(MainNavTab.HOME) }
                )
            }

            GlobalSmartSearchOverlay(
                visible = isSearchOpen,
                account = null,
                savedRecipes = emptyList(),
                communityPosts = emptyList(),
                publicProfiles = emptyList(),
                recentSearches = recentSearches,
                onClose = { isSearchOpen = false },
                onSaveRecentSearch = { q ->
                    if (prefsStore != null) {
                        scope.launch { prefsStore.addRecentSearch(q) }
                    } else {
                        val clean = q.trim()
                        if (clean.length >= 2) {
                            localRecentSearches = (listOf(clean) + localRecentSearches.filterNot { it.equals(clean, ignoreCase = true) }).take(10)
                        }
                    }
                },
                onRemoveRecentSearch = { q ->
                    if (prefsStore != null) {
                        scope.launch { prefsStore.removeRecentSearch(q) }
                    } else {
                        localRecentSearches = localRecentSearches.filterNot { it.equals(q.trim(), ignoreCase = true) }
                    }
                },
                onClearRecentSearches = {
                    if (prefsStore != null) {
                        scope.launch { prefsStore.clearRecentSearches() }
                    } else {
                        localRecentSearches = emptyList()
                    }
                },
                onSelectFood = { searchSelectedFood = it },
                onSelectRecipe = { searchSelectedRecipe = it },
                onSelectSavedRecipe = { onRequestSignIn() },
                onSelectPost = { navigateToTab(MainNavTab.COMMUNITY) },
                onSelectUser = { navigateToTab(MainNavTab.COMMUNITY) },
                onAskShifoQuery = {
                    isSearchOpen = false
                    currentRoute = ROUTE_SHIFO
                }
            )

            searchSelectedFood?.let { food ->
                FoodIngredientDetailSheet(
                    item = food,
                    userAllergies = emptyList(),
                    isArabic = isArabic,
                    isGuest = true,
                    onLogFood = { onRequestSignIn() },
                    onOpenRecipe = { rec ->
                        searchSelectedFood = null
                        searchSelectedRecipe = rec
                    },
                    onDismiss = { searchSelectedFood = null }
                )
            }

            searchSelectedRecipe?.let { rec ->
                RecipeDetailsBottomSheet(
                    recipe = rec,
                    isArabic = isArabic,
                    isGuest = true,
                    isSaved = false,
                    onSave = onRequestSignIn,
                    onLogAsMeal = onRequestSignIn,
                    onStartCooking = { onRequestSignIn() },
                    onDismiss = { searchSelectedRecipe = null }
                )
            }
        }
    }
}

@Composable
private fun GuestFeatureGateContent(
    route: String,
    isArabic: Boolean,
    isActivePage: Boolean = true,
    onRequestSignIn: () -> Unit,
    onBackHome: () -> Unit
) {
    val glass = LocalGlassColors.current
    val (title, description) = when (route) {
        ROUTE_PROFILE -> (if (isArabic) "ملفي الشخصي والملف الغذائي" else "Profile & Nutrition Settings") to
            (if (isArabic) "سجّل الدخول عبر Gmail لإدارة أهدافك الغذائية، اشتراكك، وبياناتك الخاصة." else "Sign in with Gmail to manage your nutrition goals, privacy settings, and subscriptions.")
        ROUTE_COMMUNITY -> (if (isArabic) "مجتمع nawachif الصحي" else "nawachif Community") to
            (if (isArabic) "انضم عبر حساب Gmail لمشاركة وجباتك، متابعة الأعضاء، والتفاعل بأمان." else "Sign in with Gmail to share healthy meals, follow members, and interact safely.")
        ROUTE_SCANNER -> (if (isArabic) "الماسح الغذائي بالذكاء الاصطناعي" else "AI Food & Label Scanner") to
            (if (isArabic) "يتطلب الماسح الغذائي حساباً مفعّلاً لحماية استخدام Gemini وحفظ وجباتك." else "Sign in with Gmail to analyze meal photos and nutrition labels with Gemini AI.")
        ROUTE_SHIFO -> (if (isArabic) "شيفو • المحادثة النصية والصوتية" else "Shifo AI Chat & Voice") to
            (if (isArabic) "سجّل دخولك عبر Gmail لفتح المحادثة المباشرة والمحادثة الصوتية مع شيفو." else "Sign in with Gmail to unlock Shifo AI text and voice coaching.")
        ROUTE_PERFORMANCE -> (if (isArabic) "أدائي والتقارير الأسبوعية" else "Performance & Weekly Analytics") to
            (if (isArabic) "تظهر إحصائيات السعرات والماء والالتزام والوصفات المحفوظة بعد تسجيل الدخول." else "Your 7-day calorie adherence, water average, and saved recipes appear after sign-in.")
        ROUTE_FAVORITES_ANALYSIS -> (if (isArabic) "تحليل المفضلات الشخصي" else "Favorites Analysis") to
            (if (isArabic) "سجّل الدخول عبر Gmail لتحليل أطعمتك المفضلة وصفاتك وتنبيهات الحساسية." else "Sign in with Gmail to analyze your saved recipes, cuisine tastes, and allergens.")
        else -> (if (isArabic) "مركز الإشعارات والتذكيرات" else "Notifications Center") to
            (if (isArabic) "سجّل دخولك عبر Gmail لاستقبال وتخصيص تذكيرات الماء والوجبات." else "Sign in with Gmail to receive and customize hydration and meal reminders.")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(glass.accentSoft)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = glass.accent,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center
                )
                GlassActionButton(
                    text = if (isArabic) "تسجيل الدخول عبر Gmail" else "Sign in with Gmail",
                    icon = Icons.Rounded.Lock,
                    onClick = onRequestSignIn,
                    testTag = if (isActivePage) "guest_gate_sign_in_button" else "guest_gate_sign_in_button_$route",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassOutlinedButton(
                    text = if (isArabic) "العودة للاستكشاف" else "Back to Discovery",
                    onClick = onBackHome,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
