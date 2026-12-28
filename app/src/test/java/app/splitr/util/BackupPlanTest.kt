package app.splitr.util

import app.splitr.data.BackupSummary
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class BackupPlanTest {
    private val ist = TimeZone.getTimeZone("Asia/Kolkata")

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0): Long = Calendar.getInstance(ist).apply {
        clear(); set(y, m - 1, d, h, min)
    }.timeInMillis

    @Test fun namesSayWhoMadeThemAndWhen() {
        val t = at(2026, 12, 19, 2, 14)
        assertEquals("Splitr-auto-2026-12-19-0214.splitr", BackupPlan.name(BackupPlan.Kind.Auto, t, ist))
        assertEquals("Splitr-now-2026-12-19-0214.splitr", BackupPlan.name(BackupPlan.Kind.Now, t, ist))
        assertEquals("Splitr-before-restoring-2026-12-19-0214.splitr", BackupPlan.name(BackupPlan.Kind.Before, t, ist))
        listOf(BackupPlan.Kind.Auto, BackupPlan.Kind.Now, BackupPlan.Kind.Before).forEach { k ->
            assertEquals(k to t, BackupPlan.parse(BackupPlan.name(k, t, ist), ist))
        }
    }

    @Test fun otherFilesHaveNoKindOrTime() {
        assertEquals(BackupPlan.Kind.Other to null, BackupPlan.parse("Splitr-backup-2026-12-01.splitr", ist))
        // A name the phone changed ("(1)") still reads
        val (kind, time) = BackupPlan.parse("Splitr-auto-2026-12-19-0214 (1).splitr", ist)
        assertEquals(BackupPlan.Kind.Auto, kind)
        assertEquals(at(2026, 12, 19, 2, 14), time)
        // A broken stamp gives no time, not a crash
        assertNull(BackupPlan.parse("Splitr-auto-garbage.splitr", ist).second)
        assertTrue(BackupPlan.isBackupName("x.SPLITR"))
        assertFalse(BackupPlan.isBackupName("photo.jpg"))
    }

    @Test fun keepsTheNewestAutomaticCopiesOnly() {
        val autos = (10..16).map { BackupPlan.name(BackupPlan.Kind.Auto, at(2026, 12, it, 2), ist) }
        val mine = BackupPlan.name(BackupPlan.Kind.Now, at(2026, 12, 1, 9), ist)
        val before = BackupPlan.name(BackupPlan.Kind.Before, at(2026, 12, 2, 9), ist)
        val pinned = autos[0]
        val gone = BackupPlan.toDelete(autos + mine + before + "old-backup.splitr", keep = 4, pinned = setOf(pinned))
        // 7 automatic, 1 pinned: 6 count, keep 4, so the two oldest unpinned go, oldest first
        assertEquals(listOf(autos[1], autos[2]), gone)
        assertTrue(BackupPlan.toDelete(autos.take(3), keep = 4, pinned = emptySet()).isEmpty())
        // Keep is never below one
        assertEquals(autos.dropLast(1), BackupPlan.toDelete(autos, keep = 0, pinned = emptySet()))
    }

    @Test fun nextNightIsTonightOrTomorrow() {
        assertEquals(4 * 60 * 60 * 1000L, BackupPlan.delayToNext(at(2026, 12, 19, 22), 2, ist))
        assertEquals(60 * 60 * 1000L, BackupPlan.delayToNext(at(2026, 12, 19, 1), 2, ist))
        // Exactly 2 am: the next one is tomorrow
        assertEquals(24 * 60 * 60 * 1000L, BackupPlan.delayToNext(at(2026, 12, 19, 2), 2, ist))
        assertTrue(BackupPlan.ranAtNight(at(2026, 12, 19, 2, 14), ist))
        assertFalse(BackupPlan.ranAtNight(at(2026, 12, 19, 7, 10), ist))
    }

    @Test fun aRunBelongsToTheMostRecentTwoAm() {
        // 2:20 am and 9 am both belong to that morning's night
        assertEquals(at(2026, 12, 21, 2), BackupPlan.lastNight(at(2026, 12, 21, 2, 20), 2, ist))
        assertEquals(at(2026, 12, 21, 2), BackupPlan.lastNight(at(2026, 12, 21, 9), 2, ist))
        // 11 pm and 1:59 am still belong to the night before
        assertEquals(at(2026, 12, 20, 2), BackupPlan.lastNight(at(2026, 12, 20, 23), 2, ist))
        assertEquals(at(2026, 12, 20, 2), BackupPlan.lastNight(at(2026, 12, 21, 1, 59), 2, ist))
        // Exactly 2 am starts the new night, and the next one is due a day later: no drift
        assertEquals(at(2026, 12, 21, 2), BackupPlan.lastNight(at(2026, 12, 21, 2), 2, ist))
        val late = at(2026, 12, 21, 9, 30)
        assertEquals(at(2026, 12, 22, 2), late + BackupPlan.delayToNext(late, 2, ist))
    }

    @Test fun fingerprintIgnoresWhenTheBackupWasMade() {
        val a = JSONObject().put("app", "splitr-backup").put("createdAt", 1L).put("groups", JSONArray().put(JSONObject().put("id", 1))).toString()
        val b = JSONObject(a).put("createdAt", 2L).toString()
        val c = JSONObject(a).put("groups", JSONArray()).toString()
        assertEquals(BackupPlan.fingerprint(a), BackupPlan.fingerprint(b))
        assertNotEquals(BackupPlan.fingerprint(a), BackupPlan.fingerprint(c))
    }

    @Test fun summaryCountsLiveRowsAndWhatARestoreLoses() {
        fun backup(expenses: List<String>, payments: List<String>) = JSONObject()
            .put("app", "splitr-backup").put("createdAt", 5L)
            .put("groups", JSONArray().put(JSONObject().put("id", 1)).put(JSONObject().put("id", 2).put("deleted", true)))
            .put("expenses", JSONArray().apply {
                expenses.forEach { put(JSONObject().put("uuid", it).put("groupId", 1)) }
                put(JSONObject().put("uuid", "gone").put("groupId", 1).put("deleted", true))
                put(JSONObject().put("uuid", "in-deleted-group").put("groupId", 2))
            })
            .put("settlements", JSONArray().apply { payments.forEach { put(JSONObject().put("uuid", it).put("groupId", 1)) } })
            .put("recurring", JSONArray().put(JSONObject().put("uuid", "r")))
            .toString()
        val old = BackupSummary.of(backup(listOf("e1", "e2"), listOf("p1")))
        val now = BackupSummary.of(backup(listOf("e1", "e2", "e3", "e4"), listOf("p1", "p2")))
        assertEquals(1, old.groups)
        assertEquals(2, old.expenses)
        assertEquals(1, old.repeats)
        assertEquals(1, old.payments)
        assertEquals(5L, old.createdAt)
        assertEquals(2 to 1, old.lostFrom(now))
        assertEquals(0 to 0, now.lostFrom(old))
    }
}
