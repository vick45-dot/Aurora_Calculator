package com.example.aurora.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.text.DecimalFormat

class CalculatorViewModel : ViewModel() {

    var expression by mutableStateOf("")
        private set
    var preview by mutableStateOf("")
        private set
    var isError by mutableStateOf(false)
        private set

    // history of completed calculations: Pair(expression, result)
    var history by mutableStateOf(listOf<Pair<String, String>>())
        private set

    private val fmt = DecimalFormat("#,##0.##########")

    fun onInput(symbol: String) {
        if (isError) clear()
        when (symbol) {
            in listOf("+", "−", "×", "÷") -> appendOperator(symbol)
            "." -> appendDecimal()
            "()" -> appendParen()
            "%" -> { expression += "%"; updatePreview() }
            else -> { expression += symbol; updatePreview() }
        }
    }

    private fun appendOperator(op: String) {
        if (expression.isEmpty()) {
            if (op == "−") { expression = "−"; }
            return
        }
        val last = expression.last()
        if (last in "+−×÷") expression = expression.dropLast(1) + op
        else expression += op
        updatePreview()
    }

    private fun appendDecimal() {
        val tail = expression.takeLastWhile { it.isDigit() || it == '.' }
        if (!tail.contains('.')) {
            expression += if (expression.isEmpty() || expression.last() in "+−×÷(") "0." else "."
        }
        updatePreview()
    }

    private fun appendParen() {
        val opens = expression.count { it == '(' }
        val closes = expression.count { it == ')' }
        val last = expression.lastOrNull()
        expression += if (last == null || last in "+−×÷(") "("
        else if (opens > closes && (last.isDigit() || last == ')' || last == '%')) ")"
        else "×("
        updatePreview()
    }

    fun delete() {
        if (isError) { clear(); return }
        if (expression.isNotEmpty()) expression = expression.dropLast(1)
        updatePreview()
    }

    fun clear() {
        expression = ""
        preview = ""
        isError = false
    }

    fun equals() {
        if (expression.isBlank()) return
        try {
            val result = Evaluator.evaluate(expression)
            val formatted = fmt.format(result)
            history = (history + (expression to formatted)).takeLast(50)
            expression = formatted.replace(",", "")
            preview = ""
            isError = false
        } catch (e: Exception) {
            preview = "Error"
            isError = true
        }
    }

    private fun updatePreview() {
        if (expression.isBlank()) { preview = ""; return }
        try {
            val r = Evaluator.evaluate(expression)
            preview = fmt.format(r)
        } catch (e: Exception) {
            preview = ""
        }
    }

    fun clearHistory() { history = emptyList() }
}
