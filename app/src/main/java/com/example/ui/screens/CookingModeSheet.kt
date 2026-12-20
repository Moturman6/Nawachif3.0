package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.CookingSessionState
import com.example.data.model.NawashefFoodCatalog
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassChip
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingModeSheet(
    session: CookingSessionState,
    userAllergies: List<String> = emptyList(),
    isArabic: Boolean,
    initialTabPrep: Boolean = false,
    onAskShifoStep: (String) -> Unit,
    onMarkCookedAndLogMeal: (servings: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassColors.current
    var servings by remember(session.recipeId) { mutableIntStateOf(session.servings.coerceIn(1, 4)) }
    var currentStep by remember(session.recipeId) { mutableIntStateOf(session.currentStepIndex.coerceAtLeast(0)) }
    val checkedIngredients = remember(session.recipeId) {
        mutableStateListOf<Int>().apply { addAll(session.checkedIngredients) }
    }
    var showingPrepTab by remember(session.recipeId, initialTabPrep) { mutableStateOf(initialTabPrep) }

    val steps = remember(session.steps) {
        session.steps.ifEmpty {
            listOf(
                if (isArabic) "جهّز جميع المكونات المغسولة والمقطعة." else "Prepare, wash, and chop all ingredients.",
                if (isArabic) "اطهِ المكونات على حرارة متوسطة مع التحريك حتى تنضج تماماً." else "Cook over medium heat, stirring until tender and golden.",
                if (isArabic) "قدّم الطبق ساخناً مع اللمسة النهائية الصحية." else "Plate warmly and finish with fresh herbs or seasoning."
            )
        }
    }

    val safeStepSeconds = remember(session.prepMinutes, steps.size) {
        ((session.prepMinutes.coerceAtLeast(6) * 60) / steps.size.coerceAtLeast(1)).coerceIn(60, 1200)
    }
    var timerSeconds by remember(currentStep, session.recipeId) {
        mutableIntStateOf(if (session.timerSecondsRemaining > 0 && currentStep == session.currentStepIndex) session.timerSecondsRemaining else safeStepSeconds)
    }
    var timerRunning by remember(currentStep, session.recipeId) { mutableStateOf(false) }

    LaunchedEffect(timerRunning, currentStep) {
        while (timerRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds -= 1
        }
        if (timerSeconds <= 0) {
            timerRunning = false
        }
    }

    val formattedTimer = remember(timerSeconds) {
        val mins = timerSeconds / 60
        val secs = timerSeconds % 60
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    val ingredientAllergyMatches = remember(session.ingredients, userAllergies) {
        if (userAllergies.isEmpty()) emptyList()
        else session.ingredients.filter { ing ->
            NawashefFoodCatalog.isAllergyConflict(listOf(ing), userAllergies)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("cooking_mode_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "وضع الطهي التفاعلي" else "Interactive Cooking Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = session.recipeTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("cooking_mode_close")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = if (isArabic) "إغلاق" else "Close", tint = glass.textSecondary)
                }
            }

            // Servings Multiplier 1x .. 4x
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isArabic) "عدد الحصص:" else "Servings:",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..4).forEach { mult ->
                        GlassChip(
                            label = "${mult}x",
                            selected = servings == mult,
                            onClick = { servings = mult },
                            modifier = Modifier.testTag("cooking_servings_${mult}x")
                        )
                    }
                }
            }

            // Dual mode tabs: Ingredients Checklist vs Step-by-step Cooking
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassChip(
                    label = if (isArabic) "المكونات (${checkedIngredients.size}/${session.ingredients.size})" else "Ingredients (${checkedIngredients.size}/${session.ingredients.size})",
                    selected = showingPrepTab,
                    onClick = { showingPrepTab = true },
                    modifier = Modifier.weight(1f).testTag("cooking_tab_ingredients")
                )
                GlassChip(
                    label = if (isArabic) "الخطوات (${currentStep + 1}/${steps.size})" else "Steps (${currentStep + 1}/${steps.size})",
                    selected = !showingPrepTab,
                    onClick = { showingPrepTab = false },
                    modifier = Modifier.weight(1f).testTag("cooking_tab_steps")
                )
            }

            if (ingredientAllergyMatches.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(WarningAmber.copy(alpha = 0.16f))
                        .border(1.dp, WarningAmber.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = WarningAmber)
                        Column {
                            Text(
                                text = if (isArabic) "بديل آمن لمسببات الحساسية:" else "Allergy-Safe Swap Suggested:",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) {
                                    "تجنّب ${ingredientAllergyMatches.joinToString("، ")} واستبدله بخيار نباتي أو خالٍ من الحساسية."
                                } else {
                                    "Swap ${ingredientAllergyMatches.joinToString(", ")} with an allergy-safe alternative."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                    }
                }
            }

            if (showingPrepTab) {
                GlassCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (session.ingredients.isEmpty()) {
                            Text(
                                text = if (isArabic) "لا توجد قائمة مكونات محددة — تابع مع شيفو للتحضير." else "No itemized ingredient list — ask Shifo or jump to Steps.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                        } else {
                            session.ingredients.forEachIndexed { idx, ing ->
                                val isChecked = idx in checkedIngredients
                                val scaledLabel = if (servings > 1) "$ing (×$servings)" else ing
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (isChecked) checkedIngredients.remove(idx) else checkedIngredients.add(idx)
                                        }
                                        .padding(vertical = 4.dp, horizontal = 4.dp)
                                        .testTag("cooking_ingredient_$idx"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                if (idx !in checkedIngredients) checkedIngredients.add(idx)
                                            } else {
                                                checkedIngredients.remove(idx)
                                            }
                                        }
                                    )
                                    Text(
                                        text = scaledLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isChecked) glass.textSecondary else glass.textPrimary,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
                GlassActionButton(
                    text = if (isArabic) "الانتقال إلى خطوات الطهي" else "Start Cooking Steps",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = { showingPrepTab = false },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                // Progress + Step Card + Countdown Timer
                LinearProgressIndicator(
                    progress = { (currentStep + 1) / steps.size.toFloat() },
                    color = SuccessMint,
                    trackColor = glass.accentSoft,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                )

                GlassCard(
                    elevated = true,
                    selectedGlow = true,
                    modifier = Modifier.fillMaxWidth().testTag("cooking_step_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isArabic) "الخطوة ${currentStep + 1} من ${steps.size}" else "Step ${currentStep + 1} of ${steps.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = steps[currentStep],
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )

                        HorizontalDivider(color = glass.glassBorderBottom.copy(alpha = 0.5f))

                        // Per-step Timer Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = SkyBlue)
                                Text(
                                    text = formattedTimer,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("cooking_timer_text")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { timerRunning = !timerRunning },
                                    shape = RoundedCornerShape(50),
                                    color = if (timerRunning) WarningAmber else PrimaryBlue,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("cooking_timer_toggle")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (timerRunning) (if (isArabic) "إيقاف" else "Pause") else (if (isArabic) "ابدأ المؤقت" else "Start Timer"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        timerRunning = false
                                        timerSeconds = safeStepSeconds
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = if (isArabic) "إعادة ضبط" else "Reset", tint = glass.textSecondary)
                                }
                            }
                        }
                    }
                }

                // Step indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassOutlinedButton(
                        text = if (isArabic) "السابق" else "Previous",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        enabled = currentStep > 0,
                        onClick = { if (currentStep > 0) currentStep -= 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "cooking_prev_step"
                    )
                    GlassOutlinedButton(
                        text = if (isArabic) "التالي" else "Next Step",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = currentStep < steps.lastIndex,
                        onClick = { if (currentStep < steps.lastIndex) currentStep += 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "cooking_next_step"
                    )
                }

                Surface(
                    onClick = {
                        val stepText = steps[currentStep]
                        val prompt = if (isArabic) {
                            "أثناء تحضير «${session.recipeTitle}» (${servings} حصص)، في هذه الخطوة: \"$stepText\" — متى تنضج أو كيف أتحقق من النتيجة؟"
                        } else {
                            "While cooking \"${session.recipeTitle}\" ($servings servings), on step: \"$stepText\" — how do I check doneness or customize?"
                        }
                        onAskShifoStep(prompt)
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = glass.accentSoft.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("cooking_ask_shifo_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "اسأل شيفو عن هذه الخطوة" else "Ask Shifo about this step",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            GlassActionButton(
                text = if (isArabic) "تم الطهي • تسجيل كوجبة" else "Mark Cooked & Log Meal",
                icon = Icons.Rounded.Restaurant,
                containerColor = SuccessGreen,
                onClick = { onMarkCookedAndLogMeal(servings) },
                testTag = "cooking_mark_cooked_btn",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
        }
    }
}
