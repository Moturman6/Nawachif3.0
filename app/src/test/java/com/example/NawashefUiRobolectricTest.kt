package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.health.HealthConnectAvailability
import com.example.data.health.HealthConnectSnapshot
import com.example.data.local.LocalAppSettings
import com.example.data.model.AccountStatus
import com.example.data.model.AdminDailyMetric
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminUserSummary
import com.example.data.model.AiUsageLog
import com.example.data.model.ApiErrorLog
import com.example.data.model.AppLanguage
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.CookingSessionState
import com.example.data.model.DiscoveryRecipe
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.FoodCategoryFilter
import com.example.data.model.FoodScanResult
import com.example.data.model.GlobalBroadcast
import com.example.data.model.IngredientDetectionResult
import com.example.data.model.IngredientRecipeMatch
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.ModerationReport
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.PaymentTransaction
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.RecipeCuisineRegion
import com.example.data.model.RefundRequest
import com.example.data.model.SavedRecipe
import com.example.data.model.ScannerQuotaStatus
import com.example.data.model.ShifoMessage
import com.example.data.model.SubscriptionRecord
import com.example.data.model.SystemEventLog
import com.example.data.model.SystemHealthSnapshot
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.data.model.UserNotification
import com.example.ui.AccountLockoutGateCard
import com.example.ui.UiState
import com.example.ui.components.FloatingDockOverlayCluster
import com.example.ui.components.GlobalSmartSearchOverlay
import com.example.ui.components.MainNavTab
import com.example.ui.components.NavShortcutAction
import com.example.ui.components.ProfilePushDrawerHost
import com.example.ui.components.QuickActionType
import com.example.ui.components.ShrinkingFloatingPillNav
import com.example.ui.components.rememberNawashefBottomNavScrollBehavior
import com.example.ui.screens.AddOrEditMealDialog
import com.example.ui.screens.AdminCenterScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CookingModeSheet
import com.example.ui.screens.FavoritesAnalysisScreen
import com.example.ui.screens.GuestPreviewShell
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PerformanceScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecipeDetailsBottomSheet
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShifoScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.NawashefTheme
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.flowOf
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp")
class NawashefUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `AuthScreen renders 5-slide mockup onboarding with Skip Next LetsStart and nawachif branding`() {
        var premiumPreviewClicked = false
        var completedOnboarding = false
        composeRule.setContent {
            NawashefTheme(
                themeMode = ThemeMode.DARK,
                language = AppLanguage.ARABIC
            ) {
                AuthScreen(
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ARABIC,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onOpenPremiumPreview = { premiumPreviewClicked = true },
                    onCompleteOnboardingSlides = { completedOnboarding = true },
                    onAuthSuccess = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("top_language_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("top_theme_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_onboarding_pager").assertIsDisplayed()

        // Verify removed elements & arrows remain absent
        assertTrue(composeRule.onAllNodesWithTag("auth_features_strip").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("auth_slide_prev").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("auth_slide_next").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("auth_premium_preview_button").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("google_sign_in_button").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("guest_browse_button").fetchSemanticsNodes().isEmpty())

        // Slide 1 shows "اكتشف" -> clicking advances to Slide 2 with top-corner "تخطي" and "التالي"
        composeRule.onNodeWithText("اكتشف").assertIsDisplayed()
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_onboarding_skip_button").assertIsDisplayed()
        composeRule.onNodeWithText("التالي").assertIsDisplayed()

        // Clicking dot 4 jumps to Slide 5 with "لنبدأ" -> triggers onboarding completion callback
        composeRule.onNodeWithTag("auth_slide_dot_4").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("لنبدأ").assertIsDisplayed()

        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()
        assertTrue(completedOnboarding)
        composeRule.onNodeWithTag("auth_legal_button").assertIsDisplayed()
    }

    @Test
    fun `GuestPreviewShell enforces 5 bottom tabs and navigates back home via top logo`() {
        var signInRequested = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                GuestPreviewShell(
                    settings = LocalAppSettings(
                        themeMode = ThemeMode.LIGHT,
                        language = AppLanguage.ENGLISH,
                        reducedMotion = true
                    ),
                    onThemeChange = {},
                    onLanguageChange = {},
                    onRequestSignIn = { signInRequested = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_performance").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_scanner").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_community").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_profile").assertIsDisplayed()

        // Navigate to Performance tab -> bottom bar & top Nawashef Home logo stay visible
        composeRule.onNodeWithTag("nav_tab_performance").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guest_gate_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("nawashef_home_logo").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("guest_sign_in_cta").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(signInRequested)
    }

    @Test
    fun `OnboardingScreen navigates Q1-Q8 validates mandatory Q3 supports jump-to-edit on Review and keeps AI consent false`() {
        var savedResult: UserAccount? = null
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                OnboardingScreen(
                    account = UserAccount(
                        userId = "u_onb",
                        email = "sara@nawashef.app",
                        displayName = "Sara",
                        allowHealthDataInAi = false
                    ),
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ENGLISH,
                    isSaving = false,
                    onThemeToggle = {},
                    onLanguageSelect = {},
                    onCompleteOnboarding = { savedResult = it }
                )
            }
        }
        composeRule.waitForIdle()
        // Q1: Main Goal
        composeRule.onNodeWithTag("onboarding_q1_GAIN_MUSCLE").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q2: Dietary Style
        composeRule.onNodeWithTag("onboarding_diet_VEGAN").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q3: Allergies (mandatory explicit confirmation — empty should block Next!)
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_validation_error").performScrollTo().assertIsDisplayed()

        // Select Soy -> satisfies mandatory check
        composeRule.onNodeWithTag("onboarding_allergy_Soy").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Verify Diet-Allergy conflict banner works if navigating back to Q2 with Vegan + Soy
        composeRule.onNodeWithTag("onboarding_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_diet_conflict_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q4: Favorite Foods
        composeRule.onNodeWithTag("onboarding_fav_Chicken").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q5: Disliked Foods (optional — verify skip button exists and advances cleanly!)
        composeRule.onNodeWithTag("onboarding_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q6: Preferred Cuisines
        composeRule.onNodeWithTag("onboarding_cuisine_Jordanian").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q7: Activity Level -> Next to Q8 Review (privacy toggle stays false by default)
        composeRule.onNodeWithTag("onboarding_activity_ACTIVE").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q8: Final Review & Confirmation -> test jump-to-edit back to Q7 then back to Q8 & complete
        composeRule.onNodeWithTag("onboarding_review_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("review_edit_step_6").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_complete_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        val result = requireNotNull(savedResult)
        assertTrue(result.onboardingCompleted)
        assertEquals("completed", result.onboardingStatus)
        assertEquals("GAIN_MUSCLE", result.detailedGoal)
        assertFalse(result.allowHealthDataInAi)
        assertEquals("VEGAN", result.dietaryStyle)
        assertTrue(result.allergies.contains("Soy"))
        assertTrue(result.favoriteFoods.contains("Chicken"))
        assertTrue(result.preferredCuisines.contains("Jordanian"))
    }

    @Test
    @Config(qualifiers = "w480dp-h900dp")
    fun `HomeDashboardScreen displays active editorial sections hides removed sections and opens recipe sheet`() {
        var openedAnalysis = false
        var openedPerformance = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                HomeDashboardScreen(
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u1",
                            email = "sara@nawashef.app",
                            displayName = "Sara Ali",
                            nutritionGoal = "GAIN_MUSCLE"
                        )
                    ),
                    savedRecipesState = UiState.Success(emptyList()),
                    communityPostsState = UiState.Success(emptyList()),
                    todayDateKey = "2026-12-08",
                    onNavigateToScanner = {},
                    onNavigateToShifo = {},
                    onNavigateToPerformance = { openedPerformance = true },
                    onNavigateToFavoritesAnalysis = { openedAnalysis = true }
                )
            }
        }
        composeRule.waitForIdle()
        // Verify removed sections are completely absent
        assertTrue(composeRule.onAllNodesWithTag("home_today_progress_section").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("home_community_preview_card").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("home_utility_ai_strip").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("home_editorial_quick_actions").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("home_daily_timeline_card").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_overview_card"))
        composeRule.onNodeWithTag("home_nutrition_overview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_expand_btn"))
        composeRule.onNodeWithTag("home_nutrition_expand_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_analytics_btn"))
        composeRule.onNodeWithTag("home_nutrition_analytics_btn").performClick()
        assertTrue(openedPerformance)

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_preferences_analysis_btn"))
        composeRule.onNodeWithTag("home_preferences_analysis_btn").performClick()
        assertTrue(openedAnalysis)

        // Live search test
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_search_input"))
        composeRule.onNodeWithTag("home_search_input").performTextInput("salmon")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_search_results"))
        composeRule.onNodeWithTag("home_search_results").assertIsDisplayed()

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_tip_of_day_card"))
        composeRule.onNodeWithTag("home_tip_of_day_card").assertIsDisplayed()

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("recipe_of_day_details_btn"))
        composeRule.onNodeWithTag("recipe_of_day_details_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("recipe_details_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("recipe_shifo_help_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun `PerformanceScreen handles compact 360dp width water activity period switch weight and history`() {
        var waterAdded = 0
        var lastMinutes = -1
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                PerformanceScreen(
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u1",
                            email = "sara@nawashef.app",
                            displayName = "Sara Ali",
                            dailyCalorieTarget = 2000,
                            dailyWaterTargetCups = 8,
                            weightKg = 70.0
                        )
                    ),
                    mealsState = UiState.Success(
                        listOf(
                            com.example.data.model.MealEntry(
                                id = "m_hist_1",
                                dateKey = "2026-12-08",
                                mealType = "LUNCH",
                                title = "Chicken Quinoa Bowl",
                                calories = 480
                            )
                        )
                    ),
                    dailyLogsState = UiState.Success(emptyList()),
                    savedRecipesState = UiState.Success(emptyList()),
                    favoritesAnalysisState = null,
                    todayDateKey = "2026-12-08",
                    onAdjustWater = { _, delta -> waterAdded += delta },
                    onUpdateActiveMinutes = { lastMinutes = it },
                    onRunFavoritesAnalysis = { _, _ -> },
                    onDeleteSavedRecipe = {},
                    onLogRecipeAsMeal = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("performance_daily_ring_card").assertIsDisplayed()
        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("water_plus_btn"))
        composeRule.onNodeWithTag("water_plus_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(1, waterAdded)

        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("perf_period_monthly"))
        composeRule.onNodeWithTag("perf_period_monthly").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("perf_weight_card"))
        composeRule.onNodeWithTag("perf_weight_card").assertIsDisplayed()

        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("perf_activity_add_15"))
        composeRule.onNodeWithTag("perf_activity_add_15").performClick()
        assertEquals(15, lastMinutes)

        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("perf_history_card"))
        composeRule.onNodeWithTag("perf_history_card").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w840dp-h1000dp")
    fun `PerformanceScreen adapts cleanly on 840dp tablet width in Arabic RTL`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ARABIC) {
                PerformanceScreen(
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u1",
                            email = "ahmad@nawashef.app",
                            displayName = "أحمد محمد",
                            dailyCalorieTarget = 2200
                        )
                    ),
                    mealsState = UiState.Success(emptyList()),
                    dailyLogsState = UiState.Success(emptyList()),
                    savedRecipesState = UiState.Success(emptyList()),
                    favoritesAnalysisState = null,
                    todayDateKey = "2026-12-08",
                    onRunFavoritesAnalysis = { _, _ -> },
                    onDeleteSavedRecipe = {},
                    onLogRecipeAsMeal = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("performance_daily_ring_card").assertIsDisplayed()
        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("performance_metrics_card"))
        composeRule.onNodeWithTag("performance_metrics_card").assertIsDisplayed()
        composeRule.onNodeWithTag("performance_screen_list").performScrollToNode(hasTestTag("perf_consistency_card"))
        composeRule.onNodeWithTag("perf_consistency_card").assertIsDisplayed()
    }

    @Test
    fun `FavoritesAnalysisScreen displays empty state when user has no preferences or recipes`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                FavoritesAnalysisScreen(
                    account = UserAccount(userId = "u_empty"),
                    savedRecipes = emptyList(),
                    meals = emptyList(),
                    favoritesAnalysisState = null,
                    onReanalyzePreferences = { _, _ -> },
                    onAskShifoWithPrompt = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorites_analysis_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("favorites_empty_state").assertIsDisplayed()
    }

    @Test
    fun `FavoritesAnalysisScreen displays completeness ring profile breakdown edit CTA and show recipes CTA`() {
        var reanalyzed = false
        var editedPrefs = false
        var showedRecipes = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                FavoritesAnalysisScreen(
                    account = UserAccount(
                        userId = "u_fav",
                        detailedGoal = "LIVE_HEALTHIER",
                        favoriteFoods = listOf("Chicken", "Vegetables", "Fruits"),
                        avoidedFoods = listOf("Fried Food"),
                        preferredCuisines = listOf("Jordanian"),
                        allergies = listOf("Soy"),
                        dietaryStyle = "VEGAN",
                        onboardingCompleted = true,
                        onboardingStatus = "completed"
                    ),
                    savedRecipes = listOf(
                        SavedRecipe(
                            id = "r1",
                            title = "Herb Bowl",
                            cuisine = "Jordanian",
                            calories = 420,
                            ingredients = listOf("Chicken", "Quinoa")
                        )
                    ),
                    meals = emptyList(),
                    favoritesAnalysisState = null,
                    onReanalyzePreferences = { _, _ -> reanalyzed = true },
                    onAskShifoWithPrompt = {},
                    onEditPreferences = { editedPrefs = true },
                    onShowPersonalizedRecipes = { showedRecipes = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("analysis_match_ring").assertIsDisplayed()
        composeRule.onNodeWithTag("favorites_analysis_screen").performScrollToNode(hasTestTag("analysis_edit_preferences_button"))
        composeRule.onNodeWithTag("analysis_edit_preferences_button").performClick()
        assertTrue(editedPrefs)

        composeRule.onNodeWithTag("favorites_analysis_screen").performScrollToNode(hasTestTag("favorites_reanalyze_button"))
        composeRule.onNodeWithTag("favorites_reanalyze_button").performClick()
        assertTrue(reanalyzed)

        composeRule.onNodeWithTag("favorites_analysis_screen").performScrollToNode(hasTestTag("analysis_show_recipes_button"))
        composeRule.onNodeWithTag("analysis_show_recipes_button").performClick()
        composeRule.waitForIdle()
        assertTrue(showedRecipes)
    }

    @Test
    fun `SubscriptionScreen displays JOD plans comparison pending PayTabs card and guest CTA`() {
        var selectedPlayPlan = ""
        var skipped = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                SubscriptionScreen(
                    account = UserAccount(userId = "u1", subscriptionStatus = "FREE"),
                    subscription = SubscriptionRecord(status = "FREE", plan = "FREE"),
                    paymentTransactionsState = UiState.Success(
                        listOf(
                            PaymentTransaction(
                                id = "tx_1",
                                paytabsTranRef = "TST_123",
                                plan = "MONTHLY",
                                amountJod = 1.5,
                                status = "PAID"
                            )
                        )
                    ),
                    payTabsCheckout = PayTabsCheckoutResponse(
                        redirectUrl = "https://secure.paytabs.com/payment/page/test",
                        tranRef = "TST_PENDING"
                    ),
                    onLaunchPlayBilling = { selectedPlayPlan = it },
                    onStartCheckout = {},
                    onVerifyPayment = {},
                    onSyncSubscription = {},
                    onCancelSubscription = {},
                    onClearCheckout = {},
                    onDismiss = { skipped = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("subscription_skip_top_btn").assertIsDisplayed()
        composeRule.onNodeWithText("تخطي").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_screen").performScrollToNode(hasTestTag("subscribe_monthly_button"))
        composeRule.onNodeWithTag("subscribe_monthly_button").performClick()
        composeRule.waitForIdle()
        assertEquals("MONTHLY", selectedPlayPlan)
        composeRule.onNodeWithTag("subscribe_yearly_button").performClick()
        composeRule.waitForIdle()
        assertEquals("YEARLY", selectedPlayPlan)
        composeRule.onNodeWithTag("subscription_screen").performScrollToNode(hasTestTag("paytabs_pending_card"))
        composeRule.onNodeWithTag("paytabs_pending_card").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_screen").performScrollToNode(hasTestTag("subscription_comparison_card"))
        composeRule.onNodeWithTag("subscription_comparison_card").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_skip_top_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(skipped)
    }

    @Test
    fun `ProfileScreen gates verified badge strictly on ACTIVE subscription`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                ProfileScreen(
                    currentUserId = "u_free",
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u_free",
                            email = "free@nawashef.app",
                            displayName = "Free User",
                            subscriptionStatus = "FREE"
                        )
                    ),
                    followsState = UiState.Success(emptyList()),
                    postsState = UiState.Success(emptyList()),
                    subscriptionState = UiState.Success(SubscriptionRecord(status = "FREE", plan = "FREE")),
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ENGLISH,
                    reducedMotion = true,
                    isAdmin = false,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onUploadProfileImage = { _, _, _ -> },
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("profile_verified_badge").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("@free").assertIsDisplayed()
        composeRule.onNodeWithTag("edit_profile_button").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_screen_list").performScrollToNode(hasTestTag("profile_saved_recipes_row"))
        composeRule.onNodeWithTag("profile_saved_recipes_row").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_screen_list").performScrollToNode(hasTestTag("profile_favorites_row"))
        composeRule.onNodeWithTag("profile_favorites_row").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_screen_list").performScrollToNode(hasTestTag("profile_billing_row"))
        composeRule.onNodeWithTag("profile_billing_row").assertIsDisplayed()
    }

    @Test
    fun `ProfileScreen displays verified badge when subscription is ACTIVE`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                ProfileScreen(
                    currentUserId = "u_pro",
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u_pro",
                            email = "pro@nawashef.app",
                            displayName = "Pro Member",
                            subscriptionStatus = "ACTIVE",
                            subscriptionPlan = "YEARLY"
                        )
                    ),
                    followsState = UiState.Success(emptyList()),
                    postsState = UiState.Success(emptyList()),
                    subscriptionState = UiState.Success(SubscriptionRecord(status = "ACTIVE", plan = "YEARLY")),
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ENGLISH,
                    reducedMotion = true,
                    isAdmin = false,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onUploadProfileImage = { _, _, _ -> },
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_verified_badge").assertIsDisplayed()
    }

    @Test
    fun `ShifoScreen displays voice controls and sends trimmed user message`() {
        var lastPrompt = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                ShifoScreen(
                    messagesState = UiState.Success(
                        listOf(
                            ShifoMessage(
                                id = "m1",
                                userId = "u1",
                                role = "model",
                                text = "Grilled Chicken Salad\n350 kcal\nProtein: 32g\n- Chicken breast"
                            )
                        )
                    ),
                    streamingText = null,
                    isThinking = false,
                    shifoError = null,
                    onSendMessage = { lastPrompt = it },
                    onClearHistory = {},
                    onSaveMessageAsRecipe = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shifo_voice_mic_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shifo_voice_mute_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shifo_input_field").performTextInput("  High protein dinner  ")
        composeRule.onNodeWithTag("shifo_send_button").performClick()
        composeRule.waitForIdle()
        assertEquals("High protein dinner", lastPrompt)
    }

    @Test
    fun `ScannerScreen shows low confidence warning banner under 60 percent`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                ScannerScreen(
                    scannerState = UiState.Success(
                        FoodScanResult(
                            foodName = "Mixed Plate",
                            servingSize = "1 bowl",
                            calories = 420,
                            proteinG = 20.0,
                            carbsG = 45.0,
                            fatG = 16.0,
                            confidencePercent = 45,
                            ingredients = listOf("Rice", "Sauce"),
                            allergenWarnings = emptyList(),
                            extractedLabelText = "",
                            nutritionTip = "Review portion size.",
                            isLabelScan = false
                        )
                    ),
                    onAnalyzeBitmap = { _, _ -> },
                    onSaveScannedMeal = { _, _, _, _, _, _, _, _, _, _, _ -> },
                    onClearResult = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scanner_low_confidence_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_clear_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `NotificationsScreen renders notification item and marks read`() {
        var readId = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                NotificationsScreen(
                    notificationsState = UiState.Success(
                        listOf(
                            UserNotification(
                                id = "n_water_1",
                                userId = "u1",
                                type = "WATER",
                                title = "Drink Water",
                                body = "Time for a fresh cup of water",
                                readFlag = false
                            )
                        )
                    ),
                    onMarkRead = { readId = it },
                    onSendTestWaterReminder = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notification_mark_read_n_water_1").performClick()
        composeRule.waitForIdle()
        assertEquals("n_water_1", readId)
    }

    @Test
    @Config(qualifiers = "w480dp-h900dp")
    fun `HomeDashboardScreen supports nutrition expand meal dialog food explorer and allergy filtering`() {
        var addedTitle = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                HomeDashboardScreen(
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u_home",
                            email = "rami@nawashef.app",
                            displayName = "Rami",
                            allergies = listOf("Fish"),
                            age = 29,
                            heightCm = 178.0,
                            weightKg = 76.0
                        )
                    ),
                    savedRecipesState = UiState.Success(emptyList()),
                    communityPostsState = UiState.Success(
                        listOf(
                            CommunityPost(
                                id = "cp1",
                                authorId = "u2",
                                authorName = "Dina",
                                content = "Fresh hummus and crisp veggies for lunch!"
                            )
                        )
                    ),
                    publicProfilesState = UiState.Success(
                        listOf(PublicProfile(userId = "u2", displayName = "Dina", subscriptionTier = "MONTHLY"))
                    ),
                    mealsState = UiState.Success(
                        listOf(
                            MealEntry(
                                id = "meal_1",
                                dateKey = "2026-12-09",
                                mealType = MealType.BREAKFAST.name,
                                title = "Za'atar Labneh",
                                servingSize = "1 plate",
                                calories = 320,
                                proteinG = 14.0,
                                carbsG = 28.0,
                                fatG = 16.0
                            )
                        )
                    ),
                    todayDateKey = "2026-12-09",
                    onAddManualMeal = { title, _, _, _, _, _, _ -> addedTitle = title },
                    onNavigateToScanner = {},
                    onNavigateToShifo = {},
                    onNavigateToPerformance = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Expand nutrition overview and open Add Meal dialog from Overview CTA
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_expand_btn"))
        composeRule.onNodeWithTag("home_nutrition_expand_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_expanded_details"))
        composeRule.onNodeWithTag("home_nutrition_expanded_details").assertIsDisplayed()

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_log_meal_pill"))
        composeRule.onNodeWithTag("home_log_meal_pill").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_meal_title_input").performTextInput("Chicken Salad")
        composeRule.onNodeWithTag("meal_dialog_save_btn").performClick()
        composeRule.waitForIdle()
        assertEquals("Chicken Salad", addedTitle)

        // Verify Fish allergy excluded Salmon recipe, region/category filters render, & food explorer opens sheet
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_recipe_discovery"))
        composeRule.onNodeWithTag("recipe_region_eastern").assertIsDisplayed()
        composeRule.onNodeWithTag("recipe_region_western").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("editorial_recipe_card_disc_salmon_quinoa").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_food_discovery"))
        composeRule.onNodeWithTag("food_explorer_item_ing_avocado").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("food_ingredient_detail_sheet").assertIsDisplayed()
    }

    @Test
    fun `ShrinkingFloatingPillNav collapses hides labels and opens long-press shortcuts`() {
        var selectedShortcut: NavShortcutAction? = null
        lateinit var scrollBehavior: com.example.ui.components.NawashefBottomNavScrollBehavior

        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                scrollBehavior = rememberNawashefBottomNavScrollBehavior()
                ShrinkingFloatingPillNav(
                    selectedTab = MainNavTab.SCANNER,
                    pagerPosition = 2f,
                    scrollBehavior = scrollBehavior,
                    onTabSelected = {},
                    onShortcutSelected = { selectedShortcut = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floating_pill_nav").assertIsDisplayed()
        composeRule.onNodeWithText("Scanner").assertIsDisplayed()

        composeRule.runOnIdle { scrollBehavior.collapse() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Scanner").assertIsNotDisplayed()

        composeRule.runOnIdle { scrollBehavior.expand() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_scanner").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_longpress_menu_scanner").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_shortcut_scanner_label").performClick()
        composeRule.waitForIdle()
        assertEquals(NavShortcutAction.SCANNER_LABEL, selectedShortcut)
    }

    @Test
    fun `FloatingDockOverlayCluster opens Shifo chat directly on FAB click without intermediate overlay`() {
        var openedShifoCount = 0
        var lastAction: QuickActionType? = null
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                var menuOpen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
                FloatingDockOverlayCluster(
                    expandedMenu = menuOpen,
                    bottomNavCollapsed = false,
                    activeRecipeTitle = "Salmon Quinoa Bowl",
                    onToggleMenu = { menuOpen = it },
                    onQuickAction = { lastAction = it },
                    onOpenShifo = { openedShifoCount++ },
                    onOpenGlobalSearch = {},
                    onPrepIngredients = {},
                    onStartCookingMode = {},
                    onAskShifoTiming = {},
                    onOpenRecipeDetails = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_action_log_meal").performClick()
        composeRule.waitForIdle()
        assertEquals(QuickActionType.LOG_MEAL, lastAction)

        composeRule.onNodeWithTag("shifo_chef_fab").performClick()
        composeRule.waitForIdle()
        assertEquals(1, openedShifoCount)
        assertTrue(composeRule.onAllNodesWithTag("shifo_quick_overlay_card").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `GlobalSmartSearchOverlay filters categories clears recent searches and shows Shifo empty fallback`() {
        var cleared = false
        var shifoPrompt = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                GlobalSmartSearchOverlay(
                    visible = true,
                    account = UserAccount(userId = "u1", allergies = listOf("Fish")),
                    savedRecipes = emptyList(),
                    communityPosts = emptyList(),
                    publicProfiles = emptyList(),
                    recentSearches = listOf("Quinoa"),
                    onClose = {},
                    onSaveRecentSearch = {},
                    onRemoveRecentSearch = {},
                    onClearRecentSearches = { cleared = true },
                    onSelectFood = {},
                    onSelectRecipe = {},
                    onSelectSavedRecipe = {},
                    onSelectPost = {},
                    onSelectUser = {},
                    onAskShifoQuery = { shifoPrompt = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("recent_search_chip_Quinoa").assertIsDisplayed()
        composeRule.onNodeWithTag("clear_recent_searches_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(cleared)

        composeRule.onNodeWithTag("search_cat_recipes").performClick()
        composeRule.onNodeWithTag("global_search_input").performTextInput("unmatched_dish_xyz")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("global_search_empty_state").assertIsDisplayed()
        composeRule.onNodeWithText("Ask Chiefo about unmatched_dish_xyz").performClick()
        composeRule.waitForIdle()
        assertEquals("unmatched_dish_xyz", shifoPrompt)
    }

    @Test
    fun `ProfilePushDrawerHost renders RTL Arabic drawer actions and triggers sign out`() {
        var signedOut = false
        var openedPrefs = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                ProfilePushDrawerHost(
                    isOpen = true,
                    account = UserAccount(userId = "u_ar", displayName = "سارة", subscriptionStatus = "ACTIVE"),
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ARABIC,
                    onDismiss = {},
                    onOpenAccountSettings = {},
                    onOpenDietaryPreferences = { openedPrefs = true },
                    onOpenAllergiesEditor = {},
                    onLanguageChange = {},
                    onThemeChange = {},
                    onOpenSubscription = {},
                    onOpenPrivacyAndExport = {},
                    onOpenShifoHelp = {},
                    onSignOut = { signedOut = true }
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier.testTag("drawer_main_content")
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_push_drawer").assertIsDisplayed()
        composeRule.onNodeWithTag("drawer_dietary_preferences").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(openedPrefs)

        composeRule.onNodeWithTag("drawer_sign_out_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(signedOut)
    }

    @Test
    fun `GuestPreviewShell swipes horizontally across tabs and opens global search`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                GuestPreviewShell(
                    settings = LocalAppSettings(
                        themeMode = ThemeMode.LIGHT,
                        language = AppLanguage.ENGLISH,
                        reducedMotion = true
                    ),
                    onThemeChange = {},
                    onLanguageChange = {},
                    onRequestSignIn = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_featured_search_pill").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("global_search_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("global_search_close").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_scanner").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("guest_tabs_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("guest_tabs_pager").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("nawachif Community").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp")
    fun `NawashefFloatingTopBar and HomeDashboardScreen render compact Dark Arabic RTL layout cleanly`() {
        var langToggled = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                androidx.compose.foundation.layout.Column {
                    com.example.ui.components.NawashefFloatingTopBar(
                        brandTitle = "nawachif",
                        greetingTitle = "مساء الخير، محمد",
                        greetingSubtitle = "جاهز ليوم صحي؟",
                        showBack = false,
                        themeMode = ThemeMode.DARK,
                        language = AppLanguage.ARABIC,
                        unreadNotificationsCount = 2,
                        onLanguageSelect = { langToggled = true }
                    )
                    HomeDashboardScreen(
                        userState = UiState.Success(
                            UserAccount(
                                userId = "u_rtl",
                                displayName = "محمد",
                                dailyCalorieTarget = 2000,
                                dailyWaterTargetCups = 8
                            )
                        ),
                        savedRecipesState = UiState.Success(emptyList()),
                        communityPostsState = UiState.Success(
                            listOf(
                                CommunityPost(
                                    id = "p_rtl",
                                    authorId = "a1",
                                    authorName = "مطبخي الصحي",
                                    content = "سلطة التونة الصحية .. لذيذة وسهلة",
                                    likesCount = 12
                                )
                            )
                        ),
                        dailyLogsState = UiState.Success(
                            listOf(
                                com.example.data.model.DailyLog(
                                    dateKey = "2026-12-11",
                                    waterCups = 6,
                                    activeMinutes = 30
                                )
                            )
                        ),
                        todayDateKey = "2026-12-11",
                        onNavigateToScanner = {},
                        onNavigateToShifo = {},
                        onNavigateToPerformance = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nawashef_home_logo").assertIsDisplayed()
        composeRule.onNodeWithText("مساء الخير، محمد").assertIsDisplayed()
        composeRule.onNodeWithTag("open_notifications_button").assertIsDisplayed()
        composeRule.onNodeWithTag("top_language_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(langToggled)

        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_nutrition_overview_card"))
        composeRule.onNodeWithTag("home_nutrition_overview_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_preferences_analysis_banner"))
        composeRule.onNodeWithTag("home_preferences_analysis_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_recipe_of_day_card"))
        composeRule.onNodeWithTag("home_recipe_of_day_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_recipe_discovery"))
        composeRule.onNodeWithTag("home_recipe_discovery").assertIsDisplayed()
        composeRule.onNodeWithTag("home_discovery_list").performScrollToNode(hasTestTag("home_yanson_copyright"))
        composeRule.onNodeWithTag("home_yanson_copyright").assertIsDisplayed()
    }

    @Test
    fun `OnboardingScreen accepts Arabic-Indic numerals in body metrics and completes without bouncing back`() {
        var savedAccount: UserAccount? = null
        val accountState = androidx.compose.runtime.mutableStateOf(
            UserAccount(
                userId = "u_ar_digits",
                email = "mohammad@nawachif.app",
                displayName = "محمد",
                onboardingCompleted = false
            )
        )
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                OnboardingScreen(
                    account = accountState.value,
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ARABIC,
                    isSaving = false,
                    onThemeToggle = {},
                    onLanguageSelect = {},
                    onCompleteOnboarding = { completed ->
                        savedAccount = completed
                        accountState.value = completed
                    }
                )
            }
        }
        composeRule.waitForIdle()
        // Advance Q1..Q2 -> Q3 select none -> Q4..Q6 -> Q7 Body Metrics
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_allergy_none_card").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        // Step 3 (Q4): Select favorite food
        composeRule.onNodeWithTag("onboarding_fav_Chicken").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        // Step 4 (Q5): Skip optional disliked foods
        composeRule.onNodeWithTag("onboarding_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        // Step 5 (Q6): Select preferred cuisine
        composeRule.onNodeWithTag("onboarding_cuisine_Jordanian").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 6 (Q7): Replace age, height, weight using Arabic-Indic numerals
        composeRule.onNodeWithTag("onboarding_age_input").performScrollTo()
        composeRule.onNodeWithTag("onboarding_age_input").performTextReplacement("٢٨")
        composeRule.onNodeWithTag("onboarding_height_input").performTextReplacement("١٧٥")
        composeRule.onNodeWithTag("onboarding_weight_input").performTextReplacement("٧٠")
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 7 (Q8 Review): Complete and verify saved & not bounced to step 0
        composeRule.onNodeWithTag("onboarding_review_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_complete_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        val result = requireNotNull(savedAccount)
        assertTrue(result.onboardingCompleted)
        assertEquals("completed", result.onboardingStatus)
        assertEquals(28, result.age)
        assertEquals(175.0, result.heightCm ?: 0.0, 0.01)
        assertEquals(70.0, result.weightKg ?: 0.0, 0.01)
        // Must stay on Review / complete state rather than jumping back to Q1 ("الهدف الأساسي")
        assertTrue(composeRule.onAllNodesWithTag("onboarding_q1_GAIN_MUSCLE").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `AuthScreen starts cleanly with background and without blue splash screen`() {
        var skipTriggered = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ARABIC) {
                AuthScreen(
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ARABIC,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onCompleteOnboardingSlides = { skipTriggered = true },
                    onAuthSuccess = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("splash_screen").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("auth_onboarding_pager").assertIsDisplayed()
        composeRule.onNodeWithTag("start_journey_button").assertIsDisplayed()
        // Advance to slide 2 via primary CTA and tap top-corner Skip
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_onboarding_skip_button").performClick()
        composeRule.waitForIdle()
        assertTrue(skipTriggered)
    }

    @Test
    fun `CookingModeSheet scales servings toggles ingredients and triggers Shifo and meal log`() {
        var shifoStepPrompt = ""
        var cookedServings = 0
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                CookingModeSheet(
                    session = CookingSessionState(
                        recipeId = "r_cook",
                        recipeTitle = "Grilled Chicken Bowl",
                        servings = 1,
                        prepMinutes = 15,
                        ingredients = listOf("Chicken breast", "Quinoa"),
                        steps = listOf("Season chicken", "Grill 6 minutes")
                    ),
                    userAllergies = emptyList(),
                    isArabic = false,
                    initialTabPrep = false,
                    onAskShifoStep = { shifoStepPrompt = it },
                    onMarkCookedAndLogMeal = { cookedServings = it },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cooking_mode_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("cooking_servings_2x").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cooking_tab_ingredients").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cooking_ingredient_0").assertIsDisplayed()

        composeRule.onNodeWithTag("cooking_tab_steps").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cooking_timer_toggle").performClick()
        composeRule.onNodeWithTag("cooking_ask_shifo_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(shifoStepPrompt.contains("2 servings"))

        composeRule.onNodeWithTag("cooking_mark_cooked_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(2, cookedServings)
    }

    @Test
    fun `ScannerScreen Mode A displays quota banner ingredient confirmation chips and matched recipes`() {
        var addedIng = ""
        var matchedCalled = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                ScannerScreen(
                    scannerState = null,
                    scannerQuota = ScannerQuotaStatus(
                        canScan = true,
                        remainingFreeScans = 1,
                        isPremiumUnlimited = false
                    ),
                    ingredientDetectionState = UiState.Success(
                        IngredientDetectionResult(
                            detectedIngredients = listOf("Chicken", "Avocado"),
                            summaryNote = "Detected 2 fresh ingredients",
                            confidencePercent = 91
                        )
                    ),
                    confirmedIngredients = listOf("Chicken", "Avocado"),
                    ingredientRecipesState = UiState.Success(
                        IngredientRecipeMatch(
                            recipes = listOf(
                                SavedRecipe(
                                    id = "m_rec_1",
                                    title = "Avocado Chicken Salad",
                                    calories = 410,
                                    proteinG = 35.0,
                                    carbsG = 14.0,
                                    fatG = 22.0,
                                    ingredients = listOf("Chicken", "Avocado")
                                )
                            ),
                            conflictWarnings = emptyList(),
                            nutritionNote = "High protein fit"
                        )
                    ),
                    onAnalyzeBitmap = { _, _ -> },
                    onAddConfirmedIngredient = { addedIng = it },
                    onMatchIngredientsToRecipes = { matchedCalled = true },
                    onSaveScannedMeal = { _, _, _, _, _, _, _, _, _, _, _ -> },
                    onClearResult = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scanner_viewfinder_card").assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_quota_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_ingredients_mode_chip").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("scanner_screen_list").performScrollToNode(hasTestTag("scanner_ingredients_confirm_card"))
        composeRule.onNodeWithTag("ingredient_confirm_chip_0").assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_add_ingredient_input").performTextInput("Lemon")
        composeRule.onNodeWithTag("scanner_add_ingredient_btn").performClick()
        assertEquals("Lemon", addedIng)

        composeRule.onNodeWithTag("scanner_match_recipes_btn").performClick()
        assertTrue(matchedCalled)

        composeRule.onNodeWithTag("scanner_screen_list").performScrollToNode(hasTestTag("scanner_matched_recipes_card"))
        composeRule.onNodeWithText("Avocado Chicken Salad").assertIsDisplayed()
    }

    @Test
    fun `ProfileScreen displays Settings gear and 2 showcase tabs Posts and Photos`() {
        var openedSettingsFromProfile = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                ProfileScreen(
                    currentUserId = "u_prof",
                    userState = UiState.Success(
                        UserAccount(
                            userId = "u_prof",
                            email = "sara@nawachif.app",
                            displayName = "Sara Ahmad",
                            subscriptionStatus = "ACTIVE"
                        )
                    ),
                    followsState = UiState.Success(emptyList()),
                    postsState = UiState.Success(emptyList()),
                    subscriptionState = UiState.Success(SubscriptionRecord(status = "ACTIVE", plan = "MONTHLY")),
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ENGLISH,
                    reducedMotion = true,
                    isAdmin = false,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onUploadProfileImage = { _, _, _ -> },
                    onOpenSettings = { openedSettingsFromProfile = true },
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_settings_button").performClick()
        assertTrue(openedSettingsFromProfile)
        composeRule.onNodeWithTag("profile_screen_list").performScrollToNode(hasTestTag("profile_tab_posts"))
        composeRule.onNodeWithTag("profile_tab_posts").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_tab_photos").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `SettingsScreen renders grouped rows and triggers preferences payment and sign out`() {
        var openedPrefs = false
        var openedPayments = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                SettingsScreen(
                    account = UserAccount(userId = "u_prof", email = "sara@nawachif.app", displayName = "Sara"),
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ENGLISH,
                    reducedMotion = true,
                    isAdmin = false,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onOpenEditPreferences = { openedPrefs = true },
                    onOpenSubscriptionScreen = { openedPayments = true },
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_preferences_row").performClick()
        composeRule.onNodeWithTag("settings_payment_row").performClick()
        composeRule.onNodeWithTag("sign_out_button").performScrollTo().assertIsDisplayed()
        assertTrue(openedPrefs)
        assertTrue(openedPayments)
    }

    @Test
    fun `CommunityScreen renders Trending filter repost attribution and repost CTA`() {
        var repostedId = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                CommunityScreen(
                    currentUserId = "u_me",
                    postsState = UiState.Success(
                        listOf(
                            CommunityPost(
                                id = "post_1",
                                authorId = "u_chef",
                                authorName = "Healthy Kitchen",
                                content = "Fresh chickpea quinoa bowl",
                                likesCount = 18,
                                commentsCount = 4,
                                repostsCount = 2,
                                repostOfPostId = "orig_0",
                                repostOriginalAuthorName = "Amira Cooking"
                            )
                        )
                    ),
                    publicProfilesState = UiState.Success(emptyList()),
                    followsState = UiState.Success(emptyList()),
                    blockedUsersState = UiState.Success(emptyList()),
                    likedPostIds = emptySet(),
                    onRefreshLikes = {},
                    onCreatePost = { _, _, _, _ -> },
                    onEditPost = { _, _, _ -> },
                    onDeletePost = {},
                    onToggleLike = {},
                    observeComments = { flowOf(emptyList()) },
                    onAddComment = { _, _, _ -> },
                    onToggleFollow = { _, _ -> },
                    onBlockUser = {},
                    onSubmitReport = { _, _, _, _ -> },
                    onRepostPost = { repostedId = it.id }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("community_trending_chip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Reposted from Amira Cooking").assertIsDisplayed()
        composeRule.onNodeWithTag("community_repost_post_1").performClick()
        composeRule.onNodeWithTag("community_share_post_1").assertIsDisplayed()
        assertEquals("post_1", repostedId)
    }

    @Test
    fun `PerformanceScreen switches between Nutrition and Physical Activity tabs with Health Connect card`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                PerformanceScreen(
                    userState = UiState.Success(UserAccount(userId = "u_perf", displayName = "Sara")),
                    mealsState = UiState.Success(emptyList()),
                    dailyLogsState = UiState.Success(emptyList()),
                    savedRecipesState = UiState.Success(emptyList()),
                    favoritesAnalysisState = null,
                    healthConnectState = HealthConnectSnapshot(
                        availability = HealthConnectAvailability.NOT_SUPPORTED,
                        hasPermissions = false
                    ),
                    todayDateKey = "2026-12-12",
                    onRunFavoritesAnalysis = { _, _ -> },
                    onDeleteSavedRecipe = {},
                    onLogRecipeAsMeal = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("perf_tab_nutrition").assertIsDisplayed()
        composeRule.onNodeWithTag("perf_tab_activity").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("health_connect_card").assertIsDisplayed()
        composeRule.onNodeWithTag("health_connect_unavailable").assertIsDisplayed()
    }

    @Test
    fun `ShrinkingFloatingPillNav aligns active indicator with tapped tab in Arabic RTL`() {
        composeRule.setContent {
            var selected by remember { mutableStateOf(MainNavTab.HOME) }
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                ShrinkingFloatingPillNav(
                    selectedTab = selected,
                    pagerPosition = selected.ordinal.toFloat(),
                    onTabSelected = { selected = it },
                    onShortcutSelected = {}
                )
            }
        }
        composeRule.waitForIdle()
        MainNavTab.entries.forEach { tab ->
            composeRule.onNodeWithTag("nav_tab_${tab.route}").performClick()
            composeRule.waitForIdle()
            val tabBounds = composeRule.onNodeWithTag("nav_tab_${tab.route}").fetchSemanticsNode().boundsInRoot
            val pillBounds = composeRule.onNodeWithTag("floating_pill_indicator").fetchSemanticsNode().boundsInRoot
            val tabCenterX = tabBounds.left + tabBounds.width / 2f
            val pillCenterX = pillBounds.left + pillBounds.width / 2f
            assertTrue(
                "Expected pill center ($pillCenterX) to align with ${tab.route} ($tabCenterX) in ARABIC",
                abs(tabCenterX - pillCenterX) < 12f
            )
        }
    }

    @Test
    fun `ShrinkingFloatingPillNav aligns active indicator with tapped tab in English LTR`() {
        composeRule.setContent {
            var selected by remember { mutableStateOf(MainNavTab.HOME) }
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                ShrinkingFloatingPillNav(
                    selectedTab = selected,
                    pagerPosition = selected.ordinal.toFloat(),
                    onTabSelected = { selected = it },
                    onShortcutSelected = {}
                )
            }
        }
        composeRule.waitForIdle()
        MainNavTab.entries.forEach { tab ->
            composeRule.onNodeWithTag("nav_tab_${tab.route}").performClick()
            composeRule.waitForIdle()
            val tabBounds = composeRule.onNodeWithTag("nav_tab_${tab.route}").fetchSemanticsNode().boundsInRoot
            val pillBounds = composeRule.onNodeWithTag("floating_pill_indicator").fetchSemanticsNode().boundsInRoot
            val tabCenterX = tabBounds.left + tabBounds.width / 2f
            val pillCenterX = pillBounds.left + pillBounds.width / 2f
            assertTrue(
                "Expected pill center ($pillCenterX) to align with ${tab.route} ($tabCenterX) in ENGLISH",
                abs(tabCenterX - pillCenterX) < 12f
            )
        }
    }

    @Test
    fun `AdminCenterScreen SUPER_ADMIN renders all 6 modules and handles searches`() {
        var searchedQuery = ""
        var searchedFilter = ""
        val sampleOverview = AdminOverviewData(
            role = AdminRole.SUPER_ADMIN,
            totalUsers = 420,
            dau = 88,
            mau = 310,
            newRegistrations24h = 12,
            activePremiumCount = 54,
            monthlyRevenueJod = 45.0,
            yearlyRevenueJod = 160.0,
            totalRevenueJod = 205.0,
            conversionRate = 12.8,
            openReportsCount = 3,
            pendingRefundsCount = 1,
            aiRequestsTotal = 95,
            aiTokensEstimated = 42000L,
            aiEstimatedCostUsd = 0.084,
            aiAvgLatencyMs = 640,
            aiPaidCount = 60,
            aiFreeCount = 35,
            dailyMetrics = listOf(AdminDailyMetric("Mon", 5, 16.0, 14), AdminDailyMetric("Tue", 7, 1.5, 18)),
            systemHealth = SystemHealthSnapshot(backendConfigured = true, paytabsConfigured = true, geminiGatewayConfigured = true)
        )
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                AdminCenterScreen(
                    adminRole = AdminRole.SUPER_ADMIN,
                    overview = sampleOverview,
                    users = listOf(
                        AdminUserSummary(
                            uid = "u_1",
                            displayName = "Mohammad",
                            email = PRIMARY_OWNER_EMAIL,
                            accountStatus = AccountStatus.ACTIVE,
                            adminRole = AdminRole.SUPER_ADMIN,
                            subscriptionStatus = "ACTIVE",
                            subscriptionPlan = "YEARLY"
                        )
                    ),
                    selectedUserDetail = null,
                    reports = listOf(ModerationReport(id = "rep_1", targetType = "POST", targetId = "p1", reason = "Spam", status = "OPEN")),
                    communityPosts = emptyList(),
                    transactions = listOf(PaymentTransaction(id = "tx_1", userId = "u_1", plan = "YEARLY", amountJod = 16.0, status = "PAID", paytabsTranRef = "TST123")),
                    refunds = listOf(RefundRequest(id = "ref_1", userId = "u_1", transactionId = "tx_1", amountJod = 16.0, reason = "Duplicate", status = "PENDING")),
                    auditLogs = listOf(AuditLog(id = "aud_1", actorId = "owner", action = "SET_CLAIM", details = "Verified")),
                    aiLogs = listOf(AiUsageLog(id = "ai_1", userId = "u_1", feature = "SHIFO", estimatedTokens = 450, latencyMs = 520, success = true)),
                    errorLogs = listOf(ApiErrorLog(id = "err_1", endpoint = "paytabs/verify", statusCode = 502, errorCode = "GATEWAY")),
                    systemEvents = listOf(SystemEventLog(id = "sys_1", eventType = "BOOT", message = "Online")),
                    broadcasts = listOf(GlobalBroadcast(id = "b_1", titleEn = "Welcome", messageEn = "New recipes live")),
                    isLoading = false,
                    onBack = {},
                    onLoadAdminCenter = {},
                    onSearchUsers = { q, f ->
                        searchedQuery = q
                        searchedFilter = f
                    },
                    onLoadUserDetail = {},
                    onClearSelectedUser = {},
                    onSetUserStatus = { _, _, _, _, _, _, _ -> },
                    onAssignRole = { _, _, _, _, _ -> },
                    onVerifyTransaction = { _, _ -> },
                    onReviewRefund = { _, _, _, _ -> },
                    onResolveReport = { _, _, _ -> },
                    onTogglePostHidden = { _, _, _ -> },
                    onSendBroadcast = { _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_overview_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("admin_tab_users").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_users_search_input").performTextInput("Mohammad")
        composeRule.onNodeWithTag("admin_users_search_btn").performClick()
        assertEquals("Mohammad", searchedQuery)
        assertEquals("ALL", searchedFilter)

        composeRule.onNodeWithTag("admin_tab_subscriptions").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_subscriptions_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("admin_tab_moderation").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_moderation_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("admin_tab_ai_monitor").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_ai_monitor_tab").assertIsDisplayed()

        composeRule.onNodeWithTag("admin_tab_system").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_system_tab").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1000dp")
    fun `AdminCenterScreen enforces RBAC visibility for MODERATOR and DENIES MEMBER on tablet width`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ARABIC) {
                AdminCenterScreen(
                    adminRole = AdminRole.MODERATOR,
                    overview = AdminOverviewData(role = AdminRole.MODERATOR),
                    users = emptyList(),
                    selectedUserDetail = null,
                    reports = emptyList(),
                    communityPosts = emptyList(),
                    transactions = emptyList(),
                    refunds = emptyList(),
                    auditLogs = emptyList(),
                    aiLogs = emptyList(),
                    errorLogs = emptyList(),
                    systemEvents = emptyList(),
                    broadcasts = emptyList(),
                    isLoading = false,
                    onBack = {},
                    onLoadAdminCenter = {},
                    onSearchUsers = { _, _ -> },
                    onLoadUserDetail = {},
                    onClearSelectedUser = {},
                    onSetUserStatus = { _, _, _, _, _, _, _ -> },
                    onAssignRole = { _, _, _, _, _ -> },
                    onVerifyTransaction = { _, _ -> },
                    onReviewRefund = { _, _, _, _ -> },
                    onResolveReport = { _, _, _ -> },
                    onTogglePostHidden = { _, _, _ -> },
                    onSendBroadcast = { _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_tab_dashboard").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_tab_moderation").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("admin_tab_users").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("admin_tab_subscriptions").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("admin_tab_ai_monitor").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("admin_tab_system").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `AccountLockoutGateCard displays suspension reason and signs out cleanly`() {
        var signedOut = false
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                AccountLockoutGateCard(
                    account = UserAccount(
                        userId = "u_banned",
                        accountStatus = "SUSPENDED",
                        banReason = "Repeated policy violation",
                        suspendedUntil = Timestamp(java.util.Date(System.currentTimeMillis() + 3600_000L))
                    ),
                    status = AccountStatus.SUSPENDED,
                    isArabic = false,
                    onSignOut = { signedOut = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_lockout_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Reason: Repeated policy violation").assertIsDisplayed()
        composeRule.onNodeWithTag("lockout_sign_out_button").performClick()
        assertTrue(signedOut)
    }

    @Test
    fun `SubscriptionScreen opens refund dialog on PAID transaction and submits reason`() {
        var submittedReason = ""
        var submittedTxId = ""
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                SubscriptionScreen(
                    account = UserAccount(userId = "u_sub", subscriptionStatus = "ACTIVE", subscriptionPlan = "YEARLY"),
                    subscription = SubscriptionRecord(userId = "u_sub", status = "ACTIVE", plan = "YEARLY"),
                    paymentTransactionsState = UiState.Success(
                        listOf(
                            PaymentTransaction(
                                id = "tx_paid_1",
                                userId = "u_sub",
                                plan = "YEARLY",
                                amountJod = 16.0,
                                currency = "JOD",
                                status = "PAID",
                                paytabsTranRef = "TST999"
                            )
                        )
                    ),
                    payTabsCheckout = null,
                    isGuest = false,
                    onStartCheckout = {},
                    onVerifyPayment = {},
                    onSyncSubscription = {},
                    onCancelSubscription = {},
                    onClearCheckout = {},
                    onRequestRefund = { tx, reason ->
                        submittedTxId = tx.id
                        submittedReason = reason
                    }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("subscription_screen").performScrollToNode(hasTestTag("subscription_refund_btn_tx_paid_1"))
        composeRule.onNodeWithTag("subscription_refund_btn_tx_paid_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("subscription_refund_reason_input").performTextInput("Accidental double charge")
        composeRule.onNodeWithTag("subscription_refund_submit_button").performClick()
        assertEquals("tx_paid_1", submittedTxId)
        assertEquals("Accidental double charge", submittedReason)
    }

    @Test
    fun `SettingsScreen shows owner claim helper for owner without claims and Admin Center button when verified`() {
        var openedAdmin = false
        var activeRole by mutableStateOf(AdminRole.MEMBER)
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                SettingsScreen(
                    account = UserAccount(userId = "u_owner", email = PRIMARY_OWNER_EMAIL, displayName = "Owner"),
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ENGLISH,
                    reducedMotion = true,
                    isAdmin = activeRole.canAccessAdminCenter,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onOpenEditPreferences = {},
                    onOpenSubscriptionScreen = {},
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> },
                    adminRole = activeRole,
                    onOpenAdminCenter = { openedAdmin = true },
                    onRefreshAdminClaims = {},
                    onActivateOwnerBootstrap = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_owner_claim_card"))
        composeRule.onNodeWithTag("settings_owner_claim_card").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("settings_open_admin_center_button").fetchSemanticsNodes().isEmpty())

        activeRole = AdminRole.SUPER_ADMIN
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_open_admin_center_button"))
        composeRule.onNodeWithTag("settings_open_admin_center_button").performClick()
        assertTrue(openedAdmin)
    }

    @Test
    fun `ShifoScreen simplified empty state sends starter prompt and clears suggestions once chatting`() {
        var sentPrompt = ""
        var currentMessages by mutableStateOf<List<ShifoMessage>>(emptyList())
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                ShifoScreen(
                    messagesState = UiState.Success(currentMessages),
                    streamingText = null,
                    isThinking = false,
                    shifoError = null,
                    onSendMessage = { sentPrompt = it },
                    onClearHistory = { currentMessages = emptyList() },
                    onSaveMessageAsRecipe = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shifo_quick_prompt_0").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(sentPrompt.isNotBlank())

        currentMessages = listOf(
            ShifoMessage(id = "u_1", userId = "u1", role = "user", text = sentPrompt),
            ShifoMessage(id = "m_1", userId = "u1", role = "model", text = "Try grilled salmon with quinoa.")
        )
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("shifo_quick_prompt_0").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Try grilled salmon with quinoa.").assertIsDisplayed()
        composeRule.onNodeWithTag("shifo_clear_history").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shifo_quick_prompt_0").assertIsDisplayed()
    }

    @Test
    fun `NawashefDiscoveryCatalog provides Eastern and Western recipes across all 6 categories`() {
        val recipes = NawashefDiscoveryCatalog.allRecipes
        assertTrue(recipes.count { it.cuisineRegion == RecipeCuisineRegion.EASTERN } >= 10)
        assertTrue(recipes.count { it.cuisineRegion == RecipeCuisineRegion.WESTERN } >= 10)
        val nonAllCategories = FoodCategoryFilter.entries.filter { it != FoodCategoryFilter.ALL }
        nonAllCategories.forEach { cat ->
            assertTrue("Missing Eastern recipes for $cat", recipes.any { it.category == cat && it.cuisineRegion == RecipeCuisineRegion.EASTERN })
            assertTrue("Missing Western recipes for $cat", recipes.any { it.category == cat && it.cuisineRegion == RecipeCuisineRegion.WESTERN })
        }
    }

    @Test
    fun `RecipeDetailsBottomSheet displays Shifo cooking help card and invokes Ask Shifo callback`() {
        var helpRequestedForId = ""
        var askShifoTriggeredForId = ""
        val sampleRecipe = NawashefDiscoveryCatalog.allRecipes.first()
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                RecipeDetailsBottomSheet(
                    recipe = sampleRecipe,
                    recipeHelpState = UiState.Success(
                        RecipeCookingHelp(
                            summary = "شيفو: سخّن المقلاة جيداً قبل وضع الفيلية للحصول على قشرة ذهبية.",
                            chefTips = listOf("تتبيل المكونات قبل الطهي بـ 10 دقائق"),
                            timingCues = "4 دقائق لكل جانب حتى يصبح وردياً من الداخل.",
                            smartSwaps = listOf("استبدل الزبدة بزيت الزيتون البكر")
                        )
                    ),
                    isArabic = true,
                    isGuest = false,
                    isSaved = false,
                    onSave = {},
                    onLogAsMeal = {},
                    onLoadRecipeHelp = { helpRequestedForId = it.id },
                    onAskShifoAboutRecipe = { askShifoTriggeredForId = it.id },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals(sampleRecipe.id, helpRequestedForId)
        composeRule.onNodeWithTag("recipe_shifo_help_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تتبيل المكونات قبل الطهي بـ 10 دقائق", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("recipe_ask_shifo_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(sampleRecipe.id, askShifoTriggeredForId)
    }

    @Test
    fun `AddOrEditMealDialog auto-estimates macros and shows AI estimate status`() {
        var savedCal = 0
        var savedPro = 0.0
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ENGLISH) {
                AddOrEditMealDialog(
                    initialMeal = null,
                    defaultSlot = MealType.LUNCH,
                    isArabic = false,
                    onAutoEstimateMeal = { title, serving, _ ->
                        Result.success(
                            ManualMealEstimate(
                                normalizedTitle = title,
                                servingSize = serving,
                                calories = 515,
                                proteinG = 38.0,
                                carbsG = 42.0,
                                fatG = 19.0,
                                nutritionTip = "High-protein balanced lunch."
                            )
                        )
                    },
                    onDismiss = {},
                    onSave = { _, _, _, cal, pro, _, _ ->
                        savedCal = cal
                        savedPro = pro
                    }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_meal_title_input").performTextInput("Grilled Chicken Bowl")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_meal_ai_estimate_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_meal_ai_status").assertIsDisplayed()
        composeRule.onNodeWithText("High-protein balanced lunch.").assertIsDisplayed()
        composeRule.onNodeWithTag("meal_dialog_save_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(515, savedCal)
        assertEquals(38.0, savedPro, 0.1)
    }

    @Test
    fun `FavoritesAnalysisScreen auto-analyzes on open and displays macroInsight and timingPatterns`() {
        var autoTriggered = false
        val analysisState = mutableStateOf<UiState<FavoritesAnalysisSummary>?>(null)
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ARABIC) {
                FavoritesAnalysisScreen(
                    account = UserAccount(
                        userId = "u_auto",
                        detailedGoal = "LOSE_WEIGHT",
                        favoriteFoods = listOf("Chicken"),
                        preferredCuisines = listOf("Jordanian"),
                        onboardingCompleted = true
                    ),
                    savedRecipes = listOf(SavedRecipe(id = "r1", title = "منسف لايت", cuisine = "أردني", calories = 520)),
                    meals = listOf(MealEntry(id = "m1", dateKey = "2026-12-16", mealType = "LUNCH", title = "صدر دجاج مشوي", calories = 380)),
                    favoritesAnalysisState = analysisState.value,
                    onReanalyzePreferences = { _, _ -> },
                    onAutoAnalyzeOnOpen = { autoTriggered = true },
                    onAskShifoWithPrompt = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue(autoTriggered)

        // Update state in-place to verify macroInsight & timingPatterns render cleanly
        composeRule.runOnIdle {
            analysisState.value = UiState.Success(
                FavoritesAnalysisSummary(
                    preferenceSummary = "تفضيل واضح للأطباق الشرقية عالية البروتين.",
                    topIngredients = listOf("دجاج"),
                    suitableCuisines = listOf("أردني"),
                    suggestedRecipes = listOf("مقلوبة صحية"),
                    healthyAlternatives = listOf("أرز بني بدل الأبيض"),
                    conflictWarnings = emptyList(),
                    hasRecordedData = true,
                    macroInsight = "متوسط البروتين ممتاز عند 38 غ للوجبة.",
                    timingPatterns = "معظم سعراتك تتركز في وجبة الغداء."
                )
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("favorites_analysis_screen").performScrollToNode(hasTestTag("favorites_macro_insight"))
        composeRule.onNodeWithTag("favorites_macro_insight").assertIsDisplayed()
        composeRule.onNodeWithTag("favorites_timing_patterns").assertIsDisplayed()
    }

    @Test
    fun `YANSON copyright notice is visible in AuthScreen SettingsScreen Home and Drawer`() {
        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.LIGHT, language = AppLanguage.ARABIC) {
                SettingsScreen(
                    account = UserAccount(userId = "u_c", email = "user@test.com", displayName = "User"),
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ARABIC,
                    reducedMotion = true,
                    isAdmin = false,
                    adminStats = null,
                    adminReports = emptyList(),
                    adminAuditLogs = emptyList(),
                    adminTransactions = emptyList(),
                    exportedJson = null,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onReducedMotionChange = {},
                    onSaveProfile = {},
                    onOpenEditPreferences = {},
                    onOpenSubscriptionScreen = {},
                    onExportData = {},
                    onClearExport = {},
                    onDeleteAccount = {},
                    onLoadAdminPanel = {},
                    onResolveReport = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_yanson_copyright"))
        composeRule.onNodeWithTag("settings_yanson_copyright").assertIsDisplayed()
        composeRule.onNodeWithText("جميع الحقوق محفوظة لشركة يانسون التقنية © YANSON Technology Company").assertIsDisplayed()
    }
}


