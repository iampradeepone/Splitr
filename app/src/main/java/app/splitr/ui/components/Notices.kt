package app.splitr.ui.components

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import app.splitr.R
import app.splitr.str
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/*
 * In-app notices: a short message that drops in from the top in Splitr's own style (instead of
 * Android's grey system toast), with a tone icon, and leaves on its own. Tap to dismiss.
 * Callable from anywhere: Notices.show("Profile saved", NoticeTone.Success).
 */

enum class NoticeTone { Info, Success, Error }

data class Notice(val id: Long, val text: String, val tone: NoticeTone)

object Notices {
    private val state = MutableStateFlow<Notice?>(null)
    val current: StateFlow<Notice?> = state

    fun show(text: String, tone: NoticeTone = NoticeTone.Info) {
        state.value = Notice(System.nanoTime(), text, tone)
    }

    fun success(text: String) = show(text, NoticeTone.Success)
    fun error(text: String) = show(text, NoticeTone.Error)

    fun dismiss(id: Long) {
        if (state.value?.id == id) state.value = null
    }
}

@Composable
fun NoticeHost(modifier: Modifier = Modifier) {
    val notice by Notices.current.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(notice?.id) {
        val n = notice ?: return@LaunchedEffect
        if (n.tone == NoticeTone.Error) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        // Longer messages stay a little longer
        delay((2400L + n.text.length * 35L).coerceAtMost(5500L))
        Notices.dismiss(n.id)
    }
    Box(modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.TopCenter) {
        AnimatedContent(
            notice,
            transitionSpec = {
                // Drops in with a small settle, so it reads as arriving rather than sliding
                (slideInVertically(androidx.compose.animation.core.spring(dampingRatio = 0.68f, stiffness = 420f)) { -it } + fadeIn(tween(Dur.Medium, easing = EaseDecel))) togetherWith
                    (slideOutVertically(tween(Dur.Medium, easing = EaseAccel)) { -it } + fadeOut(tween(Dur.Short, easing = EaseAccel)))
            },
            contentKey = { it?.id },
            label = "notice",
        ) { n ->
            if (n != null) {
                val (icon, tint) = when (n.tone) {
                    NoticeTone.Success -> Ic.Check to C.BrassOnInk
                    NoticeTone.Error -> Ic.Alert to C.OweOnInk
                    NoticeTone.Info -> Ic.Info to C.OnInkMuted
                }
                Row(
                    // Flat like the rest of Splitr: no shadow, a faint edge to lift it off dark screens
                    Modifier.clip(RoundedCornerShape(8.dp)).background(C.HeroGradient)
                        .border(1.dp, C.InkGlass, RoundedCornerShape(8.dp))
                        .clickable(onClickLabel = str(R.string.dismiss)) { Notices.dismiss(n.id) }
                        .semantics { liveRegion = LiveRegionMode.Polite }
                        .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val success = n.tone == NoticeTone.Success
                    Box(Modifier.size(30.dp).clip(CircleShape).background(if (success) C.Brass else C.InkGlass), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = if (success) C.OnBrass else tint, modifier = Modifier.size(15.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(n.text, style = T.label.copy(color = C.OnInk), maxLines = 3)
                }
            }
        }
    }
}
