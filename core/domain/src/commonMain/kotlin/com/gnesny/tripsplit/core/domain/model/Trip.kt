package com.gnesny.tripsplit.core.domain.model

import kotlin.jvm.JvmInline
import kotlin.time.Instant

@JvmInline
value class TripId(val value: Long)

@JvmInline
value class MemberId(val value: Long)

data class Member(val id: MemberId, val name: String)

data class Trip(
    val id: TripId,
    val name: String,
    val baseCurrency: CurrencyCode,
    val members: List<Member>,
    val createdAt: Instant,
) {
    fun member(id: MemberId): Member? = members.firstOrNull { it.id == id }
}

data class NewTrip(
    val name: String,
    val baseCurrency: CurrencyCode,
    val memberNames: List<String>,
)
