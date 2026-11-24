package com.everyday.app.converter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CurrencyConversionTest {
    @Test
    fun convertsViaUsdPivot() {
        val rates = mapOf("BRL" to 5.0, "EUR" to 0.9, "USD" to 1.0)
        val result = convertWithPivotRates(
            amount = 10.0,
            from = "BRL",
            to = "EUR",
            pivot = "USD",
            ratesFromPivot = rates,
        )
        assertEquals(1.8, result!!, absoluteTolerance = 0.0001)
    }

    @Test
    fun sameCurrencyReturnsAmount() {
        val result = convertWithPivotRates(
            amount = 7.0,
            from = "USD",
            to = "USD",
            pivot = "USD",
            ratesFromPivot = emptyMap(),
        )
        assertEquals(7.0, result)
    }

    @Test
    fun missingRateReturnsNull() {
        val result = convertWithPivotRates(
            amount = 1.0,
            from = "USD",
            to = "JPY",
            pivot = "USD",
            ratesFromPivot = mapOf("BRL" to 5.0),
        )
        assertNull(result)
    }

    @Test
    fun cacheFreshnessWindow() {
        assertTrue(isCacheFresh(fetchedAt = 1000L, now = 1000L + 1000L, ttlMillis = 5000L))
        assertFalse(isCacheFresh(fetchedAt = 1000L, now = 1000L + 12_000L, ttlMillis = 5000L))
    }
}
