package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.data.firebase.AdminDashboardStats
import com.example.data.firebase.signOutUser
import com.example.data.model.AdminRole
import com.example.data.model.AppLanguage
import com.example.data.model.AuditLog
import com.example.data.model.ModerationReport
import com.example.data.model.PRIMARY_OWNER_EMAIL
import com.example.data.model.PaymentTransaction
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PureWhite

@Composable
fun SettingsScreen(
    account: UserAccount?,
    themeMode: ThemeMode,
    language: AppLanguage,
    reducedMotion: Boolean,
    isAdmin: Boolean,
    adminStats: AdminDashboardStats?,
    adminReports: List<ModerationReport>,
    adminAuditLogs: List<AuditLog>,
    adminTransactions: List<PaymentTransaction>,
    exportedJson: String?,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSaveProfile: (UserAccount) -> Unit,
    onOpenEditPreferences: () -> Unit,
    onOpenSubscriptionScreen: () -> Unit,
    onExportData: () -> Unit,
    onClearExport: () -> Unit,
    onDeleteAccount: () -> Unit,
    onLoadAdminPanel: () -> Unit,
    onResolveReport: (ModerationReport, Boolean, String) -> Unit,
    adminRole: AdminRole = if (isAdmin) AdminRole.ADMIN else AdminRole.MEMBER,
    onOpenAdminCenter: (() -> Unit)? = null,
    onRefreshAdminClaims: (() -> Unit)? = null,
    onActivateOwnerBootstrap: ((String) -> Unit)? = null
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showPrivacyControls by remember { mutableStateOf(false) }
    var showAppearanceControls by remember { mutableStateOf(false) }
    var showLegalSheet by remember { mutableStateOf(false) }
    var showAdminSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBootstrapDialog by remember { mutableStateOf(false) }
    var bootstrapSecretInput by remember { mutableStateOf("") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (account != null) {
            onSaveProfile(account.copy(notificationsEnabled = granted))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mockup #6 grouped glass settings rows
        item {
            GlassCard(
                elevated = true,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SettingsRowItem(
                    icon = Icons.Rounded.Person,
                    title = if (isArabic) "الحساب" else "Account",
                    subtitle = account?.email ?: if (isArabic) "تعديل الاسم والبيانات الشخصية" else "Edit display name & metrics",
                    testTag = "settings_account_row",
                    onClick = { if (account != null) showEditProfileDialog = true }
                )

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.Lock,
                    title = if (isArabic) "الخصوصية" else "Privacy",
                    subtitle = if (isArabic) "موافقة الذكاء الاصطناعي والسياسات" else "AI health consent, policies & terms",
                    testTag = "settings_privacy_row",
                    onClick = { showPrivacyControls = !showPrivacyControls }
                )

                AnimatedVisibility(visible = showPrivacyControls && account != null) {
                    if (account != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SettingsToggleRow(
                                label = if (isArabic) "مشاركة الحساسيات والحالات الصحية مع شيفو والماسح" else "Share allergies & health goals with AI",
                                checked = account.allowHealthDataInAi,
                                onCheckedChange = { onSaveProfile(account.copy(allowHealthDataInAi = it)) }
                            )
                            SettingsToggleRow(
                                label = if (isArabic) "تفعيل الإشعارات" else "Enable Notifications",
                                checked = account.notificationsEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSaveProfile(account.copy(notificationsEnabled = enabled))
                                    }
                                }
                            )
                            SettingsToggleRow(
                                label = if (isArabic) "تذكير شرب الماء" else "Water Reminders",
                                checked = account.waterRemindersEnabled,
                                onCheckedChange = { onSaveProfile(account.copy(waterRemindersEnabled = it)) }
                            )
                            SettingsToggleRow(
                                label = if (isArabic) "تذكير تسجيل الوجبات" else "Meal Reminders",
                                checked = account.mealRemindersEnabled,
                                onCheckedChange = { onSaveProfile(account.copy(mealRemindersEnabled = it)) }
                            )
                            GlassOutlinedButton(
                                text = if (isArabic) "عرض سياسة الخصوصية والشروط" else "View Privacy Policy & Terms",
                                onClick = { showLegalSheet = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = if (isArabic) "إعداد التفضيلات" else "Preferences Setup",
                    subtitle = if (isArabic) "الأهداف والنظام الغذائي والحساسية" else "Goals, diet style, allergies & favorites",
                    testTag = "settings_preferences_row",
                    onClick = onOpenEditPreferences
                )

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.CreditCard,
                    title = if (isArabic) "إعدادات الدفع" else "Payment Settings",
                    subtitle = if (isArabic) "اشتراك nawachif Premium عبر PayTabs" else "PayTabs JOD subscription & billing",
                    testTag = "settings_payment_row",
                    onClick = onOpenSubscriptionScreen
                )

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.Tune,
                    title = if (isArabic) "المظهر واللغة وإمكانية الوصول" else "Appearance, Language & Motion",
                    subtitle = if (isArabic) "الوضع الليلي واللغة وتقليل الحركة" else "Theme mode, language & reduced motion",
                    testTag = "settings_appearance_row",
                    onClick = { showAppearanceControls = !showAppearanceControls }
                )

                AnimatedVisibility(visible = showAppearanceControls) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(if (isArabic) "الوضع الليلي / النهاري" else "Theme Mode", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassChip(if (isArabic) "تلقائي" else "System", themeMode == ThemeMode.SYSTEM, onClick = { onThemeChange(ThemeMode.SYSTEM) })
                            GlassChip(if (isArabic) "نهاري" else "Light", themeMode == ThemeMode.LIGHT, onClick = { onThemeChange(ThemeMode.LIGHT) })
                            GlassChip(if (isArabic) "ليلي" else "Dark", themeMode == ThemeMode.DARK, onClick = { onThemeChange(ThemeMode.DARK) })
                        }
                        Text(if (isArabic) "اللغة" else "Language", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassChip("العربية", language == AppLanguage.ARABIC, onClick = { onLanguageChange(AppLanguage.ARABIC) })
                            GlassChip("English", language == AppLanguage.ENGLISH, onClick = { onLanguageChange(AppLanguage.ENGLISH) })
                            GlassChip(if (isArabic) "النظام" else "System", language == AppLanguage.SYSTEM, onClick = { onLanguageChange(AppLanguage.SYSTEM) })
                        }
                        SettingsToggleRow(
                            label = if (isArabic) "تقليل الحركة (Reduced Motion)" else "Reduced Motion",
                            checked = reducedMotion,
                            onCheckedChange = onReducedMotionChange
                        )
                    }
                }

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.Download,
                    title = if (isArabic) "تنزيل المعلومات" else "Download Information",
                    subtitle = if (isArabic) "تصدير ملف بياناتك بصيغة JSON" else "Export all account records as JSON",
                    testTag = "settings_export_row",
                    onClick = onExportData
                )

                HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 12.dp))

                SettingsRowItem(
                    icon = Icons.Rounded.DeleteOutline,
                    title = if (isArabic) "حذف الحساب" else "Delete Account",
                    subtitle = if (isArabic) "حذف الحساب وجميع السجلات نهائياً" else "Permanently delete profile and logs",
                    iconTint = glass.error,
                    titleTint = glass.error,
                    testTag = "settings_delete_account_row",
                    onClick = { showDeleteConfirm = true }
                )
            }
        }

        if (adminRole.canAccessAdminCenter) {
            item {
                GlassActionButton(
                    text = if (isArabic) {
                        "مركز إدارة نواشف (${adminRole.arLabel})"
                    } else {
                        "Nawashef Admin Center (${adminRole.enLabel})"
                    },
                    icon = Icons.Rounded.AdminPanelSettings,
                    containerColor = NavyBlue,
                    onClick = { onOpenAdminCenter?.invoke() ?: run { showAdminSheet = true } },
                    testTag = "settings_open_admin_center_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (
            account?.email?.equals(PRIMARY_OWNER_EMAIL, ignoreCase = true) == true &&
            (onRefreshAdminClaims != null || onActivateOwnerBootstrap != null)
        ) {
            item {
                GlassCard(
                    selectedGlow = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_owner_claim_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = glass.accent)
                        Text(
                            text = if (isArabic) "تفعيل صلاحية المالك (Server Claim)" else "Owner Admin Claim Verification",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isArabic) {
                            "يتم التحقق من صلاحية المالك حصراً عبر Firebase Custom Claims على الخادم."
                        } else {
                            "Admin access requires a server-issued Firebase Custom Claim. Refresh token or verify owner secret."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onRefreshAdminClaims != null) {
                            GlassOutlinedButton(
                                text = if (isArabic) "تحديث الجلسة" else "Refresh Claims",
                                icon = Icons.Rounded.Refresh,
                                onClick = onRefreshAdminClaims,
                                testTag = "settings_refresh_claims_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (onActivateOwnerBootstrap != null) {
                            GlassActionButton(
                                text = if (isArabic) "تفعيل الصلاحية" else "Activate Owner",
                                icon = Icons.Rounded.Key,
                                containerColor = NavyBlue,
                                onClick = {
                                    bootstrapSecretInput = ""
                                    showBootstrapDialog = true
                                },
                                testTag = "settings_owner_bootstrap_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Mockup #6 Coral/Rose full-width "تسجيل الخروج" CTA
        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { signOutUser(credentialManager, scope) },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = glass.error.copy(alpha = 0.14f),
                    contentColor = glass.error
                ),
                contentPadding = PaddingValues(vertical = 15.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .border(1.dp, glass.error.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isArabic) "تسجيل الخروج" else "Sign Out",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Text(
                text = stringResource(id = R.string.yanson_copyright_notice),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp)
                    .testTag("settings_yanson_copyright")
            )
        }
    }

    if (showEditProfileDialog && account != null) {
        EditProfileDialog(
            account = account,
            isArabic = isArabic,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showEditProfileDialog = false
            }
        )
    }

    if (showLegalSheet) {
        LegalAndPrivacyBottomSheet(isArabic = isArabic, onDismiss = { showLegalSheet = false })
    }

    if (showAdminSheet && adminRole.canAccessAdminCenter) {
        AdminDashboardSheet(
            isArabic = isArabic,
            stats = adminStats,
            reports = adminReports,
            auditLogs = adminAuditLogs,
            transactions = adminTransactions,
            onLoadData = onLoadAdminPanel,
            onResolveReport = onResolveReport,
            onDismiss = { showAdminSheet = false }
        )
    }

    if (showBootstrapDialog) {
        AlertDialog(
            onDismissRequest = { showBootstrapDialog = false },
            title = { Text(if (isArabic) "تفعيل صلاحية المالك" else "Activate Owner Claim") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) {
                            "أدخل رمز تفعيل الخادم (ADMIN_BOOTSTRAP_SECRET) لإصدار مطالبة SUPER_ADMIN."
                        } else {
                            "Enter server ADMIN_BOOTSTRAP_SECRET to issue the SUPER_ADMIN Custom Claim."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    OutlinedTextField(
                        value = bootstrapSecretInput,
                        onValueChange = { bootstrapSecretInput = it },
                        label = { Text(if (isArabic) "رمز الخادم" else "Bootstrap Secret") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_bootstrap_secret_input")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = bootstrapSecretInput.isNotBlank(),
                    onClick = {
                        val secret = bootstrapSecretInput.trim()
                        showBootstrapDialog = false
                        onActivateOwnerBootstrap?.invoke(secret)
                    },
                    modifier = Modifier.testTag("settings_bootstrap_confirm_button")
                ) {
                    Text(if (isArabic) "تفعيل" else "Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBootstrapDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (!exportedJson.isNullOrBlank()) {
        ExportedDataDialog(jsonText = exportedJson, isArabic = isArabic, onDismiss = onClearExport)
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (isArabic) "تأكيد حذف الحساب" else "Confirm Account Deletion") },
            text = {
                Text(
                    if (isArabic) {
                        "سيتم حذف ملفك الشخصي ووجباتك وسجلاتك ووصفاتك ومنشوراتك بشكل دائم عبر الخادم."
                    } else {
                        "Your profile, meals, hydration logs, recipes, and posts will be permanently deleted server-side."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    }
                ) {
                    Text(if (isArabic) "حذف نهائي" else "Delete", color = glass.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    iconTint: androidx.compose.ui.graphics.Color? = null,
    titleTint: androidx.compose.ui.graphics.Color? = null,
    onClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background((iconTint ?: glass.accent).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint ?: glass.accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = titleTint ?: glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                    maxLines = 1
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = glass.textSecondary
        )
    }
}

@Composable
private fun SettingsToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
