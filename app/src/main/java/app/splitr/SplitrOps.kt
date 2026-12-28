package app.splitr

import android.net.Uri
import app.splitr.data.ActivityEntity
import app.splitr.data.AppData
import app.splitr.data.ExpenseEntity
import app.splitr.data.SettlementEntity
import app.splitr.util.Peer
import app.splitr.util.SyncUi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * What the group, members, sync, backup and history screens ask of the app. [AppViewModel]
 * implements it; previews pass a stand-in that does nothing, so those screens can be previewed
 * without a database. Signatures match AppViewModel exactly (the launches return their Job).
 */
interface SplitrOps {
    // Groups
    fun renameGroup(groupId: Long, newName: String): Job
    fun setHidden(groupId: Long, hidden: Boolean): Job
    fun deleteGroup(groupId: Long, notify: ((name: String, json: String) -> Unit)? = null): Job
    fun setBudget(groupId: Long, budget: Long?): Job
    fun setTripDates(groupId: Long, start: Long, end: Long): Job
    fun setGroupIcon(groupId: Long, presetId: String): Job
    fun exportGroupJson(data: AppData, groupId: Long): String

    // Members
    fun addMember(groupId: Long, name: String, colorIndex: Int): Job
    fun renameMember(memberId: Long, newName: String): Job
    fun removeMember(groupId: Long, memberId: Long): Job
    fun recolorMember(memberId: Long, colorIndex: Int): Job
    fun setMemberUpi(memberId: Long, upi: String): Job

    // Expenses and payments
    /** Gives uncategorized expenses the category their title now matches: (expense id, sub-category id). */
    fun recategorize(changes: List<Pair<Long, String>>): Job
    fun deleteExpense(e: ExpenseEntity): Job
    fun deleteSettlement(s: SettlementEntity): Job
    fun activity(groupId: Long): Flow<List<ActivityEntity>>
    /** Activity's Undo on a payment and Restore on a deleted expense; [onDone] says whether it found it. */
    fun undoFromActivity(a: ActivityEntity, onDone: (Boolean) -> Unit = {}): Job

    // Repeating expenses (v1.31)
    fun skipNext(ruleId: Long): Job
    fun setPaused(ruleId: Long, paused: Boolean): Job
    fun stopRepeating(ruleId: Long): Job

    // Backup
    fun writeBackup(uri: Uri, password: String, onDone: (String?) -> Unit)
    fun inspectBackup(uri: Uri, onDone: (AppViewModel.BackupFile?, String?) -> Unit)
    fun restoreBackup(uri: Uri, password: String, onDone: (String?) -> Unit)
    fun peekBackup(file: AppViewModel.BackupFile, password: String?, onDone: (AppViewModel.BackupPeek?, String?) -> Unit)
    fun backupNow(nightly: Boolean = false, onDone: (String?) -> Unit)

    // Nearby sync
    val syncUi: StateFlow<SyncUi>
    fun startGroupSync(groupId: Long)
    fun startJoin(code: String)
    fun stopSync()
    fun connectTo(peer: Peer)
}
