package app.splitr.ui.screens

import app.splitr.ui.theme.Radius

import app.splitr.R
import app.splitr.str
import app.splitr.ui.components.Dur

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.Money
import app.splitr.data.SplitMode
import app.splitr.data.trimNum
import app.splitr.ui.components.Ic
import app.splitr.ui.components.pressable
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Serif
import app.splitr.ui.theme.T

/*
 * The split method on Add Expense:
 * - SplitMethodPicker: five tiles, each with its own glyph (= ₹ % × ±), the chosen one in evergreen.
 * - SplitSummary: what the method means right now, with a live "how much is allocated" meter.
 * - ShareMeter: a thin bar under each person showing their slice of the bill.
 */

private fun SplitMode.glyph(): String = when (this) {
    SplitMode.Equal -> "="
    SplitMode.Exact -> "₹"
    SplitMode.Percent -> "%"
    SplitMode.Shares -> "×"
    SplitMode.Adjust -> "±"
}

private fun SplitMode.tileLabel(): String = when (this) {
    SplitMode.Equal -> str(R.string.equally)
    SplitMode.Exact -> str(R.string.exact)
    SplitMode.Percent -> str(R.string.percent)
    SplitMode.Shares -> str(R.string.shares)
    SplitMode.Adjust -> str(R.string.adjust)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitMethodPicker(selected: SplitMode, onPick: (SplitMode) -> Unit, modifier: Modifier = Modifier) {
    // The same switch as everywhere else : the chosen method raised in white on the stone track. Its own layout because it wraps at large text
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val columns = if (LocalDensity.current.fontScale > 1.3f) 2 else SplitMode.entries.size
    val shape = RoundedCornerShape(Radius.sm)
    FlowRow(
        modifier.fillMaxWidth().clip(shape).background(C.Stone).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        maxItemsInEachRow = columns,
    ) {
        SplitMode.values().forEach { m ->
            val on = m == selected
            val bg by animateColorAsState(if (on) C.SegmentOn else C.SegmentOn.copy(alpha = 0f), tween(Dur.Medium), label = "segBg")
            val edge by animateColorAsState(if (on) C.Line2 else C.Line2.copy(alpha = 0f), tween(Dur.Medium), label = "segEdge")
            val ink by animateColorAsState(if (on) C.Ink else C.Muted, tween(Dur.Medium), label = "segInk")
            Box(
                Modifier.weight(1f).heightIn(min = 42.dp).clip(RoundedCornerShape(Radius.xs)).background(bg).border(1.dp, edge, RoundedCornerShape(Radius.xs))
                    .pressable({ if (!on) { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove); onPick(m) } }, role = Role.RadioButton)
                    .semantics { this.selected = on }.padding(vertical = Space.xxs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    m.tileLabel(), style = T.caption.copy(color = ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Headline, detail, meter fraction (null = no meter) and meter state (-1 short, 0 done, 1 over). */
private class SplitLine(val head: String, val detail: String, val fraction: Float?, val state: Int)

/**
 * What the chosen method means for this bill right now, plus a meter for the methods that need
 * the numbers to add up (exact amounts and percentages).
 */
@Composable
fun SplitSummary(mode: SplitMode, total: Long, chosen: List<Long>, values: Map<Long, String>, modifier: Modifier = Modifier) {
    val n = chosen.size
    fun num(id: Long) = values[id]?.replace(",", "")?.trim()?.toDoubleOrNull() ?: 0.0

    val line = when (mode) {
        SplitMode.Equal -> SplitLine(
            if (n == 0 || total == 0L) str(R.string.everyone_pays_the_same) else "${Money.format(total / n)} each",
            if (n == 0) str(R.string.pick_whos_in_below) else str(R.string.split_evenly_between_x_any_leftover, if (n == 1) str(R.string.n_1_person) else "${n} people"),
            if (n > 0 && total > 0) 1f else null, 0,
        )
        SplitMode.Exact -> {
            val allocated = chosen.sumOf { Money.parse(values[it] ?: "") ?: 0L }
            val left = total - allocated
            SplitLine(
                when {
                    total == 0L -> str(R.string.type_each_persons_amount)
                    left == 0L -> str(R.string.all_x_assigned, Money.format(total))
                    left > 0 -> str(R.string.x_left_to_assign, Money.format(left))
                    else -> str(R.string.x_over_the_total, Money.format(-left))
                },
                str(R.string.x_of_x_assigned, Money.format(allocated), Money.format(total)),
                if (total > 0) (allocated.toFloat() / total).coerceIn(0f, 1f) else 0f,
                if (left == 0L && total > 0) 0 else if (left > 0) -1 else 1,
            )
        }
        SplitMode.Percent -> {
            val pct = chosen.sumOf { num(it) }
            val r = kotlin.math.round(pct * 100) / 100
            SplitLine(
                when {
                    r == 100.0 -> str(R.string.adds_up_to_100)
                    r < 100.0 -> str(R.string.x_left_to_assign_2, trimNum(100.0 - r))
                    else -> str(R.string.x_over, trimNum(r - 100.0))
                },
                str(R.string.x_of_100_assigned, trimNum(r)),
                (pct / 100.0).toFloat().coerceIn(0f, 1f),
                if (r == 100.0) 0 else if (r < 100.0) -1 else 1,
            )
        }
        SplitMode.Shares -> {
            val shares = chosen.sumOf { values[it]?.toDoubleOrNull() ?: 1.0 }
            SplitLine(
                if (shares <= 0.0 || total == 0L) str(R.string.split_by_weight) else str(R.string.x_per_share, Money.format(kotlin.math.round(total / shares).toLong())),
                str(R.string.x_shares_in_total_2_for, trimNum(shares)),
                if (shares > 0.0 && total > 0) 1f else null, 0,
            )
        }
        SplitMode.Adjust -> {
            val adj = chosen.sumOf { Money.parseSigned(values[it] ?: "") ?: 0L }
            val base = if (n == 0) 0L else (total - adj) / n
            SplitLine(
                if (n == 0 || total == 0L) str(R.string.equal_then_fine_tune) else str(R.string.x_base_each, Money.format(base)),
                str(R.string.add_for_extras_someone_had_for),
                null, 0,
            )
        }
    }

    val accent = when (line.state) {
        0 -> C.Evergreen
        1 -> C.EmberText
        else -> C.BrassText
    }
    val meterColor by animateColorAsState(
        when (line.state) { 0 -> C.Evergreen; 1 -> C.Ember; else -> C.Brass },
        tween(Dur.Medium), label = "meterColor",
    )
    val fill by animateFloatAsState(line.fraction ?: 0f, spring(dampingRatio = 0.9f, stiffness = 260f), label = "meterFill")

    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(C.EvergreenTint.copy(alpha = 0.55f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).clip(CircleShape).background(C.Surface), contentAlignment = Alignment.Center) {
            if (line.fraction != null && line.state == 0) Icon(Ic.Check, null, tint = C.Evergreen, modifier = Modifier.size(15.dp))
            else Text(mode.glyph(), style = T.amount.copy(fontSize = 15.sp, color = C.Evergreen))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
            AnimatedContent(line.head, transitionSpec = { fadeIn(tween(Dur.Short)) togetherWith fadeOut(tween(Dur.Quick)) }, label = "splitHead") { h ->
                Text(h, style = T.labelLarge.copy(color = if (line.fraction != null) accent else C.Ink, fontFeatureSettings = "tnum"))
            }
            Text(line.detail, style = T.small.copy(fontFeatureSettings = "tnum"), modifier = Modifier.padding(top = Space.xxs))
            if (line.fraction != null) {
                Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Surface)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(fill).clip(RoundedCornerShape(3.dp)).background(meterColor))
                }
            }
        }
    }
}

/** A thin bar under a person's name: their slice of the bill. */
@Composable
fun ShareMeter(share: Long, total: Long, modifier: Modifier = Modifier) {
    val target = if (total > 0) (share.toFloat() / total).coerceIn(0f, 1f) else 0f
    val f by animateFloatAsState(target, spring(dampingRatio = 0.9f, stiffness = 300f), label = "shareMeter")
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(C.Track)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(f).clip(RoundedCornerShape(2.dp)).background(C.Evergreen.copy(alpha = 0.75f)))
        }
        Spacer(Modifier.width(8.dp))
        // Fixed width and a tight line height, so the percent sits level with the bar
        Text(
            if (total > 0) "${kotlin.math.round(target * 100).toInt()}%" else "",
            style = T.caption.copy(fontFeatureSettings = "tnum", lineHeight = T.caption.fontSize),
            modifier = Modifier.width(36.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1,
        )
    }
}

@app.splitr.ui.SplitrPreviews
@Composable
private fun SplitMethodsPreview() = app.splitr.ui.theme.SplitrTheme {
    Column(Modifier.padding(Space.lg)) {
        SplitMethodPicker(SplitMode.Percent, onPick = {})
        Spacer(Modifier.height(Space.sm))
        SplitSummary(SplitMode.Percent, total = 480000, chosen = listOf(1L, 2L), values = mapOf(1L to "60", 2L to "25"))
    }
}
