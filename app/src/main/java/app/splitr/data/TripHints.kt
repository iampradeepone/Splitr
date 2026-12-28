package app.splitr.data

import java.util.Calendar
import java.util.TimeZone

/**
 * Things Splitr can notice about a group from what's been entered, for gentle prompts on the
 * group and Settle up screens and the day-by-day card in Insights. Plain Kotlin (no Android), so
 * every rule here is covered by unit tests, including against a real road-trip export.
 */
object TripHints {
    const val DAY_MS = 24L * 60 * 60 * 1000

    /** How quiet a group with open balances must be (days since anything happened) before suggesting settling up. */
    const val SETTLE_AFTER_DAYS = 2

    /** Fill-ups needed before missing tolls are worth mentioning (one fill-up is often a short drive). */
    const val FUEL_FOR_TOLLS = 2

    private val live: (ExpenseEntity) -> Boolean = { !it.deleted }

    /**
     * True for a trip with at least [FUEL_FOR_TOLLS] fuel expenses and nothing under parking and
     * tolls: tolls paid by FASTag are easy to forget, and the car's owner ends up paying them alone.
     */
    fun missingTolls(expenses: List<ExpenseEntity>, isTrip: Boolean): Boolean {
        if (!isTrip) return false
        val live = expenses.filter(live)
        return live.count { it.category == "fuel" } >= FUEL_FOR_TOLLS && live.none { it.category == "parking_tolls" }
    }

    /**
     * Whole days since anything happened in a group that still has balances (the last expense or
     * payment, whichever is later), once that's at least [SETTLE_AFTER_DAYS]; otherwise null.
     */
    fun settleNudgeDays(
        expenses: List<ExpenseEntity>,
        settlements: List<SettlementEntity>,
        hasOpenBalances: Boolean,
        now: Long,
    ): Int? {
        if (!hasOpenBalances) return null
        val lastExpense = expenses.filter(live).maxOfOrNull { it.createdAt } ?: return null
        val lastPayment = settlements.filter { !it.deleted }.maxOfOrNull { it.createdAt } ?: 0L
        val days = ((now - maxOf(lastExpense, lastPayment)) / DAY_MS).toInt()
        return if (days >= SETTLE_AFTER_DAYS) days else null
    }

    /**
     * People who are owed money in a group but have no UPI ID saved, so nobody can pay them with
     * one tap. Not you (your own UPI ID lives in your profile), and largest amount first.
     */
    fun owedWithoutUpi(net: Map<Long, Long>, members: List<MemberEntity>): List<MemberEntity> =
        members.filter { !it.isMe && !it.deleted && (net[it.id] ?: 0L) > 0L && it.upi.isBlank() }
            .sortedByDescending { net[it.id] ?: 0L }

    /** One calendar day of a trip: Day [index] (from 1), its start, what was spent and how many expenses. */
    data class TripDay(val index: Int, val start: Long, val total: Long, val count: Int)

    /**
     * Spending day by day in [zone]. With the trip's dates set ([tripStart] to [tripEnd]) those are
     * its days, as on the group's page: Day 1 is the first date, and a flight booked weeks before
     * isn't a day of the trip. Without them Day 1 is the first day with an expense. Days with nothing
     * spent are kept (they're still days of the trip), so Day numbers match the calendar.
     */
    fun days(
        expenses: List<ExpenseEntity>, zone: TimeZone = TimeZone.getDefault(), tripStart: Long = 0L, tripEnd: Long = 0L,
    ): List<TripDay> {
        val live = expenses.filter(live)
        if (live.isEmpty()) return emptyList()
        val byDay = live.groupBy { startOfDay(it.createdAt, zone) }
        val dated = tripStart > 0L && tripEnd >= tripStart
        val first = if (dated) startOfDay(tripStart, zone) else byDay.keys.min()
        val last = if (dated) startOfDay(tripEnd, zone) else byDay.keys.max()
        val out = ArrayList<TripDay>()
        val cal = Calendar.getInstance(zone).apply { timeInMillis = first }
        var index = 1
        while (cal.timeInMillis <= last) {
            val start = cal.timeInMillis
            val list = byDay[start].orEmpty()
            out += TripDay(index++, start, list.sumOf { it.amount }, list.size)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return out
    }

    /** Midnight at the start of the day containing [at], in [zone]. */
    fun startOfDay(at: Long, zone: TimeZone = TimeZone.getDefault()): Long =
        Calendar.getInstance(zone).apply {
            timeInMillis = at
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** Average cost per person per day, rounded to the nearest paisa; 0 when there's nothing to divide. */
    fun perPersonPerDay(total: Long, people: Int, days: Int): Long =
        if (people <= 0 || days <= 0) 0L else Math.round(total.toDouble() / people / days)

    /** A title this group keeps using, with the category it was last given. */
    data class Recent(val title: String, val category: String, val count: Int)

    /**
     * Titles used at least twice among the group's last [window] expenses, most used first (ties:
     * most recent first), for one-tap re-adding. Case and spacing don't matter when counting; the
     * latest spelling and category are kept.
     */
    fun recentTitles(expenses: List<ExpenseEntity>, window: Int = 40, limit: Int = 5): List<Recent> {
        val recent = expenses.filter(live).sortedByDescending { it.createdAt }.take(window)
        return recent
            .groupBy { it.title.trim().lowercase().replace(Regex("\\s+"), " ") }
            .filter { (key, list) -> key.isNotEmpty() && list.size >= 2 }
            .map { (_, list) -> list.first() to list.size } // list is newest first
            .sortedWith(compareByDescending<Pair<ExpenseEntity, Int>> { it.second }.thenByDescending { it.first.createdAt })
            .take(limit)
            .map { (e, n) -> Recent(e.title.trim(), e.category, n) }
    }

    /** A finished trip in a few numbers, for the wrap-up card. */
    data class Wrap(
        val total: Long,
        val days: Int,
        val people: Int,
        val expenses: Int,
        val perPersonPerDay: Long,
        /** Sub-category id that took the most, and how much. */
        val topCategory: String?,
        val topCategoryAmount: Long,
        /** Who paid the most out of pocket, and how much. */
        val topPayer: Long?,
        val topPayerPaid: Long,
        /** The day that cost the most. */
        val biggestDay: TripDay?,
    )

    /**
     * The wrap-up for a trip: null until it has spending on at least two days. [payersOf] gives
     * who paid what for an expense (several payers allowed), as the app already works it out.
     */
    fun wrap(
        expenses: List<ExpenseEntity>,
        people: Int,
        payersOf: (ExpenseEntity) -> Map<Long, Long>,
        zone: TimeZone = TimeZone.getDefault(),
        tripStart: Long = 0L,
        tripEnd: Long = 0L,
    ): Wrap? {
        val live = expenses.filter(live)
        if (days(live, zone).size < 2) return null
        val d = days(live, zone, tripStart, tripEnd)
        val total = live.sumOf { it.amount }
        val byCat = live.groupBy { it.sub.id }.mapValues { (_, l) -> l.sumOf { it.amount } }.maxByOrNull { it.value }
        val paid = HashMap<Long, Long>()
        live.forEach { e -> payersOf(e).forEach { (m, a) -> paid[m] = (paid[m] ?: 0L) + a } }
        val top = paid.maxByOrNull { it.value }
        return Wrap(
            total = total, days = d.size, people = people, expenses = live.size,
            perPersonPerDay = perPersonPerDay(total, people, d.size),
            topCategory = byCat?.key, topCategoryAmount = byCat?.value ?: 0L,
            topPayer = top?.key, topPayerPaid = top?.value ?: 0L,
            biggestDay = d.maxByOrNull { it.total }?.takeIf { it.total > 0L },
        )
    }

    /**
     * A trip counts as over once nothing has been added for [SETTLE_AFTER_DAYS] days, or, when its
     * last day is set ([endsAt], the start of that day), once that day is done.
     */
    fun tripOver(expenses: List<ExpenseEntity>, now: Long, endsAt: Long = 0L): Boolean {
        if (endsAt > 0L) return expenses.any { !it.deleted } && now >= endsAt + DAY_MS
        val last = expenses.filter(live).maxOfOrNull { it.createdAt } ?: return false
        return (now - last) / DAY_MS >= SETTLE_AFTER_DAYS
    }

    /** Which day of a dated trip [now] is, and how many it has: (2, 5). Null without dates, before it starts and after it ends. */
    fun dayOf(tripStart: Long, tripEnd: Long, now: Long, zone: TimeZone = TimeZone.getDefault()): Pair<Int, Int>? {
        if (tripStart <= 0L || tripEnd < tripStart) return null
        val first = startOfDay(tripStart, zone)
        val today = startOfDay(now, zone)
        val last = startOfDay(tripEnd, zone)
        if (today !in first..last) return null
        fun days(to: Long) = ((to - first + DAY_MS / 2) / DAY_MS).toInt() + 1
        return days(today) to days(last)
    }

    /** When a finished trip's wrap-up first shows: the day after its last day, or [SETTLE_AFTER_DAYS] after the last expense. */
    fun overSince(expenses: List<ExpenseEntity>, endsAt: Long = 0L): Long? {
        if (endsAt > 0L) return endsAt + DAY_MS
        val last = expenses.filter(live).maxOfOrNull { it.createdAt } ?: return null
        return last + SETTLE_AFTER_DAYS * DAY_MS
    }

    /**
     * Uncategorized expenses whose title Splitr can now place (after new keywords, say), with the
     * category each would get. Only titles that match; the rest stay as they are.
     */
    fun sortable(expenses: List<ExpenseEntity>): List<Pair<ExpenseEntity, String>> =
        expenses.filter { !it.deleted && it.category == Categories.DEFAULT }
            .mapNotNull { e -> CategoryGuess.of(e.title)?.let { e to it } }
}
