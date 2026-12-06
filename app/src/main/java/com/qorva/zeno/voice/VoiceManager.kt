package com.qorva.zeno.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceState {
    Idle,
    Listening,
    Processing,
    Speaking,
    Error
}

data class VoiceUiState(
    val state: VoiceState = VoiceState.Idle,
    val lastRecognizedText: String = "",
    val lastSpokenText: String = "",
    val errorMessage: String? = null,
    val hasRecordAudioPermission: Boolean = false
)

@Singleton
class VoiceManager @Inject constructor(
    @ApplicationContext private val context: Context
) : RecognitionListener {

    private val _uiState = MutableStateFlow(VoiceUiState())
    val uiState: StateFlow<VoiceUiState> = _uiState.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale.getDefault()
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _uiState.value = _uiState.value.copy(state = VoiceState.Speaking, errorMessage = null)
                    }
                    override fun onDone(utteranceId: String?) {
                        _uiState.value = _uiState.value.copy(state = VoiceState.Idle)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = "Speech output failed.")
                    }
                })
            } else {
                _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = "Text-to-speech unavailable on this device.")
            }
        }
    }

    fun updatePermissionState(granted: Boolean) {
        _uiState.value = _uiState.value.copy(hasRecordAudioPermission = granted)
    }

    fun startListening() {
        if (!_uiState.value.hasRecordAudioPermission) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = "Microphone permission is required to use voice input.")
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = "Speech recognition is not available on this device.")
            return
        }
        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).also { it.setRecognitionListener(this) }
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        try {
            _uiState.value = _uiState.value.copy(state = VoiceState.Listening, errorMessage = null)
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = e.message ?: "Unable to start listening.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) { }
        if (_uiState.value.state == VoiceState.Listening) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Idle)
        }
    }

    fun speak(text: String) {
        if (!ttsReady || tts == null) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = "Text-to-speech is not ready.")
            return
        }
        val utteranceId = "zeno-${UUID.randomUUID()}"
        _uiState.value = _uiState.value.copy(state = VoiceState.Speaking, lastSpokenText = text, errorMessage = null)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) { }
        if (_uiState.value.state == VoiceState.Speaking) {
            _uiState.value = _uiState.value.copy(state = VoiceState.Idle)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null, state = VoiceState.Idle)
    }

    override fun onReadyForSpeech(params: Bundle?) {
        _uiState.value = _uiState.value.copy(state = VoiceState.Listening)
    }
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {
        _uiState.value = _uiState.value.copy(state = VoiceState.Processing)
    }
    override fun onError(error: Int) {
        val msg = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
            SpeechRecognizer.ERROR_CLIENT -> "Client error."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission denied."
            SpeechRecognizer.ERROR_NETWORK -> "Network error during recognition."
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout."
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized. Try again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy."
            SpeechRecognizer.ERROR_SERVER -> "Speech server error."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
            else -> "Speech recognition error."
        }
        _uiState.value = _uiState.value.copy(state = VoiceState.Error, errorMessage = msg)
    }
    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val text = matches?.firstOrNull().orEmpty()
        _uiState.value = _uiState.value.copy(
            state = VoiceState.Idle,
            lastRecognizedText = text,
            errorMessage = if (text.isBlank()) "No speech recognized." else null
        )
    }
    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        val text = matches?.firstOrNull().orEmpty()
        if (text.isNotBlank()) {
            _uiState.value = _uiState.value.copy(lastRecognizedText = text)
        }
    }
    override fun onEvent(eventType: Int, params: Bundle?) {}

    fun destroy() {
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) { }
        speechRecognizer = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) { }
        tts = null
    }
}
