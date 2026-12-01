package com.gnesny.tripsplit.core.domain.model

import kotlin.jvm.JvmInline
import kotlin.time.Instant

@JvmInline
value class ExpenseId(val value: Long)

/** A payment made by one member and split equally between [splitAmong]. */
data class Expense(
    val id: ExpenseId,
    val tripId: TripId,
    val title: String,
    val amount: Money,
    val paidBy: MemberId,
    val splitAmong: Set<MemberId>,
    val createdAt: Instant,
)

data class NewExpense(
    val tripId: TripId,
    val title: String,
    val amount: Money,
    val paidBy: MemberId,
    val splitAmong: Set<MemberId>,
) {
    init {
        require(title.isNotBlank()) { "Expense title must not be blank" }
        require(amount.isPositive) { "Expense amount must be positive" }
        require(splitAmong.isNotEmpty()) { "Expense must be split between at least one member" }
    }
}
