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
import app.splitr.ui.components.PersonAvatar
import app.splitr.ui.components.RollingMoney
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import app.splitr.ui.components.fadingHorizontalScroll
import app.splitr.ui.components.Dur
import app.splitr.ui.components.rememberReduceMotion
import app.splitr.ui.components.rememberHaptics

import androidx.compose.foundation.layout.WindowInsets
import app.splitr.data.capFirst
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.Brush
import app.splitr.ui.components.Notices
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.draw.alpha
import app.splitr.ui.components.CleanHeader
import app.splitr.ui.components.navBarSpace
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.softShadow
import app.splitr.ui.components.entrance
import app.splitr.ui.theme.ThemeState
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import app.splitr.str
import app.splitr.pluralStr
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import app.splitr.data.summarizePayers
import app.splitr.data.likeForLikeEnd
import app.splitr.data.friendlyDay
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Gutter
import app.splitr.data.plural
import androidx.compose.runtime.State
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.ExpenseEntity
import app.splitr.data.Money
import app.splitr.data.Periods
import app.splitr.data.TripHints
import app.splitr.data.GroupPresets
import app.splitr.data.mainCategory
import app.splitr.data.sub
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.Chip
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.EaseStandard
import app.splitr.ui.components.EmptyNote
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.components.FitText
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.ListPanelRow
import app.splitr.ui.components.Overline
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.SelectChip
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.SurfaceCard
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** One bar of the trend: [label] under it (and [sub] for trip days), or just [tick] when there are too many bars for that; [long] when picked. */
private class Bucket(val label: String, val start: Long, val end: Long, val sub: String = "", val long: String = label, val tick: String = label)
/** [compareLabel] finishes "₹X more than …": "Nov", "the prior 7 days" (no "vs": it read "more than vs Nov"). */
private class Period(val title: String, val buckets: List<Bucket>, val prevStart: Long, val prevEnd: Long, val compareLabel: String, val heading: String) {
    val start get() = buckets.first().start
    val end get() = buckets.last().end
}

/** Periods: 7 days, a month, 3 months, and (for a trip) the whole trip. */
private const val WEEK = Periods.WEEK
private const val MONTH = Periods.MONTH
private const val QUARTER = Periods.QUARTER
private const val TRIP = 3
/** No period picked by hand: the latest one with spending. */
private const val LATEST = -1

private fun cal(): Calendar = Calendar.getInstance()
private fun Calendar.startOfDay(): Calendar = apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }

/** The period [back] steps before the current one (0). */
private fun period(range: Int, back: Int): Period {
    fun Calendar.plus(field: Int, n: Int) = (clone() as Calendar).apply { add(field, n) }
    val now = System.currentTimeMillis()
    // The current period is only partly gone, so it's compared with the same span of the one before; a past one with all of it
    fun prevEnd(start: Long, prevStart: Long) = if (back > 0) start else likeForLikeEnd(start, now, prevStart)
    return when (range) {
        WEEK -> {
            val last = cal().startOfDay().plus(Calendar.DAY_OF_YEAR, -7 * back)
            val fmt = SimpleDateFormat("EEE", Locale.getDefault())
            val long = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
            val buckets = (6 downTo 0).map { d ->
                val c = last.plus(Calendar.DAY_OF_YEAR, -d)
                Bucket(fmt.format(c.time), c.timeInMillis, c.plus(Calendar.DAY_OF_YEAR, 1).timeInMillis, long = long.format(c.time))
            }
            val s = buckets.first().start
            val title = if (back == 0) str(R.string.last_7_days) else app.splitr.ui.components.tripRange(s, last.timeInMillis) + last.otherYear()
            Period(title, buckets, last.plus(Calendar.DAY_OF_YEAR, -13).timeInMillis, s, str(R.string.the_prior_7_days), str(R.string.day_by_day))
        }
        MONTH -> {
            val first = cal().startOfDay().apply { set(Calendar.DAY_OF_MONTH, 1) }.plus(Calendar.MONTH, -back)
            val next = first.plus(Calendar.MONTH, 1)
            val dayFmt = SimpleDateFormat("d MMM", Locale.getDefault())
            val buckets = ArrayList<Bucket>()
            var s = first
            var w = 1
            while (s < next) {
                val e = minOf(s.plus(Calendar.DAY_OF_YEAR, 7), next)
                buckets += Bucket("W${w}", s.timeInMillis, e.timeInMillis, long = "${str(R.string.week_x, w)}, ${dayFmt.format(s.time)} – ${dayFmt.format(java.util.Date(e.timeInMillis - 1))}")
                s = e; w++
            }
            val prev = first.plus(Calendar.MONTH, -1)
            Period(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(first.time), buckets, prev.timeInMillis, prevEnd(first.timeInMillis, prev.timeInMillis),
                SimpleDateFormat("MMM", Locale.getDefault()).format(prev.time), str(R.string.week_by_week))
        }
        else -> {
            val fmt = SimpleDateFormat("MMM", Locale.getDefault())
            val long = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            val lastMonth = cal().startOfDay().apply { set(Calendar.DAY_OF_MONTH, 1) }.plus(Calendar.MONTH, -3 * back)
            val buckets = (2 downTo 0).map { m ->
                val s = lastMonth.plus(Calendar.MONTH, -m)
                Bucket(fmt.format(s.time), s.timeInMillis, s.plus(Calendar.MONTH, 1).timeInMillis, long = long.format(s.time))
            }
            val prevStart = lastMonth.plus(Calendar.MONTH, -5).timeInMillis
            Period("${buckets.first().label} – ${buckets.last().label}${lastMonth.otherYear()}", buckets, prevStart, prevEnd(buckets.first().start, prevStart),
                str(R.string.the_prior_3_months), str(R.string.month_by_month))
        }
    }
}

/** " 2025" for a date outside this year, so an old period isn't taken for a recent one. */
private fun Calendar.otherYear(): String = get(Calendar.YEAR).let { if (it == cal().get(Calendar.YEAR)) "" else " $it" }

/**
 * The whole trip, one bar per day. What was paid before the first day or after the last one
 * ([firstAt] and [lastAt]: the first and last expense) gets a single bar at that end.
 */
private fun tripPeriod(days: List<TripHints.TripDay>, name: String, firstAt: Long, lastAt: Long): Period {
    fun nextDay(at: Long) = cal().apply { timeInMillis = at; startOfDay(); add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
    val short = SimpleDateFormat("EEE d", Locale.getDefault())
    val long = SimpleDateFormat("EEE d MMM", Locale.getDefault())
    val lastDay = cal().apply { timeInMillis = days.last().start; add(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
    val from = minOf(TripHints.startOfDay(firstAt), days.first().start)
    val until = maxOf(nextDay(lastAt), lastDay)
    val dayOfMonth = SimpleDateFormat("d", Locale.getDefault())
    val daily = days.size <= 31
    val buckets = if (daily) buildList {
        if (from < days.first().start) add(Bucket(str(R.string.before), from, days.first().start, long = str(R.string.before_the_trip), tick = "‹"))
        days.forEachIndexed { index, d ->
            add(Bucket(
                str(R.string.day_x, d.index), d.start, days.getOrNull(index + 1)?.start ?: lastDay,
                sub = short.format(java.util.Date(d.start)),
                long = "${str(R.string.day_x, d.index)}, ${long.format(java.util.Date(d.start))}",
                tick = dayOfMonth.format(java.util.Date(d.start)),
            ))
        }
        if (until > lastDay) add(Bucket(str(R.string.after), lastDay, until, long = str(R.string.after_the_trip), tick = "›"))
    } else {
        val calendar = cal().apply { timeInMillis = from; set(Calendar.DAY_OF_MONTH, 1) }
        val month = SimpleDateFormat("MMM", Locale.getDefault())
        val fullMonth = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val lastMonth = cal().apply { timeInMillis = until - 1 }
        val months = (lastMonth.get(Calendar.YEAR) - calendar.get(Calendar.YEAR)) * 12 +
            lastMonth.get(Calendar.MONTH) - calendar.get(Calendar.MONTH) + 1
        val step = (months + 11) / 12
        buildList {
            while (calendar.timeInMillis < until) {
                val start = calendar.timeInMillis
                val firstMonth = calendar.time
                calendar.add(Calendar.MONTH, step)
                val end = minOf(calendar.timeInMillis, until)
                val endMonth = java.util.Date(end - 1)
                val firstName = fullMonth.format(firstMonth)
                val lastName = fullMonth.format(endMonth)
                val label = if (firstName == lastName) month.format(firstMonth) else "${month.format(firstMonth)}–${month.format(endMonth)}"
                val detail = if (firstName == lastName) firstName else "$firstName – $lastName"
                add(Bucket(label, maxOf(start, from), end, long = detail, tick = month.format(firstMonth)))
            }
        }
    }
    val dates = app.splitr.ui.components.tripRange(days.first().start, days.last().start)
    return Period("$name, $dates", buckets, 0L, 0L, "", str(if (daily) R.string.day_by_day else R.string.month_by_month))
}

/** Strong colours for each avatar colour, for bars and dots (the avatars themselves are pale). */
private fun avatarStrong(i: Int): androidx.compose.ui.graphics.Color = when (Math.floorMod(i, 6)) {
    0 -> C.BrandFill
    1 -> androidx.compose.ui.graphics.Color(if (ThemeState.dark) 0xFFA99BE6 else 0xFF7C6BC4)
    2 -> androidx.compose.ui.graphics.Color(if (ThemeState.dark) 0xFFEFA97E else 0xFFD9895A)
    3 -> androidx.compose.ui.graphics.Color(if (ThemeState.dark) 0xFF86B9E3 else 0xFF4F8FC2)
    4 -> androidx.compose.ui.graphics.Color(if (ThemeState.dark) 0xFFD8C08E else 0xFFB89B5E)
    else -> androidx.compose.ui.graphics.Color(if (ThemeState.dark) 0xFFE2BE84 else 0xFFC99A52)
}

/** Whole rupees, for the hero's small numbers. */
private fun rupees(paise: Long): String = Money.format(paise / 100 * 100)

// PayerSummary and summarizePayers live in data/Model.kt (tested there)

/** What the drill-down sheet is showing: a title, a colour cue and the expenses behind one number. */
private class Drill(
    val title: String, val subtitle: String, val color: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector, val expenses: List<ExpenseEntity>,
    val bySub: Boolean = false, val payer: Boolean = false,
)

private class InsightsTotals(
    val expenses: List<ExpenseEntity>,
    val byBucket: List<List<ExpenseEntity>>,
    val previous: Long,
    val total: Long,
    val share: Long,
)

private fun summarizeInsights(data: AppData, expenses: List<ExpenseEntity>, period: Period): InsightsTotals {
    val inRange = ArrayList<ExpenseEntity>()
    val byBucket = List(period.buckets.size) { ArrayList<ExpenseEntity>() }
    var previous = 0L
    var total = 0L
    var share = 0L
    for (expense in expenses) {
        val date = expense.createdAt
        if (date >= period.prevStart && date < period.prevEnd) previous += expense.amount
        if (date < period.start || date >= period.end) continue
        inRange.add(expense)
        total += expense.amount
        share += data.myShareOfExpense(expense)
        val index = period.buckets.binarySearch { it.start.compareTo(date) }
        val bucket = if (index >= 0) index else -index - 2
        if (bucket >= 0 && date < period.buckets[bucket].end) byBucket[bucket].add(expense)
    }
    return InsightsTotals(inRange, byBucket, previous, total, share)
}

@Composable
fun InsightsScreen(data: AppData, initialGroup: Long, actions: Actions, onJustMe: (() -> Unit)? = null) {
    val asTab = initialGroup < 0
    var scope by rememberSaveable { mutableLongStateOf(initialGroup) }
    val tripGroup = if (scope >= 0) data.group(scope)?.takeIf { GroupPresets.isTrip(it) } else null
    var range by rememberSaveable { mutableIntStateOf(if (tripGroup != null) TRIP else MONTH) }
    val inScope: List<ExpenseEntity> = if (scope < 0) data.expenses else data.expensesOf(scope)
    // The trip's own dates when it has them, as on its page; while it's running, only up to today
    val tripDays = remember(inScope, tripGroup) {
        val g = tripGroup ?: return@remember emptyList()
        val soFar = maxOf(System.currentTimeMillis(), inScope.maxOfOrNull { it.createdAt } ?: 0L)
        TripHints.days(inScope, tripStart = g.tripStart, tripEnd = if (g.tripEnd > soFar) maxOf(g.tripStart, soFar) else g.tripEnd)
    }
    // Whole trip is offered only for a trip with spending; anywhere else it falls back to the month
    val r = if (range == TRIP && tripDays.isEmpty()) MONTH else range
    // How many periods back, picked with the arrows. Until then it's the latest one with spending, so a
    // new month doesn't open on an empty page
    var picked by rememberSaveable { mutableIntStateOf(LATEST) }
    val now = System.currentTimeMillis()
    val latest = remember(r, inScope) { if (r == TRIP) 0 else Periods.latestWithSpending(r, inScope, now) }
    val oldest = remember(r, inScope) { if (r == TRIP) 0 else Periods.oldest(r, inScope, now) }
    val back = if (r == TRIP) 0 else if (picked == LATEST) latest else picked
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val tripTitle = tripGroup?.let(data::titleOf)
    val p = remember(r, back, inScope, tripDays, tripTitle, locale) {
        if (r == TRIP) tripPeriod(tripDays, tripTitle.orEmpty(), inScope.minOf { it.createdAt }, inScope.maxOf { it.createdAt }) else period(r, back)
    }
    val summary = remember(data, inScope, p) { summarizeInsights(data, inScope, p) }
    val inRange = summary.expenses
    val prev = summary.previous
    val total = summary.total
    val values = remember(summary) { summary.byBucket.map { bucket -> bucket.sumOf { it.amount } } }

    var drill by remember { mutableStateOf<Drill?>(null) }
    val still = rememberReduceMotion()
    val grow = remember(r, back, scope, still) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(grow) {
        if (!still) grow.animateTo(1f, tween(Dur.Reveal, Dur.Quick, EaseStandard))
    }

    // Scope chips: groups, 1-on-1 friends, and Just Me
    val scopes = remember(data, initialGroup) {
        (data.listedGroups + data.friends + listOfNotNull(data.personal) + data.groups.filter { it.id == initialGroup })
            .distinctBy { it.id }
    }
    // Nothing to share for an empty period either (v1.28)
    val canShare = scope >= 0 && inScope.isNotEmpty() && !data.isPersonal(scope) && total > 0

    Box(Modifier.fillMaxSize().background(C.Porcelain)) {
        // Nothing recorded at all: the page holds still and the empty state takes the middle of
        // the space below the header; it scrolls on its own if it doesn't fit
        val nothingHere = inScope.isEmpty()
        val pageScroll = rememberScrollState()
        Column(
            Modifier.fillMaxSize().then(if (nothingHere) Modifier else Modifier.verticalScroll(pageScroll))
                .padding(start = 20.dp, end = 20.dp, bottom = navBarSpace(24.dp)).navigationBarsPadding(),
        ) {
            CleanHeader(stringResource(R.string.insights), onBack = if (asTab) null else actions::back, subtitle = if (asTab) null else data.titleOf(scope)) {
                // There once anything's been spent, so the title never moves; faded when this view has
                // nothing to share. Hidden on a fresh install, when there's nothing to export at all (I11)
                if (data.expenses.any { !it.deleted }) CircleIconButton(
                    Ic.Share, str(R.string.share_report),
                    onClick = { if (canShare) actions.share(scope) else Notices.success(str(R.string.pick_a_group_to_share)) },
                    modifier = if (canShare) Modifier else Modifier.alpha(0.4f),
                )
            }
            // No period switch until there's something to chart (v1.30, board 18)
            if (data.expenses.any { !it.deleted }) InsightsControls(
                scopes = scopes.map { it.id to data.titleOf(it) }, scope = scope,
                onScope = { id ->
                    scope = id
                    picked = LATEST
                    val trip = id >= 0 && data.group(id)?.let { GroupPresets.isTrip(it) } == true
                    range = if (trip) TRIP else if (range == TRIP) MONTH else range
                },
                hasTrip = tripDays.isNotEmpty(), range = r,
                onRange = { to ->
                    // Stay around the same dates: from October to the 3 months that hold it
                    picked = if (picked == LATEST || r == TRIP || to == TRIP) LATEST else Periods.stepsBack(to, minOf(p.end - 1, now), now).coerceAtLeast(0)
                    range = to
                },
                modifier = Modifier.padding(top = 16.dp),
            )

            // Which dates, with a step either way; a trip shows all of its own
            if (r != TRIP && inScope.isNotEmpty()) PeriodStepper(
                title = p.title,
                note = if (picked == LATEST && back > 0) when (r) {
                    WEEK -> str(R.string.nothing_in_7_days_showing_x, p.title)
                    MONTH -> str(R.string.nothing_in_x_yet_showing_x, monthName(0), monthName(back))
                    else -> str(R.string.nothing_in_3_months_showing_x, p.title)
                } else null,
                onEarlier = if (back < oldest) ({ picked = back + 1 }) else null,
                onLater = if (back > 0) ({ picked = back - 1 }) else null,
                modifier = Modifier.padding(top = 12.dp),
            )

            val compare = if (prev > 0 && total > 0 && total != prev) {
                val diff = rupees(kotlin.math.abs(total - prev))
                if (total > prev) Triple(str(R.string.x_more_than_x, diff, p.compareLabel), C.Graphite, true)
                else Triple(str(R.string.x_less_than_x, diff, p.compareLabel), C.MoneyIn, false)
            } else null
            val people = if (scope >= 0) data.membersOf(scope).size else 0
            val third = if (r == TRIP) str(R.string.per_day) to rupees(total / tripDays.size.coerceAtLeast(1))
            else str(R.string.avg_each) to rupees(if (inRange.isEmpty()) 0L else total / inRange.size)
            val hero: @Composable () -> Unit = {
                InsightsHeroContent(
                    title = if (r == TRIP) p.title else str(R.string.total_spent_2), total = total, share = summary.share, compare = compare,
                    before = if (total == 0L && prev > 0) str(R.string.x_in_the_period_before, rupees(prev)) else null,
                )
            }
            if (inScope.isEmpty()) {
                // Nothing recorded here at all: the app's shared empty state, with a way to start (I11)
                // A small bar chart, a line, and the ways to get data in (v1.30, board 18)
                val single = (data.listedGroups + data.friends).singleOrNull()
                val starters = when {
                    data.groups.isEmpty() -> listOfNotNull(
                        Starter(str(R.string.new_group), Ic.Users, C.EvergreenTint, C.Forest) { actions.newGroup() },
                        onJustMe?.let { Starter(str(R.string.just_me), Ic.Wallet, C.BrassTint, C.Ink, it) },
                    )
                    else -> listOf(Starter(str(R.string.add_an_expense), Ic.Plus, C.EvergreenTint, C.Forest) {
                        when {
                            scope >= 0 -> actions.addExpense(scope)
                            single != null -> actions.addExpense(single.id)
                            else -> actions.tabHome()
                        }
                    })
                }
                app.splitr.ui.components.CenteredEmpty(Modifier.weight(1f)) {
                    EmptyState(
                        str(R.string.nothing_to_chart_yet), str(R.string.empty_insights_body),
                        Modifier.padding(vertical = 24.dp).rise(80), starters = starters,
                    ) { ArtChart() }
                }
            } else if (total == 0L) {
                // No "₹0" card above an empty period (v1.28); the dates are in the stepper
                EmptyPeriod(
                    caption = if (r == TRIP) p.title else null,
                    before = if (prev > 0) str(R.string.x_in_the_period_before, rupees(prev)) else null,
                    nothingEver = inScope.isEmpty(), noGroups = data.groups.isEmpty(),
                    canWiden = r != TRIP && (tripDays.isNotEmpty() || back != latest),
                    onWiden = { picked = LATEST; if (tripDays.isNotEmpty()) range = TRIP },
                    widenLabel = if (tripDays.isNotEmpty()) str(R.string.see_whole_trip) else str(R.string.see_latest_spending),
                    onAdd = if (scope >= 0) ({ actions.addExpense(scope) }) else null,
                    modifier = Modifier.padding(top = 16.dp).rise(80),
                )
            } else {
                // Tablets and unfolded foldables: the chart on the left, where it went and who paid on the right
                if (app.splitr.ui.theme.ScreenState.expanded) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                TrendCard(
                    header = hero,
                    p = p, values = values, byBucket = summary.byBucket, grow = grow.asState(), key = Triple(r, back, scope),
                    perPerson = if (r == TRIP && people > 0) TripHints.perPersonPerDay(total, people, tripDays.size) else null,
                    onOpen = { i, sub ->
                        val b = p.buckets[i]
                        drill = Drill(b.long, sub, C.Evergreen, Ic.Calendar, summary.byBucket[i])
                    },
                    modifier = Modifier.padding(top = 16.dp).rise(120),
                )
                    }
                    Column(Modifier.weight(1f)) {
                CategoryCard(
                    inRange = inRange, total = total, grow = grow.asState(), key = Triple(r, back, scope), periodTitle = p.title,
                    onOpen = { d -> drill = d },
                    modifier = Modifier.padding(top = 16.dp).rise(160),
                )
                PayersCard(
                    data = data, inRange = inRange, total = total, periodTitle = p.title, trip = r == TRIP,
                    onOpen = { d -> drill = d },
                    modifier = Modifier.padding(top = 16.dp).rise(200),
                )
                    }
                } else {
                TrendCard(
                    header = hero,
                    p = p, values = values, byBucket = summary.byBucket, grow = grow.asState(), key = Triple(r, back, scope),
                    perPerson = if (r == TRIP && people > 0) TripHints.perPersonPerDay(total, people, tripDays.size) else null,
                    onOpen = { i, sub ->
                        val b = p.buckets[i]
                        drill = Drill(b.long, sub, C.Evergreen, Ic.Calendar, summary.byBucket[i])
                    },
                    modifier = Modifier.padding(top = 16.dp).rise(120),
                )
                CategoryCard(
                    inRange = inRange, total = total, grow = grow.asState(), key = Triple(r, back, scope), periodTitle = p.title,
                    onOpen = { d -> drill = d },
                    modifier = Modifier.padding(top = 16.dp).rise(160),
                )
                PayersCard(
                    data = data, inRange = inRange, total = total, periodTitle = p.title, trip = r == TRIP,
                    onOpen = { d -> drill = d },
                    modifier = Modifier.padding(top = 16.dp).rise(200),
                )
                }
            }
            // The sign-off (v1.30), once there's something to look back on
            if (asTab && inScope.isNotEmpty()) app.splitr.ui.components.FooterGap(pageScroll)
            if (asTab && inScope.isNotEmpty()) app.splitr.ui.components.PageFooter(
                lines = listOf(stringResource(R.string.footer_insights_1), stringResource(R.string.footer_insights_2)),
                small = stringResource(R.string.footer_insights_small),
                pictureCount = 4,
                modifier = Modifier.padding(top = 8.dp),
            ) { clock -> app.splitr.ui.components.FooterBars(clock) }
            Spacer(Modifier.height(24.dp))
        }
        // A soft fade under the clock, so scrolled cards don't run into it
        Column(Modifier.fillMaxWidth().clearAndSetSemantics { }) {
            Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(C.Porcelain))
            Box(Modifier.fillMaxWidth().height(14.dp).background(Brush.verticalGradient(listOf(C.Porcelain, C.Porcelain.copy(alpha = 0f)))))
        }
    }

    drill?.let { d ->
        DrillSheet(data, d, showGroup = scope < 0, onDismiss = { drill = null }) { e -> drill = null; actions.editExpense(e.groupId, e.id) }
    }
}

/** The space chips and the period picker, at the top because everything below follows them. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InsightsControls(
    scopes: List<Pair<Long, String>>, scope: Long, onScope: (Long) -> Unit,
    hasTrip: Boolean, range: Int, onRange: (Int) -> Unit, modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        if (scopes.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectChip(str(R.string.all_spaces), scope < 0, { onScope(-1) })
                scopes.forEach { (id, name) -> SelectChip(name, scope == id, { onScope(id) }, Modifier.showWhenChosen(scope == id)) }
            }
        }
        val ranges = buildList {
            if (hasTrip) add(TRIP to str(R.string.trip_short))
            add(WEEK to str(R.string.week)); add(MONTH to str(R.string.month)); add(QUARTER to str(R.string.n_3_months))
        }
        if (LocalDensity.current.fontScale > 1.3f) {
            FlowRow(
                Modifier.fillMaxWidth().padding(top = Space.sm),
                horizontalArrangement = Arrangement.spacedBy(Space.xs),
                verticalArrangement = Arrangement.spacedBy(Space.xxs),
                maxItemsInEachRow = 2,
            ) {
                ranges.forEach { (id, label) ->
                    SelectChip(label, range == id, { onRange(id) })
                }
            }
        } else {
            Segmented(
                ranges.map { it.second }, ranges.indexOfFirst { it.first == range }.coerceAtLeast(0), { onRange(ranges[it].first) },
                Modifier.fillMaxWidth().padding(top = Space.sm), fill = true,
            )
        }
    }
}

private fun monthName(back: Int): String =
    SimpleDateFormat("LLLL", Locale.getDefault()).format(cal().apply { set(Calendar.DAY_OF_MONTH, 1); add(Calendar.MONTH, -back) }.time)

/** ‹ December 2026 ›: the period on the page, with arrows to the ones around it, and a [note] when it isn't the current one by itself. */
@Composable
private fun PeriodStepper(title: String, note: String?, onEarlier: (() -> Unit)?, onLater: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StepArrow(Ic.ChevronLeft, str(R.string.earlier_dates), onEarlier)
            Text(
                title, style = T.titleSmall, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp).semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
            )
            StepArrow(Ic.ChevronRight, str(R.string.later_dates), onLater)
        }
        if (note != null) Text(note, style = T.meta, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun StepArrow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: (() -> Unit)?) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(enabled = onClick != null, role = Role.Button, onClickLabel = label) { onClick?.invoke() }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(C.Surface.copy(alpha = if (onClick != null) 1f else 0.5f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = if (onClick != null) C.Ink else C.Faint, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * The top of the white insights card (the canvas): what was spent, large, with your share on the
 * right and how it compares under it. Drawn inside [TrendCard] when there's a chart, alone otherwise.
 */
@Composable
private fun InsightsHeroContent(
    title: String, total: Long, share: Long,
    compare: Triple<String, androidx.compose.ui.graphics.Color, Boolean>?, before: String?,
) {
    Column(Modifier.fillMaxWidth()) {
        // The title gets the full width, and Your share sits under the total (v1.28): side by side they crowded
        Text(title, style = T.meta)
        RollingMoney(total, T.display.copy(fontSize = 32.sp, color = C.Ink, fontWeight = FontWeight.Normal), Modifier.padding(top = 2.dp))
        if (total > 0 && share > 0) Row(Modifier.padding(top = 2.dp).semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically) {
            Text(str(R.string.your_share), style = T.small.copy(color = C.Muted))
            Spacer(Modifier.width(6.dp))
            MoneyText(share, T.amountRow.copy(fontSize = 15.sp))
        }
        if (compare != null) Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (compare.third) Ic.ArrowUp else Ic.ArrowDown, null, tint = compare.second, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(compare.first, style = T.small.copy(color = compare.second, fontWeight = FontWeight.Medium))
        } else if (before != null) {
            Text(before, style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 6.dp))
        }
    }
}

/** Nothing in this period: one card that says so and offers a way on, in place of empty charts. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyPeriod(
    caption: String?, before: String?,
    nothingEver: Boolean, noGroups: Boolean, canWiden: Boolean, onWiden: () -> Unit, widenLabel: String,
    onAdd: (() -> Unit)?, modifier: Modifier = Modifier,
) {
    SurfaceCard(modifier.fillMaxWidth(), padding = Space.lg) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (caption != null) Text(caption, style = T.meta, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 16.dp))
            Box(Modifier.size(56.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
                Icon(Ic.Chart, null, tint = C.Evergreen, modifier = Modifier.size(26.dp))
            }
            Text(
                if (nothingEver) str(R.string.no_spending_data_yet) else str(R.string.nothing_spent_in_this_period),
                style = T.titleSmall, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                when {
                    noGroups -> str(R.string.create_a_group_and_add_a)
                    nothingEver -> str(R.string.add_expenses_to_see_your_spending)
                    before != null -> "$before."
                    else -> str(R.string.use_the_arrows_for_other_dates)
                },
                style = T.body.copy(color = C.Muted), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp),
            )
            if (canWiden || onAdd != null) {
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = Space.md),
                    horizontalArrangement = Arrangement.spacedBy(Space.xs, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(Space.xs),
                ) {
                    if (canWiden) PillAction(widenLabel, filled = true, onClick = onWiden)
                    if (onAdd != null) PillAction(str(R.string.add_expense), filled = !canWiden, icon = Ic.Plus, onClick = onAdd)
                }
            }
        }
    }
}

@Composable
private fun PillAction(label: String, filled: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radius.sm)
    Row(
        Modifier.heightIn(min = 48.dp).clip(shape)
            .then(if (filled) Modifier.background(C.BrandFill) else Modifier.border(1.5.dp, C.Line2, shape))
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = Space.md, vertical = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (filled) C.OnBrand else C.Evergreen, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = T.label.copy(color = if (filled) C.OnBrand else C.Evergreen, fontWeight = FontWeight.Bold))
    }
}

/**
 * The trend as slim rounded bars with an average line. One bar is picked (the biggest at first):
 * it's labelled, and shown underneath with its count and what it was mostly spent on; tap that to
 * see the expenses.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrendCard(
    header: @Composable () -> Unit,
    p: Period, values: List<Long>, byBucket: List<List<ExpenseEntity>>, grow: State<Float>, key: Any, perPerson: Long?,
    onOpen: (Int, String) -> Unit, modifier: Modifier = Modifier,
) {
    val n = values.size
    val top = values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    var picked by remember(key) { mutableIntStateOf(values.indexOf(values.max())) }
    val spent = values.filter { it > 0 }
    val avg = if (spent.size >= 2) spent.sum() / spent.size else 0L
    val g = grow.value.coerceIn(0.15f, 1f)
    val descriptions = remember(p, values) {
        values.mapIndexed { index, amount ->
            str(R.string.x_spent_in_x, Money.format(amount), p.buckets[index].long)
        }
    }
    val chartH = 132
    val biggest = values.indexOf(values.max())
    Column(modifier.fillMaxWidth()) {
      Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(Space.lg)) {
            header()
            if (perPerson != null) FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Space.xs, Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(Space.xxs),
                maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
            ) {
                Text(str(R.string.x_per_person_a_day, Money.format(perPerson)), style = T.meta, modifier = Modifier.padding(top = 6.dp))
            }
            Box(Modifier.fillMaxWidth().padding(top = 18.dp).height((chartH + 22).dp)) {
                // Each bar owns its whole slot (no gaps), and a sideways drag scrubs across the bars,
                // so even a 13-week quarter or a long trip stays easy to pick on a narrow phone.
                val scrubHaptics = rememberHaptics()
                val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                Row(
                    Modifier.fillMaxSize().pointerInput(n, rtl) {
                        fun pick(x: Float) {
                            if (n == 0 || size.width == 0) return
                            val raw = (x / size.width * n).toInt().coerceIn(0, n - 1)
                            val i = if (rtl) n - 1 - raw else raw
                            if (i != picked) { picked = i; scrubHaptics.tick() }
                        }
                        detectHorizontalDragGestures(onDragStart = { pick(it.x) }) { change, _ -> change.consume(); pick(change.position.x) }
                    },
                    verticalAlignment = Alignment.Bottom,
                ) {
                    values.forEachIndexed { i, v ->
                        val f = (v.toFloat() / top).coerceIn(0.03f, 1f) * g
                        Column(
                            // The picked one on top: its amount is wider than its bar
                            Modifier.zIndex(if (i == picked) 1f else 0f).weight(1f).fillMaxHeight()
                                .clickable(role = Role.Button, onClickLabel = str(R.string.show_expenses_for_x, p.buckets[i].long)) { picked = i }
                                .semantics { contentDescription = descriptions[i] },
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom,
                        ) {
                            if (i == picked && v > 0) Text(Money.short(v), style = T.labelSmall.copy(color = C.Ink, fontFeatureSettings = "tnum"), maxLines = 1, softWrap = false,
                                modifier = Modifier.padding(bottom = 4.dp).wrapContentWidth(unbounded = true).background(C.Surface).padding(horizontal = 2.dp, vertical = 2.dp))
                            Box(
                                Modifier.fillMaxWidth(0.7f).widthIn(max = 32.dp).height((chartH * f).dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    // Forest bars, the biggest in amber (the canvas); the one you're reading stays full strength
                                    .background((if (i == biggest) C.Brass else C.Forest).copy(alpha = if (i == picked || picked < 0) 1f else 0.78f)),
                            )
                        }
                    }
                }
                if (avg > 0) {
                    val frac = (avg.toFloat() / top).coerceIn(0.03f, 1f) * g
                    val lineColor = C.Muted
                    Canvas(Modifier.matchParentSize().clearAndSetSemantics { }) {
                        val y = size.height - (chartH * frac).dp.toPx()
                        drawLine(
                            lineColor.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                        )
                    }
                    Text(
                        str(R.string.avg), style = T.labelSmall.copy(color = C.Muted),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = (chartH * frac).dp + 3.dp).background(C.Surface).padding(horizontal = 4.dp),
                    )
                }
            }
            // Two lines ("Day 1", "Mon 7") while they fit; with more bars just the date, thinned out on a long trip
            val dense = n > if (LocalDensity.current.fontScale > 1.3f) 5 else 8
            val every = if (dense) (n + 13) / 14 else 1
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                p.buckets.forEachIndexed { i, b ->
                    Column(Modifier.weight(1f).clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
                        val on = i == picked
                        Text(
                            if (!dense) b.label else if (on || i % every == 0) b.tick else "",
                            style = T.small.copy(color = if (i == biggest) C.BrassText else if (on) C.Ink else C.Muted, fontWeight = if (on || i == biggest) FontWeight.SemiBold else FontWeight.Normal),
                            maxLines = 1, softWrap = false, modifier = Modifier.wrapContentWidth(unbounded = true),
                        )
                        if (!dense && b.sub.isNotEmpty()) Text(b.sub, style = T.small.copy(color = C.Muted, fontSize = 11.sp), maxLines = 1, softWrap = false, modifier = Modifier.wrapContentWidth(unbounded = true))
                    }
                }
            }
            // The picked bar, in words; tap for its expenses
            val b = p.buckets.getOrNull(picked)
            if (b != null) {
                val list = byBucket[picked]
                val most = remember(list) {
                    list.groupBy { it.sub.id }.maxByOrNull { (_, x) -> x.sumOf { it.amount } }?.key
                }
                val line = when {
                    list.isEmpty() -> str(R.string.no_spending)
                    most != null -> str(R.string.n_expenses_mostly_x, pluralStr(R.plurals.n_expenses, list.size), (Categories.sub(most)?.name ?: str(R.string.other)).lowercase())
                    else -> pluralStr(R.plurals.n_expenses, list.size)
                }
                Row(
                    Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(Radius.md)).background(C.Stone.copy(alpha = 0.5f))
                        .clickable(role = Role.Button, enabled = list.isNotEmpty(), onClickLabel = str(R.string.show_expenses_for_x, b.long)) { onOpen(picked, str(R.string.x_in_x, Money.format(values[picked]), p.title)) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (most != null) CategoryTile(most, size = 40) else IconCircle(Ic.Calendar, C.Evergreen, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(b.long, style = T.label.copy(fontWeight = FontWeight.Bold))
                        Text(line, style = T.meta, modifier = Modifier.padding(top = Space.xxs))
                    }
                    Spacer(Modifier.width(8.dp))
                    MoneyText(values[picked], T.amountRow)
                    if (list.isNotEmpty()) Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.padding(start = 4.dp).size(16.dp))
                }
            }
        }
        // The biggest bucket, in words, on honey (the canvas); not while the card above already shows it (v1.28)
        if (biggest >= 0 && values[biggest] > 0 && n > 1 && picked != biggest) Row(
            Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(C.BrassTint).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Star4, null, tint = C.BrassText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                androidx.compose.ui.text.buildAnnotatedString {
                    pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.SemiBold))
                    append(str(R.string.x_was_the_biggest, p.buckets[biggest].long))
                    pop()
                    append(" ")
                    append(Money.format(values[biggest]))
                },
                style = T.meta.copy(color = C.BrassText, fontFeatureSettings = "tnum"),
            )
        }
    }
}
/** Where the money went: a ring in each category's own colour, then a row per category with its share as a thin bar. */
@Composable
private fun CategoryCard(
    inRange: List<ExpenseEntity>, total: Long, grow: State<Float>, key: Any, periodTitle: String,
    onOpen: (Drill) -> Unit, modifier: Modifier = Modifier,
) {
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val byMain = remember(inRange) { inRange.groupBy { it.mainCategory.id } }
    val cats = remember(byMain) {
        byMain.mapValues { (_, l) -> l.sumOf { it.amount } }.toList().sortedByDescending { it.second }
    }
    val topSubs = remember(byMain, locale) {
        byMain.mapValues { (_, l) ->
            l.groupBy { it.sub.name }.mapValues { (_, x) -> x.sumOf { it.amount } }.toList()
                .sortedByDescending { it.second }.take(3).joinToString(", ") { it.first }
        }
    }
    if (cats.isEmpty()) return
    var picked by remember(key) { mutableIntStateOf(-1) }
    val sumAll = cats.sumOf { it.second }.toFloat().coerceAtLeast(1f)
    val colors = cats.map { C.categoryColor(it.first) }
    Column(modifier.fillMaxWidth()) {
        // "Where it went" over a white panel of rows (the canvas): tile, name, thin forest bar, amount
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.where_it_went), style = T.heading, modifier = Modifier.weight(1f).semantics { heading() })
            Text(pluralStr(R.plurals.n_categories, cats.size), style = T.label.copy(color = C.Muted))
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
            cats.forEachIndexed { i, (cat, v) ->
                val catName = Categories.main(cat)?.name ?: str(R.string.other)
                val pct = v * 100 / total.coerceAtLeast(1)
                Row(
                    Modifier.fillMaxWidth()
                        .clickable(role = Role.Button, onClickLabel = str(R.string.show_x_expenses, catName)) {
                            onOpen(Drill(catName, str(R.string.x_x_of_x, Money.format(v), pct, periodTitle), colors[i], CategoryIcons.of(cat), byMain[cat].orEmpty(), bySub = true))
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .semantics(mergeDescendants = true) { contentDescription = "$catName, ${Money.format(v)}, $pct%" },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryTile(cat, size = 40)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(catName, style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(Modifier.padding(top = 5.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Stone)) {
                            Box(Modifier.fillMaxWidth((v.toFloat() / sumAll * grow.value).coerceIn(0.02f, 1f)).height(5.dp).clip(RoundedCornerShape(3.dp)).background(C.Forest))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    MoneyText(v, T.amountRow.copy(fontSize = 14.sp), Modifier.widthIn(min = 78.dp))
                }
            }
        }
    }
}

/** Who paid: one bar split by person, then a row each; tap a person for what they paid. */
@Composable
private fun PayersCard(
    data: AppData, inRange: List<ExpenseEntity>, total: Long, periodTitle: String, trip: Boolean,
    onOpen: (Drill) -> Unit, modifier: Modifier = Modifier,
) {
    val payers = remember(inRange, data) { summarizePayers(data, inRange, youLabel = str(R.string.you), someoneLabel = str(R.string.someone)) }
    if (payers.isEmpty()) return
    val sum = payers.sumOf { it.total }.coerceAtLeast(1L)
    // One colour per payer (v1.28): two people whose avatars share a colour used to look like one
    // segment, so a taken colour moves on to the next free one
    val tones = remember(payers) {
        val used = mutableSetOf<Int>()
        payers.map { ps ->
            var c = Math.floorMod(ps.colorIndex, 6)
            repeat(6) { if (c in used) c = (c + 1) % 6 }
            used += c; c
        }
    }
    SurfaceCard(modifier.fillMaxWidth(), padding = Space.md) {
        Column {
            Text(stringResource(R.string.who_paid), style = T.labelLarge.copy(fontWeight = FontWeight.Bold), modifier = Modifier.semantics { heading() })
            Row(Modifier.padding(top = 16.dp).fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                payers.forEachIndexed { i, ps -> Box(Modifier.weight(ps.total.toFloat().coerceAtLeast(1f)).fillMaxHeight().background(avatarStrong(tones[i]))) }
            }
            Column(Modifier.padding(top = 8.dp)) {
                payers.forEachIndexed { i, ps ->
                    val pct = ps.total * 100 / sum
                    if (i > 0) InsetDivider(52.dp)
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.md))
                            .clickable(role = Role.Button, onClickLabel = str(R.string.show_what_x_paid, ps.name)) {
                                onOpen(
                                    Drill(
                                        if (ps.isMe) str(R.string.paid_by_you) else str(R.string.paid_by_x, ps.name),
                                        str(R.string.x_in_x, Money.format(ps.total), periodTitle), avatarStrong(tones[i]), Ic.User,
                                        inRange.filter { e -> data.payersOf(e).keys.any { it in ps.memberIds } }, payer = true,
                                    ),
                                )
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PersonAvatar(ps.name, ps.colorIndex, ps.isMe, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ps.name, style = T.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(avatarStrong(tones[i])))
                                Spacer(Modifier.width(8.dp))
                                Text(if (trip) str(R.string.x_pct_of_the_trip, pct) else str(R.string.x_pct_of_the_total, pct), style = T.meta)
                            }
                        }
                        MoneyText(ps.total, T.amountRow)
                        Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.padding(start = 4.dp).size(16.dp))
                    }
                }
            }
        }
    }
}

/** Bottom sheet listing the expenses behind a tapped bar, category or payer, newest first. */
@Composable
private fun DrillSheet(data: AppData, d: Drill, showGroup: Boolean, onDismiss: () -> Unit, onOpen: (ExpenseEntity) -> Unit) {
    var sub by remember(d) { mutableStateOf<String?>(null) }
    val subs = remember(d) {
        if (!d.bySub) emptyList()
        else d.expenses.groupBy { it.sub.id }.map { (id, l) -> Triple(id, l.first().sub.name, l.sumOf { it.amount }) }.sortedByDescending { it.third }
    }
    val shown = remember(d, sub) {
        d.expenses.filter { sub == null || it.sub.id == sub }.sortedByDescending { it.createdAt }
    }
    val byDay = remember(shown) { shown.groupBy { TripHints.startOfDay(it.createdAt) } }
    SplitrSheet(
        onDismiss = onDismiss,
        title = d.title,
        subtitle = "${d.subtitle}, ${pluralStr(R.plurals.n_expenses, shown.size)}",
        icon = d.icon,
        iconTint = d.color,
        scrollContent = false,
    ) {
        val drillState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyColumn(Modifier.fillMaxWidth().softEdges(drillState), state = drillState) {
            if (subs.size > 1) item(key = "filter") {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).fadingHorizontalScroll(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SelectChip(stringResource(R.string.all), sub == null, { sub = null })
                    subs.forEach { (id, name, amt) ->
                        SelectChip("${name}  ${Money.short(amt)}", sub == id, { sub = if (sub == id) null else id })
                    }
                }
            }
            byDay.forEach { (day, list) ->
                item(key = "day-$day") {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp)) {
                        Text(friendlyDay(day), style = T.label.copy(fontWeight = FontWeight.Bold, color = C.Muted), modifier = Modifier.weight(1f))
                        Text(Money.format(list.sumOf { it.amount }), style = T.label.copy(fontWeight = FontWeight.Bold, color = C.Muted, fontFeatureSettings = "tnum"))
                    }
                }
                itemsIndexed(list, key = { _, expense -> expense.id }, contentType = { _, _ -> "expense" }) { row, expense ->
                    ListPanelRow(row, list.lastIndex) {
                        InsightRow(
                            data, expense, showPayer = !d.payer, showGroup = showGroup,
                            modifier = Modifier.clickable(role = Role.Button, onClickLabel = str(R.string.open_x, expense.title)) { onOpen(expense) },
                        )
                    }
                }
            }
        }
    }
}

private val rowTime = SimpleDateFormat("h:mm a", Locale.ENGLISH)

/**
 * A compact expense row for the sheet: the title gets the width, with the amount beside it; under
 * them the time (and who paid, and the group, only when the sheet doesn't already say) and what it
 * means for you.
 */
@Composable
private fun InsightRow(data: AppData, e: ExpenseEntity, showPayer: Boolean, showGroup: Boolean, modifier: Modifier = Modifier) {
    val impact = data.myImpact(e)
    val myShare = data.myShareOfExpense(e)
    val personal = data.isPersonal(e.groupId)
    val detail = buildList {
        add(rowTime.format(java.util.Date(e.createdAt)))
        if (showPayer && !personal) add(if (data.isMultiPayer(e)) data.payerSummary(e) else data.displayName(e.paidBy))
        // A 1:1 split is named after the friend, who may already be here as the payer
        if (showGroup) data.titleOf(e.groupId).let { if (it !in this) add(it) }
    }.joinToString(", ")
    val (line, tint) = when {
        personal -> str(R.string.personal) to C.Muted
        impact > 0 -> str(R.string.you_lent_x, Money.format(impact)) to C.MoneyIn
        impact < 0 -> str(R.string.you_borrowed_x, Money.format(-impact)) to C.EmberText
        myShare > 0L -> str(R.string.your_share_x, Money.format(myShare)) to C.Muted
        else -> str(R.string.not_involved) to C.Muted
    }
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        CategoryTile(e.sub.id, size = 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(e.title.capFirst(), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                MoneyText(e.amount, T.amountRow.copy(color = C.Ink))
            }
            Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(detail, style = T.meta, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                Text(line, style = T.caption.copy(fontWeight = FontWeight.SemiBold, color = tint, fontFeatureSettings = "tnum"), maxLines = 1)
            }
        }
    }
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun InsightsPreview() = SplitrTheme {
    InsightsScreen(PreviewData.data, PreviewData.GROUP_ID, previewActions())
}
