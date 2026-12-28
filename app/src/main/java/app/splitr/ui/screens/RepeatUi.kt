package app.splitr.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.splitr.R
import app.splitr.data.Money
import app.splitr.data.RecurringEntity
import app.splitr.data.Recurring
import app.splitr.data.RepeatSpec
import app.splitr.data.capFirst
import app.splitr.pluralStr
import app.splitr.str
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.Ic
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.SelectChip
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.T
import app.splitr.util.RepeatText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** "Repeats every month / On the 1st · next on Sun, 1 Feb", or "Repeat / Never" (canvas 26a). Under the description and date. */
@Composable
internal fun RepeatRow(spec: RepeatSpec?, at: Long, onClick: () -> Unit, modifier: Modifier = Modifier, atIsNext: Boolean = false) {
    val on = spec != null
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface)
            .clickable(role = Role.Button, onClick = onClick).padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(if (on) C.EvergreenTint else C.Stone), contentAlignment = Alignment.Center) {
            Icon(Ic.Replay, null, tint = if (on) C.Evergreen else C.Muted, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            if (spec == null) {
                Text(str(R.string.repeat), style = T.body.copy(color = C.Ink))
                Text(str(R.string.repeat_never), style = T.meta)
            } else {
                Text(
                    str(when (spec.freq) { RepeatSpec.WEEK -> R.string.repeats_every_week; RepeatSpec.YEAR -> R.string.repeats_every_year; else -> R.string.repeats_every_month }),
                    style = T.bodyStrong,
                )
                Text(onLine(spec, at) + " · " + str(R.string.next_on_x, RepeatText.day(if (atIsNext) at else Recurring.nextAfter(spec.freq, spec.day, at, at))), style = T.meta)
            }
        }
        Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(16.dp))
    }
}

/** "On the 1st", "On the last day", "On Thursday", "On 18 Dec". */
private fun onLine(spec: RepeatSpec, at: Long): String = when (spec.freq) {
    RepeatSpec.WEEK -> str(R.string.on_x, SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(at)))
    RepeatSpec.YEAR -> str(R.string.on_x, SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(at)))
    else -> if (spec.day <= 0) str(R.string.on_the_last_day) else str(R.string.on_the_x, RepeatText.ordinal(spec.day))
}

/** The last moment of the month [months] after [from]'s month: "Until Jun 2027". */
private fun endOfMonth(from: Long, months: Int): Long = Calendar.getInstance().apply {
    timeInMillis = from
    set(Calendar.DAY_OF_MONTH, 1)
    add(Calendar.MONTH, months)
    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
    set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59); set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun monthsBetween(from: Long, to: Long): Int {
    val a = Calendar.getInstance().apply { timeInMillis = from }
    val b = Calendar.getInstance().apply { timeInMillis = to }
    return (b.get(Calendar.YEAR) - a.get(Calendar.YEAR)) * 12 + b.get(Calendar.MONTH) - a.get(Calendar.MONTH)
}

/**
 * Repeat this expense (canvas 26b): how often, which day, when it stops, what Splitr will do,
 * and the button. [onDone] gets null for Never.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RepeatSheet(title: String, amount: Long, at: Long, current: RepeatSpec?, onDismiss: () -> Unit, onDone: (RepeatSpec?) -> Unit) {
    val dom = RepeatText.dayOfMonth(at)
    val freqs = listOf("", RepeatSpec.WEEK, RepeatSpec.MONTH, RepeatSpec.YEAR)
    var freq by rememberSaveable { mutableStateOf(current?.freq ?: RepeatSpec.MONTH) }
    // 0 = the expense's own day, 1 = last day, 2 = a day picked below
    var dayMode by rememberSaveable { mutableIntStateOf(when { current == null || current.freq != RepeatSpec.MONTH -> 0; current.day <= 0 -> 1; current.day == dom -> 0; else -> 2 }) }
    var picked by rememberSaveable { mutableIntStateOf(current?.day?.takeIf { it > 0 } ?: dom) }
    // 0 = never, 1 = after n times, 2 = until a month
    var stopMode by rememberSaveable { mutableIntStateOf(when { current == null -> 0; current.endAfter > 0 -> 1; current.endAt > 0 -> 2; else -> 0 }) }
    var times by rememberSaveable { mutableIntStateOf(current?.endAfter?.takeIf { it > 0 } ?: 12) }
    var months by rememberSaveable { mutableIntStateOf(current?.endAt?.takeIf { it > 0 }?.let { monthsBetween(at, it).coerceAtLeast(1) } ?: 6) }

    val day = when (dayMode) { 1 -> 0; 2 -> picked; else -> dom }
    val spec = if (freq.isBlank()) null else RepeatSpec(
        freq, if (freq == RepeatSpec.MONTH) day else dom,
        endAfter = if (stopMode == 1) times else 0, endAt = if (stopMode == 2) endOfMonth(at, months) else 0,
    )
    SplitrSheet(
        onDismiss = onDismiss,
        title = str(R.string.repeat_this_expense),
        subtitle = listOfNotNull(title.trim().capFirst().ifBlank { null }, amount.takeIf { it > 0 }?.let { Money.format(it) }).joinToString(" · ").ifBlank { null },
        icon = Ic.Replay,
        footer = {
            PrimaryButton(
                when (freq) {
                    RepeatSpec.WEEK -> str(R.string.repeat_every_week)
                    RepeatSpec.MONTH -> str(R.string.repeat_every_month)
                    RepeatSpec.YEAR -> str(R.string.repeat_every_year)
                    else -> str(R.string.dont_repeat)
                },
                onClick = { onDone(spec) },
            )
        },
    ) {
        Segmented(
            listOf(str(R.string.repeat_never), str(R.string.weekly), str(R.string.monthly), str(R.string.yearly)),
            freqs.indexOf(freq).coerceAtLeast(0), { freq = freqs[it] }, Modifier.fillMaxWidth(), fill = true,
        )
        if (freq == RepeatSpec.MONTH) {
            SheetLabel(str(R.string.repeat_on))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip(str(R.string.the_x, RepeatText.ordinal(dom)), dayMode == 0, { dayMode = 0 })
                SelectChip(str(R.string.last_day), dayMode == 1, { dayMode = 1 })
                SelectChip(if (dayMode == 2 && picked != dom) str(R.string.the_x, RepeatText.ordinal(picked)) else str(R.string.pick_a_day), dayMode == 2, { dayMode = 2 })
            }
            if (dayMode == 2) DayGrid(picked, { picked = it }, Modifier.padding(top = 10.dp))
        }
        if (freq.isNotBlank()) {
            SheetLabel(str(R.string.repeat_stops))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip(str(R.string.repeat_never), stopMode == 0, { stopMode = 0 })
                SelectChip(str(R.string.after_x_times, times), stopMode == 1, { stopMode = 1 })
                SelectChip(
                    str(R.string.on_a_date),
                    stopMode == 2, { stopMode = 2 },
                )
            }
            if (stopMode == 1) Stepper(str(R.string.after_x_times, times), { times = (times - 1).coerceAtLeast(2) }, { times = (times + 1).coerceAtMost(99) }, Modifier.padding(top = 10.dp))
            if (stopMode == 2) Stepper(
                str(R.string.until_x, SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(endOfMonth(at, months)))),
                { months = (months - 1).coerceAtLeast(1) }, { months = (months + 1).coerceAtMost(120) }, Modifier.padding(top = 10.dp),
            )
            val whenText = when (freq) {
                RepeatSpec.WEEK -> str(R.string.every_x_lower, SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(at)))
                RepeatSpec.YEAR -> str(R.string.x_each_year, SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(at)))
                else -> if (day <= 0) str(R.string.the_last_day_lower) else str(R.string.the_x_lower, RepeatText.ordinal(day))
            }
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(Radius.md)).background(C.EvergreenTint).padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Icon(Ic.Info, null, tint = C.Evergreen, modifier = Modifier.padding(top = 2.dp).size(16.dp))
                Spacer(Modifier.width(10.dp))
                Text(str(R.string.repeat_info, whenText), style = T.meta.copy(color = C.Forest))
            }
        }
        Spacer(Modifier.height(Space.xs))
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(text, style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
}

/** 1 to 31, seven to a row; past the end of a short month it falls on the last day. */
@Composable
private fun DayGrid(day: Int, onDay: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.md)).background(C.Surface).padding(6.dp)) {
        (1..31).chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { d ->
                    val on = d == day
                    Box(
                        Modifier.weight(1f).height(40.dp).padding(2.dp).clip(CircleShape).background(if (on) C.ChipOn else C.Surface)
                            .clickable(role = Role.RadioButton, onClickLabel = str(R.string.day_x_of_month, d)) { onDay(d) },
                        contentAlignment = Alignment.Center,
                    ) { Text("$d", style = T.label.copy(color = if (on) C.OnChip else C.Ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal)) }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Stepper(label: String, onLess: () -> Unit, onMore: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.md)).background(C.Surface).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepCircle("−", str(R.string.fewer_times), onLess)
        Text(label, style = T.bodyStrong, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        StepCircle("+", str(R.string.more_times), onMore)
    }
}

@Composable
private fun StepCircle(sign: String, label: String, onClick: () -> Unit) {
    Box(
        Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).background(C.Stone).clickable(role = Role.Button, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(sign, style = T.heading) }
}

/** "↻ Repeats" after a copy's title (canvas 26c). */
@Composable
internal fun RepeatsTag(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(Radius.xs)).background(C.EvergreenTint).padding(horizontal = 6.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Replay, null, tint = C.Evergreen, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(3.dp))
        Text(str(R.string.repeats_tag), style = T.caption.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold), maxLines = 1)
    }
}

/** The Repeating card at the top of a group's expenses (canvas 26c): each rule, and Manage. */
@Composable
internal fun RepeatingCard(rules: List<RecurringEntity>, onManage: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
        Row(Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Ic.Replay, null, tint = C.Evergreen, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(str(R.string.repeating), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
            Text(
                str(R.string.manage), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button, onClick = onManage).padding(horizontal = 10.dp),
            )
        }
        rules.forEachIndexed { i, r ->
            if (i > 0) Box(Modifier.fillMaxWidth().padding(start = 64.dp).height(1.dp).background(C.Line))
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onManage).padding(horizontal = 16.dp, vertical = 10.dp).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.alpha(if (r.paused) 0.5f else 1f)) { CategoryTile(r.category, size = 36) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.title.capFirst(), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(RepeatText.line(r), style = T.meta, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                MoneyText(r.amount, app.splitr.ui.components.AmountStyle.copy(color = if (r.paused) C.Muted else C.Ink))
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

/**
 * Repeating in <group> (canvas 26d): each rule with Skip next, Pause, Edit and Stop; a paused one
 * with Resume and Stop. Stop asks first.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ManageRepeatsSheet(
    groupName: String, rules: List<RecurringEntity>, onDismiss: () -> Unit,
    onSkip: (RecurringEntity) -> Unit, onPause: (RecurringEntity, Boolean) -> Unit, onEdit: (RecurringEntity) -> Unit, onStop: (RecurringEntity) -> Unit,
) {
    var stopping by rememberSaveable { mutableStateOf<Long?>(null) }
    SplitrSheet(onDismiss = onDismiss, title = str(R.string.repeating_in_x, groupName), subtitle = pluralStr(R.plurals.n_expenses, rules.size), icon = Ic.Replay) {
        rules.forEachIndexed { i, r ->
            Column(
                Modifier.padding(top = if (i > 0) 8.dp else 0.dp).fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface).padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.alpha(if (r.paused) 0.5f else 1f)) { CategoryTile(r.category, size = 36) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(r.title.capFirst() + " · " + Money.format(r.amount), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            if (r.paused) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    str(R.string.paused), style = T.caption.copy(color = C.BrassText, fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.BrassTint).padding(horizontal = 6.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Text(RepeatText.line(r), style = T.meta)
                    }
                }
                FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (r.paused) {
                        RuleAction(Ic.Play, str(R.string.resume)) { onPause(r, false) }
                    } else {
                        RuleAction(Ic.ArrowRight, str(R.string.skip_next)) { onSkip(r) }
                        RuleAction(Ic.Pause, str(R.string.pause)) { onPause(r, true) }
                    }
                    RuleAction(Ic.Edit, str(R.string.edit)) { onEdit(r) }
                    RuleAction(Ic.Close, str(R.string.stop)) { stopping = r.id }
                }
            }
        }
        Text(str(R.string.repeat_edit_note), style = T.meta, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
    }
    rules.firstOrNull { it.id == stopping }?.let { r ->
        SplitrDialog(
            onDismiss = { stopping = null },
            title = str(R.string.stop_repeating_x_q, r.title.capFirst()),
            message = str(R.string.stop_repeating_note),
            icon = Ic.Replay, tone = DialogTone.Danger,
            confirm = str(R.string.stop), onConfirm = { stopping = null; onStop(r) },
        )
    }
}

@Composable
private fun RuleAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp).clip(RoundedCornerShape(Radius.sm)).background(C.Stone)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = C.Ink, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = T.label.copy(fontWeight = FontWeight.SemiBold))
    }
}
