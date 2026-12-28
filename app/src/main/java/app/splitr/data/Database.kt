package app.splitr.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SplitrDao {
    // ---- Live data for the UI (soft-deleted rows are filtered in AppData)
    @Query("SELECT * FROM expense_groups ORDER BY createdAt DESC")
    abstract fun groups(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM members ORDER BY id")
    abstract fun members(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    abstract fun expenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM shares")
    abstract fun shares(): Flow<List<ShareEntity>>

    @Query("SELECT * FROM settlements ORDER BY createdAt DESC")
    abstract fun settlements(): Flow<List<SettlementEntity>>

    /** Repeating expenses (v1.31); stopped ones are kept as sync markers and filtered in AppData. */
    @Query("SELECT * FROM recurring ORDER BY nextAt")
    abstract fun recurring(): Flow<List<RecurringEntity>>

    @Query("SELECT * FROM activity WHERE groupId = :groupId ORDER BY at DESC LIMIT 300")
    abstract fun activity(groupId: Long): Flow<List<ActivityEntity>>

    /** Every group's log together, for "See all activity" (v1.23). */
    @Query("SELECT * FROM activity ORDER BY at DESC LIMIT 300")
    abstract fun activityEverywhere(): Flow<List<ActivityEntity>>

    // ---- One-off reads (backup, sync, reminders)
    @Query("SELECT * FROM expense_groups") abstract suspend fun allGroups(): List<GroupEntity>
    @Query("SELECT * FROM members") abstract suspend fun allMembers(): List<MemberEntity>
    @Query("SELECT * FROM expenses") abstract suspend fun allExpenses(): List<ExpenseEntity>
    @Query("SELECT * FROM shares") abstract suspend fun allShares(): List<ShareEntity>
    @Query("SELECT * FROM settlements") abstract suspend fun allSettlements(): List<SettlementEntity>
    @Query("SELECT * FROM activity") abstract suspend fun allActivity(): List<ActivityEntity>
    @Query("SELECT * FROM recurring") abstract suspend fun allRecurring(): List<RecurringEntity>
    @Query("SELECT * FROM recurring WHERE groupId = :groupId") abstract suspend fun recurringOf(groupId: Long): List<RecurringEntity>
    @Query("SELECT * FROM recurring WHERE id = :id LIMIT 1") abstract suspend fun recurringById(id: Long): RecurringEntity?
    @Query("SELECT * FROM expenses WHERE uuid = :uuid LIMIT 1") abstract suspend fun expenseByUuid(uuid: String): ExpenseEntity?

    @Query("SELECT * FROM expense_groups WHERE uuid = :uuid LIMIT 1") abstract suspend fun groupByUuid(uuid: String): GroupEntity?
    @Query("SELECT * FROM expense_groups WHERE id = :id LIMIT 1") abstract suspend fun groupById(id: Long): GroupEntity?
    @Query("SELECT * FROM members WHERE groupId = :groupId") abstract suspend fun membersOf(groupId: Long): List<MemberEntity>
    @Query("SELECT * FROM members WHERE id = :id LIMIT 1") abstract suspend fun memberById(id: Long): MemberEntity?
    @Query("SELECT * FROM expenses WHERE groupId = :groupId") abstract suspend fun expensesOf(groupId: Long): List<ExpenseEntity>
    @Query("SELECT * FROM settlements WHERE groupId = :groupId") abstract suspend fun settlementsOf(groupId: Long): List<SettlementEntity>
    @Query("SELECT * FROM settlements WHERE id = :id LIMIT 1") abstract suspend fun settlementById(id: Long): SettlementEntity?
    @Query("SELECT * FROM shares WHERE expenseId = :expenseId") abstract suspend fun sharesOf(expenseId: Long): List<ShareEntity>
    @Query("SELECT shares.* FROM shares JOIN expenses ON expenses.id = shares.expenseId WHERE expenses.groupId = :groupId AND expenses.deleted = 0")
    abstract suspend fun activeSharesOfGroup(groupId: Long): List<ShareEntity>
    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1") abstract suspend fun expenseById(id: Long): ExpenseEntity?

    // ---- Writes
    @Insert abstract suspend fun insertGroup(group: GroupEntity): Long
    @Update abstract suspend fun updateGroup(group: GroupEntity)
    @Query("DELETE FROM expense_groups WHERE id = :groupId") abstract suspend fun deleteGroup(groupId: Long)

    @Insert abstract suspend fun insertMember(member: MemberEntity): Long
    @Update abstract suspend fun updateMember(member: MemberEntity)
    @Query("DELETE FROM members WHERE id = :id") abstract suspend fun deleteMemberById(id: Long)
    @Query("UPDATE members SET name = :name, colorIndex = :colorIndex, updatedAt = :updatedAt WHERE isMe = 1 AND (name != :name OR colorIndex != :colorIndex)")
    abstract suspend fun updateMyMembers(name: String, colorIndex: Int, updatedAt: Long = System.currentTimeMillis())
    @Query("UPDATE members SET upi = :upi, updatedAt = :updatedAt WHERE isMe = 1 AND upi != :upi")
    abstract suspend fun updateMyUpi(upi: String, updatedAt: Long = System.currentTimeMillis())

    @Insert abstract suspend fun insertExpenseRow(expense: ExpenseEntity): Long
    @Update abstract suspend fun updateExpenseRow(expense: ExpenseEntity)
    @Insert abstract suspend fun insertShares(shares: List<ShareEntity>)
    @Query("DELETE FROM shares WHERE expenseId = :expenseId") abstract suspend fun deleteSharesOf(expenseId: Long)

    @Insert abstract suspend fun insertSettlement(settlement: SettlementEntity): Long
    @Update abstract suspend fun updateSettlement(settlement: SettlementEntity)

    @Insert abstract suspend fun insertActivity(a: ActivityEntity): Long
    @Insert abstract suspend fun insertActivities(a: List<ActivityEntity>)

    @Query("DELETE FROM shares") abstract suspend fun wipeShares()
    @Query("DELETE FROM settlements") abstract suspend fun wipeSettlements()
    @Query("DELETE FROM expenses") abstract suspend fun wipeExpenses()
    @Query("DELETE FROM members") abstract suspend fun wipeMembers()
    @Query("DELETE FROM expense_groups") abstract suspend fun wipeGroups()
    @Query("DELETE FROM activity") abstract suspend fun wipeActivity()
    @Query("DELETE FROM recurring") abstract suspend fun wipeRecurring()
    @Query("DELETE FROM recurring WHERE groupId = :groupId") abstract suspend fun deleteRecurringOfGroup(groupId: Long)
    @Insert abstract suspend fun insertRecurring(rule: RecurringEntity): Long
    @Update abstract suspend fun updateRecurring(rule: RecurringEntity)

    @Query("DELETE FROM shares WHERE expenseId IN (SELECT id FROM expenses WHERE groupId = :groupId)") abstract suspend fun deleteSharesOfGroup(groupId: Long)
    @Query("DELETE FROM expenses WHERE groupId = :groupId") abstract suspend fun deleteExpensesOfGroup(groupId: Long)
    @Query("DELETE FROM settlements WHERE groupId = :groupId") abstract suspend fun deleteSettlementsOfGroup(groupId: Long)
    @Query("DELETE FROM members WHERE groupId = :groupId") abstract suspend fun deleteMembersOfGroup(groupId: Long)
    @Query("DELETE FROM activity WHERE groupId = :groupId") abstract suspend fun deleteActivityOfGroup(groupId: Long)

    /** Children first, so this works whether or not SQLite enforces foreign keys. */
    @Transaction
    open suspend fun deleteGroupCascade(groupId: Long) {
        deleteSharesOfGroup(groupId)
        deleteExpensesOfGroup(groupId)
        deleteSettlementsOfGroup(groupId)
        deleteMembersOfGroup(groupId)
        deleteActivityOfGroup(groupId)
        deleteRecurringOfGroup(groupId)
        deleteGroup(groupId)
    }

    @Query("UPDATE expense_groups SET deleted = 1, hidden = 1, updatedAt = :at WHERE id = :groupId")
    abstract suspend fun markGroupDeleted(groupId: Long, at: Long)

    /** Deletes a group's contents but keeps the group row as a deletion marker (see GroupEntity.deleted). */
    @Transaction
    open suspend fun tombstoneGroup(groupId: Long, at: Long) {
        deleteSharesOfGroup(groupId)
        deleteExpensesOfGroup(groupId)
        deleteSettlementsOfGroup(groupId)
        deleteMembersOfGroup(groupId)
        deleteActivityOfGroup(groupId)
        deleteRecurringOfGroup(groupId)
        markGroupDeleted(groupId, at)
    }

    @Transaction
    open suspend fun wipeAll() {
        wipeShares(); wipeSettlements(); wipeExpenses(); wipeMembers(); wipeGroups(); wipeActivity(); wipeRecurring()
    }

    @Transaction
    open suspend fun insertExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>): Long {
        val id = insertExpenseRow(expense)
        insertShares(shares.map { (memberId, amount) -> ShareEntity(expenseId = id, memberId = memberId, amount = amount) })
        return id
    }

    @Transaction
    open suspend fun replaceExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>) {
        updateExpenseRow(expense)
        deleteSharesOf(expense.id)
        insertShares(shares.map { (memberId, amount) -> ShareEntity(expenseId = expense.id, memberId = memberId, amount = amount) })
    }

    @Transaction
    open suspend fun createGroup(group: GroupEntity, members: List<MemberEntity>): Long {
        val id = insertGroup(group)
        members.forEach { insertMember(it.copy(groupId = id)) }
        return id
    }
}

/**
 * Version 1 → 2: adds sync IDs, edit times, soft deletes, budgets, currencies,
 * split details and the history log. Existing data is kept and given new IDs.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val add = listOf(
            "ALTER TABLE expense_groups ADD COLUMN uuid TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE expense_groups ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE expense_groups ADD COLUMN budget INTEGER",
            "ALTER TABLE expense_groups ADD COLUMN rates TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE members ADD COLUMN uuid TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE members ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE expenses ADD COLUMN uuid TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE expenses ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE expenses ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE expenses ADD COLUMN currency TEXT NOT NULL DEFAULT 'INR'",
            "ALTER TABLE expenses ADD COLUMN origAmount INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE expenses ADD COLUMN rate REAL NOT NULL DEFAULT 1",
            "ALTER TABLE expenses ADD COLUMN splitMeta TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE settlements ADD COLUMN uuid TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE settlements ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE settlements ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0",
        )
        add.forEach { db.execSQL(it) }
        val randomId = "lower(hex(randomblob(4))) || '-' || lower(hex(randomblob(2))) || '-' || lower(hex(randomblob(2))) || '-' || lower(hex(randomblob(2))) || '-' || lower(hex(randomblob(6)))"
        listOf("expense_groups", "members", "expenses", "settlements").forEach { t ->
            db.execSQL("UPDATE $t SET uuid = $randomId WHERE uuid = ''")
        }
        db.execSQL("UPDATE expense_groups SET updatedAt = createdAt")
        db.execSQL("UPDATE members SET updatedAt = 1")
        db.execSQL("UPDATE expenses SET updatedAt = createdAt, origAmount = amount")
        db.execSQL("UPDATE settlements SET updatedAt = createdAt")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `activity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`groupId` INTEGER NOT NULL, `at` INTEGER NOT NULL, `kind` TEXT NOT NULL, `text` TEXT NOT NULL)",
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN kind TEXT NOT NULL DEFAULT 'group'")
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN hidden INTEGER NOT NULL DEFAULT 0")
    }
}

/** v4: each member can carry a UPI ID. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE members ADD COLUMN upi TEXT NOT NULL DEFAULT ''")
    }
}

/** v5: deletion markers for groups and members, a default split per group, notes on expenses. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN defaultSplit TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE members ADD COLUMN deleted INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE expenses ADD COLUMN note TEXT NOT NULL DEFAULT ''")
    }
}

/** v6: an optional place on each expense. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE expenses ADD COLUMN place TEXT NOT NULL DEFAULT ''")
    }
}

/** v7: trip dates on groups, and how each payment was made. */
val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN tripStart INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE expense_groups ADD COLUMN tripEnd INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE settlements ADD COLUMN method TEXT NOT NULL DEFAULT ''")
    }
}

/** v8: repeating expenses (rent, Wi-Fi), one row per rule. */
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recurring` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `uuid` TEXT NOT NULL, " +
                "`groupId` INTEGER NOT NULL, `title` TEXT NOT NULL, `amount` INTEGER NOT NULL, `paidBy` TEXT NOT NULL, " +
                "`category` TEXT NOT NULL, `splitMode` TEXT NOT NULL, `splitMeta` TEXT NOT NULL, `shares` TEXT NOT NULL, " +
                "`currency` TEXT NOT NULL, `origAmount` INTEGER NOT NULL, `rate` REAL NOT NULL, `note` TEXT NOT NULL, `place` TEXT NOT NULL, " +
                "`freq` TEXT NOT NULL, `day` INTEGER NOT NULL, `anchor` INTEGER NOT NULL, `nextAt` INTEGER NOT NULL, " +
                "`endAfter` INTEGER NOT NULL, `endAt` INTEGER NOT NULL, `made` INTEGER NOT NULL, `paused` INTEGER NOT NULL, " +
                "`pausedAt` INTEGER NOT NULL, `mine` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, " +
                "`deleted` INTEGER NOT NULL)",
        )
    }
}

@Database(
    entities = [
        GroupEntity::class, MemberEntity::class, ExpenseEntity::class,
        ShareEntity::class, SettlementEntity::class, ActivityEntity::class,
        RecurringEntity::class,
    ],
    version = 8,
    exportSchema = false,
)
abstract class SplitrDatabase : RoomDatabase() {
    abstract fun dao(): SplitrDao

    companion object {
        fun create(context: Context): SplitrDatabase =
            Room.databaseBuilder(context, SplitrDatabase::class.java, "splitr.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                .build()
    }
}
