package app.splitr.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * An in-memory [SplitrDao] for unit tests: same behaviour as the Room queries (auto ids,
 * update by id, the "me" bulk updates), no Android needed.
 */
class FakeDao : SplitrDao() {
    val groupRows = LinkedHashMap<Long, GroupEntity>()
    val memberRows = LinkedHashMap<Long, MemberEntity>()
    val expenseRows = LinkedHashMap<Long, ExpenseEntity>()
    val shareRows = ArrayList<ShareEntity>()
    val settlementRows = LinkedHashMap<Long, SettlementEntity>()
    val activityRows = ArrayList<ActivityEntity>()
    val recurringRows = LinkedHashMap<Long, RecurringEntity>()
    private var nextId = 1L
    private val tick = MutableStateFlow(0)
    private fun changed() { tick.value++ }
    private fun id() = nextId++

    // ---- Live data
    override fun groups(): Flow<List<GroupEntity>> = tick.map { groupRows.values.sortedByDescending { it.createdAt } }
    override fun members(): Flow<List<MemberEntity>> = tick.map { memberRows.values.sortedBy { it.id } }
    override fun expenses(): Flow<List<ExpenseEntity>> = tick.map { expenseRows.values.sortedByDescending { it.createdAt } }
    override fun shares(): Flow<List<ShareEntity>> = tick.map { shareRows.toList() }
    override fun settlements(): Flow<List<SettlementEntity>> = tick.map { settlementRows.values.sortedByDescending { it.createdAt } }
    override fun activity(groupId: Long): Flow<List<ActivityEntity>> = tick.map { activityRows.filter { it.groupId == groupId }.sortedByDescending { it.at } }
    override fun recurring(): Flow<List<RecurringEntity>> = tick.map { recurringRows.values.sortedBy { it.nextAt } }
    override fun activityEverywhere(): Flow<List<ActivityEntity>> = tick.map { activityRows.sortedByDescending { it.at } }

    // ---- One-off reads
    override suspend fun allGroups() = groupRows.values.toList()
    override suspend fun allMembers() = memberRows.values.toList()
    override suspend fun allExpenses() = expenseRows.values.toList()
    override suspend fun allShares() = shareRows.toList()
    override suspend fun allSettlements() = settlementRows.values.toList()
    override suspend fun allActivity() = activityRows.toList()
    override suspend fun allRecurring() = recurringRows.values.toList()
    override suspend fun recurringOf(groupId: Long) = recurringRows.values.filter { it.groupId == groupId }
    override suspend fun recurringById(id: Long) = recurringRows[id]
    override suspend fun expenseByUuid(uuid: String) = expenseRows.values.firstOrNull { it.uuid == uuid }
    override suspend fun wipeRecurring() { recurringRows.clear(); changed() }
    override suspend fun deleteRecurringOfGroup(groupId: Long) { recurringRows.values.removeAll { it.groupId == groupId }; changed() }
    override suspend fun insertRecurring(rule: RecurringEntity): Long { val i = id(); recurringRows[i] = rule.copy(id = i); changed(); return i }
    override suspend fun updateRecurring(rule: RecurringEntity) { if (recurringRows.containsKey(rule.id)) recurringRows[rule.id] = rule; changed() }
    override suspend fun groupByUuid(uuid: String) = groupRows.values.firstOrNull { it.uuid == uuid }
    override suspend fun groupById(id: Long) = groupRows[id]
    override suspend fun membersOf(groupId: Long) = memberRows.values.filter { it.groupId == groupId }
    override suspend fun memberById(id: Long) = memberRows[id]
    override suspend fun expensesOf(groupId: Long) = expenseRows.values.filter { it.groupId == groupId }
    override suspend fun settlementsOf(groupId: Long) = settlementRows.values.filter { it.groupId == groupId }
    override suspend fun settlementById(id: Long) = settlementRows[id]
    override suspend fun sharesOf(expenseId: Long) = shareRows.filter { it.expenseId == expenseId }
    override suspend fun activeSharesOfGroup(groupId: Long): List<ShareEntity> {
        val expenseIds = expensesOf(groupId).filterNot { it.deleted }.map { it.id }.toSet()
        return shareRows.filter { it.expenseId in expenseIds }
    }
    override suspend fun expenseById(id: Long) = expenseRows[id]

    // ---- Writes
    override suspend fun insertGroup(group: GroupEntity): Long { val i = id(); groupRows[i] = group.copy(id = i); changed(); return i }
    override suspend fun updateGroup(group: GroupEntity) { if (groupRows.containsKey(group.id)) groupRows[group.id] = group; changed() }
    override suspend fun deleteGroup(groupId: Long) { groupRows.remove(groupId); changed() }
    override suspend fun insertMember(member: MemberEntity): Long { val i = id(); memberRows[i] = member.copy(id = i); changed(); return i }
    override suspend fun updateMember(member: MemberEntity) { if (memberRows.containsKey(member.id)) memberRows[member.id] = member; changed() }
    override suspend fun deleteMemberById(id: Long) { memberRows.remove(id); changed() }
    override suspend fun updateMyMembers(name: String, colorIndex: Int, updatedAt: Long) {
        memberRows.replaceAll { _, m -> if (m.isMe && (m.name != name || m.colorIndex != colorIndex)) m.copy(name = name, colorIndex = colorIndex, updatedAt = updatedAt) else m }; changed()
    }
    override suspend fun updateMyUpi(upi: String, updatedAt: Long) {
        memberRows.replaceAll { _, m -> if (m.isMe && m.upi != upi) m.copy(upi = upi, updatedAt = updatedAt) else m }; changed()
    }
    override suspend fun insertExpenseRow(expense: ExpenseEntity): Long { val i = id(); expenseRows[i] = expense.copy(id = i); changed(); return i }
    override suspend fun updateExpenseRow(expense: ExpenseEntity) { if (expenseRows.containsKey(expense.id)) expenseRows[expense.id] = expense; changed() }
    override suspend fun insertShares(shares: List<ShareEntity>) { shares.forEach { shareRows += it.copy(id = id()) }; changed() }
    override suspend fun deleteSharesOf(expenseId: Long) { shareRows.removeAll { it.expenseId == expenseId }; changed() }
    override suspend fun insertSettlement(settlement: SettlementEntity): Long { val i = id(); settlementRows[i] = settlement.copy(id = i); changed(); return i }
    override suspend fun updateSettlement(settlement: SettlementEntity) { if (settlementRows.containsKey(settlement.id)) settlementRows[settlement.id] = settlement; changed() }
    override suspend fun insertActivity(a: ActivityEntity): Long { val i = id(); activityRows += a.copy(id = i); changed(); return i }
    override suspend fun insertActivities(a: List<ActivityEntity>) { a.forEach { insertActivity(it) } }

    override suspend fun wipeShares() { shareRows.clear(); changed() }
    override suspend fun wipeSettlements() { settlementRows.clear(); changed() }
    override suspend fun wipeExpenses() { expenseRows.clear(); changed() }
    override suspend fun wipeMembers() { memberRows.clear(); changed() }
    override suspend fun wipeGroups() { groupRows.clear(); changed() }
    override suspend fun wipeActivity() { activityRows.clear(); changed() }

    override suspend fun deleteSharesOfGroup(groupId: Long) {
        val ids = expenseRows.values.filter { it.groupId == groupId }.map { it.id }.toSet()
        shareRows.removeAll { it.expenseId in ids }; changed()
    }
    override suspend fun deleteExpensesOfGroup(groupId: Long) { expenseRows.values.removeAll { it.groupId == groupId }; changed() }
    override suspend fun deleteSettlementsOfGroup(groupId: Long) { settlementRows.values.removeAll { it.groupId == groupId }; changed() }
    override suspend fun deleteMembersOfGroup(groupId: Long) { memberRows.values.removeAll { it.groupId == groupId }; changed() }
    override suspend fun deleteActivityOfGroup(groupId: Long) { activityRows.removeAll { it.groupId == groupId }; changed() }
    override suspend fun markGroupDeleted(groupId: Long, at: Long) {
        groupRows[groupId]?.let { groupRows[groupId] = it.copy(deleted = true, hidden = true, updatedAt = at) }; changed()
    }

    /** What the app's screens see right now (same filtering as Repository.data). */
    fun snapshot(): AppData {
        val m = memberRows.values.sortedBy { it.id }
        return AppData(
            groupRows.values.filter { !it.deleted }, m.filter { !it.deleted },
            expenseRows.values.toList(), shareRows.toList(), settlementRows.values.toList(),
            removedMembers = m.filter { it.deleted },
            recurringAll = recurringRows.values.toList(),
        )
    }
}
