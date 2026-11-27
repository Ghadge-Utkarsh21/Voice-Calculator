package com.talkcalc.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talkcalc.data.HistoryItem
import com.talkcalc.ui.theme.LocalCalculatorColors

@Composable
fun HistoryScreen(
    historyList: List<HistoryItem>,
    onSelectItem: (HistoryItem) -> Unit,
    onSpeakItem: (HistoryItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = {
                Text(
                    text = "Clear All History?",
                    color = colors.displayText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all saved calculations.",
                    color = colors.displaySubText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.clearButtonText)
                ) {
                    Text("Clear All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = colors.displayText)
                }
            },
            containerColor = colors.displayBg
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header with Clear All Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${historyList.size} Saved Calculations",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.displayText
            )

            if (historyList.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showConfirmDialog = true },
                    border = BorderStroke(1.dp, colors.clearButtonText),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.clearButtonText),
                    modifier = Modifier.semantics {
                        contentDescription = "Clear all calculation history"
                        role = Role.Button
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear All")
                }
            }
        }

        if (historyList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = "Calculation history is empty. Complete a calculation to see it here."
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No calculations recorded yet.\nPerform calculations in the basic or scientific calculator to review them here.",
                    fontSize = 16.sp,
                    color = colors.displaySubText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(historyList, key = { it.id }) { item ->
                    HistoryItemCard(
                        item = item,
                        onSelect = { onSelectItem(item) },
                        onSpeak = { onSpeakItem(item) },
                        onDelete = { onDeleteItem(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: HistoryItem,
    onSelect: () -> Unit,
    onSpeak: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalCalculatorColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .semantics {
                contentDescription = item.getSpokenDescription() + ". Double tap to reuse calculation."
                role = Role.Button
            },
        shape = RoundedCornerShape(12.dp),
        color = colors.displayBg,
        border = BorderStroke(
            1.dp,
            if (colors.isHighContrast) colors.buttonBorderColor else colors.buttonBorderColor.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.expression,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.displaySubText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "= ${item.result}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.displayText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.getFormattedDate(),
                        fontSize = 12.sp,
                        color = colors.displaySubText.copy(alpha = 0.7f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.semantics {
                            contentDescription = "Speak calculation: ${item.expression} equals ${item.result}"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = colors.displayText
                        )
                    }

                    IconButton(
                        onClick = onSelect,
                        modifier = Modifier.semantics {
                            contentDescription = "Reuse expression ${item.expression}"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = colors.operatorButtonText
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.semantics {
                            contentDescription = "Delete calculation from history"
                            role = Role.Button
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = colors.clearButtonText
                        )
                    }
                }
            }
        }
    }
}
