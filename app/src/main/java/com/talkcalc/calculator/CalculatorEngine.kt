package com.talkcalc.calculator

class CalculatorEngine(
    var angleUnit: AngleUnit = AngleUnit.DEGREES
) {
    var expression: String = ""
        private set

    var memoryValue: Double = 0.0
        private set

    var lastResult: CalculationResult? = null
        private set

    fun getDisplayExpression(): String {
        return if (expression.isEmpty()) "0" else expression
    }

    fun appendDigit(digit: String): String {
        // If last calculation was successful and expression is empty or user enters new number, reset
        if (lastResult != null && isExpressionFinished()) {
            expression = ""
            lastResult = null
        }
        expression += digit
        return digit
    }

    fun appendDecimal(): String {
        if (lastResult != null && isExpressionFinished()) {
            expression = "0."
            lastResult = null
            return "zero point"
        }
        if (expression.isEmpty() || isLastCharOperator()) {
            expression += "0."
            return "zero point"
        }
        // Check if current token already has decimal
        val lastNumber = getLastNumberToken()
        return if (!lastNumber.contains(".")) {
            expression += "."
            "point"
        } else {
            ""
        }
    }

    fun appendOperator(op: String): String {
        lastResult = null
        if (expression.isEmpty()) {
            if (op == "-" || op == "−") {
                expression = "-"
                return "negative"
            }
            expression = "0 $op "
            return "zero " + spokenOperatorName(op)
        }

        if (isLastCharOperator()) {
            // Replace the trailing operator
            expression = expression.trimEnd().dropLast(1).trimEnd() + " $op "
        } else {
            expression = "$expression $op "
        }
        return spokenOperatorName(op)
    }

    fun appendFunction(funcName: String): String {
        lastResult = null
        val spoken = when (funcName) {
            "sin" -> "sine of"
            "cos" -> "cosine of"
            "tan" -> "tangent of"
            "asin" -> "inverse sine of"
            "acos" -> "inverse cosine of"
            "atan" -> "inverse tangent of"
            "sqrt", "√" -> "square root of"
            "cbrt", "∛" -> "cube root of"
            "log" -> "log base ten of"
            "ln" -> "natural log of"
            "abs" -> "absolute value of"
            "exp" -> "exponential of"
            else -> funcName
        }

        val prefix = if (expression.isNotEmpty() && !isLastCharOperator() && !expression.endsWith("(")) " × " else ""
        val func = if (funcName == "√") "sqrt" else if (funcName == "∛") "cbrt" else funcName
        expression += "$prefix$func("
        return spoken
    }

    fun appendConstant(constant: String): String {
        lastResult = null
        val (symbol, spoken) = when (constant.lowercase()) {
            "pi", "π" -> "π" to "pi"
            "e" -> "e" to "Euler's constant"
            else -> constant to constant
        }
        val prefix = if (expression.isNotEmpty() && !isLastCharOperator() && !expression.endsWith("(")) " × " else ""
        expression += "$prefix$symbol"
        return spoken
    }

    fun appendParenthesis(open: Boolean): String {
        lastResult = null
        return if (open) {
            val prefix = if (expression.isNotEmpty() && !isLastCharOperator() && !expression.endsWith("(")) " × " else ""
            expression += "$prefix("
            "open parenthesis"
        } else {
            val openCount = expression.count { it == '(' }
            val closeCount = expression.count { it == ')' }
            if (openCount > closeCount) {
                expression += ")"
                "close parenthesis"
            } else {
                ""
            }
        }
    }

    fun appendSquare(): String {
        if (expression.isEmpty()) return ""
        expression += "^2"
        return "squared"
    }

    fun appendCube(): String {
        if (expression.isEmpty()) return ""
        expression += "^3"
        return "cubed"
    }

    fun appendPower(): String {
        if (expression.isEmpty()) return ""
        expression += "^"
        return "to the power of"
    }

    fun appendFactorial(): String {
        if (expression.isEmpty() || isLastCharOperator()) return ""
        expression += "!"
        return "factorial"
    }

    fun appendPercent(): String {
        if (expression.isEmpty() || isLastCharOperator()) return ""
        expression += "%"
        return "percent"
    }

    fun appendReciprocal(): String {
        return if (expression.isNotEmpty() && !isLastCharOperator()) {
            val lastNum = getLastNumberToken()
            if (lastNum.isNotEmpty()) {
                val idx = expression.lastIndexOf(lastNum)
                expression = expression.substring(0, idx) + "(1 ÷ $lastNum)"
                "reciprocal of $lastNum"
            } else {
                expression = "1 ÷ ($expression)"
                "one divided by expression"
            }
        } else {
            ""
        }
    }

    fun toggleSign(): String {
        if (expression.isEmpty()) {
            expression = "-"
            return "negative"
        }

        val lastNum = getLastNumberToken()
        if (lastNum.isNotEmpty()) {
            val idx = expression.lastIndexOf(lastNum)
            val before = expression.substring(0, idx)
            return if (before.endsWith("-")) {
                expression = before.dropLast(1) + lastNum
                "positive $lastNum"
            } else {
                expression = "$before(-$lastNum)"
                "negative $lastNum"
            }
        }
        return ""
    }

    fun backspace(): String {
        if (expression.isEmpty()) return "empty"
        lastResult = null

        expression = expression.trimEnd()
        if (expression.isEmpty()) return "empty"

        // Check if ending with a function like "sin(" or "sqrt("
        for (fn in listOf("asin(", "acos(", "atan(", "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "log(", "exp(", "abs(", "ln(")) {
            if (expression.endsWith(fn)) {
                expression = expression.dropLast(fn.length).trimEnd()
                return "deleted ${fn.dropLast(1)}"
            }
        }

        val lastChar = expression.last()
        expression = expression.dropLast(1).trimEnd()
        return "deleted ${NumberToWords.digitToWord(lastChar)}"
    }

    fun clearAll(): String {
        expression = ""
        lastResult = null
        return "cleared"
    }

    fun clearEntry(): String {
        if (expression.isEmpty()) return "cleared"
        val lastNum = getLastNumberToken()
        if (lastNum.isNotEmpty()) {
            val idx = expression.lastIndexOf(lastNum)
            expression = expression.substring(0, idx).trimEnd()
            return "cleared $lastNum"
        }
        return clearAll()
    }

    fun calculate(): CalculationResult {
        if (expression.isBlank()) {
            return CalculationResult.Error(ErrorType.SYNTAX_ERROR, "No expression entered", "No expression to calculate.")
        }
        val parser = ExpressionParser(angleUnit)
        val result = parser.evaluate(expression)
        lastResult = result

        if (result is CalculationResult.Success) {
            // Keep formatted result in expression so user can continue chaining
            expression = result.formattedResult
        }
        return result
    }

    fun preview(): CalculationResult? {
        if (expression.isBlank() || isLastCharOperator()) return null
        return try {
            val parser = ExpressionParser(angleUnit)
            parser.evaluate(expression)
        } catch (_: Exception) {
            null
        }
    }

    fun memoryAdd(): String {
        val calc = calculate()
        return if (calc is CalculationResult.Success) {
            memoryValue += calc.value
            "Added to memory. Memory is now ${NumberToWords.convert(memoryValue)}"
        } else {
            "Cannot add error to memory"
        }
    }

    fun memorySubtract(): String {
        val calc = calculate()
        return if (calc is CalculationResult.Success) {
            memoryValue -= calc.value
            "Subtracted from memory. Memory is now ${NumberToWords.convert(memoryValue)}"
        } else {
            "Cannot subtract error from memory"
        }
    }

    fun memoryRecall(): String {
        val formatted = NumberToWords.formatNumber(memoryValue)
        val spoken = NumberToWords.convert(memoryValue)
        val prefix = if (expression.isNotEmpty() && !isLastCharOperator() && !expression.endsWith("(")) " × " else ""
        expression += "$prefix$formatted"
        return "Recalled memory $spoken"
    }

    fun memoryClear(): String {
        memoryValue = 0.0
        return "Memory cleared"
    }

    fun setExpressionDirect(newExpr: String) {
        expression = newExpr
        lastResult = null
    }

    private fun isExpressionFinished(): Boolean {
        // If last was success and contains just a number, user might be starting a new calculation
        return expression.toDoubleOrNull() != null
    }

    private fun isLastCharOperator(): Boolean {
        val trimmed = expression.trimEnd()
        if (trimmed.isEmpty()) return false
        val c = trimmed.last()
        return c == '+' || c == '-' || c == '−' || c == '×' || c == '*' || c == '÷' || c == '/' || c == '^' || c == '%'
    }

    private fun spokenOperatorName(op: String): String {
        return when (op.trim()) {
            "+" -> "plus"
            "-", "−" -> "minus"
            "×", "*" -> "multiplied by"
            "÷", "/" -> "divided by"
            "^" -> "to the power of"
            "%" -> "percent"
            else -> op
        }
    }

    private fun getLastNumberToken(): String {
        val tokens = expression.split(Regex("[+\\-×*÷/^%() ]"))
        return tokens.lastOrNull { it.isNotEmpty() } ?: ""
    }
}
