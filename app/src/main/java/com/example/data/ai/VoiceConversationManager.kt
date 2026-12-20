package com.example.data.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.data.model.NawashefHelpers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class VoiceSessionState {
    READY,
    LISTENING,
    PROCESSING,
    SPEAKING,
    PAUSED,
    ERROR
}

data class VoiceCapabilities(
    val speechRecognizerAvailable: Boolean = false,
    val ttsReady: Boolean = false,
    val arabicTtsSupported: Boolean = false,
    val englishTtsSupported: Boolean = false,
    val matchedFemaleVoice: Boolean = false,
    val activeVoiceDescription: String = ""
)

class VoiceConversationManager(
    context: Context,
    private val onTranscriptReady: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(VoiceSessionState.READY)
    val state: StateFlow<VoiceSessionState> = _state.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _capabilities = MutableStateFlow(
        VoiceCapabilities(
            speechRecognizerAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val capabilities: StateFlow<VoiceCapabilities> = _capabilities.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var lastIsArabic: Boolean = true

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    configureTtsListener()
                    refreshTtsCapabilities(lastIsArabic)
                } else {
                    _capabilities.value = _capabilities.value.copy(
                        ttsReady = false,
                        activeVoiceDescription = "TTS unavailable"
                    )
                }
            }
        } catch (_: Exception) {
            _capabilities.value = _capabilities.value.copy(ttsReady = false)
        }
    }

    private fun configureTtsListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post {
                    _state.value = VoiceSessionState.SPEAKING
                }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    if (_state.value == VoiceSessionState.SPEAKING) {
                        _state.value = VoiceSessionState.READY
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    _state.value = VoiceSessionState.READY
                }
            }
        })
    }

    private fun pickBestFemaleVoice(voices: Set<Voice>?, targetLang: String): Voice? {
        if (voices.isNullOrEmpty()) return null
        val langVoices = voices.filter { v ->
            v.locale?.language.equals(targetLang, ignoreCase = true)
        }
        if (langVoices.isEmpty()) return null

        val femaleHints = listOf(
            "female", "woman", "samantha", "karen", "victoria", "aria", "jenny",
            "leila", "salma", "rana", "laila", "hoda", "amira", "zara", "neural",
            "-ar-xa-x-arc", "-ar-xa-x-arz", "-en-us-x-sfg", "-en-us-x-tpf", "-f-"
        )
        return langVoices.firstOrNull { v ->
            val nameLower = v.name.lowercase(Locale.US)
            val hasFemaleMarker = femaleHints.any { hint -> hint in nameLower }
            val notMaleOnly = "male" !in nameLower || "female" in nameLower
            hasFemaleMarker && notMaleOnly && !v.isNetworkConnectionRequired
        } ?: langVoices.firstOrNull { v ->
            val nameLower = v.name.lowercase(Locale.US)
            femaleHints.any { hint -> hint in nameLower }
        } ?: langVoices.firstOrNull { !it.isNetworkConnectionRequired }
            ?: langVoices.firstOrNull()
    }

    fun refreshTtsCapabilities(isArabic: Boolean) {
        lastIsArabic = isArabic
        val engine = tts ?: return
        val arAvail = try {
            engine.isLanguageAvailable(Locale("ar")) >= TextToSpeech.LANG_AVAILABLE
        } catch (_: Exception) {
            false
        }
        val enAvail = try {
            engine.isLanguageAvailable(Locale.US) >= TextToSpeech.LANG_AVAILABLE
        } catch (_: Exception) {
            false
        }

        val targetLang = if (isArabic) "ar" else "en"
        val voices = try { engine.voices } catch (_: Exception) { null }
        val chosenVoice = pickBestFemaleVoice(voices, targetLang)
        var matchedFemale = false

        if (chosenVoice != null) {
            try {
                engine.voice = chosenVoice
                val n = chosenVoice.name.lowercase(Locale.US)
                matchedFemale = listOf("female", "woman", "samantha", "aria", "leila", "salma", "sfg", "tpf", "arc", "arz")
                    .any { it in n }
            } catch (_: Exception) {
                engine.language = if (isArabic) Locale("ar") else Locale.US
            }
        } else {
            try {
                engine.language = if (isArabic) Locale("ar") else Locale.US
            } catch (_: Exception) {
            }
        }
        engine.setPitch(if (matchedFemale) 1.03f else 1.08f)
        engine.setSpeechRate(if (isArabic) 0.96f else 1.0f)

        _capabilities.value = _capabilities.value.copy(
            speechRecognizerAvailable = SpeechRecognizer.isRecognitionAvailable(appContext),
            ttsReady = true,
            arabicTtsSupported = arAvail,
            englishTtsSupported = enAvail,
            matchedFemaleVoice = matchedFemale,
            activeVoiceDescription = chosenVoice?.name ?: "system-default"
        )
    }

    fun startListening(isArabic: Boolean) {
        lastIsArabic = isArabic
        _errorMessage.value = null
        // Interrupt ongoing speech immediately so user can talk over Shifo naturally
        stopSpeakingOnly()

        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _state.value = VoiceSessionState.ERROR
            _errorMessage.value = if (isArabic) {
                "خدمة التعرف على الصوت غير متوفرة على هذا الجهاز. فعّل Google Speech أو استخدم الدردشة النصية."
            } else {
                "Speech recognition service is not installed on this device. Use text chat or enable Google Speech services."
            }
            return
        }

        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
                speechRecognizer = recognizer
                _partialTranscript.value = ""
                _rmsLevel.value = 0f

                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _state.value = VoiceSessionState.LISTENING
                    }

                    override fun onBeginningOfSpeech() {
                        _state.value = VoiceSessionState.LISTENING
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        // Normalize Android STT dB (-2..10 typical) to 0..1 wave amplitude
                        _rmsLevel.value = ((rmsdB + 2f) / 12f).coerceIn(0.08f, 1f)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        _rmsLevel.value = 0f
                        if (_state.value == VoiceSessionState.LISTENING) {
                            _state.value = VoiceSessionState.PROCESSING
                        }
                    }

                    override fun onError(error: Int) {
                        _rmsLevel.value = 0f
                        val msg = mapSpeechError(error, isArabic)
                        if (msg != null) {
                            _state.value = VoiceSessionState.ERROR
                            _errorMessage.value = msg
                        } else {
                            _state.value = VoiceSessionState.READY
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        _rmsLevel.value = 0f
                        val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = list?.firstOrNull()?.trim().orEmpty()
                        _partialTranscript.value = ""
                        if (text.isNotBlank()) {
                            _state.value = VoiceSessionState.PROCESSING
                            onTranscriptReady(text)
                        } else {
                            _state.value = VoiceSessionState.READY
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            .orEmpty()
                        if (partial.isNotBlank()) {
                            _partialTranscript.value = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isArabic) "ar-JO" else "en-US")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, if (isArabic) "ar" else "en")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                _state.value = VoiceSessionState.LISTENING
                recognizer.startListening(intent)
            } catch (e: Exception) {
                _state.value = VoiceSessionState.ERROR
                _errorMessage.value = e.localizedMessage ?: "Voice capture failed"
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            _rmsLevel.value = 0f
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            if (_state.value == VoiceSessionState.LISTENING) {
                _state.value = VoiceSessionState.READY
            }
        }
    }

    fun speak(text: String, isArabic: Boolean) {
        if (_isMuted.value) {
            _state.value = VoiceSessionState.READY
            return
        }
        val clean = NawashefHelpers.cleanTextForSpeech(text)
        if (clean.isBlank()) {
            _state.value = VoiceSessionState.READY
            return
        }
        refreshTtsCapabilities(isArabic)
        val engine = tts ?: run {
            _state.value = VoiceSessionState.READY
            return
        }
        mainHandler.post {
            try {
                _state.value = VoiceSessionState.SPEAKING
                engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
            } catch (_: Exception) {
                _state.value = VoiceSessionState.READY
            }
        }
    }

    private fun stopSpeakingOnly() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun pauseOrStopSpeaking() {
        stopSpeakingOnly()
        _state.value = VoiceSessionState.PAUSED
    }

    fun resumeReadyState() {
        _errorMessage.value = null
        _state.value = VoiceSessionState.READY
    }

    fun setProcessing() {
        _state.value = VoiceSessionState.PROCESSING
    }

    fun setMuted(muted: Boolean) {
        _isMuted.value = muted
        if (muted && _state.value == VoiceSessionState.SPEAKING) {
            stopSpeakingOnly()
            _state.value = VoiceSessionState.READY
        }
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (_: Exception) {
            }
            try {
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (_: Exception) {
            }
        }
    }

    private fun mapSpeechError(code: Int, isArabic: Boolean): String? = when (code) {
        SpeechRecognizer.ERROR_NO_MATCH ->
            if (isArabic) "لم يتم سماع كلام واضح. اضغط المايك وجرب مجدداً." else "Didn't catch that. Tap mic and try again."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            if (isArabic) "انتهى وقت الاستماع دون صوت." else "Listening timed out."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            if (isArabic) "يلزم منح إذن الميكروفون للمحادثة الصوتية." else "Microphone permission is required for voice chat."
        SpeechRecognizer.ERROR_AUDIO ->
            if (isArabic) "تعذر الوصول إلى الميكروفون." else "Microphone audio error."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            if (isArabic) "يلزم اتصال إنترنت للتعرف الصوتي." else "Internet connection required for speech recognition."
        else ->
            if (isArabic) "حدث خطأ في المحادثة الصوتية ($code)" else "Speech error ($code)"
    }
}
