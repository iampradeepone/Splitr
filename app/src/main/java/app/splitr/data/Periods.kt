package app.splitr.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Insights' periods, counted back from today: 0 is the current one, 1 the one before it, and so on. */
object Periods {
    const val WEEK = 0
    const val MONTH = 1
    const val QUARTER = 2

    /** Which period [at] falls in; negative when it's after the current one. */
    fun stepsBack(range: Int, at: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): Int {
        val day = day(at, zone)
        val today = day(now, zone)
        val months = (today.year - day.year) * 12 + today.monthValue - day.monthValue
        return when (range) {
            WEEK -> Math.floorDiv(ChronoUnit.DAYS.between(day, today), 7L).toInt()
            MONTH -> months
            else -> Math.floorDiv(months, 3)
        }
    }

    /** The latest period, up to the current one, with anything spent; the current one when there is none. */
    fun latestWithSpending(range: Int, expenses: List<ExpenseEntity>, now: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
        steps(range, expenses, now, zone).minOrNull() ?: 0

    /** How far back there is anything to see. */
    fun oldest(range: Int, expenses: List<ExpenseEntity>, now: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
        steps(range, expenses, now, zone).maxOrNull() ?: 0

    private fun steps(range: Int, expenses: List<ExpenseEntity>, now: Long, zone: ZoneId) =
        expenses.asSequence().filter { !it.deleted && it.amount > 0 }.map { stepsBack(range, it.createdAt, now, zone) }.filter { it >= 0 }

    private fun day(at: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(at).atZone(zone).toLocalDate()
}
