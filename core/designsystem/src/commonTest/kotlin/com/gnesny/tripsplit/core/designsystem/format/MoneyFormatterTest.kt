package com.gnesny.tripsplit.core.designsystem.format

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyFormatterTest {

    @Test
    fun `formats symbol, grouping and minor units`() {
        assertEquals("€1,234,567.05", MoneyFormatter.format(Money(123_456_705, CurrencyCode.EUR)))
        assertEquals("$0.07", MoneyFormatter.format(Money(7, CurrencyCode.USD)))
    }

    @Test
    fun `formats zero-decimal currencies without fraction`() {
        assertEquals("¥1,500", MoneyFormatter.format(Money(1_500, CurrencyCode.of("JPY"))))
    }

    @Test
    fun `falls back to the currency code`() {
        assertEquals("CHF 12.00", MoneyFormatter.format(Money(1_200, CurrencyCode.of("CHF"))))
    }

    @Test
    fun `renders sign before the symbol`() {
        assertEquals("-€30.00", MoneyFormatter.format(Money(-3_000, CurrencyCode.EUR)))
        assertEquals("+€30.00", MoneyFormatter.format(Money(3_000, CurrencyCode.EUR), showPlusSign = true))
        assertEquals("€0.00", MoneyFormatter.format(Money(0, CurrencyCode.EUR), showPlusSign = true))
    }
}
