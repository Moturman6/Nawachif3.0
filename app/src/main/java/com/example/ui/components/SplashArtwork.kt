package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessMint

enum class ShifoMascotMood {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

@Composable
fun ShifoMascotOrb(
    size: Dp,
    mood: ShifoMascotMood = ShifoMascotMood.IDLE,
    audioAmplitude: Float = 0f,
    reactiveKey: Any? = null,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current

    val reactiveBounce = remember { Animatable(1f) }
    LaunchedEffect(reactiveKey) {
        if (!reducedMotion && reactiveKey != null) {
            reactiveBounce.snapTo(1.12f)
            reactiveBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    val auraColor by animateColorAsState(
        targetValue = when (mood) {
            ShifoMascotMood.IDLE -> SkyBlue
            ShifoMascotMood.LISTENING -> Color(0xFF38BDF8)
            ShifoMascotMood.THINKING -> Color(0xFFF3B73F)
            ShifoMascotMood.SPEAKING -> SuccessMint
        },
        animationSpec = tween(if (reducedMotion) 0 else 280),
        label = "shifoAuraColor"
    )

    val breathScale: Float
    val floatOffsetY: Float
    val headTiltDeg: Float
    val pulseProgress: Float
    if (reducedMotion) {
        breathScale = 1f
        floatOffsetY = 0f
        headTiltDeg = 0f
        pulseProgress = 0.25f
    } else {
        val infinite = rememberInfiniteTransition(label = "shifoOrbAnim")
        breathScale = infinite.animateFloat(
            initialValue = 0.975f,
            targetValue = when (mood) {
                ShifoMascotMood.SPEAKING -> 1.06f
                ShifoMascotMood.LISTENING -> 1.04f
                else -> 1.025f
            },
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (mood) {
                        ShifoMascotMood.SPEAKING -> 520
                        ShifoMascotMood.LISTENING -> 850
                        else -> 2100
                    },
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shifoBreath"
        ).value

        floatOffsetY = infinite.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shifoFloatY"
        ).value

        headTiltDeg = infinite.animateFloat(
            initialValue = -2.0f,
            targetValue = 2.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shifoTilt"
        ).value

        pulseProgress = infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shifoRingPulse"
        ).value
    }

    val liveBoost by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else audioAmplitude.coerceIn(0f, 1f) * 0.08f,
        animationSpec = tween(90),
        label = "shifoVoiceScale"
    )

    Box(
        modifier = modifier.size(size + 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (size.toPx() / 2f)
            // Soft radial cyan glow backdrop
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = 0.42f), Color.Transparent),
                    center = center,
                    radius = baseRadius * 1.52f
                ),
                center = center,
                radius = baseRadius * 1.52f
            )
            // Concentric Cyan energy rings (subtle when IDLE, vigorous when active)
            if (!reducedMotion) {
                val maxExpand = if (mood == ShifoMascotMood.IDLE) 0.24f else 0.42f
                val ringRadius = baseRadius * (1.03f + pulseProgress * maxExpand)
                val ringAlpha = (1f - pulseProgress) * if (mood == ShifoMascotMood.IDLE) 0.44f else 0.78f
                drawCircle(
                    color = auraColor.copy(alpha = ringAlpha),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = if (mood == ShifoMascotMood.IDLE) 2.dp.toPx() else 3.dp.toPx())
                )
                if (mood == ShifoMascotMood.THINKING) {
                    drawArc(
                        color = auraColor.copy(alpha = 0.85f),
                        startAngle = pulseProgress * 360f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(center.x - baseRadius * 1.12f, center.y - baseRadius * 1.12f),
                        size = androidx.compose.ui.geometry.Size(baseRadius * 2.24f, baseRadius * 2.24f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val s = (breathScale + liveBoost) * reactiveBounce.value
                    scaleX = s
                    scaleY = s
                    translationY = floatOffsetY
                    rotationZ = headTiltDeg
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding((size * 0.08f).coerceAtLeast(2.dp))
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                auraColor.copy(alpha = 0.24f),
                                PrimaryBlue.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(
                        width = if (size >= 80.dp) 1.5.dp else 1.dp,
                        color = auraColor.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
            )
            Image(
                painter = painterResource(id = R.drawable.shifo_mascot_logo),
                contentDescription = "Shifo Mascot",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            if (mood == ShifoMascotMood.LISTENING || mood == ShifoMascotMood.SPEAKING) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .size((size * 0.30f).coerceAtLeast(14.dp))
                        .clip(CircleShape)
                        .background(auraColor)
                        .border(1.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = DeepNavy,
                        modifier = Modifier.size((size * 0.18f).coerceAtLeast(9.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingShifoQuickButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current
    val pulseScale = if (reducedMotion) 1f else {
        val inf = rememberInfiniteTransition(label = "fabShifo")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "fabScale"
        ).value
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .scale(pulseScale)
            .size(58.dp)
            .shadow(14.dp, CircleShape, ambientColor = NavyBlue, spotColor = SkyBlue)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(PrimaryBlue, NavyBlue)))
            .border(1.8.dp, SkyBlue.copy(alpha = 0.85f), CircleShape)
            .clickable(onClick = onClick)
            .testTag("open_shifo_fab")
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = if (isArabic) "افتح مساعد شيفو" else "Open Shifo AI Assistant",
            tint = PureWhite,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun SplashFloatingAccents(modifier: Modifier = Modifier) {
    val reducedMotion = LocalReducedMotion.current
    val drift = if (reducedMotion) 0f else {
        val inf = rememberInfiniteTransition(label = "splashLeaf")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(8000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "leafDrift"
        ).value
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 0.55f }
    ) {
        val w = size.width
        val h = size.height
        val leafColor = SkyBlue.copy(alpha = 0.24f)
        val accentMint = SuccessMint.copy(alpha = 0.24f)
        val sparkColor = PureWhite.copy(alpha = 0.26f)

        fun drawLeaf(cx: Float, cy: Float, radius: Float, tint: Color) {
            val path = Path().apply {
                moveTo(cx, cy - radius)
                quadraticTo(cx + radius, cy, cx, cy + radius)
                quadraticTo(cx - radius, cy, cx, cy - radius)
                close()
            }
            drawPath(path = path, color = tint)
        }

        drawCircle(
            color = SkyBlue.copy(alpha = 0.12f),
            radius = 52.dp.toPx(),
            center = Offset(w * (0.16f + drift * 0.03f), h * (0.24f - drift * 0.02f)),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            color = accentMint.copy(alpha = 0.16f),
            radius = 38.dp.toPx(),
            center = Offset(w * (0.84f - drift * 0.03f), h * (0.68f + drift * 0.02f)),
            style = Stroke(width = 1.25.dp.toPx())
        )

        drawLeaf(w * 0.12f, h * (0.16f + drift * 0.03f), 18.dp.toPx(), accentMint)
        drawLeaf(w * 0.88f, h * (0.22f - drift * 0.03f), 22.dp.toPx(), leafColor)
        drawLeaf(w * 0.09f, h * (0.72f - drift * 0.025f), 16.dp.toPx(), leafColor)
        drawLeaf(w * 0.89f, h * (0.79f + drift * 0.025f), 20.dp.toPx(), accentMint)

        // Glowing cyan/mint floating micro particles
        drawCircle(sparkColor, radius = 3.dp.toPx(), center = Offset(w * 0.24f, h * (0.28f - drift * 0.02f)))
        drawCircle(SkyBlue.copy(alpha = 0.35f), radius = 4.dp.toPx(), center = Offset(w * 0.78f, h * (0.35f + drift * 0.02f)))
        drawCircle(accentMint, radius = 3.5.dp.toPx(), center = Offset(w * 0.68f, h * (0.15f + drift * 0.015f)))
        drawCircle(sparkColor, radius = 2.5.dp.toPx(), center = Offset(w * 0.30f, h * (0.82f - drift * 0.02f)))
    }
}
