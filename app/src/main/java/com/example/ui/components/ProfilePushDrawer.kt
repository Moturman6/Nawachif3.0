package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SkyBlue

@Composable
fun ProfilePushDrawerHost(
    isOpen: Boolean,
    account: UserAccount?,
    themeMode: ThemeMode,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onOpenAccountSettings: () -> Unit,
    onOpenDietaryPreferences: () -> Unit,
    onOpenAllergiesEditor: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenPrivacyAndExport: () -> Unit,
    onOpenShifoHelp: () -> Unit,
    onSignOut: () -> Unit,
    content: @Composable () -> Unit
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val layoutDirection = LocalLayoutDirection.current
    var showHelpDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isOpen) {
        onDismiss()
    }

    val pushProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.85f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "drawerPushProgress"
    )
    val signDir = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f

    Box(modifier = Modifier.fillMaxSize()) {
        // Main app content scales & shifts cleanly with push motion
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - (0.055f * pushProgress)
                    scaleX = scale
                    scaleY = scale
                    translationX = size.width * 0.68f * pushProgress * signDir
                }
                .clip(RoundedCornerShape((24 * pushProgress).dp))
        ) {
            content()
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = fadeIn(tween(if (reducedMotion) 0 else 200)),
            exit = fadeOut(tween(if (reducedMotion) 0 else 180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepNavy.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDismiss() }
                    .testTag("profile_drawer_scrim")
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(initialOffsetX = { if (layoutDirection == LayoutDirection.Rtl) it else -it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { if (layoutDirection == LayoutDirection.Rtl) it else -it }) + fadeOut()
        ) {
            val isPremium = account?.subscriptionStatus == "ACTIVE"
            val goal = NutritionGoal.fromRaw(account?.nutritionGoal)

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.84f)
                    .background(
                        Brush.verticalGradient(listOf(glass.bgTop, glass.bgMid, glass.bgBottom))
                    )
                    .border(
                        width = 1.dp,
                        color = glass.glassBorderTop
                    )
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("profile_push_drawer")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(glass.accentSoft)
                                .border(1.5.dp, SkyBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val drawerPhotoUrl = account?.photoUrl.orEmpty()
                            if (drawerPhotoUrl.isNotBlank()) {
                                AsyncImage(
                                    model = drawerPhotoUrl,
                                    contentDescription = account?.displayName ?: "Profile",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = glass.accent, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = account?.displayName?.ifBlank { "nawachif" } ?: "nawachif",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isPremium) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Verified, contentDescription = "Premium", tint = SkyBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                            val handle = if (account != null) {
                                NawashefHelpers.formatHandle(account.email, account.displayName)
                            } else "@guest"
                            Text(
                                text = "$handle • ${if (isArabic) goal.arLabel else goal.enLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("drawer_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close drawer", tint = glass.textPrimary)
                    }
                }

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.55f), thickness = 0.7.dp)
                Spacer(Modifier.height(8.dp))

                DrawerRowItem(
                    icon = Icons.Rounded.ManageAccounts,
                    title = if (isArabic) "إعدادات الحساب" else "Account Settings",
                    subtitle = if (isArabic) "البيانات الشخصية والأهداف" else "Profile identity & body metrics",
                    testTag = "drawer_account_settings",
                    onClick = {
                        onDismiss()
                        onOpenAccountSettings()
                    }
                )
                DrawerRowItem(
                    icon = Icons.Rounded.Tune,
                    title = if (isArabic) "التفضيلات الغذائية" else "Dietary Preferences",
                    subtitle = if (isArabic) "تحديث الاستبيان والأطعمة المفضلة" else "Update questionnaire & favorite foods",
                    testTag = "drawer_dietary_preferences",
                    onClick = {
                        onDismiss()
                        onOpenDietaryPreferences()
                    }
                )
                val drawerAllergies = account?.allergies.orEmpty()
                DrawerRowItem(
                    icon = Icons.Rounded.WarningAmber,
                    title = if (isArabic) "الحساسية والقيود الغذائية" else "Allergies & Restrictions",
                    subtitle = if (drawerAllergies.isEmpty()) {
                        if (isArabic) "لا توجد حساسيات محددة" else "None specified"
                    } else {
                        drawerAllergies.joinToString(", ")
                    },
                    testTag = "drawer_allergies",
                    onClick = {
                        onDismiss()
                        onOpenAllergiesEditor()
                    }
                )

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.45f), thickness = 0.7.dp)
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Language, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isArabic) "اللغة" else "Language", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip("العربية", language == AppLanguage.ARABIC, onClick = { onLanguageChange(AppLanguage.ARABIC) })
                    GlassChip("English", language == AppLanguage.ENGLISH, onClick = { onLanguageChange(AppLanguage.ENGLISH) })
                    GlassChip(if (isArabic) "النظام" else "System", language == AppLanguage.SYSTEM, onClick = { onLanguageChange(AppLanguage.SYSTEM) })
                }

                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isArabic) "المظهر" else "Appearance", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip(if (isArabic) "نهاري" else "Light", themeMode == ThemeMode.LIGHT, onClick = { onThemeChange(ThemeMode.LIGHT) })
                    GlassChip(if (isArabic) "ليلي" else "Dark", themeMode == ThemeMode.DARK, onClick = { onThemeChange(ThemeMode.DARK) })
                    GlassChip(if (isArabic) "تلقائي" else "System", themeMode == ThemeMode.SYSTEM, onClick = { onThemeChange(ThemeMode.SYSTEM) })
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.45f), thickness = 0.7.dp)
                Spacer(Modifier.height(8.dp))

                DrawerRowItem(
                    icon = Icons.Rounded.WorkspacePremium,
                    title = "nawachif Premium",
                    subtitle = if (isPremium) {
                        val activePlan = account?.subscriptionPlan.orEmpty()
                        if (isArabic) "اشتراك مفعّل ($activePlan)" else "Active ($activePlan)"
                    } else {
                        if (isArabic) "الترقية عبر PayTabs" else "Upgrade safely via PayTabs"
                    },
                    testTag = "drawer_subscription",
                    onClick = {
                        onDismiss()
                        onOpenSubscription()
                    }
                )
                DrawerRowItem(
                    icon = Icons.Rounded.Shield,
                    title = if (isArabic) "الخصوصية وتصدير البيانات" else "Privacy & Data Export",
                    subtitle = if (isArabic) "التحكم في بيانات الذكاء الاصطناعي والملف" else "AI consent & personal JSON export",
                    testTag = "drawer_privacy",
                    onClick = {
                        onDismiss()
                        onOpenPrivacyAndExport()
                    }
                )
                DrawerRowItem(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = if (isArabic) "المساعدة والدعم" else "Help & Support",
                    subtitle = if (isArabic) "دليل nawachif والتواصل المباشر" else "Guidance & direct support",
                    testTag = "drawer_help",
                    onClick = { showHelpDialog = true }
                )

                Spacer(Modifier.height(16.dp))
                GlassOutlinedButton(
                    text = if (isArabic) "تسجيل الخروج" else "Sign Out",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    testTag = "drawer_sign_out_btn",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(id = R.string.yanson_copyright_notice),
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_yanson_copyright")
                )
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(if (isArabic) "المساعدة والدعم • nawachif" else "Help & Support • nawachif") },
            text = {
                Text(
                    if (isArabic) {
                        "• يمكنك تعديل تفضيلاتك الغذائية والحساسيات في أي وقت من ملفي.\n" +
                            "• الماسح الذكي يقرأ الوجبات والملصقات الغذائية مع تنبيهات الحساسية.\n" +
                            "• للاستفسارات والدعم الفني: support@nawashef.app"
                    } else {
                        "• Update dietary preferences and allergies anytime from Profile.\n" +
                            "• Smart Scanner reads meal photos and nutrition labels with allergen warnings.\n" +
                            "• Direct support: support@nawashef.app"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showHelpDialog = false
                        onDismiss()
                        onOpenShifoHelp()
                    }
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isArabic) "اسأل شيفو" else "Ask Chiefo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }
}

@Composable
private fun DrawerRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(glass.accentSoft.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = glass.accent, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = glass.textSecondary)
    }
}
