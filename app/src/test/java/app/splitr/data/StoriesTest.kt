package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class StoriesTest {
    private val ist = TimeZone.getTimeZone("Asia/Kolkata")
    private val day = TripHints.DAY_MS
    private val hour = 60L * 60 * 1000

    /** 1 Dec 2026, 00:00 IST. */
    private val dec1 = 1796063400000L
    /** 1 Nov 2026, 00:00 IST. */
    private val nov1 = 1793471400000L

    private val trip = GroupEntity(id = 1, name = "Goa trip", icon = "beach_trip", uuid = "g-1")
    private val flat = GroupEntity(id = 2, name = "Flat 4B", icon = "home", uuid = "g-2")
    private val members = listOf(
        MemberEntity(id = 1, groupId = 1, name = "Aarav", colorIndex = 0, isMe = true, uuid = "m-1"),
        MemberEntity(id = 2, groupId = 1, name = "Rhea", colorIndex = 1, isMe = false, uuid = "m-2"),
        MemberEntity(id = 3, groupId = 2, name = "Aarav", colorIndex = 0, isMe = true, uuid = "m-3"),
        MemberEntity(id = 4, groupId = 2, name = "Kabir", colorIndex = 2, isMe = false, uuid = "m-4"),
    )
    private var nextId = 100L

    /** An expense split half and half between me and the other member, paid by me. */
    private fun e(group: Long, amount: Long, at: Long, category: String = "general"): Pair<ExpenseEntity, List<ShareEntity>> {
        val id = nextId++
        val (me, other) = if (group == 1L) 1L to 2L else 3L to 4L
        val ex = ExpenseEntity(id = id, groupId = group, title = "E$id", amount = amount, paidBy = me, category = category, splitMode = "equal", createdAt = at)
        return ex to listOf(ShareEntity(expenseId = id, memberId = me, amount = amount / 2), ShareEntity(expenseId = id, memberId = other, amount = amount - amount / 2))
    }

    private fun s(group: Long, from: Long, to: Long, amount: Long, at: Long) =
        SettlementEntity(id = nextId++, groupId = group, fromMember = from, toMember = to, amount = amount, createdAt = at)

    private fun data(ex: List<Pair<ExpenseEntity, List<ShareEntity>>>, settlements: List<SettlementEntity> = emptyList()) =
        AppData(listOf(trip, flat), members, ex.map { it.first }, ex.flatMap { it.second }, settlements)

    // ---------------------------------------------------------------- Trip

    @Test fun tripAppearsTwoDaysAfterTheLastExpenseAndStaysFourteenDays() {
        val d = data(listOf(e(1, 400000, dec1), e(1, 600000, dec1 + day)))
        val last = dec1 + day
        assertTrue("still going", Stories.trips(d, last + day, zone = ist).isEmpty())
        val t = Stories.trips(d, last + 2 * day + hour, zone = ist).single()
        assertEquals(1000000L, t.wrap.total)
        assertEquals(2, t.days.size)
        assertEquals(1, Stories.trips(d, last + 16 * day, zone = ist).size)
        assertTrue("gone after 14 days", Stories.trips(d, last + 16 * day + hour, zone = ist).isEmpty())
    }

    @Test fun settledTripGoesOnceSeenAndANewExpenseMakesItNewAgain() {
        val ex = listOf(e(1, 400000, dec1), e(1, 600000, dec1 + day))
        val paid = s(1, 2, 1, 500000, dec1 + 2 * day)
        val now = dec1 + 4 * day
        val t = Stories.trips(data(ex, listOf(paid)), now, zone = ist).single()
        assertTrue(t.settled)
        assertTrue(Stories.trips(data(ex, listOf(paid)), now, seen = setOf(t.key), zone = ist).isEmpty())
        // Unsettled trips stay even when seen
        assertEquals(1, Stories.trips(data(ex), now, seen = setOf(t.key), zone = ist).size)
        val more = ex + e(1, 100000, dec1 + 2 * day)
        val again = Stories.trips(data(more), dec1 + 5 * day, seen = setOf(t.key), zone = ist).single()
        assertFalse(again.key == t.key)
    }

    @Test fun onlyTripsWithTwoDaysOfSpendingAreWrapped() {
        assertTrue(Stories.trips(data(listOf(e(1, 400000, dec1))), dec1 + 3 * day, zone = ist).isEmpty())
        assertTrue("not a trip", Stories.trips(data(listOf(e(2, 400000, dec1), e(2, 1000, dec1 + day))), dec1 + 4 * day, zone = ist).isEmpty())
    }

    @Test fun tripDatesDecideWhenTheWrapShows() {
        val dated = trip.copy(tripStart = dec1, tripEnd = dec1 + 5 * day)
        val ex = listOf(e(1, 400000, dec1), e(1, 600000, dec1 + day))
        val d = AppData(listOf(dated, flat), members, ex.map { it.first }, ex.flatMap { it.second })
        assertTrue("last day not done yet", Stories.trips(d, dec1 + 5 * day + hour, zone = ist).isEmpty())
        val t = Stories.trips(d, dec1 + 6 * day + hour, zone = ist).single()
        assertEquals(dec1 + 6 * day, t.at)
        assertTrue(TripHints.tripOver(ex.map { it.first }, dec1 + 6 * day, endsAt = dec1 + 5 * day))
        assertFalse(TripHints.tripOver(ex.map { it.first }, dec1 + 3 * day, endsAt = dec1 + 5 * day))
    }

    @Test fun paymentsKeepHowTheyWerePaid() {
        val pays = listOf(s(1, 2, 1, 1000, dec1 + day).copy(method = "upi"), s(1, 2, 1, 1000, dec1 + 2 * day).copy(method = "cash"))
        val st = Stories.settled(data(emptyList(), pays), dec1 + 5 * day, ist)!!
        assertEquals(listOf("cash", "upi"), st.payments.map { it.method })
    }

    // ---------------------------------------------------------------- Settled

    @Test fun settledNeedsTwoOfMyPaymentsThisMonth() {
        val now = dec1 + 18 * day
        val one = listOf(s(1, 2, 1, 120000, dec1 + day), s(1, 2, 1, 999, nov1 + day))
        assertNull(Stories.settled(data(emptyList(), one), now, ist))
        val two = one + s(2, 3, 4, 80000, dec1 + 3 * day)
        val st = Stories.settled(data(emptyList(), two), now, ist)
        assertNotNull(st)
        assertEquals(2, st!!.payments.size)
        assertEquals(200000L, st.total)
        assertEquals(dec1 + 3 * day, st.at)
    }

    @Test fun fastestIsTheQuickestPaymentAfterAnExpense() {
        val ex = listOf(e(1, 400000, dec1 + day), e(2, 300000, dec1 + 2 * day))
        val pays = listOf(s(1, 2, 1, 200000, dec1 + day + 2 * hour), s(2, 4, 3, 150000, dec1 + 4 * day))
        val st = Stories.settled(data(ex, pays), dec1 + 10 * day, ist)!!
        assertEquals(2L, st.fastest!!.hours)
        assertEquals(2L, st.fastest!!.from)
    }

    @Test fun aNewPaymentChangesTheKey() {
        val pays = listOf(s(1, 2, 1, 1000, dec1 + day), s(1, 2, 1, 1000, dec1 + 2 * day))
        val a = Stories.settled(data(emptyList(), pays), dec1 + 5 * day, ist)!!
        val b = Stories.settled(data(emptyList(), pays + s(1, 1, 2, 500, dec1 + 3 * day)), dec1 + 5 * day, ist)!!
        assertFalse(a.key == b.key)
    }

    // ---------------------------------------------------------------- Month

    @Test fun monthShowsFromTheSeventhAgainstTheSameDaysLastMonth() {
        val ex = listOf(
            e(2, 400000, dec1 + 2 * day, "groceries"), e(2, 200000, dec1 + 10 * day, "cabs_rideshare"),
            e(2, 600000, nov1 + 5 * day), e(2, 900000, nov1 + 25 * day),
        )
        val m = Stories.month(data(ex), dec1 + 18 * day, ist)!!
        assertTrue(m.running)
        assertEquals(300000L, m.share)
        assertEquals("only 1–19 Nov", 300000L, m.before)
        assertEquals(listOf(200000L, 100000L, 0L, 0L), m.weeks)
        assertEquals(2, m.top.size)
        assertEquals(dec1, m.month)
    }

    @Test fun beforeTheSeventhItRecapsLastMonth() {
        val ex = listOf(e(2, 600000, nov1 + 5 * day), e(2, 900000, nov1 + 29 * day + 12 * hour), e(2, 50000, dec1 + day))
        val m = Stories.month(data(ex), dec1 + 3 * day, ist)!!
        assertFalse(m.running)
        assertEquals(nov1, m.month)
        assertEquals(750000L, m.share)
        assertEquals(450000L, m.weeks[3])
    }

    @Test fun noSpendingNoMonth() {
        assertNull(Stories.month(data(emptyList()), dec1 + 10 * day, ist))
    }

    // ---------------------------------------------------------------- Row

    @Test fun rowPutsUnseenFirstAndKeepsThree() {
        val ex = listOf(e(1, 400000, dec1 + 5 * day), e(1, 600000, dec1 + 6 * day), e(2, 100000, dec1 + day))
        val pays = listOf(s(2, 4, 3, 50000, dec1 + 2 * day), s(2, 4, 3, 50000, dec1 + 3 * day))
        val now = dec1 + 9 * day
        val all = Stories.build(data(ex, pays), now, zone = ist)
        assertEquals(3, all.size)
        assertTrue(all[0] is Stories.Trip)
        val seenTrip = Stories.build(data(ex, pays), now, seen = setOf(all[0].key), zone = ist)
        assertTrue(seenTrip.last() is Stories.Trip)
    }
}
