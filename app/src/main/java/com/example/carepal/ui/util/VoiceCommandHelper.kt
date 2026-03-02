package com.example.carepal.ui.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * Result of parsing a voice command. Used to trigger navigation or actions.
 */
sealed class VoiceCommand {
    data object AddMedicine : VoiceCommand()
    data object NextAppointment : VoiceCommand()
    data object CallEmergency : VoiceCommand()
    data object FindHospital : VoiceCommand()
    data object Unknown : VoiceCommand()
}

/**
 * Parses speech result text into a [VoiceCommand]. Handles variations like
 * "add medicine", "when is my next appointment", "call emergency", "find nearby hospital".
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
 * Wraps Android [SpeechRecognizer] to listen for voice commands.
 * Call [startListening]; results are parsed and returned via [onCommand] and [onError].
 */
class VoiceCommandHelper(
    private val context: Context,
    private val onCommand: (VoiceCommand) -> Unit,
    private val onError: (String?) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null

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

    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}
