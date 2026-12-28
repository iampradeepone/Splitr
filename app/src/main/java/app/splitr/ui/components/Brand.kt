package app.splitr.ui.components

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.WindowInsets
import app.splitr.ui.theme.Space
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.drawBehind
import app.splitr.str
import app.splitr.ui.theme.Art
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.T
import kotlin.random.Random

// ---------------------------------------------------------------- Pixel-art avatars

/** (background, main pixels, accent pixels) for each avatar colour. */
private val PixelPalettes = Art.PixelPalettes

/** An 8 × 8 grid, mirrored left-to-right so it reads like a little character. */
fun pixelGrid(seed: Long): Array<IntArray> {
    var s = seed
    while (true) {
        val rnd = Random(s)
        val grid = Array(8) { IntArray(8) }
        var filled = 0
        for (r in 0 until 8) for (c in 0 until 4) {
            val v = rnd.nextFloat()
            val cell = when {
                v < 0.42f -> 1
                v < 0.52f -> 2
                else -> 0
            }
            grid[r][c] = cell
            grid[r][7 - c] = cell
            if (cell != 0) filled += 2
        }
        if (filled in 22..46) return grid
        s = s * 31 + 7 // too sparse or too dense: try the next pattern
    }
}

fun newAvatarSeed(): Long = Random.nextLong(1, Long.MAX_VALUE)

@Composable
fun PixelAvatar(seed: Long, colorIndex: Int, size: Dp, modifier: Modifier = Modifier) {
    val (bg, main, accent) = PixelPalettes[((colorIndex % PixelPalettes.size) + PixelPalettes.size) % PixelPalettes.size]
    val grid = remember(seed) { pixelGrid(seed) }
    Canvas(modifier.size(size).clip(CircleShape).semantics { contentDescription = str(R.string.your_avatar) }) {
        drawRect(bg)
        val inner = this.size.minDimension * 0.62f
        val cell = inner / 8f
        val ox = (this.size.width - inner) / 2
        val oy = (this.size.height - inner) / 2
        for (r in 0 until 8) for (c in 0 until 8) {
            val v = grid[r][c]
            if (v == 0) continue
            drawRect(
                color = if (v == 1) main else accent,
                topLeft = Offset(ox + c * cell, oy + r * cell),
                size = Size(cell + 0.5f, cell + 0.5f),
            )
        }
    }
}

/** The user's own avatar: pixel art when a seed exists, otherwise initials. */
@Composable
fun MyAvatar(name: String, colorIndex: Int, seed: Long, size: Dp, modifier: Modifier = Modifier, ring: Color? = null) {
    if (seed != 0L) Box(modifier.size(size).then(if (ring != null) Modifier.border(2.dp, ring, CircleShape) else Modifier).padding(if (ring != null) 2.dp else 0.dp)) {
        PixelAvatar(seed, colorIndex, if (ring != null) size - 4.dp else size)
    }
    else Box(modifier) { Avatar(name, colorIndex, size = size, ring = ring) }
}

/**
 * How the phone's owner looks, from their profile. The app keeps it current, so every avatar of
 * "you" (in groups, payments, stories) is the same one as on Home and Profile.
 */
object MyLook {
    var name by androidx.compose.runtime.mutableStateOf("")
    var colorIndex by androidx.compose.runtime.mutableIntStateOf(0)
    var seed by androidx.compose.runtime.mutableLongStateOf(0L)
}

/** A person's avatar; for the phone's owner, their own profile avatar. */
@Composable
fun PersonAvatar(name: String, colorIndex: Int, isMe: Boolean, size: Dp = 40.dp, ring: Color? = null) {
    if (isMe) MyAvatar(MyLook.name.ifBlank { name }, MyLook.colorIndex, MyLook.seed, size, ring = ring)
    else Avatar(name, colorIndex, size = size, ring = ring)
}

// ---------------------------------------------------------------- Privacy card

private data class Promise(val icon: ImageVector, val label: String)

// A getter, so the text is read in the current language each time
private val promises get() = listOf(
    Promise(Ic.WifiOff, str(R.string.works_noffline)),
    Promise(Ic.NoAccount, str(R.string.no_nsign_up)),
    Promise(Ic.PhoneLock, str(R.string.stays_on_nyour_phone)),
)

/**
 * "Private by design": three promises in tiles under a shield header, with a slow light sweep.
 * [dark] gives the ink version used on the About screen.
 */
@Composable
fun PrivacyCard(modifier: Modifier = Modifier, dark: Boolean = false, delayMs: Int = 0, showHeader: Boolean = true, animated: Boolean = true) {
    // [animated] = false: a still card (Profile), with no sweep, pulse or entrance
    val sweepLoop = if (animated) rememberLoop(5200, "privacySweep", delayMs = 1200) else null
    val pulseLoop = if (animated) rememberLoop(2000, "privacyPulse") else null
    val sweep = sweepLoop?.value ?: 1f
    val pulse = pulseLoop?.value ?: 1f
    val surface = if (dark) C.Night else C.Surface
    val tileBg = if (dark) C.InkGlassSoft else C.EvergreenTint.copy(alpha = 0.55f)
    val title = if (dark) C.OnInk else C.Ink
    val sub = if (dark) C.OnInkMuted else C.Muted
    val iconTint = if (dark) C.OnInkMuted else C.Evergreen

    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .then(if (dark) Modifier.background(C.HeroGradient).halftone() else Modifier.background(surface).border(1.dp, C.Line, RoundedCornerShape(Radius.xl))),
    ) {
        // slow diagonal light sweep
        if (animated) Box(
            Modifier.matchParentSize().graphicsLayer {
                val p = (sweep / 0.35f).coerceAtMost(1f)
                translationX = (-0.4f + 1.8f * p) * size.width
                alpha = if (sweep < 0.35f) 1f else 0f
            }.background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, if (dark) C.InkGlassSoft else Art.EvergreenHaze, Color.Transparent),
                    startX = 0f, endX = 260f,
                ),
            ),
        )
        Column(Modifier.padding(20.dp)) {
            if (showHeader) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp).then(if (animated) Modifier.rise(delayMs) else Modifier)) {
                    Box(contentAlignment = Alignment.Center) {
                        if (animated) Box(
                            Modifier.size(34.dp).graphicsLayer { val s = 1f + 0.35f * pulse; scaleX = s; scaleY = s; alpha = 0.35f * (1f - pulse) }
                                .clip(CircleShape).background(iconTint),
                        )
                        Box(Modifier.size(34.dp).clip(CircleShape).background(iconTint.copy(alpha = 0.11f)), contentAlignment = Alignment.Center) {
                            Icon(Ic.Shield, null, tint = iconTint, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.private_by_design), style = T.labelLarge.copy(color = title))
                        Text(stringResource(R.string.no_account_no_password_no_servers), style = T.meta.copy(color = sub))
                    }
                }
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                promises.forEachIndexed { i, p ->
                    Column(
                        Modifier.weight(1f).heightIn(min = 86.dp).fillMaxHeight().then(if (animated) Modifier.rise(delayMs + 80 + i * 90, 12.dp) else Modifier)
                            .clip(RoundedCornerShape(Radius.md)).background(tileBg).padding(horizontal = 4.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(p.icon, null, tint = iconTint, modifier = Modifier.size(20.dp))
                        Text(
                            p.label, textAlign = TextAlign.Center,
                            style = T.caption.copy(fontWeight = FontWeight.Normal, lineHeight = 14.sp, color = title),
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Bottom navigation

enum class Tab(@androidx.annotation.StringRes val labelRes: Int, private val fallback: String) {
    Home(R.string.home, "Home"),
    Groups(R.string.groups, "Groups"),
    Insights(R.string.insights, "Insights"),
    Profile(R.string.profile, "Profile");

    val label: String get() = str(labelRes).ifEmpty { fallback }
}

/**
 * The bottom bar (G8): a charcoal surface in both themes, line icons with a
 * label under each, and the selected tab as a filled icon in coral. The centre is Add expense, a
 * coral rounded square. It lives outside the page container, so it stays put while pages change.
 */
@Composable
fun SplitrNavBar(selected: Tab?, onSelect: (Tab) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    // Tapping the selected tab again replays its icon's motion
    val replay = remember { androidx.compose.runtime.mutableStateMapOf<Tab, Int>() }
    // The phone's own navigation icons turn light over the charcoal
    androidx.compose.runtime.DisposableEffect(Unit) {
        HeroBars.navOnCharcoal++
        onDispose { HeroBars.navOnCharcoal-- }
    }
    Column(
        modifier.fillMaxWidth()
            .background(C.Bar)
            .drawBehind { drawLine(C.BarLine, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), 1.dp.toPx()) },
    ) {
        NavigationBar(containerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = C.Muted, tonalElevation = 0.dp) {
            Tab.entries.forEachIndexed { i, tab ->
                if (i == Tab.entries.size / 2) {
                    // No fillMaxHeight here: NavigationBar only sets a minimum height, so filling would stretch it over the whole screen.
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { NavAddButton(onAdd) }
                }
                val on = tab == selected
                NavigationBarItem(
                    selected = on,
                    onClick = { if (!on) onSelect(tab) else { replay[tab] = (replay[tab] ?: 0) + 1 } },
                    icon = {
                        // Line to filled, then a small gesture of the icon's own (TabMotion.kt)
                        TabIcon(tab, on, replay[tab] ?: 0, if (on) C.BarActive else C.BarIdle)
                    },
                    label = {
                        FitText(
                            tab.label,
                            style = T.labelSmall.copy(
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (on) C.BarActive else C.BarIdle,
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            minScale = 0.65f,
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = C.BarActive,
                        selectedTextColor = C.BarActive,
                        indicatorColor = Color.Transparent,
                        unselectedIconColor = C.BarIdle,
                        unselectedTextColor = C.BarIdle,
                    ),
                )
            }
        }
    }
}

/** Centre "+" of the nav bar: a coral rounded square, pressing in like every other button. */
@Composable
private fun NavAddButton(onClick: () -> Unit) {
    val source = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    androidx.compose.runtime.LaunchedEffect(pressed) {
        if (pressed) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
    }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        if (pressed) 0.94f else 1f, androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 900f), label = "addPress",
    )
    // The plus turns a quarter on each tap, springing into place (v1.24)
    val still = rememberReduceMotion()
    var turns by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val turn by androidx.compose.animation.core.animateFloatAsState(
        turns * 90f, androidx.compose.animation.core.spring(dampingRatio = 0.55f, stiffness = 380f), label = "addTurn",
    )
    Box(
        Modifier
            .size(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(Radius.field))
            .clickable(interactionSource = source, indication = null, role = androidx.compose.ui.semantics.Role.Button, onClickLabel = str(R.string.add_expense), onClick = { if (!still) turns++; onClick() })
            .semantics { contentDescription = str(R.string.add_expense) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(52.dp)
                .clip(RoundedCornerShape(Radius.field))
                .background(C.BarActive),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Ic.Plus, null, tint = C.OnBarActive, modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = turn })
        }
    }
}

/**
 * Tablets and unfolded foldables: the tabs as a side rail. Forest logo tile on top, the teal Add
 * button under it, then the tabs, each a filled icon in forest when selected. A hairline on its
 * right edge, the same as the bottom bar's top edge.
 */
@Composable
fun SplitrNavRail(selected: Tab?, onSelect: (Tab) -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier.fillMaxHeight().width(RailWidth)
            .background(C.Surface)
            .drawBehind { drawLine(C.Line2, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width, size.height), 1.dp.toPx()) }
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        // A phone on its side: closer together and without the mark, so all four tabs show. It scrolls if they still don't
        val short = maxHeight < 440.dp
        Column(
            Modifier.fillMaxWidth().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(vertical = if (short) Space.sm else Space.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val replay = remember { androidx.compose.runtime.mutableStateMapOf<Tab, Int>() }
            if (!short) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(Radius.sm)).background(C.Night),
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Star4, null, tint = C.BrassOnInk, modifier = Modifier.size(22.dp)) }
                Spacer(Modifier.height(Space.xl))
            }
            NavAddButton(onAdd)
            Spacer(Modifier.height(if (short) Space.sm else Space.lg))
            Tab.entries.forEach { tab ->
                val on = tab == selected
                Column(
                    Modifier.padding(vertical = if (short) 1.dp else 4.dp).width(80.dp).clip(RoundedCornerShape(Radius.md))
                        .selectable(selected = on, role = androidx.compose.ui.semantics.Role.Tab) { if (!on) onSelect(tab) else { replay[tab] = (replay[tab] ?: 0) + 1 } }
                        .padding(vertical = if (short) 6.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TabIcon(tab, on, replay[tab] ?: 0, if (on) C.Forest else C.Muted)
                    Text(
                        tab.label, maxLines = 1,
                        style = T.labelSmall.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium, color = if (on) C.Forest else C.Muted),
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

/** Width of [SplitrNavRail]; pages leave this much room on their left when it shows. */
val RailWidth = 96.dp
