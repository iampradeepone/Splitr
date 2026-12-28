package app.splitr.data

import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repeating expenses (v1.31) on an in-memory database. */
class RepeatingRepoTest {
    private val day = 24L * 60 * 60 * 1000

    private class Setup(val dao: FakeDao, val repo: Repository, val group: Long, val ids: List<Long>)

    private fun flat(): Setup = runBlocking {
        val dao = FakeDao()
        val repo = Repository(dao)
        val g = repo.createGroup("Flat 4B", "home", "Tara", 0, listOf("Kavya", "Arjun"))
        Setup(dao, repo, g, dao.membersOf(g).map { it.id })
    }

    private fun rent(s: Setup, at: Long) = ExpenseEntity(groupId = s.group, title = "rent", amount = 3_600_000, paidBy = s.ids[0],
        category = "rent", splitMode = "equal", createdAt = at)

    private fun live(s: Setup) = s.dao.expenseRows.values.filter { !it.deleted }

    @Test fun missedMonthsAreAllAddedOnceEachWithTheirOwnDate() = runBlocking {
        val s = flat()
        val now = System.currentTimeMillis()
        val start = now - 75 * day
        s.repo.addRepeating(rent(s, start), s.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.MONTH, day = 0))
        val added = s.repo.runRecurring(now)
        assertTrue(added.size in 2..3)
        assertEquals(added.size + 1, live(s).size)
        assertEquals(added.size, added.map { it.expense.createdAt }.distinct().size)
        added.forEach { assertTrue(it.expense.createdAt <= now) }
        // Running again (or a second phone's sync) adds nothing more
        assertTrue(s.repo.runRecurring(now).isEmpty())
        // Every copy carries the same split and is tagged as a repeat
        live(s).forEach { e ->
            assertEquals(listOf(1_200_000L, 1_200_000L, 1_200_000L), s.dao.sharesOf(e.id).map { it.amount })
            assertTrue(Recurring.ruleOf(e) != null)
        }
    }

    @Test fun undoDeletesTheCopyAndItNeverComesBack() = runBlocking {
        val s = flat()
        val now = System.currentTimeMillis()
        s.repo.addRepeating(rent(s, now - 35 * day), s.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.MONTH, day = 0))
        val added = s.repo.runRecurring(now)
        assertTrue(added.isNotEmpty())
        s.repo.undo(UndoAction.DeleteCopies(added.map { it.expense.id }, ""))
        assertEquals(1, live(s).size)
        // Pretend the rule never moved on: the same day's copy is still not added again
        val rule = s.dao.recurringRows.values.first()
        s.dao.updateRecurring(rule.copy(nextAt = added.first().expense.createdAt, made = 1))
        assertTrue(s.repo.runRecurring(now).isEmpty())
    }

    @Test fun stopsAfterNTimes() = runBlocking {
        val s = flat()
        val now = System.currentTimeMillis()
        s.repo.addRepeating(rent(s, now - 30 * 7 * day), s.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.WEEK, endAfter = 3))
        s.repo.runRecurring(now)
        assertEquals(3, live(s).size)
        assertTrue(s.dao.recurringRows.values.first().deleted)
    }

    @Test fun pausedSkippedAndStoppedRulesAddNothing() = runBlocking {
        val s = flat()
        val now = System.currentTimeMillis()
        s.repo.addRepeating(rent(s, now - 10 * day), s.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.WEEK))
        val id = s.dao.recurringRows.keys.first()
        s.repo.setPaused(id, true)
        assertTrue(s.repo.runRecurring(now).isEmpty())
        s.repo.setPaused(id, false)
        // Resuming carries on from the next time; what fell due while paused isn't added
        assertTrue(s.dao.recurringRows.getValue(id).nextAt > now)
        val before = s.dao.recurringRows.getValue(id).nextAt
        s.repo.skipNext(id)
        assertTrue(kotlin.math.abs(s.dao.recurringRows.getValue(id).nextAt - (before + 7 * day)) <= 2 * 60 * 60 * 1000L)
        s.repo.stopRepeating(id)
        assertTrue(s.repo.runRecurring(now + 60 * day).isEmpty())
    }

    @Test fun removingSomeoneInTheSplitPausesIt() = runBlocking {
        val s = flat()
        val now = System.currentTimeMillis()
        // Arjun is in the rule's split but owes nothing yet: the first copy is settled between the others
        s.repo.addRepeating(rent(s, now - 3 * day).copy(paidBy = s.ids[0]), listOf(s.ids[0] to 1_800_000L, s.ids[1] to 1_800_000L), RepeatSpec(RepeatSpec.WEEK))
        val rule = s.dao.recurringRows.values.first()
        val arjun = s.dao.memberById(s.ids[2])!!
        s.dao.updateRecurring(rule.copy(shares = JSONObject(rule.shares).put(arjun.uuid, 1L).toString()))
        s.repo.removeMember(s.group, arjun.id)
        assertTrue(s.dao.recurringRows.values.first().paused)
    }

    @Test fun backupKeepsTheRules() = runBlocking {
        val s = flat()
        s.repo.addRepeating(rent(s, System.currentTimeMillis()), s.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.MONTH, day = 1, endAfter = 12))
        val json = s.repo.backupJson(JSONObject())
        val dao2 = FakeDao(); val repo2 = Repository(dao2); repo2.restoreBackup(json)
        val r = dao2.recurringRows.values.single()
        assertEquals(12, r.endAfter); assertEquals(1, r.day); assertTrue(r.mine); assertFalse(r.deleted)
    }

    @Test fun aRuleFromAnotherPhoneIsShownButNeverRunHere() = runBlocking {
        val a = flat()
        val now = System.currentTimeMillis()
        a.repo.addRepeating(rent(a, now - 40 * day), a.ids.map { it to 1_200_000L }, RepeatSpec(RepeatSpec.MONTH, day = 0))
        val bDao = FakeDao(); val b = Repository(bDao)
        val root = JSONObject(a.repo.exportGroup(a.dao.snapshot(), a.group))
        b.mergeGroup(root, null)
        assertFalse(bDao.recurringRows.values.single().mine)
        assertTrue(b.runRecurring(now).isEmpty())
    }
}
