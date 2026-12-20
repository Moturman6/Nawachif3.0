package com.example.ui

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.NawashefAiService
import com.example.data.billing.NawashefBillingManager
import com.example.data.billing.PlayBillingUiEvent
import com.example.data.billing.PlayPlanCatalogItem
import com.example.data.billing.PlayPurchaseEntitlement
import com.example.data.firebase.AdminDashboardStats
import com.example.data.firebase.NawashefAdminRepository
import com.example.data.firebase.NawashefGlobalCatalogRepository
import com.example.data.firebase.NawashefRepository
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.health.HealthConnectManager
import com.example.data.health.HealthConnectSnapshot
import com.example.data.local.NotificationHelper
import com.example.data.model.AccountStatus
import com.example.data.model.AdminOverviewData
import com.example.data.model.AdminRole
import com.example.data.model.AdminTimeRange
import com.example.data.model.AdminUserDetail
import com.example.data.model.AdminUserSummary
import com.example.data.model.AiUsageLog
import com.example.data.model.ApiErrorLog
import com.example.data.model.AuditLog
import com.example.data.model.BlockedUser
import com.example.data.model.BulkRecipeImportResult
import com.example.data.model.CommunityPost
import com.example.data.model.CookingSessionState
import com.example.data.model.DailyLog
import com.example.data.model.FavoritesAnalysisSummary
import com.example.data.model.FollowEdge
import com.example.data.model.FoodScanResult
import com.example.data.model.GlobalBroadcast
import com.example.data.model.GlobalCuisine
import com.example.data.model.GlobalRecipeDoc
import com.example.data.model.IngredientDetectionResult
import com.example.data.model.IngredientRecipeMatch
import com.example.data.model.ManualMealEstimate
import com.example.data.model.MealEntry
import com.example.data.model.MealSource
import com.example.data.model.MealType
import com.example.data.model.ModerationReport
import com.example.data.model.PaymentTransaction
import com.example.data.model.PostComment
import com.example.data.model.PublicProfile
import com.example.data.model.RecipeCookingHelp
import com.example.data.model.RecipeReview
import com.example.data.model.RefundRequest
import com.example.data.model.ReliabilityGrade
import com.example.data.model.SavedRecipe
import com.example.data.model.ScannerMode
import com.example.data.model.ScannerQuotaStatus
import com.example.data.model.ShifoMessage
import com.example.data.model.SubscriptionRecord
import com.example.data.model.SystemEventLog
import com.example.data.model.UserAccount
import com.example.data.model.UserNotification
import com.example.data.model.VerificationStatus
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "NawashefVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ActionState {
    data object Idle : ActionState
    data object Loading : ActionState
    data class Success(val message: String) : ActionState
    data class Error(val message: String) : ActionState
}

class NawashefViewModel(
    private val repository: NawashefRepository,
    private val aiService: NawashefAiService,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser?,
    private val adminRepository: NawashefAdminRepository? = null,
    private val billingManager: NawashefBillingManager? = null,
    private val globalCatalogRepository: NawashefGlobalCatalogRepository? = null
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(defaultError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, defaultError, root)
                emit(UiState.Error(root.localizedMessage ?: defaultError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userState: StateFlow<UiState<UserAccount?>> =
        repository.observeUserAccount(currentUserId).toUiState("Failed to load profile")

    val mealsState: StateFlow<UiState<List<MealEntry>>> =
        repository.observeMeals(currentUserId).toUiState("Failed to load meals")

    val dailyLogsState: StateFlow<UiState<List<DailyLog>>> =
        repository.observeDailyLogs(currentUserId).toUiState("Failed to load daily logs")

    val savedRecipesState: StateFlow<UiState<List<SavedRecipe>>> =
        repository.observeSavedRecipes(currentUserId).toUiState("Failed to load saved recipes")

    val shifoMessagesState: StateFlow<UiState<List<ShifoMessage>>> =
        repository.observeShifoMessages(currentUserId).toUiState("Failed to load Shifo messages")

    val notificationsState: StateFlow<UiState<List<UserNotification>>> =
        repository.observeNotifications(currentUserId).toUiState("Failed to load notifications")

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        repository.observeCommunityPosts().toUiState("Failed to load community posts")

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observePublicProfiles().toUiState("Failed to load community profiles")

    val followsState: StateFlow<UiState<List<FollowEdge>>> =
        repository.observeAllFollows().toUiState("Failed to load follow relationships")

    val blockedUsersState: StateFlow<UiState<List<BlockedUser>>> =
        repository.observeBlockedUsers(currentUserId).toUiState("Failed to load blocked users")

    val playCatalogByPlan: StateFlow<Map<String, PlayPlanCatalogItem>> =
        billingManager?.catalogByPlan ?: MutableStateFlow(emptyMap())

    val playEntitlement: StateFlow<PlayPurchaseEntitlement> =
        billingManager?.entitlement ?: MutableStateFlow(PlayPurchaseEntitlement())

    val subscriptionState: StateFlow<UiState<SubscriptionRecord?>> =
        combine(
            repository.observeSubscription(currentUserId).toUiState("Failed to load subscription"),
            playEntitlement
        ) { serverState, play ->
            if (play.isActive && (serverState !is UiState.Success || serverState.data?.status != "ACTIVE")) {
                UiState.Success(
                    SubscriptionRecord(
                        id = currentUserId,
                        userId = currentUserId,
                        plan = play.plan,
                        status = "ACTIVE",
                        amountJod = if (play.plan == "YEARLY") 16.0 else 1.5,
                        transactionRef = play.orderId.ifBlank { play.productId }
                    )
                )
            } else {
                serverState
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val paymentTransactionsState: StateFlow<UiState<List<PaymentTransaction>>> =
        repository.observeUserPaymentTransactions(currentUserId).toUiState("Failed to load payment history")

    val globalCuisinesState: StateFlow<List<GlobalCuisine>> =
        (globalCatalogRepository?.observeGlobalCuisines() ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val globalRecipesState: StateFlow<List<GlobalRecipeDoc>> =
        (globalCatalogRepository?.observeGlobalRecipes() ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _bulkRecipeImportResult = MutableStateFlow<BulkRecipeImportResult?>(null)
    val bulkRecipeImportResult: StateFlow<BulkRecipeImportResult?> = _bulkRecipeImportResult.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _shifoStreamingText = MutableStateFlow<String?>(null)
    val shifoStreamingText: StateFlow<String?> = _shifoStreamingText.asStateFlow()

    private val _shifoThinking = MutableStateFlow(false)
    val shifoThinking: StateFlow<Boolean> = _shifoThinking.asStateFlow()

    private val _shifoError = MutableStateFlow<String?>(null)
    val shifoError: StateFlow<String?> = _shifoError.asStateFlow()

    private val _scannerState = MutableStateFlow<UiState<FoodScanResult>?>(null)
    val scannerState: StateFlow<UiState<FoodScanResult>?> = _scannerState.asStateFlow()

    private val _scannerMode = MutableStateFlow(ScannerMode.FOOD)
    val scannerMode: StateFlow<ScannerMode> = _scannerMode.asStateFlow()

    private val _scannerQuota = MutableStateFlow(ScannerQuotaStatus())
    val scannerQuota: StateFlow<ScannerQuotaStatus> = _scannerQuota.asStateFlow()

    private val _ingredientDetectionState = MutableStateFlow<UiState<IngredientDetectionResult>?>(null)
    val ingredientDetectionState: StateFlow<UiState<IngredientDetectionResult>?> = _ingredientDetectionState.asStateFlow()

    private val _confirmedIngredients = MutableStateFlow<List<String>>(emptyList())
    val confirmedIngredients: StateFlow<List<String>> = _confirmedIngredients.asStateFlow()

    private val _ingredientRecipesState = MutableStateFlow<UiState<IngredientRecipeMatch>?>(null)
    val ingredientRecipesState: StateFlow<UiState<IngredientRecipeMatch>?> = _ingredientRecipesState.asStateFlow()

    private val _healthConnectState = MutableStateFlow(HealthConnectSnapshot())
    val healthConnectState: StateFlow<HealthConnectSnapshot> = _healthConnectState.asStateFlow()

    private val _activeCookingSession = MutableStateFlow<CookingSessionState?>(null)
    val activeCookingSession: StateFlow<CookingSessionState?> = _activeCookingSession.asStateFlow()

    private val _favoritesAnalysisState = MutableStateFlow<UiState<FavoritesAnalysisSummary>?>(null)
    val favoritesAnalysisState: StateFlow<UiState<FavoritesAnalysisSummary>?> = _favoritesAnalysisState.asStateFlow()

    private val _manualMealEstimateState = MutableStateFlow<UiState<ManualMealEstimate>?>(null)
    val manualMealEstimateState: StateFlow<UiState<ManualMealEstimate>?> = _manualMealEstimateState.asStateFlow()

    private val _recipeHelpState = MutableStateFlow<UiState<RecipeCookingHelp>?>(null)
    val recipeHelpState: StateFlow<UiState<RecipeCookingHelp>?> = _recipeHelpState.asStateFlow()

    private val _actionState = MutableStateFlow<ActionState>(ActionState.Idle)
    val actionState: StateFlow<ActionState> = _actionState.asStateFlow()

    private val _payTabsCheckout = MutableStateFlow<PayTabsCheckoutResponse?>(null)
    val payTabsCheckout: StateFlow<PayTabsCheckoutResponse?> = _payTabsCheckout.asStateFlow()

    private val _exportedJson = MutableStateFlow<String?>(null)
    val exportedJson: StateFlow<String?> = _exportedJson.asStateFlow()

    private val _adminStats = MutableStateFlow<AdminDashboardStats?>(null)
    val adminStats: StateFlow<AdminDashboardStats?> = _adminStats.asStateFlow()

    private val _adminReports = MutableStateFlow<List<ModerationReport>>(emptyList())
    val adminReports: StateFlow<List<ModerationReport>> = _adminReports.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val adminAuditLogs: StateFlow<List<AuditLog>> = _adminAuditLogs.asStateFlow()

    private val _adminTransactions = MutableStateFlow<List<PaymentTransaction>>(emptyList())
    val adminTransactions: StateFlow<List<PaymentTransaction>> = _adminTransactions.asStateFlow()

    private val _adminRoleState = MutableStateFlow(AdminRole.MEMBER)
    val adminRoleState: StateFlow<AdminRole> = _adminRoleState.asStateFlow()

    val isAdminState: StateFlow<Boolean> = _adminRoleState
        .map { it.canAccessAdminCenter }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _adminOverview = MutableStateFlow<AdminOverviewData?>(null)
    val adminOverview: StateFlow<AdminOverviewData?> = _adminOverview.asStateFlow()

    private val _adminUsers = MutableStateFlow<List<AdminUserSummary>>(emptyList())
    val adminUsers: StateFlow<List<AdminUserSummary>> = _adminUsers.asStateFlow()

    private val _adminSelectedUserDetail = MutableStateFlow<AdminUserDetail?>(null)
    val adminSelectedUserDetail: StateFlow<AdminUserDetail?> = _adminSelectedUserDetail.asStateFlow()

    private val _adminRefunds = MutableStateFlow<List<RefundRequest>>(emptyList())
    val adminRefunds: StateFlow<List<RefundRequest>> = _adminRefunds.asStateFlow()

    private val _adminAiLogs = MutableStateFlow<List<AiUsageLog>>(emptyList())
    val adminAiLogs: StateFlow<List<AiUsageLog>> = _adminAiLogs.asStateFlow()

    private val _adminErrorLogs = MutableStateFlow<List<ApiErrorLog>>(emptyList())
    val adminErrorLogs: StateFlow<List<ApiErrorLog>> = _adminErrorLogs.asStateFlow()

    private val _adminSystemEvents = MutableStateFlow<List<SystemEventLog>>(emptyList())
    val adminSystemEvents: StateFlow<List<SystemEventLog>> = _adminSystemEvents.asStateFlow()

    private val _adminBroadcasts = MutableStateFlow<List<GlobalBroadcast>>(emptyList())
    val adminBroadcasts: StateFlow<List<GlobalBroadcast>> = _adminBroadcasts.asStateFlow()

    private val _adminLoading = MutableStateFlow(false)
    val adminLoading: StateFlow<Boolean> = _adminLoading.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    init {
        if (firebaseUser != null) {
            viewModelScope.launch {
                repository.ensureUserBootstrapped(firebaseUser)
                _adminRoleState.value = repository.resolveAdminRole()
                refreshScannerQuota()
            }
            billingManager?.let { bm ->
                bm.connectAndSync()
                viewModelScope.launch {
                    bm.billingEvent.collect { event ->
                        when (event) {
                            is PlayBillingUiEvent.Launching -> {
                                _actionState.value = ActionState.Loading
                            }
                            is PlayBillingUiEvent.PendingPurchase -> {
                                _actionState.value = ActionState.Success(
                                    "Google Play purchase received and pending confirmation."
                                )
                                bm.clearEvent()
                            }
                            is PlayBillingUiEvent.VerifiedPurchase -> {
                                repository.verifyGooglePlayPurchase(
                                    purchaseToken = event.purchaseToken,
                                    productId = event.productId,
                                    plan = event.plan,
                                    orderId = event.orderId
                                )
                                _actionState.value = ActionState.Success(
                                    "nawachif Premium (${event.plan}) activated via Google Play!"
                                )
                                bm.clearEvent()
                            }
                            is PlayBillingUiEvent.UserCancelled -> {
                                _actionState.value = ActionState.Idle
                                bm.clearEvent()
                            }
                            is PlayBillingUiEvent.Error -> {
                                _actionState.value = ActionState.Error(event.messageAr)
                                bm.clearEvent()
                            }
                            PlayBillingUiEvent.Idle -> Unit
                        }
                    }
                }
            }
            viewModelScope.launch {
                combine(userState, subscriptionState) { uState, sState ->
                    val sub = (sState as? UiState.Success)?.data
                    val acc = (uState as? UiState.Success)?.data
                    sub?.status == "ACTIVE" || acc?.subscriptionStatus == "ACTIVE"
                }.distinctUntilChanged().collect { premium ->
                    repository.getScannerQuotaStatus(premium).onSuccess { status ->
                        _scannerQuota.value = status
                    }
                }
            }
        }
    }

    fun todayDateKey(): String = repository.todayDateKey()

    fun clearActionState() {
        _actionState.value = ActionState.Idle
    }

    fun clearExportedJson() {
        _exportedJson.value = null
    }

    fun clearPayTabsCheckout() {
        _payTabsCheckout.value = null
    }

    // --- PROFILE & PREFERENCES ---

    fun updateUserProfile(
        updated: UserAccount,
        successMsg: String,
        onSuccess: () -> Unit = {},
        onFailure: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.updateUserProfile(updated).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(successMsg)
                    onSuccess()
                },
                onFailure = {
                    val msg = it.localizedMessage ?: "Failed to update profile"
                    _actionState.value = ActionState.Error(msg)
                    onFailure(msg)
                }
            )
        }
    }

    fun uploadImageForProfile(bitmap: Bitmap, isCover: Boolean, account: UserAccount, successMsg: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.uploadImageViaBackend(bitmap, if (isCover) "cover" else "avatar").fold(
                onSuccess = { url ->
                    val updated = if (isCover) account.copy(coverUrl = url) else account.copy(photoUrl = url)
                    updateUserProfile(updated, successMsg)
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Image upload failed")
                }
            )
        }
    }

    fun exportUserData() {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.exportUserDataJson().fold(
                onSuccess = {
                    _exportedJson.value = it
                    _actionState.value = ActionState.Idle
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Export failed") }
            )
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.deleteAccountData().fold(
                onSuccess = {
                    _actionState.value = ActionState.Idle
                    onDeleted()
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Account deletion failed") }
            )
        }
    }

    // --- MEALS & WATER ---

    fun adjustWaterCups(currentCups: Int, delta: Int, context: Context, isArabic: Boolean) {
        val next = (currentCups + delta).coerceIn(0, 30)
        viewModelScope.launch {
            repository.updateWaterCups(todayDateKey(), next).onSuccess {
                if (delta > 0 && next >= 8) {
                    val title = if (isArabic) "أحسنت! حققت هدف الماء اليومي" else "Hydration goal reached!"
                    val body = if (isArabic) "شربت $next أكواب ماء اليوم." else "You reached $next cups of water today."
                    repository.addNotification("WATER", title, body)
                    NotificationHelper.showReminderNotification(context, 1001, title, body)
                }
            }
        }
    }

    fun sendWaterReminderNow(context: Context, isArabic: Boolean) {
        viewModelScope.launch {
            val title = if (isArabic) "تذكير شرب الماء" else "Hydration Reminder"
            val body = if (isArabic) "حان وقت شرب كوب من الماء للحفاظ على نشاطك." else "Time to drink a glass of water!"
            repository.addNotification("WATER", title, body)
            NotificationHelper.showReminderNotification(context, 1002, title, body)
            _actionState.value = ActionState.Success(if (isArabic) "تم إرسال التذكير" else "Reminder sent")
        }
    }

    fun updateActiveMinutes(minutes: Int, successMsg: String = "") {
        viewModelScope.launch {
            repository.updateActiveMinutes(todayDateKey(), minutes).fold(
                onSuccess = {
                    if (successMsg.isNotBlank()) {
                        _actionState.value = ActionState.Success(successMsg)
                    }
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to update activity")
                }
            )
        }
    }

    fun logWeight(weightKg: Double, successMsg: String) {
        val account = (userState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.logDailyWeight(todayDateKey(), weightKg, account).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to log weight") }
            )
        }
    }

    suspend fun estimateManualMealSuspend(
        title: String,
        servingSize: String,
        mealType: MealType,
        isArabic: Boolean
    ): Result<ManualMealEstimate> {
        val account = (userState.value as? UiState.Success)?.data
        val premium = isPremiumActive()
        _manualMealEstimateState.value = UiState.Loading
        val t0 = System.currentTimeMillis()
        val result = aiService.estimateMealNutrition(title, servingSize, mealType, account, isArabic)
        result.fold(
            onSuccess = { estimate ->
                _manualMealEstimateState.value = UiState.Success(estimate)
                repository.recordAiUsageLog(
                    feature = "MANUAL_MEAL_ESTIMATE",
                    model = "gemini-3.5-flash-lite",
                    estimatedTokens = (180 + estimate.normalizedTitle.length / 2).coerceIn(60, 20_000),
                    latencyMs = System.currentTimeMillis() - t0,
                    success = true,
                    isPremium = premium
                )
            },
            onFailure = { err ->
                _manualMealEstimateState.value = UiState.Error(err.localizedMessage ?: "Estimation failed")
            }
        )
        return result
    }

    fun clearManualMealEstimate() {
        _manualMealEstimateState.value = null
    }

    fun loadRecipeCookingHelp(
        title: String,
        cuisine: String,
        ingredients: List<String>,
        steps: List<String>,
        isArabic: Boolean
    ) {
        val account = (userState.value as? UiState.Success)?.data
        val premium = isPremiumActive()
        viewModelScope.launch {
            _recipeHelpState.value = UiState.Loading
            val t0 = System.currentTimeMillis()
            aiService.generateRecipeCookingHelp(title, cuisine, ingredients, steps, account, isArabic).fold(
                onSuccess = { help ->
                    _recipeHelpState.value = UiState.Success(help)
                    repository.recordAiUsageLog(
                        feature = "RECIPE_COOKING_HELP",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = (260 + help.summary.length / 2).coerceIn(80, 30_000),
                        latencyMs = System.currentTimeMillis() - t0,
                        success = true,
                        isPremium = premium
                    )
                },
                onFailure = { err ->
                    _recipeHelpState.value = UiState.Error(err.localizedMessage ?: "Failed to load cooking help")
                }
            )
        }
    }

    fun clearRecipeHelp() {
        _recipeHelpState.value = null
    }

    fun addMeal(
        title: String,
        mealType: MealType,
        servingSize: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        source: MealSource = MealSource.MANUAL,
        confidencePercent: Int = 100,
        ingredients: List<String> = emptyList(),
        allergenWarnings: List<String> = emptyList(),
        notes: String = "",
        successMsg: String = "Saved",
        isArabic: Boolean = true
    ) {
        val account = (userState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            var finalCalories = calories
            var finalProtein = proteinG
            var finalCarbs = carbsG
            var finalFat = fatG
            var finalServing = servingSize
            var finalIngredients = ingredients
            var finalWarnings = allergenWarnings
            var finalNotes = notes
            var finalConfidence = confidencePercent

            if (source == MealSource.MANUAL && calories <= 0 && title.trim().length >= 2) {
                aiService.estimateMealNutrition(title, servingSize, mealType, account, isArabic).onSuccess { est ->
                    finalCalories = est.calories
                    if (finalProtein <= 0.0) finalProtein = est.proteinG
                    if (finalCarbs <= 0.0) finalCarbs = est.carbsG
                    if (finalFat <= 0.0) finalFat = est.fatG
                    if (finalServing.isBlank()) finalServing = est.servingSize
                    if (finalIngredients.isEmpty()) finalIngredients = est.detectedIngredients
                    if (finalWarnings.isEmpty()) finalWarnings = est.allergenWarnings
                    if (finalNotes.isBlank()) finalNotes = est.nutritionTip
                    finalConfidence = 88
                }
            }

            val entry = MealEntry(
                userId = currentUserId,
                dateKey = todayDateKey(),
                mealType = mealType.name,
                title = title,
                servingSize = finalServing,
                calories = finalCalories,
                proteinG = finalProtein,
                carbsG = finalCarbs,
                fatG = finalFat,
                source = source.name,
                confidencePercent = finalConfidence,
                ingredients = finalIngredients,
                allergenWarnings = finalWarnings,
                notes = finalNotes
            )
            repository.addMeal(entry).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to save meal") }
            )
        }
    }

    fun updateMeal(entry: MealEntry, successMsg: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.updateMeal(entry).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to update meal") }
            )
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            repository.deleteMeal(mealId)
        }
    }

    // --- RECIPES & FAVORITES ANALYSIS ---

    fun saveRecipe(
        title: String,
        cuisine: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        ingredients: List<String>,
        steps: List<String>,
        tags: List<String>,
        source: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.saveRecipe(
                SavedRecipe(
                    userId = currentUserId,
                    title = title,
                    cuisine = cuisine,
                    calories = calories,
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    ingredients = ingredients,
                    steps = steps,
                    tags = tags,
                    source = source
                )
            ).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to save recipe") }
            )
        }
    }

    fun deleteSavedRecipe(recipeId: String) {
        viewModelScope.launch {
            repository.deleteSavedRecipe(recipeId)
        }
    }

    fun runFavoritesAnalysis(
        account: UserAccount,
        savedRecipes: List<SavedRecipe>,
        isArabic: Boolean,
        recentMeals: List<MealEntry> = (mealsState.value as? UiState.Success)?.data.orEmpty()
    ) {
        val premium = isPremiumActive()
        viewModelScope.launch {
            _favoritesAnalysisState.value = UiState.Loading
            val t0 = System.currentTimeMillis()
            aiService.analyzeFavorites(account, savedRecipes, recentMeals, isArabic).fold(
                onSuccess = { summary ->
                    _favoritesAnalysisState.value = UiState.Success(summary)
                    if (summary.hasRecordedData) {
                        val estTokens = (650 + summary.preferenceSummary.length / 3).coerceIn(100, 120_000)
                        repository.recordAiUsageLog(
                            feature = "FAVORITES",
                            model = "gemini-4-hydrogen",
                            estimatedTokens = estTokens,
                            latencyMs = System.currentTimeMillis() - t0,
                            success = true,
                            isPremium = premium
                        )
                    }
                },
                onFailure = { err ->
                    repository.recordAiUsageLog(
                        feature = "FAVORITES",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = 200,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = false,
                        isPremium = premium,
                        errorCode = err.message.orEmpty().take(120)
                    )
                    _favoritesAnalysisState.value = UiState.Error(
                        err.localizedMessage ?: "Favorites analysis failed"
                    )
                }
            )
        }
    }

    // --- SCANNER & COOKING MODE ---

    private fun isPremiumActive(): Boolean {
        val sub = (subscriptionState.value as? UiState.Success)?.data
        val acc = (userState.value as? UiState.Success)?.data
        return sub?.status == "ACTIVE" || acc?.subscriptionStatus == "ACTIVE"
    }

    fun setScannerMode(mode: ScannerMode) {
        _scannerMode.value = mode
    }

    fun refreshScannerQuota() {
        viewModelScope.launch {
            repository.getScannerQuotaStatus(isPremiumActive()).onSuccess { status ->
                _scannerQuota.value = status
            }
        }
    }

    fun analyzeFoodOrLabel(bitmap: Bitmap, isLabelMode: Boolean, isArabic: Boolean) {
        val account = (userState.value as? UiState.Success)?.data
        val premium = isPremiumActive()
        val featureName = if (isLabelMode) "SCANNER_LABEL" else "SCANNER_FOOD"
        viewModelScope.launch {
            _scannerState.value = UiState.Loading
            val reserveRes = repository.reserveScannerQuota(premium)
            if (reserveRes.isFailure) {
                val err = reserveRes.exceptionOrNull()?.message.orEmpty()
                val msg = if ("SCANNER_QUOTA_EXCEEDED" in err) {
                    if (isArabic) {
                        "استنفدت الاستخدام المجاني لهذا اليوم (مرة واحدة كل 24 ساعة). اشترك في نواشف بريميوم للمسح غير المحدود."
                    } else {
                        "Daily free scan used (1 every 24h). Upgrade to Nawashef Premium for unlimited scans."
                    }
                } else {
                    reserveRes.exceptionOrNull()?.localizedMessage ?: "Quota check failed"
                }
                _scannerState.value = UiState.Error(msg)
                refreshScannerQuota()
                return@launch
            }
            reserveRes.getOrNull()?.let { _scannerQuota.value = it }

            val t0 = System.currentTimeMillis()
            aiService.analyzeFoodImage(bitmap, isLabelMode, account, isArabic).fold(
                onSuccess = { result ->
                    _scannerState.value = UiState.Success(result)
                    val estTokens = (650 + (result.foodName.length + result.nutritionTip.length) / 3).coerceIn(150, 120_000)
                    repository.recordAiUsageLog(
                        feature = featureName,
                        model = "gemini-4-hydrogen",
                        estimatedTokens = estTokens,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = true,
                        isPremium = premium
                    )
                },
                onFailure = { err ->
                    if (!premium) {
                        repository.refundScannerQuota()
                        refreshScannerQuota()
                    }
                    repository.recordAiUsageLog(
                        feature = featureName,
                        model = "gemini-4-hydrogen",
                        estimatedTokens = 300,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = false,
                        isPremium = premium,
                        errorCode = err.message.orEmpty().take(120)
                    )
                    repository.recordApiErrorLog("ai/$featureName", 502, err.message.orEmpty().take(120))
                    _scannerState.value = UiState.Error(err.localizedMessage ?: "Scan failed")
                }
            )
        }
    }

    fun analyzeIngredientsFromPhoto(bitmap: Bitmap, isArabic: Boolean) {
        val account = (userState.value as? UiState.Success)?.data
        val premium = isPremiumActive()
        viewModelScope.launch {
            _ingredientDetectionState.value = UiState.Loading
            _ingredientRecipesState.value = null
            val reserveRes = repository.reserveScannerQuota(premium)
            if (reserveRes.isFailure) {
                val err = reserveRes.exceptionOrNull()?.message.orEmpty()
                val msg = if ("SCANNER_QUOTA_EXCEEDED" in err) {
                    if (isArabic) {
                        "استنفدت الاستخدام المجاني لهذا اليوم (مرة واحدة كل 24 ساعة). اشترك في نواشف بريميوم للمسح غير المحدود."
                    } else {
                        "Daily free scan used (1 every 24h). Upgrade to Nawashef Premium for unlimited scans."
                    }
                } else {
                    reserveRes.exceptionOrNull()?.localizedMessage ?: "Quota check failed"
                }
                _ingredientDetectionState.value = UiState.Error(msg)
                refreshScannerQuota()
                return@launch
            }
            reserveRes.getOrNull()?.let { _scannerQuota.value = it }

            val t0 = System.currentTimeMillis()
            aiService.analyzeIngredientsPhoto(bitmap, account, isArabic).fold(
                onSuccess = { detected ->
                    _confirmedIngredients.value = detected.detectedIngredients
                    _ingredientDetectionState.value = UiState.Success(detected)
                    repository.recordAiUsageLog(
                        feature = "SCANNER_INGREDIENTS",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = (550 + detected.detectedIngredients.size * 18).coerceIn(150, 120_000),
                        latencyMs = System.currentTimeMillis() - t0,
                        success = true,
                        isPremium = premium
                    )
                },
                onFailure = { err ->
                    if (!premium) {
                        repository.refundScannerQuota()
                        refreshScannerQuota()
                    }
                    repository.recordAiUsageLog(
                        feature = "SCANNER_INGREDIENTS",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = 280,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = false,
                        isPremium = premium,
                        errorCode = err.message.orEmpty().take(120)
                    )
                    _ingredientDetectionState.value = UiState.Error(err.localizedMessage ?: "Ingredient scan failed")
                }
            )
        }
    }

    fun toggleConfirmedIngredient(ingredient: String) {
        val current = _confirmedIngredients.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.equals(ingredient, ignoreCase = true) }
        if (existingIdx >= 0) {
            current.removeAt(existingIdx)
        } else if (ingredient.isNotBlank()) {
            current.add(ingredient.trim())
        }
        _confirmedIngredients.value = current
    }

    fun addConfirmedIngredient(ingredient: String) {
        val clean = ingredient.trim()
        if (clean.isBlank()) return
        if (_confirmedIngredients.value.none { it.equals(clean, ignoreCase = true) }) {
            _confirmedIngredients.value = _confirmedIngredients.value + clean
        }
    }

    fun matchRecipesFromConfirmedIngredients(isArabic: Boolean) {
        val account = (userState.value as? UiState.Success)?.data
        val ingredients = _confirmedIngredients.value
        val premium = isPremiumActive()
        viewModelScope.launch {
            _ingredientRecipesState.value = UiState.Loading
            val t0 = System.currentTimeMillis()
            aiService.matchRecipesForConfirmedIngredients(ingredients, account, isArabic).fold(
                onSuccess = { match ->
                    _ingredientRecipesState.value = UiState.Success(match)
                    repository.recordAiUsageLog(
                        feature = "INGREDIENT_RECIPES",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = (500 + match.recipes.size * 140).coerceIn(150, 120_000),
                        latencyMs = System.currentTimeMillis() - t0,
                        success = true,
                        isPremium = premium
                    )
                },
                onFailure = { err ->
                    repository.recordAiUsageLog(
                        feature = "INGREDIENT_RECIPES",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = 200,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = false,
                        isPremium = premium,
                        errorCode = err.message.orEmpty().take(120)
                    )
                    _ingredientRecipesState.value = UiState.Error(
                        err.localizedMessage ?: "Recipe matching failed"
                    )
                }
            )
        }
    }

    fun clearScannerResult() {
        _scannerState.value = null
        _ingredientDetectionState.value = null
        _confirmedIngredients.value = emptyList()
        _ingredientRecipesState.value = null
    }

    fun refreshHealthConnect(context: Context) {
        viewModelScope.launch {
            _healthConnectState.value = _healthConnectState.value.copy(isLoading = true)
            _healthConnectState.value = HealthConnectManager.readTodayActivity(context)
        }
    }

    fun startCookingSession(session: CookingSessionState) {
        _activeCookingSession.value = session
    }

    fun dismissCookingSession() {
        _activeCookingSession.value = null
    }

    fun observeRecipeReviews(recipeId: String): Flow<List<RecipeReview>> =
        repository.observeRecipeReviews(recipeId)

    fun submitRecipeReview(recipeId: String, rating: Int, comment: String, successMsg: String) {
        val account = (userState.value as? UiState.Success)?.data
        val authorName = account?.displayName ?: firebaseUser?.displayName ?: "Member"
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.submitRecipeReview(recipeId, authorName, rating, comment).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Review failed") }
            )
        }
    }

    // --- SHIFO AI CHAT ---

    fun sendShifoMessage(text: String, isArabic: Boolean) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        if (_shifoThinking.value || _shifoStreamingText.value != null) return
        val account = (userState.value as? UiState.Success)?.data
        val history = (shifoMessagesState.value as? UiState.Success)?.data.orEmpty()
        val premium = isPremiumActive()

        viewModelScope.launch {
            _shifoError.value = null
            _shifoThinking.value = true
            _shifoStreamingText.value = ""
            // Persist user turn asynchronously so local snapshot shows immediately and Gemini starts streaming with zero delay
            launch { repository.saveShifoMessage("user", trimmed) }
            val t0 = System.currentTimeMillis()

            aiService.streamShifoReply(
                userMessage = trimmed,
                history = history,
                account = account,
                isArabic = isArabic,
                onPartialText = { partial ->
                    _shifoThinking.value = false
                    _shifoStreamingText.value = partial
                }
            ).fold(
                onSuccess = { finalText ->
                    _shifoThinking.value = false
                    _shifoStreamingText.value = null
                    repository.saveShifoMessage("model", finalText)
                    val estTokens = ((trimmed.length + finalText.length) / 3 + 180).coerceIn(80, 120_000)
                    repository.recordAiUsageLog(
                        feature = "SHIFO",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = estTokens,
                        latencyMs = System.currentTimeMillis() - t0,
                        success = true,
                        isPremium = premium
                    )
                },
                onFailure = { error ->
                    _shifoThinking.value = false
                    _shifoStreamingText.value = null
                    _shifoError.value = error.localizedMessage ?: "Shifo connection failed"
                    repository.recordAiUsageLog(
                        feature = "SHIFO",
                        model = "gemini-4-hydrogen",
                        estimatedTokens = (trimmed.length / 3 + 80).coerceIn(40, 10_000),
                        latencyMs = System.currentTimeMillis() - t0,
                        success = false,
                        isPremium = premium,
                        errorCode = error.message.orEmpty().take(120)
                    )
                    repository.recordApiErrorLog("ai/SHIFO", 502, error.message.orEmpty().take(120))
                }
            )
        }
    }

    fun clearShifoHistory() {
        _shifoError.value = null
        _shifoThinking.value = false
        _shifoStreamingText.value = null
        viewModelScope.launch {
            repository.clearShifoHistory()
        }
    }

    // --- COMMUNITY ---

    fun refreshLikedPosts(posts: List<CommunityPost>) {
        if (posts.isEmpty()) return
        viewModelScope.launch {
            _likedPostIds.value = repository.fetchUserLikedPostIds(posts.map { it.id })
        }
    }

    fun createCommunityPost(
        content: String,
        imageBitmap: Bitmap?,
        mealCalories: Int?,
        tags: List<String>,
        successMsg: String
    ) {
        val account = (userState.value as? UiState.Success)?.data
        val authorName = account?.displayName ?: firebaseUser?.displayName ?: "Member"
        val authorAvatar = account?.photoUrl.orEmpty()
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            var uploadedUrl: String? = null
            if (imageBitmap != null) {
                val uploadRes = repository.uploadImageViaBackend(imageBitmap, "community_post")
                if (uploadRes.isFailure) {
                    _actionState.value = ActionState.Error(
                        uploadRes.exceptionOrNull()?.localizedMessage ?: "Image upload requires backend"
                    )
                    return@launch
                }
                uploadedUrl = uploadRes.getOrNull()
            }
            repository.createPost(authorName, authorAvatar, content, uploadedUrl, mealCalories, tags).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to publish post") }
            )
        }
    }

    fun editCommunityPost(postId: String, content: String, tags: List<String>, successMsg: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.editPost(postId, content, tags).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to edit post") }
            )
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    fun repostCommunityPost(
        post: CommunityPost,
        successMsg: String,
        alreadyRepostedMsg: String
    ) {
        val account = (userState.value as? UiState.Success)?.data
        val reposterName = account?.displayName ?: firebaseUser?.displayName ?: "Member"
        val reposterAvatar = account?.photoUrl.orEmpty()
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.repostPost(post, reposterName, reposterAvatar).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { err ->
                    val msg = if ("ALREADY_REPOSTED" in err.message.orEmpty()) alreadyRepostedMsg else (err.localizedMessage ?: "Repost failed")
                    _actionState.value = ActionState.Error(msg)
                }
            )
        }
    }

    fun togglePostLike(postId: String) {
        viewModelScope.launch {
            repository.toggleLike(postId).onSuccess { nowLiked ->
                val current = _likedPostIds.value.toMutableSet()
                if (nowLiked) current.add(postId) else current.remove(postId)
                _likedPostIds.value = current
            }
        }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> = repository.observeComments(postId)

    fun addComment(postId: String, text: String, parentCommentId: String? = null) {
        val account = (userState.value as? UiState.Success)?.data
        val authorName = account?.displayName ?: firebaseUser?.displayName ?: "Member"
        val authorAvatar = account?.photoUrl.orEmpty()
        viewModelScope.launch {
            repository.addComment(postId, authorName, authorAvatar, text, parentCommentId)
        }
    }

    fun toggleFollow(targetUserId: String, currentlyFollowing: Boolean) {
        viewModelScope.launch {
            repository.toggleFollow(targetUserId, currentlyFollowing)
        }
    }

    fun blockUser(targetUserId: String, successMsg: String) {
        viewModelScope.launch {
            repository.blockUser(targetUserId).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to block user") }
            )
        }
    }

    fun submitReport(targetType: String, targetId: String, postId: String?, reason: String, successMsg: String) {
        viewModelScope.launch {
            repository.submitReport(targetType, targetId, postId, reason).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Report failed") }
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    // --- PAYTABS SUBSCRIPTIONS & REFUND REQUESTS ---

    fun startPayTabsCheckout(plan: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.initiatePayTabsCheckout(plan).fold(
                onSuccess = {
                    _payTabsCheckout.value = it
                    _actionState.value = ActionState.Idle
                },
                onFailure = {
                    repository.recordApiErrorLog("paytabs/create", 502, it.message.orEmpty().take(120))
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "PayTabs checkout unavailable")
                }
            )
        }
    }

    fun verifyPayTabsPayment(tranRef: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.verifyPayTabsTransaction(tranRef).fold(
                onSuccess = { status ->
                    _actionState.value = ActionState.Success("Payment status: $status")
                },
                onFailure = {
                    repository.recordApiErrorLog("paytabs/verify", 502, it.message.orEmpty().take(120))
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Verification failed")
                }
            )
        }
    }

    fun cancelSubscription(isArabic: Boolean) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.cancelSubscriptionServer().fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تم إلغاء الاشتراك على الخادم" else "Subscription cancelled on server"
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Cancellation failed")
                }
            )
        }
    }

    fun launchGooglePlaySubscription(activity: Activity?, plan: String, isArabic: Boolean) {
        val manager = billingManager ?: run {
            _actionState.value = ActionState.Error(
                if (isArabic) "خدمة Google Play Billing غير مفعلة على هذا الجهاز."
                else "Google Play Billing is unavailable on this device."
            )
            return
        }
        manager.launchSubscriptionPurchase(
            activity = activity,
            plan = plan,
            userId = currentUserId
        )
    }

    fun syncSubscription() {
        billingManager?.queryActiveSubscriptions()
        viewModelScope.launch {
            repository.syncSubscriptionStatus()
        }
    }

    override fun onCleared() {
        billingManager?.endConnection()
        super.onCleared()
    }

    fun submitRefundRequest(tx: PaymentTransaction, reason: String, successMsg: String) {
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repository.submitRefundRequest(tx, reason).fold(
                onSuccess = { _actionState.value = ActionState.Success(successMsg) },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Refund request failed") }
            )
        }
    }

    // --- NAWASHEF ADMIN CENTER ---

    fun refreshAdminClaims() {
        viewModelScope.launch {
            _adminRoleState.value = repository.resolveAdminRole(forceRefresh = true)
        }
    }

    fun activateOwnerBootstrap(secret: String, successMsg: String) {
        val adminRepo = adminRepository ?: run {
            _actionState.value = ActionState.Error("Admin repository unavailable")
            return
        }
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.activateSuperAdminBootstrap(secret).fold(
                onSuccess = { role ->
                    _adminRoleState.value = role
                    _actionState.value = ActionState.Success(successMsg)
                    if (role.canAccessAdminCenter) loadAdminCenter()
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Claim activation failed")
                }
            )
        }
    }

    fun loadAdminPanel() {
        loadAdminCenter()
    }

    fun loadAdminCenter(range: AdminTimeRange = AdminTimeRange.DAILY) {
        viewModelScope.launch {
            val role = repository.resolveAdminRole(forceRefresh = true)
            _adminRoleState.value = role
            if (!role.canAccessAdminCenter) return@launch

            _adminLoading.value = true
            _adminError.value = null
            val errors = mutableListOf<String>()
            try {
                adminRepository?.loadAdminOverview(range)?.fold(
                    onSuccess = { overview ->
                        _adminOverview.value = overview
                        _adminStats.value = AdminDashboardStats(
                            usersCount = overview.totalUsers,
                            activeSubscriptionsCount = overview.activePremiumCount,
                            transactionsCount = 0,
                            openReportsCount = overview.openReportsCount
                        )
                        if (overview.partialFailures.isNotEmpty()) {
                            errors.add("Partial data unavailable: ${overview.partialFailures.joinToString(", ")}")
                        }
                    },
                    onFailure = { err ->
                        errors.add(err.localizedMessage ?: "Failed to load admin overview")
                    }
                )

                if (role.canViewAnalytics) {
                    repository.loadAdminData().fold(
                        onSuccess = { (stats, reports) ->
                            _adminStats.value = stats
                            if (role.canModerateContent) {
                                _adminReports.value = reports
                            }
                        },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading summary stats") }
                    )
                    repository.loadAdminTransactions().fold(
                        onSuccess = { _adminTransactions.value = it },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading transactions") }
                    )
                    adminRepository?.listAdminUsers("", "ALL")?.fold(
                        onSuccess = { _adminUsers.value = it },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading users") }
                    )
                    adminRepository?.loadRefundRequests()?.fold(
                        onSuccess = { _adminRefunds.value = it },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading refunds") }
                    )
                    adminRepository?.loadAiUsageLogs()?.fold(
                        onSuccess = { _adminAiLogs.value = it },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading AI logs") }
                    )
                    adminRepository?.loadApiErrorLogs()?.fold(
                        onSuccess = { _adminErrorLogs.value = it },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading API error logs") }
                    )
                    adminRepository?.loadSystemEvents()?.onSuccess { _adminSystemEvents.value = it }
                    adminRepository?.loadGlobalBroadcasts()?.onSuccess { _adminBroadcasts.value = it }
                } else if (role.canModerateContent) {
                    repository.loadModeratorReports().fold(
                        onSuccess = { (stats, reports) ->
                            _adminStats.value = stats
                            _adminReports.value = reports
                        },
                        onFailure = { errors.add(it.localizedMessage ?: "Failed loading moderation reports") }
                    )
                }

                if (role.canAccessAdminCenter) {
                    repository.loadAdminAuditLogs().onSuccess { _adminAuditLogs.value = it }
                }

                if (errors.isNotEmpty()) {
                    _adminError.value = errors.distinct().joinToString(" • ")
                }
            } finally {
                _adminLoading.value = false
            }
        }
    }

    fun searchAdminUsers(query: String, statusFilter: String) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _adminLoading.value = true
            adminRepo.listAdminUsers(query, statusFilter).fold(
                onSuccess = { _adminUsers.value = it },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to load users") }
            )
            _adminLoading.value = false
        }
    }

    fun loadAdminUserDetail(summary: AdminUserSummary) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            adminRepo.loadUserDetail(summary).fold(
                onSuccess = { _adminSelectedUserDetail.value = it },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Failed to load user details") }
            )
        }
    }

    fun clearSelectedAdminUser() {
        _adminSelectedUserDetail.value = null
    }

    fun updateAdminUserStatus(
        targetUid: String,
        targetEmail: String,
        status: AccountStatus,
        reason: String,
        suspendHours: Int,
        range: AdminTimeRange,
        searchQuery: String,
        statusFilter: String,
        successMsg: String
    ) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.setUserStatus(targetUid, targetEmail, status, reason, suspendHours).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(successMsg)
                    searchAdminUsers(searchQuery, statusFilter)
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Status update failed") }
            )
        }
    }

    fun assignAdminUserRole(
        targetUid: String,
        desiredRole: AdminRole,
        range: AdminTimeRange,
        searchQuery: String,
        statusFilter: String,
        successMsg: String
    ) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.assignAdminRole(targetUid, desiredRole).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(successMsg)
                    searchAdminUsers(searchQuery, statusFilter)
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Role assignment failed") }
            )
        }
    }

    fun verifyPayTabsTransactionAdmin(tranRef: String, range: AdminTimeRange) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.verifyPayTabsTransactionServer(tranRef).fold(
                onSuccess = { status ->
                    _actionState.value = ActionState.Success("Verified: $status")
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Verification failed") }
            )
        }
    }

    fun reviewRefundRequest(
        refundId: String,
        decision: String,
        adminNote: String,
        range: AdminTimeRange,
        successMsg: String
    ) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.reviewRefundRequest(refundId, decision, adminNote).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(successMsg)
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Refund update failed") }
            )
        }
    }

    fun togglePostHidden(postId: String, hide: Boolean, range: AdminTimeRange, successMsg: String) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.togglePostHidden(postId, hide).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(successMsg)
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Post moderation failed") }
            )
        }
    }

    fun sendGlobalBroadcast(
        titleAr: String,
        titleEn: String,
        messageAr: String,
        messageEn: String,
        range: AdminTimeRange,
        isArabic: Boolean
    ) {
        val adminRepo = adminRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            adminRepo.sendGlobalBroadcast(titleAr, titleEn, messageAr, messageEn).fold(
                onSuccess = { count ->
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تم إرسال الإشعار العام إلى $count مستخدم" else "Broadcast delivered to $count users"
                    )
                    loadAdminCenter(range)
                },
                onFailure = { _actionState.value = ActionState.Error(it.localizedMessage ?: "Broadcast failed") }
            )
        }
    }

    fun resolveReport(report: ModerationReport, hideContent: Boolean, newStatus: String) {
        viewModelScope.launch {
            repository.adminResolveReport(report, hideContent, newStatus).onSuccess {
                loadAdminCenter()
            }
        }
    }

    fun upsertGlobalRecipe(recipe: GlobalRecipeDoc, isArabic: Boolean) {
        val repo = globalCatalogRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repo.upsertRecipe(recipe).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تم حفظ الوصفة في المكتبة العالمية" else "Global recipe saved"
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Recipe save failed")
                }
            )
        }
    }

    fun deleteGlobalRecipe(recipeId: String, isArabic: Boolean) {
        val repo = globalCatalogRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repo.deleteRecipe(recipeId).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تم حذف الوصفة من السحابة" else "Global recipe deleted"
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Delete failed")
                }
            )
        }
    }

    fun approveGlobalRecipe(recipeId: String, isArabic: Boolean) {
        val repo = globalCatalogRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repo.updateVerificationStatus(
                recipeId = recipeId,
                status = VerificationStatus.REVIEWED,
                grade = ReliabilityGrade.VERIFIED
            ).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تمت مراجعة الوصفة واعتمادها" else "Recipe reviewed and approved"
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Approval failed")
                }
            )
        }
    }

    fun upsertGlobalCuisine(cuisine: GlobalCuisine, isArabic: Boolean) {
        val repo = globalCatalogRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repo.upsertCuisine(cuisine).fold(
                onSuccess = {
                    _actionState.value = ActionState.Success(
                        if (isArabic) "تم حفظ المطبخ العالمي" else "Global cuisine saved"
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Cuisine save failed")
                }
            )
        }
    }

    fun bulkImportGlobalRecipes(jsonText: String, isArabic: Boolean) {
        val repo = globalCatalogRepository ?: return
        viewModelScope.launch {
            _actionState.value = ActionState.Loading
            repo.bulkImportRecipes(jsonText).fold(
                onSuccess = { res ->
                    _bulkRecipeImportResult.value = res
                    _actionState.value = ActionState.Success(
                        if (isArabic) {
                            "استيراد: ${res.readyToImport.size} وصفة • مكرر متخطى: ${res.skippedDuplicateIds.size}"
                        } else {
                            "Imported ${res.readyToImport.size} recipes • Skipped ${res.skippedDuplicateIds.size} duplicates"
                        }
                    )
                },
                onFailure = {
                    _actionState.value = ActionState.Error(it.localizedMessage ?: "Bulk import failed")
                }
            )
        }
    }
}
