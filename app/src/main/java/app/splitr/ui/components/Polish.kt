package app.splitr.ui.components

import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import app.splitr.str
import app.splitr.R
import androidx.compose.ui.semantics.contentDescription
import app.splitr.ui.theme.Radius
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import app.splitr.data.MemberEntity
import app.splitr.data.Money
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T

/**
 * Money set the premium way: the ₹ sign and the paise smaller than the rupees, in the same weight,
 * so "₹20,198.83" reads as twenty thousand first. Large amounts also set them a little lighter; in
 * rows they stay larger and in full colour, to be readable. Works on any text [Money.format] makes,
 * including a leading minus.
 */
fun moneyAnnotated(text: String, style: TextStyle, small: Float? = null): AnnotatedString {
    val large = style.fontSize.isSp && style.fontSize.value >= 24f
    val minor = SpanStyle(
        fontSize = (small ?: if (large) 0.62f else 0.76f).em,
        color = if (large && style.color.isSpecified) style.color.copy(alpha = style.color.alpha * 0.7f) else Color.Unspecified,
    )
    val signEnd = text.indexOf('₹').let { if (it < 0) 0 else it + 1 }
    val dot = text.lastIndexOf('.').takeIf { it > signEnd } ?: text.length
    return buildAnnotatedString {
        if (signEnd > 0) withStyle(minor) { append(text.substring(0, signEnd)) }
        append(text.substring(signEnd, dot))
        if (dot < text.length) withStyle(minor) { append(text.substring(dot)) }
    }
}

/** Tabular figures, so digits don't shift as amounts change or count up. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/** An amount in paise, set with [moneyAnnotated] and tabular figures. Read out as the plain amount. */
@Composable
fun MoneyText(paise: Long, style: TextStyle, modifier: Modifier = Modifier, small: Float? = null, prefix: String = "") {
    val plain = prefix + Money.format(paise)
    Text(
        moneyAnnotated(plain, style, small), modifier,
        style = style.tabular(), maxLines = 1, softWrap = false,
    )
}

/** [MoneyText] that shrinks (down to half) instead of clipping, for hero amounts. */
@Composable
fun FitMoneyText(paise: Long, style: TextStyle, modifier: Modifier = Modifier, minScale: Float = 0.5f) =
    FitMoneyString(Money.format(paise), style, modifier, minScale)

/** Like [FitMoneyText] for text that may or may not be an amount ("₹1,200.50", "Settled"). */
@Composable
fun FitMoneyString(plain: String, style: TextStyle, modifier: Modifier = Modifier, minScale: Float = 0.5f) {
    var factor by remember(style) { mutableFloatStateOf(1f) }
    var prevLen by remember(style) { mutableIntStateOf(plain.length) }
    if (plain.length < prevLen) factor = 1f
    prevLen = plain.length
    Text(
        moneyAnnotated(plain, style), modifier,
        style = style.tabular().copy(fontSize = style.fontSize * factor), maxLines = 1, softWrap = false,
        onTextLayout = { r -> if (r.didOverflowWidth && factor > minScale) factor = (factor * 0.92f).coerceAtLeast(minScale) },
    )
}

/**
 * Up to [max] members' faces, overlapping, each with a [ring] the colour of what's behind them,
 * then "+2" for the rest. Faces never go below 24dp, so the initials inside stay readable.
 */
@Composable
fun MemberStack(
    members: List<MemberEntity>, modifier: Modifier = Modifier, size: Dp = 24.dp, ring: Color = C.Surface, max: Int = 3,
    countColor: Color = C.Muted,
) {
    val shown = members.take(max)
    if (shown.isEmpty()) return
    val face = if (size < 24.dp) 24.dp else size
    val step = face * 0.78f
    val more = members.size - shown.size
    Row(modifier.clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(face + step * (shown.size - 1)).height(face)) {
            shown.forEachIndexed { i, m ->
                Box(Modifier.offset(x = step * i)) { PersonAvatar(m.name, m.colorIndex, m.isMe, size = face, ring = ring) }
            }
        }
        if (more > 0) Text("+$more", style = T.label.copy(color = countColor, fontFeatureSettings = "tnum"), modifier = Modifier.padding(start = 6.dp))
    }
}

/**
 * A group heading: bold, slightly spaced, with a fine rule running to the edge (or to [action]).
 * Groups read clearly without boxing them.
 */
@Composable
fun RuleHeading(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text, style = T.label.copy(fontSize = T.label.fontSize * 1.12f, fontWeight = FontWeight.Bold, letterSpacing = 0.01.em, color = C.Ink),
            modifier = Modifier.semantics { heading() }, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f).height(1.dp).background(C.Line))
        if (action != null && onAction != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                action, style = T.label.copy(color = C.Evergreen),
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/**
 * Owed to you against what you owe, as one bar: [inColor] from the left for what comes in,
 * [outColor] from the right for what goes out. Fills in once when it first appears.
 */
@Composable
fun SplitBar(owed: Long, owe: Long, inColor: Color, outColor: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val total = (owed + owe).coerceAtLeast(1L)
    val fill = remember { Animatable(0f) }
    val still = rememberReduceMotion()
    LaunchedEffect(owed, owe) { if (still) fill.snapTo(1f) else fill.animateTo(1f, tween(Dur.Reveal, Dur.Lead, EaseStandard)) }
    val f = owed.toFloat() / total
    Row(modifier.fillMaxWidth().height(height).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        if (owed > 0) Box(
            Modifier.weight(f.coerceAtLeast(0.02f)).fillMaxHeight()
                .graphicsLayer { scaleX = fill.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }
                .clip(RoundedCornerShape(50)).background(inColor),
        )
        if (owe > 0) Box(
            Modifier.weight((1f - f).coerceAtLeast(0.02f)).fillMaxHeight()
                .graphicsLayer { scaleX = fill.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(1f, 0.5f) }
                .clip(RoundedCornerShape(50)).background(outColor),
        )
    }
}

/**
 * Money inside a sentence ("Hemanth and Suraj owe you ₹5,669.50"): every amount in it gets the
 * small ₹ and paise, the words stay as they are.
 */
fun inlineMoney(text: String, small: Float = 0.7f): AnnotatedString {
    val minor = SpanStyle(fontSize = small.em)
    val amount = Regex("""[−-]?₹[\d,]+(\.\d+)?""")
    return buildAnnotatedString {
        var at = 0
        for (m in amount.findAll(text)) {
            append(text.substring(at, m.range.first))
            val v = m.value
            val sign = v.indexOf('₹') + 1
            val dot = v.lastIndexOf('.').takeIf { it > sign } ?: v.length
            withStyle(minor) { append(v.substring(0, sign)) }
            append(v.substring(sign, dot))
            if (dot < v.length) withStyle(minor) { append(v.substring(dot)) }
            at = m.range.last + 1
        }
        append(text.substring(at))
    }
}

/**
 * A shortcut on the paper: an icon on a plain white disc with its name under it (Home, Members, Just me).
 * The whole column is the touch target, so a 52dp disc still gets a generous one.
 */
@Composable
fun QuickLink(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(Radius.lg))
            .pressable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(C.Surface), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(icon, null, tint = C.Forest, modifier = Modifier.size(21.dp))
        }
        Text(
            label, style = T.small.copy(color = C.Ink, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/**
 * The pay / request hint strip: a short dashed track between two dots with a honey ₹ coin
 * travelling along it, on a 7s loop (move, then rest). [inbound] runs it towards you (right to
 * left reads as "coming to you" on the row's left face). Still with reduced motion.
 */
@Composable
fun MoneyFlowStrip(inbound: Boolean, modifier: Modifier = Modifier, width: androidx.compose.ui.unit.Dp = 120.dp) {
    val still = rememberReduceMotion()
    val t by rememberLoop(7000, "moneyFlow")
    val track = C.Line2
    val dot = C.Forest
    val coin = C.Brass
    val ink = C.OnBrass
    Canvas(modifier.size(width, 16.dp).clearAndSetSemantics { }) {
        val y = size.height / 2
        val r = 3.dp.toPx()
        val x0 = r
        val x1 = size.width - r
        drawLine(track, Offset(x0, y), Offset(x1, y), 1.5.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
        drawCircle(dot, r, Offset(x0, y))
        drawCircle(dot, r, Offset(x1, y))
        // Moves for the first 2.2s of the loop, rests at the far end, fades back to the start
        val p = (t * 7f / 2.2f).coerceIn(0f, 1f)
        val eased = 1f - (1f - p) * (1f - p) * (1f - p)
        val along = if (still) 0.5f else eased
        val x = if (inbound) x1 - (x1 - x0) * along else x0 + (x1 - x0) * along
        val fade = if (still) 1f else (if (t > 0.85f) (1f - t) / 0.15f else 1f).coerceIn(0f, 1f)
        val cr = 7.dp.toPx()
        drawCircle(coin.copy(alpha = fade), cr, Offset(x, y))
        // ₹ as two bars and a slant: tiny, drawn rather than a font glyph so it stays crisp
        val s = cr * 0.5f
        val w = 1.2.dp.toPx()
        drawLine(ink.copy(alpha = fade), Offset(x - s * 0.7f, y - s * 0.8f), Offset(x + s * 0.7f, y - s * 0.8f), w)
        drawLine(ink.copy(alpha = fade), Offset(x - s * 0.7f, y - s * 0.25f), Offset(x + s * 0.7f, y - s * 0.25f), w)
        drawLine(ink.copy(alpha = fade), Offset(x - s * 0.2f, y + s * 0.0f), Offset(x + s * 0.5f, y + s * 0.9f), w)
    }
}

/**
 * An amount that rolls from its old value to the new one when it changes (an expense added, a
 * payment recorded), instead of jumping. Shown as-is the first time; still with reduced motion.
 */
@Composable
fun RollingMoney(paise: Long, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier) {
    val still = rememberReduceMotion()
    val shown = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(paise.toFloat()) }
    androidx.compose.runtime.LaunchedEffect(paise) {
        if (still || shown.value == paise.toFloat()) shown.snapTo(paise.toFloat())
        else shown.animateTo(paise.toFloat(), androidx.compose.animation.core.tween(Dur.Reveal, easing = EaseStandard))
    }
    FitMoneyText(if (shown.isRunning) shown.value.toLong() else paise, style, modifier)
}

/**
 * Skeleton shimmer, only where Splitr really waits: a soft light band sweeping
 * across a stone shape. Flat stone with reduced motion.
 */
@Composable
fun Modifier.shimmer(shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(4.dp)): Modifier {
    val still = rememberReduceMotion()
    val t by rememberLoop(1300, "shimmer")
    val base = C.Stone
    val light = C.Surface.copy(alpha = 0.7f)
    return this.clip(shape).drawBehind {
        drawRect(base)
        if (!still) {
            val w = size.width
            val x = -w + 2 * w * t
            drawRect(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(androidx.compose.ui.graphics.Color.Transparent, light, androidx.compose.ui.graphics.Color.Transparent),
                    startX = x, endX = x + w * 0.6f,
                ),
            )
        }
    }
}

/** A placeholder for a group that's on its way: a face row and two lines, shimmering. */
@Composable
fun GroupSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(16.dp).clearAndSetSemantics { }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).shimmer(RoundedCornerShape(6.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth(0.6f).height(14.dp).shimmer())
                Box(Modifier.padding(top = 8.dp).fillMaxWidth(0.4f).height(10.dp).shimmer())
            }
        }
        Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { Box(Modifier.size(26.dp).shimmer(CircleShape)) }
        }
    }
}
