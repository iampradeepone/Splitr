package app.splitr.ui.screens

import app.splitr.ui.components.Dur
import androidx.compose.material3.minimumInteractiveComponentSize
import app.splitr.ui.components.PersonAvatar
import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.splitr.R
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.Money
import app.splitr.data.Stories
import app.splitr.data.TripHints
import app.splitr.data.sub
import app.splitr.pluralStr
import app.splitr.str
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.EaseDecel
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.components.Ic
import app.splitr.ui.components.halftone
import app.splitr.ui.components.pressable
import app.splitr.ui.components.rememberHaptics
import app.splitr.ui.components.rememberReduceMotion
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.T
import app.splitr.util.Sharing
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Home's "For you" stories (v1.23, from the canvas board "Home stories: the plan"): a row of
 * up to three cards under the quick actions, each opening a full-screen story of a few pages.
 * Stories are built on the phone from the user's own data ([Stories]); nothing leaves it.
 */

/** Keys of stories the user has opened, kept on this phone. Drives the honey "New" ring. */
object StorySeen {
    var keys by mutableStateOf<Set<String>>(emptySet())
        private set
    private var loaded = false
    private const val PREF = "stories_seen"

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        keys = prefs(context).getStringSet(PREF, emptySet())?.toSet().orEmpty()
    }

    fun mark(context: Context, key: String) {
        if (key in keys) return
        // Old months and trips drop off: keep the newest fifty or so
        keys = (keys + key).toList().takeLast(50).toSet()
        prefs(context).edit().putStringSet(PREF, keys).apply()
    }

    private fun prefs(context: Context) = context.getSharedPreferences("splitr_ui", Context.MODE_PRIVATE)
}

// Fixed story colours: the same in light and dark
private val Forest = Color(0xFF0B3C36)
private val Paper = Color(0xFFF7F2ED)
private val PaperMuted = Color(0xFFC9D9D5)
private val HoneyFill = Color(0xFFFCE7B6)
private val HoneyDeep = Color(0xFFE0A500)
private val HoneyText = Color(0xFF6E4E0A)

private val monthName = SimpleDateFormat("MMMM", Locale.ENGLISH)
private val monthYear = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH)
private val dayMonth = SimpleDateFormat("d MMM", Locale.ENGLISH)

private fun previousMonth(start: Long): Long = java.util.Calendar.getInstance().apply { timeInMillis = start; add(java.util.Calendar.MONTH, -1) }.timeInMillis

/** Amounts on the cards follow "Hide balances" (the eye on Home). */
private fun cardMoney(paise: Long): String = Money.format(paise)

// ---------------------------------------------------------------- The row on Home

/**
 * "For you": the heading, how many are new, and the cards. Takes the full width (it bleeds past
 * Home's gutter so the third card peeks in from the edge). Draws nothing when there are no stories.
 */
@Composable
fun StoriesRow(data: AppData, stories: List<Stories.Story>, seen: Set<String>, onOpen: (index: Int, from: Rect?) -> Unit, modifier: Modifier = Modifier) {
    if (stories.isEmpty()) return
    val fresh = stories.count { it.key !in seen }
    val bounds = remember { HashMap<String, Rect>() }
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.Bottom) {
            Text(str(R.string.for_you), style = T.heading.copy(fontSize = 18.sp), modifier = Modifier.weight(1f).semantics { heading() })
            if (fresh > 0) Text(str(R.string.n_new_stories, fresh), style = T.small.copy(color = C.Muted))
        }
        Bleed(Gutter) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = Gutter),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.semantics { contentDescription = str(R.string.stories) },
            ) {
                itemsIndexed(stories, key = { _, s -> s.key }) { i, s ->
                    StoryCard(
                        data, s, unseen = s.key !in seen,
                        modifier = Modifier.onGloballyPositioned { bounds[s.key] = it.boundsInWindow() },
                    ) { onOpen(i, bounds[s.key]) }
                }
            }
        }
    }
}

/** Lays [content] out [by] wider on each side than its slot, so a row can scroll edge to edge. */
@Composable
private fun Bleed(by: Dp, content: @Composable () -> Unit) {
    Layout(content) { measurables, c ->
        val extra = by.roundToPx()
        val wide = c.copy(minWidth = 0, maxWidth = if (c.hasBoundedWidth) c.maxWidth + 2 * extra else c.maxWidth)
        val placeables = measurables.map { it.measure(wide) }
        val h = placeables.maxOfOrNull { it.height } ?: 0
        layout(if (c.hasBoundedWidth) c.maxWidth else placeables.maxOfOrNull { it.width } ?: 0, h) {
            placeables.forEach { it.place(-extra, 0) }
        }
    }
}

@Composable
private fun StoryCard(data: AppData, story: Stories.Story, unseen: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val ringShape = RoundedCornerShape(8.dp)
    val label = cardLabel(data, story) + ". " + str(if (unseen) R.string.story_new_label else R.string.story_seen_label)
    // An unseen story wears a honey ring with a gap (the canvas); a seen one a hairline
    Box(
        modifier.border(if (unseen) 2.dp else 1.dp, if (unseen) HoneyDeep else C.Line, ringShape).padding(4.dp)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        val bg = when (story) { is Stories.Trip -> Forest; is Stories.Settled -> C.MoneyInTint; is Stories.Month -> HoneyFill }
        // The card grows with large text (up to 1.4x), so the words never run into the bars at its top
        val grow = LocalDensity.current.fontScale.coerceIn(1f, 1.4f)
        Box(
            Modifier.width(132.dp * (1f + (grow - 1f) / 2f)).height(168.dp * grow).clip(shape).background(bg)
                .then(if (story is Stories.Trip) Modifier.halftone(star = true) else Modifier)
                .pressable(onClick = onClick),
        ) {
            when (story) {
                is Stories.Trip -> TripCard(story)
                is Stories.Settled -> SettledCard(data, story)
                is Stories.Month -> MonthCard(story)
            }
            if (unseen) Text(
                str(R.string.story_new),
                style = T.small.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Forest),
                modifier = Modifier.padding(12.dp).clip(RoundedCornerShape(4.dp)).background(HoneyFill).padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

private fun cardLabel(data: AppData, story: Stories.Story): String = when (story) {
    is Stories.Trip -> str(R.string.x_wrapped, story.name) + ": " + str(R.string.story_trip_total, cardMoney(story.wrap.total), pluralStr(R.plurals.n_days, story.wrap.days))
    is Stories.Settled -> "${story.payments.size} " + str(R.string.story_payments_settled_card).replace("\n", " ")
    is Stories.Month -> str(R.string.story_month_so_far, monthName.format(Date(story.month))) + ": " + cardMoney(story.share)
}

@Composable
private fun BoxScope.TripCard(s: Stories.Trip) {
    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
        Text(str(R.string.x_wrapped, s.name), style = T.small.copy(fontSize = 12.sp, color = PaperMuted), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            str(R.string.story_trip_card, cardMoney(s.wrap.total), pluralStr(R.plurals.n_days, s.wrap.days)),
            style = T.bodyStrong.copy(fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold, color = Paper),
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun BoxScope.SettledCard(data: AppData, s: Stories.Settled) {
    // The faces of the people you settled with, overlapping
    val people = s.payments.mapNotNull { p ->
        val me = data.me(p.groupId)?.id
        data.member(if (p.from == me) p.to else p.from)
    }.distinctBy { it.name }.take(3)
    Row(Modifier.padding(start = 12.dp, top = 44.dp)) {
        people.forEachIndexed { i, m ->
            Box(Modifier.graphicsLayer { translationX = -8.dp.toPx() * i }) {
                Avatar(m.name, m.colorIndex, 26.dp, ring = C.MoneyInTint)
            }
        }
    }
    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
        Text("${s.payments.size}", style = T.amount.copy(fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, color = C.MoneyIn))
        Text(str(R.string.story_payments_settled_card), style = T.small.copy(fontSize = 12.sp, lineHeight = 16.sp, color = C.Ink))
    }
}

@Composable
private fun BoxScope.MonthCard(s: Stories.Month) {
    MiniBars(s.weeks, Modifier.padding(start = 12.dp, top = 18.dp).height(30.dp))
    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
        Text(str(R.string.story_month_so_far, monthName.format(Date(s.month))).let { if (s.running) it else monthYear.format(Date(s.month)) }, style = T.small.copy(fontSize = 12.sp, color = HoneyText))
        // One line, shrinking to fit: with large text "₹27,919.27" broke after the point
        FitMoneyString(cardMoney(s.share), T.amount.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Forest), Modifier.padding(top = 2.dp), minScale = 0.7f)
        // Two lines: "₹14,757.52 more than Nov" doesn't fit the card's width on one
        compareLine(s, short = true)?.let { Text(it, style = T.small.copy(fontSize = 11.sp, lineHeight = 14.sp, color = HoneyText), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp)) }
    }
}

@Composable
private fun MiniBars(values: List<Long>, modifier: Modifier) {
    val top = values.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Bottom) {
        values.forEach { v ->
            Box(
                Modifier.width(10.dp).fillMaxHeight(0.15f + 0.85f * v / top.toFloat())
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                    .background(if (v == top) HoneyDeep else Forest),
            )
        }
    }
}

/** "₹1,200 less than November": null when there's nothing last month to compare with. */
private fun compareLine(s: Stories.Month, short: Boolean): String? {
    if (s.before <= 0L) return null
    val prev = previousMonth(s.month)
    val name = if (short) SimpleDateFormat("MMM", Locale.ENGLISH).format(Date(prev)) else monthName.format(Date(prev))
    val diff = s.share - s.before
    val money = if (short) cardMoney(kotlin.math.abs(diff)) else Money.format(kotlin.math.abs(diff))
    return when {
        kotlin.math.abs(diff) * 20 < s.before -> str(R.string.story_same_as, name)
        diff < 0 -> str(R.string.story_less_than, money, name)
        else -> str(R.string.story_more_than, money, name)
    }
}

// ---------------------------------------------------------------- The viewer

/** How a story's pages are coloured. */
private class Look(
    val bg: Color, val fg: Color, val muted: Color, val fill: Color, val track: Color,
    val buttonBg: Color, val buttonFg: Color, val glass: Color,
)

@Composable
private fun lookOf(story: Stories.Story): Look = when (story) {
    is Stories.Trip -> Look(Forest, Paper, PaperMuted, Paper, Paper.copy(alpha = 0.3f), HoneyFill, Forest, Paper.copy(alpha = 0.1f))
    is Stories.Settled -> Look(C.Porcelain, C.Ink, C.Muted, C.MoneyIn, C.MoneyIn.copy(alpha = 0.2f), C.BrandFill, C.OnBrand, C.Surface)
    is Stories.Month -> Look(HoneyFill, Forest, HoneyText, Forest, Forest.copy(alpha = 0.18f), Forest, Paper, Color.White)
}

/** The pages a story has, by name. A trip skips pages it has nothing for. */
private fun pagesOf(story: Stories.Story): List<String> = when (story) {
    is Stories.Trip -> listOfNotNull("total", "day".takeIf { story.wrap.biggestDay != null }, "payer".takeIf { story.wrap.topPayer != null }, "cat".takeIf { story.wrap.topCategory != null })
    is Stories.Settled -> listOf("count", "list")
    is Stories.Month -> listOfNotNull("share", "weeks", "cats".takeIf { story.top.isNotEmpty() })
}

/**
 * The stories full screen, starting at [start]. 6 s a page, with bars at the top; tap the right
 * of the screen for the next page, the left to go back, hold to pause, swipe down to close.
 * Grows out of the card it was opened from. With TalkBack or reduced motion nothing moves on by
 * itself: the pages wait, and Previous and Next are offered as buttons and actions.
 */
@Composable
fun StoryViewer(
    data: AppData,
    stories: List<Stories.Story>,
    start: Int,
    from: Rect?,
    onSeen: (String) -> Unit,
    onClose: () -> Unit,
    onWrap: (Long) -> Unit,
    onActivity: () -> Unit,
    onInsights: () -> Unit,
) {
    if (stories.isEmpty()) return
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val still = rememberReduceMotion()
    val talkBack = remember {
        (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager)?.let { it.isEnabled && it.isTouchExplorationEnabled } ?: false
    }
    val auto = !still && !talkBack

    var si by remember { mutableIntStateOf(start.coerceIn(0, stories.lastIndex)) }
    var pi by remember { mutableIntStateOf(0) }
    var held by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(0f) }
    val grow = remember { Animatable(if (still) 1f else 0f) }
    var closing by remember { mutableStateOf(false) }

    val story = stories[si]
    val pages = pagesOf(story)
    val page = pages.getOrElse(pi) { pages.last() }
    val look = lookOf(story)

    fun close() {
        if (closing) return
        closing = true
        scope.launch {
            if (!still) grow.animateTo(0f, tween(Dur.Medium, easing = EaseDecel))
            onClose()
        }
    }
    fun next() {
        haptics.tick()
        when {
            pi < pages.lastIndex -> pi++
            si < stories.lastIndex -> { si++; pi = 0 }
            else -> close()
        }
    }
    fun back() {
        haptics.tick()
        when {
            pi > 0 -> pi--
            si > 0 -> { si--; pi = 0 }
        }
    }
    // Leave to another screen straight away: no shrink back to the card
    fun leave(go: () -> Unit) { closing = true; onClose(); go() }

    LaunchedEffect(Unit) { if (!still) grow.animateTo(1f, tween(Dur.Long, easing = EaseDecel)) }
    LaunchedEffect(si) { onSeen(stories[si].key) }
    // The page timer: a fresh page starts at zero (remembered per page)
    var progress by remember(si, pi) { mutableFloatStateOf(0f) }
    LaunchedEffect(si, pi, held, paused, auto) {
        if (!auto || held || paused) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (progress < 1f) {
            val now = withFrameNanos { it }
            progress = (progress + (now - last) / 1e9f / Stories.PAGE_SECONDS).coerceAtMost(1f)
            last = now
        }
        next()
    }

    // The dialog's own window doesn't always get the system bar insets (the buttons slid under the
    // gesture bar), so take them from the screen underneath and pad by hand
    val barsTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val barsBottom = maxOf(
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        WindowInsets.systemGestures.asPaddingValues().calculateBottomPadding(),
    )
    // The real screen width in pixels (Splitr draws at its own scale, so the configuration's dp don't match)
    val rootW = androidx.compose.ui.platform.LocalView.current.rootView.width.toFloat()
    Dialog(onDismissRequest = { close() }, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // Follows "Block screenshots" like every other pop-up (the story shows your amounts)
        app.splitr.ui.components.RegisterPrivateAppWindow()
        // The whole display, from the top edge: the window sat a status bar's height low, so a dim
        // strip showed above the story and its button slid under the gesture bar
        val dialogView = androidx.compose.ui.platform.LocalView.current
        val dialogWindow = (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        val lightStory = look.bg.luminance() > 0.5f
        androidx.compose.runtime.SideEffect {
            dialogWindow?.let { w ->
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R && w.attributes.fitInsetsTypes != 0) {
                    w.attributes = w.attributes.apply { fitInsetsTypes = 0 }
                }
                // Into the camera cutout's row too, like the activity: by default a dialog stops below
                // it, which on a punch-hole phone is the whole status bar
                if (w.attributes.layoutInDisplayCutoutMode != android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                    w.attributes = w.attributes.apply { layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
                }
                // Clock and battery readable on the honey and mint stories as well as the forest one
                androidx.core.view.WindowCompat.getInsetsController(w, dialogView).isAppearanceLightStatusBars = lightStory
            }
        }
        val screenW = if (rootW > 0f) rootW else with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                // Grow out of the card: scale up from its size and slide from its place
                val t = grow.value
                val r = from
                transformOrigin = TransformOrigin(0f, 0f)
                if (r != null && t < 1f) {
                    val s0 = (r.width / screenW).coerceIn(0.2f, 1f)
                    val sc = s0 + (1f - s0) * t
                    scaleX = sc; scaleY = sc
                    translationX = r.left * (1f - t)
                    translationY = r.top * (1f - t)
                } else if (t < 1f) {
                    val sc = 0.92f + 0.08f * t
                    scaleX = sc; scaleY = sc
                    transformOrigin = TransformOrigin.Center
                }
                alpha = (t * 2f).coerceAtMost(1f)
                // Follow a downward swipe, shrinking a little
                translationY += drag
                val d = 1f - (drag / (size.height * 4f)).coerceIn(0f, 0.15f)
                scaleX *= d; scaleY *= d
                shape = RoundedCornerShape(((1f - t) * 20f + if (drag > 0f) 20f else 0f).dp)
                clip = true
            }
                .background(look.bg)
                .then(if (story is Stories.Trip) Modifier.halftone(star = false, color = Paper.copy(alpha = 0.35f)) else Modifier)
                .pointerInput(si) {
                    detectVerticalDragGestures(
                        onDragEnd = { if (drag > 120.dp.toPx()) close() else drag = 0f },
                        onDragCancel = { drag = 0f },
                    ) { _, dy -> drag = (drag + dy).coerceAtLeast(0f) }
                }
                .pointerInput(si, pi) {
                    detectTapGestures(
                        onPress = { held = true; tryAwaitRelease(); held = false },
                        onTap = { o -> if (o.x < size.width / 3f) back() else next() },
                    )
                }
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(str(R.string.story_previous)) { back(); true },
                        CustomAccessibilityAction(str(R.string.story_next)) { next(); true },
                    )
                },
        ) {
            if (story is Stories.Settled) Box(Modifier.fillMaxWidth().height(380.dp).background(C.MoneyInTint))
            Column(Modifier.fillMaxSize().padding(top = barsTop, bottom = barsBottom)) {
                ProgressBars(pages.size, pi, if (auto) progress else 1f, look)
                ViewerHeader(data, story, look, paused, talkBack, onPause = { paused = !paused }, onBack = { back() }, onNext = { next() }, onClose = { close() })
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp).widthIn(max = 560.dp),
                ) {
                    Spacer(Modifier.height(if (story is Stories.Trip) 64.dp else 36.dp))
                    when (story) {
                        is Stories.Trip -> TripPage(data, story, page, look)
                        is Stories.Settled -> SettledPage(data, story, page, look)
                        is Stories.Month -> MonthPage(story, page, look)
                    }
                    Spacer(Modifier.height(24.dp))
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (story) {
                        is Stories.Trip -> {
                            Box(
                                Modifier.size(54.dp).clip(RoundedCornerShape(6.dp)).border(1.dp, Paper.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                                    .pressable(onClick = { paused = true; Sharing.shareTripWrap(context, data, story.groupId, story.wrap) })
                                    .semantics { contentDescription = str(R.string.share_story) },
                                contentAlignment = Alignment.Center,
                            ) { Icon(Ic.Share, null, tint = Paper, modifier = Modifier.size(20.dp)) }
                            StoryButton(str(R.string.story_see_full_wrap), look, Modifier.weight(1f)) { leave { onWrap(story.groupId) } }
                        }
                        is Stories.Settled -> StoryButton(str(R.string.story_see_all_activity), look, Modifier.weight(1f)) { leave(onActivity) }
                        is Stories.Month -> StoryButton(str(R.string.story_open_insights), look, Modifier.weight(1f)) { leave(onInsights) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressBars(n: Int, at: Int, progress: Float, look: Look) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp)
            .semantics { stateDescription = str(R.string.story_x_of_x, at + 1, n) },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(n) { i ->
            val f = when { i < at -> 1f; i == at -> progress; else -> 0f }
            Box(Modifier.weight(1f).height(3.dp).clip(RoundedCornerShape(2.dp)).background(look.track)) {
                Box(Modifier.fillMaxWidth(f).height(3.dp).background(look.fill))
            }
        }
    }
}

@Composable
private fun ViewerHeader(
    data: AppData, story: Stories.Story, look: Look, paused: Boolean, talkBack: Boolean,
    onPause: () -> Unit, onBack: () -> Unit, onNext: () -> Unit, onClose: () -> Unit,
) {
    val (icon, tileBg, tileFg) = when (story) {
        is Stories.Trip -> Triple(Ic.Car, Paper.copy(alpha = 0.12f), Paper)
        is Stories.Settled -> Triple(Ic.Check, C.MoneyIn, Color.White)
        is Stories.Month -> Triple(Ic.Chart, Color.White, Forest)
    }
    val (title, sub) = when (story) {
        is Stories.Trip -> str(R.string.x_wrapped, story.name) to
            str(R.string.x_and_x, pluralStr(R.plurals.n_days, story.wrap.days), pluralStr(R.plurals.n_people, story.wrap.people))
        is Stories.Settled -> str(R.string.story_settled_title) to monthYear.format(Date(story.month))
        is Stories.Month -> str(R.string.story_your_month, monthName.format(Date(story.month))) to str(R.string.story_just_you_and_groups)
    }
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(tileBg), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tileFg, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(title, style = T.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = look.fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, style = T.small.copy(fontSize = 12.sp, color = look.muted), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (talkBack) {
            HeaderButton(Ic.ChevronLeft, str(R.string.story_previous), look, filled = false, onClick = onBack)
            HeaderButton(Ic.ChevronRight, str(R.string.story_next), look, filled = false, onClick = onNext)
        } else {
            HeaderButton(if (paused) Ic.Play else Ic.Pause, str(if (paused) R.string.story_play else R.string.story_pause), look, filled = false, onClick = onPause)
        }
        HeaderButton(Ic.Close, str(R.string.story_close), look, filled = true, onClick = onClose)
    }
}

@Composable
private fun HeaderButton(icon: ImageVector, label: String, look: Look, filled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(if (filled) look.glass else Color.Transparent)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = look.fg, modifier = Modifier.size(18.dp)) }
}

@Composable
private fun StoryButton(label: String, look: Look, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(54.dp).clip(RoundedCornerShape(6.dp)).background(look.buttonBg).pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, style = T.labelLarge.copy(color = look.buttonFg, fontWeight = FontWeight.SemiBold)) }
}

// ---------------------------------------------------------------- Pages

/** "UPI", "Cash", "Other", or null when not known. */
internal fun methodName(method: String): String? = when (method) {
    "upi" -> str(R.string.method_upi)
    "cash" -> str(R.string.method_cash)
    "other" -> str(R.string.method_other)
    else -> null
}

@Composable
private fun Kicker(text: String, look: Look) = Text(text, style = T.body.copy(fontSize = 14.sp, color = look.muted))

@Composable
private fun Headline(text: String, look: Look, size: Int = 30) = Text(
    text, style = T.display.copy(fontSize = size.sp, lineHeight = (size * 1.27f).sp, fontWeight = FontWeight.SemiBold, color = look.fg),
    modifier = Modifier.padding(top = 6.dp).semantics { heading() },
)

@Composable
private fun StoryLine(text: String, look: Look) = Text(text, style = T.body.copy(fontSize = 14.sp, color = look.muted), modifier = Modifier.padding(top = 8.dp))

@Composable
private fun TripPage(data: AppData, s: Stories.Trip, page: String, look: Look) {
    val w = s.wrap
    when (page) {
        "total" -> {
            Kicker(str(R.string.x_wrapped, s.name), look)
            Headline(str(R.string.story_trip_card, Money.format(w.total), pluralStr(R.plurals.n_days, w.days)), look, 34)
            Row(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassNumber("${w.days}", str(R.string.days_lower), Modifier.weight(1f))
                GlassNumber("${w.people}", str(R.string.people_lower), Modifier.weight(1f))
                GlassNumber("${w.expenses}", str(R.string.expenses_lower), Modifier.weight(1f))
            }
            StoryLine(str(R.string.story_a_person_a_day, Money.format(w.perPersonPerDay)), look)
        }
        "day" -> {
            val big = w.biggestDay ?: return
            val pct = (big.total * 100 / w.total.coerceAtLeast(1)).toInt()
            val mostly = data.expensesOf(s.groupId).filter { it.createdAt >= big.start && it.createdAt < big.start + TripHints.DAY_MS }
                .maxByOrNull { it.amount }?.title?.trim()?.lowercase(Locale.ENGLISH).orEmpty()
            Kicker(str(R.string.story_biggest_day), look)
            Headline(str(R.string.story_day_x_cost, big.index, Money.format(big.total)), look)
            if (mostly.isNotEmpty()) StoryLine(str(R.string.story_pct_of_trip, pct, mostly), look)
            val shown = s.days.takeLast(14)
            val top = shown.maxOfOrNull { it.total }?.coerceAtLeast(1L) ?: 1L
            Row(Modifier.fillMaxWidth().height(120.dp).padding(top = 28.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                shown.forEach { d ->
                    Box(
                        Modifier.weight(1f).fillMaxHeight(0.06f + 0.94f * d.total / top.toFloat())
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                            .background(if (d.index == big.index) HoneyFill else Paper.copy(alpha = 0.22f)),
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEach { d ->
                    val label = if (d.index == big.index) str(R.string.story_day_n, d.index) else if (shown.size <= 8) "${d.index}" else ""
                    Text(
                        label, maxLines = 1, softWrap = false,
                        style = T.small.copy(fontSize = 12.sp, color = if (d.index == big.index) HoneyFill else PaperMuted, fontWeight = if (d.index == big.index) FontWeight.SemiBold else FontWeight.Normal),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        "payer" -> {
            val id = w.topPayer ?: return
            val m = data.member(id)
            val pct = (w.topPayerPaid * 100 / w.total.coerceAtLeast(1)).toInt()
            PersonAvatar(m?.name ?: "?", m?.colorIndex ?: 0, m?.isMe == true, size = 72.dp, ring = HoneyFill)
            Spacer(Modifier.height(20.dp))
            Kicker(str(R.string.paid_the_most_label), look)
            Headline(if (m?.isMe == true) str(R.string.story_you_paid_the_most) else str(R.string.story_x_paid_the_most, data.displayName(id)), look)
            StoryLine(str(R.string.story_out_of_pocket, Money.format(w.topPayerPaid), pct), look)
        }
        "cat" -> {
            val id = w.topCategory ?: return
            val pct = (w.topCategoryAmount * 100 / w.total.coerceAtLeast(1)).toInt()
            val count = data.expensesOf(s.groupId).count { it.sub.id == id }
            Box(Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(HoneyFill), contentAlignment = Alignment.Center) {
                Icon(CategoryIcons.of(id), null, tint = Forest, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(20.dp))
            Kicker(str(R.string.top_category), look)
            Headline(str(R.string.story_x_took_pct, Categories.sub(id)?.name ?: id, pct), look)
            StoryLine(str(R.string.story_x_on_it, Money.format(w.topCategoryAmount), pluralStr(R.plurals.n_expenses, count)), look)
        }
    }
}

@Composable
private fun GlassNumber(value: String, label: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(6.dp)).background(Paper.copy(alpha = 0.08f)).padding(12.dp).semantics(mergeDescendants = true) { }) {
        Text(value, style = T.amount.copy(fontSize = 22.sp, color = Paper))
        Text(label, style = T.small.copy(color = PaperMuted))
    }
}

@Composable
private fun SettledPage(data: AppData, s: Stories.Settled, page: String, look: Look) {
    when (page) {
        "count" -> {
            Text("${s.payments.size}", style = T.display.copy(fontSize = 64.sp, lineHeight = 68.sp, fontWeight = FontWeight.SemiBold, color = C.MoneyIn))
            Headline(str(R.string.story_payments_settled_in, monthName.format(Date(s.month))), look, 24)
            val byUpi = s.payments.count { it.method == "upi" }
            StoryLine(
                if (byUpi > 0) str(R.string.story_cleared_n_by_upi, Money.format(s.total), byUpi) else str(R.string.story_cleared, Money.format(s.total)),
                look,
            )
            s.fastest?.let { f ->
                val who = data.displayName(f.from)
                Row(
                    Modifier.padding(top = 14.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface).padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Clock, null, tint = C.MoneyIn, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        str(R.string.story_fastest, who, pluralStr(R.plurals.n_hours, (f.hours ?: 1L).coerceAtLeast(1L).toInt())),
                        style = T.small.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = C.Ink),
                    )
                }
            }
        }
        "list" -> {
            Kicker(str(R.string.story_settled_title), look)
            Headline(str(R.string.story_cleared, Money.format(s.total)), look, 24)
            Column(Modifier.fillMaxWidth().padding(top = 20.dp).clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
                s.payments.take(6).forEachIndexed { i, p ->
                    val me = data.me(p.groupId)?.id
                    val toMe = p.to == me
                    val other = data.member(if (toMe) p.from else p.to)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp).semantics(mergeDescendants = true) { },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(other?.name ?: "?", other?.colorIndex ?: 0, 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            val name = other?.let { data.displayName(it.id) } ?: "?"
                            Text(
                                if (toMe) str(R.string.story_x_paid_you, name) else str(R.string.story_you_paid_x, name),
                                style = T.bodyStrong.copy(fontSize = 14.sp, color = C.Ink), maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            Text(listOfNotNull(methodName(p.method), data.titleOf(p.groupId), dayMonth.format(Date(p.at))).joinToString(", "), style = T.small.copy(fontSize = 12.sp, color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(Money.format(p.amount), style = T.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (toMe) C.MoneyIn else C.Ink))
                    }
                    if (i < minOf(s.payments.size, 6) - 1) Box(Modifier.padding(start = 62.dp).fillMaxWidth().height(1.dp).background(C.Line))
                }
                if (s.payments.size > 6) Text(
                    str(R.string.story_and_n_more, s.payments.size - 6), style = T.small.copy(color = C.Muted),
                    modifier = Modifier.padding(start = 62.dp, bottom = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun MonthPage(s: Stories.Month, page: String, look: Look) {
    when (page) {
        "share" -> {
            Kicker(if (s.running) str(R.string.story_your_share_so_far) else str(R.string.story_your_share_in, monthName.format(Date(s.month))), look)
            Text(
                Money.format(s.share), style = T.display.copy(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold, color = Forest),
                modifier = Modifier.padding(top = 2.dp).semantics { heading() },
            )
            compareLine(s, short = false)?.let {
                val down = s.share < s.before
                Text(
                    it, style = T.small.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (down) Color(0xFF357065) else HoneyText),
                    modifier = Modifier.padding(top = 10.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.7f)).padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            MiniWeeks(s, Modifier.padding(top = 28.dp))
        }
        "weeks" -> {
            val best = s.weeks.indices.maxByOrNull { s.weeks[it] } ?: 0
            Kicker(str(R.string.story_by_week), look)
            Headline(str(R.string.story_biggest_week, best + 1, Money.format(s.weeks[best])), look, 26)
            MiniWeeks(s, Modifier.padding(top = 28.dp))
        }
        "cats" -> {
            Kicker(str(R.string.story_where_it_went), look)
            Headline(Categories.main(s.top.first().first)?.name ?: "", look, 26)
            Column(Modifier.fillMaxWidth().padding(top = 20.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.6f))) {
                s.top.forEach { (id, v) ->
                    val pct = (v * 100 / s.share.coerceAtLeast(1)).toInt()
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                            Icon(CategoryIcons.of(id), null, tint = Forest, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${Categories.main(id)?.name ?: id}, $pct%", style = T.bodyStrong.copy(fontSize = 14.sp, color = Forest), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Box(Modifier.padding(top = 5.dp).fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Forest.copy(alpha = 0.12f))) {
                                Box(Modifier.fillMaxWidth(pct / 100f).height(5.dp).background(Forest))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(Money.format(v), style = T.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Forest))
                    }
                }
            }
        }
    }
}

/** The four week bars with their amounts above and "Wk n" below; the biggest in deep honey. */
@Composable
private fun MiniWeeks(s: Stories.Month, modifier: Modifier) {
    val top = s.weeks.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    // At least 150dp, taller with large text: a fixed height cut off "Wk 1" under the tallest bar
    Row(modifier.fillMaxWidth().heightIn(min = 150.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
        s.weeks.forEachIndexed { i, v ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Money.short(v), style = T.small.copy(fontSize = 11.sp, color = HoneyText, fontWeight = if (v == top) FontWeight.SemiBold else FontWeight.Normal), maxLines = 1)
                Box(
                    Modifier.padding(vertical = 6.dp).fillMaxWidth().height((6 + 104 * v / top).toInt().dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                        .background(if (v == top) HoneyDeep else Forest.copy(alpha = if (s.running && i == 3) 0.45f else 1f)),
                )
                Text(str(R.string.story_wk_n, i + 1), style = T.small.copy(fontSize = 12.sp, color = HoneyText))
            }
        }
    }
}
