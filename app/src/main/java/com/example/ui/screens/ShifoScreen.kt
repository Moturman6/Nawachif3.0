package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.VoiceConversationManager
import com.example.data.ai.VoiceSessionState
import com.example.data.model.ShifoMessage
import com.example.ui.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ShifoMascotMood
import com.example.ui.components.ShifoMascotOrb
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.LocalIsArabic
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen

@Composable
fun ShifoScreen(
    messagesState: UiState<List<ShifoMessage>>,
    streamingText: String?,
    isThinking: Boolean,
    shifoError: String?,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSaveMessageAsRecipe: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val glass = LocalGlassColors.current
    val isArabic = LocalIsArabic.current
    val reducedMotion = LocalReducedMotion.current

    var inputText by remember { mutableStateOf("") }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }
    var showVoiceBar by remember { mutableStateOf(false) }
    var autoSpeakReplies by remember { mutableStateOf(false) }
    var micPermissionError by remember { mutableStateOf<String?>(null) }
    var copiedMessageId by remember { mutableStateOf<String?>(null) }

    val voiceManager = remember(context) {
        VoiceConversationManager(context) { spokenText ->
            lastFailedPrompt = spokenText
            autoSpeakReplies = true
            onSendMessage(spokenText)
        }
    }

    DisposableEffect(voiceManager) {
        onDispose { voiceManager.release() }
    }

    LaunchedEffect(isArabic) {
        voiceManager.refreshTtsCapabilities(isArabic)
    }

    val voiceState by voiceManager.state.collectAsStateWithLifecycle()
    val partialTranscript by voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val rmsLevel by voiceManager.rmsLevel.collectAsStateWithLifecycle()
    val isMuted by voiceManager.isMuted.collectAsStateWithLifecycle()
    val voiceError by voiceManager.errorMessage.collectAsStateWithLifecycle()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = null
            autoSpeakReplies = true
            voiceManager.startListening(isArabic)
        } else {
            micPermissionError = if (isArabic) {
                "تم رفض إذن الميكروفون. يمكنك الدردشة نصياً أو منح الإذن من الإعدادات."
            } else {
                "Microphone permission denied. You can continue via text chat."
            }
        }
    }

    fun startVoiceCapture() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionError = null
            autoSpeakReplies = true
            voiceManager.startListening(isArabic)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun submitCurrentInput() {
        val trimmed = inputText.trim()
        if (trimmed.isNotEmpty() && !isThinking) {
            lastFailedPrompt = trimmed
            inputText = ""
            onSendMessage(trimmed)
        }
    }

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()
    var initialLoadedCount by remember { mutableIntStateOf(-1) }

    LaunchedEffect(messages.size, streamingText, isThinking) {
        val total = messages.size + (if (!streamingText.isNullOrBlank() || isThinking) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
        if (initialLoadedCount < 0 && messagesState is UiState.Success) {
            initialLoadedCount = messages.size
        } else if (
            autoSpeakReplies &&
            !isThinking &&
            streamingText == null &&
            messages.size > initialLoadedCount
        ) {
            initialLoadedCount = messages.size
            val last = messages.lastOrNull()
            if (last != null && last.role == "model") {
                voiceManager.speak(last.text, isArabic)
            }
        }
    }

    LaunchedEffect(isThinking) {
        if (isThinking) {
            voiceManager.setProcessing()
        } else if (voiceState == VoiceSessionState.PROCESSING && !autoSpeakReplies) {
            voiceManager.resumeReadyState()
        }
    }

    val mascotMood = when {
        voiceState == VoiceSessionState.LISTENING -> ShifoMascotMood.LISTENING
        voiceState == VoiceSessionState.SPEAKING -> ShifoMascotMood.SPEAKING
        isThinking || voiceState == VoiceSessionState.PROCESSING -> ShifoMascotMood.THINKING
        else -> ShifoMascotMood.IDLE
    }

    val statusText = when {
        voiceState == VoiceSessionState.LISTENING -> if (isArabic) "أستمع الآن..." else "Listening..."
        voiceState == VoiceSessionState.SPEAKING -> if (isArabic) "شيفو يتحدث..." else "Speaking..."
        isThinking || voiceState == VoiceSessionState.PROCESSING -> if (isArabic) "يفكر..." else "Thinking..."
        else -> if (isArabic) "جاهز للمساعدة" else "Ready to chat"
    }

    val starterPrompts = if (isArabic) {
        listOf(
            "اقترح لي وجبة صحية سريعة لهدفي",
            "أنشئ وصفة صحية من: دجاج، أرز، سبانخ",
            "ما البدائل الصحية للسكر والمقليات؟",
            "خطة وجبات متوازنة ليوم كامل"
        )
    } else {
        listOf(
            "Suggest a quick healthy meal for my goal",
            "Create a recipe using chicken, rice, spinach",
            "Healthy swaps for sugar and fried foods",
            "Balanced 1-day meal plan idea"
        )
    }

    val activeVoiceError = micPermissionError ?: voiceError
    val showExpandedVoiceStrip = showVoiceBar ||
        voiceState == VoiceSessionState.LISTENING ||
        voiceState == VoiceSessionState.SPEAKING ||
        !activeVoiceError.isNullOrBlank() ||
        partialTranscript.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("shifo_screen_root")
    ) {
        // Minimal 1-row chat utility strip
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = glass.glassSurfaceElevated.copy(alpha = 0.72f),
            border = BorderStroke(0.8.dp, glass.glassBorderTop),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        ShifoMascotOrb(
                            size = 34.dp,
                            mood = mascotMood,
                            audioAmplitude = rmsLevel
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "شيفو • محادثة ذكية" else "Shifo AI Chat",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isThinking || voiceState == VoiceSessionState.LISTENING) glass.accent else glass.textSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { voiceManager.setMuted(!isMuted) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifo_voice_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMuted) {
                                    if (isArabic) "إلغاء كتم الصوت" else "Unmute"
                                } else {
                                    if (isArabic) "كتم الصوت" else "Mute voice"
                                },
                                tint = if (isMuted) glass.error else glass.textSecondary
                            )
                        }

                        IconButton(
                            onClick = { showVoiceBar = !showVoiceBar },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("shifo_toggle_voice_bar")
                        ) {
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = if (isArabic) "شريط الصوت" else "Voice controls",
                                tint = if (showExpandedVoiceStrip) glass.accent else glass.textSecondary
                            )
                        }

                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    voiceManager.pauseOrStopSpeaking()
                                    voiceManager.resumeReadyState()
                                    onClearHistory()
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("shifo_clear_history")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteSweep,
                                    contentDescription = if (isArabic) "محادثة جديدة" else "New chat",
                                    tint = glass.textSecondary
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showExpandedVoiceStrip) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VoiceWaveformStrip(
                            isActive = voiceState == VoiceSessionState.LISTENING || voiceState == VoiceSessionState.SPEAKING,
                            rmsLevel = if (voiceState == VoiceSessionState.SPEAKING) 0.55f else rmsLevel,
                            reducedMotion = reducedMotion
                        )

                        if (partialTranscript.isNotBlank()) {
                            Text(
                                text = partialTranscript,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textPrimary
                            )
                        }

                        if (voiceState == VoiceSessionState.SPEAKING) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { voiceManager.pauseOrStopSpeaking() },
                                    modifier = Modifier.testTag("shifo_voice_stop_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Pause,
                                        contentDescription = null,
                                        tint = glass.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "إيقاف القراءة" else "Stop voice",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.accent
                                    )
                                }
                            }
                        }

                        if (!activeVoiceError.isNullOrBlank()) {
                            Text(
                                text = activeVoiceError,
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.error
                            )
                        }
                    }
                }
            }
        }

        // Main Chat Area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !isThinking && streamingText.isNullOrBlank()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShifoMascotOrb(
                            size = 68.dp,
                            mood = mascotMood,
                            audioAmplitude = rmsLevel
                        )
                        Text(
                            text = if (isArabic) "كيف أساعدك اليوم؟" else "How can I help today?",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isArabic) {
                                "اسأل عن السعرات، أفكار وجبات، أو وصفات تناسب مكوناتك."
                            } else {
                                "Ask about calories, meal ideas, or recipes from what you have."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 320.dp)
                        )

                        Spacer(Modifier.height(6.dp))

                        starterPrompts.forEachIndexed { idx, prompt ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = glass.glassSurfaceElevated.copy(alpha = 0.72f),
                                border = BorderStroke(0.9.dp, glass.glassBorderTop),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        lastFailedPrompt = prompt
                                        onSendMessage(prompt)
                                    }
                                    .testTag("shifo_quick_prompt_$idx")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = glass.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = glass.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                if (isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 6.dp
                                    )
                                )
                                .background(PrimaryBlue)
                                .border(
                                    width = 0.8.dp,
                                    color = SkyBlue.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 6.dp
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = PureWhite,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 336.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 6.dp,
                                        bottomEnd = 20.dp
                                    )
                                )
                                .background(glass.glassSurfaceElevated.copy(alpha = 0.88f))
                                .border(
                                    width = 0.8.dp,
                                    color = glass.glassBorderTop,
                                    shape = RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 6.dp,
                                        bottomEnd = 20.dp
                                    )
                                )
                                .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = glass.textPrimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { voiceManager.speak(msg.text, isArabic) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isArabic) "استماع للرد" else "Listen",
                                        modifier = Modifier.size(18.dp),
                                        tint = glass.accent
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(msg.text))
                                        copiedMessageId = msg.id
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (copiedMessageId == msg.id) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = if (isArabic) "نسخ الرد" else "Copy",
                                        modifier = Modifier.size(18.dp),
                                        tint = if (copiedMessageId == msg.id) SuccessGreen else glass.textSecondary
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                TextButton(onClick = { onSaveMessageAsRecipe(msg.text) }) {
                                    Icon(
                                        Icons.Rounded.BookmarkAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = SuccessGreen
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (isArabic) "حفظ كوصفة" else "Save Recipe",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isThinking) {
                item {
                    val dotAlpha = if (reducedMotion) 0.7f else {
                        val inf = rememberInfiniteTransition(label = "shifoThink")
                        inf.animateFloat(
                            initialValue = 0.35f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                            label = "thinkAlpha"
                        ).value
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glass.glassSurfaceElevated.copy(alpha = 0.85f),
                        border = BorderStroke(0.8.dp, glass.glassBorderTop),
                        modifier = Modifier
                            .widthIn(max = 200.dp)
                            .alpha(dotAlpha)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = glass.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isArabic) "شيفو يكتب..." else "Shifo is typing...",
                                color = glass.accent,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (!streamingText.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = 6.dp,
                            bottomEnd = 20.dp
                        ),
                        color = glass.glassSurfaceElevated.copy(alpha = 0.88f),
                        border = BorderStroke(0.8.dp, glass.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.widthIn(max = 336.dp)
                    ) {
                        Text(
                            text = streamingText,
                            color = glass.textPrimary,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (!shifoError.isNullOrBlank()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = shifoError,
                            color = glass.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!lastFailedPrompt.isNullOrBlank()) {
                            TextButton(onClick = { onSendMessage(lastFailedPrompt!!) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = glass.accent)
                                Spacer(Modifier.width(4.dp))
                                Text(if (isArabic) "إعادة المحاولة" else "Retry", color = glass.accent)
                            }
                        }
                    }
                }
            }
        }

        // Single-Row Modern AI Chat Composer Pill
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = glass.glassSurfaceElevated.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, glass.glassBorderTop),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (isArabic) "اكتب رسالتك لشيفو..." else "Message Shifo...",
                            color = glass.textSecondary.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = false,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitCurrentInput() }),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = glass.textPrimary,
                        unfocusedTextColor = glass.textPrimary,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shifo_input_field")
                )

                IconButton(
                    onClick = {
                        if (voiceState == VoiceSessionState.LISTENING) {
                            voiceManager.stopListening()
                        } else {
                            startVoiceCapture()
                        }
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (voiceState == VoiceSessionState.LISTENING) ErrorCoral
                            else glass.accentSoft.copy(alpha = 0.55f)
                        )
                        .testTag("shifo_voice_mic_button")
                ) {
                    Icon(
                        imageVector = if (voiceState == VoiceSessionState.LISTENING) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (voiceState == VoiceSessionState.LISTENING) {
                            if (isArabic) "إيقاف الاستماع" else "Stop listening"
                        } else {
                            if (isArabic) "تحدث مع شيفو" else "Speak to Shifo"
                        },
                        tint = if (voiceState == VoiceSessionState.LISTENING) PureWhite else glass.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }

                val canSend = inputText.isNotBlank() && !isThinking
                IconButton(
                    onClick = { submitCurrentInput() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) PrimaryBlue else PrimaryBlue.copy(alpha = 0.38f)
                        )
                        .testTag("shifo_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = if (isArabic) "إرسال" else "Send",
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceWaveformStrip(
    isActive: Boolean,
    rmsLevel: Float,
    reducedMotion: Boolean
) {
    val glass = LocalGlassColors.current
    val pulse = if (reducedMotion || !isActive) {
        0.35f
    } else {
        val inf = rememberInfiniteTransition(label = "voiceWave")
        inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "waveAnim"
        ).value
    }

    val multipliers = listOf(0.45f, 0.72f, 1.0f, 0.65f, 0.90f, 0.50f, 0.85f, 0.60f, 0.95f, 0.42f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(glass.accentSoft.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        multipliers.forEach { weight ->
            val energy = if (!isActive) 0.2f else ((rmsLevel.coerceAtLeast(0.25f) * 0.7f + pulse * 0.3f) * weight)
            val barHeight = (5 + 15 * energy).dp
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) glass.accent else glass.textSecondary.copy(alpha = 0.45f))
            )
        }
    }
}
