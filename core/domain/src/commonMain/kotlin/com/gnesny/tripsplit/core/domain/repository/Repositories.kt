package com.gnesny.tripsplit.core.domain.repository

import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.domain.model.NewTrip
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>

    fun observeTrip(id: TripId): Flow<Trip?>

    suspend fun createTrip(trip: NewTrip): TripId
}

interface ExpenseRepository {
    fun observeAllExpenses(): Flow<List<Expense>>

    fun observeExpenses(tripId: TripId): Flow<List<Expense>>

    suspend fun addExpense(expense: NewExpense): ExpenseId

    suspend fun deleteExpense(id: ExpenseId)
}

/** Offline-first exchange rates: [rates] emits the cached snapshot, [refresh] updates it. */
interface ExchangeRateRepository {
    val rates: Flow<ExchangeRates?>

    suspend fun refresh(): RatesRefreshResult
}

sealed interface RatesRefreshResult {
    data object Updated : RatesRefreshResult

    data object Unavailable : RatesRefreshResult
}
