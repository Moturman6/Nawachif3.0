package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.ActionState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LoginGateScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.NawashefTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp")
class NawashefRedesignFlowRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `AuthScreen English Slide 0 renders Discover CTA and omits removed pills and Premium footer`() {
        composeRule.setContent {
            NawashefTheme(
                themeMode = ThemeMode.LIGHT,
                language = AppLanguage.ENGLISH
            ) {
                AuthScreen(
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ENGLISH,
                    onThemeChange = {},
                    onLanguageChange = {},
                    onOpenPremiumPreview = {},
                    onCompleteOnboardingSlides = {},
                    onAuthSuccess = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Discover").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Tailored Plan • Safe Recipes • Shifo AI").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("nawachif Premium").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("start_journey_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Next").assertIsDisplayed()
    }

    @Test
    fun `LoginGateScreen Dark Arabic renders 3D luxury login CTAs error banner and triggers actions`() {
        var backClicked = false
        var googleClicked = false
        var guestClicked = false
        composeRule.setContent {
            NawashefTheme(
                themeMode = ThemeMode.DARK,
                language = AppLanguage.ARABIC
            ) {
                LoginGateScreen(
                    themeMode = ThemeMode.DARK,
                    language = AppLanguage.ARABIC,
                    actionState = ActionState.Error("تعذر الاتصال بخدمة Google"),
                    onBack = { backClicked = true },
                    onThemeChange = {},
                    onLanguageChange = {},
                    onGoogleSignIn = { googleClicked = true },
                    onContinueAsGuest = { guestClicked = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_gate_screen").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("بوابة حساب نواشف الآمنة").assertIsDisplayed()
        composeRule.onNodeWithText("تعذر الاتصال بخدمة Google").assertIsDisplayed()
        composeRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("login_continue_guest_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("login_gate_back_button").performClick()
        composeRule.waitForIdle()

        assertTrue(googleClicked)
        assertTrue(guestClicked)
        assertTrue(backClicked)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun `LoginGateScreen English Light Compact renders safely with reduced motion`() {
        var guestClicked = false
        composeRule.setContent {
            NawashefTheme(
                themeMode = ThemeMode.LIGHT,
                language = AppLanguage.ENGLISH,
                userReducedMotion = true
            ) {
                LoginGateScreen(
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ENGLISH,
                    actionState = ActionState.Idle,
                    onBack = {},
                    onThemeChange = {},
                    onLanguageChange = {},
                    onGoogleSignIn = {},
                    onContinueAsGuest = { guestClicked = true }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("login_gate_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("login_google_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_continue_guest_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(guestClicked)
    }

    @Test
    fun `OnboardingScreen Arabic Light renders all 8 3D editorial preference steps cleanly`() {
        var completedUser: UserAccount? = null
        composeRule.setContent {
            NawashefTheme(
                themeMode = ThemeMode.LIGHT,
                language = AppLanguage.ARABIC
            ) {
                OnboardingScreen(
                    account = UserAccount(
                        userId = "u_ar_luxury",
                        email = "sara@nawashef.app",
                        displayName = "سارة"
                    ),
                    themeMode = ThemeMode.LIGHT,
                    language = AppLanguage.ARABIC,
                    isSaving = false,
                    onThemeToggle = {},
                    onLanguageSelect = {},
                    onCompleteOnboarding = { completedUser = it }
                )
            }
        }
        composeRule.waitForIdle()

        // Q1
        composeRule.onNodeWithText("1 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_q1_LOSE_WEIGHT").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q2
        composeRule.onNodeWithText("2 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_diet_BALANCED").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q3
        composeRule.onNodeWithText("3 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_allergy_none_card").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q4
        composeRule.onNodeWithText("4 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_fav_Chicken").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q5 (Optional)
        composeRule.onNodeWithText("5 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q6
        composeRule.onNodeWithText("6 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_cuisine_Jordanian").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q7
        composeRule.onNodeWithText("7 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_activity_MODERATE").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_next_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Q8
        composeRule.onNodeWithText("8 من 8").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_review_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_complete_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        val result = requireNotNull(completedUser)
        assertTrue(result.onboardingCompleted)
        assertEquals("LOSE_WEIGHT", result.detailedGoal)
        assertEquals("BALANCED", result.dietaryStyle)
        assertTrue(result.allergies.isEmpty())
    }
}
