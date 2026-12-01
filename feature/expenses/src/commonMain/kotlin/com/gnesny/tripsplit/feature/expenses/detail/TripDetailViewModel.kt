package com.gnesny.tripsplit.feature.expenses.detail

import androidx.lifecycle.viewModelScope
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.model.sum
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import com.gnesny.tripsplit.core.domain.usecase.ObserveTripBalancesUseCase
import com.gnesny.tripsplit.core.domain.usecase.TripBalances
import com.gnesny.tripsplit.core.mvi.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class TripDetailViewModel(
    private val tripId: TripId,
    observeTripBalances: ObserveTripBalancesUseCase,
    private val expenseRepository: ExpenseRepository,
) : MviViewModel<TripDetailState, TripDetailIntent, TripDetailEffect>(TripDetailState(tripId)) {

    init {
        observeTripBalances(tripId)
            .onEach { balances -> setState { balances.toState() } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: TripDetailIntent) {
        when (intent) {
            TripDetailIntent.AddExpense -> sendEffect(TripDetailEffect.NavigateToAddExpense(tripId))
            TripDetailIntent.SettleUp -> sendEffect(TripDetailEffect.NavigateToSettleUp(tripId))
            is TripDetailIntent.DeleteExpense -> viewModelScope.launch { expenseRepository.deleteExpense(intent.id) }
            TripDetailIntent.Back -> sendEffect(TripDetailEffect.NavigateBack)
        }
    }

    private fun TripBalances.toState(): TripDetailState {
        val converter = CurrencyConverter(rates)
        val base = trip.baseCurrency
        return TripDetailState(
            tripId = trip.id,
            isLoading = false,
            tripName = trip.name,
            memberNames = trip.members.map { it.name },
            totalSpent = (result as? BalanceResult.Ready)?.sheet?.totalSpent,
            expenses = expenses.map { expense ->
                ExpenseRow(
                    id = expense.id,
                    title = expense.title,
                    amount = expense.amount,
                    amountInBaseCurrency = expense.amount
                        .takeIf { it.currency != base }
                        ?.let { converter.convert(it, base) },
                    paidByName = trip.member(expense.paidBy)?.name.orEmpty(),
                    participantCount = expense.splitAmong.size,
                    createdAt = expense.createdAt,
                )
            },
            spending = spendingByMember(converter),
        )
    }

    /** Sums what each member paid, largest first; empty if any expense can't be converted yet. */
    private fun TripBalances.spendingByMember(converter: CurrencyConverter): List<MemberSpending> {
        val base = trip.baseCurrency
        val paidBy = expenses.groupBy({ it.paidBy }) { converter.convert(it.amount, base) ?: return emptyList() }
        return trip.members
            .mapNotNull { member ->
                paidBy[member.id]?.sum(base)?.let { MemberSpending(member.name, it) }
            }
            .sortedByDescending { it.paid.minorUnits }
    }
}
