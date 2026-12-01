package com.gnesny.tripsplit.android.screenshots

import com.gnesny.tripsplit.core.domain.balance.BalanceCalculator
import com.gnesny.tripsplit.core.domain.balance.BalanceResult
import com.gnesny.tripsplit.core.domain.balance.SettleUpPlanner
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.ExpenseId
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.model.TripId
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter
import kotlin.time.Instant

/** A realistic trip whose balances are computed by the real domain layer, so screenshots stay consistent. */
internal object DemoTrip {
    private val day = Instant.parse("2026-11-24T12:00:00Z")

    val anna = Member(MemberId(1), "Anna")
    val ben = Member(MemberId(2), "Ben")
    val clara = Member(MemberId(3), "Clara")
    val dan = Member(MemberId(4), "Dan")

    val trip = Trip(TripId(1), "Lisbon", CurrencyCode.EUR, listOf(anna, ben, clara, dan), day)

    val rates =
        ExchangeRates(CurrencyCode.EUR, mapOf(CurrencyCode.USD to 1.0894), Instant.parse("2026-11-30T15:00:00Z"))
    val converter = CurrencyConverter(rates)

    val expenses = listOf(
        expense(6, "Pastéis de Belém", eur(1_460), clara, daysAgo = 0),
        expense(5, "Car rental to Sintra", eur(16_500), dan, daysAgo = 0),
        expense(4, "Surf lesson in Cascais", eur(18_000), dan, daysAgo = 1, splitAmong = listOf(ben, clara, dan)),
        expense(3, "Tuk-tuk city tour", Money(7_500, CurrencyCode.USD), ben, daysAgo = 2),
        expense(2, "Dinner at Time Out Market", eur(9_640), clara, daysAgo = 3),
        expense(1, "Apartment in Alfama", eur(42_000), anna, daysAgo = 4),
    )

    val sheet = (BalanceCalculator().calculate(trip, expenses, converter) as BalanceResult.Ready).sheet
    val settlements = SettleUpPlanner().plan(sheet.balances)

    fun eur(minorUnits: Long) = Money(minorUnits, CurrencyCode.EUR)

    private fun expense(
        id: Long,
        title: String,
        amount: Money,
        paidBy: Member,
        daysAgo: Int,
        splitAmong: List<Member> = trip.members,
    ) = Expense(
        id = ExpenseId(id),
        tripId = trip.id,
        title = title,
        amount = amount,
        paidBy = paidBy.id,
        splitAmong = splitAmong.map { it.id }.toSet(),
        createdAt = Instant.fromEpochMilliseconds(day.toEpochMilliseconds() - daysAgo * 86_400_000L),
    )
}
