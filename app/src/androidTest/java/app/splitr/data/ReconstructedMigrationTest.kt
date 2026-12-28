package app.splitr.data

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/** Historical exports aren't available. These smoke tests use reconstructed SQLite fixtures. */
class ReconstructedMigrationTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val migrations = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)

    @Test fun v1ToV6() = checkUpgrade(1)
    @Test fun v2ToV6() = checkUpgrade(2)
    @Test fun v3ToV6() = checkUpgrade(3)
    @Test fun v4ToV6() = checkUpgrade(4)
    @Test fun v5ToV6() = checkUpgrade(5)

    private fun checkUpgrade(start: Int) = runBlocking {
        val filename = "reconstructed-v$start-${UUID.randomUUID()}.db"
        try {
            makeFixture(filename, start)
            val room = Room.databaseBuilder(context, SplitrDatabase::class.java, filename).addMigrations(*migrations).build()
            try {
                val dao = room.dao()
                val group = dao.allGroups().single()
                val members = dao.allMembers().sortedBy { it.id }
                val expense = dao.allExpenses().single()
                val settlement = dao.allSettlements().single()
                assertEquals(listOf(12L, 4L, 7L), listOf(group.id, members[0].id, members[1].id))
                assertEquals(listOf("Legacy trip", "Asha", "Ravi", "Dinner"),
                    listOf(group.name, members[0].name, members[1].name, expense.title))
                assertTrue(members[0].isMe)
                assertFalse(members[1].isMe)
                assertEquals(34L, expense.id)
                assertEquals(group.id, expense.groupId)
                assertEquals(members[0].id, expense.paidBy)
                assertEquals(10_001L, expense.amount)
                assertEquals(listOf(ShareEntity(44, 34, 4, 5_001), ShareEntity(45, 34, 7, 5_000)), dao.allShares())
                assertEquals(listOf(55L, group.id, members[1].id, members[0].id, 3_000L),
                    listOf(settlement.id, settlement.groupId, settlement.fromMember, settlement.toMember, settlement.amount))
                assertEquals(listOf(100L, 1L, 1L, 200L, 300L),
                    listOf(group.updatedAt, members[0].updatedAt, members[1].updatedAt, expense.updatedAt, settlement.updatedAt))
                val uuids = listOf(group.uuid, members[0].uuid, members[1].uuid, expense.uuid, settlement.uuid)
                assertEquals(5, uuids.toSet().size)
                uuids.forEach { assertEquals(it, UUID.fromString(it).toString()) }
                assertEquals(if (start >= 2) "USD" else "INR", expense.currency)
                assertEquals(if (start >= 2) 120L else 10_001L, expense.origAmount)
                assertEquals(if (start >= 2) 83.17265 else 1.0, expense.rate, 0.0)
                assertEquals(if (start >= 2) 99_999L else null, group.budget)
                assertEquals(if (start >= 2) listOf(ActivityEntity(66, 12, 400, "added", "Old history")) else emptyList(),
                    dao.allActivity())
                assertEquals(if (start >= 3) "direct" else "group", group.kind)
                assertEquals(start >= 3, group.hidden)
                assertEquals(if (start >= 4) "ravi@bank" else "", members[1].upi)
                assertEquals(if (start >= 5) "Paid in cash" else "", expense.note)
                assertEquals("", expense.place)
                val sqlite = room.openHelper.writableDatabase
                assertEquals(6, sqlite.version)
                sqlite.query("PRAGMA foreign_key_check").use { assertFalse(it.moveToFirst()) }
            } finally {
                room.close()
            }
        } finally {
            context.deleteDatabase(filename)
        }
        Unit
    }

    private fun makeFixture(filename: String, version: Int) {
        val callback = object : SupportSQLiteOpenHelper.Callback(version) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                seedV1(db)
                migrations.take(version - 1).forEach { it.migrate(db) }
                if (version >= 2) {
                    db.execSQL("UPDATE expense_groups SET budget = 99999 WHERE id = 12")
                    db.execSQL("UPDATE expenses SET currency = 'USD', origAmount = 120, rate = 83.17265 WHERE id = 34")
                    db.execSQL("INSERT INTO activity VALUES (66, 12, 400, 'added', 'Old history')")
                }
                if (version >= 3) db.execSQL("UPDATE expense_groups SET kind = 'direct', hidden = 1 WHERE id = 12")
                if (version >= 4) db.execSQL("UPDATE members SET upi = 'ravi@bank' WHERE id = 7")
                if (version >= 5) db.execSQL("UPDATE expenses SET note = 'Paid in cash' WHERE id = 34")
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) =
                error("A newly created fixture should never upgrade here")
        }
        val config = SupportSQLiteOpenHelper.Configuration.builder(context).name(filename).callback(callback).build()
        FrameworkSQLiteOpenHelperFactory().create(config).use { helper -> assertEquals(version, helper.writableDatabase.version) }
    }

    private fun seedV1(db: SupportSQLiteDatabase) {
        db.execSQL("""CREATE TABLE expense_groups (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, icon TEXT NOT NULL, createdAt INTEGER NOT NULL)""")
        db.execSQL("""CREATE TABLE members (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, groupId INTEGER NOT NULL, name TEXT NOT NULL,
            colorIndex INTEGER NOT NULL, isMe INTEGER NOT NULL, FOREIGN KEY(groupId) REFERENCES expense_groups(id) ON DELETE CASCADE)""")
        db.execSQL("""CREATE TABLE expenses (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, groupId INTEGER NOT NULL, title TEXT NOT NULL, amount INTEGER NOT NULL,
            paidBy INTEGER NOT NULL, category TEXT NOT NULL, splitMode TEXT NOT NULL, createdAt INTEGER NOT NULL,
            FOREIGN KEY(groupId) REFERENCES expense_groups(id) ON DELETE CASCADE)""")
        db.execSQL("""CREATE TABLE shares (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, expenseId INTEGER NOT NULL, memberId INTEGER NOT NULL,
            amount INTEGER NOT NULL, FOREIGN KEY(expenseId) REFERENCES expenses(id) ON DELETE CASCADE)""")
        db.execSQL("""CREATE TABLE settlements (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, groupId INTEGER NOT NULL, fromMember INTEGER NOT NULL,
            toMember INTEGER NOT NULL, amount INTEGER NOT NULL, createdAt INTEGER NOT NULL,
            FOREIGN KEY(groupId) REFERENCES expense_groups(id) ON DELETE CASCADE)""")
        for ((table, column) in listOf("members" to "groupId", "expenses" to "groupId", "shares" to "expenseId", "settlements" to "groupId")) {
            db.execSQL("CREATE INDEX index_${table}_$column ON $table ($column)")
        }
        db.execSQL("INSERT INTO expense_groups VALUES (12, 'Legacy trip', 'other', 100)")
        db.execSQL("INSERT INTO members VALUES (4, 12, 'Asha', 2, 1), (7, 12, 'Ravi', 3, 0)")
        db.execSQL("INSERT INTO expenses VALUES (34, 12, 'Dinner', 10001, 4, 'dining_out', 'equal', 200)")
        db.execSQL("INSERT INTO shares VALUES (44, 34, 4, 5001), (45, 34, 7, 5000)")
        db.execSQL("INSERT INTO settlements VALUES (55, 12, 7, 4, 3000, 300)")
    }
}
