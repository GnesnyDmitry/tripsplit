package com.gnesny.tripsplit.core.testing

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import kotlin.time.Instant

object TestData {
    val anna = Member(MemberId(1), "Anna")
    val ben = Member(MemberId(2), "Ben")
    val clara = Member(MemberId(3), "Clara")

    val lisbon = Trip(
        id = TripId(1),
        name = "Lisbon",
        baseCurrency = CurrencyCode.EUR,
        members = listOf(anna, ben, clara),
        createdAt = Instant.fromEpochSeconds(1_700_000_000),
    )

    val rates = ExchangeRates(
        base = CurrencyCode.EUR,
        rates = mapOf(CurrencyCode.USD to 1.25),
        updatedAt = Instant.fromEpochSeconds(1_700_000_000),
    )

    fun expense(
        id: Long,
        minorUnits: Long,
        paidBy: Member,
        splitAmong: List<Member> = lisbon.members,
        currency: CurrencyCode = CurrencyCode.EUR,
        title: String = "Expense $id",
    ) = Expense(
        id = ExpenseId(id),
        tripId = lisbon.id,
        title = title,
        amount = Money(minorUnits, currency),
        paidBy = paidBy.id,
        splitAmong = splitAmong.map { it.id }.toSet(),
        createdAt = Instant.fromEpochSeconds(1_700_000_000 + id),
    )
}
