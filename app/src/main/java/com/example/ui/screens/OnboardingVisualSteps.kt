package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActivityLevel
import com.example.data.model.DetailedGoalOption
import com.example.data.model.DietaryStyleOption
import com.example.data.model.Gender
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionCalculator
import com.example.data.model.PreferenceChoice
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.Soft3DGlassIconBadge
import com.example.ui.components.SoftBlendedImage
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.NavyBlue
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.WarningAmber

@Composable
fun OnboardingQuestionBanner(
    icon: ImageVector,
    question: String,
    subtitle: String,
    accentColor: Color = SkyBlue,
    @DrawableRes illustrationResId: Int? = null,
    kickerLabel: String? = null,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val floatTransition = if (reducedMotion) null else rememberInfiniteTransition(label = "editorial3dFloat")
    val floatY = floatTransition?.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroFloatY"
    )?.value ?: 0f
    val floatTilt = floatTransition?.animateFloat(
        initialValue = -1.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroTilt"
    )?.value ?: 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = if (reducedMotion) tween(0) else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (illustrationResId != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft ambient radial glow behind the 3D food composition
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            if (!reducedMotion) {
                                translationY = -floatY * 0.6f + (scrollParallaxPx() * 0.08f).coerceIn(-20f, 20f)
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    accentColor.copy(alpha = if (glass.isDark) 0.28f else 0.18f),
                                    PrimaryBlue.copy(alpha = if (glass.isDark) 0.14f else 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Edge-feathered 3D Food Illustration with floating & GPU parallax transform
                SoftBlendedImage(
                    painter = painterResource(id = illustrationResId),
                    contentDescription = question,
                    animateBreathing = true,
                    tintOverlay = glass.bgMid.copy(alpha = if (glass.isDark) 0.18f else 0.06f),
                    topFadeStop = 0.18f,
                    bottomFadeStart = 0.72f,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (!reducedMotion) {
                                translationY = floatY + (scrollParallaxPx() * 0.16f).coerceIn(-36f, 36f)
                                rotationZ = floatTilt
                            }
                        }
                )
            }
        }

        GlassCard(
            elevated = true,
            selectedGlow = illustrationResId != null,
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (illustrationResId != null) 0.dp else 0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Soft3DGlassIconBadge(
                        icon = icon,
                        accentColor = accentColor,
                        size = 46.dp,
                        iconSize = 22.dp,
                        cornerRadius = 15.dp
                    )
                    if (!kickerLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = glass.accentSoft.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f))
                        ) {
                            Text(
                                text = kickerLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Text(
                    text = question,
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun OnboardingGlowingOptionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTint: Color = SkyBlue,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    val cardScale by animateFloatAsState(
        targetValue = if (!reducedMotion && selected) 1.018f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "optCardScale"
    )
    val tintAnimated by animateColorAsState(
        targetValue = if (selected) SuccessMint else iconTint,
        animationSpec = tween(if (reducedMotion) 0 else 220),
        label = "optTint"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (selected) 0.42f else 0f,
        animationSpec = tween(if (reducedMotion) 0 else 240),
        label = "optGlow"
    )

    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(SuccessMint, SkyBlue, PrimaryBlue))
    } else {
        Brush.horizontalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
    }
    val containerBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(
                SuccessGreen.copy(alpha = if (glass.isDark) 0.46f else 0.16f),
                PrimaryBlue.copy(alpha = if (glass.isDark) 0.38f else 0.15f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                glass.glassSurfaceElevated.copy(alpha = if (glass.isDark) 0.72f else 0.88f),
                glass.glassSurface.copy(alpha = if (glass.isDark) 0.58f else 0.74f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (selected) 10.dp else 2.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = if (selected) SuccessMint.copy(alpha = glowAlpha) else DeepNavy.copy(alpha = 0.14f),
                spotColor = if (selected) SkyBlue.copy(alpha = glowAlpha) else PrimaryBlue.copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(containerBrush)
            .border(
                width = if (selected) 1.75.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Soft3DGlassIconBadge(
                    icon = icon,
                    accentColor = tintAnimated,
                    size = 44.dp,
                    iconSize = 21.dp,
                    cornerRadius = 14.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = glass.textPrimary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessMint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun OnboardingQ1GoalStep(
    isArabic: Boolean,
    selectedDetailedGoal: String,
    previewTargets: NutritionCalculator.DailyTargets,
    onSelectDetailedGoal: (DetailedGoalOption) -> Unit,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    val iconsMap = remember {
        mapOf(
            "LOSE_WEIGHT" to (Icons.Rounded.Scale to SuccessMint),
            "GAIN_WEIGHT" to (Icons.Rounded.LocalDining to GoldPremium),
            "GAIN_MUSCLE" to (Icons.Rounded.FitnessCenter to SkyBlue),
            "MAINTAIN" to (Icons.Rounded.Spa to SkyBlue),
            "IMPROVE_HEALTH" to (Icons.Rounded.Eco to SuccessMint),
            "ORGANIZE_NUTRITION" to (Icons.Rounded.CalendarMonth to PrimaryBlue),
            "LIVE_HEALTHIER" to (Icons.Rounded.Favorite to SkyBlue),
            "BOOST_ENERGY" to (Icons.Rounded.WbSunny to GoldPremium)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = Icons.Rounded.Flag,
            question = if (isArabic) "ما هو هدفك الرئيسي؟" else "What is your main goal?",
            subtitle = if (isArabic) {
                "ساعدنا في تخصيص تجربتك الغذائية ووصفاتك بشكل أدق"
            } else {
                "Help us tailor your meals, recipes, and targets accurately"
            },
            accentColor = SkyBlue,
            illustrationResId = R.drawable.pref_q1_goal_1797578825263,
            kickerLabel = if (isArabic) "01 • هدفك الغذائي" else "01 • Nutrition Goal",
            scrollParallaxPx = scrollParallaxPx
        )

        NawashefDiscoveryCatalog.detailedGoalChoices.forEach { option ->
            val (icon, tint) = iconsMap[option.code] ?: (Icons.Rounded.Flag to SkyBlue)
            val selected = selectedDetailedGoal.equals(option.code, ignoreCase = true)
            OnboardingGlowingOptionCard(
                title = if (isArabic) option.arLabel else option.enLabel,
                icon = icon,
                iconTint = tint,
                selected = selected,
                onClick = { onSelectDetailedGoal(option) },
                testTag = "onboarding_q1_${option.code}"
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(glass.accentSoft.copy(alpha = 0.6f))
                .border(1.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "التقدير اليومي المبدئي:" else "Baseline Daily Target:",
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) {
                        "${previewTargets.calories} سعرة • بروتين ${previewTargets.proteinG}g"
                    } else {
                        "${previewTargets.calories} kcal • P ${previewTargets.proteinG}g"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun OnboardingQ2DietStep(
    isArabic: Boolean,
    dietaryStyleCode: String,
    allergies: List<String>,
    onSelectDietaryStyle: (String) -> Unit,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    val conflicts = remember(dietaryStyleCode, allergies, isArabic) {
        NawashefHelpers.detectDietAllergyConflicts(dietaryStyleCode, allergies, isArabic)
    }
    val gridOptions = DietaryStyleOption.onboardingGridOptions
    val secondaryOptions = listOf(DietaryStyleOption.VEGETARIAN, DietaryStyleOption.NO_PREFERENCE)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = Icons.Rounded.RestaurantMenu,
            question = if (isArabic) "ما نمط الغذاء الأنسب لك؟" else "What eating style fits you best?",
            subtitle = if (isArabic) {
                "أخبرنا عن تفضيلاتك الغذائية لنقدم لك وصفات مخصصة"
            } else {
                "Tell us your eating style so we tailor safe, delicious recipes"
            },
            accentColor = SuccessMint,
            illustrationResId = R.drawable.pref_q2_diet_1797578823417,
            kickerLabel = if (isArabic) "02 • النمط الغذائي" else "02 • Dietary Style",
            scrollParallaxPx = scrollParallaxPx
        )

        // 2x3 Visual Diet Style Card Grid matching Mockup #2 (بحري / لحوم / نباتي / كيتو / صحي / متوازن)
        val reducedMotion = LocalReducedMotion.current
        gridOptions.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { option ->
                    val selected = dietaryStyleCode.equals(option.code, ignoreCase = true)
                    val tileScale by animateFloatAsState(
                        targetValue = if (!reducedMotion && selected) 1.035f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dietTileScale"
                    )
                    val (icon, tint) = when (option) {
                        DietaryStyleOption.SEAFOOD -> Icons.Rounded.SetMeal to PrimaryBlue
                        DietaryStyleOption.HIGH_PROTEIN -> Icons.Rounded.Restaurant to Color(0xFFD9534F)
                        DietaryStyleOption.VEGAN -> Icons.Rounded.Eco to SuccessGreen
                        DietaryStyleOption.KETO -> Icons.Rounded.LocalFireDepartment to WarningAmber
                        DietaryStyleOption.LOW_CARB -> Icons.Rounded.Spa to SkyBlue
                        else -> Icons.Rounded.Balance to PrimaryBlue
                    }
                    GlassCard(
                        elevated = selected,
                        selectedGlow = selected,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .scale(tileScale)
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectDietaryStyle(option.code) }
                            .testTag("onboarding_diet_${option.code}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Soft3DGlassIconBadge(
                                icon = icon,
                                accentColor = tint,
                                size = 44.dp,
                                iconSize = 21.dp,
                                cornerRadius = 14.dp
                            )
                            Text(
                                text = if (isArabic) option.arLabel else option.enLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            secondaryOptions.forEach { option ->
                val selected = dietaryStyleCode.equals(option.code, ignoreCase = true)
                GlassChip(
                    label = if (isArabic) option.arLabel else option.enLabel,
                    selected = selected,
                    onClick = { onSelectDietaryStyle(option.code) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_diet_${option.code}")
                )
            }
        }

        if (conflicts.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.warning.copy(alpha = 0.16f))
                    .border(1.dp, glass.warning.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
                    .testTag("onboarding_diet_conflict_banner")
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = glass.warning)
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        conflicts.forEach { msg ->
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = glass.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingQ3AllergiesStep(
    isArabic: Boolean,
    selectedAllergies: List<String>,
    noAllergiesChecked: Boolean,
    onToggleAllergy: (String) -> Unit,
    onAddCustomAllergy: (String) -> Unit,
    onToggleNoAllergies: () -> Unit,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    var customInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = Icons.Rounded.Shield,
            question = if (isArabic) "هل لديك حساسيات أو قيود غذائية؟" else "Any food allergies or restrictions?",
            subtitle = if (isArabic) {
                "إلزامي لحمايتك في الوصفات والماسح: حدد حساسياتك أو أكد عدم وجودها."
            } else {
                "Required for safe scan & recipe alerts: select allergens or confirm none."
            },
            accentColor = GoldPremium,
            illustrationResId = R.drawable.pref_q3_allergies_1797578825083,
            kickerLabel = if (isArabic) "03 • الحماية من الحساسية" else "03 • Allergy Guard",
            scrollParallaxPx = scrollParallaxPx
        )

        OnboardingGlowingOptionCard(
            title = if (isArabic) "لا توجد حساسيات معروفة" else "No known allergies",
            subtitle = if (isArabic) "تأكيد عدم وجود أي قيود أو حساسيات حالياً" else "Confirm no known food allergies",
            icon = Icons.Rounded.VerifiedUser,
            iconTint = SuccessMint,
            selected = noAllergiesChecked,
            onClick = onToggleNoAllergies,
            testTag = "onboarding_allergy_none_card"
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NawashefDiscoveryCatalog.allergyChoices.forEach { choice ->
                val isSelected = selectedAllergies.any { it.equals(choice.id, ignoreCase = true) }
                val allergyIcon = remember(choice.id) {
                    when {
                        choice.id.contains("Dairy", true) -> Icons.Rounded.LocalCafe
                        choice.id.contains("Gluten", true) || choice.id.contains("Wheat", true) -> Icons.Rounded.Grain
                        choice.id.contains("Egg", true) -> Icons.Rounded.Egg
                        choice.id.contains("Fish", true) || choice.id.contains("Shellfish", true) -> Icons.Rounded.SetMeal
                        choice.id.contains("Nut", true) -> Icons.Rounded.Eco
                        else -> Icons.Rounded.Restaurant
                    }
                }
                Surface(
                    onClick = { onToggleAllergy(choice.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) PrimaryBlue else glass.glassSurfaceElevated.copy(alpha = 0.78f),
                    border = BorderStroke(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = if (isSelected) SuccessMint else glass.glassBorderBottom
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_allergy_${choice.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = allergyIcon,
                            contentDescription = null,
                            tint = if (isSelected) PureWhite else GoldPremium,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = if (isArabic) choice.arLabel else choice.enLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) PureWhite else glass.textPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            val presetIds = NawashefDiscoveryCatalog.allergyChoices.map { it.id.lowercase() }.toSet()
            selectedAllergies.filter { it.lowercase() !in presetIds }.forEach { custom ->
                GlassChip(
                    label = "$custom ✕",
                    selected = true,
                    onClick = { onToggleAllergy(custom) }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassTextField(
                value = customInput,
                onValueChange = { customInput = it },
                label = if (isArabic) "إضافة حساسية أخرى..." else "Add custom allergy...",
                modifier = Modifier.weight(1f),
                testTag = "onboarding_allergy_custom_input"
            )
            IconButton(
                onClick = {
                    val trimmed = customInput.trim()
                    if (trimmed.isNotBlank()) {
                        onAddCustomAllergy(trimmed)
                        customInput = ""
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue)
                    .testTag("onboarding_allergy_add_custom_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "إضافة" else "Add", tint = PureWhite)
            }
        }
    }
}

@Composable
fun OnboardingVisualFoodStep(
    question: String,
    subtitle: String,
    bannerIcon: ImageVector,
    accentColor: Color,
    isArabic: Boolean,
    choices: List<PreferenceChoice>,
    selectedItems: List<String>,
    onToggleItem: (String) -> Unit,
    onAddCustom: (String) -> Unit,
    customPlaceholder: String,
    tagPrefix: String,
    @DrawableRes illustrationResId: Int? = null,
    kickerLabel: String? = null,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    val reducedMotion = LocalReducedMotion.current
    var customInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = bannerIcon,
            question = question,
            subtitle = subtitle,
            accentColor = accentColor,
            illustrationResId = illustrationResId,
            kickerLabel = kickerLabel,
            scrollParallaxPx = scrollParallaxPx
        )

        choices.chunked(3).forEach { rowChoices ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowChoices.forEach { choice ->
                    val isSelected = selectedItems.any { it.equals(choice.id, ignoreCase = true) }
                    val tileScale by animateFloatAsState(
                        targetValue = if (!reducedMotion && isSelected) 1.025f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                        label = "foodTileScale_${choice.id}"
                    )
                    val borderBrush = if (isSelected) {
                        Brush.linearGradient(listOf(SuccessMint, SkyBlue))
                    } else {
                        Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .scale(tileScale)
                            .minimumInteractiveComponentSize()
                            .shadow(
                                elevation = if (isSelected) 8.dp else 1.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = if (isSelected) SuccessMint.copy(alpha = 0.34f) else Color.Transparent,
                                spotColor = if (isSelected) SkyBlue.copy(alpha = 0.34f) else Color.Transparent
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) PrimaryBlue.copy(alpha = if (glass.isDark) 0.44f else 0.16f)
                                else glass.glassSurfaceElevated.copy(alpha = 0.74f)
                            )
                            .border(
                                width = if (isSelected) 1.75.dp else 1.dp,
                                brush = borderBrush,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onToggleItem(choice.id) }
                            .padding(horizontal = 6.dp, vertical = 10.dp)
                            .testTag("${tagPrefix}_${choice.id}")
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = painterResource(id = choice.imageResId),
                                contentDescription = if (isArabic) choice.arLabel else choice.enLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(
                                        1.5.dp,
                                        if (isSelected) SuccessMint else SkyBlue.copy(alpha = 0.45f),
                                        CircleShape
                                    )
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) SuccessMint else DeepNavy.copy(alpha = 0.86f),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isSelected) "✓" else choice.emoji,
                                        fontSize = 11.sp,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (isArabic) choice.arLabel else choice.enLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat(3 - rowChoices.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        val presetIds = choices.map { it.id.lowercase() }.toSet()
        val customItems = selectedItems.filter { it.lowercase() !in presetIds }
        if (customItems.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                customItems.take(4).forEach { custom ->
                    GlassChip(
                        label = "$custom ✕",
                        selected = true,
                        onClick = { onToggleItem(custom) }
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassTextField(
                value = customInput,
                onValueChange = { customInput = it },
                label = customPlaceholder,
                modifier = Modifier.weight(1f),
                testTag = "${tagPrefix}_custom_input"
            )
            IconButton(
                onClick = {
                    val trimmed = customInput.trim()
                    if (trimmed.isNotBlank()) {
                        onAddCustom(trimmed)
                        customInput = ""
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue)
                    .testTag("${tagPrefix}_add_custom_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "إضافة" else "Add", tint = PureWhite)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingQ7ActivityAndMetricsStep(
    isArabic: Boolean,
    activity: ActivityLevel,
    displayName: String,
    ageInput: String,
    heightInput: String,
    weightInput: String,
    gender: Gender,
    conditionsText: String,
    allowHealthDataInAi: Boolean,
    previewTargets: NutritionCalculator.DailyTargets,
    onActivitySelect: (ActivityLevel) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onGenderSelect: (Gender) -> Unit,
    onConditionsChange: (String) -> Unit,
    onToggleHealthConsent: (Boolean) -> Unit,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = Icons.AutoMirrored.Rounded.DirectionsRun,
            question = if (isArabic) "ما مستوى نشاطك اليومي؟" else "What is your daily activity level?",
            subtitle = if (isArabic) {
                "اختر مستوى نشاطك لحساب سعراتك، والقياسات بالأسفل اختيارية تماماً"
            } else {
                "Pick your activity level; body measurements below are completely optional"
            },
            accentColor = SkyBlue,
            illustrationResId = R.drawable.pref_q7_activity_1797578845017,
            kickerLabel = if (isArabic) "07 • النشاط والقياسات" else "07 • Activity & Metrics",
            scrollParallaxPx = scrollParallaxPx
        )

        ActivityLevel.entries.forEach { level ->
            OnboardingGlowingOptionCard(
                title = if (isArabic) level.arLabel else level.enLabel,
                subtitle = if (isArabic) {
                    "معامل النشاط ${level.factor}x"
                } else {
                    "Activity multiplier ${level.factor}x"
                },
                icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                iconTint = if (activity == level) SuccessMint else SkyBlue,
                selected = activity == level,
                onClick = { onActivitySelect(level) },
                testTag = "onboarding_activity_${level.name}"
            )
        }

        GlassCard(elevated = false, cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (isArabic) "بياناتك والقياسات الاختيارية" else "Name & Optional Body Metrics",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isArabic) {
                    "لماذا نسأل؟ تساعدنا القياسات الاختيارية في ضبط السعرات والماكروز بدقة دون أي افتراضات جاهزة."
                } else {
                    "Why we ask: Optional metrics refine your calorie & macro estimate without hardcoded assumptions."
                },
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
            Spacer(Modifier.height(10.dp))

            GlassTextField(
                value = displayName,
                onValueChange = onDisplayNameChange,
                label = if (isArabic) "الاسم" else "Display Name",
                testTag = "onboarding_name_input"
            )
            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isArabic) "الجنس (اختياري)" else "Gender (Optional)",
                style = MaterialTheme.typography.labelMedium,
                color = glass.textPrimary
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Gender.entries.forEach { g ->
                    GlassChip(
                        label = if (isArabic) g.arLabel else g.enLabel,
                        selected = gender == g,
                        onClick = { onGenderSelect(g) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassTextField(
                    value = ageInput,
                    onValueChange = { onAgeChange(NawashefHelpers.sanitizeIntegerInput(it, 3)) },
                    label = if (isArabic) "العمر" else "Age",
                    placeholder = "12-100",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f),
                    testTag = "onboarding_age_input"
                )
                GlassTextField(
                    value = heightInput,
                    onValueChange = { onHeightChange(NawashefHelpers.sanitizeDecimalInput(it, 6)) },
                    label = if (isArabic) "الطول" else "Height",
                    placeholder = "110-240",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f),
                    testTag = "onboarding_height_input"
                )
                GlassTextField(
                    value = weightInput,
                    onValueChange = { onWeightChange(NawashefHelpers.sanitizeDecimalInput(it, 6)) },
                    label = if (isArabic) "الوزن" else "Weight",
                    placeholder = "30-300",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                    modifier = Modifier.weight(1f),
                    testTag = "onboarding_weight_input"
                )
            }
            Spacer(Modifier.height(8.dp))

            GlassTextField(
                value = conditionsText,
                onValueChange = onConditionsChange,
                label = if (isArabic) "حالات صحية اختيارية (مثل: سكري، ضغط)" else "Health conditions (optional)"
            )
            Spacer(Modifier.height(8.dp))
            val quickConditions = if (isArabic) {
                listOf("السكري", "ضغط الدم", "الكوليسترول", "حساسية اللاكتوز")
            } else {
                listOf("Diabetes", "Blood Pressure", "Cholesterol", "Lactose Sensitivity")
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickConditions.forEach { cond ->
                    val currentList = conditionsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val isChecked = currentList.any { it.equals(cond, ignoreCase = true) }
                    GlassChip(
                        label = cond,
                        selected = isChecked,
                        onClick = {
                            val updated = if (isChecked) {
                                currentList.filterNot { it.equals(cond, ignoreCase = true) }
                            } else {
                                currentList + cond
                            }
                            onConditionsChange(updated.joinToString(", "))
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(glass.accentSoft.copy(alpha = 0.65f))
                    .border(1.dp, SkyBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (previewTargets.isPersonalized) {
                            if (isArabic) "التقدير اليومي المخصص:" else "Personalized Daily Target:"
                        } else {
                            if (isArabic) "التقدير الاسترشادي:" else "Baseline Target Preview:"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) {
                            "${previewTargets.calories} سعرة • بروتين ${previewTargets.proteinG}g • كارب ${previewTargets.carbsG}g • دهون ${previewTargets.fatG}g"
                        } else {
                            "${previewTargets.calories} kcal • P ${previewTargets.proteinG}g • C ${previewTargets.carbsG}g • F ${previewTargets.fatG}g"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textPrimary
                    )
                }
            }
        }

        // Privacy Switch Box (defaults to FALSE)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(glass.accentSoft.copy(alpha = 0.55f))
                .border(1.dp, glass.glassBorderTop, RoundedCornerShape(18.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = glass.accent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) {
                                "مشاركة الحساسيات والحالات الصحية مع شيفو والماسح"
                            } else {
                                "Share allergies & health conditions with AI"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Switch(
                        checked = allowHealthDataInAi,
                        onCheckedChange = onToggleHealthConsent,
                        modifier = Modifier.testTag("onboarding_ai_health_consent")
                    )
                }
                Text(
                    text = if (isArabic) {
                        "معطل افتراضياً لخصوصيتك. عند تفعيله فقط تُستخدم حساسياتك في توصيات الذكاء الاصطناعي."
                    } else {
                        "Disabled by default for your privacy. Only enabled if you allow AI coaching to read them."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }
    }
}

@Composable
fun ShifoHelperBubbleRow(
    message: String,
    subMessage: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            PrimaryBlue.copy(alpha = 0.22f),
                            SkyBlue.copy(alpha = 0.28f)
                        )
                    )
                )
                .border(1.2.dp, SkyBlue.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (glass.isDark) PureWhite else PrimaryBlue,
                modifier = Modifier.size(26.dp)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            glass.glassSurfaceElevated.copy(alpha = 0.88f),
                            glass.glassSurface.copy(alpha = 0.78f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(listOf(SkyBlue.copy(alpha = 0.6f), glass.glassBorderBottom)),
                    RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 6.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }
    }
}

@Composable
fun OnboardingQ8ReviewStep(
    isArabic: Boolean,
    displayName: String,
    detailedGoal: String,
    nutritionGoalCode: String,
    dietaryStyleCode: String,
    allergies: List<String>,
    noAllergiesChecked: Boolean,
    favoriteFoods: List<String>,
    dislikedFoods: List<String>,
    preferredCuisines: List<String>,
    activity: ActivityLevel,
    ageInput: String,
    heightInput: String,
    weightInput: String,
    conditionsText: String,
    allowHealthDataInAi: Boolean,
    previewTargets: NutritionCalculator.DailyTargets,
    onJumpToStep: (Int) -> Unit,
    scrollParallaxPx: () -> Float = { 0f }
) {
    val glass = LocalGlassColors.current
    val goalLabel = NawashefHelpers.detailedGoalLabel(detailedGoal, nutritionGoalCode, isArabic)
    val dietOpt = DietaryStyleOption.fromRaw(dietaryStyleCode)
    val allergiesSummary = when {
        noAllergiesChecked -> if (isArabic) "لا توجد حساسيات معروفة" else "No known allergies"
        allergies.isEmpty() -> if (isArabic) "غير محدد" else "Not specified"
        else -> allergies.joinToString(" • ") { NawashefDiscoveryCatalog.foodLabelForId(it, isArabic) }
    }
    val favSummary = favoriteFoods.joinToString(" • ") { NawashefDiscoveryCatalog.foodLabelForId(it, isArabic) }
        .ifBlank { if (isArabic) "غير محدد" else "Not selected" }
    val dislikedSummary = if (dislikedFoods.isEmpty()) {
        if (isArabic) "لا يوجد استبعاد إضافي" else "None excluded"
    } else {
        dislikedFoods.joinToString(" • ") { NawashefDiscoveryCatalog.foodLabelForId(it, isArabic) }
    }
    val cuisinesSummary = preferredCuisines.joinToString(" • ") { NawashefDiscoveryCatalog.foodLabelForId(it, isArabic) }
        .ifBlank { if (isArabic) "غير محدد" else "Not selected" }
    val metricsSummary = listOfNotNull(
        displayName.takeIf { it.isNotBlank() },
        ageInput.takeIf { it.isNotBlank() }?.let { if (isArabic) "$it سنة" else "$it yrs" },
        heightInput.takeIf { it.isNotBlank() }?.let { if (isArabic) "$it سم" else "$it cm" },
        weightInput.takeIf { it.isNotBlank() }?.let { if (isArabic) "$it كغ" else "$it kg" },
        if (isArabic) activity.arLabel else activity.enLabel
    ).joinToString(" • ")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OnboardingQuestionBanner(
            icon = Icons.Rounded.VerifiedUser,
            question = if (isArabic) "مراجعة وتأكيد ملفك الغذائي" else "Review & Confirm Your Profile",
            subtitle = if (isArabic) {
                "تأكد من اختياراتك قبل إنشاء تحليلك الغذائي الشخصي. يمكنك تعديل أي قسم مباشرة."
            } else {
                "Verify your choices before generating your personal nutrition analysis. Edit any section anytime."
            },
            accentColor = SuccessMint,
            illustrationResId = R.drawable.pref_q8_review_1797578845196,
            kickerLabel = if (isArabic) "08 • مراجعة الخطة" else "08 • Plan Review",
            scrollParallaxPx = scrollParallaxPx
        )

        GlassCard(
            elevated = true,
            cornerRadius = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_review_card")
        ) {
            Text(
                text = if (isArabic) "ملخص الأهداف اليومية المحسوبة" else "Calculated Daily Nutrition Targets",
                style = MaterialTheme.typography.titleSmall,
                color = glass.accent,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isArabic) {
                    "${previewTargets.calories} سعرة • بروتين ${previewTargets.proteinG}g • كارب ${previewTargets.carbsG}g • دهون ${previewTargets.fatG}g • ${previewTargets.waterCups} أكواب ماء"
                } else {
                    "${previewTargets.calories} kcal • Protein ${previewTargets.proteinG}g • Carbs ${previewTargets.carbsG}g • Fat ${previewTargets.fatG}g • ${previewTargets.waterCups} cups water"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            ReviewRowItem(
                label = if (isArabic) "الهدف الرئيسي" else "Main Goal",
                value = goalLabel,
                isArabic = isArabic,
                onEdit = { onJumpToStep(0) },
                testTag = "review_edit_step_0"
            )
            ReviewRowItem(
                label = if (isArabic) "النمط الغذائي" else "Dietary Style",
                value = if (isArabic) dietOpt.arLabel else dietOpt.enLabel,
                isArabic = isArabic,
                onEdit = { onJumpToStep(1) },
                testTag = "review_edit_step_1"
            )
            ReviewRowItem(
                label = if (isArabic) "الحساسيات والقيود" else "Allergies",
                value = allergiesSummary,
                isArabic = isArabic,
                onEdit = { onJumpToStep(2) },
                testTag = "review_edit_step_2"
            )
            ReviewRowItem(
                label = if (isArabic) "الأطعمة المفضلة" else "Favorite Foods",
                value = favSummary,
                isArabic = isArabic,
                onEdit = { onJumpToStep(3) },
                testTag = "review_edit_step_3"
            )
            ReviewRowItem(
                label = if (isArabic) "أطعمة مستبعدة" else "Excluded Foods",
                value = dislikedSummary,
                isArabic = isArabic,
                onEdit = { onJumpToStep(4) },
                testTag = "review_edit_step_4"
            )
            ReviewRowItem(
                label = if (isArabic) "المطابخ المفضلة" else "Preferred Cuisines",
                value = cuisinesSummary,
                isArabic = isArabic,
                onEdit = { onJumpToStep(5) },
                testTag = "review_edit_step_5"
            )
            ReviewRowItem(
                label = if (isArabic) "البيانات والنشاط" else "Profile & Activity",
                value = metricsSummary + if (conditionsText.isNotBlank()) " • $conditionsText" else "",
                isArabic = isArabic,
                onEdit = { onJumpToStep(6) },
                testTag = "review_edit_step_6"
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (allowHealthDataInAi) {
                    if (isArabic) "مشاركة الحساسيات والحالات الصحية مع شيفو: مفعّلة" else "AI Health & Allergy Sharing: Enabled"
                } else {
                    if (isArabic) "مشاركة الحساسيات والحالات الصحية مع شيفو: معطّلة (حماية الخصوصية)" else "AI Health & Allergy Sharing: Disabled (Private)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
        }
    }
}

@Composable
private fun ReviewRowItem(
    label: String,
    value: String,
    isArabic: Boolean,
    onEdit: () -> Unit,
    testTag: String
) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = glass.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Medium
            )
        }
        TextButton(
            onClick = onEdit,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = glass.accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isArabic) "تعديل" else "Edit",
                color = glass.accent,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
