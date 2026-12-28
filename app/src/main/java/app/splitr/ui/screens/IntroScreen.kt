package app.splitr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import app.splitr.R
import app.splitr.data.Money
import app.splitr.str
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.Dur
import app.splitr.ui.components.EaseEmphasized
import app.splitr.ui.components.HeroBars
import app.splitr.ui.components.Ic
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rememberReduceMotion
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The intro keeps these colours in light and dark alike: each slide is its own deep colour (v1.30)
private val Slides = listOf(Color(0xFF0B3C36), Color(0xFF5B2A22), Color(0xFF1F2423), Color(0xFF0A5556))
private val OnSlide = Color(0xFFF7F2ED)
private val OnSlideMuted = Color(0xFFC9D9D5)
private val Soft = Color(0x59F7F2ED)
private val Honey = Color(0xFFFCE7B6)
private val Gold = Color(0xFFE0B44C)
private val Coral = Color(0xFFFF7163)
private val Ink = Color(0xFF1B1D1C)
private val Night = Color(0xFF0B3C36)
private val Paper = Color(0xFFF7F2ED)
private val Stone = Color(0xFFEBE8E0)
private val Lavender = Color(0xFFEEE7F7)
private val Sand = Color(0xFFFCE7B6)
private val Rose = Color(0xFFFBE3DF)
private val Mint = Color(0xFFE3EEEB)
private val Sky = Color(0xFFE6EEF9)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntroScreen(onStart: () -> Unit, onJoin: () -> Unit, onJoinFile: () -> Unit, onRestore: () -> Unit) {
    // A welcome slide, then split, settle and private: each a deep colour that blends into the next
    // as you swipe, a drawing in the top half that plays once the slide rests, and the words under it
    val count = 4
    val pager = rememberPagerState(pageCount = { count })
    val scope = rememberCoroutineScope()
    fun go(page: Int) {
        scope.launch { pager.animateScrollToPage(page.coerceIn(0, count - 1), animationSpec = tween(Dur.Push, easing = EaseEmphasized)) }
    }
    BackHandler(enabled = pager.currentPage > 0) { go(pager.currentPage - 1) }
    // Light status and navigation icons over the deep colours
    DisposableEffect(Unit) {
        HeroBars.count++; HeroBars.navOnCharcoal++
        onDispose { HeroBars.count--; HeroBars.navOnCharcoal-- }
    }

    Box(
        Modifier.fillMaxSize().drawBehind {
            val pos = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, count - 1f)
            val i = pos.toInt().coerceAtMost(count - 2)
            drawRect(lerp(Slides[i], Slides[i + 1], pos - i))
            // A soft light in the top right corner
            drawRect(Brush.radialGradient(listOf(Color(0x14FFFFFF), Color.Transparent), center = Offset(size.width * 0.85f, 0f), radius = size.width * 0.9f))
        },
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Ic.Shield, null, tint = OnSlideMuted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.no_account_no_sign_up), style = T.small.copy(color = OnSlideMuted))
            }
            HorizontalPager(pager, Modifier.fillMaxWidth().weight(1f)) { page ->
                IntroSlide(page, active = pager.settledPage == page, onSeeHow = { go(1) })
            }
            // Dashes: the current one long and light
            Row(
                Modifier.padding(start = 24.dp, top = 4.dp).semantics { contentDescription = str(R.string.slide_x_of_x, pager.currentPage + 1, count) },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val pos = pager.currentPage + pager.currentPageOffsetFraction
                repeat(count) { i ->
                    val near = (1f - abs(pos - i)).coerceIn(0f, 1f)
                    Box(Modifier.width((14 + 10 * near).dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(lerp(Soft, OnSlide, near)))
                }
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 520.dp).padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp).align(Alignment.CenterHorizontally)) {
                PrimaryButton(stringResource(R.string.get_started), onStart, container = app.splitr.ui.theme.C.Honey, content = app.splitr.ui.theme.C.OnBrass)
                FlowRow(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = onRestore) { Text(stringResource(R.string.i_have_a_backup_to_restore), style = T.label.copy(color = OnSlide, fontWeight = FontWeight.SemiBold)) }
                    TextButton(onClick = onJoin) { Text(stringResource(R.string.join_a_group), style = T.label.copy(color = OnSlide, fontWeight = FontWeight.SemiBold)) }
                }
            }
        }
    }
}

/** One slide: the drawing in the space above, then a two-line headline and one line under it. */
@Composable
private fun IntroSlide(page: Int, active: Boolean, onSeeHow: () -> Unit) {
    val still = rememberReduceMotion()
    // 0 → 1 each time the slide comes to rest: the drawing's one movement
    val t = remember { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(active, still) {
        if (still) t.snapTo(1f)
        else if (active) { t.snapTo(0f); t.animateTo(1f, tween(Dur.Flourish * 2, easing = EaseEmphasized)) }
    }
    val (l1, l2, body) = when (page) {
        0 -> Triple(R.string.intro_welcome_1, R.string.intro_welcome_2, R.string.intro_welcome_body)
        1 -> Triple(R.string.intro_split_1, R.string.intro_split_2, R.string.intro_split_body)
        2 -> Triple(R.string.intro_settle_1, R.string.intro_settle_2, R.string.intro_settle_body)
        else -> Triple(R.string.intro_private_1, R.string.intro_private_2, R.string.intro_private_body)
    }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
            Art { u ->
                when (page) {
                    0 -> WelcomeArt(u, t.value, still)
                    1 -> SplitArt(u, t.value)
                    2 -> SettleArt(u, t.value)
                    else -> PrivateArt(u, t.value)
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp)) {
            val big = page == 0
            Text(
                buildAnnotatedString {
                    append(stringResource(l1)); append("\n")
                    if (big) withStyle(SpanStyle(color = Honey)) { append(stringResource(l2)) } else append(stringResource(l2))
                },
                style = T.display.copy(
                    fontSize = if (big) 38.sp else 28.sp, lineHeight = if (big) 44.sp else 33.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp, color = OnSlide,
                ),
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(body), style = T.body.copy(color = OnSlideMuted), modifier = Modifier.padding(top = 10.dp))
            if (big) Row(
                Modifier.padding(top = 6.dp).height(44.dp).clickable(role = Role.Button, onClick = onSeeHow),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.see_how_it_works), style = T.label.copy(color = OnSlide, fontWeight = FontWeight.SemiBold))
                Spacer(Modifier.width(4.dp))
                Icon(Ic.ChevronRight, null, tint = OnSlide, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/** A square drawing in 300 units, as large as the space allows up to 340dp; [u] turns units into dp. */
@Composable
private fun Art(content: @Composable BoxScope.(u: (Float) -> Dp) -> Unit) {
    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val side = min(min(maxWidth, maxHeight), 340.dp)
        Box(Modifier.size(side)) { content { side * (it / 300f) } }
    }
}

/** Places a [size]-unit box centred on ([x], [y]). */
private fun Modifier.at(u: (Float) -> Dp, x: Float, y: Float, size: Float) = this.offset(u(x - size / 2), u(y - size / 2)).size(u(size))

/** A friend's initials on a fixed pastel, the same in light and dark. */
@Composable
private fun Face(u: (Float) -> Dp, x: Float, y: Float, size: Float, label: String, bg: Color, alpha: Float = 1f) {
    Box(Modifier.at(u, x, y, size).graphicsLayer { this.alpha = alpha }.clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Text(label, style = T.label.copy(fontSize = (u(size).value * 0.32f).sp, lineHeight = (u(size).value * 0.4f).sp, fontWeight = FontWeight.SemiBold, color = Night), maxLines = 1)
    }
}

/** A small rounded tag ("₹600"). */
@Composable
private fun Tag(u: (Float) -> Dp, x: Float, y: Float, text: String, bg: Color, fg: Color, alpha: Float = 1f) {
    Box(
        Modifier.offset(u(x - 27f), u(y - 11f)).size(u(54f), u(22f)).graphicsLayer { this.alpha = alpha }
            .clip(RoundedCornerShape(Radius.sm)).background(bg),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.labelSmall.copy(fontSize = u(12f).value.sp, lineHeight = u(14f).value.sp, fontWeight = FontWeight.SemiBold, color = fg), maxLines = 1) }
}

/** Scattered specks, like a night sky, in Splitr's colours. */
private fun DrawScope.specks(seed: Int) {
    var s = seed.toLong()
    val k = size.width / 300f
    repeat(14) { i ->
        s = (s * 1103515245 + 12345) and 0x7FFFFFFF
        val x = (s % 300).toFloat()
        s = (s * 1103515245 + 12345) and 0x7FFFFFFF
        val y = (s % 300).toFloat()
        val c = listOf(OnSlide, Honey, Coral)[i % 3]
        drawCircle(c.copy(alpha = 0.45f), radius = (1.2f + (i % 3) * 0.6f) * k * 1.3f, center = Offset(x * k, y * k))
    }
}

@Composable
private fun Sparkle(u: (Float) -> Dp, x: Float, y: Float, size: Float, color: Color) {
    Icon(Ic.Star4, null, tint = color, modifier = Modifier.at(u, x, y, size))
}

// ---------------------------------------------------------------- The four drawings

/** Welcome: the Arrow S comes together inside two rings, with friends and a coin slowly circling. */
@Composable
private fun WelcomeArt(u: (Float) -> Dp, t: Float, still: Boolean) {
    val orbit by rememberLoop(40_000, "introOrbit")
    val turn = if (still) 0f else orbit
    Canvas(Modifier.fillMaxSize()) {
        specks(3)
        val k = size.width / 300f
        val c = Offset(150 * k, 150 * k)
        drawCircle(Soft, radius = 112 * k, center = c, style = Stroke(1.2f * k, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3 * k, 6 * k))))
        drawCircle(Soft.copy(alpha = 0.25f), radius = 80 * k, center = c, style = Stroke(0.8f * k))
    }
    ArrowSLogo(
        Modifier.at(u, 150f, 150f, 120f),
        tile = Color(0xFF0E4A43), top = Honey, bottom = Paper,
        topShift = -55f * (1f - t), bottomShift = 55f * (1f - t),
        topAlpha = t.coerceIn(0f, 1f), bottomAlpha = t.coerceIn(0f, 1f), cut = t,
    )
    val friends = listOf(Triple("RH", Sand, 215f), Triple("NI", Rose, 345f), Triple("MA", Mint, 110f))
    friends.forEach { (who, bg, deg) ->
        val a = Math.toRadians((deg + turn * 360f).toDouble())
        Face(u, 150f + 112f * cos(a).toFloat(), 150f + 112f * sin(a).toFloat(), 34f, who, bg)
    }
    val b = Math.toRadians((40f + turn * 360f).toDouble())
    Box(
        Modifier.at(u, 150f + 112f * cos(b).toFloat(), 150f + 112f * sin(b).toFloat(), 28f).clip(CircleShape).background(Gold),
        contentAlignment = Alignment.Center,
    ) { Text("₹", style = T.label.copy(fontSize = u(14f).value.sp, lineHeight = u(16f).value.sp, fontWeight = FontWeight.Bold, color = Night)) }
    Sparkle(u, 236f, 58f, 24f, Honey)
    Sparkle(u, 52f, 200f, 14f, Coral)
}

/** Split: a receipt, and four equal shares fanning out from it to four friends. */
@Composable
private fun SplitArt(u: (Float) -> Dp, t: Float) {
    val spots = listOf(Triple(48f, 250f, "You" to Lavender), Triple(116f, 266f, "RH" to Sand), Triple(184f, 266f, "NI" to Rose), Triple(252f, 250f, "MA" to Mint))
    Canvas(Modifier.fillMaxSize()) {
        specks(11)
        val k = size.width / 300f
        // The receipt, with a torn bottom edge
        val p = Path().apply {
            moveTo(100 * k, 28 * k); lineTo(200 * k, 28 * k); lineTo(200 * k, 178 * k)
            var x = 200f
            var up = true
            while (x > 100f) { x -= 10f; lineTo(x * k, (if (up) 171f else 178f) * k); up = !up }
            close()
        }
        drawPath(p, Color.White)
        listOf(184f, 170f, 178f).forEachIndexed { i, end ->
            drawLine(Stone, Offset(116 * k, (112 + i * 16) * k), Offset(end * k, (112 + i * 16) * k), strokeWidth = 2 * k, cap = StrokeCap.Round)
        }
        // A dashed line to each share, drawn as it travels
        spots.forEach { (x, y, _) ->
            val path = Path().apply { moveTo(150 * k, 182 * k); cubicTo(150 * k, 214 * k, x * k, 206 * k, x * k, (y - 22) * k) }
            drawPartial(path, t, Soft, 1.5f * k, dashed = true)
        }
    }
    Text(
        stringResource(R.string.intro_art_dinner), style = T.small.copy(fontSize = u(11f).value.sp, lineHeight = u(14f).value.sp, color = Color(0xFF5F6467)),
        modifier = Modifier.offset(u(100f), u(46f)).width(u(100f)), textAlign = TextAlign.Center, maxLines = 1,
    )
    Text(
        Money.format(240_000), style = T.amount.copy(fontSize = u(26f).value.sp, lineHeight = u(30f).value.sp, fontWeight = FontWeight.Normal, color = Ink),
        modifier = Modifier.offset(u(100f), u(64f)).width(u(100f)), textAlign = TextAlign.Center, maxLines = 1,
    )
    spots.forEach { (x, y, who) ->
        Face(u, 150f + (x - 150f) * t, 190f + (y - 190f) * t, 38f, who.first, who.second, alpha = t.coerceIn(0f, 1f))
        Tag(u, x, y - 36f, Money.format(60_000), Honey, Night, alpha = ((t - 0.6f) / 0.4f).coerceIn(0f, 1f))
    }
    Sparkle(u, 240f, 50f, 20f, Coral)
}

/** Settle: a tangle of who-owes-whom fades, and the two payments that replace it draw in. */
@Composable
private fun SettleArt(u: (Float) -> Dp, t: Float) {
    val me = Offset(150f, 150f); val rh = Offset(60f, 70f); val ni = Offset(246f, 72f); val ma = Offset(58f, 234f); val de = Offset(244f, 236f)
    val all = listOf(me, rh, ni, ma, de)
    Canvas(Modifier.fillMaxSize()) {
        specks(23)
        val k = size.width / 300f
        for (i in all.indices) for (j in i + 1 until all.size) {
            drawLine(
                Soft.copy(alpha = 0.1f + 0.3f * (1f - 0.6f * t)), all[i] * k, all[j] * k, strokeWidth = 1f * k,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2 * k, 5 * k)),
            )
        }
        arrow(rh * k, me * k, 22f * k, 30f * k, ((t - 0.15f) / 0.6f).coerceIn(0f, 1f), Coral, k)
        arrow(me * k, de * k, 30f * k, 22f * k, ((t - 0.35f) / 0.6f).coerceIn(0f, 1f), Honey, k)
    }
    Face(u, rh.x, rh.y, 38f, "RH", Sand)
    Face(u, ni.x, ni.y, 38f, "NI", Mint)
    Face(u, ma.x, ma.y, 38f, "MA", Sky)
    Face(u, de.x, de.y, 38f, "DE", Rose)
    Face(u, me.x, me.y, 52f, "You", Lavender)
    Tag(u, 80f, 128f, Money.format(60_000), Coral, Ink, alpha = ((t - 0.6f) / 0.3f).coerceIn(0f, 1f))
    Tag(u, 220f, 172f, Money.format(30_000), Honey, Night, alpha = ((t - 0.8f) / 0.2f).coerceIn(0f, 1f))
}

/** Private: the phone keeps everything; no cloud; two phones sync face to face by QR. */
@Composable
private fun PrivateArt(u: (Float) -> Dp, t: Float) {
    Canvas(Modifier.fillMaxSize()) {
        specks(41)
        val k = size.width / 300f
        // Face to face: a dashed arc between the two small phones
        val arc = Path().apply { moveTo(66 * k, 256 * k); quadraticTo(150 * k, 300 * k, 234 * k, 256 * k) }
        drawPartial(arc, ((t - 0.4f) / 0.6f).coerceIn(0f, 1f), Honey, 2 * k, dashed = true)
    }
    Icon(Ic.Cloud, null, tint = Soft, modifier = Modifier.at(u, 246f, 56f, 56f))
    Canvas(Modifier.fillMaxSize()) {
        // The cloud, crossed out
        val k = size.width / 300f
        val cross = ((t - 0.3f) / 0.5f).coerceIn(0f, 1f)
        val a = Offset(222 * k, 32 * k); val b = Offset(270 * k, 80 * k)
        if (cross > 0f) drawLine(Coral, a, a + (b - a) * cross, strokeWidth = 3 * k, cap = StrokeCap.Round)
    }
    // The phone: a paper screen, a lock on forest, two lines of content
    Box(Modifier.offset(u(96f), u(40f)).size(u(108f), u(196f)).clip(RoundedCornerShape(u(18f))).background(Color.White).padding(u(8f))) {
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(u(10f))).background(Paper))
    }
    Box(
        Modifier.at(u, 150f, 118f, 60f).graphicsLayer { val s = 0.85f + 0.15f * t; scaleX = s; scaleY = s }
            .clip(RoundedCornerShape(Radius.lg)).background(Night),
        contentAlignment = Alignment.Center,
    ) { Icon(Ic.Lock, null, tint = Honey, modifier = Modifier.size(u(28f))) }
    Box(Modifier.offset(u(114f), u(172f)).size(u(72f), u(8f)).clip(RoundedCornerShape(u(4f))).background(Stone))
    Box(Modifier.offset(u(114f), u(188f)).size(u(52f), u(8f)).clip(RoundedCornerShape(u(4f))).background(Stone))
    listOf(42f, 258f).forEach { x ->
        Box(
            Modifier.offset(u(x - 20f), u(226f)).size(u(40f), u(64f)).clip(RoundedCornerShape(u(8f))).background(Color.White),
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.QrIcon, null, tint = Night, modifier = Modifier.size(u(26f))) }
    }
    Sparkle(u, 58f, 120f, 18f, Honey)
}

/** Draws the first [fraction] of [path]. */
private fun DrawScope.drawPartial(path: Path, fraction: Float, color: Color, width: Float, dashed: Boolean = false) {
    if (fraction <= 0f) return
    val m = PathMeasure().apply { setPath(path, false) }
    val part = Path()
    m.getSegment(0f, m.length * fraction, part, true)
    val dash = 5 * width / 1.5f
    drawPath(part, color, style = Stroke(width, cap = StrokeCap.Round, pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(dash, dash)) else null))
}

/** A payment arrow from [from] to [to], kept clear of both faces, drawn to [fraction]. */
private fun DrawScope.arrow(from: Offset, to: Offset, gapStart: Float, gapEnd: Float, fraction: Float, color: Color, k: Float) {
    if (fraction <= 0f) return
    val d = to - from
    val dir = d / d.getDistance()
    val a = from + dir * gapStart
    val b = to - dir * (gapEnd + 10 * k)
    val end = a + (b - a) * fraction
    drawLine(color, a, end, strokeWidth = 5 * k, cap = StrokeCap.Round)
    if (fraction > 0.85f) {
        val n = Offset(-dir.y, dir.x)
        val tip = end + dir * (10f * k)
        val l = end - dir * (4f * k) + n * (9f * k)
        val r = end - dir * (4f * k) - n * (9f * k)
        val head = Path().apply { moveTo(tip.x, tip.y); lineTo(l.x, l.y); lineTo(r.x, r.y); close() }
        drawPath(head, color.copy(alpha = ((fraction - 0.85f) / 0.15f).coerceIn(0f, 1f)))
    }
}

// ---------------------------------------------------------------- Previews

@app.splitr.ui.SplitrPreviews
@Composable
private fun IntroPreview() = app.splitr.ui.theme.SplitrTheme {
    IntroScreen(onStart = {}, onJoin = {}, onJoinFile = {}, onRestore = {})
}
