package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RecurringTest {
    private val zone = TimeZone.getTimeZone("Asia/Kolkata")
    private fun at(y: Int, m: Int, d: Int, h: Int = 10, min: Int = 0): Long =
        Calendar.getInstance(zone).apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis

    @Test fun monthlyOnTheFirst() {
        val anchor = at(2027, 1, 1)
        assertEquals(at(2027, 2, 1), Recurring.nextAfter(RepeatSpec.MONTH, 1, anchor, anchor, zone))
    }

    @Test fun theThirtyFirstFallsOnTheLastDay() {
        val anchor = at(2027, 1, 31)
        val feb = Recurring.nextAfter(RepeatSpec.MONTH, 31, anchor, anchor, zone)
        assertEquals(at(2027, 2, 28), feb)
        assertEquals(at(2027, 3, 31), Recurring.nextAfter(RepeatSpec.MONTH, 31, anchor, feb, zone))
        assertEquals(at(2028, 2, 29), Recurring.nextAfter(RepeatSpec.MONTH, 0, anchor, at(2028, 1, 31, 12), zone))
    }

    @Test fun laterTheSameMonthStillCounts() {
        // Set up on the 18th to repeat on the 25th: the first copy is the 25th of this month
        assertEquals(at(2026, 12, 25), Recurring.nextAfter(RepeatSpec.MONTH, 25, at(2026, 12, 18), at(2026, 12, 18), zone))
    }

    @Test fun weeklyKeepsTheWeekday() {
        val thu = at(2026, 12, 17)
        assertEquals(at(2026, 12, 24), Recurring.nextAfter(RepeatSpec.WEEK, 0, thu, thu, zone))
        assertEquals(at(2026, 12, 31), Recurring.nextAfter(RepeatSpec.WEEK, 0, thu, at(2026, 12, 24, 11), zone))
    }

    @Test fun yearlyOnLeapDay() {
        val anchor = at(2028, 2, 29)
        assertEquals(at(2029, 2, 28), Recurring.nextAfter(RepeatSpec.YEAR, 0, anchor, anchor, zone))
    }

    @Test fun copiesHaveOneIdPerDay() {
        val a = Recurring.copyUuid("r1", at(2027, 2, 1, 9), zone)
        assertEquals(a, Recurring.copyUuid("r1", at(2027, 2, 1, 22), zone))
        assertNotEquals(a, Recurring.copyUuid("r1", at(2027, 3, 1), zone))
        assertNotEquals(a, Recurring.copyUuid("r2", at(2027, 2, 1), zone))
    }

    @Test fun tagRoundTrips() {
        val e = ExpenseEntity(groupId = 1, title = "Rent", amount = 1, paidBy = 1, category = "", splitMode = "equal", splitMeta = Recurring.tag("", "r1"))
        assertEquals("r1", Recurring.ruleOf(e))
        assertEquals("", Recurring.untag(e.splitMeta))
        assertNull(Recurring.ruleOf(e.copy(splitMeta = "")))
    }

    @Test fun finishesAfterNTimesOrADate() {
        val r = RecurringEntity(groupId = 1, title = "x", amount = 1, paidBy = "a", category = "", splitMode = "equal", shares = "{}",
            freq = RepeatSpec.MONTH, day = 1, anchor = at(2027, 1, 1), nextAt = at(2027, 2, 1), endAfter = 3, made = 2)
        assertFalse(Recurring.finished(r))
        assertTrue(Recurring.finished(r.copy(made = 3)))
        assertTrue(Recurring.finished(r.copy(endAfter = 0, endAt = at(2027, 1, 20))))
    }
}
