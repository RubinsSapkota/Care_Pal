package com.example.carepal.ui.util

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Helper for reading aloud medication reminders, appointments, emergency info, and news.
 * Call [speak] when TTS is enabled in preferences. Call [shutdown] when done (e.g. Activity destroy).
 */
class TextToSpeechHelper(private val context: Context) {

    private var tts: TextToSpeech? = null
    private val isInitialized = AtomicBoolean(false)

    fun speak(
        text: String,
        onStart: (() -> Unit)? = null,
        onDone: (() -> Unit)? = null
    ) {
        if (text.isBlank()) {
            onDone?.invoke()
            return
        }
        getOrCreateTts { engine ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1) {
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = onStart?.invoke() ?: Unit
                    override fun onDone(utteranceId: String?) = onDone?.invoke() ?: Unit
                    override fun onError(utteranceId: String?) = onDone?.invoke() ?: Unit
                })
            }
            val utteranceId = "carepal_${System.currentTimeMillis()}"
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            } else {
                @Suppress("DEPRECATION")
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null)
            }
            if (result != TextToSpeech.SUCCESS) onDone?.invoke()
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized.set(false)
    }

    private fun getOrCreateTts(callback: (TextToSpeech) -> Unit) {
        if (tts != null && isInitialized.get()) {
            callback(tts!!)
            return
        }
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                isInitialized.set(true)
                tts?.let { callback(it) }
            }
        }
    }
}
