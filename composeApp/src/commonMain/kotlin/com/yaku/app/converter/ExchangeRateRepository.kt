package com.yaku.app.converter

import com.yaku.app.data.YakuDatabase
import com.yaku.app.platform.epochNowMillis
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ExchangeRateRepository(
    private val db: YakuDatabase,
    private val client: ExchangeRateClient,
) {
    companion object {
        const val PivotCurrency = "USD"
        const val CacheTtlMillis = 12L * 60L * 60L * 1000L
        val SupportedCurrencies = listOf("BRL", "USD", "EUR")
    }

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureRatesFresh(now: Long = epochNowMillis()) {
        val cached = db.yakuQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()
        if (cached != null && isCacheFresh(cached.fetched_at, now, CacheTtlMillis)) {
            return
        }
        val quotes = SupportedCurrencies.filter { it != PivotCurrency }
        val remoteRates = client.fetchRates(base = PivotCurrency, quotes = quotes)
        val rates = remoteRates + (PivotCurrency to 1.0)
        db.yakuQueries.upsertExchangeCache(
            base = PivotCurrency,
            rates_json = json.encodeToString(rates),
            fetched_at = now,
        )
    }

    fun convert(amount: Double, from: String, to: String): Double? {
        val cached = db.yakuQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()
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
        db.yakuQueries.selectExchangeCache(PivotCurrency).executeAsOneOrNull()?.fetched_at
}
