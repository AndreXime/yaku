package com.everyday.app.converter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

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
        assertEquals(273.15, convertTemperature(0.0, "c", "k")!!, absoluteTolerance = 0.001)
        assertEquals(0.0, convertTemperature(273.15, "k", "c")!!, absoluteTolerance = 0.001)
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

    @Test
    fun massKgToLb() {
        val kg = unitsFor(ConverterCategory.Mass).first { it.id == "kg" }
        val lb = unitsFor(ConverterCategory.Mass).first { it.id == "lb" }
        assertEquals(2.20462, convertMeasure(1.0, kg, lb), absoluteTolerance = 0.0001)
    }

    @Test
    fun areaHaToM2() {
        val ha = unitsFor(ConverterCategory.Area).first { it.id == "ha" }
        val m2 = unitsFor(ConverterCategory.Area).first { it.id == "m2" }
        assertEquals(10_000.0, convertMeasure(1.0, ha, m2), absoluteTolerance = 0.001)
    }

    @Test
    fun dataBytesToKb() {
        val b = unitsFor(ConverterCategory.Data).first { it.id == "B" }
        val kb = unitsFor(ConverterCategory.Data).first { it.id == "KB" }
        assertEquals(1.0, convertMeasure(1024.0, b, kb), absoluteTolerance = 0.000001)
    }

    @Test
    fun speedKmhToMps() {
        val kmh = unitsFor(ConverterCategory.Speed).first { it.id == "kmh" }
        val mps = unitsFor(ConverterCategory.Speed).first { it.id == "mps" }
        assertEquals(10.0 / 3.6, convertMeasure(10.0, kmh, mps), absoluteTolerance = 0.0001)
    }

    @Test
    fun volumeLiterToMl() {
        val l = unitsFor(ConverterCategory.Volume).first { it.id == "L" }
        val ml = unitsFor(ConverterCategory.Volume).first { it.id == "mL" }
        assertEquals(1000.0, convertMeasure(1.0, l, ml), absoluteTolerance = 0.001)
    }

    @Test
    fun timeHourToSeconds() {
        val h = unitsFor(ConverterCategory.Time).first { it.id == "h" }
        val s = unitsFor(ConverterCategory.Time).first { it.id == "s" }
        assertEquals(3600.0, convertMeasure(1.0, h, s), absoluteTolerance = 0.001)
    }

    @Test
    fun numberSystemBinHex() {
        assertEquals("FF", convertNumber("255", 10, 16))
        assertEquals("11111111", convertNumber("FF", 16, 2))
        assertEquals("255", convertNumber("377", 8, 10))
        assertNull(convertNumber("2", 2, 10))
        assertNull(convertNumber("", 10, 16))
        assertNotNull(convertNumber("1010", 2, 10))
    }
}
