package com.gnesny.tripsplit.feature.expenses.detail

import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.TripId
import kotlin.time.Instant

data class TripDetailState(
    val tripId: TripId,
    val isLoading: Boolean = true,
    val tripName: String = "",
    val memberNames: List<String> = emptyList(),
    /** `null` while some expense currency has no exchange rate yet. */
    val totalSpent: Money? = null,
    val expenses: List<ExpenseRow> = emptyList(),
    /** How much each member paid, in the trip currency; empty while some rate is missing. */
    val spending: List<MemberSpending> = emptyList(),
)

data class MemberSpending(val name: String, val paid: Money)

data class ExpenseRow(
    val id: ExpenseId,
    val title: String,
    val amount: Money,
    /** Amount in the trip base currency, present only for foreign-currency expenses. */
    val amountInBaseCurrency: Money?,
    val paidByName: String,
    val participantCount: Int,
    val createdAt: Instant,
)

sealed interface TripDetailIntent {
    data object AddExpense : TripDetailIntent

    data object SettleUp : TripDetailIntent

    data class DeleteExpense(val id: ExpenseId) : TripDetailIntent

    data object Back : TripDetailIntent
}

sealed interface TripDetailEffect {
    data class NavigateToAddExpense(val tripId: TripId) : TripDetailEffect

    data class NavigateToSettleUp(val tripId: TripId) : TripDetailEffect

    data object NavigateBack : TripDetailEffect
}
