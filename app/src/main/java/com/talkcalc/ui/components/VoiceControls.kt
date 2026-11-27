package com.talkcalc.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun VoiceControls(
    isListening: Boolean,
    voiceStatusMessage: String?,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = !voiceStatusMessage.isNullOrBlank() || isListening,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isListening) colors.operatorButtonBg else colors.clearButtonBg,
                border = BorderStroke(1.dp, if (isListening) colors.displayText else colors.clearButtonText)
            ) {
                Text(
                    text = when {
                        isListening -> "Listening... Speak your calculation now"
                        !voiceStatusMessage.isNullOrBlank() -> voiceStatusMessage
                        else -> ""
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isListening) colors.displayText else colors.clearButtonText,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Microphone Button
        IconButton(
            onClick = onMicClick,
            modifier = Modifier
                .size(64.dp)
                .semantics {
                    contentDescription = if (isListening) {
                        "Microphone active, listening to speech. Tap to cancel."
                    } else {
                        "Voice calculation. Tap to speak calculation."
                    }
                    role = Role.Button
                }
        ) {
            Surface(
                shape = CircleShape,
                color = if (isListening) Color(0xFFFF5252) else colors.equalsButtonBg,
                border = BorderStroke(2.dp, colors.buttonBorderColor),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = null,
                        tint = if (isListening) Color.White else colors.equalsButtonText,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}
