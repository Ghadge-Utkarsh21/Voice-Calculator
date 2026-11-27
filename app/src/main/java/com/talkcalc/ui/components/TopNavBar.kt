package com.talkcalc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.navigation.Screen
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun TopNavBar(
    currentScreen: Screen,
    onRepeatSpeech: () -> Unit,
    onStopSpeech: () -> Unit,
    onToggleScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.displayBg,
        border = BorderStroke(1.dp, colors.buttonBorderColor.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentScreen != Screen.Calculator && currentScreen != Screen.Scientific && currentScreen != Screen.Welcome) {
                // Back button for secondary screens (History, Settings)
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.semantics {
                        contentDescription = "Navigate back to calculator"
                        role = Role.Button
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = colors.displayText
                    )
                }

                Text(
                    text = currentScreen.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.displayText
                )

                Spacer(modifier = Modifier.width(48.dp))
            } else {
                // App Title
                Text(
                    text = "TalkCalc AI",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.displayText,
                    modifier = Modifier.padding(start = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Repeat Speech Button
                    IconButton(
                        onClick = onRepeatSpeech,
                        modifier = Modifier.semantics {
                            contentDescription = "Repeat last spoken announcement"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = colors.displayText
                        )
                    }

                    // Stop Speech Button
                    IconButton(
                        onClick = onStopSpeech,
                        modifier = Modifier.semantics {
                            contentDescription = "Stop speech immediately"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeOff,
                            contentDescription = null,
                            tint = colors.clearButtonText
                        )
                    }

                    // Scientific / Basic Toggle Button
                    IconButton(
                        onClick = onToggleScientific,
                        modifier = Modifier.semantics {
                            contentDescription = if (currentScreen == Screen.Scientific) {
                                "Switch to basic calculator mode"
                            } else {
                                "Switch to scientific calculator mode"
                            }
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = if (currentScreen == Screen.Scientific) Icons.Default.Calculate else Icons.Default.Science,
                            contentDescription = null,
                            tint = colors.operatorButtonText
                        )
                    }

                    // History Button
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.semantics {
                            contentDescription = "Open calculation history"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = colors.displayText
                        )
                    }

                    // Settings Button
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.semantics {
                            contentDescription = "Open settings"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = colors.displayText
                        )
                    }
                }
            }
        }
    }
}
