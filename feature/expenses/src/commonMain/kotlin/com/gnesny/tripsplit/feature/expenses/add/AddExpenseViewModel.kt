package com.gnesny.tripsplit.feature.expenses.add

import androidx.lifecycle.viewModelScope
import com.gnesny.tripsplit.core.domain.model.NewExpense
import com.gnesny.tripsplit.core.domain.model.SupportedCurrencies
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.repository.ExpenseRepository
import com.gnesny.tripsplit.core.domain.repository.TripRepository
import com.gnesny.tripsplit.core.mvi.MviViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddExpenseViewModel(
    private val tripId: TripId,
    private val tripRepository: TripRepository,
    private val expenseRepository: ExpenseRepository,
) : MviViewModel<AddExpenseState, AddExpenseIntent, AddExpenseEffect>(AddExpenseState()) {

    init {
        viewModelScope.launch {
            val trip = tripRepository.observeTrip(tripId).filterNotNull().first()
            setState {
                copy(
                    isLoading = false,
                    currency = trip.baseCurrency,
                    currencies = SupportedCurrencies.startingWith(trip.baseCurrency),
                    members = trip.members,
                    paidBy = trip.members.firstOrNull()?.id,
                    splitAmong = trip.members.map { it.id }.toSet(),
                )
            }
        }
    }

    override fun onIntent(intent: AddExpenseIntent) {
        when (intent) {
            is AddExpenseIntent.TitleChanged -> setState { copy(title = intent.title) }
            is AddExpenseIntent.AmountChanged -> setState { copy(amountInput = intent.input) }
            is AddExpenseIntent.CurrencySelected -> setState { copy(currency = intent.currency) }
            is AddExpenseIntent.PayerSelected -> setState { copy(paidBy = intent.memberId) }
            is AddExpenseIntent.ParticipantToggled -> setState { copy(splitAmong = splitAmong.toggle(intent.memberId)) }
            AddExpenseIntent.Save -> save()
            AddExpenseIntent.Back -> sendEffect(AddExpenseEffect.NavigateBack)
        }
    }

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item

    private fun save() {
        val state = currentState
        if (!state.canSave) return
        val expense = NewExpense(
            tripId = tripId,
            title = state.title.trim(),
            amount = checkNotNull(state.amount),
            paidBy = checkNotNull(state.paidBy),
            splitAmong = state.splitAmong,
        )
        setState { copy(isSaving = true) }
        viewModelScope.launch {
            expenseRepository.addExpense(expense)
            sendEffect(AddExpenseEffect.ExpenseSaved)
        }
    }
}
