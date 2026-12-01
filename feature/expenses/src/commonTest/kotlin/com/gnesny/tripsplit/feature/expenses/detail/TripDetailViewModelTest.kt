package com.gnesny.tripsplit.feature.expenses.detail

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Money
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
import kotlin.test.assertNull

class TripDetailViewModelTest : MainDispatcherTest() {

    private val trips = FakeTripRepository(listOf(TestData.lisbon))
    private val expenses = FakeExpenseRepository(
        listOf(
            TestData.expense(id = 1, minorUnits = 6_000, paidBy = anna, title = "Dinner"),
            TestData.expense(id = 2, minorUnits = 2_500, paidBy = ben, title = "Tuk-tuk", currency = CurrencyCode.USD),
        ),
    )

    private fun createViewModel() = TripDetailViewModel(
        tripId = TestData.lisbon.id,
        observeTripBalances = ObserveTripBalancesUseCase(
            tripRepository = trips,
            expenseRepository = expenses,
            exchangeRateRepository = FakeExchangeRateRepository(TestData.rates),
            calculator = BalanceCalculator(),
            planner = SettleUpPlanner(),
        ),
        expenseRepository = expenses,
    )

    @Test
    fun `shows newest expenses first with base-currency equivalents for foreign ones`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(1)
            val state = awaitItem()

            assertEquals("Lisbon", state.tripName)
            assertEquals(Money(8_000, CurrencyCode.EUR), state.totalSpent)
            assertEquals(listOf("Tuk-tuk", "Dinner"), state.expenses.map { it.title })
            assertEquals(Money(2_000, CurrencyCode.EUR), state.expenses[0].amountInBaseCurrency)
            assertNull(state.expenses[1].amountInBaseCurrency)
            assertEquals("Ben", state.expenses[0].paidByName)
        }
    }

    @Test
    fun `spending chart sums what each member paid in the trip currency`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(1)

            assertEquals(
                listOf(
                    MemberSpending("Anna", Money(6_000, CurrencyCode.EUR)),
                    MemberSpending("Ben", Money(2_000, CurrencyCode.EUR)),
                ),
                awaitItem().spending,
            )
        }
    }

    @Test
    fun `deleting an expense updates the list`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.state.test {
            skipItems(2)

            viewModel.onIntent(TripDetailIntent.DeleteExpense(ExpenseId(2)))

            assertEquals(listOf("Dinner"), awaitItem().expenses.map { it.title })
        }
    }

    @Test
    fun `navigation intents carry the trip id`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(TripDetailIntent.AddExpense)
            assertEquals(TripDetailEffect.NavigateToAddExpense(TestData.lisbon.id), awaitItem())

            viewModel.onIntent(TripDetailIntent.SettleUp)
            assertEquals(TripDetailEffect.NavigateToSettleUp(TestData.lisbon.id), awaitItem())
        }
    }
}
