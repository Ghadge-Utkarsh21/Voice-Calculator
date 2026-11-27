package com.talkcalc.calculator

import kotlin.math.*

class ExpressionParser(private val angleUnit: AngleUnit = AngleUnit.DEGREES) {

    class ParseException(val errorType: ErrorType, message: String) : Exception(message)

    fun evaluate(rawExpr: String): CalculationResult {
        val trimmed = rawExpr.trim()
        if (trimmed.isEmpty()) {
            return CalculationResult.Error(ErrorType.SYNTAX_ERROR, "Empty expression", "Expression is empty.")
        }

        return try {
            val normalized = prepareExpression(trimmed)
            val lexer = Lexer(normalized)
            val tokens = lexer.tokenize()
            val parser = Parser(tokens, angleUnit)
            val value = parser.parse()

            if (value.isNaN()) {
                return CalculationResult.Error(ErrorType.GENERIC_ERROR, "Result is undefined", "Calculation resulted in an undefined value.")
            }
            if (value.isInfinite()) {
                return CalculationResult.Error(ErrorType.OVERFLOW, "Result overflowed", "Calculation resulted in infinity.")
            }

            val formatted = NumberToWords.formatNumber(value)
            val spokenVal = NumberToWords.convert(value)
            val spokenExpr = NumberToWords.speakExpression(trimmed, angleUnit)

            CalculationResult.Success(
                value = value,
                formattedResult = formatted,
                spokenResult = spokenVal,
                expressionSpoken = spokenExpr
            )
        } catch (e: ParseException) {
            CalculationResult.Error(e.errorType, e.message ?: e.errorType.displayMessage, e.errorType.spokenMessage)
        } catch (e: Exception) {
            CalculationResult.Error(ErrorType.SYNTAX_ERROR, "Invalid expression", "Invalid mathematical expression. Please try again.")
        }
    }

    private fun prepareExpression(expr: String): String {
        var s = expr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("mod", "%")
            .replace(" ", "")

        // Auto-close open parentheses if user didn't close them
        var openParen = 0
        for (c in s) {
            if (c == '(') openParen++
            else if (c == ')') openParen--
        }
        if (openParen > 0) {
            s += ")".repeat(openParen)
        }

        // Insert implicit multiplication:
        // 1) digit followed by '(', 'p' (pi), 'e', or function name
        // 2) ')' followed by digit, '(', or function
        val sb = StringBuilder()
        for (i in s.indices) {
            val c = s[i]
            sb.append(c)
            if (i < s.length - 1) {
                val next = s[i + 1]
                val isCurrentDigit = c.isDigit() || c == '.'
                val isNextLetter = next.isLetter()
                val isNextParen = next == '('

                if (isCurrentDigit && (isNextParen || (isNextLetter && !c.isDigit()))) {
                    // check if part of number exponent e.g. 1e5
                    val isSciExp = (c.isDigit() && (next == 'e' || next == 'E') && i + 2 < s.length && (s[i + 2].isDigit() || s[i + 2] == '-' || s[i + 2] == '+'))
                    if (!isSciExp) {
                        sb.append('*')
                    }
                } else if (c == ')' && (next.isDigit() || next == '(' || isNextLetter)) {
                    sb.append('*')
                } else if (c == '!' && (next.isDigit() || next == '(' || isNextLetter)) {
                    sb.append('*')
                } else if (c == '%' && (next.isDigit() || next == '(' || isNextLetter)) {
                    sb.append('*')
                }
            }
        }
        return sb.toString()
    }

    // Token Types
    enum class TokenType {
        NUMBER, PLUS, MINUS, MULTIPLY, DIVIDE, POWER, MODULO,
        LPAREN, RPAREN, FACTORIAL, PERCENT,
        IDENTIFIER, EOF
    }

    data class Token(val type: TokenType, val text: String, val value: Double = 0.0)

    private class Lexer(val input: String) {
        private var pos = 0

        fun tokenize(): List<Token> {
            val tokens = mutableListOf<Token>()
            while (pos < input.length) {
                val c = input[pos]
                when {
                    c.isWhitespace() -> pos++
                    c == '+' -> { tokens.add(Token(TokenType.PLUS, "+")); pos++ }
                    c == '-' -> { tokens.add(Token(TokenType.MINUS, "-")); pos++ }
                    c == '*' -> { tokens.add(Token(TokenType.MULTIPLY, "*")); pos++ }
                    c == '/' -> { tokens.add(Token(TokenType.DIVIDE, "/")); pos++ }
                    c == '^' -> { tokens.add(Token(TokenType.POWER, "^")); pos++ }
                    c == '%' -> { tokens.add(Token(TokenType.PERCENT, "%")); pos++ }
                    c == '!' -> { tokens.add(Token(TokenType.FACTORIAL, "!")); pos++ }
                    c == '(' -> { tokens.add(Token(TokenType.LPAREN, "(")); pos++ }
                    c == ')' -> { tokens.add(Token(TokenType.RPAREN, ")")); pos++ }
                    c.isDigit() || (c == '.' && pos + 1 < input.length && input[pos + 1].isDigit()) -> {
                        tokens.add(readNumber())
                    }
                    c.isLetter() -> {
                        tokens.add(readIdentifier())
                    }
                    else -> {
                        throw ParseException(ErrorType.SYNTAX_ERROR, "Unexpected character: $c")
                    }
                }
            }
            tokens.add(Token(TokenType.EOF, ""))
            return tokens
        }

        private fun readNumber(): Token {
            val start = pos
            var hasDot = false
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
                if (input[pos] == '.') {
                    if (hasDot) break
                    hasDot = true
                }
                pos++
            }
            // Check scientific notation: e.g. 1.2e-4
            if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
                val nextPos = pos + 1
                if (nextPos < input.length && (input[nextPos].isDigit() || input[nextPos] == '+' || input[nextPos] == '-')) {
                    pos++ // consume 'e'
                    if (input[pos] == '+' || input[pos] == '-') pos++
                    while (pos < input.length && input[pos].isDigit()) {
                        pos++
                    }
                }
            }
            val numStr = input.substring(start, pos)
            val d = numStr.toDoubleOrNull() ?: throw ParseException(ErrorType.SYNTAX_ERROR, "Invalid number: $numStr")
            return Token(TokenType.NUMBER, numStr, d)
        }

        private fun readIdentifier(): Token {
            val start = pos
            while (pos < input.length && input[pos].isLetter()) {
                pos++
            }
            val ident = input.substring(start, pos).lowercase()
            return Token(TokenType.IDENTIFIER, ident)
        }
    }

    private class Parser(private val tokens: List<Token>, private val angleUnit: AngleUnit) {
        private var idx = 0

        private fun peek(): Token = tokens[idx]
        private fun advance(): Token = tokens[idx++]

        fun parse(): Double {
            val result = parseExpression()
            if (peek().type != TokenType.EOF) {
                throw ParseException(ErrorType.SYNTAX_ERROR, "Unexpected token: ${peek().text}")
            }
            return result
        }

        // expression = term (('+' | '-') term)*
        private fun parseExpression(): Double {
            var left = parseTerm()
            while (peek().type == TokenType.PLUS || peek().type == TokenType.MINUS) {
                val op = advance()
                val right = parseTerm()
                left = if (op.type == TokenType.PLUS) left + right else left - right
            }
            return left
        }

        // term = power (('*' | '/' | '%') power)*
        private fun parseTerm(): Double {
            var left = parsePower()
            while (peek().type == TokenType.MULTIPLY || peek().type == TokenType.DIVIDE || peek().type == TokenType.MODULO) {
                val op = advance()
                val right = parsePower()
                left = when (op.type) {
                    TokenType.MULTIPLY -> left * right
                    TokenType.DIVIDE -> {
                        if (abs(right) < 1e-15) {
                            throw ParseException(ErrorType.DIVISION_BY_ZERO, "Division by zero")
                        }
                        left / right
                    }
                    TokenType.MODULO -> {
                        if (abs(right) < 1e-15) {
                            throw ParseException(ErrorType.DIVISION_BY_ZERO, "Modulo by zero")
                        }
                        left % right
                    }
                    else -> left
                }
            }
            return left
        }

        // power = unary ('^' power)?
        private fun parsePower(): Double {
            val base = parseUnary()
            if (peek().type == TokenType.POWER) {
                advance()
                val exp = parsePower() // right-associative
                val res = ScientificFunctions.power(base, exp)
                if (res is CalculationResult.Error) {
                    throw ParseException(res.errorType, res.userFriendlyMessage)
                }
                return (res as CalculationResult.Success).value
            }
            return base
        }

        // unary = ('+' | '-') unary | postfix
        private fun parseUnary(): Double {
            if (peek().type == TokenType.PLUS) {
                advance()
                return parseUnary()
            }
            if (peek().type == TokenType.MINUS) {
                advance()
                return -parseUnary()
            }
            return parsePostfix()
        }

        // postfix = primary ('!' | '%')*
        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (peek().type == TokenType.FACTORIAL || peek().type == TokenType.PERCENT) {
                val op = advance()
                if (op.type == TokenType.FACTORIAL) {
                    val res = ScientificFunctions.factorial(value)
                    if (res is CalculationResult.Error) {
                        throw ParseException(res.errorType, res.userFriendlyMessage)
                    }
                    value = (res as CalculationResult.Success).value
                } else if (op.type == TokenType.PERCENT) {
                    value /= 100.0
                }
            }
            return value
        }

        // primary = NUMBER | CONSTANT | FUNCTION '(' expression ')' | '(' expression ')'
        private fun parsePrimary(): Double {
            val token = peek()
            when (token.type) {
                TokenType.NUMBER -> {
                    advance()
                    return token.value
                }
                TokenType.LPAREN -> {
                    advance()
                    val value = parseExpression()
                    if (peek().type != TokenType.RPAREN) {
                        throw ParseException(ErrorType.SYNTAX_ERROR, "Missing closing parenthesis")
                    }
                    advance()
                    return value
                }
                TokenType.IDENTIFIER -> {
                    val name = advance().text.lowercase()
                    // Constants
                    when (name) {
                        "pi" -> return Math.PI
                        "e" -> return Math.E
                    }

                    // Function calls
                    val hasParen = peek().type == TokenType.LPAREN
                    val arg = if (hasParen) {
                        advance()
                        val a = parseExpression()
                        if (peek().type != TokenType.RPAREN) {
                            throw ParseException(ErrorType.SYNTAX_ERROR, "Missing closing parenthesis after $name")
                        }
                        advance()
                        a
                    } else {
                        // Support prefix function without paren if followed by primary (e.g. sqrt 9, sin 30)
                        parsePrimary()
                    }

                    return evaluateFunction(name, arg)
                }
                else -> {
                    throw ParseException(ErrorType.SYNTAX_ERROR, "Unexpected token: ${token.text}")
                }
            }
        }

        private fun evaluateFunction(name: String, arg: Double): Double {
            val res = when (name) {
                "sin" -> ScientificFunctions.sin(arg, angleUnit)
                "cos" -> ScientificFunctions.cos(arg, angleUnit)
                "tan" -> ScientificFunctions.tan(arg, angleUnit)
                "asin" -> ScientificFunctions.asin(arg, angleUnit)
                "acos" -> ScientificFunctions.acos(arg, angleUnit)
                "atan" -> ScientificFunctions.atan(arg, angleUnit)
                "sqrt" -> ScientificFunctions.sqrt(arg)
                "cbrt" -> ScientificFunctions.cbrt(arg)
                "log", "log10" -> ScientificFunctions.log10(arg)
                "ln" -> ScientificFunctions.ln(arg)
                "exp" -> ScientificFunctions.exp(arg)
                "abs" -> ScientificFunctions.abs(arg)
                "fact", "factorial" -> ScientificFunctions.factorial(arg)
                "sqr" -> ScientificFunctions.square(arg)
                "cube" -> ScientificFunctions.cube(arg)
                "inv" -> ScientificFunctions.reciprocal(arg)
                else -> throw ParseException(ErrorType.SYNTAX_ERROR, "Unknown function: $name")
            }

            if (res is CalculationResult.Error) {
                throw ParseException(res.errorType, res.userFriendlyMessage)
            }
            return (res as CalculationResult.Success).value
        }
    }
}
