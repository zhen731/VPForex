package com.vpforex.app.domain

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure Kotlin recursive-descent scientific expression evaluator.
 * Supports +, -, *, /, ^, parentheses, unary +/-, √, sin, cos, tan (degrees), π, and %.
 */
object ExpressionEvaluator {

    fun evaluate(rawExpression: String): Double {
        val expr = rawExpression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", Math.PI.toString())
            .replace("\\s+".toRegex(), "")
        if (expr.isEmpty()) throw IllegalArgumentException("Empty expression")
        val parser = Parser(expr)
        val result = parser.parseExpression()
        if (parser.pos < expr.length) {
            throw IllegalArgumentException("Unexpected character: ${expr[parser.pos]}")
        }
        if (result.isNaN() || result.isInfinite()) {
            throw ArithmeticException("Invalid result")
        }
        return result
    }

    fun formatResult(value: Double): String {
        if (value == 0.0) return "0"
        return try {
            val bd = BigDecimal(value, MathContext(12)).stripTrailingZeros()
            bd.toPlainString()
        } catch (_: Exception) {
            value.toString()
        }
    }

    private class Parser(private val str: String) {
        var pos: Int = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < str.length) {
                when (str[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (pos < str.length) {
                when (str[pos]) {
                    '*' -> { pos++; x *= parsePower() }
                    '/' -> {
                        pos++
                        val divisor = parsePower()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parsePower(): Double {
            val base = parseUnary()
            if (pos < str.length && str[pos] == '^') {
                pos++
                val exp = parsePower() // Right-associative
                return base.pow(exp)
            }
            return base
        }

        private fun parseUnary(): Double {
            if (pos < str.length) {
                when (str[pos]) {
                    '+' -> { pos++; return parseUnary() }
                    '-' -> { pos++; return -parseUnary() }
                }
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (pos < str.length && str[pos] == '%') {
                pos++
                value /= 100.0
            }
            return value
        }

        private fun parsePrimary(): Double {
            if (pos >= str.length) throw IllegalArgumentException("Unexpected end of expression")

            if (str[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos < str.length && str[pos] == ')') {
                    pos++
                }
                return x
            }

            if (str[pos] == '√') {
                pos++
                val arg = parseUnary()
                if (arg < 0) throw ArithmeticException("Square root of negative number")
                return sqrt(arg)
            }

            // Functions: sin, cos, tan, sqrt
            if (str[pos].isLetter()) {
                val start = pos
                while (pos < str.length && str[pos].isLetter()) pos++
                val func = str.substring(start, pos).lowercase()
                val arg = parseUnary()
                return when (func) {
                    "sin" -> sin(Math.toRadians(arg))
                    "cos" -> cos(Math.toRadians(arg))
                    "tan" -> tan(Math.toRadians(arg))
                    "sqrt" -> {
                        if (arg < 0) throw ArithmeticException("Square root of negative number")
                        sqrt(arg)
                    }
                    else -> throw IllegalArgumentException("Unknown function: $func")
                }
            }

            // Number literal
            val start = pos
            while (pos < str.length && (str[pos].isDigit() || str[pos] == '.')) {
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Expected number at $pos")
            return str.substring(start, pos).toDouble()
        }
    }
}
