package app.splitr.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import app.splitr.data.AppData
import app.splitr.data.ExpenseEntity
import app.splitr.data.GroupEntity
import app.splitr.data.GroupKind
import app.splitr.data.MemberEntity
import app.splitr.data.Profile
import app.splitr.data.SettlementEntity
import app.splitr.data.ShareEntity

/**
 * Sample data for @Preview functions only: one trip with four friends, a few expenses and a
 * recorded payment, plus a 1-on-1 split. Never used by the running app.
 */
internal object PreviewData {
    private const val DAY = 86_400_000L
    private val now = 1_762_650_000_000L // fixed, so previews don't change between renders

    private val goa = GroupEntity(id = 1, name = "Goa trip", icon = "beach_trip", createdAt = now - 6 * DAY)
    private val direct = GroupEntity(id = 2, name = "Kabir", icon = "couple", kind = GroupKind.DIRECT, createdAt = now - 3 * DAY)

    private val me = MemberEntity(id = 1, groupId = 1, name = "Tara Rao", colorIndex = 0, isMe = true, upi = "tara@oksbi")
    private val kabir = MemberEntity(id = 2, groupId = 1, name = "Kabir Mehta", colorIndex = 1, isMe = false, upi = "kabir@ybl")
    private val meera = MemberEntity(id = 3, groupId = 1, name = "Meera Iyer", colorIndex = 2, isMe = false)
    private val sana = MemberEntity(id = 4, groupId = 1, name = "Sana Khan", colorIndex = 3, isMe = false)
    private val me2 = MemberEntity(id = 5, groupId = 2, name = "Tara Rao", colorIndex = 0, isMe = true)
    private val kabir2 = MemberEntity(id = 6, groupId = 2, name = "Kabir Mehta", colorIndex = 1, isMe = false)

    private fun expense(id: Long, group: Long, title: String, rupees: Long, paidBy: Long, cat: String, daysAgo: Long) =
        ExpenseEntity(id = id, groupId = group, title = title, amount = rupees * 100, paidBy = paidBy, category = cat, splitMode = "equal", createdAt = now - daysAgo * DAY)

    private val expenses = listOf(
        expense(1, 1, "Beach shack dinner", 4800, 1, "dining_out", 1),
        expense(2, 1, "Scooter rental", 2400, 2, "fuel", 2),
        expense(3, 1, "Villa stay", 18000, 3, "rent", 4),
        expense(4, 2, "Movie tickets", 900, 6, "movies_shows", 1),
    )

    private fun equalShares(e: ExpenseEntity, members: List<Long>): List<ShareEntity> {
        val each = e.amount / members.size
        return members.mapIndexed { i, m -> ShareEntity(id = e.id * 10 + i, expenseId = e.id, memberId = m, amount = if (i == 0) e.amount - each * (members.size - 1) else each) }
    }

    val data = AppData(
        groups = listOf(goa, direct),
        rawMembers = listOf(me, kabir, meera, sana, me2, kabir2),
        allExpenses = expenses,
        shares = expenses.take(3).flatMap { equalShares(it, listOf(1, 2, 3, 4)) } + equalShares(expenses[3], listOf(5, 6)),
        allSettlements = listOf(SettlementEntity(id = 1, groupId = 1, fromMember = 4, toMember = 3, amount = 150000, createdAt = now - DAY)),
    )

    val empty = AppData()

    val profile = Profile(name = "Tara Rao", first = "Tara", last = "Rao", upi = "tara@oksbi", onboarded = true)

    const val GROUP_ID = 1L
}

/** Navigation actions that go nowhere, for previews. */
@Composable
internal fun previewActions(): Actions = Actions(rememberNavController(), importGroup = {}, scanToJoin = {})

/** A stand-in for the ViewModel in previews: every action does nothing. */
internal object PreviewOps : app.splitr.SplitrOps {
    private fun done(): kotlinx.coroutines.Job = kotlinx.coroutines.Job().apply { complete() }
    override fun renameGroup(groupId: Long, newName: String) = done()
    override fun setHidden(groupId: Long, hidden: Boolean) = done()
    override fun deleteGroup(groupId: Long, notify: ((name: String, json: String) -> Unit)?) = done()
    override fun setBudget(groupId: Long, budget: Long?) = done()
    override fun setTripDates(groupId: Long, start: Long, end: Long) = done()
    override fun setGroupIcon(groupId: Long, presetId: String) = done()
    override fun exportGroupJson(data: AppData, groupId: Long) = "{}"
    override fun addMember(groupId: Long, name: String, colorIndex: Int) = done()
    override fun renameMember(memberId: Long, newName: String) = done()
    override fun removeMember(groupId: Long, memberId: Long) = done()
    override fun recolorMember(memberId: Long, colorIndex: Int) = done()
    override fun setMemberUpi(memberId: Long, upi: String) = done()
    override fun skipNext(ruleId: Long) = done()
    override fun setPaused(ruleId: Long, paused: Boolean) = done()
    override fun stopRepeating(ruleId: Long) = done()
    override fun deleteExpense(e: ExpenseEntity) = done()
    override fun recategorize(changes: List<Pair<Long, String>>) = done()
    override fun deleteSettlement(s: SettlementEntity) = done()
    override fun undoFromActivity(a: app.splitr.data.ActivityEntity, onDone: (Boolean) -> Unit) = done()
    override fun activity(groupId: Long): kotlinx.coroutines.flow.Flow<List<app.splitr.data.ActivityEntity>> =
        kotlinx.coroutines.flow.flowOf(
            listOf(
                app.splitr.data.ActivityEntity(id = 1, groupId = groupId, kind = "added", text = "Tara added Beach shack dinner"),
                app.splitr.data.ActivityEntity(id = 2, groupId = groupId, kind = "paid", text = "Sana paid Meera ₹1,500"),
            ),
        )
    override fun writeBackup(uri: android.net.Uri, password: String, onDone: (String?) -> Unit) = Unit
    override fun inspectBackup(uri: android.net.Uri, onDone: (app.splitr.AppViewModel.BackupFile?, String?) -> Unit) = Unit
    override fun restoreBackup(uri: android.net.Uri, password: String, onDone: (String?) -> Unit) = Unit
    override fun peekBackup(file: app.splitr.AppViewModel.BackupFile, password: String?, onDone: (app.splitr.AppViewModel.BackupPeek?, String?) -> Unit) = Unit
    override fun backupNow(nightly: Boolean, onDone: (String?) -> Unit) = Unit
    override val syncUi: kotlinx.coroutines.flow.StateFlow<app.splitr.util.SyncUi> = kotlinx.coroutines.flow.MutableStateFlow(
        app.splitr.util.SyncUi(active = true, phase = "searching", code = "482913", peers = listOf(app.splitr.util.Peer("p1", "Kabir"))),
    )
    override fun startGroupSync(groupId: Long) = Unit
    override fun startJoin(code: String) = Unit
    override fun stopSync() = Unit
    override fun connectTo(peer: app.splitr.util.Peer) = Unit
}
