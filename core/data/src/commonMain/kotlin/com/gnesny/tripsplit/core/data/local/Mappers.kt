package com.gnesny.tripsplit.core.data.local

import com.gnesny.tripsplit.core.data.db.Exchange_rate
import com.gnesny.tripsplit.core.data.db.Expense_participant
import com.gnesny.tripsplit.core.data.db.Member as MemberEntity
import com.gnesny.tripsplit.core.data.db.Trip as TripEntity
import com.gnesny.tripsplit.core.data.db.Expense as ExpenseEntity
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

internal fun TripEntity.toDomain(members: List<MemberEntity>) = Trip(
    id = TripId(id),
    name = name,
    baseCurrency = CurrencyCode.of(base_currency),
    members = members.map { Member(MemberId(it.id), it.name) },
    createdAt = Instant.fromEpochMilliseconds(created_at),
)

internal fun ExpenseEntity.toDomain(participants: List<Expense_participant>) = Expense(
    id = ExpenseId(id),
    tripId = TripId(trip_id),
    title = title,
    amount = Money(amount_minor, CurrencyCode.of(currency)),
    paidBy = MemberId(paid_by),
    splitAmong = participants.map { MemberId(it.member_id) }.toSet(),
    createdAt = Instant.fromEpochMilliseconds(created_at),
)

internal fun List<Exchange_rate>.toDomain(): ExchangeRates? {
    val first = firstOrNull() ?: return null
    return ExchangeRates(
        base = CurrencyCode.of(first.base),
        rates = associate { CurrencyCode.of(it.currency) to it.rate },
        updatedAt = Instant.fromEpochMilliseconds(first.updated_at),
    )
}
