package app.splitr.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tab icons that answer a tap (v1.24). The line icon fades into its filled form over about
 * 270 ms, then each icon makes a small gesture of its own:
 *  - Home: the roof drops onto the house and springs back.
 *  - Groups: the front person pops, the one behind slides in beside them.
 *  - Insights: the three bars grow from the floor, one after another, overshooting a little.
 *  - Profile: the head bobs up, the shoulders widen.
 * Tapping the selected tab again plays it again. With reduced motion only the crossfade runs.
 */
@Composable
fun TabIcon(tab: Tab, selected: Boolean, replay: Int, tint: Color, size: Dp = 24.dp) {
    val still = rememberReduceMotion()
    // 1 = at rest. The first composition stays at rest, so the app doesn't wave on launch.
    val play = remember { Animatable(1f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(selected, replay) {
        if (first[0]) { first[0] = false; return@LaunchedEffect }
        if (!selected || still) { play.snapTo(1f); return@LaunchedEffect }
        play.snapTo(0f)
        delay(90) // let the filled icon start to show before it moves
        play.animateTo(1f, tween(Dur.Emphasis, easing = LinearEasing))
    }
    Crossfade(selected, animationSpec = tween(Dur.Medium), label = "tabIcon") { on ->
        if (on) TabGlyph(tab, { play.value }, tint, size)
        else Icon(tab.lineIcon(), null, tint = tint, modifier = Modifier.size(size))
    }
}

private fun Tab.lineIcon(): ImageVector = when (this) {
    Tab.Home -> Ic.Home
    Tab.Groups -> Ic.Users
    Tab.Insights -> Ic.Chart
    Tab.Profile -> Ic.User
}

/** 0 → 1 → 0 between [from] and [to] (a half sine), 0 outside. */
private fun bump(t: Float, from: Float, to: Float): Float {
    val p = ((t - from) / (to - from)).coerceIn(0f, 1f)
    return sin(p * PI).toFloat()
}

/** 0 → 1 between [from] and [to], eased out with a little overshoot. */
private fun rise(t: Float, from: Float, to: Float): Float = EaseOutBack.transform(((t - from) / (to - from)).coerceIn(0f, 1f))

@Composable
private fun TabGlyph(tab: Tab, t: () -> Float, tint: Color, size: Dp) {
    // Icon units are 1/24 of the icon
    Box(Modifier.size(size)) {
        when (tab) {
            Tab.Home -> {
                Part(Ic.HomeBody, t, tint) { p, _ ->
                    transformOrigin = TransformOrigin(0.5f, 0.9f)
                    scaleY = 1f - 0.07f * bump(p, 0.12f, 0.62f)
                }
                Part(Ic.HomeRoof, t, tint) { p, u -> translationY = 1.4f * u * bump(p, 0f, 0.55f) }
            }
            Tab.Groups -> {
                Part(Ic.GroupsBack, t, tint) { p, u ->
                    val r = rise(p, 0.18f, 0.85f)
                    translationX = -3.5f * u * (1f - r)
                    alpha = r.coerceIn(0f, 1f)
                }
                Part(Ic.GroupsFront, t, tint) { p, _ ->
                    transformOrigin = TransformOrigin(0.38f, 0.85f)
                    val s = 1f + 0.1f * bump(p, 0f, 0.5f)
                    scaleX = s; scaleY = s
                }
            }
            Tab.Insights -> {
                listOf(Ic.BarLeft, Ic.BarMid, Ic.BarRight).forEachIndexed { i, bar ->
                    Part(bar, t, tint) { p, _ ->
                        transformOrigin = TransformOrigin(0.5f, 20f / 24f)
                        scaleY = 0.3f + 0.7f * rise(p, i * 0.14f, i * 0.14f + 0.6f)
                    }
                }
            }
            Tab.Profile -> {
                Part(Ic.UserBody, t, tint) { p, _ ->
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    scaleX = 1f + 0.06f * bump(p, 0.15f, 0.7f)
                }
                Part(Ic.UserHead, t, tint) { p, u -> translationY = -1.8f * u * bump(p, 0f, 0.55f) }
            }
        }
    }
}

/** One piece of a tab icon, over the others at full size, moved by [move] (progress, one icon unit in px). */
@Composable
private fun BoxScope.Part(icon: ImageVector, t: () -> Float, tint: Color, move: GraphicsLayerScope.(Float, Float) -> Unit) = Icon(
    icon, null, tint = tint,
    modifier = Modifier.matchParentSize().graphicsLayer { move(t(), size.width / 24f) },
)
