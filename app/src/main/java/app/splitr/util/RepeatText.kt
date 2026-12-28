package app.splitr.util

import app.splitr.R
import app.splitr.data.RecurringEntity
import app.splitr.data.RepeatSpec
import app.splitr.str
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** The words for repeating expenses (v1.31): "Every month on the 1st", "next on Sun, 1 Feb". */
object RepeatText {
    private fun fmt(p: String, at: Long) = SimpleDateFormat(p, Locale.getDefault()).format(Date(at))

    /** 1st, 2nd, 3rd, 4th … 21st, 22nd, 31st. */
    fun ordinal(n: Int): String {
        val suffix = if (n % 100 in 11..13) "th" else when (n % 10) { 1 -> "st"; 2 -> "nd"; 3 -> "rd"; else -> "th" }
        return "$n$suffix"
    }

    fun dayOfMonth(at: Long): Int = Calendar.getInstance().apply { timeInMillis = at }.get(Calendar.DAY_OF_MONTH)

    /** "January", "2027" or "the week of 5 Jan": what a copy is for, in "Rent for January added". */
    fun period(freq: String, at: Long): String = when (freq) {
        RepeatSpec.YEAR -> fmt("yyyy", at)
        RepeatSpec.WEEK -> str(R.string.the_week_of_x, fmt("d MMM", at))
        else -> fmt("MMMM", at)
    }

    /** "Every month on the 1st", "Every week on Thursday", "Every year on 18 Dec". */
    fun schedule(freq: String, day: Int, anchor: Long): String = when (freq) {
        RepeatSpec.WEEK -> str(R.string.every_week_on_x, fmt("EEEE", anchor))
        RepeatSpec.YEAR -> str(R.string.every_year_on_x, fmt("d MMM", anchor))
        else -> if (day <= 0) str(R.string.every_month_on_the_last_day) else str(R.string.every_month_on_the_x, ordinal(day))
    }

    /** "Sun, 1 Feb", with the year when it isn't this year. */
    fun day(at: Long): String {
        val thisYear = Calendar.getInstance().get(Calendar.YEAR) == Calendar.getInstance().apply { timeInMillis = at }.get(Calendar.YEAR)
        return fmt(if (thisYear) "EEE, d MMM" else "EEE, d MMM yyyy", at)
    }

    /** The second line of a rule: "Every month on the 1st · next on Sun, 1 Feb", or "… · paused since 11 Dec". */
    fun line(r: RecurringEntity): String = schedule(r.freq, r.day, r.anchor) + " · " +
        if (r.paused) str(R.string.paused_since_x, fmt("d MMM", r.pausedAt.takeIf { it > 0 } ?: r.updatedAt))
        else str(R.string.next_on_x, day(r.nextAt))
}
