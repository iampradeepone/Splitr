package app.splitr.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Haptics with a fixed vocabulary, so the same kind of moment always feels the same:
 * [tick] for picking a chip or segment, [toggle] for switches, [confirm] for saving and for a
 * payment going through. Uses the phone's own haptic constants, so it follows the user's
 * system setting for touch feedback.
 */
class Haptics(private val view: View) {
    fun tick() { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }

    fun toggle(on: Boolean) {
        val c = if (Build.VERSION.SDK_INT >= 34) (if (on) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF)
        else HapticFeedbackConstants.CLOCK_TICK
        view.performHapticFeedback(c)
    }

    fun confirm() {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)
    }

    /** A payment that failed, or something refused (an error notification's feel). */
    fun reject() {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
    }

    /** A payment still waiting on the bank: one soft knock (a warning notification's feel). */
    fun warn() {
        view.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_END else HapticFeedbackConstants.CLOCK_TICK)
    }
}

/**
 * The payment chime: two short bell notes, played once when money is marked as paid. Only with the
 * ringer on (silent and vibrate stay quiet) and on the notification-sound stream, so it follows
 * that volume. The sound is Splitr's own, made for it.
 */
object Chime {
    private var pool: android.media.SoundPool? = null
    private var id = 0
    private var ready = false

    fun prepare(context: android.content.Context) {
        if (pool != null) return
        val attrs = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val p = android.media.SoundPool.Builder().setMaxStreams(1).setAudioAttributes(attrs).build()
        p.setOnLoadCompleteListener { _, _, status -> ready = status == 0 }
        id = p.load(context.applicationContext, app.splitr.R.raw.payment_success, 1)
        pool = p
    }

    fun paid(context: android.content.Context) {
        val audio = context.getSystemService(android.content.Context.AUDIO_SERVICE) as? android.media.AudioManager ?: return
        if (audio.ringerMode != android.media.AudioManager.RINGER_MODE_NORMAL) return
        if (ready) pool?.play(id, 0.8f, 0.8f, 1, 0, 1f)
    }
}

@Composable
fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}

/** The page transition scopes, provided by the navigation host so cards can grow into the next page. */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalPageScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Room the floating bottom bar takes, so a tab's last item can scroll clear of it. */
val LocalNavBarSpace = compositionLocalOf { 0.dp }

/**
 * Marks the card that stands for a group (a row on Home, a card on Groups, the header inside the
 * group), so opening the group grows the card into the header instead of jumping. Does nothing
 * outside the navigation host or with reduced motion.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedGroup(groupId: Long): Modifier {
    val shared = LocalSharedScope.current ?: return this
    val page = LocalPageScope.current ?: return this
    if (rememberReduceMotion()) return this
    return with(shared) {
        this@sharedGroup.sharedBounds(
            rememberSharedContentState("group-$groupId"), page,
            enter = fadeIn(tween(Dur.Long, easing = EaseDecel)),
            exit = fadeOut(tween(Dur.Short, easing = EaseAccel)),
            boundsTransform = BoundsTransform { _, _ -> tween(Dur.Long, easing = EaseDecel) },
        )
    }
}

/** Space for the bottom bar, as a spacer at the end of a tab's scrolling content. */
@Composable
fun navBarSpace(extra: Dp = 0.dp): Dp = LocalNavBarSpace.current + extra
