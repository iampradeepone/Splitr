package app.splitr.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ReportTest {
    @Test fun percentagesAddUpToAHundred() {
        val p = wholePercents(listOf(15_146_750, 3_721_900, 2_900_240, 218_400))
        assertEquals(listOf(69, 17, 13, 1), p)
        assertEquals(listOf(34, 33, 33), wholePercents(listOf(100, 100, 100)))
        assertEquals(listOf(100), wholePercents(listOf(5)))
    }

    @Test fun percentagesOfNothingAreZero() {
        assertEquals(emptyList<Int>(), wholePercents(emptyList()))
        assertEquals(listOf(0, 0), wholePercents(listOf(0, 0)))
    }
}
