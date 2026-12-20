package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.ui.ActionState
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.NawashefAtmosphericBackground
import com.example.ui.components.Soft3DGlassIconBadge
import com.example.ui.components.SoftBlendedImage
import com.example.ui.components.SplashFloatingAccents
import com.example.ui.components.ThemeCircleToggle
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessMint

@Composable
fun LoginGateScreen(
    themeMode: ThemeMode,
    language: AppLanguage,
    actionState: ActionState = ActionState.Idle,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onGoogleSignIn: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    var visible by remember { mutableStateOf(reducedMotion) }
    var showLegalSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val floatOffset = if (reducedMotion) {
        0f
    } else {
        rememberInfiniteTransition(label = "loginFloat").animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "loginFloatY"
        ).value
    }

    NawashefAtmosphericBackground {
        SplashFloatingAccents(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("login_gate_screen")
        ) {
            // Top bar: Back to intro slides + Language & Theme controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("login_gate_back_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(glass.glassSurfaceElevated.copy(alpha = 0.80f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguagePillToggle(
                        language = language,
                        isArabic = isArabic,
                        onLanguageSelect = onLanguageChange,
                        compact = true
                    )
                    ThemeCircleToggle(
                        themeMode = themeMode,
                        onToggle = {
                            onThemeChange(if (glass.isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                        },
                        compact = true
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 560.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Editorial 3D Hero Stage blended softly with atmospheric background
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SoftBlendedImage(
                            painter = painterResource(id = R.drawable.img_login_hero_1797580278911),
                            contentDescription = if (isArabic) "بوابة حساب نواشف الآمنة" else "nawachif secure account portal",
                            tintOverlay = glass.bgMid.copy(alpha = if (glass.isDark) 0.18f else 0.12f),
                            topFadeStop = 0.22f,
                            bottomFadeStart = 0.68f,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (!reducedMotion) translationY = floatOffset
                                }
                        )
                    }

                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(if (reducedMotion) 0 else 280)) +
                            slideInVertically { if (reducedMotion) 0 else it / 12 }
                    ) {
                        GlassCard(
                            elevated = true,
                            selectedGlow = true,
                            cornerRadius = 28.dp,
                            contentPadding = PaddingValues(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = glass.accentSoft,
                                    border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = if (isArabic) "الخطوة التالية • حسابك الشخصي" else "Next Step • Your Account",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = glass.accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }

                                Text(
                                    text = if (isArabic) "سجّل دخولك لتخصيص رحلتك الغذائية" else "Sign in to personalize your journey",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = if (isArabic) {
                                        "احفظ تفضيلاتك وأهدافك الثمانية بأمان، ومزامنة خطتك الصحية والماسح الذكي وشيفو عبر أجهزتك."
                                    } else {
                                        "Securely save your 8 nutrition preferences, tailored recipes, AI food scanner, and Shifo coaching across devices."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textSecondary,
                                    textAlign = TextAlign.Center
                                )

                                // Luxury glass highlights strip
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    LoginHighlightRow(
                                        icon = Icons.Rounded.RestaurantMenu,
                                        accent = SuccessMint,
                                        text = if (isArabic) "حفظ أهدافك ووصفاتك وتنبيهات الحساسية" else "Sync your goals, recipes & allergy guards"
                                    )
                                    LoginHighlightRow(
                                        icon = Icons.Rounded.AutoAwesome,
                                        accent = PrimaryBlue,
                                        text = if (isArabic) "تفعيل شيفو الذكي والماسح الغذائي الكامل" else "Unlock Shifo AI coach & smart food scanner"
                                    )
                                    LoginHighlightRow(
                                        icon = Icons.Rounded.Shield,
                                        accent = GoldPremium,
                                        text = if (isArabic) "بياناتك الصحية محمية بخصوصية كاملة" else "Private, zero-trust encrypted nutrition profile"
                                    )
                                }

                                if (actionState is ActionState.Error) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = glass.error.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, glass.error.copy(alpha = 0.48f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = actionState.message,
                                            color = glass.error,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(2.dp))

                                GlassActionButton(
                                    text = if (isArabic) "تسجيل الدخول عبر Google" else "Continue with Google",
                                    icon = Icons.Rounded.VerifiedUser,
                                    containerColor = NavyBlue,
                                    isLoading = actionState is ActionState.Loading,
                                    onClick = onGoogleSignIn,
                                    testTag = "login_google_button",
                                    modifier = Modifier.fillMaxWidth()
                                )

                                GlassOutlinedButton(
                                    text = if (isArabic) "المتابعة كضيف لأسئلة التفضيلات" else "Continue as Guest to Preferences",
                                    icon = Icons.Rounded.PersonOutline,
                                    enabled = actionState !is ActionState.Loading,
                                    onClick = onContinueAsGuest,
                                    testTag = "login_continue_guest_button",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showLegalSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("login_legal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = null,
                                tint = glass.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isArabic) "الخصوصية والشروط" else "Privacy & Terms",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textSecondary
                            )
                        }

                        Text(
                            text = stringResource(id = R.string.yanson_copyright_notice),
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary.copy(alpha = 0.85f),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }

    if (showLegalSheet) {
        LegalAndPrivacyBottomSheet(isArabic = isArabic, onDismiss = { showLegalSheet = false })
    }
}

@Composable
private fun LoginHighlightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    text: String
) {
    val glass = LocalGlassColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        glass.accentSoft.copy(alpha = 0.55f),
                        glass.glassSurface.copy(alpha = 0.35f)
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Soft3DGlassIconBadge(
            icon = icon,
            accentColor = accent,
            size = 34.dp,
            iconSize = 17.dp,
            cornerRadius = 11.dp
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}
