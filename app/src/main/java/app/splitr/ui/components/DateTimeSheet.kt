package app.splitr.ui.components

import app.splitr.ui.theme.Radius

import app.splitr.str
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.ui.theme.Space
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/*
 * "When was this?" — Splitr's own date and time picker, replacing Android's system dialogs:
 * quick picks (Now, Yesterday…), a month calendar (no future dates), and a time row with
 * hour / minute steppers and AM·PM. Everything in one sheet, one tap to confirm.
 */

private fun cal(t: Long): Calendar = Calendar.getInstance().apply { timeInMillis = t }

private fun startOfDay(t: Long): Long = cal(t).apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun sameDay(a: Long, b: Long) = startOfDay(a) == startOfDay(b)

/** [day] (any time that day) with the time of day from [time]. */
private fun combine(day: Long, time: Long): Long {
    val t = cal(time)
    return cal(day).apply {
        set(Calendar.HOUR_OF_DAY, t.get(Calendar.HOUR_OF_DAY)); set(Calendar.MINUTE, t.get(Calendar.MINUTE))
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateTimeSheet(current: Long, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val now = remember { System.currentTimeMillis() }
    var value by rememberSaveable { mutableLongStateOf(minOf(current, now)) }
    // The month on show: year * 12 + month
    var shown by rememberSaveable { mutableIntStateOf(cal(value).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }) }
    val nowMonth = cal(now).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }
    fun choose(t: Long, tick: Boolean = true) {
        value = minOf(t, now)
        shown = cal(value).let { it.get(Calendar.YEAR) * 12 + it.get(Calendar.MONTH) }
        if (tick) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    SplitrSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.when_was_it),
        icon = Ic.Calendar,
        // The button names the choice: "Use Fri, 18 Dec, 8:30 pm" (the canvas)
        footer = {
            val label = SimpleDateFormat("EEE, d MMM, h:mm a", Locale.ENGLISH).format(Date(value))
                .replace("AM", "am").replace("PM", "pm")
            PrimaryButton(str(R.string.use_x, label), { onPick(value) }, icon = Ic.Check)
        },
    ) {
        // ---- Quick picks: Today, Yesterday, then the two days before by name ("Wed 16", "Tue 15")
        val day = 86_400_000L
        val dayName = SimpleDateFormat("EEE d", Locale.ENGLISH)
        val quick = listOf(
            str(R.string.today) to combine(now, value),
            str(R.string.yesterday) to combine(now - day, value),
            dayName.format(Date(now - 2 * day)) to combine(now - 2 * day, value),
            dayName.format(Date(now - 3 * day)) to combine(now - 3 * day, value),
        )
        Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.forEach { (label, t) ->
                SelectChip(label, sameDay(value, t), { choose(t, tick = false) })
            }
        }

        // ---- Calendar
        Column(
            Modifier.padding(top = 16.dp).fillMaxWidth().softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl))
                .background(C.Surface).padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(shown, transitionSpec = { fadeIn(tween(Dur.Short)) togetherWith fadeOut(tween(Dur.Quick)) }, label = "monthTitle", modifier = Modifier.weight(1f)) { m ->
                    val c = Calendar.getInstance().apply { set(m / 12, m % 12, 1) }
                    Text(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(c.time), style = T.amountSmall)
                }
                MonthButton(Ic.ChevronLeft, str(R.string.previous_month), enabled = true) { shown -= 1 }
                Spacer(Modifier.width(Space.xxs))
                MonthButton(Ic.ChevronRight, str(R.string.next_month), enabled = shown < nowMonth) { shown += 1 }
            }

            // Weekday letters, starting on this locale's first day of the week
            val firstDow = Calendar.getInstance().firstDayOfWeek
            val letters = remember(firstDow) {
                val f = SimpleDateFormat("EEEEE", Locale.getDefault())
                (0 until 7).map { i -> f.format(Calendar.getInstance().apply { set(Calendar.DAY_OF_WEEK, (firstDow - 1 + i) % 7 + 1) }.time) }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                letters.forEach { l ->
                    Text(l, style = T.caption.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }

            AnimatedContent(
                shown,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(Dur.Medium)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(Dur.Medium))) togetherWith
                        (slideOutHorizontally(tween(Dur.Short)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(Dur.Quick)))
                },
                label = "month",
            ) { m ->
                val first = Calendar.getInstance().apply { clear(); set(m / 12, m % 12, 1) }
                val lead = (first.get(Calendar.DAY_OF_WEEK) - firstDow + 7) % 7
                val daysIn = first.getActualMaximum(Calendar.DAY_OF_MONTH)
                val cells = List(lead) { null } + (1..daysIn).toList()
                Column(Modifier.padding(top = 8.dp)) {
                    cells.chunked(7).forEach { week ->
                        Row(Modifier.fillMaxWidth()) {
                            week.forEach { d ->
                                if (d == null) {
                                    Spacer(Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val t = Calendar.getInstance().apply { clear(); set(m / 12, m % 12, d) }.timeInMillis
                                    val future = t > startOfDay(now)
                                    val isSel = sameDay(t, value)
                                    val isToday = sameDay(t, now)
                                    val bg by animateColorAsState(if (isSel) C.BrandFill else androidx.compose.ui.graphics.Color.Transparent, tween(Dur.Short), label = "dayBg")
                                    // The whole cell takes the tap, edge to edge, so narrow phones and big text
                                    // don't shrink the target to the circle; the circle is only what you see.
                                    Box(
                                        Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(Radius.sm))
                                            .then(if (future) Modifier else Modifier.clickable(role = Role.Button) { choose(combine(t, value)) })
                                            .semantics { selected = isSel; contentDescription = SimpleDateFormat("d MMMM", Locale.getDefault()).format(Date(t)) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Box(
                                            Modifier.fillMaxWidth(0.86f).widthIn(max = 40.dp).aspectRatio(1f).clip(CircleShape).background(bg)
                                                .then(if (isToday && !isSel) Modifier.border(1.5.dp, C.Evergreen, CircleShape) else Modifier)
                                                .then(if (future) Modifier.alpha(0.3f) else Modifier),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                d.toString(),
                                                modifier = Modifier.clearAndSetSemantics { },
                                                style = T.label.copy(
                                                    fontSize = 14.sp, fontFeatureSettings = "tnum",
                                                    color = when { isSel -> C.OnBrand; isToday -> C.Evergreen; else -> C.Ink },
                                                ),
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

        // ---- Time
        val c = cal(value)
        val hour12 = (c.get(Calendar.HOUR) + 11) % 12 + 1
        val minute = c.get(Calendar.MINUTE)
        val pm = c.get(Calendar.AM_PM) == Calendar.PM
        fun shift(field: Int, amount: Int) = choose(cal(value).apply { add(field, amount) }.timeInMillis.let { if (sameDay(it, value)) it else value })
        SheetSection(stringResource(R.string.time))
        FlowRow(
            Modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl)).background(C.Surface)
                .padding(horizontal = Space.xs, vertical = Space.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TimeStepper(hour12.toString(), str(R.string.hour_unit), { shift(Calendar.HOUR_OF_DAY, -1) }, { shift(Calendar.HOUR_OF_DAY, 1) })
                Text(":", style = T.amount.copy(color = C.Muted), modifier = Modifier.padding(horizontal = Space.xxs).clearAndSetSemantics { })
                TimeStepper("%02d".format(minute), str(R.string.minutes_unit), { shift(Calendar.MINUTE, -5) }, { shift(Calendar.MINUTE, 5) })
            }
            Box(Modifier.align(Alignment.CenterVertically)) {
                Segmented(listOf(str(R.string.am_label), str(R.string.pm_label)), if (pm) 1 else 0, { i ->
                    if ((i == 1) != pm) choose(cal(value).apply { add(Calendar.HOUR_OF_DAY, if (i == 1) 12 else -12) }.timeInMillis, tick = false)
                })
            }
        }
        if (sameDay(value, now)) {
            Text(
                stringResource(R.string.times_later_than_now_arent_allowed),
                style = T.small, modifier = Modifier.padding(top = 8.dp, start = 8.dp),
            )
        }
    }
}

@Composable
private fun MonthButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(role = Role.Button, enabled = enabled, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(36.dp).alpha(if (enabled) 1f else 0.35f)
                .background(C.Porcelain, CircleShape).border(1.dp, C.Line, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = C.Ink, modifier = Modifier.size(Space.md)) }
    }
}

/** A big serif number with − and + either side. */
@Composable
private fun TimeStepper(value: String, unit: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepDot("−", str(R.string.earlier_x, unit), onMinus)
        Text(
            value, style = T.amount,
            modifier = Modifier.widthIn(min = 44.dp).padding(horizontal = Space.xxs), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        StepDot("+", str(R.string.later_x, unit), onPlus)
    }
}

@Composable
private fun StepDot(sign: String, label: String, onClick: () -> Unit) {
    Box(
        Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(Space.xxl).background(C.EvergreenTint, CircleShape), contentAlignment = Alignment.Center) {
            Text(sign, style = T.heading.copy(color = C.Evergreen), modifier = Modifier.clearAndSetSemantics { })
        }
    }
}
