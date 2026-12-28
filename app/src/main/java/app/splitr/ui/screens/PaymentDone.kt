package app.splitr.ui.screens

import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.animation.core.animateFloat
import app.splitr.ui.components.AppDialog
import app.splitr.ui.components.Chime
import androidx.compose.runtime.mutableStateOf
import app.splitr.ui.components.pressable
import app.splitr.ui.theme.Radius
import androidx.compose.foundation.layout.widthIn
import android.graphics.Rect
import android.os.Build
import android.view.WindowManager

import app.splitr.ui.components.Dur
import app.splitr.ui.components.RegisterPrivateAppWindow

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import app.splitr.R
import app.splitr.str
import app.splitr.pluralStr
import app.splitr.ui.components.SealRosette
import app.splitr.ui.components.StarRule
import app.splitr.ui.components.softEdges
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp
import app.splitr.ui.components.EaseStandard
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.halftone
import app.splitr.ui.components.rememberHaptics
import app.splitr.ui.components.rememberReduceMotion
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.ui.theme.Space
import kotlinx.coroutines.launch

/**
 * The moment a payment is recorded: full screen, a paper receipt with a torn edge, stamped with the
 * letterpress seal whose tick draws itself, and a firm haptic (v1.32). It replaces a quiet toast, because settling up is the moment
 * the app exists for. Closes on Done or back.
 */
@Composable
fun PaymentDone(
    amount: Long, line: String, groupTitle: String, groupSettled: Boolean, processingFirst: Boolean = false,
    paidWith: String? = null, reference: String? = null, onShare: (() -> Unit)? = null,
    /** The payment left you square in this group (others may still owe each other). */
    settledForMe: Boolean = false,
    /** Payments still to make in the group, and whether any of them is yours. */
    paymentsLeft: Int = 0, mineLeft: Boolean = false,
    /** A 1:1 split: [groupTitle] is the friend's name. */
    direct: Boolean = false,
    onDone: () -> Unit,
) {
    val haptics = rememberHaptics()
    val context = androidx.compose.ui.platform.LocalContext.current
    // Coming back from a UPI app: a short processing spin first, then the tick
    var processing by remember { mutableStateOf(processingFirst) }
    val spin = androidx.compose.animation.core.rememberInfiniteTransition(label = "processing")
    val spinAngle by spin.animateFloat(0f, 360f, androidx.compose.animation.core.infiniteRepeatable(tween(Dur.Reveal, easing = androidx.compose.animation.core.LinearEasing)), label = "spin")
    val still = rememberReduceMotion()
    val ring = remember { Animatable(if (still) 1f else 0f) }
    val tick = remember { Animatable(if (still) 1f else 0f) }
    val rise = remember { Animatable(if (still) 1f else 0f) }
    // The amount counts up to its figure as the receipt rises
    val count = remember { Animatable(if (still) 1f else 0f) }
    val confetti = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        if (processing && !still) kotlinx.coroutines.delay(Dur.Reveal.toLong())
        processing = false
        haptics.confirm()
        Chime.paid(context)
        if (!still) {
            launch { ring.animateTo(1f, tween(Dur.Emphasis, easing = EaseStandard)) }
            launch {
                tick.animateTo(1f, tween(Dur.Long, Dur.Long, EaseStandard))
                haptics.tick()
            }
            launch { count.animateTo(1f, tween(Dur.Count, Dur.Long, EaseStandard)) }
            rise.animateTo(1f, tween(Dur.Emphasis, Dur.Long + Dur.Quick, EaseStandard))
        }
    }
    // On its own effect: the payment is saved a moment after this opens, and only then is the group settled
    LaunchedEffect(groupSettled) {
        if (groupSettled && !still) {
            kotlinx.coroutines.delay((Dur.Long * 2).toLong())
            confetti.snapTo(0f)
            confetti.animateTo(1f, tween(Dur.Ambient, easing = androidx.compose.animation.core.LinearEasing))
        }
    }
    AppDialog(
        onDismissRequest = onDone,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        RegisterPrivateAppWindow()
        val view = LocalView.current
        val window = (view.parent as? DialogWindowProvider)?.window
        val visibleFrame = remember { Rect() }
        var occludedBottom by remember { mutableIntStateOf(0) }
        val extraBottom = with(LocalDensity.current) { occludedBottom.toDp() }
        SideEffect {
            window?.let { dialogWindow ->
                // Forest runs under the clock in both themes, so its icons are always light
                androidx.core.view.WindowCompat.getInsetsController(dialogWindow, view).apply {
                    isAppearanceLightStatusBars = false; isAppearanceLightNavigationBars = false
                }
                // Give the full-screen dialog the display bounds. The content applies its own system insets.
                dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && dialogWindow.attributes.fitInsetsTypes != 0) {
                    dialogWindow.attributes = dialogWindow.attributes.apply { fitInsetsTypes = 0 }
                }
                // Into the camera cutout's row as well, or the window starts below it on punch-hole phones
                if (dialogWindow.attributes.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                    dialogWindow.attributes = dialogWindow.attributes.apply { layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
                }
            }
        }
        val statusTop = androidx.compose.foundation.layout.WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Box(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.HeroStart, C.NightEnd))).halftone(star = false, topInset = statusTop)
                .onGloballyPositioned { coordinates ->
                    // A floating window can be offset below the status bar on some Android releases.
                    // Reserve only the part of this dialog that falls below the visible display.
                    view.getWindowVisibleDisplayFrame(visibleFrame)
                    val bottom = coordinates.localToScreen(Offset(0f, coordinates.size.height.toFloat())).y
                    if (bottom.isFinite() && !visibleFrame.isEmpty) {
                        occludedBottom = (bottom.toInt() - visibleFrame.bottom).coerceAtLeast(0)
                    }
                },
        ) {
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(bottom = extraBottom).padding(horizontal = 20.dp, vertical = Space.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Centred while it fits; scrolls with large text or on a short phone
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    val scroll = rememberScrollState()
                    Column(
                        Modifier.softEdges(scroll, top = false, edge = 28.dp, paper = C.NightEnd).verticalScroll(scroll).heightIn(min = maxHeight).widthIn(max = 420.dp).fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            if (processing) str(R.string.confirming_payment) else str(if (groupSettled) R.string.all_balances_settled else R.string.payment_recorded),
                            style = T.bodyStrong.copy(color = if (groupSettled) C.BrassOnInk else C.OnInkMuted),
                            modifier = Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
                            textAlign = TextAlign.Center,
                        )
                        Box(Modifier.padding(top = 20.dp).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Receipt(
                                Modifier.padding(top = 68.dp, start = 16.dp, end = 16.dp)
                                    .graphicsLayer { alpha = 0.4f + 0.6f * rise.value; translationY = (1f - rise.value) * 24.dp.toPx() },
                            ) {
                                Text(line, style = T.bodyStrong.copy(color = C.Muted), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    FitMoneyText((amount * count.value).toLong(), T.display.copy(fontSize = 48.sp, letterSpacing = (-1.6).sp, fontWeight = FontWeight.Normal))
                                }
                                // "Goa trip is now settled for you", when this payment squared you up
                                if (!processing && settledForMe && !groupSettled) Text(
                                    str(R.string.x_is_now_settled_for_you, groupTitle), style = T.label.copy(color = C.BrassText, fontWeight = FontWeight.SemiBold), textAlign = TextAlign.Center,
                                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).clip(RoundedCornerShape(Radius.xs)).background(C.BrassTint).padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                                DashedRule(Modifier.padding(top = 22.dp, bottom = 6.dp))
                                val now = remember { java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date()) }
                                ReceiptRow(str(R.string.when_label), str(R.string.today_x, now))
                                if (paidWith != null) ReceiptRow(str(R.string.paid_with), paidWith)
                                if (reference != null) ReceiptRow(str(R.string.reference), reference)
                                ReceiptRow(if (direct) str(R.string.split_with) else str(R.string.group), groupTitle, last = true)
                            }
                            // The seal, stamped over the receipt's top edge
                            Box(Modifier.size(136.dp).clip(CircleShape).background(receiptPaper), contentAlignment = Alignment.Center) {
                                SealRosette(124.dp, engrave = C.Faint.copy(alpha = 0.75f), paper = receiptPaper, drawn = { ring.value }) {
                                    Box(Modifier.size(56.dp).clip(CircleShape).background(C.Night), contentAlignment = Alignment.Center) {
                                        if (processing) SpinRing(spinAngle, C.OnInkMuted, Modifier.size(30.dp))
                                        else SealTick(tick.value, C.Honey, Modifier.size(56.dp))
                                    }
                                }
                            }
                        }
                        if (!processing && paymentsLeft > 0) {
                            StarRule(Modifier.padding(top = 28.dp).width(220.dp), engrave = C.InkHairline, honey = C.Honey)
                            Text(
                                pluralStr(if (direct) R.plurals.n_payments_left_with else if (mineLeft) R.plurals.n_payments_left_in else R.plurals.n_payments_left_in_not_yours, paymentsLeft, groupTitle),
                                style = T.body.copy(color = C.OnInkMuted), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }
                }
                // Share receipt beside Done (the canvas); Done alone when there's nothing to share
                Row(Modifier.padding(top = 12.dp).widthIn(max = 420.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onShare != null) Box(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(Radius.field)).background(C.InkGlass).pressable(onClick = onShare),
                        contentAlignment = Alignment.Center,
                    ) { Text(str(R.string.share_receipt), style = T.labelLarge.copy(color = C.OnInk, fontWeight = FontWeight.SemiBold)) }
                    Box(
                        Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(Radius.field)).background(C.Honey).pressable(onClick = onDone),
                        contentAlignment = Alignment.Center,
                    ) { Text(str(R.string.done), style = T.labelLarge.copy(color = C.OnBrass, fontWeight = FontWeight.SemiBold)) }
                }
            }
            // A whole group squared up gets a short burst of confetti in the app's own colours
            if (groupSettled && confetti.value < 1f) Confetti(confetti.value, Modifier.fillMaxSize())
        }
    }
}

/** A quarter arc going round: the processing state. */
@Composable
private fun SpinRing(angle: Float, color: Color, modifier: Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val sw = 3.dp.toPx()
        drawArc(color.copy(alpha = 0.2f), 0f, 360f, false, style = Stroke(sw))
        drawArc(color, angle - 90f, 100f, false, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

/**
 * The other two ends of a UPI payment, on the same forest screen as [PaymentDone]: pending (the
 * bank hasn't confirmed yet: a honey ring with a clock) and failed (a coral ring with a cross).
 * Each has one honey action and a plain second one.
 */
@Composable
fun PaymentOutcome(
    pending: Boolean,
    amount: Long,
    line: String,
    groupTitle: String,
    primary: String,
    onPrimary: () -> Unit,
    secondary: String,
    onSecondary: () -> Unit,
) {
    val haptics = rememberHaptics()
    val still = rememberReduceMotion()
    val draw = remember { Animatable(if (still) 1f else 0f) }
    val tint = if (pending) C.BrassOnInk else C.OweOnInk
    LaunchedEffect(Unit) {
        if (pending) haptics.warn() else haptics.reject()
        if (!still) draw.animateTo(1f, tween(Dur.Emphasis, easing = EaseStandard))
    }
    AppDialog(onDismissRequest = onSecondary, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        RegisterPrivateAppWindow()
        // The display's full bounds, as the success screen above takes them (otherwise the window can
        // sit a status bar low and its buttons run under the gesture bar)
        val failView = LocalView.current
        val failWindow = (failView.parent as? DialogWindowProvider)?.window
        SideEffect {
            failWindow?.let { w ->
                // Forest runs under the clock in both themes, so its icons are always light
                androidx.core.view.WindowCompat.getInsetsController(w, failView).apply {
                    isAppearanceLightStatusBars = false; isAppearanceLightNavigationBars = false
                }
                w.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && w.attributes.fitInsetsTypes != 0) {
                    w.attributes = w.attributes.apply { fitInsetsTypes = 0 }
                }
                // Into the camera cutout's row as well, or the window starts below it on punch-hole phones
                if (w.attributes.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                    w.attributes = w.attributes.apply { layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES }
                }
            }
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.HeroStart, C.NightEnd))).halftone(star = false)) {
            Column(
                Modifier.fillMaxSize().systemBarsPadding().padding(Space.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.weight(1f))
                Canvas(Modifier.size(120.dp).clearAndSetSemantics { }) {
                    val sw = 5.dp.toPx()
                    drawArc(tint.copy(alpha = 0.25f), 0f, 360f, false, style = Stroke(sw))
                    drawArc(tint, -90f, 360f * draw.value, false, style = Stroke(sw, cap = StrokeCap.Round))
                    val c = Offset(size.width / 2, size.height / 2)
                    val k = draw.value
                    if (pending) {
                        // Clock hands
                        drawLine(Color.White, c, Offset(c.x, c.y - size.height * 0.22f * k), 6.dp.toPx(), StrokeCap.Round)
                        drawLine(Color.White, c, Offset(c.x + size.width * 0.16f * k, c.y + size.height * 0.08f * k), 6.dp.toPx(), StrokeCap.Round)
                    } else {
                        val d = size.width * 0.15f * k
                        drawLine(Color.White, Offset(c.x - d, c.y - d), Offset(c.x + d, c.y + d), 6.dp.toPx(), StrokeCap.Round)
                        drawLine(Color.White, Offset(c.x + d, c.y - d), Offset(c.x - d, c.y + d), 6.dp.toPx(), StrokeCap.Round)
                    }
                }
                // The words wait for the icon to finish turning, so the screen never says "didn't go
                // through" while the ring still looks like it's working (I13)
                Column(
                    Modifier.graphicsLayer { alpha = ((draw.value - 0.7f) / 0.3f).coerceIn(0f, 1f) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        str(if (pending) R.string.payment_pending else R.string.payment_failed),
                        style = T.heading.copy(color = tint),
                        modifier = Modifier.padding(top = Space.xl).semantics { heading(); liveRegion = LiveRegionMode.Polite },
                        textAlign = TextAlign.Center,
                    )
                    FitMoneyText(amount, T.display.copy(color = C.OnInk, fontWeight = FontWeight.Normal), Modifier.padding(top = Space.xs))
                    Text(line, style = T.bodyStrong.copy(color = C.OnInk), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
                    Text(
                        str(if (pending) R.string.payment_pending_note else R.string.payment_failed_note),
                        style = T.body.copy(color = C.OnInkMuted), textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = Space.md).widthIn(max = 420.dp),
                    )
                    Text(groupTitle, style = T.meta.copy(color = C.OnInkMuted), modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.widthIn(max = 420.dp).fillMaxWidth().height(56.dp).clip(RoundedCornerShape(Radius.field)).background(C.Honey)
                        .pressable(onClick = onPrimary),
                    contentAlignment = Alignment.Center,
                ) { Text(primary, style = T.labelLarge.copy(color = C.OnBrass, fontWeight = FontWeight.SemiBold)) }
                Box(
                    Modifier.padding(top = Space.xs).widthIn(max = 420.dp).fillMaxWidth().height(52.dp).clip(RoundedCornerShape(Radius.field))
                        .pressable(onClick = onSecondary),
                    contentAlignment = Alignment.Center,
                ) { Text(secondary, style = T.labelLarge.copy(color = C.OnInk, fontWeight = FontWeight.Medium)) }
            }
        }
    }
}

/** The receipt's paper: the app's own paper by day, its panel colour at night. */
private val receiptPaper: Color get() = if (app.splitr.ui.theme.ThemeState.dark) C.Surface else C.Porcelain

/** A slip of paper with round top corners and a torn, zigzag bottom edge. */
private val TornPaper = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val r = size.width * 0.03f
    val depth = size.width * 0.022f
    val teeth = 28
    val step = size.width / teeth
    moveTo(0f, r); quadraticBezierTo(0f, 0f, r, 0f)
    lineTo(size.width - r, 0f); quadraticBezierTo(size.width, 0f, size.width, r)
    lineTo(size.width, size.height - depth)
    for (k in 0 until teeth) {
        lineTo(size.width - (k + 0.5f) * step, size.height)
        lineTo(size.width - (k + 1) * step, size.height - depth)
    }
    close()
}

@Composable
private fun Receipt(modifier: Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) = Column(
    modifier.fillMaxWidth().clip(TornPaper).background(receiptPaper).padding(start = 24.dp, end = 24.dp, top = 80.dp, bottom = 22.dp), content = content,
)

@Composable
private fun DashedRule(modifier: Modifier) {
    val line = C.Line2
    Canvas(modifier.fillMaxWidth().height(1.5.dp)) {
        val y = size.height / 2
        drawLine(line, Offset(0f, y), Offset(size.width, y), size.height, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())))
    }
}

/** One line of the receipt: the label muted on the left, the value on the right, a hairline under it. */
@Composable
private fun ReceiptRow(label: String, value: String, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = T.meta)
        Text(value, style = T.body.copy(color = C.Ink, fontWeight = FontWeight.Medium), textAlign = TextAlign.End, modifier = Modifier.weight(1f).padding(start = 16.dp))
    }
    if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
}

/** The seal's tick, drawn stroke by stroke. */
@Composable
private fun SealTick(tick: Float, color: Color, modifier: Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val check = Path().apply {
            moveTo(size.width * 0.31f, size.height * 0.52f)
            lineTo(size.width * 0.44f, size.height * 0.65f)
            lineTo(size.width * 0.70f, size.height * 0.37f)
        }
        val pm = PathMeasure().apply { setPath(check, false) }
        val part = Path()
        pm.getSegment(0f, pm.length * tick, part, true)
        drawPath(part, color, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private class Piece(val x: Float, val delay: Float, val fall: Float, val sway: Float, val spin: Float, val w: Float, val h: Float, val tone: Int)

/** Paper pieces that fall from the top, sway and spin, then fade out. [p] runs 0 to 1. */
@Composable
private fun Confetti(p: Float, modifier: Modifier) {
    val tones = listOf(C.BrassOnInk, C.OwedOnInk, Color.White, C.BrassOnInk.copy(alpha = 0.7f))
    val pieces = remember {
        val r = java.util.Random(7)
        List(56) { Piece(r.nextFloat(), r.nextFloat() * 0.35f, 0.8f + r.nextFloat() * 0.5f, r.nextFloat() * 6.28f, (r.nextFloat() - 0.5f) * 900f, 5f + r.nextFloat() * 4f, 9f + r.nextFloat() * 6f, r.nextInt(4)) }
    }
    Canvas(modifier.clearAndSetSemantics { }) {
        pieces.forEach { pc ->
            val t = ((p - pc.delay) / (1f - pc.delay)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            val y = -0.08f * size.height + t * pc.fall * size.height * 1.1f
            val x = pc.x * size.width + kotlin.math.sin(pc.sway + t * 9f) * 18.dp.toPx()
            val fade = if (t > 0.75f) 1f - (t - 0.75f) / 0.25f else 1f
            rotate(pc.spin * t, Offset(x, y)) {
                drawRoundRect(
                    tones[pc.tone].copy(alpha = tones[pc.tone].alpha * fade),
                    topLeft = Offset(x - pc.w.dp.toPx() / 2, y - pc.h.dp.toPx() / 2),
                    size = androidx.compose.ui.geometry.Size(pc.w.dp.toPx(), pc.h.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx()),
                )
            }
        }
    }
}
