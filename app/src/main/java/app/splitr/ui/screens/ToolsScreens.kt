package app.splitr.ui.screens

import app.splitr.ui.components.softEdges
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
import app.splitr.ui.components.showWhenChosen
import app.splitr.ui.components.Notices
import app.splitr.data.capFirst
import app.splitr.data.ExpenseEntity
import androidx.compose.ui.text.style.TextOverflow
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.fadingHorizontalScroll
import androidx.compose.ui.semantics.semantics

import androidx.compose.ui.semantics.heading
import androidx.compose.runtime.mutableIntStateOf

import app.splitr.ui.PreviewOps
import app.splitr.str
import app.splitr.pluralStr
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.contentDescription
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.splitr.SplitrOps
import app.splitr.ui.components.navBarBottom
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Gutter
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.Money
import app.splitr.data.friendlyDay
import app.splitr.data.mainCategory
import app.splitr.data.plural
import app.splitr.data.sub
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.EmptyNote
import app.splitr.ui.components.Field
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.Overline
import app.splitr.ui.components.SelectChip
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------- History

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(data: AppData, groupId: Long, vm: SplitrOps, actions: Actions) {
    val group = data.group(groupId)
    val log by remember(groupId) { vm.activity(groupId) }.collectAsStateWithLifecycle(emptyList())
    val time = remember { SimpleDateFormat("h:mm a", Locale.ENGLISH) }
    // All, expenses, payments or other changes
    // Opened from the "Settled this month" story across all groups: start on payments
    var kind by rememberSaveable { mutableIntStateOf(if (groupId < 0) 2 else 0) }
    val shown = log.filter { a ->
        when (kind) {
            1 -> a.kind == "added" || a.kind == "deleted"
            2 -> a.kind == "paid"
            3 -> a.kind != "added" && a.kind != "deleted" && a.kind != "paid"
            else -> true
        }
    }
    val logState = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(
        Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().softEdges(logState),
        state = logState,
        contentPadding = PaddingValues(start = Gutter, end = Gutter, top = Space.xs, bottom = navBarBottom()),
    ) {
        item { TopBar(stringResource(R.string.activity), subtitle = group?.let { data.titleOf(it) } ?: str(R.string.all_groups).takeIf { groupId < 0 }, onLeading = actions::back) }
        if (log.isNotEmpty()) item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(R.string.all, R.string.expenses, R.string.payments, R.string.changes).forEachIndexed { i, res ->
                    SelectChip(stringResource(res), kind == i, { kind = i })
                }
            }
        }
        if (log.isNotEmpty() && shown.isEmpty()) item {
            Text(stringResource(R.string.nothing_of_this_kind_yet), style = T.meta, modifier = Modifier.padding(top = 24.dp))
        }
        if (log.isEmpty()) item {
            EmptyState(stringResource(R.string.no_activity_yet), str(R.string.every_expense_edit_settlement_and_sync), Modifier.padding(top = 40.dp)) { ArtTimeline() }
        }
        val byDay = shown.groupBy { friendlyDay(it.at, "EEE, d MMM yyyy") }
        byDay.entries.forEachIndexed { di, (d, list) ->
            // The day stays pinned at the top while its entries scroll under it
            stickyHeader(key = "sh${d}") {
                Text(
                    d, style = T.label.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.fillMaxWidth().background(C.Porcelain).padding(top = 20.dp, bottom = 10.dp).semantics { heading() },
                )
            }
            item(key = "h${d}") {
                Column(Modifier.rise(di.coerceAtMost(6) * 60)) {
                    ListPanel(list, inset = 0.dp) { a, _ ->
                        // A round tile per kind (the canvas): mint for payments, coral for deletions, stone otherwise
                        val (icon, ink, tile) = when (a.kind) {
                            "added" -> Triple(Ic.Plus, C.Ink, C.Stone)
                            "edited" -> Triple(Ic.Edit, C.Ink, C.Stone)
                            "deleted" -> Triple(Ic.Trash, C.EmberText, C.EmberTint)
                            "paid" -> Triple(Ic.Check, C.MoneyIn, C.MoneyInTint)
                            "member" -> Triple(Ic.UsersPlus, C.Ink, C.Stone)
                            "budget" -> Triple(Ic.Pie, C.BrassText, C.BrassTint)
                            "synced", "joined" -> Triple(Ic.Sync, C.Ink, C.Stone)
                            "undo" -> Triple(Ic.Replay, C.Ink, C.Stone)
                            else -> Triple(Ic.Dots, C.Ink, C.Stone)
                        }
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(tile), contentAlignment = Alignment.Center) {
                                Icon(icon, null, tint = ink, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(a.text, style = T.bodyStrong.copy(fontSize = 14.sp))
                                // Across all groups, each entry says which group it's from
                                val where = if (groupId < 0) data.group(a.groupId)?.let { data.titleOf(it) } else null
                                // A payment says how it was made ("by UPI"), found from the payment it records
                                val how = if (a.kind == "paid") data.allSettlements.filter { it.groupId == a.groupId && kotlin.math.abs(it.createdAt - a.at) < 10_000 && a.text.contains(Money.format(it.amount)) }
                                    .minByOrNull { kotlin.math.abs(it.createdAt - a.at) }?.method?.let { paidHow(it) } else null
                                Text(listOfNotNull(where, time.format(Date(a.at)), how).joinToString(", "), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
                            }
                            // Undo a payment, or bring a deleted expense back, from here (the canvas)
                            if (a.kind == "paid" || a.kind == "deleted") {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    Modifier.minimumInteractiveComponentSize().height(32.dp).clip(RoundedCornerShape(4.dp)).background(C.Stone)
                                        .clickable(role = Role.Button) {
                                            vm.undoFromActivity(a) { found -> if (!found) Notices.error(str(R.string.nothing_to_undo_here)) }
                                        }.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Text(if (a.kind == "paid") str(R.string.undo) else str(R.string.restore), style = T.small.copy(fontWeight = FontWeight.SemiBold)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Search & filters

private enum class When(@androidx.annotation.StringRes val labelRes: Int, private val fallback: String) {
    Any(R.string.any_time, "Any time"),
    Month(R.string.this_month_2, "This month"),
    Days30(R.string.last_30_days, "Last 30 days"),
    Year(R.string.this_year, "This year");

    val label: String get() = str(labelRes).ifEmpty { fallback }
}

@Composable
fun SearchScreen(data: AppData, initialGroup: Long, actions: Actions) {
    var query by rememberSaveable { mutableStateOf("") }
    var groupId by rememberSaveable { mutableLongStateOf(initialGroup) }
    val cats = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { mutableStateListOf<String>().apply { addAll(it) } },
        ),
    ) { mutableStateListOf<String>() }
    var minText by rememberSaveable { mutableStateOf("") }
    var maxText by rememberSaveable { mutableStateOf("") }
    var period by rememberSaveable { mutableStateOf(When.Any) }
    var payer by rememberSaveable { mutableStateOf<String?>(null) } // "me" or a member name
    // Filters start hidden; the filter button (with a count badge) opens them.
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    val from = remember(period) {
        val c = Calendar.getInstance()
        when (period) {
            When.Any -> 0L
            When.Days30 -> c.timeInMillis - 30L * 24 * 3600 * 1000
            When.Month -> c.apply {
                set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            When.Year -> c.apply {
                set(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
    }
    // A minimum above the maximum is read the other way round instead of matching nothing
    val minIn = Money.parse(minText)
    val maxIn = Money.parse(maxText)
    val (min, max) = if (minIn != null && maxIn != null && minIn > maxIn) maxIn to minIn else minIn to maxIn
    val scope = if (groupId < 0) data.expenses else data.expensesOf(groupId)
    val payerNames = scope.flatMap { e -> data.payersOf(e).keys }.mapNotNull { id -> data.member(id)?.let { if (it.isMe) null else it.name } }.distinct().sorted()
    val results = scope.filter { e ->
        data.expenseMatches(e, query) &&
            (cats.isEmpty() || e.mainCategory.id in cats) &&
            (min == null || e.amount >= min) && (max == null || e.amount <= max) &&
            e.createdAt >= from &&
            when (payer) {
                null -> true
                "me" -> data.payersOf(e).keys.any { id -> data.member(id)?.isMe == true }
                else -> data.payersOf(e).keys.any { id -> data.member(id)?.let { !it.isMe && it.name == payer } == true }
            }
    }.sortedByDescending { it.createdAt }
    val filterCount = cats.size + (if (min != null) 1 else 0) + (if (max != null) 1 else 0) + (if (period != When.Any) 1 else 0) + (if (payer != null) 1 else 0)

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(
        Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().imePadding().softEdges(listState),
        state = listState,
        contentPadding = PaddingValues(start = Gutter, end = Gutter, top = Space.xs, bottom = navBarBottom(40.dp)),
    ) {
        item {
            // Back and the search field on one row, the filter button after (the canvas)
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleIconButton(Ic.Back, str(R.string.back), actions::back)
                Spacer(Modifier.width(10.dp))
                SearchField(query, { query = it }, focus, Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(if (showFilters) C.ChipOn else C.Surface)
                            .clickable(role = Role.Button, onClickLabel = if (showFilters) str(R.string.hide_filters) else str(R.string.show_filters)) { showFilters = !showFilters },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Ic.Filter, str(R.string.filters), tint = if (showFilters) C.OnChip else C.Ink, modifier = Modifier.size(20.dp)) }
                    if (filterCount > 0) {
                        Box(
                            Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(C.Brass),
                            contentAlignment = Alignment.Center,
                        ) { Text("${filterCount}", style = T.caption.copy(fontWeight = FontWeight.Bold, color = C.OnBrass)) }
                    }
                }
            }
        }
        // Never a blank start: the titles you log most, one tap to search for them
        if (query.isBlank() && !showFilters) {
            val suggestions = app.splitr.data.TripHints.recentTitles(scope, window = 120, limit = 6)
            if (suggestions.isNotEmpty()) item {
                Column(Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.try_searching), style = T.label.copy(color = C.Muted), modifier = Modifier.padding(bottom = 8.dp))
                    Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggestions.forEach { r -> SelectChip(r.title, false, { query = r.title }) }
                    }
                }
            }
        }
        // Where to look stays in view; the rest of the filters open with the filter button
        if (!showFilters) item {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip(str(R.string.all_spaces), groupId < 0, { groupId = -1 })
                (data.pickable + listOfNotNull(data.personal)).forEach { g -> SelectChip(data.titleOf(g), groupId == g.id, { groupId = g.id }, Modifier.showWhenChosen(groupId == g.id)) }
            }
        }
        if (showFilters) {
            item {
                Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterRow(str(R.string.space)) {
                        FilterChip(str(R.string.all_spaces), groupId < 0) { groupId = -1 }
                        (data.pickable + listOfNotNull(data.personal)).forEach { g -> FilterChip(data.titleOf(g), groupId == g.id) { groupId = g.id } }
                    }
                    FilterRow(str(R.string.category)) {
                        Categories.mains.forEach { c -> FilterChip(c.short, c.id in cats) { if (c.id in cats) cats.remove(c.id) else cats.add(c.id) } }
                    }
                    FilterRow(str(R.string.paid_by)) {
                        FilterChip(str(R.string.anyone), payer == null) { payer = null }
                        FilterChip(str(R.string.you), payer == "me") { payer = "me" }
                        payerNames.forEach { n -> FilterChip(n, payer == n) { payer = n } }
                    }
                    FilterRow(str(R.string.date_range)) { When.values().forEach { w -> FilterChip(w.label, period == w) { period = w } } }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Field(stringResource(R.string.min), minText, { v -> if (v.all { it.isDigit() || it == '.' }) minText = v }, Modifier.weight(1f), placeholder = "0", numeric = true)
                        Field(stringResource(R.string.max), maxText, { v -> if (v.all { it.isDigit() || it == '.' }) maxText = v }, Modifier.weight(1f), placeholder = str(R.string.any), numeric = true)
                    }
                }
            }
        }
        // "0 expenses · ₹0 in all" above "No matching expenses" said it twice
        if (results.isNotEmpty()) item {
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(pluralStr(R.plurals.n_expenses, results.size), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                Text(str(R.string.x_in_all, Money.format(results.sumOf { it.amount })), style = T.label.copy(color = C.Muted, fontFeatureSettings = "tnum"))
            }
        }
        if (results.isEmpty()) item(key = "empty") {
            if (data.expenses.isEmpty()) {
                // Centered in the space below the search bar (above the keyboard when it's open)
                app.splitr.ui.components.CenteredEmptyItem(listState, "empty") {
                    EmptyState(stringResource(R.string.nothing_to_search_yet), str(R.string.once_you_add_expenses_you_can), Modifier.padding(vertical = 24.dp)) { ArtSearch() }
                }
            } else {
                // A narrowed space counts as a filter too: one tap looks everywhere again
                val filtered = filterCount > 0 || groupId >= 0
                EmptyState(
                    stringResource(R.string.no_matching_expenses), str(R.string.try_adjusting_your_search_query_or), Modifier.padding(top = 24.dp),
                    starters = if (filtered) listOf(Starter(str(R.string.clear_filters), Ic.Filter, C.EvergreenTint, C.Forest) {
                        cats.clear(); minText = ""; maxText = ""; period = When.Any; payer = null; groupId = -1
                    }) else emptyList(),
                ) { ArtSearch() }
            }
        }
        if (results.isNotEmpty()) item(key = "results") {
            ListPanel(results, inset = 0.dp) { e, _ ->
                SearchRow(data, e, query, showGroup = groupId < 0) { actions.editExpense(e.groupId, e.id) }
            }
        }
    }
}

/** The search box: a white rounded field with the icon, the query, and a round clear button. */
@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit, focus: FocusRequester, modifier: Modifier = Modifier) {
    val searchLabel = str(R.string.search_expenses_categories_groups)
    Row(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface).padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Search, null, tint = C.Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query, onValueChange = onQuery, singleLine = true,
            textStyle = T.body.copy(fontSize = 15.sp, color = C.Ink), cursorBrush = SolidColor(C.Evergreen),
            modifier = Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = searchLabel },
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) Text(str(R.string.search_expenses), style = T.body.copy(fontSize = 15.sp, color = C.Muted))
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) Box(
            // Named, not just actionable: TalkBack read it as an unlabelled "Button"
            Modifier.minimumInteractiveComponentSize().clickable(role = Role.Button, onClickLabel = str(R.string.clear_search)) { onQuery("") }
                .semantics { contentDescription = str(R.string.clear_search) },
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
                Icon(Ic.Close, null, tint = C.Ink, modifier = Modifier.size(14.dp))
            }
        }
    }
}

/** One result (the canvas): category tile, the title with the match in honey, "Goa trip, Wed 26 Nov, Rhea paid", the amount. */
@Composable
private fun SearchRow(data: AppData, e: ExpenseEntity, query: String, showGroup: Boolean, onClick: () -> Unit) {
    val day = remember(e.createdAt) { SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date(e.createdAt)) }
    val payer = data.member(e.paidBy)
    val paid = when {
        data.isPersonal(e.groupId) -> null
        data.isMultiPayer(e) -> str(R.string.multi_payer)
        payer?.isMe == true -> str(R.string.you_paid_lower)
        else -> str(R.string.x_paid_lower, payer?.name ?: str(R.string.someone))
    }
    val honey = C.BrassTint
    val title = remember(e.title, query, honey) { highlight(e.title.capFirst(), query, honey) }
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        app.splitr.ui.screens.CategoryTile(e.sub.id, size = 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(if (showGroup) data.titleOf(e.groupId) else null, day, paid).joinToString(", "),
                style = T.small.copy(color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        MoneyText(e.amount, T.amountRow.copy(fontSize = 14.sp))
    }
}

/** The text with every match of [query] (any case) on a honey mark. */
private fun highlight(text: String, query: String, mark: Color): androidx.compose.ui.text.AnnotatedString {
    val q = query.trim()
    if (q.isEmpty()) return androidx.compose.ui.text.AnnotatedString(text)
    return androidx.compose.ui.text.buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            val at = text.indexOf(q, i, ignoreCase = true)
            if (at < 0) { append(text.substring(i)); break }
            append(text.substring(i, at))
            pushStyle(androidx.compose.ui.text.SpanStyle(background = mark))
            append(text.substring(at, at + q.length))
            pop()
            i = at + q.length
        }
    }
}

@Composable
private fun FilterRow(label: String, chips: @Composable () -> Unit) {
    Column {
        Overline(label, Modifier.padding(bottom = 8.dp))
        Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
    }
}

@Composable
private fun FilterChip(label: String, on: Boolean, onClick: () -> Unit) = SelectChip(label, on, onClick)

@Suppress("unused")
private val keep: ImageVector? = null

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun SearchPreview() = SplitrTheme {
    SearchScreen(PreviewData.data, PreviewData.GROUP_ID, previewActions())
}

@SplitrPreviews
@Composable
private fun HistoryPreview() = SplitrTheme {
    HistoryScreen(PreviewData.data, PreviewData.GROUP_ID, PreviewOps, previewActions())
}

/** "by UPI", "in cash", "another way", or null when not known. */
private fun paidHow(method: String): String? = when (method) {
    "upi" -> str(R.string.by_upi_lower)
    "cash" -> str(R.string.in_cash_lower)
    "other" -> str(R.string.another_way_lower)
    else -> null
}
