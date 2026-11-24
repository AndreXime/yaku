package com.everyday.app.converter

import com.everyday.app.network.createHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

@Serializable
data class FrankfurterResponse(
    val amount: Double,
    val base: String,
    val rates: Map<String, Double>,
)

class ExchangeRateClient(
    private val client: HttpClient = createHttpClient(),
) {
    suspend fun fetchRates(base: String, quotes: List<String>): Map<String, Double> {
        val response: FrankfurterResponse = client.get("https://api.frankfurter.app/latest") {
            url {
                parameters.append("from", base)
                if (quotes.isNotEmpty()) {
                    parameters.append("to", quotes.joinToString(","))
                }
            }
        }.body()
        return response.rates
    }

    fun close() {
        client.close()
    }
}
