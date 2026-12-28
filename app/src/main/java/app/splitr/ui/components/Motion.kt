package app.splitr.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue

// Compose 1.7.6's float root solver can miss valid roots near the end of a tween.
internal fun splitrBezier(x1: Float, y1: Float, x2: Float, y2: Float): Easing = Easing { fraction ->
    if (fraction <= 0f || fraction >= 1f) {
        fraction
    } else {
        var low = 0.0
        var high = 1.0
        repeat(24) {
            val middle = (low + high) / 2.0
            if (cubicCoordinate(middle, x1, x2) < fraction) low = middle else high = middle
        }
        cubicCoordinate((low + high) / 2.0, y1, y2).toFloat()
    }
}

private fun cubicCoordinate(t: Double, first: Float, second: Float): Double {
    val inverse = 1.0 - t
    return t * (3.0 * inverse * (inverse * first + t * second) + t * t)
}

// Shared motion curves
val EaseDecel = splitrBezier(0.12f, 0.96f, 0.24f, 1f)
val EaseAccel = splitrBezier(0.36f, 0f, 0.8f, 0.22f)
val EaseFluid = splitrBezier(0.16f, 1f, 0.3f, 1f)
val EaseBounce = splitrBezier(0.34f, 1.56f, 0.64f, 1f)
/** Android's emphasized-decelerate curve: screen pushes ride it for 450ms. */
val EaseEmphasized = splitrBezier(0.05f, 0.7f, 0.1f, 1f)
/** Standard (fast out, slow in): the fade-up for modal screens. */
val EaseStandardIO = splitrBezier(0.4f, 0f, 0.2f, 1f)

/**
 * Durations, on Material 3's motion ladder so every screen moves at the same pace. Use these, never
 * a raw number of milliseconds.
 */
object Dur {
    /** The quick fade at the start of a push (83ms). */
    const val Flash = 83
    /** Press feedback: down in 80ms (the pop-in). */
    const val Press = 80
    /** Exits and small fades (M3 short2). */
    const val Quick = 100
    /** Colour changes, chips, small reveals (M3 short3). */
    const val Short = 150
    /** Most transitions (M3 medium1). */
    const val Medium = 250
    /** Entrances and screen changes (M3 medium3). */
    const val Long = 350
    /** A screen push or pop, on [EaseEmphasized] (450ms). */
    const val Push = 450
    /** A moment that should be noticed: a tick drawing, a ring closing (M3 long2). */
    const val Emphasis = 500
    /** Charts and bars growing in (M3 extraLong3). */
    const val Reveal = 900
    /** The balance counting up on arrival (M3 extraLong4). */
    const val Count = 1000
    /** Small pause before a reveal so the page settles first (M3 short4). */
    const val Lead = 200
    /** A one-off flourish that should be seen whole: the footer star's twinkle. */
    const val Flourish = 700
    /** One lap of a slow ambient loop (coins, ripples, the scan sweep, confetti). */
    const val Ambient = 2200
    /** Staged onboarding illustrations enter in several beats. */
    const val OnboardingReveal = 1600
    /** Display time for the undo countdown. */
    const val UndoCountdown = 6000
}

/** Responsive spring specs */
fun <T> springSubtle(): SpringSpec<T> = spring(dampingRatio = 0.72f, stiffness = 550f)
fun <T> springBouncy(): SpringSpec<T> = spring(dampingRatio = 0.58f, stiffness = 700f)

/** A value that runs 0 → 1 forever, for hand-written looping motion. */
@Composable
fun rememberLoop(durationMs: Int, label: String = "loop", delayMs: Int = 0): State<Float> =
    rememberInfiniteTransition(label = label).animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMs, delayMs, LinearEasing), RepeatMode.Restart),
        label = label,
    )

/** Smoothstep easing for 0..1. */
fun ease(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3 - 2 * t)
}

/**
 * Arrow "nudge": rest, glide out, hold, glide back. Mirrors the CSS keyframes in the design
 * (0–30% rest, 55–70% out, back by 100%). Returns 0..1.
 */
fun nudge(t: Float): Float = when {
    t < 0.30f -> 0f
    t < 0.55f -> ease((t - 0.30f) / 0.25f)
    t < 0.70f -> 1f
    else -> 1f - ease((t - 0.70f) / 0.30f)
}

/** Heartbeat scale (0..1 loop): two quick beats then rest. */
fun heartbeat(t: Float): Float = when {
    t < 0.10f -> 1f + 0.28f * ease(t / 0.10f)
    t < 0.20f -> 1.28f - 0.33f * ease((t - 0.10f) / 0.10f)
    t < 0.30f -> 0.95f + 0.23f * ease((t - 0.20f) / 0.10f)
    t < 0.40f -> 1.18f - 0.18f * ease((t - 0.30f) / 0.10f)
    else -> 1f
}

// ---------------------------------------------------------------- Shared motion helpers

/** True when the system animator scale is 0 (Developer options, or Remove animations in Accessibility). */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    return androidx.compose.runtime.remember {
        android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}

/** 0..1 progress of an entrance that starts at [delay] seconds and lasts [duration]. */
fun entrance(t: Float, delay: Float, duration: Float): Float = ease((t - delay) / duration)

/** A slow wave between 0 and 1 with the given period in seconds. */
fun wave(t: Float, period: Float, phase: Float = 0f): Float =
    (0.5f - 0.5f * kotlin.math.cos(2f * kotlin.math.PI.toFloat() * (t / period + phase)))

/** How many dark full-bleed screens are showing; while any is, the status-bar icons stay light. */
object HeroBars {
    var count by androidx.compose.runtime.mutableIntStateOf(0)
    /** How many charcoal tab bars are showing: the phone's navigation icons turn light (G8). */
    var navOnCharcoal by androidx.compose.runtime.mutableIntStateOf(0)
}

/** Call inside a dark full-bleed screen (the intro): keeps the status-bar icons light while it shows. */
@Composable
fun LightStatusIcons() {
    androidx.compose.runtime.DisposableEffect(Unit) {
        HeroBars.count++
        onDispose { HeroBars.count-- }
    }
}
