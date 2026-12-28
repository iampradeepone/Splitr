package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class TripHintsTest {
    private val ist = TimeZone.getTimeZone("Asia/Kolkata")
    private val day = TripHints.DAY_MS

    /** 24 Nov 2026, 09:00 IST. */
    private val t0 = 1795491000000L

    private fun e(title: String, amount: Long, at: Long, category: String = "general", deleted: Boolean = false) =
        ExpenseEntity(groupId = 1, title = title, amount = amount, paidBy = 1, category = category, splitMode = "equal", createdAt = at, deleted = deleted)

    private fun m(id: Long, name: String, upi: String = "", me: Boolean = false) =
        MemberEntity(id = id, groupId = 1, name = name, colorIndex = 0, isMe = me, upi = upi)

    // ---------------------------------------------------------------- Tolls

    @Test fun tollsHintNeedsATripWithTwoFillUpsAndNoTolls() {
        val fuel = listOf(e("Diesel", 500000, t0, "fuel"), e("Fuel", 400000, t0 + day, "fuel"))
        assertTrue(TripHints.missingTolls(fuel, isTrip = true))
        assertFalse("not a trip", TripHints.missingTolls(fuel, isTrip = false))
        assertFalse("one fill-up", TripHints.missingTolls(fuel.take(1), isTrip = true))
        assertFalse("tolls entered", TripHints.missingTolls(fuel + e("Tolls", 120000, t0, "parking_tolls"), isTrip = true))
        assertTrue("a deleted toll doesn't count", TripHints.missingTolls(fuel + e("Tolls", 120000, t0, "parking_tolls", deleted = true), isTrip = true))
    }

    // ---------------------------------------------------------------- Settle nudge

    @Test fun settleNudgeAfterTwoQuietDays() {
        val ex = listOf(e("Dinner", 100000, t0))
        assertNull(TripHints.settleNudgeDays(ex, emptyList(), hasOpenBalances = true, now = t0 + day))
        assertEquals(2, TripHints.settleNudgeDays(ex, emptyList(), hasOpenBalances = true, now = t0 + 2 * day))
        assertEquals(9, TripHints.settleNudgeDays(ex, emptyList(), hasOpenBalances = true, now = t0 + 9 * day + 5))
        assertNull("settled", TripHints.settleNudgeDays(ex, emptyList(), hasOpenBalances = false, now = t0 + 9 * day))
        assertNull("no expenses", TripHints.settleNudgeDays(emptyList(), emptyList(), hasOpenBalances = true, now = t0 + 9 * day))
    }

    @Test fun aRecentPaymentRestartsTheClock() {
        val ex = listOf(e("Dinner", 100000, t0))
        val paid = listOf(SettlementEntity(groupId = 1, fromMember = 2, toMember = 1, amount = 1000, createdAt = t0 + 8 * day))
        assertNull(TripHints.settleNudgeDays(ex, paid, hasOpenBalances = true, now = t0 + 9 * day))
        val undone = listOf(paid[0].copy(deleted = true))
        assertEquals(9, TripHints.settleNudgeDays(ex, undone, hasOpenBalances = true, now = t0 + 9 * day))
    }

    // ---------------------------------------------------------------- UPI

    @Test fun owedWithoutUpiSkipsMePayersAndThoseWithAnId() {
        val members = listOf(m(1, "Me", me = true), m(2, "Harish"), m(3, "Tara", upi = "p@okhdfcbank"), m(4, "Suraj"), m(5, "Ravi"))
        val net = mapOf(1L to 5000L, 2L to 2_019_900L, 3L to 87_100L, 4L to -915_600L, 5L to 300L)
        assertEquals(listOf("Harish", "Ravi"), TripHints.owedWithoutUpi(net, members).map { it.name })
    }

    // ---------------------------------------------------------------- Days

    @Test fun daysKeepTheCalendarIncludingQuietDays() {
        val ex = listOf(
            e("Breakfast", 10000, t0), e("Diesel", 500000, t0 + 3_600_000),
            e("Lunch", 20000, t0 + 2 * day), // nothing on the second day
            e("Old", 999, t0 + day, deleted = true),
        )
        val days = TripHints.days(ex, ist)
        assertEquals(listOf(1, 2, 3), days.map { it.index })
        assertEquals(listOf(510000L, 0L, 20000L), days.map { it.total })
        assertEquals(listOf(2, 0, 1), days.map { it.count })
        assertEquals(TripHints.startOfDay(t0, ist), days[0].start)
    }

    @Test fun daysSplitAtLocalMidnight() {
        val midnight = TripHints.startOfDay(t0, ist) + day
        val days = TripHints.days(listOf(e("Late", 100, midnight - 1), e("Early", 200, midnight)), ist)
        assertEquals(listOf(100L, 200L), days.map { it.total })
    }

    @Test fun perPersonPerDay() {
        assertEquals(386_680L, TripHints.perPersonPerDay(7_733_600, 4, 5))
        assertEquals(0L, TripHints.perPersonPerDay(100, 0, 5))
        assertEquals(0L, TripHints.perPersonPerDay(100, 4, 0))
    }

    // ---------------------------------------------------------------- Recent titles

    @Test fun recentTitlesAreRepeatsMostUsedFirst() {
        val ex = listOf(
            e("Tea", 4000, t0, "coffee_bakery"), e("tea ", 6000, t0 + 1, "coffee_bakery"), e("Tea", 3000, t0 + 2, "coffee_bakery"),
            e("Diesel", 500000, t0 + 3, "fuel"), e("Diesel", 400000, t0 + 4, "fuel"),
            e("Dinner", 100000, t0 + 5, "dining_out"),
            e("Ghost", 1, t0 + 6, deleted = true), e("Ghost", 1, t0 + 7, deleted = true),
        )
        val r = TripHints.recentTitles(ex)
        assertEquals(listOf("Tea", "Diesel"), r.map { it.title })
        assertEquals(listOf(3, 2), r.map { it.count })
        assertEquals("fuel", r[1].category)
    }

    @Test fun recentTitlesLookOnlyAtTheLatestWindow() {
        val old = (0 until 3).map { e("Taxi", 100, t0 + it) }
        val new = (0 until 40).map { e("Item $it", 100, t0 + 100 + it) }
        assertTrue(TripHints.recentTitles(old + new, window = 40).isEmpty())
    }

    // ---------------------------------------------------------------- Trip groups and new categories

    @Test fun tripPresetsAreTrips() {
        val road = GroupEntity(name = "Ujjain & Omkareshwar", icon = "road_trip")
        val flat = GroupEntity(name = "Flat 402", icon = "flatmates")
        assertTrue(GroupPresets.isTrip(road))
        assertFalse(GroupPresets.isTrip(flat))
    }

    @Test fun roadTripTitlesFindTheirCategories() {
        val cases = mapOf(
            "Mahakaleshwar darshan" to "temples_offerings",
            "Prasad" to "temples_offerings",
            "Aarti tickets" to "temples_offerings",
            "Pooja items" to "temples_offerings",
            "Wheel alignment" to "vehicle_service",
            "Tyre puncture" to "vehicle_service",
            "Traffic penalty" to "parking_tolls",
            "Poha & jilebi" to "snacks",
            "Pakoda" to "snacks",
            "VR experience" to "games_bowling",
            "Diesel" to "fuel",
            "Tea" to "coffee_bakery",
        )
        cases.forEach { (title, want) -> assertEquals(title, want, CategoryGuess.of(title)) }
        // A place in the title must not turn a meal into a temple visit
        assertEquals(CategoryGuess.of("Lunch"), CategoryGuess.of("Lunch - Omkareshwar"))
        assertEquals(CategoryGuess.of("Breakfast"), CategoryGuess.of("Breakfast - Ilkal"))
    }

    @Test fun everyNewCategoryHasAnIconMapping() {
        listOf("temples_offerings", "vehicle_service").forEach { assertTrue(it, Categories.sub(it) != null) }
    }

    // ---------------------------------------------------------------- Wrap-up

    @Test fun wrapNeedsTwoDaysAndFindsTheHighlights() {
        val one = listOf(e("Diesel", 500000, t0, "fuel"))
        assertNull(TripHints.wrap(one, 4, { mapOf(it.paidBy to it.amount) }, ist))
        val ex = listOf(
            e("Diesel", 500000, t0, "fuel"), e("Lunch", 80000, t0 + 3_600_000, "dining_out"),
            e("Hotel", 300000, t0 + day, "hotels_stays").copy(paidBy = 2),
        )
        val w = TripHints.wrap(ex, 4, { mapOf(it.paidBy to it.amount) }, ist)!!
        assertEquals(880000L, w.total)
        assertEquals(2, w.days)
        assertEquals("fuel", w.topCategory)
        assertEquals(1L, w.topPayer)
        assertEquals(580000L, w.topPayerPaid)
        assertEquals(1, w.biggestDay?.index)
        assertEquals(110000L, w.perPersonPerDay)
    }

    @Test fun tripIsOverAfterTwoQuietDays() {
        val ex = listOf(e("Dinner", 100, t0))
        assertFalse(TripHints.tripOver(ex, t0 + day))
        assertTrue(TripHints.tripOver(ex, t0 + 2 * day))
    }

    // ---------------------------------------------------------------- A trip with its own dates

    @Test fun datedTripCountsItsOwnDays() {
        val start = TripHints.startOfDay(t0, ist) + 6 * day
        val end = start + 6 * day
        val ex = listOf(
            e("Flights", 2150000, t0), // booked six days before
            e("Villa", 1800000, start + 3_600_000), e("Cab", 180000, start + 5 * day),
        )
        // A saved end can carry a time of day; it's still that one day
        val days = TripHints.days(ex, ist, start, end + 23 * 3_600_000)
        assertEquals(7, days.size)
        assertEquals(start, days.first().start)
        assertEquals(1, days.first().index)
        assertEquals(1980000L, days.sumOf { it.total }) // the flights aren't on any day of the trip
        val w = TripHints.wrap(ex, 5, { mapOf(it.paidBy to it.amount) }, ist, start, end)!!
        assertEquals(7, w.days)
        assertEquals(4130000L, w.total) // but they are part of what it cost
        assertEquals(1, w.biggestDay?.index)
    }

    @Test fun datesTheWrongWayRoundAreIgnored() {
        val ex = listOf(e("A", 100, t0), e("B", 100, t0 + day))
        assertEquals(2, TripHints.days(ex, ist, t0 + 9 * day, t0).size)
    }

    @Test fun dayOfCountsWithinTheTripOnly() {
        val end = t0 + 4 * day
        assertEquals(1 to 5, TripHints.dayOf(t0, end, t0, ist))
        assertEquals("late on day 2", 2 to 5, TripHints.dayOf(t0, end, t0 + day + 14 * 3_600_000L, ist))
        assertEquals("the last evening", 5 to 5, TripHints.dayOf(t0, end, end + 14 * 3_600_000L, ist))
        assertNull("the day before", TripHints.dayOf(t0, end, t0 - day, ist))
        assertNull("the day after", TripHints.dayOf(t0, end, end + day, ist))
        assertNull("no dates", TripHints.dayOf(0L, 0L, t0, ist))
    }
}
