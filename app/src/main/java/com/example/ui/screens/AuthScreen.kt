package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.ui.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.NawashefAtmosphericBackground
import com.example.ui.components.ShifoMascotMood
import com.example.ui.components.ShifoMascotOrb
import com.example.ui.components.Soft3DGlassIconBadge
import com.example.ui.components.SoftBlendedImage
import com.example.ui.components.SplashFloatingAccents
import com.example.ui.components.ThemeCircleToggle
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import kotlinx.coroutines.launch

private const val INTRO_SLIDE_COUNT = 5

@Composable
fun AuthScreen(
    themeMode: ThemeMode,
    language: AppLanguage,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onBrowseAsGuest: () -> Unit = {},
    onOpenPremiumPreview: (() -> Unit)? = null,
    onCompleteOnboardingSlides: (() -> Unit)? = null,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(reducedMotion) }
    var showLegalSheet by remember { mutableStateOf(false) }
    var showPremiumInfoSheet by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { INTRO_SLIDE_COUNT })

    LaunchedEffect(Unit) {
        visible = true
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = { },
            scope = scope
        )
    }

    fun jumpToPage(target: Int) {
        scope.launch {
            val bounded = target.coerceIn(0, INTRO_SLIDE_COUNT - 1)
            if (reducedMotion) pagerState.scrollToPage(bounded) else pagerState.animateScrollToPage(bounded)
        }
    }

    fun finishIntroSlides() {
        when {
            onCompleteOnboardingSlides != null -> onCompleteOnboardingSlides()
            else -> onBrowseAsGuest()
        }
    }

    val isSlideOneHero = pagerState.currentPage == 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isSlideOneHero) {
                    Brush.verticalGradient(listOf(DeepNavy, NavyBlue, DeepNavy))
                } else {
                    Brush.verticalGradient(listOf(glass.bgTop, glass.bgMid, glass.bgBottom))
                }
            )
    ) {
        if (isSlideOneHero) {
            SplashFloatingAccents(modifier = Modifier.fillMaxSize())
        } else {
            NawashefAtmosphericBackground {
                SplashFloatingAccents()
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Utility & Skip Bar inside safe area insets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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

                if (pagerState.currentPage > 0) {
                    Surface(
                        onClick = { finishIntroSlides() },
                        shape = RoundedCornerShape(50),
                        color = glass.glassSurfaceElevated.copy(alpha = if (glass.isDark) 0.72f else 0.88f),
                        border = BorderStroke(1.dp, glass.glassBorderTop),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("auth_onboarding_skip_button")
                    ) {
                        Text(
                            text = if (isArabic) "تخطي" else "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            // Full 5-Slide Interactive Pager with Smooth Parallax & Blended Imagery
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("auth_onboarding_pager")
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .coerceIn(-1.2f, 1.2f)
                when (page) {
                    0 -> SlideOneHero(isArabic = isArabic, pageOffset = pageOffset)
                    1 -> SlideTwoCaloriesGraphic(isArabic = isArabic, pageOffset = pageOffset)
                    2 -> SlideThreeRecipesGraphic(isArabic = isArabic, pageOffset = pageOffset)
                    3 -> SlideFourCommunityGraphic(isArabic = isArabic, pageOffset = pageOffset)
                    else -> SlideFiveShifoGraphic(isArabic = isArabic, pageOffset = pageOffset)
                }
            }

            // Bottom Pagination Dots + Frosted CTA Pill + Legal/Copyright Footer
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + slideInVertically { if (reducedMotion) 0 else it / 16 }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(INTRO_SLIDE_COUNT) { index ->
                                val isCurrent = pagerState.currentPage == index
                                val dotWidth by animateDpAsState(
                                    targetValue = if (isCurrent) 24.dp else 8.dp,
                                    animationSpec = tween(if (reducedMotion) 0 else 220),
                                    label = "dotW_$index"
                                )
                                val activeDotColor = when {
                                    isSlideOneHero -> PureWhite
                                    glass.isDark -> SuccessMint
                                    else -> PrimaryBlue
                                }
                                val inactiveDotColor = if (isSlideOneHero) {
                                    PureWhite.copy(alpha = 0.35f)
                                } else {
                                    glass.textSecondary.copy(alpha = 0.28f)
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { jumpToPage(index) }
                                        .padding(vertical = 8.dp)
                                        .testTag("auth_slide_dot_$index"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(if (isCurrent) activeDotColor else inactiveDotColor)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        val ctaLabel = when (pagerState.currentPage) {
                            0 -> if (isArabic) "اكتشف" else "Discover"
                            INTRO_SLIDE_COUNT - 1 -> if (isArabic) "لنبدأ" else "Let's Start"
                            else -> if (isArabic) "التالي" else "Next"
                        }

                        val buttonBrush = if (isSlideOneHero) {
                            Brush.horizontalGradient(listOf(PureWhite, IceBlue))
                        } else if (glass.isDark) {
                            Brush.horizontalGradient(listOf(PrimaryBlue, NavyBlue))
                        } else {
                            Brush.horizontalGradient(listOf(NavyBlue, Color(0xFF154B74)))
                        }
                        val buttonTextColor = if (isSlideOneHero) DeepNavy else PureWhite

                        Surface(
                            onClick = {
                                if (!isLoading) {
                                    if (pagerState.currentPage < INTRO_SLIDE_COUNT - 1) {
                                        jumpToPage(pagerState.currentPage + 1)
                                    } else {
                                        finishIntroSlides()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(
                                1.25.dp,
                                if (isSlideOneHero) PureWhite.copy(alpha = 0.92f)
                                else SkyBlue.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .minimumInteractiveComponentSize()
                                .shadow(
                                    elevation = 12.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = if (isSlideOneHero) DeepNavy else PrimaryBlue,
                                    spotColor = if (isSlideOneHero) DeepNavy else NavyBlue
                                )
                                .clip(RoundedCornerShape(50))
                                .background(buttonBrush)
                                .testTag("start_journey_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 22.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = buttonTextColor,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = ctaLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = buttonTextColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = buttonTextColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        if (!errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = errorMessage!!,
                                color = if (isSlideOneHero) Color(0xFFFFB3B9) else glass.error,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showLegalSheet = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("auth_legal_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Gavel,
                                    contentDescription = null,
                                    tint = if (isSlideOneHero) PureWhite.copy(alpha = 0.78f) else glass.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isArabic) "الخصوصية والشروط" else "Privacy & Terms",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSlideOneHero) PureWhite.copy(alpha = 0.82f) else glass.textSecondary
                                )
                            }
                        }

                        Text(
                            text = stringResource(id = R.string.yanson_copyright_notice),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSlideOneHero) {
                                PureWhite.copy(alpha = 0.72f)
                            } else {
                                glass.textSecondary.copy(alpha = 0.82f)
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                                .testTag("auth_yanson_copyright")
                        )
                    }
                }
            }
        }
    }

    if (showLegalSheet) {
        LegalAndPrivacyBottomSheet(isArabic = isArabic, onDismiss = { showLegalSheet = false })
    }

    if (showPremiumInfoSheet) {
        SubscriptionBottomSheet(
            account = null,
            subscription = null,
            paymentTransactionsState = UiState.Success(emptyList()),
            payTabsCheckout = null,
            isArabic = isArabic,
            onStartCheckout = {
                showPremiumInfoSheet = false
                finishIntroSlides()
            },
            onVerifyPayment = {},
            onCancelSubscription = {},
            onClearCheckout = {},
            onDismiss = { showPremiumInfoSheet = false }
        )
    }
}

@Composable
private fun rememberCalmFloat(rangeDp: Float = 5f, durationMs: Int = 3600): Float {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return 0f
    val inf = rememberInfiniteTransition(label = "calmFloat")
    return inf.animateFloat(
        initialValue = -rangeDp,
        targetValue = rangeDp,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatDp"
    ).value
}

@Composable
private fun SlideOneHero(isArabic: Boolean, pageOffset: Float) {
    val reducedMotion = LocalReducedMotion.current
    val floatY = rememberCalmFloat(rangeDp = 4f, durationMs = 4200)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val bowlHeight = (maxHeight * 0.56f).coerceIn(210.dp, 380.dp)

        // Seamless edge-feathered food photography melting directly into Deep Navy without hard edges
        SoftBlendedImage(
            painter = painterResource(id = R.drawable.img_hero_meal),
            contentDescription = if (isArabic) "طبق نواشف الصحي" else "nawachif healthy bowl",
            parallaxFraction = pageOffset,
            tintOverlay = DeepNavy.copy(alpha = 0.42f),
            topFadeStop = 0.24f,
            bottomFadeStart = 0.62f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(bowlHeight)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(Modifier.height(6.dp))

            // Frosted Glass Logo Halo Card
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.12f),
                border = BorderStroke(
                    1.25.dp,
                    Brush.linearGradient(listOf(PureWhite.copy(alpha = 0.55f), SkyBlue.copy(alpha = 0.35f)))
                ),
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        if (!reducedMotion) translationY = floatY * 0.5f
                    }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.size(72.dp)) {
                        val w = size.width
                        val h = size.height
                        val hatPath = Path().apply {
                            moveTo(w * 0.28f, h * 0.72f)
                            lineTo(w * 0.28f, h * 0.52f)
                            cubicTo(w * 0.14f, h * 0.48f, w * 0.14f, h * 0.25f, w * 0.34f, h * 0.26f)
                            cubicTo(w * 0.38f, h * 0.10f, w * 0.62f, h * 0.10f, w * 0.66f, h * 0.26f)
                            cubicTo(w * 0.86f, h * 0.25f, w * 0.86f, h * 0.48f, w * 0.72f, h * 0.52f)
                            lineTo(w * 0.72f, h * 0.72f)
                            close()
                        }
                        drawPath(
                            path = hatPath,
                            color = PureWhite,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawLine(
                            color = PureWhite,
                            start = Offset(w * 0.28f, h * 0.62f),
                            end = Offset(w * 0.72f, h * 0.62f),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = SuccessMint,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-10).dp, y = (-12).dp)
                            .size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "nawachif",
                style = MaterialTheme.typography.displaySmall,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isArabic) "أكل صحي .. حياة أفضل" else "Eat healthy .. Live better",
                style = MaterialTheme.typography.titleMedium,
                color = IceBlue.copy(alpha = 0.94f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SlideTwoCaloriesGraphic(isArabic: Boolean, pageOffset: Float) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatY = rememberCalmFloat(rangeDp = 5f, durationMs = 3400)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stageHeight = (maxHeight * 0.55f).coerceIn(200.dp, 285.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight),
                contentAlignment = Alignment.Center
            ) {
                // Softly feathered background photo — no borders!
                SoftBlendedImage(
                    painter = painterResource(id = R.drawable.img_slide_scanner),
                    contentDescription = null,
                    parallaxFraction = pageOffset,
                    tintOverlay = glass.bgMid.copy(alpha = 0.68f),
                    topFadeStop = 0.25f,
                    bottomFadeStart = 0.65f,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height((stageHeight * 0.85f))
                )

                // Floating Glass Side Analytics Mini-Card
                GlassCard(
                    elevated = true,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-6).dp, y = (-16).dp)
                        .size(width = 94.dp, height = 102.dp)
                        .graphicsLayer {
                            if (!reducedMotion) {
                                translationY = -floatY * 0.7f
                                translationX = -pageOffset * 18.dp.toPx()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        listOf(0.38f, 0.58f, 0.88f, 0.66f).forEachIndexed { i, ratio ->
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height((60 * ratio).dp)
                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                    .background(if (i == 2) SuccessMint else PrimaryBlue)
                            )
                        }
                    }
                }

                // Center Frosted Glass Calorie Gauge Card
                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier
                        .size(width = 188.dp, height = 240.dp)
                        .graphicsLayer {
                            if (!reducedMotion) {
                                translationY = floatY * 0.45f
                                translationX = -pageOffset * 10.dp.toPx()
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(glass.textSecondary.copy(alpha = 0.25f))
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(130.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 12.dp.toPx()
                                val inset = stroke / 2f
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                drawArc(
                                    color = glass.accentSoft,
                                    startAngle = 140f,
                                    sweepAngle = 260f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(SuccessMint, SkyBlue, PrimaryBlue)),
                                    startAngle = 140f,
                                    sweepAngle = 195f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = GoldPremium,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "750",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isArabic) "سعرة حرارية" else "Calories",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = glass.accentSoft.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArabic) "بروتين 38غ • كارب 54غ" else "P 38g • C 54g",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.accent,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }

                // Floating 3D Glass Eco Badge
                Soft3DGlassIconBadge(
                    icon = Icons.Rounded.Eco,
                    accentColor = SuccessGreen,
                    size = 54.dp,
                    iconSize = 26.dp,
                    cornerRadius = 27.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 18.dp, y = (-8).dp)
                        .graphicsLayer {
                            if (!reducedMotion) {
                                translationY = -floatY * 0.8f
                                translationX = pageOffset * 14.dp.toPx()
                            }
                        }
                )
            }

            SlideEditorialCopy(
                title = if (isArabic) "احسب سعراتك\nوبناء غذائك الذكي" else "Track Calories\n& Smart Nutrition",
                subtitle = if (isArabic) {
                    "مع نواشف والماسح الذكي تعرف على قيم وجباتك بدقة"
                } else {
                    "Discover exact nutrition values and smart portions effortlessly"
                }
            )
        }
    }
}

@Composable
private fun SlideThreeRecipesGraphic(isArabic: Boolean, pageOffset: Float) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatY = rememberCalmFloat(rangeDp = 5f, durationMs = 3800)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stageHeight = (maxHeight * 0.55f).coerceIn(200.dp, 285.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight),
                contentAlignment = Alignment.Center
            ) {
                // Soft edge-feathered background glow veil
                SoftBlendedImage(
                    painter = painterResource(id = R.drawable.img_slide_recipes),
                    contentDescription = null,
                    parallaxFraction = pageOffset,
                    tintOverlay = glass.bgMid.copy(alpha = 0.65f),
                    topFadeStop = 0.25f,
                    bottomFadeStart = 0.68f,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(stageHeight * 0.88f)
                )

                // Back left tilted frosted photo (soft gradient feathering, no thick solid border!)
                Box(
                    modifier = Modifier
                        .offset(x = (-54).dp, y = (-8).dp)
                        .rotate(-10f)
                        .size(138.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationX = -pageOffset * 20.dp.toPx()
                        }
                ) {
                    SoftBlendedImage(
                        painter = painterResource(id = R.drawable.img_recipe_salmon),
                        contentDescription = null,
                        animateBreathing = false,
                        topFadeStop = 0.14f,
                        bottomFadeStart = 0.78f,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                // Back right tilted frosted photo
                Box(
                    modifier = Modifier
                        .offset(x = 54.dp, y = 6.dp)
                        .rotate(10f)
                        .size(138.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationX = pageOffset * 18.dp.toPx()
                        }
                ) {
                    SoftBlendedImage(
                        painter = painterResource(id = R.drawable.food_grilled_bowl_1796849263737),
                        contentDescription = null,
                        animateBreathing = false,
                        topFadeStop = 0.14f,
                        bottomFadeStart = 0.78f,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                // Center Glass Recipe Dish with soft feathering & subtle specular rim
                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(4.dp),
                    modifier = Modifier
                        .offset(y = 10.dp)
                        .size(176.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationY = floatY * 0.45f
                        }
                ) {
                    SoftBlendedImage(
                        painter = painterResource(id = R.drawable.img_hero_meal),
                        contentDescription = if (isArabic) "وصفات صحية متنوعة" else "Healthy recipes collage",
                        topFadeStop = 0.10f,
                        bottomFadeStart = 0.85f,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )
                }

                // Floating 3D Heart Badge
                Soft3DGlassIconBadge(
                    icon = Icons.Rounded.Favorite,
                    accentColor = ErrorCoral,
                    size = 48.dp,
                    iconSize = 23.dp,
                    cornerRadius = 24.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-72).dp, y = (-12).dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationY = -floatY * 0.75f
                        }
                )
            }

            SlideEditorialCopy(
                title = if (isArabic) "اكتشف وصفات شهية\nومتنوعة" else "Discover Delicious\n& Diverse Recipes",
                subtitle = if (isArabic) {
                    "وصفات شرقية وغربية صحية متوافقة مع ذوقك وحساسياتك"
                } else {
                    "Healthy recipes tailored cleanly to your tastes and allergies"
                }
            )
        }
    }
}

@Composable
private fun SlideFourCommunityGraphic(isArabic: Boolean, pageOffset: Float) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatY = rememberCalmFloat(rangeDp = 4.5f, durationMs = 3900)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stageHeight = (maxHeight * 0.55f).coerceIn(200.dp, 285.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight),
                contentAlignment = Alignment.Center
            ) {
                SoftBlendedImage(
                    painter = painterResource(id = R.drawable.img_slide_community),
                    contentDescription = null,
                    parallaxFraction = pageOffset,
                    tintOverlay = glass.bgMid.copy(alpha = 0.66f),
                    topFadeStop = 0.25f,
                    bottomFadeStart = 0.68f,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(stageHeight * 0.88f)
                )

                // Center Frosted Glass Community Message Bubble
                GlassCard(
                    elevated = true,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                    modifier = Modifier
                        .offset(y = 10.dp)
                        .size(width = 172.dp, height = 104.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationY = floatY * 0.35f
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(SkyBlue.copy(alpha = 0.52f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.42f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.56f)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(SuccessMint.copy(alpha = 0.48f))
                        )
                    }
                }

                Soft3DGlassIconBadge(
                    icon = Icons.Rounded.Favorite,
                    accentColor = ErrorCoral,
                    size = 50.dp,
                    iconSize = 23.dp,
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 18.dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationY = -floatY * 0.65f
                        }
                )

                CommunityAvatarCircle(
                    tint = PrimaryBlue,
                    size = 60.dp,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 22.dp, y = (-36).dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationX = -pageOffset * 16.dp.toPx()
                        }
                )
                CommunityAvatarCircle(
                    tint = SuccessGreen,
                    size = 62.dp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-22).dp, y = (-30).dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationX = pageOffset * 16.dp.toPx()
                        }
                )
                CommunityAvatarCircle(
                    tint = NavyBlue,
                    size = 56.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-30).dp, y = (-14).dp)
                )

                Icon(
                    imageVector = Icons.Rounded.Eco,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 26.dp, y = (-14).dp)
                        .size(32.dp)
                        .rotate(-22f)
                )
            }

            SlideEditorialCopy(
                title = if (isArabic) "انضم لمجتمع نواشف" else "Join nawachif\nCommunity",
                subtitle = if (isArabic) {
                    "شارك وصفاتك الصحية واحصل على إلهام يومي من مجتمعنا"
                } else {
                    "Share healthy recipes and get inspired by our community"
                }
            )
        }
    }
}

@Composable
private fun CommunityAvatarCircle(
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(2.dp, PureWhite.copy(alpha = 0.85f)),
        modifier = modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = tint, spotColor = tint)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(tint.copy(alpha = 0.9f), SkyBlue.copy(alpha = 0.72f))
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(size * 0.48f)
            )
        }
    }
}

@Composable
private fun SlideFiveShifoGraphic(isArabic: Boolean, pageOffset: Float) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatY = rememberCalmFloat(rangeDp = 4f, durationMs = 3600)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val stageHeight = (maxHeight * 0.50f).coerceIn(190.dp, 260.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight),
                contentAlignment = Alignment.Center
            ) {
                SoftBlendedImage(
                    painter = painterResource(id = R.drawable.food_avocado_labneh_1796849255502),
                    contentDescription = null,
                    parallaxFraction = pageOffset,
                    tintOverlay = glass.bgMid.copy(alpha = 0.68f),
                    topFadeStop = 0.24f,
                    bottomFadeStart = 0.66f,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(stageHeight * 0.90f)
                )

                ShifoMascotOrb(
                    size = 154.dp,
                    mood = ShifoMascotMood.SPEAKING,
                    modifier = Modifier.offset(y = (-16).dp)
                )

                // Floating Glass Action Preview Strip showing Value + Next Customization Step
                GlassCard(
                    elevated = true,
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-4).dp)
                        .graphicsLayer {
                            if (!reducedMotion) translationY = -floatY * 0.5f
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = SkyBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isArabic) {
                                "الخطوة التالية: خصّص هدفك وحساسياتك"
                            } else {
                                "Next: Customize goals & allergies"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            SlideEditorialCopy(
                title = if (isArabic) "استمتع بمساعدك\nالذكي شيفو" else "Enjoy Your Smart\nAssistant Shifo",
                subtitle = if (isArabic) {
                    "حدّد هدفك وحساسياتك في دقائق لتحصل على خطة ووصفات مفصّلة لك"
                } else {
                    "Set your goals & allergies in seconds for a plan tailored to you"
                }
            )
        }
    }
}

@Composable
private fun SlideEditorialCopy(
    title: String,
    subtitle: String
) {
    val glass = LocalGlassColors.current
    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontSize = 27.sp,
            lineHeight = 35.sp,
            color = glass.textPrimary,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
