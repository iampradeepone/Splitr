package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BalancesTest {
    private fun trio() = Builder().member(1, "Tara Rao", me = true).member(2, "Kabir Mehta").member(3, "Meera Iyer")

    // ---- net balances
    @Test fun payerIsOwedEveryoneElsesShare() {
        val d = trio().apply { equal(30_000, 1, listOf(1, 2, 3)) }.build()
        assertEquals(mapOf(1L to 20_000L, 2L to -10_000L, 3L to -10_000L), d.netBalances(1))
    }
    @Test fun balancesAlwaysAddUpToZero() {
        val b = trio(); b.equal(10_001, 1, listOf(1, 2, 3)); b.equal(7_777, 2, listOf(2, 3)); b.expense(5_000, 3, mapOf(1L to 5_000L))
        assertEquals(0L, b.build().netSum())
    }
    @Test fun deletedExpensesDontCount() {
        val b = trio(); b.expense(9_000, 1, mapOf(2L to 9_000L), deleted = true)
        assertTrue(b.build().isSettled(1))
    }
    @Test fun paymentReducesDebt() {
        val b = trio(); b.equal(30_000, 1, listOf(1, 2, 3)); b.settle(2, 1, 10_000)
        val net = b.build().netBalances(1)
        assertEquals(0L, net[2L]); assertEquals(10_000L, net[1L])
    }
    @Test fun deletedPaymentDoesntCount() {
        val b = trio(); b.equal(30_000, 1, listOf(1, 2, 3)); b.settle(2, 1, 10_000, deleted = true)
        assertEquals(-10_000L, b.build().netBalances(1)[2L])
    }
    @Test fun settledWhenAllPaymentsRecorded() {
        val b = trio(); b.equal(30_000, 1, listOf(1, 2, 3)); b.settle(2, 1, 10_000).settle(3, 1, 10_000)
        assertTrue(b.build().isSettled(1))
    }
    @Test fun myNetFollowsTheMeMember() {
        val b = trio(); b.equal(30_000, 2, listOf(1, 2, 3))
        assertEquals(-10_000L, b.build().myNet(1))
    }
    @Test fun myTotalsSeparatesOwedAndOwe() {
        val b = trio(); b.equal(30_000, 1, listOf(1, 2, 3))
        assertEquals(20_000L to 0L, b.build().myTotals())
    }
    @Test fun balanceReadsReuseTheSnapshotAndRefreshAfterAnEdit() {
        val original = trio().apply { equal(30_000, 1, listOf(1, 2, 3)) }.build()
        val balances = original.netBalances(1)
        assertSame(balances, original.netBalances(1))

        val edited = original.copy(allExpenses = original.allExpenses.map { it.copy(paidBy = 2) })
        assertEquals(-10_000L, edited.myNet(1))
        assertEquals(20_000L, original.myNet(1))
    }

    // ---- multiple payers
    @Test fun multiPayerCountsEachContribution() {
        val b = trio(); b.expense(9_000, 1, mapOf(1L to 3_000L, 2L to 3_000L, 3L to 3_000L), payers = mapOf(1L to 6_000L, 2L to 3_000L))
        val net = b.build().netBalances(1)
        assertEquals(3_000L, net[1L]); assertEquals(0L, net[2L]); assertEquals(-3_000L, net[3L])
    }
    @Test fun singlePayerMetaFallsBackToPaidBy() {
        val b = trio(); b.expense(9_000, 2, mapOf(1L to 9_000L), payers = mapOf(2L to 9_000L))
        assertEquals(9_000L, b.build().netBalances(1)[2L])
    }
    @Test fun brokenSplitMetaFallsBackToPaidBy() {
        val d = Builder().member(1).member(2).build()
        val e = ExpenseEntity(groupId = 1, title = "x", amount = 500, paidBy = 1, category = "general", splitMode = "equal", splitMeta = "{not json")
        assertEquals(mapOf(1L to 500L), d.payersOf(e))
    }
    @Test fun partialOrMismatchedPayersMetaFallsBackToPaidBySoBalancesStayZeroSum() {
        val b = Builder().member(1, me = true).member(2)
        b.expense(1_000, 1, mapOf(1L to 500L, 2L to 500L), payers = mapOf(1L to 600L, 99L to 400L))
        val d = b.build()
        assertEquals(mapOf(1L to 1_000L), d.payersOf(d.expenses.first()))
        assertEquals(0L, d.netSum())
    }

    /** A co-payer who was later removed must still count, or the group never balances. */
    @Test fun removedCoPayerStillCounts() {
        val b = Builder().member(1, me = true).member(2).removedMember(3)
        b.expense(9_000, 1, mapOf(1L to 4_500L, 2L to 4_500L), payers = mapOf(1L to 6_000L, 3L to 3_000L))
        val d = b.build()
        assertEquals(9_000L, d.payersOf(d.expenses.first()).values.sum())
        assertEquals(0L, d.netSum())
    }
    @Test fun payerSummaryNamesTwoPayers() {
        val b = trio(); b.expense(9_000, 1, mapOf(1L to 9_000L), payers = mapOf(1L to 4_000L, 2L to 5_000L))
        val d = b.build()
        // Payer order follows the stored JSON, which isn't ordered
        val text = d.payerSummary(d.expenses.first())
        // Rows show short names (first names unless two people share one)
        assertTrue(text, text == "You & Kabir" || text == "Kabir & You")
    }
    @Test fun payerSummaryCountsOthers() {
        val b = trio(); b.expense(9_000, 2, mapOf(1L to 9_000L), payers = mapOf(1L to 3_000L, 2L to 3_000L, 3L to 3_000L))
        val d = b.build()
        assertEquals("Kabir + 2", d.payerSummary(d.expenses.first()))
    }

    // ---- simplify (fewest payments)
    @Test fun simplifyChainCollapses() {
        // A owes B 100, B owes C 100 → A pays C 100
        val t = simplify(mapOf(1L to -10_000L, 2L to 0L, 3L to 10_000L))
        assertEquals(listOf(Transfer(1, 3, 10_000)), t)
    }
    @Test fun simplifyNothingToDo() = assertEquals(emptyList<Transfer>(), simplify(mapOf(1L to 0L, 2L to 0L)))
    @Test fun simplifySettlesEveryoneExactly() {
        val net = mapOf(1L to 5_000L, 2L to 2_501L, 3L to -4_000L, 4L to -3_501L)
        assertTrue(applyTransfers(net, simplify(net)).values.all { it == 0L })
    }
    @Test fun simplifyUsesAtMostNMinusOnePayments() {
        val rnd = Random(7)
        repeat(300) {
            val n = rnd.nextInt(2, 9)
            val raw = (1..n).map { it.toLong() to rnd.nextLong(-50_000, 50_000) }.toMutableList()
            val fix = raw.sumOf { it.second }
            raw[0] = raw[0].first to raw[0].second - fix
            val net = raw.toMap()
            val t = simplify(net)
            assertTrue(t.size <= n - 1)
            assertTrue(t.all { it.amount > 0 && it.from != it.to })
            assertTrue(applyTransfers(net, t).values.all { it == 0L })
        }
    }

    // ---- raw debts ("every debt" view)
    @Test fun rawDebtsNetBetweenPairs() {
        val b = trio(); b.expense(10_000, 1, mapOf(2L to 10_000L)); b.expense(4_000, 2, mapOf(1L to 4_000L))
        assertEquals(listOf(Transfer(2, 1, 6_000)), b.build().rawDebts(1))
    }
    @Test fun rawDebtsSettleTheGroupForSinglePayers() {
        val b = trio(); b.equal(10_001, 1, listOf(1, 2, 3)); b.equal(5_000, 2, listOf(1, 3))
        val d = b.build()
        assertTrue(applyTransfers(d.netBalances(1), d.rawDebts(1)).values.all { it == 0L })
    }

    /** Multi-payer bills used to lose a paisa per share in "every debt", so paying them all never settled the group. */
    @Test fun rawDebtsSettleTheGroupForMultiPayerBills() {
        val b = Builder().member(1, me = true).member(2).member(3).member(4).member(5)
        b.expense(100, 1, mapOf(3L to 33L, 4L to 33L, 5L to 34L), payers = mapOf(1L to 50L, 2L to 50L))
        b.expense(1_000_003, 3, mapOf(1L to 333_334L, 2L to 333_334L, 5L to 333_335L), payers = mapOf(3L to 700_001L, 4L to 300_002L))
        val d = b.build()
        assertTrue(applyTransfers(d.netBalances(1), d.rawDebts(1)).values.all { it == 0L })
    }
    @Test fun rawDebtsRandomisedAlwaysSettle() {
        val rnd = Random(42)
        repeat(200) {
            val b = Builder(); (1L..5L).forEach { b.member(it, me = it == 1L) }
            repeat(rnd.nextInt(1, 6)) {
                val amount = rnd.nextLong(1, 2_000_000)
                val among = (1L..5L).filter { rnd.nextBoolean() }.ifEmpty { listOf(2L) }
                val parts = splitEqually(amount, among.size)
                val split = among.mapIndexed { i, m -> m to parts[i] }.toMap()
                if (rnd.nextBoolean()) {
                    val p1 = rnd.nextLong(0, amount + 1)
                    val payers = linkedMapOf(1L to p1, 2L to amount - p1).filterValues { it > 0 }
                    b.expense(amount, payers.keys.first(), split, payers = if (payers.size > 1) payers else null)
                } else b.expense(amount, rnd.nextLong(1, 6), split)
            }
            val d = b.build()
            assertEquals(0L, d.netSum())
            assertTrue(applyTransfers(d.netBalances(1), d.rawDebts(1)).values.all { it == 0L })
        }
    }
    @Test fun rawDebtsHandleHugeAmountsWithoutOverflow() {
        val b = Builder().member(1).member(2).member(3)
        b.expense(Money.MAX_PAISE, 1, mapOf(3L to Money.MAX_PAISE), payers = mapOf(1L to Money.MAX_PAISE / 2, 2L to Money.MAX_PAISE / 2))
        val debts = b.build().rawDebts(1)
        assertEquals(Money.MAX_PAISE, debts.sumOf { it.amount })
    }

    // ---- other numbers
    @Test fun myShareAndImpact() {
        val b = trio(); val e = b.equal(30_000, 1, listOf(1, 2, 3)); val d = b.build()
        val exp = d.expenses.first { it.id == e }
        assertEquals(10_000L, d.myShareOfExpense(exp)); assertEquals(20_000L, d.myImpact(exp)); assertEquals(10_000L, d.myShareOf(1))
    }
    @Test fun budgetUsedIsAFraction() {
        val b = Builder(budget = 100_000).member(1, me = true); b.equal(25_000, 1, listOf(1))
        assertEquals(0.25f, b.build().budgetUsed(1))
    }
    @Test fun noBudgetIsNull() = assertNull(Builder().member(1).build().budgetUsed(1))
    @Test fun zeroBudgetIsNull() = assertNull(Builder(budget = 0).member(1).build().budgetUsed(1))

    // ---- removing people
    @Test fun canRemoveSomeoneUninvolved() {
        val b = trio(); b.equal(1_000, 1, listOf(1, 2))
        assertTrue(b.build().canRemoveMember(1, 3))
    }
    @Test fun cannotRemoveSomeoneWithAShare() {
        val b = trio(); b.equal(1_000, 1, listOf(1, 2))
        assertFalse(b.build().canRemoveMember(1, 2))
    }
    @Test fun cannotRemoveCoPayer() {
        val b = trio(); b.expense(1_000, 1, mapOf(1L to 1_000L), payers = mapOf(1L to 500L, 3L to 500L))
        assertFalse(b.build().canRemoveMember(1, 3))
    }
    @Test fun cannotRemoveSomeoneInAPayment() {
        val b = trio(); b.settle(3, 2, 500)
        assertFalse(b.build().canRemoveMember(1, 3))
    }
    @Test fun cannotRemoveYourself() = assertFalse(trio().build().canRemoveMember(1, 1))

    // ---- group kinds
    @Test fun groupListsSplitByKind() {
        val g = GroupEntity(id = 1, name = "Trip", icon = "x"); val f = GroupEntity(id = 2, name = "Kabir", icon = "x", kind = GroupKind.DIRECT)
        val p = GroupEntity(id = 3, name = "Just Me", icon = "x", kind = GroupKind.PERSONAL); val h = GroupEntity(id = 4, name = "Old", icon = "x", hidden = true)
        val d = AppData(groups = listOf(g, f, p, h))
        assertEquals(listOf(g), d.listedGroups); assertEquals(listOf(f), d.friends); assertEquals(p, d.personal); assertEquals(listOf(h), d.hiddenGroups)
    }

    // ---- "vs last period" comparison window
    @Test fun likeForLikeComparesTheSameDays() {
        val day = 86_400_000L
        // 8.5 days into this month → the first 8.5 days of last month
        assertEquals(1_000L + 8 * day + day / 2, likeForLikeEnd(currentStart = 50 * day, now = 58 * day + day / 2, previousStart = 1_000L))
    }
    @Test fun likeForLikeNeverPassesThisPeriod() = assertEquals(100L, likeForLikeEnd(currentStart = 100, now = 10_000, previousStart = 50))
    @Test fun likeForLikeClockBeforeStart() = assertEquals(50L, likeForLikeEnd(currentStart = 100, now = 90, previousStart = 50))

    // ---- insights payer summary
    @Test fun insightsPayerSummaryCreditsMultiPayersAndMatchesByFullNameAcrossGroups() {
        val g1 = GroupEntity(id = 1, name = "Trip", icon = "trip")
        val g2 = GroupEntity(id = 2, name = "Flat", icon = "home")
        val members = listOf(
            MemberEntity(id = 1, groupId = 1, name = "Tara", colorIndex = 0, isMe = true, uuid = "u1"),
            MemberEntity(id = 2, groupId = 1, name = "Rahul Sharma", colorIndex = 1, isMe = false, uuid = "u2"),
            MemberEntity(id = 3, groupId = 1, name = "Rahul Verma", colorIndex = 2, isMe = false, uuid = "u3"),
            MemberEntity(id = 4, groupId = 2, name = "Tara", colorIndex = 0, isMe = true, uuid = "u4"),
            MemberEntity(id = 5, groupId = 2, name = "Rahul Sharma", colorIndex = 1, isMe = false, uuid = "u5"),
        )
        val e1 = ExpenseEntity(id = 1, groupId = 1, title = "Dinner", amount = 90_000, paidBy = 1, category = "dining_out", splitMode = "equal",
            splitMeta = """{"payers":{"u1":60000,"u2":30000}}""")
        val e2 = ExpenseEntity(id = 2, groupId = 2, title = "WiFi", amount = 20_000, paidBy = 5, category = "utilities", splitMode = "equal")
        val d = AppData(groups = listOf(g1, g2), rawMembers = members, allExpenses = listOf(e1, e2))
        val summaries = summarizePayers(d, d.expenses)
        assertEquals(2, summaries.size)
        val meSummary = summaries.first { it.isMe }
        val rahulSummary = summaries.first { !it.isMe }
        assertEquals(60_000L, meSummary.total)
        assertEquals(50_000L, rahulSummary.total)
        assertEquals(setOf(2L, 5L), rahulSummary.memberIds)
    }
}
