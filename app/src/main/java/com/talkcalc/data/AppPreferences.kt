package com.talkcalc.data

import com.talkcalc.calculator.AngleUnit

enum class ThemeMode(val title: String, val description: String) {
    HIGH_CONTRAST_YELLOW(
        "High Contrast (Yellow & Black)",
        "Optimal for low vision. High-contrast yellow on deep black background."
    ),
    DARK(
        "Dark Mode",
        "Modern dark background with comfortable contrast."
    ),
    LIGHT(
        "Light Mode",
        "Clean, high-visibility light background with dark elements."
    )
}

enum class ButtonSize(val title: String, val minHeightDp: Int, val fontSizeSp: Int) {
    NORMAL("Normal (56 dp)", 56, 20),
    LARGE("Large (68 dp)", 68, 24),
    EXTRA_LARGE("Extra Large (80 dp)", 80, 28)
}

enum class NumberSpeechMode(val title: String, val sample: String) {
    FULL_NUMBER("Full Number", "Speaks 'One thousand two hundred thirty-four'"),
    DIGIT_BY_DIGIT("Digit by Digit", "Speaks 'One, two, three, four'")
}

enum class FeedbackVerbosity(val title: String, val description: String) {
    FULL("Full Feedback", "Announces every button press, operation, and result."),
    CONCISE("Concise Feedback", "Announces operations and results."),
    RESULTS_ONLY("Results Only", "Speaks only the final calculation answers.")
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.HIGH_CONTRAST_YELLOW,
    val buttonSize: ButtonSize = ButtonSize.LARGE,
    val numberSpeechMode: NumberSpeechMode = NumberSpeechMode.FULL_NUMBER,
    val feedbackVerbosity: FeedbackVerbosity = FeedbackVerbosity.FULL,
    val angleUnit: AngleUnit = AngleUnit.DEGREES,
    val isSpeechEnabled: Boolean = true,
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val isHapticsEnabled: Boolean = true,
    val isFirstLaunch: Boolean = true,
    val languageCode: String = ""
)
