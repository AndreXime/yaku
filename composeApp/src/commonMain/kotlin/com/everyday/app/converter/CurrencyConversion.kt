package com.everyday.app.converter

fun convertWithPivotRates(
    amount: Double,
    from: String,
    to: String,
    pivot: String,
    ratesFromPivot: Map<String, Double>,
): Double? {
    if (from == to) return amount
    val fromRate = if (from == pivot) 1.0 else ratesFromPivot[from] ?: return null
    val toRate = if (to == pivot) 1.0 else ratesFromPivot[to] ?: return null
    if (fromRate == 0.0) return null
    return amount / fromRate * toRate
}

fun isCacheFresh(fetchedAt: Long, now: Long, ttlMillis: Long): Boolean =
    now - fetchedAt < ttlMillis
