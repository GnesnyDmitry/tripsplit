package com.gnesny.tripsplit.core.data

import app.cash.turbine.test
import com.gnesny.tripsplit.core.data.repository.SqlExpenseRepository
import com.gnesny.tripsplit.core.data.repository.SqlTripRepository
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.domain.model.NewTrip
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class SqlRepositoriesTest {

    private val database = inMemoryDatabase()
    private val clock = FixedClock(Instant.fromEpochMilliseconds(1_700_000_000_000))
    private val dispatcher = UnconfinedTestDispatcher()
    private val trips = SqlTripRepository(database, clock, dispatcher)
    private val expenses = SqlExpenseRepository(database, clock, dispatcher)

    @Test
    fun `created trip is persisted with its members in order`() = runTest(dispatcher) {
        val id = trips.createTrip(NewTrip(" Lisbon ", CurrencyCode.EUR, listOf("Anna", "Ben ")))

        val trip = checkNotNull(trips.observeTrip(id).first())

        assertEquals("Lisbon", trip.name)
        assertEquals(CurrencyCode.EUR, trip.baseCurrency)
        assertEquals(listOf("Anna", "Ben"), trip.members.map { it.name })
        assertEquals(clock.now(), trip.createdAt)
    }

    @Test
    fun `expense round-trips with its participants and disappears after deletion`() = runTest(dispatcher) {
        val tripId = trips.createTrip(NewTrip("Lisbon", CurrencyCode.EUR, listOf("Anna", "Ben", "Clara")))
        val (anna, ben) = checkNotNull(trips.observeTrip(tripId).first()).members

        expenses.observeExpenses(tripId).test {
            assertEquals(emptyList(), awaitItem())

            val expenseId = expenses.addExpense(
                NewExpense(tripId, "Dinner", Money(4_550, CurrencyCode.USD), anna.id, setOf(anna.id, ben.id)),
            )
            val saved = expectMostRecentItem().single()
            assertEquals(expenseId, saved.id)
            assertEquals(Money(4_550, CurrencyCode.USD), saved.amount)
            assertEquals(setOf(anna.id, ben.id), saved.splitAmong)

            expenses.deleteExpense(expenseId)
            assertEquals(emptyList(), expectMostRecentItem())
        }
    }

    @Test
    fun `expenses are scoped to their trip`() = runTest(dispatcher) {
        val lisbon = trips.createTrip(NewTrip("Lisbon", CurrencyCode.EUR, listOf("Anna")))
        val tokyo = trips.createTrip(NewTrip("Tokyo", CurrencyCode.of("JPY"), listOf("Ben")))
        val ben = checkNotNull(trips.observeTrip(tokyo).first()).members.single()

        expenses.addExpense(NewExpense(tokyo, "Ramen", Money(1_800, CurrencyCode.of("JPY")), ben.id, setOf(ben.id)))

        assertEquals(emptyList(), expenses.observeExpenses(lisbon).first())
        assertEquals(listOf("Ramen"), expenses.observeAllExpenses().first().map { it.title })
    }
}
