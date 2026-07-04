package com.example.calculator2.ui.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class HistoryEntry(
    val expression: String,
    val result: String
)

data class CalculatorState(
    val display: String = "0",
    val accumulator: BigDecimal? = null,
    val pendingOperator: String? = null,
    val shouldResetDisplay: Boolean = false,
    val memory: BigDecimal = BigDecimal.ZERO,
    val lastOperator: String? = null,
    val lastOperand: BigDecimal? = null,
    val expressionPreview: String = "",
    val history: List<HistoryEntry> = emptyList(),
    val historyExpanded: Boolean = false,
    val isError: Boolean = false
)

object CalculatorEngine {
    private const val MAX_INPUT_LENGTH = 16
    private const val MAX_HISTORY_SIZE = 50
    private val FORMAT_CONTEXT = MathContext(12, RoundingMode.HALF_UP)
    private val DIVIDE_SCALE = 12

    fun onKey(state: CalculatorState, key: String): CalculatorState {
        return when (key) {
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> inputDigit(state, key)
            "." -> inputDot(state)
            "C" -> clear(state)
            "DEL" -> delete(state)
            "%" -> percent(state)
            "MC" -> state.copy(memory = BigDecimal.ZERO)
            "MR" -> recallMemory(state)
            "M+" -> addMemory(state)
            "M-" -> subtractMemory(state)
            "+", "-", "x", "/" -> operator(state, key)
            "=" -> evaluate(state)
            else -> state
        }
    }

    fun toggleHistory(state: CalculatorState): CalculatorState {
        return state.copy(historyExpanded = !state.historyExpanded)
    }

    fun clearHistory(state: CalculatorState): CalculatorState {
        return state.copy(history = emptyList())
    }

    fun applyHistoryEntry(state: CalculatorState, entry: HistoryEntry): CalculatorState {
        val value = entry.result.toBigDecimalOrNull()
        return state.copy(
            display = entry.result,
            accumulator = value,
            pendingOperator = null,
            shouldResetDisplay = true,
            lastOperator = null,
            lastOperand = null,
            expressionPreview = entry.expression,
            historyExpanded = false,
            isError = false
        )
    }

    private fun clear(state: CalculatorState): CalculatorState {
        return state.copy(
            display = "0",
            accumulator = null,
            pendingOperator = null,
            shouldResetDisplay = false,
            lastOperator = null,
            lastOperand = null,
            expressionPreview = "",
            isError = false
        )
    }

    private fun inputDigit(state: CalculatorState, digit: String): CalculatorState {
        val working = resetFromError(state)
        val nextDisplay = when {
            working.shouldResetDisplay -> digit
            working.display == "0" -> digit
            working.display.length >= MAX_INPUT_LENGTH -> working.display
            else -> working.display + digit
        }
        return working.copy(display = nextDisplay, shouldResetDisplay = false)
    }

    private fun inputDot(state: CalculatorState): CalculatorState {
        val working = resetFromError(state)
        if (working.shouldResetDisplay) {
            return working.copy(display = "0.", shouldResetDisplay = false)
        }
        if (working.display.contains('.') || working.display.length >= MAX_INPUT_LENGTH) {
            return working
        }
        return working.copy(display = "${working.display}.")
    }

    private fun delete(state: CalculatorState): CalculatorState {
        val working = resetFromError(state)
        if (working.shouldResetDisplay) {
            return working.copy(display = "0", shouldResetDisplay = false)
        }
        val trimmed = working.display.dropLast(1)
        return working.copy(display = if (trimmed.isBlank() || trimmed == "-") "0" else trimmed)
    }

    private fun recallMemory(state: CalculatorState): CalculatorState {
        return resetFromError(state).copy(
            display = formatNumber(state.memory),
            shouldResetDisplay = true
        )
    }

    private fun addMemory(state: CalculatorState): CalculatorState {
        if (state.isError) return state
        return state.copy(memory = state.memory + parseDisplay(state.display))
    }

    private fun subtractMemory(state: CalculatorState): CalculatorState {
        if (state.isError) return state
        return state.copy(memory = state.memory - parseDisplay(state.display))
    }

    private fun percent(state: CalculatorState): CalculatorState {
        if (state.isError) return state

        val current = parseDisplay(state.display)
        val acc = state.accumulator
        val pending = state.pendingOperator

        val percentValue = when {
            acc != null && (pending == "+" || pending == "-") ->
                acc.multiply(current).divide(BigDecimal(100), FORMAT_CONTEXT)
            pending == "x" || pending == "/" ->
                current.divide(BigDecimal(100), FORMAT_CONTEXT)
            else -> current.divide(BigDecimal(100), FORMAT_CONTEXT)
        }

        return state.copy(
            display = formatNumber(percentValue),
            shouldResetDisplay = false
        )
    }

    private fun operator(state: CalculatorState, key: String): CalculatorState {
        if (state.isError) return state

        val current = parseDisplay(state.display)
        val pending = state.pendingOperator

        val nextAccumulator = when {
            state.accumulator == null -> current
            pending != null && !state.shouldResetDisplay -> {
                val computed = compute(state.accumulator, pending, current)
                if (computed == null) return toErrorState(state)
                computed
            }
            else -> state.accumulator
        }

        return state.copy(
            display = formatNumber(nextAccumulator),
            accumulator = nextAccumulator,
            pendingOperator = key,
            shouldResetDisplay = true,
            lastOperator = null,
            lastOperand = null,
            expressionPreview = "${formatNumber(nextAccumulator)} $key"
        )
    }

    private fun evaluate(state: CalculatorState): CalculatorState {
        if (state.isError) return state

        val pending = state.pendingOperator
        if (pending != null) {
            val first = state.accumulator ?: parseDisplay(state.display)
            val second = if (state.shouldResetDisplay) first else parseDisplay(state.display)
            val result = compute(first, pending, second) ?: return toErrorState(state)
            val resultText = formatNumber(result)
            val expression = "${formatNumber(first)} $pending ${formatNumber(second)}"

            return state.copy(
                display = resultText,
                accumulator = result,
                pendingOperator = null,
                shouldResetDisplay = true,
                lastOperator = pending,
                lastOperand = second,
                expressionPreview = expression,
                history = appendHistory(state.history, HistoryEntry(expression, resultText))
            )
        }

        val repeatOp = state.lastOperator
        val repeatOperand = state.lastOperand
        if (repeatOp != null && repeatOperand != null) {
            val first = parseDisplay(state.display)
            val result = compute(first, repeatOp, repeatOperand) ?: return toErrorState(state)
            val resultText = formatNumber(result)
            val expression = "${formatNumber(first)} $repeatOp ${formatNumber(repeatOperand)}"

            return state.copy(
                display = resultText,
                accumulator = result,
                shouldResetDisplay = true,
                expressionPreview = expression,
                history = appendHistory(state.history, HistoryEntry(expression, resultText))
            )
        }

        return state
    }

    private fun compute(first: BigDecimal, operator: String, second: BigDecimal): BigDecimal? {
        return when (operator) {
            "+" -> first + second
            "-" -> first - second
            "x" -> first.multiply(second, FORMAT_CONTEXT)
            "/" -> {
                if (second.compareTo(BigDecimal.ZERO) == 0) null
                else first.divide(second, DIVIDE_SCALE, RoundingMode.HALF_UP)
            }
            else -> second
        }
    }

    private fun appendHistory(history: List<HistoryEntry>, entry: HistoryEntry): List<HistoryEntry> {
        val next = history + entry
        return if (next.size > MAX_HISTORY_SIZE) next.takeLast(MAX_HISTORY_SIZE) else next
    }

    private fun toErrorState(state: CalculatorState): CalculatorState {
        return state.copy(
            display = "Error",
            accumulator = null,
            pendingOperator = null,
            shouldResetDisplay = true,
            lastOperator = null,
            lastOperand = null,
            expressionPreview = "",
            isError = true
        )
    }

    private fun resetFromError(state: CalculatorState): CalculatorState {
        return if (state.isError) {
            state.copy(
                display = "0",
                accumulator = null,
                pendingOperator = null,
                shouldResetDisplay = false,
                lastOperator = null,
                lastOperand = null,
                expressionPreview = "",
                isError = false
            )
        } else {
            state
        }
    }

    private fun parseDisplay(display: String): BigDecimal {
        return display.removeSuffix(".").toBigDecimalOrNull() ?: BigDecimal.ZERO
    }

    private fun formatNumber(value: BigDecimal): String {
        if (value.compareTo(BigDecimal.ZERO) == 0) return "0"

        val normalized = value.stripTrailingZeros()
        val plain = normalized.toPlainString()
        if (plain.length <= MAX_INPUT_LENGTH) {
            return plain
        }

        val scientific = normalized.round(MathContext(8, RoundingMode.HALF_UP)).toString()
        return if (scientific.length <= MAX_INPUT_LENGTH) scientific else scientific.take(MAX_INPUT_LENGTH)
    }
}
