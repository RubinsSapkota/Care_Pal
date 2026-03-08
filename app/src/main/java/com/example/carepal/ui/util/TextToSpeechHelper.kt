package com.example.carepal.ui.util

import android.content.Context
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Wraps Android's TextToSpeech so the app can read text aloud (e.g. "Time to take Paracetamol").
 * Used when the user has "Read aloud" enabled in Accessibility settings.
 * - speak(text): says the given text using the device's default voice.
 * - shutdown(): call this when the Activity is destroyed so we don't leak the TTS engine.
 */
class TextToSpeechHelper(private val context: Context) {

    // TTS engine is created lazily (only when first speak() is called)
    private var tts: TextToSpeech? = null
    private val isInitialized = AtomicBoolean(false)

    /**
     * Speaks [text] out loud using the device's default TTS voice.
     *
     * What it does step by step:
     * 1. If text is blank, calls onDone and returns (nothing to speak).
     * 2. Calls getOrCreateTts() to get the TTS engine (creates it on first use).
     * 3. Sets a listener so when speech starts/finishes we can call onStart/onDone (e.g. for "Speaking..." UI).
     * 4. Builds a unique utteranceId so the listener knows which utterance completed.
     * 5. Calls engine.speak() with QUEUE_FLUSH so any current speech is cancelled and this text is spoken now.
     * 6. On older Android we use the deprecated 3-arg speak(); on Lollipop+ we use the 4-arg version with utteranceId.
     * 7. If speak() fails (result != SUCCESS), we still call onDone so the UI can update.
     *
     * @param text The exact string to speak (e.g. "Hi Rubins. Time to take Paracetamol.").
     * @param onStart Optional: called when the TTS engine actually starts speaking.
     * @param onDone Optional: called when speaking finishes or if there was an error.
     */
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

    /**
     * Stops any speech that is currently playing. The TTS engine stays alive so the next
     * speak() call will be fast. Use this when the user navigates away mid-sentence.
     */
    fun stop() {
        tts?.stop()
    }

    /**
     * Fully releases the TTS engine. Call this in Activity.onDestroy() (or when the app is closed)
     * so we don't leak the engine. After shutdown(), the next speak() will create a new engine.
     */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized.set(false)
    }

    /**
     * Returns the TTS engine, creating it if this is the first time we need it.
     *
     * Why a callback? TextToSpeech(context) { status -> ... } is asynchronous: the engine
     * isn't ready until the callback runs with status == SUCCESS. So we:
     * 1. If we already have a ready engine, call callback(tts) immediately.
     * 2. Otherwise create TextToSpeech(context) and in its init callback set language,
     *    mark initialized, and then call callback(engine) so the caller can speak.
     */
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
