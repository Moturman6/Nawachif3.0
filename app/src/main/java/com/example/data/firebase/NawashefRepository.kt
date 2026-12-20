package com.example.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AdminRole
import com.example.data.model.AuditLog
import com.example.data.model.BlockedUser
import com.example.data.model.CommunityPost
import com.example.data.model.DailyLog
import com.example.data.model.FollowEdge
import com.example.data.model.MealEntry
import com.example.data.model.ModerationReport
import com.example.data.model.NutritionCalculator
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.PaymentTransaction
import com.example.data.model.PostComment
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeReview
import com.example.data.model.SavedRecipe
import com.example.data.model.ScannerQuotaStatus
import com.example.data.model.ShifoMessage
import com.example.data.model.SubscriptionRecord
import com.example.data.model.UserAccount
import com.example.data.model.UserNotification
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val TAG = "NawashefRepo"

internal fun parseUtcIsoTimestampMillis(iso: String?): Long? {
    val raw = iso?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val normalized = raw
        .replace(Regex("\\.\\d+(?=(Z|[+-]\\d{2}:?\\d{2})$)"), "")
        .let { s ->
            when {
                s.endsWith("Z") -> s.dropLast(1) + "+0000"
                Regex("[+-]\\d{2}:\\d{2}$").containsMatchIn(s) ->
                    s.dropLast(3) + s.takeLast(2)
                else -> s
            }
        }
    val formats = listOf(
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    for (pattern in formats) {
        try {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
            val parsed = sdf.parse(normalized)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return null
}

internal fun isRefundConfirmedInScannerResponse(body: String): Boolean {
    if (body.isBlank()) return false
    return try {
        val json = JSONObject(body)
        json.optBoolean("refunded", false)
    } catch (_: Exception) {
        false
    }
}

data class PayTabsCheckoutResponse(
    val redirectUrl: String,
    val tranRef: String
)

data class AdminDashboardStats(
    val usersCount: Int,
    val activeSubscriptionsCount: Int,
    val transactionsCount: Int,
    val openReportsCount: Int
)

class NawashefRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var lastReservedScanToken: String? = null

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeBoundedStrings(items: List<String>, maxItems: Int, maxLen: Int): List<String> =
        items.asSequence()
            .map { it.trim().take(maxLen) }
            .filter { it.isNotEmpty() }
            .take(maxItems)
            .toList()

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun resolveAdminRole(forceRefresh: Boolean = false): AdminRole {
        val user = auth.currentUser ?: return AdminRole.MEMBER
        return try {
            val tokenResult = user.getIdToken(forceRefresh).await()
            val claims = tokenResult.claims
            val claimedAdminRole = (claims["adminRole"] as? String)?.trim()?.uppercase()
            val resolved = when {
                claimedAdminRole == "SUPER_ADMIN" -> {
                    val emailVerified = user.isEmailVerified
                    val matchesOwner = user.email.equals(PRIMARY_OWNER_EMAIL, ignoreCase = true)
                    if (emailVerified && matchesOwner) AdminRole.SUPER_ADMIN else AdminRole.MEMBER
                }
                claimedAdminRole != null -> AdminRole.fromRaw(claimedAdminRole)
                (claims["admin"] as? Boolean) == true || (claims["role"] as? String) == "admin" -> AdminRole.ADMIN
                (claims["role"] as? String) == "moderator" -> AdminRole.MODERATOR
                (claims["role"] as? String) == "analyst" -> AdminRole.ANALYST
                else -> AdminRole.MEMBER
            }
            resolved
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            AdminRole.MEMBER
        }
    }

    suspend fun hasAdminCustomClaim(forceRefresh: Boolean = false): Boolean =
        resolveAdminRole(forceRefresh).canAccessAdminCenter

    // --- AUTH & PROFILE BOOTSTRAP ---

    suspend fun ensureUserBootstrapped(firebaseUser: FirebaseUser): Result<Unit> {
        val uid = firebaseUser.uid
        val userDocRef = db.collection("users").document(uid)
        val publicDocRef = db.collection("publicProfiles").document(uid)
        val adminSummaryRef = db.collection("adminUserSummaries").document(uid)
        return try {
            val existingUser = userDocRef.get().await()
            val safeName = (firebaseUser.displayName ?: "nawachif User").take(60).ifBlank { "nawachif User" }
            val safeEmail = (firebaseUser.email ?: "$uid@nawashef.app").take(160)
            val safePhoto = firebaseUser.photoUrl?.toString()?.take(500)

            if (!existingUser.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "email" to safeEmail,
                    "displayName" to safeName,
                    "gender" to "UNSPECIFIED",
                    "nutritionGoal" to "EAT_HEALTHY",
                    "detailedGoal" to "",
                    "activityLevel" to "MODERATE",
                    "dailyCalorieTarget" to 2000,
                    "dailyProteinTarget" to 100,
                    "dailyCarbsTarget" to 250,
                    "dailyFatTarget" to 65,
                    "dailyWaterTargetCups" to 8,
                    "allergies" to emptyList<String>(),
                    "healthConditions" to emptyList<String>(),
                    "favoriteFoods" to emptyList<String>(),
                    "avoidedFoods" to emptyList<String>(),
                    "preferredCuisines" to emptyList<String>(),
                    "dietaryStyle" to "BALANCED",
                    "notificationsEnabled" to true,
                    "waterRemindersEnabled" to true,
                    "mealRemindersEnabled" to true,
                    "allowHealthDataInAi" to false,
                    "onboardingCompleted" to false,
                    "onboardingStatus" to "not_started",
                    "subscriptionStatus" to "FREE",
                    "subscriptionPlan" to "NONE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!safePhoto.isNullOrBlank()) {
                    payload["photoUrl"] = safePhoto
                }
                userDocRef.set(payload).await()
            }

            val existingPublic = publicDocRef.get().await()
            if (!existingPublic.exists()) {
                val pubPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bio" to "",
                    "subscriptionTier" to "FREE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!safePhoto.isNullOrBlank()) {
                    pubPayload["avatarUrl"] = safePhoto
                }
                publicDocRef.set(pubPayload).await()
            }

            try {
                val existingSummary = adminSummaryRef.get().await()
                if (!existingSummary.exists()) {
                    adminSummaryRef.set(
                        mapOf(
                            "userId" to uid,
                            "email" to safeEmail,
                            "displayName" to safeName,
                            "accountStatus" to "ACTIVE",
                            "adminRole" to "MEMBER",
                            "subscriptionStatus" to "FREE",
                            "subscriptionPlan" to "NONE",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (_: Exception) {
                // Non-blocking sync if summary rule/collection lags during bootstrap
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userDocRef.path)
            Result.failure(e)
        }
    }

    fun observeUserAccount(uid: String): Flow<UserAccount?> = flow {
        val path = "users/$uid"
        val userFlow = db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsError ?: error, OperationType.GET, path)
                }
                throw error
            }
        val summaryFlow = db.collection("adminUserSummaries").document(uid)
            .snapshots()
            .map<DocumentSnapshot, DocumentSnapshot?> { if (it.exists()) it else null }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(null)
            }
        emitAll(
            combine(userFlow, summaryFlow) { account, summarySnap ->
                if (account == null) null
                else if (summarySnap == null) account
                else {
                    val summaryStatus = summarySnap.getString("accountStatus")
                    val summarySuspendedUntil = summarySnap.getTimestamp("suspendedUntil")
                    val summaryBanReason = summarySnap.getString("banReason")
                    val summarySubStatus = summarySnap.getString("subscriptionStatus")
                    val summarySubPlan = summarySnap.getString("subscriptionPlan")
                    account.copy(
                        accountStatus = summaryStatus ?: account.accountStatus,
                        suspendedUntil = summarySuspendedUntil ?: account.suspendedUntil,
                        banReason = summaryBanReason ?: account.banReason,
                        subscriptionStatus = summarySubStatus ?: account.subscriptionStatus,
                        subscriptionPlan = summarySubPlan ?: account.subscriptionPlan
                    )
                }
            }
        )
    }

    suspend fun updateUserProfile(account: UserAccount): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            check(uid == account.userId || account.userId.isBlank()) { "Cross-user write blocked" }
            val validatedAge = account.age?.takeIf { it in 12..100 }
            val validatedHeight = account.heightCm?.takeIf { it in 110.0..240.0 }
            val validatedWeight = account.weightKg?.takeIf { it in 30.0..300.0 }

            val targets = NutritionCalculator.calculateTargetsOptional(
                age = validatedAge,
                heightCm = validatedHeight,
                weightKg = validatedWeight,
                gender = com.example.data.model.Gender.fromRaw(account.gender),
                activityLevel = com.example.data.model.ActivityLevel.fromRaw(account.activityLevel),
                goal = com.example.data.model.NutritionGoal.fromRaw(account.nutritionGoal)
            )
            val safeDisplayName = account.displayName.trim().take(60).ifBlank { "nawachif User" }
            val updateMap = mutableMapOf<String, Any?>(
                "displayName" to safeDisplayName,
                "photoUrl" to account.photoUrl.take(500).takeIf { it.isNotBlank() },
                "coverUrl" to account.coverUrl.take(500).takeIf { it.isNotBlank() },
                "age" to (validatedAge ?: FieldValue.delete()),
                "heightCm" to (validatedHeight ?: FieldValue.delete()),
                "weightKg" to (validatedWeight ?: FieldValue.delete()),
                "gender" to account.gender,
                "nutritionGoal" to account.nutritionGoal,
                "detailedGoal" to account.detailedGoal.take(40),
                "activityLevel" to account.activityLevel,
                "dailyCalorieTarget" to targets.calories,
                "dailyProteinTarget" to targets.proteinG,
                "dailyCarbsTarget" to targets.carbsG,
                "dailyFatTarget" to targets.fatG,
                "dailyWaterTargetCups" to targets.waterCups,
                "allergies" to sanitizeBoundedStrings(account.allergies, 20, 60),
                "healthConditions" to sanitizeBoundedStrings(account.healthConditions, 20, 60),
                "favoriteFoods" to sanitizeBoundedStrings(account.favoriteFoods, 30, 60),
                "avoidedFoods" to sanitizeBoundedStrings(account.avoidedFoods, 30, 60),
                "preferredCuisines" to sanitizeBoundedStrings(account.preferredCuisines, 20, 60),
                "dietaryStyle" to account.dietaryStyle.take(40),
                "notificationsEnabled" to account.notificationsEnabled,
                "waterRemindersEnabled" to account.waterRemindersEnabled,
                "mealRemindersEnabled" to account.mealRemindersEnabled,
                "allowHealthDataInAi" to account.allowHealthDataInAi,
                "onboardingCompleted" to account.onboardingCompleted,
                "onboardingStatus" to account.onboardingStatus.ifBlank {
                    if (account.onboardingCompleted) "completed" else "not_started"
                },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val userDocRef = db.collection("users").document(uid)
            val publicDocRef = db.collection("publicProfiles").document(uid)
            val adminSummaryRef = db.collection("adminUserSummaries").document(uid)
            val existingUserDoc = userDocRef.get().await()
            val existingPublicDoc = publicDocRef.get().await()
            val existingSummaryDoc = runCatching { adminSummaryRef.get().await() }.getOrNull()

            val batch = db.batch()
            if (existingUserDoc.exists()) {
                batch.update(userDocRef, updateMap)
            } else {
                val safeEmail = (auth.currentUser?.email ?: account.email.ifBlank { "$uid@nawashef.app" }).take(160)
                val createUserMap = updateMap.toMutableMap().apply {
                    remove("age")
                    remove("heightCm")
                    remove("weightKg")
                    validatedAge?.let { put("age", it) }
                    validatedHeight?.let { put("heightCm", it) }
                    validatedWeight?.let { put("weightKg", it) }
                    put("userId", uid)
                    put("email", safeEmail)
                    put("subscriptionStatus", "FREE")
                    put("subscriptionPlan", "NONE")
                    put("createdAt", FieldValue.serverTimestamp())
                }
                batch.set(userDocRef, createUserMap)
            }

            val pubMap = mutableMapOf<String, Any?>(
                "displayName" to safeDisplayName,
                "avatarUrl" to account.photoUrl.take(500).takeIf { it.isNotBlank() },
                "coverUrl" to account.coverUrl.take(500).takeIf { it.isNotBlank() },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            if (existingPublicDoc.exists()) {
                batch.update(publicDocRef, pubMap)
            } else {
                val pubCreateMap = pubMap.toMutableMap().apply {
                    put("userId", uid)
                    put("bio", "")
                    put("subscriptionTier", "FREE")
                    put("createdAt", FieldValue.serverTimestamp())
                }
                batch.set(publicDocRef, pubCreateMap)
            }

            if (existingSummaryDoc != null && existingSummaryDoc.exists()) {
                batch.update(
                    adminSummaryRef,
                    mapOf(
                        "displayName" to safeDisplayName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (existingSummaryDoc != null) {
                val safeEmail = (auth.currentUser?.email ?: account.email.ifBlank { "$uid@nawashef.app" }).take(160)
                batch.set(
                    adminSummaryRef,
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeDisplayName,
                        "accountStatus" to "ACTIVE",
                        "adminRole" to "MEMBER",
                        "subscriptionStatus" to "FREE",
                        "subscriptionPlan" to "NONE",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- SECURE IMAGE UPLOAD VIA VERCEL BACKEND ---
    suspend fun uploadImageViaBackend(bitmap: Bitmap, purpose: String): Result<String> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BLOCKED_UPLOAD_BACKEND: Direct Firebase Storage client writes are disabled for security. Configure BACKEND_BASE_URL in .env / Secrets to upload images securely via /api/upload."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(false).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
                val bytes = baos.toByteArray()
                if (bytes.size > 4 * 1024 * 1024) {
                    throw IllegalArgumentException("Image exceeds 4MB limit")
                }
                val bodyJson = JSONObject().apply {
                    put("purpose", purpose)
                    put("mimeType", "image/jpeg")
                    put("dataBase64", Base64.encodeToString(bytes, Base64.NO_WRAP))
                }
                val request = Request.Builder()
                    .url("$baseUrl/api/upload")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { resp ->
                    val respText = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Upload failed (${resp.code}): $respText")
                    }
                    val url = JSONObject(respText).getString("url")
                    Result.success(url)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Backend image upload failed", e)
                Result.failure(e)
            }
        }
    }

    // --- MEALS & HYDRATION ---

    fun observeMeals(uid: String): Flow<List<MealEntry>> = flow {
        val path = "users/$uid/meals"
        emitAll(
            db.collection("users").document(uid).collection("meals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MealEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMeal(entry: MealEntry): Result<Unit> {
        var path = "users/unknown/meals"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("meals").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "dateKey" to entry.dateKey.ifBlank { todayDateKey() }.take(10),
                "mealType" to entry.mealType,
                "title" to entry.title.trim().take(120).ifBlank { "Meal" },
                "servingSize" to entry.servingSize.trim().take(80).ifBlank { "1 serving" },
                "calories" to entry.calories.coerceIn(0, 5000),
                "proteinG" to entry.proteinG.coerceIn(0.0, 500.0),
                "carbsG" to entry.carbsG.coerceIn(0.0, 800.0),
                "fatG" to entry.fatG.coerceIn(0.0, 300.0),
                "fiberG" to entry.fiberG.coerceIn(0.0, 150.0),
                "source" to entry.source,
                "confidencePercent" to entry.confidencePercent.coerceIn(0, 100),
                "ingredients" to sanitizeBoundedStrings(entry.ingredients, 30, 80),
                "allergenWarnings" to sanitizeBoundedStrings(entry.allergenWarnings, 20, 80),
                "notes" to entry.notes.take(500).takeIf { it.isNotBlank() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMeal(entry: MealEntry): Result<Unit> {
        var path = "users/unknown/meals/${entry.id}"
        return try {
            val uid = requireUserId()
            require(entry.id.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("meals").document(entry.id)
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "dateKey" to entry.dateKey.ifBlank { todayDateKey() }.take(10),
                "mealType" to entry.mealType,
                "title" to entry.title.trim().take(120).ifBlank { "Meal" },
                "servingSize" to entry.servingSize.trim().take(80).ifBlank { "1 serving" },
                "calories" to entry.calories.coerceIn(0, 5000),
                "proteinG" to entry.proteinG.coerceIn(0.0, 500.0),
                "carbsG" to entry.carbsG.coerceIn(0.0, 800.0),
                "fatG" to entry.fatG.coerceIn(0.0, 300.0),
                "notes" to entry.notes.take(500).ifBlank { "" },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> {
        var path = "users/unknown/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(mealId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("meals").document(mealId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeDailyLogs(uid: String): Flow<List<DailyLog>> = flow {
        val path = "users/$uid/dailyLogs"
        emitAll(
            db.collection("users").document(uid).collection("dailyLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateWaterCups(dateKey: String, newCups: Int): Result<Unit> {
        var path = "users/unknown/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val safeCups = newCups.coerceIn(0, 30)
            val docRef = db.collection("users").document(uid).collection("dailyLogs").document(dateKey)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "waterCups" to safeCups,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "waterCups" to safeCups,
                        "activeMinutes" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveMinutes(dateKey: String, newMinutes: Int): Result<Unit> {
        var path = "users/unknown/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val safeMinutes = newMinutes.coerceIn(0, 1440)
            val docRef = db.collection("users").document(uid).collection("dailyLogs").document(dateKey)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "activeMinutes" to safeMinutes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "waterCups" to 0,
                        "activeMinutes" to safeMinutes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logDailyWeight(
        dateKey: String,
        weightKg: Double,
        account: UserAccount?
    ): Result<Unit> {
        var path = "users/unknown/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val safeWeight = ((weightKg.coerceIn(30.0, 300.0)) * 10.0).toInt() / 10.0
            val logRef = db.collection("users").document(uid).collection("dailyLogs").document(dateKey)
            path = logRef.path
            val snap = logRef.get().await()
            val batch = db.batch()
            if (snap.exists()) {
                batch.update(
                    logRef,
                    mapOf(
                        "weightKg" to safeWeight,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    logRef,
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "waterCups" to 0,
                        "activeMinutes" to 0,
                        "weightKg" to safeWeight,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (account != null && dateKey == todayDateKey()) {
                val targets = NutritionCalculator.calculateTargetsOptional(
                    age = account.age?.takeIf { it in 12..100 },
                    heightCm = account.heightCm?.takeIf { it in 110.0..240.0 },
                    weightKg = safeWeight,
                    gender = com.example.data.model.Gender.fromRaw(account.gender),
                    activityLevel = com.example.data.model.ActivityLevel.fromRaw(account.activityLevel),
                    goal = com.example.data.model.NutritionGoal.fromRaw(account.nutritionGoal)
                )
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "weightKg" to safeWeight,
                        "dailyCalorieTarget" to targets.calories,
                        "dailyProteinTarget" to targets.proteinG,
                        "dailyCarbsTarget" to targets.carbsG,
                        "dailyFatTarget" to targets.fatG,
                        "dailyWaterTargetCups" to targets.waterCups,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- SAVED RECIPES ---

    fun observeSavedRecipes(uid: String): Flow<List<SavedRecipe>> = flow {
        val path = "users/$uid/savedRecipes"
        emitAll(
            db.collection("users").document(uid).collection("savedRecipes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedRecipe::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveRecipe(recipe: SavedRecipe): Result<Unit> {
        var path = "users/unknown/savedRecipes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedRecipes").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to recipe.title.trim().take(120).ifBlank { "Healthy Recipe" },
                "cuisine" to recipe.cuisine.trim().take(50),
                "calories" to recipe.calories.coerceIn(0, 4000),
                "proteinG" to recipe.proteinG.coerceIn(0.0, 300.0),
                "carbsG" to recipe.carbsG.coerceIn(0.0, 500.0),
                "fatG" to recipe.fatG.coerceIn(0.0, 200.0),
                "fiberG" to recipe.fiberG.coerceIn(0.0, 150.0),
                "prepMinutes" to recipe.prepMinutes.coerceIn(0, 600),
                "ingredients" to sanitizeBoundedStrings(recipe.ingredients, 40, 120),
                "steps" to sanitizeBoundedStrings(recipe.steps, 30, 300),
                "tags" to sanitizeBoundedStrings(recipe.tags, 15, 40),
                "source" to recipe.source.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedRecipe(recipeId: String): Result<Unit> {
        var path = "users/unknown/savedRecipes/$recipeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("savedRecipes").document(recipeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- SHIFO HISTORY ---

    fun observeShifoMessages(uid: String): Flow<List<ShifoMessage>> = flow {
        val path = "users/$uid/shifoMessages"
        emitAll(
            db.collection("users").document(uid).collection("shifoMessages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ShifoMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveShifoMessage(role: String, text: String): Result<Unit> {
        var path = "users/unknown/shifoMessages"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("shifoMessages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to role,
                    "text" to text.trim().take(8000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearShifoHistory(): Result<Unit> {
        var path = "users/unknown/shifoMessages"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("shifoMessages")
            path = col.path
            val docs = col.get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(uid: String): Flow<List<UserNotification>> = flow {
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addNotification(type: String, title: String, body: String): Result<Unit> {
        var path = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            val safeType = if (type in setOf("WATER", "MEAL", "SYSTEM")) type else "SYSTEM"
            val docRef = db.collection("users").document(uid).collection("notifications").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "type" to safeType,
                    "title" to title.trim().take(120).ifBlank { "nawachif" },
                    "body" to body.trim().take(300).ifBlank { "Reminder" },
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var path = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
            path = docRef.path
            docRef.update("readFlag", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CLOUD COMMUNITY ---

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val path = "communityPosts"
        emitAll(
            db.collection(path)
                .whereEqualTo("hidden", false)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicProfiles(): Flow<List<PublicProfile>> = flow {
        val path = "publicProfiles"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllFollows(): Flow<List<FollowEdge>> = flow {
        val path = "follows"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FollowEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBlockedUsers(uid: String): Flow<List<BlockedUser>> = flow {
        val path = "users/$uid/blockedUsers"
        emitAll(
            db.collection("users").document(uid).collection("blockedUsers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createPost(
        authorName: String,
        authorAvatarUrl: String,
        content: String,
        imageUrl: String?,
        mealCalories: Int?,
        tags: List<String>
    ): Result<Unit> {
        var path = "communityPosts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("communityPosts").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to authorName.trim().take(60).ifBlank { "nawachif Member" },
                "authorAvatarUrl" to authorAvatarUrl.take(500).takeIf { it.isNotBlank() },
                "content" to content.trim().take(1500),
                "imageUrl" to imageUrl?.take(500)?.takeIf { it.isNotBlank() },
                "mealCalories" to mealCalories?.coerceIn(0, 5000),
                "tags" to sanitizeBoundedStrings(tags, 10, 40),
                "likesCount" to 0,
                "commentsCount" to 0,
                "hidden" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun editPost(postId: String, newContent: String, newTags: List<String>): Result<Unit> {
        val path = "communityPosts/$postId"
        return try {
            requireUserId()
            db.collection("communityPosts").document(postId).update(
                mapOf(
                    "content" to newContent.trim().take(1500),
                    "tags" to sanitizeBoundedStrings(newTags, 10, 40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val path = "communityPosts/$postId"
        return try {
            requireUserId()
            db.collection("communityPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun repostPost(
        originalPost: CommunityPost,
        reposterName: String,
        reposterAvatarUrl: String
    ): Result<Unit> {
        val path = "communityPosts/${originalPost.id}/reposts"
        return try {
            val uid = requireUserId()
            val targetId = originalPost.repostOfPostId.ifBlank { originalPost.id }
            val originalRef = db.collection("communityPosts").document(targetId)
            val markerRef = originalRef.collection("reposts").document(uid)
            val existingMarker = markerRef.get().await()
            if (existingMarker.exists()) {
                return Result.failure(IllegalStateException("ALREADY_REPOSTED"))
            }
            val newPostRef = db.collection("communityPosts").document()
            val originalAuthorId = originalPost.repostOriginalAuthorId.ifBlank { originalPost.authorId }
            val originalAuthorName = originalPost.repostOriginalAuthorName.ifBlank { originalPost.authorName }

            val repostPayload = mutableMapOf<String, Any?>(
                "authorId" to uid,
                "authorName" to reposterName.trim().take(60).ifBlank { "nawachif Member" },
                "authorAvatarUrl" to reposterAvatarUrl.take(500).takeIf { it.isNotBlank() },
                "content" to originalPost.content.trim().take(1500),
                "imageUrl" to originalPost.imageUrl.take(500).takeIf { it.isNotBlank() },
                "mealCalories" to originalPost.mealCalories?.coerceIn(0, 5000),
                "tags" to sanitizeBoundedStrings(originalPost.tags, 10, 40),
                "likesCount" to 0,
                "commentsCount" to 0,
                "repostsCount" to 0,
                "repostOfPostId" to targetId,
                "repostOriginalAuthorId" to originalAuthorId,
                "repostOriginalAuthorName" to originalAuthorName.take(60),
                "hidden" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(
                markerRef,
                mapOf(
                    "userId" to uid,
                    "repostId" to newPostRef.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                originalRef,
                mapOf(
                    "repostsCount" to FieldValue.increment(1L),
                    "lastRepostId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(newPostRef, repostPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String): Result<Boolean> {
        val path = "communityPosts/$postId/reactions"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(postId)
            val reactionRef = postRef.collection("reactions").document(uid)
            val existing = reactionRef.get().await()
            val batch = db.batch()
            val nowLiked: Boolean
            if (existing.exists()) {
                batch.delete(reactionRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nowLiked = false
            } else {
                batch.set(
                    reactionRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "LIKE",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nowLiked = true
            }
            batch.commit().await()
            Result.success(nowLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchUserLikedPostIds(postIds: List<String>): Set<String> {
        val uid = auth.currentUser?.uid ?: return emptySet()
        val liked = mutableSetOf<String>()
        for (postId in postIds.take(30)) {
            try {
                val snap = db.collection("communityPosts").document(postId)
                    .collection("reactions").document(uid).get().await()
                if (snap.exists()) liked.add(postId)
            } catch (_: Exception) { }
        }
        return liked
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = flow {
        if (auth.currentUser == null || postId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "communityPosts/$postId/comments"
        emitAll(
            db.collection("communityPosts").document(postId).collection("comments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { !it.hidden }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun addComment(
        postId: String,
        authorName: String,
        authorAvatarUrl: String,
        text: String,
        parentCommentId: String? = null
    ): Result<Unit> {
        val path = "communityPosts/$postId/comments"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(postId)
            val commentRef = postRef.collection("comments").document()
            val payload = mutableMapOf<String, Any?>(
                "postId" to postId,
                "authorId" to uid,
                "authorName" to authorName.trim().take(60).ifBlank { "Member" },
                "authorAvatarUrl" to authorAvatarUrl.take(500).takeIf { it.isNotBlank() },
                "parentCommentId" to parentCommentId?.take(128)?.takeIf { it.isNotBlank() },
                "text" to text.trim().take(600),
                "hidden" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to FieldValue.increment(1L),
                    "lastCommentId" to commentRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollow(targetUserId: String, currentlyFollowing: Boolean): Result<Unit> {
        var path = "follows"
        return try {
            val uid = requireUserId()
            require(targetUserId != uid) { "Cannot follow yourself" }
            val followId = "${uid}_$targetUserId"
            val docRef = db.collection("follows").document(followId)
            path = docRef.path
            if (currentlyFollowing) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "followerId" to uid,
                        "targetId" to targetUserId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(targetUserId: String): Result<Unit> {
        var path = "users/unknown/blockedUsers/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId != uid)
            val docRef = db.collection("users").document(uid).collection("blockedUsers").document(targetUserId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "blockedUserId" to targetUserId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReport(
        targetType: String,
        targetId: String,
        postId: String?,
        reason: String
    ): Result<Unit> {
        var path = "reports"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("reports").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "reporterId" to uid,
                "targetType" to targetType,
                "targetId" to targetId.take(128),
                "postId" to postId?.take(128)?.takeIf { it.isNotBlank() },
                "reason" to reason.trim().take(400).ifBlank { "Inappropriate content" },
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- SUBSCRIPTIONS & PAYTABS BACKEND ---

    fun observeSubscription(uid: String): Flow<SubscriptionRecord?> = flow {
        val path = "subscriptions/$uid"
        emitAll(
            db.collection("subscriptions").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(SubscriptionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserPaymentTransactions(uid: String): Flow<List<PaymentTransaction>> = flow {
        val path = "paymentTransactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun cancelSubscriptionServer(): Result<String> = callPayTabsAction("cancel")

    suspend fun syncSubscriptionStatus(): Result<String> = callPayTabsAction("sync")

    private suspend fun callPayTabsAction(action: String): Result<String> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BLOCKED_PAYTABS_BACKEND: Configure BACKEND_BASE_URL to perform server subscription $action."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(false).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val payload = JSONObject().apply { put("action", action) }
                val request = Request.Builder()
                    .url("$baseUrl/api/paytabs/verify")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Subscription $action failed (${resp.code}): $body")
                    }
                    Result.success(JSONObject(body).optString("status", "UNKNOWN"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun initiatePayTabsCheckout(plan: String): Result<PayTabsCheckoutResponse> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BLOCKED_PAYTABS_BACKEND: PayTabs checkout requires your Vercel backend (BACKEND_BASE_URL) with PAYTABS_PROFILE_ID and PAYTABS_SERVER_KEY configured on the server."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(false).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val clientCartId = "nawashef_${user.uid.take(8)}_${UUID.randomUUID().toString().take(8)}"
                val payload = JSONObject().apply {
                    put("plan", plan)
                    put("currency", "JOD")
                    put("cartId", clientCartId)
                }
                val request = Request.Builder()
                    .url("$baseUrl/api/paytabs/create")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("PayTabs server error (${resp.code}): $body")
                    }
                    val json = JSONObject(body)
                    Result.success(
                        PayTabsCheckoutResponse(
                            redirectUrl = json.getString("redirect_url"),
                            tranRef = json.getString("tran_ref")
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "PayTabs initiation failed", e)
                Result.failure(e)
            }
        }
    }

    suspend fun verifyPayTabsTransaction(tranRef: String): Result<String> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(IllegalStateException("BACKEND_BASE_URL not configured"))
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(false).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val payload = JSONObject().apply { put("tranRef", tranRef) }
                val request = Request.Builder()
                    .url("$baseUrl/api/paytabs/verify")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Verification failed (${resp.code}): $body")
                    }
                    Result.success(JSONObject(body).optString("status", "UNKNOWN"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun verifyGooglePlayPurchase(
        purchaseToken: String,
        productId: String,
        plan: String,
        orderId: String
    ): Result<String> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(IllegalStateException("BACKEND_BASE_URL not configured"))
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(false).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val payload = JSONObject().apply {
                    put("purchaseToken", purchaseToken)
                    put("productId", productId)
                    put("plan", plan)
                    put("orderId", orderId)
                    put("packageName", BuildConfig.APPLICATION_ID)
                }
                val request = Request.Builder()
                    .url("$baseUrl/api/play/verify")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()
                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Google Play server verification (${resp.code}): $body")
                    }
                    Result.success(JSONObject(body).optString("status", "ACTIVE"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // --- RECIPE REVIEWS & RATINGS ---

    fun observeRecipeReviews(recipeId: String): Flow<List<RecipeReview>> = flow {
        if (auth.currentUser == null || recipeId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "recipes/$recipeId/reviews"
        emitAll(
            db.collection("recipes").document(recipeId).collection("reviews")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RecipeReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun submitRecipeReview(
        recipeId: String,
        authorName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val path = "recipes/$recipeId/reviews"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("recipes").document(recipeId).collection("reviews").document(uid)
            val existing = docRef.get().await()
            val payload = mapOf(
                "userId" to uid,
                "recipeId" to recipeId.take(128),
                "authorName" to authorName.trim().take(60).ifBlank { "Member" },
                "rating" to rating.coerceIn(1, 5),
                "comment" to comment.trim().take(500),
                "createdAt" to (existing.getTimestamp("createdAt") ?: FieldValue.serverTimestamp()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- AI SCANNER 24H QUOTA (SERVER + FIRESTORE FALLBACK) ---

    suspend fun getScannerQuotaStatus(isPremiumActive: Boolean): Result<ScannerQuotaStatus> {
        if (isPremiumActive) {
            return Result.success(
                ScannerQuotaStatus(
                    canScan = true,
                    remainingFreeScans = Int.MAX_VALUE,
                    isPremiumUnlimited = true,
                    nextResetEpochMs = null,
                    source = "PREMIUM"
                )
            )
        }
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isNotBlank()) {
            return withContext(Dispatchers.IO) {
                try {
                    val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                    val idToken = user.getIdToken(false).await().token
                        ?: throw IllegalStateException("Missing Firebase ID token")
                    val req = Request.Builder()
                        .url("$baseUrl/api/scanner/quota")
                        .addHeader("Authorization", "Bearer $idToken")
                        .get()
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) {
                            throw IllegalStateException("Quota status failed (${resp.code})")
                        }
                        val json = JSONObject(body)
                        val resetMs = parseUtcIsoTimestampMillis(json.optString("nextResetAt", ""))
                        Result.success(
                            ScannerQuotaStatus(
                                canScan = json.optBoolean("canScan", true),
                                remainingFreeScans = json.optInt("remainingFreeScans", 1),
                                isPremiumUnlimited = json.optBoolean("isPremium", false),
                                nextResetEpochMs = resetMs,
                                source = "SERVER"
                            )
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }

        // Firestore client fallback matching scannerUsage/{uid} rules
        return try {
            val uid = requireUserId()
            val snap = db.collection("scannerUsage").document(uid).get().await()
            if (!snap.exists()) {
                return Result.success(ScannerQuotaStatus(canScan = true, remainingFreeScans = 1, source = "FIRESTORE"))
            }
            val refunded = snap.getBoolean("refunded") == true
            val lastUsedAt = snap.getTimestamp("lastUsedAt")?.toDate()?.time ?: 0L
            val nextAllowedMs = lastUsedAt + 24L * 60L * 60L * 1000L
            val nowMs = System.currentTimeMillis()
            val canScan = refunded || nowMs >= nextAllowedMs
            Result.success(
                ScannerQuotaStatus(
                    canScan = canScan,
                    remainingFreeScans = if (canScan) 1 else 0,
                    isPremiumUnlimited = false,
                    nextResetEpochMs = if (canScan) null else nextAllowedMs,
                    source = "FIRESTORE"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reserveScannerQuota(isPremiumActive: Boolean): Result<ScannerQuotaStatus> {
        if (isPremiumActive) {
            return Result.success(
                ScannerQuotaStatus(canScan = true, remainingFreeScans = Int.MAX_VALUE, isPremiumUnlimited = true, source = "PREMIUM")
            )
        }
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isNotBlank()) {
            return withContext(Dispatchers.IO) {
                try {
                    val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                    val idToken = user.getIdToken(false).await().token
                        ?: throw IllegalStateException("Missing Firebase ID token")
                    val payload = JSONObject().apply { put("action", "reserve") }
                    val req = Request.Builder()
                        .url("$baseUrl/api/scanner/quota")
                        .addHeader("Authorization", "Bearer $idToken")
                        .post(payload.toString().toRequestBody("application/json".toMediaType()))
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (resp.code == 429) {
                            return@use Result.failure(IllegalStateException("SCANNER_QUOTA_EXCEEDED"))
                        }
                        if (!resp.isSuccessful) {
                            throw IllegalStateException("Quota reserve failed (${resp.code}): $body")
                        }
                        val json = JSONObject(body)
                        val isUnlimited = json.optBoolean("isPremium", false)
                        val token = json.optString("scanToken", "").trim()
                        if (!isUnlimited && token.isEmpty()) {
                            throw IllegalStateException("MISSING_SERVER_SCAN_TOKEN")
                        }
                        lastReservedScanToken = token.takeIf { it.isNotEmpty() }
                        Result.success(
                            ScannerQuotaStatus(
                                canScan = json.optBoolean("canScan", false),
                                remainingFreeScans = json.optInt("remainingFreeScans", 0),
                                isPremiumUnlimited = isUnlimited,
                                source = "SERVER"
                            )
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }

        // Firestore rules-enforced fallback
        val path = "scannerUsage"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("scannerUsage").document(uid)
            val existing = docRef.get().await()
            val token = UUID.randomUUID().toString()
            lastReservedScanToken = token
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "lastUsedAt" to FieldValue.serverTimestamp(),
                "pendingScanToken" to token,
                "refunded" to false,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                existing.getTimestamp("lastRefundedAt")?.let { payload["lastRefundedAt"] = it }
            }
            docRef.set(payload).await()
            Result.success(
                ScannerQuotaStatus(
                    canScan = false,
                    remainingFreeScans = 0,
                    isPremiumUnlimited = false,
                    nextResetEpochMs = System.currentTimeMillis() + 24L * 60L * 60L * 1000L,
                    source = "FIRESTORE"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                Result.failure(IllegalStateException("SCANNER_QUOTA_EXCEEDED"))
            } else {
                handleFirestoreError(e, OperationType.WRITE, path)
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refundScannerQuota(): Result<Unit> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isNotBlank()) {
            val tokenToRefund = lastReservedScanToken?.trim().takeIf { !it.isNullOrBlank() }
                ?: return Result.failure(IllegalStateException("NO_SCAN_TOKEN_TO_REFUND"))
            return withContext(Dispatchers.IO) {
                try {
                    val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                    val idToken = user.getIdToken(false).await().token
                        ?: throw IllegalStateException("Missing Firebase ID token")
                    val payload = JSONObject().apply {
                        put("action", "refund")
                        put("scanToken", tokenToRefund)
                    }
                    val req = Request.Builder()
                        .url("$baseUrl/api/scanner/quota")
                        .addHeader("Authorization", "Bearer $idToken")
                        .post(payload.toString().toRequestBody("application/json".toMediaType()))
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        val body = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) throw IllegalStateException("Refund failed (${resp.code}): $body")
                        if (!isRefundConfirmedInScannerResponse(body)) {
                            throw IllegalStateException("SCANNER_REFUND_NOT_CONFIRMED")
                        }
                    }
                    lastReservedScanToken = null
                    Result.success(Unit)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }
        return try {
            val uid = requireUserId()
            val docRef = db.collection("scannerUsage").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists() || existing.getBoolean("refunded") == true) {
                return Result.success(Unit)
            }
            val lastUsed = existing.getTimestamp("lastUsedAt") ?: return Result.success(Unit)
            val token = existing.getString("pendingScanToken") ?: return Result.success(Unit)
            val payload = mapOf(
                "userId" to uid,
                "lastUsedAt" to lastUsed,
                "lastRefundedAt" to FieldValue.serverTimestamp(),
                "pendingScanToken" to token,
                "refunded" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- ADMIN MODERATION & METRICS (SERVER-RULE PROTECTED) ---

    suspend fun loadAdminData(): Result<Pair<AdminDashboardStats, List<ModerationReport>>> {
        return try {
            val role = resolveAdminRole()
            require(role.canViewAnalytics) { "Analytics permission required" }
            val usersSnap = db.collection("adminUserSummaries").get().await()
            val subsSnap = db.collection("subscriptions").get().await()
            val txSnap = db.collection("paymentTransactions").get().await()
            val reports = if (role.canModerateContent) {
                val reportsSnap = db.collection("reports").get().await()
                reportsSnap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            } else {
                emptyList()
            }
            val activeSubs = subsSnap.documents.count { it.getString("status") == "ACTIVE" }
            val openReports = reports.count { it.status == "OPEN" }

            Result.success(
                AdminDashboardStats(
                    usersCount = usersSnap.size(),
                    activeSubscriptionsCount = activeSubs,
                    transactionsCount = txSnap.size(),
                    openReportsCount = openReports
                ) to reports
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "admin_dashboard")
            Result.failure(e)
        }
    }

    suspend fun loadModeratorReports(): Result<Pair<AdminDashboardStats, List<ModerationReport>>> {
        return try {
            val role = resolveAdminRole()
            require(role.canModerateContent) { "Moderator permission required" }
            val reportsSnap = db.collection("reports").get().await()
            val reports = reportsSnap.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            val openReports = reports.count { it.status == "OPEN" }

            Result.success(
                AdminDashboardStats(
                    usersCount = 0,
                    activeSubscriptionsCount = 0,
                    transactionsCount = 0,
                    openReportsCount = openReports
                ) to reports
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "reports")
            Result.failure(e)
        }
    }

    suspend fun loadAdminAuditLogs(): Result<List<AuditLog>> {
        return try {
            require(hasAdminCustomClaim()) { "Admin custom claim required" }
            val snap = db.collection("auditLogs").get().await()
            val logs = snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            Result.success(logs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "auditLogs")
            Result.failure(e)
        }
    }

    suspend fun loadAdminTransactions(): Result<List<PaymentTransaction>> {
        return try {
            val role = resolveAdminRole()
            require(role.canViewAnalytics) { "Analytics permission required" }
            val snap = db.collection("paymentTransactions").get().await()
            val tx = snap.toObjects(PaymentTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "paymentTransactions")
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(
        report: ModerationReport,
        hideTargetContent: Boolean,
        newStatus: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val role = resolveAdminRole()
            require(role.canModerateContent) { "Moderator permission required" }
            val batch = db.batch()
            batch.update(
                db.collection("reports").document(report.id),
                mapOf(
                    "status" to newStatus,
                    "reviewedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (hideTargetContent && report.targetType == "POST" && report.targetId.isNotBlank()) {
                batch.update(
                    db.collection("communityPosts").document(report.targetId),
                    mapOf("hidden" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
            } else if (hideTargetContent && report.targetType == "COMMENT" && report.postId.isNotBlank() && report.targetId.isNotBlank()) {
                batch.update(
                    db.collection("communityPosts").document(report.postId)
                        .collection("comments").document(report.targetId),
                    mapOf("hidden" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            val auditRef = db.collection("auditLogs").document()
            batch.set(
                auditRef,
                mapOf(
                    "actorId" to uid,
                    "action" to if (hideTargetContent) "HIDE_CONTENT_AND_RESOLVE" else "UPDATE_REPORT_$newStatus",
                    "targetType" to report.targetType,
                    "targetId" to report.targetId,
                    "details" to "Report ${report.id} updated to $newStatus",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/${report.id}")
            Result.failure(e)
        }
    }

    // --- DATA EXPORT & ACCOUNT DELETION ---

    suspend fun exportUserDataJson(): Result<String> {
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid).get().await()
            val mealsSnap = db.collection("users").document(uid).collection("meals").get().await()
            val logsSnap = db.collection("users").document(uid).collection("dailyLogs").get().await()
            val recipesSnap = db.collection("users").document(uid).collection("savedRecipes").get().await()

            val root = JSONObject().apply {
                put("exportedAt", Date().toString())
                put("userId", uid)
                put("profile", JSONObject(userDoc.data ?: emptyMap<String, Any>()))
                put("meals", JSONArray(mealsSnap.documents.map { JSONObject(it.data ?: emptyMap<String, Any>()) }))
                put("dailyLogs", JSONArray(logsSnap.documents.map { JSONObject(it.data ?: emptyMap<String, Any>()) }))
                put("savedRecipes", JSONArray(recipesSnap.documents.map { JSONObject(it.data ?: emptyMap<String, Any>()) }))
            }
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/export")
            Result.failure(e)
        }
    }

    suspend fun deleteAccountData(): Result<Unit> {
        val baseUrl = BuildConfig.BACKEND_BASE_URL.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "BLOCKED_ACCOUNT_DELETE_BACKEND: Full account deletion runs on the Vercel Admin SDK backend (/api/account/delete) to remove Storage files, posts, comments, follows, and preserve financial ledger retention. Configure BACKEND_BASE_URL to enable it."
                )
            )
        }
        return withContext(Dispatchers.IO) {
            try {
                val user = auth.currentUser ?: throw IllegalStateException("Not authenticated")
                val idToken = user.getIdToken(true).await().token
                    ?: throw IllegalStateException("Missing Firebase ID token")
                val payload = JSONObject().apply {
                    put("confirm", "DELETE_MY_ACCOUNT")
                }
                val request = Request.Builder()
                    .url("$baseUrl/api/account/delete")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(payload.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("Server account deletion failed (${resp.code}): $body")
                    }
                }
                auth.signOut()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Server account deletion failed", e)
                Result.failure(e)
            }
        }
    }

    // --- TELEMETRY & REFUND REQUESTS ---

    suspend fun recordAiUsageLog(
        feature: String,
        model: String,
        estimatedTokens: Int,
        latencyMs: Long,
        success: Boolean,
        isPremium: Boolean,
        errorCode: String = ""
    ) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val tokens = estimatedTokens.coerceIn(0, 200_000)
            val costUsd = ((tokens / 1000.0) * 0.0004).coerceIn(0.0, 50.0)
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "feature" to feature.take(48),
                "model" to model.take(80).ifBlank { "gemini-4-hydrogen" },
                "estimatedTokens" to tokens,
                "estimatedCostUsd" to costUsd,
                "latencyMs" to latencyMs.coerceIn(0L, 300_000L).toInt(),
                "success" to success,
                "isPremium" to isPremium,
                "source" to "ANDROID",
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (errorCode.isNotBlank()) {
                payload["errorCode"] = errorCode.take(160)
            }
            db.collection("aiUsageLogs").document().set(payload).await()
        } catch (_: Exception) {
            // Non-blocking telemetry
        }
    }

    suspend fun recordApiErrorLog(endpoint: String, statusCode: Int, errorCode: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            val payload = mapOf(
                "userId" to uid,
                "endpoint" to endpoint.take(120).ifBlank { "android" },
                "statusCode" to statusCode.coerceIn(100, 599),
                "errorCode" to errorCode.take(160).ifBlank { "UNKNOWN_ERROR" },
                "source" to "ANDROID",
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("apiErrorLogs").document().set(payload).await()
        } catch (_: Exception) {
            // Non-blocking error telemetry
        }
    }

    suspend fun submitRefundRequest(tx: PaymentTransaction, reason: String): Result<Unit> {
        val path = "refundRequests"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(400)
            require(cleanReason.length >= 3) { "Please provide a clear refund reason" }
            require(tx.id.isNotBlank()) { "Missing transaction reference" }
            val payload = mapOf(
                "userId" to uid,
                "transactionId" to tx.id,
                "amountJod" to tx.amountJod,
                "reason" to cleanReason,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection(path).document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
