package app.splitr

import app.splitr.ui.components.Notices
import android.app.Application
import app.splitr.R
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.splitr.data.ActivityEntity
import app.splitr.data.AppData
import app.splitr.data.ExpenseEntity
import app.splitr.data.Money
import app.splitr.data.Profile
import app.splitr.data.Repository
import app.splitr.data.SettlementEntity
import app.splitr.data.UndoAction
import app.splitr.data.RepeatSpec
import app.splitr.util.RepeatText
import app.splitr.util.Backup
import app.splitr.util.NearbySync
import app.splitr.util.Notifications
import app.splitr.util.ReminderWorker
import app.splitr.util.writeBackupDocument
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** A short-lived bar at the bottom of the screen with an Undo button. */
data class UndoBar(val id: Long, val message: String, val action: UndoAction, val repeat: Boolean = false)

class AppViewModel(app: Application) : AndroidViewModel(app), SplitrOps {
    private val splitr = app as SplitrApp
    val repo: Repository = splitr.repository
    private val profiles = splitr.profileStore

    val data: StateFlow<AppData?> = repo.data.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val profile: StateFlow<Profile> = profiles.profile

    init {
        // Your UPI ID rides along with every group you're in, so friends can pay you from Settle Up.
        repo.myUpi = profiles.profile.value.upi.trim()
        viewModelScope.launch { repo.syncMyProfile(profiles.profile.value.name, profiles.profile.value.colorIndex, repo.myUpi) }
    }

    fun saveProfile(p: Profile) {
        profiles.save(p)
        viewModelScope.launch { repo.syncMyProfile(p.name, p.colorIndex, p.upi) }
    }

    override fun setMemberUpi(memberId: Long, upi: String) = viewModelScope.launch { repo.setMemberUpi(memberId, upi) }

    private fun str(id: Int, vararg args: Any): String = getApplication<Application>().getString(id, *args)

    private fun toast(message: String) =
        Notices.error(message)

    override fun activity(groupId: Long): Flow<List<ActivityEntity>> = repo.activity(groupId)

    // ---------------------------------------------------------------- Undo

    private val undoState = MutableStateFlow<UndoBar?>(null)
    val undo: StateFlow<UndoBar?> = undoState
    private var undoTimer: Job? = null

    private fun offerUndo(action: UndoAction?) {
        if (action == null) return
        val bar = UndoBar(System.nanoTime(), action.message, action, repeat = action is UndoAction.DeleteCopies)
        undoState.value = bar
        undoTimer?.cancel()
        undoTimer = viewModelScope.launch {
            delay(6000)
            if (undoState.value?.id == bar.id) undoState.value = null
        }
    }

    fun performUndo() {
        val bar = undoState.value ?: return
        undoState.value = null
        viewModelScope.launch { repo.undo(bar.action) }
    }

    fun dismissUndo() { undoState.value = null }

    // ---------------------------------------------------------------- Groups

    fun createGroup(name: String, icon: String, others: List<String>, tripStart: Long = 0, tripEnd: Long = 0, onDone: (Long) -> Unit) {
        val p = profile.value
        viewModelScope.launch {
            val id = repo.createGroup(name, icon, p.name, p.colorIndex, others, tripStart, tripEnd)
            onDone(id)
        }
    }

    /** Adds the example groups (replacing any earlier copy), so the app can be tried with realistic data. */
    fun loadSampleData() {
        val p = profile.value
        viewModelScope.launch {
            repo.loadSampleData(p.name, p.colorIndex)
            Notices.success(str(R.string.sample_data_added))
        }
    }

    /** Takes the example groups out again; the person's own groups stay as they are. */
    fun removeSampleData() = viewModelScope.launch {
        val d = data.value ?: return@launch
        offerUndo(repo.removeSampleData(d, str(R.string.sample_data_removed)))
    }

    override fun renameGroup(groupId: Long, newName: String) = viewModelScope.launch { repo.renameGroup(groupId, newName) }

    /** A 1:1 space made just now by Split 1:1. If it's left with nothing added, it goes again. */
    private var freshDirect: Long? = null

    /** Opens (or starts) the non-group space with a friend. */
    fun openDirect(friendName: String, onDone: (Long) -> Unit) {
        val p = profile.value
        viewModelScope.launch {
            val (id, created) = repo.openDirect(friendName, p.name, p.colorIndex)
            if (created) freshDirect = id
            onDone(id)
        }
    }

    /** Called as pages change: once you've left the new 1:1 space's add page, drop it if still empty. */
    fun onPage(route: String?, groupId: Long?) {
        val fresh = freshDirect ?: return
        if (route?.startsWith("add/") == true && groupId == fresh) return
        freshDirect = null
        viewModelScope.launch { repo.dropIfUnused(fresh) }
    }

    /** Opens (or starts) the "Just Me" personal space. */
    fun openPersonal(onDone: (Long) -> Unit) {
        val p = profile.value
        viewModelScope.launch { onDone(repo.personalSpace(p.name, p.colorIndex)) }
    }

    override fun setHidden(groupId: Long, hidden: Boolean) = viewModelScope.launch { repo.setHidden(groupId, hidden) }

    override fun addMember(groupId: Long, name: String, colorIndex: Int) = viewModelScope.launch { repo.addMember(groupId, name, colorIndex) }
    override fun renameMember(memberId: Long, newName: String) = viewModelScope.launch { repo.renameMember(memberId, newName) }
    override fun removeMember(groupId: Long, memberId: Long) = viewModelScope.launch { repo.removeMember(groupId, memberId) }
    override fun recolorMember(memberId: Long, colorIndex: Int) = viewModelScope.launch { repo.recolorMember(memberId, colorIndex) }

    /** [notify]: also hand back a small file that removes the group from friends' phones when they open it. */
    // Default for [notify] comes from SplitrOps (an override can't restate it)
    override fun deleteGroup(groupId: Long, notify: ((name: String, json: String) -> Unit)?) = viewModelScope.launch {
        val d = data.value ?: return@launch
        val g = d.group(groupId) ?: return@launch
        val notice = repo.deletionNotice(g, profile.value.firstName.ifBlank { str(R.string.vm_a_friend) })
        offerUndo(repo.deleteGroup(d, groupId))
        notify?.invoke(d.titleOf(g), notice)
    }

    fun applyDeletion(preview: Repository.ImportPreview, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        onDone(runCatching { repo.applyDeletion(preview.json) }.getOrDefault(false))
    }

    fun setDefaultSplit(groupId: Long, json: String) = viewModelScope.launch { repo.setDefaultSplit(groupId, json) }

    override fun setBudget(groupId: Long, budget: Long?) = viewModelScope.launch { repo.setBudget(groupId, budget) }
    override fun setTripDates(groupId: Long, start: Long, end: Long) = viewModelScope.launch { repo.setTripDates(groupId, start, end) }
    override fun setGroupIcon(groupId: Long, presetId: String) = viewModelScope.launch { repo.setGroupIcon(groupId, presetId) }

    fun rememberRate(groupId: Long, currency: String, rate: Double) = viewModelScope.launch { repo.rememberRate(groupId, currency, rate) }

    // ---------------------------------------------------------------- Expenses & payments

    fun addExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>, onDone: () -> Unit) {
        viewModelScope.launch {
            val before = data.value?.budgetUsed(expense.groupId)
            repo.addExpense(expense, shares)
            onDone()
            nudgeBudget(expense.groupId, before)
        }
    }

    fun updateExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>, onDone: () -> Unit) {
        viewModelScope.launch {
            val before = data.value?.budgetUsed(expense.groupId)
            offerUndo(repo.updateExpense(expense, shares))
            onDone()
            nudgeBudget(expense.groupId, before)
        }
    }

    // ---------------------------------------------------------------- Repeating expenses (v1.31)

    /** Saves the first one and the rule that repeats it. */
    fun addRepeating(expense: ExpenseEntity, shares: List<Pair<Long, Long>>, spec: RepeatSpec, onDone: () -> Unit) {
        viewModelScope.launch {
            val before = data.value?.budgetUsed(expense.groupId)
            repo.addRepeating(expense, shares, spec)
            onDone()
            nudgeBudget(expense.groupId, before)
            runRecurring()
        }
    }

    fun updateRepeating(ruleId: Long, expense: ExpenseEntity, shares: List<Pair<Long, Long>>, spec: RepeatSpec, onDone: () -> Unit) {
        viewModelScope.launch { repo.updateRepeating(ruleId, expense, shares, spec); onDone(); runRecurring() }
    }

    override fun skipNext(ruleId: Long) = viewModelScope.launch {
        val title = repo.data.first().recurringAll.firstOrNull { it.id == ruleId }?.title
        repo.skipNext(ruleId)
        if (title != null) Notices.success(str(R.string.next_x_skipped, title))
    }
    override fun setPaused(ruleId: Long, paused: Boolean) = viewModelScope.launch { repo.setPaused(ruleId, paused) }
    override fun stopRepeating(ruleId: Long) = viewModelScope.launch { repo.stopRepeating(ruleId) }

    private var recurringRun: Job? = null

    /** Adds the repeating expenses that have come due, and says so with Undo. Runs as the app comes to the front. */
    fun runRecurring() {
        if (recurringRun?.isActive == true) return
        recurringRun = viewModelScope.launch {
            val added = repo.runRecurring()
            if (added.isEmpty()) return@launch
            val d = repo.data.first()
            val message = if (added.size == 1) {
                val c = added.first()
                val group = d.group(c.expense.groupId)?.let { d.titleOf(it) }.orEmpty()
                str(R.string.x_for_x_added, c.expense.title, RepeatText.period(c.rule.freq, c.expense.createdAt)) + "\n" +
                    if (c.ways > 1) str(R.string.x_x_split_x_ways, group, Money.format(c.expense.amount), c.ways)
                    else str(R.string.x_dot_x, group, Money.format(c.expense.amount))
            } else pluralText(R.plurals.n_repeating_added, added.size)
            offerUndo(UndoAction.DeleteCopies(added.map { it.expense.id }, message))
        }
    }

    private fun pluralText(id: Int, n: Int): String = getApplication<Application>().resources.getQuantityString(id, n, n)

    override fun deleteExpense(e: ExpenseEntity) = viewModelScope.launch { offerUndo(repo.deleteExpense(e)) }

    override fun recategorize(changes: List<Pair<Long, String>>) = viewModelScope.launch { repo.recategorize(changes) }

    fun recordPayment(groupId: Long, from: Long, to: Long, amount: Long, method: String = "") =
        viewModelScope.launch { offerUndo(repo.recordPayment(groupId, from, to, amount, method)) }

    override fun deleteSettlement(s: SettlementEntity) =
        viewModelScope.launch { offerUndo(repo.deleteSettlement(s)) }

    override fun undoFromActivity(a: ActivityEntity, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        val (found, action) = repo.undoFromActivity(a)
        offerUndo(action)
        onDone(found)
    }

    /** Notify once when spending crosses 80% and again at 100% of the trip budget. */
    private suspend fun nudgeBudget(groupId: Long, before: Float?) {
        val d = repo.data.first()
        val after = d.budgetUsed(groupId) ?: return
        val g = d.group(groupId) ?: return
        val b = before ?: 0f
        val ctx = getApplication<Application>()
        when {
            b < 1f && after >= 1f -> Notifications.budget(ctx, groupId.toInt(), str(R.string.vm_budget_over_title, g.name),
                str(R.string.vm_budget_over_body, Money.format(d.spendOf(groupId)), Money.format(g.budget ?: 0)), groupId)
            b < 0.8f && after >= 0.8f -> Notifications.budget(ctx, groupId.toInt(), str(R.string.vm_budget_near_title, g.name, (after * 100).toInt()),
                str(R.string.vm_budget_near_body, Money.format((g.budget ?: 0) - d.spendOf(groupId))), groupId)
        }
    }

    fun scheduleReminder(groupId: Long, from: Long, to: Long) =
        ReminderWorker.schedule(getApplication(), groupId, from, to)

    // ---------------------------------------------------------------- Import (files and QR/Nearby joins)

    fun importGroup(preview: Repository.ImportPreview, meUuid: String?, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            // A damaged or hand-edited file must never crash the app; the merge is all-or-nothing.
            // The person chose to import or join, so a group they deleted earlier comes back
            val id = runCatching { repo.mergeGroup(preview.json, meUuid, revive = true) }.getOrElse {
                toast(str(R.string.vm_group_file_damaged))
                null
            }
            id?.let(onDone)
        }
    }

    // ---------------------------------------------------------------- Backup & restore

    override fun writeBackup(uri: Uri, password: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val problem = withContext(Dispatchers.IO) {
                val resolver = getApplication<Application>().contentResolver
                writeBackupDocument(resolver, uri) { Backup.encrypt(repo.backupJson(profiles.toJson()), password) }?.let { failure ->
                    val message = str(if (failure.storageFull) R.string.vm_backup_storage_full else R.string.vm_backup_failed)
                    if (failure.removedIncompleteFile) message else str(R.string.vm_backup_incomplete_file, message)
                }
            }
            onDone(problem)
        }
    }

    /** A picked file that passed the header check, with what the restore dialog shows about it. */
    data class BackupFile(val uri: Uri, val name: String, val sizeBytes: Long)

    /**
     * Checks a picked file before asking for its password: it must start with the Splitr backup
     * header. [onDone] gets the file, or a message saying why it can't be used.
     */
    override fun inspectBackup(uri: Uri, onDone: (BackupFile?, String?) -> Unit) {
        viewModelScope.launch {
            val result: Pair<BackupFile?, String?> = withContext(Dispatchers.IO) {
                val resolver = getApplication<Application>().contentResolver
                var name = ""
                var size = -1L
                runCatching {
                    resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME, android.provider.OpenableColumns.SIZE), null, null, null)?.use { c ->
                        if (c.moveToFirst()) {
                            val ni = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                            val si = c.getColumnIndex(android.provider.OpenableColumns.SIZE)
                            if (ni >= 0 && !c.isNull(ni)) name = c.getString(ni).orEmpty()
                            if (si >= 0 && !c.isNull(si)) size = c.getLong(si)
                        }
                    }
                }
                val ok = runCatching { resolver.openInputStream(uri)?.use { Backup.looksLikeBackup(it) } }.getOrNull()
                when (ok) {
                    null -> null to str(R.string.vm_cant_open_file)
                    false -> null to (if (name.isNotBlank()) str(R.string.vm_named_not_backup, name) else str(R.string.vm_not_backup))
                    true -> BackupFile(uri, name.ifBlank { str(R.string.vm_default_backup_name) }, size) to null
                }
            }
            onDone(result.first, result.second)
        }
    }

    /** A backup opened to look inside (canvas 33c): what it holds against this phone, and the password that opened it. */
    data class BackupPeek(
        val file: BackupFile,
        val password: String,
        val inside: app.splitr.data.BackupSummary,
        val now: app.splitr.data.BackupSummary,
        val savedPassword: Boolean,
    ) {
        val lost: Pair<Int, Int> get() = inside.lostFrom(now)
    }

    /**
     * Opens [file] with [password], or with the saved backup password when that's null. [onDone]
     * gets what's inside; or nothing and no message when a password is needed; or a message.
     */
    override fun peekBackup(file: BackupFile, password: String?, onDone: (BackupPeek?, String?) -> Unit) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val result: Pair<BackupPeek?, String?> = withContext(Dispatchers.IO) {
                val pw = password ?: app.splitr.util.AutoBackup.savedPassword(context) ?: return@withContext null to null
                try {
                    val bytes = context.contentResolver.openInputStream(file.uri)?.use { it.readBytes() }
                        ?: return@withContext null to str(R.string.vm_cant_open_file)
                    val json = Backup.decrypt(bytes, pw)
                    val inside = app.splitr.data.BackupSummary.of(json)
                    val now = app.splitr.data.BackupSummary.of(repo.backupJson(profiles.toJson()))
                    BackupPeek(file, pw, inside, now, savedPassword = password == null) to null
                } catch (_: Backup.WrongPassword) {
                    // A saved password that doesn't fit (an older one): ask, quietly
                    null to (if (password == null) null else str(R.string.vm_wrong_password))
                } catch (_: Backup.NotABackup) {
                    null to str(R.string.vm_not_backup)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null to str(R.string.vm_not_backup)
                }
            }
            onDone(result.first, result.second)
        }
    }

    /** Back up now into the backup folder, with the saved password (canvas 33a). Null when it worked. */
    override fun backupNow(nightly: Boolean, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            // The first copy when nightly backup is turned on counts as a nightly one
            val kind = if (nightly) app.splitr.util.BackupPlan.Kind.Auto else app.splitr.util.BackupPlan.Kind.Now
            val out = app.splitr.util.AutoBackup.run(splitr, kind, force = true)
            onDone((out as? app.splitr.util.AutoBackup.Outcome.Failed)?.let { app.splitr.util.AutoBackup.message(it.why) })
        }
    }

    override fun restoreBackup(uri: Uri, password: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val problem = withContext(Dispatchers.IO) {
                try {
                    val bytes = getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: return@withContext str(R.string.vm_cant_open_file)
                    val json = Backup.decrypt(bytes, password)
                    // A copy of this phone first, "Before restoring", when there's a backup folder and something to keep
                    val auto = app.splitr.util.AutoBackup
                    if (auto.state(splitr).ready && repo.data.first().groups.isNotEmpty()) {
                        val safety = auto.run(splitr, app.splitr.util.BackupPlan.Kind.Before, force = true)
                        if (safety is app.splitr.util.AutoBackup.Outcome.Failed) return@withContext str(R.string.couldnt_save_this_phone_first, auto.message(safety.why))
                    }
                    val profileJson = repo.restoreBackup(json) ?: return@withContext str(R.string.vm_not_backup)
                    profiles.restore(profileJson)
                    profiles.profile.value.let { repo.syncMyProfile(it.name, it.colorIndex, it.upi) }
                    repo.logRestore()
                    null
                } catch (_: Backup.WrongPassword) {
                    str(R.string.vm_wrong_password)
                } catch (_: Backup.NotABackup) {
                    str(R.string.vm_not_backup)
                } catch (_: Repository.NewerBackupFormat) {
                    str(R.string.vm_newer_backup)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Never show the exception's own text; nothing was changed if we got here
                    str(R.string.vm_restore_failed)
                }
            }
            if (problem == null) dismissUndo()
            onDone(problem)
        }
    }

    // ---------------------------------------------------------------- Nearby sync & QR joins

    private val nearbySync = lazy { NearbySync(app, viewModelScope) }
    private val sync by nearbySync
    override val syncUi: StateFlow<app.splitr.util.SyncUi> get() = sync.ui
    override fun connectTo(peer: app.splitr.util.Peer) = sync.connectTo(peer)
    override fun exportGroupJson(data: AppData, groupId: Long): String = repo.exportGroup(data, groupId)
    private val pendingJoin = MutableStateFlow<Repository.ImportPreview?>(null)
    /** A group received through a QR join, waiting for "which one are you?". */
    val joinPreview: StateFlow<Repository.ImportPreview?> = pendingJoin
    private val joinedExisting = MutableStateFlow<Long?>(null)
    /** A group received through a QR join that was already on this phone and merged directly. */
    val mergedJoinGroup: StateFlow<Long?> = joinedExisting

    override fun startGroupSync(groupId: Long) {
        val g = data.value?.group(groupId) ?: return
        sync.startHosting(
            groupUuid = g.uuid,
            myName = profile.value.firstName,
            snapshot = { repo.exportGroup(repo.data.first(), groupId) },
            onReceived = { json -> receive(json, fromJoin = false) },
        )
    }

    override fun startJoin(code: String) {
        sync.startJoining(code, profile.value.firstName) { json -> receive(json, fromJoin = true) }
    }

    private suspend fun receive(json: String, fromJoin: Boolean = false) {
        val root = JSONObject(json)
        // A friend joining sends nothing back ("{}"); that's expected, not an error
        if (!fromJoin && root.length() == 0) return
        val preview = repo.previewImport(json)
        if (preview == null || preview.isDeletion) throw JSONException("Invalid Nearby group snapshot")
        if (preview.alreadyHere) {
            val id = repo.mergeGroup(preview.json, null)
            if (fromJoin && id != null) joinedExisting.value = id
        } else pendingJoin.value = preview
    }

    fun clearJoinPreview() { pendingJoin.value = null }
    fun clearMergedJoinGroup() { joinedExisting.value = null }

    override fun stopSync() { sync.stop() }

    override fun onCleared() {
        if (nearbySync.isInitialized()) sync.stop()
        super.onCleared()
    }
}
