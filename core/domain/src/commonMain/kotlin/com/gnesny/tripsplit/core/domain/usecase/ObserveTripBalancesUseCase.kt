package com.gnesny.tripsplit.core.domain.usecase

import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.balance.Settlement
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

data class TripBalances(
    val trip: Trip,
    val expenses: List<Expense>,
    val result: BalanceResult,
    val settlements: List<Settlement>,
    /** Cached rates the result was computed with; `null` before the first download. */
    val rates: ExchangeRates?,
)

/** Live balances and settle-up plan of one trip; recomputed on every expense or rates change. */
class ObserveTripBalancesUseCase(
    private val tripRepository: TripRepository,
    private val expenseRepository: ExpenseRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
    private val calculator: BalanceCalculator,
    private val planner: SettleUpPlanner,
) {
    operator fun invoke(tripId: TripId): Flow<TripBalances> = combine(
        tripRepository.observeTrip(tripId).filterNotNull(),
        expenseRepository.observeExpenses(tripId),
        exchangeRateRepository.rates,
    ) { trip, expenses, rates ->
        val result = calculator.calculate(trip, expenses, CurrencyConverter(rates))
        TripBalances(
            trip = trip,
            expenses = expenses.sortedByDescending { it.createdAt },
            result = result,
            settlements = (result as? BalanceResult.Ready)?.let { planner.plan(it.sheet.balances) }.orEmpty(),
            rates = rates,
        )
    }
}
