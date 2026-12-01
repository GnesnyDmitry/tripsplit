package com.gnesny.tripsplit.core.designsystem.format

import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.math.absoluteValue

/**
 * Formats [Money] as `€1,234.50`, `-$12.00` or `¥1,500`.
 * Currencies without a well-known symbol fall back to their ISO code: `CHF 12.00`.
 */
object MoneyFormatter {

    private val symbols = mapOf(
        "EUR" to "€",
        "USD" to "$",
        "GBP" to "£",
        "JPY" to "¥",
        "INR" to "₹",
        "KRW" to "₩",
        "TRY" to "₺",
        "ILS" to "₪",
        "THB" to "฿",
        "PLN" to "zł ",
    )

    fun format(money: Money, showPlusSign: Boolean = false): String {
        val sign = when {
            money.isNegative -> "-"
            showPlusSign && money.isPositive -> "+"
            else -> ""
        }
        val code = money.currency.value
        val prefix = symbols[code] ?: "$code "
        return sign + prefix + formatDigits(money.minorUnits.absoluteValue, money.currency.fractionDigits)
    }

    private fun formatDigits(minorUnits: Long, fractionDigits: Int): String {
        val digits = minorUnits.toString().padStart(fractionDigits + 1, '0')
        val integerPart = digits.dropLast(fractionDigits)
            .reversed()
            .chunked(GROUP_SIZE)
            .joinToString(",")
            .reversed()
        return if (fractionDigits == 0) integerPart else integerPart + "." + digits.takeLast(fractionDigits)
    }

    private const val GROUP_SIZE = 3
}
