package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val PRIMARY_OWNER_EMAIL = "mohammad1212445@gmail.com"

enum class AdminRole(val arLabel: String, val enLabel: String) {
    SUPER_ADMIN("المالك الأعلى", "Super Admin"),
    ADMIN("مدير النظام", "Admin"),
    MODERATOR("مشرف المحتوى", "Moderator"),
    ANALYST("محلل البيانات", "Analyst"),
    MEMBER("عضو", "Member");

    val canAccessAdminCenter: Boolean
        get() = this != MEMBER

    val canViewAnalytics: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN || this == ANALYST

    val canModerateContent: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN || this == MODERATOR

    val canManageOperations: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN

    val canManageRoles: Boolean
        get() = this == SUPER_ADMIN || this == ADMIN

    companion object {
        fun fromRaw(raw: String?): AdminRole {
            val clean = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == clean } ?: MEMBER
        }
    }
}

enum class AccountStatus(val arLabel: String, val enLabel: String) {
    ACTIVE("نشط", "Active"),
    SUSPENDED("موقوف مؤقتاً", "Suspended"),
    BANNED("محظور", "Banned");

    companion object {
        fun fromRaw(raw: String?): AccountStatus {
            val clean = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == clean } ?: ACTIVE
        }
    }
}

enum class AdminTimeRange(val apiKey: String, val arLabel: String, val enLabel: String) {
    DAILY("daily", "يومي", "Daily"),
    WEEKLY("weekly", "أسبوعي", "Weekly"),
    MONTHLY("monthly", "شهري", "Monthly")
}

enum class AdminCenterTab(val arTitle: String, val enTitle: String) {
    DASHBOARD("لوحة المعلومات", "Dashboard"),
    USERS("المستخدمون", "Users"),
    SUBSCRIPTIONS("الاشتراكات والدفع", "Billing"),
    RECIPES("الوصفات والمطابخ", "Recipes"),
    MODERATION("إشراف المجتمع", "Moderation"),
    AI_MONITOR("مراقبة الذكاء", "AI Monitor"),
    SYSTEM("النظام والبث", "System");

    fun isVisibleFor(role: AdminRole): Boolean = when (this) {
        DASHBOARD -> role.canAccessAdminCenter
        USERS -> role.canViewAnalytics
        SUBSCRIPTIONS -> role.canViewAnalytics
        RECIPES -> role.canManageOperations
        MODERATION -> role.canModerateContent
        AI_MONITOR -> role.canViewAnalytics
        SYSTEM -> role.canViewAnalytics
    }
}

data class AdminDailyMetric(
    val label: String,
    val newUsers: Int,
    val revenueJod: Double,
    val aiRequests: Int
)

enum class ServiceHealthStatus {
    OK,
    DEGRADED,
    DOWN,
    UNCONFIGURED;

    companion object {
        fun fromRaw(raw: String?): ServiceHealthStatus {
            val clean = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == clean } ?: UNCONFIGURED
        }
    }
}

data class ServiceHealthItem(
    val id: String,
    val label: String,
    val status: ServiceHealthStatus = ServiceHealthStatus.UNCONFIGURED,
    val latencyMs: Long = 0L,
    val configured: Boolean = false,
    val lastCheckedIso: String = "",
    val error: String = ""
)

data class SystemHealthSnapshot(
    val firebaseAuthOk: Boolean = true,
    val firestoreOk: Boolean = true,
    val backendConfigured: Boolean = false,
    val paytabsConfigured: Boolean = false,
    val geminiGatewayConfigured: Boolean = false,
    val storageConfigured: Boolean = false,
    val firestoreLatencyMs: Long = 0L,
    val lastCheckedIso: String = "",
    val services: List<ServiceHealthItem> = emptyList()
)

data class AdminOverviewData(
    val role: AdminRole = AdminRole.MEMBER,
    val range: AdminTimeRange = AdminTimeRange.DAILY,
    val totalUsers: Int = 0,
    val dau: Int = 0,
    val mau: Int = 0,
    val newRegistrations24h: Int = 0,
    val newRegistrations7d: Int = 0,
    val newRegistrations30d: Int = 0,
    val suspendedCount: Int = 0,
    val bannedCount: Int = 0,
    val activePremiumCount: Int = 0,
    val monthlyRevenueJod: Double = 0.0,
    val yearlyRevenueJod: Double = 0.0,
    val totalRevenueJod: Double = 0.0,
    val refundedRevenueJod: Double = 0.0,
    val refundedTransactionsCount: Int = 0,
    val failedTransactionsCount: Int = 0,
    val conversionRate: Double = 0.0,
    val openReportsCount: Int = 0,
    val pendingRefundsCount: Int = 0,
    val aiRequestsTotal: Int = 0,
    val aiTokensEstimated: Long = 0L,
    val aiEstimatedCostUsd: Double = 0.0,
    val aiErrorsCount: Int = 0,
    val aiAvgLatencyMs: Int = 0,
    val aiPaidCount: Int = 0,
    val aiFreeCount: Int = 0,
    val aiByFeature: Map<String, Int> = emptyMap(),
    val apiErrorsCount: Int = 0,
    val uploadsCount: Int = 0,
    val dailyMetrics: List<AdminDailyMetric> = emptyList(),
    val systemHealth: SystemHealthSnapshot = SystemHealthSnapshot(),
    val partialFailures: List<String> = emptyList(),
    val source: String = "FIRESTORE"
)

data class AdminUserSummary(
    val uid: String,
    val displayName: String,
    val email: String,
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val adminRole: AdminRole = AdminRole.MEMBER,
    val subscriptionStatus: String = "FREE",
    val subscriptionPlan: String = "NONE",
    val banReason: String = "",
    val suspendedUntilIso: String = "",
    val createdAtIso: String = "",
    val updatedAtIso: String = ""
)

data class AdminUserDetail(
    val summary: AdminUserSummary,
    val recentTransactions: List<PaymentTransaction> = emptyList(),
    val reportsCount: Int = 0,
    val recentAiRequestsCount: Int = 0
)

@Keep
@IgnoreExtraProperties
data class AiUsageLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val feature: String = "SHIFO",
    val model: String = "",
    val estimatedTokens: Int = 0,
    val estimatedCostUsd: Double = 0.0,
    val latencyMs: Int = 0,
    val success: Boolean = true,
    val isPremium: Boolean = false,
    val errorCode: String = "",
    val source: String = "ANDROID",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ApiErrorLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val endpoint: String = "",
    val statusCode: Int = 500,
    val errorCode: String = "",
    val source: String = "ANDROID",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SystemEventLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val eventType: String = "",
    val severity: String = "INFO",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RefundRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val transactionId: String = "",
    val amountJod: Double = 0.0,
    val reason: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    val reviewedBy: String = "",
    val reviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalBroadcast(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val messageAr: String = "",
    val messageEn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
