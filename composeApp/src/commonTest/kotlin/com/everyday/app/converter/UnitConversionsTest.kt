package com.everyday.app.converter

import kotlin.test.Test
import kotlin.test.assertEquals

class UnitConversionsTest {
    @Test
    fun temperatureRoundTrip() {
        assertEquals(32.0, celsiusToFahrenheit(0.0), absoluteTolerance = 0.001)
        assertEquals(0.0, fahrenheitToCelsius(32.0), absoluteTolerance = 0.001)
        assertEquals(
            expected = 100.0,
            actual = fahrenheitToCelsius(celsiusToFahrenheit(100.0)),
            absoluteTolerance = 0.001,
        )
    }

    @Test
    fun distanceRoundTrip() {
        assertEquals(0.621371, kilometersToMiles(1.0), absoluteTolerance = 0.000001)
        assertEquals(
            expected = 1.0,
            actual = milesToKilometers(kilometersToMiles(1.0)),
            absoluteTolerance = 0.000001,
        )
    }
}
