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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.data.ThemeMode
import com.talkcalc.data.UserSettings
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun WelcomeScreen(
    settings: UserSettings,
    isTtsAvailable: Boolean,
    onTestSpeech: () -> Unit,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Title & Welcome Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.displayBg,
            border = BorderStroke(2.dp, colors.buttonBorderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome to TalkCalc AI",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.displayText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "The accessible, talking calculator created for blind and visually impaired users. Operates fully offline without screen vision required.",
                    fontSize = 15.sp,
                    color = colors.displaySubText,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 1. Text to Speech Engine Check & Test
        SettingsCard(title = "1. Speech Engine Status") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isTtsAvailable) colors.displayText else colors.clearButtonText,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isTtsAvailable) "Text-to-Speech Engine Ready" else "Checking Speech Engine...",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.displayText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onTestSpeech,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = "Test voice output. Speaks a welcome calculation."
                        role = Role.Button
                    },
                colors = ButtonDefaults.buttonColors(containerColor = colors.operatorButtonBg),
                border = BorderStroke(1.dp, colors.buttonBorderColor)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = colors.operatorButtonText)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Test Voice Output", color = colors.operatorButtonText, fontWeight = FontWeight.Bold)
            }
        }

        // 2. Select Theme & Speech Speed
        SettingsCard(title = "2. Quick Preferences") {
            Text("Select High-Contrast Theme:", fontWeight = FontWeight.SemiBold, color = colors.displayText)
            Spacer(modifier = Modifier.height(6.dp))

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
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.themeMode == mode,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(mode.title, fontWeight = FontWeight.Medium, color = colors.displayText)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Speech Speed: ${String.format("%.1f", settings.speechRate)}x", fontWeight = FontWeight.SemiBold, color = colors.displayText)
            Slider(
                value = settings.speechRate,
                onValueChange = onUpdateSpeechRate,
                valueRange = 0.5f..2.0f,
                steps = 5,
                modifier = Modifier.semantics {
                    contentDescription = "Speaking speed slider, currently ${String.format("%.1f", settings.speechRate)} speed."
                }
            )
        }

        // 3. TalkBack & Accessibility Guidance
        SettingsCard(title = "3. TalkBack Screen Reader Guidance") {
            Text(
                text = "TalkCalc AI is fully compatible with Android TalkBack. Every button includes descriptive labels (e.g. 'Plus, addition' or 'Square root').\n\nTo enable TalkBack:\n1. Open your Android device Settings.\n2. Tap Accessibility.\n3. Turn on TalkBack.\n\nYou can also explore the screen by touch; TalkCalc AI provides natural spoken feedback simultaneously.",
                fontSize = 14.sp,
                color = colors.displaySubText
            )
        }

        // 4. Voice Input Guidance
        SettingsCard(title = "4. Voice Calculations") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = colors.displayText, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tap the microphone button anytime to speak calculations, such as '12 multiplied by 4' or 'what is the square root of 81'.",
                    fontSize = 14.sp,
                    color = colors.displaySubText
                )
            }
        }

        // 5. Get Started Button
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .semantics {
                    contentDescription = "Get Started. Complete setup and open TalkCalc AI calculator."
                    role = Role.Button
                },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.equalsButtonBg),
            border = BorderStroke(2.dp, colors.buttonBorderColor)
        ) {
            Text(
                text = "Get Started",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.equalsButtonText
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = colors.equalsButtonText)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
