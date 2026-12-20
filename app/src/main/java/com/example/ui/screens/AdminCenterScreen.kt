package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.example.data.model.AccountStatus
import com.example.data.model.AdminCenterTab
import com.example.data.model.AdminDailyMetric
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminTimeRange
import com.example.data.model.AdminUserDetail
import com.example.data.model.AdminUserSummary
import com.example.data.model.AiUsageLog
import com.example.data.model.ApiErrorLog
import com.example.data.model.AuditLog
import com.example.data.model.BulkRecipeImportResult
import com.example.data.model.CommunityPost
import com.example.data.model.GlobalBroadcast
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalRecipeDoc
import com.example.data.model.ModerationReport
import com.example.data.model.PaymentTransaction
import com.example.data.model.RefundRequest
import com.example.data.model.ServiceHealthItem
import com.example.data.model.ServiceHealthStatus
import com.example.data.model.SystemEventLog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassTextField
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.util.Locale

@Composable
fun AdminCenterScreen(
    adminRole: AdminRole,
    overview: AdminOverviewData?,
    users: List<AdminUserSummary>,
    selectedUserDetail: AdminUserDetail?,
    reports: List<ModerationReport>,
    communityPosts: List<CommunityPost>,
    transactions: List<PaymentTransaction>,
    refunds: List<RefundRequest>,
    auditLogs: List<AuditLog>,
    aiLogs: List<AiUsageLog>,
    errorLogs: List<ApiErrorLog>,
    systemEvents: List<SystemEventLog>,
    broadcasts: List<GlobalBroadcast>,
    isLoading: Boolean,
    errorMessage: String? = null,
    onBack: () -> Unit,
    onLoadAdminCenter: (AdminTimeRange) -> Unit,
    onSearchUsers: (String, String) -> Unit,
    onLoadUserDetail: (AdminUserSummary) -> Unit,
    onClearSelectedUser: () -> Unit,
    onSetUserStatus: (AdminUserSummary, AccountStatus, String, Int, AdminTimeRange, String, String) -> Unit,
    onAssignRole: (AdminUserSummary, AdminRole, AdminTimeRange, String, String) -> Unit,
    onVerifyTransaction: (String, AdminTimeRange) -> Unit,
    onReviewRefund: (String, String, String, AdminTimeRange) -> Unit,
    onResolveReport: (ModerationReport, Boolean, String) -> Unit,
    onTogglePostHidden: (String, Boolean, AdminTimeRange) -> Unit,
    onSendBroadcast: (String, String, String, String, AdminTimeRange) -> Unit,
    remoteRecipes: List<GlobalRecipeDoc> = emptyList(),
    remoteCuisines: List<GlobalCuisine> = emptyList(),
    lastBulkImportResult: BulkRecipeImportResult? = null,
    onUpsertGlobalRecipe: (GlobalRecipeDoc) -> Unit = {},
    onDeleteGlobalRecipe: (String) -> Unit = {},
    onApproveGlobalRecipe: (String) -> Unit = {},
    onUpsertGlobalCuisine: (GlobalCuisine) -> Unit = {},
    onBulkImportRecipes: (String) -> Unit = {}
) {
    BackHandler { onBack() }

    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    val visibleTabs = remember(adminRole) {
        AdminCenterTab.entries.filter { it.isVisibleFor(adminRole) }
    }
    var selectedTab by remember(adminRole) {
        mutableStateOf(visibleTabs.firstOrNull() ?: AdminCenterTab.DASHBOARD)
    }
    if (selectedTab !in visibleTabs && visibleTabs.isNotEmpty()) {
        selectedTab = visibleTabs.first()
    }
    var selectedRange by remember { mutableStateOf(AdminTimeRange.DAILY) }

    LaunchedEffect(adminRole) {
        if (adminRole.canAccessAdminCenter) {
            onLoadAdminCenter(selectedRange)
        }
    }

    if (!adminRole.canAccessAdminCenter) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("admin_center_access_denied"),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = glass.error, modifier = Modifier.size(36.dp))
                    Text(
                        text = if (isArabic) "صلاحية إدارية موثقة مطلوبة" else "Verified Admin Claims Required",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) {
                            "يتم التحقق من الوصول لمركز إدارة نواشف عبر رموز Firebase Custom Claims الصادرة من الخادم فقط."
                        } else {
                            "Access to Nawashef Admin Center is strictly gated by server-issued Firebase Custom Claims."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_center_screen")
    ) {
        // Header + RBAC Role Badge
        GlassCard(
            elevated = true,
            selectedGlow = adminRole == AdminRole.SUPER_ADMIN,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("admin_center_header")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (adminRole == AdminRole.SUPER_ADMIN) GoldPremium.copy(alpha = 0.2f) else glass.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (adminRole == AdminRole.SUPER_ADMIN) Icons.Rounded.Shield else Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (adminRole == AdminRole.SUPER_ADMIN) GoldPremium else glass.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isArabic) "مركز إدارة نواشف" else "Nawashef Admin Center",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AdminRoleChip(role = adminRole, isArabic = isArabic)
                            overview?.source?.takeIf { it.isNotBlank() }?.let { src ->
                                Text(
                                    text = src,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = { onLoadAdminCenter(selectedRange) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_refresh_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = glass.accent)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isArabic) "تحديث" else "Refresh",
                            tint = glass.accent
                        )
                    }
                }
            }
        }

        // Scrollable RBAC Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleTabs.forEach { tab ->
                GlassChip(
                    label = if (isArabic) tab.arTitle else tab.enTitle,
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            GlassCard(
                elevated = true,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("admin_error_banner")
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
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorCoral,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCoral,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onLoadAdminCenter(selectedRange) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_error_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isArabic) "إعادة المحاولة" else "Retry",
                            tint = glass.accent
                        )
                    }
                }
            }
        }

        // Active Admin Module Content
        when (selectedTab) {
            AdminCenterTab.DASHBOARD -> AdminOverviewTab(
                adminRole = adminRole,
                overview = overview,
                selectedRange = selectedRange,
                isArabic = isArabic,
                onSelectRange = { range ->
                    selectedRange = range
                    onLoadAdminCenter(range)
                }
            )
            AdminCenterTab.USERS -> AdminUsersTab(
                adminRole = adminRole,
                users = users,
                selectedUserDetail = selectedUserDetail,
                selectedRange = selectedRange,
                isArabic = isArabic,
                onSearchUsers = onSearchUsers,
                onLoadUserDetail = onLoadUserDetail,
                onClearSelectedUser = onClearSelectedUser,
                onSetUserStatus = onSetUserStatus,
                onAssignRole = onAssignRole
            )
            AdminCenterTab.SUBSCRIPTIONS -> AdminSubscriptionsTab(
                adminRole = adminRole,
                overview = overview,
                transactions = transactions,
                refunds = refunds,
                selectedRange = selectedRange,
                isArabic = isArabic,
                onVerifyTransaction = onVerifyTransaction,
                onReviewRefund = onReviewRefund
            )
            AdminCenterTab.RECIPES -> AdminRecipesTab(
                adminRole = adminRole,
                remoteRecipes = remoteRecipes,
                remoteCuisines = remoteCuisines,
                lastBulkImportResult = lastBulkImportResult,
                isArabic = isArabic,
                onUpsertRecipe = onUpsertGlobalRecipe,
                onDeleteRecipe = onDeleteGlobalRecipe,
                onApproveRecipe = onApproveGlobalRecipe,
                onUpsertCuisine = onUpsertGlobalCuisine,
                onBulkImportJson = onBulkImportRecipes
            )
            AdminCenterTab.MODERATION -> AdminModerationTab(
                reports = reports,
                communityPosts = communityPosts,
                auditLogs = auditLogs,
                selectedRange = selectedRange,
                isArabic = isArabic,
                onResolveReport = onResolveReport,
                onTogglePostHidden = onTogglePostHidden
            )
            AdminCenterTab.AI_MONITOR -> AdminAiMonitorTab(
                overview = overview,
                aiLogs = aiLogs,
                isArabic = isArabic
            )
            AdminCenterTab.SYSTEM -> AdminSystemTab(
                adminRole = adminRole,
                overview = overview,
                errorLogs = errorLogs,
                systemEvents = systemEvents,
                broadcasts = broadcasts,
                selectedRange = selectedRange,
                isArabic = isArabic,
                onSendBroadcast = onSendBroadcast
            )
        }
    }
}

@Composable
private fun AdminOverviewTab(
    adminRole: AdminRole,
    overview: AdminOverviewData?,
    selectedRange: AdminTimeRange,
    isArabic: Boolean,
    onSelectRange: (AdminTimeRange) -> Unit
) {
    val glass = LocalGlassColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_overview_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (adminRole.canViewAnalytics) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTimeRange.entries.forEach { range ->
                        GlassChip(
                            label = if (isArabic) range.arLabel else range.enLabel,
                            selected = selectedRange == range,
                            onClick = { onSelectRange(range) },
                            modifier = Modifier.testTag("admin_range_${range.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (overview == null) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "جاري تحميل مؤشرات المنصة..." else "Loading live platform KPIs...",
                        color = glass.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (!adminRole.canViewAnalytics) {
            // Moderator-scoped overview (no revenue/private user metrics exposed)
            item {
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "ملخص الإشراف" else "Moderation Overview",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    AdminKpiRow(
                        firstLabel = if (isArabic) "البلاغات المفتوحة" else "Open Reports",
                        firstValue = overview.openReportsCount.toString(),
                        firstColor = if (overview.openReportsCount > 0) ErrorCoral else SuccessGreen,
                        secondLabel = if (isArabic) "حالة قاعدة البيانات" else "Firestore",
                        secondValue = if (overview.systemHealth.firestoreOk) "OK" else "ERR",
                        secondColor = SuccessGreen
                    )
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminKpiRow(
                        firstLabel = if (isArabic) "إجمالي المستخدمين" else "Total Users",
                        firstValue = overview.totalUsers.toString(),
                        firstColor = glass.accent,
                        secondLabel = "DAU / MAU",
                        secondValue = "${overview.dau} / ${overview.mau}",
                        secondColor = PrimaryBlue
                    )
                    AdminKpiRow(
                        firstLabel = if (isArabic) "تسجيلات (24س / 7أ / 30ي)" else "New Regs (24h/7d/30d)",
                        firstValue = "${overview.newRegistrations24h}/${overview.newRegistrations7d}/${overview.newRegistrations30d}",
                        firstColor = SkyBlue,
                        secondLabel = if (isArabic) "موقوف / محظور" else "Suspended / Banned",
                        secondValue = "${overview.suspendedCount} / ${overview.bannedCount}",
                        secondColor = WarningAmber
                    )
                    AdminKpiRow(
                        firstLabel = if (isArabic) "الاشتراكات النشطة" else "Active Premium",
                        firstValue = overview.activePremiumCount.toString(),
                        firstColor = SuccessGreen,
                        secondLabel = if (isArabic) "معدل التحويل" else "Conversion Rate",
                        secondValue = String.format(Locale.US, "%.1f%%", overview.conversionRate),
                        secondColor = GoldPremium
                    )
                    AdminKpiRow(
                        firstLabel = if (isArabic) "دخل الشهر (JOD)" else "Monthly Rev (JOD)",
                        firstValue = String.format(Locale.US, "%.2f", overview.monthlyRevenueJod),
                        firstColor = SuccessGreen,
                        secondLabel = if (isArabic) "إجمالي الدخل (JOD)" else "Total Rev (JOD)",
                        secondValue = String.format(Locale.US, "%.2f", overview.totalRevenueJod),
                        secondColor = NavyBlue
                    )
                    AdminKpiRow(
                        firstLabel = if (isArabic) "بلاغات / استردادات" else "Reports / Refunds",
                        firstValue = "${overview.openReportsCount} / ${overview.pendingRefundsCount}",
                        firstColor = if (overview.openReportsCount + overview.pendingRefundsCount > 0) ErrorCoral else SuccessGreen,
                        secondLabel = if (isArabic) "طلبات AI / التكلفة" else "AI Calls / Est USD",
                        secondValue = "${overview.aiRequestsTotal} ($${String.format(Locale.US, "%.3f", overview.aiEstimatedCostUsd)})",
                        secondColor = PrimaryBlue
                    )
                }
            }

            if (overview.dailyMetrics.isNotEmpty()) {
                item {
                    GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isArabic) "اتجاه التسجيل والذكاء الاصطناعي" else "Registrations & AI Activity Trend",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        AdminActivityChart(metrics = overview.dailyMetrics)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            overview.dailyMetrics.forEach { m ->
                                Text(
                                    text = m.label,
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
    }
}

@Composable
private fun AdminSystemTab(
    adminRole: AdminRole,
    overview: AdminOverviewData?,
    errorLogs: List<ApiErrorLog>,
    systemEvents: List<SystemEventLog>,
    broadcasts: List<GlobalBroadcast>,
    selectedRange: AdminTimeRange,
    isArabic: Boolean,
    onSendBroadcast: (String, String, String, String, AdminTimeRange) -> Unit
) {
    val glass = LocalGlassColors.current
    var titleAr by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var msgAr by remember { mutableStateOf("") }
    var msgEn by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_system_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        overview?.systemHealth?.let { health ->
            item {
                val renderedServices = if (health.services.isNotEmpty()) {
                    health.services
                } else {
                    listOf(
                        ServiceHealthItem(
                            id = "firebaseAuth",
                            label = "Firebase Auth",
                            status = if (health.firebaseAuthOk) ServiceHealthStatus.OK else ServiceHealthStatus.DOWN,
                            configured = true,
                            lastCheckedIso = health.lastCheckedIso
                        ),
                        ServiceHealthItem(
                            id = "firestore",
                            label = "Firestore DB",
                            status = if (health.firestoreOk) ServiceHealthStatus.OK else ServiceHealthStatus.DOWN,
                            latencyMs = health.firestoreLatencyMs,
                            configured = true,
                            lastCheckedIso = health.lastCheckedIso
                        ),
                        ServiceHealthItem(
                            id = "backendApi",
                            label = "Vercel Backend",
                            status = if (health.backendConfigured) ServiceHealthStatus.OK else ServiceHealthStatus.UNCONFIGURED,
                            configured = health.backendConfigured,
                            lastCheckedIso = health.lastCheckedIso
                        ),
                        ServiceHealthItem(
                            id = "paytabs",
                            label = "PayTabs Gateway",
                            status = if (health.paytabsConfigured) ServiceHealthStatus.OK else ServiceHealthStatus.UNCONFIGURED,
                            configured = health.paytabsConfigured,
                            lastCheckedIso = health.lastCheckedIso
                        ),
                        ServiceHealthItem(
                            id = "aiGateway",
                            label = "AI Gateway",
                            status = if (health.geminiGatewayConfigured) ServiceHealthStatus.OK else ServiceHealthStatus.UNCONFIGURED,
                            configured = health.geminiGatewayConfigured,
                            lastCheckedIso = health.lastCheckedIso
                        ),
                        ServiceHealthItem(
                            id = "storage",
                            label = "Cloud Storage",
                            status = if (health.storageConfigured) ServiceHealthStatus.OK else ServiceHealthStatus.UNCONFIGURED,
                            configured = health.storageConfigured,
                            lastCheckedIso = health.lastCheckedIso
                        )
                    )
                }
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "صحة النظام والتكاملات" else "System & Integration Health",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (health.lastCheckedIso.isNotBlank()) {
                        Text(
                            text = if (isArabic) "آخر فحص: ${health.lastCheckedIso}" else "Last checked: ${health.lastCheckedIso}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    renderedServices.forEach { svc ->
                        val detail = buildString {
                            append(svc.status.name)
                            if (svc.latencyMs > 0L) append(" • ${svc.latencyMs} ms")
                        }
                        SystemServiceHealthRow(
                            label = svc.label,
                            status = svc.status,
                            detail = detail,
                            error = svc.error
                        )
                    }
                    SystemServiceHealthRow(
                        label = if (isArabic) "الوسائط المرفوعة / أخطاء API" else "Media Uploads / API Errors",
                        status = if (overview.apiErrorsCount == 0) ServiceHealthStatus.OK else ServiceHealthStatus.DEGRADED,
                        detail = "${overview.uploadsCount} / ${overview.apiErrorsCount}",
                        error = ""
                    )
                }
            }
        }

        if (adminRole.canManageOperations) {
            item {
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = glass.accent)
                        Text(
                            text = if (isArabic) "إرسال إشعار عام للجميع" else "Global Push Broadcast",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassTextField(
                        value = titleAr,
                        onValueChange = { titleAr = it },
                        label = if (isArabic) "العنوان (عربي)" else "Title (Arabic)",
                        testTag = "admin_broadcast_title_ar"
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = if (isArabic) "العنوان (إنجليزي - اختياري)" else "Title (English - Optional)",
                        testTag = "admin_broadcast_title_en"
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassTextField(
                        value = msgAr,
                        onValueChange = { msgAr = it },
                        label = if (isArabic) "نص الرسالة (عربي)" else "Message (Arabic)",
                        singleLine = false,
                        testTag = "admin_broadcast_msg_ar"
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassTextField(
                        value = msgEn,
                        onValueChange = { msgEn = it },
                        label = if (isArabic) "نص الرسالة (إنجليزي - اختياري)" else "Message (English - Optional)",
                        singleLine = false,
                        testTag = "admin_broadcast_msg_en"
                    )
                    Spacer(Modifier.height(10.dp))
                    GlassActionButton(
                        text = if (isArabic) "بث الإشعار لجميع المستخدمين" else "Send Global Broadcast",
                        icon = Icons.Rounded.Campaign,
                        enabled = (titleAr.isNotBlank() || titleEn.isNotBlank()) && (msgAr.isNotBlank() || msgEn.isNotBlank()),
                        onClick = {
                            onSendBroadcast(titleAr, titleEn, msgAr, msgEn, selectedRange)
                            titleAr = ""
                            titleEn = ""
                            msgAr = ""
                            msgEn = ""
                        },
                        testTag = "admin_send_broadcast_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (broadcasts.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "البثوث السابقة (${broadcasts.size})" else "Recent Broadcasts (${broadcasts.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            items(broadcasts.take(10), key = { it.id }) { bc ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(if (isArabic) bc.titleAr else bc.titleEn.ifBlank { bc.titleAr }, fontWeight = FontWeight.Bold, color = glass.textPrimary)
                    Text(if (isArabic) bc.messageAr else bc.messageEn.ifBlank { bc.messageAr }, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "سجل أخطاء API (${errorLogs.size})" else "API Error Logs (${errorLogs.size})",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (errorLogs.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(if (isArabic) "لا توجد أخطاء API مسجلة" else "No API errors recorded", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            items(errorLogs.take(20), key = { it.id }) { err ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text("${err.endpoint} • HTTP ${err.statusCode}", fontWeight = FontWeight.Bold, color = glass.error)
                    Text("${err.errorCode} (${err.source})", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                }
            }
        }

        if (systemEvents.isNotEmpty()) {
            item {
                Text(
                    text = if (isArabic) "أحداث النظام (${systemEvents.size})" else "System Events (${systemEvents.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            items(systemEvents.take(20), key = { it.id }) { ev ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text("${ev.eventType} • ${ev.severity}", fontWeight = FontWeight.Bold, color = glass.accent)
                    Text(ev.message, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
            }
        }
    }
}

@Composable
internal fun AdminRoleChip(role: AdminRole, isArabic: Boolean) {
    val color = when (role) {
        AdminRole.SUPER_ADMIN -> GoldPremium
        AdminRole.ADMIN -> PrimaryBlue
        AdminRole.MODERATOR -> SuccessGreen
        AdminRole.ANALYST -> SkyBlue
        AdminRole.MEMBER -> Color.Gray
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = if (isArabic) role.arLabel else role.enLabel,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AdminKpiRow(
    firstLabel: String,
    firstValue: String,
    firstColor: Color,
    secondLabel: String,
    secondValue: String,
    secondColor: Color
) {
    val glass = LocalGlassColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassCard(elevated = true, modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
            Text(firstValue, style = MaterialTheme.typography.titleMedium, color = firstColor, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(firstLabel, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        GlassCard(elevated = true, modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
            Text(secondValue, style = MaterialTheme.typography.titleMedium, color = secondColor, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(secondLabel, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AdminActivityChart(metrics: List<AdminDailyMetric>) {
    val maxVal = metrics.maxOfOrNull { maxOf(it.newUsers, it.aiRequests, 1) } ?: 1
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        val count = metrics.size.coerceAtLeast(1)
        val groupWidth = size.width / count
        val barWidth = (groupWidth * 0.28f).coerceAtLeast(6f)
        metrics.forEachIndexed { idx, m ->
            val baseX = idx * groupWidth + groupWidth * 0.2f
            val userH = (m.newUsers.toFloat() / maxVal) * (size.height - 12f)
            val aiH = (m.aiRequests.toFloat() / maxVal) * (size.height - 12f)
            drawRoundRect(
                color = SuccessGreen,
                topLeft = Offset(baseX, size.height - userH.coerceAtLeast(4f)),
                size = Size(barWidth, userH.coerceAtLeast(4f)),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = PrimaryBlue,
                topLeft = Offset(baseX + barWidth + 4f, size.height - aiH.coerceAtLeast(4f)),
                size = Size(barWidth, aiH.coerceAtLeast(4f)),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}

@Composable
private fun SystemServiceHealthRow(
    label: String,
    status: ServiceHealthStatus,
    detail: String,
    error: String
) {
    val glass = LocalGlassColors.current
    val tint = when (status) {
        ServiceHealthStatus.OK -> SuccessGreen
        ServiceHealthStatus.DEGRADED, ServiceHealthStatus.UNCONFIGURED -> WarningAmber
        ServiceHealthStatus.DOWN -> ErrorCoral
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (status == ServiceHealthStatus.OK) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Text(label, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary, fontWeight = FontWeight.Medium)
            }
            Text(detail, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.Bold)
        }
        if (error.isNotBlank()) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 26.dp, top = 2.dp)
            )
        }
    }
}
