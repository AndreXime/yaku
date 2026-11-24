package com.everyday.app.converter

import com.everyday.app.data.EverydayDatabase
import com.everyday.app.platform.epochNowMillis
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ExchangeRateRepository(
    private val db: EverydayDatabase,
    private val client: ExchangeRateClient,
) {
    companion object {
        const val PivotCurrency = "USD"
        const val CacheTtlMillis = 12L * 60L * 60L * 1000L
        val SupportedCurrencies = listOf("BRL", "USD", "EUR")
    }

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureRatesFresh(now: Long = epochNowMillis()) {
        val cached = db.everydayQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()
        if (cached != null && isCacheFresh(cached.fetched_at, now, CacheTtlMillis)) {
            return
        }
        val quotes = SupportedCurrencies.filter { it != PivotCurrency }
        val remoteRates = client.fetchRates(base = PivotCurrency, quotes = quotes)
        val rates = remoteRates + (PivotCurrency to 1.0)
        db.everydayQueries.upsertExchangeCache(
            base = PivotCurrency,
            rates_json = json.encodeToString(rates),
            fetched_at = now,
        )
    }

    fun convert(amount: Double, from: String, to: String): Double? {
        val cached = db.everydayQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()
            ?: return null
        val rates = json.decodeFromString<Map<String, Double>>(cached.rates_json)
        return convertWithPivotRates(
            amount = amount,
            from = from,
            to = to,
            pivot = PivotCurrency,
            ratesFromPivot = rates,
        )
    }

    fun cachedAtOrNull(): Long? =
        db.everydayQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()?.fetched_at
}
