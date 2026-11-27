package com.talkcalc.calculator

import kotlin.math.floor
import kotlin.math.pow

object ScientificFunctions {

    private const val EPSILON = 1e-12

    fun factorial(n: Double): CalculationResult {
        if (n < 0 || n != floor(n)) {
            return CalculationResult.Error(ErrorType.FACTORIAL_DOMAIN)
        }
        if (n > 170.0) {
            return CalculationResult.Error(ErrorType.OVERFLOW)
        }
        val intN = n.toInt()
        var result = 1.0
        for (i in 2..intN) {
            result *= i
        }
        val formatted = NumberToWords.formatNumber(result)
        val spoken = NumberToWords.convert(result)
        return CalculationResult.Success(
            value = result,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "${NumberToWords.convert(n)} factorial"
        )
    }

    fun sqrt(x: Double): CalculationResult {
        if (x < 0) {
            return CalculationResult.Error(ErrorType.NEGATIVE_SQRT)
        }
        val res = kotlin.math.sqrt(x)
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "square root of ${NumberToWords.convert(x)}"
        )
    }

    fun cbrt(x: Double): CalculationResult {
        val res = Math.cbrt(x)
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "cube root of ${NumberToWords.convert(x)}"
        )
    }

    fun square(x: Double): CalculationResult {
        val res = x * x
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "${NumberToWords.convert(x)} squared"
        )
    }

    fun cube(x: Double): CalculationResult {
        val res = x * x * x
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "${NumberToWords.convert(x)} cubed"
        )
    }

    fun reciprocal(x: Double): CalculationResult {
        if (kotlin.math.abs(x) < EPSILON) {
            return CalculationResult.Error(ErrorType.DIVISION_BY_ZERO)
        }
        val res = 1.0 / x
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "one divided by ${NumberToWords.convert(x)}"
        )
    }

    fun power(base: Double, exp: Double): CalculationResult {
        if (base < 0 && exp != floor(exp)) {
            return CalculationResult.Error(ErrorType.NEGATIVE_SQRT)
        }
        if (base == 0.0 && exp < 0) {
            return CalculationResult.Error(ErrorType.DIVISION_BY_ZERO)
        }
        val res = base.pow(exp)
        if (res.isInfinite()) {
            return CalculationResult.Error(ErrorType.OVERFLOW)
        }
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "${NumberToWords.convert(base)} to the power of ${NumberToWords.convert(exp)}"
        )
    }

    fun sin(x: Double, unit: AngleUnit): CalculationResult {
        val rad = if (unit == AngleUnit.DEGREES) Math.toRadians(x) else x
        var res = kotlin.math.sin(rad)
        if (kotlin.math.abs(res) < EPSILON) res = 0.0
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        val unitSpeech = if (unit == AngleUnit.DEGREES) "degrees" else "radians"
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "sine of ${NumberToWords.convert(x)} $unitSpeech"
        )
    }

    fun cos(x: Double, unit: AngleUnit): CalculationResult {
        val rad = if (unit == AngleUnit.DEGREES) Math.toRadians(x) else x
        var res = kotlin.math.cos(rad)
        if (kotlin.math.abs(res) < EPSILON) res = 0.0
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        val unitSpeech = if (unit == AngleUnit.DEGREES) "degrees" else "radians"
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "cosine of ${NumberToWords.convert(x)} $unitSpeech"
        )
    }

    fun tan(x: Double, unit: AngleUnit): CalculationResult {
        if (unit == AngleUnit.DEGREES) {
            val modAngle = kotlin.math.abs(x % 180.0)
            if (kotlin.math.abs(modAngle - 90.0) < EPSILON) {
                return CalculationResult.Error(ErrorType.TRIG_DOMAIN, "Tangent is undefined at 90 degrees", "Error. Tangent is undefined at ninety degrees.")
            }
        }
        val rad = if (unit == AngleUnit.DEGREES) Math.toRadians(x) else x
        val cosVal = kotlin.math.cos(rad)
        if (kotlin.math.abs(cosVal) < EPSILON) {
            return CalculationResult.Error(ErrorType.TRIG_DOMAIN, "Tangent is undefined", "Error. Tangent is undefined for this angle.")
        }
        var res = kotlin.math.tan(rad)
        if (kotlin.math.abs(res) < EPSILON) res = 0.0
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        val unitSpeech = if (unit == AngleUnit.DEGREES) "degrees" else "radians"
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "tangent of ${NumberToWords.convert(x)} $unitSpeech"
        )
    }

    fun asin(x: Double, unit: AngleUnit): CalculationResult {
        if (x < -1.0 || x > 1.0) {
            return CalculationResult.Error(ErrorType.TRIG_DOMAIN, "Input must be between -1 and 1", "Error. Inverse sine requires a value between negative one and one.")
        }
        val rad = kotlin.math.asin(x)
        val res = if (unit == AngleUnit.DEGREES) Math.toDegrees(rad) else rad
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "inverse sine of ${NumberToWords.convert(x)}"
        )
    }

    fun acos(x: Double, unit: AngleUnit): CalculationResult {
        if (x < -1.0 || x > 1.0) {
            return CalculationResult.Error(ErrorType.TRIG_DOMAIN, "Input must be between -1 and 1", "Error. Inverse cosine requires a value between negative one and one.")
        }
        val rad = kotlin.math.acos(x)
        val res = if (unit == AngleUnit.DEGREES) Math.toDegrees(rad) else rad
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "inverse cosine of ${NumberToWords.convert(x)}"
        )
    }

    fun atan(x: Double, unit: AngleUnit): CalculationResult {
        val rad = kotlin.math.atan(x)
        val res = if (unit == AngleUnit.DEGREES) Math.toDegrees(rad) else rad
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "inverse tangent of ${NumberToWords.convert(x)}"
        )
    }

    fun log10(x: Double): CalculationResult {
        if (x <= 0) {
            return CalculationResult.Error(ErrorType.INVALID_LOG)
        }
        val res = kotlin.math.log10(x)
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "log base ten of ${NumberToWords.convert(x)}"
        )
    }

    fun ln(x: Double): CalculationResult {
        if (x <= 0) {
            return CalculationResult.Error(ErrorType.INVALID_LOG)
        }
        val res = kotlin.math.ln(x)
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "natural log of ${NumberToWords.convert(x)}"
        )
    }

    fun exp(x: Double): CalculationResult {
        val res = kotlin.math.exp(x)
        if (res.isInfinite()) {
            return CalculationResult.Error(ErrorType.OVERFLOW)
        }
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "e to the power of ${NumberToWords.convert(x)}"
        )
    }

    fun abs(x: Double): CalculationResult {
        val res = kotlin.math.abs(x)
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "absolute value of ${NumberToWords.convert(x)}"
        )
    }

    fun mod(a: Double, b: Double): CalculationResult {
        if (kotlin.math.abs(b) < EPSILON) {
            return CalculationResult.Error(ErrorType.DIVISION_BY_ZERO)
        }
        val res = a % b
        val formatted = NumberToWords.formatNumber(res)
        val spoken = NumberToWords.convert(res)
        return CalculationResult.Success(
            value = res,
            formattedResult = formatted,
            spokenResult = spoken,
            expressionSpoken = "${NumberToWords.convert(a)} modulo ${NumberToWords.convert(b)}"
        )
    }
}
