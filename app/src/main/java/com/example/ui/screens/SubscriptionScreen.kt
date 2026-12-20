package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.billing.NawashefPlayBillingCatalog
import com.example.data.billing.PlayPlanCatalogItem
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.model.PaymentTransaction
import com.example.data.model.SubscriptionRecord
import com.example.data.model.UserAccount
import com.example.ui.ActionState
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.components.Soft3DGlassIconBadge
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    account: UserAccount?,
    subscription: SubscriptionRecord?,
    paymentTransactionsState: UiState<List<PaymentTransaction>>,
    payTabsCheckout: PayTabsCheckoutResponse?,
    playCatalogByPlan: Map<String, PlayPlanCatalogItem> = emptyMap(),
    actionState: ActionState = ActionState.Idle,
    isGuest: Boolean = false,
    applySafeInsets: Boolean = false,
    onRequestSignIn: () -> Unit = {},
    onLaunchPlayBilling: ((String) -> Unit)? = null,
    onStartCheckout: (String) -> Unit,
    onVerifyPayment: (String) -> Unit,
    onSyncSubscription: () -> Unit,
    onCancelSubscription: () -> Unit,
    onClearCheckout: () -> Unit,
    onRequestRefund: ((PaymentTransaction, String) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    val activePlan = subscription?.plan ?: account?.subscriptionPlan ?: "NONE"
    val status = subscription?.status ?: account?.subscriptionStatus ?: "FREE"
    val isActive = status == "ACTIVE"
    val expiryText = remember(subscription?.expiresAt) {
        subscription?.expiresAt?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
        }
    }
    val monthlyDisplayPrice = playCatalogByPlan["MONTHLY"]?.formattedPrice
        ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_MONTHLY
    val yearlyDisplayPrice = playCatalogByPlan["YEARLY"]?.formattedPrice
        ?: NawashefPlayBillingCatalog.FALLBACK_PRICE_YEARLY
    var selectedPlan by remember { mutableStateOf("YEARLY") }
    val txList = (paymentTransactionsState as? UiState.Success)?.data.orEmpty()
    var showCancelConfirm by remember { mutableStateOf(false) }
    var refundTargetTx by remember { mutableStateOf<PaymentTransaction?>(null) }
    var refundReasonInput by remember { mutableStateOf("") }

    fun triggerPreferredSubscribe(plan: String) {
        selectedPlan = plan
        if (onLaunchPlayBilling != null) {
            onLaunchPlayBilling(plan)
        } else if (isGuest) {
            onRequestSignIn()
        } else {
            onStartCheckout(plan)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Dedicated top-corner Skip header above the Subscriptions page
        if (onDismiss != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (applySafeInsets) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    color = glass.glassSurfaceElevated.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, glass.glassBorderTop),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("subscription_skip_top_btn")
                ) {
                    Text(
                        text = if (isArabic) "تخطي" else "Skip",
                        color = glass.textPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("subscription_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Luxury Glass Crown Hero Card
            item {
                GlassCard(
                    elevated = true,
                    selectedGlow = isActive,
                    cornerRadius = 28.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Soft3DGlassIconBadge(
                            icon = Icons.Rounded.WorkspacePremium,
                            accentColor = GoldPremium,
                            size = 68.dp,
                            iconSize = 34.dp,
                            cornerRadius = 22.dp,
                            contentDescription = "nawachif Premium"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isArabic) "استمتع بالمزايا الكاملة" else "Unlock Full Benefits",
                                style = MaterialTheme.typography.headlineSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            if (isActive) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified Premium",
                                    tint = SkyBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isGuest) {
                                if (isArabic) {
                                    "خطتك المخصصة جاهزة • فعّل نواشف بريميوم لمزايا ذكية لا محدودة"
                                } else {
                                    "Your tailored plan is ready • Upgrade for unlimited AI guidance"
                                }
                            } else if (isActive) {
                                if (isArabic) "اشتراكك مفعّل ($activePlan)" else "Active Plan: $activePlan"
                            } else if (status == "EXPIRED" || status == "CANCELLED") {
                                if (isArabic) {
                                    "حالة الاشتراك: $status — جدد الآن بالدينار الأردني"
                                } else {
                                    "Status: $status — Renew anytime in JOD"
                                }
                            } else {
                                if (isArabic) {
                                    "احصل على تجربة أفضل مع نواشف • الدفع الآمن بالدينار الأردني"
                                } else {
                                    "Upgrade for unlimited AI scanner, insights & verified badge"
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isActive) SuccessGreen else glass.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (!expiryText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = glass.accentSoft,
                                border = BorderStroke(1.dp, glass.accent.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = if (isArabic) "صالح حتى: $expiryText" else "Valid until: $expiryText",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Action Error / Success Status Feedback
            when (actionState) {
                is ActionState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = actionState.message,
                                color = glass.error,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                is ActionState.Success -> {
                    item {
                        GlassCard(selectedGlow = true, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = actionState.message,
                                color = SuccessGreen,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                else -> Unit
            }

            // 2. Interactive Side-by-Side JOD Plan Cards ("16 JD سنوياً • الأكثر شعبية" & "1.5 JD شهرياً")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val yearlySelected = selectedPlan == "YEARLY"
                        val monthlySelected = selectedPlan == "MONTHLY"
                        val yearlyScale by animateFloatAsState(
                            targetValue = if (yearlySelected) 1.02f else 0.985f,
                            animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                            label = "yearlyCardScale"
                        )
                        val monthlyScale by animateFloatAsState(
                            targetValue = if (monthlySelected) 1.02f else 0.985f,
                            animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                            label = "monthlyCardScale"
                        )

                        GlassCard(
                            elevated = true,
                            selectedGlow = yearlySelected,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .weight(1f)
                                .scale(yearlyScale)
                                .clickable { selectedPlan = "YEARLY" },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(NavyBlue)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "الأكثر شعبية" else "Most Popular",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isArabic) "سنوي • وفر أكثر" else "Yearly • Save More",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = yearlyDisplayPrice,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isArabic) "سنوياً (~1.33 JD/شهر)" else "per year (~1.33 JD/mo)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                GlassActionButton(
                                    text = if (isArabic) "اشترك سنوياً" else "Subscribe Yearly",
                                    containerColor = SuccessGreen,
                                    isLoading = actionState is ActionState.Loading && yearlySelected,
                                    onClick = { triggerPreferredSubscribe("YEARLY") },
                                    testTag = "subscribe_yearly_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        GlassCard(
                            elevated = true,
                            selectedGlow = monthlySelected,
                            cornerRadius = 24.dp,
                            modifier = Modifier
                                .weight(1f)
                                .scale(monthlyScale)
                                .clickable { selectedPlan = "MONTHLY" },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(glass.accentSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "مرن" else "Flexible",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isArabic) "شهري" else "Monthly",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = monthlyDisplayPrice,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = glass.accent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isArabic) "شهرياً (30 يوماً)" else "per month (30d)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                GlassActionButton(
                                    text = if (isArabic) "اشترك شهرياً" else "Subscribe Monthly",
                                    isLoading = actionState is ActionState.Loading && monthlySelected,
                                    onClick = { triggerPreferredSubscribe("MONTHLY") },
                                    testTag = "subscribe_monthly_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Highlighted 3D Glass Perks + Google Play / PayTabs / Continue Free CTAs
                    GlassCard(
                        elevated = true,
                        cornerRadius = 26.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val perks = if (isArabic) {
                                listOf(
                                    Triple(Icons.Rounded.QrCodeScanner, SkyBlue, "ماسح غذائي ذكي للأطباق والملصقات بدون حدود"),
                                    Triple(Icons.Rounded.RestaurantMenu, SuccessMint, "وصفات مخصصة لأهدافك مع تنبيهات الحساسية"),
                                    Triple(Icons.Rounded.AutoAwesome, PrimaryBlue, "أولوية شيفو الصوتي وتحليل التفضيلات المتقدم"),
                                    Triple(Icons.Rounded.Verified, GoldPremium, "شارة العضو الموثق في المجتمع والملف الشخصي")
                                )
                            } else {
                                listOf(
                                    Triple(Icons.Rounded.QrCodeScanner, SkyBlue, "Unlimited AI Food, Ingredients & Label Scanner"),
                                    Triple(Icons.Rounded.RestaurantMenu, SuccessMint, "Personalized recipes tailored to your goals & allergies"),
                                    Triple(Icons.Rounded.AutoAwesome, PrimaryBlue, "Priority Shifo AI Voice & deep preference insights"),
                                    Triple(Icons.Rounded.Verified, GoldPremium, "Verified Premium badge across profile & community")
                                )
                            }
                            perks.forEach { (icon, tint, label) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Soft3DGlassIconBadge(
                                        icon = icon,
                                        accentColor = tint,
                                        size = 40.dp,
                                        iconSize = 20.dp,
                                        cornerRadius = 13.dp
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(2.dp))
                            val priceSummary = if (selectedPlan == "YEARLY") {
                                if (isArabic) "$yearlyDisplayPrice سنوياً" else "$yearlyDisplayPrice/yr"
                            } else {
                                if (isArabic) "$monthlyDisplayPrice شهرياً" else "$monthlyDisplayPrice/mo"
                            }
                            GlassActionButton(
                                text = if (isArabic) {
                                    "اشترك عبر Google Play ($priceSummary)"
                                } else {
                                    "Subscribe with Google Play ($priceSummary)"
                                },
                                icon = Icons.Rounded.AutoAwesome,
                                containerColor = NavyBlue,
                                isLoading = actionState is ActionState.Loading,
                                onClick = { triggerPreferredSubscribe(selectedPlan) },
                                testTag = "subscribe_primary_cta",
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (!isGuest) {
                                GlassOutlinedButton(
                                    text = if (isArabic) "الدفع بالبطاقة عبر PayTabs (JOD)" else "Pay via PayTabs Card (JOD)",
                                    onClick = { onStartCheckout(selectedPlan) },
                                    testTag = "subscribe_paytabs_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (onDismiss != null) {
                                GlassOutlinedButton(
                                    text = if (isArabic) "الاستمرار مجاناً" else "Continue for Free",
                                    onClick = onDismiss,
                                    testTag = "subscription_continue_free_btn",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = if (isArabic) {
                                    "يتجدد الاشتراك تلقائياً عبر Google Play ويمكنك الإلغاء أو الإدارة في أي وقت من متجر Google Play."
                                } else {
                                    "Auto-renewing subscription via Google Play. Manage or cancel anytime in Google Play Store."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (!isGuest) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GlassOutlinedButton(
                                        text = if (isArabic) "استعادة / مزامنة" else "Restore / Sync",
                                        icon = Icons.Rounded.Refresh,
                                        onClick = onSyncSubscription,
                                        testTag = "subscription_restore_button",
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isActive) {
                                        GlassOutlinedButton(
                                            text = if (isArabic) "إدارة في Play" else "Manage Play",
                                            onClick = {
                                                runCatching {
                                                    val sku = if (activePlan == "YEARLY") {
                                                        NawashefPlayBillingCatalog.PRODUCT_YEARLY
                                                    } else {
                                                        NawashefPlayBillingCatalog.PRODUCT_MONTHLY
                                                    }
                                                    val playUrl = "https://play.google.com/store/account/subscriptions?sku=$sku&package=${context.packageName}"
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(playUrl)))
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        GlassOutlinedButton(
                                            text = if (isArabic) "إلغاء" else "Cancel",
                                            icon = Icons.Rounded.Cancel,
                                            onClick = { showCancelConfirm = true },
                                            testTag = "subscription_cancel_button",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        // 3. Pending PayTabs Checkout Banner
        if (payTabsCheckout != null) {
            item {
                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paytabs_pending_card")
                ) {
                    Text(
                        text = if (isArabic) "معاملة PayTabs قيد الانتظار" else "Pending PayTabs Checkout",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) "مرجع: ${payTabsCheckout.tranRef}" else "Ref: ${payTabsCheckout.tranRef}",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionButton(
                            text = if (isArabic) "إتمام الدفع" else "Pay Now",
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(payTabsCheckout.redirectUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GlassOutlinedButton(
                            text = if (isArabic) "تحقق الآن" else "Verify",
                            onClick = {
                                onVerifyPayment(payTabsCheckout.tranRef)
                                onClearCheckout()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. Free vs Nawashef Premium Comparison Table
        item {
            GlassCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth().testTag("subscription_comparison_card")
            ) {
                Text(
                    text = if (isArabic) "مقارنة المزايا: المجاني مقابل بريميوم" else "Free vs nawachif Premium",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                val features = if (isArabic) {
                    listOf(
                        Triple("تتبع السعرات والماء والوجبات", true, true),
                        Triple("اكتشاف الوصفات وتصنيفات الطعام", true, true),
                        Triple("الماسح الغذائي الذكي للأطباق والملصقات", true, true),
                        Triple("شارة العضو الموثق في المجتمع والملف", false, true),
                        Triple("أولوية شيفو الصوتي والتحليلات المتقدمة", false, true),
                        Triple("سجل فواتير PayTabs ودعم مميز", false, true)
                    )
                } else {
                    listOf(
                        Triple("Daily calorie, macro & hydration tracking", true, true),
                        Triple("Home Discovery catalog & goal filtering", true, true),
                        Triple("AI Food & Nutrition Label Scanner", true, true),
                        Triple("Verified Premium Member badge", false, true),
                        Triple("Priority Shifo Voice & deep favorites analysis", false, true),
                        Triple("Full PayTabs invoices & priority support", false, true)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) "الميزة" else "Feature",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (isArabic) "مجاني" else "Free",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textSecondary,
                            modifier = Modifier.width(56.dp)
                        )
                        Text(
                            text = "Premium",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(68.dp)
                        )
                    }
                    features.forEach { (label, inFree, inPro) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(glass.accentSoft.copy(alpha = 0.42f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (inFree) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (inFree) SuccessGreen else glass.textSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.width(56.dp).size(18.dp)
                            )
                            Icon(
                                imageVector = if (inPro) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (inPro) SkyBlue else glass.textSecondary,
                                modifier = Modifier.width(68.dp).size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Guest Sign-in Callout OR Authenticated Invoices History
        if (isGuest) {
            item {
                GlassCard(
                    selectedGlow = true,
                    cornerRadius = 26.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Soft3DGlassIconBadge(
                            icon = Icons.Rounded.Lock,
                            accentColor = glass.accent,
                            size = 42.dp,
                            iconSize = 20.dp,
                            cornerRadius = 14.dp
                        )
                        Text(
                            text = if (isArabic) {
                                "سجّل الدخول عبر Gmail لإتمام الاشتراك وتفعيل شارة nawachif Premium."
                            } else {
                                "Sign in with Gmail to subscribe and activate nawachif Premium."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassActionButton(
                        text = if (isArabic) "تسجيل الدخول عبر Gmail" else "Sign in with Gmail",
                        icon = Icons.Rounded.Lock,
                        onClick = onRequestSignIn,
                        testTag = "subscription_guest_signin_btn",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            item {
                GlassCard(
                    cornerRadius = 26.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Soft3DGlassIconBadge(
                            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                            accentColor = glass.accent,
                            size = 40.dp,
                            iconSize = 20.dp,
                            cornerRadius = 13.dp
                        )
                        Text(
                            text = if (isArabic) "سجل المدفوعات والفواتير (${txList.size})" else "Billing & Invoices (${txList.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (txList.isEmpty()) {
                        Text(
                            text = if (isArabic) "لا توجد معاملات مالية مسجلة حتى الآن." else "No payment transactions recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    } else {
                        txList.take(15).forEach { tx ->
                            val date = tx.createdAt?.toDate()?.let {
                                SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(it)
                            }.orEmpty()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(glass.accentSoft.copy(alpha = 0.35f))
                                    .border(1.dp, glass.glassBorderBottom, RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${tx.plan} • ${tx.amountJod} ${tx.currency} • ${tx.status}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = glass.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${tx.paytabsTranRef.ifBlank { tx.id }} ${if (date.isNotBlank()) "• $date" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textSecondary
                                        )
                                    }
                                    if (tx.status.equals("PAID", ignoreCase = true) && onRequestRefund != null) {
                                        TextButton(
                                            onClick = {
                                                refundReasonInput = ""
                                                refundTargetTx = tx
                                            },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("subscription_refund_btn_${tx.id.ifBlank { tx.paytabsTranRef }}")
                                        ) {
                                            Text(
                                                text = if (isArabic) "طلب استرداد" else "Request Refund",
                                                color = glass.accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
        }
    }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text(if (isArabic) "تأكيد إلغاء الاشتراك" else "Cancel Subscription?") },
            text = {
                Text(
                    if (isArabic) {
                        "سيتم إرسال طلب إلغاء اشتراكك المميز إلى الخادم فوراً."
                    } else {
                        "Your active nawachif Premium subscription will be cancelled server-side."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelConfirm = false
                        onCancelSubscription()
                    }
                ) {
                    Text(if (isArabic) "تأكيد الإلغاء" else "Confirm Cancel", color = glass.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text(if (isArabic) "تراجع" else "Keep")
                }
            }
        )
    }

    refundTargetTx?.let { targetTx ->
        ModalBottomSheet(
            onDismissRequest = { refundTargetTx = null },
            containerColor = glass.glassSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isArabic) "طلب استرداد دفعة" else "Request Payment Refund",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) {
                        "المعاملة: ${targetTx.paytabsTranRef.ifBlank { targetTx.id }} (${targetTx.amountJod} ${targetTx.currency})"
                    } else {
                        "Transaction: ${targetTx.paytabsTranRef.ifBlank { targetTx.id }} (${targetTx.amountJod} ${targetTx.currency})"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
                GlassTextField(
                    value = refundReasonInput,
                    onValueChange = { refundReasonInput = it },
                    label = if (isArabic) "سبب طلب الاسترداد" else "Refund Reason",
                    singleLine = false,
                    maxLines = 3,
                    testTag = "subscription_refund_reason_input",
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassOutlinedButton(
                        text = if (isArabic) "إلغاء" else "Cancel",
                        onClick = { refundTargetTx = null },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionButton(
                        text = if (isArabic) "إرسال الطلب" else "Submit Request",
                        enabled = refundReasonInput.isNotBlank(),
                        onClick = {
                            val reason = refundReasonInput.trim()
                            refundTargetTx = null
                            onRequestRefund?.invoke(targetTx, reason)
                        },
                        testTag = "subscription_refund_submit_button",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
