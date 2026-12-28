package app.splitr.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.R
import app.splitr.data.GroupPresets
import app.splitr.ui.screens.GroupAvatar
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T

/*
 * One empty-state recipe for the whole app (v1.30, canvas boards 17–21), taken from Just me:
 * a small picture of what will fill the page (no card around it), one 18sp line, one muted
 * sentence, and up to three starter chips that open the right form with something filled in.
 */

/**
 * Centers an empty state in the height left below the page's header, so it sits in the middle
 * of the screen rather than under the header. Give it Modifier.weight(1f) in a Column. Scrolls
 * when it doesn't fit (large text, small phones).
 */
@Composable
fun CenteredEmpty(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val fill = if (constraints.hasBoundedHeight) Modifier.heightIn(min = maxHeight) else Modifier
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).then(fill),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

/**
 * The same in a LazyColumn: as an item (with [key]) it fills what's left of the list's viewport
 * below the items above it, inside the list's content padding, and centers its content there.
 * Measured with the list at the top, so scrolling never makes it grow.
 */
@Composable
fun CenteredEmptyItem(state: LazyListState, key: Any, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val last = remember(state, key) { IntArray(1) }
    val rest by remember(state, key) {
        derivedStateOf {
            val info = state.layoutInfo
            val me = info.visibleItemsInfo.firstOrNull { it.key == key }
            if (me != null && state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0) {
                val height = info.viewportSize.height - info.beforeContentPadding - info.afterContentPadding
                last[0] = (height - me.offset).coerceAtLeast(0)
            }
            last[0]
        }
    }
    val min = with(LocalDensity.current) { rest.toDp() }
    Column(
        modifier.fillMaxWidth().heightIn(min = min),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/** A starter chip: a tinted tile with an icon, a label, and what it opens. */
data class Starter(val label: String, val icon: ImageVector, val tint: Color, val ink: Color, val onClick: () -> Unit)

/** A starter in a category's own colours, like the category tiles in lists. */
@Composable
fun categoryStarter(label: String, categoryId: String, onClick: () -> Unit): Starter {
    val ink = C.categoryColor(categoryId)
    return Starter(label, CategoryIcons.of(categoryId), ink.copy(alpha = 0.13f), ink, onClick)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    starters: List<Starter> = emptyList(),
    link: String? = null,
    onLink: (() -> Unit)? = null,
    art: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.clearAndSetSemantics { }) { art() }
        Text(
            title, style = T.heading.copy(fontSize = 18.sp), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp).semantics { heading() },
        )
        Text(
            body, style = T.body.copy(color = C.Muted), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp, start = 16.dp, end = 16.dp),
        )
        if (starters.isNotEmpty()) StarterChips(starters, Modifier.padding(top = 20.dp))
        if (link != null && onLink != null) {
            TextButton(onClick = onLink, modifier = Modifier.padding(top = 8.dp)) {
                Text(link, style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StarterChips(starters: List<Starter>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        starters.forEach { s ->
            Row(
                Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
                    .border(1.dp, C.Line, RoundedCornerShape(Radius.md))
                    .pressable(onClick = s.onClick).padding(start = 8.dp, end = 14.dp)
                    .semantics(mergeDescendants = true) { onClick(label = s.label) { s.onClick(); true } },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(s.tint), contentAlignment = Alignment.Center) {
                    Icon(s.icon, null, tint = s.ink, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(s.label, style = T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold), maxLines = 1)
            }
        }
    }
}

// ---------------------------------------------------------------- the pictures (150×100dp)

private fun DrawScope.bar(x1: Float, y: Float, x2: Float, c: Color, w: Float = 2.5f) {
    val u = 1.dp.toPx()
    drawLine(c, Offset(x1 * u, y * u), Offset(x2 * u, y * u), w * u, StrokeCap.Round)
}

/** A white paper card with a hairline edge, placed in the 150×100 frame. */
@Composable
private fun Paper(x: Int, y: Int, w: Int, h: Int, radius: Int = 6, draw: DrawScope.() -> Unit = {}) {
    Box(
        Modifier.offset(x.dp, y.dp).size(w.dp, h.dp).clip(RoundedCornerShape(radius.dp)).background(C.Surface)
            .border(1.dp, C.Line, RoundedCornerShape(radius.dp)).drawBehind(draw),
    )
}

@Composable
private fun Spark(x: Int, y: Int, size: Int = 14, color: Color = C.Brass) {
    Icon(Ic.Star4, null, tint = color, modifier = Modifier.offset(x.dp, y.dp).size(size.dp))
}

@Composable
private fun Badge(x: Int, y: Int, icon: ImageVector, size: Int = 22, bg: Color = C.Evergreen, ink: Color = C.OnBrand) {
    Box(Modifier.offset(x.dp, y.dp).size(size.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = ink, modifier = Modifier.size((size * 0.62f).dp))
    }
}

/** Receipts: a honey one behind, a white one with lines and a green plus (Just me, a group, a 1:1). */
@Composable
fun ArtReceipts() {
    Box(Modifier.size(150.dp, 100.dp)) {
        Box(Modifier.offset(38.dp, 14.dp).size(62.dp, 78.dp).rotate(-8f).clip(RoundedCornerShape(6.dp)).background(C.BrassTint))
        val rim = C.Muted.copy(alpha = 0.45f); val line = C.Line; val ink = C.Ink; val green = C.Evergreen
        Paper(52, 8, 62, 80) {
            val u = 1.dp.toPx()
            bar(10f, 16f, 40f, rim); bar(10f, 26f, 52f, rim); bar(10f, 36f, 34f, rim)
            drawLine(line, Offset(10 * u, 56 * u), Offset(52 * u, 56 * u), 1.5f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * u, 3 * u)))
            bar(10f, 67f, 28f, ink, 3f); bar(40f, 67f, 52f, green, 3f)
        }
        Badge(111, 9, Ic.Plus)
        Spark(20, 28)
    }
}

/** Groups: three group discs fanned out (a flat, a trip, a chai run) with a green plus. */
@Composable
fun ArtGroups() {
    Box(Modifier.size(150.dp, 100.dp)) {
        // Each disc on a white ring, so they read as stacked cards
        @Composable
        fun disc(id: String, size: Int, x: Int, y: Int, turn: Float) {
            GroupPresets.of(id)?.let {
                Box(Modifier.offset(x.dp, y.dp).rotate(turn).clip(CircleShape).background(C.Surface).padding(3.dp)) { GroupAvatar(it, size) }
            }
        }
        disc("flatmates", 50, 10, 34, -12f)
        disc("coffee_chai", 50, 84, 34, 12f)
        disc("road_trip", 58, 43, 14, 0f)
        Badge(114, 8, Ic.Plus)
        Spark(10, 12)
    }
}

/** Insights: a small card with three bars on a dashed baseline. */
@Composable
fun ArtChart() {
    Box(Modifier.size(150.dp, 100.dp)) {
        val stone = C.Stone; val green = C.Evergreen; val honey = C.BrassTint; val line = C.Line; val rim = C.Muted.copy(alpha = 0.45f)
        Paper(37, 8, 76, 84, radius = 8) {
            val u = 1.dp.toPx()
            bar(12f, 14f, 34f, rim)
            drawRoundRect(stone, Offset(12 * u, 44 * u), androidx.compose.ui.geometry.Size(12 * u, 26 * u), androidx.compose.ui.geometry.CornerRadius(3 * u))
            drawRoundRect(green, Offset(30 * u, 26 * u), androidx.compose.ui.geometry.Size(12 * u, 44 * u), androidx.compose.ui.geometry.CornerRadius(3 * u))
            drawRoundRect(honey, Offset(48 * u, 36 * u), androidx.compose.ui.geometry.Size(12 * u, 34 * u), androidx.compose.ui.geometry.CornerRadius(3 * u))
            drawLine(line, Offset(8 * u, 72 * u), Offset(66 * u, 72 * u), 1.5f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * u, 3 * u)))
        }
        Spark(118, 10)
        Spark(18, 42, 10, C.Evergreen)
    }
}

/** Search: a receipt with a magnifying glass over its corner. */
@Composable
fun ArtSearch() {
    Box(Modifier.size(150.dp, 100.dp)) {
        val rim = C.Muted.copy(alpha = 0.45f)
        Paper(40, 8, 60, 80) { bar(10f, 16f, 40f, rim); bar(10f, 26f, 50f, rim); bar(10f, 36f, 32f, rim) }
        val green = C.Evergreen; val tint = C.EvergreenTint
        Canvas(Modifier.size(150.dp, 100.dp)) {
            val u = 1.dp.toPx()
            drawCircle(tint.copy(alpha = 0.9f), 17 * u, Offset(94 * u, 60 * u))
            drawCircle(green, 17 * u, Offset(94 * u, 60 * u), style = Stroke(3 * u))
            drawLine(green, Offset(106 * u, 72 * u), Offset(118 * u, 84 * u), 4 * u, StrokeCap.Round)
        }
        Spark(16, 22)
    }
}

/** Activity: a short timeline card with a clock badge. */
@Composable
fun ArtTimeline() {
    Box(Modifier.size(150.dp, 100.dp)) {
        val rim = C.Muted.copy(alpha = 0.45f); val dots = listOf(C.EvergreenTint, C.BrassTint, C.Stone)
        Paper(40, 12, 70, 76, radius = 8) {
            val u = 1.dp.toPx()
            listOf(34f, 24f, 30f).forEachIndexed { i, l ->
                val y = 16f + i * 18f
                drawCircle(dots[i], 5 * u, Offset(14 * u, y * u))
                bar(26f, y, 26f + l, rim)
            }
        }
        Badge(98, 6, Ic.Clock, size = 28)
        Spark(16, 40)
    }
}

/** All square: two people with a green tick between them. [right] null: a friends disc. */
@Composable
fun ArtSquare(left: Pair<String, Int>, right: Pair<String, Int>? = null) {
    Box(Modifier.size(150.dp, 100.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.offset((-30).dp, 2.dp).clip(CircleShape).background(C.Porcelain).padding(3.dp)) { Avatar(left.first, left.second, size = 48.dp) }
        Box(Modifier.offset(30.dp, 2.dp).clip(CircleShape).background(C.Porcelain).padding(3.dp)) {
            if (right != null) Avatar(right.first, right.second, size = 48.dp)
            else Box(Modifier.size(48.dp).clip(CircleShape).background(C.BrassTint), contentAlignment = Alignment.Center) {
                Icon(Ic.Users, null, tint = C.Ink, modifier = Modifier.size(22.dp))
            }
        }
        Box(Modifier.offset(0.dp, 2.dp).size(32.dp).clip(CircleShape).background(C.Porcelain).padding(3.dp).clip(CircleShape).background(C.Evergreen), contentAlignment = Alignment.Center) {
            Icon(Ic.Check, null, tint = C.OnBrand, modifier = Modifier.size(15.dp))
        }
        Spark(48, -34)
        Spark(-54, -30, 10, C.Evergreen)
    }
}

/** Nothing active: one faded group, a lock badge on it, a dashed floor. */
@Composable
fun ArtHidden(preset: GroupPresets.Preset?) {
    Box(Modifier.size(150.dp, 100.dp)) {
        val line = C.Line
        Canvas(Modifier.size(150.dp, 100.dp)) {
            val u = 1.dp.toPx()
            drawLine(line, Offset(40 * u, 88 * u), Offset(110 * u, 88 * u), 1.5f * u, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * u, 3 * u)))
        }
        val p = preset ?: GroupPresets.of(GroupPresets.DEFAULT)
        if (p != null) GroupAvatar(p, 56, Modifier.offset(47.dp, 22.dp).alpha(0.55f))
        Badge(94, 16, Ic.Lock, size = 26, bg = C.Stone, ink = C.Ink)
        Spark(18, 30)
    }
}
