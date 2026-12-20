package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.firebase.isRefundConfirmedInScannerResponse
import com.example.data.firebase.parseUtcIsoTimestampMillis
import com.example.data.model.AccountStatus
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminUserDetail
import com.example.data.model.AdminUserSummary
import com.example.data.model.AppLanguage
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.ServiceHealthItem
import com.example.data.model.ServiceHealthStatus
import com.example.data.model.SystemHealthSnapshot
import com.example.data.model.ThemeMode
import com.example.ui.screens.AdminCenterScreen
import com.example.ui.theme.NawashefTheme
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w393dp-h852dp")
class ScannerAndAdminRemediationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `parseUtcIsoTimestampMillis parses UTC ISO strings identically regardless of device timezone`() {
        val originalTz = TimeZone.getDefault()
        try {
            // 2026-06-15T12:30:00.456Z == 1781526600456 ms, truncated seconds => 1781526600000 ms
            val isoZ = "2026-06-15T12:30:00.456Z"
            val isoOffset = "2026-06-15T12:30:00+00:00"
            val isoPlusThree = "2026-06-15T15:30:00+03:00"

            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            val utcMillis = parseUtcIsoTimestampMillis(isoZ)

            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Amman"))
            val ammanMillisZ = parseUtcIsoTimestampMillis(isoZ)
            val ammanMillisOffset = parseUtcIsoTimestampMillis(isoOffset)
            val ammanMillisPlusThree = parseUtcIsoTimestampMillis(isoPlusThree)

            assertEquals(1781526600000L, utcMillis)
            assertEquals(utcMillis, ammanMillisZ)
            assertEquals(utcMillis, ammanMillisOffset)
            assertEquals(utcMillis, ammanMillisPlusThree)
            assertNull(parseUtcIsoTimestampMillis(""))
            assertNull(parseUtcIsoTimestampMillis("not-a-timestamp"))
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun `isRefundConfirmedInScannerResponse requires explicit refunded equals true`() {
        assertTrue(isRefundConfirmedInScannerResponse("""{"ok":true,"refunded":true}"""))
        assertFalse(isRefundConfirmedInScannerResponse("""{"ok":true,"refunded":false}"""))
        assertFalse(isRefundConfirmedInScannerResponse("""{"ok":false}"""))
        assertFalse(isRefundConfirmedInScannerResponse(""))
        assertFalse(isRefundConfirmedInScannerResponse("{invalid json"))
    }

    @Test
    fun `AdminCenterScreen displays admin_error_banner with retry and renders per-service health telemetry`() {
        var reloadCount = 0
        val sampleHealth = SystemHealthSnapshot(
            firebaseAuthOk = true,
            firestoreOk = true,
            backendConfigured = true,
            paytabsConfigured = false,
            geminiGatewayConfigured = true,
            storageConfigured = true,
            firestoreLatencyMs = 44L,
            lastCheckedIso = "2026-06-15T12:00:00.000Z",
            services = listOf(
                ServiceHealthItem(
                    id = "firebaseAuth",
                    label = "Firebase Auth",
                    status = ServiceHealthStatus.OK,
                    latencyMs = 28L,
                    configured = true,
                    lastCheckedIso = "2026-06-15T12:00:00.000Z"
                ),
                ServiceHealthItem(
                    id = "paytabs",
                    label = "PayTabs Gateway",
                    status = ServiceHealthStatus.UNCONFIGURED,
                    latencyMs = 0L,
                    configured = false,
                    lastCheckedIso = "2026-06-15T12:00:00.000Z",
                    error = "PAYTABS_SERVER_KEY missing"
                ),
                ServiceHealthItem(
                    id = "aiGateway",
                    label = "AI Gateway",
                    status = ServiceHealthStatus.DEGRADED,
                    latencyMs = 315L,
                    configured = true,
                    lastCheckedIso = "2026-06-15T12:00:00.000Z",
                    error = "HTTP_429"
                ),
                ServiceHealthItem(
                    id = "storage",
                    label = "Cloud Storage",
                    status = ServiceHealthStatus.DOWN,
                    latencyMs = 4000L,
                    configured = true,
                    lastCheckedIso = "2026-06-15T12:00:00.000Z",
                    error = "TIMEOUT"
                )
            )
        )
        val sampleOverview = AdminOverviewData(
            role = AdminRole.ADMIN,
            totalUsers = 120,
            monthlyRevenueJod = 30.0,
            yearlyRevenueJod = 160.0,
            totalRevenueJod = 190.0,
            refundedRevenueJod = 16.0,
            refundedTransactionsCount = 1,
            systemHealth = sampleHealth,
            partialFailures = listOf("reports:INDEX_MISSING"),
            source = "VERCEL_BACKEND"
        )

        composeRule.setContent {
            NawashefTheme(themeMode = ThemeMode.DARK, language = AppLanguage.ENGLISH) {
                AdminCenterScreen(
                    adminRole = AdminRole.ADMIN,
                    overview = sampleOverview,
                    users = listOf(
                        AdminUserSummary(
                            uid = "member_1",
                            displayName = "Zaid User",
                            email = "zaid@example.com",
                            accountStatus = AccountStatus.ACTIVE,
                            adminRole = AdminRole.MEMBER,
                            subscriptionStatus = "ACTIVE",
                            subscriptionPlan = "MONTHLY"
                        )
                    ),
                    selectedUserDetail = AdminUserDetail(
                        summary = AdminUserSummary(
                            uid = "member_1",
                            displayName = "Zaid User",
                            email = "zaid@example.com",
                            accountStatus = AccountStatus.ACTIVE,
                            adminRole = AdminRole.MEMBER,
                            subscriptionStatus = "ACTIVE",
                            subscriptionPlan = "MONTHLY"
                        ),
                        recentTransactions = emptyList(),
                        reportsCount = 1,
                        recentAiRequestsCount = 12
                    ),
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
                    errorMessage = "Partial telemetry degradation: reports:INDEX_MISSING",
                    onBack = {},
                    onLoadAdminCenter = { reloadCount += 1 },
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

        // 1. Error banner renders and retry button calls onLoadAdminCenter
        val initialLoads = reloadCount
        composeRule.onNodeWithTag("admin_error_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_error_retry_button").performClick()
        composeRule.waitForIdle()
        assertEquals(initialLoads + 1, reloadCount)

        // 2. Users detail dialog omits all private health/dietary strings
        composeRule.onNodeWithTag("admin_tab_users").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("AI Requests: 12").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Calorie Target", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Allergies Count", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("dietaryGoal", substring = true).fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()

        // 3. Subscriptions tab shows Refunded JOD summary
        composeRule.onNodeWithTag("admin_tab_subscriptions").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Refunded: 16.00 JD", substring = true).assertIsDisplayed()

        // 4. System tab shows per-service statuses, latencies, lastCheckedIso, and errors
        composeRule.onNodeWithTag("admin_tab_system").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Last checked: 2026-06-15T12:00:00.000Z").assertIsDisplayed()
        composeRule.onNodeWithText("PayTabs Gateway").assertIsDisplayed()
        composeRule.onNodeWithText("PAYTABS_SERVER_KEY missing").assertIsDisplayed()
        composeRule.onNodeWithText("AI Gateway").assertIsDisplayed()
        composeRule.onNodeWithText("DEGRADED • 315 ms").assertIsDisplayed()
        composeRule.onNodeWithText("Cloud Storage").assertIsDisplayed()
        composeRule.onNodeWithText("DOWN • 4000 ms").assertIsDisplayed()
    }
}
