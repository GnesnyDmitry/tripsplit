package com.gnesny.tripsplit.core.domain.balance

import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.math.min

/**
 * Suggests a short list of payments that brings every balance to zero.
 *
 * Finding the true minimum is NP-hard, so the planner uses a well-known heuristic:
 * 1. settle debtor/creditor pairs whose amounts match exactly (one transfer clears two people);
 * 2. repeatedly match the largest debtor with the largest creditor.
 *
 * The result never exceeds `n - 1` transfers for `n` members with non-zero balances.
 */
class SettleUpPlanner {

    fun plan(balances: List<Balance>): List<Settlement> {
        if (balances.isEmpty()) return emptyList()
        val currency = balances.first().net.currency
        require(balances.all { it.net.currency == currency }) { "Balances must share one currency" }
        require(balances.sumOf { it.net.minorUnits } == 0L) { "Balances must sum to zero" }

        val debtors = balances.positions { -it }
        val creditors = balances.positions { it }
        val settlements = mutableListOf<Settlement>()

        fun transfer(debtor: Position, creditor: Position, amount: Long) {
            settlements += Settlement(debtor.member, creditor.member, Money(amount, currency))
            debtor.remaining -= amount
            creditor.remaining -= amount
        }

        debtors.forEach { debtor ->
            creditors.firstOrNull { it.remaining > 0 && it.remaining == debtor.remaining }
                ?.let { creditor -> transfer(debtor, creditor, debtor.remaining) }
        }

        while (true) {
            val debtor = debtors.filter { it.remaining > 0 }.maxByOrNull { it.remaining } ?: break
            val creditor = creditors.filter { it.remaining > 0 }.maxBy { it.remaining }
            transfer(debtor, creditor, min(debtor.remaining, creditor.remaining))
        }
        return settlements
    }

    private class Position(val member: Member, var remaining: Long)

    /** Members whose signed balance (after [sign]) is positive, in a deterministic order. */
    private fun List<Balance>.positions(sign: (Long) -> Long): List<Position> =
        map { Position(it.member, sign(it.net.minorUnits)) }
            .filter { it.remaining > 0 }
            .sortedWith(compareByDescending<Position> { it.remaining }.thenBy { it.member.id.value })
}
