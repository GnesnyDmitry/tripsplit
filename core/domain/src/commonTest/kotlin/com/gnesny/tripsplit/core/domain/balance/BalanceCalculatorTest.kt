package com.gnesny.tripsplit.core.domain.balance

import com.gnesny.tripsplit.core.domain.ANNA
import com.gnesny.tripsplit.core.domain.BEN
import com.gnesny.tripsplit.core.domain.CLARA
import com.gnesny.tripsplit.core.domain.amount
import com.gnesny.tripsplit.core.domain.expense
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.ExchangeRates
import com.gnesny.tripsplit.core.domain.model.Expense
import com.gnesny.tripsplit.core.domain.model.Money
import com.gnesny.tripsplit.core.domain.model.Trip
import com.gnesny.tripsplit.core.domain.money.CurrencyConverter
import com.gnesny.tripsplit.core.domain.trip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

class BalanceCalculatorTest {

    private val calculator = BalanceCalculator()
    private val lisbon = trip(ANNA, BEN, CLARA)
    private val offline = CurrencyConverter(rates = null)

    @Test
    fun `payer is credited and every participant is debited an equal share`() {
        val sheet = calculator.ready(lisbon, listOf(expense(amount("90"), ANNA, ANNA, BEN, CLARA)), offline)

        assertEquals(
            listOf(amount("60"), amount("-30"), amount("-30")),
            sheet.balances.map { it.net },
        )
        assertEquals(amount("90"), sheet.totalSpent)
    }

    @Test
    fun `members outside the split are not charged`() {
        val sheet = calculator.ready(lisbon, listOf(expense(amount("40"), BEN, ANNA, BEN)), offline)

        assertEquals(listOf(amount("-20"), amount("20"), amount("0")), sheet.balances.map { it.net })
    }

    @Test
    fun `indivisible remainder is distributed cent by cent and balances sum to zero`() {
        val sheet = calculator.ready(lisbon, listOf(expense(amount("10"), CLARA, ANNA, BEN, CLARA)), offline)

        // 10.00 / 3 = 3.34 + 3.33 + 3.33
        assertEquals(
            listOf(Money(-334, CurrencyCode.EUR), Money(-333, CurrencyCode.EUR), Money(667, CurrencyCode.EUR)),
            sheet.balances.map { it.net },
        )
        assertEquals(0L, sheet.balances.sumOf { it.net.minorUnits })
    }

    @Test
    fun `foreign currency expenses are converted to the trip base currency`() {
        val rates = ExchangeRates(CurrencyCode.EUR, mapOf(CurrencyCode.USD to 1.25), Instant.fromEpochSeconds(0))
        val expenses = listOf(
            expense(amount("30"), ANNA, ANNA, BEN, CLARA),
            expense(amount("37.50", "USD"), BEN, ANNA, BEN, CLARA),
        )

        val sheet = calculator.ready(lisbon, expenses, CurrencyConverter(rates))

        assertEquals(amount("60"), sheet.totalSpent)
        assertEquals(listOf(amount("10"), amount("10"), amount("-20")), sheet.balances.map { it.net })
    }

    @Test
    fun `reports currencies that have no exchange rate yet`() {
        val expenses = listOf(expense(amount("10", "USD"), ANNA, ANNA), expense(amount("5"), BEN, BEN))

        val result = calculator.calculate(lisbon, expenses, offline)

        assertEquals(BalanceResult.MissingRates(setOf(CurrencyCode.USD)), result)
    }

    private fun BalanceCalculator.ready(
        trip: Trip,
        expenses: List<Expense>,
        converter: CurrencyConverter,
    ): BalanceSheet = assertIs<BalanceResult.Ready>(calculate(trip, expenses, converter)).sheet
}
