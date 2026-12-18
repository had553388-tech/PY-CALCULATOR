package com.haiderteam.pycalculator

import kotlin.math.*

/** Small recursive-descent scientific calculator parser. No eval or scripting engine. */
object CalculatorEngine {
    fun calculate(source: String, answer: Double = 0.0): Double {
        require(source.isNotBlank()) { "اكتب عملية حسابية" }
        require(source.length <= 240) { "العملية طويلة جداً" }
        val parser = Parser(source.replace("×", "*").replace("÷", "/"), answer)
        val value = parser.parse()
        require(value.isFinite()) { "النتيجة خارج النطاق" }
        return value
    }

    private class Parser(private val input: String, private val answer: Double) {
        private var pos = 0

        fun parse(): Double {
            val value = expression()
            skipSpaces()
            require(pos == input.length) { "تحقق من صيغة العملية" }
            return value
        }

        private fun expression(): Double {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    take('+') -> value + term()
                    take('-') -> value - term()
                    else -> return checked(value)
                }
                checked(value)
            }
        }

        private fun term(): Double {
            var value = unary()
            while (true) {
                skipSpaces()
                value = when {
                    take('*') -> value * unary()
                    take('/') -> {
                        val divisor = unary()
                        require(divisor != 0.0) { "لا يمكن القسمة على صفر" }
                        value / divisor
                    }
                    take('%') -> {
                        val divisor = unary()
                        require(divisor != 0.0) { "لا يمكن القسمة على صفر" }
                        value % divisor
                    }
                    else -> return checked(value)
                }
                checked(value)
            }
        }

        private fun unary(): Double {
            skipSpaces()
            return when {
                take('+') -> unary()
                take('-') -> -unary()
                else -> power()
            }
        }

        private fun power(): Double {
            var value = primary()
            skipSpaces()
            if (take('^')) {
                val exponent = unary()
                require(abs(exponent) <= 100.0) { "الأس كبير جداً" }
                value = value.pow(exponent)
            }
            skipSpaces()
            while (take('!')) {
                require(value >= 0.0 && value <= 170.0 && value % 1.0 == 0.0) {
                    "المضروب يتطلب عدداً صحيحاً من 0 إلى 170"
                }
                var result = 1.0
                for (n in 2..value.toInt()) result *= n
                value = result
            }
            return checked(value)
        }

        private fun primary(): Double {
            skipSpaces()
            if (take('(')) {
                val value = expression()
                skipSpaces()
                require(take(')')) { "قوس غير مغلق" }
                return value
            }
            if (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
                return number()
            }
            val name = identifier().lowercase()
            require(name.isNotEmpty()) { "صيغة غير صحيحة" }
            if (name == "pi") return Math.PI
            if (name == "e") return Math.E
            if (name == "ans") return answer
            skipSpaces()
            if (take('(')) {
                val argument = expression()
                skipSpaces()
                require(take(')')) { "قوس الدالة غير مغلق" }
                return function(name, argument)
            }
            throw IllegalArgumentException("رمز غير معروف: $name")
        }

        private fun function(name: String, x: Double): Double {
            return when (name) {
                "sin" -> sin(Math.toRadians(x))
                "cos" -> cos(Math.toRadians(x))
                "tan" -> tan(Math.toRadians(x))
                "asin" -> Math.toDegrees(asin(x))
                "acos" -> Math.toDegrees(acos(x))
                "atan" -> Math.toDegrees(atan(x))
                "sqrt" -> sqrt(x)
                "log" -> log10(x)
                "ln" -> ln(x)
                "abs" -> abs(x)
                "floor" -> floor(x)
                "ceil" -> ceil(x)
                "fact" -> factorial(x)
                else -> throw IllegalArgumentException("دالة غير مدعومة: $name")
            }
        }

        private fun factorial(x: Double): Double {
            require(x >= 0.0 && x <= 170.0 && x % 1.0 == 0.0) {
                "المضروب يتطلب عدداً صحيحاً من 0 إلى 170"
            }
            var result = 1.0
            for (n in 2..x.toInt()) result *= n
            return result
        }

        private fun number(): Double {
            val start = pos
            var dot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) pos++
                else if (c == '.' && !dot) { dot = true; pos++ }
                else break
            }
            require(pos > start && input.substring(start, pos) != ".") { "رقم غير صحيح" }
            return input.substring(start, pos).toDouble()
        }

        private fun identifier(): String {
            skipSpaces()
            val start = pos
            while (pos < input.length && input[pos].isLetter()) pos++
            return input.substring(start, pos)
        }

        private fun take(char: Char): Boolean {
            if (pos < input.length && input[pos] == char) { pos++; return true }
            return false
        }

        private fun skipSpaces() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun checked(value: Double): Double {
            require(value.isFinite()) { "النتيجة خارج النطاق" }
            return value
        }
    }
}
