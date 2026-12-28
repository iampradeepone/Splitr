package app.splitr.ui.components

import app.splitr.R
import app.splitr.str

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import kotlinx.coroutines.launch

/*
 * The sign-off at the end of a page (v1.30, canvas "Splitr page footers", direction B: the
 * letterpress seal). One family for Home, Groups, Insights and Profile, centred: a fine engraved
 * rosette with the page's picture on a paper disc in its middle, the page's line in pale ink with a
 * pressed highlight, a hairline either side of the honey star, and one or two lines of small print.
 *
 * It's drawn complete, with no play-in, so it looks the same every time a page opens (21 Dec
 * 2026; it used to draw itself in over about 1.5s). The parts still read a [FooterClock], now
 * pinned at its end. Tap the star to twinkle it. Screen readers hear it once, as one sentence.
 */

/** The timeline the footer's parts read from: [at] gives a part's eased 0..1 progress. */
class FooterClock(private val ms: () -> Float) {
    fun at(start: Int, duration: Int): Float =
        EaseStandard.transform(((ms() - start) / duration).coerceIn(0f, 1f))
}

@Composable
fun PageFooter(
    lines: List<String>,
    small: String,
    pictureCount: Int,
    modifier: Modifier = Modifier,
    smallFor: (FooterClock) -> String = { small },
    picture: @Composable (FooterClock) -> Unit,
) {
    val still = rememberReduceMotion()
    val n = pictureCount.coerceAtLeast(1)
    val t0 = 80 * n + 300
    val t1 = t0 + 120 * lines.size + 250
    val twinkle = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    // Always at the end of the old play-in: every part fully drawn, nothing moves on load
    val clock = remember { FooterClock { Float.MAX_VALUE } }
    val engrave = C.Line2
    val paper = C.Porcelain
    val honey = Color(0xFFE0A500)
    val dark = app.splitr.ui.theme.ThemeState.dark
    // Pressed into the paper: pale ink with a light edge under each letter (a dark one at night)
    val pressed = T.display.copy(
        fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-1).sp,
        color = C.FootInk, textAlign = TextAlign.Center,
        shadow = Shadow(if (dark) Color.Black.copy(alpha = 0.55f) else Color.White, Offset(0f, 2f), 0f),
    )
    val shownSmall = smallFor(clock)

    Column(
        modifier.fillMaxWidth().padding(top = 48.dp, bottom = 12.dp)
            .clearAndSetSemantics { contentDescription = str(R.string.app_name) + ". " + lines.joinToString(" ") + " " + small },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The seal: a ring and twelve fine ellipses, with the page's picture on paper in the middle
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            Canvas(
                Modifier.matchParentSize().graphicsLayer {
                    val q = clock.at(0, 700)
                    alpha = q; rotationZ = -30f * (1f - q)
                    val sc = 0.85f + 0.15f * q; scaleX = sc; scaleY = sc
                },
            ) {
                val r = size.minDimension / 2f
                val hair = Stroke(width = 0.8.dp.toPx())
                drawCircle(engrave, r - 0.5.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
                for (k in 0 until 12) {
                    rotate(k * 15f) {
                        drawOval(engrave, Offset(center.x - r * 0.9f, center.y - r * 0.34f), Size(r * 1.8f, r * 0.68f), style = hair)
                    }
                }
            }
            Box(Modifier.clip(CircleShape).background(paper).padding(7.dp), contentAlignment = Alignment.Center) { picture(clock) }
        }
        val rise = with(LocalDensity.current) { 14.dp.toPx() }
        Column(Modifier.padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            lines.forEachIndexed { k, line ->
                Text(
                    line, style = pressed,
                    modifier = Modifier.graphicsLayer { val q = clock.at(t0 + 120 * k, 600); alpha = q; translationY = rise * (1f - q) },
                )
            }
        }
        // A hairline either side of the star, drawing out from it
        Row(Modifier.padding(top = 18.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.weight(1f).height(1.dp)
                    .graphicsLayer { scaleX = clock.at(t1, 500); transformOrigin = TransformOrigin(1f, 0.5f) }
                    .background(engrave),
            )
            Box(
                Modifier.size(28.dp).clip(RoundedCornerShape(50))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        if (!still) scope.launch { twinkle.snapTo(0f); twinkle.animateTo(1f, tween(Dur.Flourish, easing = LinearEasing)) }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    Modifier.size(13.dp).graphicsLayer {
                        val q = minOf(clock.at(t1 - 100, 700), EaseStandard.transform(twinkle.value))
                        val sc = if (q < 0.6f) q / 0.6f * 1.25f else 1.25f - 0.25f * ((q - 0.6f) / 0.4f)
                        scaleX = sc; scaleY = sc
                        rotationZ = -45f * (1f - q)
                        alpha = (q * 2f).coerceAtMost(1f)
                    },
                ) {
                    val s = size.minDimension
                    val cx = size.width / 2; val cy = size.height / 2
                    drawPath(Path().apply {
                        moveTo(cx, cy - s / 2)
                        quadraticBezierTo(cx + s * 0.06f, cy - s * 0.06f, cx + s / 2, cy)
                        quadraticBezierTo(cx + s * 0.06f, cy + s * 0.06f, cx, cy + s / 2)
                        quadraticBezierTo(cx - s * 0.06f, cy + s * 0.06f, cx - s / 2, cy)
                        quadraticBezierTo(cx - s * 0.06f, cy - s * 0.06f, cx, cy - s / 2)
                        close()
                    }, honey)
                }
            }
            Box(
                Modifier.weight(1f).height(1.dp)
                    .graphicsLayer { scaleX = clock.at(t1, 500); transformOrigin = TransformOrigin(0f, 0.5f) }
                    .background(engrave),
            )
        }
        Text(
            shownSmall, style = T.small.copy(fontSize = 13.sp, lineHeight = 19.sp, color = C.Muted, textAlign = TextAlign.Center),
            modifier = Modifier.padding(top = 10.dp).graphicsLayer { alpha = clock.at(t1 + 150, 600) },
        )
    }
}

/** One piece of a footer picture popping in: [i] is its place in the row. */
fun Modifier.footerPop(clock: FooterClock, i: Int): Modifier = graphicsLayer {
    val p = clock.at(200 + 80 * i, 450)
    val s = 0.6f + 0.4f * p
    scaleX = s; scaleY = s; alpha = p
}

/** Profile's picture: a forest tile with a lock whose shackle drops shut once it has popped in. */
@Composable
fun FooterLock(clock: FooterClock) {
    Box(
        Modifier.footerPop(clock, 0).size(38.dp).clip(RoundedCornerShape(8.dp)).background(C.Night),
        contentAlignment = Alignment.Center,
    ) {
        val paper = C.OnInk
        Canvas(Modifier.size(20.dp)) {
            val u = size.width / 24f
            val stroke = Stroke(width = 1.6f * u, cap = StrokeCap.Round)
            drawRoundRect(paper, Offset(5 * u, 11 * u), Size(14 * u, 10 * u), CornerRadius(2.5f * u), style = stroke)
            // The shackle starts raised and clicks down 350ms in
            val q = clock.at(550, 500)
            val lift = (1f - q) * 3.5f * u
            drawPath(Path().apply {
                moveTo(8 * u, 11 * u - lift)
                lineTo(8 * u, 8 * u - lift)
                cubicTo(8 * u, 5.8f * u - lift, 9.8f * u, 4 * u - lift, 12 * u, 4 * u - lift)
                cubicTo(14.2f * u, 4 * u - lift, 16 * u, 5.8f * u - lift, 16 * u, 8 * u - lift)
                lineTo(16 * u, 11 * u - lift)
            }, paper, style = stroke)
        }
    }
}

/** Insights' picture: four small bars, the tallest in honey, rising one after another. */
@Composable
fun FooterBars(clock: FooterClock) {
    // Forest on paper; a lighter green at night, where forest would vanish into the dark disc
    val ink = if (app.splitr.ui.theme.ThemeState.dark) C.Evergreen else C.Night
    val bars = listOf(22 to ink, 30 to Color(0xFFE0A500), 13 to ink, 8 to ink)
    Row(Modifier.size(40.dp), horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.Bottom) {
        bars.forEachIndexed { i, (h, c) ->
            Box(
                Modifier.padding(bottom = 5.dp).width(6.dp).height(h.dp)
                    .graphicsLayer { scaleY = clock.at(200 + 80 * i, 450); transformOrigin = TransformOrigin(0.5f, 1f) }
                    .clip(RoundedCornerShape(3.dp)).background(c),
            )
        }
    }
}

/** The footer's seal, still: the engraved rosette with [content] on a paper disc (the lock screen, v1.30). */
@Composable
fun SealRosette(
    size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier,
    /** The engraving's colour and what's behind it: a receipt's paper, or the forest. */
    engrave: Color = C.Line2, paper: Color = C.Porcelain,
    /** How far it has turned into place, 0 to 1. */
    drawn: () -> Float = { 1f },
    content: @Composable () -> Unit,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize().graphicsLayer { val q = drawn(); alpha = q; rotationZ = -30f * (1f - q) }) {
            val r = this.size.minDimension / 2f
            val hair = Stroke(width = 0.8.dp.toPx())
            drawCircle(engrave, r - 0.5.dp.toPx(), style = Stroke(width = 1.dp.toPx()))
            for (k in 0 until 12) {
                rotate(k * 15f) {
                    drawOval(engrave, Offset(center.x - r * 0.9f, center.y - r * 0.34f), Size(r * 1.8f, r * 0.68f), style = hair)
                }
            }
        }
        Box(Modifier.clip(CircleShape).background(paper).padding(8.dp), contentAlignment = Alignment.Center) { content() }
    }
}

/** The footer's hairline with the honey star in the middle, still. */
@Composable
fun StarRule(modifier: Modifier = Modifier, engrave: Color = C.Line2, honey: Color = Color(0xFFE0A500)) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(engrave))
        Canvas(Modifier.padding(horizontal = 8.dp).size(13.dp)) {
            val s = this.size.minDimension
            val cx = this.size.width / 2; val cy = this.size.height / 2
            drawPath(Path().apply {
                moveTo(cx, cy - s / 2)
                quadraticBezierTo(cx + s * 0.06f, cy - s * 0.06f, cx + s / 2, cy)
                quadraticBezierTo(cx + s * 0.06f, cy + s * 0.06f, cx, cy + s / 2)
                quadraticBezierTo(cx - s * 0.06f, cy + s * 0.06f, cx - s / 2, cy)
                quadraticBezierTo(cx - s * 0.06f, cy - s * 0.06f, cx, cy - s / 2)
                close()
            }, honey)
        }
        Box(Modifier.weight(1f).height(1.dp).background(engrave))
    }
}

// ---------------------------------------------------------------- Where it starts

/** The footer's own top space may sit above the bottom bar; the seal itself never does. */
private val FooterPeek = 24.dp

/** Space to leave above a footer so it starts under the first screen, whose usable height is [fold]; 0 when the page is longer. */
internal fun footerGap(fold: Int, content: Int): Int = (fold - content).coerceAtLeast(0)

/**
 * The footer always starts just under the first screen (v1.32), however little is on the page: a
 * short page used to show it cut in half by the bottom bar. Gives the height for a spacer item
 * with [key], placed right before the footer in a lazy list. The items above are measured
 * whenever the first of them is on screen, so scrolling never changes it.
 */
@Composable
fun rememberFooterGap(list: LazyListState, key: Any): Dp {
    val density = LocalDensity.current
    val under = with(density) { (navBarSpace() - FooterPeek).roundToPx() }
    var gap by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(list, under) {
        snapshotFlow {
            val info = list.layoutInfo
            val first = info.visibleItemsInfo.firstOrNull { it.index == 0 } ?: return@snapshotFlow null
            val me = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return@snapshotFlow 0
            footerGap(info.viewportSize.height - under, me.offset - first.offset)
        }.collect { if (it != null) gap = it }
    }
    return with(density) { gap.toDp() }
}

/** The same in a scrolling column: put it right before the footer. */
@Composable
fun FooterGap(scroll: ScrollState) {
    val density = LocalDensity.current
    val under = with(density) { (navBarSpace() - FooterPeek).roundToPx() }
    var above by rememberSaveable { mutableIntStateOf(-1) }
    val gap = if (above < 0 || scroll.viewportSize == 0) 0 else footerGap(scroll.viewportSize - under, above)
    Spacer(Modifier.onPlaced { above = it.positionInParent().y.toInt() }.height(with(density) { gap.toDp() }))
}
