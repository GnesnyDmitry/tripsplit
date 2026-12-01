package com.gnesny.tripsplit.core.domain.balance

import com.gnesny.tripsplit.core.domain.ANNA
import com.gnesny.tripsplit.core.domain.BEN
import com.gnesny.tripsplit.core.domain.CLARA
import com.gnesny.tripsplit.core.domain.DAN
import com.gnesny.tripsplit.core.domain.amount
import com.gnesny.tripsplit.core.domain.model.CurrencyCode
import com.gnesny.tripsplit.core.domain.model.Member
import com.gnesny.tripsplit.core.domain.model.MemberId
import com.gnesny.tripsplit.core.domain.model.Money
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SettleUpPlannerTest {

    private val planner = SettleUpPlanner()

    @Test
    fun `settled group needs no transfers`() {
        assertEquals(emptyList(), planner.plan(listOf(ANNA owes "0", BEN owes "0")))
    }

    @Test
    fun `single debtor pays single creditor`() {
        val plan = planner.plan(listOf(ANNA owes "-25", BEN owes "25"))

        assertEquals(listOf(Settlement(ANNA, BEN, amount("25"))), plan)
    }

    @Test
    fun `exact matches are paired before the greedy pass`() {
        // Pure greedy would produce 3 transfers here; pairing equal amounts needs only 2.
        val balances = listOf(ANNA owes "-60", BEN owes "-40", CLARA owes "40", DAN owes "60")

        val plan = planner.plan(balances)

        assertEquals(
            setOf(Settlement(ANNA, DAN, amount("60")), Settlement(BEN, CLARA, amount("40"))),
            plan.toSet(),
        )
    }

    @Test
    fun `largest debtor pays largest creditor first`() {
        val balances = listOf(ANNA owes "-70", BEN owes "-30", CLARA owes "50", DAN owes "50")

        val plan = planner.plan(balances)

        assertEquals(
            listOf(
                Settlement(ANNA, CLARA, amount("50")),
                Settlement(BEN, DAN, amount("30")),
                Settlement(ANNA, DAN, amount("20")),
            ),
            plan,
        )
    }

    @Test
    fun `random groups always settle completely in at most n - 1 transfers`() {
        val random = Random(seed = 42)
        val members = (1L..8L).map { Member(MemberId(it), "M$it") }

        repeat(times = 500) {
            val nets = members.dropLast(1).map { random.nextLong(-50_000, 50_000) }
            val balances = members.zip(nets + -nets.sum()) { member, net ->
                Balance(member, Money(net, CurrencyCode.EUR))
            }

            val plan = planner.plan(balances)

            val nonZero = balances.count { !it.net.isZero }
            assertTrue(plan.size <= maxOf(nonZero - 1, 0), "Too many transfers: ${plan.size}")
            assertTrue(plan.all { it.amount.isPositive })
            val settled = balances.associate { it.member to it.net.minorUnits }.toMutableMap()
            plan.forEach { transfer ->
                settled[transfer.from] = settled.getValue(transfer.from) + transfer.amount.minorUnits
                settled[transfer.to] = settled.getValue(transfer.to) - transfer.amount.minorUnits
            }
            assertTrue(settled.values.all { it == 0L }, "Not settled: $settled")
        }
    }

    @Test
    fun `rejects balances that do not sum to zero`() {
        assertFailsWith<IllegalArgumentException> {
            planner.plan(listOf(ANNA owes "-10", BEN owes "5"))
        }
    }

    private infix fun Member.owes(net: String): Balance = Balance(this, amount(net))
}
