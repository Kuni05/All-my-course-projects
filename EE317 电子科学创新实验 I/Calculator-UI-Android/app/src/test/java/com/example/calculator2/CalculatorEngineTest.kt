package com.example.calculator2

import com.example.calculator2.ui.calculator.CalculatorEngine
import com.example.calculator2.ui.calculator.CalculatorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun basicAddition_isCorrect() {
        val end = runKeys("2", "+", "3", "=")
        assertEquals("5", end.display)
        assertFalse(end.isError)
    }

    @Test
    fun repeatedEquals_reusesLastOperand() {
        val end = runKeys("5", "+", "2", "=", "=")
        assertEquals("9", end.display)
    }

    @Test
    fun continuousOperator_replacesPendingOperator() {
        val end = runKeys("8", "+", "-", "3", "=")
        assertEquals("5", end.display)
    }

    @Test
    fun divideByZero_entersErrorState() {
        val end = runKeys("9", "/", "0", "=")
        assertEquals("Error", end.display)
        assertTrue(end.isError)
    }

    @Test
    fun percentWithAddition_usesAccumulatorBase() {
        val end = runKeys("2", "0", "0", "+", "1", "0", "%", "=")
        assertEquals("220", end.display)
    }

    @Test
    fun historyRecordsAndCanBeApplied() {
        val calculated = runKeys("1", "2", "x", "3", "=")
        assertEquals(1, calculated.history.size)
        assertEquals("36", calculated.history.first().result)

        val recovered = CalculatorEngine.applyHistoryEntry(calculated, calculated.history.first())
        assertEquals("36", recovered.display)
        assertTrue(recovered.shouldResetDisplay)
    }

    private fun runKeys(vararg keys: String): CalculatorState {
        return keys.fold(CalculatorState()) { state, key ->
            CalculatorEngine.onKey(state, key)
        }
    }
}

