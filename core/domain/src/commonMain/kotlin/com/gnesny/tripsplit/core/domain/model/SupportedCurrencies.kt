package com.gnesny.tripsplit.core.domain.model

/** Currencies with daily ECB reference rates, i.e. the ones the app can convert between. */
object SupportedCurrencies {
    val all: List<CurrencyCode> = listOf(
        "EUR", "USD", "GBP", "CHF", "JPY", "AUD", "CAD", "CNY", "CZK", "DKK", "HKD", "HUF", "IDR", "ILS",
        "INR", "ISK", "KRW", "MXN", "NOK", "NZD", "PHP", "PLN", "RON", "SEK", "SGD", "THB", "TRY", "ZAR",
    ).map(CurrencyCode::of)

    /** [first] followed by the rest of [all], for pickers that should lead with a default. */
    fun startingWith(first: CurrencyCode): List<CurrencyCode> = listOf(first) + (all - first)
}
