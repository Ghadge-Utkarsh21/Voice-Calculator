package com.talkcalc.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.talkcalc.accessibility.AccessibilityManager
import com.talkcalc.accessibility.HapticManager
import com.talkcalc.accessibility.SpeechManager
import com.talkcalc.calculator.*
import com.talkcalc.data.*
import com.talkcalc.navigation.Screen
import com.talkcalc.voice.SpeechInputManager
import com.talkcalc.voice.VoiceCommand
import com.talkcalc.voice.VoiceCommandParser
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val resultPreview: String? = null,
    val memoryValue: Double = 0.0,
    val isListening: Boolean = false,
    val voiceStatusMessage: String? = null,
    val currentScreen: Screen = Screen.Calculator,
    val isSpeaking: Boolean = false,
    val lastAnnouncedText: String = ""
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    val speechManager = SpeechManager(application)
    val hapticManager = HapticManager(application)
    val accessibilityManager = AccessibilityManager(application)
    val speechInputManager = SpeechInputManager(application)
    val historyRepository = HistoryRepository(application)
    val settingsRepository = SettingsRepository(application)

    val settings: StateFlow<UserSettings> = settingsRepository.settings

    private val engine = CalculatorEngine(angleUnit = settings.value.angleUnit)

    private val _uiState = MutableStateFlow(
        CalculatorUiState(
            currentScreen = if (settings.value.isFirstLaunch) Screen.Welcome else Screen.Calculator
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        // Sync settings to speech and engine
        viewModelScope.launch {
            settings.collect { s ->
                speechManager.isSpeechEnabled = s.isSpeechEnabled
                speechManager.speechRate = s.speechRate
                speechManager.speechPitch = s.speechPitch
                hapticManager.isHapticsEnabled = s.isHapticsEnabled
                engine.angleUnit = s.angleUnit
            }
        }

        // Sync speech status
        viewModelScope.launch {
            speechManager.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }

        // Sync listening status
        viewModelScope.launch {
            speechInputManager.isListening.collect { listening ->
                _uiState.update { it.copy(isListening = listening) }
            }
        }
    }

    fun onDigit(digit: String) {
        hapticManager.click()
        engine.appendDigit(digit)
        updateDisplay()

        val verbosity = settings.value.feedbackVerbosity
        if (verbosity == FeedbackVerbosity.FULL) {
            val speechMode = settings.value.numberSpeechMode
            val textToSpeak = if (speechMode == NumberSpeechMode.DIGIT_BY_DIGIT) {
                NumberToWords.digitToWord(digit.first())
            } else {
                val currentToken = engine.getDisplayExpression().split(Regex("[+\\-×*÷/^%() ]")).lastOrNull { it.isNotEmpty() } ?: digit
                val num = currentToken.toDoubleOrNull()
                if (num != null) NumberToWords.convert(num) else NumberToWords.digitToWord(digit.first())
            }
            speak(textToSpeak)
        }
    }

    fun onDecimal() {
        hapticManager.click()
        val spoken = engine.appendDecimal()
        updateDisplay()
        if (spoken.isNotEmpty() && settings.value.feedbackVerbosity == FeedbackVerbosity.FULL) {
            speak(spoken)
        }
    }

    fun onOperator(op: String) {
        hapticManager.click()
        val spoken = engine.appendOperator(op)
        updateDisplay()
        if (settings.value.feedbackVerbosity != FeedbackVerbosity.RESULTS_ONLY) {
            speak(spoken)
        }
    }

    fun onFunction(funcName: String) {
        hapticManager.click()
        val spoken = engine.appendFunction(funcName)
        updateDisplay()
        if (settings.value.feedbackVerbosity != FeedbackVerbosity.RESULTS_ONLY) {
            speak(spoken)
        }
    }

    fun onConstant(constant: String) {
        hapticManager.click()
        val spoken = engine.appendConstant(constant)
        updateDisplay()
        if (settings.value.feedbackVerbosity != FeedbackVerbosity.RESULTS_ONLY) {
            speak(spoken)
        }
    }

    fun onParenthesis(open: Boolean) {
        hapticManager.click()
        val spoken = engine.appendParenthesis(open)
        updateDisplay()
        if (spoken.isNotEmpty() && settings.value.feedbackVerbosity != FeedbackVerbosity.RESULTS_ONLY) {
            speak(spoken)
        }
    }

    fun onSquare() {
        hapticManager.click()
        val spoken = engine.appendSquare()
        updateDisplay()
        speak(spoken)
    }

    fun onCube() {
        hapticManager.click()
        val spoken = engine.appendCube()
        updateDisplay()
        speak(spoken)
    }

    fun onPower() {
        hapticManager.click()
        val spoken = engine.appendPower()
        updateDisplay()
        speak(spoken)
    }

    fun onFactorial() {
        hapticManager.click()
        val spoken = engine.appendFactorial()
        updateDisplay()
        speak(spoken)
    }

    fun onPercent() {
        hapticManager.click()
        val spoken = engine.appendPercent()
        updateDisplay()
        speak(spoken)
    }

    fun onReciprocal() {
        hapticManager.click()
        val spoken = engine.appendReciprocal()
        updateDisplay()
        speak(spoken)
    }

    fun onToggleSign() {
        hapticManager.click()
        val spoken = engine.toggleSign()
        updateDisplay()
        speak(spoken)
    }

    fun onBackspace() {
        hapticManager.click()
        val spoken = engine.backspace()
        updateDisplay()
        speak(spoken)
    }

    fun onClearAll() {
        hapticManager.click()
        val spoken = engine.clearAll()
        updateDisplay()
        speak(spoken)
    }

    fun onClearEntry() {
        hapticManager.click()
        val spoken = engine.clearEntry()
        updateDisplay()
        speak(spoken)
    }

    fun onEquals() {
        val rawExpr = engine.expression
        if (rawExpr.isBlank()) return

        val result = engine.calculate()
        when (result) {
            is CalculationResult.Success -> {
                hapticManager.success()
                historyRepository.addHistory(
                    HistoryItem(
                        expression = rawExpr,
                        result = result.formattedResult
                    )
                )
                _uiState.update {
                    it.copy(
                        expression = rawExpr,
                        resultPreview = "= ${result.formattedResult}"
                    )
                }

                // Announce expression and answer
                val announcement = if (result.expressionSpoken.isNotBlank()) {
                    "${result.expressionSpoken} equals ${result.spokenResult}."
                } else {
                    "The answer is ${result.spokenResult}."
                }
                speak(announcement)
            }
            is CalculationResult.Error -> {
                hapticManager.error()
                _uiState.update {
                    it.copy(resultPreview = result.userFriendlyMessage)
                }
                speak(result.spokenMessage)
            }
        }
    }

    fun onToggleAngleUnit() {
        hapticManager.click()
        val newUnit = if (engine.angleUnit == AngleUnit.DEGREES) AngleUnit.RADIANS else AngleUnit.DEGREES
        engine.angleUnit = newUnit
        settingsRepository.updateAngleUnit(newUnit)
        speak("Angle mode switched to ${newUnit.spokenName}.")
    }

    // Memory Operations
    fun onMemoryAdd() {
        hapticManager.click()
        val msg = engine.memoryAdd()
        _uiState.update { it.copy(memoryValue = engine.memoryValue) }
        speak(msg)
    }

    fun onMemorySubtract() {
        hapticManager.click()
        val msg = engine.memorySubtract()
        _uiState.update { it.copy(memoryValue = engine.memoryValue) }
        speak(msg)
    }

    fun onMemoryRecall() {
        hapticManager.click()
        val msg = engine.memoryRecall()
        updateDisplay()
        speak(msg)
    }

    fun onMemoryClear() {
        hapticManager.click()
        val msg = engine.memoryClear()
        _uiState.update { it.copy(memoryValue = 0.0) }
        speak(msg)
    }

    // Speech Controls
    fun repeatSpeech() {
        hapticManager.click()
        speechManager.repeatLast()
    }

    fun stopSpeech() {
        hapticManager.click()
        speechManager.stop()
    }

    fun speakDisplay() {
        val expr = engine.expression
        if (expr.isBlank()) {
            speak("Calculator is empty. Zero.")
        } else {
            val spoken = NumberToWords.speakExpression(expr, engine.angleUnit)
            val result = _uiState.value.resultPreview
            if (!result.isNullOrBlank()) {
                speak("$spoken. Result $result.")
            } else {
                speak(spoken)
            }
        }
    }

    fun speak(text: String) {
        _uiState.update { it.copy(lastAnnouncedText = text) }
        speechManager.speak(text)
        accessibilityManager.sendAccessibilityAnnouncement(text)
    }

    // Voice Input & Commands
    fun startVoiceInput() {
        hapticManager.click()
        speechManager.stop()
        _uiState.update { it.copy(voiceStatusMessage = "Listening for calculation...") }

        speechInputManager.startListening(
            onResult = { recognizedText ->
                _uiState.update { it.copy(voiceStatusMessage = "Interpreted: '$recognizedText'") }
                processVoiceCommand(recognizedText)
            },
            onError = { errorMsg ->
                hapticManager.error()
                _uiState.update { it.copy(voiceStatusMessage = errorMsg) }
                speak(errorMsg)
            }
        )
    }

    fun stopVoiceInput() {
        speechInputManager.stopListening()
        _uiState.update { it.copy(voiceStatusMessage = null) }
    }

    private fun processVoiceCommand(text: String) {
        val command = VoiceCommandParser.parse(text)
        when (command) {
            is VoiceCommand.Calculate -> {
                engine.setExpressionDirect(command.expression)
                updateDisplay()
                val result = engine.calculate()
                when (result) {
                    is CalculationResult.Success -> {
                        hapticManager.success()
                        historyRepository.addHistory(
                            HistoryItem(
                                expression = command.expression,
                                result = result.formattedResult
                            )
                        )
                        _uiState.update {
                            it.copy(
                                expression = command.expression,
                                resultPreview = "= ${result.formattedResult}",
                                voiceStatusMessage = "${command.expression} = ${result.formattedResult}"
                            )
                        }
                        speak("${result.expressionSpoken} equals ${result.spokenResult}.")
                    }
                    is CalculationResult.Error -> {
                        hapticManager.error()
                        _uiState.update { it.copy(resultPreview = result.userFriendlyMessage) }
                        speak(result.spokenMessage)
                    }
                }
            }
            is VoiceCommand.Clear -> {
                onClearAll()
            }
            is VoiceCommand.DeleteLast -> {
                onBackspace()
            }
            is VoiceCommand.ReadExpression -> {
                speakDisplay()
            }
            is VoiceCommand.RepeatAnswer -> {
                repeatSpeech()
            }
            is VoiceCommand.SwitchAngleUnit -> {
                engine.angleUnit = command.unit
                settingsRepository.updateAngleUnit(command.unit)
                speak("Angle mode switched to ${command.unit.spokenName}.")
            }
            is VoiceCommand.NavigateTo -> {
                when (command.target) {
                    "scientific" -> navigateTo(Screen.Scientific)
                    "basic" -> navigateTo(Screen.Calculator)
                    "history" -> navigateTo(Screen.History)
                    "settings" -> navigateTo(Screen.Settings)
                }
                speak("Opened ${command.target}.")
            }
            is VoiceCommand.Unrecognized -> {
                hapticManager.error()
                speak(command.explanation)
            }
        }
    }

    // Navigation
    fun navigateTo(screen: Screen) {
        hapticManager.click()
        speechManager.stop()
        _uiState.update { it.copy(currentScreen = screen) }
        speak(screen.title)
    }

    fun onSelectHistoryItem(item: HistoryItem) {
        hapticManager.click()
        engine.setExpressionDirect(item.expression)
        updateDisplay()
        navigateTo(Screen.Calculator)
        speak("Loaded calculation: ${item.expression} equals ${item.result}")
    }

    fun completeWelcome() {
        hapticManager.click()
        settingsRepository.completeFirstLaunch()
        _uiState.update { it.copy(currentScreen = Screen.Calculator) }
        speak("Welcome setup completed. Opening TalkCalc AI basic calculator.")
    }

    private fun updateDisplay() {
        val preview = engine.preview()
        _uiState.update {
            it.copy(
                expression = engine.getDisplayExpression(),
                resultPreview = if (preview is CalculationResult.Success && engine.expression.isNotEmpty()) "= ${preview.formattedResult}" else null,
                memoryValue = engine.memoryValue
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.shutdown()
        speechInputManager.stopListening()
    }
}
