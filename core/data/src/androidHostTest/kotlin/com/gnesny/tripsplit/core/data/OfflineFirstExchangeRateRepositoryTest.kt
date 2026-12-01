package com.gnesny.tripsplit.core.data

import com.gnesny.tripsplit.core.data.remote.FrankfurterApi
import com.gnesny.tripsplit.core.data.remote.HttpClientFactory
import com.gnesny.tripsplit.core.data.repository.OfflineFirstExchangeRateRepository
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.repository.RatesRefreshResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class OfflineFirstExchangeRateRepositoryTest {

    private val database = inMemoryDatabase()
    private val clock = FixedClock(Instant.fromEpochMilliseconds(1_700_000_000_000))
    private var handler: MockRequestHandler = { respondRates("""{"USD": 1.25, "JPY": 160.5}""") }
    private val repository = OfflineFirstExchangeRateRepository(
        database = database,
        api = FrankfurterApi(HttpClientFactory.create(MockEngine { request -> handler(request) })),
        clock = clock,
        ioDispatcher = UnconfinedTestDispatcher(),
    )

    @Test
    fun `successful refresh caches the rates`() = runTest {
        assertNull(repository.rates.first())

        assertEquals(RatesRefreshResult.Updated, repository.refresh())

        val rates = checkNotNull(repository.rates.first())
        assertEquals(CurrencyCode.EUR, rates.base)
        assertEquals(mapOf(CurrencyCode.USD to 1.25, CurrencyCode.of("JPY") to 160.5), rates.rates)
        assertEquals(clock.now(), rates.updatedAt)
    }

    @Test
    fun `failed refresh keeps the last cached snapshot`() = runTest {
        repository.refresh()

        handler = { respondError(HttpStatusCode.ServiceUnavailable) }
        assertEquals(RatesRefreshResult.Unavailable, repository.refresh())

        handler = { throw IOException("No network") }
        assertEquals(RatesRefreshResult.Unavailable, repository.refresh())

        assertEquals(1.25, repository.rates.first()?.rateOf(CurrencyCode.USD))
    }

    @Test
    fun `malformed response is reported as unavailable`() = runTest {
        handler = { respondJson("""{"unexpected": true}""") }

        assertEquals(RatesRefreshResult.Unavailable, repository.refresh())
        assertNull(repository.rates.first())
    }

    private fun MockRequestHandleScope.respondRates(rates: String) =
        respondJson("""{"amount": 1.0, "base": "EUR", "date": "2026-11-30", "rates": $rates}""")

    private fun MockRequestHandleScope.respondJson(body: String) =
        respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
}
