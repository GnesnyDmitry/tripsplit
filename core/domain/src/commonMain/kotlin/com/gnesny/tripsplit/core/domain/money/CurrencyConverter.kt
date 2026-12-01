package com.gnesny.tripsplit.core.domain.money

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.math.pow
import kotlin.math.roundToLong

/**
 * Converts money between currencies through the base currency of [rates] (cross rates),
 * rounding half-up to the nearest minor unit of the target currency.
 *
 * Same-currency conversion never needs rates, so a trip paid in a single currency
 * works fully offline even before the first rates download.
 */
class CurrencyConverter(private val rates: ExchangeRates?) {

    /** Returns `null` when a rate for either currency is unknown. */
    fun convert(money: Money, target: CurrencyCode): Money? {
        if (money.currency == target) return money
        val sourceRate = rates?.rateOf(money.currency) ?: return null
        val targetRate = rates.rateOf(target) ?: return null

        val majorUnits = money.minorUnits / 10.0.pow(money.currency.fractionDigits)
        val converted = majorUnits / sourceRate * targetRate
        return Money(
            minorUnits = (converted * 10.0.pow(target.fractionDigits)).roundToLong(),
            currency = target,
        )
    }

    fun canConvert(from: CurrencyCode, to: CurrencyCode): Boolean =
        from == to || (rates?.rateOf(from) != null && rates.rateOf(to) != null)
}
