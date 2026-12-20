package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AdminDashboardStats
import com.example.data.firebase.PayTabsCheckoutResponse
import com.example.data.model.AuditLog
import com.example.data.model.MealEntry
import com.example.data.model.MealType
import com.example.data.model.ModerationReport
import com.example.data.model.PaymentTransaction
import com.example.data.model.SavedRecipe
import com.example.data.model.SubscriptionRecord
import com.example.data.model.UserAccount
import com.example.ui.UiState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionBottomSheet(
    account: UserAccount?,
    subscription: SubscriptionRecord?,
    paymentTransactionsState: UiState<List<PaymentTransaction>>,
    payTabsCheckout: PayTabsCheckoutResponse?,
    isArabic: Boolean,
    onStartCheckout: (String) -> Unit,
    onVerifyPayment: (String) -> Unit,
    onCancelSubscription: () -> Unit,
    onClearCheckout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val glass = LocalGlassColors.current
    val activePlan = subscription?.plan ?: account?.subscriptionPlan ?: "NONE"
    val status = subscription?.status ?: account?.subscriptionStatus ?: "FREE"
    val expiryText = remember(subscription?.expiresAt) {
        subscription?.expiresAt?.toDate()?.let {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
        }
    }
    var showCancelConfirm by remember { mutableStateOf(false) }
    val txList = (paymentTransactionsState as? UiState.Success)?.data.orEmpty()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldPremium)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "الاشتراك المميز • Google Play & PayTabs" else "Premium • Google Play & PayTabs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isArabic) "الحالة الحالية: $status ($activePlan)" else "Current Status: $status ($activePlan)",
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.accent,
                    fontWeight = FontWeight.Bold
                )
                if (!expiryText.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) "تاريخ الانتهاء: $expiryText" else "Expires on: $expiryText",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isArabic) {
                        "يتم الدفع والتحقق من المعاملة بالدينار الأردني (JOD) عبر خادم PayTabs الموثوق، ولا يتم تفعيل الاشتراك إلا بعد تأكيد الدفع الحقيقي."
                    } else {
                        "Payments in JOD are created & verified server-side via PayTabs. Subscriptions activate only upon confirmed payment."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
                if (status == "ACTIVE") {
                    Spacer(Modifier.height(10.dp))
                    GlassOutlinedButton(
                        text = if (isArabic) "إلغاء الاشتراك" else "Cancel Subscription",
                        icon = Icons.Rounded.Cancel,
                        onClick = { showCancelConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    elevated = true,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(if (isArabic) "الشهري" else "Monthly", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("1.5 JOD", style = MaterialTheme.typography.headlineMedium, color = glass.accent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isArabic) "• جميع ميزات الذكاء الاصطناعي\n• شارة التوثيق المميزة" else "• Full AI & Scanner\n• Verified badge",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    GlassActionButton(
                        text = if (isArabic) "اشترك الآن" else "Subscribe",
                        onClick = { onStartCheckout("MONTHLY") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(if (isArabic) "السنوي" else "Yearly", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("16 JOD", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (isArabic) "• وفر أكثر سنوياً\n• أولوية شيفو والتقارير" else "• Best annual value\n• Priority Shifo & reports",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    GlassActionButton(
                        text = if (isArabic) "اشترك الآن" else "Subscribe",
                        containerColor = SuccessGreen,
                        onClick = { onStartCheckout("YEARLY") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (payTabsCheckout != null) {
                GlassCard(selectedGlow = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "مرجع المعاملة: ${payTabsCheckout.tranRef}" else "Ref: ${payTabsCheckout.tranRef}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionButton(
                            text = if (isArabic) "فتح بوابة PayTabs" else "Open PayTabs",
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(payTabsCheckout.redirectUrl))
                                    context.startActivity(intent)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GlassOutlinedButton(
                            text = if (isArabic) "تحقق من الدفع" else "Verify",
                            onClick = {
                                onVerifyPayment(payTabsCheckout.tranRef)
                                onClearCheckout()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Payment History Section
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = glass.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "سجل المدفوعات (${txList.size})" else "Payment History (${txList.size})",
                        style = MaterialTheme.typography.titleMedium,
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
                    txList.take(10).forEach { tx ->
                        val date = tx.createdAt?.toDate()?.let {
                            SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(it)
                        } ?: ""
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = "${tx.plan} • ${tx.amountJod} ${tx.currency} • ${tx.status}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${tx.paytabsTranRef.ifBlank { tx.id }} ${if (date.isNotBlank()) "• $date" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text(if (isArabic) "تأكيد إلغاء الاشتراك" else "Cancel Subscription?") },
            text = {
                Text(
                    if (isArabic) {
                        "هل أنت متأكد من إلغاء الاشتراك المميز؟ سيتم إرسال الطلب إلى الخادم فوراً."
                    } else {
                        "Are you sure you want to cancel your active subscription on the server?"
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedRecipesBottomSheet(
    recipes: List<SavedRecipe>,
    isArabic: Boolean,
    onLogRecipeAsMeal: (SavedRecipe) -> Unit,
    onDeleteRecipe: (String) -> Unit,
    onSelectRecipe: ((SavedRecipe) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = glass.accent)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "الوصفات المحفوظة (${recipes.size})" else "Saved Recipes (${recipes.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            if (recipes.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) {
                            "لا توجد وصفات محفوظة بعد. يمكنك حفظ أي وصفة من شيفو الذكي."
                        } else {
                            "No saved recipes yet. Save any recipe from Shifo AI."
                        },
                        color = glass.textSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recipes, key = { it.id }) { recipe ->
                        GlassCard(
                            onClick = if (onSelectRecipe != null) {
                                { onSelectRecipe(recipe) }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(recipe.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${recipe.calories} kcal • P ${recipe.proteinG.toInt()}g • C ${recipe.carbsG.toInt()}g • F ${recipe.fatG.toInt()}g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.accent
                                    )
                                }
                                Row {
                                    IconButton(onClick = { onLogRecipeAsMeal(recipe) }) {
                                        Icon(Icons.Rounded.Restaurant, contentDescription = "Log meal", tint = SuccessGreen)
                                    }
                                    IconButton(onClick = { onDeleteRecipe(recipe.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = glass.error)
                                    }
                                }
                            }
                            if (recipe.ingredients.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = recipe.ingredients.take(6).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealHistoryBottomSheet(
    meals: List<MealEntry>,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = glass.accent)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "سجل الوجبات (${meals.size})" else "Meal History (${meals.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            if (meals.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isArabic) "لم تسجل أي وجبة بعد." else "No meals recorded yet.",
                        color = glass.textSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(meals.take(50), key = { it.id }) { meal ->
                        val typeLabel = MealType.fromRaw(meal.mealType).let {
                            if (isArabic) it.arLabel else it.enLabel
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Text(
                                text = "${meal.title} ($typeLabel)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${meal.dateKey} • ${meal.calories} kcal • P ${meal.proteinG.toInt()}g • C ${meal.carbsG.toInt()}g • F ${meal.fatG.toInt()}g",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalAndPrivacyBottomSheet(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    var selectedSection by remember { mutableStateOf(0) }
    val titles = if (isArabic) {
        listOf("الخصوصية", "الشروط", "الاشتراكات والاسترداد", "الذكاء الاصطناعي والبيانات الصحية")
    } else {
        listOf("Privacy", "Terms", "Billing & Refunds", "AI & Health Data")
    }

    val body = when (selectedSection) {
        0 -> if (isArabic) {
            "سياسة الخصوصية: نحفظ بيانات ملفك الغذائي وسجلات الوجبات والماء على قاعدة بيانات محمية بمصادقة Google وقواعد أمان صارمة. لا نعرض وزنك أو عمرك أو حساسيتك أو بريدك للمستخدمين الآخرين في المجتمع. يمكنك تنزيل بياناتك أو حذف حسابك نهائياً في أي وقت."
        } else {
            "Privacy Policy: Your profile, meal logs, and hydration data are secured via Google Authentication and strict user-isolated rules. Health metrics, allergies, and email are never exposed to community users. You may export or delete your account anytime."
        }
        1 -> if (isArabic) {
            "شروط الاستخدام: يوفر nawachif أدوات مساعدة للتغذية الصحية ولا يُعد بديلاً عن الاستشارة الطبية المتخصصة. يلتزم المستخدم بنشر محتوى مجتمعي لائق خالٍ من الإساءة أو التضليل الطبي."
        } else {
            "Terms of Use: nawachif provides nutritional guidance tools and does not replace professional medical advice. Community users must post respectful, non-harmful content."
        }
        2 -> if (isArabic) {
            "سياسة الاشتراكات والإلغاء والاسترداد: تتوفر الباقة الشهرية (1.5 JOD) والسنوية (16 JOD) عبر PayTabs. لا يتم تجديد أو تفعيل أي اشتراك دون معاملة موثقة من الخادم، ويمكنك إلغاء اشتراكك مباشرة من داخل التطبيق."
        } else {
            "Subscriptions & Refunds: Monthly (1.5 JOD) and Yearly (16 JOD) plans are processed in JOD via PayTabs with server-side verification. You can cancel your subscription directly inside the app."
        }
        else -> if (isArabic) {
            "استخدام الذكاء الاصطناعي والبيانات الصحية: عند تفعيل خيار مشاركة البيانات الصحية مع الذكاء الاصطناعي، تُستخدم الحساسية والهدف الغذائي لتخصيص ردود شيفو وتحليل الماسح والملصقات الغذائية فقط دون استخدامها في الإعلانات أو بيعها لأطراف ثالثة."
        } else {
            "AI & Health Disclosure: When enabled, your allergies and dietary goals personalize Shifo and Scanner conflict alerts only. Health data is never sold or used for advertising."
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isArabic) "الخصوصية والامتثال القانوني" else "Privacy & Legal Compliance",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                titles.forEachIndexed { index, label ->
                    GlassChip(
                        label = label,
                        selected = selectedSection == index,
                        onClick = { selectedSection = index }
                    )
                }
            }
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(body, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardSheet(
    isArabic: Boolean,
    stats: AdminDashboardStats?,
    reports: List<ModerationReport>,
    auditLogs: List<AuditLog>,
    transactions: List<PaymentTransaction>,
    onLoadData: () -> Unit,
    onResolveReport: (ModerationReport, Boolean, String) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) { onLoadData() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = PrimaryBlue)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "لوحة الإدارة والمراقبة" else "Admin & Moderation Console",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (stats != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AdminStatBox(if (isArabic) "المستخدمون" else "Users", stats.usersCount)
                    AdminStatBox(if (isArabic) "الاشتراكات" else "Subs", stats.activeSubscriptionsCount)
                    AdminStatBox(if (isArabic) "المعاملات" else "Txns", stats.transactionsCount)
                    AdminStatBox(if (isArabic) "بلاغات مفتوحة" else "Reports", stats.openReportsCount)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassChip(if (isArabic) "البلاغات" else "Reports", selectedTab == 0, onClick = { selectedTab = 0 })
                GlassChip(if (isArabic) "المعاملات" else "Transactions", selectedTab == 1, onClick = { selectedTab = 1 })
                GlassChip(if (isArabic) "سجل التدقيق" else "Audit Logs", selectedTab == 2, onClick = { selectedTab = 2 })
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> items(reports, key = { it.id }) { report ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Text(
                                text = "${report.targetType} • ${report.status}",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(report.reason, style = MaterialTheme.typography.bodyMedium)
                            if (report.status == "OPEN") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { onResolveReport(report, true, "RESOLVED") }) {
                                        Text(if (isArabic) "إخفاء وحل" else "Hide & Resolve", color = glass.error)
                                    }
                                    TextButton(onClick = { onResolveReport(report, false, "DISMISSED") }) {
                                        Text(if (isArabic) "رفض" else "Dismiss")
                                    }
                                }
                            }
                        }
                    }
                    1 -> items(transactions, key = { it.id }) { tx ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Text("${tx.plan} • ${tx.amountJod} ${tx.currency} • ${tx.status}", fontWeight = FontWeight.Bold)
                            Text("User: ${tx.userId}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                        }
                    }
                    else -> items(auditLogs, key = { it.id }) { log ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Text("${log.action} (${log.targetType})", fontWeight = FontWeight.Bold)
                            Text(log.details, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatBox(label: String, value: Int) {
    val glass = LocalGlassColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(glass.accentSoft.copy(alpha = 0.6f))
            .border(1.dp, glass.glassBorderBottom, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
    }
}

@Composable
fun ExportedDataDialog(
    jsonText: String,
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isArabic) "بياناتك المصدرة (JSON)" else "Exported User Data (JSON)") },
        text = {
            Text(
                text = jsonText.take(2500),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.verticalScroll(rememberScrollState())
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_TEXT, jsonText)
                    }
                    context.startActivity(Intent.createChooser(share, "Export Nawashef Data"))
                }
            ) {
                Text(if (isArabic) "مشاركة" else "Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isArabic) "إغلاق" else "Close")
            }
        }
    )
}
