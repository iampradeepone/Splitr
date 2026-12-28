package app.splitr.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import app.splitr.ui.theme.C
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * A row of chips that scrolls sideways, with its edges fading out wherever there is more to
 * scroll to: the fade says "there's more this way" without an arrow or a scrollbar. No fade
 * once an end is reached, so the first and last chips sit crisp.
 */
@Composable
fun Modifier.fadingHorizontalScroll(state: ScrollState = rememberScrollState(), edge: Dp = 24.dp): Modifier =
    this.edgeFade(state, edge).horizontalScroll(state)

fun Modifier.edgeFade(state: ScrollState, edge: Dp = 24.dp): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val w = edge.toPx().coerceAtMost(size.width / 3f)
        if (w <= 0f) return@drawWithContent
        // In right-to-left layouts the scroll starts at the right edge
        val rtl = layoutDirection == LayoutDirection.Rtl
        val moreAtStart = state.value > 0
        val moreAtEnd = state.value < state.maxValue
        val (moreLeft, moreRight) = if (rtl) moreAtEnd to moreAtStart else moreAtStart to moreAtEnd
        if (moreLeft) drawRect(
            Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), startX = 0f, endX = w),
            size = Size(w, size.height), blendMode = BlendMode.DstIn,
        )
        if (moreRight) drawRect(
            Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - w, endX = size.width),
            topLeft = Offset(size.width - w, 0f), size = Size(w, size.height), blendMode = BlendMode.DstIn,
        )
    }

/**
 * Scrolls a chip into view when it becomes the chosen one, so a scope picked elsewhere (search
 * opened from a long-named group) is visible rather than off the edge of its row.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun Modifier.showWhenChosen(chosen: Boolean): Modifier {
    val requester = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(chosen) { if (chosen) requester.bringIntoView() }
    return this.bringIntoViewRequester(requester)
}

/**
 * A page that scrolls up and down with its cut edges softened: content fades into the paper at the
 * top and bottom while there's more that way, instead of being sliced off. For pages and sheets on
 * [C.Porcelain], or on [paper] when the page has its own colour.
 */
@Composable
fun Modifier.softVerticalScroll(state: ScrollState = rememberScrollState(), paper: Color? = null): Modifier =
    this.softEdges(state, paper = paper).verticalScroll(state)

/** The fade of [softVerticalScroll] on its own, for a lazy list. Painted over the content, so it needs no extra layer. */
fun Modifier.softEdges(state: ScrollableState, top: Boolean = true, bottom: Boolean = true, edge: Dp = 14.dp, paper: Color? = null): Modifier =
    this.drawWithContent {
        drawContent()
        val h = edge.toPx().coerceAtMost(size.height / 3f)
        if (h <= 0f) return@drawWithContent
        @Suppress("NAME_SHADOWING") val paper = paper ?: C.Porcelain
        val clear = paper.copy(alpha = 0f)
        if (top && state.canScrollBackward) drawRect(Brush.verticalGradient(listOf(paper, clear), startY = 0f, endY = h), size = Size(size.width, h))
        if (bottom && state.canScrollForward) drawRect(
            Brush.verticalGradient(listOf(clear, paper), startY = size.height - h, endY = size.height),
            topLeft = Offset(0f, size.height - h), size = Size(size.width, h),
        )
    }
