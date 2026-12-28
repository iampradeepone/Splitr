package app.splitr.ui.screens

import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import android.content.Intent
import app.splitr.ui.theme.Radius

import app.splitr.ui.components.Dur

import app.splitr.str
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.Ic
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.heartbeat
import app.splitr.ui.components.nudge
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.ui.theme.Space
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import app.splitr.util.Sharing
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Heart: ImageVector = ImageVector.Builder("heart", 24.dp, 24.dp, 24f, 22f).addPath(
    pathData = addPathNodes("M12 21s-8.5-5.3-10.6-10.4C-0.1 6.1 3 1.5 7.2 1.8c2 .1 3.6 1.3 4.8 3 1.2-1.7 2.8-2.9 4.8-3 4.2-.3 7.3 4.3 5.8 8.8C20.5 15.7 12 21 12 21z"),
    fill = SolidColor(Color.Black),
).build()

@Composable
fun AboutScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    // A side-loaded app needs no store links: just the mark coming together, the name, one line and the version
    Column(Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding()) {
        app.splitr.ui.components.PaperIconButton(Ic.Back, str(R.string.back), onClose, Modifier.padding(start = 20.dp, top = 8.dp))
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.semantics(mergeDescendants = true) { contentDescription = str(R.string.splitr_logo) }) { AboutStage() }
            Text(
                stringResource(R.string.splitr),
                style = T.display.copy(fontSize = 40.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.8).sp, color = C.Evergreen),
                modifier = Modifier.padding(top = 20.dp).rise(80).semantics { heading() },
            )
            Text(
                stringResource(R.string.about_line), style = T.body.copy(color = C.Ink, fontSize = 16.sp), textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp).rise(140),
            )
            Text(
                str(R.string.version_x, version), style = T.small.copy(color = C.Muted),
                modifier = Modifier.padding(top = 18.dp).rise(200).clip(RoundedCornerShape(Radius.sm)).background(C.Surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(bottom = 24.dp).semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.made_with), style = T.small.copy(color = C.Muted))
            Spacer(Modifier.width(6.dp))
            BeatingHeart()
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.in_india), style = T.small.copy(color = C.Muted))
        }
    }
}

/**
 * Redesigned, prominently sized hero brand stage:
 * The Arrow S mark is 112dp on a brand tile with ambient glowing rings,
 * convergence animation, and orbiting friend badges.
 */
@Composable
private fun AboutStage() {
    val fly = remember { Animatable(0f) }
    val cut = remember { Animatable(0f) }
    val lock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        fly.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 160f))
        lock.animateTo(1f, tween(Dur.Emphasis))
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(950)
        cut.animateTo(1f, tween(Dur.Long))
    }
    val n by rememberLoop(2600, "aboutNudge", delayMs = 1500)
    val orbit by rememberLoop(22_000, "aboutOrbit")
    val orbit2 by rememberLoop(30_000, "aboutOrbit2")

    Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
        // Rotating ambient rings centered on the hero tile
        OrbitStage(Modifier.size(220.dp), ringA = 204.dp, ringB = 156.dp) {
            Box(
                Modifier
                    .size(112.dp)
                    .graphicsLayer {
                        val s = 1f + 0.35f * lock.value
                        scaleX = s
                        scaleY = s
                        alpha = if (lock.value in 0.01f..0.99f) 0.5f * (1f - lock.value) else 0f
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(C.BrandFill),
            )
            ArrowSLogo(
                Modifier.size(112.dp),
                topShift = -55f * (1f - fly.value) + 4f * nudge(n),
                bottomShift = 55f * (1f - fly.value) - 4f * nudge(n),
                topAlpha = fly.value.coerceIn(0f, 1f),
                bottomAlpha = fly.value.coerceIn(0f, 1f),
                cut = cut.value,
                cornerFraction = 0.28f,
            )
        }

        // Orbiting friend avatar pills
        val friends = listOf(Triple("AK", 1, 0f), Triple("MI", 2, 0.333f), Triple("KS", 3, 0.666f))
        friends.forEach { (who, color, phase) ->
            val a = ((orbit + phase) * 2 * PI - PI / 2)
            Box(Modifier.offset(x = (94 * cos(a)).dp, y = (94 * sin(a)).dp)) {
                Box(Modifier.border(2.dp, C.Porcelain, CircleShape)) {
                    Avatar(who, color, size = 32.dp, label = who)
                }
            }
        }

        // Orbiting brass rupee coin
        val b = (orbit2 * -2 * PI)
        Box(
            Modifier
                .offset(x = (76 * cos(b)).dp, y = (76 * sin(b)).dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(C.Brass)
                .border(1.5.dp, C.Porcelain, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("₹", style = T.labelSmall.copy(color = C.OnBrass, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun BeatingHeart() {
    val beat by rememberLoop(1400, "beat", delayMs = 0)
    val rise by rememberLoop(2800, "hearts")
    Box(Modifier.size(width = 24.dp, height = 20.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(1.dp)) {
            for (k in 0..2) {
                val t = (rise + k / 3f) % 1f
                val dx = listOf(-18f, 10f, -4f)[k]
                val alpha = if (t < 0.15f) t / 0.15f * 0.9f else 0.9f * (1f - (t - 0.15f) / 0.85f)
                val col = if (k == 1) C.MoneyIn else C.Ember
                // Tiny filled hearts rather than rings, which read as stray dots (v1.30)
                translate(dx * t * density / 2, -46f * t * density) {
                    val h = (3.5f + 3f * t) * density
                    drawPath(
                        androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, h * 0.9f)
                            cubicTo(-h * 1.3f, h * 0.1f, -h * 0.9f, -h * 1.0f, 0f, -h * 0.35f)
                            cubicTo(h * 0.9f, -h * 1.0f, h * 1.3f, h * 0.1f, 0f, h * 0.9f)
                            close()
                        },
                        col.copy(alpha = alpha),
                    )
                }
            }
        }
        Icon(Heart, stringResource(R.string.love_desc), tint = C.Ember, modifier = Modifier.size(22.dp).graphicsLayer { val s = heartbeat(beat); scaleX = s; scaleY = s })
    }
}

@Suppress("unused")
private val keepImports = listOf(Modifier.clipToBounds())

// ---------------------------------------------------------------- Previews

@app.splitr.ui.SplitrPreviews
@Composable
private fun AboutPreview() = app.splitr.ui.theme.SplitrTheme { AboutScreen(onClose = {}) }
