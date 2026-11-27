package com.talkcalc.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.talkcalc.calculator.AngleUnit
import com.talkcalc.data.ButtonSize
import com.talkcalc.ui.components.*

@Composable
fun CalculatorScreen(
    expression: String,
    resultPreview: String?,
    memoryValue: Double,
    isListening: Boolean,
    voiceStatusMessage: String?,
    buttonSize: ButtonSize,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onParenthesis: (Boolean) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onClearEntry: () -> Unit,
    onEquals: () -> Unit,
    onDisplayClick: () -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Display area
        AccessibleDisplay(
            expression = expression,
            resultPreview = resultPreview,
            angleUnit = AngleUnit.DEGREES,
            memoryValue = memoryValue,
            isScientific = false,
            onDisplayClick = onDisplayClick
        )

        // Voice Controls
        VoiceControls(
            isListening = isListening,
            voiceStatusMessage = voiceStatusMessage,
            onMicClick = onMicClick
        )

        // Keypad Grid
        // Row 1: C, CE, DEL, ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "C",
                accessibilityLabel = "Clear all entries",
                type = ButtonType.CLEAR,
                buttonSize = buttonSize,
                onClick = onClearAll,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "CE",
                accessibilityLabel = "Clear current entry",
                type = ButtonType.CLEAR,
                buttonSize = buttonSize,
                onClick = onClearEntry,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "⌫",
                accessibilityLabel = "Delete last character",
                type = ButtonType.CLEAR,
                buttonSize = buttonSize,
                onClick = onBackspace,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "÷",
                accessibilityLabel = "Divided by",
                type = ButtonType.OPERATOR,
                buttonSize = buttonSize,
                onClick = { onOperator("÷") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "7",
                accessibilityLabel = "Seven",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("7") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "8",
                accessibilityLabel = "Eight",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("8") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "9",
                accessibilityLabel = "Nine",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("9") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "×",
                accessibilityLabel = "Multiplied by",
                type = ButtonType.OPERATOR,
                buttonSize = buttonSize,
                onClick = { onOperator("×") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: 4, 5, 6, −
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "4",
                accessibilityLabel = "Four",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("4") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "5",
                accessibilityLabel = "Five",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("5") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "6",
                accessibilityLabel = "Six",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("6") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "−",
                accessibilityLabel = "Minus, subtraction",
                type = ButtonType.OPERATOR,
                buttonSize = buttonSize,
                onClick = { onOperator("−") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "1",
                accessibilityLabel = "One",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("1") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "2",
                accessibilityLabel = "Two",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("2") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "3",
                accessibilityLabel = "Three",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("3") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "+",
                accessibilityLabel = "Plus, addition",
                type = ButtonType.OPERATOR,
                buttonSize = buttonSize,
                onClick = { onOperator("+") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: ±, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "±",
                accessibilityLabel = "Toggle sign, positive or negative",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onToggleSign,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "0",
                accessibilityLabel = "Zero",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = { onDigit("0") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = ".",
                accessibilityLabel = "Decimal point",
                type = ButtonType.NUMBER,
                buttonSize = buttonSize,
                onClick = onDecimal,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "=",
                accessibilityLabel = "Calculate result",
                type = ButtonType.EQUALS,
                buttonSize = buttonSize,
                onClick = onEquals,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 6: %, (, ), Repeat
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorButton(
                text = "%",
                accessibilityLabel = "Percent",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onPercent,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "(",
                accessibilityLabel = "Open parenthesis",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onParenthesis(true) },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = ")",
                accessibilityLabel = "Close parenthesis",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onParenthesis(false) },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "Speak",
                accessibilityLabel = "Speak current calculation",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onDisplayClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
