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
    suspend fun convert(amount: Double, from: String, to: String): Double {
        if (from == to) return amount
        val response: FrankfurterResponse = client.get("https://api.frankfurter.app/latest") {
            url {
                parameters.append("amount", amount.toString())
                parameters.append("from", from)
                parameters.append("to", to)
            }
        }.body()
        return response.rates.getValue(to)
    }

    fun close() {
        client.close()
    }
}
