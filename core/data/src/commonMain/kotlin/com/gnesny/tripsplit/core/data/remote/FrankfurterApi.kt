package com.gnesny.tripsplit.core.data.remote

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.Serializable

/** Client for [Frankfurter](https://frankfurter.dev): free, key-less ECB reference rates. */
internal class FrankfurterApi(private val client: HttpClient) {

    suspend fun latestRates(base: CurrencyCode): LatestRatesResponse =
        client.get("$BASE_URL/latest") { parameter("base", base.value) }.body()

    private companion object {
        const val BASE_URL = "https://api.frankfurter.dev/v1"
    }
}

@Serializable
internal data class LatestRatesResponse(
    val base: String,
    val date: String,
    val rates: Map<String, Double>,
)
