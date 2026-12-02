package com.yaku.app.expenses

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MoneyInputTest {
    @Test
    fun acceptsDecimalCommaAndDot() {
        assertEquals(12.5, parseMoneyInput("12,50"))
        assertEquals(12.5, parseMoneyInput("12.50"))
        assertEquals(12.0, parseMoneyInput("12"))
    }

    @Test
    fun acceptsThousandsSeparator() {
        assertEquals(1234.56, parseMoneyInput("1.234,56"))
        assertEquals(1234.0, parseMoneyInput("1.234"))
        assertEquals(1_234_567.0, parseMoneyInput("1.234.567"))
    }

    @Test
    fun ignoresCurrencySymbolAndSpaces() {
        assertEquals(45.9, parseMoneyInput("R$ 45,90"))
    }

    @Test
    fun roundsToCents() {
        assertEquals(10.12, parseMoneyInput("10,123"))
    }

    @Test
    fun rejectsInvalidOrNonPositiveValues() {
        assertNull(parseMoneyInput(""))
        assertNull(parseMoneyInput("abc"))
        assertNull(parseMoneyInput("0"))
        assertNull(parseMoneyInput("-5"))
        assertNull(parseMoneyInput("12d"))
        assertNull(parseMoneyInput("1e5"))
        assertNull(parseMoneyInput("NaN"))
    }
}
