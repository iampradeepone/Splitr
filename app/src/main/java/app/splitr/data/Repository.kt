package app.splitr.data

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.UUID

private const val BACKUP_VERSION = 2

/** The user's own profile. Stored on this phone only; there is no account. */
data class Profile(
    /** Full name, "First Last". Kept for groups and backups; [first] is what the app shows. */
    val name: String = "",
    val first: String = "",
    val last: String = "",
    val upi: String = "",
    val colorIndex: Int = 0,
    /** Seed for the random pixel-art avatar; 0 means "not generated yet". */
    val avatarSeed: Long = 0L,
    val lock: Boolean = false,
    /** Blocks screenshots and screen recording of Splitr, and hides it in recent apps. */
    val noShots: Boolean = false,
    val onboarded: Boolean = false,
    /** system · light · dark */
    val theme: String = "system",
    /** Display size inside Splitr: 1, 0.9 or 0.85 (see DisplaySizes). */
    val scale: Float = 1f,
    /** A notification when a repeating expense is added in the background (v1.31). */
    val repeatAlerts: Boolean = true,
) {
    val firstName: String get() = first.trim().ifEmpty { name.trim().split(Regex("\\s+")).firstOrNull().orEmpty() }.ifEmpty { "there" }

    fun trimmed(): Profile = copy(
        name = name.trim(),
        first = first.trim(),
        last = last.trim(),
        upi = upi.trim(),
    )

    companion object {
        fun fromJson(o: JSONObject): Profile {
            val full = o.optString("name").trim()
            return Profile(
                name = full,
                first = o.optString("first").trim().ifBlank { full.substringBefore(" ") },
                last = o.optString("last").trim().ifBlank { full.substringAfter(" ", "") },
                upi = o.optString("upi").trim(),
                colorIndex = o.optInt("color"),
                avatarSeed = o.optLong("seed"),
                lock = o.optBoolean("lock"),
                noShots = o.optBoolean("noshots"),
                onboarded = true,
                theme = o.optString("theme", "system").ifBlank { "system" },
                scale = o.optDouble("scale", 1.0).toFloat().coerceIn(0.8f, 1f),
                repeatAlerts = o.optBoolean("repeatAlerts", true),
            ).trimmed()
        }
    }
}

class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("profile", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())
    val profile: StateFlow<Profile> = state

    private fun read(): Profile {
        val full = prefs.getString("name", "") ?: ""
        val parts = full.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return Profile(
            name = full,
            first = prefs.getString("first", null) ?: parts.firstOrNull().orEmpty(),
            last = prefs.getString("last", null) ?: parts.drop(1).joinToString(" "),
            upi = prefs.getString("upi", "") ?: "",
            colorIndex = prefs.getInt("color", 0),
            avatarSeed = prefs.getLong("seed", 0L),
            lock = prefs.getBoolean("lock", false),
            noShots = prefs.getBoolean("noshots", false),
            onboarded = prefs.getBoolean("onboarded", false),
            theme = prefs.getString("theme", "system") ?: "system",
            scale = prefs.getFloat("scale", 1f).coerceIn(0.8f, 1f),
            repeatAlerts = prefs.getBoolean("repeatAlerts", true),
        )
    }

    fun save(p: Profile) {
        val clean = p.trimmed()
        prefs.edit()
            .putString("name", clean.name)
            .putString("first", clean.first)
            .putString("last", clean.last)
            .putString("upi", clean.upi)
            .putInt("color", clean.colorIndex)
            .putLong("seed", clean.avatarSeed)
            .putBoolean("lock", clean.lock)
            .putBoolean("noshots", clean.noShots)
            .putBoolean("onboarded", clean.onboarded)
            .putString("theme", clean.theme)
            .putFloat("scale", clean.scale)
            .putBoolean("repeatAlerts", clean.repeatAlerts)
            .apply()
        state.value = clean
    }

    fun toJson(): JSONObject = JSONObject().apply {
        val p = state.value
        put("name", p.name); put("first", p.first); put("last", p.last); put("upi", p.upi); put("color", p.colorIndex); put("seed", p.avatarSeed)
        put("lock", p.lock); put("noshots", p.noShots); put("theme", p.theme); put("scale", p.scale.toDouble()); put("repeatAlerts", p.repeatAlerts)
    }

    fun restore(o: JSONObject) = save(Profile.fromJson(o))
}

/** "beach shack dinner" → "Beach shack dinner" */
fun String.capFirst(): String = trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

/** "riya sharma" → "Riya Sharma", applied as the user types (keeps their spaces and the rest of each word). */
fun String.capWords(): String = split(" ").joinToString(" ") { w -> w.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } }

/** What it takes to put something back after an edit or delete. */
sealed class UndoAction(val message: String) {
    class RestoreExpense(val expense: ExpenseEntity, val shares: List<Pair<Long, Long>>, message: String) : UndoAction(message)
    class DeletePayment(val settlement: SettlementEntity, message: String) : UndoAction(message)
    class RestoreSettlement(val settlement: SettlementEntity, message: String) : UndoAction(message)
    class RestoreGroup(val snapshot: String, message: String) : UndoAction(message)
    /** Copies a repeating expense just added (v1.31): Undo deletes them, and they're never added again. */
    class DeleteCopies(val expenseIds: List<Long>, message: String) : UndoAction(message)
    /** Several groups at once: the sample groups, taken out together. */
    class RestoreGroups(val snapshots: List<String>, message: String) : UndoAction(message)
}

/** Marks the example groups added by [Repository.loadSampleData]. */
const val SAMPLE_PREFIX = "sample-"
private val SAMPLE_KEYS = listOf("goa", "flat", "chai", "dubai", "ira", "lonavala")

/** True for an example group, which the app never syncs or shares. */
val GroupEntity.isSample: Boolean get() = uuid.startsWith(SAMPLE_PREFIX)

class Repository(private val dao: SplitrDao, private val db: RoomDatabase? = null) {

    /** Runs [block] as one database transaction: if anything inside fails, nothing is changed. */
    private suspend fun <R> tx(block: suspend () -> R): R = if (db != null) db.withTransaction { block() } else block()

    /** The owner's UPI ID, kept current by the view model, so it travels with every group they share. */
    @Volatile var myUpi: String = ""

    val data: Flow<AppData> = combine(
        combine(dao.groups(), dao.members(), dao.expenses(), dao.shares(), dao.settlements()) { g, m, e, s, st ->
            // Deleted groups and removed members are kept only as sync markers
            AppData(g.filter { !it.deleted }, m.filter { !it.deleted }, e, s, st, removedMembers = m.filter { it.deleted })
        },
        dao.recurring(),
    ) { d, r -> d.copy(recurringAll = r) }

    /**
     * The time stamp for an edit to a row last changed at [previous]. Newest edit wins when phones
     * merge, so an edit must always be newer than the version it replaces, even if this phone's
     * clock is behind the phone that made that version.
     */
    private fun bump(previous: Long): Long = maxOf(System.currentTimeMillis(), previous + 1)

    /** A time from another phone, capped at a day ahead of ours so a wrong clock can't win forever. */
    private fun incomingTime(t: Long): Long = minOf(t, System.currentTimeMillis() + 24L * 60 * 60 * 1000)

    fun activity(groupId: Long): Flow<List<ActivityEntity>> = if (groupId < 0) dao.activityEverywhere() else dao.activity(groupId)

    private suspend fun log(groupId: Long, kind: String, text: String) {
        dao.insertActivity(ActivityEntity(groupId = groupId, kind = kind, text = text))
    }

    private suspend fun nameOf(memberId: Long, groupId: Long): String {
        val members = dao.membersOf(groupId)
        val m = members.firstOrNull { it.id == memberId } ?: return "Someone"
        return if (m.isMe) "You" else shortNames(members)[m.id] ?: m.name
    }

    // ---------------------------------------------------------------- Profile & member sync

    suspend fun syncMyProfile(name: String, colorIndex: Int, upi: String = myUpi) {
        myUpi = upi.trim()
        if (name.isNotBlank()) {
            dao.updateMyMembers(cleanPersonName(name), colorIndex, System.currentTimeMillis())
        }
        dao.updateMyUpi(myUpi, System.currentTimeMillis())
    }

    /** Saves a friend's UPI ID so you can pay them from Settle Up. */
    /** Sets each expense's category (only if it's still uncategorized, so a choice made meanwhile wins). */
    suspend fun recategorize(changes: List<Pair<Long, String>>) {
        for ((id, category) in changes) {
            val e = dao.expenseById(id) ?: continue
            if (e.deleted || e.category != Categories.DEFAULT) continue
            dao.updateExpenseRow(e.copy(category = category, updatedAt = bump(e.updatedAt)))
        }
    }

    suspend fun setMemberUpi(memberId: Long, upi: String) {
        val m = dao.memberById(memberId) ?: return
        val clean = upi.trim()
        if (m.isMe || m.upi == clean) return
        dao.updateMember(m.copy(upi = clean, updatedAt = bump(m.updatedAt)))
    }

    // ---------------------------------------------------------------- Groups & members

    suspend fun createGroup(name: String, icon: String, myName: String, myColor: Int, others: List<String>, tripStart: Long = 0, tripEnd: Long = 0): Long {
        val meClean = cleanPersonName(myName).ifBlank { "Me" }
        val seen = mutableSetOf(meClean.lowercase())
        val members = buildList {
            add(MemberEntity(groupId = 0, name = meClean, colorIndex = myColor, isMe = true, upi = myUpi))
            others.map { cleanPersonName(it) }.filter { it.isNotEmpty() && seen.add(it.lowercase()) }.forEachIndexed { i, n ->
                add(MemberEntity(groupId = 0, name = n, colorIndex = (i + 1) % 6, isMe = false))
            }
        }
        val id = dao.createGroup(GroupEntity(name = cleanGroupName(name), icon = icon, tripStart = tripStart, tripEnd = tripEnd), members)
        log(id, "added", "Group created with ${members.size} members")
        return id
    }

    suspend fun renameGroup(groupId: Long, newName: String) {
        val clean = cleanGroupName(newName)
        if (clean.isEmpty()) return
        val g = dao.groupById(groupId) ?: return
        if (g.name == clean) return
        dao.updateGroup(g.copy(name = clean, updatedAt = bump(g.updatedAt)))
        log(groupId, "edited", "Renamed group from “${g.name}” to “$clean”")
    }

    suspend fun addMember(groupId: Long, rawName: String, colorIndex: Int) {
        val name = cleanPersonName(rawName)
        if (name.isEmpty()) return
        val current = dao.membersOf(groupId)
        if (current.any { !it.deleted && it.name.equals(name.trim(), ignoreCase = true) }) return
        // Adding back someone who was removed brings back the same person (same id on every phone)
        val removed = current.firstOrNull { it.deleted && it.name.equals(name.trim(), ignoreCase = true) }
        if (removed != null) {
            dao.updateMember(removed.copy(deleted = false, name = name.trim(), colorIndex = colorIndex, updatedAt = bump(removed.updatedAt)))
            log(groupId, "member", "${name.trim()} joined the group")
            return
        }
        dao.insertMember(MemberEntity(groupId = groupId, name = name.trim(), colorIndex = colorIndex, isMe = false))
        log(groupId, "member", "${name.trim()} joined the group")
    }

    suspend fun renameMember(memberId: Long, newName: String) {
        val clean = cleanPersonName(newName)
        if (clean.isEmpty()) return
        val m = dao.memberById(memberId) ?: return
        if (m.name == clean) return
        dao.updateMember(m.copy(name = clean, updatedAt = bump(m.updatedAt)))
        log(m.groupId, "member", "Renamed ${m.name} to $clean")
    }

    suspend fun recolorMember(memberId: Long, colorIndex: Int) {
        val m = dao.memberById(memberId) ?: return
        if (m.isMe || m.colorIndex == colorIndex) return
        dao.updateMember(m.copy(colorIndex = colorIndex, updatedAt = bump(m.updatedAt)))
    }

    /** Removal is a marker (deleted = true), so it reaches the other phones on the next sync. */
    suspend fun removeMember(groupId: Long, memberId: Long) = tx {
        val members = dao.membersOf(groupId)
        val m = members.firstOrNull { it.id == memberId && !it.deleted && !it.isMe } ?: return@tx
        val current = AppData(
            rawMembers = members.filterNot { it.deleted },
            removedMembers = members.filter { it.deleted },
            allExpenses = dao.expensesOf(groupId),
            shares = dao.activeSharesOfGroup(groupId),
            allSettlements = dao.settlementsOf(groupId),
        )
        if (!current.canRemoveMember(groupId, memberId)) return@tx
        dao.updateMember(m.copy(deleted = true, updatedAt = bump(m.updatedAt)))
        log(groupId, "member", "Removed ${m.name} from the group")
        // A repeat that splits with them, or that they pay, waits until it's updated (v1.31)
        dao.recurringOf(groupId).filter { !it.deleted && !it.paused && (it.paidBy == m.uuid || it.shares.contains("\"${m.uuid}\"")) }.forEach {
            dao.updateRecurring(it.copy(paused = true, pausedAt = System.currentTimeMillis(), updatedAt = bump(it.updatedAt)))
            log(groupId, "edited", "Paused “${it.title}” repeating: ${m.name} was in its split")
        }
    }

    /** The group's usual split ("" = equally). */
    suspend fun setDefaultSplit(groupId: Long, json: String) {
        val g = dao.groupById(groupId) ?: return
        if (g.defaultSplit == json) return
        dao.updateGroup(g.copy(defaultSplit = json, updatedAt = bump(g.updatedAt)))
        log(groupId, "edited", if (json.isEmpty()) "Default split set to equally" else "Default split updated")
    }

    // ------------------------------------------------------------ Non-group spaces and hiding

    /**
     * The 1:1 space with a friend for non-group expenses, created on first use.
     * A friend is matched by name (case-insensitive) against existing 1:1 spaces.
     */
    suspend fun directWith(friendName: String, myName: String, myColor: Int): Long = openDirect(friendName, myName, myColor).first

    /** The 1:1 space with [friendName], and whether it was made just now (false: it was already here). */
    suspend fun openDirect(friendName: String, myName: String, myColor: Int): Pair<Long, Boolean> {
        val name = cleanPersonName(friendName)
        val meClean = cleanPersonName(myName).ifBlank { "Me" }
        if (name.isEmpty()) return personalSpace(meClean, myColor) to false
        dao.allGroups().filter { it.kind == GroupKind.DIRECT && !it.deleted }.forEach { g ->
            val other = dao.membersOf(g.id).firstOrNull { !it.isMe }
            if (other != null && other.name.equals(name, ignoreCase = true)) { unhide(g.id); return g.id to false }
        }
        val members = listOf(
            MemberEntity(groupId = 0, name = meClean, colorIndex = myColor, isMe = true, upi = myUpi),
            MemberEntity(groupId = 0, name = name, colorIndex = (name.hashCode() and 0x7fffffff) % 5 + 1, isMe = false),
        )
        val id = dao.createGroup(GroupEntity(name = name, icon = "couple", kind = GroupKind.DIRECT), members)
        log(id, "added", "Started splitting with $name")
        return id to true
    }

    /**
     * Removes a 1:1 space that was opened for a split and left with nothing in it. It was never
     * shared, so it goes without a deletion marker. Returns whether it was removed.
     */
    suspend fun dropIfUnused(groupId: Long): Boolean = tx {
        val g = dao.groupById(groupId)
        if (g == null || g.kind != GroupKind.DIRECT || dao.expensesOf(groupId).isNotEmpty() || dao.settlementsOf(groupId).isNotEmpty()) false
        else { dao.deleteGroupCascade(groupId); true }
    }

    /** The "Just Me" space for personal spending, created on first use. */
    suspend fun personalSpace(myName: String, myColor: Int): Long {
        dao.allGroups().firstOrNull { it.kind == GroupKind.PERSONAL && !it.deleted }?.let { return it.id }
        val meClean = cleanPersonName(myName).ifBlank { "Me" }
        val me = MemberEntity(groupId = 0, name = meClean, colorIndex = myColor, isMe = true, upi = myUpi)
        return dao.createGroup(GroupEntity(name = "Just me", icon = "staycation", kind = GroupKind.PERSONAL), listOf(me))
    }

    suspend fun setHidden(groupId: Long, hidden: Boolean) {
        val g = dao.groupById(groupId) ?: return
        if (g.hidden == hidden) return
        dao.updateGroup(g.copy(hidden = hidden))
    }

    private suspend fun unhide(groupId: Long) = setHidden(groupId, false)

    suspend fun setGroupIcon(groupId: Long, presetId: String) {
        val g = dao.groupById(groupId) ?: return
        if (g.icon == presetId) return
        dao.updateGroup(g.copy(icon = presetId, updatedAt = bump(g.updatedAt)))
        log(groupId, "edited", "Group type set to ${GroupPresets.of(presetId)?.label ?: presetId}")
    }

    /** Trip dates, or none with 0 and 0. */
    suspend fun setTripDates(groupId: Long, start: Long, end: Long) {
        val g = dao.groupById(groupId) ?: return
        if (g.tripStart == start && g.tripEnd == end) return
        dao.updateGroup(g.copy(tripStart = start, tripEnd = maxOf(start, end), updatedAt = bump(g.updatedAt)))
        val f = java.text.SimpleDateFormat("d MMM", java.util.Locale.ENGLISH)
        log(groupId, "edited", if (start == 0L) "Trip dates removed" else "Trip dates set to ${f.format(java.util.Date(start))} to ${f.format(java.util.Date(maxOf(start, end)))}")
    }

    suspend fun setBudget(groupId: Long, budget: Long?) {
        val g = dao.groupById(groupId) ?: return
        dao.updateGroup(g.copy(budget = budget, updatedAt = bump(g.updatedAt)))
        log(groupId, "budget", if (budget == null) "Budget removed" else "Budget set to ${Money.format(budget)}")
    }

    suspend fun rememberRate(groupId: Long, currency: String, rate: Double) {
        val g = dao.groupById(groupId) ?: return
        val o = runCatching { JSONObject(g.rates) }.getOrElse { JSONObject() }
        o.put(currency, rate)
        dao.updateGroup(g.copy(rates = o.toString(), updatedAt = bump(g.updatedAt)))
    }

    /** Snapshot first so the delete can be undone. */
    suspend fun deleteGroup(data: AppData, groupId: Long): UndoAction? {
        val g = data.group(groupId) ?: return null
        val snap = exportGroup(data, groupId, includeIdentity = true)
        // Keep a marker so syncs and old group files don't quietly bring it back
        dao.tombstoneGroup(groupId, bump(g.updatedAt))
        return UndoAction.RestoreGroup(snap, "Deleted “${data.titleOf(g)}”")
    }

    /**
     * A small file that tells friends' phones the group was deleted. Importing it asks before
     * removing anything.
     */
    fun deletionNotice(group: GroupEntity, deletedBy: String): String = JSONObject()
        .put("app", "splitr").put("version", 2)
        .put("group", JSONObject().put("uuid", group.uuid).put("name", group.name).put("kind", group.kind)
            .put("createdAt", group.createdAt).put("updatedAt", System.currentTimeMillis()).put("deleted", true).put("deletedBy", deletedBy))
        .put("members", JSONArray()).put("expenses", JSONArray()).put("settlements", JSONArray())
        .toString()

    /** Applies a deletion notice (after the person confirmed it). */
    suspend fun applyDeletion(root: JSONObject): Boolean {
        val g = root.getJSONObject("group")
        val local = dao.groupByUuid(g.getString("uuid")) ?: return false
        if (local.deleted) return true
        dao.tombstoneGroup(local.id, bump(maxOf(local.updatedAt, incomingTime(g.optLong("updatedAt")))))
        return true
    }

    // ---------------------------------------------------------------- Sample data

    /**
     * Three example groups (a Goa trip, a flat and chai runs) with six weeks of expenses and a
     * payment, so someone new can see what Home, Insights and Settle up look like with real use.
     * They are marked by their uuid, and [removeSampleData] takes them out
     * completely without touching anything the person added themselves.
     */
    suspend fun loadSampleData(myName: String, myColor: Int) = tx {
        removeSampleNow()
        val me = cleanPersonName(myName).ifBlank { "Me" }
        val now = System.currentTimeMillis()
        val day = 24L * 60 * 60 * 1000

        /** A sample group's ids: "me" or a first name to the member's id, and the same to their uuid. */
        class G(val id: Long, val ids: Map<String, Long>, val uuids: Map<Long, String>) {
            operator fun get(who: String): Long = ids.getValue(who)
            val all: List<Long> get() = ids.values.toList()
            fun of(vararg who: String): List<Long> = who.map { get(it) }
        }

        suspend fun group(
            key: String, name: String, icon: String, ageDays: Int, people: List<String>, kind: String = GroupKind.GROUP,
            tripStart: Long = 0, tripEnd: Long = 0, budget: Long? = null, rates: String = "", hidden: Boolean = false,
        ): G {
            val members = listOf(MemberEntity(groupId = 0, name = me, colorIndex = myColor, isMe = true, upi = myUpi)) +
                people.mapIndexed { i, n -> MemberEntity(groupId = 0, name = n, colorIndex = (i + 1) % 6, isMe = false) }
            val id = dao.createGroup(
                GroupEntity(
                    name = name, icon = icon, uuid = SAMPLE_PREFIX + key, createdAt = now - ageDays * day, kind = kind,
                    tripStart = tripStart, tripEnd = tripEnd, budget = budget, rates = rates, hidden = hidden,
                ),
                members,
            )
            val rows = dao.membersOf(id)
            log(id, "added", "Sample group: remove it any time from your profile")
            return G(id, rows.associate { (if (it.isMe) "me" else it.name.substringBefore(" ")) to it.id }, rows.associate { it.id to it.uuid })
        }

        /** Any expense: [shares] in paise, [amount] in paise; [orig]/[currency]/[rate] for a foreign bill. */
        suspend fun add(
            g: G, title: String, amount: Long, payer: Long, shares: List<Pair<Long, Long>>, category: String, at: Long,
            mode: String = "equal", meta: String = "", note: String = "", place: String = "",
            currency: String = "INR", orig: Long = amount, rate: Double = 1.0, uuid: String = newUuid(),
        ): Long = dao.insertExpense(
            ExpenseEntity(
                groupId = g.id, title = title, amount = amount, paidBy = payer, category = category, splitMode = mode,
                createdAt = at, updatedAt = at, uuid = uuid, splitMeta = meta, note = note, place = place,
                currency = currency, origAmount = orig, rate = rate,
            ),
            shares.filter { it.second > 0 },
        )

        fun equally(total: Long, among: List<Long>): List<Pair<Long, Long>> = among.zip(splitEqually(total, among.size))
        /**
         * [days] back, on a sensible clock: the whole days set the date (always yesterday or before)
         * and the fraction the time, between 10 am and 8 pm, so nothing reads "2:52 AM".
         */
        fun ago(days: Double): Long {
            val whole = kotlin.math.ceil(days).toInt().coerceAtLeast(1)
            val hour = 10 + kotlin.math.round((whole - days) * 10).toInt().coerceIn(0, 10)
            val minute = ((days * 997).toInt() % 6) * 10
            return java.util.Calendar.getInstance().apply {
                timeInMillis = now - whole * day
                set(java.util.Calendar.HOUR_OF_DAY, hour); set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        suspend fun spend(g: G, title: String, rupees: Int, payer: Long, among: List<Long>, category: String, daysAgo: Double, note: String = "", place: String = "") =
            add(g, title, rupees * 100L, payer, equally(rupees * 100L, among), category, ago(daysAgo), note = note, place = place)

        /** Percent, shares or adjust, worked out by the app's own split, with the values kept as the form would keep them. */
        suspend fun weighted(g: G, title: String, rupees: Int, payer: Long, mode: SplitMode, values: Map<Long, String>, category: String, daysAgo: Double, note: String = "") {
            val total = rupees * 100L
            val split = computeSplit(mode, total, values.keys.toList(), values)
            check(split.ok) { "Sample split doesn't add up: $title" }
            val meta = JSONObject().put("mode", mode.key).put("values", JSONObject().apply { values.forEach { (id, v) -> put(g.uuids.getValue(id), v) } })
            add(g, title, total, payer, split.shares.toList(), category, ago(daysAgo), mode = mode.key, meta = meta.toString(), note = note)
        }

        /** A bill in a foreign currency, at the rate the group saved. */
        suspend fun abroad(g: G, title: String, currency: String, units: Double, rate: Double, payer: Long, among: List<Long>, category: String, daysAgo: Double, note: String = "", place: String = "") {
            val minor = kotlin.math.round(units * 100).toLong()
            val paise = Currencies.toPaise(currency, minor, rate)
            add(g, title, paise, payer, equally(paise, among), category, ago(daysAgo), note = note, place = place, currency = currency, orig = minor, rate = rate)
        }

        /** A time [daysAgo] days back, at [hour]:00, for repeats and trip dates that read as whole days. */
        fun at(daysAgo: Int, hour: Int = 10): Long = java.util.Calendar.getInstance().apply {
            timeInMillis = now - daysAgo * day
            set(java.util.Calendar.HOUR_OF_DAY, hour); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        /**
         * A repeating expense (v1.31) that started at [first], with every copy that has come due since,
         * made exactly as [runRecurring] makes them. [pausedDaysAgo] leaves it paused.
         */
        suspend fun repeating(g: G, title: String, rupees: Int, payer: Long, among: List<Long>, category: String, freq: String, dayOfMonth: Int, first: Long, pausedDaysAgo: Int? = null) {
            val amount = rupees * 100L
            val shares = equally(amount, among)
            val rule = RecurringEntity(
                groupId = g.id, title = title, amount = amount, paidBy = g.uuids.getValue(payer), category = category, splitMode = "equal",
                shares = JSONObject().apply { shares.forEach { (id, v) -> put(g.uuids.getValue(id), v) } }.toString(),
                freq = freq, day = dayOfMonth, anchor = first, nextAt = first, made = 0, createdAt = first, updatedAt = first,
            )
            val stopAt = pausedDaysAgo?.let { now - it * day } ?: now
            var r = rule
            var t = first
            while (t <= stopAt) {
                add(g, title, amount, payer, shares, category, t, meta = Recurring.tag("", rule.uuid),
                    uuid = if (t == first) newUuid() else Recurring.copyUuid(rule.uuid, t))
                r = r.copy(made = r.made + 1)
                t = Recurring.nextAfter(rule, t)
            }
            dao.insertRecurring(r.copy(nextAt = t, paused = pausedDaysAgo != null, pausedAt = if (pausedDaysAgo != null) stopAt else 0))
        }

        suspend fun paid(g: G, from: Long, to: Long, rupees: Int, daysAgo: Double, method: String) {
            val t = ago(daysAgo)
            dao.insertSettlement(SettlementEntity(groupId = g.id, fromMember = from, toMember = to, amount = rupees * 100L, createdAt = t, updatedAt = t, method = method))
        }

        // ---- A Goa trip with four friends, two weeks ago: every way of splitting, and a bill split by items
        val goa = group(
            "goa", "Goa trip", "beach_trip", 24, listOf("Aditi Kulkarni", "Rohan Desai", "Meher Gill", "Vikram Reddy"),
            tripStart = at(20, 0), tripEnd = at(14, 0),
        )
        run {
            // Two people booked the flights between them
            val payers = JSONObject().put(goa.uuids.getValue(goa["me"]), 1_290_000L).put(goa.uuids.getValue(goa["Aditi"]), 860_000L)
            add(goa, "Flights to Goa", 2_150_000L, goa["me"], equally(2_150_000L, goa.all), "flights", ago(26.0),
                meta = JSONObject().put("mode", "equal").put("payers", payers).toString())
        }
        // Vikram came a night late, so he has two shares of the villa to everyone else's three
        weighted(goa, "Villa, three nights", 18000, goa["Rohan"], SplitMode.Shares,
            mapOf(goa["me"] to "3", goa["Aditi"] to "3", goa["Rohan"] to "3", goa["Meher"] to "3", goa["Vikram"] to "2"),
            "hotels_stays", 20.0, note = "Vikram joined on day two")
        spend(goa, "Seafood at Britto's", 4200, goa["Aditi"], goa.all, "dining_out", 19.4, place = "Baga")
        spend(goa, "Scooter rental", 2400, goa["me"], goa.of("me", "Rohan", "Meher"), "vehicle_rental", 19.0, note = "Two scooters for three days")
        run {
            // Dinner at the shack, split by items (canvas 27): who had what, then 10% tax and service
            val items = listOf(
                BillItem("Prawn curry rice", 78_000, setOf(goa["me"], goa["Meher"])),
                BillItem("Fish thali", 52_000, setOf(goa["Rohan"])),
                BillItem("Kingfish fry", 64_000, setOf(goa["Aditi"], goa["Vikram"])),
                BillItem("Veg thali", 38_000, setOf(goa["Meher"])),
                BillItem("Feni cocktails ×4", 96_000, setOf(goa["me"], goa["Aditi"], goa["Rohan"], goa["Vikram"])),
                BillItem("Bebinca", 22_000, goa.all.toSet()),
            )
            val bill = Bill(items, tax = 35_000, taxPct = "10")
            val shares = bill.shares(goa.all)!!
            val meta = JSONObject().put("mode", "exact").put("bill", bill.toJson { goa.uuids[it] })
            add(goa, "Dinner at the shack", bill.total, goa["Vikram"], shares.toList(), "dining_out", ago(17.6), mode = "exact", meta = meta.toString(), place = "Palolem")
        }
        spend(goa, "Dudhsagar day tour", 5000, goa["Meher"], goa.all, "activities_tours", 16.5)
        run {
            // Water sports: each paid for what they did
            val shares = listOf(goa["me"] to 150_000L, goa["Aditi"] to 150_000L, goa["Rohan"] to 90_000L, goa["Vikram"] to 60_000L)
            add(goa, "Water sports", 450_000L, goa["Aditi"], shares, "activities_tours", ago(15.6), mode = "exact", meta = JSONObject().put("mode", "exact").toString(),
                note = "Parasailing and jet ski")
        }
        spend(goa, "Cab to the airport", 1800, goa["Rohan"], goa.all, "cabs_rideshare", 14.3)
        paid(goa, goa["Meher"], goa["me"], 900, 12.0, "upi")
        paid(goa, goa["Vikram"], goa["Rohan"], 2000, 11.0, "cash")

        // ---- A flat shared with two flatmates: rent, Wi-Fi and help repeat by themselves
        val flat = group("flat", "Flat 4B", "flatmates", 80, listOf("Ananya Bose", "Farhan Qureshi"))
        fun firstOfMonth(monthsBack: Int, dom: Int): Long = java.util.Calendar.getInstance().apply {
            timeInMillis = now
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            add(java.util.Calendar.MONTH, -monthsBack)
            set(java.util.Calendar.DAY_OF_MONTH, if (dom <= 0) getActualMaximum(java.util.Calendar.DAY_OF_MONTH) else minOf(dom, getActualMaximum(java.util.Calendar.DAY_OF_MONTH)))
            set(java.util.Calendar.HOUR_OF_DAY, 10); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        repeating(flat, "Rent", 36000, flat["Ananya"], flat.all, "rent", RepeatSpec.MONTH, 1, firstOfMonth(2, 1))
        repeating(flat, "Wi-Fi", 999, flat["Farhan"], flat.all, "wifi_broadband", RepeatSpec.MONTH, 5, firstOfMonth(2, 5))
        repeating(flat, "House help", 4500, flat["me"], flat.all, "maid_help", RepeatSpec.MONTH, 0, firstOfMonth(2, 0))
        // Paused while the subscription is on hold
        repeating(flat, "Netflix", 649, flat["Farhan"], flat.all, "streaming", RepeatSpec.MONTH, 12, firstOfMonth(2, 12), pausedDaysAgo = 6)
        // The AC is in my room, so I pay ₹300 more of the power bill
        val adjust = mapOf(flat["me"] to "300", flat["Ananya"] to "0", flat["Farhan"] to "0")
        weighted(flat, "Electricity", 2100, flat["me"], SplitMode.Adjust, adjust, "electricity", 40.0, note = "AC in my room")
        weighted(flat, "Electricity", 2440, flat["me"], SplitMode.Adjust, adjust, "electricity", 10.0, note = "AC in my room")
        spend(flat, "Groceries", 2860, flat["me"], flat.all, "groceries", 9.0, place = "Big Bazaar")
        spend(flat, "Groceries", 3140, flat["Farhan"], flat.all, "groceries", 3.0)
        spend(flat, "Cooking gas", 905, flat["Ananya"], flat.all, "cooking_gas", 5.0)
        paid(flat, flat["me"], flat["Ananya"], 8000, 20.0, "upi")

        // ---- Chai with work friends, most weekdays, and a birthday someone isn't paying for
        val chai = group("chai", "Chai runs", "coffee_chai", 45, listOf("Tara Menon", "Siddharth Pillai", "Zoya Mirza", "Aditi Kulkarni"))
        val chaiPayers = listOf("me", "Tara", "Siddharth", "me", "Zoya", "Aditi", "me")
        listOf(40.0, 33.0, 26.0, 19.0, 11.0, 4.0, 1.0).forEachIndexed { i, d ->
            spend(chai, if (i % 3 == 2) "Samosas and chai" else "Chai", 240 + i * 35, chai[chaiPayers[i]], chai.all, if (i % 3 == 2) "snacks" else "coffee_bakery", d)
        }
        spend(chai, "Zoya's birthday cake", 1200, chai["Tara"], chai.of("me", "Tara", "Siddharth", "Aditi"), "gifts", 6.0, note = "Don't tell Zoya")
        weighted(chai, "Friday lunch", 2400, chai["Siddharth"], SplitMode.Percent,
            mapOf(chai["me"] to "20", chai["Tara"] to "20", chai["Siddharth"] to "30", chai["Zoya"] to "15", chai["Aditi"] to "15"),
            "dining_out", 8.0, note = "Siddharth had the thali, the rest of us had dosas")
        // Monday's filter coffee, by itself every week
        repeating(chai, "Monday filter coffee", 300, chai["Zoya"], chai.all, "coffee_bakery", RepeatSpec.WEEK, 0,
            at((21..27).first { java.util.Calendar.getInstance().apply { timeInMillis = now - it * day }.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.MONDAY }, 11))

        // ---- Dubai, happening now: dirhams and dollars beside rupees, a budget, and a part payment
        val aed = 22.75
        val usd = 83.40
        val dubai = group(
            "dubai", "Dubai trip", "flight_trip", 32, listOf("Karthik Subramanian", "Neha Joshi", "Dev Sharma"),
            tripStart = at(4, 0), tripEnd = at(-2, 0), budget = 3_00_000_00L,
            rates = JSONObject().put("AED", aed).put("USD", usd).toString(),
        )
        spend(dubai, "Flights to Dubai", 74800, dubai["me"], dubai.all, "flights", 30.0, note = "Return, with 30 kg each")
        spend(dubai, "Visas", 26000, dubai["Karthik"], dubai.all, "taxes_fees", 25.0)
        abroad(dubai, "Hotel, five nights", "AED", 3250.0, aed, dubai["Karthik"], dubai.all, "hotels_stays", 3.9, place = "Deira")
        abroad(dubai, "Metro cards", "AED", 120.0, aed, dubai["Dev"], dubai.all, "auto_public_transit", 3.8)
        abroad(dubai, "eSIMs for the week", "USD", 36.0, usd, dubai["Dev"], dubai.all, "uncategorized", 3.7)
        abroad(dubai, "Desert safari", "AED", 1040.0, aed, dubai["Neha"], dubai.all, "activities_tours", 2.6)
        abroad(dubai, "At the Top, Burj Khalifa", "AED", 596.0, aed, dubai["me"], dubai.of("me", "Karthik", "Neha"), "activities_tours", 1.8,
            note = "Dev skipped it for the fountain show")
        abroad(dubai, "Shawarma run", "AED", 96.0, aed, dubai["Karthik"], dubai.all, "dining_out", 0.9, place = "Al Rigga")
        paid(dubai, dubai["Dev"], dubai["me"], 10000, 2.0, "upi")

        // ---- Just you and a friend (1:1): concert tickets she owes in full, and a part payment back
        val ira = group("ira", "Ira Chatterjee", "couple", 28, listOf("Ira Chatterjee"), kind = GroupKind.DIRECT)
        spend(ira, "Concert tickets", 9000, ira["me"], ira.of("Ira"), "events_concerts", 25.0, note = "Her ticket, on my card")
        spend(ira, "Cab home", 480, ira["Ira"], ira.all, "cabs_rideshare", 24.8)
        spend(ira, "Lunch at Toit", 1860, ira["Ira"], ira.all, "dining_out", 8.0, place = "Indiranagar")
        paid(ira, ira["Ira"], ira["me"], 4000, 20.0, "upi")

        // ---- An old weekend, all settled up and hidden (Groups → Hidden)
        val lonavala = group("lonavala", "Lonavala weekend", "weekend_party", 130, listOf("Rohan Desai", "Meher Gill", "Yash Agarwal"), hidden = true)
        spend(lonavala, "Villa for two nights", 12000, lonavala["Yash"], lonavala.all, "hotels_stays", 120.0)
        spend(lonavala, "Food and drinks", 3200, lonavala["me"], lonavala.all, "dining_out", 119.0)
        paid(lonavala, lonavala["me"], lonavala["Yash"], 600, 110.0, "upi")
        paid(lonavala, lonavala["Rohan"], lonavala["Yash"], 3800, 110.0, "upi")
        paid(lonavala, lonavala["Meher"], lonavala["Yash"], 3800, 108.0, "cash")
    }

    /** Takes out the sample groups and everything in them. The person's own groups are untouched. */
    /**
     * Takes the sample groups out and returns how to put them back exactly as they were (with any
     * expenses the person added to them), or null when there were none.
     */
    suspend fun removeSampleData(data: AppData, message: String): UndoAction? = tx {
        val snapshots = SAMPLE_KEYS.mapNotNull { key -> dao.groupByUuid(SAMPLE_PREFIX + key)?.let { exportGroup(data, it.id, includeIdentity = true) } }
        removeSampleNow()
        if (snapshots.isEmpty()) null else UndoAction.RestoreGroups(snapshots, message)
    }

    private suspend fun removeSampleNow() {
        for (key in SAMPLE_KEYS) {
            dao.groupByUuid(SAMPLE_PREFIX + key)?.let { dao.deleteGroupCascade(it.id) }
        }
    }

    // ---------------------------------------------------------------- Expenses & settlements

    suspend fun addExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>) {
        val e = expense.copy(title = expense.title.capFirst().take(EXPENSE_TITLE_MAX), updatedAt = System.currentTimeMillis())
        dao.insertExpense(e, shares.filter { it.second > 0 })
        unhide(e.groupId)
        log(e.groupId, "added", "${nameOf(e.paidBy, e.groupId)} added “${e.title}” · ${Money.format(e.amount)}")
    }

    suspend fun updateExpense(expense: ExpenseEntity, shares: List<Pair<Long, Long>>): UndoAction? {
        val old = dao.expenseById(expense.id) ?: return null
        val oldShares = dao.sharesOf(old.id).map { it.memberId to it.amount }
        val e = expense.copy(title = expense.title.capFirst().take(EXPENSE_TITLE_MAX), updatedAt = bump(old.updatedAt))
        dao.replaceExpense(e, shares.filter { it.second > 0 })
        val changes = buildList {
            if (old.amount != e.amount) add("${Money.format(old.amount)} → ${Money.format(e.amount)}")
            if (old.paidBy != e.paidBy) add("paid by ${nameOf(e.paidBy, e.groupId)}")
            if (old.title != e.title) add("renamed from “${old.title}”")
            if (old.splitMode != e.splitMode || oldShares.toSet() != shares.filter { it.second > 0 }.toSet()) add("split updated")
            if (old.category != e.category) add("category set to ${Categories.resolve(e.category, e.title).name}")
        }
        log(e.groupId, "edited", "Edited “${e.title}”" + if (changes.isEmpty()) "" else ": " + changes.joinToString(", "))
        return UndoAction.RestoreExpense(old, oldShares, "Updated “${e.title}”")
    }

    suspend fun deleteExpense(expense: ExpenseEntity): UndoAction {
        val shares = dao.sharesOf(expense.id).map { it.memberId to it.amount }
        dao.updateExpenseRow(expense.copy(deleted = true, updatedAt = bump(expense.updatedAt)))
        log(expense.groupId, "deleted", "Deleted “${expense.title}” · ${Money.format(expense.amount)}")
        return UndoAction.RestoreExpense(expense, shares, "Deleted “${expense.title}”")
    }

    /** Null (nothing saved) for a payment of nothing, or to yourself. */
    suspend fun recordPayment(groupId: Long, from: Long, to: Long, amount: Long, method: String = ""): UndoAction? {
        if (amount <= 0L || from == to) return null
        val s = SettlementEntity(groupId = groupId, fromMember = from, toMember = to, amount = amount, method = method)
        val id = dao.insertSettlement(s)
        unhide(groupId)
        val a = nameOf(from, groupId)
        val b = nameOf(to, groupId)
        log(groupId, "paid", "$a paid $b ${Money.format(amount)}")
        return UndoAction.DeletePayment(s.copy(id = id), "Recorded payment: $a → $b")
    }

    suspend fun deleteSettlement(settlement: SettlementEntity): UndoAction {
        dao.updateSettlement(settlement.copy(deleted = true, updatedAt = bump(settlement.updatedAt)))
        val a = nameOf(settlement.fromMember, settlement.groupId)
        val b = nameOf(settlement.toMember, settlement.groupId)
        log(settlement.groupId, "deleted", "Deleted payment: $a → $b · ${Money.format(settlement.amount)}")
        return UndoAction.RestoreSettlement(settlement, "Deleted payment ($a → $b)")
    }

    /**
     * Undo straight from the activity list: a recorded payment ("paid") is deleted again; a deleted
     * expense ("deleted") comes back. Entries don't keep an id, so it finds the payment recorded at
     * the same moment for the same amount, or the latest deleted expense with the same title and
     * amount. Returns what undoes this undo, or null when nothing matches any more.
     */
    suspend fun undoFromActivity(a: ActivityEntity): Pair<Boolean, UndoAction?> {
        when (a.kind) {
            "paid" -> {
                val s = dao.settlementsOf(a.groupId).filter { !it.deleted && kotlin.math.abs(it.createdAt - a.at) < 10_000 && a.text.contains(Money.format(it.amount)) }
                    .minByOrNull { kotlin.math.abs(it.createdAt - a.at) } ?: return false to null
                return true to deleteSettlement(s)
            }
            "deleted" -> {
                val title = a.text.substringAfter("“", "").substringBefore("”", "")
                if (title.isEmpty()) return false to null
                val e = dao.expensesOf(a.groupId).filter { it.deleted && it.title == title && a.text.contains(Money.format(it.amount)) }
                    .maxByOrNull { it.updatedAt } ?: return false to null
                val shares = dao.sharesOf(e.id).map { it.memberId to it.amount }
                undo(UndoAction.RestoreExpense(e, shares, "Deleted “${e.title}”"))
                return true to null
            }
        }
        return false to null
    }

    suspend fun undo(action: UndoAction) {
        when (action) {
            // Soft-deleted, so the same copy (same id) is never added again
            is UndoAction.DeleteCopies -> action.expenseIds.forEach { id -> dao.expenseById(id)?.takeIf { !it.deleted }?.let { deleteExpense(it) } }
            is UndoAction.RestoreExpense -> {
                val current = dao.expenseById(action.expense.id)?.updatedAt ?: action.expense.updatedAt
                dao.replaceExpense(action.expense.copy(deleted = false, updatedAt = bump(current)), action.shares)
                log(action.expense.groupId, "undo", "Undid: ${action.message}")
            }
            is UndoAction.DeletePayment -> {
                val current = dao.settlementById(action.settlement.id)?.updatedAt ?: action.settlement.updatedAt
                dao.updateSettlement(action.settlement.copy(deleted = true, updatedAt = bump(current)))
                log(action.settlement.groupId, "undo", "Undid: ${action.message}")
            }
            is UndoAction.RestoreSettlement -> {
                val current = dao.settlementById(action.settlement.id)?.updatedAt ?: action.settlement.updatedAt
                dao.updateSettlement(action.settlement.copy(deleted = false, updatedAt = bump(current)))
                log(action.settlement.groupId, "undo", "Undid: ${action.message}")
            }
            is UndoAction.RestoreGroup -> {
                val root = JSONObject(action.snapshot)
                val meUuid = root.optString("meUuid").ifEmpty { null }
                val id = tx { mergeGroupNow(root, meUuid, revive = true) }
                if (id != null) log(id, "undo", "Group restored")
            }
            is UndoAction.RestoreGroups -> tx {
                for (snapshot in action.snapshots) {
                    val root = JSONObject(snapshot)
                    mergeGroupNow(root, root.optString("meUuid").ifEmpty { null }, revive = true)
                }
            }
        }
    }

    // ---------------------------------------------------------------- Group snapshots (sync, QR, files)

    /**
     * The whole group as JSON, keyed by uuids so another phone can merge it.
     * Deleted expenses and payments are included so deletions travel too.
     */
    // ---------------------------------------------------------------- Repeating expenses (v1.31)

    /** A copy of a repeating expense that [runRecurring] just added. */
    class AddedCopy(val rule: RecurringEntity, val expense: ExpenseEntity, val ways: Int)

    private suspend fun sharesJson(groupId: Long, shares: List<Pair<Long, Long>>): String {
        val byId = dao.membersOf(groupId).associateBy { it.id }
        return JSONObject().apply { shares.filter { it.second > 0 }.forEach { (id, v) -> byId[id]?.let { put(it.uuid, v) } } }.toString()
    }

    /** Saves [expense] as the first time, and a rule that adds it again as [spec] says. */
    suspend fun addRepeating(expense: ExpenseEntity, shares: List<Pair<Long, Long>>, spec: RepeatSpec) = tx {
        val payer = dao.memberById(expense.paidBy) ?: return@tx
        val now = System.currentTimeMillis()
        val rule = RecurringEntity(
            groupId = expense.groupId, title = expense.title.capFirst().take(EXPENSE_TITLE_MAX), amount = expense.amount, paidBy = payer.uuid,
            category = expense.category, splitMode = expense.splitMode, splitMeta = Recurring.untag(expense.splitMeta),
            shares = sharesJson(expense.groupId, shares), currency = expense.currency, origAmount = expense.origAmount, rate = expense.rate,
            note = expense.note, place = expense.place, freq = spec.freq, day = spec.day, anchor = expense.createdAt,
            nextAt = Recurring.nextAfter(spec.freq, spec.day, expense.createdAt, expense.createdAt),
            endAfter = spec.endAfter, endAt = spec.endAt, made = 1, createdAt = now, updatedAt = now,
        )
        addExpense(expense.copy(splitMeta = Recurring.tag(expense.splitMeta, rule.uuid)), shares)
        dao.insertRecurring(rule)
        log(expense.groupId, "added", "“${rule.title}” repeats every ${spec.freq}")
    }

    /** Edit (26d): the amount, split and schedule for the times to come. Copies already added stay as they are. */
    suspend fun updateRepeating(ruleId: Long, expense: ExpenseEntity, shares: List<Pair<Long, Long>>, spec: RepeatSpec) = tx {
        val old = dao.recurringById(ruleId) ?: return@tx
        val payer = dao.memberById(expense.paidBy) ?: return@tx
        val now = System.currentTimeMillis()
        // A new schedule starts from today; the same one keeps its next date
        val anchor = old.anchor
        val next = if (old.freq == spec.freq && old.day == spec.day) old.nextAt else Recurring.nextAfter(spec.freq, spec.day, anchor, now)
        dao.updateRecurring(old.copy(
            title = expense.title.capFirst().take(EXPENSE_TITLE_MAX), amount = expense.amount, paidBy = payer.uuid, category = expense.category,
            splitMode = expense.splitMode, splitMeta = Recurring.untag(expense.splitMeta), shares = sharesJson(old.groupId, shares),
            currency = expense.currency, origAmount = expense.origAmount, rate = expense.rate, note = expense.note, place = expense.place,
            freq = spec.freq, day = spec.day, anchor = anchor, nextAt = next, endAfter = spec.endAfter, endAt = spec.endAt,
            // An edit is the answer to "a member left, update it"
            paused = false, pausedAt = 0, updatedAt = bump(old.updatedAt),
        ))
        log(old.groupId, "edited", "Edited repeating “${expense.title}”")
    }

    /** Skip next (26d): the next time is passed over; the ones after come as usual. */
    suspend fun skipNext(ruleId: Long) {
        val r = dao.recurringById(ruleId) ?: return
        val next = Recurring.nextAfter(r, r.nextAt)
        dao.updateRecurring(r.copy(nextAt = next, updatedAt = bump(r.updatedAt)))
        log(r.groupId, "edited", "Skipped the next “${r.title}”")
    }

    suspend fun setPaused(ruleId: Long, paused: Boolean) {
        val r = dao.recurringById(ruleId) ?: return
        val now = System.currentTimeMillis()
        // Resumed: what fell due while it was paused isn't added; it carries on from the next time
        val next = if (!paused && r.nextAt <= now) Recurring.nextAfter(r, now) else r.nextAt
        dao.updateRecurring(r.copy(paused = paused, pausedAt = if (paused) now else 0, nextAt = next, updatedAt = bump(r.updatedAt)))
        log(r.groupId, "edited", (if (paused) "Paused" else "Resumed") + " repeating “${r.title}”")
    }

    /** Stop (26d): no more copies. The row stays as a marker so the stop reaches other phones. */
    suspend fun stopRepeating(ruleId: Long) {
        val r = dao.recurringById(ruleId) ?: return
        dao.updateRecurring(r.copy(deleted = true, updatedAt = bump(r.updatedAt)))
        log(r.groupId, "edited", "Stopped repeating “${r.title}”")
    }

    /**
     * Adds every copy that has come due by [now], each with its own date, for the rules this phone
     * set up. Run when the app opens and once a day in the background.
     */
    suspend fun runRecurring(now: Long = System.currentTimeMillis()): List<AddedCopy> = tx {
        val added = ArrayList<AddedCopy>()
        for (start in dao.allRecurring()) {
            var r = start
            if (r.deleted || r.paused || !r.mine || r.nextAt > now) continue
            val group = dao.groupById(r.groupId)
            if (group == null || group.deleted) continue
            val members = dao.membersOf(r.groupId).filter { !it.deleted }.associateBy { it.uuid }
            val payer = members[r.paidBy]
            val sharesObj = runCatching { JSONObject(r.shares) }.getOrNull()
            val shares = sharesObj?.keys()?.asSequence()?.map { u -> members[u]?.id to sharesObj.optLong(u) }?.toList().orEmpty()
            if (payer == null || shares.isEmpty() || shares.any { it.first == null }) {
                // Someone in it has left: wait for an edit rather than guess
                dao.updateRecurring(r.copy(paused = true, pausedAt = now, updatedAt = bump(r.updatedAt)))
                continue
            }
            var guard = 0
            while (!r.paused && r.nextAt <= now && guard++ < 120) {
                if (Recurring.finished(r)) break
                val uuid = Recurring.copyUuid(r.uuid, r.nextAt)
                if (dao.expenseByUuid(uuid) == null) {
                    val e = ExpenseEntity(
                        groupId = r.groupId, title = r.title, amount = r.amount, paidBy = payer.id, category = r.category,
                        splitMode = r.splitMode, createdAt = r.nextAt, uuid = uuid, updatedAt = now, currency = r.currency,
                        origAmount = r.origAmount, rate = r.rate, splitMeta = Recurring.tag(r.splitMeta, r.uuid), note = r.note, place = r.place,
                    )
                    val list = shares.map { it.first!! to it.second }
                    val id = dao.insertExpense(e, list.filter { it.second > 0 })
                    log(r.groupId, "added", "Added “${r.title}” · ${Money.format(r.amount)} (repeats)")
                    added += AddedCopy(r, e.copy(id = id), list.count { it.second > 0 })
                }
                r = r.copy(made = r.made + 1, nextAt = Recurring.nextAfter(r, r.nextAt))
            }
            r = if (Recurring.finished(r)) r.copy(deleted = true) else r
            if (r != start) dao.updateRecurring(r.copy(updatedAt = bump(start.updatedAt)))
            if (added.any { it.rule.groupId == r.groupId }) unhide(r.groupId)
        }
        added
    }

    private fun ruleJson(r: RecurringEntity): JSONObject = JSONObject()
        .put("uuid", r.uuid).put("title", r.title).put("amount", r.amount).put("paidBy", r.paidBy).put("category", r.category)
        .put("splitMode", r.splitMode).put("splitMeta", r.splitMeta).put("shares", r.shares).put("currency", r.currency)
        .put("origAmount", r.origAmount).put("rate", r.rate).put("note", r.note).put("place", r.place).put("freq", r.freq)
        .put("day", r.day).put("anchor", r.anchor).put("nextAt", r.nextAt).put("endAfter", r.endAfter).put("endAt", r.endAt)
        .put("made", r.made).put("paused", r.paused).put("pausedAt", r.pausedAt).put("createdAt", r.createdAt)
        .put("updatedAt", r.updatedAt).put("deleted", r.deleted)

    private fun ruleFrom(o: JSONObject, groupId: Long, mine: Boolean): RecurringEntity = RecurringEntity(
        uuid = o.getString("uuid"), groupId = groupId, title = o.getString("title"), amount = o.getLong("amount"),
        paidBy = o.getString("paidBy"), category = o.optString("category"), splitMode = o.optString("splitMode", "equal"),
        splitMeta = o.optString("splitMeta"), shares = o.optString("shares", "{}"), currency = o.optString("currency", "INR"),
        origAmount = o.optLong("origAmount"), rate = o.optDouble("rate", 1.0), note = o.optString("note"), place = o.optString("place"),
        freq = o.optString("freq", RepeatSpec.MONTH), day = o.optInt("day"), anchor = o.optLong("anchor"), nextAt = o.optLong("nextAt"),
        endAfter = o.optInt("endAfter"), endAt = o.optLong("endAt"), made = o.optInt("made", 1), paused = o.optBoolean("paused"),
        pausedAt = o.optLong("pausedAt"), mine = mine, createdAt = o.optLong("createdAt"), updatedAt = o.optLong("updatedAt"),
        deleted = o.optBoolean("deleted"),
    )

    fun exportGroup(data: AppData, groupId: Long, includeIdentity: Boolean = false): String {
        val g = data.group(groupId) ?: return "{}"
        val members = data.rawMembersOf(groupId)
        val uuidOf = (members + data.removedMembers.filter { it.groupId == groupId }).associate { it.id to it.uuid }
        val root = JSONObject()
        root.put("app", "splitr").put("version", 2)
        if (includeIdentity) members.firstOrNull { it.isMe }?.let { root.put("meUuid", it.uuid) }
        // An undo snapshot (this phone only) keeps the group hidden; a shared file never carries that
        root.put("group", JSONObject().put("uuid", g.uuid).put("name", g.name).put("icon", g.icon).put("kind", g.kind).put("createdAt", g.createdAt)
            .put("updatedAt", g.updatedAt).put("budget", g.budget ?: -1L).put("defaultSplit", g.defaultSplit).put("rates", g.rates)
            .put("tripStart", g.tripStart).put("tripEnd", g.tripEnd).apply { if (includeIdentity) put("hidden", g.hidden) })
        root.put("members", JSONArray().apply {
            members.forEach {
                val upi = if (it.isMe) myUpi.ifBlank { it.upi } else it.upi
                put(JSONObject().put("uuid", it.uuid).put("name", it.name).put("color", it.colorIndex).put("updatedAt", it.updatedAt).put("upi", upi))
            }
            // Removed members travel as markers so the removal reaches the other phones
            data.removedMembers.filter { it.groupId == groupId }.forEach {
                put(JSONObject().put("uuid", it.uuid).put("name", it.name).put("color", it.colorIndex).put("updatedAt", it.updatedAt)
                    .put("upi", it.upi).put("deleted", true))
            }
        })
        root.put("expenses", JSONArray().apply {
            data.allExpenses.filter { it.groupId == groupId }.forEach { e ->
                put(expenseJson(e, data.sharesOf(e.id).map { it.memberId to it.amount }, uuidOf))
            }
        })
        root.put("settlements", JSONArray().apply {
            data.allSettlements.filter { it.groupId == groupId }.forEach { s ->
                put(JSONObject().put("uuid", s.uuid).put("from", uuidOf[s.fromMember] ?: "").put("to", uuidOf[s.toMember] ?: "")
                    .put("amount", s.amount).put("createdAt", s.createdAt).put("updatedAt", s.updatedAt).put("deleted", s.deleted).put("method", s.method))
            }
        })
        // Repeating expenses (v1.31): shown on the other phone, but only this one adds the copies
        root.put("recurring", JSONArray().apply { data.recurringAll.filter { it.groupId == groupId }.forEach { put(ruleJson(it)) } })
        return root.toString()
    }

    private fun expenseJson(expense: ExpenseEntity, shares: List<Pair<Long, Long>>, uuidOf: Map<Long, String>): JSONObject =
        JSONObject()
            .put("uuid", expense.uuid).put("title", expense.title).put("amount", expense.amount)
            .put("paidBy", uuidOf[expense.paidBy].orEmpty()).put("category", expense.category)
            .put("splitMode", expense.splitMode).put("createdAt", expense.createdAt).put("updatedAt", expense.updatedAt)
            .put("deleted", expense.deleted).put("currency", expense.currency).put("origAmount", expense.origAmount)
            .put("rate", expense.rate).put("splitMeta", expense.splitMeta).put("note", expense.note).put("place", expense.place)
            .put("shares", JSONArray().apply {
                for ((memberId, amount) in shares) {
                    put(JSONObject().put("member", uuidOf[memberId].orEmpty()).put("amount", amount))
                }
            })

    /** Parsed but not yet saved, so the user can say which member they are. */
    class ImportPreview(
        val json: JSONObject,
        val groupName: String,
        val memberNames: List<Pair<String, String>>,
        /** The group is on this phone (and not deleted here): merging needs no questions. */
        val alreadyHere: Boolean,
        /** A notice that a friend deleted the group. */
        val isDeletion: Boolean = false,
        val deletedBy: String = "",
    )

    suspend fun previewImport(text: String): ImportPreview? = try {
        val root = upgradeV1(JSONObject(text))
        if (root == null) null else {
            val members = root.getJSONArray("members")
            val g = root.getJSONObject("group")
            val local = dao.groupByUuid(g.getString("uuid"))
            ImportPreview(
                json = root,
                groupName = g.getString("name"),
                memberNames = (0 until members.length()).map { i -> members.getJSONObject(i) }
                    .filter { !it.optBoolean("deleted", false) }
                    .map { it.getString("uuid") to it.getString("name") },
                alreadyHere = local != null && !local.deleted,
                isDeletion = g.optBoolean("deleted", false),
                deletedBy = g.optString("deletedBy", ""),
            )
        }
    } catch (_: JSONException) {
        null
    } catch (_: SQLiteException) {
        null
    }

    /** Formats the same JSON value identically regardless of object key order or whitespace. */
    private fun canonicalJson(value: Any): String = when (value) {
        is JSONObject -> value.keys().asSequence().sorted().joinToString(",", "{", "}") { key ->
            JSONObject.quote(key) + ":" + canonicalJson(value.get(key))
        }
        is JSONArray -> (0 until value.length()).joinToString(",", "[", "]") { canonicalJson(value.get(it)) }
        is String -> JSONObject.quote(value)
        else -> value.toString()
    }

    /** Version 1 has no group identity. Derive stable IDs from the contents of the legacy file. */
    private fun upgradeV1(root: JSONObject): JSONObject? {
        if (root.optString("app") != "splitr") return null
        if (root.optInt("version", 1) >= 2) return root
        val fingerprint = UUID.nameUUIDFromBytes(canonicalJson(root.put("version", 1)).toByteArray(Charsets.UTF_8))
        fun legacyUuid(key: String) = UUID.nameUUIDFromBytes("splitr-v1:$fingerprint:$key".toByteArray(Charsets.UTF_8)).toString()
        val ids = HashMap<Long, String>()
        val members = root.getJSONArray("members")
        for (i in 0 until members.length()) {
            val m = members.getJSONObject(i)
            val id = m.getLong("id")
            val u = legacyUuid("member:$id")
            ids[id] = u
            m.put("uuid", u).put("updatedAt", 1)
        }
        root.getJSONObject("group").put("uuid", legacyUuid("group")).put("updatedAt", 1)
        val ex = root.getJSONArray("expenses")
        for (i in 0 until ex.length()) {
            val e = ex.getJSONObject(i)
            e.put("uuid", legacyUuid("expense:$i")).put("paidBy", ids[e.getLong("paidBy")] ?: "").put("updatedAt", e.optLong("createdAt", 1))
            val sh = e.getJSONArray("shares")
            for (j in 0 until sh.length()) sh.getJSONObject(j).let { it.put("member", ids[it.getLong("member")] ?: "") }
        }
        val st = root.optJSONArray("settlements") ?: JSONArray()
        for (i in 0 until st.length()) {
            val s = st.getJSONObject(i)
            s.put("uuid", legacyUuid("settlement:$i")).put("from", ids[s.getLong("from")] ?: "").put("to", ids[s.getLong("to")] ?: "").put("updatedAt", s.optLong("createdAt", 1))
        }
        root.put("version", 2)
        return root
    }

    /**
     * Merge a group snapshot into this phone. Newer edits win, rows only this phone has are kept,
     * and deletions are respected. [meUuid] marks which member is the owner of this phone when the
     * group is new here. Returns the local group id.
     */
    /**
     * [revive]: the person chose to (re)join, or is undoing a delete, so a group deleted on this
     * phone comes back. Without it (automatic syncs), a deleted group stays deleted.
     */
    private fun mergeRates(localRates: String, incomingRates: String, incomingNewer: Boolean): String {
        if (incomingRates.isBlank() || incomingRates == "{}") return localRates.ifBlank { "{}" }
        if (localRates.isBlank() || localRates == "{}") return incomingRates
        val base = runCatching { JSONObject(if (incomingNewer) localRates else incomingRates) }.getOrElse { JSONObject() }
        val over = runCatching { JSONObject(if (incomingNewer) incomingRates else localRates) }.getOrElse { JSONObject() }
        val keys = over.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            base.put(k, over.opt(k))
        }
        return base.toString()
    }

    suspend fun mergeGroup(root: JSONObject, meUuid: String?, revive: Boolean = false): Long? = tx {
        if (!root.getJSONObject("group").optBoolean("deleted", false)) {
            validateImportedExpenses(root.getJSONArray("expenses"))
        }
        mergeGroupNow(root, meUuid, revive)
    }

    private suspend fun mergeGroupNow(root: JSONObject, meUuid: String?, revive: Boolean): Long? {
        val g = root.getJSONObject("group")
        if (g.optBoolean("deleted", false)) return null // deletion notices go through applyDeletion
        val gUuid = g.getString("uuid")
        val incomingGroupTime = incomingTime(g.optLong("updatedAt", 0))
        val budget = g.optLong("budget", -1L).takeIf { it >= 0 }
        val incomingRates = g.optString("rates", "{}")
        var local = dao.groupByUuid(gUuid)
        if (local != null && local.deleted) {
            if (!revive) return null
            dao.updateGroup(local.copy(
                name = g.getString("name"), icon = g.optString("icon", local.icon), budget = budget,
                defaultSplit = g.optString("defaultSplit", local.defaultSplit),
                tripStart = g.optLong("tripStart", local.tripStart), tripEnd = g.optLong("tripEnd", local.tripEnd),
                rates = mergeRates(local.rates, incomingRates, true),
                deleted = false, hidden = false, updatedAt = bump(maxOf(local.updatedAt, incomingGroupTime)),
            ))
            local = dao.groupById(local.id)
        }
        val groupId: Long
        // A revived group has no members left here, so it's set up like a new one (including "which one is you")
        val isNew = local == null || dao.membersOf(local.id).isEmpty()
        if (local == null) {
            groupId = dao.insertGroup(GroupEntity(
                name = g.getString("name"), icon = g.optString("icon", "other"), createdAt = g.optLong("createdAt", System.currentTimeMillis()),
                uuid = gUuid, updatedAt = incomingGroupTime, budget = budget, kind = g.optString("kind", GroupKind.GROUP),
                defaultSplit = g.optString("defaultSplit", ""), rates = incomingRates.ifBlank { "{}" },
                tripStart = g.optLong("tripStart", 0L), tripEnd = g.optLong("tripEnd", 0L),
                hidden = revive && g.optBoolean("hidden", false),
            ))
            local = dao.groupById(groupId)
        } else {
            groupId = local.id
            val mergedRates = mergeRates(local.rates, incomingRates, incomingGroupTime > local.updatedAt)
            if (incomingGroupTime > local.updatedAt) {
                dao.updateGroup(local.copy(
                    name = g.getString("name"), icon = g.optString("icon", local.icon), budget = budget, updatedAt = incomingGroupTime,
                    defaultSplit = g.optString("defaultSplit", local.defaultSplit), rates = mergedRates,
                    tripStart = g.optLong("tripStart", local.tripStart), tripEnd = g.optLong("tripEnd", local.tripEnd),
                ))
            } else if (mergedRates != local.rates) {
                dao.updateGroup(local.copy(rates = mergedRates))
            }
        }

        // Members
        val localMembers = dao.membersOf(groupId).associateBy { it.uuid }.toMutableMap()
        val members = root.getJSONArray("members")
        // Everyone the incoming expenses and payments mention: they can't be removed while they're in one
        val referenced = HashSet<String>()
        root.optJSONArray("expenses")?.let { ex ->
            for (i in 0 until ex.length()) {
                val e = ex.getJSONObject(i)
                if (e.optBoolean("deleted", false)) continue
                referenced += e.optString("paidBy")
                e.optJSONArray("shares")?.let { sh -> for (j in 0 until sh.length()) referenced += sh.getJSONObject(j).optString("member") }
                runCatching { JSONObject(e.optString("splitMeta")).optJSONObject("payers")?.keys()?.forEach { referenced += it } }
            }
        }
        root.optJSONArray("settlements")?.let { st ->
            for (i in 0 until st.length()) {
                val s = st.getJSONObject(i)
                if (s.optBoolean("deleted", false)) continue
                referenced += s.optString("from"); referenced += s.optString("to")
            }
        }
        val localActive = dao.expensesOf(groupId).filter { !it.deleted }
        val localSettlements0 = dao.settlementsOf(groupId).filter { !it.deleted }
        // Co-payers on a split-payment bill count too (they're named in its splitMeta, not paidBy)
        val localCoPayers = localActive.flatMap { e ->
            runCatching { JSONObject(e.splitMeta).optJSONObject("payers")?.keys()?.asSequence()?.toList().orEmpty() }.getOrDefault(emptyList())
        }.toSet()
        suspend fun usedHere(member: MemberEntity): Boolean =
            localActive.any { it.paidBy == member.id } || member.uuid in localCoPayers ||
                localSettlements0.any { it.fromMember == member.id || it.toMember == member.id } ||
                localActive.any { e -> dao.sharesOf(e.id).any { it.memberId == member.id && it.amount > 0 } }

        var newMembers = 0
        for (i in 0 until members.length()) {
            val m = members.getJSONObject(i)
            val u = m.getString("uuid")
            val time = incomingTime(m.optLong("updatedAt", 1))
            val incomingDeleted = m.optBoolean("deleted", false) && u !in referenced
            val existing = localMembers[u]
            if (existing == null) {
                val mine = isNew && u == meUuid
                val id = dao.insertMember(MemberEntity(groupId = groupId, name = m.getString("name"), colorIndex = m.optInt("color", i % 6),
                    isMe = mine, uuid = u, updatedAt = time, deleted = incomingDeleted && !mine,
                    upi = if (mine) myUpi.ifBlank { m.optString("upi", "") } else m.optString("upi", "")))
                localMembers[u] = MemberEntity(id = id, groupId = groupId, name = m.getString("name"), colorIndex = m.optInt("color"), isMe = false, uuid = u)
                if (!incomingDeleted) newMembers++
            } else if (time > existing.updatedAt) {
                // Older app versions don't send "upi": keep what's here. Your own UPI always comes from your profile.
                val upi = if (existing.isMe) existing.upi else m.optString("upi", existing.upi)
                // A removal only applies if this phone has nothing that still involves them
                val deleted = incomingDeleted && !existing.isMe && !usedHere(existing)
                val updated = existing.copy(
                    name = m.getString("name"), colorIndex = m.optInt("color", existing.colorIndex), updatedAt = time, upi = upi, deleted = deleted,
                )
                dao.updateMember(updated)
                localMembers[u] = updated
            }
        }
        // Someone removed here but in an incoming expense or payment comes back, so the numbers add up
        for (u in referenced) {
            val row = localMembers[u] ?: continue
            if (row.deleted) dao.updateMember(row.copy(deleted = false, updatedAt = bump(row.updatedAt)))
        }

        /**
         * The local id for a member uuid. If a snapshot mentions someone it doesn't list (an
         * incomplete file), they're added as a placeholder rather than dropped, so every share is
         * kept and expenses still add up; a later sync fills in their name.
         */
        suspend fun idOf(u: String): Long? {
            if (u.isBlank()) return null
            localMembers[u]?.let { return it.id }
            val id = dao.insertMember(MemberEntity(groupId = groupId, name = "Unknown member", colorIndex = localMembers.size % 6, isMe = false, uuid = u, updatedAt = 1))
            localMembers[u] = MemberEntity(id = id, groupId = groupId, name = "Unknown member", colorIndex = 0, isMe = false, uuid = u, updatedAt = 1)
            return id
        }

        // Expenses
        val localExpenses = dao.expensesOf(groupId).associateBy { it.uuid }
        val ex = root.getJSONArray("expenses")
        var changed = 0
        for (i in 0 until ex.length()) {
            val e = ex.getJSONObject(i)
            val payer = idOf(e.getString("paidBy")) ?: continue
            val shares = e.getJSONArray("shares").let { arr ->
                (0 until arr.length()).mapNotNull { j -> arr.getJSONObject(j).let { s -> idOf(s.getString("member"))?.let { it to s.getLong("amount") } } }
            }
            val payersKeys = runCatching { JSONObject(e.optString("splitMeta")).optJSONObject("payers")?.keys() }.getOrNull()
            if (payersKeys != null) {
                while (payersKeys.hasNext()) idOf(payersKeys.next())
            }
            val row = ExpenseEntity(
                groupId = groupId, title = e.getString("title"), amount = e.getLong("amount"), paidBy = payer,
                category = e.optString("category", "Other"), splitMode = e.optString("splitMode", "equal"),
                createdAt = e.optLong("createdAt"), uuid = e.getString("uuid"), updatedAt = e.optLong("updatedAt"),
                deleted = e.optBoolean("deleted", false), currency = e.optString("currency", "INR"),
                origAmount = e.optLong("origAmount", e.getLong("amount")), rate = e.optDouble("rate", 1.0), splitMeta = e.optString("splitMeta", ""),
                note = e.optString("note", ""),
                place = e.optString("place", ""),
            ).let { it.copy(updatedAt = incomingTime(it.updatedAt)) }
            val existing = localExpenses[row.uuid]
            if (existing == null) { dao.insertExpense(row, shares); changed++ }
            else if (incomingExpenseWins(row, shares, existing, localMembers.values)) {
                dao.replaceExpense(row.copy(id = existing.id), shares)
                changed++
            }
        }

        // Payments
        val localSettlements = dao.settlementsOf(groupId).associateBy { it.uuid }
        val st = root.optJSONArray("settlements") ?: JSONArray()
        for (i in 0 until st.length()) {
            val s = st.getJSONObject(i)
            val from = idOf(s.getString("from")) ?: continue
            val to = idOf(s.getString("to")) ?: continue
            val row = SettlementEntity(groupId = groupId, fromMember = from, toMember = to, amount = s.getLong("amount"),
                createdAt = s.optLong("createdAt"), uuid = s.getString("uuid"), updatedAt = incomingTime(s.optLong("updatedAt")), deleted = s.optBoolean("deleted", false),
                method = s.optString("method", ""))
            val existing = localSettlements[row.uuid]
            if (existing == null) { dao.insertSettlement(row); changed++ }
            else if (row.updatedAt > existing.updatedAt) { dao.updateSettlement(row.copy(id = existing.id)); changed++ }
        }

        // Repeating expenses: newest edit wins; one that arrives from another phone is never added here
        root.optJSONArray("recurring")?.let { rr ->
            val local = dao.recurringOf(groupId).associateBy { it.uuid }
            for (i in 0 until rr.length()) {
                val o = rr.optJSONObject(i) ?: continue
                // A restore on this phone (undo) brings back its own repeats; another phone's never run here
                val incoming = runCatching { ruleFrom(o, groupId, mine = revive) }.getOrNull() ?: continue
                val mine = local[incoming.uuid]
                if (mine == null) dao.insertRecurring(incoming.copy(updatedAt = incomingTime(incoming.updatedAt)))
                else if (incoming.updatedAt > mine.updatedAt) dao.updateRecurring(incoming.copy(id = mine.id, mine = mine.mine, updatedAt = incomingTime(incoming.updatedAt)))
            }
        }

        log(groupId, if (isNew) "joined" else "synced",
            if (isNew) "Joined the group" else if (changed + newMembers == 0) "Synced · already up to date"
            else "Synced · $changed ${if (changed == 1) "change" else "changes"}" + if (newMembers > 0) ", $newMembers new ${if (newMembers == 1) "member" else "members"}" else "")
        return groupId
    }

    private suspend fun incomingExpenseWins(
        incoming: ExpenseEntity,
        shares: List<Pair<Long, Long>>,
        existing: ExpenseEntity,
        members: Collection<MemberEntity>,
    ): Boolean {
        if (incoming.updatedAt != existing.updatedAt) return incoming.updatedAt > existing.updatedAt
        if (incoming.deleted != existing.deleted) return incoming.deleted
        val existingShares = dao.sharesOf(existing.id).map { it.memberId to it.amount }
        if (incoming.copy(id = existing.id) == existing && shares == existingShares) return false
        // The comparison must use shared IDs so both phones pick the same edit even when their row IDs differ.
        val uuidOf = members.associate { it.id to it.uuid }
        return canonicalJson(expenseJson(incoming, shares, uuidOf)) > canonicalJson(expenseJson(existing, existingShares, uuidOf))
    }

    private fun validateImportedExpenses(expenses: JSONArray) {
        fun JSONObject.paise(key: String) = get(key).toString().toLongOrNull()
            ?: throw JSONException("Invalid monetary amount in group file")

        val expenseIds = HashSet<String>()
        for (i in 0 until expenses.length()) {
            val expense = expenses.getJSONObject(i)
            val id = expense.getString("uuid")
            if (id.isBlank() || !expenseIds.add(id)) throw JSONException("Invalid expense ID in group file")
            // A deletion marker must still be able to remove malformed historical data.
            if (expense.optBoolean("deleted", false)) continue
            val amount = expense.paise("amount")
            if (amount !in 1L..Money.MAX_PAISE || expense.getString("paidBy").isBlank()) {
                throw JSONException("Invalid expense in group file")
            }
            val shares = expense.getJSONArray("shares")
            var remaining = amount
            for (j in 0 until shares.length()) {
                val share = shares.getJSONObject(j)
                val portion = share.paise("amount")
                if (portion !in 0L..remaining || share.getString("member").isBlank()) {
                    throw JSONException("Invalid expense share in group file")
                }
                remaining -= portion
            }
            if (remaining != 0L) throw JSONException("Expense shares do not add up in group file")
        }
    }

    // ---------------------------------------------------------------- Full backup

    class NewerBackupFormat : Exception()

    suspend fun backupJson(profile: JSONObject): String {
        val root = JSONObject().put("app", "splitr-backup").put("version", BACKUP_VERSION).put("createdAt", System.currentTimeMillis())
        root.put("profile", profile)
        fun arr(list: List<JSONObject>) = JSONArray().apply { list.forEach { put(it) } }
        root.put("groups", arr(dao.allGroups().map {
            JSONObject().put("id", it.id).put("name", it.name).put("icon", it.icon).put("createdAt", it.createdAt).put("uuid", it.uuid)
                .put("updatedAt", it.updatedAt).put("budget", it.budget ?: -1L).put("rates", it.rates).put("kind", it.kind).put("hidden", it.hidden)
                .put("deleted", it.deleted).put("defaultSplit", it.defaultSplit).put("tripStart", it.tripStart).put("tripEnd", it.tripEnd)
        }))
        root.put("members", arr(dao.allMembers().map {
            JSONObject().put("id", it.id).put("groupId", it.groupId).put("name", it.name).put("color", it.colorIndex).put("isMe", it.isMe)
                .put("uuid", it.uuid).put("updatedAt", it.updatedAt).put("upi", it.upi).put("deleted", it.deleted)
        }))
        root.put("expenses", arr(dao.allExpenses().map {
            JSONObject().put("id", it.id).put("groupId", it.groupId).put("title", it.title).put("amount", it.amount).put("paidBy", it.paidBy)
                .put("category", it.category).put("splitMode", it.splitMode).put("createdAt", it.createdAt).put("uuid", it.uuid)
                .put("updatedAt", it.updatedAt).put("deleted", it.deleted).put("currency", it.currency).put("origAmount", it.origAmount)
                .put("rate", it.rate).put("splitMeta", it.splitMeta).put("note", it.note).put("place", it.place)
        }))
        root.put("shares", arr(dao.allShares().map { JSONObject().put("expenseId", it.expenseId).put("memberId", it.memberId).put("amount", it.amount) }))
        root.put("settlements", arr(dao.allSettlements().map {
            JSONObject().put("id", it.id).put("groupId", it.groupId).put("from", it.fromMember).put("to", it.toMember).put("amount", it.amount)
                .put("createdAt", it.createdAt).put("uuid", it.uuid).put("updatedAt", it.updatedAt).put("deleted", it.deleted).put("method", it.method)
        }))
        root.put("recurring", arr(dao.allRecurring().map { ruleJson(it).put("groupId", it.groupId).put("mine", it.mine) }))
        root.put("activity", arr(dao.allActivity().map {
            JSONObject().put("groupId", it.groupId).put("at", it.at).put("kind", it.kind).put("text", it.text)
        }))
        return root.toString()
    }

    /** Replaces everything on this phone with the backup. Returns the profile to restore, or null if invalid. */
    suspend fun restoreBackup(text: String): JSONObject? {
        val root = JSONObject(text)
        if (root.optString("app") != "splitr-backup") return null
        val version = if (root.has("version")) root.get("version").toString().toIntOrNull() else 1
        if (version == null || version < 1) return null
        if (version > BACKUP_VERSION) throw NewerBackupFormat()
        val requiredTables = listOf("groups", "members", "expenses", "shares", "settlements")
        if (requiredTables.any { root.optJSONArray(it) == null }) return null
        // One transaction: if any row fails, the wipe is rolled back and the phone keeps its data.
        return tx { restoreNow(root) }
    }

    private suspend fun restoreNow(root: JSONObject): JSONObject {
        dao.wipeAll()
        val gIds = HashMap<Long, Long>()
        val mIds = HashMap<Long, Long>()
        val eIds = HashMap<Long, Long>()
        fun each(name: String, block: (JSONObject) -> Unit) {
            val a = root.optJSONArray(name) ?: return
            for (i in 0 until a.length()) block(a.getJSONObject(i))
        }
        val groups = ArrayList<JSONObject>(); each("groups") { groups += it }
        for (g in groups) {
            gIds[g.getLong("id")] = dao.insertGroup(GroupEntity(
                name = g.getString("name"), icon = g.optString("icon", "other"), createdAt = g.optLong("createdAt"), uuid = g.getString("uuid"),
                updatedAt = g.optLong("updatedAt"), budget = g.optLong("budget", -1L).takeIf { it >= 0 }, rates = g.optString("rates"),
                kind = g.optString("kind", GroupKind.GROUP), hidden = g.optBoolean("hidden"),
                deleted = g.optBoolean("deleted"), defaultSplit = g.optString("defaultSplit", ""),
                tripStart = g.optLong("tripStart", 0L), tripEnd = g.optLong("tripEnd", 0L),
            ))
        }
        val members = ArrayList<JSONObject>(); each("members") { members += it }
        for (m in members) {
            val gid = gIds[m.getLong("groupId")] ?: continue
            mIds[m.getLong("id")] = dao.insertMember(MemberEntity(groupId = gid, name = m.getString("name"), colorIndex = m.optInt("color"),
                isMe = m.optBoolean("isMe"), uuid = m.getString("uuid"), updatedAt = m.optLong("updatedAt"), upi = m.optString("upi", ""),
                deleted = m.optBoolean("deleted")))
        }
        val expenses = ArrayList<JSONObject>(); each("expenses") { expenses += it }
        for (e in expenses) {
            val gid = gIds[e.getLong("groupId")] ?: continue
            val payer = mIds[e.getLong("paidBy")] ?: continue
            eIds[e.getLong("id")] = dao.insertExpenseRow(ExpenseEntity(
                groupId = gid, title = e.getString("title"), amount = e.getLong("amount"), paidBy = payer, category = e.optString("category"),
                splitMode = e.optString("splitMode", "equal"), createdAt = e.optLong("createdAt"), uuid = e.getString("uuid"),
                updatedAt = e.optLong("updatedAt"), deleted = e.optBoolean("deleted"), currency = e.optString("currency", "INR"),
                origAmount = e.optLong("origAmount"), rate = e.optDouble("rate", 1.0), splitMeta = e.optString("splitMeta"),
                note = e.optString("note"),
                place = e.optString("place"),
            ))
        }
        val shares = ArrayList<ShareEntity>()
        each("shares") { s ->
            val eid = eIds[s.getLong("expenseId")]
            val mid = mIds[s.getLong("memberId")]
            if (eid != null && mid != null) shares += ShareEntity(expenseId = eid, memberId = mid, amount = s.getLong("amount"))
        }
        if (shares.isNotEmpty()) dao.insertShares(shares)
        val settlements = ArrayList<JSONObject>(); each("settlements") { settlements += it }
        for (s in settlements) {
            val gid = gIds[s.getLong("groupId")] ?: continue
            val from = mIds[s.getLong("from")] ?: continue
            val to = mIds[s.getLong("to")] ?: continue
            dao.insertSettlement(SettlementEntity(groupId = gid, fromMember = from, toMember = to, amount = s.getLong("amount"),
                createdAt = s.optLong("createdAt"), uuid = s.getString("uuid"), updatedAt = s.optLong("updatedAt"), deleted = s.optBoolean("deleted"),
                method = s.optString("method", "")))
        }
        val rules = ArrayList<RecurringEntity>()
        each("recurring") { o ->
            val gid = gIds[o.optLong("groupId", -1)] ?: return@each
            runCatching { ruleFrom(o, gid, o.optBoolean("mine", true)) }.getOrNull()?.let { rules += it }
        }
        rules.forEach { dao.insertRecurring(it) }
        val acts = ArrayList<ActivityEntity>()
        each("activity") { a -> gIds[a.getLong("groupId")]?.let { acts += ActivityEntity(groupId = it, at = a.optLong("at"), kind = a.optString("kind"), text = a.optString("text")) } }
        if (acts.isNotEmpty()) dao.insertActivities(acts)
        return root.optJSONObject("profile") ?: JSONObject()
    }

    suspend fun logRestore() {
        dao.allGroups().forEach { log(it.id, "synced", "Restored from backup") }
    }
}

/**
 * What a backup holds (canvas 33c), read from its JSON: live groups, expenses, repeats and
 * payments, and the ids of the expenses and payments, so a restore can say what it would lose.
 */
data class BackupSummary(
    val createdAt: Long,
    val groups: Int,
    val expenses: Int,
    val repeats: Int,
    val payments: Int,
    val expenseIds: Set<String>,
    val paymentIds: Set<String>,
) {
    /** Expenses and payments in [now] that this backup doesn't have: they go if it's restored. */
    fun lostFrom(now: BackupSummary): Pair<Int, Int> = (now.expenseIds - expenseIds).size to (now.paymentIds - paymentIds).size

    companion object {
        fun of(json: String): BackupSummary {
            val root = JSONObject(json)
            fun live(key: String): List<JSONObject> = root.optJSONArray(key)?.let { a ->
                (0 until a.length()).map { a.getJSONObject(it) }.filter { !it.optBoolean("deleted", false) }
            }.orEmpty()
            val groups = live("groups")
            val liveGroups = groups.map { it.optLong("id") }.toSet()
            val expenses = live("expenses").filter { it.optLong("groupId") in liveGroups }
            val payments = live("settlements").filter { it.optLong("groupId") in liveGroups }
            return BackupSummary(
                createdAt = root.optLong("createdAt", 0L),
                groups = groups.size,
                expenses = expenses.size,
                repeats = live("recurring").size,
                payments = payments.size,
                expenseIds = expenses.map { it.optString("uuid") }.filter { it.isNotEmpty() }.toSet(),
                paymentIds = payments.map { it.optString("uuid") }.filter { it.isNotEmpty() }.toSet(),
            )
        }
    }
}
