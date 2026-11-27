package com.talkcalc.voice

import com.talkcalc.calculator.AngleUnit
import java.util.Locale

sealed class VoiceCommand {
    data class Calculate(val expression: String, val interpretedSpoken: String) : VoiceCommand()
    object Clear : VoiceCommand()
    object DeleteLast : VoiceCommand()
    object ReadExpression : VoiceCommand()
    object RepeatAnswer : VoiceCommand()
    data class SwitchAngleUnit(val unit: AngleUnit) : VoiceCommand()
    data class NavigateTo(val target: String) : VoiceCommand()
    data class Unrecognized(val rawText: String, val explanation: String) : VoiceCommand()
}

object VoiceCommandParser {

    private val NUMBER_WORDS = mapOf(
        "zero" to "0", "one" to "1", "two" to "2", "three" to "3", "four" to "4",
        "five" to "5", "six" to "6", "seven" to "7", "eight" to "8", "nine" to "9",
        "ten" to "10", "eleven" to "11", "twelve" to "12", "thirteen" to "13",
        "fourteen" to "14", "fifteen" to "15", "sixteen" to "16", "seventeen" to "17",
        "eighteen" to "18", "nineteen" to "19", "twenty" to "20", "thirty" to "30",
        "forty" to "40", "fifty" to "50", "sixty" to "60", "seventy" to "70",
        "eighty" to "80", "ninety" to "90"
    )

    fun parse(rawInput: String): VoiceCommand {
        val input = rawInput.trim().lowercase(Locale.US)
        if (input.isBlank()) {
            return VoiceCommand.Unrecognized(rawInput, "No voice input detected.")
        }

        // Control Commands
        if (input.contains("clear") || input == "reset" || input == "empty") {
            return VoiceCommand.Clear
        }

        if (input.contains("delete last") || input.contains("backspace") || input == "delete" || input == "undo") {
            return VoiceCommand.DeleteLast
        }

        if (input.contains("read expression") || input.contains("current expression") || input.contains("what is current") || input.contains("read current")) {
            return VoiceCommand.ReadExpression
        }

        if (input.contains("repeat answer") || input.contains("repeat result") || input.contains("repeat last") || input == "repeat") {
            return VoiceCommand.RepeatAnswer
        }

        // Navigation Commands
        if (input.contains("open scientific") || input.contains("scientific calculator") || input.contains("switch to scientific")) {
            return VoiceCommand.NavigateTo("scientific")
        }

        if (input.contains("open basic") || input.contains("basic calculator") || input.contains("switch to basic")) {
            return VoiceCommand.NavigateTo("basic")
        }

        if (input.contains("open history") || input.contains("calculation history") || input.contains("read history")) {
            return VoiceCommand.NavigateTo("history")
        }

        if (input.contains("open settings") || input.contains("settings")) {
            return VoiceCommand.NavigateTo("settings")
        }

        // Angle Unit
        if (input.contains("switch to radians") || input.contains("set radians") || input == "radians") {
            return VoiceCommand.SwitchAngleUnit(AngleUnit.RADIANS)
        }
        if (input.contains("switch to degrees") || input.contains("set degrees") || input == "degrees") {
            return VoiceCommand.SwitchAngleUnit(AngleUnit.DEGREES)
        }

        // Mathematical Calculation Command
        val expression = extractMathExpression(input)
        if (expression.isNotBlank()) {
            return VoiceCommand.Calculate(expression, rawInput)
        }

        return VoiceCommand.Unrecognized(rawInput, "Sorry, I could not understand the calculation. Please try again.")
    }

    private fun extractMathExpression(text: String): String {
        // Strip common conversational filler prefixes
        var cleaned = text
            .replace(Regex("^(calculate|what is the|what is|how much is|compute|evaluate|tell me|find the|find)\\s+"), "")
            .replace(Regex("\\b(please|result of|answer of|equals)\\b"), " ")
            .trim()

        // Handle composite words like "eighty-one" -> "eighty one"
        cleaned = cleaned.replace("-", " ")

        // Normalise function calls
        cleaned = cleaned
            .replace("square root of", "sqrt(")
            .replace("square root", "sqrt(")
            .replace("cube root of", "cbrt(")
            .replace("cube root", "cbrt(")
            .replace("inverse sine of", "asin(")
            .replace("inverse cosine of", "acos(")
            .replace("inverse tangent of", "atan(")
            .replace("sine of", "sin(")
            .replace("sin of", "sin(")
            .replace("cosine of", "cos(")
            .replace("cos of", "cos(")
            .replace("tangent of", "tan(")
            .replace("tan of", "tan(")
            .replace("log base ten of", "log(")
            .replace("log base 10 of", "log(")
            .replace("log of", "log(")
            .replace("natural log of", "ln(")
            .replace("absolute value of", "abs(")

        // Normalise operators
        cleaned = cleaned
            .replace("multiplied by", " * ")
            .replace("times", " * ")
            .replace("into", " * ")
            .replace("divided by", " / ")
            .replace("over", " / ")
            .replace("plus", " + ")
            .replace("add", " + ")
            .replace("minus", " - ")
            .replace("subtract", " - ")
            .replace("negative", " -")
            .replace("to the power of", " ^ ")
            .replace("power of", " ^ ")
            .replace("raised to", " ^ ")
            .replace("squared", " ^ 2 ")
            .replace("cubed", " ^ 3 ")
            .replace("percent", " % ")
            .replace("factorial", " ! ")
            .replace("degrees", " ") // If user said "sine of thirty degrees", degree unit is handled by angle mode
            .replace("degree", " ")
            .replace("radians", " ")
            .replace("radian", " ")

        // Convert spoken number words to numerals
        val tokens = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
        val processedTokens = mutableListOf<String>()

        var i = 0
        while (i < tokens.size) {
            val t = tokens[i]
            // Check for compound numbers like "twenty" "five" -> 25
            if (NUMBER_WORDS.containsKey(t)) {
                var currentVal = NUMBER_WORDS[t]!!.toLong()
                if (t in listOf("twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety") &&
                    i + 1 < tokens.size && NUMBER_WORDS.containsKey(tokens[i + 1]) &&
                    (NUMBER_WORDS[tokens[i + 1]]!!.toLong() in 1..9)
                ) {
                    currentVal += NUMBER_WORDS[tokens[i + 1]]!!.toLong()
                    i++
                }
                // Check if followed by "hundred" or "thousand"
                if (i + 1 < tokens.size && tokens[i + 1] == "hundred") {
                    currentVal *= 100
                    i++
                }
                if (i + 1 < tokens.size && tokens[i + 1] == "thousand") {
                    currentVal *= 1000
                    i++
                }
                processedTokens.add(currentVal.toString())
            } else if (t == "hundred") {
                processedTokens.add("100")
            } else if (t == "thousand") {
                processedTokens.add("1000")
            } else if (t == "point") {
                processedTokens.add(".")
            } else if (t == "pi") {
                processedTokens.add("π")
            } else {
                processedTokens.add(t)
            }
            i++
        }

        var result = processedTokens.joinToString(" ")
            .replace(" . ", ".")
            .replace(" ( ", "(")
            .replace("( ", "(")
            .replace(" ) ", ")")
            .replace(" )", ")")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Close parentheses if left open
        val openCount = result.count { it == '(' }
        val closeCount = result.count { it == ')' }
        if (openCount > closeCount) {
            result += ")".repeat(openCount - closeCount)
        }

        return result
    }
}
