package app.splitr.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Profile names, text helpers and day labels. */
class ProfileTest {
    @Test fun firstNameFromFirstField() = assertEquals("Tara", Profile(name = "Tara Rao", first = " Tara ").firstName)
    @Test fun firstNameFallsBackToName() = assertEquals("Tara", Profile(name = "Tara Rao").firstName)
    @Test fun firstNameWhenNothingSet() = assertEquals("there", Profile().firstName)

    @Test fun capFirstOnlyFirstLetter() = assertEquals("Beach shack dinner", "  beach shack dinner ".capFirst())
    @Test fun capFirstLeavesTheRestAlone() = assertEquals("Ola to MG Road", "ola to MG Road".capFirst())
    @Test fun capWordsKeepsSpacing() = assertEquals("Riya  Sharma ", "riya  sharma ".capWords())

    @Test fun friendlyDayToday() = assertEquals("Today", friendlyDay(System.currentTimeMillis()))
    @Test fun friendlyDayYesterday() = assertEquals("Yesterday", friendlyDay(System.currentTimeMillis() - 24L * 3600 * 1000))
    @Test fun friendlyDayOlderYearShowsYear() {
        val c = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, -2) }
        assertTrue(friendlyDay(c.timeInMillis).contains(c.get(java.util.Calendar.YEAR).toString()))
    }

    @Test fun profileTrimmedStripsWhitespace() {
        val p = Profile(name = "  Aarav Mehta ", first = " Aarav ", last = " Mehta ", upi = " aarav@upi ").trimmed()
        assertEquals("Aarav Mehta", p.name)
        assertEquals("Aarav", p.first)
        assertEquals("Mehta", p.last)
        assertEquals("aarav@upi", p.upi)
    }

    @Test fun profileFromJsonFallsBackToNameWhenFirstIsEmptyString() {
        val p = Profile.fromJson(JSONObject().put("name", "  Aarav Mehta ").put("first", "").put("last", "").put("upi", " aarav@upi "))
        assertEquals("Aarav Mehta", p.name)
        assertEquals("Aarav", p.first)
        assertEquals("Mehta", p.last)
        assertEquals("Aarav", p.firstName)
        assertEquals("aarav@upi", p.upi)
    }
}
