package com.gnesny.tripsplit.feature.settleup

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.repository.RatesRefreshResult
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripBalancesUseCase
import com.gnesny.tripsplit.core.testing.FakeExchangeRateRepository
import com.gnesny.tripsplit.core.testing.FakeExpenseRepository
import com.gnesny.tripsplit.core.testing.FakeTripRepository
import com.gnesny.tripsplit.core.testing.MainDispatcherTest
import com.gnesny.tripsplit.core.testing.TestData
import com.gnesny.tripsplit.core.testing.TestData.anna
import com.gnesny.tripsplit.core.testing.TestData.ben
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettleUpViewModelTest : MainDispatcherTest() {

    private val rates = FakeExchangeRateRepository()
    private val expenses = FakeExpenseRepository(
        listOf(
            TestData.expense(id = 1, minorUnits = 9_000, paidBy = anna),
            TestData.expense(id = 2, minorUnits = 3_750, paidBy = ben, currency = CurrencyCode.USD),
        ),
    )

    private fun createViewModel() = SettleUpViewModel(
        tripId = TestData.lisbon.id,
        observeTripBalances = ObserveTripBalancesUseCase(
            tripRepository = FakeTripRepository(listOf(TestData.lisbon)),
            expenseRepository = expenses,
            exchangeRateRepository = rates,
            calculator = BalanceCalculator(),
            planner = SettleUpPlanner(),
        ),
        exchangeRateRepository = rates,
    )

    @Test
    fun `reports missing rates, then shows balances and transfers once rates are cached`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(1)
            assertEquals(RatesStatus.Missing(listOf(CurrencyCode.USD)), awaitItem().ratesStatus)

            rates.rates.value = TestData.rates
            val ready = awaitItem()

            assertEquals(RatesStatus.Cached(TestData.rates.updatedAt), ready.ratesStatus)
            assertEquals(Money(12_000, CurrencyCode.EUR), ready.totalSpent)
            assertEquals(
                listOf(
                    MemberBalance("Anna", Money(5_000, CurrencyCode.EUR)),
                    MemberBalance("Ben", Money(-1_000, CurrencyCode.EUR)),
                    MemberBalance("Clara", Money(-4_000, CurrencyCode.EUR)),
                ),
                ready.balances,
            )
            assertEquals(
                listOf(
                    Transfer("Clara", "Anna", Money(4_000, CurrencyCode.EUR)),
                    Transfer("Ben", "Anna", Money(1_000, CurrencyCode.EUR)),
                ),
                ready.transfers,
            )
        }
    }

    @Test
    fun `refresh shows progress and reports success`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(SettleUpIntent.RefreshRates)
            assertTrue(viewModel.state.value.isRefreshing)

            assertEquals(SettleUpEffect.ShowMessage(SettleUpMessage.RatesUpdated), awaitItem())
            assertFalse(viewModel.state.value.isRefreshing)
        }
        assertEquals(1, rates.refreshCount)
    }

    @Test
    fun `failed refresh tells the user cached rates are used`() = runTest(testDispatcher) {
        rates.refreshResult = RatesRefreshResult.Unavailable
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(SettleUpIntent.RefreshRates)

            assertEquals(SettleUpEffect.ShowMessage(SettleUpMessage.RatesUnavailable), awaitItem())
        }
    }
}
