package com.gnesny.tripsplit.core.testing

import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

class FakeExpenseRepository(initial: List<Expense> = emptyList()) : ExpenseRepository {

    private val expenses = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id.value } ?: 0L) + 1

    override fun observeAllExpenses(): Flow<List<Expense>> = expenses

    override fun observeExpenses(tripId: TripId): Flow<List<Expense>> =
        expenses.map { list -> list.filter { it.tripId == tripId } }

    override suspend fun addExpense(expense: NewExpense): ExpenseId {
        val id = ExpenseId(nextId++)
        expenses.update {
            it + Expense(
                id = id,
                tripId = expense.tripId,
                title = expense.title,
                amount = expense.amount,
                paidBy = expense.paidBy,
                splitAmong = expense.splitAmong,
                createdAt = Instant.fromEpochSeconds(id.value),
            )
        }
        return id
    }

    override suspend fun deleteExpense(id: ExpenseId) {
        expenses.update { list -> list.filterNot { it.id == id } }
    }
}
