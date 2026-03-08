package com.example.carepal.ui.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * All possible voice commands the user can say. The app listens for speech, then converts
 * the text into one of these so we know what to do (e.g. open Add Medicine screen).
 *
 * Variants:
 * - AddMedicine: navigate to Add Medicine screen.
 * - NextAppointment: navigate to Appointments screen.
 * - CallEmergency: user should use the Emergency FAB (we don't auto-dial).
 * - FindHospital: navigate to Medical Centres map.
 * - Unknown: speech didn't match any of the above; caller can ignore or show a hint.
 */
sealed class VoiceCommand {
    data object AddMedicine : VoiceCommand()
    data object NextAppointment : VoiceCommand()
    data object CallEmergency : VoiceCommand()
    data object FindHospital : VoiceCommand()
    data object Unknown : VoiceCommand()
}

/**
 * Converts raw speech text into a [VoiceCommand] so the app knows what action to take.
 *
 * What it does:
 * 1. Converts text to lowercase and trims spaces so "Add Medicine" and "add medicine" both work.
 * 2. Checks for keyword combinations (e.g. "add" + "medicine" -> AddMedicine).
 * 3. Returns the first matching command, or Unknown if nothing matches.
 *
 * We use contains() so phrasings like "I want to add a medicine" or "when is my next appointment?"
 * still map to the right command.
 *
 * @param text The string returned by the speech recognizer (e.g. "add medicine", "find hospital").
 * @return The corresponding VoiceCommand, or VoiceCommand.Unknown if no pattern matches.
 */
fun parseVoiceCommand(text: String): VoiceCommand {
    val lower = text.lowercase(Locale.getDefault()).trim()
    return when {
        lower.contains("add") && (lower.contains("medic") || lower.contains("medicine")) -> VoiceCommand.AddMedicine
        lower.contains("next appointment") || lower.contains("when is my next appointment") ||
        lower.contains("my next appointment") || lower.contains("appointment") && lower.contains("next") -> VoiceCommand.NextAppointment
        lower.contains("emergency") && (lower.contains("call") || lower.contains("dial")) -> VoiceCommand.CallEmergency
        lower.contains("hospital") || lower.contains("medical centre") || lower.contains("find nearby") -> VoiceCommand.FindHospital
        else -> VoiceCommand.Unknown
    }
}

/**
 * Uses the device microphone and Android's SpeechRecognizer to listen for voice commands.
 * When the user speaks, we get text back, parse it with [parseVoiceCommand], and call
 * [onCommand] with the result so the UI can navigate (e.g. to Add Medicine).
 * [onError] is called if the mic fails or recognition isn't available.
 */
class VoiceCommandHelper(
    private val context: Context,
    private val onCommand: (VoiceCommand) -> Unit,
    private val onError: (String?) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null

    /**
     * Starts listening to the microphone and converts the user's speech into a [VoiceCommand].
     *
     * Step by step:
     * 1. Checks if speech recognition is available on this device; if not, calls onError and returns.
     * 2. Destroys any previous recognizer so we start fresh.
     * 3. Creates a new SpeechRecognizer and sets a RecognitionListener:
     *    - onError: Maps Android error codes to a readable message and calls onError(message).
     *    - onResults: Gets the list of recognized strings (best match first), parses the best one
     *      with parseVoiceCommand(), and calls onCommand with the result (or Unknown if no text).
     * 4. Builds an Intent that tells the recognizer to use free-form speech and the device's locale.
     * 5. Starts listening; when the user stops speaking, onResults (or onError) will be called.
     */
    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Voice recognition not available")
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Audio error"
                        SpeechRecognizer.ERROR_CLIENT -> "Client error"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission needed"
                        SpeechRecognizer.ERROR_NETWORK -> "Network error"
                        SpeechRecognizer.ERROR_NO_MATCH -> "No match"
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                        SpeechRecognizer.ERROR_SERVER -> "Server error"
                        else -> "Error code $error"
                    }
                    onError(message)
                }
                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull()
                    if (!best.isNullOrBlank()) {
                        onCommand(parseVoiceCommand(best))
                    } else {
                        onCommand(VoiceCommand.Unknown)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: Add medicine, Next appointment, Call emergency, or Find hospital")
        }
        speechRecognizer?.startListening(intent)
    }

    /**
     * Stops the speech recognizer and releases it. Call this when the user leaves the Settings
     * screen (or any screen that uses voice commands) so we don't keep the microphone active
     * or leak the recognizer.
     */
    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}
