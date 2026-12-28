package app.splitr.data

import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

/**
 * How an expense repeats, as chosen on Add expense (canvas 26b): [freq] week · month · year;
 * for month, [day] 1–31 or 0 for the last day; it stops after [endAfter] times in all (0 = never)
 * or after [endAt] (0 = never).
 */
data class RepeatSpec(val freq: String, val day: Int = 0, val endAfter: Int = 0, val endAt: Long = 0) {
    fun toJson(): String = JSONObject().put("f", freq).put("d", day).put("n", endAfter).put("e", endAt).toString()

    companion object {
        const val WEEK = "week"
        const val MONTH = "month"
        const val YEAR = "year"

        fun fromJson(s: String): RepeatSpec? = runCatching {
            if (s.isBlank()) null else JSONObject(s).let { RepeatSpec(it.getString("f"), it.optInt("d"), it.optInt("n"), it.optLong("e")) }
        }.getOrNull()

        fun of(rule: RecurringEntity) = RepeatSpec(rule.freq, rule.day, rule.endAfter, rule.endAt)
    }
}

object Recurring {
    /**
     * The first time after [after] that the rule falls on, at the time of day of [anchor]. Monthly
     * on the 31st falls on the last day of shorter months; yearly on 29 February on the 28th.
     */
    fun nextAfter(freq: String, day: Int, anchor: Long, after: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val a = Calendar.getInstance(zone).apply { timeInMillis = anchor }
        val c = Calendar.getInstance(zone).apply { timeInMillis = after }
        c.set(Calendar.HOUR_OF_DAY, a.get(Calendar.HOUR_OF_DAY))
        c.set(Calendar.MINUTE, a.get(Calendar.MINUTE))
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        when (freq) {
            RepeatSpec.WEEK -> {
                val want = a.get(Calendar.DAY_OF_WEEK)
                val diff = (want - c.get(Calendar.DAY_OF_WEEK) + 7) % 7
                c.add(Calendar.DAY_OF_MONTH, diff)
                if (c.timeInMillis <= after) c.add(Calendar.DAY_OF_MONTH, 7)
            }
            RepeatSpec.YEAR -> {
                fun place(cal: Calendar) {
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.set(Calendar.MONTH, a.get(Calendar.MONTH))
                    cal.set(Calendar.DAY_OF_MONTH, minOf(a.get(Calendar.DAY_OF_MONTH), cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
                }
                place(c)
                if (c.timeInMillis <= after) { c.set(Calendar.DAY_OF_MONTH, 1); c.add(Calendar.YEAR, 1); place(c) }
            }
            else -> {
                fun place(cal: Calendar) {
                    val last = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    cal.set(Calendar.DAY_OF_MONTH, if (day <= 0) last else minOf(day, last))
                }
                place(c)
                if (c.timeInMillis <= after) { c.set(Calendar.DAY_OF_MONTH, 1); c.add(Calendar.MONTH, 1); place(c) }
            }
        }
        return c.timeInMillis
    }

    fun nextAfter(rule: RecurringEntity, after: Long, zone: TimeZone = TimeZone.getDefault()) = nextAfter(rule.freq, rule.day, rule.anchor, after, zone)

    /** True once the rule has happened as often as it should, or [at] is past its end date. */
    fun finished(rule: RecurringEntity, at: Long = rule.nextAt): Boolean =
        (rule.endAfter > 0 && rule.made >= rule.endAfter) || (rule.endAt > 0 && at > rule.endAt)

    /** The copy for [at]: the same id on every phone, so a sync or a second run never adds it twice. */
    fun copyUuid(ruleUuid: String, at: Long, zone: TimeZone = TimeZone.getDefault()): String {
        val c = Calendar.getInstance(zone).apply { timeInMillis = at }
        val key = "%s|%04d-%02d-%02d".format(ruleUuid, c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
        return UUID.nameUUIDFromBytes(key.toByteArray()).toString()
    }

    /** The rule an expense was added by, or null. Cheap for the many expenses that have none. */
    fun ruleOf(e: ExpenseEntity): String? =
        if (!e.splitMeta.contains("\"repeat\"")) null else runCatching { JSONObject(e.splitMeta).optString("repeat").ifBlank { null } }.getOrNull()

    /** [meta] (an expense's splitMeta) with the rule's uuid added. */
    fun tag(meta: String, ruleUuid: String): String {
        val o = runCatching { if (meta.isBlank()) JSONObject().put("mode", "equal") else JSONObject(meta) }.getOrElse { JSONObject() }
        return o.put("repeat", ruleUuid).toString()
    }

    /** [meta] without the rule's uuid, for the rule's own copy of the split. */
    fun untag(meta: String): String {
        if (!meta.contains("\"repeat\"")) return meta
        val o = runCatching { JSONObject(meta) }.getOrNull() ?: return meta
        o.remove("repeat")
        return if (o.length() == 1 && o.optString("mode") == "equal") "" else o.toString()
    }
}
