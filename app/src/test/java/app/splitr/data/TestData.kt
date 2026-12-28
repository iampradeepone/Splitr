package app.splitr.data

import org.json.JSONObject

/** Small builders for AppData in tests: amounts are in paise, ids are chosen by the test. */
class Builder(private val groupId: Long = 1, kind: String = GroupKind.GROUP, budget: Long? = null) {
    private val group = GroupEntity(id = groupId, name = "Goa trip", icon = "beach_trip", kind = kind, budget = budget, uuid = "g-$groupId")
    private val members = ArrayList<MemberEntity>()
    private val removed = ArrayList<MemberEntity>()
    private val expenses = ArrayList<ExpenseEntity>()
    private val shares = ArrayList<ShareEntity>()
    private val settlements = ArrayList<SettlementEntity>()
    private var nextExpense = 100L
    private var nextShare = 1000L

    fun member(id: Long, name: String = "M$id", me: Boolean = false) = apply {
        members += MemberEntity(id = id, groupId = groupId, name = name, colorIndex = 0, isMe = me, uuid = "m-$id")
    }

    fun removedMember(id: Long, name: String = "M$id") = apply {
        removed += MemberEntity(id = id, groupId = groupId, name = name, colorIndex = 0, isMe = false, uuid = "m-$id", deleted = true)
    }

    /** An expense paid by [paidBy] with explicit [split] (member → paise). */
    fun expense(amount: Long, paidBy: Long, split: Map<Long, Long>, deleted: Boolean = false, payers: Map<Long, Long>? = null): Long {
        val id = nextExpense++
        val meta = payers?.let { p -> JSONObject().put("payers", JSONObject().apply { p.forEach { (m, a) -> put("m-$m", a) } }).toString() } ?: ""
        expenses += ExpenseEntity(id = id, groupId = groupId, title = "E$id", amount = amount, paidBy = paidBy, category = "general",
            splitMode = "exact", deleted = deleted, splitMeta = meta, uuid = "e-$id")
        split.forEach { (m, a) -> shares += ShareEntity(id = nextShare++, expenseId = id, memberId = m, amount = a) }
        return id
    }

    /** Paid by [paidBy], split equally between [among]. */
    fun equal(amount: Long, paidBy: Long, among: List<Long>): Long {
        val parts = splitEqually(amount, among.size)
        return expense(amount, paidBy, among.mapIndexed { i, m -> m to parts[i] }.toMap())
    }

    fun settle(from: Long, to: Long, amount: Long, deleted: Boolean = false) = apply {
        settlements += SettlementEntity(id = 500L + settlements.size, groupId = groupId, fromMember = from, toMember = to, amount = amount,
            deleted = deleted, uuid = "s-${settlements.size}")
    }

    fun build() = AppData(listOf(group), members, expenses, shares, settlements, removedMembers = removed)
}

/** Everyone's balances in a group add up to zero (money is only moved, never made or lost). */
fun AppData.netSum(groupId: Long = 1) = netBalances(groupId).values.sum()

/** Net position implied by a list of transfers (what each person would end up with). */
fun applyTransfers(net: Map<Long, Long>, transfers: List<Transfer>): Map<Long, Long> {
    val out = net.toMutableMap()
    for (t in transfers) {
        out[t.from] = (out[t.from] ?: 0L) + t.amount
        out[t.to] = (out[t.to] ?: 0L) - t.amount
    }
    return out
}
