package com.example.carepal.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// =============================================================================
// Names for the file and keys where we save accessibility settings on the device.
// SharedPreferences is like a simple key-value store (e.g. "tts_enabled" -> true).
// =============================================================================
private const val PREFS_ACCESSIBILITY = "carepal_accessibility"
private const val KEY_TTS_ENABLED = "tts_enabled"
private const val KEY_HIGH_CONTRAST = "high_contrast"
private const val KEY_FONT_SCALE = "font_scale"
private const val KEY_VOICE_COMMANDS_ENABLED = "voice_commands_enabled"

/**
 * Text size options for users who need bigger or smaller text.
 * - label: Shown in the Settings UI (e.g. "Large").
 * - scale: Multiplier applied to font sizes (1f = 100%, 1.2f = 20% larger, 0.85f = 15% smaller).
 */
enum class FontScale(val label: String, val scale: Float) {
    Small("Small", 0.85f),
    Medium("Medium", 1f),
    Large("Large", 1.2f),
    ExtraLarge("Extra large", 1.45f);

    companion object {
        /**
         * Converts a saved string (e.g. "Large") from SharedPreferences back into a FontScale.
         * Used when the app starts: we read the string and need the enum to apply the right scale.
         * If the value is invalid or missing, returns Medium as a safe default.
         */
        fun fromStorage(value: String): FontScale = entries.find { it.name == value } ?: Medium
    }
}

/**
 * Holds all accessibility settings (TTS, high contrast, font size, voice commands).
 * Saves them to SharedPreferences so they persist after the app is closed.
 * Exposes each setting as a StateFlow so the UI can react when the user changes a setting.
 *
 * Constructor: Takes [context] to get SharedPreferences. Reads the saved values (or defaults)
 * into MutableStateFlows; the public StateFlow properties expose read-only streams that
 * composables collect with collectAsState() to trigger recomposition when a setter is called.
 */
class AccessibilityPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_ACCESSIBILITY, Context.MODE_PRIVATE)

    private val _ttsEnabled = MutableStateFlow(prefs.getBoolean(KEY_TTS_ENABLED, true))
    val ttsEnabled: StateFlow<Boolean> = _ttsEnabled.asStateFlow()

    private val _highContrast = MutableStateFlow(prefs.getBoolean(KEY_HIGH_CONTRAST, false))
    val highContrast: StateFlow<Boolean> = _highContrast.asStateFlow()

    private val _fontScale = MutableStateFlow(
        FontScale.fromStorage(prefs.getString(KEY_FONT_SCALE, FontScale.Medium.name) ?: FontScale.Medium.name)
    )
    val fontScale: StateFlow<FontScale> = _fontScale.asStateFlow()

    private val _voiceCommandsEnabled = MutableStateFlow(prefs.getBoolean(KEY_VOICE_COMMANDS_ENABLED, true))
    val voiceCommandsEnabled: StateFlow<Boolean> = _voiceCommandsEnabled.asStateFlow()

    /**
     * Turns text-to-speech (read aloud) on or off.
     * 1. Saves the value to SharedPreferences so it persists after app restart.
     * 2. Updates _ttsEnabled so any UI collecting this Flow recomposes and shows the new state.
     */
    fun setTtsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TTS_ENABLED, enabled).apply()
        _ttsEnabled.value = enabled
    }

    /**
     * Turns high-contrast mode on or off.
     * When true, the app uses HighContrastLight/HighContrastDark color schemes for easier viewing.
     * Saves to disk and updates the Flow so the theme recomposes with the new colors.
     */
    fun setHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _highContrast.value = enabled
    }

    /**
     * Sets the user's preferred text size (Small / Medium / Large / Extra large).
     * Saves the enum name as a string (e.g. "Large") to SharedPreferences.
     * Updates _fontScale so CarePalTheme can apply scaledTypography(fontScale.scale).
     */
    fun setFontScale(scale: FontScale) {
        prefs.edit().putString(KEY_FONT_SCALE, scale.name).apply()
        _fontScale.value = scale
    }

    /**
     * Turns voice commands on or off. When on, the user can say "Add medicine", "Next appointment", etc.
     * Saves to disk and updates the Flow so the Settings screen can show/hide the "Try voice command" button.
     */
    fun setVoiceCommandsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_COMMANDS_ENABLED, enabled).apply()
        _voiceCommandsEnabled.value = enabled
    }
}
