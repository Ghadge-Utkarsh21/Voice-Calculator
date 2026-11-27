package com.talkcalc

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.talkcalc.navigation.Screen
import com.talkcalc.ui.components.TopNavBar
import com.talkcalc.ui.screens.*
import com.talkcalc.ui.theme.TalkCalcTheme
import com.talkcalc.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val settings by viewModel.settings.collectAsState()
            val uiState by viewModel.uiState.collectAsState()
            val historyList by viewModel.historyRepository.history.collectAsState()
            val isTtsAvailable by viewModel.speechManager.isAvailable.collectAsState()

            // Permission launcher for voice input
            val audioPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    viewModel.startVoiceInput()
                } else {
                    viewModel.speak("Microphone permission was denied. Voice input requires microphone access.")
                    Toast.makeText(this, "Microphone permission is required for voice commands", Toast.LENGTH_LONG).show()
                }
            }

            fun checkAndStartVoiceInput() {
                val hasPermission = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    if (uiState.isListening) {
                        viewModel.stopVoiceInput()
                    } else {
                        viewModel.startVoiceInput()
                    }
                } else {
                    viewModel.speak("Microphone permission is needed for voice calculations. Requesting permission now.")
                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }

            // System Back navigation handling
            BackHandler(enabled = uiState.currentScreen != Screen.Calculator && uiState.currentScreen != Screen.Welcome) {
                viewModel.navigateTo(Screen.Calculator)
            }

            TalkCalcTheme(themeMode = settings.themeMode) {
                Scaffold(
                    topBar = {
                        TopNavBar(
                            currentScreen = uiState.currentScreen,
                            onRepeatSpeech = { viewModel.repeatSpeech() },
                            onStopSpeech = { viewModel.stopSpeech() },
                            onToggleScientific = {
                                if (uiState.currentScreen == Screen.Scientific) {
                                    viewModel.navigateTo(Screen.Calculator)
                                } else {
                                    viewModel.navigateTo(Screen.Scientific)
                                }
                            },
                            onOpenHistory = { viewModel.navigateTo(Screen.History) },
                            onOpenSettings = { viewModel.navigateTo(Screen.Settings) },
                            onNavigateBack = { viewModel.navigateTo(Screen.Calculator) }
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (uiState.currentScreen) {
                            Screen.Welcome -> {
                                WelcomeScreen(
                                    settings = settings,
                                    isTtsAvailable = isTtsAvailable,
                                    onTestSpeech = {
                                        viewModel.speak("Welcome to TalkCalc AI! Five plus three equals eight.")
                                    },
                                    onUpdateTheme = { viewModel.settingsRepository.updateTheme(it) },
                                    onUpdateSpeechRate = { viewModel.settingsRepository.updateSpeechRate(it) },
                                    onGetStarted = { viewModel.completeWelcome() }
                                )
                            }
                            Screen.Calculator -> {
                                CalculatorScreen(
                                    expression = uiState.expression,
                                    resultPreview = uiState.resultPreview,
                                    memoryValue = uiState.memoryValue,
                                    isListening = uiState.isListening,
                                    voiceStatusMessage = uiState.voiceStatusMessage,
                                    buttonSize = settings.buttonSize,
                                    onDigit = { viewModel.onDigit(it) },
                                    onDecimal = { viewModel.onDecimal() },
                                    onOperator = { viewModel.onOperator(it) },
                                    onParenthesis = { viewModel.onParenthesis(it) },
                                    onPercent = { viewModel.onPercent() },
                                    onToggleSign = { viewModel.onToggleSign() },
                                    onBackspace = { viewModel.onBackspace() },
                                    onClearAll = { viewModel.onClearAll() },
                                    onClearEntry = { viewModel.onClearEntry() },
                                    onEquals = { viewModel.onEquals() },
                                    onDisplayClick = { viewModel.speakDisplay() },
                                    onMicClick = { checkAndStartVoiceInput() }
                                )
                            }
                            Screen.Scientific -> {
                                ScientificCalculatorScreen(
                                    expression = uiState.expression,
                                    resultPreview = uiState.resultPreview,
                                    angleUnit = settings.angleUnit,
                                    memoryValue = uiState.memoryValue,
                                    isListening = uiState.isListening,
                                    voiceStatusMessage = uiState.voiceStatusMessage,
                                    buttonSize = settings.buttonSize,
                                    onDigit = { viewModel.onDigit(it) },
                                    onDecimal = { viewModel.onDecimal() },
                                    onOperator = { viewModel.onOperator(it) },
                                    onFunction = { viewModel.onFunction(it) },
                                    onConstant = { viewModel.onConstant(it) },
                                    onParenthesis = { viewModel.onParenthesis(it) },
                                    onSquare = { viewModel.onSquare() },
                                    onCube = { viewModel.onCube() },
                                    onPower = { viewModel.onPower() },
                                    onFactorial = { viewModel.onFactorial() },
                                    onReciprocal = { viewModel.onReciprocal() },
                                    onToggleAngleUnit = { viewModel.onToggleAngleUnit() },
                                    onMemoryAdd = { viewModel.onMemoryAdd() },
                                    onMemorySubtract = { viewModel.onMemorySubtract() },
                                    onMemoryRecall = { viewModel.onMemoryRecall() },
                                    onMemoryClear = { viewModel.onMemoryClear() },
                                    onToggleSign = { viewModel.onToggleSign() },
                                    onBackspace = { viewModel.onBackspace() },
                                    onClearAll = { viewModel.onClearAll() },
                                    onClearEntry = { viewModel.onClearEntry() },
                                    onEquals = { viewModel.onEquals() },
                                    onDisplayClick = { viewModel.speakDisplay() },
                                    onMicClick = { checkAndStartVoiceInput() }
                                )
                            }
                            Screen.History -> {
                                HistoryScreen(
                                    historyList = historyList,
                                    onSelectItem = { viewModel.onSelectHistoryItem(it) },
                                    onSpeakItem = { viewModel.speak(it.getSpokenDescription()) },
                                    onDeleteItem = { viewModel.historyRepository.deleteItem(it) },
                                    onClearAll = { viewModel.historyRepository.clearAll() }
                                )
                            }
                            Screen.Settings -> {
                                SettingsScreen(
                                    settings = settings,
                                    onUpdateTheme = { viewModel.settingsRepository.updateTheme(it) },
                                    onUpdateButtonSize = { viewModel.settingsRepository.updateButtonSize(it) },
                                    onUpdateNumberSpeechMode = { viewModel.settingsRepository.updateNumberSpeechMode(it) },
                                    onUpdateFeedbackVerbosity = { viewModel.settingsRepository.updateFeedbackVerbosity(it) },
                                    onUpdateAngleUnit = { viewModel.settingsRepository.updateAngleUnit(it) },
                                    onUpdateSpeechEnabled = { viewModel.settingsRepository.updateSpeechEnabled(it) },
                                    onUpdateSpeechRate = { viewModel.settingsRepository.updateSpeechRate(it) },
                                    onUpdateSpeechPitch = { viewModel.settingsRepository.updateSpeechPitch(it) },
                                    onUpdateHapticsEnabled = { viewModel.settingsRepository.updateHapticsEnabled(it) },
                                    onTestSpeech = {
                                        viewModel.speak("Speech test. Eight multiplied by five equals forty. Sine of thirty degrees equals zero point five.")
                                    },
                                    onClearHistory = { viewModel.historyRepository.clearAll() },
                                    onResetSettings = {
                                        viewModel.settingsRepository.resetToDefaults()
                                        viewModel.speak("Settings reset to defaults.")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
