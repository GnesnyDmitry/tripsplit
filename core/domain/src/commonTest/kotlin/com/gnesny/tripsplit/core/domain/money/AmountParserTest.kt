package com.gnesny.tripsplit.core.domain.money

import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountParserTest {

    private val eur = CurrencyCode.EUR
    private val jpy = CurrencyCode.of("JPY")

    @Test
    fun `parses whole and fractional amounts into minor units`() {
        assertEquals(Money(1200, eur), AmountParser.parse("12", eur))
        assertEquals(Money(1250, eur), AmountParser.parse("12.5", eur))
        assertEquals(Money(1205, eur), AmountParser.parse("12.05", eur))
    }

    @Test
    fun `accepts comma as decimal separator and surrounding spaces`() {
        assertEquals(Money(1250, eur), AmountParser.parse(" 12,50 ", eur))
    }

    @Test
    fun `respects zero-decimal currencies`() {
        assertEquals(Money(1500, jpy), AmountParser.parse("1500", jpy))
        assertNull(AmountParser.parse("1500.5", jpy))
    }

    @Test
    fun `rejects invalid input`() {
        listOf("", ".", "-5", "abc", "1.2.3", "12.345", "1e3", "1234567890123").forEach { input ->
            assertNull(AmountParser.parse(input, eur), "'$input' should be rejected")
        }
    }
}
