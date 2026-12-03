package com.yaku.app.expenses

private val thousandsDotsOnly = Regex("""^\d{1,3}(\.\d{3})+$""")
private const val MaxWholeDigits = 12

fun parseMoneyCents(text: String): Long? {
    val cleaned = text.replace("R$", "").filterNot(Char::isWhitespace)
    val normalized = when {
        ',' in cleaned -> cleaned.replace(".", "").replace(',', '.')
        thousandsDotsOnly.matches(cleaned) -> cleaned.replace(".", "")
        else -> cleaned
    }
    if (normalized.any { !it.isDigit() && it != '.' }) return null
    val parts = normalized.split('.')
    if (parts.size > 2) return null
    val whole = parts[0].ifEmpty { "0" }
    if (whole.length > MaxWholeDigits) return null
    val fraction = parts.getOrElse(1) { "" }
    val roundsUp = fraction.getOrNull(2)?.let { it >= '5' } == true
    val cents = whole.toLong() * 100 +
        fraction.take(2).padEnd(2, '0').toLong() +
        if (roundsUp) 1 else 0
    return cents.takeIf { it > 0 }
}

fun formatBrl(cents: Long): String =
    (if (cents < 0) "-" else "") + "R$ " + formatCents(if (cents < 0) -cents else cents)

fun formatCents(cents: Long, thousandsSeparator: Boolean = true): String {
    val sign = if (cents < 0) "-" else ""
    val absolute = if (cents < 0) -cents else cents
    val whole = (absolute / 100).toString().let { digits ->
        if (thousandsSeparator) digits.reversed().chunked(3).joinToString(".").reversed() else digits
    }
    val fraction = (absolute % 100).toString().padStart(2, '0')
    return "$sign$whole,$fraction"
}
