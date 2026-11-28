package com.yaku.app.calendario

import com.yaku.app.network.createHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

@Serializable
data class BrasilApiHoliday(
    val date: String,
    val name: String,
    val type: String,
)

class HolidayClient(
    private val client: HttpClient = createHttpClient(),
) {
    suspend fun fetchYear(year: Int): List<BrasilApiHoliday> =
        client.get("https://brasilapi.com.br/api/feriados/v1/$year").body()

    fun close() {
        client.close()
    }
}
