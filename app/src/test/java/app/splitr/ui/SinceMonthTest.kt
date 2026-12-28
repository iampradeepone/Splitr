package app.splitr.ui

import app.splitr.ui.screens.sinceMonth
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class SinceMonthTest {
    private fun at(y: Int, m: Int, d: Int) = Calendar.getInstance().apply { clear(); set(y, m, d, 12, 0) }.timeInMillis

    @Test fun theMonthAloneThisYear() = assertEquals("October", sinceMonth(at(2026, Calendar.OCTOBER, 3), at(2026, Calendar.DECEMBER, 27), Locale.ENGLISH))
    @Test fun withItsYearAfterThat() = assertEquals("December 2026", sinceMonth(at(2026, Calendar.DECEMBER, 27), at(2027, Calendar.JANUARY, 2), Locale.ENGLISH))
}
