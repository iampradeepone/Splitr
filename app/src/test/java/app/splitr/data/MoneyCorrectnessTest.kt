package app.splitr.data

import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MoneyCorrectnessTest {
    @Test fun roundingValidationAndEdgeAmounts() {
        val members = listOf(1L, 2L, 3L)
        assertEquals(listOf(3_334L, 3_333L, 3_333L), splitEqually(10_000L, 3))
        for (total in listOf(1L, 999_999_900L)) {
            assertEquals(total, Money.parse(Money.format(total)))
            assertEquals(total, splitEqually(total, 3).sum())
        }

        for (percentages in listOf(listOf("50", "30", "19"), listOf("50", "30", "21"))) {
            assertFalse(computeSplit(SplitMode.Percent, 10_000L, members, members.zip(percentages).toMap()).ok)
        }
        val nearHundred = computeSplit(SplitMode.Percent, 10_000L, members, mapOf(1L to "99.995"))
        assertTrue(nearHundred.ok)
        assertEquals(10_000L, nearHundred.shares.values.sum())

        val shares = computeSplit(SplitMode.Shares, 10_001L, members, mapOf(1L to "0", 2L to "1", 3L to "2"))
        assertTrue(shares.ok)
        assertEquals(mapOf(1L to 0L, 2L to 3_334L, 3L to 6_667L), shares.shares)
        assertFalse(computeSplit(SplitMode.Shares, 10_001L, members, members.associateWith { "0" }).ok)
    }

    @Test fun foreignCurrencyAtFractionalRatesConservesConvertedPaise() {
        val members = listOf(1L, 2L, 3L)
        val examples = listOf(Triple("USD", "12.37", "83.17265"), Triple("JPY", "137", "0.57319"))
        for ((currency, input, rate) in examples) {
            val total = Currencies.toPaise(currency, Currencies.parse(currency, input)!!, Currencies.parseRate(rate)!!)
            val expected = BigDecimal(input).multiply(BigDecimal(rate))
                .movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
            assertEquals(currency, expected, total)
            assertEquals(currency, total, computeSplit(SplitMode.Equal, total, members, emptyMap()).shares.values.sum())
        }
    }

    @Test fun randomizedGroupsSettleThroughRecordedPayments() = runBlocking {
        val seed = 20261209
        val random = Random(seed)
        repeat(5_000) { groupIndex ->
            val dao = FakeDao()
            val repo = Repository(dao)
            val count = random.nextInt(2, 11)
            val group = repo.createGroup("Test group", "road_trip", "Me", 0, List(count - 1) { "Member ${it + 1}" })
            val members = dao.membersOf(group)
            val original = members.associate { it.id to 0L }.toMutableMap()
            val case = "seed $seed, group $groupIndex"

            repeat(12) { expenseIndex ->
                val amount = when (expenseIndex) {
                    0 -> 1L
                    1 -> 999_999_900L
                    else -> random.nextLong(1L, Money.MAX_PAISE + 1L)
                }
                val selected = members.shuffled(random).take(random.nextInt(1, count + 1)).map { it.id }
                val mode = SplitMode.entries[(groupIndex + expenseIndex) % SplitMode.entries.size]
                val values = when (mode) {
                    SplitMode.Equal -> emptyMap()
                    SplitMode.Exact -> selected.zip(partition(amount, selected.size, random).map { Money.toInput(it) }).toMap()
                    SplitMode.Percent -> selected.zip(partition(100, selected.size, random).map { it.toString() }).toMap()
                    SplitMode.Shares -> selected.mapIndexed { i, id -> id to random.nextInt(if (i == 0) 1 else 0, 21).toString() }.toMap()
                    SplitMode.Adjust -> mapOf(selected.first() to Money.toInput(random.nextLong(amount + 1)))
                }
                val split = computeSplit(mode, amount, selected, values)
                assertTrue("$case expense $expenseIndex $mode", split.ok)
                assertEquals(case, amount, split.shares.values.sum())
                assertTrue(case, split.shares.values.all { it >= 0L })

                val payerCount = random.nextInt(1, minOf(count.toLong(), amount).toInt() + 1)
                val payers = members.shuffled(random).take(payerCount)
                val paid = partition(amount - payerCount, payerCount, random).map { it + 1 }
                val byUuid = JSONObject()
                for ((payer, contribution) in payers.zip(paid)) {
                    byUuid.put(payer.uuid, contribution)
                    original[payer.id] = original.getValue(payer.id) + contribution
                }
                for ((id, share) in split.shares) original[id] = original.getValue(id) - share
                val expense = ExpenseEntity(
                    groupId = group, title = "Expense $expenseIndex", amount = amount,
                    paidBy = payers.first().id, category = "general", splitMode = mode.key,
                    splitMeta = JSONObject().put("payers", byUuid).toString(),
                )
                repo.addExpense(expense, split.shares.toList())
            }

            val data = dao.snapshot()
            val net = data.netBalances(group)
            assertEquals(case, original, net)
            assertEquals(case, 0L, net.values.sum())
            val payments = data.simplifiedDebts(group)
            assertTrue(case, applyTransfers(net, payments).values.all { it == 0L })
            assertTrue(case, applyTransfers(net, data.rawDebts(group)).values.all { it == 0L })
            var expected = net
            for (payment in payments) {
                assertTrue(case, payment.amount > 0 && payment.from != payment.to)
                assertNotNull(case, repo.recordPayment(group, payment.from, payment.to, payment.amount))
                expected = applyTransfers(expected, listOf(payment))
                val persisted = dao.snapshot().netBalances(group)
                assertEquals(case, expected, persisted)
                assertEquals(case, 0L, persisted.values.sum())
            }
            assertTrue(case, dao.snapshot().isSettled(group))
        }
    }

    @Test fun editingAnExpenseKeepsTheRecordedPaymentAndRecomputesBalances() = runBlocking {
        val dao = FakeDao()
        val repo = Repository(dao)
        val group = repo.createGroup("Trip", "road_trip", "Me", 0, listOf("Friend"))
        val (payer, friend) = dao.membersOf(group)
        val expense = ExpenseEntity(groupId = group, title = "Cab", amount = 10_000, paidBy = payer.id,
            category = "general", splitMode = "equal")
        repo.addExpense(expense, listOf(payer.id to 5_000L, friend.id to 5_000L))
        assertNotNull(repo.recordPayment(group, friend.id, payer.id, 5_000L))
        assertTrue(dao.snapshot().isSettled(group))
        val recorded = dao.settlementsOf(group).single()
        val saved = dao.expensesOf(group).single()
        assertNotNull(repo.updateExpense(saved.copy(amount = 12_001L), listOf(payer.id to 6_001L, friend.id to 6_000L)))
        assertEquals(recorded, dao.settlementsOf(group).single())
        assertEquals(mapOf(payer.id to 1_000L, friend.id to -1_000L), dao.snapshot().netBalances(group))
    }

    @Test fun membersWhoPaidCannotBeRemovedThroughTheUiEligibilityCheck() {
        val builder = Builder().member(1, me = true).member(2).member(3).member(4)
        builder.expense(10_000, 2, mapOf(1L to 10_000L), payers = mapOf(2L to 6_000L, 3L to 4_000L))
        val data = builder.build()
        assertFalse(data.canRemoveMember(1, 2))
        assertFalse(data.canRemoveMember(1, 3))
        assertTrue(data.canRemoveMember(1, 4))
    }

    private fun partition(total: Long, count: Int, random: Random): List<Long> {
        val cuts = List(count - 1) { random.nextLong(total + 1) }.sorted()
        return (listOf(0L) + cuts + total).zipWithNext { start, end -> end - start }
    }
}
