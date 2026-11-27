package com.yaku.app.calculadora

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalculatorEngineTest {
    @Test
    fun addThenEquals() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit2)
        engine.input(CalculatorKey.Add)
        engine.input(CalculatorKey.Digit3)
        val state = engine.input(CalculatorKey.Equals)
        assertEquals("5", state.display)
        assertEquals(1, state.history.size)
        assertEquals("2+3", state.history.single().expression)
    }

    @Test
    fun inlineExpressionWhileTyping() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit1)
        assertEquals("1+", engine.input(CalculatorKey.Add).display)
        engine.input(CalculatorKey.Digit1)
        assertEquals("1+1", engine.snapshot().display)
    }

    @Test
    fun divideByZeroShowsError() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit8)
        engine.input(CalculatorKey.Divide)
        engine.input(CalculatorKey.Digit0)
        val state = engine.input(CalculatorKey.Equals)
        assertEquals("Divisão por zero", state.display)
    }

    @Test
    fun percentOfPendingAdd() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit2)
        engine.input(CalculatorKey.Digit0)
        engine.input(CalculatorKey.Digit0)
        engine.input(CalculatorKey.Add)
        engine.input(CalculatorKey.Digit1)
        engine.input(CalculatorKey.Digit0)
        engine.input(CalculatorKey.Percent)
        val state = engine.input(CalculatorKey.Equals)
        assertEquals("220", state.display)
    }

    @Test
    fun squareUnary() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit5)
        val state = engine.input(CalculatorKey.Square)
        assertEquals("25", state.display)
        assertTrue(state.history.single().expression.startsWith("sqr("))
    }

    @Test
    fun formatAndParseBrazilianComma() {
        assertEquals(12.5, parseNumber("12,5"))
        assertEquals("12,5", formatNumber(12.5))
    }

    @Test
    fun power() {
        val engine = CalculatorEngine()
        engine.input(CalculatorKey.Digit2)
        engine.input(CalculatorKey.Power)
        engine.input(CalculatorKey.Digit1)
        engine.input(CalculatorKey.Digit0)
        val state = engine.input(CalculatorKey.Equals)
        assertEquals("1024", state.display)
    }
}
