package com.gnesny.tripsplit.core.domain.money

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.amount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class CurrencyConverterTest {

    private val usd = CurrencyCode.USD
    private val jpy = CurrencyCode.of("JPY")
    private val gbp = CurrencyCode.of("GBP")

    private val rates = ExchangeRates(
        base = CurrencyCode.EUR,
        rates = mapOf(usd to 1.25, jpy to 160.0),
        updatedAt = Instant.fromEpochSeconds(0),
    )
    private val converter = CurrencyConverter(rates)

    @Test
    fun `converts from base currency`() {
        assertEquals(amount("12.50", "USD"), converter.convert(amount("10"), usd))
    }

    @Test
    fun `converts into base currency`() {
        assertEquals(amount("10"), converter.convert(amount("12.50", "USD"), CurrencyCode.EUR))
    }

    @Test
    fun `converts between two non-base currencies through cross rate`() {
        assertEquals(Money(1600, jpy), converter.convert(amount("12.50", "USD"), jpy))
    }

    @Test
    fun `rounds half up to the minor unit of the target currency`() {
        // 0.01 USD = 0.008 EUR -> 0.01 EUR
        assertEquals(Money(1, CurrencyCode.EUR), converter.convert(Money(1, usd), CurrencyCode.EUR))
        // 0.03 EUR = 4.8 JPY -> 5 JPY (zero-decimal currency)
        assertEquals(Money(5, jpy), converter.convert(Money(3, CurrencyCode.EUR), jpy))
    }

    @Test
    fun `same currency needs no rates`() {
        val offline = CurrencyConverter(rates = null)
        assertEquals(amount("42"), offline.convert(amount("42"), CurrencyCode.EUR))
        assertTrue(offline.canConvert(gbp, gbp))
    }

    @Test
    fun `unknown currency cannot be converted`() {
        assertNull(converter.convert(amount("10", "GBP"), CurrencyCode.EUR))
        assertFalse(converter.canConvert(gbp, usd))
        assertNull(CurrencyConverter(rates = null).convert(amount("10"), usd))
    }
}
