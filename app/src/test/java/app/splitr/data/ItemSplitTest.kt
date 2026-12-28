package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class ItemSplitTest {
    private val order = listOf(1L, 2L, 3L)

    @Test fun eachItemIsSharedByWhoHadIt() {
        val items = listOf(BillItem("Paneer", 90_000, setOf(1, 2)), BillItem("Beer", 60_000, setOf(3)), BillItem("Naan", 30_000, setOf(1, 2, 3)))
        assertEquals(mapOf(1L to 55_000L, 2L to 55_000L, 3L to 70_000L), ItemSplit.shares(items, 0, order))
    }

    @Test fun taxFollowsEachPersonsShareOfTheItems() {
        // The canvas: ₹2,200 of items and ₹330 of tax, 15% on everyone
        val items = listOf(BillItem("A", 107_000, setOf(1)), BillItem("B", 66_000, setOf(2)), BillItem("C", 47_000, setOf(3)))
        val s = ItemSplit.shares(items, 33_000, order)!!
        assertEquals(mapOf(1L to 123_050L, 2L to 75_900L, 3L to 54_050L), s)
        assertEquals(253_000L, s.values.sum())
    }

    @Test fun sharesAlwaysAddUpToTheBill() {
        val r = Random(7)
        repeat(500) {
            val items = List(r.nextInt(1, 6)) { BillItem("x", r.nextLong(1, 500_000), (1L..3L).filter { r.nextBoolean() }.toSet().ifEmpty { setOf(1L) }) }
            val extra = r.nextLong(0, 100_000)
            val s = ItemSplit.shares(items, extra, order)!!
            assertEquals(items.sumOf { it.amount } + extra, s.values.sum())
        }
    }

    @Test fun emptyItemsAreNotASplit() {
        assertNull(ItemSplit.shares(emptyList(), 0, order))
        assertNull(ItemSplit.shares(listOf(BillItem("x", 0, setOf(1))), 0, order))
        assertNull(ItemSplit.shares(listOf(BillItem("x", 100, emptySet())), 0, order))
    }

    @Test fun leftoverPaisaGoesInPeoplesOrder() {
        assertEquals(mapOf(1L to 34L, 2L to 33L, 3L to 33L), ItemSplit.shares(listOf(BillItem("x", 100, setOf(3, 2, 1))), 0, order))
    }

    @Test fun jsonRoundTrips() {
        val items = listOf(BillItem("Paneer tikka", 42_000, setOf(1, 3)))
        val uuid = mapOf(1L to "a", 2L to "b", 3L to "c")
        val back = ItemSplit.fromJson(ItemSplit.toJson(items) { uuid[it] }) { u -> uuid.entries.firstOrNull { it.value == u }?.key }
        assertEquals(items, back)
    }
}

class BillTest {
    private val order = listOf(1L, 2L, 3L)
    private val items = listOf(BillItem("A", 60_000, setOf(1)), BillItem("B", 30_000, setOf(2)), BillItem("C", 10_000, setOf(3)))

    @Test fun tipByShareFollowsTheItems() {
        assertEquals(mapOf(1L to 66_000L, 2L to 33_000L, 3L to 11_000L), Bill(items, tax = 5_000, tip = 5_000).shares(order))
    }

    @Test fun tipEquallyIsTheSameForEveryone() {
        val s = Bill(items, tax = 0, tip = 3_000, tipEqual = true).shares(order)!!
        assertEquals(mapOf(1L to 61_000L, 2L to 31_000L, 3L to 11_000L), s)
    }

    @Test fun taxAloneIsReported() {
        assertEquals(mapOf(1L to 6_000L, 2L to 3_000L, 3L to 1_000L), Bill(items, tax = 10_000, tip = 999).taxOf(order))
    }

    @Test fun billSurvivesTheMeta() {
        val uuid = mapOf(1L to "a", 2L to "b", 3L to "c")
        val bill = Bill(items, tax = 1_500, taxPct = "1.5", tip = 200, tipEqual = true)
        val meta = org.json.JSONObject().put("mode", "exact").put("bill", bill.toJson { uuid[it] }).toString()
        assertEquals(bill, Bill.fromMeta(meta) { u -> uuid.entries.firstOrNull { it.value == u }?.key })
        assertNull(Bill.fromMeta("{\"mode\":\"exact\"}") { null })
        assertNull(Bill.fromMeta("") { null })
    }
}
