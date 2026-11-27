package com.talkcalc.calculator

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object NumberToWords {

    private val ONES = arrayOf(
        "", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
        "seventeen", "eighteen", "nineteen"
    )

    private val TENS = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
    )

    private val DIGIT_WORDS = mapOf(
        '0' to "zero",
        '1' to "one",
        '2' to "two",
        '3' to "three",
        '4' to "four",
        '5' to "five",
        '6' to "six",
        '7' to "seven",
        '8' to "eight",
        '9' to "nine",
        '.' to "point",
        '-' to "negative"
    )

    /**
     * Converts a single digit or sign char to spoken word.
     */
    fun digitToWord(char: Char): String {
        return DIGIT_WORDS[char] ?: char.toString()
    }

    /**
     * Speaks each digit individually (e.g. 123 -> "one two three").
     */
    fun speakDigits(numberStr: String): String {
        val trimmed = numberStr.trim()
        if (trimmed.isEmpty()) return ""
        val words = mutableListOf<String>()
        for (char in trimmed) {
            when (char) {
                '-' -> words.add("negative")
                '.' -> words.add("point")
                in '0'..'9' -> words.add(digitToWord(char))
                ' ' -> {}
                else -> words.add(char.toString())
            }
        }
        return words.joinToString(" ")
    }

    /**
     * Converts a double value into full natural spoken English.
     * E.g. 1234 -> "one thousand two hundred thirty-four"
     * 0.5 -> "zero point five"
     * -48 -> "negative forty-eight"
     */
    fun convert(value: Double): String {
        if (value.isNaN()) return "not a number"
        if (value.isInfinite()) {
            return if (value > 0) "infinity" else "negative infinity"
        }

        // Format to avoid extreme float inaccuracies
        val formatted = formatNumber(value)
        return convertFormattedString(formatted)
    }

    /**
     * Converts a formatted string (like "1234.56" or "-42") into spoken words.
     */
    fun convertFormattedString(numberStr: String): String {
        val clean = numberStr.replace(",", "").trim()
        if (clean.isEmpty()) return ""
        if (clean == "0" || clean == "+0" || clean == "-0") return "zero"

        var prefix = ""
        var numPart = clean
        if (numPart.startsWith("-")) {
            prefix = "negative "
            numPart = numPart.substring(1)
        } else if (numPart.startsWith("+")) {
            numPart = numPart.substring(1)
        }

        // Check for scientific notation like 1.5e8
        if (numPart.contains("e", ignoreCase = true)) {
            val parts = numPart.split(Regex("[eE]"))
            if (parts.size == 2) {
                val mantissa = convertFormattedString(parts[0])
                val exponent = convertFormattedString(parts[1])
                return "${prefix}${mantissa} times ten to the power of ${exponent}".trim()
            }
        }

        val dotIndex = numPart.indexOf('.')
        return if (dotIndex == -1) {
            // Pure integer
            val intVal = numPart.toLongOrNull()
            if (intVal != null) {
                "$prefix${convertInteger(intVal)}".trim()
            } else {
                // Number too large for Long, speak digit by digit
                "$prefix${speakDigits(numPart)}".trim()
            }
        } else {
            val intStr = numPart.substring(0, dotIndex).ifEmpty { "0" }
            val fracStr = numPart.substring(dotIndex + 1)
            val intPart = intStr.toLongOrNull()?.let { convertInteger(it) } ?: speakDigits(intStr)
            val fracPart = speakDigits(fracStr)
            if (fracPart.isEmpty()) {
                "$prefix$intPart".trim()
            } else {
                "$prefix$intPart point $fracPart".trim()
            }
        }
    }

    private fun convertInteger(n: Long): String {
        if (n == 0L) return "zero"
        var num = n
        var result = ""

        if (num >= 1_000_000_000_000_000L) {
            // Quadrillion+ or overflow: speak digits
            return speakDigits(num.toString())
        }

        if (num >= 1_000_000_000_000L) {
            val trillions = num / 1_000_000_000_000L
            result += convertUnderThousand(trillions.toInt()) + " trillion "
            num %= 1_000_000_000_000L
        }

        if (num >= 1_000_000_000L) {
            val billions = num / 1_000_000_000L
            result += convertUnderThousand(billions.toInt()) + " billion "
            num %= 1_000_000_000L
        }

        if (num >= 1_000_000L) {
            val millions = num / 1_000_000L
            result += convertUnderThousand(millions.toInt()) + " million "
            num %= 1_000_000L
        }

        if (num >= 1000L) {
            val thousands = num / 1000L
            result += convertUnderThousand(thousands.toInt()) + " thousand "
            num %= 1000L
        }

        if (num > 0L) {
            result += convertUnderThousand(num.toInt())
        }

        return result.trim()
    }

    private fun convertUnderThousand(n: Int): String {
        var num = n
        var result = ""
        if (num >= 100) {
            result += ONES[num / 100] + " hundred "
            num %= 100
        }
        if (num >= 20) {
            val tens = TENS[num / 10]
            val ones = ONES[num % 10]
            result += if (ones.isNotEmpty()) "$tens-$ones" else tens
        } else if (num > 0) {
            result += ONES[num]
        }
        return result.trim()
    }

    /**
     * Formats a double to clean human-readable representation:
     * - Removes trailing zeros (e.g. 5.0 -> "5")
     * - Uses up to 10 decimal places without unnecessary scientific notation for ordinary sizes
     */
    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"

        // Handle exact zero
        if (value == 0.0 || value == -0.0) return "0"

        // If the number is an integer in range
        if (value % 1.0 == 0.0 && value >= -1e14 && value <= 1e14) {
            return value.toLong().toString()
        }

        // For very large or very small numbers, use scientific notation
        val absVal = Math.abs(value)
        if (absVal >= 1e12 || (absVal < 1e-6 && absVal > 0.0)) {
            val df = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return df.format(value).replace("E", "e")
        }

        val bd = BigDecimal(value.toString())
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return bd.toPlainString()
    }

    /**
     * Translates a mathematical expression string into natural spoken English.
     * E.g. "8 × 5" -> "eight multiplied by five"
     * "sin(30)" -> "sine of thirty"
     */
    fun speakExpression(expr: String, angleUnit: AngleUnit = AngleUnit.DEGREES): String {
        if (expr.isBlank()) return "empty"

        var spoken = expr
            .replace("×", " multiplied by ")
            .replace("*", " multiplied by ")
            .replace("÷", " divided by ")
            .replace("/", " divided by ")
            .replace("+", " plus ")
            .replace("−", " minus ")
            .replace("-", " minus ")
            .replace("^", " to the power of ")
            .replace("%", " percent ")
            .replace("sqrt", " square root of ")
            .replace("√", " square root of ")
            .replace("cbrt", " cube root of ")
            .replace("∛", " cube root of ")
            .replace("asin", " inverse sine of ")
            .replace("acos", " inverse cosine of ")
            .replace("atan", " inverse tangent of ")
            .replace("sin", " sine of ")
            .replace("cos", " cosine of ")
            .replace("tan", " tangent of ")
            .replace("log", " log base ten of ")
            .replace("ln", " natural log of ")
            .replace("abs", " absolute value of ")
            .replace("pi", " pi ")
            .replace("π", " pi ")
            .replace("e", " Euler's constant ")
            .replace("!", " factorial ")
            .replace("(", " open parenthesis ")
            .replace(")", " close parenthesis ")

        // Replace number tokens with spoken words where appropriate
        val tokens = spoken.trim().split(Regex("\\s+"))
        val convertedTokens = tokens.map { token ->
            val num = token.toDoubleOrNull()
            if (num != null) {
                convert(num)
            } else {
                token
            }
        }

        return convertedTokens.joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
