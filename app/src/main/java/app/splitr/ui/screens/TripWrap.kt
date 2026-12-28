package app.splitr.ui.screens

import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.minimumInteractiveComponentSize
import app.splitr.ui.components.PersonAvatar
import app.splitr.ui.components.spokenAs
import app.splitr.data.sub
import app.splitr.ui.components.pressable
import app.splitr.ui.components.halftone
import app.splitr.ui.components.Avatar
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.splitr.R
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.Money
import app.splitr.data.TripHints
import app.splitr.pluralStr
import app.splitr.str
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.clipToBounds
import app.splitr.data.GroupPresets
import app.splitr.ui.components.GroupPresetIcons
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.SealRosette
import app.splitr.ui.components.softVerticalScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.Dur
import app.splitr.ui.components.EaseDecel
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.Ic
import app.splitr.ui.components.MemberStack
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.rememberReduceMotion
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.T
import app.splitr.util.Sharing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The trip as a souvenir (v1.32): the seal with its picture, the total, a bar for each day, three highlights and who paid what. */
@Composable
fun TripWrapUp(data: AppData, groupId: Long, onDismiss: () -> Unit, onSettle: (() -> Unit)? = null) {
    val context = LocalContext.current
    val group = data.group(groupId) ?: return
    app.splitr.ui.components.LightStatusIcons()
    val members = data.membersOf(groupId)
    val expenses = data.expensesOf(groupId)
    val wrap = remember(data, groupId) { TripHints.wrap(expenses, members.size, data::payersOf, tripStart = group.tripStart, tripEnd = group.tripEnd) } ?: return
    val biggest = remember(expenses) { expenses.maxByOrNull { it.amount } }
    // Who paid what over the trip, most first: fills the page with the breakdown the share image has
    val paidBy = remember(data, groupId) {
        expenses.filter { !it.deleted }.flatMap { data.payersOf(it).entries }
            .groupBy({ it.key }, { it.value }).mapValues { it.value.sum() }
            .filter { it.value > 0 }.toList().sortedByDescending { it.second }
    }
    val still = rememberReduceMotion()
    val reveal = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(still) {
        if (still) reveal.snapTo(1f) else reveal.animateTo(1f, tween(Dur.Reveal, easing = EaseDecel))
    }
    fun Modifier.step(k: Int) = graphicsLayer {
        val t = ((reveal.value - k * 0.12f) / 0.5f).coerceIn(0f, 1f)
        alpha = t; translationY = (1f - t) * 16.dp.toPx()
    }

    val days = remember(data, groupId) { TripHints.days(expenses, tripStart = group.tripStart, tripEnd = group.tripEnd) }
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    val statusTop = androidx.compose.foundation.layout.WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Column(Modifier.fillMaxSize().background(C.Night).halftone(star = false, topInset = statusTop).systemBarsPadding()) {
        val scroll = rememberScrollState()
        Box(Modifier.weight(1f).clipToBounds()) {
            Column(
                Modifier.fillMaxSize().softVerticalScroll(scroll, C.Night).padding(start = 24.dp, end = 24.dp, top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    SealRosette(116.dp, engrave = C.Honey.copy(alpha = 0.42f), paper = C.Night, drawn = { (reveal.value * 2f).coerceAtMost(1f) }) {
                        Box(Modifier.size(54.dp).clip(CircleShape).background(C.Honey), contentAlignment = Alignment.Center) {
                            Icon(GroupPresetIcons.of(GroupPresets.resolve(group.icon, group.name).id), null, tint = C.OnBrass, modifier = Modifier.size(28.dp))
                        }
                    }
                    Text(
                        str(R.string.x_wrapped, data.titleOf(group)), style = T.body.copy(fontSize = 15.sp, color = C.OnInkMuted), textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 14.dp).step(0).semantics { heading() },
                    )
                    FitMoneyText(wrap.total, T.display.copy(fontSize = 52.sp, letterSpacing = (-1.8).sp, fontWeight = FontWeight.Normal, color = C.OnInk), Modifier.step(0))
                    Text(
                        str(R.string.n_days_n_people_each_a_day, pluralStr(R.plurals.n_days, wrap.days), pluralStr(R.plurals.n_people, wrap.people), Money.format(wrap.perPersonPerDay)),
                        style = T.body.copy(color = C.OnInkMuted, fontFeatureSettings = "tnum"), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp).step(0),
                    )
                    if (days.any { it.total > 0L }) DayBars(days, { ((reveal.value - 0.15f) / 0.6f).coerceIn(0f, 1f) }, Modifier.padding(top = 24.dp).step(1))
                    Spacer(Modifier.height(18.dp))
                    biggest?.let { e ->
                        WrapRow(str(R.string.biggest_spend), e.title.trim(), e.amount, large, Modifier.step(2)) { WrapDisc(CategoryIcons.of(e.sub.id)) }
                    }
                    wrap.topPayer?.let { id ->
                        val m = data.member(id)
                        WrapRow(str(R.string.paid_the_most_label), data.displayName(id), wrap.topPayerPaid, large, Modifier.step(3)) {
                            PersonAvatar(m?.name ?: "?", m?.colorIndex ?: 0, m?.isMe == true, size = 40.dp)
                        }
                    }
                    wrap.biggestDay?.let { d ->
                        val name = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(d.start))
                        WrapRow(str(R.string.biggest_day), str(R.string.weekday_day_x, name, d.index), d.total, large, Modifier.step(4)) { WrapDisc(Ic.Calendar) }
                    }
                    if (paidBy.size > 1) Column(Modifier.fillMaxWidth().step(5)) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(C.InkTrack))
                        Text(
                            str(R.string.who_paid_what), style = T.meta.copy(color = C.OnInkMuted),
                            modifier = Modifier.padding(top = 16.dp, bottom = 12.dp).semantics { heading() },
                        )
                        // Five faces to a row (three with large text), each over what they paid
                        val perRow = if (large) 3 else 5
                        paidBy.chunked(perRow).forEach { row ->
                            Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEach { (id, amount) ->
                                    val m = data.member(id)
                                    Column(
                                        Modifier.weight(1f).clearAndSetSemantics { contentDescription = "${data.displayName(id)}, ${Money.format(amount)}" },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        PersonAvatar(m?.name ?: "?", m?.colorIndex ?: 0, m?.isMe == true, size = 40.dp, ring = if (m?.isMe == true) C.InkTrack else null)
                                        Text(data.displayName(id), style = T.small.copy(color = C.OnInkMuted), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
                                        // Whole rupees, so five fit side by side
                                        FitMoneyText(Math.round(amount / 100.0) * 100L, T.label.copy(color = C.OnInk))
                                    }
                                }
                                repeat(if (paidBy.size > perRow) perRow - row.size else 0) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            Box(
                // Goes up with the page, so it never sits on the words
                Modifier.offset { androidx.compose.ui.unit.IntOffset(0, -scroll.value) }.padding(start = 20.dp, top = 12.dp).minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(C.InkGlass).spokenAs(str(R.string.close)).clickable(role = Role.Button, onClickLabel = str(R.string.close), onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.Close, null, tint = C.OnInk, modifier = Modifier.size(18.dp)) }
        }
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (onSettle != null && !data.isSettled(groupId)) Box(
                Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(6.dp)).background(C.InkGlass).pressable(onClick = onSettle),
                contentAlignment = Alignment.Center,
            ) { Text(str(R.string.settle_up), style = T.labelLarge.copy(color = C.OnInk, fontWeight = FontWeight.SemiBold)) }
            Box(
                Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(6.dp)).background(C.Honey).pressable(onClick = { Sharing.shareTripWrap(context, data, groupId, wrap) }),
                contentAlignment = Alignment.Center,
            ) { Text(str(R.string.share_story), style = T.labelLarge.copy(color = C.OnBrass, fontWeight = FontWeight.SemiBold)) }
        }
    }
}

/**
 * One bar for each day of the trip, the most expensive in honey with its amount on top. Weekdays
 * under a week or so; a longer trip shows its first and last dates instead.
 */
@Composable
private fun DayBars(days: List<TripHints.TripDay>, grown: () -> Float, modifier: Modifier = Modifier) {
    val top = days.maxByOrNull { it.total } ?: return
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    val each = days.size <= if (large) 5 else 8
    val at = days.indexOf(top)
    // The chart in words: "Day by day: 7 Dec ₹22,200, 8 Dec ₹2,350"; days with nothing spent are left out
    val spoken = str(R.string.day_by_day) + ": " + days.filter { it.total > 0L }
        .joinToString(", ") { SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(it.start)) + " " + Money.format(it.total) }
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken }) {
        // The amount sits over its bar, kept inside the page at either end
        Text(
            Money.format(Math.round(top.total / 100.0) * 100L), style = T.labelSmall.copy(color = C.Honey, fontFeatureSettings = "tnum"), maxLines = 1,
            modifier = Modifier.layout { m, c ->
                val p = m.measure(c.copy(minWidth = 0))
                val slot = c.maxWidth / days.size.toFloat()
                layout(c.maxWidth, p.height) { p.place((slot * (at + 0.5f) - p.width / 2f).toInt().coerceIn(0, (c.maxWidth - p.width).coerceAtLeast(0)), 0) }
            },
        )
        Row(
            Modifier.padding(top = 6.dp).fillMaxWidth().height(76.dp),
            horizontalArrangement = Arrangement.spacedBy(if (days.size <= 8) 8.dp else if (days.size <= 20) 3.dp else 1.dp), verticalAlignment = Alignment.Bottom,
        ) {
            days.forEach { d ->
                Box(
                    Modifier.weight(1f).fillMaxHeight(if (d.total <= 0L) 0.04f else (d.total.toFloat() / top.total).coerceIn(0.06f, 1f))
                        .graphicsLayer { scaleY = grown(); transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) }
                        .clip(RoundedCornerShape(3.dp)).background(if (d === top) C.Honey else C.OwedOnInk.copy(alpha = if (d.total <= 0L) 0.3f else 0.55f)),
                )
            }
        }
        val style = T.small.copy(color = C.OnInkMuted, textAlign = TextAlign.Center)
        Row(Modifier.padding(top = 6.dp).fillMaxWidth(), horizontalArrangement = if (each) Arrangement.spacedBy(8.dp) else Arrangement.SpaceBetween) {
            if (each) days.forEach { Text(SimpleDateFormat("EEE", Locale.getDefault()).format(Date(it.start)), style = style, maxLines = 1, softWrap = false, modifier = Modifier.weight(1f)) }
            else listOf(days.first(), days.last()).forEach { Text(SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(it.start)), style = style) }
        }
    }
}

@Composable
private fun WrapDisc(icon: ImageVector) {
    Box(Modifier.size(40.dp).clip(CircleShape).background(C.InkGlass), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = C.OnInk, modifier = Modifier.size(19.dp))
    }
}

/** A highlight on the forest: a hairline over it, what it is, and the amount on the right (under it with large text). */
@Composable
private fun WrapRow(label: String, value: String, amount: Long, large: Boolean, modifier: Modifier = Modifier, lead: @Composable () -> Unit) {
    val money = T.amountRow.copy(fontSize = 17.sp, color = C.OnInk)
    Column(modifier.fillMaxWidth().semantics(mergeDescendants = true) { }) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(C.InkTrack))
        Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            lead()
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = T.meta.copy(color = C.OnInkMuted))
                Text(value, style = T.bodyStrong.copy(color = C.OnInk), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (large) MoneyText(amount, money)
            }
            if (!large) MoneyText(amount, money, Modifier.padding(start = 12.dp))
        }
    }
}
