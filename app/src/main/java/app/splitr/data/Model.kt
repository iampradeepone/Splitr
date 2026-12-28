package app.splitr.data

import org.json.JSONException
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/** A single payment from one member to another, in paise. */
data class Transfer(val from: Long, val to: Long, val amount: Long)

/** Everything in the database, held in memory. A personal expense app stays small, so this keeps the UI simple. */
data class AppData(
    val groups: List<GroupEntity> = emptyList(),
    /** Members exactly as stored, with full names. Use [members] for display. */
    val rawMembers: List<MemberEntity> = emptyList(),
    /** Every expense row, including soft-deleted ones (needed for sync). */
    val allExpenses: List<ExpenseEntity> = emptyList(),
    val shares: List<ShareEntity> = emptyList(),
    val allSettlements: List<SettlementEntity> = emptyList(),
    /** Members removed from their group, kept so the removal syncs. Never shown. */
    val removedMembers: List<MemberEntity> = emptyList(),
    /** Repeating expenses (v1.31), stopped ones included as sync markers. Use [repeatingOf]. */
    val recurringAll: List<RecurringEntity> = emptyList(),
) {
    /** A group's repeating expenses that are still on (running or paused), next first. */
    fun repeatingOf(groupId: Long): List<RecurringEntity> = recurringAll.filter { it.groupId == groupId && !it.deleted }.sortedBy { it.nextAt }

    /**
     * Members as the app shows them: first names only ("Rahul"), or first name plus the first word of the
     * last name when two people in a group share a first name ("Rahul Sharma", "Rahul Verma").
     */
    val members: List<MemberEntity> by lazy {
        val short = rawMembers.groupBy { it.groupId }.values.fold(HashMap<Long, String>()) { acc, ms -> acc.putAll(shortNames(ms)); acc }
        rawMembers.map { m -> short[m.id]?.let { m.copy(name = it) } ?: m }
    }
    private val rawMembersByGroup by lazy { rawMembers.groupBy { it.groupId } }
    fun rawMembersOf(groupId: Long): List<MemberEntity> = rawMembersByGroup[groupId].orEmpty()

    // ---- Kinds of space
    /** Normal groups that aren't hidden: what Home and the Groups tab list. */
    val listedGroups: List<GroupEntity> by lazy { groups.filter { it.kind == GroupKind.GROUP && !it.hidden } }
    /** Settled groups the user hid (and 1:1 spaces they hid). */
    val hiddenGroups: List<GroupEntity> by lazy { groups.filter { it.kind != GroupKind.PERSONAL && it.hidden } }
    /** Non-group spaces with one friend each. */
    val friends: List<GroupEntity> by lazy { groups.filter { it.kind == GroupKind.DIRECT && !it.hidden } }
    /** The "Just Me" space, if it exists. */
    val personal: GroupEntity? by lazy { groups.firstOrNull { it.kind == GroupKind.PERSONAL } }
    /** Everything you can add an expense to from a picker: listed groups, then friends. */
    val pickable: List<GroupEntity> by lazy { listedGroups + friends }

    /** Just me's row on Home: once something is in it, or when it's all there is. Its shortcut opens it either way. */
    val personalOnHome: GroupEntity? by lazy { personal?.takeIf { p -> pickable.isEmpty() || expenses.any { it.groupId == p.id } } }

    fun isDirect(groupId: Long) = group(groupId)?.kind == GroupKind.DIRECT
    fun isPersonal(groupId: Long) = group(groupId)?.kind == GroupKind.PERSONAL

    /** The friend in a 1:1 space. */
    fun friendOf(groupId: Long): MemberEntity? = membersOf(groupId).firstOrNull { !it.isMe }

    /** What to call a space: the friend's name for 1:1 spaces (on every phone), otherwise the group's name. */
    fun titleOf(g: GroupEntity): String = when (g.kind) {
        GroupKind.DIRECT -> friendOf(g.id)?.name ?: g.name
        GroupKind.PERSONAL -> app.splitr.str(app.splitr.R.string.just_me).ifEmpty { "Just me" }
        else -> g.name
    }
    fun titleOf(groupId: Long): String = group(groupId)?.let { titleOf(it) } ?: app.splitr.str(app.splitr.R.string.group).ifEmpty { "Group" }

    /** No one owes anything in this group. */
    fun isSettled(groupId: Long): Boolean = netBalances(groupId).values.all { it == 0L }
    /** Full stored name ("Rahul Kumar Sharma"), for places that want it. */
    fun fullName(memberId: Long): String = rawMembers.firstOrNull { it.id == memberId }?.name.orEmpty()

    /** What the app shows: deleted expenses and payments are hidden. */
    val expenses: List<ExpenseEntity> by lazy { allExpenses.filter { !it.deleted } }
    val settlements: List<SettlementEntity> by lazy { allSettlements.filter { !it.deleted } }
    private val sharesByExpense: Map<Long, List<ShareEntity>> by lazy { shares.groupBy { it.expenseId } }
    private val membersById: Map<Long, MemberEntity> by lazy { members.associateBy { it.id } }
    private val membersByGroup by lazy { members.groupBy { it.groupId } }
    private val expensesByGroup by lazy { expenses.groupBy { it.groupId } }
    private val settlementsByGroup by lazy { settlements.groupBy { it.groupId } }
    private val payerMembersByGroup by lazy {
        (rawMembers + removedMembers).groupBy { it.groupId }.mapValues { (_, members) ->
            members.associateBy { it.uuid }
        }
    }
    private val balancesByGroup = java.util.concurrent.ConcurrentHashMap<Long, Map<Long, Long>>()

    fun group(id: Long): GroupEntity? = groups.firstOrNull { it.id == id }
    fun member(id: Long): MemberEntity? = membersById[id]
    fun membersOf(groupId: Long): List<MemberEntity> = membersByGroup[groupId].orEmpty()
    fun me(groupId: Long): MemberEntity? = membersOf(groupId).firstOrNull { it.isMe }
    fun expensesOf(groupId: Long): List<ExpenseEntity> = expensesByGroup[groupId].orEmpty()
    fun settlementsOf(groupId: Long): List<SettlementEntity> = settlementsByGroup[groupId].orEmpty()
    fun sharesOf(expenseId: Long): List<ShareEntity> = sharesByExpense[expenseId].orEmpty()

    /** A name to start a sentence or stand alone: "You" for the phone's owner. */
    fun displayName(memberId: Long): String = member(memberId)?.let { if (it.isMe) Names.you else it.name } ?: Names.someone

    /** The same name further into a sentence: "you", not "You" ("Priya pays you"). */
    fun nameInSentence(memberId: Long): String = member(memberId)?.let { if (it.isMe) Names.youInSentence else it.name } ?: Names.someone

    /** "You pay Kavya" or "Priya pays you": who pays whom, worded for the person reading. */
    fun paysLine(from: Long, to: Long): String =
        if (member(from)?.isMe == true) app.splitr.str(app.splitr.R.string.you_pay_name, nameInSentence(to)).ifEmpty { "You pay ${nameInSentence(to)}" }
        else app.splitr.str(app.splitr.R.string.x_pays_x, displayName(from), nameInSentence(to)).ifEmpty { "${displayName(from)} pays ${nameInSentence(to)}" }

    /** Which members paid for this expense and how much each contributed in paise. Defaults to single payer [paidBy]. */
    fun payersOf(expense: ExpenseEntity): Map<Long, Long> {
        if (expense.splitMeta.isBlank()) return mapOf(expense.paidBy to expense.amount)
        return try {
            val root = JSONObject(expense.splitMeta)
            val payersObj = root.optJSONObject("payers")
            if (payersObj == null || payersObj.length() <= 1) {
                mapOf(expense.paidBy to expense.amount)
            } else {
                // Removed people included: someone who co-paid and was later removed still paid
                val membersByUuid = payerMembersByGroup[expense.groupId].orEmpty()
                val map = mutableMapOf<Long, Long>()
                val keys = payersObj.keys()
                while (keys.hasNext()) {
                    val uuid = keys.next()
                    val m = membersByUuid[uuid]
                    if (m != null) {
                        val amt = payersObj.optLong(uuid, 0L)
                        if (amt > 0L) map[m.id] = amt
                    }
                }
                if (map.isEmpty() || map.values.sum() != expense.amount) mapOf(expense.paidBy to expense.amount) else map
            }
        } catch (_: JSONException) {
            mapOf(expense.paidBy to expense.amount)
        }
    }

    /** True if more than one member contributed payment for this bill. */
    fun isMultiPayer(expense: ExpenseEntity): Boolean = payersOf(expense).size > 1

    /** Summary text of who paid: e.g. "You", "Aarav & Meera", or "Aarav + 2". */
    fun payerSummary(expense: ExpenseEntity): String {
        val payers = payersOf(expense)
        return when {
            payers.size <= 1 -> displayName(expense.paidBy)
            payers.size == 2 -> {
                val names = payers.keys.map { displayName(it) }
                "${names[0]} & ${names[1]}"
            }
            else -> {
                val primary = displayName(expense.paidBy)
                "$primary + ${payers.size - 1}"
            }
        }
    }

    /** Whether a member has no expenses or settlements and can be safely removed from the group. */
    fun canRemoveMember(groupId: Long, memberId: Long): Boolean {
        val m = member(memberId) ?: return false
        if (m.isMe || m.groupId != groupId) return false
        val inExpenses = expensesOf(groupId).any { e ->
            payersOf(e).containsKey(memberId) || sharesOf(e.id).any { it.memberId == memberId && it.amount > 0L }
        }
        val inSettlements = settlementsOf(groupId).any { s -> s.fromMember == memberId || s.toMember == memberId }
        return !inExpenses && !inSettlements
    }

    /** Positive = the group owes this member. Negative = this member owes the group. Supports multi-payer expenses. */
    fun netBalances(groupId: Long): Map<Long, Long> =
        balancesByGroup.computeIfAbsent(groupId, ::calculateBalances)

    private fun calculateBalances(groupId: Long): Map<Long, Long> {
        val net = HashMap<Long, Long>()
        membersOf(groupId).forEach { net[it.id] = 0L }
        for (e in expensesOf(groupId)) {
            if (e.splitMeta.isBlank()) {
                net[e.paidBy] = (net[e.paidBy] ?: 0L) + e.amount
            } else {
                for ((payerId, paidAmount) in payersOf(e)) {
                    net[payerId] = (net[payerId] ?: 0L) + paidAmount
                }
            }
            for (s in sharesOf(e.id)) {
                net[s.memberId] = (net[s.memberId] ?: 0L) - s.amount
            }
        }
        for (s in settlementsOf(groupId)) {
            net[s.fromMember] = (net[s.fromMember] ?: 0L) + s.amount
            net[s.toMember] = (net[s.toMember] ?: 0L) - s.amount
        }
        return java.util.Collections.unmodifiableMap(net)
    }

    fun myNet(groupId: Long): Long = me(groupId)?.let { netBalances(groupId)[it.id] } ?: 0L

    /** Who owes whom without simplification: each share owes payers proportionally, netted per pair. */
    fun rawDebts(groupId: Long): List<Transfer> {
        val owed = HashMap<Pair<Long, Long>, Long>()
        fun add(from: Long, to: Long, amount: Long) {
            if (from == to || amount == 0L) return
            owed[from to to] = (owed[from to to] ?: 0L) + amount
        }
        for (e in expensesOf(groupId)) {
            val payers = payersOf(e)
            val paidTotal = payers.values.sum()
            if (paidTotal <= 0L) continue
            val shares = sharesOf(e.id).filter { it.amount > 0L }.map { it.memberId to it.amount }
            // Each share is owed to the payers in proportion to what they paid, rounded so every
            // share is fully owed AND every payer gets back exactly what they paid (rounding each
            // share on its own lost or gained a paisa, so paying every debt never settled the group)
            for ((key, portion) in owedMatrix(shares, payers)) {
                val (debtor, payer) = key
                add(debtor, payer, portion)
            }
        }
        for (s in settlementsOf(groupId)) add(s.toMember, s.fromMember, s.amount)
        val result = ArrayList<Transfer>()
        val seen = HashSet<Pair<Long, Long>>()
        for ((pair, _) in owed) {
            val (a, b) = pair
            val key = if (a < b) a to b else b to a
            if (!seen.add(key)) continue
            val d = (owed[a to b] ?: 0L) - (owed[b to a] ?: 0L)
            if (d > 0) result += Transfer(a, b, d) else if (d < 0) result += Transfer(b, a, -d)
        }
        return result.sortedByDescending { it.amount }
    }

    /** The fewest payments that settle everyone: repeatedly match the biggest debtor with the biggest creditor. */
    fun simplifiedDebts(groupId: Long): List<Transfer> = simplify(netBalances(groupId))

    /** Your overall position across every group: (you're owed, you owe). */
    fun myTotals(): Pair<Long, Long> {
        var owed = 0L
        var owe = 0L
        for (g in groups) {
            val n = myNet(g.id)
            if (n > 0) owed += n else owe += -n
        }
        return owed to owe
    }

    /**
     * How much of a group's debt has been paid back, 0 to 1: payments recorded against what's
     * still left in the fewest-payments plan. 1 when nothing was ever owed.
     */
    fun settledFraction(groupId: Long): Float {
        val paid = settlementsOf(groupId).sumOf { it.amount }
        val left = simplifiedDebts(groupId).sumOf { it.amount }
        return if (paid + left <= 0L) 1f else paid.toFloat() / (paid + left)
    }

    /** One person and an amount, for "Suraj owes you ₹870.83". */
    data class Pending(val name: String, val amount: Long)

    /**
     * Who owes you and whom you owe, across every listed group and friend, from each group's
     * fewest-payments plan. The same name in two groups counts as one person (case ignored);
     * largest first. Hidden groups and the personal space are left out.
     */
    fun pending(): Pair<List<Pending>, List<Pending>> {
        val inn = LinkedHashMap<String, Pending>()
        val out = LinkedHashMap<String, Pending>()
        fun add(map: MutableMap<String, Pending>, name: String, amount: Long) {
            val key = name.trim().lowercase()
            val was = map[key]
            map[key] = Pending(was?.name ?: name.trim(), (was?.amount ?: 0L) + amount)
        }
        for (g in pickable) {
            val me = me(g.id)?.id ?: continue
            for (t in simplifiedDebts(g.id)) {
                if (t.to == me) add(inn, displayName(t.from), t.amount)
                else if (t.from == me) add(out, displayName(t.to), t.amount)
            }
        }
        return inn.values.sortedByDescending { it.amount } to out.values.sortedByDescending { it.amount }
    }

    /** How much of a group's spending was your share. */
    fun myShareOf(groupId: Long): Long {
        val me = me(groupId) ?: return 0L
        return expensesOf(groupId).sumOf { e -> sharesOf(e.id).filter { it.memberId == me.id }.sumOf { it.amount } }
    }

    /** Your share of a single expense. */
    fun myShareOfExpense(expense: ExpenseEntity): Long {
        val me = me(expense.groupId) ?: return 0L
        return sharesOf(expense.id).filter { it.memberId == me.id }.sumOf { it.amount }
    }

    /**
     * Search: the words appear in the title, note, place, group, or category, or the query is an amount
     * ("2400", "₹2,400.50") equal to the expense's rupee amount or its original foreign amount.
     */
    fun expenseMatches(e: ExpenseEntity, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        if (e.title.contains(q, ignoreCase = true) || e.note.contains(q, ignoreCase = true) || e.place.contains(q, ignoreCase = true) ||
            titleOf(e.groupId).contains(q, ignoreCase = true) || e.sub.name.contains(q, ignoreCase = true) ||
            e.mainCategory.name.contains(q, ignoreCase = true)
        ) return true
        val amount = Money.parse(q) ?: return false
        return e.amount == amount || (e.currency != "INR" && e.origAmount == amount)
    }

    fun spendOf(groupId: Long): Long = expensesOf(groupId).sumOf { it.amount }

    /** 0..∞ share of the budget used, or null when the group has no budget. */
    fun budgetUsed(groupId: Long): Float? {
        val b = group(groupId)?.budget ?: return null
        if (b <= 0) return null
        return spendOf(groupId).toFloat() / b
    }

    /** What an expense meant for you: positive = you lent, negative = you borrowed. */
    fun myImpact(expense: ExpenseEntity): Long {
        val me = me(expense.groupId) ?: return 0L
        val myPaid = payersOf(expense)[me.id] ?: 0L
        val myShare = sharesOf(expense.id).filter { it.memberId == me.id }.sumOf { it.amount }
        return myPaid - myShare
    }
}

/**
 * Splits [amount] between [weights] (id → weight, all ≥ 0) in proportion, exactly: the parts add
 * up to [amount], computed in BigInteger so large amounts can't overflow.
 */
fun proportionalExact(amount: Long, weights: Map<Long, Long>): Map<Long, Long> {
    val total = weights.values.sum()
    if (total <= 0L || weights.isEmpty()) return emptyMap()
    val a = java.math.BigInteger.valueOf(amount)
    val t = java.math.BigInteger.valueOf(total)
    val floors = LinkedHashMap<Long, Long>()
    val remainders = ArrayList<Pair<Long, java.math.BigInteger>>()
    for ((id, w) in weights) {
        val qr = a.multiply(java.math.BigInteger.valueOf(w)).divideAndRemainder(t)
        floors[id] = qr[0].toLong(); remainders += id to qr[1]
    }
    var left = amount - floors.values.sum()
    for ((id, _) in remainders.sortedByDescending { it.second }) {
        if (left <= 0L) break
        floors[id] = floors.getValue(id) + 1; left--
    }
    return floors
}

/**
 * Who owes which payer for one bill: rows are shares (member, amount), columns are payers
 * (member, paid). Cells are proportional (share × paid ÷ total) and rounded so each row adds up
 * to its share and each column to its payment, exactly. Computed in BigInteger, so large bills
 * can't overflow. Cells where someone "owes" themselves are left out of the result.
 * If the shares and payments don't add up to the same total (damaged data), each share is
 * split on its own instead.
 */
fun owedMatrix(shares: List<Pair<Long, Long>>, payers: Map<Long, Long>): Map<Pair<Long, Long>, Long> {
    val total = payers.values.sum()
    val out = LinkedHashMap<Pair<Long, Long>, Long>()
    fun put(debtor: Long, payer: Long, amount: Long) {
        if (debtor == payer || amount == 0L) return
        out[debtor to payer] = (out[debtor to payer] ?: 0L) + amount
    }
    if (total <= 0L || shares.isEmpty()) return out
    if (shares.sumOf { it.second } != total) {
        for ((m, amt) in shares) proportionalExact(amt, payers).forEach { (p, v) -> put(m, p, v) }
        return out
    }
    val cols = payers.entries.toList()
    val t = java.math.BigInteger.valueOf(total)
    val cell = Array(shares.size) { LongArray(cols.size) }
    val rest = ArrayList<Triple<Int, Int, java.math.BigInteger>>()
    for ((i, row) in shares.withIndex()) for ((j, col) in cols.withIndex()) {
        val qr = java.math.BigInteger.valueOf(row.second).multiply(java.math.BigInteger.valueOf(col.value)).divideAndRemainder(t)
        cell[i][j] = qr[0].toLong(); rest += Triple(i, j, qr[1])
    }
    val rowLeft = LongArray(shares.size) { i -> shares[i].second - cell[i].sum() }
    val colLeft = LongArray(cols.size) { j -> cols[j].value - shares.indices.sumOf { cell[it][j] } }
    // Hand out the missing paise to the cells closest to the next paisa, keeping both totals exact
    for ((i, j, _) in rest.sortedByDescending { it.third }) {
        if (rowLeft[i] > 0 && colLeft[j] > 0) { cell[i][j]++; rowLeft[i]--; colLeft[j]-- }
    }
    // Anything still missing (rare): any cell whose row and column both need it
    for (i in shares.indices) for (j in cols.indices) {
        val n = minOf(rowLeft[i], colLeft[j])
        if (n > 0) { cell[i][j] += n; rowLeft[i] -= n; colLeft[j] -= n }
    }
    for ((i, row) in shares.withIndex()) for ((j, col) in cols.withIndex()) put(row.first, col.key, cell[i][j])
    return out
}

/**
 * End of the comparison window for "vs last period": as far into the previous period as we are
 * into this one, so a partly-gone month is compared with the same days of last month (not all
 * of it). Never runs past [currentStart].
 */
fun likeForLikeEnd(currentStart: Long, now: Long, previousStart: Long): Long =
    minOf(previousStart + (now - currentStart).coerceAtLeast(0L), currentStart)

fun simplify(net: Map<Long, Long>): List<Transfer> {
    val creditors = net.filter { it.value > 0 }.map { it.key to it.value }.sortedByDescending { it.second }.toMutableList()
    val debtors = net.filter { it.value < 0 }.map { it.key to -it.value }.sortedByDescending { it.second }.toMutableList()
    val result = ArrayList<Transfer>()
    while (creditors.isNotEmpty() && debtors.isNotEmpty()) {
        creditors.sortByDescending { it.second }
        debtors.sortByDescending { it.second }
        val (c, cAmt) = creditors[0]
        val (d, dAmt) = debtors[0]
        val pay = minOf(cAmt, dAmt)
        if (pay > 0) result += Transfer(d, c, pay)
        if (cAmt - pay == 0L) creditors.removeAt(0) else creditors[0] = c to cAmt - pay
        if (dAmt - pay == 0L) debtors.removeAt(0) else debtors[0] = d to dAmt - pay
    }
    return result
}

/** Split a total equally in paise; the leftover paise go to the first people so the sum is exact. */
fun splitEqually(total: Long, count: Int): List<Long> {
    if (count <= 0) return emptyList()
    val base = total / count
    val extra = (total % count).toInt()
    return List(count) { i -> base + if (i < extra) 1 else 0 }
}

object Money {
    /** Largest amount Splitr accepts: ₹1,000 crore. Keeps every sum far from Long overflow. */
    const val MAX_PAISE = 1_000_000_000_000L

    /** ₹12,480 or ₹12,34,567.50 (Indian digit grouping, the same on every device). */
    fun format(paise: Long): String {
        val a = abs(paise)
        val rupees = indianGroups(a / 100)
        val text = if (a % 100 == 0L) rupees else rupees + "." + (a % 100).toString().padStart(2, '0')
        return (if (paise < 0) "−₹" else "₹") + text
    }

    /** 1234567 → "12,34,567": the last three digits, then groups of two. Plain integer maths, so no
     *  phone's number formatter (or rounding through a Double) can change it. */
    fun indianGroups(n: Long): String {
        val s = n.toString()
        if (s.length <= 3) return s
        val head = s.dropLast(3)
        val tail = s.takeLast(3)
        val pairs = head.reversed().chunked(2).joinToString(",").reversed()
        return "$pairs,$tail"
    }

    /** Compact form for chart labels: ₹5.4k, ₹1.2L */
    fun short(paise: Long): String {
        val r = abs(paise) / 100.0
        val body = when {
            r >= 10_000_000 -> trim(r / 10_000_000) + "Cr"
            r >= 100_000 -> trim(r / 100_000) + "L"
            r >= 1_000 -> trim(r / 1_000) + "k"
            else -> r.toLong().toString()
        }
        return "₹$body"
    }

    private fun trim(v: Double): String {
        val s = String.format(Locale.US, "%.1f", v)
        return if (s.endsWith(".0")) s.dropLast(2) else s
    }

    /** Parse "1,250.5" style user input into paise; null if not a positive amount. */
    fun parse(input: String): Long? {
        val clean = input.replace(",", "").replace("₹", "").trim()
        // Digits and one decimal point only: no "1e5", no signs (BigDecimal would accept both)
        if (!clean.matches(Regex("[0-9]*\\.?[0-9]*")) || clean.none { it.isDigit() }) return null
        val v = clean.toBigDecimalOrNull() ?: return null
        val paise = v.movePointRight(2).setScale(0, java.math.RoundingMode.HALF_UP)
        // Too large to be a real bill (and past this, sums could overflow): reject, never wrap
        if (paise > java.math.BigDecimal.valueOf(MAX_PAISE)) return null
        return paise.toLong()
    }

    /** Like [parse] but allows a leading minus, for adjustments. */
    fun parseSigned(input: String): Long? {
        val t = input.trim()
        if (t.isEmpty() || t == "-" || t == "−" || t == "+") return 0L
        val neg = t.startsWith("-") || t.startsWith("−")
        val v = parse(t.trimStart('-', '−', '+')) ?: return null
        return if (neg) -v else v
    }

    fun toInput(paise: Long): String =
        if (paise % 100 == 0L) (paise / 100).toString() else String.format(Locale.US, "%.2f", paise / 100.0)
}

// ---------------------------------------------------------------- Group types & presets

/**
 * Group types and their avatar presets. A group stores its preset id in `icon`.
 * Colours: [bg]/[accent] are the preset's own; [ink] is the accent deepened just enough to read on [bg];
 * [nightBg]/[nightInk] are the dark-mode pair (accent tint on the night panel, lifted accent).
 */
object GroupPresets {
    data class Preset(
        val id: String, val label: String, val emoji: String, val type: String,
        val bg: Long, val accent: Long, val ink: Long, val nightBg: Long, val nightInk: Long,
    )
    data class Type(val name: String, val presets: List<Preset>)

    const val DEFAULT = "flatmates"

    val types: List<Type> = listOf(
        Type(
            "Living & home",
            listOf(
                Preset("flatmates", "Flatmates / apartment", "🏠", "Living & home", 0xFFEFF6FF, 0xFF3B82F6, 0xFF397DEC, 0xFF1D3045, 0xFF4B8CF7),
                Preset("couple", "Couple / partner", "❤️", "Living & home", 0xFFFFF1F2, 0xFFF43F5E, 0xFFEA3C5A, 0xFF422227, 0xFFF54E6B),
                Preset("family", "Family & home", "🏡", "Living & home", 0xFFECFDF5, 0xFF10B981, 0xFF0D9467, 0xFF153B2E, 0xFF10B981),
                Preset("pg_hostel", "PG / hostel gang", "🛏️", "Living & home", 0xFFF5F3FF, 0xFF8B5CF6, 0xFF8B5CF6, 0xFF2D2845, 0xFF9E76F7),
            ),
        ),
        Type(
            "Trips & vacations",
            listOf(
                Preset("beach_trip", "Beach / Goa trip", "🏖️", "Trips & vacations", 0xFFECFEFF, 0xFF06B6D4, 0xFF0592AA, 0xFF133A3E, 0xFF06B6D4),
                Preset("road_trip", "Road trip", "🚗", "Trips & vacations", 0xFFFFF7ED, 0xFFF97316, 0xFFD16112, 0xFF432D18, 0xFFF97316),
                Preset("mountains_trek", "Mountains & trek", "⛰️", "Trips & vacations", 0xFFF0FDF4, 0xFF16A34A, 0xFF149644, 0xFF163623, 0xFF16A34A),
                Preset("flight_trip", "International / flight", "✈️", "Trips & vacations", 0xFFF0F9FF, 0xFF0284C7, 0xFF0284C7, 0xFF12303C, 0xFF2093CE),
                Preset("camping", "Camping & nature", "⛺", "Trips & vacations", 0xFFFEFCE8, 0xFFCA8A04, 0xFFB27904, 0xFF3A3115, 0xFFCA8A04),
                Preset("staycation", "Weekend staycation", "🏨", "Trips & vacations", 0xFFFAF5FF, 0xFF9333EA, 0xFF9333EA, 0xFF2F2043, 0xFFAD64EF),
            ),
        ),
        Type(
            "Food, drinks & hangouts",
            listOf(
                Preset("weekend_party", "Night out & drinks", "🍻", "Food, drinks & hangouts", 0xFFFEF3C7, 0xFFD97706, 0xFFBF6905, 0xFF3D2D15, 0xFFD97706),
                Preset("foodie_gang", "Foodie squad", "🍕", "Food, drinks & hangouts", 0xFFFEF2F2, 0xFFEF4444, 0xFFE54141, 0xFF412322, 0xFFF05353),
                Preset("coffee_chai", "Chai & coffee runs", "☕", "Food, drinks & hangouts", 0xFFFDF8F6, 0xFF9A3412, 0xFF9A3412, 0xFF302018, 0xFFBA755E),
                Preset("house_party", "House party", "🪩", "Food, drinks & hangouts", 0xFFFDF4FF, 0xFFD946EF, 0xFFC840DC, 0xFF3D2444, 0xFFDB4DF0),
            ),
        ),
        Type(
            "Work, sports & events",
            listOf(
                Preset("office_team", "Office / work lunch", "💼", "Work, sports & events", 0xFFF8FAFC, 0xFF475569, 0xFF475569, 0xFF202729, 0xFF7B8593),
                Preset("sports_turf", "Turf & sports club", "🏸", "Work, sports & events", 0xFFF0FDF4, 0xFF22C55E, 0xFF1A9647, 0xFF183D27, 0xFF22C55E),
                Preset("birthday_gift", "Birthday / group gift", "🎂", "Work, sports & events", 0xFFFFF1F2, 0xFFE11D48, 0xFFE11D48, 0xFF3F1B22, 0xFFE74A6D),
                Preset("wedding_event", "Wedding / bachelor trip", "🥂", "Work, sports & events", 0xFFFFFBEB, 0xFFF59E0B, 0xFFB07208, 0xFF433516, 0xFFF59E0B),
                Preset("concert_festival", "Concert & movies", "🎟️", "Work, sports & events", 0xFFEEF2FF, 0xFF4F46E5, 0xFF4F46E5, 0xFF212442, 0xFF807AEC),
                Preset("shared_subs", "Shared subscriptions", "📺", "Work, sports & events", 0xFFF3E8FF, 0xFF7E22CE, 0xFF7E22CE, 0xFF2B1C3D, 0xFFA769DE),
            ),
        ),
    )

    private val byId: Map<String, Preset> = types.flatMap { it.presets }.associateBy { it.id }
    val all: List<Preset> get() = types.flatMap { it.presets }

    fun of(id: String): Preset? = byId[id]

    /** Older versions' six group icons. */
    private val legacy = mapOf(
        "trip" to "beach_trip", "home" to "flatmates", "food" to "foodie_gang",
        "trek" to "mountains_trek", "party" to "house_party",
    )

    /** True for a trip group (any preset under Trips & vacations), where tolls and day-by-day spending matter. */
    fun isTrip(group: GroupEntity): Boolean = resolve(group.icon, group.name).type == TRIPS

    /** What kind of group this is, in words ("Road trip", "Flatmates / apartment"). */
    fun labelOf(group: GroupEntity): String = resolve(group.icon, group.name).label

    const val TRIPS = "Trips & vacations"

    /** The preset for a stored icon: a current id, an old icon name, or a guess from the group's name. */
    fun resolve(icon: String, groupName: String): Preset =
        byId[icon] ?: byId[legacy[icon] ?: suggest(groupName) ?: DEFAULT] ?: byId.getValue(DEFAULT)

    private val keywords: Map<String, List<String>> = linkedMapOf(
        "wedding_event" to listOf("wedding", "shaadi", "bachelor", "bachelorette", "sangeet"),
        "beach_trip" to listOf("goa", "gokarna", "pondicherry", "pondy", "varkala", "andaman", "bali", "phuket", "maldives", "beach", "island"),
        "mountains_trek" to listOf("manali", "kasol", "ladakh", "leh", "spiti", "rishikesh", "coorg", "ooty", "munnar", "wayanad", "kodai", "kodaikanal", "chikmagalur", "himachal", "kashmir", "trek", "hills", "mountain"),
        "road_trip" to listOf("road trip", "roadtrip", "drive", "highway", "bike trip", "ride"),
        "flight_trip" to listOf("trip", "vacation", "holiday", "tour", "europe", "dubai", "vietnam", "thailand", "japan", "singapore"),
        "flatmates" to listOf("flat", "apartment", "house", "roomies", "flatmates", "roommates", "bhk", "society", "home"),
        "couple" to listOf("couple", "bae", "us", "home expenses", "partner", "hubby", "wifey"),
        "office_team" to listOf("office", "team", "work", "colleagues", "offsite", "project"),
        "sports_turf" to listOf("badminton", "cricket", "football", "turf", "pickleball", "playo", "box cricket", "gym", "cult"),
        "weekend_party" to listOf("party", "drinks", "friday", "saturday", "night out", "pub", "club", "booze", "scenes"),
        "birthday_gift" to listOf("birthday", "bday", "farewell", "gift", "surprise", "anniversary"),
        "shared_subs" to listOf("netflix", "spotify", "prime", "youtube", "family plan", "subscription"),
    )

    private val rules: List<Pair<String, Regex>> by lazy {
        val all = keywords.flatMap { (id, words) -> words.map { id to it } }
        (all.filter { ' ' in it.second } + all.filter { ' ' !in it.second }).map { (id, w) ->
            id to Regex("(?<![a-z0-9])" + Regex.escape(w) + if (w.length <= 4) "s?(?![a-z])" else "")
        }
    }

    /** A preset id suggested by the group's name, or null when nothing fits (keep the current choice). */
    fun suggest(groupName: String): String? {
        val text = groupName.trim().lowercase()
        if (text.isEmpty()) return null
        return rules.firstOrNull { it.second.containsMatchIn(text) }?.first
    }
}

/** The words for "you" and "someone", from strings.xml (English when there are no resources, as in tests). */
object Names {
    val you: String get() = app.splitr.str(app.splitr.R.string.you).ifEmpty { "You" }
    val youInSentence: String get() = app.splitr.str(app.splitr.R.string.you_lower).ifEmpty { "you" }
    val someone: String get() = app.splitr.str(app.splitr.R.string.someone).ifEmpty { "Someone" }
}

/** First names, with the first word of the last name added only where two people share a first name. */
fun shortNames(members: List<MemberEntity>): Map<Long, String> {
    val parts = members.associate { it.id to it.name.trim().split(Regex("\\s+")).filter { p -> p.isNotEmpty() } }
    val first = parts.mapValues { (_, p) -> p.firstOrNull().orEmpty() }
    val clashes = first.values.groupingBy { it.lowercase() }.eachCount()
    return parts.mapValues { (id, p) ->
        val f = first.getValue(id)
        when {
            f.isEmpty() -> Names.someone
            (clashes[f.lowercase()] ?: 0) > 1 && p.size > 1 -> "$f ${p[1]}"
            else -> f
        }
    }
}

/** "1 member", "3 members", "2 people". */
/** Longest group name, so headers, cards and reports stay tidy (a full sentence fits in a description instead). */
const val GROUP_NAME_MAX = 32

/** Longest person name: fits avatars, cards, QR images and reports. */
const val PERSON_NAME_MAX = 40

/** Longest expense title (a longer description belongs in the note). */
const val EXPENSE_TITLE_MAX = 80

/** Trims, collapses spaces and caps a person's name at [PERSON_NAME_MAX]. */
fun cleanPersonName(input: String): String = input.trim().replace(Regex("\\s+"), " ").take(PERSON_NAME_MAX).trim()

/** Trims, collapses spaces and caps a typed group name at [GROUP_NAME_MAX]. */
fun cleanGroupName(input: String): String = input.trim().replace(Regex("\\s+"), " ").take(GROUP_NAME_MAX).trim()

fun plural(n: Int, one: String, many: String = one + "s"): String = "$n ${if (n == 1) one else many}"

/** "Today", "Yesterday", otherwise the date in [pattern] (adding the year if not the current year). */
fun friendlyDay(ms: Long, pattern: String = "EEE, d MMM"): String {
    val c = java.util.Calendar.getInstance()
    val currentYear = c.get(java.util.Calendar.YEAR)
    val today = currentYear * 1000 + c.get(java.util.Calendar.DAY_OF_YEAR)
    c.add(java.util.Calendar.DAY_OF_YEAR, -1)
    val yesterday = c.get(java.util.Calendar.YEAR) * 1000 + c.get(java.util.Calendar.DAY_OF_YEAR)
    c.timeInMillis = ms
    val targetYear = c.get(java.util.Calendar.YEAR)
    val day = targetYear * 1000 + c.get(java.util.Calendar.DAY_OF_YEAR)
    val effectivePattern = if (targetYear != currentYear && !pattern.contains('y')) "$pattern yyyy" else pattern
    return when (day) {
        today -> "Today"
        yesterday -> "Yesterday"
        else -> java.text.SimpleDateFormat(effectivePattern, java.util.Locale.getDefault()).format(java.util.Date(ms))
    }
}

/** Title Case for labels: "send group file" → "Send Group File", keeping short joining words lower-case. */
fun String.titleCase(): String {
    val small = setOf("a", "an", "and", "as", "at", "by", "for", "from", "in", "of", "on", "or", "the", "to", "via", "with")
    return split(" ").mapIndexed { i, w ->
        if (i > 0 && w.lowercase() in small) w.lowercase() else w.replaceFirstChar { it.titlecase() }
    }.joinToString(" ")
}

// ---------------------------------------------------------------- Categories

/**
 * Two-level expense categories: 6 categories, each with its subcategories.
 * Expenses store a subcategory id (e.g. "groceries"). Expenses saved by older versions
 * stored a flat name ("Food", "Travel"…); [resolve] maps those on the fly.
 */
object Categories {
    data class Sub(val id: String, val name: String, val emoji: String, val mainId: String)
    data class Main(val id: String, val name: String, val short: String, val emoji: String, val subs: List<Sub>)

    const val DEFAULT = "uncategorized"

    val mains: List<Main> = listOf(
        Main(
            "food_drink", "Food & drink", "Food", "🍽️",
            listOf(
                Sub("groceries", "Groceries", "🛒", "food_drink"),
                Sub("dining_out", "Dining out", "🍕", "food_drink"),
                Sub("food_delivery", "Food delivery", "🛵", "food_drink"),
                Sub("coffee_bakery", "Coffee & bakery", "☕", "food_drink"),
                Sub("drinks_nightlife", "Drinks & nightlife", "🍻", "food_drink"),
                Sub("snacks", "Snacks", "🍿", "food_drink"),
            ),
        ),
        Main(
            "housing_utilities", "Home & utilities", "Home", "🏠",
            listOf(
                Sub("rent", "Rent", "🔑", "housing_utilities"),
                Sub("electricity", "Electricity", "⚡", "housing_utilities"),
                Sub("water", "Water", "💧", "housing_utilities"),
                Sub("cooking_gas", "Cooking gas", "🔥", "housing_utilities"),
                Sub("wifi_broadband", "Wi-Fi & broadband", "🛜", "housing_utilities"),
                Sub("maintenance", "Maintenance & society fees", "🏢", "housing_utilities"),
                Sub("maid_help", "Maid & domestic help", "🧹", "housing_utilities"),
                Sub("household_supplies", "Household supplies", "🧻", "housing_utilities"),
                Sub("furniture_appliances", "Furniture & appliances", "🛋️", "housing_utilities"),
            ),
        ),
        Main(
            "travel_transport", "Travel & transport", "Travel", "🚕",
            listOf(
                Sub("cabs_rideshare", "Cabs & rideshare", "🚖", "travel_transport"),
                Sub("auto_public_transit", "Auto & public transit", "🛺", "travel_transport"),
                Sub("fuel", "Fuel", "⛽", "travel_transport"),
                Sub("parking_tolls", "Parking, tolls & fines", "🅿️", "travel_transport"),
                Sub("flights", "Flights", "✈️", "travel_transport"),
                Sub("trains_buses", "Trains & buses", "🚆", "travel_transport"),
                Sub("hotels_stays", "Hotels & stays", "🏨", "travel_transport"),
                Sub("vehicle_rental", "Vehicle rental", "🛵", "travel_transport"),
                Sub("vehicle_service", "Vehicle service & repairs", "🛠️", "travel_transport"),
            ),
        ),
        Main(
            "entertainment_social", "Entertainment & outings", "Outings", "🎉",
            listOf(
                Sub("movies_shows", "Movies & shows", "🎬", "entertainment_social"),
                Sub("events_concerts", "Events & concerts", "🎟️", "entertainment_social"),
                Sub("sports_turf", "Sports & turf booking", "⚽", "entertainment_social"),
                Sub("games_bowling", "Games & bowling", "🎳", "entertainment_social"),
                Sub("activities_tours", "Activities & tours", "🎢", "entertainment_social"),
                Sub("party_supplies", "Party supplies", "🎈", "entertainment_social"),
            ),
        ),
        Main(
            "subscriptions_services", "Subscriptions & services", "Services", "📱",
            listOf(
                Sub("streaming", "Streaming services", "📺", "subscriptions_services"),
                Sub("music_apps", "Music & apps", "🎧", "subscriptions_services"),
                Sub("laundry", "Laundry & dry cleaning", "👕", "subscriptions_services"),
                Sub("repairs", "Repairs & handyman", "🔧", "subscriptions_services"),
            ),
        ),
        Main(
            "general_other", "Other & miscellaneous", "Other", "📦",
            listOf(
                Sub("temples_offerings", "Temples & offerings", "🛕", "general_other"),
                Sub("gifts", "Gifts & celebrations", "🎁", "general_other"),
                Sub("medical", "Medical & pharmacy", "💊", "general_other"),
                Sub("pet_care", "Pet care", "🐾", "general_other"),
                Sub("taxes_fees", "Taxes & fees", "🧾", "general_other"),
                Sub("settle_up", "Settle up / payment", "💸", "general_other"),
                Sub("uncategorized", "General / uncategorized", "🏷️", "general_other"),
            ),
        ),
    )

    private val subsById: Map<String, Sub> = mains.flatMap { it.subs }.associateBy { it.id }
    private val mainsById: Map<String, Main> = mains.associateBy { it.id }
    val allSubs: List<Sub> get() = mains.flatMap { it.subs }

    fun sub(id: String): Sub? = subsById[id]
    fun main(id: String): Main? = mainsById[id]
    fun mainOf(subId: String): Main = mainsById.getValue(subsById[subId]?.mainId ?: "general_other")

    /** Older versions' flat categories, used when the description gives no better answer. */
    private val legacy = mapOf(
        "Food" to "dining_out", "Travel" to "cabs_rideshare", "Stay" to "hotels_stays",
        "Fun" to "activities_tours", "Shopping" to DEFAULT, "Bills" to DEFAULT, "Other" to DEFAULT,
    )

    /** The subcategory for a stored value: a current id, or an old flat name re-read from the description. */
    fun resolve(stored: String, title: String): Sub {
        subsById[stored]?.let { return it }
        val key = stored + "\u0000" + title
        legacyCache[key]?.let { return it }
        val id = CategoryGuess.of(title) ?: legacy[stored] ?: DEFAULT
        return subsById.getValue(id).also { legacyCache[key] = it }
    }

    private val legacyCache = java.util.concurrent.ConcurrentHashMap<String, Sub>()
}

/** This expense's subcategory (handles values saved by older versions). */
val ExpenseEntity.sub: Categories.Sub get() = Categories.resolve(category, title)

/** This expense's top-level category. */
val ExpenseEntity.mainCategory: Categories.Main get() = Categories.mainOf(sub.id)

/**
 * Detects a subcategory from the description, ported from the keyword dictionary:
 * specific brands and utilities first, generic terms last. Each keyword matches as a whole word or phrase,
 * case-insensitively, and longer phrases are tried first ("water can" before "water").
 */
object CategoryGuess {
    private val keywords: Map<String, List<String>> = linkedMapOf(
        "groceries" to listOf(
            "blinkit", "zepto", "instamart", "bigbasket", "dmart", "reliance smart", "more supermarket", "nature's basket", "ratnadeep",
            "ullas", "grocery", "groceries", "supermarket", "veggies", "vegetables", "fruits", "milk", "eggs", "bread", "curd", "paneer",
            "meat", "chicken", "mutton", "fish", "kirana", "provisions",
        ),
        "food_delivery" to listOf(
            "swiggy", "zomato", "eatsure", "box8", "magicpin", "dominos", "domino's", "pizza hut", "ovenstory", "faasos", "behrouz",
            "delivery", "order in", "takeout", "takeaway",
        ),
        "coffee_bakery" to listOf(
            "starbucks", "third wave", "blue tokai", "ccd", "cafe coffee day", "tim hortons", "chaayos", "chai point", "hatti kaapi",
            "theobroma", "glen's", "ammaji", "iyengar", "bakery", "coffee", "chai", "tea", "cafe", "pastry", "croissant", "donut",
        ),
        "drinks_nightlife" to listOf(
            "toit", "byg brewski", "social", "pub", "bar", "brewery", "microbrewery", "club", "drinks", "beer", "alcohol", "liquor",
            "wine", "whiskey", "vodka", "gin", "rum", "cocktails", "mrp", "tonique", "madhuloka", "theka", "booze",
        ),
        "dining_out" to listOf(
            "mcdonald's", "mcdonalds", "kfc", "burger king", "subway", "taco bell", "truffles", "meghana", "empire", "rameshwaram",
            "vidyarthi", "mtr", "nandhana", "barbeque nation", "chili's", "restaurant", "dinner", "lunch", "breakfast", "brunch", "buffet",
            "biryani", "pizza", "burger", "dosa", "thali", "dhaba", "eatery", "dineout", "eazyDiner",
        ),
        "snacks" to listOf(
            "baskin robbins", "naturals", "ibaco", "corner house", "haldiram", "samosa", "chaat", "pani puri", "ice cream", "snacks",
            "chips", "munchies", "popcorn", "chocolate", "sweets", "mithai", "poha", "jalebi", "jilebi", "pakoda", "pakora", "pakodas", "bajji", "bhaji", "vada", "vada pav", "kachori", "dhokla", "sev puri", "bhel", "bhel puri", "mirchi bajji",
        ),
        "rent" to listOf(
            "rent", "house rent", "flat rent", "pg rent", "security deposit", "advance", "landlord", "nobroker", "nestaway", "stanza",
        ),
        "electricity" to listOf(
            "bescom", "msedcl", "tata power", "adani electricity", "bses", "tneb", "tsspdcl", "cesc", "uppcl", "kseb", "electricity",
            "power bill", "current bill", "eb bill", "electric bill",
        ),
        "water" to listOf(
            "bwssb", "delhi jal board", "water bill", "water tanker", "bisleri", "water can", "drinking water", "aquaguard", "ro service",
            "water",
        ),
        "cooking_gas" to listOf(
            "indane", "hp gas", "bharat gas", "gail", "mahanagar gas", "igl", "adani gas", "lpg", "cylinder", "cooking gas", "piped gas",
            "gas bill",
        ),
        "wifi_broadband" to listOf(
            "jiofiber", "jio fiber", "airtel xstream", "act fibernet", "act broadband", "hathway", "excitel", "bsnl", "tata play fiber",
            "you broadband", "wifi", "wi-fi", "broadband", "internet", "router", "jio", "airtel", "vi",
        ),
        "maintenance" to listOf(
            "mygate", "adda", "nobrokerhood", "apnacomplex", "maintenance", "society bill", "society fee", "association fee",
            "sinking fund", "garbage", "trash",
        ),
        "maid_help" to listOf(
            "maid", "cook", "cleaner", "cleaning", "bai", "househelp", "domestic help", "didi", "sweeper", "car wash", "ironing",
            "presswala",
        ),
        "household_supplies" to listOf(
            "vim", "lizol", "harpic", "surf excel", "ariel", "tide", "dettol", "odomos", "hit", "garbage bags", "tissue", "toilet paper",
            "foil", "detergent", "phenyl", "floor cleaner", "mop", "broom", "sponge", "toothpaste", "soap", "handwash", "consumables",
        ),
        "furniture_appliances" to listOf(
            "ikea", "pepperfry", "urban ladder", "furlenco", "rentomojo", "wakefit", "home centre", "croma", "reliance digital",
            "vijay sales", "furniture", "sofa", "mattress", "bed", "chair", "table", "fridge", "washing machine", "microwave", "mixer",
            "geyser", "ac", "cooler", "curtains", "decor",
        ),
        "cabs_rideshare" to listOf(
            "uber", "ola", "rapido", "namma yatri", "blusmart", "indrive", "meru", "cab", "taxi", "airport cab", "drop", "pickup",
        ),
        "auto_public_transit" to listOf(
            "bmrc", "namma metro", "dmrc", "mumbai metro", "chennai metro", "bmtc", "best bus", "dtc", "local train", "auto", "rickshaw",
            "tuk tuk", "metro", "bus pass", "share auto",
        ),
        "fuel" to listOf(
            "indian oil", "iocl", "bharat petroleum", "bpcl", "hpcl", "hindustan petroleum", "shell", "nayara", "jio-bp", "petrol",
            "diesel", "cng", "fuel", "ev charging", "ather grid", "tata power ez", "statiq", "zeon",
        ),
        "parking_tolls" to listOf(
            "fastag", "nhai", "park+", "parking", "toll", "valet", "fine", "challan", "penalty", "traffic penalty", "traffic fine", "e-challan", "speeding", "overspeeding",
        ),
        "flights" to listOf(
            "indigo", "air india", "vistara", "akasa", "spicejet", "airasia", "emirates", "lufthansa", "qatar airways", "skyscanner",
            "flight", "airline", "airfare", "baggage",
        ),
        "trains_buses" to listOf(
            "irctc", "redbus", "abhibus", "ksrtc", "msrtc", "upsrtc", "zingbus", "intracity", "vande bharat", "shatabdi", "rajdhani",
            "train", "railway", "tatkal", "sleeper bus", "volvo",
        ),
        "hotels_stays" to listOf(
            "airbnb", "makemytrip", "mmt", "goibibo", "agoda", "booking.com", "oyo", "zostel", "hosteller", "taj", "marriott", "itc",
            "lemon tree", "ginger", "hotel", "resort", "homestay", "villa", "hostel", "stay", "room booking", "check-in",
        ),
        "vehicle_service" to listOf(
            "wheel alignment", "alignment", "wheel balancing", "balancing", "tyre", "tyres", "tire", "tires", "puncture", "mechanic",
            "car service", "bike service", "bike wash", "oil change", "engine oil", "coolant", "battery", "wiper",
            "garage", "car repair", "bike repair", "towing", "brake pads", "clutch",
        ),
        "vehicle_rental" to listOf(
            "zoomcar", "revv", "royal brothers", "bounce", "vogo", "yulu", "avis", "mychoize", "car rental", "bike rental",
            "scooty rental", "self drive",
        ),
        "movies_shows" to listOf(
            "bookmyshow", "pvr", "inox", "cinepolis", "miraj", "paytm insider", "district", "movie", "cinema", "theatre", "imax", "show",
        ),
        "events_concerts" to listOf(
            "sunburn", "nh7", "lollapalooza", "standup", "comedy show", "concert", "gig", "festival", "exhibition", "entry fee",
            "cover charge", "tickets",
        ),
        "sports_turf" to listOf(
            "playo", "hudle", "cult.fit", "cultfit", "decathlon", "turf", "badminton", "cricket", "football", "box cricket", "pickleball",
            "tennis", "swimming", "gym", "shuttle", "court booking",
        ),
        "games_bowling" to listOf(
            "smaaash", "timezone", "amoeba", "torq03", "play arena", "lazer tag", "bowling", "go karting", "karting", "arcade", "snooker",
            "pool", "ps5", "board games", "poker", "vr", "vr experience", "virtual reality", "escape room",
        ),
        "activities_tours" to listOf(
            "wonderla", "imagicaa", "esselworld", "safari", "zoo", "museum", "trek", "camping", "scuba", "rafting", "paragliding",
            "boating", "ropway", "sightseeing", "tour guide", "kayaking",
        ),
        "party_supplies" to listOf(
            "ferns n petals", "fnp", "igp", "balloons", "decorations", "cake", "birthday cake", "candles", "party", "disposable",
            "paper plates", "cups", "confetti", "mixer",
        ),
        "streaming" to listOf(
            "netflix", "prime video", "amazon prime", "hotstar", "jiocinema", "sonyliv", "zee5", "youtube premium", "apple tv", "mubi",
            "crunchyroll", "f1 tv",
        ),
        "music_apps" to listOf(
            "spotify", "apple music", "youtube music", "gaana", "jiosaavn", "wynk", "icloud", "google one", "chatgpt", "claude",
            "midjourney", "canva", "notion", "playstation plus", "xbox game pass", "subscription",
        ),
        "laundry" to listOf(
            "tumbledry", "uclean", "fabrico", "laundrokart", "laundry", "dry clean", "dry cleaning", "wash and fold", "steam iron",
            "dhobi",
        ),
        "repairs" to listOf(
            "urban company", "urbanclap", "housejoy", "nobroker carpenter", "plumber", "electrician", "carpenter", "handyman", "ac repair",
            "ac service", "repair", "fixing", "servicing",
        ),
        "temples_offerings" to listOf(
            "temple", "mandir", "darshan", "sheegra darshan", "special darshan", "aarti", "arti", "shayan aarti", "bhasma aarti",
            "prasad", "prasada", "prasadam", "pooja", "puja", "abhishek", "abhishekam", "archana", "hundi", "dakshina", "offering",
            "offerings", "donation", "chadhava", "darshan ticket", "darshan tickets", "aarti ticket", "aarti tickets",
            "temple ticket", "temple tickets", "pooja ticket", "pooja tickets", "gurudwara", "langar", "dargah", "chadar", "church offering", "seva", "jyotirlinga",
        ),
        "gifts" to listOf(
            "archies", "gift", "present", "bouquet", "flowers", "shagun", "envelope", "wedding gift", "anniversary", "farewell",
        ),
        "medical" to listOf(
            "pharmeasy", "1mg", "tata 1mg", "apollo", "netmeds", "medplus", "practo", "cult transform", "pharmacy", "chemist", "medicine",
            "medical", "doctor", "hospital", "clinic", "dental", "dentist", "blood test", "diagnostic", "bandaid", "paracetamol", "dolo",
            "digene", "ors",
        ),
        "pet_care" to listOf(
            "heads up for tails", "huft", "supertails", "pedigree", "whiskas", "royal canin", "drools", "vet", "veterinary", "pet food",
            "dog food", "cat food", "cat litter", "grooming",
        ),
        "taxes_fees" to listOf(
            "gst", "service charge", "convenience fee", "booking fee", "platform fee", "forex", "atm fee", "late fee", "interest", "tax",
            "customs", "tip",
        ),
        "settle_up" to listOf(
            "settled", "settle up", "paid back", "repayment", "gpay transfer", "phonepe transfer", "paytm transfer", "upi transfer",
            "cleared dues", "balance cleared",
        ),
    )

    private class Rule(val categoryId: String, val regex: Regex, val length: Int)

    private val rules: List<Rule> by lazy {
        keywords.flatMap { (id, words) ->
            words.map { w -> Rule(id, Regex("(?:^|[^a-zA-Z0-9])" + Regex.escape(w) + "(?:$|[^a-zA-Z0-9])", RegexOption.IGNORE_CASE), w.length) }
        }.sortedByDescending { it.length }
    }

    /** The detected subcategory id, or null when nothing matches. */
    fun of(description: String): String? {
        val text = description.trim().lowercase()
        if (text.isEmpty()) return null
        if ("instamart" in text) return "groceries"
        return rules.firstOrNull { it.regex.containsMatchIn(text) }?.categoryId
    }
}

/** Name endings that aren't a surname, so "Bartholomew Christopherson III" is BC, not BI. */
private val NAME_SUFFIXES = setOf("jr", "jr.", "sr", "sr.", "ii", "iii", "iv", "v")

fun initialsOf(name: String): String {
    val all = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val parts = if (all.size > 1) all.dropLastWhile { it.lowercase() in NAME_SUFFIXES }.ifEmpty { all } else all
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}


// ---------------------------------------------------------------- Split types

enum class SplitMode(val key: String, val label: String, val hint: String) {
    Equal("equal", "Equally", "Split evenly among everyone selected"),
    Exact("exact", "Exact", "Enter the exact amount for each person"),
    Percent("percent", "Percent", "Assign a percentage of the total to each person"),
    Shares("shares", "Shares", "Split by relative weight (e.g. 2 for couples, 0.5 for kids)"),
    Adjust("adjust", "Adjust", "Equal split after applying +/− adjustments");

    companion object {
        fun of(key: String): SplitMode = when (key) {
            "custom", "exact" -> Exact
            else -> values().firstOrNull { it.key == key } ?: Equal
        }
    }
}

/** Result of splitting a bill: the amount per member (paise), or a reason it doesn't add up yet. */
data class SplitResult(val shares: Map<Long, Long>, val ok: Boolean, val status: String)

/** Split [total] by weights so the parts always add up exactly (largest-remainder rounding). */
fun proportional(total: Long, weights: List<Pair<Long, Double>>): Map<Long, Long> {
    val sum = weights.sumOf { it.second }
    if (sum <= 0.0) return weights.associate { it.first to 0L }
    val raw = weights.map { (id, w) -> Triple(id, total * w / sum, w) }
    val floors = raw.associate { it.first to kotlin.math.floor(it.second).toLong() }.toMutableMap()
    var left = total - floors.values.sum()
    raw.sortedByDescending { it.second - kotlin.math.floor(it.second) }.forEach { (id, _, w) ->
        if (left > 0 && w > 0) { floors[id] = (floors[id] ?: 0L) + 1; left-- }
    }
    return floors
}

/**
 * Work out every member's share. [values] holds what the user typed for each member:
 * amounts (Exact), percentages (Percent), share counts (Shares) or ± rupee adjustments (Adjust).
 */
fun computeSplit(mode: SplitMode, total: Long, members: List<Long>, values: Map<Long, String>): SplitResult {
    if (members.isEmpty()) return SplitResult(emptyMap(), false, "Select at least one person")
    if (total <= 0) return SplitResult(members.associateWith { 0L }, false, "Enter an amount")
    fun num(id: Long): Double = values[id]?.replace(",", "")?.trim()?.toDoubleOrNull() ?: 0.0
    return when (mode) {
        SplitMode.Equal -> {
            val parts = splitEqually(total, members.size)
            SplitResult(members.mapIndexed { i, id -> id to parts[i] }.toMap(), true, "${Money.format(parts.first())} each")
        }
        SplitMode.Exact -> {
            val map = members.associateWith { Money.parse(values[it] ?: "") ?: 0L }
            val left = total - map.values.sum()
            when {
                left == 0L -> SplitResult(map, true, "All assigned")
                left > 0 -> SplitResult(map, false, "${Money.format(left)} left to assign")
                else -> SplitResult(map, false, "${Money.format(-left)} over total")
            }
        }
        SplitMode.Percent -> {
            val pct = members.associateWith { num(it) }
            // -50% and 150% add up to 100 but would charge someone a negative amount
            if (pct.values.any { it < 0.0 }) return SplitResult(proportional(total, members.map { it to pct.getValue(it).coerceAtLeast(0.0) }), false, "Percentages can’t be negative")
            val sum = pct.values.sum()
            val map = proportional(total, members.map { it to pct.getValue(it) })
            val diff = 100.0 - sum
            when {
                kotlin.math.abs(diff) < 0.01 -> SplitResult(map, true, "100% assigned")
                diff > 0 -> SplitResult(map, false, "${trimNum(diff)}% left to assign")
                else -> SplitResult(map, false, "${trimNum(-diff)}% over 100%")
            }
        }
        SplitMode.Shares -> {
            val w = members.map { id ->
                val raw = values[id]?.replace(",", "")?.trim()
                val v = if (raw == null) 1.0 else (raw.toDoubleOrNull() ?: 0.0)
                id to v.coerceAtLeast(0.0)
            }
            val count = w.sumOf { it.second }
            if (count <= 0.0) SplitResult(members.associateWith { 0L }, false, "Assign at least one share")
            else SplitResult(
                proportional(total, w), true,
                "${trimNum(count)} ${if (count == 1.0) "share" else "shares"} · ${Money.format(kotlin.math.round(total / count).toLong())}/share",
            )
        }
        SplitMode.Adjust -> {
            val adj = members.associateWith { (Money.parseSigned(values[it] ?: "") ?: 0L) }
            val rest = total - adj.values.sum()
            if (rest < 0) SplitResult(members.associateWith { 0L }, false, "Adjustments exceed total")
            else {
                val parts = splitEqually(rest, members.size)
                val map = members.mapIndexed { i, id -> id to parts[i] + adj.getValue(id) }.toMap()
                if (map.values.any { it < 0 }) SplitResult(map, false, "Adjustment makes a share negative")
                else SplitResult(map, true, "${Money.format(parts.first())} base + adjustments")
            }
        }
    }
}

fun trimNum(v: Double): String {
    val s = String.format(Locale.US, "%.2f", v).trimEnd('0').trimEnd('.')
    return if (s == "-0") "0" else s
}

// ---------------------------------------------------------------- Currencies

data class Currency(val code: String, val symbol: String, val name: String, val decimals: Int = 2)

object Currencies {
    /*
     * Major world currencies plus the ones Indian travellers meet most (Gulf, South-East Asia,
     * the Indian Ocean islands, Europe, the Himalayas). Currencies whose coins aren't used day to
     * day (yen, won, dong, rupiah…) take whole units. Gulf dinars are entered to 2 decimals, which
     * is plenty for splitting a bill.
     */
    val all = listOf(
        Currency("INR", "₹", "Indian rupee"),
        // Majors
        Currency("USD", "$", "US dollar"),
        Currency("EUR", "€", "Euro"),
        Currency("GBP", "£", "British pound"),
        Currency("JPY", "¥", "Japanese yen", 0),
        Currency("CNY", "CN¥", "Chinese yuan"),
        Currency("CHF", "CHF ", "Swiss franc"),
        Currency("AUD", "A$", "Australian dollar"),
        Currency("CAD", "C$", "Canadian dollar"),
        Currency("NZD", "NZ$", "New Zealand dollar"),
        // Gulf & Middle East
        Currency("AED", "AED ", "UAE dirham"),
        Currency("SAR", "SAR ", "Saudi riyal"),
        Currency("QAR", "QAR ", "Qatari riyal"),
        Currency("OMR", "OMR ", "Omani rial"),
        Currency("KWD", "KWD ", "Kuwaiti dinar"),
        Currency("BHD", "BHD ", "Bahraini dinar"),
        Currency("JOD", "JOD ", "Jordanian dinar"),
        Currency("ILS", "₪", "Israeli new shekel"),
        Currency("TRY", "₺", "Turkish lira"),
        Currency("EGP", "E£", "Egyptian pound"),
        // South & Central Asia
        Currency("LKR", "Rs ", "Sri Lankan rupee"),
        Currency("NPR", "Rs ", "Nepalese rupee"),
        Currency("BTN", "Nu ", "Bhutanese ngultrum"),
        Currency("MVR", "Rf ", "Maldivian rufiyaa"),
        Currency("BDT", "৳", "Bangladeshi taka"),
        Currency("KZT", "₸", "Kazakhstani tenge", 0),
        Currency("UZS", "UZS ", "Uzbekistani som", 0),
        Currency("GEL", "₾", "Georgian lari"),
        Currency("AZN", "₼", "Azerbaijani manat"),
        Currency("AMD", "֏", "Armenian dram", 0),
        // South-East & East Asia
        Currency("THB", "฿", "Thai baht"),
        Currency("SGD", "S$", "Singapore dollar"),
        Currency("MYR", "RM ", "Malaysian ringgit"),
        Currency("IDR", "Rp ", "Indonesian rupiah", 0),
        Currency("VND", "₫", "Vietnamese dong", 0),
        Currency("PHP", "₱", "Philippine peso"),
        Currency("KHR", "៛", "Cambodian riel", 0),
        Currency("LAK", "₭", "Lao kip", 0),
        Currency("MMK", "K ", "Myanmar kyat", 0),
        Currency("HKD", "HK$", "Hong Kong dollar"),
        Currency("MOP", "MOP$", "Macanese pataca"),
        Currency("TWD", "NT$", "New Taiwan dollar", 0),
        Currency("KRW", "₩", "South Korean won", 0),
        // Europe (outside the euro)
        Currency("SEK", "kr ", "Swedish krona"),
        Currency("NOK", "kr ", "Norwegian krone"),
        Currency("DKK", "kr ", "Danish krone"),
        Currency("ISK", "kr ", "Icelandic króna", 0),
        Currency("PLN", "zł ", "Polish złoty"),
        Currency("CZK", "Kč ", "Czech koruna"),
        Currency("HUF", "Ft ", "Hungarian forint", 0),
        Currency("RON", "lei ", "Romanian leu"),
        Currency("RSD", "RSD ", "Serbian dinar", 0),
        Currency("RUB", "₽", "Russian ruble"),
        // Africa & Indian Ocean
        Currency("MUR", "Rs ", "Mauritian rupee"),
        Currency("SCR", "SR ", "Seychellois rupee"),
        Currency("ZAR", "R ", "South African rand"),
        Currency("KES", "KSh ", "Kenyan shilling"),
        Currency("TZS", "TSh ", "Tanzanian shilling", 0),
        Currency("MAD", "MAD ", "Moroccan dirham"),
        // Americas
        Currency("MXN", "MX$", "Mexican peso"),
        Currency("BRL", "R$", "Brazilian real"),
        Currency("ARS", "AR$", "Argentine peso"),
        Currency("CLP", "CL$", "Chilean peso", 0),
        Currency("COP", "COL$", "Colombian peso", 0),
        Currency("PEN", "S/ ", "Peruvian sol"),
    )

    /** Shown first in the picker: where Indian travellers go most. */
    val popular = listOf("USD", "EUR", "GBP", "AED", "THB", "SGD", "MYR", "IDR", "VND", "LKR", "NPR", "MVR", "JPY", "AUD")

    /**
     * A currency this version doesn't list (sent by a newer version of Splitr) is shown by its code,
     * e.g. "XYZ 120", never mistaken for rupees.
     */
    fun of(code: String): Currency = all.firstOrNull { it.code == code }
        ?: if (code.isBlank()) all.first() else Currency(code, "${code.uppercase()} ", code.uppercase())

    /** "$120.50" for an amount in minor units. */
    fun format(code: String, minor: Long): String {
        val c = of(code)
        if (code == "INR") return Money.format(minor)
        val value = if (c.decimals == 0) minor.toDouble() else minor / 100.0
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = c.decimals
        }
        return c.symbol + nf.format(value)
    }

    /** Typed amount → minor units of that currency. */
    fun parse(code: String, input: String): Long? {
        val clean = input.replace(",", "").trim()
        if (!clean.matches(Regex("[0-9]*\\.?[0-9]*")) || clean.none { it.isDigit() }) return null
        val v = clean.toBigDecimalOrNull() ?: return null
        val places = of(code).decimals
        val minor = v.movePointRight(places).setScale(0, java.math.RoundingMode.HALF_UP)
        if (minor > java.math.BigDecimal.valueOf(Money.MAX_PAISE)) return null
        return minor.toLong()
    }

    /** A typed exchange rate (rupees per unit): positive, finite and at most ₹1,00,000, else null. */
    fun parseRate(input: String): Double? {
        val clean = input.replace(",", "").trim()
        if (!clean.matches(Regex("[0-9]*\\.?[0-9]*")) || clean.none { it.isDigit() }) return null
        return clean.toDoubleOrNull()?.takeIf { it > 0.0 && it.isFinite() && it <= 100_000.0 }
    }

    /** Minor units of [code] at [rate] rupees per unit → paise. */
    fun toPaise(code: String, minor: Long, rate: Double): Long {
        val units = if (of(code).decimals == 0) minor.toDouble() else minor / 100.0
        return kotlin.math.round(units * rate * 100).toLong()
    }
}

// ---------------------------------------------------------------- Logic used by screens (kept here so it's tested)

/** One row of "who paid" in Insights: people with the same name across groups are one row. */
data class PayerSummary(val name: String, val isMe: Boolean, val colorIndex: Int, val total: Long, val memberIds: Set<Long>)

/**
 * Who paid how much across [expenses], counting every payer of split-payment bills. Top four,
 * largest first. [youLabel] / [someoneLabel] are the screen's words for you and unknown people.
 */
fun summarizePayers(data: AppData, expenses: List<ExpenseEntity>, youLabel: String = "You", someoneLabel: String = "Someone"): List<PayerSummary> {
    val entries = expenses.flatMap { e -> data.payersOf(e).entries.map { (payerId, paidAmount) -> payerId to paidAmount } }
    return entries.groupBy { (payerId, _) ->
        val m = data.member(payerId)
        if (m == null) "?" else if (m.isMe) "\u0000You" else data.fullName(payerId).ifBlank { m.name }.trim().lowercase()
    }.map { (_, list) ->
        val sample = data.member(list.first().first)
        val isMe = sample?.isMe == true
        PayerSummary(
            name = if (isMe) youLabel else sample?.name ?: someoneLabel,
            isMe = isMe,
            colorIndex = sample?.colorIndex ?: 0,
            total = list.sumOf { it.second },
            memberIds = list.map { it.first }.toSet(),
        )
    }.sortedByDescending { it.total }.take(4)
}

/** A group's saved default split: {"mode":"shares","values":{"<member uuid>":"2"}}, or "" for equally across everyone. */
fun defaultSplitJson(mode: SplitMode, values: Map<String, String>, hasExcluded: Boolean = false): String =
    if (mode == SplitMode.Equal && !hasExcluded) ""
    else JSONObject().put("mode", mode.key).put(
        "values",
        JSONObject().apply {
            values.toSortedMap().forEach { (k, v) ->
                if (v.isNotBlank() || mode == SplitMode.Equal || mode == SplitMode.Adjust || hasExcluded) put(k, v.trim())
            }
        },
    ).toString()

/** Reads [defaultSplitJson]; null for "equally across everyone" or anything unreadable. */
fun parseDefaultSplit(json: String): Pair<SplitMode, Map<String, String>>? {
    if (json.isBlank()) return null
    return runCatching {
        val o = JSONObject(json)
        val mode = SplitMode.of(o.optString("mode", "equal"))
        val v = o.optJSONObject("values") ?: JSONObject()
        mode to v.keys().asSequence().associateWith { v.optString(it) }
    }.getOrNull()?.takeIf { it.first != SplitMode.Equal || it.second.isNotEmpty() }
}

/**
 * What a payment reminder should still ask for: what [from] owes [to] now (fewest-payments plan,
 * else the direct debt), never more than either person's own balance. 0 when it's been settled,
 * including through someone else.
 */
fun pendingReminderAmount(data: AppData, groupId: Long, from: Long, to: Long): Long {
    if (data.isSettled(groupId)) return 0L
    val net = data.netBalances(groupId)
    val debtorNet = -(net[from] ?: 0L)
    val creditorNet = net[to] ?: 0L
    if (debtorNet <= 0L || creditorNet <= 0L) return 0L
    val direct = data.simplifiedDebts(groupId).filter { it.from == from && it.to == to }.sumOf { it.amount }
        .let { if (it > 0L) it else data.rawDebts(groupId).filter { t -> t.from == from && t.to == to }.sumOf { t -> t.amount } }
    return minOf(direct, debtorNet, creditorNet)
}
