package com.talkcalc.calculator

enum class AngleUnit(val displayName: String, val spokenName: String) {
    DEGREES("DEG", "degrees"),
    RADIANS("RAD", "radians")
}

enum class ErrorType(val displayMessage: String, val spokenMessage: String) {
    DIVISION_BY_ZERO(
        "Cannot divide by zero",
        "Error. Division by zero is not allowed."
    ),
    NEGATIVE_SQRT(
        "No real square root for negative number",
        "Error. This calculation has no real-number result."
    ),
    INVALID_LOG(
        "Logarithm requires positive number",
        "Error. The logarithm requires a positive number."
    ),
    FACTORIAL_DOMAIN(
        "Factorial requires positive integer",
        "Error. Factorial is only defined for non-negative integers."
    ),
    TRIG_DOMAIN(
        "Input out of trigonometric domain",
        "Error. Value is out of domain for this trigonometric function."
    ),
    SYNTAX_ERROR(
        "Invalid mathematical expression",
        "Invalid mathematical expression. Please try again."
    ),
    OVERFLOW(
        "Number is too large to represent",
        "Error. Result is too large."
    ),
    GENERIC_ERROR(
        "Calculation error",
        "Calculation error. Please check your expression."
    )
}

sealed class CalculationResult {
    data class Success(
        val value: Double,
        val formattedResult: String,
        val spokenResult: String,
        val expressionSpoken: String
    ) : CalculationResult()

    data class Error(
        val errorType: ErrorType,
        val userFriendlyMessage: String = errorType.displayMessage,
        val spokenMessage: String = errorType.spokenMessage
    ) : CalculationResult()
}
