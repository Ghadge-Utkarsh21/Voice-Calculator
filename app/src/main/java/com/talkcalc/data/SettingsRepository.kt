package com.talkcalc.data

import android.content.Context
import android.content.SharedPreferences
import com.talkcalc.calculator.AngleUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("talkcalc_settings_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_THEME = "theme_mode"
        private const val KEY_BUTTON_SIZE = "button_size"
        private const val KEY_NUMBER_SPEECH_MODE = "number_speech_mode"
        private const val KEY_FEEDBACK_VERBOSITY = "feedback_verbosity"
        private const val KEY_ANGLE_UNIT = "angle_unit"
        private const val KEY_SPEECH_ENABLED = "speech_enabled"
        private const val KEY_SPEECH_RATE = "speech_rate"
        private const val KEY_SPEECH_PITCH = "speech_pitch"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_LANGUAGE = "language_code"
    }

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSettings(): UserSettings {
        val themeStr = prefs.getString(KEY_THEME, ThemeMode.HIGH_CONTRAST_YELLOW.name)
        val theme = runCatching { ThemeMode.valueOf(themeStr ?: "") }.getOrDefault(ThemeMode.HIGH_CONTRAST_YELLOW)

        val sizeStr = prefs.getString(KEY_BUTTON_SIZE, ButtonSize.LARGE.name)
        val buttonSize = runCatching { ButtonSize.valueOf(sizeStr ?: "") }.getOrDefault(ButtonSize.LARGE)

        val speechModeStr = prefs.getString(KEY_NUMBER_SPEECH_MODE, NumberSpeechMode.FULL_NUMBER.name)
        val speechMode = runCatching { NumberSpeechMode.valueOf(speechModeStr ?: "") }.getOrDefault(NumberSpeechMode.FULL_NUMBER)

        val verbosityStr = prefs.getString(KEY_FEEDBACK_VERBOSITY, FeedbackVerbosity.FULL.name)
        val verbosity = runCatching { FeedbackVerbosity.valueOf(verbosityStr ?: "") }.getOrDefault(FeedbackVerbosity.FULL)

        val angleStr = prefs.getString(KEY_ANGLE_UNIT, AngleUnit.DEGREES.name)
        val angle = runCatching { AngleUnit.valueOf(angleStr ?: "") }.getOrDefault(AngleUnit.DEGREES)

        return UserSettings(
            themeMode = theme,
            buttonSize = buttonSize,
            numberSpeechMode = speechMode,
            feedbackVerbosity = verbosity,
            angleUnit = angle,
            isSpeechEnabled = prefs.getBoolean(KEY_SPEECH_ENABLED, true),
            speechRate = prefs.getFloat(KEY_SPEECH_RATE, 1.0f),
            speechPitch = prefs.getFloat(KEY_SPEECH_PITCH, 1.0f),
            isHapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
            isFirstLaunch = prefs.getBoolean(KEY_FIRST_LAUNCH, true),
            languageCode = prefs.getString(KEY_LANGUAGE, "") ?: ""
        )
    }

    fun updateTheme(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun updateButtonSize(size: ButtonSize) {
        prefs.edit().putString(KEY_BUTTON_SIZE, size.name).apply()
        _settings.value = _settings.value.copy(buttonSize = size)
    }

    fun updateNumberSpeechMode(mode: NumberSpeechMode) {
        prefs.edit().putString(KEY_NUMBER_SPEECH_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(numberSpeechMode = mode)
    }

    fun updateFeedbackVerbosity(verbosity: FeedbackVerbosity) {
        prefs.edit().putString(KEY_FEEDBACK_VERBOSITY, verbosity.name).apply()
        _settings.value = _settings.value.copy(feedbackVerbosity = verbosity)
    }

    fun updateAngleUnit(unit: AngleUnit) {
        prefs.edit().putString(KEY_ANGLE_UNIT, unit.name).apply()
        _settings.value = _settings.value.copy(angleUnit = unit)
    }

    fun updateSpeechEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPEECH_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(isSpeechEnabled = enabled)
    }

    fun updateSpeechRate(rate: Float) {
        prefs.edit().putFloat(KEY_SPEECH_RATE, rate).apply()
        _settings.value = _settings.value.copy(speechRate = rate)
    }

    fun updateSpeechPitch(pitch: Float) {
        prefs.edit().putFloat(KEY_SPEECH_PITCH, pitch).apply()
        _settings.value = _settings.value.copy(speechPitch = pitch)
    }

    fun updateHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(isHapticsEnabled = enabled)
    }

    fun completeFirstLaunch() {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
        _settings.value = _settings.value.copy(isFirstLaunch = false)
    }

    fun updateLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
        _settings.value = _settings.value.copy(languageCode = lang)
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        _settings.value = UserSettings(isFirstLaunch = false)
    }
}
