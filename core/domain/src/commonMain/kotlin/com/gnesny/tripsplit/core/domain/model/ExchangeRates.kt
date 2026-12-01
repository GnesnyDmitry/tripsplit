package com.gnesny.tripsplit.core.domain.model

import kotlin.time.Instant

/**
 * A snapshot of exchange rates: one unit of [base] buys `rates[currency]` units of `currency`.
 */
data class ExchangeRates(
    val base: CurrencyCode,
    val rates: Map<CurrencyCode, Double>,
    val updatedAt: Instant,
) {
    val currencies: Set<CurrencyCode> get() = rates.keys + base

    fun rateOf(currency: CurrencyCode): Double? = if (currency == base) 1.0 else rates[currency]
}
