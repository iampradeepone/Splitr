package app.splitr.data

import java.util.Calendar
import java.util.TimeZone

/**
 * Home's "For you" stories (v1.23): a wrapped trip, the payments
 * settled this month, and the month's spending. Built from the user's own data on the phone;
 * nothing here leaves it. Pure, so it can be tested without Android.
 */
object Stories {
    /** A wrapped trip stays on Home this long after it first appears. */
    const val TRIP_KEEP_DAYS = 14
    /** "Your month" shows from this day of the month; before it, last month's recap. */
    const val MONTH_FROM_DAY = 7
    /** "Settled this month" needs at least this many payments. */
    const val MIN_PAYMENTS = 2
    /** At most this many cards in the row. */
    const val MAX = 3
    /** Seconds a page stays up before the next one. */
    const val PAGE_SECONDS = 6

    sealed interface Story {
        /** Stable id for "seen": changes when the story has something new to say. */
        val key: String
        /** When the story became news, for ordering newest first. */
        val at: Long
    }

    data class Trip(
        override val key: String,
        override val at: Long,
        val groupId: Long,
        val name: String,
        val wrap: TripHints.Wrap,
        val days: List<TripHints.TripDay>,
        val settled: Boolean,
    ) : Story

    /** One payment you made or got. [hours]: how long after the last expense before it it came. */
    data class Payment(val groupId: Long, val from: Long, val to: Long, val amount: Long, val at: Long, val hours: Long?, val method: String = "")

    data class Settled(
        override val key: String,
        override val at: Long,
        /** Start of the month, local time. */
        val month: Long,
        val payments: List<Payment>,
        val total: Long,
        /** The quickest payment by someone else (or you), if it came within a week. */
        val fastest: Payment?,
    ) : Story

    data class Month(
        override val key: String,
        override val at: Long,
        /** Start of the month the story is about. */
        val month: Long,
        /** True while the month is still running ("so far"). */
        val running: Boolean,
        val share: Long,
        /** Your share of the month before, over the same days when [running]. */
        val before: Long,
        /** Your share per week: days 1–7, 8–14, 15–21, 22 to the end. */
        val weeks: List<Long>,
        /** Main category id and your share, biggest first, at most three. */
        val top: List<Pair<String, Long>>,
    ) : Story

    /**
     * The stories for Home right now: unseen ones first, then newest, at most [MAX].
     * [seen] holds keys of stories already watched to the end or opened.
     */
    fun build(data: AppData, now: Long, seen: Set<String> = emptySet(), zone: TimeZone = TimeZone.getDefault()): List<Story> {
        val all = trips(data, now, seen, zone) + listOfNotNull(settled(data, now, zone), month(data, now, zone))
        return all.sortedWith(compareBy<Story> { it.key in seen }.thenByDescending { it.at }).take(MAX)
    }

    /** Trips quiet for [TripHints.SETTLE_AFTER_DAYS] days, for [TRIP_KEEP_DAYS] days after that; gone once settled and seen. */
    fun trips(data: AppData, now: Long, seen: Set<String> = emptySet(), zone: TimeZone = TimeZone.getDefault()): List<Trip> =
        data.listedGroups.filter { GroupPresets.isTrip(it) }.mapNotNull { g ->
            val expenses = data.expensesOf(g.id)
            if (!TripHints.tripOver(expenses, now, g.tripEnd)) return@mapNotNull null
            val last = expenses.maxOf { it.createdAt }
            val shownAt = TripHints.overSince(expenses, g.tripEnd) ?: return@mapNotNull null
            if (now - shownAt > TRIP_KEEP_DAYS * TripHints.DAY_MS) return@mapNotNull null
            val wrap = TripHints.wrap(expenses, data.membersOf(g.id).size, data::payersOf, zone, g.tripStart, g.tripEnd) ?: return@mapNotNull null
            val key = "trip-${g.uuid.ifEmpty { g.id.toString() }}-$last"
            val settled = data.isSettled(g.id)
            if (settled && key in seen) return@mapNotNull null
            Trip(key, shownAt, g.id, data.titleOf(g), wrap, TripHints.days(expenses, zone, g.tripStart, g.tripEnd), settled)
        }

    /** Payments you made or got this calendar month, across groups and friends; null under [MIN_PAYMENTS]. */
    fun settled(data: AppData, now: Long, zone: TimeZone = TimeZone.getDefault()): Settled? {
        val start = monthStart(now, zone)
        val mine = data.settlements.filter { s ->
            if (s.createdAt < start || s.createdAt > now) return@filter false
            val me = data.me(s.groupId)?.id ?: return@filter false
            s.fromMember == me || s.toMember == me
        }.sortedByDescending { it.createdAt }
        if (mine.size < MIN_PAYMENTS) return null
        val payments = mine.map { s ->
            val before = data.expensesOf(s.groupId).filter { it.createdAt <= s.createdAt }.maxOfOrNull { it.createdAt }
            Payment(s.groupId, s.fromMember, s.toMember, s.amount, s.createdAt, before?.let { (s.createdAt - it) / HOUR_MS }, s.method)
        }
        val fastest = payments.filter { it.hours != null && it.hours < 7 * 24 }.minByOrNull { it.hours!! }
        return Settled(
            key = "settled-${monthKey(start, zone)}-${payments.size}", at = mine.first().createdAt,
            month = start, payments = payments, total = payments.sumOf { it.amount }, fastest = fastest,
        )
    }

    /**
     * Your share of spending this month (from the [MONTH_FROM_DAY]th), or of last month (before it),
     * against the month before. Null when there's nothing to show.
     */
    fun month(data: AppData, now: Long, zone: TimeZone = TimeZone.getDefault()): Month? {
        val cal = Calendar.getInstance(zone).apply { timeInMillis = now }
        val running = cal.get(Calendar.DAY_OF_MONTH) >= MONTH_FROM_DAY
        val start = if (running) monthStart(now, zone) else shiftMonth(monthStart(now, zone), -1, zone)
        val end = if (running) now else monthStart(now, zone) - 1
        val prevStart = shiftMonth(start, -1, zone)
        // Over the same days when the month is still running: 1–19 Dec against 1–19 Nov
        val prevEnd = if (running) minOf(prevStart + (now - start), start - 1) else start - 1

        fun mine(from: Long, to: Long) = data.expenses.filter { it.createdAt in from..to }
            .map { it to data.myShareOfExpense(it) }.filter { it.second > 0 }
        val now0 = mine(start, end)
        val share = now0.sumOf { it.second }
        if (share <= 0L) return null
        val before = mine(prevStart, prevEnd).sumOf { it.second }

        val weeks = LongArray(4)
        now0.forEach { (e, s) ->
            val day = Calendar.getInstance(zone).apply { timeInMillis = e.createdAt }.get(Calendar.DAY_OF_MONTH)
            weeks[((day - 1) / 7).coerceAtMost(3)] += s
        }
        val top = now0.groupBy { Categories.mainOf(it.first.sub.id).id }
            .map { (id, l) -> id to l.sumOf { it.second } }
            .sortedByDescending { it.second }.take(3)
        return Month(
            key = "month-${monthKey(start, zone)}", at = if (running) start + (MONTH_FROM_DAY - 1) * TripHints.DAY_MS else start + 1,
            month = start, running = running, share = share, before = before, weeks = weeks.toList(), top = top,
        )
    }

    private const val HOUR_MS = 60L * 60 * 1000

    fun monthStart(t: Long, zone: TimeZone = TimeZone.getDefault()): Long = Calendar.getInstance(zone).apply {
        timeInMillis = t
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun shiftMonth(start: Long, by: Int, zone: TimeZone): Long =
        Calendar.getInstance(zone).apply { timeInMillis = start; add(Calendar.MONTH, by) }.timeInMillis

    private fun monthKey(start: Long, zone: TimeZone): String {
        val c = Calendar.getInstance(zone).apply { timeInMillis = start }
        return "%04d-%02d".format(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
    }
}
