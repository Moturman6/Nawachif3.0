package com.example.data.billing

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest

data class PlayPlanCatalogItem(
    val plan: String,
    val productId: String,
    val formattedPrice: String,
    val offerToken: String,
    val basePlanId: String = ""
)

data class PlayPurchaseEntitlement(
    val isActive: Boolean = false,
    val isPending: Boolean = false,
    val plan: String = "NONE",
    val productId: String = "",
    val purchaseToken: String = "",
    val orderId: String = "",
    val acknowledged: Boolean = false,
    val autoRenewing: Boolean = false
)

sealed interface PlayBillingUiEvent {
    data object Idle : PlayBillingUiEvent
    data object Launching : PlayBillingUiEvent
    data object PendingPurchase : PlayBillingUiEvent
    data class VerifiedPurchase(
        val plan: String,
        val productId: String,
        val purchaseToken: String,
        val orderId: String
    ) : PlayBillingUiEvent

    data object UserCancelled : PlayBillingUiEvent
    data class Error(val code: Int, val messageAr: String, val messageEn: String) : PlayBillingUiEvent
}

object NawashefPlayBillingCatalog {
    const val PRODUCT_MONTHLY = "nawashef_premium_monthly"
    const val PRODUCT_YEARLY = "nawashef_premium_yearly"
    const val PRODUCT_UNIFIED = "nawashef_premium"

    const val FALLBACK_PRICE_MONTHLY = "1.5 JD"
    const val FALLBACK_PRICE_YEARLY = "16 JD"

    fun resolvePlanFromProducts(products: List<String>): String {
        return when {
            products.any { it.contains("yearly", ignoreCase = true) || it == PRODUCT_YEARLY } -> "YEARLY"
            products.any { it.contains("monthly", ignoreCase = true) || it == PRODUCT_MONTHLY } -> "MONTHLY"
            else -> "MONTHLY"
        }
    }

    fun targetProductIdsForPlan(plan: String): List<String> {
        return if (plan.equals("YEARLY", ignoreCase = true)) {
            listOf(PRODUCT_YEARLY, PRODUCT_UNIFIED)
        } else {
            listOf(PRODUCT_MONTHLY, PRODUCT_UNIFIED)
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class NawashefBillingManager(
    context: Context,
    private val onVerifiedPurchaseToken: (suspend (purchaseToken: String, productId: String, plan: String, orderId: String) -> Unit)? = null
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isBillingConnected = MutableStateFlow(false)
    val isBillingConnected: StateFlow<Boolean> = _isBillingConnected.asStateFlow()

    private val _catalogByPlan = MutableStateFlow<Map<String, PlayPlanCatalogItem>>(emptyMap())
    val catalogByPlan: StateFlow<Map<String, PlayPlanCatalogItem>> = _catalogByPlan.asStateFlow()

    private val _entitlement = MutableStateFlow(PlayPurchaseEntitlement())
    val entitlement: StateFlow<PlayPurchaseEntitlement> = _entitlement.asStateFlow()

    private val _billingEvent = MutableStateFlow<PlayBillingUiEvent>(PlayBillingUiEvent.Idle)
    val billingEvent: StateFlow<PlayBillingUiEvent> = _billingEvent.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()
    private var requestedPlanInFlight: String? = null

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        handlePurchasesUpdate(billingResult, purchases)
    }

    private val billingClient: BillingClient? by lazy {
        try {
            val pendingParams = PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
            BillingClient.newBuilder(appContext)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases(pendingParams)
                .enableAutoServiceReconnection()
                .build()
        } catch (e: Throwable) {
            Log.w(TAG, "BillingClient initialization skipped or unavailable", e)
            null
        }
    }

    fun clearEvent() {
        _billingEvent.value = PlayBillingUiEvent.Idle
    }

    fun connectAndSync() {
        val client = billingClient ?: return
        if (client.isReady) {
            _isBillingConnected.value = true
            querySubscriptionProducts()
            queryActiveSubscriptions()
            return
        }
        try {
            client.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _isBillingConnected.value = true
                        querySubscriptionProducts()
                        queryActiveSubscriptions()
                    } else {
                        _isBillingConnected.value = false
                        Log.w(TAG, "Play Billing setup failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _isBillingConnected.value = false
                }
            })
        } catch (e: Throwable) {
            Log.w(TAG, "Play Billing startConnection failed", e)
            _isBillingConnected.value = false
        }
    }

    fun querySubscriptionProducts() {
        val client = billingClient ?: return
        if (!client.isReady) return

        val productList = listOf(
            NawashefPlayBillingCatalog.PRODUCT_MONTHLY,
            NawashefPlayBillingCatalog.PRODUCT_YEARLY,
            NawashefPlayBillingCatalog.PRODUCT_UNIFIED
        ).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        client.queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "queryProductDetails failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
                return@queryProductDetailsAsync
            }

            val updatedCatalog = mutableMapOf<String, PlayPlanCatalogItem>()
            for (details in queryProductDetailsResult.productDetailsList) {
                productDetailsById[details.productId] = details
                val offers = details.subscriptionOfferDetails.orEmpty()
                when (details.productId) {
                    NawashefPlayBillingCatalog.PRODUCT_MONTHLY -> {
                        val offer = offers.firstOrNull() ?: continue
                        val price = offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice
                            ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_MONTHLY
                        updatedCatalog["MONTHLY"] = PlayPlanCatalogItem(
                            plan = "MONTHLY",
                            productId = details.productId,
                            formattedPrice = price,
                            offerToken = offer.offerToken,
                            basePlanId = offer.basePlanId
                        )
                    }
                    NawashefPlayBillingCatalog.PRODUCT_YEARLY -> {
                        val offer = offers.firstOrNull() ?: continue
                        val price = offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice
                            ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_YEARLY
                        updatedCatalog["YEARLY"] = PlayPlanCatalogItem(
                            plan = "YEARLY",
                            productId = details.productId,
                            formattedPrice = price,
                            offerToken = offer.offerToken,
                            basePlanId = offer.basePlanId
                        )
                    }
                    NawashefPlayBillingCatalog.PRODUCT_UNIFIED -> {
                        offers.forEach { offer ->
                            val baseLower = offer.basePlanId.lowercase()
                            val price = offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice
                            if (baseLower.contains("year") || baseLower.contains("annual")) {
                                updatedCatalog.putIfAbsent(
                                    "YEARLY",
                                    PlayPlanCatalogItem(
                                        plan = "YEARLY",
                                        productId = details.productId,
                                        formattedPrice = price ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_YEARLY,
                                        offerToken = offer.offerToken,
                                        basePlanId = offer.basePlanId
                                    )
                                )
                            } else if (baseLower.contains("month")) {
                                updatedCatalog.putIfAbsent(
                                    "MONTHLY",
                                    PlayPlanCatalogItem(
                                        plan = "MONTHLY",
                                        productId = details.productId,
                                        formattedPrice = price ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_MONTHLY,
                                        offerToken = offer.offerToken,
                                        basePlanId = offer.basePlanId
                                    )
                                )
                            }
                        }
                    }
                }
            }
            _catalogByPlan.value = updatedCatalog
        }
    }

    fun queryActiveSubscriptions() {
        val client = billingClient ?: return
        if (!client.isReady) {
            connectAndSync()
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        client.queryPurchasesAsync(params) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchasedList(purchases, notifyEvent = false)
            }
        }
    }

    fun launchSubscriptionPurchase(
        activity: Activity?,
        plan: String,
        userId: String
    ) {
        val normalizedPlan = if (plan.equals("YEARLY", ignoreCase = true)) "YEARLY" else "MONTHLY"
        requestedPlanInFlight = normalizedPlan

        if (activity == null) {
            _billingEvent.value = PlayBillingUiEvent.Error(
                code = BillingClient.BillingResponseCode.DEVELOPER_ERROR,
                messageAr = "تعذر فتح نافذة Google Play من هذا السياق.",
                messageEn = "Unable to open Google Play Billing from this screen."
            )
            return
        }

        val client = billingClient
        if (client == null || !client.isReady) {
            connectAndSync()
            _billingEvent.value = PlayBillingUiEvent.Error(
                code = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
                messageAr = "خدمة Google Play Billing غير جاهزة حالياً. تأكد من توفر متجر Google Play على الجهاز ثم حاول مرة أخرى.",
                messageEn = "Google Play Billing is not connected yet. Ensure Google Play Store is available and try again."
            )
            return
        }

        val catalogEntry = _catalogByPlan.value[normalizedPlan]
        val productDetails = catalogEntry?.let { productDetailsById[it.productId] }
            ?: NawashefPlayBillingCatalog.targetProductIdsForPlan(normalizedPlan)
                .firstNotNullOfOrNull { productDetailsById[it] }

        val offerToken = catalogEntry?.offerToken
            ?: productDetails?.subscriptionOfferDetails?.firstOrNull()?.offerToken

        if (productDetails == null || offerToken.isNullOrBlank()) {
            querySubscriptionProducts()
            _billingEvent.value = PlayBillingUiEvent.Error(
                code = BillingClient.BillingResponseCode.ITEM_UNAVAILABLE,
                messageAr = "باقات الاشتراك (${catalogProductIdFor(normalizedPlan)}) غير متوفرة بعد في Google Play Console. يمكنك الدفع عبر PayTabs أو تفعيل المنتج في Play Console.",
                messageEn = "Subscription SKU (${catalogProductIdFor(normalizedPlan)}) is not published on Google Play Console yet. You can subscribe via PayTabs card checkout or publish the SKU."
            )
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .setOfferToken(offerToken)
            .build()

        val flowBuilder = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))

        if (userId.isNotBlank()) {
            flowBuilder.setObfuscatedAccountId(hashObfuscatedId(userId))
        }

        _billingEvent.value = PlayBillingUiEvent.Launching
        val result = client.launchBillingFlow(activity, flowBuilder.build())
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _billingEvent.value = PlayBillingUiEvent.Error(
                code = result.responseCode,
                messageAr = "تعذر بدء الدفع عبر Google Play (رمز ${result.responseCode}).",
                messageEn = "Could not start Google Play checkout (code ${result.responseCode}): ${result.debugMessage}"
            )
        }
    }

    private fun handlePurchasesUpdate(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) {
                    _billingEvent.value = PlayBillingUiEvent.Idle
                } else {
                    processPurchasedList(purchases, notifyEvent = true)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _billingEvent.value = PlayBillingUiEvent.UserCancelled
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActiveSubscriptions()
            }
            else -> {
                _billingEvent.value = PlayBillingUiEvent.Error(
                    code = billingResult.responseCode,
                    messageAr = "فشلت عملية Google Play (رمز ${billingResult.responseCode}).",
                    messageEn = "Google Play purchase failed (code ${billingResult.responseCode}): ${billingResult.debugMessage}"
                )
            }
        }
    }

    private fun processPurchasedList(purchases: List<Purchase>, notifyEvent: Boolean) {
        val purchased = purchases.firstOrNull { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        if (purchased != null) {
            val productId = purchased.products.firstOrNull().orEmpty()
            val plan = requestedPlanInFlight
                ?: NawashefPlayBillingCatalog.resolvePlanFromProducts(purchased.products)
            val orderId = purchased.orderId.orEmpty()

            _entitlement.value = PlayPurchaseEntitlement(
                isActive = true,
                isPending = false,
                plan = plan,
                productId = productId,
                purchaseToken = purchased.purchaseToken,
                orderId = orderId,
                acknowledged = purchased.isAcknowledged,
                autoRenewing = purchased.isAutoRenewing
            )

            if (!purchased.isAcknowledged) {
                acknowledgePurchase(purchased)
            }

            if (notifyEvent) {
                _billingEvent.value = PlayBillingUiEvent.VerifiedPurchase(
                    plan = plan,
                    productId = productId,
                    purchaseToken = purchased.purchaseToken,
                    orderId = orderId
                )
            }

            scope.launch {
                onVerifiedPurchaseToken?.invoke(purchased.purchaseToken, productId, plan, orderId)
            }
            return
        }

        val pending = purchases.firstOrNull { it.purchaseState == Purchase.PurchaseState.PENDING }
        if (pending != null) {
            val productId = pending.products.firstOrNull().orEmpty()
            val plan = requestedPlanInFlight
                ?: NawashefPlayBillingCatalog.resolvePlanFromProducts(pending.products)
            _entitlement.value = PlayPurchaseEntitlement(
                isActive = false,
                isPending = true,
                plan = plan,
                productId = productId,
                purchaseToken = pending.purchaseToken,
                orderId = pending.orderId.orEmpty(),
                acknowledged = false,
                autoRenewing = pending.isAutoRenewing
            )
            if (notifyEvent) {
                _billingEvent.value = PlayBillingUiEvent.PendingPurchase
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val client = billingClient ?: return
        if (!client.isReady || purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { billingResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _entitlement.value = _entitlement.value.copy(acknowledged = true)
            } else {
                Log.w(TAG, "acknowledgePurchase failed: ${billingResult.responseCode} ${billingResult.debugMessage}")
            }
        }
    }

    private fun catalogProductIdFor(plan: String): String =
        if (plan.equals("YEARLY", ignoreCase = true)) {
            NawashefPlayBillingCatalog.PRODUCT_YEARLY
        } else {
            NawashefPlayBillingCatalog.PRODUCT_MONTHLY
        }

    private fun hashObfuscatedId(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(64)
    }

    fun endConnection() {
        runCatching { billingClient?.endConnection() }
        _isBillingConnected.value = false
    }

    companion object {
        private const val TAG = "NawashefBillingManager"
    }
}
