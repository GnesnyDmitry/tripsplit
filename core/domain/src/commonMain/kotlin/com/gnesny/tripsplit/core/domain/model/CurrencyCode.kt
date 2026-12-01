package com.gnesny.tripsplit.core.domain.model

import kotlin.jvm.JvmInline

/** ISO 4217 currency code, always three upper-case latin letters. */
@JvmInline
value class CurrencyCode private constructor(val value: String) {

    /** Number of minor units, e.g. 2 for EUR (cents) and 0 for JPY. */
    val fractionDigits: Int
        get() = if (value in ZERO_DECIMAL_CURRENCIES) 0 else 2

    override fun toString(): String = value

    companion object {
        private const val CODE_LENGTH = 3
        private val ZERO_DECIMAL_CURRENCIES = setOf("ISK", "JPY", "KRW", "VND", "CLP", "HUF")

        val EUR = of("EUR")
        val USD = of("USD")

        fun of(code: String): CurrencyCode {
            val normalized = code.trim().uppercase()
            require(normalized.length == CODE_LENGTH && normalized.all { it in 'A'..'Z' }) {
                "Invalid ISO 4217 currency code: '$code'"
            }
            return CurrencyCode(normalized)
        }
    }
}
