package com.gnesny.tripsplit.core.domain.model

import kotlin.math.absoluteValue

/**
 * An exact amount of money stored in minor units (cents) to avoid floating point drift.
 */
data class Money(val minorUnits: Long, val currency: CurrencyCode) : Comparable<Money> {

    val isZero: Boolean get() = minorUnits == 0L
    val isPositive: Boolean get() = minorUnits > 0L
    val isNegative: Boolean get() = minorUnits < 0L

    operator fun plus(other: Money): Money = combine(other) { a, b -> a + b }

    operator fun minus(other: Money): Money = combine(other) { a, b -> a - b }

    operator fun unaryMinus(): Money = copy(minorUnits = -minorUnits)

    fun abs(): Money = copy(minorUnits = minorUnits.absoluteValue)

    override fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return minorUnits.compareTo(other.minorUnits)
    }

    private inline fun combine(other: Money, operation: (Long, Long) -> Long): Money {
        requireSameCurrency(other)
        return copy(minorUnits = operation(minorUnits, other.minorUnits))
    }

    private fun requireSameCurrency(other: Money) {
        require(currency == other.currency) { "Currency mismatch: $currency vs ${other.currency}" }
    }

    companion object {
        fun zero(currency: CurrencyCode): Money = Money(0L, currency)
    }
}

fun Iterable<Money>.sum(currency: CurrencyCode): Money =
    fold(Money.zero(currency)) { total, money -> total + money }
