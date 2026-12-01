package com.gnesny.tripsplit.core.testing

import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.RatesRefreshResult
import kotlinx.coroutines.flow.MutableStateFlow

class FakeExchangeRateRepository(
    initial: ExchangeRates? = null,
    var refreshResult: RatesRefreshResult = RatesRefreshResult.Updated,
) : ExchangeRateRepository {

    override val rates = MutableStateFlow(initial)

    var refreshCount = 0
        private set

    override suspend fun refresh(): RatesRefreshResult {
        refreshCount++
        return refreshResult
    }
}
