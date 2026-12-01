package com.gnesny.tripsplit.core.domain.balance

import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter

/**
 * Computes every member's net balance in the trip's base currency.
 *
 * Each expense is split equally; leftover minor units (e.g. 10.00 / 3) go one cent at a time
 * to participants in a stable order, so the balances of a trip always sum to exactly zero.
 */
class BalanceCalculator {

    fun calculate(trip: Trip, expenses: List<Expense>, converter: CurrencyConverter): BalanceResult {
        val base = trip.baseCurrency
        val missing = expenses.map { it.amount.currency }
            .filterNot { converter.canConvert(it, base) }
            .toSet()
        if (missing.isNotEmpty()) return BalanceResult.MissingRates(missing)

        val net = trip.members.associate { it.id to 0L }.toMutableMap()
        var totalSpent = Money.zero(base)

        expenses.forEach { expense ->
            val amount = checkNotNull(converter.convert(expense.amount, base))
            totalSpent += amount
            net.credit(expense.paidBy, amount.minorUnits)
            splitEqually(amount.minorUnits, expense.splitAmong).forEach { (memberId, share) ->
                net.credit(memberId, -share)
            }
        }

        val balances = trip.members.map { member -> Balance(member, Money(net.getValue(member.id), base)) }
        return BalanceResult.Ready(BalanceSheet(balances, totalSpent))
    }

    private fun splitEqually(total: Long, participants: Set<MemberId>): Map<MemberId, Long> {
        val ordered = participants.sortedBy { it.value }
        val share = total / ordered.size
        val remainder = total % ordered.size
        return ordered.withIndex().associate { (index, memberId) ->
            memberId to share + if (index < remainder) 1 else 0
        }
    }

    private fun MutableMap<MemberId, Long>.credit(memberId: MemberId, minorUnits: Long) {
        this[memberId] = getOrElse(memberId) { 0L } + minorUnits
    }
}
