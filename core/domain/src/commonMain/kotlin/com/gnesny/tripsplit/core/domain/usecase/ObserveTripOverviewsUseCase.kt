package com.gnesny.tripsplit.core.domain.usecase

import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter
import com.gnesny.tripsplit.core.domain.repository.ExchangeRateRepository
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TripOverview(
    val trip: Trip,
    val expenseCount: Int,
    /** `null` while some expense currency has no exchange rate yet. */
    val totalSpent: Money?,
)

class ObserveTripOverviewsUseCase(
    private val tripRepository: TripRepository,
    private val expenseRepository: ExpenseRepository,
    private val exchangeRateRepository: ExchangeRateRepository,
    private val calculator: BalanceCalculator,
) {
    operator fun invoke(): Flow<List<TripOverview>> = combine(
        tripRepository.observeTrips(),
        expenseRepository.observeAllExpenses(),
        exchangeRateRepository.rates,
    ) { trips, expenses, rates ->
        val converter = CurrencyConverter(rates)
        val expensesByTrip = expenses.groupBy { it.tripId }
        trips.sortedByDescending { it.createdAt }.map { trip ->
            val tripExpenses = expensesByTrip[trip.id].orEmpty()
            val result = calculator.calculate(trip, tripExpenses, converter)
            TripOverview(
                trip = trip,
                expenseCount = tripExpenses.size,
                totalSpent = (result as? BalanceResult.Ready)?.sheet?.totalSpent,
            )
        }
    }
}
