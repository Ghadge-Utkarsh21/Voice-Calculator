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
fun ScientificCalculatorScreen(
    expression: String,
    resultPreview: String?,
    angleUnit: AngleUnit,
    memoryValue: Double,
    isListening: Boolean,
    voiceStatusMessage: String?,
    buttonSize: ButtonSize,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onParenthesis: (Boolean) -> Unit,
    onSquare: () -> Unit,
    onCube: () -> Unit,
    onPower: () -> Unit,
    onFactorial: () -> Unit,
    onReciprocal: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryClear: () -> Unit,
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
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Display area
        AccessibleDisplay(
            expression = expression,
            resultPreview = resultPreview,
            angleUnit = angleUnit,
            memoryValue = memoryValue,
            isScientific = true,
            onDisplayClick = onDisplayClick
        )

        // Voice Controls
        VoiceControls(
            isListening = isListening,
            voiceStatusMessage = voiceStatusMessage,
            onMicClick = onMicClick
        )

        // Row 1: Angle Unit, MC, MR, M+, M-
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = angleUnit.displayName,
                accessibilityLabel = "Angle mode: currently ${angleUnit.spokenName}. Tap to switch.",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onToggleAngleUnit,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "MC",
                accessibilityLabel = "Memory clear",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onMemoryClear,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "MR",
                accessibilityLabel = "Memory recall",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onMemoryRecall,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "M+",
                accessibilityLabel = "Memory add",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onMemoryAdd,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "M−",
                accessibilityLabel = "Memory subtract",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onMemorySubtract,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 2: sin, cos, tan, log, ln
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = "sin",
                accessibilityLabel = "Sine",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("sin") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "cos",
                accessibilityLabel = "Cosine",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("cos") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "tan",
                accessibilityLabel = "Tangent",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("tan") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "log",
                accessibilityLabel = "Logarithm base 10",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("log") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "ln",
                accessibilityLabel = "Natural logarithm",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("ln") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 3: asin, acos, atan, e^x, |x|
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = "asin",
                accessibilityLabel = "Inverse sine",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("asin") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "acos",
                accessibilityLabel = "Inverse cosine",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("acos") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "atan",
                accessibilityLabel = "Inverse tangent",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("atan") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "eˣ",
                accessibilityLabel = "Exponential, e to the power of x",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("exp") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "|x|",
                accessibilityLabel = "Absolute value",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("abs") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 4: √, ∛, x², x³, xʸ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = "√",
                accessibilityLabel = "Square root",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("sqrt") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "∛",
                accessibilityLabel = "Cube root",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onFunction("cbrt") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "x²",
                accessibilityLabel = "Square",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onSquare,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "x³",
                accessibilityLabel = "Cube",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onCube,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "xʸ",
                accessibilityLabel = "Power, exponent",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onPower,
                modifier = Modifier.weight(1f)
            )
        }

        // Row 5: 1/x, n!, π, e, ⌫
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = "1/x",
                accessibilityLabel = "Reciprocal, one divided by x",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onReciprocal,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "n!",
                accessibilityLabel = "Factorial",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = onFactorial,
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "π",
                accessibilityLabel = "Pi constant",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onConstant("π") },
                modifier = Modifier.weight(1f)
            )
            CalculatorButton(
                text = "e",
                accessibilityLabel = "Euler's number constant",
                type = ButtonType.FUNCTION,
                buttonSize = buttonSize,
                onClick = { onConstant("e") },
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
        }

        // Row 6: C, (, ), ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalculatorButton(
                text = "C",
                accessibilityLabel = "Clear all",
                type = ButtonType.CLEAR,
                buttonSize = buttonSize,
                onClick = onClearAll,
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
                text = "÷",
                accessibilityLabel = "Divided by",
                type = ButtonType.OPERATOR,
                buttonSize = buttonSize,
                onClick = { onOperator("÷") },
                modifier = Modifier.weight(1f)
            )
        }

        // Row 7: 7, 8, 9, ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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

        // Row 8: 4, 5, 6, −
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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

        // Row 9: 1, 2, 3, +
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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

        // Row 10: ±, 0, ., =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
    }
}
