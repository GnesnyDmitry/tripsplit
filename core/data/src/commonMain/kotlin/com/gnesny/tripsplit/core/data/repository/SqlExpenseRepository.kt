package com.gnesny.tripsplit.core.data.repository

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import com.gnesny.tripsplit.core.data.db.Expense
import com.gnesny.tripsplit.core.data.db.Expense_participant
import com.gnesny.tripsplit.core.data.db.TripSplitDatabase
import com.gnesny.tripsplit.core.data.local.toDomain
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import com.gnesny.tripsplit.core.domain.model.Expense as DomainExpense

internal class SqlExpenseRepository(
    database: TripSplitDatabase,
    private val clock: Clock,
    private val ioDispatcher: CoroutineDispatcher,
) : ExpenseRepository {

    private val queries = database.expenseQueries

    override fun observeAllExpenses(): Flow<List<DomainExpense>> =
        observe(queries.selectAll()) { queries.selectAllParticipants().executeAsList() }

    override fun observeExpenses(tripId: TripId): Flow<List<DomainExpense>> =
        observe(queries.selectByTrip(tripId.value)) { queries.selectParticipantsByTrip(tripId.value).executeAsList() }

    override suspend fun addExpense(expense: NewExpense): ExpenseId = withContext(ioDispatcher) {
        queries.transactionWithResult {
            queries.insert(
                trip_id = expense.tripId.value,
                title = expense.title.trim(),
                amount_minor = expense.amount.minorUnits,
                currency = expense.amount.currency.value,
                paid_by = expense.paidBy.value,
                created_at = clock.now().toEpochMilliseconds(),
            )
            val expenseId = queries.lastInsertedId().executeAsOne()
            expense.splitAmong.forEach { queries.insertParticipant(expenseId, it.value) }
            ExpenseId(expenseId)
        }
    }

    override suspend fun deleteExpense(id: ExpenseId) = withContext(ioDispatcher) {
        queries.transaction {
            queries.deleteParticipants(id.value)
            queries.delete(id.value)
        }
    }

    /**
     * Expenses and their participants are written in one transaction, so changes to the expense table
     * trigger the reload and both tables are read in one transaction too. Combining two independent
     * query flows instead could pair a new expense with a stale (empty) participant list.
     */
    private fun observe(
        expenses: Query<Expense>,
        participants: () -> List<Expense_participant>,
    ): Flow<List<DomainExpense>> = expenses.asFlow().map {
        withContext(ioDispatcher) {
            queries.transactionWithResult {
                val participantsByExpense = participants().groupBy { it.expense_id }
                expenses.executeAsList().map { it.toDomain(participantsByExpense[it.id].orEmpty()) }
            }
        }
    }
}
