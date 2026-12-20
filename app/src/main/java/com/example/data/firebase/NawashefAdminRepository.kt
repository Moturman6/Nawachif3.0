package com.example.data.firebase

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AdminDailyMetric
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminTimeRange
import com.example.data.model.AdminUserDetail
import com.example.data.model.AdminUserSummary
import com.example.data.model.AiUsageLog
import com.example.data.model.ApiErrorLog
import com.example.data.model.GlobalBroadcast
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.PaymentTransaction
import com.example.data.model.RefundRequest
import com.example.data.model.ServiceHealthItem
import com.example.data.model.ServiceHealthStatus
import com.example.data.model.SystemEventLog
import com.example.data.model.SystemHealthSnapshot
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NawashefAdminRepository(
    private val db: FirebaseFirestore,
    private val coreRepo: NawashefRepository,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context, coreRepo: NawashefRepository) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        coreRepo = coreRepo
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private fun backendBaseUrl(): String = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')

    private suspend fun authBearerToken(forceRefresh: Boolean = false): String {
        val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
        return user.getIdToken(forceRefresh).await().token
            ?: throw IllegalStateException("Missing Firebase ID token")
    }

    suspend fun activateSuperAdminBootstrap(bootstrapSecret: String): Result<AdminRole> {
        val baseUrl = backendBaseUrl()
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BACKEND_BASE_URL is required to issue verified Custom Claims via /api/admin/set-claim."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val token = authBearerToken(forceRefresh = true)
                val payload = JSONObject().apply {
                    put("targetUid", user.uid)
                    put("role", AdminRole.SUPER_ADMIN.name)
                }
                val req = Request.Builder()
                    .url("$baseUrl/api/admin/set-claim")
                    .addHeader("Authorization", "Bearer $token")
                    .addHeader("X-Admin-Bootstrap-Secret", bootstrapSecret.trim())
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Claim activation failed (${resp.code}): $body")
                    }
                }
                Result.success(coreRepo.resolveAdminRole(forceRefresh = true))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun loadAdminOverview(range: AdminTimeRange): Result<AdminOverviewData> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canAccessAdminCenter) {
            return Result.failure(IllegalStateException("Admin Center permission required"))
        }

        val baseUrl = backendBaseUrl()
        if (baseUrl.isNotBlank()) {
            val serverResult = withContext(Dispatchers.IO) {
                try {
                    val token = authBearerToken()
                    val req = Request.Builder()
                        .url("$baseUrl/api/admin/overview?period=${range.apiKey}")
                        .addHeader("Authorization", "Bearer $token")
                        .get()
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) {
                            throw IllegalStateException("Overview failed (${resp.code}): $body")
                        }
                        Result.success(parseOverviewJson(JSONObject(body), role, range))
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
            return serverResult
        }

        // Role-scoped Firestore aggregation fallback ONLY when BACKEND_BASE_URL is unconfigured
        return try {
            val t0 = System.currentTimeMillis()
            val checkedIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.format(Date())
            val reportsSnap = if (role.canModerateContent) db.collection("reports").get().await() else null
            val openReports = reportsSnap?.documents?.count { (it.getString("status") ?: "OPEN") == "OPEN" } ?: 0
            val firestoreLatency = System.currentTimeMillis() - t0
            val authOk = auth.currentUser != null

            if (!role.canViewAnalytics) {
                val modServices = listOf(
                    ServiceHealthItem(
                        id = "firebaseAuth",
                        label = "Firebase Auth",
                        status = if (authOk) ServiceHealthStatus.OK else ServiceHealthStatus.DOWN,
                        latencyMs = 0L,
                        configured = true,
                        lastCheckedIso = checkedIso
                    ),
                    ServiceHealthItem(
                        id = "firestore",
                        label = "Firestore DB",
                        status = ServiceHealthStatus.OK,
                        latencyMs = firestoreLatency,
                        configured = true,
                        lastCheckedIso = checkedIso
                    ),
                    ServiceHealthItem(
                        id = "backendApi",
                        label = "Vercel Backend",
                        status = ServiceHealthStatus.UNCONFIGURED,
                        configured = false,
                        lastCheckedIso = checkedIso,
                        error = "BACKEND_BASE_URL not configured"
                    )
                )
                return Result.success(
                    AdminOverviewData(
                        role = role,
                        range = range,
                        openReportsCount = openReports,
                        systemHealth = SystemHealthSnapshot(
                            firebaseAuthOk = authOk,
                            firestoreOk = true,
                            backendConfigured = false,
                            firestoreLatencyMs = firestoreLatency,
                            lastCheckedIso = checkedIso,
                            services = modServices
                        ),
                        source = "FIRESTORE"
                    )
                )
            }

            // Strictly read health-free adminUserSummaries (NEVER private /users)
            val usersSnap = db.collection("adminUserSummaries").get().await()
            val subsSnap = db.collection("subscriptions").get().await()
            val txSnap = db.collection("paymentTransactions").get().await()
            val refundsSnap = db.collection("refundRequests").get().await()
            val aiSnap = db.collection("aiUsageLogs").get().await()
            val errorsSnap = db.collection("apiErrorLogs").get().await()
            val postsSnap = db.collection("communityPosts").get().await()

            val nowMs = System.currentTimeMillis()
            val dayMs = 24L * 60L * 60L * 1000L
            val cutoff24h = nowMs - dayMs
            val cutoff7d = nowMs - 7L * dayMs
            val cutoff30d = nowMs - 30L * dayMs
            val cutoff365d = nowMs - 365L * dayMs

            var dau = 0
            var mau = 0
            var new24h = 0
            var new7d = 0
            var new30d = 0
            var suspended = 0
            var banned = 0
            var uploads = 0

            val bucketCount = when (range) {
                AdminTimeRange.DAILY -> 7
                AdminTimeRange.WEEKLY -> 4
                AdminTimeRange.MONTHLY -> 6
            }
            val bucketSpanMs = when (range) {
                AdminTimeRange.DAILY -> dayMs
                AdminTimeRange.WEEKLY -> 7L * dayMs
                AdminTimeRange.MONTHLY -> 30L * dayMs
            }
            val labels = (bucketCount - 1 downTo 0).map { i ->
                val date = Date(nowMs - i * bucketSpanMs)
                when (range) {
                    AdminTimeRange.DAILY -> SimpleDateFormat("MM-dd", Locale.US).format(date)
                    AdminTimeRange.WEEKLY -> "W${bucketCount - i}"
                    AdminTimeRange.MONTHLY -> SimpleDateFormat("yyyy-MM", Locale.US).format(date)
                }
            }
            val userBuckets = IntArray(bucketCount)
            val revBuckets = DoubleArray(bucketCount)
            val aiBuckets = IntArray(bucketCount)

            fun bucketIndex(tsMs: Long): Int {
                if (tsMs <= 0L) return -1
                val ageMs = nowMs - tsMs
                if (ageMs < 0L) return bucketCount - 1
                val idxFromEnd = (ageMs / bucketSpanMs).toInt()
                val idx = (bucketCount - 1) - idxFromEnd
                return if (idx in 0 until bucketCount) idx else -1
            }

            usersSnap.documents.forEach { d ->
                val updatedMs = d.getTimestamp("updatedAt")?.toDate()?.time
                    ?: d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                val createdMs = d.getTimestamp("createdAt")?.toDate()?.time ?: updatedMs
                if (updatedMs >= cutoff24h) dau++
                if (updatedMs >= cutoff30d) mau++
                if (createdMs >= cutoff24h) new24h++
                if (createdMs >= cutoff7d) new7d++
                if (createdMs >= cutoff30d) new30d++
                when (AccountStatus.fromRaw(d.getString("accountStatus"))) {
                    AccountStatus.SUSPENDED -> suspended++
                    AccountStatus.BANNED -> banned++
                    AccountStatus.ACTIVE -> Unit
                }
                if (d.getBoolean("hasUploadedMedia") == true) uploads++
                bucketIndex(createdMs).takeIf { it >= 0 }?.let { userBuckets[it]++ }
            }

            postsSnap.documents.forEach { d ->
                if (!d.getString("imageUrl").isNullOrBlank()) uploads++
            }

            val activeSubs = subsSnap.documents.count { doc ->
                val status = doc.getString("status") ?: ""
                val expMs = doc.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                status == "ACTIVE" && (expMs == 0L || expMs > nowMs)
            }

            var monthlyRev = 0.0
            var yearlyRev = 0.0
            var totalRev = 0.0
            var refundedRev = 0.0
            var refundedTx = 0
            var failedTx = 0
            txSnap.documents.forEach { d ->
                val status = (d.getString("status") ?: "PENDING").uppercase()
                val amt = d.getDouble("amountJod") ?: 0.0
                val ts = d.getTimestamp("verifiedAt")?.toDate()?.time
                    ?: d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                when (status) {
                    "PAID" -> {
                        totalRev += amt
                        if (ts >= cutoff30d) monthlyRev += amt
                        if (ts >= cutoff365d) yearlyRev += amt
                        bucketIndex(ts).takeIf { it >= 0 }?.let { revBuckets[it] += amt }
                    }
                    "REFUNDED" -> {
                        refundedRev += amt
                        refundedTx++
                    }
                    "FAILED" -> failedTx++
                }
            }

            val pendingRefunds = refundsSnap.documents.count {
                (it.getString("status") ?: "PENDING") == "PENDING"
            }

            var aiTokens = 0L
            var aiCost = 0.0
            var aiErrors = 0
            var aiLatencySum = 0L
            var aiPaid = 0
            var aiFree = 0
            val aiByFeature = linkedMapOf<String, Int>()
            aiSnap.documents.forEach { d ->
                val tokens = (d.getLong("estimatedTokens") ?: 0L).toInt()
                val cost = d.getDouble("estimatedCostUsd") ?: 0.0
                val latency = d.getLong("latencyMs") ?: 0L
                val ok = d.getBoolean("success") != false
                val isPrem = d.getBoolean("isPremium") == true
                val feat = d.getString("feature") ?: "OTHER"
                val ts = d.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                aiTokens += tokens
                aiCost += cost
                aiLatencySum += latency
                if (!ok) aiErrors++
                if (isPrem) aiPaid++ else aiFree++
                aiByFeature[feat] = (aiByFeature[feat] ?: 0) + 1
                bucketIndex(ts).takeIf { it >= 0 }?.let { aiBuckets[it]++ }
            }

            val totalUsers = usersSnap.size()
            val conversionRate = if (totalUsers > 0) (activeSubs * 100.0) / totalUsers else 0.0
            val avgLatency = if (aiSnap.size() > 0) (aiLatencySum / aiSnap.size()).toInt() else 0

            val metrics = labels.indices.map { i ->
                AdminDailyMetric(
                    label = labels[i],
                    newUsers = userBuckets[i],
                    revenueJod = revBuckets[i],
                    aiRequests = aiBuckets[i]
                )
            }

            val finalLatency = System.currentTimeMillis() - t0
            val services = listOf(
                ServiceHealthItem(
                    id = "firebaseAuth",
                    label = "Firebase Auth",
                    status = if (authOk) ServiceHealthStatus.OK else ServiceHealthStatus.DOWN,
                    latencyMs = 0L,
                    configured = true,
                    lastCheckedIso = checkedIso
                ),
                ServiceHealthItem(
                    id = "firestore",
                    label = "Firestore DB",
                    status = ServiceHealthStatus.OK,
                    latencyMs = finalLatency,
                    configured = true,
                    lastCheckedIso = checkedIso
                ),
                ServiceHealthItem(
                    id = "backendApi",
                    label = "Vercel Backend",
                    status = ServiceHealthStatus.UNCONFIGURED,
                    configured = false,
                    lastCheckedIso = checkedIso,
                    error = "BACKEND_BASE_URL not configured"
                ),
                ServiceHealthItem(
                    id = "paytabs",
                    label = "PayTabs Gateway",
                    status = ServiceHealthStatus.UNCONFIGURED,
                    configured = false,
                    lastCheckedIso = checkedIso,
                    error = "Server probe requires BACKEND_BASE_URL"
                ),
                ServiceHealthItem(
                    id = "aiGateway",
                    label = "AI Logic / Gateway",
                    status = ServiceHealthStatus.DEGRADED,
                    configured = false,
                    lastCheckedIso = checkedIso,
                    error = "Client-only App Check mode"
                ),
                ServiceHealthItem(
                    id = "storage",
                    label = "Cloud Storage",
                    status = ServiceHealthStatus.UNCONFIGURED,
                    configured = false,
                    lastCheckedIso = checkedIso,
                    error = "Server storage probe requires BACKEND_BASE_URL"
                )
            )

            Result.success(
                AdminOverviewData(
                    role = role,
                    range = range,
                    totalUsers = totalUsers,
                    dau = dau,
                    mau = mau,
                    newRegistrations24h = new24h,
                    newRegistrations7d = new7d,
                    newRegistrations30d = new30d,
                    suspendedCount = suspended,
                    bannedCount = banned,
                    activePremiumCount = activeSubs,
                    monthlyRevenueJod = monthlyRev,
                    yearlyRevenueJod = yearlyRev,
                    totalRevenueJod = totalRev,
                    refundedRevenueJod = refundedRev,
                    refundedTransactionsCount = refundedTx,
                    failedTransactionsCount = failedTx,
                    conversionRate = conversionRate,
                    openReportsCount = openReports,
                    pendingRefundsCount = pendingRefunds,
                    aiRequestsTotal = aiSnap.size(),
                    aiTokensEstimated = aiTokens,
                    aiEstimatedCostUsd = aiCost,
                    aiErrorsCount = aiErrors,
                    aiAvgLatencyMs = avgLatency,
                    aiPaidCount = aiPaid,
                    aiFreeCount = aiFree,
                    aiByFeature = aiByFeature,
                    apiErrorsCount = errorsSnap.size(),
                    uploadsCount = uploads,
                    dailyMetrics = metrics,
                    systemHealth = SystemHealthSnapshot(
                        firebaseAuthOk = authOk,
                        firestoreOk = true,
                        backendConfigured = false,
                        paytabsConfigured = false,
                        geminiGatewayConfigured = false,
                        storageConfigured = false,
                        firestoreLatencyMs = finalLatency,
                        lastCheckedIso = checkedIso,
                        services = services
                    ),
                    source = "FIRESTORE"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listAdminUsers(query: String, statusFilter: String): Result<List<AdminUserSummary>> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canViewAnalytics) {
            return Result.failure(IllegalStateException("Analyst or Admin permission required"))
        }

        val baseUrl = backendBaseUrl()
        if (baseUrl.isNotBlank()) {
            val serverRes = postAdminAction("listUsers", JSONObject().apply {
                put("query", query)
                put("statusFilter", statusFilter)
            })
            return serverRes.map { json ->
                val arr = json.optJSONArray("users")
                buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val obj = arr.getJSONObject(i)
                            add(
                                AdminUserSummary(
                                    uid = obj.optString("uid"),
                                    displayName = obj.optString("displayName"),
                                    email = obj.optString("email"),
                                    accountStatus = AccountStatus.fromRaw(obj.optString("accountStatus")),
                                    adminRole = AdminRole.fromRaw(obj.optString("adminRole")),
                                    subscriptionStatus = obj.optString("subscriptionStatus", "FREE"),
                                    subscriptionPlan = obj.optString("subscriptionPlan", "NONE"),
                                    banReason = obj.optString("banReason"),
                                    suspendedUntilIso = obj.optString("suspendedUntilIso"),
                                    createdAtIso = obj.optString("createdAtIso"),
                                    updatedAtIso = obj.optString("updatedAtIso")
                                )
                            )
                        }
                    }
                }
            }
        }

        return try {
            val snap = db.collection("adminUserSummaries").get().await()
            val cleanQuery = query.trim().lowercase()
            val cleanFilter = statusFilter.trim().uppercase()
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

            val list = snap.documents.map { doc ->
                val email = doc.getString("email") ?: ""
                val storedRole = AdminRole.fromRaw(doc.getString("adminRole"))
                val effectiveRole = if (email.equals(PRIMARY_OWNER_EMAIL, ignoreCase = true) && storedRole == AdminRole.SUPER_ADMIN) {
                    AdminRole.SUPER_ADMIN
                } else {
                    storedRole
                }
                AdminUserSummary(
                    uid = doc.id,
                    displayName = doc.getString("displayName") ?: "",
                    email = email,
                    accountStatus = AccountStatus.fromRaw(doc.getString("accountStatus")),
                    adminRole = effectiveRole,
                    subscriptionStatus = doc.getString("subscriptionStatus") ?: "FREE",
                    subscriptionPlan = doc.getString("subscriptionPlan") ?: "NONE",
                    banReason = doc.getString("banReason") ?: "",
                    suspendedUntilIso = doc.getTimestamp("suspendedUntil")?.toDate()?.let { fmt.format(it) } ?: "",
                    createdAtIso = doc.getTimestamp("createdAt")?.toDate()?.let { fmt.format(it) } ?: "",
                    updatedAtIso = doc.getTimestamp("updatedAt")?.toDate()?.let { fmt.format(it) } ?: ""
                )
            }.filter { u ->
                val matchesQ = cleanQuery.isBlank() ||
                    u.displayName.lowercase().contains(cleanQuery) ||
                    u.email.lowercase().contains(cleanQuery) ||
                    u.uid.lowercase().contains(cleanQuery)
                val matchesStatus = cleanFilter == "ALL" ||
                    (cleanFilter == "ADMINS" && u.adminRole != AdminRole.MEMBER) ||
                    u.accountStatus.name == cleanFilter
                matchesQ && matchesStatus
            }.sortedByDescending { it.updatedAtIso }

            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadUserDetail(summary: AdminUserSummary): Result<AdminUserDetail> {
        val baseUrl = backendBaseUrl()
        if (baseUrl.isNotBlank()) {
            val serverRes = postAdminAction("getUserDetail", JSONObject().apply {
                put("targetUid", summary.uid)
            })
            if (serverRes.isSuccess) {
                val json = serverRes.getOrThrow()
                val txArr = json.optJSONArray("transactions")
                val txList = buildList {
                    if (txArr != null) {
                        for (i in 0 until txArr.length()) {
                            val t = txArr.getJSONObject(i)
                            add(
                                PaymentTransaction(
                                    id = t.optString("id"),
                                    userId = summary.uid,
                                    plan = t.optString("plan"),
                                    amountJod = t.optDouble("amountJod", 0.0),
                                    status = t.optString("status", "PENDING")
                                )
                            )
                        }
                    }
                }
                return Result.success(
                    AdminUserDetail(
                        summary = summary,
                        recentTransactions = txList,
                        reportsCount = json.optInt("reportsCount", 0),
                        recentAiRequestsCount = json.optInt("recentAiRequestsCount", 0)
                    )
                )
            }
        }
        return try {
            // Privacy-enforced: NEVER read /users health fields; query transactions & AI telemetry only
            val txSnap = db.collection("paymentTransactions")
                .whereEqualTo("userId", summary.uid)
                .get()
                .await()
            val aiSnap = db.collection("aiUsageLogs")
                .whereEqualTo("userId", summary.uid)
                .get()
                .await()
            Result.success(
                AdminUserDetail(
                    summary = summary,
                    recentTransactions = txSnap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                    reportsCount = 0,
                    recentAiRequestsCount = aiSnap.size()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setUserStatus(
        targetUid: String,
        targetEmail: String,
        status: AccountStatus,
        reason: String,
        suspendHours: Int = 72
    ): Result<Unit> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canManageOperations) {
            return Result.failure(IllegalStateException("Operational Admin permission required"))
        }
        if (targetEmail.equals(PRIMARY_OWNER_EMAIL, ignoreCase = true) && status != AccountStatus.ACTIVE) {
            return Result.failure(IllegalStateException("Primary SUPER_ADMIN owner account cannot be suspended or banned"))
        }

        val baseUrl = backendBaseUrl()
        if (baseUrl.isNotBlank()) {
            return postAdminAction("setUserStatus", JSONObject().apply {
                put("targetUid", targetUid)
                put("status", status.name)
                put("reason", reason.trim().take(300))
                put("suspendHours", suspendHours)
            }).map { Unit }
        }

        return try {
            val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not authenticated")
            val suspendedUntil = if (status == AccountStatus.SUSPENDED) {
                Timestamp(Date(System.currentTimeMillis() + suspendHours.coerceIn(1, 24 * 365) * 3600_000L))
            } else {
                null
            }
            val updates = mapOf(
                "accountStatus" to status.name,
                "suspendedUntil" to suspendedUntil,
                "banReason" to if (status == AccountStatus.ACTIVE) "" else reason.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("adminUserSummaries").document(targetUid).update(updates).await()
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorId" to uid,
                    "action" to "USER_STATUS_${status.name}",
                    "targetType" to "USER",
                    "targetId" to targetUid,
                    "details" to reason.trim().take(400).ifBlank { "Status changed to ${status.name}" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("systemEvents").document().set(
                mapOf(
                    "actorId" to uid,
                    "eventType" to "ACCOUNT_${status.name}",
                    "severity" to if (status == AccountStatus.ACTIVE) "INFO" else "WARN",
                    "message" to "Account $targetUid set to ${status.name}",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun assignAdminRole(targetUid: String, desiredRole: AdminRole): Result<Unit> {
        val baseUrl = backendBaseUrl()
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BLOCKED_BACKEND_CLAIMS: Assigning Firebase Custom Claims requires your Vercel backend (BACKEND_BASE_URL) /api/admin/set-claim endpoint."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val token = authBearerToken(forceRefresh = true)
                val payload = JSONObject().apply {
                    put("targetUid", targetUid)
                    put("role", desiredRole.name)
                }
                val req = Request.Builder()
                    .url("$baseUrl/api/admin/set-claim")
                    .addHeader("Authorization", "Bearer $token")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Role update rejected (${resp.code}): $body")
                    }
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun verifyPayTabsTransactionServer(tranRef: String): Result<String> {
        val baseUrl = backendBaseUrl()
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException("BACKEND_BASE_URL required to verify PayTabs transactions server-side")
            )
        }
        return postAdminAction("verifyTransaction", JSONObject().apply { put("tranRef", tranRef) })
            .map { json -> json.optString("status", "UNKNOWN") }
    }

    suspend fun loadRefundRequests(): Result<List<RefundRequest>> {
        return try {
            val snap = db.collection("refundRequests").get().await()
            val list = snap.toObjects(RefundRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reviewRefundRequest(refundId: String, decision: String, adminNote: String): Result<Unit> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canManageOperations) {
            return Result.failure(IllegalStateException("Operational Admin permission required"))
        }
        val cleanDecision = decision.trim().uppercase()
        if (cleanDecision !in listOf("APPROVED", "REJECTED")) {
            return Result.failure(IllegalArgumentException("Invalid refund decision"))
        }

        val baseUrl = backendBaseUrl()
        if (cleanDecision == "APPROVED") {
            if (baseUrl.isBlank()) {
                return Result.failure(
                    IllegalStateException(
                        "BLOCKED_PAYTABS_REFUND: Approving a refund requires BACKEND_BASE_URL to execute a verified PayTabs refund transaction on the server."
                    )
                )
            }
            return postAdminAction("reviewRefundRequest", JSONObject().apply {
                put("refundId", refundId)
                put("decision", "APPROVED")
                put("adminNote", adminNote.trim().take(400))
            }).map { Unit }
        }

        if (baseUrl.isNotBlank()) {
            return postAdminAction("reviewRefundRequest", JSONObject().apply {
                put("refundId", refundId)
                put("decision", "REJECTED")
                put("adminNote", adminNote.trim().take(400))
            }).map { Unit }
        }

        return try {
            val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not authenticated")
            val batch = db.batch()
            batch.update(
                db.collection("refundRequests").document(refundId),
                mapOf(
                    "status" to "REJECTED",
                    "adminNote" to adminNote.trim().take(400),
                    "reviewedBy" to uid,
                    "reviewedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorId" to uid,
                    "action" to "REFUND_REJECTED",
                    "targetType" to "REFUND_REQUEST",
                    "targetId" to refundId,
                    "details" to adminNote.trim().take(400).ifBlank { "Refund REJECTED" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun togglePostHidden(postId: String, hide: Boolean): Result<Unit> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canModerateContent) {
            return Result.failure(IllegalStateException("Moderator permission required"))
        }
        return try {
            val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not authenticated")
            val batch = db.batch()
            batch.update(
                db.collection("communityPosts").document(postId),
                mapOf("hidden" to hide, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorId" to uid,
                    "action" to if (hide) "HIDE_POST" else "RESTORE_POST",
                    "targetType" to "POST",
                    "targetId" to postId,
                    "details" to if (hide) "Post hidden by moderator" else "Post restored by moderator",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadAiUsageLogs(): Result<List<AiUsageLog>> {
        return try {
            val snap = db.collection("aiUsageLogs").get().await()
            val list = snap.toObjects(AiUsageLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                .take(150)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadApiErrorLogs(): Result<List<ApiErrorLog>> {
        return try {
            val snap = db.collection("apiErrorLogs").get().await()
            val list = snap.toObjects(ApiErrorLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                .take(100)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadSystemEvents(): Result<List<SystemEventLog>> {
        return try {
            val snap = db.collection("systemEvents").get().await()
            val list = snap.toObjects(SystemEventLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                .take(100)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadGlobalBroadcasts(): Result<List<GlobalBroadcast>> {
        return try {
            val snap = db.collection("globalBroadcasts").get().await()
            val list = snap.toObjects(GlobalBroadcast::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                .take(30)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendGlobalBroadcast(
        titleAr: String,
        titleEn: String,
        messageAr: String,
        messageEn: String
    ): Result<Int> {
        val role = coreRepo.resolveAdminRole()
        if (!role.canManageOperations) {
            return Result.failure(IllegalStateException("Operational Admin permission required"))
        }

        val baseUrl = backendBaseUrl()
        if (baseUrl.isNotBlank()) {
            return postAdminAction("broadcastNotification", JSONObject().apply {
                put("titleAr", titleAr.trim().take(120))
                put("titleEn", titleEn.trim().take(120))
                put("messageAr", messageAr.trim().take(500))
                put("messageEn", messageEn.trim().take(500))
            }).map { it.optInt("recipientsCount", 0) }
        }

        return try {
            val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not authenticated")
            val tAr = titleAr.trim().take(120).ifBlank { titleEn.trim().take(120) }
            val tEn = titleEn.trim().take(120).ifBlank { tAr }
            val mAr = messageAr.trim().take(500).ifBlank { messageEn.trim().take(500) }
            val mEn = messageEn.trim().take(500).ifBlank { mAr }
            require(tAr.isNotBlank() && mAr.isNotBlank()) { "Broadcast title and message cannot be empty" }

            val broadcastRef = db.collection("globalBroadcasts").document()
            broadcastRef.set(
                mapOf(
                    "createdBy" to uid,
                    "titleAr" to tAr,
                    "titleEn" to tEn,
                    "messageAr" to mAr,
                    "messageEn" to mEn,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val usersSnap = db.collection("adminUserSummaries").get().await()
            val chunks = usersSnap.documents.chunked(300)
            for (chunk in chunks) {
                val batch = db.batch()
                chunk.forEach { u ->
                    val notifRef = db.collection("users").document(u.id).collection("notifications").document()
                    batch.set(
                        notifRef,
                        mapOf(
                            "userId" to u.id,
                            "type" to "SYSTEM",
                            "title" to tAr,
                            "body" to mAr,
                            "readFlag" to false,
                            "actorId" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }

            db.collection("auditLogs").document().set(
                mapOf(
                    "actorId" to uid,
                    "action" to "GLOBAL_BROADCAST_SENT",
                    "targetType" to "BROADCAST",
                    "targetId" to broadcastRef.id,
                    "details" to "Delivered to ${usersSnap.size()} accounts",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("systemEvents").document().set(
                mapOf(
                    "actorId" to uid,
                    "eventType" to "GLOBAL_BROADCAST",
                    "severity" to "INFO",
                    "message" to "Broadcast sent to ${usersSnap.size()} users",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(usersSnap.size())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun postAdminAction(action: String, params: JSONObject): Result<JSONObject> {
        val baseUrl = backendBaseUrl()
        if (baseUrl.isBlank()) return Result.failure(IllegalStateException("BACKEND_BASE_URL missing"))
        return withContext(Dispatchers.IO) {
            try {
                val token = authBearerToken()
                val bodyJson = JSONObject(params.toString()).apply { put("action", action) }
                val req = Request.Builder()
                    .url("$baseUrl/api/admin/actions")
                    .addHeader("Authorization", "Bearer $token")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    val text = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Admin action $action failed (${resp.code}): $text")
                    }
                    Result.success(if (text.isBlank()) JSONObject() else JSONObject(text))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun parseOverviewJson(json: JSONObject, role: AdminRole, range: AdminTimeRange): AdminOverviewData {
        val byFeature = linkedMapOf<String, Int>()
        val featObj = json.optJSONObject("aiByFeature")
        if (featObj != null) {
            val keys = featObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                byFeature[k] = featObj.optInt(k, 0)
            }
        }
        val metricsList = buildList {
            val arr = json.optJSONArray("dailyMetrics")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val m = arr.getJSONObject(i)
                    add(
                        AdminDailyMetric(
                            label = m.optString("label"),
                            newUsers = m.optInt("newUsers", 0),
                            revenueJod = m.optDouble("revenueJod", 0.0),
                            aiRequests = m.optInt("aiRequests", 0)
                        )
                    )
                }
            }
        }
        val healthJson = json.optJSONObject("systemHealth") ?: JSONObject()
        val servicesObj = healthJson.optJSONObject("services")
        val serviceDefs = listOf(
            "firebaseAuth" to "Firebase Auth",
            "firestore" to "Firestore DB",
            "backendApi" to "Vercel Backend",
            "paytabs" to "PayTabs Gateway",
            "aiGateway" to "AI Gateway",
            "storage" to "Cloud Storage"
        )
        val parsedServices = if (servicesObj != null) {
            serviceDefs.mapNotNull { (key, label) ->
                val s = servicesObj.optJSONObject(key) ?: return@mapNotNull null
                ServiceHealthItem(
                    id = key,
                    label = label,
                    status = ServiceHealthStatus.fromRaw(s.optString("status")),
                    latencyMs = s.optLong("latencyMs", 0L),
                    configured = s.optBoolean("configured", false),
                    lastCheckedIso = s.optString("lastCheckedIso"),
                    error = s.optString("error")
                )
            }
        } else {
            emptyList()
        }
        val partialList = buildList {
            val arr = json.optJSONArray("partialFailures")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i)
                    if (item.isNotBlank()) add(item)
                }
            }
        }

        return AdminOverviewData(
            role = role,
            range = range,
            totalUsers = json.optInt("totalUsers", 0),
            dau = json.optInt("dau", 0),
            mau = json.optInt("mau", 0),
            newRegistrations24h = json.optInt("newRegistrations24h", 0),
            newRegistrations7d = json.optInt("newRegistrations7d", 0),
            newRegistrations30d = json.optInt("newRegistrations30d", 0),
            suspendedCount = json.optInt("suspendedCount", 0),
            bannedCount = json.optInt("bannedCount", 0),
            activePremiumCount = json.optInt("activePremiumCount", 0),
            monthlyRevenueJod = json.optDouble("monthlyRevenueJod", 0.0),
            yearlyRevenueJod = json.optDouble("yearlyRevenueJod", 0.0),
            totalRevenueJod = json.optDouble("totalRevenueJod", 0.0),
            refundedRevenueJod = json.optDouble("refundedRevenueJod", 0.0),
            refundedTransactionsCount = json.optInt("refundedTransactionsCount", 0),
            failedTransactionsCount = json.optInt("failedTransactionsCount", 0),
            conversionRate = json.optDouble("conversionRate", 0.0),
            openReportsCount = json.optInt("openReportsCount", 0),
            pendingRefundsCount = json.optInt("pendingRefundsCount", 0),
            aiRequestsTotal = json.optInt("aiRequestsTotal", 0),
            aiTokensEstimated = json.optLong("aiTokensEstimated", 0L),
            aiEstimatedCostUsd = json.optDouble("aiEstimatedCostUsd", 0.0),
            aiErrorsCount = json.optInt("aiErrorsCount", 0),
            aiAvgLatencyMs = json.optInt("aiAvgLatencyMs", 0),
            aiPaidCount = json.optInt("aiPaidCount", 0),
            aiFreeCount = json.optInt("aiFreeCount", 0),
            aiByFeature = byFeature,
            apiErrorsCount = json.optInt("apiErrorsCount", 0),
            uploadsCount = json.optInt("uploadsCount", 0),
            dailyMetrics = metricsList,
            systemHealth = SystemHealthSnapshot(
                firebaseAuthOk = healthJson.optString("firebaseAuth") == "OK",
                firestoreOk = healthJson.optString("firestore") == "OK",
                backendConfigured = true,
                paytabsConfigured = healthJson.optBoolean("paytabsConfigured", false),
                geminiGatewayConfigured = healthJson.optBoolean("geminiGatewayConfigured", false),
                storageConfigured = healthJson.optBoolean("storageConfigured", false),
                firestoreLatencyMs = healthJson.optLong("firestoreLatencyMs", 0L),
                lastCheckedIso = healthJson.optString("lastCheckedIso"),
                services = parsedServices
            ),
            partialFailures = partialList,
            source = "BACKEND"
        )
    }
}
