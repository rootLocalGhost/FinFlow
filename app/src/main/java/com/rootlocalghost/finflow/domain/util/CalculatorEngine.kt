package com.rootlocalghost.finflow.domain.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Lightweight, allocation-conscious arithmetic evaluator for the built-in numeric keypad.
 * Supports +, -, ×, ÷ with proper operator precedence and safe division handling.
 */
object CalculatorEngine {

    private val operators = setOf('+', '-', '×', '÷')

    fun isOperator(ch: Char): Boolean = ch in operators

    fun hasExpression(input: String): Boolean = input.any { it in operators }

    fun appendDigit(current: String, digit: Char): String {
        if (current == "0" && digit != '.') return digit.toString()
        val lastToken = currentLastNumberToken(current)
        if (digit == '.') {
            if (lastToken.contains('.')) return current
            return if (lastToken.isEmpty()) "${current}0." else "$current."
        }
        // Limit fractional digits to 2 for clean currency entry
        val dotIndex = lastToken.indexOf('.')
        if (dotIndex >= 0 && lastToken.length - dotIndex - 1 >= 2) {
            return current
        }
        if (lastToken.length >= 12) return current
        return if (lastToken == "0") {
            current.dropLast(1) + digit
        } else {
            current + digit
        }
    }

    fun appendOperator(current: String, op: Char): String {
        if (current.isEmpty()) return if (op == '-') "0" else ""
        val trimmed = current.trimEnd()
        if (trimmed.isEmpty()) return ""
        val last = trimmed.last()
        return when {
            last == '.' -> "${trimmed.dropLast(1)}$op"
            last in operators -> "${trimmed.dropLast(1)}$op"
            else -> "$trimmed$op"
        }
    }

    fun backspace(current: String): String {
        if (current.length <= 1) return "0"
        return current.dropLast(1)
    }

    fun evaluate(expression: String): Double? {
        val sanitized = expression
            .replace(" ", "")
            .trimStart { it == '×' || it == '÷' }
            .trimEnd { it in operators || it == '.' }
        if (sanitized.isEmpty()) return 0.0

        return try {
            val tokens = tokenize(sanitized)
            if (tokens.isEmpty()) return 0.0
            val normalized = if (tokens.first() is Token.Op) {
                listOf(Token.Num(0.0)) + tokens
            } else {
                tokens
            }
            val result = parseAddSub(normalized)
            if (result.isNaN() || result.isInfinite()) null else roundTwoDecimals(result)
        } catch (_: Exception) {
            null
        }
    }

    fun formatResult(value: Double): String {
        val safe = if (value < 0.0) 0.0 else roundTwoDecimals(value)
        val bd = BigDecimal.valueOf(safe).stripTrailingZeros()
        return if (bd.scale() <= 0) {
            bd.toPlainString()
        } else {
            String.format(java.util.Locale.US, "%.2f", safe).trimEnd('0').trimEnd('.')
        }
    }

    private fun roundTwoDecimals(value: Double): Double {
        return BigDecimal.valueOf(value)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }

    private fun currentLastNumberToken(input: String): String {
        val lastOpIndex = input.indexOfLast { it in operators }
        return if (lastOpIndex == -1) input else input.substring(lastOpIndex + 1)
    }

    private sealed interface Token {
        data class Num(val value: Double) : Token
        data class Op(val symbol: Char) : Token
    }

    private fun tokenize(expr: String): List<Token> {
        val result = mutableListOf<Token>()
        val numBuf = StringBuilder()
        for (ch in expr) {
            if (ch.isDigit() || ch == '.') {
                numBuf.append(ch)
            } else if (ch in operators) {
                if (numBuf.isNotEmpty()) {
                    result.add(Token.Num(numBuf.toString().toDouble()))
                    numBuf.clear()
                }
                result.add(Token.Op(ch))
            }
        }
        if (numBuf.isNotEmpty()) {
            result.add(Token.Num(numBuf.toString().toDouble()))
        }
        return result
    }

    private fun parseAddSub(tokens: List<Token>): Double {
        // First resolve × and ÷
        val reduced = mutableListOf<Token>()
        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (token is Token.Op && (token.symbol == '×' || token.symbol == '÷')) {
                val left = (reduced.removeAt(reduced.lastIndex) as Token.Num).value
                val right = (tokens[i + 1] as Token.Num).value
                val computed = if (token.symbol == '×') {
                    left * right
                } else {
                    if (right == 0.0) Double.NaN else left / right
                }
                reduced.add(Token.Num(computed))
                i += 2
            } else {
                reduced.add(token)
                i += 1
            }
        }
        // Now resolve + and -
        var acc = (reduced.firstOrNull() as? Token.Num)?.value ?: 0.0
        var j = 1
        while (j + 1 < reduced.size) {
            val op = (reduced[j] as Token.Op).symbol
            val next = (reduced[j + 1] as Token.Num).value
            acc = if (op == '+') acc + next else acc - next
            j += 2
        }
        return acc
    }
}
