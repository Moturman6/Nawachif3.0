package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ThumbDownOffAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OnboardingDraft
import com.example.data.local.UserPreferencesStore
import com.example.data.model.ActivityLevel
import com.example.data.model.AppLanguage
import com.example.data.model.Gender
import com.example.data.model.NawashefDiscoveryCatalog
import com.example.data.model.NawashefHelpers
import com.example.data.model.NutritionCalculator
import com.example.data.model.NutritionGoal
import com.example.data.model.ThemeMode
import com.example.data.model.UserAccount
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.NawashefAtmosphericBackground
import com.example.ui.components.SplashFloatingAccents
import com.example.ui.components.ThemeCircleToggle
import kotlinx.coroutines.launch
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.WarningAmber

private const val TOTAL_ONBOARDING_STEPS = 8

@Composable
fun OnboardingScreen(
    account: UserAccount,
    themeMode: ThemeMode,
    language: AppLanguage,
    isSaving: Boolean,
    prefsStore: UserPreferencesStore? = null,
    isEditing: Boolean = false,
    onBackExit: (() -> Unit)? = null,
    onThemeToggle: () -> Unit,
    onLanguageSelect: (AppLanguage) -> Unit,
    onCompleteOnboarding: (UserAccount) -> Unit
) {
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    val scope = rememberCoroutineScope()
    var step by rememberSaveable(account.userId) { mutableIntStateOf(0) }
    var draftLoaded by remember(account.userId) { mutableStateOf(false) }
    var hasUserNavigated by rememberSaveable(account.userId) { mutableStateOf(false) }
    var isCompleting by rememberSaveable(account.userId) { mutableStateOf(false) }

    var displayName by remember(account.userId) { mutableStateOf(account.displayName) }
    var ageInput by remember(account.userId) { mutableStateOf(account.age?.toString().orEmpty()) }
    var heightInput by remember(account.userId) {
        mutableStateOf(
            account.heightCm?.let { v -> if (v % 1.0 == 0.0) v.toInt().toString() else v.toString() }.orEmpty()
        )
    }
    var weightInput by remember(account.userId) {
        mutableStateOf(
            account.weightKg?.let { v -> if (v % 1.0 == 0.0) v.toInt().toString() else v.toString() }.orEmpty()
        )
    }
    var gender by remember(account.userId) { mutableStateOf(Gender.fromRaw(account.gender)) }

    var detailedGoal by remember(account.userId) {
        mutableStateOf(
            account.detailedGoal.ifBlank {
                NawashefDiscoveryCatalog.detailedGoalChoices
                    .firstOrNull { it.mappedGoal.name.equals(account.nutritionGoal, true) }
                    ?.code ?: "LIVE_HEALTHIER"
            }
        )
    }
    var goal by remember(account.userId) { mutableStateOf(NutritionGoal.fromRaw(account.nutritionGoal)) }
    var activity by remember(account.userId) { mutableStateOf(ActivityLevel.fromRaw(account.activityLevel)) }

    val selectedAllergies = remember(account.userId) {
        mutableStateListOf<String>().apply { addAll(account.allergies) }
    }
    var noKnownAllergies by remember(account.userId) {
        mutableStateOf(account.onboardingCompleted && account.allergies.isEmpty())
    }

    val selectedFavorites = remember(account.userId) {
        mutableStateListOf<String>().apply { addAll(account.favoriteFoods) }
    }
    val selectedDisliked = remember(account.userId) {
        mutableStateListOf<String>().apply { addAll(account.avoidedFoods) }
    }
    val selectedCuisines = remember(account.userId) {
        mutableStateListOf<String>().apply { addAll(account.preferredCuisines) }
    }

    var dietaryStyle by remember(account.userId) {
        mutableStateOf(account.dietaryStyle.ifBlank { "BALANCED" })
    }
    var conditionsInput by remember(account.userId) {
        mutableStateOf(account.healthConditions.joinToString(", "))
    }
    var allowHealthDataInAi by remember(account.userId) {
        mutableStateOf(account.allowHealthDataInAi)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Restore persisted draft only on initial open when user has not navigated or completed
    LaunchedEffect(account.userId, isEditing) {
        if (!draftLoaded &&
            prefsStore != null &&
            account.userId.isNotBlank() &&
            !isEditing &&
            !account.onboardingCompleted &&
            !hasUserNavigated &&
            !isCompleting
        ) {
            val saved = prefsStore.loadOnboardingDraft(account.userId)
            if (saved != null && !hasUserNavigated && !isCompleting) {
                step = saved.step.coerceIn(0, TOTAL_ONBOARDING_STEPS - 1)
                if (saved.detailedGoal.isNotBlank()) detailedGoal = saved.detailedGoal
                if (saved.nutritionGoal.isNotBlank()) goal = NutritionGoal.fromRaw(saved.nutritionGoal)
                if (saved.dietaryStyle.isNotBlank()) dietaryStyle = saved.dietaryStyle
                selectedAllergies.clear(); selectedAllergies.addAll(saved.allergies)
                noKnownAllergies = saved.noKnownAllergies
                selectedFavorites.clear(); selectedFavorites.addAll(saved.favoriteFoods)
                selectedDisliked.clear(); selectedDisliked.addAll(saved.dislikedFoods)
                selectedCuisines.clear(); selectedCuisines.addAll(saved.preferredCuisines)
                if (saved.activityLevel.isNotBlank()) activity = ActivityLevel.fromRaw(saved.activityLevel)
                if (saved.age.isNotBlank()) ageInput = saved.age
                if (saved.heightCm.isNotBlank()) heightInput = saved.heightCm
                if (saved.weightKg.isNotBlank()) weightInput = saved.weightKg
                if (saved.gender.isNotBlank()) gender = Gender.fromRaw(saved.gender)
                if (saved.conditionsText.isNotBlank()) conditionsInput = saved.conditionsText
                allowHealthDataInAi = saved.allowHealthDataInAi
            }
        }
        draftLoaded = true
    }

    // Auto-save draft whenever any answer or step changes
    LaunchedEffect(
        draftLoaded,
        isCompleting,
        step,
        detailedGoal,
        goal,
        dietaryStyle,
        selectedAllergies.toList(),
        noKnownAllergies,
        selectedFavorites.toList(),
        selectedDisliked.toList(),
        selectedCuisines.toList(),
        activity,
        ageInput,
        heightInput,
        weightInput,
        gender,
        conditionsInput,
        allowHealthDataInAi
    ) {
        if (!draftLoaded || isCompleting || prefsStore == null || account.userId.isBlank()) return@LaunchedEffect
        prefsStore.saveOnboardingDraft(
            account.userId,
            OnboardingDraft(
                step = step,
                detailedGoal = detailedGoal,
                nutritionGoal = goal.name,
                dietaryStyle = dietaryStyle,
                allergies = selectedAllergies.toList(),
                noKnownAllergies = noKnownAllergies,
                favoriteFoods = selectedFavorites.toList(),
                dislikedFoods = selectedDisliked.toList(),
                preferredCuisines = selectedCuisines.toList(),
                activityLevel = activity.name,
                age = ageInput,
                heightCm = heightInput,
                weightKg = weightInput,
                gender = gender.name,
                conditionsText = conditionsInput,
                allowHealthDataInAi = allowHealthDataInAi
            )
        )
    }

    BackHandler(enabled = step > 0 || onBackExit != null) {
        validationError = null
        if (step > 0) {
            hasUserNavigated = true
            step -= 1
        } else {
            onBackExit?.invoke()
        }
    }

    fun toggleListItem(list: MutableList<String>, item: String) {
        val existingIdx = list.indexOfFirst { it.equals(item, ignoreCase = true) }
        if (existingIdx >= 0) list.removeAt(existingIdx) else list.add(item)
    }

    fun parseValidatedBody(): Triple<Int?, Double?, Double?>? {
        val parsedAge = if (ageInput.isBlank()) null else NawashefHelpers.parseNormalizedInt(ageInput)
        val parsedHeight = if (heightInput.isBlank()) null else NawashefHelpers.parseNormalizedDouble(heightInput)
        val parsedWeight = if (weightInput.isBlank()) null else NawashefHelpers.parseNormalizedDouble(weightInput)

        if (ageInput.isNotBlank() && (parsedAge == null || parsedAge !in 12..100)) {
            validationError = if (isArabic) "العمر بين 12 و100 سنة أو اتركه فارغاً" else "Age must be 12–100 or left blank"
            return null
        }
        if (heightInput.isNotBlank() && (parsedHeight == null || parsedHeight !in 110.0..240.0)) {
            validationError = if (isArabic) "الطول بين 110 و240 سم أو اتركه فارغاً" else "Height must be 110–240 cm or left blank"
            return null
        }
        if (weightInput.isNotBlank() && (parsedWeight == null || parsedWeight !in 30.0..300.0)) {
            validationError = if (isArabic) "الوزن بين 30 و300 كغ أو اتركه فارغاً" else "Weight must be 30–300 kg or left blank"
            return null
        }
        validationError = null
        return Triple(parsedAge, parsedHeight, parsedWeight)
    }

    fun validateCurrentStep(allowSkipOptional: Boolean = false): Boolean {
        return when (step) {
            0 -> {
                if (detailedGoal.isBlank()) {
                    validationError = if (isArabic) "يرجى اختيار هدفك الرئيسي للمتابعة" else "Please choose your main goal"
                    false
                } else {
                    validationError = null
                    true
                }
            }
            1 -> {
                if (dietaryStyle.isBlank()) {
                    validationError = if (isArabic) "يرجى اختيار نمط الغذاء المفضل" else "Please select a dietary style"
                    false
                } else {
                    validationError = null
                    true
                }
            }
            2 -> {
                if (selectedAllergies.isEmpty() && !noKnownAllergies) {
                    validationError = if (isArabic) {
                        "يرجى تحديد حساسياتك أو الضغط على «لا توجد حساسيات معروفة»"
                    } else {
                        "Select allergies or confirm \"No known allergies\""
                    }
                    false
                } else {
                    validationError = null
                    true
                }
            }
            3 -> {
                if (selectedFavorites.isEmpty()) {
                    validationError = if (isArabic) "اختر طعاماً مفضلاً واحداً على الأقل" else "Please pick at least one favorite food"
                    false
                } else {
                    validationError = null
                    true
                }
            }
            4 -> {
                // Q5 (Disliked foods) is strictly optional!
                if (!allowSkipOptional && selectedDisliked.isEmpty()) {
                    // User can still tap Next cleanly or Skip
                    validationError = null
                    true
                } else {
                    validationError = null
                    true
                }
            }
            5 -> {
                if (selectedCuisines.isEmpty()) {
                    validationError = if (isArabic) "اختر مطبخاً مفضلاً واحداً على الأقل" else "Select at least one preferred cuisine"
                    false
                } else {
                    validationError = null
                    true
                }
            }
            6 -> parseValidatedBody() != null
            else -> true
        }
    }

    val previewTargets = remember(ageInput, heightInput, weightInput, gender, activity, goal) {
        NutritionCalculator.calculateTargetsOptional(
            age = NawashefHelpers.parseNormalizedInt(ageInput),
            heightCm = NawashefHelpers.parseNormalizedDouble(heightInput),
            weightKg = NawashefHelpers.parseNormalizedDouble(weightInput),
            gender = gender,
            activityLevel = activity,
            goal = goal
        )
    }

    val progressFraction by animateFloatAsState(
        targetValue = (step + 1) / TOTAL_ONBOARDING_STEPS.toFloat(),
        animationSpec = tween(if (reducedMotion) 0 else 280, easing = FastOutSlowInEasing),
        label = "onboardingProgress"
    )

    val shifoHeadline = when (step) {
        0 -> if (isArabic) "بداية رائعة!" else "Great start!"
        1 -> if (isArabic) "اختيار ذكي!" else "Smart choice!"
        2 -> if (isArabic) "سلامتك أولاً!" else "Safety first!"
        3 -> if (isArabic) "ذوقك رائع!" else "Delicious picks!"
        4 -> if (isArabic) "مفهوم تماماً!" else "Noted clearly!"
        5 -> if (isArabic) "قربنا نجهز خطتك!" else "Almost ready!"
        6 -> if (isArabic) "اللمسة الشخصية!" else "Personal calibration!"
        else -> if (isArabic) "كل شيء جاهز للمراجعة" else "Ready to confirm!"
    }
    val shifoSubline = when (step) {
        TOTAL_ONBOARDING_STEPS - 1 -> if (isArabic) "راجع اختياراتك ثم اعرض تحليلك الشخصي" else "Review your summary, then generate your analysis"
        else -> if (isArabic) "لننتقل للسؤال التالي" else "Let's move to the next question"
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(step) {
        scrollState.animateScrollTo(0)
    }

    NawashefAtmosphericBackground {
        SplashFloatingAccents(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("onboarding_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Reference 2 Middle Top Header: Back + Centered "أسئلة التفضيلات" + Compact AR/Theme toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (step > 0 || onBackExit != null) {
                        IconButton(
                            onClick = {
                                validationError = null
                                if (step > 0) {
                                    hasUserNavigated = true
                                    step -= 1
                                } else {
                                    onBackExit?.invoke()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("onboarding_back_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(glass.glassSurfaceElevated.copy(alpha = 0.78f))
                                    .border(1.dp, glass.glassBorderTop, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isArabic) "السابق" else "Back",
                                    tint = glass.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }

                    Text(
                        text = if (isArabic) "أسئلة التفضيلات" else "Preferences",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LanguagePillToggle(
                            language = language,
                            isArabic = isArabic,
                            onLanguageSelect = onLanguageSelect,
                            compact = true
                        )
                        ThemeCircleToggle(
                            themeMode = themeMode,
                            onToggle = onThemeToggle,
                            compact = true
                        )
                    }
                }

                // Animated 8-Segment Luxury Progress Bar + Step Counter
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(TOTAL_ONBOARDING_STEPS) { idx ->
                            val filled = idx <= step
                            val isActive = idx == step
                            val segWeight by animateFloatAsState(
                                targetValue = if (isActive) 1.55f else 1f,
                                animationSpec = if (reducedMotion) tween(0) else spring(stiffness = Spring.StiffnessMediumLow),
                                label = "segWeight_$idx"
                            )
                            val segColor by animateColorAsState(
                                targetValue = when {
                                    isActive -> SkyBlue
                                    filled -> SuccessMint
                                    else -> glass.accentSoft.copy(alpha = 0.65f)
                                },
                                animationSpec = tween(if (reducedMotion) 0 else 260),
                                label = "segColor_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(segWeight)
                                    .height(if (isActive) 8.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(segColor)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(glass.accentSoft.copy(alpha = 0.48f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(SuccessMint, SkyBlue, PrimaryBlue))
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val remaining = (TOTAL_ONBOARDING_STEPS - 1 - step).coerceAtLeast(0)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isArabic) "${step + 1} من $TOTAL_ONBOARDING_STEPS" else "${step + 1} of $TOTAL_ONBOARDING_STEPS",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("onboarding_step_counter")
                            )
                            Text(
                                text = if (remaining == 0) {
                                    if (isArabic) "• الخطوة الأخيرة" else "• Final step"
                                } else {
                                    if (isArabic) "• متبقي $remaining" else "• $remaining left"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.accent
                            )
                        }
                        if (step == 4 || step == 6) {
                            TextButton(
                                onClick = {
                                    validationError = null
                                    hasUserNavigated = true
                                    step += 1
                                },
                                modifier = Modifier.testTag("onboarding_skip_button")
                            ) {
                                Text(
                                    text = if (isArabic) "تخطي هذه الخطوة" else "Skip",
                                    color = glass.accent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Question Body (Q1..Q8) with directional Fade + Slide + Morph
                val scrollParallax: () -> Float = { scrollState.value.toFloat() }
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val forward = targetState >= initialState
                            (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { if (forward) it / 4 else -it / 4 } +
                                fadeIn(tween(240)) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(280, easing = FastOutSlowInEasing)))
                                .togetherWith(
                                    slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { if (forward) -it / 5 else it / 5 } +
                                        fadeOut(tween(180)) +
                                        scaleOut(targetScale = 0.97f, animationSpec = tween(200))
                                )
                                .using(
                                    SizeTransform(clip = false) { _, _ ->
                                        spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    }
                                )
                        }
                    },
                    label = "onboardingStep8"
                ) { currentStep ->
                    when (currentStep) {
                        0 -> OnboardingQ1GoalStep(
                            isArabic = isArabic,
                            selectedDetailedGoal = detailedGoal,
                            previewTargets = previewTargets,
                            onSelectDetailedGoal = { opt ->
                                detailedGoal = opt.code
                                goal = opt.mappedGoal
                                validationError = null
                            },
                            scrollParallaxPx = scrollParallax
                        )

                        1 -> OnboardingQ2DietStep(
                            isArabic = isArabic,
                            dietaryStyleCode = dietaryStyle,
                            allergies = selectedAllergies,
                            onSelectDietaryStyle = { code ->
                                dietaryStyle = code
                                validationError = null
                            },
                            scrollParallaxPx = scrollParallax
                        )

                        2 -> OnboardingQ3AllergiesStep(
                            isArabic = isArabic,
                            selectedAllergies = selectedAllergies,
                            noAllergiesChecked = noKnownAllergies,
                            onToggleAllergy = { item ->
                                noKnownAllergies = false
                                toggleListItem(selectedAllergies, item)
                                validationError = null
                            },
                            onAddCustomAllergy = { item ->
                                noKnownAllergies = false
                                if (selectedAllergies.none { it.equals(item, true) } && selectedAllergies.size < 20) {
                                    selectedAllergies.add(item)
                                }
                                validationError = null
                            },
                            onToggleNoAllergies = {
                                noKnownAllergies = !noKnownAllergies
                                if (noKnownAllergies) selectedAllergies.clear()
                                validationError = null
                            },
                            scrollParallaxPx = scrollParallax
                        )

                        3 -> OnboardingVisualFoodStep(
                            question = if (isArabic) "ما هي أطعمتك المفضلة؟" else "What are your favorite foods?",
                            subtitle = if (isArabic) {
                                "اختر المكونات التي تحبها ليقترح لك شيفو وجبات تناسب ذوقك"
                            } else {
                                "Select ingredients you love so Shifo prioritizes dishes for your palate"
                            },
                            bannerIcon = Icons.Rounded.Favorite,
                            accentColor = SkyBlue,
                            isArabic = isArabic,
                            choices = NawashefDiscoveryCatalog.favoriteFoodChoices,
                            selectedItems = selectedFavorites,
                            onToggleItem = { item ->
                                toggleListItem(selectedFavorites, item)
                                validationError = null
                            },
                            onAddCustom = { item ->
                                if (selectedFavorites.none { it.equals(item, true) } && selectedFavorites.size < 30) {
                                    selectedFavorites.add(item)
                                }
                                validationError = null
                            },
                            customPlaceholder = if (isArabic) "إضافة طعام مفضل..." else "Add favorite food...",
                            tagPrefix = "onboarding_fav",
                            illustrationResId = R.drawable.pref_q4_favorites_1797578827092,
                            kickerLabel = if (isArabic) "04 • أطعمتك المفضلة" else "04 • Favorite Picks",
                            scrollParallaxPx = scrollParallax
                        )

                        4 -> OnboardingVisualFoodStep(
                            question = if (isArabic) "أطعمة لا تفضلها أو تتجنبها؟" else "Foods you dislike or avoid?",
                            subtitle = if (isArabic) {
                                "اختياري: حدد المكونات التي ترغب باستبعادها أو يمكنك تخطي هذه الخطوة"
                            } else {
                                "Optional: mark ingredients to exclude or skip this step anytime"
                            },
                            bannerIcon = Icons.Rounded.ThumbDownOffAlt,
                            accentColor = WarningAmber,
                            isArabic = isArabic,
                            choices = NawashefDiscoveryCatalog.dislikedFoodChoices,
                            selectedItems = selectedDisliked,
                            onToggleItem = { item -> toggleListItem(selectedDisliked, item) },
                            onAddCustom = { item ->
                                if (selectedDisliked.none { it.equals(item, true) } && selectedDisliked.size < 30) {
                                    selectedDisliked.add(item)
                                }
                            },
                            customPlaceholder = if (isArabic) "إضافة مكون مستبعد..." else "Add avoided food...",
                            tagPrefix = "onboarding_disliked",
                            illustrationResId = R.drawable.pref_q5_dislikes_1797578845538,
                            kickerLabel = if (isArabic) "05 • استبعاد المكونات" else "05 • Excluded Foods",
                            scrollParallaxPx = scrollParallax
                        )

                        5 -> OnboardingVisualFoodStep(
                            question = if (isArabic) "ما هي مطابخك المفضلة؟" else "Which cuisines do you enjoy?",
                            subtitle = if (isArabic) {
                                "اختر المطابخ الأقرب لذوقك من الأردني والعربي حتى المأكولات العالمية"
                            } else {
                                "Select your favorite cuisines from Jordanian & Arabic to global kitchens"
                            },
                            bannerIcon = Icons.Rounded.Public,
                            accentColor = GoldPremium,
                            isArabic = isArabic,
                            choices = NawashefDiscoveryCatalog.cuisineChoices,
                            selectedItems = selectedCuisines,
                            onToggleItem = { item ->
                                toggleListItem(selectedCuisines, item)
                                validationError = null
                            },
                            onAddCustom = { item ->
                                if (selectedCuisines.none { it.equals(item, true) } && selectedCuisines.size < 20) {
                                    selectedCuisines.add(item)
                                }
                                validationError = null
                            },
                            customPlaceholder = if (isArabic) "إضافة مطبخ آخر..." else "Add custom cuisine...",
                            tagPrefix = "onboarding_cuisine",
                            illustrationResId = R.drawable.pref_q6_cuisines_1797578844839,
                            kickerLabel = if (isArabic) "06 • مطابخ العالم" else "06 • World Cuisines",
                            scrollParallaxPx = scrollParallax
                        )

                        6 -> OnboardingQ7ActivityAndMetricsStep(
                            isArabic = isArabic,
                            activity = activity,
                            displayName = displayName,
                            ageInput = ageInput,
                            heightInput = heightInput,
                            weightInput = weightInput,
                            gender = gender,
                            conditionsText = conditionsInput,
                            allowHealthDataInAi = allowHealthDataInAi,
                            previewTargets = previewTargets,
                            onActivitySelect = { activity = it },
                            onDisplayNameChange = { displayName = it },
                            onAgeChange = { ageInput = it },
                            onHeightChange = { heightInput = it },
                            onWeightChange = { weightInput = it },
                            onGenderSelect = { gender = it },
                            onConditionsChange = { conditionsInput = it },
                            onToggleHealthConsent = { allowHealthDataInAi = it },
                            scrollParallaxPx = scrollParallax
                        )

                        else -> OnboardingQ8ReviewStep(
                            isArabic = isArabic,
                            displayName = displayName,
                            detailedGoal = detailedGoal,
                            nutritionGoalCode = goal.name,
                            dietaryStyleCode = dietaryStyle,
                            allergies = selectedAllergies,
                            noAllergiesChecked = noKnownAllergies,
                            favoriteFoods = selectedFavorites,
                            dislikedFoods = selectedDisliked,
                            preferredCuisines = selectedCuisines,
                            activity = activity,
                            ageInput = ageInput,
                            heightInput = heightInput,
                            weightInput = weightInput,
                            conditionsText = conditionsInput,
                            allowHealthDataInAi = allowHealthDataInAi,
                            previewTargets = previewTargets,
                            onJumpToStep = { targetStep ->
                                validationError = null
                                hasUserNavigated = true
                                step = targetStep.coerceIn(0, TOTAL_ONBOARDING_STEPS - 2)
                            },
                            scrollParallaxPx = scrollParallax
                        )
                    }
                }

                if (!validationError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(glass.error.copy(alpha = 0.14f))
                            .border(1.dp, glass.error.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("onboarding_validation_error")
                    ) {
                        Text(
                            text = validationError!!,
                            color = glass.error,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Primary Gradient CTA ("التالي" / "عرض تحليلي الشخصي")
                val isFinalStep = step == TOTAL_ONBOARDING_STEPS - 1
                val ctaBrush = Brush.horizontalGradient(listOf(SuccessGreen, PrimaryBlue, SkyBlue))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .minimumInteractiveComponentSize()
                        .shadow(4.dp, RoundedCornerShape(28.dp), ambientColor = PrimaryBlue.copy(alpha = 0.2f), spotColor = PrimaryBlue.copy(alpha = 0.2f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(ctaBrush)
                        .clickable(enabled = !isSaving) {
                            if (!isFinalStep) {
                                if (validateCurrentStep()) {
                                    hasUserNavigated = true
                                    step += 1
                                }
                            } else {
                                val body = parseValidatedBody()
                                if (body == null) {
                                    hasUserNavigated = true
                                    step = 6
                                    return@clickable
                                }
                                isCompleting = true
                                scope.launch {
                                    prefsStore?.clearOnboardingDraft(account.userId)
                                }
                                val parsedConditions = conditionsInput.split(",")
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }
                                    .take(20)
                                onCompleteOnboarding(
                                    account.copy(
                                        displayName = displayName.trim().ifBlank { account.displayName },
                                        age = body.first,
                                        heightCm = body.second,
                                        weightKg = body.third,
                                        gender = gender.name,
                                        detailedGoal = detailedGoal,
                                        nutritionGoal = goal.name,
                                        activityLevel = activity.name,
                                        dietaryStyle = dietaryStyle,
                                        allergies = if (noKnownAllergies) emptyList() else selectedAllergies.take(20),
                                        healthConditions = parsedConditions,
                                        favoriteFoods = selectedFavorites.take(30),
                                        avoidedFoods = selectedDisliked.take(30),
                                        preferredCuisines = selectedCuisines.take(20),
                                        dailyCalorieTarget = previewTargets.calories,
                                        dailyProteinTarget = previewTargets.proteinG,
                                        dailyCarbsTarget = previewTargets.carbsG,
                                        dailyFatTarget = previewTargets.fatG,
                                        dailyWaterTargetCups = previewTargets.waterCups,
                                        allowHealthDataInAi = allowHealthDataInAi,
                                        onboardingCompleted = true,
                                        onboardingStatus = "completed"
                                    )
                                )
                            }
                        }
                        .testTag(if (isFinalStep) "onboarding_complete_button" else "onboarding_next_button")
                ) {
                    if (isSaving && isFinalStep) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (isFinalStep) {
                                    if (isArabic) "عرض تحليلي الشخصي" else "View My Analysis"
                                } else {
                                    if (isArabic) "التالي" else "Next"
                                },
                                color = PureWhite,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isFinalStep) Icons.Rounded.AutoAwesome else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
