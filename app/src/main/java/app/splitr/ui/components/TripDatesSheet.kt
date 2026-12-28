package app.splitr.ui.components

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.R
import app.splitr.str
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Trip dates (v1.26, the canvas New group: "12 to 18 Jan, so wrap-up knows when it ends"). A month
 * calendar where the first tap is the first day and the second the last, with the days between
 * tinted. Future dates are fine (trips are planned ahead). Use names the range; Clear removes it.
 */
@Composable
fun TripDatesSheet(start: Long, end: Long, onDismiss: () -> Unit, onPick: (start: Long, end: Long) -> Unit) {
    val haptics = LocalHapticFeedback.current
    // Midnights, or a date saved with a time on it counted one day too many and lost its end marker
    var a by rememberSaveable { mutableLongStateOf(if (start > 0L) dayStart(start) else 0L) }
    var b by rememberSaveable { mutableLongStateOf(if (end > 0L) dayStart(end) else 0L) }
    val today = remember { dayStart(System.currentTimeMillis()) }
    var shown by rememberSaveable { mutableIntStateOf(monthIndex(if (start > 0) start else today)) }

    fun tap(t: Long) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when {
            a == 0L || b != 0L -> { a = t; b = 0L }
            t < a -> { b = a; a = t }
            else -> b = t
        }
    }
    val last = if (b == 0L) a else b

    SplitrSheet(
        onDismiss = onDismiss,
        title = str(R.string.trip_dates),
        subtitle = str(R.string.trip_dates_note),
        icon = Ic.Calendar,
        footer = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (start > 0L) Box(Modifier.weight(1f)) { SecondaryButton(str(R.string.clear), { onPick(0L, 0L) }) }
                Box(Modifier.weight(if (start > 0L) 2f else 1f)) {
                    PrimaryButton(
                        if (a == 0L) str(R.string.pick_the_first_day) else str(R.string.use_x, tripRange(a, last)),
                        { onPick(a, last) }, enabled = a != 0L, icon = Ic.Check,
                    )
                }
            }
        },
    ) {
        Text(
            when {
                a == 0L -> str(R.string.tap_the_first_day)
                b == 0L -> str(R.string.now_tap_the_last_day)
                else -> str(R.string.n_days_from_x, ((b - a + DAY / 2) / DAY + 1).toInt(), tripRange(a, b))
            },
            style = T.small.copy(color = C.Muted), modifier = Modifier.padding(bottom = 12.dp),
        )
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.xl)).background(C.Surface).padding(12.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val c = Calendar.getInstance().apply { clear(); set(shown / 12, shown % 12, 1) }
                Text(SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(c.time), style = T.amountSmall, modifier = Modifier.weight(1f))
                RangeMonthButton(Ic.ChevronLeft, str(R.string.previous_month)) { shown -= 1 }
                RangeMonthButton(Ic.ChevronRight, str(R.string.next_month)) { shown += 1 }
            }
            val firstDow = Calendar.getInstance().firstDayOfWeek
            val letters = remember(firstDow) {
                val f = SimpleDateFormat("EEEEE", Locale.getDefault())
                (0 until 7).map { i -> f.format(Calendar.getInstance().apply { set(Calendar.DAY_OF_WEEK, (firstDow - 1 + i) % 7 + 1) }.time) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                letters.forEach { l -> Text(l, style = T.caption.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f), textAlign = TextAlign.Center) }
            }
            val first = Calendar.getInstance().apply { clear(); set(shown / 12, shown % 12, 1) }
            val lead = (first.get(Calendar.DAY_OF_WEEK) - firstDow + 7) % 7
            val cells = List(lead) { null } + (1..first.getActualMaximum(Calendar.DAY_OF_MONTH)).toList()
            Column(Modifier.padding(top = 6.dp)) {
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { d ->
                            if (d == null) Spacer(Modifier.weight(1f).aspectRatio(1f)) else {
                                val t = Calendar.getInstance().apply { clear(); set(shown / 12, shown % 12, d) }.timeInMillis
                                val end0 = t == a || t == last
                                val between = a != 0L && t > a && t < last
                                Box(
                                    Modifier.weight(1f).aspectRatio(1f)
                                        .background(if (between) C.EvergreenTint else Color.Transparent)
                                        .clickable(role = Role.Button) { tap(t) }
                                        .semantics { selected = end0 || between; contentDescription = SimpleDateFormat("d MMMM", Locale.ENGLISH).format(Date(t)) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth(0.86f).aspectRatio(1f).clip(CircleShape)
                                            .background(if (end0) C.BrandFill else Color.Transparent)
                                            .then(if (t == today && !end0) Modifier.border(1.5.dp, C.Evergreen, CircleShape) else Modifier),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "$d", modifier = Modifier.clearAndSetSemantics { },
                                            style = T.label.copy(fontSize = 14.sp, color = if (end0) C.OnBrand else C.Ink, fontWeight = if (end0) FontWeight.SemiBold else FontWeight.Normal),
                                        )
                                    }
                                }
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeMonthButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(36.dp).background(C.Porcelain, CircleShape).border(1.dp, C.Line, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = C.Ink, modifier = Modifier.size(16.dp))
        }
    }
}

private const val DAY = 86_400_000L

private fun dayStart(t: Long): Long = Calendar.getInstance().apply {
    timeInMillis = t; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun monthIndex(t: Long): Int = Calendar.getInstance().apply { timeInMillis = t }.let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }

/** "12 to 18 Jan", "28 Dec to 3 Jan", or one day "12 Jan". */
fun tripRange(start: Long, end: Long): String {
    val dayMonth = SimpleDateFormat("d MMM", Locale.ENGLISH)
    if (end <= start || dayStart(end) == dayStart(start)) return dayMonth.format(Date(start))
    val a = Calendar.getInstance().apply { timeInMillis = start }
    val b = Calendar.getInstance().apply { timeInMillis = end }
    val sameMonth = a.get(Calendar.MONTH) == b.get(Calendar.MONTH) && a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
    val from = if (sameMonth) SimpleDateFormat("d", Locale.ENGLISH).format(Date(start)) else dayMonth.format(Date(start))
    return str(R.string.date_range_x_to_x, from, dayMonth.format(Date(end)))
}
