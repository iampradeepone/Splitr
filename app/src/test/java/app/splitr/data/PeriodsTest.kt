package app.splitr.data

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodsTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = LocalDateTime.of(y, m, d, h, 0).atZone(zone).toInstant().toEpochMilli()
    private fun spent(vararg at: Long) = at.mapIndexed { i, t ->
        ExpenseEntity(id = i + 1L, groupId = 1, title = "E", amount = 100, paidBy = 1, category = "general", splitMode = "equal", createdAt = t, uuid = "e$i")
    }
    private val now = at(2027, 1, 2)

    @Test fun monthsCountBackAcrossTheYear() {
        assertEquals(0, Periods.stepsBack(Periods.MONTH, at(2027, 1, 1, 0), now, zone))
        assertEquals(1, Periods.stepsBack(Periods.MONTH, at(2026, 12, 31, 23), now, zone))
        assertEquals(13, Periods.stepsBack(Periods.MONTH, at(2025, 12, 5), now, zone))
        assertEquals(-1, Periods.stepsBack(Periods.MONTH, at(2027, 2, 1), now, zone))
    }

    @Test fun weeksAreSevenDaysEndingToday() {
        assertEquals(0, Periods.stepsBack(Periods.WEEK, at(2026, 12, 27, 0), now, zone))
        assertEquals(1, Periods.stepsBack(Periods.WEEK, at(2026, 12, 26, 23), now, zone))
        assertEquals(-1, Periods.stepsBack(Periods.WEEK, at(2027, 1, 3, 0), now, zone))
    }

    @Test fun quartersAreThreeCalendarMonths() {
        assertEquals(0, Periods.stepsBack(Periods.QUARTER, at(2026, 11, 1), now, zone))
        assertEquals(1, Periods.stepsBack(Periods.QUARTER, at(2026, 10, 31), now, zone))
        assertEquals(-1, Periods.stepsBack(Periods.QUARTER, at(2027, 2, 1), now, zone))
    }

    @Test fun opensOnTheLatestPeriodWithSpending() {
        val trip = spent(at(2026, 8, 3), at(2026, 9, 9))
        assertEquals(4, Periods.latestWithSpending(Periods.MONTH, trip, now, zone))
        assertEquals(5, Periods.oldest(Periods.MONTH, trip, now, zone))
        // A new expense this month brings it back; one dated ahead doesn't count
        assertEquals(0, Periods.latestWithSpending(Periods.MONTH, trip + spent(now), now, zone))
        assertEquals(4, Periods.latestWithSpending(Periods.MONTH, trip + spent(at(2027, 3, 1)), now, zone))
        assertEquals(0, Periods.latestWithSpending(Periods.MONTH, emptyList(), now, zone))
    }
}
