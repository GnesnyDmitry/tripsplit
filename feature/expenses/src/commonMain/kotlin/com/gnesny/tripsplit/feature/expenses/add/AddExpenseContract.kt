package com.gnesny.tripsplit.feature.expenses.add

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.SupportedCurrencies
import com.gnesny.tripsplit.core.domain.money.AmountParser

data class AddExpenseState(
    val isLoading: Boolean = true,
    val title: String = "",
    val amountInput: String = "",
    val currency: CurrencyCode = CurrencyCode.EUR,
    val currencies: List<CurrencyCode> = SupportedCurrencies.all,
    val members: List<Member> = emptyList(),
    val paidBy: MemberId? = null,
    val splitAmong: Set<MemberId> = emptySet(),
    val isSaving: Boolean = false,
) {
    val amount: Money? get() = AmountParser.parse(amountInput, currency)?.takeIf { it.isPositive }

    val showAmountError: Boolean get() = amountInput.isNotBlank() && amount == null

    /** Approximate equal share, shown as a hint while the user edits the split. */
    val sharePerPerson: Money?
        get() {
            val total = amount ?: return null
            return if (splitAmong.isEmpty()) null else total.copy(minorUnits = total.minorUnits / splitAmong.size)
        }

    val canSave: Boolean
        get() = title.isNotBlank() && amount != null && paidBy != null && splitAmong.isNotEmpty() && !isSaving
}

sealed interface AddExpenseIntent {
    data class TitleChanged(val title: String) : AddExpenseIntent

    data class AmountChanged(val input: String) : AddExpenseIntent

    data class CurrencySelected(val currency: CurrencyCode) : AddExpenseIntent

    data class PayerSelected(val memberId: MemberId) : AddExpenseIntent

    data class ParticipantToggled(val memberId: MemberId) : AddExpenseIntent

    data object Save : AddExpenseIntent

    data object Back : AddExpenseIntent
}

sealed interface AddExpenseEffect {
    data object ExpenseSaved : AddExpenseEffect

    data object NavigateBack : AddExpenseEffect
}
