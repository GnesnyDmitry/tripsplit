package com.gnesny.tripsplit.core.domain.balance

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.Money

/** Net position of a member: positive means the group owes them, negative means they owe. */
data class Balance(val member: Member, val net: Money)

data class BalanceSheet(
    val balances: List<Balance>,
    val totalSpent: Money,
)

/** A suggested payment that moves [amount] from [from] to [to]. */
data class Settlement(val from: Member, val to: Member, val amount: Money)

sealed interface BalanceResult {
    data class Ready(val sheet: BalanceSheet) : BalanceResult

    /** Some expenses are in currencies without a known exchange rate yet. */
    data class MissingRates(val currencies: Set<CurrencyCode>) : BalanceResult
}
