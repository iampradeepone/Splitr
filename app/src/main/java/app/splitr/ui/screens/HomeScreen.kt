package app.splitr.ui.screens

import app.splitr.ui.components.QuickLink
import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.EmptyState
import app.splitr.ui.components.StarterChips
import app.splitr.ui.components.Starter
import app.splitr.ui.components.categoryStarter
import app.splitr.ui.components.ArtReceipts
import app.splitr.ui.components.ArtGroups
import app.splitr.ui.components.ArtSquare
import app.splitr.ui.components.ArtHidden
import app.splitr.ui.components.ArtChart
import app.splitr.ui.components.ArtSearch
import app.splitr.ui.components.ArtTimeline
import app.splitr.ui.components.FlatHero
import app.splitr.ui.components.PaperIconButton
import app.splitr.ui.components.ForestStatusWhile
import app.splitr.ui.components.PageFooter
import app.splitr.ui.components.rememberFooterGap
import app.splitr.ui.components.footerPop
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import app.splitr.ui.components.Dur

import androidx.compose.ui.semantics.heading
import androidx.compose.material3.minimumInteractiveComponentSize

import app.splitr.ui.components.CardStat
import app.splitr.ui.components.sharedGroup
import app.splitr.ui.components.navBarSpace
import app.splitr.ui.components.halftone
import app.splitr.ui.components.SplitBar
import app.splitr.ui.components.MemberStack
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.softShadow

import androidx.compose.ui.text.withStyle
import app.splitr.str
import app.splitr.pluralStr
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalDensity
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Gutter
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.ui.components.Notices
import app.splitr.ui.components.rememberReduceMotion
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import app.splitr.ui.components.rememberLoop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.AppData
import app.splitr.data.GroupEntity
import app.splitr.data.GroupKind
import app.splitr.data.GroupPresets
import app.splitr.data.Money
import app.splitr.data.Profile
import app.splitr.data.plural
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.EaseStandard
import app.splitr.ui.components.FitText
import app.splitr.ui.components.GroupPresetIcons
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.EmptyNote
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.IconBadge
import app.splitr.ui.components.SheetSection
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.MyAvatar
import app.splitr.ui.components.Overline
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.pressable
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import app.splitr.ui.theme.ThemeState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** What a "Which group?" chooser is for, and what it offers. */
private class PickRequest(val title: String, val spaces: List<GroupEntity>, val offerNonGroup: Boolean, val then: (Long) -> Unit)

@Composable
fun HomeScreen(data: AppData, profile: Profile, actions: Actions, onFriendSplit: (String) -> Unit, onJustMe: () -> Unit, onPersonal: () -> Unit, onSample: () -> Unit = {}, onScan: () -> Unit = {}) {
    val context = LocalContext.current
    var picker by remember { mutableStateOf<PickRequest?>(null) }
    var friendPicker by rememberSaveable { mutableStateOf(false) }
    var settlePicker by rememberSaveable { mutableStateOf(false) }
    val (owed, owe) = data.myTotals()

    val nothingYet = data.groups.isEmpty()
    // A single group or friend is the page (v1.32): its card takes the place of the list and the top debt
    val solo = remember(data) { soloSpace(data) }
    val top = remember(data) { if (solo == null) topDebt(data) else null }
    val acrossParts = listOfNotNull(
        data.listedGroups.size.takeIf { it > 0 }?.let { pluralStr(R.plurals.n_groups, it) },
        data.friends.size.takeIf { it > 0 }?.let { pluralStr(R.plurals.n_friends, it) },
    )
    val across = when (acrossParts.size) {
        0 -> null
        1 -> acrossParts[0]
        else -> str(R.string.x_and_x, acrossParts[0], acrossParts[1])
    }

    // The hero runs under the clock: light icons and a forest strip until it scrolls away (v1.29)
    val list = rememberLazyListState()
    val footerGap = rememberFooterGap(list, "footerGap")
    var heroPx by remember { mutableIntStateOf(0) }
    val barPx = WindowInsets.statusBars.getTop(LocalDensity.current)
    val heroUnder by remember { derivedStateOf { list.firstVisibleItemIndex == 0 && (heroPx == 0 || list.firstVisibleItemScrollOffset < heroPx - barPx) } }

    Box(Modifier.fillMaxSize().background(C.Porcelain)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = navBarSpace(Space.lg)),
        ) {
            item(key = "hero") {
                BalanceHero(
                    owed, owe, across, top,
                    headline = solo?.takeIf { owed == 0L && owe == 0L }?.let { soloHeadline(data, it) },
                    // The card says who owes whom, so the bar only shows if a hidden group adds to it
                    bar = solo == null || owed + owe != kotlin.math.abs(data.myNet(solo.id)),
                    bottom = if (nothingYet) 8.dp else 16.dp,
                    profile = profile, onProfile = actions::editProfile,
                    onTop = { t -> if (t.owedToMe) actions.remind(t.groupId, t.from, t.to, t.amount) else actions.settle(t.groupId) },
                    modifier = Modifier.onSizeChanged { heroPx = it.height },
                )
            }
            if (nothingYet) {
                item { FirstSteps(actions, onFriend = { friendPicker = true }, onJustMe = onJustMe, onSample = onSample, modifier = Modifier.padding(top = 24.dp)) }
            } else {
                if (solo != null) item(key = "solo") { SoloGroupCard(data, solo, actions, Modifier.padding(top = Space.xs, bottom = Space.sm)) }
                // The quick links straight on the paper: no box, so the balance leads (v1.32)
                item(key = "quick") {
                    // Settle up in place of Add (H1): the + below already adds. One group with a balance
                    // goes straight to it; several open a picker
                    HomeQuickActions(
                        // With one group, only once there's something for you to settle
                        onSettle = if (solo != null && data.myNet(solo.id) == 0L) null else ({
                            val open = settleSpaces(data)
                            if (open.size == 1) actions.settle(open[0].id) else settlePicker = true
                        }),
                        onNew = actions::newGroup, onFriend = { friendPicker = true }, onJustMe = onPersonal,
                    )
                }
                // "For you" stories are off Home for now (v1.30); StoriesUi.kt keeps them for later
                // Groups, friends and Just me as slim rows in one panel (v1.32); the owed / owe filter is on Groups
                val rows = (if (solo == null) data.pickable else emptyList()) + listOfNotNull(data.personalOnHome)
                if (rows.isNotEmpty()) {
                    // One group: Just me needs no heading over it
                    if (solo != null) item(key = "groupsHeading") { Spacer(Modifier.height(Space.lg)) } else item(key = "groupsHeading") {
                        Row(Modifier.fillMaxWidth().padding(top = Space.lg, bottom = Space.xxs).heightIn(min = 48.dp).rise(240), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                str(if (data.listedGroups.isEmpty()) R.string.just_you_and_friends else R.string.your_groups),
                                style = T.heading, modifier = Modifier.weight(1f).semantics { heading() },
                            )
                            // Nothing more to see with one or two
                            if (data.pickable.size > 2) Text(
                                stringResource(R.string.see_all), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button) { actions.tabGroups() }.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
                            )
                        }
                    }
                    item(key = "groups") {
                        ListPanel(rows, Modifier.rise(320), inset = 70.dp) { g, _ ->
                            when {
                                data.isPersonal(g.id) -> PersonalRow(data, g) { actions.group(g.id) }
                                g.kind == GroupKind.DIRECT -> FriendRow(data, g) { actions.group(g.id) }
                                else -> GroupRow(data, g, Modifier) { actions.group(g.id) }
                            }
                        }
                    }
                }
                if (data.hiddenGroups.isNotEmpty()) item {
                    Text(
                        str(R.string.x_hidden_tap_to_view_in, pluralStr(R.plurals.n_settled_groups, data.hiddenGroups.size)),
                        style = T.meta, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 20.dp).clip(RoundedCornerShape(4.dp)).clickable { actions.tabGroups() }.padding(vertical = 8.dp),
                    )
                }
                // The sign-off (v1.29)
                item(key = "footerGap") { Spacer(Modifier.height(footerGap)) }
                item(key = "footer") { HomeFooter(data) }
            }
        }
    }

    picker?.let { req ->
        GroupPickerDialog(
            data, req.title, req.spaces, onDismiss = { picker = null },
            onFriend = if (req.offerNonGroup) ({ picker = null; friendPicker = true }) else null,
            onJustMe = if (req.offerNonGroup) ({ picker = null; onJustMe() }) else null,
        ) { id -> picker = null; req.then(id) }
    }
    if (friendPicker) {
        FriendPickerDialog(data, onDismiss = { friendPicker = false }) { name -> friendPicker = false; onFriendSplit(name) }
    }
    if (settlePicker) {
        val open = settleSpaces(data)
        SplitrSheet(
            onDismiss = { settlePicker = false },
            title = str(R.string.settle_which_group),
            subtitle = if (open.isEmpty()) null else str(R.string.settle_which_group_note),
            icon = Ic.Settle,
        ) {
            if (open.isEmpty()) {
                EmptyState(str(R.string.all_square_2), str(R.string.nothing_for_you_to_settle), Modifier.padding(vertical = 12.dp)) { ArtSquare(meFace(data)) }
            } else {
                ListPanel(open, inset = 70.dp) { g, _ ->
                    SheetOption(
                        title = data.titleOf(g),
                        leading = { GroupTile(data, g, 40) },
                        trailing = { GroupRowStatus(data.myNet(g.id), Alignment.End) },
                        inPanel = true,
                    ) { settlePicker = false; actions.settle(g.id) }
                }
            }
        }
    }
}

/** Groups and friends where you owe or are owed, biggest balance first. */
private fun settleSpaces(data: AppData) =
    (data.listedGroups + data.friends).filter { data.myNet(it.id) != 0L }.sortedByDescending { kotlin.math.abs(data.myNet(it.id)) }

/**
 * "Add Expense To": any group or friend, or a new 1:1 split, or a personal expense.
 * Opened from the centre "+" of the navigation bar.
 */
@Composable
fun AddExpenseChooser(data: AppData, actions: Actions, onFriendSplit: (String) -> Unit, onJustMe: () -> Unit, onDismiss: () -> Unit) {
    var friendPicker by rememberSaveable { mutableStateOf(false) }
    if (friendPicker) {
        FriendPickerDialog(data, onDismiss = onDismiss) { name -> onDismiss(); onFriendSplit(name) }
    } else {
        GroupPickerDialog(
            data, str(R.string.add_expense_to), data.pickable, onDismiss = onDismiss,
            onFriend = { friendPicker = true },
            onJustMe = { onDismiss(); onJustMe() },
        ) { id -> onDismiss(); actions.addExpense(id) }
    }
}

@Composable
private fun SectionHeader(title: String, tag: String, modifier: Modifier = Modifier) {
    // Same heading as every other section: bold title, a fine rule (the tag is dropped; the title says it)
    RuleHeading(title, modifier.padding(top = 24.dp, bottom = 12.dp))
}

/** A 1:1 friend: their avatar, name, and where you stand. */
@Composable
fun FriendRow(data: AppData, g: GroupEntity, onClick: () -> Unit) {
    val n = data.myNet(g.id)
    val friend = data.friendOf(g.id)
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Same 40dp face, gaps and amount block as a group row, so the two lists line up
        Avatar(friend?.name ?: "?", friend?.colorIndex ?: 1, size = 40.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(data.titleOf(g), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(str(R.string.just_two_of_you), style = T.meta, modifier = Modifier.padding(top = 2.dp), maxLines = 1)
        }
        Spacer(Modifier.width(12.dp))
        // The amount over its label, masked with the rest when balances are hidden
        GroupRowStatus(n, Alignment.End)
    }
}

/** "Just Me": personal spending this month. */
@Composable
fun PersonalRow(data: AppData, g: GroupEntity, onClick: () -> Unit) {
    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val month = data.expensesOf(g.id).filter { it.createdAt >= monthStart }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupAvatar(g, 40)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.just_me), style = T.bodyStrong)
            Text(
                if (month.isEmpty()) str(R.string.nothing_logged_this_month) else str(R.string.x_this_month, pluralStr(R.plurals.n_expenses, month.size)),
                style = T.meta, modifier = Modifier.padding(top = 2.dp), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        // The month and its total only when something was logged (v1.28): "December ₹0" repeated the line on the left
        if (month.isNotEmpty()) {
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                // Amount over its label, like the group rows above it
                MoneyText(month.sumOf { it.amount }, AmountStyle)
                Text(SimpleDateFormat("MMMM", Locale.getDefault()).format(Date(monthStart)), style = T.caption.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

/**
 * Home's top, edge to edge (v1.29, the canvas): one forest block from the top of the screen to its
 * edges. Your face, a greeting and the eye; the overall balance large (it counts up once, tap to
 * replay); where it's from; and the one person who matters most as a glass row with one button.
 * Only a soft honey glow in the corner. [bottom] leaves room for the quick links floating on its edge.
 */
@Composable
private fun BalanceHero(
    owed: Long, owe: Long, across: String?, top: TopDebt?, headline: Pair<String, String>?, bar: Boolean, bottom: Dp,
    profile: Profile, onProfile: () -> Unit, onTop: (TopDebt) -> Unit, modifier: Modifier = Modifier,
) {
    val net = owed - owe
    val count = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val still = rememberReduceMotion()
    fun replay() = scope.launch {
        if (still) { count.snapTo(net.toFloat()); return@launch }
        count.snapTo(0f)
        count.animateTo(net.toFloat(), tween(Dur.Count, Dur.Lead, EaseStandard))
    }
    // Counts up from zero the first time; after that, when the balance changes (an expense added,
    // a payment recorded), it rolls from the old figure to the new one instead of starting over.
    var lastNet by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(net) {
        val from = lastNet
        lastNet = net
        when {
            from == null -> replay()
            still || from == net -> count.snapTo(net.toFloat())
            else -> { count.snapTo(from.toFloat()); count.animateTo(net.toFloat(), tween(Dur.Reveal, Dur.Short, EaseStandard)) }
        }
    }
    val shown = if (count.isRunning) count.value.toLong() else net
    val square = owed == 0L && owe == 0L
    val greeting = remember {
        when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
            // Past midnight "Good evening" reads oddly and "Good morning" comes too early
            in 0..4 -> R.string.welcome_back_greeting
            in 5..11 -> R.string.good_morning
            in 12..16 -> R.string.good_afternoon
            else -> R.string.good_evening
        }
    }

    // On the paper (G1): no forest block; the label is the page's big teal title
    FlatHero(modifier, bottom = bottom) {
        Row(Modifier.statusBarsPadding().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onProfile)
                    .semantics { contentDescription = str(R.string.profile) },
                contentAlignment = Alignment.Center,
            ) {
                MyAvatar(profile.name, profile.colorIndex, profile.avatarSeed, 44.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(str(greeting), style = T.small.copy(color = C.Muted), maxLines = 1)
                // "Hi, Aarav" on one line, cut with an ellipsis if the name is long
                Text(
                    str(R.string.hi_x, profile.firstName), style = T.heading.copy(fontSize = 20.sp, color = C.Ink),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (headline != null) {
            // One group and nothing owed: words lead, where a balance would, and no ₹0
            Text(headline.first, style = T.bodyStrong.copy(color = C.Muted), modifier = Modifier.padding(top = 36.dp))
            Text(
                headline.second,
                style = T.display.copy(fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Normal, letterSpacing = (-1).sp, color = C.Ink),
                modifier = Modifier.padding(top = 2.dp).semantics { heading() },
            )
            return@FlatHero
        }
        val balance = across != null && !square
        Text(
            when { across == null -> str(R.string.what_are_you_splitting); square -> str(R.string.all_settled_up); net >= 0 -> str(R.string.overall_youre_owed); else -> str(R.string.overall_you_owe) },
            // Over a balance the words are small and grey and the figure leads (v1.32); without one they are the headline
            style = if (balance) T.bodyStrong.copy(color = C.Muted) else T.display.copy(
                fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp, color = C.Ink,
            ),
            modifier = Modifier.padding(top = if (balance) 36.dp else 28.dp).semantics { heading() },
        )
        val big = T.display.copy(fontSize = if (balance) 56.sp else 44.sp, letterSpacing = if (balance) (-2).sp else (-0.8).sp, color = C.Ink, fontWeight = FontWeight.Normal)
        // No ₹0 before there's anything to balance: the line under the welcome says what Splitr is (v1.30)
        if (across != null) FitMoneyText(
            kotlin.math.abs(shown), big,
            Modifier.padding(top = if (balance) 0.dp else 4.dp).clickable(onClickLabel = str(R.string.replay_animation)) { replay() },
        )
        // Under a balance, a thin bar shows how the net is made: what you're owed against what you owe
        if (balance) { if (bar) SplitBar(owed, owe, Modifier.padding(top = 16.dp)) }
        else Text(
            if (across == null) str(R.string.start_line) else str(R.string.no_one_owes_you_and_you_owe_no_one),
            style = T.body.copy(color = C.Muted), modifier = Modifier.padding(top = 6.dp),
        )
        // The one person who matters most right now, in words, with the thing to do about it
        if (top != null) HeroTopRow(top, onTop, Modifier.padding(top = 24.dp))
    }
}

/**
 * How the overall balance is made (v1.30): one thin bar in two parts, green for what you're owed and
 * red for what you owe, each as long as its share, with both amounts under it. One colour when only
 * one side has money. Read aloud as one line.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun SplitBar(owed: Long, owe: Long, modifier: Modifier = Modifier) {
    val owedText = str(R.string.owed_to_you)
    val oweText = str(R.string.you_owe)
    val spoken = listOfNotNull(
        owed.takeIf { it > 0 }?.let { "$owedText ${Money.format(it)}" },
        owe.takeIf { it > 0 }?.let { "$oweText ${Money.format(it)}" },
    ).joinToString(", ")
    Column(modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = spoken }) {
        Row(Modifier.fillMaxWidth().height(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (owed > 0) Box(Modifier.weight(owed.toFloat()).fillMaxHeight().clip(RoundedCornerShape(50)).background(C.MoneyIn))
            if (owe > 0) Box(Modifier.weight(owe.toFloat()).fillMaxHeight().clip(RoundedCornerShape(50)).background(C.EmberText))
        }
        // Side by side; with large text they stack so neither amount is cut
        FlowRow(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (owed > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(owedText, style = T.meta.copy(color = C.Muted))
                Spacer(Modifier.width(6.dp))
                MoneyText(owed, T.label.copy(color = C.MoneyIn, fontWeight = FontWeight.SemiBold))
            }
            if (owe > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(oweText, style = T.meta.copy(color = C.Muted))
                Spacer(Modifier.width(6.dp))
                MoneyText(owe, T.label.copy(color = C.EmberText, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

/** The top debt as a white row under the balance: "Suraj owes you ₹870.83", the group, and Remind or Pay. */
@Composable
private fun HeroTopRow(top: TopDebt, onTop: (TopDebt) -> Unit, modifier: Modifier = Modifier) {
    val large = LocalDensity.current.fontScale > 1.3f
    val amount = Money.format(top.amount)
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(C.Surface).padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(top.name, top.colorIndex, size = 40.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                // A very long name is shortened, never the amount after it
                val who = if (top.name.length > 18) top.name.take(14).trimEnd() + "…" else top.name
                Text(
                    if (top.owedToMe) str(R.string.x_owes_you_x, who, amount) else str(R.string.friend_you_owe_x_x, who, amount),
                    style = T.bodyStrong.copy(color = C.Ink), maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
                Text(top.group, style = T.meta.copy(color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!large) {
                Spacer(Modifier.width(10.dp))
                HeroTopAction(top, onTop)
            }
        }
        if (large) HeroTopAction(top, onTop, Modifier.padding(top = 12.dp))
    }
}

/** Remind (they owe you) or Pay now (you owe them). */
@Composable
private fun HeroTopAction(top: TopDebt, onTop: (TopDebt) -> Unit, modifier: Modifier = Modifier) =
    TonalButton(
        if (top.owedToMe) str(R.string.remind) else str(R.string.pay_now), { onTop(top) }, modifier,
        icon = if (top.owedToMe) Ic.Bell else Ic.Settle, compact = true,
    )

/** Expenses before Home's footer counts them: "2 expenses split" says little. */
private const val FOOTER_COUNT_FROM = 5

/** "October", or "October 2025" once that was another year. */
internal fun sinceMonth(first: Long, now: Long, locale: Locale = Locale.getDefault()): String {
    val year = { t: Long -> Calendar.getInstance().apply { timeInMillis = t }.get(Calendar.YEAR) }
    return SimpleDateFormat(if (year(first) == year(now)) "LLLL" else "LLLL yyyy", locale).format(Date(first))
}

/** Home's sign-off: the Splitr mark sealed in the middle, and the line. */
@Composable
private fun HomeFooter(data: AppData) {
    // Your own count once there's a little history (v1.32); before that, the plain line
    val split = remember(data) { data.expenses.filter { !data.isPersonal(it.groupId) } }
    val small = if (split.size < FOOTER_COUNT_FROM) str(R.string.footer_home_small)
    else pluralStr(R.plurals.footer_home_small_count, split.size, sinceMonth(split.minOf { it.createdAt }, System.currentTimeMillis()))
    PageFooter(
        lines = listOf(str(R.string.footer_home_1), str(R.string.footer_home_2)),
        small = small,
        pictureCount = 1,
    ) { clock ->
        app.splitr.ui.components.ArrowSLogo(Modifier.footerPop(clock, 0).size(40.dp), cornerFraction = 0.5f)
    }
}

/**
 * Who's waiting, without amounts (the balance card right under it has those): "4 people owe you ·
 * you owe Ravi". Null when nothing is waiting.
 */
private fun pendingLine(data: AppData): String? {
    val (inn, out) = data.pending()
    val parts = ArrayList<String>()
    when (inn.size) {
        0 -> {}
        1 -> parts += str(R.string.x_owes_you_short, inn[0].name)
        else -> parts += str(R.string.x_people_owe_you, inn.size)
    }
    when (out.size) {
        0 -> {}
        1 -> parts += str(R.string.you_owe_person, out[0].name)
        else -> parts += str(R.string.you_owe_x_people, out.size)
    }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")?.replaceFirstChar { it.uppercase() }
}

/**
 * First run (or no groups), canvas 31a: "What are you splitting?" as six starter tiles. Four open
 * New group with the type (icon, name hint, trip dates) already picked; One friend opens a 1:1 and
 * Just me the personal space. Then joining a friend's group by QR, and sample data as the quiet
 * last link.
 */
@Composable
private fun FirstSteps(actions: Actions, onFriend: () -> Unit, onJustMe: () -> Unit, onSample: () -> Unit, modifier: Modifier = Modifier) {
    val dark = app.splitr.ui.theme.ThemeState.dark
    fun preset(id: String, title: Int, line: Int): StartTile {
        val p = GroupPresets.of(id)
        return StartTile(
            str(title), str(line), app.splitr.ui.components.GroupPresetIcons.of(id),
            p?.let { Color(if (dark) it.nightBg else it.bg) } ?: C.EvergreenTint,
            p?.let { Color(if (dark) it.nightInk else it.ink) } ?: C.Evergreen,
        ) { actions.newGroup(id) }
    }
    val tiles = listOf(
        preset("road_trip", R.string.start_trip, R.string.start_trip_line),
        preset("flatmates", R.string.start_flat, R.string.start_flat_line),
        preset("coffee_chai", R.string.start_chai, R.string.start_chai_line),
        preset("foodie_gang", R.string.start_dinner, R.string.start_dinner_line),
        StartTile(str(R.string.start_friend), str(R.string.start_friend_line), Ic.Friend, C.Avatars[5].first, C.Avatars[5].second, onFriend),
        StartTile(str(R.string.just_me), str(R.string.start_just_me_line), Ic.Wallet, C.BrassTint, C.BrassText, onJustMe),
    )
    Column(modifier) {
        tiles.chunked(2).forEachIndexed { row, pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(top = if (row == 0) 0.dp else 10.dp).rise(160 + row * 50),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) { pair.forEach { StartTileCard(it, Modifier.weight(1f).fillMaxHeight()) } }
        }
        // A friend who already has a group shares its QR or file; joining lives one tap away
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).rise(320).clip(RoundedCornerShape(Radius.lg)).background(C.Surface)
                .border(1.dp, C.Line, RoundedCornerShape(Radius.lg)).pressable(onClick = actions::groupFileInfo)
                .semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
                Icon(Ic.QrIcon, null, tint = C.Ink, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(str(R.string.start_join_title), style = T.bodyStrong.copy(color = C.Ink))
                Text(str(R.string.start_join_line), style = T.meta.copy(color = C.Muted))
            }
            Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
        }
        // Lets someone new see the app full of life before adding anything of their own
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).rise(360).clip(RoundedCornerShape(Radius.lg))
                .clickable(role = Role.Button, onClick = onSample).padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Sparkle, null, tint = C.Evergreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.explore_with_sample_data),
                style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

private class StartTile(val title: String, val line: String, val icon: ImageVector, val tint: Color, val ink: Color, val onClick: () -> Unit)

/** One of the six: the type's own icon on its tint, the name, and a line of what goes in it. */
@Composable
private fun StartTileCard(t: StartTile, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(Radius.lg)).background(C.Surface).border(1.dp, C.Line, RoundedCornerShape(Radius.lg))
            .pressable(onClick = t.onClick)
            .semantics(mergeDescendants = true) { this[androidx.compose.ui.semantics.SemanticsProperties.Role] = Role.Button }
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(t.tint), contentAlignment = Alignment.Center) {
            Icon(t.icon, null, tint = t.ink, modifier = Modifier.size(20.dp))
        }
        Text(t.title, style = T.bodyStrong.copy(color = C.Ink), modifier = Modifier.padding(top = 10.dp))
        Text(t.line, style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun StartCard(icon: ImageVector, title: String, body: String, cta: String, primary: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.xl))
            .then(if (primary) Modifier.background(C.HeroGradient).halftone().border(1.dp, C.HeroBorder, RoundedCornerShape(Radius.xl)) else Modifier.background(C.Surface).border(1.dp, C.Line, RoundedCornerShape(Radius.xl)))
            .pressable(onClick).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(if (primary) C.InkGlass else C.EvergreenTint),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = if (primary) C.BrassOnInk else C.Evergreen, modifier = Modifier.size(24.dp)) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.heading.copy(color = if (primary) C.OnInk else C.Ink))
            Text(body, style = T.meta.copy(color = if (primary) C.OnInkMuted else C.Muted), modifier = Modifier.padding(top = 3.dp))
        }
        Spacer(Modifier.width(12.dp))
        Box(
            Modifier.clip(RoundedCornerShape(Radius.md)).background(if (primary) C.OnInk else C.BrandFill).padding(horizontal = 16.dp, vertical = 8.dp),
        ) { Text(cta, style = T.label.copy(color = if (primary) C.Night else C.OnBrand)) }
    }
}

/** A group's avatar: its preset's line icon in a circle of the preset's colour (night colours in dark mode). */
@Composable
fun GroupAvatar(preset: GroupPresets.Preset, size: Int = 46, modifier: Modifier = Modifier) {
    val dark = ThemeState.dark
    Box(
        // A soft tinted disc, like every icon in the clean style
        modifier.size(size.dp).clip(CircleShape).background(Color(if (dark) preset.nightBg else preset.bg))
            .semantics { contentDescription = preset.label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(GroupPresetIcons.of(preset.id), null, tint = Color(if (dark) preset.nightInk else preset.ink), modifier = Modifier.size((size * 0.46f).dp))
    }
}

@Composable
fun GroupAvatar(group: GroupEntity, size: Int = 46, modifier: Modifier = Modifier) {
    // Just Me is your own wallet, not a place: the wallet icon on the brand tint
    if (group.kind == app.splitr.data.GroupKind.PERSONAL) {
        Box(
            modifier.size(size.dp).clip(CircleShape).background(C.EvergreenTint).semantics { contentDescription = str(R.string.just_me) },
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Wallet, null, tint = C.Evergreen, modifier = Modifier.size((size * 0.46f).dp)) }
    } else GroupAvatar(GroupPresets.resolve(group.icon, group.name), size, modifier)
}

/** Every group type, as a grid of equal tiles under the four headings. */
@Composable
fun GroupTypePickerDialog(selected: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    SplitrSheet(onDismiss = onDismiss, title = stringResource(R.string.group_type), subtitle = stringResource(R.string.sets_the_groups_icon_and_colours), icon = Ic.Users) {
            Column {
                GroupPresets.types.forEachIndexed { ti, type ->
                    SheetSection(type.name, first = ti == 0)
                    type.presets.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max).padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { p ->
                                val on = p.id == selected
                                Column(
                                    Modifier.weight(1f).heightIn(min = PickerTileHeight).fillMaxHeight().clip(RoundedCornerShape(Radius.md))
                                        .background(if (on) C.EvergreenTint else C.Surface)
                                        .border(if (on) 1.5.dp else 1.dp, if (on) C.Evergreen else C.Line, RoundedCornerShape(Radius.md))
                                        .clickable(role = Role.RadioButton, onClickLabel = p.label) { onPick(p.id) }
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    GroupAvatar(p, 34)
                                    Spacer(Modifier.height(8.dp))
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text(
                                            p.label,
                                            style = T.caption.copy(lineHeight = 13.sp, color = C.Ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal),
                                            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
    }
}

@Composable
private fun GroupRow(data: AppData, g: GroupEntity, modifier: Modifier, onClick: () -> Unit) {
    val n = data.myNet(g.id)
    // With large text the amount moves under the name, so the name and count get the full width
    val large = LocalDensity.current.fontScale > 1.3f
    Row(
        modifier.fillMaxWidth().sharedGroup(g.id).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = if (large) Alignment.Top else Alignment.CenterVertically,
    ) {
        GroupAvatar(g, 40)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(data.titleOf(g), style = T.bodyStrong, maxLines = if (large) 2 else 1, overflow = TextOverflow.Ellipsis)
            // One line under the name (v1.32): what the group needs next, else how many people. Only a
            // finished trip keeps its honey tag; "3 payments to go" is plain grey text
            val next = groupNextTag(data, g)
            if (next != null && next.third == C.BrassTint) StatusTag(next, Modifier.padding(top = 3.dp))
            else Text(
                next?.first ?: pluralStr(R.plurals.n_people, data.membersOf(g.id).size),
                style = T.meta, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp),
            )
            if (large) GroupRowStatus(n, Alignment.Start, Modifier.padding(top = 8.dp), empty = data.expensesOf(g.id).isEmpty())
        }
        if (!large) {
            Spacer(Modifier.width(12.dp))
            GroupRowStatus(n, Alignment.End, empty = data.expensesOf(g.id).isEmpty())
        }
    }
}

/** The group's balance for you, with a small tinted label under it. */
@Composable
private fun GroupRowStatus(n: Long, align: Alignment.Horizontal, modifier: Modifier = Modifier, empty: Boolean = false) {
    val color = when { n > 0 -> C.MoneyIn; n < 0 -> C.EmberText; else -> C.Muted }
    Column(modifier, horizontalAlignment = align) {
        MoneyText(kotlin.math.abs(n), AmountStyle.copy(color = if (n == 0L) C.Muted else color))
        Text(
            // A space with nothing in it yet is new, not settled (v1.30)
            when { n > 0 -> str(R.string.owed_to_you_lower); n < 0 -> str(R.string.you_owe_lower); empty -> str(R.string.nothing_yet_lower); else -> str(R.string.settled_lower) },
            style = T.caption.copy(color = C.Muted, fontWeight = FontWeight.Normal), modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/** "Which group?": your groups and friends, plus (for adding) a 1:1 split or a personal expense. */
@Composable
fun GroupPickerDialog(
    data: AppData,
    title: String,
    spaces: List<GroupEntity>,
    onDismiss: () -> Unit,
    onFriend: (() -> Unit)? = null,
    onJustMe: (() -> Unit)? = null,
    onPick: (Long) -> Unit,
) {
    val adding = onFriend != null || onJustMe != null
    val groups = spaces.filter { it.kind != GroupKind.DIRECT }
    val friends = spaces.filter { it.kind == GroupKind.DIRECT }
    SplitrSheet(
        onDismiss = onDismiss,
        title = title,
        subtitle = if (adding) str(R.string.pick_where_this_expense_belongs) else str(R.string.only_spaces_with_open_balances),
        icon = if (adding) Ic.Plus else Ic.Settle,
    ) {
        if (adding) {
            // Quick starts: no group needed
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                onFriend?.let { QuickStartTile(Ic.Friend, str(R.string.split_one_to_one), str(R.string.n_1_on_1_no_group), Modifier.weight(1f), it) }
                onJustMe?.let { QuickStartTile(Ic.Wallet, str(R.string.just_me), str(R.string.private_to_you), Modifier.weight(1f), it) }
            }
        }
        if (groups.isNotEmpty()) {
            SheetSection(stringResource(R.string.groups), first = !adding)
            ListPanel(groups, inset = 72.dp) { g, _ ->
                SheetOption(
                    title = data.titleOf(g),
                    subtitle = pluralStr(R.plurals.n_people, data.membersOf(g.id).size),
                    leading = { GroupAvatar(g, 42) },
                    trailing = { BalanceNote(data.myNet(g.id)) },
                    inPanel = true,
                ) { onPick(g.id) }
            }
        }
        if (friends.isNotEmpty()) {
            SheetSection(stringResource(R.string.friends), first = !adding && groups.isEmpty())
            ListPanel(friends, inset = 72.dp) { g, _ ->
                val f = data.friendOf(g.id)
                SheetOption(
                    title = data.titleOf(g),
                    subtitle = stringResource(R.string.n_1_on_1),
                    leading = { Avatar(f?.name ?: "?", f?.colorIndex ?: 1, size = 42.dp) },
                    trailing = { BalanceNote(data.myNet(g.id)) },
                    inPanel = true,
                ) { onPick(g.id) }
            }
        }
        if (spaces.isEmpty() && adding) {
            Text(
                stringResource(R.string.no_groups_yet_start_with_a),
                style = T.meta, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 20.dp, start = 12.dp, end = 12.dp),
            )
        }
    }
}

/** Where you stand in a space, small and colour-coded, for picker rows. */
@Composable
private fun BalanceNote(n: Long) {
    // The same amount-over-label block as the group rows on Home and Groups (translated, and masked when hidden)
    GroupRowStatus(n, Alignment.End)
}

/** A large tappable tile for a quick start in the add sheet. */
@Composable
private fun QuickStartTile(icon: ImageVector, title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.softShadow(RoundedCornerShape(Radius.lg)).clip(RoundedCornerShape(Radius.lg)).background(C.Surface)
            .pressable(onClick).padding(16.dp),
    ) {
        IconBadge(icon, C.Evergreen, 40)
        Text(title, style = T.bodyStrong, modifier = Modifier.padding(top = 12.dp))
        Text(sub, style = T.meta, modifier = Modifier.padding(top = 2.dp))
    }
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun HomePreview() = SplitrTheme {
    HomeScreen(PreviewData.data, PreviewData.profile, previewActions(), onFriendSplit = {}, onJustMe = {}, onPersonal = {})
}

@SplitrPreviews
@Composable
private fun HomeEmptyPreview() = SplitrTheme {
    HomeScreen(PreviewData.empty, PreviewData.profile, previewActions(), onFriendSplit = {}, onJustMe = {}, onPersonal = {})
}

/** The biggest single payment you're part of, and which way it goes. */
private class TopDebt(val name: String, val colorIndex: Int, val amount: Long, val owedToMe: Boolean, val groupId: Long, val group: String, val from: Long, val to: Long)

/**
 * Across every group and friend: the largest payment owed to you when you're owed overall,
 * otherwise the largest you owe. Null when nothing involves you.
 */
private fun topDebt(data: AppData): TopDebt? {
    val (owed, owe) = data.myTotals()
    val wantOwed = owed - owe >= 0
    var best: TopDebt? = null
    for (g in data.pickable) {
        val me = data.me(g.id) ?: continue
        for (t in data.simplifiedDebts(g.id)) {
            val toMe = t.to == me.id
            if (!(toMe || t.from == me.id) || toMe != wantOwed) continue
            if (best != null && best.amount >= t.amount) continue
            val other = data.member(if (toMe) t.from else t.to) ?: continue
            best = TopDebt(other.name, other.colorIndex, t.amount, toMe, g.id, data.titleOf(g), t.from, t.to)
        }
    }
    return best
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeQuickActions(onSettle: (() -> Unit)?, onNew: () -> Unit, onFriend: () -> Unit, onJustMe: () -> Unit) {
    // Four plain discs in a row (quick links); two to a row with large text
    val largeText = LocalDensity.current.fontScale > 1.3f
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(top = Space.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Space.xs),
        maxItemsInEachRow = if (largeText) 2 else 4,
    ) {
        if (onSettle != null) QuickLink(Ic.Settle, str(R.string.settle_up), onSettle, Modifier.weight(1f))
        QuickLink(Ic.UsersPlus, str(R.string.new_group), onNew, Modifier.weight(1f))
        QuickLink(Ic.Split, str(R.string.split_one_to_one), onFriend, Modifier.weight(1f))
        // Just me in place of Scan to join (v1.27): joining is rarer and lives in Groups and the shortcut
        QuickLink(Ic.Wallet, str(R.string.just_me), onJustMe, Modifier.weight(1f))
    }
}

