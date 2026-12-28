package app.splitr.data

import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Repository behaviour on an in-memory database: editing, undo, removing people, and above all
 * syncing between two phones (each test's "phone A" and "phone B" are separate repositories).
 */
class RepositoryTest {
    private class Phone(val name: String) {
        val dao = FakeDao()
        val repo = Repository(dao)
        val data get() = dao.snapshot()
        fun group(uuid: String) = runBlocking { dao.groupByUuid(uuid) }
        fun member(groupId: Long, name: String) = dao.memberRows.values.first { it.groupId == groupId && it.name == name }
        fun me(groupId: Long) = dao.memberRows.values.first { it.groupId == groupId && it.isMe }
    }

    /** Phone A makes a trip with Kabir and Meera, then adds a ₹3,000 dinner it paid, split three ways. */
    private fun tripOnA(): Pair<Phone, Long> = runBlocking {
        val a = Phone("A")
        val g = a.repo.createGroup("Goa trip", "beach_trip", "Tara", 0, listOf("Kabir", "Meera"))
        val me = a.me(g).id
        val ids = a.dao.membersOf(g).map { it.id }
        a.repo.addExpense(ExpenseEntity(groupId = g, title = "dinner", amount = 300_000, paidBy = me, category = "dining_out", splitMode = "equal"),
            ids.map { it to 100_000L })
        a to g
    }

    /** Sends A's group to B as a group file / sync would, B choosing which member they are. */
    private fun send(from: Phone, groupId: Long, to: Phone, asMember: String? = null): Long = runBlocking {
        val json = from.repo.exportGroup(from.data, groupId)
        val root = JSONObject(json)
        val meUuid = asMember?.let { n -> (0 until root.getJSONArray("members").length()).map { root.getJSONArray("members").getJSONObject(it) }.first { it.getString("name") == n }.getString("uuid") }
        to.repo.mergeGroup(root, meUuid)!!
    }

    private fun Phone.netByName(groupId: Long): Map<String, Long> {
        val d = data
        return d.netBalances(groupId).mapKeys { (id, _) -> d.fullName(id) }
    }

    // ---------------------------------------------------------------- basics

    @Test fun createGroupAddsMeAndFriends() = runBlocking {
        val (a, g) = tripOnA()
        val members = a.dao.membersOf(g)
        assertEquals(3, members.size)
        assertEquals(1, members.count { it.isMe })
        assertEquals("Goa trip", a.group(a.dao.groupById(g)!!.uuid)!!.name)
    }
    @Test fun createGroupSkipsBlankNames() = runBlocking {
        val a = Phone("A")
        val g = a.repo.createGroup("Trip", "x", "Me", 0, listOf("  ", "Kabir", ""))
        assertEquals(2, a.dao.membersOf(g).size)
    }
    @Test fun createGroupAndAddMemberIgnoreActiveDuplicates() = runBlocking {
        val a = Phone("A")
        val g = a.repo.createGroup("Trip", "x", "Tara", 0, listOf("Kabir", "kabir", "Tara", "Rahul Sharma"))
        assertEquals(listOf("Tara", "Kabir", "Rahul Sharma"), a.dao.membersOf(g).map { it.name })
        // Exact active duplicate (case-insensitive) is ignored
        a.repo.addMember(g, "kabir", 2)
        assertEquals(3, a.dao.membersOf(g).size)
        // Someone sharing only a first name with "Rahul Sharma" can still be added
        a.repo.addMember(g, "Rahul", 3)
        assertEquals(listOf("Tara", "Kabir", "Rahul Sharma", "Rahul"), a.dao.membersOf(g).map { it.name })
    }
    @Test fun addExpenseCapitalisesTitleAndDropsZeroShares() = runBlocking {
        val (a, g) = tripOnA()
        val e = a.dao.expensesOf(g).first()
        assertEquals("Dinner", e.title)
        val me = a.me(g).id
        a.repo.addExpense(ExpenseEntity(groupId = g, title = "cab", amount = 1_000, paidBy = me, category = "x", splitMode = "exact"), listOf(me to 1_000L, a.member(g, "Kabir").id to 0L))
        assertEquals(1, a.dao.sharesOf(a.dao.expensesOf(g).first { it.title == "Cab" }.id).size)
    }
    @Test fun balancesAfterOneExpense() {
        val (a, g) = tripOnA()
        assertEquals(mapOf("Tara" to 200_000L, "Kabir" to -100_000L, "Meera" to -100_000L), a.netByName(g))
    }
    @Test fun addingAnExpenseUnhidesTheGroup() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.setHidden(g, true)
        a.repo.addExpense(ExpenseEntity(groupId = g, title = "x", amount = 100, paidBy = a.me(g).id, category = "x", splitMode = "equal"), listOf(a.me(g).id to 100L))
        assertFalse(a.dao.groupById(g)!!.hidden)
    }
    @Test fun renameGroupCleansAndIgnoresBlank() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.renameGroup(g, "   ")
        assertEquals("Goa trip", a.dao.groupById(g)!!.name)
        a.repo.renameGroup(g, "  Goa   2026 ")
        assertEquals("Goa 2026", a.dao.groupById(g)!!.name)
    }

    // ---------------------------------------------------------------- edit, delete, undo

    @Test fun editThenUndoRestoresTheOriginal() = runBlocking {
        val (a, g) = tripOnA()
        val e = a.dao.expensesOf(g).first(); val before = a.dao.sharesOf(e.id).map { it.memberId to it.amount }.toSet()
        val undo = a.repo.updateExpense(e.copy(amount = 90_000), listOf(a.me(g).id to 90_000L))!!
        assertEquals(90_000L, a.dao.expenseById(e.id)!!.amount)
        a.repo.undo(undo)
        assertEquals(300_000L, a.dao.expenseById(e.id)!!.amount)
        assertEquals(before, a.dao.sharesOf(e.id).map { it.memberId to it.amount }.toSet())
    }
    @Test fun editAlwaysMovesTheTimestampForward() = runBlocking {
        val (a, g) = tripOnA()
        val e = a.dao.expensesOf(g).first()
        val future = e.copy(updatedAt = System.currentTimeMillis() + 3_600_000)   // edited on a phone whose clock runs ahead
        a.dao.updateExpenseRow(future)
        a.repo.updateExpense(future.copy(title = "Dinner 2"), listOf(a.me(g).id to 300_000L))
        assertTrue(a.dao.expenseById(e.id)!!.updatedAt > future.updatedAt)
    }
    @Test fun deleteThenUndo() = runBlocking {
        val (a, g) = tripOnA()
        val e = a.dao.expensesOf(g).first()
        val undo = a.repo.deleteExpense(e)
        assertTrue(a.data.isSettled(g))
        a.repo.undo(undo)
        assertFalse(a.data.isSettled(g))
        assertEquals(3, a.dao.sharesOf(e.id).size)
    }
    @Test fun recordPaymentThenUndo() = runBlocking {
        val (a, g) = tripOnA()
        val undo = a.repo.recordPayment(g, a.member(g, "Kabir").id, a.me(g).id, 100_000)!!
        assertEquals(0L, a.netByName(g)["Kabir"])
        a.repo.undo(undo)
        assertEquals(-100_000L, a.netByName(g)["Kabir"])
    }
    @Test fun deletePaymentThenUndo() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.recordPayment(g, a.member(g, "Kabir").id, a.me(g).id, 100_000)
        val s = a.dao.settlementsOf(g).first()
        val undo = a.repo.deleteSettlement(s)
        assertEquals(-100_000L, a.netByName(g)["Kabir"])
        a.repo.undo(undo)
        assertEquals(0L, a.netByName(g)["Kabir"])
    }

    /** A payment of nothing, or to yourself, is a mistake: it must not be stored. */
    @Test fun rejectsEmptyOrSelfPayments() = runBlocking {
        val (a, g) = tripOnA()
        val k = a.member(g, "Kabir").id
        assertNull(a.repo.recordPayment(g, k, a.me(g).id, 0))
        assertNull(a.repo.recordPayment(g, k, k, 5_000))
        assertNull(a.repo.recordPayment(g, k, a.me(g).id, -5_000))
        assertTrue(a.dao.settlementsOf(g).isEmpty())
    }

    // ---------------------------------------------------------------- people

    @Test fun removeAndAddBackIsTheSamePerson() = runBlocking {
        val (a, g) = tripOnA()
        val newcomer = run { a.repo.addMember(g, "Sana", 3); a.member(g, "Sana") }
        a.repo.removeMember(g, newcomer.id)
        assertTrue(a.dao.memberById(newcomer.id)!!.deleted)
        a.repo.addMember(g, "sana", 4)
        val back = a.dao.memberById(newcomer.id)!!
        assertFalse(back.deleted); assertEquals(newcomer.uuid, back.uuid)
    }
    @Test fun cannotRemoveYourself() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.removeMember(g, a.me(g).id)
        assertFalse(a.me(g).deleted)
    }
    @Test fun directSpaceIsReusedByName() = runBlocking {
        val a = Phone("A")
        val first = a.repo.directWith("Kabir", "Me", 0)
        a.repo.setHidden(first, true)
        val again = a.repo.directWith(" kabir ", "Me", 0)
        assertEquals(first, again)
        assertFalse(a.dao.groupById(first)!!.hidden)
    }
    @Test fun unusedDirectSpaceIsDroppedButUsedOneStays() = runBlocking {
        val a = Phone("A")
        val (empty, created) = a.repo.openDirect("Kabir", "Me", 0)
        assertTrue(created)
        assertFalse(a.repo.openDirect("Kabir", "Me", 0).second)
        assertTrue(a.repo.dropIfUnused(empty))
        assertNull(a.dao.groupById(empty))

        val (used, _) = a.repo.openDirect("Meera", "Me", 0)
        val ids = a.dao.membersOf(used).map { it.id }
        a.repo.addExpense(ExpenseEntity(groupId = used, title = "chai", amount = 4_000, paidBy = ids[0], category = "dining_out", splitMode = "equal"),
            ids.map { it to 2_000L })
        assertFalse(a.repo.dropIfUnused(used))
        assertNotNull(a.dao.groupById(used))
        // A real group stays even when it's empty
        val group = a.repo.createGroup("Flat", "home", "Me", 0, listOf("Kabir"))
        assertFalse(a.repo.dropIfUnused(group))
    }
    @Test fun personalSpaceIsCreatedOnce() = runBlocking {
        val a = Phone("A")
        assertEquals(a.repo.personalSpace("Me", 0), a.repo.personalSpace("Me", 0))
    }
    @Test fun myProfileUpdatesMeEverywhere() = runBlocking {
        val (a, g) = tripOnA()
        val other = a.repo.createGroup("Flat", "flatmates", "Tara", 0, listOf("Ravi"))
        a.repo.syncMyProfile("Tara Rao", 2, "tara@upi")
        listOf(g, other).forEach { assertEquals("Tara Rao", a.me(it).name); assertEquals("tara@upi", a.me(it).upi) }
    }
    @Test fun friendsUpiIsSavedButNotMine() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.setMemberUpi(a.member(g, "Kabir").id, " kabir@ybl ")
        a.repo.setMemberUpi(a.me(g).id, "hijack@upi")
        assertEquals("kabir@ybl", a.member(g, "Kabir").upi)
        assertEquals("", a.me(g).upi)
    }

    // ---------------------------------------------------------------- sync between phones

    @Test fun joiningCopiesEverything() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B")
        val gb = send(a, g, b, asMember = "Kabir")
        assertEquals(a.netByName(g), b.netByName(gb))
        assertEquals("Kabir", b.me(gb).name)
        assertEquals(1, b.dao.membersOf(gb).count { it.isMe })
    }
    @Test fun syncIsIdempotent() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        repeat(3) { send(a, g, b) }
        assertEquals(1, b.dao.expensesOf(gb).size)
        assertEquals(3, b.dao.membersOf(gb).size)
    }
    @Test fun editsTravelBothWays() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        // B adds a cab Kabir paid
        b.repo.addExpense(ExpenseEntity(groupId = gb, title = "cab", amount = 60_000, paidBy = b.me(gb).id, category = "cabs_rideshare", splitMode = "equal"),
            b.dao.membersOf(gb).map { it.id to 20_000L })
        send(b, gb, a)
        assertEquals(2, a.dao.expensesOf(g).count { !it.deleted })
        assertEquals(a.netByName(g), b.netByName(gb))
    }
    @Test fun newerEditWins() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val eb = b.dao.expensesOf(gb).first()
        b.repo.updateExpense(eb.copy(title = "Dinner at Thalassa"), b.dao.sharesOf(eb.id).map { it.memberId to it.amount })
        send(b, gb, a)
        assertEquals("Dinner at Thalassa", a.dao.expensesOf(g).first().title)
    }
    @Test fun olderCopyDoesNotOverwriteNewerEdit() = runBlocking {
        val (a, g) = tripOnA()
        val stale = JSONObject(a.repo.exportGroup(a.data, g))         // snapshot before the edit
        val e = a.dao.expensesOf(g).first()
        a.repo.updateExpense(e.copy(title = "Edited"), a.dao.sharesOf(e.id).map { it.memberId to it.amount })
        a.repo.mergeGroup(stale, null)
        assertEquals("Edited", a.dao.expenseById(e.id)!!.title)
    }
    @Test fun deletionsTravel() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        a.repo.deleteExpense(a.dao.expensesOf(g).first())
        send(a, g, b)
        assertTrue(b.data.isSettled(gb))
    }
    @Test fun paymentsTravel() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        b.repo.recordPayment(gb, b.me(gb).id, b.member(gb, "Tara").id, 100_000)
        send(b, gb, a)
        assertEquals(0L, a.netByName(g)["Kabir"])
    }
    @Test fun aClockFarInTheFutureCannotWinForever() = runBlocking {
        val (a, g) = tripOnA()
        val root = JSONObject(a.repo.exportGroup(a.data, g))
        val ex = root.getJSONArray("expenses").getJSONObject(0)
        ex.put("title", "From the future").put("updatedAt", System.currentTimeMillis() + 365L * 24 * 3600 * 1000)
        val b = Phone("B"); val gb = b.repo.mergeGroup(root, null)!!
        // An honest edit made now on B still wins over it within a day
        val eb = b.dao.expensesOf(gb).first()
        assertTrue(eb.updatedAt <= System.currentTimeMillis() + 24L * 3600 * 1000 + 1_000)
    }
    @Test fun removalTravelsWhenUnused() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "Sana", 3)
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        a.repo.removeMember(g, a.member(g, "Sana").id)
        send(a, g, b)
        assertTrue(b.member(gb, "Sana").deleted)
    }
    @Test fun removalIsIgnoredWhenThatPhoneStillUsesThem() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "Sana", 3)
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        // B adds an expense involving Sana before hearing about the removal
        val sana = b.member(gb, "Sana").id
        b.repo.addExpense(ExpenseEntity(groupId = gb, title = "ice cream", amount = 400, paidBy = b.me(gb).id, category = "x", splitMode = "equal"), listOf(sana to 400L))
        a.repo.removeMember(g, a.member(g, "Sana").id)
        send(a, g, b)
        assertFalse(b.member(gb, "Sana").deleted)
        assertEquals(0L, b.data.netSum(gb))
    }

    /** A co-payer on a bill only this phone has must not be removed by a sync from another phone. */
    @Test fun removalIsIgnoredForACoPayerHere() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "Sana", 3)
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val sana = b.member(gb, "Sana")
        val meta = JSONObject().put("payers", JSONObject().put(b.me(gb).uuid, 500L).put(sana.uuid, 500L)).toString()
        b.repo.addExpense(ExpenseEntity(groupId = gb, title = "boat", amount = 1_000, paidBy = b.me(gb).id, category = "x", splitMode = "equal", splitMeta = meta),
            listOf(b.me(gb).id to 1_000L))
        a.repo.removeMember(g, a.member(g, "Sana").id)
        send(a, g, b)
        assertFalse(b.member(gb, "Sana").deleted)
        assertEquals(0L, b.data.netSum(gb))
    }
    @Test fun unknownMemberInAFileBecomesAPlaceholder() = runBlocking {
        val (a, g) = tripOnA()
        val root = JSONObject(a.repo.exportGroup(a.data, g))
        // Drop Meera from the member list but keep her share
        val members = root.getJSONArray("members"); val keep = org.json.JSONArray()
        for (i in 0 until members.length()) members.getJSONObject(i).let { if (it.getString("name") != "Meera") keep.put(it) }
        root.put("members", keep)
        val b = Phone("B"); val gb = b.repo.mergeGroup(root, null)!!
        assertEquals(0L, b.data.netSum(gb))
        assertTrue(b.dao.membersOf(gb).any { it.name == "Unknown member" })
    }
    @Test fun importingYourOwnGroupDoesNotDuplicateYou() = runBlocking {
        val (a, g) = tripOnA()
        send(a, g, a)
        assertEquals(1, a.dao.membersOf(g).count { it.isMe })
        assertEquals(1, a.dao.expensesOf(g).size)
    }

    // ---------------------------------------------------------------- deleting groups

    @Test fun deleteGroupThenUndo() = runBlocking {
        val (a, g) = tripOnA()
        val before = a.netByName(g)
        val undo = a.repo.deleteGroup(a.data, g)!!
        assertNull(a.data.group(g))
        a.repo.undo(undo)
        val back = a.data.groups.single()
        assertEquals(before, a.netByName(back.id))
        assertEquals(1, a.dao.membersOf(back.id).count { it.isMe && !it.deleted })
    }
    @Test fun removeSampleDataThenUndo() = runBlocking {
        val (a, own) = tripOnA()
        a.repo.loadSampleData("Tara", 0)
        val samples = a.data.groups.filter { it.isSample }
        assertEquals(6, samples.size)
        val before = samples.associate { it.uuid to a.netByName(it.id) }
        val undo = a.repo.removeSampleData(a.data, "Sample data removed")!!
        assertEquals(listOf(own), a.data.groups.map { it.id })
        a.repo.undo(undo)
        val back = a.data.groups.filter { it.isSample }
        assertEquals(before.keys, back.map { it.uuid }.toSet())
        back.forEach { g ->
            assertEquals(before.getValue(g.uuid), a.netByName(g.id))
            assertEquals(1, a.dao.membersOf(g.id).count { it.isMe && !it.deleted })
        }
        a.repo.removeSampleData(a.data, "x")
        assertNull(a.repo.removeSampleData(a.data, "x"))
    }
    @Test fun sampleDataIsConsistent() = runBlocking {
        val a = Phone("A")
        a.repo.loadSampleData("Tara", 0)
        val d = a.data
        // Every expense's shares add up to it, and so do its payers when there are several
        d.expenses.forEach { e ->
            assertEquals(e.title, e.amount, d.sharesOf(e.id).sumOf { it.amount })
            JSONObject(e.splitMeta.ifBlank { "{}" }).optJSONObject("payers")?.let { p ->
                assertEquals(e.title, e.amount, p.keys().asSequence().sumOf { p.getLong(it) })
            }
        }
        val byKey = d.groups.associateBy { it.uuid.removePrefix(SAMPLE_PREFIX) }
        assertEquals(setOf("goa", "flat", "chai", "dubai", "ira", "lonavala"), byKey.keys)
        // Foreign bills, a 1:1, a hidden settled group, a bill split by items
        assertTrue(d.expensesOf(byKey.getValue("dubai").id).any { it.currency == "AED" })
        assertTrue(d.expensesOf(byKey.getValue("dubai").id).any { it.currency == "USD" })
        assertEquals(GroupKind.DIRECT, byKey.getValue("ira").kind)
        assertTrue(byKey.getValue("lonavala").hidden)
        assertTrue(d.isSettled(byKey.getValue("lonavala").id))
        assertTrue(d.expensesOf(byKey.getValue("goa").id).any { Bill.fromMeta(it.splitMeta) { null } != null || it.splitMeta.contains("\"bill\"") })
        // Repeats: copies are already there, so running now adds nothing; one is paused
        assertEquals(5, d.recurringAll.size)
        assertTrue(d.recurringAll.any { it.paused })
        assertTrue(a.repo.runRecurring().isEmpty())
        // Removing and undoing brings the repeats back as this phone's, and the hidden group stays hidden
        val undo = a.repo.removeSampleData(a.data, "x")!!
        a.repo.undo(undo)
        assertEquals(5, a.data.recurringAll.count { it.mine && !it.deleted })
        assertTrue(a.data.groups.first { it.uuid == SAMPLE_PREFIX + "lonavala" }.hidden)
    }
    @Test fun deletedGroupStaysDeletedOnAutoSync() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); send(a, g, b, "Kabir")
        val uuid = a.dao.groupById(g)!!.uuid
        a.repo.deleteGroup(a.data, g)
        val gb = b.group(uuid)!!.id
        val again = a.repo.mergeGroup(JSONObject(b.repo.exportGroup(b.data, gb)), null)
        assertNull(again)
        assertTrue(a.group(uuid)!!.deleted)
    }
    @Test fun rejoiningRevivesADeletedGroup() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val uuid = a.dao.groupById(g)!!.uuid
        a.repo.deleteGroup(a.data, g)
        val root = JSONObject(b.repo.exportGroup(b.data, gb))
        val tara = (0 until root.getJSONArray("members").length()).map { root.getJSONArray("members").getJSONObject(it) }.first { it.getString("name") == "Tara" }.getString("uuid")
        val id = a.repo.mergeGroup(root, tara, revive = true)!!
        assertFalse(a.group(uuid)!!.deleted)
        assertEquals("Tara", a.me(id).name)
        assertEquals(b.netByName(gb), a.netByName(id))
    }
    @Test fun rejoiningDeletedGroupAppliesRemoteGroupEdits() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val uuid = a.dao.groupById(g)!!.uuid
        a.repo.deleteGroup(a.data, g)
        b.repo.renameGroup(gb, "Goa 2026")
        b.repo.setGroupIcon(gb, "food")
        b.repo.setBudget(gb, 250_000L)
        b.repo.setDefaultSplit(gb, """{"mode":"Shares","values":{}}""")
        val root = JSONObject(b.repo.exportGroup(b.data, gb))
        val tara = (0 until root.getJSONArray("members").length()).map { root.getJSONArray("members").getJSONObject(it) }.first { it.getString("name") == "Tara" }.getString("uuid")
        val id = a.repo.mergeGroup(root, tara, revive = true)!!
        val revived = a.group(uuid)!!
        assertFalse(revived.deleted)
        assertEquals("Goa 2026", revived.name)
        assertEquals("food", revived.icon)
        assertEquals(250_000L, revived.budget)
        assertEquals("""{"mode":"Shares","values":{}}""", revived.defaultSplit)
    }
    @Test fun syncExportsAndMergesRememberedCurrencyRates() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.rememberRate(g, "USD", 84.25)
        val b = Phone("B")
        val gb = send(a, g, b, "Kabir")
        assertEquals(84.25, JSONObject(b.dao.groupById(gb)!!.rates).getDouble("USD"), 1e-6)
        b.repo.rememberRate(gb, "EUR", 91.5)
        send(b, gb, a)
        val ratesOnA = JSONObject(a.dao.groupById(g)!!.rates)
        assertEquals(84.25, ratesOnA.getDouble("USD"), 1e-6)
        assertEquals(91.5, ratesOnA.getDouble("EUR"), 1e-6)
    }
    @Test fun deletionNoticeIsAppliedAndPreviewed() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val notice = a.repo.deletionNotice(a.dao.groupById(g)!!, "Tara")
        val preview = b.repo.previewImport(notice)!!
        assertTrue(preview.isDeletion); assertEquals("Tara", preview.deletedBy)
        assertNull(b.repo.mergeGroup(preview.json, null))      // a notice never merges as a group
        assertTrue(b.repo.applyDeletion(preview.json))
        assertTrue(b.dao.groupById(gb)!!.deleted)
    }

    // ---------------------------------------------------------------- group files

    @Test fun previewRejectsOtherFiles() = runBlocking {
        val b = Phone("B")
        assertNull(b.repo.previewImport("not json"))
        assertNull(b.repo.previewImport("""{"app":"other","group":{}}"""))
        assertNull(b.repo.previewImport("""{"app":"splitr","version":2}"""))
    }
    @Test fun previewListsActiveMembersOnly() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "Sana", 3); a.repo.removeMember(g, a.member(g, "Sana").id)
        val p = Phone("B").repo.previewImport(a.repo.exportGroup(a.data, g))!!
        assertEquals(listOf("Tara", "Kabir", "Meera"), p.memberNames.map { it.second })
        assertFalse(p.alreadyHere)
    }
    @Test fun mergeCreatesPlaceholderForUnlistedCoPayerInSplitMeta() = runBlocking {
        val (a, g) = tripOnA()
        val root = JSONObject(a.repo.exportGroup(a.data, g))
        val meUuid = root.getJSONArray("members").getJSONObject(0).getString("uuid")
        root.getJSONArray("expenses").put(
            JSONObject()
                .put("uuid", "exp-copay")
                .put("title", "Taxi")
                .put("amount", 10_000L)
                .put("paidBy", meUuid)
                .put("createdAt", 10L)
                .put("updatedAt", 10L)
                .put("splitMeta", """{"payers":{"$meUuid":6000,"ghost-copayer-uuid":4000}}""")
                .put("shares", org.json.JSONArray().put(JSONObject().put("member", meUuid).put("amount", 10_000L)))
        )
        val b = Phone("B")
        val gb = b.repo.mergeGroup(root, meUuid)!!
        assertEquals(0L, b.data.netSum(gb))
        assertTrue(b.dao.membersOf(gb).any { it.uuid == "ghost-copayer-uuid" })
    }
    @Test fun oldVersionOneFilesStillImport() = runBlocking {
        val v1 = """{"app":"splitr","version":1,"group":{"name":"Old trip","icon":"trip"},
            "members":[{"id":1,"name":"Asha"},{"id":2,"name":"Ravi"}],
            "expenses":[{"title":"Hotel","amount":10000,"paidBy":1,"createdAt":5,"shares":[{"member":1,"amount":5000},{"member":2,"amount":5000}]}],
            "settlements":[{"from":2,"to":1,"amount":5000,"createdAt":6}]}"""
        val b = Phone("B")
        val p = b.repo.previewImport(v1)!!
        val id = b.repo.mergeGroup(p.json, p.memberNames.first().first)!!
        assertTrue(b.data.isSettled(id))
        assertEquals("Asha", b.me(id).name)
        assertEquals(1, b.dao.expensesOf(id).size)
    }

    // ---------------------------------------------------------------- full backup

    @Test fun backupRestoreRoundTrip() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.recordPayment(g, a.member(g, "Kabir").id, a.me(g).id, 50_000)
        a.repo.deleteExpense(a.repo.run { a.dao.expensesOf(g).first() }).let { a.repo.undo(it) }
        a.repo.setBudget(g, 1_000_000)
        val json = a.repo.backupJson(JSONObject().put("name", "Tara"))
        val c = Phone("C")
        c.repo.createGroup("Will be replaced", "x", "Me", 0, emptyList())
        val profile = c.repo.restoreBackup(json)!!
        assertEquals("Tara", profile.getString("name"))
        val gc = c.data.groups.single()
        assertEquals("Goa trip", gc.name); assertEquals(1_000_000L, gc.budget)
        assertEquals(a.netByName(g), c.netByName(gc.id))
        assertEquals(a.dao.groupById(g)!!.uuid, gc.uuid)
        assertEquals(a.dao.activityRows.size, c.dao.activityRows.size)
    }
    @Test fun restoreRejectsOtherJson() = runBlocking {
        val c = Phone("C")
        val g = c.repo.createGroup("Keep me", "x", "Me", 0, emptyList())
        assertNull(c.repo.restoreBackup("""{"app":"splitr","groups":[]}"""))
        assertNotNull(c.dao.groupById(g))
    }
    @Test fun restoreKeepsDeletedMarkers() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.deleteGroup(a.data, g)
        val c = Phone("C"); c.repo.restoreBackup(a.repo.backupJson(JSONObject()))
        assertTrue(c.dao.groupRows.values.single().deleted)
    }

    // ---------------------------------------------------------------- invariants

    @Test fun balancesStayZeroSumThroughAMessyHistory() = runBlocking {
        val (a, g) = tripOnA()
        val b = Phone("B"); val gb = send(a, g, b, "Kabir")
        val ids = a.dao.membersOf(g).map { it.id }
        repeat(20) { i ->
            val amount = 1_001L + i * 37
            val parts = splitEqually(amount, ids.size)
            a.repo.addExpense(ExpenseEntity(groupId = g, title = "e$i", amount = amount, paidBy = ids[i % ids.size], category = "x", splitMode = "equal"),
                ids.mapIndexed { k, m -> m to parts[k] })
            if (i % 4 == 0) a.repo.deleteExpense(a.dao.expensesOf(g).first { it.title == "E$i" })
            if (i % 5 == 0) send(a, g, b)
        }
        send(a, g, b); send(b, gb, a)
        assertEquals(0L, a.data.netSum(g)); assertEquals(0L, b.data.netSum(gb))
        assertEquals(a.netByName(g), b.netByName(gb))
        val d = a.data
        assertTrue(applyTransfers(d.netBalances(g), d.simplifiedDebts(g)).values.all { it == 0L })
        assertTrue(applyTransfers(d.netBalances(g), d.rawDebts(g)).values.all { it == 0L })
    }

    // ---- length limits
    @Test fun longNamesAndTitlesAreCapped() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "  " + "Very".repeat(30) + "  ", 1)
        assertTrue(a.dao.membersOf(g).all { it.name.length <= PERSON_NAME_MAX })
        a.repo.addExpense(ExpenseEntity(groupId = g, title = "t".repeat(300), amount = 100, paidBy = a.me(g).id, category = "x", splitMode = "equal"), listOf(a.me(g).id to 100L))
        assertTrue(a.dao.expensesOf(g).all { it.title.length <= EXPENSE_TITLE_MAX })
    }
    @Test fun blankMemberIsNotAdded() = runBlocking {
        val (a, g) = tripOnA()
        a.repo.addMember(g, "   ", 1)
        assertEquals(3, a.dao.membersOf(g).size)
    }
    @Test fun directAndPersonalSpacesCleanMyName() = runBlocking {
        val a = Phone("A")
        val dId = a.repo.directWith("  Kabir   Mehta ", "  Tara   Rao ", 0)
        assertEquals("Tara Rao", a.me(dId).name)
        assertEquals("Kabir Mehta", a.member(dId, "Kabir Mehta").name)
        val pId = a.repo.personalSpace("   ", 0)
        assertEquals("Me", a.me(pId).name)
    }
}
