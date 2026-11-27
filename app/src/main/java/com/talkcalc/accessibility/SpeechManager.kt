package com.talkcalc.accessibility

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechManager(private val context: Context) : TextToSpeech.OnInitListener {

    private val TAG = "TalkCalc_Speech"

    private var tts: TextToSpeech? = null

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isAvailable = MutableStateFlow(true)
    val isAvailable: StateFlow<Boolean> = _isAvailable.asStateFlow()

    var speechRate: Float = 1.0f
        set(value) {
            field = value.coerceIn(0.5f, 2.5f)
            tts?.setSpeechRate(field)
        }

    var speechPitch: Float = 1.0f
        set(value) {
            field = value.coerceIn(0.5f, 2.0f)
            tts?.setPitch(field)
        }

    var isSpeechEnabled: Boolean = true

    var lastSpokenText: String = ""
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to instantiate TextToSpeech", e)
            _isAvailable.value = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.getDefault())
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback to English
                tts?.setLanguage(Locale.US)
            }
            tts?.setSpeechRate(speechRate)
            tts?.setPitch(speechPitch)

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })

            _isInitialized.value = true
            _isAvailable.value = true
            Log.i(TAG, "TextToSpeech successfully initialized")
        } else {
            Log.e(TAG, "TextToSpeech initialization failed with status $status")
            _isAvailable.value = false
            _isInitialized.value = false
        }
    }

    /**
     * Speaks the given text. Flushes any current speaking queue to prevent overlap.
     */
    fun speak(text: String, flush: Boolean = true) {
        if (!isSpeechEnabled || text.isBlank()) return
        lastSpokenText = text

        val currentTts = tts
        if (currentTts != null && _isInitialized.value) {
            val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = "utterance_${System.currentTimeMillis()}"
            currentTts.speak(text, queueMode, null, utteranceId)
        }
    }

    /**
     * Repeats the last spoken announcement.
     */
    fun repeatLast() {
        if (lastSpokenText.isNotBlank()) {
            speak(lastSpokenText, flush = true)
        } else {
            speak("Nothing to repeat.", flush = true)
        }
    }

    /**
     * Stops current speech immediately.
     */
    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    /**
     * Returns list of available locales on device.
     */
    fun getAvailableLanguages(): List<Locale> {
        return try {
            tts?.availableLanguages?.filterNotNull()?.sortedBy { it.displayName } ?: listOf(Locale.US)
        } catch (_: Exception) {
            listOf(Locale.US)
        }
    }

    /**
     * Sets preferred language.
     */
    fun setLanguage(locale: Locale): Boolean {
        return try {
            val res = tts?.setLanguage(locale)
            res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
        } catch (_: Exception) {
            false
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TextToSpeech", e)
        } finally {
            tts = null
            _isInitialized.value = false
        }
    }
}
