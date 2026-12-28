package app.splitr.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.R
import app.splitr.data.AppData
import app.splitr.data.ExpenseEntity
import app.splitr.data.GroupEntity
import app.splitr.data.GroupKind
import app.splitr.data.GroupPresets
import app.splitr.data.Money
import app.splitr.data.SettlementEntity
import app.splitr.data.Transfer
import app.splitr.data.TripHints
import app.splitr.data.sub
import app.splitr.pluralStr
import app.splitr.str
import app.splitr.ui.Actions
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.MemberStack
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.pressable
import app.splitr.ui.components.sharedGroup
import app.splitr.ui.components.tripRange
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/*
 * Home with a single group (v1.32, canvas "Splitr Home with one group"). One thin row under a big
 * balance left the page looking unfinished, so the only group is the page: its face, who owes whom,
 * the latest expenses and Add expense in one card. Two groups or more keep the list.
 */

/** The only group or friend on Home, or null when there are none or several. Just me doesn't count. */
internal fun soloSpace(data: AppData): GroupEntity? = data.pickable.singleOrNull()

/** Nothing added and nothing paid back: new, not settled. */
internal fun isNewSpace(data: AppData, id: Long) = data.expensesOf(id).isEmpty() && data.settlementsOf(id).isEmpty()

/** Home's small line and headline when the only group has no balance for you. */
internal fun soloHeadline(data: AppData, g: GroupEntity): Pair<String, String> {
    val direct = g.kind == GroupKind.DIRECT
    return when {
        data.membersOf(g.id).size < 2 -> str(R.string.solo_ready) to str(R.string.solo_add_friends)
        isNewSpace(data, g.id) -> str(if (direct) R.string.solo_ready_friend else R.string.solo_ready) to str(R.string.add_the_first_expense)
        direct || !data.isSettled(g.id) -> str(R.string.solo_nothing_for_you) to str(R.string.solo_you_are_settled)
        else -> str(R.string.solo_nothing_left) to str(R.string.solo_everyone_settled)
    }
}

@Composable
internal fun SoloGroupCard(data: AppData, g: GroupEntity, actions: Actions, modifier: Modifier = Modifier) {
    val now = remember(data) { System.currentTimeMillis() }
    val expenses = data.expensesOf(g.id)
    val members = data.membersOf(g.id)
    val direct = g.kind == GroupKind.DIRECT
    val new = isNewSpace(data, g.id)
    val settled = data.isSettled(g.id)
    val trip = !direct && GroupPresets.isTrip(g)
    val large = LocalDensity.current.fontScale > 1.3f
    // Only a finished trip that's paid off leads with its wrap-up
    val wrap = remember(data, g.id) {
        if (trip && settled && TripHints.tripOver(expenses, now, g.tripEnd))
            TripHints.wrap(expenses, members.size, data::payersOf, tripStart = g.tripStart, tripEnd = g.tripEnd)
        else null
    }

    // A finished trip with payments left: the main button is the next one to make, not Add expense
    val left = remember(data, g.id, settled) { if (settled) emptyList() else data.simplifiedDebts(g.id) }
    val mine = left.filter { t -> data.me(g.id)?.id.let { it == t.from || it == t.to } }
    val next = if (trip && mine.isNotEmpty() && TripHints.tripOver(expenses, now, g.tripEnd)) soloNextPayment(data, g, mine, actions) else null
    // Room for the shortcuts and their names above the bottom bar on a shorter phone
    val latest = when {
        LocalConfiguration.current.screenHeightDp >= SHORT_SCREEN -> 3
        mine.ifEmpty { left }.size > 1 -> 1
        else -> 2
    }

    Column(modifier.fillMaxWidth().sharedGroup(g.id).clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
        SoloHeader(data, g, now, over = wrap != null) { actions.group(g.id) }
        Rule()
        when {
            members.size < 2 -> {
                Text(str(R.string.add_friends_by_name_they_dont), style = T.body.copy(color = C.Muted), modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp))
                PrimaryButton(str(R.string.add_a_member), { actions.members(g.id) }, Modifier.padding(16.dp), icon = Ic.UsersPlus)
                return@Column
            }
            new -> FirstPicks(g, large) { title, cat -> actions.addExpense(g.id, title, cat) }
            else -> {
                if (settled) {
                    if (expenses.isNotEmpty()) Totals(data, expenses, trip)
                } else Debts(data, g, actions, large, buttons = next == null || mine.size > 1)
                val paid = if (settled) data.settlementsOf(g.id).sortedByDescending { it.createdAt } else emptyList()
                if (paid.isNotEmpty()) {
                    Rule()
                    SectionLine(str(R.string.solo_how_settled), pluralStr(R.plurals.n_payments, paid.size))
                    paid.take(3).forEach { PaidRow(data, it, now) { actions.group(g.id) } }
                } else if (expenses.isNotEmpty()) {
                    Rule()
                    SectionLine(str(if (minOf(latest, expenses.size) == 1) R.string.solo_latest_one else R.string.solo_latest), if (settled) null else str(R.string.x_spent, Money.format(expenses.sumOf { it.amount })))
                    expenses.sortedWith(compareByDescending<ExpenseEntity> { it.createdAt }.thenByDescending { it.id }).take(latest)
                        .forEach { e -> LatestRow(data, e, now) { actions.editExpense(g.id, e.id) } }
                }
            }
        }
        val add = { actions.addExpense(g.id) }
        val pad = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
        val main = if (wrap != null) str(R.string.trip_wrap_up) to { actions.wrapUp(g.id) } else next
        when {
            main == null -> PrimaryButton(str(R.string.add_expense), add, pad, icon = Ic.Plus)
            large -> Column(pad, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(main.first, main.second)
                TonalButton(str(R.string.add_expense), add, Modifier.fillMaxWidth())
            }
            else -> Row(pad.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(main.first, main.second, Modifier.weight(1f))
                TonalButton(str(R.string.add_expense), add, Modifier.fillMaxHeight())
            }
        }
        // A new group is the moment to bring the others in; after that it lives on the group's page
        if (new && !direct) {
            Rule()
            val others = members.filter { !it.isMe }
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { actions.sync(g.id) }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconCircle(Ic.UsersPlus, C.Evergreen, 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when (others.size) {
                            1 -> str(R.string.solo_invite_x, others[0].name)
                            2 -> str(R.string.solo_invite_x, str(R.string.x_and_x, others[0].name, others[1].name))
                            else -> str(R.string.solo_invite_all)
                        },
                        style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    Text(str(R.string.solo_invite_note), style = T.meta)
                }
                Spacer(Modifier.width(8.dp))
                Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Under this many dp tall, the first screen holds fewer expenses. */
private const val SHORT_SCREEN = 860

/** What settles a finished trip: the one payment you're part of, by name, or Settle up for several. */
private fun soloNextPayment(data: AppData, g: GroupEntity, mine: List<Transfer>, actions: Actions): Pair<String, () -> Unit> {
    val t = mine.singleOrNull() ?: return str(R.string.settle_up) to { actions.settle(g.id) }
    if (t.from == data.me(g.id)?.id) return str(R.string.pay_now) to { actions.settle(g.id) }
    // A long name would wrap beside Add expense; the row above already says who
    val name = data.displayName(t.from)
    return (if (name.length <= 9) str(R.string.remind_x, name) else str(R.string.remind)) to { actions.remind(g.id, t.from, t.to, t.amount) }
}

@Composable
private fun Rule() = Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))

/** The group's icon, name and dates, with everyone's faces. Opens the group. */
@Composable
private fun SoloHeader(data: AppData, g: GroupEntity, now: Long, over: Boolean, onOpen: () -> Unit) {
    val direct = g.kind == GroupKind.DIRECT
    val members = data.membersOf(g.id)
    val expenses = data.expensesOf(g.id)
    val trip = !direct && GroupPresets.isTrip(g)
    val dates = g.tripStart.takeIf { it > 0L }?.let { tripRange(it, g.tripEnd) } ?: spanOf(expenses, trip)
    val day = if (trip) TripHints.dayOf(g.tripStart, g.tripEnd, now) else null
    val sub = when {
        direct -> str(R.string.just_two_of_you)
        over && g.tripEnd > 0L -> str(R.string.solo_ended_x, SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(g.tripEnd)))
        day != null -> listOfNotNull(str(R.string.solo_day_x_of_x, day.first, day.second), dates).joinToString(", ")
        else -> listOfNotNull(pluralStr(R.plurals.n_people, members.size), dates.takeIf { trip }).joinToString(", ")
    }
    val tag = if (direct) null else groupNextTag(data, g)?.takeIf { it.third == C.BrassTint }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOpen).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupTile(data, g, 48)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                data.titleOf(g), style = T.heading.copy(fontSize = 20.sp, lineHeight = 26.sp), maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (tag != null) StatusTag(tag, Modifier.padding(top = 4.dp))
            else Text(sub, style = T.meta, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
        }
        // With large text the name gets the full width; the line under it still says how many
        if (direct || LocalDensity.current.fontScale <= 1.3f) {
            Spacer(Modifier.width(10.dp))
            if (direct) Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
            else MemberStack(members, size = 30.dp)
        }
    }
}

/** Three likely first expenses for this kind of group, as equal tiles in their category's colour. */
@Composable
private fun FirstPicks(g: GroupEntity, large: Boolean, onPick: (String, String) -> Unit) {
    Text(str(R.string.solo_first_question), style = T.meta, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp))
    val picks = starters(g)
    @Composable
    fun Tile(label: String, title: String, cat: String, modifier: Modifier) {
        val ink = C.categoryColor(cat)
        Column(
            modifier.heightIn(min = if (large) 56.dp else 80.dp).clip(RoundedCornerShape(Radius.field)).background(ink.copy(alpha = 0.11f))
                .pressable({ onPick(title, cat) }).padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Icon(CategoryIcons.of(cat), null, tint = ink, modifier = Modifier.size(22.dp))
            Text(label, style = T.label, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
        }
    }
    val pad = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp)
    if (large) Column(pad, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        picks.forEach { (l, t, c) -> Tile(l, t, c, Modifier.fillMaxWidth()) }
    } else Row(pad.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        picks.forEach { (l, t, c) -> Tile(l, t, c, Modifier.weight(1f).fillMaxHeight()) }
    }
}

/**
 * Who pays whom: the two biggest payments with you in them, then a line to the rest. With none of
 * yours left, what the others still owe each other. A single payment leaves its amount to the headline.
 */
@Composable
private fun Debts(data: AppData, g: GroupEntity, actions: Actions, large: Boolean, buttons: Boolean) {
    val me = data.me(g.id)?.id
    val all = remember(data, g.id) { data.simplifiedDebts(g.id).sortedByDescending { it.amount } }
    val mine = all.filter { it.from == me || it.to == me }
    val shown = mine.ifEmpty { all }
    val once = mine.size == 1 && mine[0].amount == abs(data.myNet(g.id))
    Column(Modifier.padding(vertical = 8.dp)) {
        shown.take(2).forEach { DebtRow(data, g, it, me, amount = !once, actions, large, buttons) }
        if (shown.size > 2) Text(
            str(R.string.solo_see_all_x, shown.size), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { actions.group(g.id) }.padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}

@Composable
private fun DebtRow(data: AppData, g: GroupEntity, t: Transfer, me: Long?, amount: Boolean, actions: Actions, large: Boolean, button: Boolean) {
    val toMe = t.to == me
    val fromMe = t.from == me
    val face = data.member(if (fromMe) t.to else t.from) ?: return
    val words = when {
        toMe -> str(R.string.x_owes_you_short, face.name)
        fromMe -> str(R.string.solo_you_owe_x, face.name)
        else -> data.paysLine(t.from, t.to)
    }
    val style = T.amountRow.copy(fontSize = 16.sp, color = if (toMe) C.MoneyIn else if (fromMe) C.EmberText else C.Muted)
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Avatar(face.name, face.colorIndex, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(words, style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (amount && large) MoneyText(t.amount, style)
        }
        if (amount && !large) {
            Spacer(Modifier.width(10.dp))
            MoneyText(t.amount, style)
        }
        if (button && (toMe || fromMe)) {
            Spacer(Modifier.width(12.dp))
            TonalButton(
                str(if (toMe) R.string.remind else R.string.pay_now),
                { if (toMe) actions.remind(g.id, t.from, t.to, t.amount) else actions.settle(g.id) },
                compact = true, spoken = if (toMe) str(R.string.remind_x, face.name) else null,
            )
        }
    }
}

/** What it all cost and your part of it. */
@Composable
private fun Totals(data: AppData, expenses: List<ExpenseEntity>, trip: Boolean) {
    val figure = T.amountRow.copy(fontSize = 18.sp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 16.dp, vertical = 14.dp)) {
        Column(Modifier.weight(1f)) {
            Text(str(if (trip) R.string.solo_trip_cost else R.string.total_spent), style = T.small)
            FitMoneyText(expenses.sumOf { it.amount }, figure, Modifier.padding(top = 2.dp))
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(C.Line))
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(str(R.string.your_share), style = T.small)
            FitMoneyText(expenses.sumOf { data.myShareOfExpense(it) }, figure, Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun SectionLine(title: String, note: String?) = Row(
    Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically,
) {
    Text(title, style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f).semantics { heading() })
    if (note != null) Text(note, style = T.meta.copy(fontFeatureSettings = "tnum"), modifier = Modifier.padding(start = 12.dp))
}

@Composable
private fun LatestRow(data: AppData, e: ExpenseEntity, now: Long, onClick: () -> Unit) {
    val who = when {
        data.isMultiPayer(e) -> data.payerSummary(e)
        data.member(e.paidBy)?.isMe == true -> str(R.string.you_paid)
        else -> str(R.string.x_paid, data.displayName(e.paidBy))
    }
    SlimRow({ CategoryTile(e.sub.id, 36) }, e.title.replaceFirstChar { it.uppercase() }, "$who, ${shortDay(e.createdAt, now)}", e.amount, false, onClick)
}

@Composable
private fun PaidRow(data: AppData, s: SettlementEntity, now: Long, onClick: () -> Unit) {
    val me = data.me(s.groupId)?.id
    val title = when (me) {
        s.fromMember -> str(R.string.you_paid_x, data.displayName(s.toMember))
        s.toMember -> str(R.string.x_paid_you, data.displayName(s.fromMember))
        else -> str(R.string.x_paid_x, data.displayName(s.fromMember), data.displayName(s.toMember))
    }
    SlimRow({ IconCircle(Ic.Check, C.MoneyIn, 36.dp) }, title, shortDay(s.createdAt, now), s.amount, s.toMember == me, onClick)
}

@Composable
private fun SlimRow(lead: @Composable () -> Unit, title: String, sub: String, amount: Long, toMe: Boolean, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    lead()
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)) {
        Text(title, style = T.bodyStrong, maxLines = if (LocalDensity.current.fontScale > 1.3f) 2 else 1, overflow = TextOverflow.Ellipsis)
        Text(sub, style = T.meta, maxLines = if (LocalDensity.current.fontScale > 1.3f) 2 else 1, overflow = TextOverflow.Ellipsis)
    }
    Spacer(Modifier.width(12.dp))
    MoneyText(amount, T.amountRow.copy(color = if (toMe) C.MoneyIn else C.Ink))
}

/** "Today", "Yesterday", or "24 Dec". */
private fun shortDay(at: Long, now: Long): String {
    val days = Math.round((TripHints.startOfDay(now) - TripHints.startOfDay(at)).toDouble() / TripHints.DAY_MS)
    return when (days) {
        0L -> str(R.string.today)
        1L -> str(R.string.yesterday)
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(at))
    }
}
