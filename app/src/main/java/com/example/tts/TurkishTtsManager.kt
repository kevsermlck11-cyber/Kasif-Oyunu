package com.example.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TurkishTtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingText: String? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val trLocale = Locale.forLanguageTag("tr-TR")
                    val result = tts?.setLanguage(trLocale)
                    if (result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        tts?.setSpeechRate(0.92f)
                        isReady = true
                        pendingText?.let { text ->
                            speakInternal(text)
                            pendingText = null
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            isReady = false
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        if (isReady) {
            speakInternal(text)
        } else {
            pendingText = text
        }
    }

    private fun speakInternal(text: String) {
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kasif_efe_utterance")
        } catch (_: Throwable) {
            // Safe fallback if TTS engine is unavailable
        }
    }

    fun stop() {
        pendingText = null
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    fun shutdown() {
        pendingText = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore
        }
    }
}
