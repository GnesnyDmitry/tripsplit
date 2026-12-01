package com.gnesny.tripsplit.core.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import com.gnesny.tripsplit.core.data.local.toDomain
import com.gnesny.tripsplit.core.data.remote.FrankfurterApi
import com.gnesny.tripsplit.core.data.remote.LatestRatesResponse
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.RatesRefreshResult
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.io.IOException

/**
 * The database is the single source of truth: the UI always reads cached rates,
 * a successful [refresh] atomically replaces them, a failed one keeps the last snapshot.
 */
internal class OfflineFirstExchangeRateRepository(
    database: TripSplitDatabase,
    private val api: FrankfurterApi,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
) : ExchangeRateRepository {

    private val queries = database.exchangeRateQueries

    override val rates: Flow<ExchangeRates?> =
        queries.selectAll().asFlow().mapToList(ioDispatcher).map { it.toDomain() }

    override suspend fun refresh(): RatesRefreshResult = withContext(ioDispatcher) {
        val response = fetchLatestRates() ?: return@withContext RatesRefreshResult.Unavailable
        val updatedAt = clock.now().toEpochMilliseconds()
        queries.transaction {
            queries.deleteAll()
            response.rates.forEach { (currency, rate) ->
                queries.insert(currency, response.base, rate, updatedAt)
            }
        }
        RatesRefreshResult.Updated
    }

    /** Network, HTTP and parsing failures all mean "keep using the cache". */
    @Suppress("SwallowedException")
    private suspend fun fetchLatestRates(): LatestRatesResponse? = try {
        api.latestRates(base = CurrencyCode.EUR)
    } catch (e: IOException) {
        null
    } catch (e: ResponseException) {
        null
    } catch (e: ContentConvertException) {
        null
    }
}
