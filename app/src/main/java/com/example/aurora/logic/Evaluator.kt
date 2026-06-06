package com.example.aurora.logic

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * A safe recursive-descent expression evaluator.
 * Supports + - × ÷, parentheses, percentages, decimals, unary minus.
 * Uses BigDecimal to avoid floating-point display glitches (0.1 + 0.2 = 0.3).
 */
object Evaluator {

    private val mc = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(raw: String): BigDecimal {
        val tokens = tokenize(
            raw.replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
        )
        val parser = Parser(tokens)
        val result = parser.parseExpression()
        if (!parser.atEnd()) throw IllegalArgumentException("Malformed expression")
        return result.stripTrailingZeros()
    }

    // ---- Tokenizer ----
    private sealed class Tok {
        data class Num(val v: BigDecimal) : Tok()
        data class Op(val c: Char) : Tok()
        object LParen : Tok()
        object RParen : Tok()
        object Percent : Tok()
    }

    private fun tokenize(s: String): List<Tok> {
        val out = mutableListOf<Tok>()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < s.length && (s[i].isDigit() || s[i] == '.')) sb.append(s[i++])
                    out.add(Tok.Num(BigDecimal(sb.toString())))
                }
                c == '(' -> { out.add(Tok.LParen); i++ }
                c == ')' -> { out.add(Tok.RParen); i++ }
                c == '%' -> { out.add(Tok.Percent); i++ }
                c in "+-*/" -> { out.add(Tok.Op(c)); i++ }
                else -> throw IllegalArgumentException("Unexpected char: $c")
            }
        }
        return out
    }

    // ---- Parser (precedence: + - then * / then unary then primary) ----
    private class Parser(val tokens: List<Tok>) {
        private var pos = 0
        fun atEnd() = pos >= tokens.size
        private fun peek() = tokens.getOrNull(pos)

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Tok.Op && (t.c == '+' || t.c == '-')) {
                    pos++
                    val right = parseTerm()
                    left = if (t.c == '+') left.add(right, mc) else left.subtract(right, mc)
                } else break
            }
            return left
        }

        private fun parseTerm(): BigDecimal {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t is Tok.Op && (t.c == '*' || t.c == '/')) {
                    pos++
                    val right = parseUnary()
                    left = if (t.c == '*') left.multiply(right, mc)
                    else {
                        if (right.compareTo(BigDecimal.ZERO) == 0)
                            throw ArithmeticException("Divide by zero")
                        left.divide(right, mc)
                    }
                } else break
            }
            return left
        }

        private fun parseUnary(): BigDecimal {
            val t = peek()
            if (t is Tok.Op && t.c == '-') { pos++; return parseUnary().negate() }
            if (t is Tok.Op && t.c == '+') { pos++; return parseUnary() }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var v = parsePrimary()
            while (peek() is Tok.Percent) {
                pos++
                v = v.divide(BigDecimal(100), mc)
            }
            return v
        }

        private fun parsePrimary(): BigDecimal {
            val t = peek() ?: throw IllegalArgumentException("Unexpected end")
            return when (t) {
                is Tok.Num -> { pos++; t.v }
                is Tok.LParen -> {
                    pos++
                    val inner = parseExpression()
                    if (peek() !is Tok.RParen) throw IllegalArgumentException("Missing )")
                    pos++
                    inner
                }
                else -> throw IllegalArgumentException("Unexpected token")
            }
        }
    }
}
