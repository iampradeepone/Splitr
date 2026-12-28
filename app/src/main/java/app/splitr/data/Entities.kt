package app.splitr.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * All money values are stored in paise (1 rupee = 100 paise) to avoid rounding errors.
 *
 * Every row that can travel between phones carries a [uuid] (the same on every phone),
 * an [updatedAt] time (newest edit wins when two phones merge) and, for expenses and
 * payments, a [deleted] flag so a deletion also reaches the other phones.
 */

fun newUuid(): String = UUID.randomUUID().toString()

@Entity(tableName = "expense_groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val uuid: String = newUuid(),
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = System.currentTimeMillis(),
    /** Trip budget in paise, or null when none is set. */
    val budget: Long? = null,
    /** Last exchange rates used in this group, as JSON: {"USD": 83.0}. */
    @ColumnInfo(defaultValue = "''") val rates: String = "",
    /** "group" (a normal group), "direct" (non-group expenses with one friend) or "personal" (just me). */
    @ColumnInfo(defaultValue = "'group'") val kind: String = GroupKind.GROUP,
    /** Hidden from lists (a settled group the user tucked away). Local to this phone; never synced. */
    @ColumnInfo(defaultValue = "0") val hidden: Boolean = false,
    /**
     * Deleted on this phone. The row stays as a marker so a later sync or file can't quietly bring the
     * group back; its expenses, payments and members are removed.
     */
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
    /** The group's usual split, e.g. {"mode":"shares","values":{"<member uuid>":"2"}}. Empty = split equally. */
    @ColumnInfo(defaultValue = "''") val defaultSplit: String = "",
    /** Trip dates (v7): the first and last day, as the start of each day in local time; 0 when not set. */
    @ColumnInfo(defaultValue = "0") val tripStart: Long = 0,
    @ColumnInfo(defaultValue = "0") val tripEnd: Long = 0,
)

object GroupKind {
    const val GROUP = "group"
    const val DIRECT = "direct"
    const val PERSONAL = "personal"
}

@Entity(
    tableName = "members",
    foreignKeys = [ForeignKey(
        entity = GroupEntity::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("groupId")],
)
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val name: String,
    val colorIndex: Int,
    /** Which member is the owner of this phone. Never synced: each phone decides for itself. */
    val isMe: Boolean,
    @ColumnInfo(defaultValue = "''") val uuid: String = newUuid(),
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = System.currentTimeMillis(),
    /** This person's UPI ID (name@bank), so whoever owes them can pay from Settle Up. Synced with the group. */
    @ColumnInfo(defaultValue = "''") val upi: String = "",
    /** Removed from the group. Kept as a marker so the removal syncs to the other phones. */
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
)

@Entity(
    tableName = "expenses",
    foreignKeys = [ForeignKey(
        entity = GroupEntity::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("groupId")],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val title: String,
    /** Amount in paise (rupees), after converting from [currency] if needed. */
    val amount: Long,
    val paidBy: Long,
    val category: String,
    /** equal · exact · percent · shares · adjust */
    val splitMode: String,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val uuid: String = newUuid(),
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
    /** Currency the expense was paid in. INR for normal expenses. */
    @ColumnInfo(defaultValue = "'INR'") val currency: String = "INR",
    /** Amount in that currency's minor units (cents, etc.). */
    @ColumnInfo(defaultValue = "0") val origAmount: Long = 0,
    /** Rupees for one unit of [currency]. */
    @ColumnInfo(defaultValue = "1") val rate: Double = 1.0,
    /** What the user typed for percent / shares / adjust splits, as JSON keyed by member uuid. */
    @ColumnInfo(defaultValue = "''") val splitMeta: String = "",
    /** Optional free-text note ("Paid in cash", "Includes Kabir's birthday cake"). */
    @ColumnInfo(defaultValue = "''") val note: String = "",
    /** Optional place ("Ujjain", "Ilkal highway"), so titles can stay short on trips. */
    @ColumnInfo(defaultValue = "''") val place: String = "",
)

@Entity(
    tableName = "shares",
    foreignKeys = [ForeignKey(
        entity = ExpenseEntity::class,
        parentColumns = ["id"],
        childColumns = ["expenseId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("expenseId")],
)
data class ShareEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expenseId: Long,
    val memberId: Long,
    val amount: Long,
)

@Entity(
    tableName = "settlements",
    foreignKeys = [ForeignKey(
        entity = GroupEntity::class,
        parentColumns = ["id"],
        childColumns = ["groupId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("groupId")],
)
data class SettlementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val fromMember: Long,
    val toMember: Long,
    val amount: Long,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val uuid: String = newUuid(),
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val deleted: Boolean = false,
    /** How it was paid (v7): "upi", "cash", "other", or "" when not known. */
    @ColumnInfo(defaultValue = "''") val method: String = "",
)

/** The per-group history log. Kept on this phone only. */
@Entity(tableName = "activity")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupId: Long,
    val at: Long = System.currentTimeMillis(),
    /** added · edited · deleted · paid · member · budget · synced · joined · undo */
    val kind: String,
    val text: String,
)

/**
 * A repeating expense (v1.31, canvas board 26): the expense to add again, and when. People are
 * kept by member uuid ([paidBy], [shares] as {"uuid": paise}) so a rule means the same after a
 * restore or on another phone. Only the phone that set it up adds the copies ([mine]); each copy's
 * uuid comes from the rule and the day ([Recurring.copyUuid]), so two phones can never double it.
 */
@Entity(tableName = "recurring")
data class RecurringEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uuid: String = newUuid(),
    val groupId: Long,
    val title: String,
    val amount: Long,
    val paidBy: String,
    val category: String,
    val splitMode: String,
    val splitMeta: String = "",
    val shares: String,
    val currency: String = "INR",
    val origAmount: Long = 0,
    val rate: Double = 1.0,
    val note: String = "",
    val place: String = "",
    /** week · month · year */
    val freq: String,
    /** For month: the day (1–31, falling back to the last day in shorter months), or 0 for the last day. */
    val day: Int = 0,
    /** The first time it happened: weekday, date and time of day come from here. */
    val anchor: Long,
    val nextAt: Long,
    /** Stops after this many times in all, counting the first; 0 = never. */
    val endAfter: Int = 0,
    /** No copies after this time; 0 = never. */
    val endAt: Long = 0,
    /** How many times it has happened, the first included. */
    val made: Int = 1,
    val paused: Boolean = false,
    val pausedAt: Long = 0,
    val mine: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deleted: Boolean = false,
)
