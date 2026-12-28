package app.splitr.data

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import app.splitr.util.Backup
import app.splitr.util.SyncWire
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DataSafetyTest {
    private val databases = mutableListOf<SplitrDatabase>()
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    private class Store(val db: SplitrDatabase) {
        val dao = db.dao()
        val repo = Repository(dao, db)
        suspend fun export(group: Long) = repo.exportGroup(repo.data.first(), group)
    }

    private fun store() = Store(Room.inMemoryDatabaseBuilder(context, SplitrDatabase::class.java)
        .build().also(databases::add))

    @After fun closeDatabases() = databases.forEach { it.close() }

    @Test fun repositoryBlocksRemovalOfMembersWithFinancialHistory() = runBlocking {
        val target = store()
        val group = target.repo.createGroup("Trip", "other", "Asha", 2,
            listOf("Payer", "Co-payer", "Shareholder", "Payment only", "Uninvolved"))
        val (owner, payer, coPayer, shareholder, paymentOnly) = target.dao.membersOf(group)
        val uninvolved = target.dao.membersOf(group).single { it.name == "Uninvolved" }
        val contributors = JSONObject().put(payer.uuid, 6_000).put(coPayer.uuid, 4_000)
        target.repo.addExpense(ExpenseEntity(groupId = group, title = "Cab", amount = 10_000,
            paidBy = payer.id, category = "cabs_rideshare", splitMode = "equal",
            splitMeta = JSONObject().put("payers", contributors).toString()), listOf(shareholder.id to 10_000L))
        target.repo.recordPayment(group, paymentOnly.id, owner.id, 300)
        val otherGroup = target.repo.createGroup("Other", "other", "Asha", 2, emptyList())
        val before = target.rows()
        for (member in listOf(payer, coPayer, shareholder, paymentOnly, owner)) {
            target.repo.removeMember(group, member.id)
        }
        target.repo.removeMember(otherGroup, uninvolved.id)
        assertEquals(before, target.rows())

        target.repo.removeMember(group, uninvolved.id)
        assertTrue(target.dao.memberById(uninvolved.id)!!.deleted)
    }

    @Test fun encryptedBackupRoundTripPreservesAllSixTablesIncludingLargeGroup() = runBlocking {
        val source = store()
        val group = source.repo.createGroup("Goa ₹ trip", "beach_trip", "Asha", 2, listOf("Ravi", "Meera", "Temporary"))
        val (owner, friend, third, temporary) = source.dao.membersOf(group)
        source.repo.setBudget(group, 1_000_000)
        source.repo.setDefaultSplit(group, """{"mode":"shares","values":{"${owner.uuid}":"2"}}""")
        source.repo.rememberRate(group, "USD", 83.17265)
        source.repo.setMemberUpi(friend.id, "ravi@bank")
        source.repo.removeMember(group, temporary.id)
        val deletedGroup = source.repo.createGroup("Deleted trip", "other", "Asha", 2, emptyList())
        source.repo.deleteGroup(source.repo.data.first(), deletedGroup)
        source.db.withTransaction {
            repeat(5_000) { index ->
                source.dao.insertExpense(
                    ExpenseEntity(groupId = group, title = "Meal $index", amount = 10_001, paidBy = owner.id,
                        category = "dining_out", splitMode = "shares", createdAt = index.toLong(),
                        deleted = index == 0, currency = "USD", origAmount = 120, rate = 83.17265,
                        splitMeta = """{"payers":{"${owner.uuid}":6001,"${third.uuid}":4000}}""",
                        note = "Receipt ₹ $index", place = "Panjim"),
                    listOf(owner.id to 3_334L, friend.id to 3_333L, third.id to 3_334L),
                )
            }
        }
        source.repo.recordPayment(group, friend.id, owner.id, 500)
        source.repo.recordPayment(group, third.id, owner.id, 900)
        source.repo.deleteSettlement(source.dao.settlementsOf(group).last())
        source.repo.setHidden(group, true)
        val profile = JSONObject().put("name", "Asha").put("upi", "asha@bank").put("colorIndex", 2)
        val before = source.rows()
        val encrypted = Backup.encrypt(source.repo.backupJson(profile), "test passphrase ₹")
        source.dao.wipeAll()
        assertTrue(source.rows().all { it.isEmpty() })
        val restoredProfile = source.repo.restoreBackup(Backup.decrypt(encrypted, "test passphrase ₹"))!!
        assertEquals(profile.toString(), restoredProfile.toString())
        assertEquals(5_000, source.dao.allExpenses().size)
        assertEquals(15_000, source.dao.allShares().size)
        assertTrue(source.dao.allExpenses().first().id > 5_000L)
        assertEquals(before, source.rows())
    }

    @Test fun wrongPasswordAndDamagedFilesLeaveTheDatabaseIntact() = runBlocking {
        val target = store()
        seedTrip(target)
        val before = target.rows()
        val valid = Backup.encrypt(target.repo.backupJson(JSONObject()), "right")
        assertThrows(Backup.WrongPassword::class.java) { Backup.decrypt(valid, "wrong") }
        val tampered = valid.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
        assertThrows(Backup.WrongPassword::class.java) { Backup.decrypt(tampered, "right") }
        assertThrows(Backup.NotABackup::class.java) { Backup.decrypt(valid.copyOf(14), "right") }

        val invalidRows = JSONObject(target.repo.backupJson(JSONObject()))
        invalidRows.getJSONArray("expenses").getJSONObject(0).remove("title")
        val decoded = Backup.decrypt(Backup.encrypt(invalidRows.toString(), "right"), "right")
        assertThrows(JSONException::class.java) { runBlocking { target.repo.restoreBackup(decoded) } }
        assertEquals(before, target.rows())
    }

    @Test fun newerBackupVersionMustNotReplaceExistingData() = runBlocking {
        val target = store()
        seedTrip(target)
        val before = target.rows()
        val future = JSONObject(target.repo.backupJson(JSONObject())).put("version", 3)
        future.getJSONArray("groups").getJSONObject(0).put("name", "Future format")
        val decoded = Backup.decrypt(Backup.encrypt(future.toString(), "test"), "test")
        assertThrows(Repository.NewerBackupFormat::class.java) { runBlocking { target.repo.restoreBackup(decoded) } }
        assertEquals("Future format replaced the local group", "Trip", target.dao.allGroups().single().name)
        assertEquals(before, target.rows())
        assertNull(target.repo.restoreBackup("""{"app":"splitr-backup","version":2}"""))
        assertEquals(before, target.rows())
    }

    @Test fun malformedGroupFileAndFailedMergeDoNotWritePartialRows() = runBlocking {
        val origin = store()
        val target = store()
        seedTrip(target)
        val before = target.rows()
        assertNull(target.repo.previewImport("""{"app":"splitr","version":2,"group":"""))
        val malformed = JSONObject(origin.export(seedTrip(origin)))
        malformed.getJSONArray("expenses").getJSONObject(0).put("amount", JSONArray())
        val preview = target.repo.previewImport(malformed.toString())!!
        assertThrows(JSONException::class.java) { runBlocking { target.repo.mergeGroup(preview.json, null) } }
        assertEquals(before, target.rows())
    }

    @Test fun inconsistentImportedAmountsMustBeRejected() = runBlocking {
        val origin = store()
        val target = store()
        seedTrip(target)
        val before = target.rows()
        val snapshot = origin.export(seedTrip(origin))
        for (invalidAmount in listOf(-10_000, 0, 10_001, 0.5, Long.MAX_VALUE)) {
            val invalid = JSONObject(snapshot)
            invalid.getJSONArray("expenses").getJSONObject(0).put("amount", invalidAmount)
            val preview = target.repo.previewImport(invalid.toString())!!
            assertThrows(JSONException::class.java) { runBlocking { target.repo.mergeGroup(preview.json, null) } }
            assertEquals(before, target.rows())
        }
        for (invalidShare in listOf(-1, 10_001, 0.5, Long.MAX_VALUE)) {
            val invalid = JSONObject(snapshot)
            invalid.getJSONArray("expenses").getJSONObject(0).getJSONArray("shares").getJSONObject(0)
                .put("amount", invalidShare)
            assertThrows(JSONException::class.java) { runBlocking { target.repo.mergeGroup(invalid, null) } }
            assertEquals(before, target.rows())
        }
    }

    @Test fun duplicateCurrentGroupAndStaleSnapshotsPreserveDataAndChosenIdentity() = runBlocking {
        val origin = store()
        val originId = seedTrip(origin)
        val target = store()
        target.repo.createGroup("Other group", "other", "Asha", 2, emptyList())
        val original = JSONObject(origin.export(originId))
        val sameName = original.getJSONArray("members").getJSONObject(0)
        val friend = original.getJSONArray("members").getJSONObject(1)
        friend.put("name", sameName.getString("name"))
        val preview = target.repo.previewImport(original.toString())!!
        val chosen = friend.getString("uuid")
        val targetId = target.repo.mergeGroup(preview.json, chosen)!!
        assertFalse(target.dao.membersOf(targetId).single { it.uuid == sameName.getString("uuid") }.isMe)
        assertEquals(chosen, target.dao.membersOf(targetId).single { it.isMe }.uuid)
        repeat(3) {
            assertTrue(target.repo.previewImport(original.toString())!!.alreadyHere)
            assertEquals(targetId, target.repo.mergeGroup(original, null))
        }
        assertEquals(2, target.dao.membersOf(targetId).size)
        assertEquals(1, target.dao.expensesOf(targetId).size)
        edit(target, targetId, "Newer dinner", 12_000, 2_000)
        target.repo.mergeGroup(original, null)
        assertEquals("Newer dinner", target.dao.expensesOf(targetId).single().title)
        assertEquals(12_000L, target.dao.expensesOf(targetId).single().amount)
    }

    @Test fun importingTheSameLegacyGroupTwiceMustNotDuplicateIt() = runBlocking {
        val target = store()
        val legacy = """{"app":"splitr","version":1,"group":{"name":"Legacy trip","icon":"other"},
            "members":[{"id":1,"name":"Asha"},{"id":2,"name":"Ravi"}],
            "expenses":[{"title":"Dinner","amount":10000,"paidBy":1,"createdAt":1000,
                "shares":[{"member":1,"amount":5000},{"member":2,"amount":5000}]}],
            "settlements":[{"from":2,"to":1,"amount":5000,"createdAt":2000}]}"""
        val reordered = legacy.replace("""{"id":1,"name":"Asha"}""", """{"name":"Asha", "id":1}""")
        val preview = target.repo.previewImport(legacy)!!
        val id = target.repo.mergeGroup(preview.json, preview.memberNames.first().first)
        val duplicate = target.repo.previewImport(reordered)!!
        assertTrue(duplicate.alreadyHere)
        assertEquals(id, target.repo.mergeGroup(duplicate.json, null))
        assertEquals("Identical legacy imports created multiple groups", 1, target.dao.allGroups().size)
        assertEquals(2, target.dao.allMembers().size)
        assertEquals(1, target.dao.allExpenses().size)
        assertEquals(1, target.dao.allSettlements().size)
    }

    @Test fun concurrentEditsAndDeleteEditWithDifferentTimesConverge() = runBlocking {
        val a = store()
        val ga = seedTrip(a)
        val b = store()
        val gb = b.repo.mergeGroup(JSONObject(a.export(ga)), null)!!
        edit(a, ga, "First offline edit", 12_000, 2_000)
        edit(b, gb, "Later offline edit", 14_000, 3_000)
        exchange(a, ga, b, gb)
        assertConverged(a, ga, b, gb)
        assertEquals(14_000L, b.dao.expensesOf(gb).single().amount)

        val row = a.dao.expensesOf(ga).single()
        a.repo.deleteExpense(row)
        a.dao.updateExpenseRow(a.dao.expensesOf(ga).single().copy(updatedAt = 5_000))
        edit(b, gb, "Edited while deleted elsewhere", 16_000, 4_000)
        exchange(a, ga, b, gb)
        assertConverged(a, ga, b, gb)
        assertTrue(b.dao.expensesOf(gb).single().deleted)
    }

    @Test fun simultaneousEditsWithIdenticalTimestampsMustConverge() = runBlocking {
        val a = store()
        val ga = seedTrip(a)
        val b = store()
        seedTrip(b) // The same group will have different row IDs on the two replicas.
        val gb = b.repo.mergeGroup(JSONObject(a.export(ga)), null)!!
        edit(a, ga, "Phone A edit", 12_000, 2_000)
        edit(b, gb, "Phone B edit", 14_000, 2_000)
        repeat(2) { exchange(a, ga, b, gb) }
        assertConverged(a, ga, b, gb)
    }

    @Test fun simultaneousDeletionAndEditWithIdenticalTimestampsMustConverge() = runBlocking {
        val a = store()
        val ga = seedTrip(a)
        val b = store()
        val gb = b.repo.mergeGroup(JSONObject(a.export(ga)), null)!!
        a.repo.deleteExpense(a.dao.expensesOf(ga).single())
        a.dao.updateExpenseRow(a.dao.expensesOf(ga).single().copy(updatedAt = 2_000))
        edit(b, gb, "Offline edit on phone B", 14_000, 2_000)
        repeat(2) { exchange(a, ga, b, gb) }
        assertTrue(a.dao.expensesOf(ga).single().deleted)
        assertTrue(b.dao.expensesOf(gb).single().deleted)
        assertConverged(a, ga, b, gb)
    }

    @Test fun interruptedSnapshotDoesNotMergeUntilRetriedInFull() = runBlocking {
        val a = store()
        val ga = seedTrip(a)
        val b = store()
        val gb = b.repo.mergeGroup(JSONObject(a.export(ga)), null)!!
        val before = b.export(gb)
        val note = Random(20261209).nextBytes(SyncWire.CHUNK * 2).joinToString("") {
            (it.toInt() and 255).toString(16).padStart(2, '0')
        }
        val row = a.dao.expensesOf(ga).single()
        a.dao.updateExpenseRow(row.copy(note = note, updatedAt = 2_000))
        val frames = SyncWire.frames(Backup.gzip(a.export(ga)))
        assertTrue(frames.size > 1)
        val partial = SyncWire.Assembler()
        frames.dropLast(1).forEach { assertNull(partial.add(SyncWire.read(it)!!)) }
        assertEquals(before, b.export(gb))
        assertEquals(note, a.dao.expensesOf(ga).single().note)
        val retry = SyncWire.Assembler()
        val complete = frames.mapNotNull { retry.add(SyncWire.read(it)!!) }.single()
        b.repo.mergeGroup(JSONObject(Backup.gunzip(complete)), null)
        assertConverged(a, ga, b, gb)
    }

    private suspend fun seedTrip(store: Store): Long {
        val group = store.repo.createGroup("Trip", "other", "Asha", 2, listOf("Ravi"))
        store.repo.rememberRate(group, "USD", 83.17265)
        val (owner, friend) = store.dao.membersOf(group)
        store.dao.insertExpense(ExpenseEntity(groupId = group, title = "Dinner", amount = 10_000,
            paidBy = owner.id, category = "dining_out", splitMode = "equal",
            createdAt = 1_000, updatedAt = 1_000), listOf(owner.id to 5_000L, friend.id to 5_000L))
        return group
    }

    private suspend fun edit(store: Store, group: Long, title: String, amount: Long, time: Long) {
        val expense = store.dao.expensesOf(group).single()
        val shares = store.dao.membersOf(group).map { it.id to amount / 2 }
        store.repo.updateExpense(expense.copy(title = title, amount = amount), shares)
        val edited = store.dao.expensesOf(group).single()
        store.dao.updateExpenseRow(edited.copy(updatedAt = time))
    }

    private suspend fun exchange(a: Store, ga: Long, b: Store, gb: Long) {
        val fromA = JSONObject(a.export(ga))
        val fromB = JSONObject(b.export(gb))
        a.repo.mergeGroup(fromB, null)
        b.repo.mergeGroup(fromA, null)
    }

    private suspend fun assertConverged(a: Store, ga: Long, b: Store, gb: Long) {
        assertEquals(a.export(ga), b.export(gb))
        fun AppData.byUuid(group: Long) = netBalances(group).mapKeys { (id, _) ->
            rawMembersOf(group).first { it.id == id }.uuid
        }
        assertEquals(a.repo.data.first().byUuid(ga), b.repo.data.first().byUuid(gb))
    }

    // Restore assigns fresh SQLite keys. Match rows by UUID and preserve every foreign-key relationship.
    private suspend fun Store.rows(): List<Map<*, Int>> {
        val groups = dao.allGroups().sortedBy { it.uuid }
        val members = dao.allMembers().sortedBy { it.uuid }
        val expenses = dao.allExpenses().sortedBy { it.uuid }
        fun stableIds(ids: List<Long>) = ids.withIndex().associate { (index, id) -> id to index.toLong() + 1 }
        val groupIds = stableIds(groups.map { it.id })
        val memberIds = stableIds(members.map { it.id })
        val expenseIds = stableIds(expenses.map { it.id })
        fun <T> List<T>.counts() = groupingBy { it }.eachCount()

        return listOf(
            groups.map { it.copy(id = groupIds.getValue(it.id)) }.counts(),
            members.map { it.copy(id = memberIds.getValue(it.id), groupId = groupIds.getValue(it.groupId)) }.counts(),
            expenses.map { it.copy(id = expenseIds.getValue(it.id), groupId = groupIds.getValue(it.groupId),
                paidBy = memberIds.getValue(it.paidBy)) }.counts(),
            dao.allShares().map { it.copy(id = 0L, expenseId = expenseIds.getValue(it.expenseId),
                memberId = memberIds.getValue(it.memberId)) }.counts(),
            dao.allSettlements().map { it.copy(id = 0L, groupId = groupIds.getValue(it.groupId),
                fromMember = memberIds.getValue(it.fromMember), toMember = memberIds.getValue(it.toMember)) }.counts(),
            dao.allActivity().map { it.copy(id = 0L, groupId = groupIds.getValue(it.groupId)) }.counts(),
        )
    }
}
