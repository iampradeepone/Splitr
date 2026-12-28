package app.splitr.ui.components

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.ThemeState

/*
 * Edge-to-edge heroes (v1.29, the canvas "Home, edge to edge"): a forest block that runs to the
 * screen's edges with only its bottom corners rounded, a white panel that floats on its bottom edge,
 * and the status bar that turns forest with light icons while the hero is under it.
 */

/** How many tab pages have their hero under the clock; while any has, the tabs' paper strip steps aside. */
object StatusTone {
    var forest by mutableIntStateOf(0)
}

/**
 * While [active]: light status-bar icons, and no paper strip behind the clock, so the hero itself
 * shows under it. For the tab pages (Home, Profile).
 */
@Composable
fun ForestStatusWhile(active: Boolean) {
    DisposableEffect(active) {
        if (active) { HeroBars.count++; StatusTone.forest++ }
        onDispose { if (active) { HeroBars.count--; StatusTone.forest-- } }
    }
}

/** While [active]: light status-bar icons only (pages that paint their own strip, like a group). */
@Composable
fun LightStatusIconsWhile(active: Boolean) {
    DisposableEffect(active) {
        if (active) HeroBars.count++
        onDispose { if (active) HeroBars.count-- }
    }
}

/** Lays [content] out [by] wider on each side than its slot, so it reaches the screen's edges. */
@Composable
fun EdgeBleed(by: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, c ->
        val extra = by.roundToPx()
        val wide = c.copy(minWidth = 0, maxWidth = if (c.hasBoundedWidth) c.maxWidth + 2 * extra else c.maxWidth)
        val placeables = measurables.map { it.measure(wide) }
        val h = placeables.maxOfOrNull { it.height } ?: 0
        layout(if (c.hasBoundedWidth) c.maxWidth else placeables.maxOfOrNull { it.width } ?: 0, h) {
            placeables.forEach { it.place(-extra, 0) }
        }
    }
}

/**
 * The forest hero, edge to edge: flat forest with a soft honey glow in the top-right (no star, no
 * dots), bottom corners rounded 32dp. [bleed] is the side padding of the page it sits in.
 * [bottom] leaves room for a panel that floats on its edge.
 */
@Composable
fun EdgeHero(modifier: Modifier = Modifier, bleed: Dp = Gutter, bottom: Dp = 24.dp, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
    EdgeBleed(bleed, modifier) {
        Column(
            // No outline even at night (v1.29.2): its top edge drew a line under the clock
            Modifier.fillMaxWidth().clip(shape).background(C.Night)
                .drawBehind { heroGlow(0f) }
                .padding(start = bleed, end = bleed, bottom = bottom),
            content = content,
        )
    }
}

/**
 * The page's own header (G1): no forest block, just the content on the paper, with
 * [bottom] space under it. Takes the place of [EdgeHero] on Home and the group page.
 */
@Composable
fun FlatHero(modifier: Modifier = Modifier, bottom: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(bottom = bottom), content = content)
}

/** A round button on the paper: an ink icon on a white disc (the flat header's back, search and ⋯). */
@Composable
fun PaperIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(C.Surface)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = C.Ink, modifier = Modifier.size(20.dp)) }
}

/** The hero's soft honey glow in its top-right corner; [heroTop] is where the hero starts, in this drawing's space. */
fun DrawScope.heroGlow(heroTop: Float) {
    val r = size.width * 0.42f
    val c = Offset(size.width - r * 0.35f, heroTop + r * 0.15f)
    drawCircle(Brush.radialGradient(listOf(Color(0x33FCE7B6), Color(0x00FCE7B6)), center = c, radius = r), radius = r, center = c)
}

/**
 * For pages whose list starts below the clock (so pinned headings never slide under it): paints
 * the strip behind the clock as the top of the hero, glow and all, so hero and status bar read as
 * one block (v1.29.2). [heroTop] is where the hero's top currently is, measured from the strip's top;
 * null once the hero has scrolled away, when the strip turns paper.
 */
@Composable
fun HeroStatusStrip(heroTop: () -> Float?, modifier: Modifier = Modifier) {
    val forest = C.Night
    val paper = C.Porcelain
    Box(
        modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).clipToBounds().drawBehind {
            val top = heroTop()
            if (top == null) drawRect(paper) else { drawRect(forest); heroGlow(top) }
        },
    )
}

/** Moves this up by [by] and gives the space back, so the next item follows straight on. */
fun Modifier.pullUp(by: Dp): Modifier = layout { m, c ->
    val p = m.measure(c)
    val up = by.roundToPx()
    layout(p.width, (p.height - up).coerceAtLeast(0)) { p.place(0, -up) }
}

/** A round button on forest: a light icon on a see-through paper disc. */
@Composable
fun GlassIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(C.InkGlass)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = C.OnInk, modifier = Modifier.size(20.dp)) }
}
