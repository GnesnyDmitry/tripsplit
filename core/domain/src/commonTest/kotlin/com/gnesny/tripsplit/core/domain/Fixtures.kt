package com.gnesny.tripsplit.core.domain

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.money.AmountParser
import kotlin.time.Instant

internal val ANNA = Member(MemberId(1), "Anna")
internal val BEN = Member(MemberId(2), "Ben")
internal val CLARA = Member(MemberId(3), "Clara")
internal val DAN = Member(MemberId(4), "Dan")

/** Test shorthand for money: `amount("12.50")`, `amount("-3", "USD")`. */
internal fun amount(value: String, currency: String = "EUR"): Money {
    val parsed = checkNotNull(AmountParser.parse(value.removePrefix("-"), CurrencyCode.of(currency)))
    return if (value.startsWith("-")) -parsed else parsed
}

internal fun trip(vararg members: Member, base: CurrencyCode = CurrencyCode.EUR) = Trip(
    id = TripId(1),
    name = "Lisbon",
    baseCurrency = base,
    members = members.toList(),
    createdAt = Instant.fromEpochSeconds(0),
)

internal fun expense(amount: Money, paidBy: Member, vararg splitAmong: Member) = Expense(
    id = ExpenseId(0),
    tripId = TripId(1),
    title = "Expense",
    amount = amount,
    paidBy = paidBy.id,
    splitAmong = splitAmong.map { it.id }.toSet(),
    createdAt = Instant.fromEpochSeconds(0),
)
