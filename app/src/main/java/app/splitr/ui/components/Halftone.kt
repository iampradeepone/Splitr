package app.splitr.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The forest cards' motif (v1.17): a small square grid of even dots in
 * the top-right corner with a honey four-pointed star over it, like a stamp on a ticket. The
 * amounts on the left sit on plain forest. Drawn behind the content, built once per size, static.
 *
 * Kept under its old name so every forest surface (hero cards, the payment screen, the logo
 * tile) picks it up. [star] is off for small tiles where the star would crowd the content.
 */
fun Modifier.halftone(
    color: Color = Color(0xFFF7F2ED),
    spacing: Dp = 12.dp,
    dot: Dp = 1.3.dp,
    star: Boolean = true,
    starColor: Color = Color(0xFFFCE7B6),
    /** On a full-screen page, the status bar's height: the art starts below the clock and icons. */
    topInset: Dp = 0.dp,
): Modifier = drawWithCache {
    val step = spacing.toPx()
    val r = dot.toPx()
    // The grid takes about a third of the width, never more than 9 × 6 dots
    val cols = ((size.width * 0.32f) / step).toInt().coerceIn(3, 9)
    val rows = ((size.height * 0.45f) / step).toInt().coerceIn(2, 6)
    val right = size.width - 16.dp.toPx()
    val top = 14.dp.toPx() + topInset.toPx()
    val dots = Path()
    for (row in 0 until rows) for (col in 0 until cols) {
        dots.addOval(Rect(Offset(right - col * step, top + row * step), r))
    }
    // The star sits over the grid, a little left of centre
    val s = (if (size.height < 120.dp.toPx()) 18.dp else 28.dp).toPx()
    val cx = right - (cols - 1) * step * 0.62f
    val cy = top + (rows - 1) * step * 0.55f
    val starPath = Path().apply {
        // Four concave points, the same shape as Ic.Star4
        moveTo(cx, cy - s / 2)
        quadraticBezierTo(cx + s * 0.06f, cy - s * 0.06f, cx + s / 2, cy)
        quadraticBezierTo(cx + s * 0.06f, cy + s * 0.06f, cx, cy + s / 2)
        quadraticBezierTo(cx - s * 0.06f, cy + s * 0.06f, cx - s / 2, cy)
        quadraticBezierTo(cx - s * 0.06f, cy - s * 0.06f, cx, cy - s / 2)
        close()
    }
    val tint = color.copy(alpha = 0.20f)
    onDrawBehind {
        // v1.27: the dot grid is gone from every forest card (it read as noise); only the honey star stays
        if (star) drawPath(starPath, starColor)
    }
}
