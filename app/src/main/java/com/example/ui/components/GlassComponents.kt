package com.example.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

enum class MainNavTab(
    val route: String,
    val arLabel: String,
    val enLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "الرئيسية", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    PERFORMANCE("performance", "أدائي", "Performance", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph),
    SCANNER("scanner", "الماسح", "Scanner", Icons.Rounded.QrCodeScanner, Icons.Outlined.QrCodeScanner),
    COMMUNITY("community", "المجتمع", "Community", Icons.Rounded.Groups, Icons.Outlined.Groups),
    PROFILE("profile", "ملفي", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Stable
class NawashefTopBarScrollBehavior(
    private val maxCollapsePx: Float
) {
    var scrollOffsetPx by mutableFloatStateOf(0f)
        private set

    val collapseFraction: Float by derivedStateOf {
        if (maxCollapsePx <= 0f) 0f else (scrollOffsetPx / maxCollapsePx).coerceIn(0f, 1f)
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource
        ): Offset {
            if (consumed.y != 0f) {
                scrollOffsetPx = (scrollOffsetPx - consumed.y).coerceIn(0f, maxCollapsePx)
            } else if (available.y > 0f) {
                // Pulling down when already at top smoothly expands the floating navbar
                scrollOffsetPx = (scrollOffsetPx - available.y).coerceIn(0f, maxCollapsePx)
            }
            return Offset.Zero
        }
    }

    suspend fun expand(reducedMotion: Boolean) {
        if (scrollOffsetPx == 0f) return
        if (reducedMotion) {
            scrollOffsetPx = 0f
        } else {
            val anim = Animatable(scrollOffsetPx)
            anim.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) {
                scrollOffsetPx = value
            }
        }
    }
}

@Composable
fun rememberNawashefTopBarScrollBehavior(
    maxCollapseDistance: Dp = 64.dp
): NawashefTopBarScrollBehavior {
    val maxPx = with(LocalDensity.current) { maxCollapseDistance.toPx() }
    return remember(maxPx) { NawashefTopBarScrollBehavior(maxPx) }
}

/**
 * Isolated frosted glass background layer.
 * Applies RenderEffect blur (via Compose Modifier.blur) on Android 12+ (API 31+)
 * strictly to the backdrop layer and NEVER to foreground text or icons.
 * Falls back cleanly on Android < 12 using multi-stop translucent frost gradients.
 */
@Composable
internal fun GlassBackdropLayer(
    shape: Shape,
    surfaceColor: Color,
    isElevated: Boolean,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val frostStops = listOf(
        surfaceColor,
        surfaceColor.copy(alpha = (surfaceColor.alpha - if (isElevated) 0.04f else 0.08f).coerceAtLeast(0.46f)),
        surfaceColor.copy(alpha = (surfaceColor.alpha - 0.12f).coerceAtLeast(0.40f))
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 12.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier.clip(shape)) {
        // Underlying soft frost layer (never wraps foreground text/icons)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .background(brush = Brush.verticalGradient(frostStops))
        )
        // Specular top inner highlight hairline for glass refraction feel
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            PureWhite.copy(alpha = if (glass.isDark) 0.34f else 0.92f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
fun NawashefAtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current

    val driftProgress = if (reducedMotion) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "bgAuraDrift")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bgOrbPhase"
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(glass.bgTop, glass.bgMid, glass.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val primaryCenter = Offset(
                x = w * (0.14f + driftProgress * 0.10f),
                y = h * (0.09f + driftProgress * 0.05f)
            )
            val secondaryCenter = Offset(
                x = w * (0.90f - driftProgress * 0.10f),
                y = h * (0.48f - driftProgress * 0.06f)
            )
            val tertiaryCenter = Offset(
                x = w * (0.34f + driftProgress * 0.08f),
                y = h * (0.86f - driftProgress * 0.04f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbPrimary, Color.Transparent),
                    center = primaryCenter,
                    radius = w * 0.68f
                ),
                center = primaryCenter,
                radius = w * 0.68f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbSecondary, Color.Transparent),
                    center = secondaryCenter,
                    radius = w * 0.62f
                ),
                center = secondaryCenter,
                radius = w * 0.62f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.orbPrimary.copy(alpha = glass.orbPrimary.alpha * 0.72f),
                        Color.Transparent
                    ),
                    center = tertiaryCenter,
                    radius = w * 0.54f
                ),
                center = tertiaryCenter,
                radius = w * 0.54f
            )
        }
        content()
    }
}

/**
 * Renders an image with soft multi-directional gradient alpha feathering so its edges melt
 * naturally into the underlying Nawashef background with zero hard rectangular frames.
 */
@Composable
fun SoftBlendedImage(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    parallaxFraction: Float = 0f,
    animateBreathing: Boolean = true,
    tintOverlay: Color = Color.Transparent,
    topFadeStop: Float = 0.20f,
    bottomFadeStart: Float = 0.68f
) {
    val reducedMotion = LocalReducedMotion.current
    val breathScale = if (reducedMotion || !animateBreathing) {
        1.02f
    } else {
        val infinite = rememberInfiniteTransition(label = "softImageBreath")
        infinite.animateFloat(
            initialValue = 1.01f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathZoom"
        ).value
    }

    Box(modifier = modifier) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    scaleX = breathScale
                    scaleY = breathScale
                    if (!reducedMotion && parallaxFraction != 0f) {
                        translationX = parallaxFraction * size.width * 0.12f
                    }
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            topFadeStop.coerceIn(0.05f, 0.45f) to Color.Black,
                            bottomFadeStart.coerceIn(0.50f, 0.92f) to Color.Black,
                            1.0f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.12f to Color.Black,
                            0.88f to Color.Black,
                            1.0f to Color.Transparent
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
        )
        if (tintOverlay != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                tintOverlay.copy(alpha = tintOverlay.alpha * 0.7f),
                                Color.Transparent,
                                tintOverlay
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Soft 3D Glassmorphism icon container featuring ambient glow, diagonal frosted gradient,
 * inner top-left specular bevel highlight, and crisp vector iconography.
 */
@Composable
fun Soft3DGlassIconBadge(
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    iconSize: Dp = 26.dp,
    cornerRadius: Dp = 18.dp,
    contentDescription: String? = null
) {
    val glass = LocalGlassColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (glass.isDark) 10.dp else 8.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.34f),
                spotColor = accentColor.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (glass.isDark) 0.38f else 0.24f),
                        PrimaryBlue.copy(alpha = if (glass.isDark) 0.22f else 0.12f),
                        glass.glassSurfaceElevated.copy(alpha = if (glass.isDark) 0.75f else 0.92f)
                    )
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = if (glass.isDark) 0.55f else 0.95f),
                        accentColor.copy(alpha = 0.48f),
                        glass.glassBorderBottom.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = cornerRadius.toPx()
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = if (glass.isDark) 0.24f else 0.58f),
                        Color.Transparent
                    ),
                    center = Offset(this.size.width * 0.22f, this.size.height * 0.18f),
                    radius = this.size.width * 0.78f
                ),
                cornerRadius = CornerRadius(r, r)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (glass.isDark) PureWhite else accentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevated: Boolean = false,
    selectedGlow: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && onClick != null) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = if (elevated) glass.glassSurfaceElevated else glass.glassSurface
    val borderBrush = if (selectedGlow) {
        Brush.linearGradient(listOf(SkyBlue, PrimaryBlue.copy(alpha = 0.72f)))
    } else {
        Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
    } else Modifier

    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (elevated) {
                    if (glass.isDark) 6.dp else 4.dp
                } else {
                    if (glass.isDark) 3.dp else 2.dp
                },
                shape = shape,
                ambientColor = NavyBlue.copy(alpha = if (glass.isDark) 0.24f else 0.08f),
                spotColor = PrimaryBlue.copy(alpha = if (glass.isDark) 0.18f else 0.08f)
            )
            .clip(shape)
            .border(
                width = if (selectedGlow) 1.5.dp else 1.dp,
                brush = borderBrush,
                shape = shape
            )
            .then(clickableModifier)
    ) {
        GlassBackdropLayer(
            shape = shape,
            surfaceColor = surfaceColor,
            isElevated = elevated,
            modifier = Modifier.matchParentSize()
        )
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlassActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    isSuccess: Boolean = false,
    containerColor: Color = PrimaryBlue,
    testTag: String? = null
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "btnScale"
    )
    val mod = modifier
        .scale(scale)
        .minimumInteractiveComponentSize()
        .height(50.dp)
        .let { if (testTag != null) it.testTag(testTag) else it }

    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSuccess) SuccessGreen else containerColor,
            contentColor = PureWhite
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp, pressedElevation = 1.dp),
        modifier = mod
    ) {
        AnimatedContent(targetState = Triple(isLoading, isSuccess, text), label = "btnState") { (loading, success, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                when {
                    loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                    }
                    success -> {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    else -> {
                        if (icon != null) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(label, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val glass = LocalGlassColors.current
    val mod = modifier
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .let { if (testTag != null) it.testTag(testTag) else it }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, glass.accent.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = glass.glassSurface.copy(alpha = 0.4f),
            contentColor = glass.textPrimary
        ),
        modifier = mod
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = glass.accent)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    placeholder: String? = null,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    testTag: String? = null
) {
    val glass = LocalGlassColors.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = glass.textSecondary.copy(alpha = 0.7f)) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = glass.accent) } },
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        maxLines = maxLines,
        isError = isError,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = glass.textPrimary,
            unfocusedTextColor = glass.textPrimary,
            focusedContainerColor = glass.glassSurfaceElevated.copy(alpha = 0.55f),
            unfocusedContainerColor = glass.glassSurface.copy(alpha = 0.4f),
            focusedBorderColor = glass.accent,
            unfocusedBorderColor = glass.glassBorderBottom,
            focusedLabelColor = glass.accent,
            unfocusedLabelColor = glass.textSecondary
        ),
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
    )
}

@Composable
fun GlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val bg = if (selected) glass.accent else glass.glassSurface.copy(alpha = 0.55f)
    val contentColor = if (selected) PureWhite else glass.textPrimary
    val border = if (selected) glass.accent else glass.glassBorderBottom

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LanguagePillToggle(
    language: AppLanguage,
    isArabic: Boolean,
    onLanguageSelect: (AppLanguage) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    val pillWidth = if (compact) 70.dp else 78.dp
    val pillHeight = if (compact) 34.dp else 38.dp
    val halfWidth = pillWidth / 2f

    // Start half = AR (0.dp offset in both RTL/LTR because Row & Box mirror consistently),
    // End half = EN (halfWidth offset).
    val indicatorOffset by animateDpAsState(
        targetValue = if (isArabic) 0.dp else halfWidth,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing),
        label = "langIndicator"
    )

    val a11yLabel = if (isArabic) "تبديل اللغة إلى الإنجليزية" else "Switch language to Arabic"

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = a11yLabel }
            .clickable(
                role = Role.Switch,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onLanguageSelect(if (isArabic) AppLanguage.ENGLISH else AppLanguage.ARABIC)
                }
            )
            .testTag("top_language_toggle")
    ) {
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(pillHeight)
                .clip(RoundedCornerShape(50))
                .background(glass.glassSurfaceElevated.copy(alpha = 0.72f))
                .border(1.dp, glass.glassBorderTop, RoundedCornerShape(50))
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(halfWidth - 2.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(listOf(PrimaryBlue, SkyBlue))
                    )
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AR",
                        color = if (isArabic) PureWhite else glass.textSecondary,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "EN",
                        color = if (!isArabic) PureWhite else glass.textSecondary,
                        fontSize = if (compact) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageCircleToggle(
    isArabic: Boolean,
    onLanguageSelect: (AppLanguage) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val haptic = LocalHapticFeedback.current
    val circleSize = if (compact) 34.dp else 38.dp
    val a11yLabel = if (isArabic) "تبديل اللغة إلى الإنجليزية" else "Switch language to Arabic"

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onLanguageSelect(if (isArabic) AppLanguage.ENGLISH else AppLanguage.ARABIC)
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("top_language_toggle")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(glass.glassSurfaceElevated.copy(alpha = 0.80f))
                .border(1.dp, glass.glassBorderTop, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = a11yLabel,
                tint = glass.textPrimary,
                modifier = Modifier.size(if (compact) 18.dp else 20.dp)
            )
        }
    }
}

@Composable
fun ThemeCircleToggle(
    themeMode: ThemeMode,
    onToggle: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    var turns by remember { mutableIntStateOf(0) }
    val rotation by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else turns * 360f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 460, easing = FastOutSlowInEasing),
        label = "themeIconRotate"
    )
    val iconColor by animateColorAsState(
        targetValue = if (glass.isDark) Color(0xFFFFD166) else PrimaryBlue,
        animationSpec = tween(if (reducedMotion) 0 else 280),
        label = "themeIconColor"
    )

    val circleSize = if (compact) 34.dp else 38.dp
    val a11yText = if (glass.isDark) {
        if (isArabic) "التبديل للوضع الفاتح" else "Switch to light mode"
    } else {
        if (isArabic) "التبديل للوضع الداكن" else "Switch to dark mode"
    }

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (!reducedMotion) turns += 1
            onToggle()
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("top_theme_toggle")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(glass.glassSurfaceElevated.copy(alpha = 0.80f))
                .border(1.dp, glass.glassBorderTop, CircleShape)
        ) {
            Crossfade(targetState = glass.isDark, label = "themeSunMoon") { dark ->
                Icon(
                    imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = a11yText,
                    tint = iconColor,
                    modifier = Modifier
                        .size(if (compact) 18.dp else 20.dp)
                        .graphicsLayer { rotationZ = rotation }
                )
            }
        }
    }
}

@Composable
fun NotificationsBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val shakeAngle = remember { Animatable(0f) }

    val pulseScale: Float
    val haloAlpha: Float
    if (unreadCount > 0 && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "unreadPulse")
        pulseScale = infinite.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.38f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dotScale"
        ).value
        haloAlpha = infinite.animateFloat(
            initialValue = 0.58f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dotAlpha"
        ).value
    } else {
        pulseScale = 1f
        haloAlpha = 0f
    }

    val circleSize = if (compact) 34.dp else 38.dp
    val a11yText = if (unreadCount > 0) {
        if (isArabic) "الإشعارات، يوجد $unreadCount غير مقروءة" else "Notifications, $unreadCount unread"
    } else {
        if (isArabic) "الإشعارات" else "Notifications"
    }

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (!reducedMotion) {
                scope.launch {
                    shakeAngle.snapTo(0f)
                    shakeAngle.animateTo(
                        targetValue = 0f,
                        animationSpec = keyframes {
                            durationMillis = 380
                            -18f at 65
                            16f at 140
                            -12f at 215
                            8f at 290
                            0f at 380
                        }
                    )
                }
            }
            onClick()
        },
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("open_notifications_button")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(circleSize + 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(glass.glassSurfaceElevated.copy(alpha = 0.80f))
                    .border(1.dp, glass.glassBorderTop, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = a11yText,
                    tint = glass.textPrimary,
                    modifier = Modifier
                        .size(if (compact) 18.dp else 20.dp)
                        .graphicsLayer { rotationZ = shakeAngle.value }
                )
            }

            if (unreadCount > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 1.dp)
                ) {
                    if (!reducedMotion) {
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(ErrorCoral.copy(alpha = haloAlpha))
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(ErrorCoral)
                            .border(1.dp, PureWhite, CircleShape)
                    ) {
                        Text(
                            text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                            color = PureWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating Glassmorphic Top Navbar with smooth shrink-on-scroll, clickable nawachif logo,
 * contextual greeting subtitle, and 3 circular frosted utility buttons:
 *  1) Notifications Bell (badge count when unread > 0)
 *  2) Language Globe Circle Toggle (AR / EN)
 *  3) Light / Dark Circle Toggle
 */
@Composable
fun NawashefFloatingTopBar(
    brandTitle: String,
    subtitle: String? = null,
    greetingTitle: String? = null,
    greetingSubtitle: String? = null,
    showBack: Boolean = false,
    themeMode: ThemeMode,
    language: AppLanguage,
    scrollBehavior: NawashefTopBarScrollBehavior? = null,
    unreadNotificationsCount: Int = 0,
    onBack: () -> Unit = {},
    onLogoClick: () -> Unit = {},
    onLanguageSelect: (AppLanguage) -> Unit = {},
    onThemeToggle: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    val rawCollapse = scrollBehavior?.collapseFraction ?: 0f
    val collapse by animateFloatAsState(
        targetValue = rawCollapse,
        animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
        label = "topBarCollapse"
    )
    val isCompact = collapse > 0.45f

    val outerHorizontalPad = lerp(10.dp, 16.dp, collapse)
    val outerVerticalPad = lerp(8.dp, 4.dp, collapse)
    val innerHorizontalPad = lerp(10.dp, 8.dp, collapse)
    val innerVerticalPad = lerp(7.dp, 4.dp, collapse)
    val cornerRadius = lerp(24.dp, 20.dp, collapse)
    val logoSize = lerp(30.dp, 24.dp, collapse)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = outerHorizontalPad, vertical = outerVerticalPad),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = lerp(6.dp, 3.dp, collapse),
                    shape = shape,
                    ambientColor = NavyBlue.copy(alpha = if (glass.isDark) 0.26f else 0.09f),
                    spotColor = PrimaryBlue.copy(alpha = if (glass.isDark) 0.20f else 0.09f)
                )
                .clip(shape)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                    shape = shape
                )
        ) {
            GlassBackdropLayer(
                shape = shape,
                surfaceColor = glass.navBarBackground,
                isElevated = true,
                modifier = Modifier.matchParentSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = innerHorizontalPad, vertical = innerVerticalPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (showBack) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("top_back_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(if (isCompact) 34.dp else 38.dp)
                                    .clip(CircleShape)
                                    .background(glass.glassSurfaceElevated.copy(alpha = 0.80f))
                                    .border(1.dp, glass.glassBorderTop, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isArabic) "رجوع" else "Back",
                                    tint = glass.textPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = brandTitle,
                                color = glass.textPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank() && collapse < 0.75f) {
                                Text(
                                    text = subtitle,
                                    color = glass.textSecondary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.alpha((1f - collapse * 1.4f).coerceIn(0f, 1f))
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onLogoClick)
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("nawashef_home_logo")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_launcher_logo),
                                contentDescription = if (isArabic) "الرئيسية nawachif" else "nawachif Home",
                                modifier = Modifier
                                    .size(logoSize)
                                    .clip(CircleShape)
                                    .border(1.dp, SkyBlue.copy(alpha = 0.45f), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = brandTitle,
                                color = glass.textPrimary,
                                fontSize = if (isCompact) 14.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!greetingTitle.isNullOrBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(if (isCompact) 20.dp else 28.dp)
                                    .background(SkyBlue.copy(alpha = 0.45f))
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = greetingTitle,
                                    color = glass.textPrimary,
                                    fontSize = if (isCompact) 12.sp else 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!greetingSubtitle.isNullOrBlank() && collapse < 0.65f) {
                                    Text(
                                        text = greetingSubtitle,
                                        color = glass.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.alpha((1f - collapse * 1.5f).coerceIn(0f, 1f))
                                    )
                                }
                            }
                        }
                    }
                }

                // End: Strictly 3 circular frosted utility buttons (Notifications Bell, Language Globe, Light/Dark Circle)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-4).dp)
                ) {
                    NotificationsBellButton(
                        unreadCount = unreadNotificationsCount,
                        onClick = onNotificationsClick,
                        compact = isCompact
                    )
                    LanguageCircleToggle(
                        isArabic = isArabic,
                        onLanguageSelect = onLanguageSelect,
                        compact = isCompact
                    )
                    ThemeCircleToggle(
                        themeMode = themeMode,
                        onToggle = onThemeToggle,
                        compact = isCompact
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingGlassBottomBar(
    selectedTab: MainNavTab?,
    onTabSelected: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val barShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (glass.isDark) 8.dp else 6.dp,
                    shape = barShape,
                    ambientColor = NavyBlue.copy(alpha = 0.14f),
                    spotColor = PrimaryBlue.copy(alpha = 0.14f)
                )
                .clip(barShape)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                    shape = barShape
                )
        ) {
            GlassBackdropLayer(
                shape = barShape,
                surfaceColor = glass.navBarBackground,
                isElevated = true,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Strictly 4 sections in reading order: ملفي، المجتمع، الماسح، أدائي
                MainNavTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    val scale by animateFloatAsState(
                        targetValue = if (!reducedMotion && isSelected) 1.05f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navScale_${tab.route}"
                    )
                    val pillPadding by animateDpAsState(
                        targetValue = if (isSelected) 8.dp else 6.dp,
                        animationSpec = tween(if (reducedMotion) 0 else 200),
                        label = "navPad_${tab.route}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            PrimaryBlue.copy(alpha = if (glass.isDark) 0.42f else 0.16f),
                                            SkyBlue.copy(alpha = if (glass.isDark) 0.22f else 0.08f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { onTabSelected(tab) }
                            .padding(vertical = 5.dp, horizontal = pillPadding)
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = if (isArabic) tab.arLabel else tab.enLabel,
                            tint = if (isSelected) glass.accent else glass.textSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(scale)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) tab.arLabel else tab.enLabel,
                            color = if (isSelected) glass.accent else glass.textSecondary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(SkyBlue, Color(0xFF5AE2FF), SkyBlue)))
                            )
                        } else {
                            Spacer(Modifier.height(3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedCalorieRing(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    val safeTarget = target.coerceAtLeast(1)
    val rawProgress = (consumed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1.15f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceAtMost(1f),
        animationSpec = tween(if (reducedMotion) 0 else 750, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )
    val animatedCalories by animateIntAsState(
        targetValue = consumed,
        animationSpec = tween(if (reducedMotion) 0 else 650),
        label = "caloriesCounter"
    )

    val isOver = consumed > safeTarget
    val ringColor = if (isOver) glass.warning else Color(0xFF42D7FF)

    Box(
        modifier = modifier.size(152.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 13.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SkyBlue.copy(alpha = if (glass.isDark) 0.16f else 0.10f),
                        Color.Transparent
                    )
                )
            )

            drawArc(
                color = glass.accentSoft.copy(alpha = if (glass.isDark) 0.45f else 0.88f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(SkyBlue, ringColor, PrimaryBlue, SkyBlue)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFFFB24D),
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = "%,d".format(animatedCalories),
                color = glass.textPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "/ %,d".format(safeTarget),
                color = glass.textSecondary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (isArabic) "سعرة" else "kcal",
                color = glass.textSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun GlassMacroBar(
    label: String,
    current: Double,
    target: Int,
    unit: String,
    color: Color,
    icon: ImageVector? = null,
    iconTint: Color = color,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val progress = (current / target.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(if (reducedMotion) 0 else 550),
        label = "macro_$label"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = label,
                    color = glass.textPrimary,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${current.toInt()} / $target $unit",
                color = glass.textSecondary,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(glass.accentSoft.copy(alpha = if (glass.isDark) 0.45f else 0.9f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(color, Color(0xFF42D7FF))))
            )
        }
    }
}

@Composable
fun GlassSkeletonCard(
    modifier: Modifier = Modifier,
    height: Dp = 110.dp
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val alpha = if (reducedMotion) {
        0.5f
    } else {
        val infinite = rememberInfiniteTransition(label = "skeleton")
        val a by infinite.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "skeletonAlpha"
        )
        a
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(14.dp))
                .background(glass.accent.copy(alpha = alpha * 0.28f))
        )
    }
}
