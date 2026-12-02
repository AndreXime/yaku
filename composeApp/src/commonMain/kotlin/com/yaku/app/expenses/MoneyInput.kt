package com.yaku.app.expenses

import kotlin.math.round

private val thousandsDotsOnly = Regex("""^\d{1,3}(\.\d{3})+$""")

fun parseMoneyInput(text: String): Double? {
    val cleaned = text.replace("R$", "").filterNot(Char::isWhitespace)
    val normalized = when {
        ',' in cleaned -> cleaned.replace(".", "").replace(',', '.')
        thousandsDotsOnly.matches(cleaned) -> cleaned.replace(".", "")
        else -> cleaned
    }
    if (normalized.any { !it.isDigit() && it != '.' }) return null
    val value = normalized.toDoubleOrNull() ?: return null
    if (value <= 0.0) return null
    return round(value * 100.0) / 100.0
}
