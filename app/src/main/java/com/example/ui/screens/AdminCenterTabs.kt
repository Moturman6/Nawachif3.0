package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountStatus
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminTimeRange
import com.example.data.model.AdminUserDetail
import com.example.data.model.AdminUserSummary
import com.example.data.model.AiUsageLog
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.ModerationReport
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.PaymentTransaction
import com.example.data.model.RefundRequest
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.util.Locale

@Composable
internal fun AdminUsersTab(
    adminRole: AdminRole,
    users: List<AdminUserSummary>,
    selectedUserDetail: AdminUserDetail?,
    selectedRange: AdminTimeRange,
    isArabic: Boolean,
    onSearchUsers: (String, String) -> Unit,
    onLoadUserDetail: (AdminUserSummary) -> Unit,
    onClearSelectedUser: () -> Unit,
    onSetUserStatus: (AdminUserSummary, AccountStatus, String, Int, AdminTimeRange, String, String) -> Unit,
    onAssignRole: (AdminUserSummary, AdminRole, AdminTimeRange, String, String) -> Unit
) {
    val glass = LocalGlassColors.current
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var moderationTarget by remember { mutableStateOf<Pair<AdminUserSummary, AccountStatus>?>(null) }
    var roleTarget by remember { mutableStateOf<AdminUserSummary?>(null) }
    var reasonText by remember { mutableStateOf("") }
    var suspendHours by remember { mutableIntStateOf(72) }

    val filterOptions = listOf(
        "ALL" to (if (isArabic) "الكل" else "All"),
        "ACTIVE" to (if (isArabic) "نشط" else "Active"),
        "SUSPENDED" to (if (isArabic) "موقوف" else "Suspended"),
        "BANNED" to (if (isArabic) "محظور" else "Banned"),
        "ADMINS" to (if (isArabic) "المشرفون" else "Admins")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_users_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = if (isArabic) "بحث بالاسم أو البريد أو UID" else "Search name, email or UID",
                        leadingIcon = Icons.Rounded.Search,
                        modifier = Modifier.weight(1f),
                        testTag = "admin_users_search_input"
                    )
                    GlassActionButton(
                        text = if (isArabic) "بحث" else "Go",
                        onClick = { onSearchUsers(query, statusFilter) },
                        testTag = "admin_users_search_btn",
                        modifier = Modifier.width(82.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filterOptions.forEach { (key, label) ->
                        GlassChip(
                            label = label,
                            selected = statusFilter == key,
                            onClick = {
                                statusFilter = key
                                onSearchUsers(query, key)
                            },
                            modifier = Modifier.testTag("admin_users_filter_${key.lowercase()}")
                        )
                    }
                }
            }
        }

        if (users.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "لا يوجد مستخدمون مطابقون" else "No matching user accounts",
                        color = glass.textSecondary
                    )
                }
            }
        } else {
            items(users, key = { it.uid }) { user ->
                val isPrimaryOwner = user.email.equals(PRIMARY_OWNER_EMAIL, ignoreCase = true)
                val statusColor = when (user.accountStatus) {
                    AccountStatus.ACTIVE -> SuccessGreen
                    AccountStatus.SUSPENDED -> WarningAmber
                    AccountStatus.BANNED -> ErrorCoral
                }
                GlassCard(
                    elevated = true,
                    onClick = { onLoadUserDetail(user) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_user_card_${user.uid}"),
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.displayName.ifBlank { user.uid.take(10) },
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = user.email.ifBlank { user.uid },
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        AdminRoleChip(role = user.adminRole, isArabic = isArabic)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) user.accountStatus.arLabel else user.accountStatus.enLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text("•", color = glass.textSecondary)
                        Text(
                            text = "${user.subscriptionStatus} (${user.subscriptionPlan})",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (user.subscriptionStatus == "ACTIVE") GoldPremium else glass.textSecondary
                        )
                    }

                    if (adminRole.canManageOperations && !isPrimaryOwner) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (user.accountStatus != AccountStatus.SUSPENDED) {
                                TextButton(onClick = {
                                    reasonText = ""
                                    suspendHours = 72
                                    moderationTarget = user to AccountStatus.SUSPENDED
                                }) {
                                    Text(if (isArabic) "إيقاف مؤقت" else "Suspend", color = WarningAmber)
                                }
                            }
                            if (user.accountStatus != AccountStatus.BANNED) {
                                TextButton(onClick = {
                                    reasonText = ""
                                    moderationTarget = user to AccountStatus.BANNED
                                }) {
                                    Text(if (isArabic) "حظر" else "Ban", color = ErrorCoral)
                                }
                            }
                            if (user.accountStatus != AccountStatus.ACTIVE) {
                                TextButton(onClick = {
                                    onSetUserStatus(user, AccountStatus.ACTIVE, "Reactivated by admin", 0, selectedRange, query, statusFilter)
                                }) {
                                    Text(if (isArabic) "تفعيل" else "Activate", color = SuccessGreen)
                                }
                            }
                            if (adminRole.canManageRoles) {
                                TextButton(onClick = { roleTarget = user }) {
                                    Text(if (isArabic) "تعيين الدور" else "Set Role", color = glass.accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedUserDetail?.let { detail ->
        AlertDialog(
            onDismissRequest = onClearSelectedUser,
            title = {
                Text(detail.summary.displayName.ifBlank { detail.summary.email })
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("UID: ${detail.summary.uid}", style = MaterialTheme.typography.labelSmall)
                    Text("${if (isArabic) "البريد" else "Email"}: ${detail.summary.email}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (isArabic) "حالة الاشتراك" else "Subscription"}: ${detail.summary.subscriptionStatus} (${detail.summary.subscriptionPlan})", style = MaterialTheme.typography.bodySmall)
                    Text("${if (isArabic) "البلاغات" else "Reports"}: ${detail.reportsCount}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (isArabic) "طلبات الذكاء" else "AI Requests"}: ${detail.recentAiRequestsCount}", style = MaterialTheme.typography.bodySmall)
                    Text("${if (isArabic) "المعاملات المالية" else "Transactions"}: ${detail.recentTransactions.size}", style = MaterialTheme.typography.bodySmall)
                    if (detail.summary.banReason.isNotBlank()) {
                        Text("${if (isArabic) "السبب" else "Reason"}: ${detail.summary.banReason}", color = ErrorCoral, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onClearSelectedUser) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }

    moderationTarget?.let { (target, desiredStatus) ->
        AlertDialog(
            onDismissRequest = { moderationTarget = null },
            title = {
                Text(
                    if (desiredStatus == AccountStatus.SUSPENDED) {
                        if (isArabic) "إيقاف الحساب مؤقتاً" else "Suspend Account"
                    } else {
                        if (isArabic) "حظر الحساب نهائياً" else "Ban Account"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.email.ifBlank { target.displayName }, style = MaterialTheme.typography.bodySmall)
                    if (desiredStatus == AccountStatus.SUSPENDED) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(24, 72, 168).forEach { hrs ->
                                GlassChip(
                                    label = "${hrs}h",
                                    selected = suspendHours == hrs,
                                    onClick = { suspendHours = hrs }
                                )
                            }
                        }
                    }
                    GlassTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it },
                        label = if (isArabic) "السبب" else "Reason",
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetUserStatus(target, desiredStatus, reasonText.ifBlank { "Policy enforcement" }, suspendHours, selectedRange, query, statusFilter)
                        moderationTarget = null
                    }
                ) {
                    Text(if (isArabic) "تأكيد" else "Confirm", color = ErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { moderationTarget = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    roleTarget?.let { target ->
        val assignableRoles = listOf(AdminRole.ADMIN, AdminRole.MODERATOR, AdminRole.ANALYST, AdminRole.MEMBER)
        AlertDialog(
            onDismissRequest = { roleTarget = null },
            title = { Text(if (isArabic) "تعيين صلاحية إدارية" else "Assign Admin Role") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.email.ifBlank { target.displayName }, style = MaterialTheme.typography.bodySmall)
                    assignableRoles.forEach { role ->
                        GlassOutlinedButton(
                            text = "${role.name} • ${if (isArabic) role.arLabel else role.enLabel}",
                            onClick = {
                                onAssignRole(target, role, selectedRange, query, statusFilter)
                                roleTarget = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { roleTarget = null }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }
}

@Composable
internal fun AdminSubscriptionsTab(
    adminRole: AdminRole,
    overview: AdminOverviewData?,
    transactions: List<PaymentTransaction>,
    refunds: List<RefundRequest>,
    selectedRange: AdminTimeRange,
    isArabic: Boolean,
    onVerifyTransaction: (String, AdminTimeRange) -> Unit,
    onReviewRefund: (String, String, String, AdminTimeRange) -> Unit
) {
    val glass = LocalGlassColors.current
    var refundReviewTarget by remember { mutableStateOf<Pair<RefundRequest, String>?>(null) }
    var refundNote by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_subscriptions_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        overview?.let { ov ->
            item {
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "ملخص الإيرادات (PayTabs JOD)" else "PayTabs JOD Revenue",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isArabic) {
                            "الشهر: ${String.format(Locale.US, "%.2f", ov.monthlyRevenueJod)} JD • السنة: ${String.format(Locale.US, "%.2f", ov.yearlyRevenueJod)} JD • مسترد: ${String.format(Locale.US, "%.2f", ov.refundedRevenueJod)} JD • فاشلة: ${ov.failedTransactionsCount}"
                        } else {
                            "Monthly: ${String.format(Locale.US, "%.2f", ov.monthlyRevenueJod)} JD • Yearly: ${String.format(Locale.US, "%.2f", ov.yearlyRevenueJod)} JD • Refunded: ${String.format(Locale.US, "%.2f", ov.refundedRevenueJod)} JD • Failed: ${ov.failedTransactionsCount}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "طلبات الاسترداد (${refunds.size})" else "Refund Requests (${refunds.size})",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (refunds.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text(if (isArabic) "لا توجد طلبات استرداد حالياً" else "No refund requests", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            items(refunds, key = { it.id }) { req ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text("${req.amountJod} JOD • ${req.status}", fontWeight = FontWeight.Bold, color = if (req.status == "PENDING") WarningAmber else glass.textPrimary)
                    Text("Tx: ${req.transactionId} • User: ${req.userId.take(10)}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text(req.reason, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                    if (req.status == "PENDING" && adminRole.canManageOperations) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    refundNote = ""
                                    refundReviewTarget = req to "APPROVED"
                                },
                                modifier = Modifier.testTag("admin_refund_approve_${req.id}")
                            ) {
                                Text(if (isArabic) "موافقة" else "Approve", color = SuccessGreen)
                            }
                            TextButton(
                                onClick = {
                                    refundNote = ""
                                    refundReviewTarget = req to "REJECTED"
                                },
                                modifier = Modifier.testTag("admin_refund_reject_${req.id}")
                            ) {
                                Text(if (isArabic) "رفض" else "Reject", color = ErrorCoral)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "سجل المعاملات (${transactions.size})" else "Payment Transactions (${transactions.size})",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        items(transactions.take(40), key = { it.id }) { tx ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tx.plan} • ${tx.amountJod} ${tx.currency} • ${tx.status}", fontWeight = FontWeight.Bold, color = glass.textPrimary)
                        Text("Ref: ${tx.paytabsTranRef.ifBlank { tx.id }} • ${tx.userId.take(10)}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                    if (adminRole.canManageOperations && tx.paytabsTranRef.isNotBlank()) {
                        TextButton(onClick = { onVerifyTransaction(tx.paytabsTranRef, selectedRange) }) {
                            Text(if (isArabic) "تحقق" else "Verify", color = glass.accent)
                        }
                    }
                }
            }
        }
    }

    refundReviewTarget?.let { (req, decision) ->
        AlertDialog(
            onDismissRequest = { refundReviewTarget = null },
            title = {
                Text(
                    if (decision == "APPROVED") {
                        if (isArabic) "اعتماد طلب الاسترداد" else "Approve Refund Request"
                    } else {
                        if (isArabic) "رفض طلب الاسترداد" else "Reject Refund Request"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${req.amountJod} JOD • ${req.reason}", style = MaterialTheme.typography.bodySmall)
                    GlassTextField(
                        value = refundNote,
                        onValueChange = { refundNote = it },
                        label = if (isArabic) "ملاحظة الإدارة" else "Admin Note"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReviewRefund(req.id, decision, refundNote, selectedRange)
                        refundReviewTarget = null
                    }
                ) {
                    Text(if (isArabic) "حفظ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { refundReviewTarget = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
internal fun AdminModerationTab(
    reports: List<ModerationReport>,
    communityPosts: List<CommunityPost>,
    auditLogs: List<AuditLog>,
    selectedRange: AdminTimeRange,
    isArabic: Boolean,
    onResolveReport: (ModerationReport, Boolean, String) -> Unit,
    onTogglePostHidden: (String, Boolean, AdminTimeRange) -> Unit
) {
    val glass = LocalGlassColors.current
    var subSection by remember { mutableIntStateOf(0) } // 0 Reports, 1 Posts, 2 Audit Logs

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_moderation_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip(if (isArabic) "البلاغات (${reports.size})" else "Reports (${reports.size})", subSection == 0, onClick = { subSection = 0 }, modifier = Modifier.testTag("admin_mod_reports_chip"))
                GlassChip(if (isArabic) "المنشورات (${communityPosts.size})" else "Posts (${communityPosts.size})", subSection == 1, onClick = { subSection = 1 }, modifier = Modifier.testTag("admin_mod_posts_chip"))
                GlassChip(if (isArabic) "سجل التدقيق (${auditLogs.size})" else "Audit (${auditLogs.size})", subSection == 2, onClick = { subSection = 2 }, modifier = Modifier.testTag("admin_mod_audit_chip"))
            }
        }

        when (subSection) {
            0 -> if (reports.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(if (isArabic) "لا توجد بلاغات مجتمعية" else "No moderation reports", color = glass.textSecondary)
                    }
                }
            } else {
                items(reports, key = { it.id }) { report ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Text("${report.targetType} • ${report.status}", style = MaterialTheme.typography.labelLarge, color = glass.accent, fontWeight = FontWeight.Bold)
                        Text(report.reason, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                        if (report.status == "OPEN") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = { onResolveReport(report, true, "RESOLVED") },
                                    modifier = Modifier.testTag("admin_report_resolve_${report.id}")
                                ) {
                                    Text(if (isArabic) "إخفاء وحل" else "Hide & Resolve", color = glass.error)
                                }
                                TextButton(
                                    onClick = { onResolveReport(report, false, "DISMISSED") },
                                    modifier = Modifier.testTag("admin_report_dismiss_${report.id}")
                                ) {
                                    Text(if (isArabic) "رفض البلاغ" else "Dismiss")
                                }
                            }
                        }
                    }
                }
            }
            1 -> items(communityPosts.take(40), key = { it.id }) { post ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(post.authorName, fontWeight = FontWeight.Bold, color = glass.textPrimary)
                            Text(post.content, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                        }
                        TextButton(onClick = { onTogglePostHidden(post.id, !post.hidden, selectedRange) }) {
                            Text(
                                text = if (post.hidden) (if (isArabic) "إظهار" else "Restore") else (if (isArabic) "إخفاء" else "Hide"),
                                color = if (post.hidden) SuccessGreen else ErrorCoral
                            )
                        }
                    }
                }
            }
            else -> items(auditLogs.take(50), key = { it.id }) { log ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Text("${log.action} (${log.targetType})", fontWeight = FontWeight.Bold, color = glass.textPrimary)
                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
            }
        }
    }
}

@Composable
internal fun AdminAiMonitorTab(
    overview: AdminOverviewData?,
    aiLogs: List<AiUsageLog>,
    isArabic: Boolean
) {
    val glass = LocalGlassColors.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_ai_monitor_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        overview?.let { ov ->
            item {
                GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "مراقبة الذكاء الاصطناعي والماسح" else "Gemini & Scanner Telemetry",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isArabic) {
                            "الطلبات: ${ov.aiRequestsTotal} • التوكنز التقديرية: ${ov.aiTokensEstimated}\n" +
                                "التكلفة: $${String.format(Locale.US, "%.4f", ov.aiEstimatedCostUsd)} • متوسط الاستجابة: ${ov.aiAvgLatencyMs}ms • الأخطاء: ${ov.aiErrorsCount}\n" +
                                "مشتركو بريميوم: ${ov.aiPaidCount} • المجانيون: ${ov.aiFreeCount}"
                        } else {
                            "Requests: ${ov.aiRequestsTotal} • Est. Tokens: ${ov.aiTokensEstimated}\n" +
                                "Est. Cost: $${String.format(Locale.US, "%.4f", ov.aiEstimatedCostUsd)} • Avg Latency: ${ov.aiAvgLatencyMs}ms • Errors: ${ov.aiErrorsCount}\n" +
                                "Premium Calls: ${ov.aiPaidCount} • Free Calls: ${ov.aiFreeCount}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    if (ov.aiByFeature.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        val maxFeat = ov.aiByFeature.values.maxOrNull()?.coerceAtLeast(1) ?: 1
                        ov.aiByFeature.entries.forEach { (feature, count) ->
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(feature, style = MaterialTheme.typography.labelSmall, color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = glass.accent)
                                }
                                LinearProgressIndicator(
                                    progress = { (count.toFloat() / maxFeat).coerceIn(0f, 1f) },
                                    color = PrimaryBlue,
                                    trackColor = SkyBlue.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isArabic) "أحدث عمليات AI (${aiLogs.size})" else "Recent AI Operations (${aiLogs.size})",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        items(aiLogs.take(40), key = { it.id }) { log ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${log.feature} • ${log.model}", fontWeight = FontWeight.Bold, color = glass.textPrimary)
                    Text(
                        text = if (log.success) "OK" else "ERR",
                        color = if (log.success) SuccessGreen else ErrorCoral,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${log.estimatedTokens} tok • ${log.latencyMs}ms • ${if (log.isPremium) "PRO" else "FREE"} • ${log.source}",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary
                )
            }
        }
    }
}
