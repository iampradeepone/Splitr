package app.splitr.ui.screens

import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.softEdges
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.EmptyState
import app.splitr.ui.components.CenteredEmpty
import app.splitr.ui.components.CenteredEmptyItem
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
import app.splitr.ui.components.PersonAvatar
import app.splitr.ui.components.spokenAs
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.graphics.vector.ImageVector
import app.splitr.ui.components.FlatHero
import app.splitr.ui.components.PaperIconButton
import app.splitr.ui.components.QuickLink
import app.splitr.ui.components.GlassIconButton
import app.splitr.ui.components.LightStatusIconsWhile
import app.splitr.ui.components.HeroStatusStrip
import app.splitr.ui.components.PageFooter
import app.splitr.ui.components.rememberFooterGap
import app.splitr.ui.components.footerPop
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import app.splitr.ui.components.RollingMoney
import app.splitr.ui.components.HintTone
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.mutableLongStateOf
import app.splitr.ui.components.TripDatesSheet
import app.splitr.ui.components.tripRange
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.BasicTextField
import app.splitr.ui.components.fadingHorizontalScroll
import app.splitr.ui.components.Dur

import app.splitr.ui.components.CardStat
import app.splitr.ui.components.rememberHaptics
import app.splitr.ui.components.sharedGroup
import app.splitr.ui.components.navBarSpace
import app.splitr.ui.components.HintCard
import app.splitr.ui.components.MemberStack
import androidx.compose.foundation.selection.selectable
import app.splitr.ui.components.SplitBar
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.inlineMoney
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.CleanHeader
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.softShadow
import app.splitr.ui.components.FitText
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import app.splitr.ui.components.wave
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import app.splitr.ui.components.SurfaceCard
import app.splitr.ui.components.InsetDivider
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import app.splitr.ui.PreviewOps
import app.splitr.str
import app.splitr.pluralStr
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Gutter
import app.splitr.ui.components.navBarBottom
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.ui.components.Notices
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.SplitrOps
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.mainCategory
import app.splitr.data.Currencies
import app.splitr.data.ExpenseEntity
import app.splitr.data.GROUP_NAME_MAX
import app.splitr.data.GroupEntity
import app.splitr.data.GroupKind
import app.splitr.data.cleanGroupName
import app.splitr.data.cleanPersonName
import app.splitr.data.GroupPresets
import app.splitr.data.MemberEntity
import app.splitr.data.Money
import app.splitr.data.SettlementEntity
import app.splitr.data.TripHints
import app.splitr.ui.components.GroupPresetIcons
import app.splitr.data.capFirst
import app.splitr.data.capWords
import app.splitr.data.friendlyDay
import app.splitr.data.plural
import app.splitr.data.sub
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.IconBadge
import app.splitr.ui.components.SheetSection
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.Chip
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.EaseStandard
import app.splitr.ui.components.EmptyNote
import app.splitr.ui.components.Field
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.Overline
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.pressable
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import app.splitr.util.Sharing
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH)

// ---------------------------------------------------------------- Groups tab

@Composable
fun GroupsScreen(
    data: AppData,
    actions: Actions,
    onFriendSplit: (String) -> Unit,
    onJustMe: () -> Unit,
    onUnhide: (Long) -> Unit,
    /** On tablets the group opens in the pane beside the list instead of a new page. */
    onOpenGroup: ((Long) -> Unit)? = null,
    selectedGroup: Long? = null,
) {
    val openGroup: (Long) -> Unit = onOpenGroup ?: { id -> actions.group(id) }
    val (owed, owe) = data.myTotals()
    var friendPicker by rememberSaveable { mutableStateOf(false) }
    var showHidden by rememberSaveable { mutableStateOf(false) }
    // Filter chips: 0 active, 1 settled, 2 hidden, 3 owed to you, 4 you owe
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val listed = data.listedGroups
    // A group with nothing in it yet is new, not settled: it stays under Active (v1.30)
    fun squaredUp(id: Long) = data.isSettled(id) && data.expensesOf(id).isNotEmpty()
    val open = listed.filter { !squaredUp(it.id) }
    val settledList = listed.filter { squaredUp(it.id) }
    val trips = listed.filter { GroupPresets.isTrip(it) }
    val nothing = data.groups.isEmpty()
    Column(Modifier.fillMaxSize().background(C.Porcelain)) {
        if (nothing) {
            Column(Modifier.weight(1f).fillMaxWidth()) {
                GroupsHero(data, actions, Modifier.padding(horizontal = 20.dp))
                // In the middle of the space below the header, above the tab bar
                CenteredEmpty(Modifier.weight(1f).padding(start = 20.dp, end = 20.dp, bottom = navBarSpace())) {
                    // Stacked group discs, a line, and three kinds to start from (v1.30, canvas board 18)
                    EmptyState(
                        str(R.string.empty_groups_title), str(R.string.empty_groups_body), Modifier.padding(vertical = 20.dp).rise(120),
                        starters = listOf(
                            presetStarter(str(R.string.starter_trip), "road_trip") { actions.newGroup("road_trip") },
                            presetStarter(str(R.string.starter_flat), "flatmates") { actions.newGroup("flatmates") },
                            presetStarter(str(R.string.starter_chai_run), "coffee_chai") { actions.newGroup("coffee_chai") },
                        ),
                        link = str(R.string.or_split_1_on_1_with), onLink = { friendPicker = true },
                    ) { ArtGroups() }
                }
            }
        } else {
            // Active, Settled and Hidden as chips (the canvas); Active holds 1:1 friends and Just me too
            val hidden = data.hiddenGroups
            val activeRows = open + data.friends.filter { !squaredUp(it.id) }
            val settledRows = settledList + data.friends.filter { squaredUp(it.id) }
            // A filter only once there's something to filter to: no "Settled 0" (v1.30)
            val showSettled = settledRows.isNotEmpty()
            // Who owes whom, once there are a few to sort through and some of each (from Home, v1.32)
            val owedRows = activeRows.filter { data.myNet(it.id) > 0 }
            val oweRows = activeRows.filter { data.myNet(it.id) < 0 }
            val showSides = activeRows.size >= 4 && owedRows.isNotEmpty() && oweRows.isNotEmpty()
            val tab = filter.let { if ((it == 1 && !showSettled) || (it == 2 && hidden.isEmpty()) || (it >= 3 && !showSides)) 0 else it }
            val list = rememberLazyListState()
            val footerGap = rememberFooterGap(list, "footerGap")
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(), state = list,
                contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = navBarSpace(28.dp)),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "hero") { GroupsHero(data, actions) }
                // Only hidden groups left: say so instead of "Active 0 · Hidden 1" (v1.30, board 20)
                val hiddenOnly = activeRows.isEmpty() && settledRows.isEmpty() && hidden.isNotEmpty() && data.personal == null
                if ((showSettled || showSides || hidden.isNotEmpty()) && !(hiddenOnly && tab == 0)) item(key = "filters") {
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(str(R.string.active), activeRows.size, tab == 0) { filter = 0 }
                        if (showSides) {
                            FilterChip(str(R.string.owed_to_you), owedRows.size, tab == 3) { filter = 3 }
                            FilterChip(str(R.string.you_owe), oweRows.size, tab == 4) { filter = 4 }
                        }
                        if (showSettled) FilterChip(str(R.string.settled), settledRows.size, tab == 1) { filter = 1 }
                        if (hidden.isNotEmpty()) FilterChip(str(R.string.hidden), hidden.size, tab == 2) { filter = 2 }
                    }
                }
                when (tab) {
                    0 -> {
                        if (hiddenOnly) item(key = "hiddenOnly") {
                            EmptyState(
                                str(R.string.nothing_active), pluralStr(R.plurals.n_groups_hidden_body, hidden.size), Modifier.padding(top = 20.dp),
                                link = pluralStr(R.plurals.show_hidden_groups, hidden.size), onLink = { filter = 2 },
                            ) { ArtHidden(GroupPresets.resolve(hidden.first().icon, hidden.first().name)) }
                        } else if (activeRows.isEmpty()) item(key = "allSettled") {
                            EmptyState(str(R.string.all_settled_up), str(R.string.every_group_is_settled_up), Modifier.padding(top = 20.dp)) {
                                ArtSquare(meFace(data))
                            }
                        }
                        itemsIndexed(activeRows, key = { _, g -> g.id }) { i, g ->
                            GroupCard(data, g.id, Modifier.rise(80 + i * 60), selected = g.id == selectedGroup) { openGroup(g.id) }
                        }
                        data.personal?.let { me -> item(key = "justMe") { JustMeCard(data, me) { openGroup(me.id) } } }
                        item(key = "friendLink") {
                            TextButton(onClick = { friendPicker = true }) {
                                Icon(Ic.Plus, null, tint = C.Evergreen, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.split_with_a_friend), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
                            }
                        }
                    }
                    1 -> {
                        if (settledRows.isEmpty()) item(key = "noneSettled") {
                            EmptyNote(stringResource(R.string.nothing_settled_yet), str(R.string.groups_move_here_once_everyone_is_square), Modifier.padding(top = 8.dp), icon = Ic.Settle)
                        }
                        itemsIndexed(settledRows, key = { _, g -> g.id }) { i, g ->
                            GroupCard(data, g.id, Modifier.rise(80 + i * 60), selected = g.id == selectedGroup) { openGroup(g.id) }
                        }
                    }
                    3, 4 -> itemsIndexed(if (tab == 3) owedRows else oweRows, key = { _, g -> g.id }) { i, g ->
                        GroupCard(data, g.id, Modifier.rise(80 + i * 60), selected = g.id == selectedGroup) { openGroup(g.id) }
                    }
                    else -> item(key = "hidden") {
                        ListPanel(hidden) { g, _ ->
                            Row(Modifier.fillMaxWidth().clickable { openGroup(g.id) }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                GroupTile(data, g, 40)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(data.titleOf(g), style = T.bodyStrong.copy(color = C.Graphite), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(if (data.isSettled(g.id)) str(R.string.settled_up) else str(R.string.has_open_balances), style = T.meta)
                                }
                                Box(
                                    Modifier.minimumInteractiveComponentSize().height(36.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, C.Line2, RoundedCornerShape(6.dp))
                                        .clickable(role = Role.Button, onClickLabel = str(R.string.unhide_x, data.titleOf(g))) { onUnhide(g.id) }.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Text(stringResource(R.string.unhide), style = T.label) }
                            }
                        }
                    }
                }
                // The sign-off (v1.29)
                item(key = "footerGap") { Spacer(Modifier.height(footerGap)) }
                item(key = "footer") { GroupsFooter(data) }
            }
        }
    }
    if (friendPicker) {
        FriendPickerDialog(data, onDismiss = { friendPicker = false }) { name -> friendPicker = false; onFriendSplit(name) }
    }
}

/**
 * Groups' top: the page title with its actions, then the one dark card: where you stand across all
 * your groups and how many still have balances.
 */
@Composable
private fun GroupsHero(data: AppData, actions: Actions, modifier: Modifier = Modifier) {
    val net = data.listedGroups.sumOf { data.myNet(it.id) } + data.friends.sumOf { data.myNet(it.id) }
    Column(modifier.fillMaxWidth()) {
        // "Groups" and search; where you stand in one line; then New group and Join a group (the canvas)
        CleanHeader(stringResource(R.string.groups)) {
            CircleIconButton(Ic.Search, str(R.string.search_groups), { actions.search() })
        }
        // Nothing added anywhere yet is new, not settled: no line then (v1.32)
        if (data.pickable.any { !isNewSpace(data, it.id) }) Row(
            Modifier.padding(top = 4.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                when { net > 0 -> str(R.string.overall_youre_owed); net < 0 -> str(R.string.overall_you_owe); else -> str(R.string.all_settled_up) },
                style = T.meta,
            )
            if (net != 0L) {
                Spacer(Modifier.width(6.dp))
                MoneyText(kotlin.math.abs(net), T.meta.copy(color = if (net > 0) C.MoneyIn else C.EmberText, fontWeight = FontWeight.SemiBold))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(stringResource(R.string.new_group), actions::newGroup, Modifier.weight(1f), icon = Ic.Plus)
            SecondaryButton(stringResource(R.string.join_a_group), actions::groupFileInfo, Modifier.weight(1f), icon = Ic.Import)
        }
    }
}

/**
 * Choose who to split with outside any group: people you already split with, a new name, or a contact.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FriendPickerDialog(data: AppData, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val pickContact = rememberContactPicker { name = it.trim().replace(Regex("\\s+"), " ").capWords() }
    val known = remember(data) {
        val direct = data.friends.mapNotNull { g -> data.rawMembersOf(g.id).firstOrNull { !it.isMe } }
        (direct + data.rawMembers.filter { !it.isMe }).distinctBy { it.name.lowercase() }.take(12)
    }
    val clean = name.trim().replace(Regex("\\s+"), " ").capWords()
    SplitrSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.split_with_a_friend),
        subtitle = stringResource(R.string.just_the_two_of_you),
        icon = Ic.Friend,
        footer = {
            PrimaryButton(
                if (clean.isBlank()) str(R.string.start_splitting) else str(R.string.continue_with_x, clean.substringBefore(" ")),
                { if (clean.isNotBlank()) onPick(clean) }, enabled = clean.isNotBlank(),
            )
        },
    ) {
        // People you already split with come first: one tap starts
        if (known.isNotEmpty()) {
            SheetSection(stringResource(R.string.people_you_split_with))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                known.forEach { m ->
                    Row(
                        Modifier.softShadow(RoundedCornerShape(Radius.sm)).clip(RoundedCornerShape(Radius.sm)).background(C.Surface)
                            .pressable({ onPick(m.name) }).padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(m.name, m.colorIndex, size = 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(m.name, style = T.label.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    }
                }
            }
            Text(stringResource(R.string.tap_a_name_to_start_right), style = T.meta, modifier = Modifier.padding(top = 8.dp))
            SheetSection(stringResource(R.string.someone_new))
        }
        // A new name and the contacts picker share one row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Field(stringResource(R.string.friends_name), name, { name = it }, Modifier.weight(1f), placeholder = str(R.string.e_g_kabir_mehta), capitalization = KeyboardCapitalization.Words)
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)).background(C.EvergreenTint)
                    .spokenAs(str(R.string.pick_from_contacts)).clickable(role = Role.Button, onClickLabel = str(R.string.pick_from_contacts), onClick = pickContact),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.UsersPlus, null, tint = C.Evergreen) }
        }
    }
}

/**
 * A group as a white card (the canvas): its tile, name and "Trip, 21 to 26 Nov" on the left, your
 * balance on the right; the members and one status tag under them.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GroupCard(data: AppData, groupId: Long, modifier: Modifier, selected: Boolean = false, onClick: () -> Unit) {
    val g = data.group(groupId) ?: return
    val members = data.membersOf(groupId)
    val expenses = data.expensesOf(groupId)
    val n = data.myNet(groupId)
    val direct = g.kind == GroupKind.DIRECT
    val color = when { n > 0 -> C.MoneyIn; n < 0 -> C.EmberText; else -> C.Muted }
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val sub = when {
        direct -> str(R.string.n_1_on_1_split)
        else -> listOfNotNull(
            GroupPresets.labelOf(g),
            (g.tripStart.takeIf { it > 0L }?.let { tripRange(it, g.tripEnd) } ?: spanOf(expenses, GroupPresets.isTrip(g))) ?: str(R.string.since_x, SimpleDateFormat("d MMM", locale).format(Date(g.createdAt))),
        ).joinToString(", ")
    }
    val settled = data.isSettled(groupId)
    val left = if (settled) 0 else data.simplifiedDebts(groupId).size
    Column(
        modifier.fillMaxWidth().sharedGroup(groupId).clip(RoundedCornerShape(8.dp)).background(C.Surface)
            // The group open in the side pane gets a forest outline
            .then(if (selected) Modifier.border(1.5.dp, C.Forest, RoundedCornerShape(8.dp)) else Modifier)
            .clickable(role = Role.Button, onClick = onClick).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GroupTile(data, g, 44)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(data.titleOf(g), style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(sub, style = T.small.copy(color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (n != 0L) MoneyText(kotlin.math.abs(n), T.amountRow.copy(color = color))
                Text(
                    when {
                        n > 0 -> str(R.string.owed_to_you_lower); n < 0 -> str(R.string.you_owe_lower)
                        data.expensesOf(g.id).isEmpty() -> str(R.string.nothing_yet_lower)
                        else -> str(R.string.settled_lower)
                    },
                    style = T.small.copy(color = C.Muted),
                )
            }
        }
        // Faces, then one tag: the trip's over (honey), payments still to go (coral), or settled (mint)
        if (!direct || left > 0) FlowRow(
            Modifier.padding(top = 12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(Space.xs),
        ) {
            if (!direct) MemberStack(members, size = 26.dp) else Spacer(Modifier.width(1.dp))
            val tag = groupNextTag(data, g) ?: if (expenses.isNotEmpty()) Triple(str(R.string.settled_up), C.MoneyIn, C.MoneyInTint) else null
            if (tag != null) StatusTag(tag, Modifier.align(Alignment.CenterVertically))
        }
    }
}

/**
 * What a group needs next, as a tag's words and colours: the trip's over (honey) or payments still
 * to go (stone: routine, not an error). Null when nothing is waiting. Home and the Groups tab show the same tag.
 */
@Composable
internal fun groupNextTag(data: AppData, g: GroupEntity): Triple<String, Color, Color>? {
    val settled = data.isSettled(g.id)
    if (settled) return null
    val left = data.simplifiedDebts(g.id).size
    val tripEnded = GroupPresets.isTrip(g) && TripHints.tripOver(data.expensesOf(g.id), System.currentTimeMillis(), g.tripEnd)
    // Square yourself while others still owe each other: nothing for you to settle (v1.32)
    val notMine = data.me(g.id) != null && data.myNet(g.id) == 0L
    return when {
        notMine && left > 0 -> Triple(pluralStr(R.plurals.n_payments_left_not_yours, left), C.Graphite, C.Stone)
        tripEnded -> Triple(str(R.string.trip_ended_settle_up), C.BrassText, C.BrassTint)
        left > 0 -> Triple(pluralStr(R.plurals.n_payments_to_go, left), C.Graphite, C.Stone)
        else -> null
    }
}

/** A small tinted tag: the words in [tag]'s ink on its tint. */
@Composable
internal fun StatusTag(tag: Triple<String, Color, Color>, modifier: Modifier = Modifier) {
    val (label, fg, bg) = tag
    Text(
        label, style = T.caption.copy(color = fg, fontWeight = FontWeight.SemiBold), maxLines = 1,
        modifier = modifier.clip(RoundedCornerShape(Radius.xs)).background(bg).padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** Just me as a card: the forest wallet tile, this month's spend, and the budget bar when there's one. */
@Composable
private fun JustMeCard(data: AppData, g: GroupEntity, onClick: () -> Unit) {
    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val spend = data.expensesOf(g.id).filter { it.createdAt >= monthStart }.sumOf { it.amount }
    val budget = g.budget
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GroupTile(data, g, 44)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(str(R.string.just_me), style = T.bodyStrong)
            if (budget != null && budget > 0) {
                val f = (spend.toFloat() / budget).coerceIn(0f, 1f)
                Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Stone)) {
                    Box(Modifier.fillMaxWidth(f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(if (spend > budget) C.Ember else C.Forest))
                }
            } else Text(str(R.string.this_month).replaceFirstChar { it.uppercase() }, style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            MoneyText(spend, T.amountRow)
            if (budget != null && budget > 0) Text(str(R.string.of_x, Money.format(budget)).trim(), style = T.small.copy(color = C.Muted))
        }
    }
}

/** A group's tile: the type's soft colour disc, as on Home; Just me in forest; a friend's face for 1:1. */
@Composable
fun GroupTile(data: AppData, g: GroupEntity, size: Int) {
    when (g.kind) {
        GroupKind.DIRECT -> data.friendOf(g.id).let { f -> Avatar(f?.name ?: "?", f?.colorIndex ?: 1, size = size.dp) }
        GroupKind.PERSONAL -> Box(
            Modifier.size(size.dp).clip(CircleShape).background(C.Night).semantics { contentDescription = str(R.string.just_me) },
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Wallet, null, tint = C.OnInk, modifier = Modifier.size((size * 0.45f).dp)) }
        else -> GroupAvatar(GroupPresets.resolve(g.icon, g.name), size)
    }
}

/** A filter chip with its count, evergreen when chosen. */
@Composable
private fun FilterChip(label: String, count: Int, on: Boolean, onClick: () -> Unit) {
    // "Active 4": forest when chosen, stone otherwise (the canvas)
    val haptics = rememberHaptics()
    Row(
        Modifier.height(36.dp).clip(RoundedCornerShape(8.dp)).background(if (on) C.ChipOn else C.Stone)
            .selectable(selected = on, role = Role.Tab) { if (!on) haptics.tick(); onClick() }.padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$label $count", style = T.label.copy(color = if (on) C.OnChip else C.Ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium))
    }
}

// ---------------------------------------------------------------- Group menu pieces

/** One option in the group sheet. */
private class MenuEntry(val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String, val note: String? = null, val onClick: () -> Unit)

/** Four big tiles at the top of the group sheet. */
@Composable
private fun QuickActions(entries: List<MenuEntry>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        entries.forEach { e ->
            Column(
                Modifier.weight(1f).softShadow(RoundedCornerShape(Radius.lg)).clip(RoundedCornerShape(Radius.lg)).background(C.Surface)
                    .pressable(e.onClick).padding(top = 16.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
                    Icon(e.icon, null, tint = C.Evergreen, modifier = Modifier.size(19.dp))
                }
                Text(e.label, style = T.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = Space.xs, start = Space.xxs, end = Space.xxs))
            }
        }
    }
}

/**
 * A section of the group sheet: rows in one panel, shortest label first (ties keep their order).
 * [trailing] rows (Delete) always come last and are drawn in ember.
 */
@Composable
private fun ActionList(entries: List<MenuEntry>, sort: Boolean = true, trailing: List<MenuEntry> = emptyList()) {
    val rows = (if (sort) entries.sortedBy { it.label.length } else entries).map { it to false } + trailing.map { it to true }
    ListPanel(rows, inset = 66.dp) { (e, danger), _ ->
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = e.onClick).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(e.icon, if (danger) C.Ember else C.Evergreen, 36)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(e.label, style = T.bodyStrong.copy(color = if (danger) C.EmberText else C.Ink))
                if (e.note != null) Text(e.note, style = T.meta, modifier = Modifier.padding(top = 1.dp))
            }
            if (!danger) Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * Group hero. The scene follows the group's type (the coast for a beach trip, peaks for a trek,
 * a town at dusk for a flat, lights for a night out), and the three numbers sit on it without a box.
 */
@Composable
private fun GroupHero(
    data: AppData,
    group: GroupEntity,
    members: List<MemberEntity>,
    friend: MemberEntity?,
    direct: Boolean,
    personal: Boolean,
    expenses: List<ExpenseEntity>,
    net: Long,
    modifier: Modifier,
    onBack: () -> Unit,
    onMore: () -> Unit,
    onSearch: () -> Unit,
    onInsights: (() -> Unit)? = null,
    onChangeType: () -> Unit,
    onRename: () -> Unit,
    onMembers: () -> Unit,
    onBudget: () -> Unit = {},
    onSettle: (() -> Unit)? = null,
    remindLabel: String? = null,
    onRemind: () -> Unit = {},
    bottom: Dp = 24.dp,
) {
    val title = data.titleOf(group)
    val preset = GroupPresets.resolve(group.icon, group.name)
    val editable = !direct && !personal
    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val monthSpend = expenses.filter { it.createdAt >= monthStart }.sumOf { it.amount }
    val stats: List<Triple<String, String, Color>> = if (personal) listOf(
        Triple(str(R.string.spent_in_x, SimpleDateFormat("MMMM", Locale.getDefault()).format(Date(monthStart))), Money.format(monthSpend), C.OnInk),
        Triple(str(R.string.all_time), Money.format(expenses.sumOf { it.amount }), C.OnInk),
        Triple(str(R.string.expenses), "${expenses.size}", C.OnInk),
    ) else listOf(
        Triple(if (direct) str(R.string.total_spent_2) else str(R.string.spent_together), Money.format(expenses.sumOf { it.amount }), C.OnInk),
        Triple(str(R.string.your_share), Money.format(data.myShareOf(group.id)), C.OnInk),
        Triple(
            when {
                net == 0L -> str(R.string.balance)
                net > 0 && direct -> str(R.string.x_owes, friend?.name ?: str(R.string.friend))
                net > 0 -> str(R.string.youre_owed)
                else -> str(R.string.you_owe_2)
            },
            // With nothing added yet there's nothing to be settled about (v1.30)
            if (net == 0L) (if (expenses.isEmpty()) str(R.string.nothing_spent_yet) else str(R.string.settled)) else Money.format(kotlin.math.abs(net)),
            C.OnInk,
        ),
    )

    // The figure that matters goes large on the dark card; the other two sit under it
    val main = if (personal) stats[0] else stats[2]
    val rest = stats.filter { it !== main }
    // On the paper (G1): back, search and ⋯ as white circles, the name as a big teal title
    FlatHero(modifier.sharedGroup(group.id), bottom = bottom) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            PaperIconButton(Ic.Back, str(R.string.back), onBack)
            Spacer(Modifier.weight(1f))
            // Insights opens its own page, so it sits with search and the menu, not with the tabs (v1.30)
            if (onInsights != null) {
                PaperIconButton(Ic.Chart, str(R.string.insights), onInsights)
                Spacer(Modifier.width(Space.xs))
            }
            PaperIconButton(Ic.Search, str(R.string.search_expenses), onSearch)
            Spacer(Modifier.width(Space.xs))
            PaperIconButton(Ic.Dots, str(R.string.more_options), onMore)
        }
        Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.Bottom) {
            Column(
                Modifier.weight(1f)
                    .then(if (editable) Modifier.clip(RoundedCornerShape(Radius.sm)).clickable(onClickLabel = str(R.string.rename_group), onClick = onRename) else Modifier)
                    .semantics(mergeDescendants = true) { heading() },
            ) {
                Text(
                    title, style = T.display.copy(fontSize = when { title.length > 28 -> 22.sp; title.length > 22 -> 26.sp; else -> 32.sp }, lineHeight = when { title.length > 28 -> 28.sp; title.length > 22 -> 32.sp; else -> 38.sp }, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp, color = C.Ink),
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    when {
                        direct -> str(R.string.n_1_on_1_split)
                        personal -> str(R.string.personal_space)
                        else -> listOfNotNull(pluralStr(R.plurals.n_people, members.size), group.tripStart.takeIf { it > 0L }?.let { tripRange(it, group.tripEnd) } ?: spanOf(expenses, GroupPresets.isTrip(group))).joinToString(", ")
                    },
                    style = T.meta.copy(color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp),
                )
            }
            // Who's in it, beside the name (v1.32); the faces open Members, the type is changed from ⋯
            if (friend != null) {
                Spacer(Modifier.width(12.dp))
                Avatar(friend.name, friend.colorIndex, size = 44.dp)
            } else if (editable) {
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClickLabel = str(R.string.manage_members), onClick = onMembers)
                        .semantics(mergeDescendants = true) { contentDescription = pluralStr(R.plurals.n_members, members.size) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MemberStack(members, size = 30.dp, ring = C.Porcelain, countColor = C.Muted)
                }
            }
        }
        Column(Modifier.padding(top = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(main.first, style = T.body.copy(color = C.Muted, fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                // Just me: a small tag that says where this lives
                if (personal) Row(
                    Modifier.padding(start = 12.dp).clip(RoundedCornerShape(4.dp)).background(C.Surface).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Lock, null, tint = C.Muted, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(str(R.string.only_on_this_phone), style = T.caption.copy(color = C.Muted, fontWeight = FontWeight.Bold))
                }
            }
            val mainColor = C.Ink
            // The balance rolls to its new value after an expense or payment; Just me's month spend too
            val mainStyle = T.display.copy(fontSize = 38.sp, color = mainColor, fontWeight = FontWeight.Normal)
            // Beside it, small, what the group has spent (v1.32); under it with large text
            val spent = expenses.sumOf { it.amount }.takeIf { it > 0L && !personal }
                ?.let { str(if (net == 0L) R.string.x_spent else R.string.of_x_spent, Money.format(it)) }
            val spentStyle = T.meta.copy(color = C.Muted, fontFeatureSettings = "tnum")
            val large = LocalDensity.current.fontScale > 1.3f
            Row(Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f).alignByBaseline()) {
                    when {
                        personal -> RollingMoney(monthSpend, mainStyle)
                        net != 0L -> RollingMoney(kotlin.math.abs(net), mainStyle)
                        else -> FitMoneyString(main.second, mainStyle)
                    }
                }
                if (spent != null && !large) Text(spent, style = spentStyle, maxLines = 1, modifier = Modifier.padding(start = 12.dp).alignByBaseline())
            }
            if (spent != null && large) Text(spent, style = spentStyle, modifier = Modifier.padding(top = 4.dp))
            // The stats as equal columns; no rule above them (it broke up against the dots)
            // No expenses yet: no row of zeros under the zero
            // Groups: one quiet line under the figure (the canvas); Just me keeps its month and all-time stats
            // Just me with a budget: a honey bar, what's left and the days to go (the canvas)
            val budget = group.budget
            if (personal && budget != null && budget > 0) {
                val used = (monthSpend.toFloat() / budget).coerceIn(0f, 1f)
                Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(C.Stone)) {
                    Box(Modifier.fillMaxWidth(used).height(8.dp).clip(RoundedCornerShape(4.dp)).background(if (monthSpend > budget) C.EmberText else C.Brass))
                }
                val daysLeft = remember(monthStart) {
                    val c = Calendar.getInstance()
                    c.getActualMaximum(Calendar.DAY_OF_MONTH) - c.get(Calendar.DAY_OF_MONTH)
                }
                Row(Modifier.padding(top = 8.dp).fillMaxWidth()) {
                    Text(
                        if (monthSpend > budget) str(R.string.over_budget_by_x, Money.format(monthSpend - budget)) else str(R.string.x_left_of_x, Money.format(budget - monthSpend), Money.format(budget)),
                        style = T.small.copy(color = C.Muted, fontFeatureSettings = "tnum"), modifier = Modifier.weight(1f),
                    )
                    Text(pluralStr(R.plurals.n_days_to_go, daysLeft), style = T.small.copy(color = C.Muted))
                }
            }
            if (personal && group.budget == null) {
                // No budget yet: offered right here rather than as a separate tool
                Box(Modifier.padding(top = 16.dp).fillMaxWidth().height(1.dp).background(C.Line))
                Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(str(R.string.no_budget_yet), style = T.meta.copy(color = C.Muted))
                        Text(str(R.string.set_one_to_see_whats_left), style = T.small.copy(color = C.Ink), modifier = Modifier.padding(top = 2.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    TonalButton(str(R.string.set_budget), onBudget, compact = true)
                }
            } else if (direct) {
                val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
                val since = remember(group.createdAt, locale) {
                    SimpleDateFormat("EEE, d MMM", locale).format(Date(group.createdAt))
                }
                Text(str(R.string.since_x, since), style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(top = 12.dp))
            }
            // Settle up, and Remind beside it when people owe you. Pale green: Add expense is the page's main button
            if (onSettle != null) Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TonalButton(str(R.string.settle_up), onSettle, Modifier.weight(1f))
                if (remindLabel != null) Row(
                    Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.field)).background(C.Surface)
                        .border(1.dp, C.Line2, RoundedCornerShape(Radius.field)).pressable(onClick = onRemind).padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(remindLabel, style = T.labelLarge.copy(color = C.Ink, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/**
 * The Groups tab's sign-off: one Groups mark in the seal, "Every trip, flat and chai run.", and
 * how much you've shared with how many people, counting up as it plays in.
 */
@Composable
private fun GroupsFooter(data: AppData) {
    val total = remember(data) { data.expenses.filter { !data.isPersonal(it.groupId) }.sumOf { it.amount } }
    val people = remember(data) {
        data.members.filter { !it.isMe && !data.isPersonal(it.groupId) }.map { it.name.trim().lowercase() }.toSet().size
    }
    val lines = listOf(str(R.string.footer_groups_1), str(R.string.footer_groups_2))
    val resources = LocalContext.current.resources
    fun line(amount: Long) =
        if (total <= 0L || people == 0) resources.getString(R.string.footer_groups_small_empty)
        else resources.getQuantityString(R.plurals.footer_groups_small, people, Money.format(amount), people)
    PageFooter(
        lines = lines, small = line(total), pictureCount = 1,
        // The amount counts up with the small print
        smallFor = { clock -> line((total * clock.at(0, 1500)).toLong()) },
    ) { clock ->
        // One mark for the page, like Home's logo, Insights' bars and Profile's lock
        Box(
            Modifier.footerPop(clock, 0).size(38.dp).clip(RoundedCornerShape(8.dp)).background(C.Night),
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Users, null, tint = C.OnInk, modifier = Modifier.size(20.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewGroupScreen(
    onBack: () -> Unit,
    /** A kind already picked, e.g. from the empty Groups tab's Trip / Flat / Chai run chips. */
    initialKind: String? = null,
    onCreate: (name: String, icon: String, others: List<String>, tripStart: Long, tripEnd: Long) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val startKind = initialKind?.takeIf { GroupPresets.of(it) != null }
    var icon by rememberSaveable { mutableStateOf(startKind ?: GroupPresets.DEFAULT) }
    var iconTouched by rememberSaveable { mutableStateOf(startKind != null) }
    var autoIcon by rememberSaveable { mutableStateOf(false) }
    var pickingType by rememberSaveable { mutableStateOf(false) }
    var newMember by rememberSaveable { mutableStateOf("") }
    // Trip dates, for trips only (the canvas): the wrap-up then knows when it ends
    var tripStart by rememberSaveable { mutableLongStateOf(0L) }
    var tripEnd by rememberSaveable { mutableLongStateOf(0L) }
    var pickingDates by rememberSaveable { mutableStateOf(false) }
    val isTripType = GroupPresets.of(icon)?.type == GroupPresets.TRIPS
    val members = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { mutableStateListOf<String>().apply { addAll(it) } },
        ),
    ) { mutableStateListOf<String>() }

    fun addMember() {
        val n = newMember.trim().capWords()
        if (n.isNotEmpty() && members.none { it.equals(n, ignoreCase = true) }) members.add(n)
        newMember = ""
    }
    val pickContact = rememberContactPicker { picked ->
        val clean = picked.trim().replace(Regex("\\s+"), " ").capWords()
        if (clean.isNotEmpty() && members.none { it.equals(clean, ignoreCase = true) }) members.add(clean)
    }

    Column(Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding().imePadding()) {
        Column(Modifier.weight(1f).softVerticalScroll().padding(start = 20.dp, end = 20.dp, top = Space.xs, bottom = 16.dp)) {
            TopBar(stringResource(R.string.new_group), leading = Ic.Close, leadingLabel = str(R.string.close), onLeading = onBack)
            // The name in the same white field as everywhere else (v1.30), edge turning teal while typing
            Field(
                stringResource(R.string.group_name), name,
                { input ->
                    val v = input.take(GROUP_NAME_MAX)
                    name = v
                    if (!iconTouched) GroupPresets.suggest(v)?.let { icon = it; autoIcon = true }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp).rise(),
                placeholder = str(R.string.e_g_goa_trip_flat_302),
                trailingLabel = if (name.length > GROUP_NAME_MAX - 8) "${name.length}/$GROUP_NAME_MAX" else null,
                capitalization = KeyboardCapitalization.Sentences,
            )

            // What kind: six tiles, the chosen one in forest; Other opens the full list
            Text(stringResource(R.string.what_kind_of_group), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 28.dp, bottom = 12.dp))
            val tiles = listOf(
                "road_trip" to str(R.string.type_trip), "flatmates" to str(R.string.type_home), "couple" to str(R.string.type_couple),
                "weekend_party" to str(R.string.type_friends), "office_team" to str(R.string.type_office),
            )
            val inTiles = tiles.any { it.first == icon }
            Column(Modifier.rise(60), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val withMore: List<Pair<String?, String>> = tiles + (null to str(R.string.type_other))
                withMore.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { (id, label) ->
                            val on = if (id == null) !inTiles else id == icon
                            val shown = if (id == null && !inTiles) GroupPresets.of(icon) else id?.let { GroupPresets.of(it) }
                            TypeTile(
                                preset = shown, label = if (id == null && !inTiles) shown?.label ?: label else label, on = on,
                                modifier = Modifier.weight(1f),
                            ) {
                                if (id == null) pickingType = true else { icon = id; iconTouched = true; autoIcon = false }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(isTripType, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                TripDatesRow(tripStart, tripEnd, Modifier.padding(top = 16.dp)) { pickingDates = true }
            }

            // Who's in: faces in a white panel, a dashed Add at the end (the canvas)
            Row(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.whos_in), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                Text(pluralStr(R.plurals.n_people, members.size + 1), style = T.small.copy(color = C.Muted))
            }
            var adding by rememberSaveable { mutableStateOf(false) }
            FlowRow(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PersonFace(str(R.string.you), 0, str(R.string.me), null)
                members.forEachIndexed { i, m -> PersonFace(m, i + 1, null) { members.remove(m) } }
                Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(C.Porcelain)
                            .drawBehind {
                                drawCircle(
                                    C.Line2, radius = size.minDimension / 2 - 1.dp.toPx(),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                                )
                            }
                            .spokenAs(str(R.string.add_a_person)).clickable(role = Role.Button, onClickLabel = str(R.string.add_a_person)) { adding = true },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Ic.Plus, null, tint = C.Ink, modifier = Modifier.size(18.dp)) }
                    Text(str(R.string.add), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 6.dp))
                }
            }
            AnimatedVisibility(adding || newMember.isNotBlank(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Field(stringResource(R.string.add_a_name), newMember, { newMember = it }, Modifier.weight(1f), placeholder = str(R.string.full_name), capitalization = KeyboardCapitalization.Words)
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)).background(if (newMember.isBlank()) C.EvergreenTint else C.BrandFill)
                            .spokenAs(if (newMember.isBlank()) str(R.string.pick_from_contacts) else str(R.string.add_member))
                            .clickable(role = Role.Button, onClickLabel = if (newMember.isBlank()) str(R.string.pick_from_contacts) else str(R.string.add_member)) {
                                if (newMember.isBlank()) pickContact() else addMember()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Empty field: pick from contacts; once typing: add
                        Icon(if (newMember.isBlank()) Ic.UsersPlus else Ic.Plus, null, tint = if (newMember.isBlank()) C.Evergreen else C.OnBrand)
                    }
                }
            }
            Text(stringResource(R.string.they_dont_need_the_app_add_later), style = T.meta, modifier = Modifier.padding(top = 10.dp))
        }
        // One create per screen: a double tap used to make the group twice
        var submitted by remember { mutableStateOf(false) }
        Box(Modifier.padding(20.dp)) {
            PrimaryButton(
                if (name.isBlank()) stringResource(R.string.create_group) else str(R.string.create_x, name.trim().capWords()),
                onClick = {
                    if (submitted) return@PrimaryButton
                    submitted = true
                    addMember()
                    onCreate(name.trim().capWords(), icon, members.toList(), if (isTripType) tripStart else 0L, if (isTripType) tripEnd else 0L)
                },
                enabled = name.isNotBlank() && (members.isNotEmpty() || newMember.isNotBlank()),
            )
        }
    }
    NewGroupTypePicker(pickingType, icon, onDismiss = { pickingType = false }) { id ->
        icon = id; iconTouched = true; autoIcon = false; pickingType = false
    }
    if (pickingDates) TripDatesSheet(tripStart, tripEnd, onDismiss = { pickingDates = false }) { s, e -> tripStart = s; tripEnd = e; pickingDates = false }
}

/** "12 to 18 Jan · Trip dates, so wrap-up knows when it ends", or a prompt to add them. */
@Composable
private fun TripDatesRow(start: Long, end: Long, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = Space.md, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
            Icon(Ic.Calendar, null, tint = C.Ink, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(if (start > 0L) tripRange(start, end) else str(R.string.add_trip_dates), style = T.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium))
            Text(str(R.string.trip_dates_note), style = T.small.copy(fontSize = 12.sp, color = C.Muted))
        }
        Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
    }
}

/** One kind of group as a tile (the canvas): ink with light text when chosen, white with a hairline otherwise. */
@Composable
private fun TypeTile(preset: GroupPresets.Preset?, label: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val fg = if (on) C.OnChip else C.Ink
    Column(
        modifier.height(84.dp).clip(shape).background(if (on) C.ChipOn else C.Surface)
            .then(if (on) Modifier else Modifier.border(1.dp, C.Line2, shape))
            .selectable(selected = on, role = Role.RadioButton, onClick = onClick).padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icon(if (preset != null) GroupPresetIcons.of(preset.id) else Ic.Dots, null, tint = fg, modifier = Modifier.size(22.dp))
        Text(label, style = T.small.copy(color = fg, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
    }
}

/** A face with the name under it; removable people get a small cross on the corner. */
@Composable
private fun PersonFace(name: String, color: Int, label: String?, onRemove: (() -> Unit)?) {
    Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            if (label != null) PersonAvatar(name, color, true, size = 44.dp) else Avatar(name, color, size = 44.dp)
            if (onRemove != null) Box(
                Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp).size(24.dp).clip(CircleShape)
                    .spokenAs(str(R.string.remove_x_2, name)).clickable(role = Role.Button, onClickLabel = str(R.string.remove_x_2, name), onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
                    Icon(Ic.Close, null, tint = C.Ink, modifier = Modifier.size(10.dp))
                }
            }
        }
        Text(name, style = T.small, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun NewGroupTypePicker(show: Boolean, selected: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    if (show) GroupTypePickerDialog(selected, onDismiss, onPick)
}

@Composable
private fun MemberChip(name: String, color: Int, removable: Boolean, label: String? = null, onRemove: () -> Unit) {
    Row(
        Modifier.softShadow(RoundedCornerShape(Radius.md)).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
            .padding(start = 4.dp, end = if (removable) 0.dp else 12.dp, top = if (removable) 0.dp else 4.dp, bottom = if (removable) 0.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (label != null) PersonAvatar(name, color, true, size = 28.dp) else Avatar(name, color, size = 28.dp)
        Spacer(Modifier.width(8.dp))
        Text(name, style = T.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 180.dp))
        if (removable) {
            // 48dp touch target: chips sit 8dp apart, so Compose can't widen a smaller one on its own
            Box(Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.remove_x_2, name)) { onRemove() }, contentAlignment = Alignment.Center) {
                Icon(Ic.Close, str(R.string.remove_x_2, name), tint = C.Muted, modifier = Modifier.size(14.dp))
            }
        }
    }
}

// ---------------------------------------------------------------- Group detail

private sealed class TimelineEntry(val createdAt: Long, val key: String) {
    class Expense(val e: ExpenseEntity) : TimelineEntry(e.createdAt, "expense-${e.id}")
    class Settlement(val s: SettlementEntity) : TimelineEntry(s.createdAt, "settlement-${s.id}")
}

private class TimelineDay(
    val start: Long,
    val label: String,
    val spend: Long,
    val entries: List<TimelineEntry>,
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun GroupScreen(
    data: AppData, groupId: Long, actions: Actions, vm: SplitrOps, profile: app.splitr.data.Profile? = null,
    /** In the tablet's right pane: closes the pane instead of going back a page. */
    onClose: (() -> Unit)? = null,
) {
    val leave: () -> Unit = onClose ?: { actions.back() }
    val context = LocalContext.current
    var managingRepeats by rememberSaveable { mutableStateOf(false) }
    if (managingRepeats) {
        val rules = data.repeatingOf(groupId)
        if (rules.isEmpty()) managingRepeats = false
        else ManageRepeatsSheet(
            data.group(groupId)?.let { data.titleOf(it) }.orEmpty(), rules, onDismiss = { managingRepeats = false },
            onSkip = { vm.skipNext(it.id) }, onPause = { r, p -> vm.setPaused(r.id, p) },
            onEdit = { managingRepeats = false; actions.editRepeating(groupId, it.id) }, onStop = { vm.stopRepeating(it.id) },
        )
    }
    val group = data.group(groupId)
    if (group == null) {
        LaunchedEffect(Unit) { leave() }
        return
    }
    val members = data.membersOf(groupId)
    val expenses = data.expensesOf(groupId)
    val settlements = data.settlementsOf(groupId)
    val net = data.myNet(groupId)
    // Saved with the back stack, so coming back from Settle Up (or anywhere) keeps the Balances tab open
    var tab by rememberSaveable(groupId) { mutableIntStateOf(0) }
    // Saved, so a sheet or dialog stays open through a theme switch or rotation
    var menu by rememberSaveable(groupId) { mutableStateOf(false) }
    var confirmDeleteId by rememberSaveable(groupId) { mutableStateOf<Long?>(null) }
    var confirmDeleteSettlementId by rememberSaveable(groupId) { mutableStateOf<Long?>(null) }
    var confirmDeleteGroup by rememberSaveable(groupId) { mutableStateOf(false) }
    var addingMember by rememberSaveable { mutableStateOf(false) }
    var editingMemberId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editingMember = editingMemberId?.let(data::member)?.takeIf { it.groupId == groupId }
    var renamingGroup by rememberSaveable { mutableStateOf(false) }
    var editingGroup by rememberSaveable { mutableStateOf(false) }
    var editingDates by rememberSaveable { mutableStateOf(false) }
    var editingBudget by rememberSaveable { mutableStateOf(false) }
    var changingType by rememberSaveable(groupId) { mutableStateOf(false) }
    /**
     * Set when something was opened from the ⋯ menu. Once that dialog closes, or you come back
     * from that screen, the menu opens again so you can pick another action. Saved with the back
     * stack, so it survives a trip to Members, Search and the like.
     */
    var reopenMenu by rememberSaveable(groupId) { mutableStateOf(false) }
    /** The same for Edit group: rename, dates and type return to it, the sheet they were picked from. */
    var reopenEdit by rememberSaveable(groupId) { mutableStateOf(false) }
    val subOpen = renamingGroup || editingGroup || editingDates || changingType || addingMember || editingBudget || editingMember != null || confirmDeleteGroup
    LaunchedEffect(subOpen) {
        if (!subOpen && reopenEdit) {
            reopenEdit = false
            editingGroup = true
        } else if (!subOpen && reopenMenu) {
            reopenMenu = false
            menu = true
        }
    }
    val direct = group.kind == GroupKind.DIRECT
    val personal = group.kind == GroupKind.PERSONAL
    val friend = if (direct) data.friendOf(groupId) else null
    val settled = data.isSettled(groupId)
    // Who owes you here, for Remind on the card
    val owedToMe = remember(data, groupId) { data.me(groupId)?.id?.let { me -> data.simplifiedDebts(groupId).filter { it.to == me } }.orEmpty() }
    val isTrip = remember(group.icon, group.name) { GroupPresets.isTrip(group) }
    // Hints, each dismissible until you leave the group
    var tollsDismissed by rememberSaveable(groupId) { mutableStateOf(false) }
    var nudgeDismissed by rememberSaveable(groupId) { mutableStateOf(false) }
    val missingTolls = !personal && !tollsDismissed && TripHints.missingTolls(expenses, isTrip)
    // Old uncategorized expenses that the newer keywords can place
    val sortable = remember(expenses) { TripHints.sortable(expenses) }
    var sortDismissed by rememberSaveable(groupId) { mutableStateOf(false) }
    var upiDismissed by rememberSaveable(groupId) { mutableStateOf(false) }
    // A finished trip gets its wrap-up
    var wrapDismissed by rememberSaveable(groupId) { mutableStateOf(false) }
    var showWrap by rememberSaveable(groupId) { mutableStateOf(false) }
    val wrap = remember(expenses, members, group.tripStart, group.tripEnd) {
        if (isTrip && !personal) TripHints.wrap(expenses, members.size, { data.payersOf(it) }, tripStart = group.tripStart, tripEnd = group.tripEnd) else null
    }
    val wrapReady = wrap != null && !wrapDismissed && TripHints.tripOver(expenses, System.currentTimeMillis(), group.tripEnd)
    val quietDays = if (personal || nudgeDismissed) null else TripHints.settleNudgeDays(expenses, settlements, !settled, System.currentTimeMillis())

    /** Hide a settled group (or 1:1 space) from the lists; it comes back with any new expense. */
    fun hide() {
        if (!settled) {
            Notices.error(str(R.string.settle_up_before_hiding_this_group))
            return
        }
        vm.setHidden(groupId, true)
        Notices.success(str(R.string.group_hidden_find_it_under_groups))
        leave()
    }

    val locale = LocalConfiguration.current.locales[0]
    val today = TripHints.startOfDay(System.currentTimeMillis())
    val timeline = remember(expenses, settlements, locale, today) {
        (expenses.map { TimelineEntry.Expense(it) } + settlements.map { TimelineEntry.Settlement(it) })
            .sortedByDescending { it.createdAt }
            .groupBy { TripHints.startOfDay(it.createdAt) }
            .map { (start, entries) ->
                TimelineDay(start, friendlyDay(start), entries.sumOf { (it as? TimelineEntry.Expense)?.e?.amount ?: 0L }, entries)
            }
    }
    // Day 1 is the trip's start date when it has dates, so flights booked weeks before don't
    // count as days of the trip; without dates, the first and last expenses mark it
    val datedTrip = isTrip && group.tripStart > 0 && group.tripEnd >= group.tripStart
    val firstDay = remember(expenses, isTrip, today, group.tripStart, group.tripEnd) {
        when {
            datedTrip -> TripHints.startOfDay(group.tripStart)
            isTrip -> expenses.minOfOrNull { it.createdAt }?.let { TripHints.startOfDay(it) }
            else -> null
        }
    }
    val lastDay = remember(expenses, firstDay, group.tripEnd) {
        when {
            firstDay == null -> null
            datedTrip -> TripHints.startOfDay(group.tripEnd)
            else -> TripHints.startOfDay(expenses.maxOf { it.createdAt })
        }
    }

    // The hero starts right under the clock; a forest strip behind the clock joins it to the top
    // of the screen with light icons, and turns paper once the hero has scrolled away (v1.29)
    val list = rememberLazyListState()
    var heroPx by remember { mutableIntStateOf(0) }
    val heroUnder by remember { derivedStateOf { list.firstVisibleItemIndex == 0 && (heroPx == 0 || list.firstVisibleItemScrollOffset < heroPx - 1) } }
    val barPx = WindowInsets.statusBars.getTop(LocalDensity.current).toFloat()

    Box(Modifier.fillMaxSize().background(C.Porcelain)) {
        // The strip behind the clock is painted as the hero's own top, glow included, and follows
        // the scroll, so the two read as one block; paper once the hero has gone
        HeroStatusStrip({ null })
        LazyColumn(
            // Starts below the status bar, so the pinned day headings never slide under the clock
            Modifier.fillMaxSize().statusBarsPadding().softEdges(list, bottom = false, edge = 12.dp),
            state = list,
            // Room for the buttons at the bottom: one row, or two when text is large
            contentPadding = PaddingValues(start = Gutter, end = Gutter, bottom = navBarBottom(if (LocalDensity.current.fontScale > 1.3f) 180.dp else 110.dp)),
        ) {
            item(key = "hero") {
                GroupHero(
                    data = data, group = group, members = members, friend = friend, direct = direct, personal = personal,
                    expenses = expenses, net = net, modifier = Modifier.onSizeChanged { heroPx = it.height },
                    bottom = 16.dp,
                    onBack = leave, onMore = { menu = true }, onSearch = { actions.search(groupId) },
                    onInsights = if (personal) null else ({ actions.insights(groupId) }),
                    onChangeType = { changingType = true }, onRename = { renamingGroup = true }, onMembers = { actions.members(groupId) },
                    onBudget = { editingBudget = true },
                    onSettle = if (!personal && !settled && expenses.isNotEmpty()) ({ actions.settle(groupId) }) else null,
                    remindLabel = owedToMe.takeIf { it.isNotEmpty() }?.let { if (it.size == 1) str(R.string.remind_x, data.displayName(it[0].from)) else str(R.string.remind_all_n, it.size) },
                    onRemind = {
                        when {
                            owedToMe.size == 1 -> owedToMe[0].let { t -> actions.remind(groupId, t.from, t.to, t.amount) }
                            profile != null -> Sharing.shareText(context, Sharing.remindAllText(data, groupId, owedToMe, profile), str(R.string.remind_group))
                            else -> actions.settle(groupId)
                        }
                    },
                )
            }
            // Expenses and Balances for a group; Search, History and Insights for Just me, as Home's shortcuts
            item(key = "edgeTabs") {
                // Two real tabs; Insights opens its own page, so it's in the header, not a third tab
                // that never stays selected (H2)
                if (!personal) Segmented(
                    listOf(str(R.string.expenses), str(R.string.balances)), tab.coerceAtMost(1), { tab = it },
                    Modifier.fillMaxWidth(), fill = true,
                ) else Row(Modifier.fillMaxWidth()) {
                    QuickLink(Ic.Search, str(R.string.search), { actions.search(groupId) }, Modifier.weight(1f))
                    QuickLink(Ic.Clock, str(R.string.history), { actions.history(groupId) }, Modifier.weight(1f))
                    QuickLink(Ic.Chart, str(R.string.insights), { actions.insights(groupId) }, Modifier.weight(1f))
                }
            }
            // Search sits in the header and everything else in ⋯, so the expenses start high on the page
            if (group.budget != null && !personal) {
                item { BudgetCard(spend = expenses.sumOf { it.amount }, budget = group.budget, modifier = Modifier.padding(top = 12.dp).rise(110)) { editingBudget = true } }
            }
            // Just me: where this month's money went, as plain rows (the canvas)
            if (personal) item(key = "justMeWhere") { JustMeWhere(expenses, onInsights = { actions.insights(groupId) }, modifier = Modifier.padding(top = 20.dp).rise(110)) }
            // Hints, most useful first: the top one shows, the rest peek out below it as a stack
            // People you'll pay who have no UPI ID yet (paying them back can't be one tap)
            val noUpi = if (personal || upiDismissed) emptyList() else data.simplifiedDebts(groupId)
                .filter { t -> data.member(t.from)?.isMe == true }.mapNotNull { t -> data.member(t.to)?.takeIf { it.upi.isBlank() } }
            val hints = listOfNotNull(
                0.takeIf { wrapReady && wrap != null }, 3.takeIf { sortable.isNotEmpty() && !sortDismissed },
                1.takeIf { quietDays != null }, 4.takeIf { noUpi.isNotEmpty() }, 2.takeIf { missingTolls },
            )
            fun dismissHint(h: Int) = when (h) {
                0 -> wrapDismissed = true; 3 -> sortDismissed = true; 1 -> nudgeDismissed = true; 4 -> upiDismissed = true; else -> tollsDismissed = true
            }
            if (hints.isNotEmpty()) item(key = "hints") {
                HintStack(
                    top = hints.first(), total = if (hints.first() == 0) 1 else hints.size, onSwipe = ::dismissHint,
                    shape = if (hints.first() == 0) RoundedCornerShape(Radius.lg) else RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = if (hints.first() == 0) 4.dp else 12.dp).rise(100),
                ) { hint ->
                    when (hint) {
                        4 -> HintCard(
                            Ic.QrIcon,
                            if (noUpi.size == 1) str(R.string.x_has_no_upi_id, noUpi[0].name) else str(R.string.n_people_have_no_upi_id, noUpi.size),
                            str(R.string.add_it_so_paying_back_is_one_tap),
                            str(R.string.add_upi_id), { actions.members(groupId) },
                            onDismiss = { upiDismissed = true }, tone = HintTone.Honey,
                        )
                        3 -> HintCard(
                            Ic.Sparkle, pluralStr(R.plurals.n_expenses_can_be_sorted, sortable.size),
                            str(R.string.splitr_now_knows_where_they_go, sortable.take(3).joinToString(", ") { it.first.title.trim() }),
                            str(R.string.sort_them), {
                                vm.recategorize(sortable.map { it.first.id to it.second })
                                Notices.success(pluralStr(R.plurals.n_expenses_sorted, sortable.size))
                            },
                            onDismiss = { sortDismissed = true }, tone = HintTone.Mint,
                        )
                        0 -> if (wrap != null) LineHint(
                            str(R.string.trip_wrap_up), str(R.string.wrap_ready_x_over_x, Money.format(wrap.total), pluralStr(R.plurals.n_days, wrap.days)),
                            { actions.wrapUp(groupId) },
                            onDismiss = { wrapDismissed = true },
                        )
                        1 -> {
                            // Someone still owes you: name them (Remind is the button just above); otherwise the plain settle nudge
                            val late = owedToMe.maxByOrNull { it.amount }
                            if (late != null) HintCard(
                                Ic.Bell, str(R.string.x_still_owes_you_x, data.displayName(late.from), Money.format(late.amount)),
                                str(R.string.nothing_added_for_x_days_settle, quietDays ?: 0),
                                onDismiss = { nudgeDismissed = true },
                            ) else HintCard(
                                Ic.Settle, str(R.string.time_to_settle_up),
                                str(R.string.nothing_added_for_x_days_settle, quietDays ?: 0),
                                str(R.string.settle_up), { actions.settle(groupId) },
                                onDismiss = { nudgeDismissed = true },
                            )
                        }
                        else -> HintCard(
                            Ic.Road, str(R.string.no_tolls_yet),
                            str(R.string.tolls_on_fastag_are_easy_to_miss),
                            str(R.string.add_tolls), { actions.addExpense(groupId, str(R.string.tolls), "parking_tolls") },
                            onDismiss = { tollsDismissed = true },
                        )
                    }
                }
            }
            if (settled && expenses.isNotEmpty() && !personal && !group.hidden) item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(Radius.md)).background(C.EvergreenTint)
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Check, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.everyone_is_settled_up), style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
                    TextButton(onClick = { hide() }) { Text(if (direct) str(R.string.hide) else str(R.string.hide_group), style = T.label.copy(color = C.Evergreen)) }
                }
            }
            if (group.hidden) item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(Radius.md)).background(C.Track)
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Archive, null, tint = C.Graphite, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.this_group_is_hidden_from_your), style = T.meta.copy(color = C.Graphite, fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.setHidden(groupId, false) }) { Text(stringResource(R.string.unhide), style = T.label.copy(color = C.Evergreen)) }
                }
            }
            if (tab == 0 || personal) {
                // Repeating expenses at the top of the list (canvas 26c)
                val rules = data.repeatingOf(groupId)
                if (rules.isNotEmpty()) item(key = "repeating") {
                    RepeatingCard(rules, onManage = { managingRepeats = true }, Modifier.padding(top = 12.dp))
                }
                if (members.size < 2 && !personal) item {
                    EmptyNote(
                        stringResource(R.string.add_the_people_youre_splitting_with),
                        str(R.string.add_friends_by_name_they_dont),
                        Modifier.padding(top = 16.dp), icon = Ic.UsersPlus, action = stringResource(R.string.add_a_member), onAction = { addingMember = true },
                    )
                } else if (timeline.isEmpty() && !personal && !direct) item(key = "empty") {
                    // A new group: receipts, a line, and three likely first expenses for its kind (v1.30, board 21),
                    // centered between the header and the Add expense button
                    CenteredEmptyItem(list, "empty") {
                        EmptyState(
                            str(R.string.no_expenses_yet),
                            if (GroupPresets.isTrip(group)) str(R.string.empty_group_trip_body) else str(R.string.empty_group_body),
                            Modifier.padding(vertical = 24.dp),
                            starters = starters(group).map { (label, title, cat) -> categoryStarter(label, cat) { actions.addExpense(groupId, title, cat) } },
                        ) { ArtReceipts() }
                    }
                } else if (timeline.isEmpty() && personal) item(key = "empty") {
                    // Just me, empty (canvas J1): receipts, a line, and three likely first expenses
                    CenteredEmptyItem(list, "empty") {
                        JustMeEmpty(Modifier.padding(vertical = 24.dp)) { title, cat -> actions.addExpense(groupId, title, cat) }
                    }
                } else if (timeline.isEmpty()) item(key = "empty") {
                    // A new 1:1: the two of you, a line, and three everyday things to split (v1.30, board 21)
                    val other = data.friendOf(groupId)
                    CenteredEmptyItem(list, "empty") { EmptyState(
                        str(R.string.nothing_between_you_yet), str(R.string.empty_direct_body), Modifier.padding(vertical = 24.dp),
                        starters = listOf(
                            categoryStarter(str(R.string.starter_lunch), "dining_out") { actions.addExpense(groupId, str(R.string.starter_lunch), "dining_out") },
                            categoryStarter(str(R.string.starter_cab), "cabs_rideshare") { actions.addExpense(groupId, "", "cabs_rideshare") },
                            categoryStarter(str(R.string.starter_movie), "movies_shows") { actions.addExpense(groupId, "", "movies_shows") },
                        ),
                    ) { ArtSquare(meFace(data), other?.let { it.name to it.colorIndex }) } }
                }
                if (timeline.isNotEmpty()) item(key = "listTop") { Spacer(Modifier.height(if (hints.firstOrNull() == 0) 4.dp else 12.dp)) }
                // The whole list is one white panel (v1.32): each day a thin heading line, its rows under it
                timeline.forEachIndexed { d, day ->
                    // Payments after the trip get just their date.
                    val dayNumber = firstDay?.takeIf { lastDay != null && day.start in it..lastDay }
                        ?.let { ((day.start - it + TripHints.DAY_MS / 2) / TripHints.DAY_MS).toInt() + 1 }
                    stickyHeader(key = "day-${day.start}") {
                        DayHeader(day.label, dayNumber, day.spend, first = d == 0) {
                            // Pinned, with the day's rows going under it
                            list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "day-${day.start}" }?.offset == 0
                        }
                    }
                    itemsIndexed(day.entries, key = { _, entry -> entry.key }, contentType = { _, entry ->
                        entry is TimelineEntry.Expense
                    }) { row, entry ->
                        val end = if (d == timeline.lastIndex && row == day.entries.lastIndex) Radius.xl else 0.dp
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = end, bottomEnd = end)).background(C.Surface)) {
                            when (entry) {
                                is TimelineEntry.Expense -> ExpenseRow(
                                    data, entry.e, showTime = false, modifier =
                                    Modifier.combinedClickable(
                                        onClick = { actions.editExpense(groupId, entry.e.id) },
                                        onLongClick = { confirmDeleteId = entry.e.id },
                                    ),
                                )
                                is TimelineEntry.Settlement -> SettlementTimelineRow(
                                    data, entry.s,
                                    Modifier.combinedClickable(
                                        onClick = { confirmDeleteSettlementId = entry.s.id },
                                        onLongClick = { confirmDeleteSettlementId = entry.s.id },
                                    ),
                                )
                            }
                        }
                    }
                }

                if (timeline.isNotEmpty()) item {
                    Text(
                        stringResource(R.string.tap_an_expense_to_edit_long),
                        style = T.small, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    )
                }
            } else {
                item {
                    BalancesList(
                        data = data,
                        groupId = groupId,
                        modifier = Modifier.padding(top = 16.dp),
                        onMemberClick = { m ->
                            if (m.isMe) actions.editProfile() else editingMemberId = m.id
                        },
                        onSettle = { actions.settle(groupId) },
                    )
                }
                if (!direct) item {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { actions.members(groupId) }) {
                            Icon(Ic.Users, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.manage_members), style = T.label.copy(color = C.Evergreen))
                        }
                        Spacer(Modifier.weight(1f))
                        Text(stringResource(R.string.tap_a_member_to_edit), style = T.small, modifier = Modifier.padding(end = 4.dp))
                    }
                }
            }
        }

        // Fade behind the floating buttons: their height plus the gesture bar, not a fixed 120dp
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(navBarBottom(120.dp))
                .background(Brush.verticalGradient(0f to C.Porcelain.copy(alpha = 0f), 0.35f to C.Porcelain, 1f to C.Porcelain)),
        )
        // Side by side; stacked when text is large, so neither label wraps inside its pill
        FlowRow(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(Space.xs),
            maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
        ) {
            // Settle up sits on the card above; Add expense is the page's one floating action
            // Just me too: Set budget lives on the card above, so Add expense takes the full width
            Box(Modifier.weight(1f)) { PrimaryButton(
                if (expenses.isEmpty() && !personal && members.size >= 2) stringResource(R.string.add_the_first_expense) else stringResource(R.string.add_expense),
                { actions.addExpense(groupId) }, icon = Ic.Plus, enabled = members.size >= 2 || personal,
            ) }
        }
    }


    confirmDeleteId?.let { id -> data.expenses.firstOrNull { it.id == id } }?.let { e ->
        SplitrDialog(
            onDismiss = { confirmDeleteId = null },
            title = str(R.string.delete_x, e.title.capFirst()),
            message = str(R.string.x_will_be_removed_and_balances, Money.format(e.amount)),
            icon = Ic.Trash, tone = DialogTone.Danger,
            confirm = str(R.string.delete), onConfirm = { vm.deleteExpense(e); confirmDeleteId = null },
        )
    }
    confirmDeleteSettlementId?.let { id -> data.settlements.firstOrNull { it.id == id } }?.let { s ->
        SplitrDialog(
            onDismiss = { confirmDeleteSettlementId = null },
            title = str(R.string.delete_payment),
            message = str(R.string.remove_the_x_payment_from_x, Money.format(s.amount), data.nameInSentence(s.fromMember), data.nameInSentence(s.toMember)),
            icon = Ic.Trash, tone = DialogTone.Danger,
            confirm = str(R.string.delete), onConfirm = { vm.deleteSettlement(s); confirmDeleteSettlementId = null },
        )
    }
    // ---- Group options: a sheet with quick actions on top and sorted lists below
    if (menu) {
        val close = { menu = false }
        // Leave the menu for an in-screen dialog; it comes back if the dialog is dismissed
        val step = { menu = false; reopenMenu = true }
        val all = linkedMapOf(
            "sync" to MenuEntry(Ic.QrIcon, str(R.string.sync_invite)) { close(); actions.sync(groupId) },
            "members" to MenuEntry(Ic.Users, str(R.string.manage_members)) { close(); actions.members(groupId) },
            // Straight to the report: Image, PDF or Spreadsheet (the group file lives in Sync & invite)
            "share" to MenuEntry(Ic.Share, str(R.string.share_report)) { close(); actions.share(groupId) },
            "search" to MenuEntry(Ic.Search, str(R.string.search_expenses), str(R.string.menu_note_search)) { close(); actions.search(groupId) },
            "insights" to MenuEntry(Ic.Chart, str(R.string.insights), str(R.string.menu_note_insights)) { close(); actions.insights(groupId) },
            "history" to MenuEntry(Ic.Clock, str(R.string.activity_history), str(R.string.menu_note_history)) { close(); actions.history(groupId) },
            "budget" to MenuEntry(
                Ic.Budget, if (group.budget == null) str(R.string.set_a_budget) else str(R.string.change_budget),
                group.budget?.let { str(R.string.menu_note_budget_set, Money.format(it)) } ?: str(R.string.menu_note_budget),
            ) { step(); editingBudget = true },
            // Name and type together, as "Edit group" (the canvas); a small sheet asks which
            "edit" to MenuEntry(Ic.Edit, str(R.string.edit_group), if (GroupPresets.isTrip(group)) str(R.string.menu_note_edit_trip) else str(R.string.menu_note_edit)) { step(); editingGroup = true },
            "csv" to MenuEntry(Ic.File, str(R.string.export_csv), str(R.string.menu_note_csv)) { Sharing.shareCsv(context, data, groupId) },
            "friend" to MenuEntry(Ic.Edit, str(R.string.edit_friends_name), str(R.string.menu_note_friend)) { step(); editingMemberId = friend?.id },
        )
        // The four things people reach for most, as big tiles (short labels)
        val quick: List<Pair<String, String>> = when {
            // Just me: Search, History and Insights sit on the page, so no tiles here
            personal -> emptyList()
            direct -> listOf("sync" to str(R.string.sync), "share" to str(R.string.share), "history" to str(R.string.history))
            else -> listOf("sync" to str(R.string.sync_invite), "members" to str(R.string.members), "share" to str(R.string.share))
        }
        val used = quick.map { it.first }.toSet()
        fun pick(vararg keys: String) = keys.filter { it !in used }.mapNotNull { all[it] }
        val settings = when {
            // Set budget is on the card; once a budget is set, changing it lives here
            personal -> if (group.budget != null) pick("budget") else emptyList()
            direct -> if (friend != null) pick("friend", "budget") else pick("budget")
            else -> pick("edit", "budget")
        }
        // Search is in the header and Insights beside the tabs (H2, H4): only history lives here
        val review = if (personal) emptyList() else pick("history")

        SplitrSheet(
            onDismiss = close,
            title = data.titleOf(group),
            subtitle = when {
                direct -> str(R.string.n_1_on_1_split)
                personal -> str(R.string.your_personal_space)
                else -> str(R.string.x_and_x, pluralStr(R.plurals.n_people, members.size), pluralStr(R.plurals.n_expenses, expenses.size))
            },
            // The group's own picture, so the menu says which group it's for (v1.30)
            lead = { GroupTile(data, group, 46) },
        ) {
            if (personal) { SheetSection(str(R.string.your_data)); ActionList(listOfNotNull(all["csv"]), sort = false) }
            if (quick.isNotEmpty()) QuickActions(quick.mapNotNull { (key, short) -> all[key]?.let { MenuEntry(it.icon, short, onClick = it.onClick) } })
            if (settings.isNotEmpty()) { SheetSection(if (direct || personal) str(R.string.settings) else str(R.string.group)); ActionList(settings, sort = false) }
            if (review.isNotEmpty()) { SheetSection(stringResource(R.string.review)); ActionList(review) }
            SheetSection(stringResource(R.string.remove))
            ActionList(
                buildList {
                    if (!personal) add(MenuEntry(Ic.Archive, str(R.string.hide_group), if (settled) str(R.string.menu_note_hide) else str(R.string.available_once_everyone_is_settled)) { if (settled) close(); hide() })
                },
                sort = false,
                trailing = buildList {
                    add(MenuEntry(Ic.Trash, if (direct) str(R.string.delete_direct_split) else if (personal) str(R.string.delete_personal_space) else str(R.string.delete_group)) { step(); confirmDeleteGroup = true })
                },
            )
        }
    }

    if (confirmDeleteGroup) {
        SplitrDialog(
            onDismiss = { confirmDeleteGroup = false },
            title = str(R.string.delete_x, data.titleOf(group)),
            message = if (personal) str(R.string.all_expenses_in_this_space_will)
            else str(R.string.all_expenses_and_payments_will_be),
            icon = Ic.Trash, tone = DialogTone.Danger,
            confirm = str(R.string.delete), onConfirm = { reopenMenu = false; confirmDeleteGroup = false; vm.deleteGroup(groupId); leave() },
            extra = if (personal) null else str(R.string.delete_for_everyone),
            onExtra = {
                reopenMenu = false
                confirmDeleteGroup = false
                vm.deleteGroup(groupId) { name, json -> Sharing.shareDeletionNotice(context, name, json) }
                leave()
            },
        )
    }
    if (editingGroup) {
        SplitrSheet(
            onDismiss = { editingGroup = false },
            title = str(R.string.edit_group), subtitle = data.titleOf(group), icon = Ic.Edit,
        ) {
            ListPanel(if (GroupPresets.isTrip(group)) listOf(0, 1, 2) else listOf(0, 1), inset = 70.dp) { i, _ ->
                if (i == 2) SheetOption(
                    title = str(R.string.trip_dates), subtitle = if (group.tripStart > 0L) tripRange(group.tripStart, group.tripEnd)
                        // Without set dates the header shows the expenses' span; say where it comes from
                        else spanOf(data.expensesOf(group.id), true)?.let { str(R.string.x_from_expenses, it) } ?: str(R.string.not_set),
                    leading = { IconBadge(Ic.Calendar, C.Evergreen, 40) }, inPanel = true,
                ) { editingGroup = false; reopenEdit = true; editingDates = true }
                else if (i == 0) SheetOption(
                    title = str(R.string.rename_group), subtitle = group.name,
                    leading = { IconBadge(Ic.Edit, C.Evergreen, 40) }, inPanel = true,
                ) { editingGroup = false; reopenEdit = true; renamingGroup = true }
                else SheetOption(
                    title = str(R.string.change_group_type), subtitle = GroupPresets.labelOf(group),
                    leading = { IconBadge(Ic.Shapes, C.Evergreen, 40) }, inPanel = true,
                ) { editingGroup = false; reopenEdit = true; changingType = true }
            }
        }
    }
    if (editingDates) {
        TripDatesSheet(group.tripStart, group.tripEnd, onDismiss = { editingDates = false }) { s, e -> vm.setTripDates(groupId, s, e); editingDates = false }
    }
    if (renamingGroup) {
        var newGroupName by rememberSaveable(group.id) { mutableStateOf(group.name) }
        SplitrDialog(
            onDismiss = { renamingGroup = false },
            title = str(R.string.rename_group),
            message = str(R.string.everyone_sees_the_new_name_after),
            icon = Ic.Edit,
            confirm = str(R.string.save), confirmEnabled = newGroupName.isNotBlank(),
            onConfirm = { vm.renameGroup(groupId, cleanGroupName(newGroupName.capWords())); renamingGroup = false },
        ) {
            Field(
                stringResource(R.string.group_name), newGroupName, { newGroupName = it.take(GROUP_NAME_MAX) }, Modifier.fillMaxWidth(),
                placeholder = str(R.string.e_g_goa_trip), trailingLabel = "${newGroupName.length}/${GROUP_NAME_MAX}", capitalization = KeyboardCapitalization.Words,
            )
        }
    }
    if (changingType) {
        GroupTypePickerDialog(GroupPresets.resolve(group.icon, group.name).id, onDismiss = { changingType = false }) { id ->
            vm.setGroupIcon(groupId, id); changingType = false
        }
    }
    if (editingBudget) {
        BudgetDialog(group.budget, onDismiss = { editingBudget = false }) { b -> vm.setBudget(groupId, b); editingBudget = false }
    }
    if (addingMember) {
        var newName by rememberSaveable { mutableStateOf("") }
        val existingNames = remember(data, groupId) { data.rawMembersOf(groupId).map { it.name.lowercase() }.toSet() }
        val cleanCandidate = cleanPersonName(newName)
        val isDuplicate = cleanCandidate.isNotEmpty() && cleanCandidate.lowercase() in existingNames
        val pickContact = rememberContactPicker { newName = it.trim().replace(Regex("\\s+"), " ").capWords() }
        SplitrDialog(
            onDismiss = { addingMember = false },
            title = str(R.string.add_a_member),
            message = str(R.string.they_dont_need_the_app_share),
            icon = Ic.UsersPlus,
            confirm = str(R.string.add), confirmEnabled = cleanCandidate.isNotEmpty() && !isDuplicate,
            onConfirm = {
                if (cleanCandidate.isNotEmpty() && !isDuplicate) vm.addMember(groupId, cleanCandidate.capWords(), members.size % 6)
                addingMember = false
            },
        ) {
            Field(stringResource(R.string.full_name), newName, { newName = it }, Modifier.fillMaxWidth(), placeholder = str(R.string.e_g_kabir_mehta), capitalization = KeyboardCapitalization.Words)
            if (isDuplicate) {
                Text(
                    str(R.string.x_x_already_in_this_group, cleanCandidate, "is"),
                    style = T.small.copy(color = C.EmberText),
                    modifier = Modifier.padding(top = Space.xs),
                )
            }
            Spacer(Modifier.height(12.dp))
            SheetOption(
                title = stringResource(R.string.pick_from_contacts), subtitle = stringResource(R.string.only_the_name_is_used),
                leading = { IconBadge(Ic.Users, C.Evergreen, 36) }, onClick = pickContact,
            )
        }
    }
    editingMember?.let { mem ->
        val rawFull = data.fullName(mem.id).ifBlank { mem.name }
        var editedName by rememberSaveable(mem.id) { mutableStateOf(rawFull) }
        val canRemove = !direct && data.canRemoveMember(groupId, mem.id)
        SplitrDialog(
            onDismiss = { editingMemberId = null },
            title = str(R.string.edit_member),
            icon = Ic.User,
            confirm = str(R.string.save), confirmEnabled = editedName.isNotBlank(),
            onConfirm = {
                vm.renameMember(mem.id, editedName.trim().capWords())
                if (direct) vm.renameGroup(groupId, editedName.trim().capWords())
                editingMemberId = null
            },
            extra = if (canRemove) str(R.string.remove_from_group) else null,
            onExtra = { vm.removeMember(groupId, mem.id); editingMemberId = null },
        ) {
            Field(stringResource(R.string.full_name), editedName, { editedName = it }, Modifier.fillMaxWidth(), placeholder = str(R.string.full_name), capitalization = KeyboardCapitalization.Words)
            if (!direct && !canRemove) {
                Text(
                    stringResource(R.string.part_of_existing_expenses_or_payments),
                    style = T.small, modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

/** Up to four overlapping avatars, then "+N", for group headers and cards. */
@Composable
fun AvatarStack(members: List<MemberEntity>, ring: Color, size: Int = 30) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        members.take(4).forEachIndexed { i, m ->
            Box(Modifier.offset(x = (-(size / 3) * i).dp)) { PersonAvatar(m.name, m.colorIndex, m.isMe, size = size.dp, ring = ring) }
        }
        if (members.size > 4) {
            Box(
                Modifier.offset(x = (-(size / 3) * 4).dp).size(size.dp).clip(CircleShape).background(C.Stone).border(2.dp, ring, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text("+${members.size - 4}", style = T.meta.copy(fontSize = (size * 0.34f).sp, fontWeight = FontWeight.Bold, color = C.Graphite)) }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier, highlight: Color? = null) {
    Column(
        modifier.softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl)).background(C.Surface)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        val fg = when (highlight) { null -> C.Ink; C.Ember -> C.EmberText; else -> highlight }
        Text(label, style = T.small, maxLines = 1, overflow = TextOverflow.Ellipsis)
        FitText(value, T.amountSmall.copy(color = fg), Modifier.padding(top = 4.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseRow(data: AppData, e: ExpenseEntity, modifier: Modifier = Modifier, groupLabel: String? = null, showTime: Boolean = true) {
    val personal = data.isPersonal(e.groupId)
    val impact = data.myImpact(e)
    val myShare = data.myShareOfExpense(e)
    val payerText = if (data.isMultiPayer(e)) str(R.string.multi_payer_suffix, data.payerSummary(e)) else data.displayName(e.paidBy)
    val (_, tint) = when {
        personal -> str(R.string.personal) to C.Muted
        impact > 0 -> str(R.string.you_lent_x, Money.format(impact)) to C.MoneyIn
        impact < 0 -> str(R.string.you_borrowed_x, Money.format(-impact)) to C.EmberText
        myShare > 0L -> str(R.string.your_share_x, Money.format(myShare)) to C.Muted
        else -> str(R.string.not_involved) to C.Muted
    }
    val largeText = LocalDensity.current.fontScale > 1.3f
    // The transaction row: what it was and who paid on the left; what it means for you on
    // the right, the figure on top and a small coloured word under it
    val (mine, mineLabel) = when {
        personal -> e.amount to null
        impact > 0 -> impact to str(R.string.you_get_back)
        impact < 0 -> -impact to str(R.string.you_owe_lower)
        myShare > 0L -> myShare to str(R.string.your_share_lower)
        else -> null to str(R.string.not_involved_lower)
    }
    val who = if (personal) e.sub.name else str(R.string.x_paid_x, payerText, Money.format(e.amount))
    val sub = buildList {
        add(who); if (showTime) add(timeFmt.format(Date(e.createdAt)))
        if (e.currency != "INR") add(Currencies.format(e.currency, e.origAmount))
        if (!groupLabel.isNullOrBlank()) add(groupLabel)
    }.joinToString(", ")
    Row(
        modifier.fillMaxWidth().padding(horizontal = Space.md, vertical = 10.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.Top,
    ) {
        CategoryTile(e.sub.id, size = 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (app.splitr.data.Recurring.ruleOf(e) != null) {
                // A copy of a repeating expense: "Rent ↻ Repeats" (canvas 26c)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.title.capFirst(), style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(6.dp))
                    RepeatsTag()
                }
            } else Text(e.title.capFirst(), style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(sub, style = T.meta, modifier = Modifier.padding(top = 2.dp))
            if (largeText) {
                Row(Modifier.padding(top = Space.xxs), verticalAlignment = Alignment.CenterVertically) {
                    if (mine != null) FitMoneyText(mine, T.amountRow.copy(color = if (impact < 0) C.EmberText else if (impact > 0) C.MoneyIn else C.Ink))
                    Spacer(Modifier.width(Space.xs))
                    Text(mineLabel ?: "", style = T.caption.copy(color = C.Muted, fontWeight = FontWeight.Normal))
                }
            }

            if (e.place.isNotBlank()) {
                Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Ic.MapPin, null, tint = C.Muted, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(e.place, style = T.small.copy(color = C.Graphite))
                }
            }
            if (e.note.isNotBlank()) {
                Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Ic.TextLines, null, tint = C.Muted, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(e.note, style = T.small.copy(color = C.Graphite))
                }
            }
        }
        if (!largeText) {
            Spacer(Modifier.width(Space.xs))
            Column(horizontalAlignment = Alignment.End) {
                if (mine != null) FitMoneyText(mine, T.amountRow.copy(color = if (impact < 0) C.EmberText else if (impact > 0) C.MoneyIn else C.Ink))
                // The amount carries the colour; the word under it stays grey (v1.30), so a busy trip isn't a column of red
                if (mineLabel != null) Text(mineLabel, style = T.caption.copy(color = C.Muted, fontWeight = FontWeight.Normal), modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

/** A day's heading line in the expense panel, pinned while its expenses scroll under it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayHeader(day: String, dayNumber: Int?, spend: Long, first: Boolean, pinned: () -> Boolean) {
    val top = if (first) Radius.xl else 0.dp
    val rule = C.Stone
    // The date and "Day 5" on the left, the day's total on the right, over the amounts
    FlowRow(
        Modifier.fillMaxWidth()
            // Paper behind the panel's rounded corners, so rows never show through them
            .background(C.Porcelain).clip(RoundedCornerShape(topStart = top, topEnd = top)).background(C.Surface)
            .drawBehind {
                // A line over each day; once pinned it moves under, where the rows go out of sight
                val stuck = pinned()
                if (first && !stuck) return@drawBehind
                val h = 1.dp.toPx()
                drawRect(rule, androidx.compose.ui.geometry.Offset(0f, if (stuck) size.height - h else 0f), androidx.compose.ui.geometry.Size(size.width, h))
            }
            .padding(start = Space.md, end = Space.md, top = 10.dp, bottom = 5.dp)
            .semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(Space.xxs),
    ) {
        Row(Modifier.padding(end = Space.xs), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            Text(day, style = T.label.copy(fontWeight = FontWeight.SemiBold, color = C.Ink))
            if (dayNumber != null) Text(str(R.string.day_x, dayNumber), style = T.label.copy(color = C.Muted))
        }
        if (spend > 0L) FitMoneyText(spend, T.label.copy(color = C.Muted))
    }
}

/** "24–28 Nov · 5 days" for a trip, just the dates otherwise; null with no expenses. */
internal fun spanOf(expenses: List<ExpenseEntity>, trip: Boolean): String? {
    val live = expenses.filter { !it.deleted }
    if (live.isEmpty()) return null
    val first = live.minOf { it.createdAt }
    val last = live.maxOf { it.createdAt }
    val days = ((TripHints.startOfDay(last) - TripHints.startOfDay(first) + TripHints.DAY_MS / 2) / TripHints.DAY_MS).toInt() + 1
    val a = Calendar.getInstance().apply { timeInMillis = first }
    val b = Calendar.getInstance().apply { timeInMillis = last }
    val dayOnly = SimpleDateFormat("d", Locale.getDefault())
    val dayMonth = SimpleDateFormat("d MMM", Locale.getDefault())
    val range = when {
        days == 1 -> dayMonth.format(Date(first))
        a.get(Calendar.MONTH) == b.get(Calendar.MONTH) && a.get(Calendar.YEAR) == b.get(Calendar.YEAR) -> str(R.string.date_range_x_to_x, dayOnly.format(Date(first)), dayMonth.format(Date(last)))
        else -> str(R.string.date_range_x_to_x, dayMonth.format(Date(first)), dayMonth.format(Date(last)))
    }
    return range
}

@Composable
private fun SettlementTimelineRow(data: AppData, s: SettlementEntity, modifier: Modifier = Modifier) {
    val meId = data.me(s.groupId)?.id
    val title = when {
        s.fromMember == meId -> str(R.string.you_paid_x, data.displayName(s.toMember))
        s.toMember == meId -> str(R.string.x_paid_you, data.displayName(s.fromMember))
        else -> str(R.string.x_paid_x, data.displayName(s.fromMember), data.displayName(s.toMember))
    }
    Row(modifier.fillMaxWidth().padding(horizontal = Space.md, vertical = 10.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        IconCircle(Ic.Check, C.MoneyIn, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.settlement), style = T.meta, modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.width(12.dp))
        // Green only for money that came to you
        FitMoneyText(s.amount, T.amountRow.copy(color = if (s.toMember == meId) C.MoneyIn else C.Muted))
    }
}

/** Subcategory icon in a circle tinted at 11% of its category's colour. */
@Composable
fun CategoryTile(categoryId: String, size: Int = 40) {
    IconCircle(CategoryIcons.of(categoryId), C.categoryColor(categoryId), size.dp, description = Categories.sub(categoryId)?.name ?: Categories.main(categoryId)?.name)
}

@Composable
private fun BalancesList(
    data: AppData,
    groupId: Long,
    modifier: Modifier,
    onMemberClick: (MemberEntity) -> Unit,
    onSettle: () -> Unit,
) {
    val context = LocalContext.current
    val net = data.netBalances(groupId)
    val members = data.membersOf(groupId)
    val expenses = data.expensesOf(groupId)
    val max = net.values.maxOfOrNull { kotlin.math.abs(it) }?.coerceAtLeast(1) ?: 1
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(Dur.Reveal, Dur.Lead, EaseStandard)) }
    // What each person paid and what their share came to, for the line under their name
    val paidShare = remember(data, groupId) {
        val paid = HashMap<Long, Long>(); val share = HashMap<Long, Long>()
        expenses.forEach { e ->
            data.payersOf(e).forEach { (id, a) -> paid[id] = (paid[id] ?: 0L) + a }
            data.sharesOf(e.id).forEach { sh -> share[sh.memberId] = (share[sh.memberId] ?: 0L) + sh.amount }
        }
        paid to share
    }
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    Column(modifier) {
        // "Where everyone stands" and what the group spent (the canvas)
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
            Text(str(R.string.where_everyone_stands), style = T.heading.copy(fontSize = 16.sp), modifier = Modifier.weight(1f).semantics { heading() })
            Text(str(R.string.x_spent, Money.format(expenses.sumOf { it.amount })), style = T.small.copy(color = C.Muted, fontFeatureSettings = "tnum"))
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
            members.sortedByDescending { net[it.id] ?: 0L }.forEachIndexed { i, m ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
                val v = net[m.id] ?: 0L
                Column(
                    Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = str(R.string.edit_x, m.name)) { onMemberClick(m) }
                        .padding(horizontal = 16.dp, vertical = 13.dp).rise(80 + 40 * i),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PersonAvatar(m.name, m.colorIndex, m.isMe, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (m.isMe) str(R.string.you) else m.name, style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                str(R.string.paid_x_share_x, Money.format(paidShare.first[m.id] ?: 0L), Money.format(paidShare.second[m.id] ?: 0L)),
                                // Two lines if needed (v1.28): the share was getting cut off ("share ₹19,4…")
                                style = T.small.copy(color = C.Muted, fontFeatureSettings = "tnum"), maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            if (v != 0L) MoneyText(kotlin.math.abs(v), T.amountRow.copy(color = if (v > 0) C.MoneyIn else C.EmberText))
                            Text(
                                when { v > 0 -> str(R.string.gets_back_lower); v < 0 -> str(R.string.owes_lower); else -> str(R.string.settled_lower) },
                                style = T.small.copy(color = C.Muted),
                            )
                        }
                    }
                    // Their position on a centred scale: owes to the left, gets back to the right
                    val frac = if (v == 0L) 0f else (kotlin.math.abs(v).toFloat() / max).coerceIn(0.04f, 1f) * grow.value
                    Row(Modifier.padding(top = 10.dp).fillMaxWidth().height(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp)).background(C.Line), contentAlignment = Alignment.CenterEnd) {
                            if (v < 0) Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp)).background(C.Coral))
                        }
                        Box(Modifier.width(1.dp).fillMaxHeight().background(C.Faint))
                        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp)).background(C.Line), contentAlignment = Alignment.CenterStart) {
                            if (v > 0) Box(Modifier.fillMaxWidth(frac).fillMaxHeight().clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp)).background(C.MoneyIn))
                        }
                    }
                }
            }
        }
        // The key for the scale (mirrored in right-to-left)
        Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Text((if (rtl) "→ " else "← ") + str(R.string.owes), style = T.small.copy(color = C.EmberText, fontWeight = FontWeight.Medium), modifier = Modifier.weight(1f))
            Text(str(R.string.gets_back) + (if (rtl) " ←" else " →"), style = T.small.copy(color = C.MoneyIn, fontWeight = FontWeight.Medium))
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(str(R.string.share_balances), { Sharing.shareText(context, Sharing.reportText(data, groupId), str(R.string.share_balances)) }, Modifier.weight(1f))
            if (!data.isSettled(groupId)) TonalButton(str(R.string.settle_up), onSettle, Modifier.weight(1f).heightIn(min = 56.dp))
        }
    }
}

/**
 * A small ring split by who gets money back: one arc per person, sized by their share (yours in
 * brass, others in money-in blue). A plain track with a tick when everyone is square.
 */
@Composable
private fun BalanceSplitDonut(net: Map<Long, Long>, members: List<MemberEntity>, progress: Float, modifier: Modifier) {
    val creditors = members.mapNotNull { m -> (net[m.id] ?: 0L).takeIf { it > 0 }?.let { m to it } }.sortedByDescending { it.second }
    val total = creditors.sumOf { it.second }.toFloat()
    val track = C.Track
    val blue = C.MoneyIn
    var shade = 0
    val fills = creditors.map { (m, _) -> if (m.isMe) C.Brass else blue.copy(alpha = (1f - 0.22f * shade++).coerceAtLeast(0.4f)) }
    val check = C.Evergreen
    Box(modifier, contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val stroke = size.minDimension * 0.14f
            val inset = stroke / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            val style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Butt)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = style)
            if (total > 0f) {
                val gap = if (creditors.size > 1) 4f else 0f
                var start = -90f
                creditors.forEachIndexed { i, (_, amt) ->
                    val sweep = 360f * (amt / total)
                    drawArc(fills[i], start + gap / 2, ((sweep - gap) * progress).coerceAtLeast(0f), false, topLeft, arcSize, style = style)
                    start += sweep
                }
            }
        }
        if (total == 0f) Icon(Ic.Check, str(R.string.all_settled), tint = check, modifier = Modifier.size(22.dp))
        else Icon(Ic.Settle, str(R.string.share_of_what_each_person_gets), tint = C.Muted, modifier = Modifier.size(20.dp))
    }
}


// ---------------------------------------------------------------- Budget

/** This month's spend by category for Just me: tile, name, thin forest bar, amount; Insights beside the heading. */
@Composable
private fun JustMeWhere(expenses: List<ExpenseEntity>, onInsights: () -> Unit, modifier: Modifier = Modifier) {
    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val cats = remember(expenses, monthStart) {
        expenses.filter { it.createdAt >= monthStart }.groupBy { it.mainCategory.id }
            .mapValues { (_, l) -> l.sumOf { it.amount } }.toList().sortedByDescending { it.second }.take(5)
    }
    if (cats.isEmpty()) return
    val top = cats.first().second.coerceAtLeast(1L)
    val total = cats.sumOf { it.second }.coerceAtLeast(1L)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(str(R.string.where_it_went), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f).semantics { heading() })
            Text(
                str(R.string.insights), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button, onClick = onInsights).padding(horizontal = 6.dp),
            )
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
            cats.forEachIndexed { i, (cat, v) ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    CategoryTile(cat, size = 40)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(Categories.main(cat)?.name ?: str(R.string.other), style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 1)
                        Box(Modifier.padding(top = 5.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Stone)) {
                            Box(Modifier.fillMaxWidth((v.toFloat() / total).coerceIn(0.03f, 1f)).height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Forest))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    MoneyText(v, T.amountRow.copy(fontSize = 14.sp), Modifier.widthIn(min = 70.dp))
                }
            }
        }
    }
}

@Composable
fun BudgetCard(spend: Long, budget: Long, modifier: Modifier = Modifier, onEdit: () -> Unit) {
    val used = spend.toFloat() / budget.coerceAtLeast(1)
    val bar = remember { Animatable(0f) }
    LaunchedEffect(used) { bar.animateTo(used.coerceAtMost(1f), tween(Dur.Count, Dur.Lead, EaseStandard)) }
    val warn = used >= 0.8f
    val left = budget - spend
    Column(
        modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl)).background(C.Surface)
            .clickable(onClickLabel = str(R.string.change_budget), onClick = onEdit).padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Overline(stringResource(R.string.budget), Modifier.weight(1f))
            Text(str(R.string.x_used, (used * 100).toInt()), style = T.meta.copy(fontWeight = FontWeight.Medium, color = if (warn) C.WarningText else C.Muted))
            Spacer(Modifier.width(8.dp))
            Icon(Ic.Edit, str(R.string.change_budget), tint = C.Muted, modifier = Modifier.size(16.dp))
        }
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
            FitText(Money.format(spend), T.amount, Modifier.weight(1f, fill = false))
            Spacer(Modifier.width(6.dp))
            Text(str(R.string.of_x, Money.format(budget)).trim(), style = T.meta.copy(fontFeatureSettings = "tnum"), modifier = Modifier.padding(bottom = 3.dp))
        }
        Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(C.Track)) {
            Box(Modifier.fillMaxWidth(bar.value).fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(if (warn) C.Ember else C.Brass))
        }
        if (warn) {
            Row(
                Modifier.padding(top = 12.dp).clip(RoundedCornerShape(Radius.md)).background(C.Warning).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ic.Info, null, tint = C.WarningText, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (used >= 1f) str(R.string.over_budget_by_x, Money.format(-left)) else str(R.string.heads_up_x_remaining_in_budget, Money.format(left)),
                    style = T.meta.copy(color = C.WarningText, fontWeight = FontWeight.Medium),
                )
            }
        } else {
            Text(str(R.string.x_remaining_in_budget, Money.format(left)), style = T.meta, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun BudgetDialog(current: Long?, onDismiss: () -> Unit, onSave: (Long?) -> Unit) {
    var text by rememberSaveable { mutableStateOf(current?.let { Money.toInput(it) } ?: "") }
    SplitrDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.group_budget),
        message = stringResource(R.string.get_an_alert_when_group_spending),
        icon = Ic.Budget,
        confirm = stringResource(R.string.save), onConfirm = { onSave(Money.parse(text)?.takeIf { it > 0 }) },
        extra = if (current != null) str(R.string.remove_budget) else null,
        onExtra = { onSave(null) },
    ) {
        Field(stringResource(R.string.budget_amount), text, { v -> if (v.all { it.isDigit() || it == '.' }) text = v }, Modifier.fillMaxWidth(), placeholder = str(R.string.budget_placeholder), numeric = true)
    }
}

/** Opens the phone's contact picker and hands back the chosen name. No contacts permission needed. */
@Composable
fun rememberContactPicker(onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            val name = runCatching {
                context.contentResolver.query(uri, arrayOf(android.provider.ContactsContract.Contacts.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull()
            if (name.isNullOrBlank()) problem = R.string.contact_name_unreadable else onPicked(name.trim())
        }
    }
    problem?.let { message ->
        SplitrDialog(
            onDismiss = { problem = null },
            title = stringResource(R.string.contacts_unavailable),
            message = stringResource(message),
            confirm = stringResource(R.string.enter_name_manually),
            onConfirm = { problem = null },
            dismiss = null,
        )
    }
    return {
        try {
            launcher.launch(null)
        } catch (_: android.content.ActivityNotFoundException) {
            problem = R.string.contact_picker_unavailable
        } catch (_: SecurityException) {
            problem = R.string.contact_picker_unavailable
        }
    }
}


@Composable
private fun ActionChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.minimumInteractiveComponentSize().height(38.dp).softShadow(RoundedCornerShape(Radius.md)).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = T.label)
    }
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun GroupsPreview() = SplitrTheme {
    GroupsScreen(PreviewData.data, previewActions(), onFriendSplit = {}, onJustMe = {}, onUnhide = {})
}

@SplitrPreviews
@Composable
private fun GroupsEmptyPreview() = SplitrTheme {
    GroupsScreen(PreviewData.empty, previewActions(), onFriendSplit = {}, onJustMe = {}, onUnhide = {})
}

@SplitrPreviews
@Composable
private fun NewGroupPreview() = SplitrTheme {
    NewGroupScreen(onBack = {}, onCreate = { _, _, _, _, _ -> })
}

@SplitrPreviews
@Composable
private fun GroupDetailPreview() = SplitrTheme {
    GroupScreen(PreviewData.data, PreviewData.GROUP_ID, previewActions(), PreviewOps)
}

/** One of the four equal tools under the group's card: an icon over a short label. */
@Composable
private fun LineHint(title: String, note: String, onAction: () -> Unit, modifier: Modifier = Modifier, onDismiss: () -> Unit) {
    // One line on the paper with the honey star (v1.32), so the expenses start sooner; the whole line opens it
    Row(
        modifier.fillMaxWidth().background(C.Porcelain).clip(RoundedCornerShape(Radius.sm)).clickable(role = Role.Button, onClick = onAction).padding(start = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Star4, null, tint = C.Brass, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            androidx.compose.ui.text.buildAnnotatedString {
                pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold)); append(title); pop()
                append(" "); append(note)
            },
            style = T.body.copy(color = C.Ink), modifier = Modifier.weight(1f).padding(vertical = 12.dp),
        )
        Box(
            Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).spokenAs(str(R.string.dismiss)).clickable(role = Role.Button, onClickLabel = str(R.string.dismiss), onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Close, null, tint = C.Muted, modifier = Modifier.size(14.dp)) }
    }
}

/**
 * Group hints as a stack: the top card in front, the edges of up to two more peeking out below it,
 * narrower each time, and a quiet "1 of 3". Swiping the top card sideways dismisses it and the next
 * one slides up into its place.
 */
@Composable
private fun HintStack(
    top: Int, total: Int, onSwipe: (Int) -> Unit, shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier, content: @Composable (Int) -> Unit,
) {
    val behind = (total - 1).coerceIn(0, 2)
    val peek by animateDpAsState((8 * behind).dp, tween(Dur.Medium), label = "peek")
    val scope = rememberCoroutineScope()
    val dx = remember(top) { Animatable(0f) }
    val gone = with(LocalDensity.current) { 120.dp.toPx() }
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(bottom = peek)) {
            // Back to front: each card behind is a little narrower and shows a little lower
            for (k in behind downTo 1) {
                Box(
                    Modifier.matchParentSize().padding(horizontal = (12 * k).dp).offset(y = (8 * k).dp)
                        .clip(shape).background(C.Stone).border(1.dp, C.Line, shape)
                        .graphicsLayer { alpha = if (k == 1) 1f else 0.7f },
                )
            }
            androidx.compose.animation.AnimatedContent(
                top,
                transitionSpec = {
                    (slideInVertically(tween(Dur.Medium)) { it / 4 } + fadeIn(tween(Dur.Medium))) togetherWith fadeOut(tween(Dur.Quick))
                },
                label = "hint",
            ) { h ->
                Box(
                    Modifier.graphicsLayer {
                        translationX = if (h == top) dx.value else 0f
                        alpha = if (h == top) 1f - (kotlin.math.abs(dx.value) / (gone * 2)).coerceIn(0f, 0.6f) else 1f
                    }.draggable(
                        rememberDraggableState { d -> scope.launch { dx.snapTo(dx.value + d) } },
                        Orientation.Horizontal,
                        onDragStopped = { v ->
                            if (kotlin.math.abs(dx.value) > gone || kotlin.math.abs(v) > 2000f) {
                                dx.animateTo(if (dx.value < 0) -gone * 3 else gone * 3, tween(Dur.Quick))
                                onSwipe(h)
                            } else dx.animateTo(0f, tween(Dur.Quick))
                        },
                    ),
                ) { content(h) }
            }
        }
        // No "1 of 3" under the stack: it read as a step count. The cards peeking behind say there's more
    }
}

/**
 * How far through its payments a group is: one segment per payment, filled for those made. Past
 * eight payments it becomes one continuous bar.
 */
@Composable
fun PaymentsProgress(made: Int, left: Int, fill: Color, track: Color, modifier: Modifier = Modifier) {
    val total = made + left
    if (total <= 0) return
    if (total > 8) {
        Box(modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(track).clearAndSetSemantics { }) {
            Box(Modifier.fillMaxWidth(made.toFloat() / total).fillMaxHeight().clip(RoundedCornerShape(50)).background(fill))
        }
    } else {
        Row(modifier.fillMaxWidth().height(6.dp).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(total) { i -> Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(50)).background(if (i < made) fill else track)) }
        }
    }
}

// ---------------------------------------------------------------- A new group, nothing spent yet

/** Two likely first expenses for a kind of group: label, icon, title to start with, category. */
internal fun starters(group: GroupEntity): List<Triple<String, String, String>> {
    val preset = GroupPresets.resolve(group.icon, group.name)
    // (chip label, the title it fills in, category); three per kind, as chips (v1.30)
    return when (preset.type) {
        GroupPresets.TRIPS -> listOf(
            Triple(str(R.string.starter_cab), "", "cabs_rideshare"),
            Triple(str(R.string.starter_hotel_title), str(R.string.starter_hotel_title), "hotels_stays"),
            Triple(str(R.string.starter_dinner), str(R.string.starter_dinner), "dining_out"),
        )
        "Living & home" -> listOf(
            Triple(str(R.string.starter_rent_title), str(R.string.starter_rent_title), "rent"),
            Triple(str(R.string.starter_groceries_title), str(R.string.starter_groceries_title), "groceries"),
            Triple(str(R.string.starter_electricity), str(R.string.starter_electricity), "electricity"),
        )
        "Food, drinks & hangouts" -> listOf(
            Triple(str(R.string.starter_food_short), "", "dining_out"),
            Triple(str(R.string.starter_drinks_short), "", "drinks_nightlife"),
            Triple(str(R.string.starter_coffee), str(R.string.starter_coffee), "coffee_bakery"),
        )
        else -> listOf(
            Triple(str(R.string.starter_tickets), "", "movies_shows"),
            Triple(str(R.string.starter_gift_title), str(R.string.starter_gift_title), "gifts"),
            Triple(str(R.string.starter_food_short), "", "dining_out"),
        )
    }
}

/** A starter chip that opens New group with this kind picked: the kind's own disc colours. */
@Composable
private fun presetStarter(label: String, presetId: String, onClick: () -> Unit): Starter {
    val p = GroupPresets.of(presetId)
    val dark = app.splitr.ui.theme.ThemeState.dark
    return Starter(
        label, GroupPresetIcons.of(presetId),
        p?.let { Color(if (dark) it.nightBg else it.bg) } ?: C.EvergreenTint, p?.let { Color(if (dark) it.nightInk else it.ink) } ?: C.Evergreen, onClick,
    )
}

/** Your own face for the pictures: name and colour from your member row in any space. */
@Composable
internal fun meFace(data: AppData): Pair<String, Int> =
    data.groups.firstNotNullOfOrNull { g -> data.me(g.id) }?.let { it.name to it.colorIndex } ?: (str(R.string.you) to 0)

/**
 * Just me with nothing logged (canvas J1): receipts, a line, and Coffee, Groceries and Rent, which
 * open Add expense with the title and category set. Built on the app's one EmptyState (v1.30).
 */
@Composable
private fun JustMeEmpty(modifier: Modifier = Modifier, onStart: (title: String, category: String) -> Unit) {
    val starts = listOf(
        Triple(str(R.string.starter_coffee), "coffee_bakery", C.Stone to C.Ink),
        Triple(str(R.string.starter_groceries_title), "groceries", C.EvergreenTint to C.Forest),
        Triple(str(R.string.starter_rent_title), "rent", C.BrassTint to C.Ink),
    )
    EmptyState(
        stringResource(R.string.just_me_empty_title), str(R.string.just_me_empty_body), modifier,
        starters = starts.map { (label, cat, tone) -> Starter(label, CategoryIcons.of(cat), tone.first, tone.second) { onStart(label, cat) } },
    ) { ArtReceipts() }
}
