package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint

enum class QuickActionType(
    val arLabel: String,
    val enLabel: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
) {
    LOG_MEAL("تسجيل وجبة", "Log a meal", Icons.Rounded.Restaurant, PrimaryBlue, "fab_action_log_meal"),
    SCAN_FOOD("مسح طعام", "Scan food", Icons.Rounded.QrCodeScanner, SuccessGreen, "fab_action_scan_food"),
    ADD_WATER("إضافة ماء", "Add water", Icons.Rounded.LocalDrink, SkyBlue, "fab_action_add_water"),
    CREATE_RECIPE("إنشاء وصفة", "Create recipe", Icons.Rounded.MenuBook, NavyBlue, "fab_action_create_recipe")
}

/**
 * Floating Shifo Chef-Hat FAB & Dark Translucent Quick Cooking Overlay (Mockup #10).
 * Replaces the previous + Quick Actions / Search dock with a single clean Floating Chef-Hat button.
 */
@Composable
fun FloatingDockOverlayCluster(
    expandedMenu: Boolean,
    bottomNavCollapsed: Boolean,
    activeRecipeTitle: String? = null,
    onToggleMenu: (Boolean) -> Unit,
    onQuickAction: (QuickActionType) -> Unit = {},
    onOpenShifo: () -> Unit,
    onOpenGlobalSearch: () -> Unit = {},
    onPrepIngredients: () -> Unit = onOpenShifo,
    onStartCookingMode: () -> Unit = onOpenShifo,
    onAskShifoTiming: () -> Unit = onOpenShifo,
    onOpenRecipeDetails: () -> Unit = onOpenShifo,
    showSearchButton: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val haptics = LocalHapticFeedback.current

    BackHandler(enabled = expandedMenu) {
        onToggleMenu(false)
    }

    val pulseScale = if (reducedMotion || expandedMenu) 1f else {
        val inf = rememberInfiniteTransition(label = "chefFabPulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "chefFabScale"
        ).value
    }

    val bottomDockPadding = if (bottomNavCollapsed) 74.dp else 94.dp

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = expandedMenu,
            enter = fadeIn(tween(if (reducedMotion) 0 else 200)),
            exit = fadeOut(tween(if (reducedMotion) 0 else 180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepNavy.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggleMenu(false) }
                    .testTag("shifo_quick_overlay_scrim")
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = bottomDockPadding),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AnimatedVisibility(
                visible = expandedMenu,
                enter = fadeIn(tween(if (reducedMotion) 0 else 220)) +
                    slideInVertically(initialOffsetY = { it / 4 }) +
                    scaleIn(initialScale = 0.92f),
                exit = fadeOut(tween(if (reducedMotion) 0 else 160)) +
                    slideOutVertically(targetOffsetY = { it / 5 })
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = glass.glassSurfaceElevated.copy(alpha = 0.97f),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .fillMaxWidth()
                        .border(1.2.dp, SkyBlue.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                        .testTag("shifo_quick_overlay_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isArabic) "مساعد الطبخ الذكي" else "Smart Cooking Assistant",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { onToggleMenu(false) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .testTag("shifo_overlay_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Close",
                                    tint = glass.textSecondary
                                )
                            }
                        }

                        Text(
                            text = if (!activeRecipeTitle.isNullOrBlank()) {
                                if (isArabic) "هل تريد متابعة «$activeRecipeTitle»؟"
                                else "Continue cooking \"$activeRecipeTitle\"?"
                            } else {
                                if (isArabic) "هل تريد متابعة هذه الوصفة؟"
                                else "Would you like to follow this recipe?"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary
                        )

                        HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.55f))

                        ShifoOverlayActionRow(
                            label = if (isArabic) "تجهيز المكونات" else "Prep Ingredients",
                            accent = SuccessGreen,
                            tag = "shifo_overlay_prep",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleMenu(false)
                                onPrepIngredients()
                            }
                        )

                        ShifoOverlayActionRow(
                            label = if (isArabic) "بدء الطهي" else "Start Cooking",
                            accent = SuccessMint,
                            tag = "shifo_overlay_cook",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleMenu(false)
                                onStartCookingMode()
                            }
                        )

                        ShifoOverlayActionRow(
                            label = if (isArabic) "متى تنضج؟" else "When is it done?",
                            accent = PrimaryBlue,
                            tag = "shifo_overlay_ask_timing",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleMenu(false)
                                onAskShifoTiming()
                            }
                        )

                        Spacer(Modifier.height(2.dp))

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleMenu(false)
                                onOpenRecipeDetails()
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyBlue,
                                contentColor = PureWhite
                            ),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("shifo_overlay_details")
                        ) {
                            Text(
                                text = if (isArabic) "عرض التفاصيل" else "View Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    onToggleMenu(false)
                                    onOpenShifo()
                                },
                                modifier = Modifier.testTag("shifo_overlay_open_chat")
                            ) {
                                Text(
                                    text = if (isArabic) "فتح محادثة شيفو الكاملة" else "Open Full Shifo Chat",
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = {
                                    onToggleMenu(false)
                                    onQuickAction(QuickActionType.LOG_MEAL)
                                },
                                modifier = Modifier.testTag("fab_action_log_meal")
                            ) {
                                Text(
                                    text = if (isArabic) "+ تسجيل وجبة" else "+ Log Meal",
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Single Floating Shifo Chef-Hat FAB — navigates directly to Shifo chat
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .scale(pulseScale)
                    .size(60.dp)
                    .shadow(
                        elevation = 14.dp,
                        shape = CircleShape,
                        ambientColor = NavyBlue.copy(alpha = 0.55f),
                        spotColor = SkyBlue.copy(alpha = 0.7f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF165B82), NavyBlue, DeepNavy)
                        )
                    )
                    .border(2.2.dp, SkyBlue.copy(alpha = 0.92f), CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (expandedMenu) onToggleMenu(false)
                        onOpenShifo()
                    }
                    .testTag("shifo_chef_fab")
            ) {
                ChefHatVectorGraphic(modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
private fun ShifoOverlayActionRow(
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(glass.accentSoft.copy(alpha = if (glass.isDark) 0.25f else 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun ChefHatVectorGraphic(
    tint: Color = PureWhite,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Puffy chef toque crown
        val crownPath = Path().apply {
            moveTo(w * 0.24f, h * 0.62f)
            cubicTo(w * 0.10f, h * 0.54f, w * 0.12f, h * 0.30f, w * 0.30f, h * 0.28f)
            cubicTo(w * 0.35f, h * 0.12f, w * 0.65f, h * 0.12f, w * 0.70f, h * 0.28f)
            cubicTo(w * 0.88f, h * 0.30f, w * 0.90f, h * 0.54f, w * 0.76f, h * 0.62f)
            close()
        }
        drawPath(path = crownPath, color = tint)

        // Chef hat band
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.25f, h * 0.65f),
            size = Size(w * 0.50f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        // Subtle pleat accent lines
        drawLine(
            color = NavyBlue.copy(alpha = 0.45f),
            start = Offset(w * 0.40f, h * 0.36f),
            end = Offset(w * 0.42f, h * 0.54f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = NavyBlue.copy(alpha = 0.45f),
            start = Offset(w * 0.60f, h * 0.36f),
            end = Offset(w * 0.58f, h * 0.54f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        // Outer crisp highlight ring
        drawCircle(
            color = SkyBlue.copy(alpha = 0.15f),
            radius = w * 0.48f,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
