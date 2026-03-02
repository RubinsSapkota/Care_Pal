package com.example.carepal.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PREFS_ACCESSIBILITY = "carepal_accessibility"
private const val KEY_TTS_ENABLED = "tts_enabled"
private const val KEY_HIGH_CONTRAST = "high_contrast"
private const val KEY_FONT_SCALE = "font_scale"
private const val KEY_VOICE_COMMANDS_ENABLED = "voice_commands_enabled"

enum class FontScale(val label: String, val scale: Float) {
    Small("Small", 0.85f),
    Medium("Medium", 1f),
    Large("Large", 1.2f),
    ExtraLarge("Extra large", 1.45f);

    companion object {
        fun fromStorage(value: String): FontScale = entries.find { it.name == value } ?: Medium
    }
}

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

    fun setTtsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TTS_ENABLED, enabled).apply()
        _ttsEnabled.value = enabled
    }

    fun setHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
        _highContrast.value = enabled
    }

    fun setFontScale(scale: FontScale) {
        prefs.edit().putString(KEY_FONT_SCALE, scale.name).apply()
        _fontScale.value = scale
    }

    fun setVoiceCommandsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_COMMANDS_ENABLED, enabled).apply()
        _voiceCommandsEnabled.value = enabled
    }
}
