package com.everyday.app.converter

data class MeasureUnit(
    val id: String,
    val label: String,
    val toBase: Double,
)

fun unitsFor(category: ConverterCategory): List<MeasureUnit> = when (category) {
    ConverterCategory.Temperature -> temperatureUnits
    ConverterCategory.Distance -> distanceUnits
    ConverterCategory.Mass -> massUnits
    ConverterCategory.Area -> areaUnits
    ConverterCategory.Time -> timeUnits
    ConverterCategory.Data -> dataUnits
    ConverterCategory.Volume -> volumeUnits
    ConverterCategory.Speed -> speedUnits
    ConverterCategory.Currency,
    ConverterCategory.NumberSystem,
    -> emptyList()
}

fun convertMeasure(value: Double, from: MeasureUnit, to: MeasureUnit): Double =
    value * from.toBase / to.toBase

fun convertTemperature(value: Double, fromId: String, toId: String): Double? {
    val celsius = when (fromId) {
        "c" -> value
        "f" -> (value - 32.0) * 5.0 / 9.0
        "k" -> value - 273.15
        else -> return null
    }
    return when (toId) {
        "c" -> celsius
        "f" -> celsius * 9.0 / 5.0 + 32.0
        "k" -> celsius + 273.15
        else -> null
    }
}

fun convertNumber(input: String, fromBase: Int, toBase: Int): String? {
    if (fromBase !in VALID_NUMBER_BASES || toBase !in VALID_NUMBER_BASES) return null
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return null
    val value = trimmed.toLongOrNull(fromBase) ?: return null
    return value.toString(toBase).uppercase()
}

val numberSystemBases: List<Pair<String, Int>> = listOf(
    "Bin" to 2,
    "Oct" to 8,
    "Dec" to 10,
    "Hex" to 16,
)

fun celsiusToFahrenheit(celsius: Double): Double =
    convertTemperature(celsius, "c", "f")!!

fun fahrenheitToCelsius(fahrenheit: Double): Double =
    convertTemperature(fahrenheit, "f", "c")!!

fun kilometersToMiles(km: Double): Double =
    convertMeasure(km, distanceUnits.first { it.id == "km" }, distanceUnits.first { it.id == "mi" })

fun milesToKilometers(miles: Double): Double =
    convertMeasure(miles, distanceUnits.first { it.id == "mi" }, distanceUnits.first { it.id == "km" })

private val VALID_NUMBER_BASES = setOf(2, 8, 10, 16)

private val temperatureUnits = listOf(
    MeasureUnit("c", "°C", 1.0),
    MeasureUnit("f", "°F", 1.0),
    MeasureUnit("k", "K", 1.0),
)

private val distanceUnits = listOf(
    MeasureUnit("m", "m", 1.0),
    MeasureUnit("km", "km", 1000.0),
    MeasureUnit("mi", "mi", 1609.344),
    MeasureUnit("ft", "ft", 0.3048),
)

private val massUnits = listOf(
    MeasureUnit("g", "g", 1.0),
    MeasureUnit("kg", "kg", 1000.0),
    MeasureUnit("lb", "lb", 453.59237),
    MeasureUnit("oz", "oz", 28.349523125),
)

private val areaUnits = listOf(
    MeasureUnit("m2", "m²", 1.0),
    MeasureUnit("km2", "km²", 1_000_000.0),
    MeasureUnit("ha", "ha", 10_000.0),
    MeasureUnit("ft2", "ft²", 0.09290304),
)

private val timeUnits = listOf(
    MeasureUnit("s", "s", 1.0),
    MeasureUnit("min", "min", 60.0),
    MeasureUnit("h", "h", 3600.0),
    MeasureUnit("d", "d", 86400.0),
)

private val dataUnits = listOf(
    MeasureUnit("B", "B", 1.0),
    MeasureUnit("KB", "KB", 1024.0),
    MeasureUnit("MB", "MB", 1024.0 * 1024.0),
    MeasureUnit("GB", "GB", 1024.0 * 1024.0 * 1024.0),
    MeasureUnit("TB", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0),
)

private val volumeUnits = listOf(
    MeasureUnit("mL", "mL", 0.001),
    MeasureUnit("L", "L", 1.0),
    MeasureUnit("cup", "cup US", 0.2365882365),
    MeasureUnit("gal", "gal US", 3.785411784),
)

private val speedUnits = listOf(
    MeasureUnit("mps", "m/s", 1.0),
    MeasureUnit("kmh", "km/h", 1.0 / 3.6),
    MeasureUnit("mph", "mph", 0.44704),
    MeasureUnit("kn", "kn", 0.5144444444),
)
