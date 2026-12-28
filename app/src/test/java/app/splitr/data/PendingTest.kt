package app.splitr.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingTest {
    @Test fun whoOwesYouAndWhomYouOwe() {
        // Me (1) paid 900 for three; Ravi (2) and Anu (3) owe me 300 each
        val d = Builder().member(1, "Me", me = true).member(2, "Ravi").member(3, "Anu").apply { equal(900, 1, listOf(1, 2, 3)) }.build()
        val (inn, out) = d.pending()
        assertEquals(listOf("Anu", "Ravi").sorted(), inn.map { it.name }.sorted())
        assertEquals(listOf(300L, 300L), inn.map { it.amount })
        assertTrue(out.isEmpty())
    }

    @Test fun youOweWhenSomeoneElsePaid() {
        val d = Builder().member(1, "Me", me = true).member(2, "Ravi").apply { equal(1000, 2, listOf(1, 2)) }.build()
        val (inn, out) = d.pending()
        assertTrue(inn.isEmpty())
        assertEquals(listOf(AppData.Pending("Ravi", 500)), out)
    }

    @Test fun settledGroupsHaveNothingPending() {
        val d = Builder().member(1, "Me", me = true).member(2, "Ravi").apply { equal(1000, 2, listOf(1, 2)) }.settle(1, 2, 500).build()
        val (inn, out) = d.pending()
        assertTrue(inn.isEmpty() && out.isEmpty())
    }
}
