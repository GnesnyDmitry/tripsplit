package com.gnesny.tripsplit.feature.trips.list

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripOverviewsUseCase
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
import kotlin.test.assertTrue

class TripsViewModelTest : MainDispatcherTest() {

    private val rates = FakeExchangeRateRepository()

    private fun createViewModel() = TripsViewModel(
        observeTripOverviews = ObserveTripOverviewsUseCase(
            tripRepository = FakeTripRepository(listOf(TestData.lisbon)),
            expenseRepository = FakeExpenseRepository(
                listOf(
                    TestData.expense(id = 1, minorUnits = 4_000, paidBy = anna),
                    TestData.expense(id = 2, minorUnits = 2_050, paidBy = ben),
                ),
            ),
            exchangeRateRepository = rates,
            calculator = BalanceCalculator(),
        ),
        exchangeRateRepository = rates,
    )

    @Test
    fun `starts loading, then shows trip cards with totals`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            assertTrue(awaitItem().isLoading)

            val loaded = awaitItem()
            assertEquals(
                TripCard(
                    id = TestData.lisbon.id,
                    name = "Lisbon",
                    memberNames = listOf("Anna", "Ben", "Clara"),
                    expenseCount = 2,
                    totalSpent = Money(6_050, CurrencyCode.EUR),
                ),
                loaded.trips.single(),
            )
        }
    }

    @Test
    fun `refreshes exchange rates on start`() = runTest(testDispatcher) {
        createViewModel()
        testScheduler.advanceUntilIdle()

        assertEquals(1, rates.refreshCount)
    }

    @Test
    fun `user intents become navigation effects`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(TripsIntent.OpenTrip(TestData.lisbon.id))
            assertEquals(TripsEffect.NavigateToTrip(TestData.lisbon.id), awaitItem())

            viewModel.onIntent(TripsIntent.CreateTrip)
            assertEquals(TripsEffect.NavigateToCreateTrip, awaitItem())
        }
    }
}
