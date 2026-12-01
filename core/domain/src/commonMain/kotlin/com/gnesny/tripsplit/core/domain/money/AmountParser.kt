package com.gnesny.tripsplit.core.domain.money

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money

/**
 * Parses user input such as `12`, `12.5` or `12,50` into exact [Money].
 * Rejects negative values, garbage and more decimals than the currency allows.
 */
object AmountParser {

    private const val MAX_INTEGER_DIGITS = 12

    fun parse(input: String, currency: CurrencyCode): Money? {
        val normalized = input.trim().replace(',', '.')
        val parts = normalized.split('.')
        val integerPart = parts.first()
        val fractionPart = parts.getOrElse(1) { "" }

        val isValid = parts.size <= 2 &&
            integerPart.isNotEmpty() &&
            integerPart.length <= MAX_INTEGER_DIGITS &&
            integerPart.all(Char::isDigit) &&
            fractionPart.all(Char::isDigit) &&
            fractionPart.length <= currency.fractionDigits
        if (!isValid) return null

        val minorUnits = (integerPart + fractionPart.padEnd(currency.fractionDigits, '0')).toLong()
        return Money(minorUnits, currency)
    }
}
