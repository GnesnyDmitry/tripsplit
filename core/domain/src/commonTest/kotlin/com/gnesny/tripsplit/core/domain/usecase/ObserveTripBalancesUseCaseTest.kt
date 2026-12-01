package com.gnesny.tripsplit.core.domain.usecase

import app.cash.turbine.test
import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.balance.Settlement
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.testing.FakeExchangeRateRepository
import com.gnesny.tripsplit.core.testing.FakeExpenseRepository
import com.gnesny.tripsplit.core.testing.FakeTripRepository
import com.gnesny.tripsplit.core.testing.TestData
import com.gnesny.tripsplit.core.testing.TestData.anna
import com.gnesny.tripsplit.core.testing.TestData.ben
import com.gnesny.tripsplit.core.testing.TestData.clara
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ObserveTripBalancesUseCaseTest {

    private val rates = FakeExchangeRateRepository()
    private val expenses = FakeExpenseRepository(
        listOf(TestData.expense(id = 1, minorUnits = 9_000, paidBy = anna)),
    )
    private val useCase = ObserveTripBalancesUseCase(
        tripRepository = FakeTripRepository(listOf(TestData.lisbon)),
        expenseRepository = expenses,
        exchangeRateRepository = rates,
        calculator = BalanceCalculator(),
        planner = SettleUpPlanner(),
    )

    @Test
    fun `emits balances and settlements for the trip`() = runTest {
        useCase(TestData.lisbon.id).test {
            val balances = awaitItem()

            assertIs<BalanceResult.Ready>(balances.result)
            assertEquals(
                setOf(Settlement(ben, anna, eur(3_000)), Settlement(clara, anna, eur(3_000))),
                balances.settlements.toSet(),
            )
        }
    }

    @Test
    fun `foreign expense waits for rates and recomputes once they arrive`() = runTest {
        expenses.addExpense(
            NewExpense(
                tripId = TestData.lisbon.id,
                title = "Surf lesson",
                amount = Money(3_750, CurrencyCode.USD),
                paidBy = ben.id,
                splitAmong = setOf(anna.id, ben.id, clara.id),
            ),
        )

        useCase(TestData.lisbon.id).test {
            assertEquals(BalanceResult.MissingRates(setOf(CurrencyCode.USD)), awaitItem().result)

            rates.rates.value = TestData.rates

            val ready = assertIs<BalanceResult.Ready>(awaitItem().result)
            assertEquals(eur(12_000), ready.sheet.totalSpent)
        }
    }

    private fun eur(minorUnits: Long) = Money(minorUnits, CurrencyCode.EUR)
}
