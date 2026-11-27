package com.talkcalc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.calculator.AngleUnit
import com.talkcalc.data.*
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateButtonSize: (ButtonSize) -> Unit,
    onUpdateNumberSpeechMode: (NumberSpeechMode) -> Unit,
    onUpdateFeedbackVerbosity: (FeedbackVerbosity) -> Unit,
    onUpdateAngleUnit: (AngleUnit) -> Unit,
    onUpdateSpeechEnabled: (Boolean) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onUpdateSpeechPitch: (Float) -> Unit,
    onUpdateHapticsEnabled: (Boolean) -> Unit,
    onTestSpeech: () -> Unit,
    onClearHistory: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()

    var showResetDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Settings?", color = colors.displayText, fontWeight = FontWeight.Bold) },
            text = { Text("This will restore all default accessibility, theme, and voice settings.", color = colors.displaySubText) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetSettings()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.clearButtonText)
                ) {
                    Text("Reset", color = androidx.compose.ui.graphics.Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = colors.displayText)
                }
            },
            containerColor = colors.displayBg
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear Calculation History?", color = colors.displayText, fontWeight = FontWeight.Bold) },
            text = { Text("This will remove all saved history entries.", color = colors.displaySubText) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearHistoryDialog = false
                        onClearHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.clearButtonText)
                ) {
                    Text("Clear", color = androidx.compose.ui.graphics.Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = colors.displayText)
                }
            },
            containerColor = colors.displayBg
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Accessibility & Voice Settings",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = colors.displayText
        )

        // SECTION 1: Voice Feedback
        SettingsCard(title = "Voice Output (Text-to-Speech)") {
            // Speech Enabled Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable Spoken Voice", fontWeight = FontWeight.SemiBold, color = colors.displayText)
                    Text("Speaks numbers, operations, expressions, and results.", fontSize = 12.sp, color = colors.displaySubText)
                }
                Switch(
                    checked = settings.isSpeechEnabled,
                    onCheckedChange = onUpdateSpeechEnabled,
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle spoken voice output. Currently ${if (settings.isSpeechEnabled) "enabled" else "disabled"}."
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Test Speech Button
            Button(
                onClick = onTestSpeech,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "Test speech. Speaks a sample calculation."
                        role = Role.Button
                    },
                colors = ButtonDefaults.buttonColors(containerColor = colors.operatorButtonBg),
                border = BorderStroke(1.dp, colors.buttonBorderColor)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = colors.operatorButtonText)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Test Voice Output", color = colors.operatorButtonText, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Speech Rate Slider
            Text(
                text = "Speaking Speed: ${String.format("%.1f", settings.speechRate)}x",
                fontWeight = FontWeight.SemiBold,
                color = colors.displayText
            )
            Slider(
                value = settings.speechRate,
                onValueChange = onUpdateSpeechRate,
                valueRange = 0.5f..2.0f,
                steps = 5,
                modifier = Modifier.semantics {
                    contentDescription = "Speaking speed slider, currently ${String.format("%.1f", settings.speechRate)} speed."
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Speech Pitch Slider
            Text(
                text = "Voice Pitch: ${String.format("%.1f", settings.speechPitch)}x",
                fontWeight = FontWeight.SemiBold,
                color = colors.displayText
            )
            Slider(
                value = settings.speechPitch,
                onValueChange = onUpdateSpeechPitch,
                valueRange = 0.5f..2.0f,
                steps = 5,
                modifier = Modifier.semantics {
                    contentDescription = "Voice pitch slider, currently ${String.format("%.1f", settings.speechPitch)} pitch."
                }
            )
        }

        // SECTION 2: Voice Feedback Verbosity & Number Mode
        SettingsCard(title = "Spoken Announcements") {
            Text("Number Speech Style", fontWeight = FontWeight.SemiBold, color = colors.displayText)
            Column(modifier = Modifier.selectableGroup()) {
                NumberSpeechMode.values().forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.numberSpeechMode == mode,
                                onClick = { onUpdateNumberSpeechMode(mode) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.numberSpeechMode == mode,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(mode.title, fontWeight = FontWeight.Bold, color = colors.displayText)
                            Text(mode.sample, fontSize = 12.sp, color = colors.displaySubText)
                        }
                    }
                }
            }

            Divider(color = colors.buttonBorderColor.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 10.dp))

            Text("Feedback Verbosity", fontWeight = FontWeight.SemiBold, color = colors.displayText)
            Column(modifier = Modifier.selectableGroup()) {
                FeedbackVerbosity.values().forEach { verbosity ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.feedbackVerbosity == verbosity,
                                onClick = { onUpdateFeedbackVerbosity(verbosity) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.feedbackVerbosity == verbosity,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(verbosity.title, fontWeight = FontWeight.Bold, color = colors.displayText)
                            Text(verbosity.description, fontSize = 12.sp, color = colors.displaySubText)
                        }
                    }
                }
            }
        }

        // SECTION 3: Visual Theme & High Contrast
        SettingsCard(title = "Visual Theme & Contrast") {
            Column(modifier = Modifier.selectableGroup()) {
                ThemeMode.values().forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateTheme(mode) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.themeMode == mode,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(mode.title, fontWeight = FontWeight.Bold, color = colors.displayText)
                            Text(mode.description, fontSize = 12.sp, color = colors.displaySubText)
                        }
                    }
                }
            }
        }

        // SECTION 4: Touch Target & Button Size
        SettingsCard(title = "Touch Target & Button Size") {
            Text("Adjust button size for accessible motor and visual needs.", fontSize = 12.sp, color = colors.displaySubText)
            Spacer(modifier = Modifier.height(6.dp))
            Column(modifier = Modifier.selectableGroup()) {
                ButtonSize.values().forEach { size ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.buttonSize == size,
                                onClick = { onUpdateButtonSize(size) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.buttonSize == size,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(size.title, fontWeight = FontWeight.Bold, color = colors.displayText)
                    }
                }
            }
        }

        // SECTION 5: Math & Haptic Feedback
        SettingsCard(title = "Calculator & Vibration Options") {
            // Angle Unit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Trigonometric Angle Unit", fontWeight = FontWeight.SemiBold, color = colors.displayText)
                    Text("Select Degrees (DEG) or Radians (RAD).", fontSize = 12.sp, color = colors.displaySubText)
                }
                Button(
                    onClick = {
                        val next = if (settings.angleUnit == AngleUnit.DEGREES) AngleUnit.RADIANS else AngleUnit.DEGREES
                        onUpdateAngleUnit(next)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.operatorButtonBg),
                    border = BorderStroke(1.dp, colors.buttonBorderColor)
                ) {
                    Text(settings.angleUnit.displayName, color = colors.operatorButtonText, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Haptic Feedback Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Haptic Vibration", fontWeight = FontWeight.SemiBold, color = colors.displayText)
                    Text("Vibrates on button presses, result calculation, and errors.", fontSize = 12.sp, color = colors.displaySubText)
                }
                Switch(
                    checked = settings.isHapticsEnabled,
                    onCheckedChange = onUpdateHapticsEnabled,
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle vibration feedback. Currently ${if (settings.isHapticsEnabled) "enabled" else "disabled"}."
                    }
                )
            }
        }

        // SECTION 6: Data & Reset Actions
        SettingsCard(title = "Data Management") {
            OutlinedButton(
                onClick = { showClearHistoryDialog = true },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, colors.clearButtonText),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.clearButtonText)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Calculation History", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, colors.buttonBorderColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.displayText)
            ) {
                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset All Settings to Defaults", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalCalculatorColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.displayBg,
        border = BorderStroke(
            1.dp,
            if (colors.isHighContrast) colors.buttonBorderColor else colors.buttonBorderColor.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.displayText
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
