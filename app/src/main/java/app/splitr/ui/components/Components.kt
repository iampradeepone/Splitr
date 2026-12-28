package app.splitr.ui.components

import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Brush
import app.splitr.R
import app.splitr.ui.theme.ThemeState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.shadow
import app.splitr.str
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import app.splitr.data.capWords
import app.splitr.data.initialsOf
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Space
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import app.splitr.ui.theme.Sans
import app.splitr.ui.theme.Serif
import app.splitr.ui.theme.T
import app.splitr.ui.theme.avatarColors

val EaseStandard = splitrBezier(0.2f, 0.8f, 0.2f, 1f)
val EaseInOut = splitrBezier(0.65f, 0f, 0.35f, 1f)

// ---------------------------------------------------------------- Arrow S logo

private val topBar: Path = PathParser().parsePathString("M60 54H44A11 11 0 0 1 44 32H68").toPath()
private val topHead: Path = PathParser().parsePathString("M66 21L82 32L66 43Z").toPath()
private val botBar: Path = PathParser().parsePathString("M54 54H64A11 11 0 0 1 64 76H40").toPath()
private val botHead: Path = PathParser().parsePathString("M42 65L26 76L42 87Z").toPath()

/**
 * The Splitr mark: one arrow out, one arrow back, cut on the diagonal where they meet.
 * [topShift]/[bottomShift] move each arrow sideways (in logo units, 108 wide) for animation.
 */
@Composable
fun ArrowSLogo(
    modifier: Modifier = Modifier,
    tile: Color? = C.Night,
    top: Color = C.BrassOnInk,
    bottom: Color = C.OnInk,
    topShift: Float = 0f,
    bottomShift: Float = 0f,
    topAlpha: Float = 1f,
    bottomAlpha: Float = 1f,
    cut: Float = 1f,
    cornerFraction: Float = 0.24f,
) {
    Canvas(modifier.semantics { contentDescription = str(R.string.splitr_logo) }) {
        val f = size.minDimension / 108f
        if (tile != null) {
            drawRoundRect(color = tile, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.minDimension * cornerFraction))
        }
        scale(f, f, pivot = Offset.Zero) {
            translate(5.4f, 5.4f) {
                scale(0.9f, 0.9f, pivot = Offset.Zero) {
                    translate(left = topShift) {
                        drawPath(topBar, top.copy(alpha = topAlpha), style = Stroke(width = 11f))
                        drawPath(topHead, top.copy(alpha = topAlpha))
                        drawPath(topHead, top.copy(alpha = topAlpha), style = Stroke(width = 3f, join = StrokeJoin.Round))
                    }
                    translate(left = bottomShift) {
                        drawPath(botBar, bottom.copy(alpha = bottomAlpha), style = Stroke(width = 11f))
                        drawPath(botHead, bottom.copy(alpha = bottomAlpha))
                        drawPath(botHead, bottom.copy(alpha = bottomAlpha), style = Stroke(width = 3f, join = StrokeJoin.Round))
                    }
                    if (cut > 0f && tile != null) {
                        val start = Offset(50.5f, 46f)
                        val end = Offset(57.5f, 62f)
                        drawLine(tile, start, start + (end - start) * cut, strokeWidth = 3.2f)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Motion helpers

/**
 * Used to fade and rise each block in on arrival. Since 1.10 the hero scene is the one thing on a
 * screen that moves on its own, so blocks simply appear; the modifier stays so call sites read the same.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.rise(delayMs: Int = 0, distance: Dp = 16.dp): Modifier = this

/** Shrinks slightly while pressed. */
@Composable
fun Modifier.pressable(onClick: () -> Unit, role: Role = Role.Button, enabled: Boolean = true): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    // No haptic here: pressable is on every card and button, and a tick on press-down also fired
    // when a finger landed on a card to scroll. Selection controls tick on their own.
    // The press: down to 0.98 in 80ms, then a 150ms settle back (a soft spring, no bounce)
    val s by animateFloatAsState(
        if (pressed) 0.98f else 1f,
        if (pressed) tween(Dur.Press, easing = EaseStandardIO) else spring(dampingRatio = 0.9f, stiffness = 900f),
        label = "press",
    )
    return this
        .scale(s)
        .clickable(interactionSource = source, indication = null, role = role, enabled = enabled, onClick = onClick)
}

// ---------------------------------------------------------------- Building blocks

@Composable
fun Avatar(name: String, colorIndex: Int, size: Dp = 40.dp, ring: Color? = null, label: String? = null) {
    val (bg, fg) = avatarColors(colorIndex)
    Box(
        Modifier
            .size(size)
            .then(if (ring != null) Modifier.border(2.dp, ring, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label ?: initialsOf(name),
            style = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = (size.value * 0.3f).sp, color = fg),
            maxLines = 1,
            // The name is always written beside the face, so TalkBack needn't spell out the initials
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

/**
 * The spoken name of an icon-only control. An onClickLabel alone describes the action, so TalkBack
 * read such buttons as just "Button".
 */
fun Modifier.spokenAs(label: String): Modifier = semantics { contentDescription = label }

@Composable
fun CircleIconButton(icon: ImageVector, description: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .softShadow(CircleShape)
            .clip(CircleShape)
            .background(C.Surface)
            .clickable(role = Role.Button, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = C.Ink, modifier = Modifier.size(20.dp))
    }
}

/**
 * Buttons, by what they are for:
 * - [PrimaryButton]: the page's or sheet's one main action, solid teal (red when it deletes).
 * - [TonalButton]: other actions on the page (Settle up, Remind, Add UPI ID), pale green.
 * - [SecondaryButton]: the quiet choice beside a main one, white with an outline.
 * Honey ([C.Honey] with [C.OnBrass]) is the main action on a forest card or screen only, never on paper.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    container: Color = C.BrandFill,
    content: Color = C.OnBrand,
    /** 48dp, wraps its label: empty states and inline actions. Default is the 56dp full-width button. */
    compact: Boolean = false,
    /** Shows a spinner in place of the icon and ignores taps. */
    loading: Boolean = false,
) {
    val active = enabled && !loading
    val bg by animateColorAsState(if (enabled) container else C.Stone, label = "btn")
    // Disabled labels in Muted (4.9:1 on Stone), not Faint (1.6:1): the label still has to be readable
    val fg = if (enabled) content else C.Muted
    // Rounded rectangles, not pills (Splitr's buttons); chips stay round
    val shape = RoundedCornerShape(Radius.field)
    Row(
        modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .heightIn(min = if (compact) 48.dp else 56.dp)
            .clip(shape)
            .background(bg)
            .pressable(onClick = onClick, enabled = active)
            .semantics { if (loading) stateDescription = str(R.string.working) }
            .padding(horizontal = if (compact) Space.lg else Space.md),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            androidx.compose.material3.CircularProgressIndicator(color = fg, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.sm))
        } else if (icon != null) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Space.sm))
        }
        Text(text, style = (if (compact) T.labelLarge else T.button).copy(color = fg), textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radius.field))
            .background(C.Surface)
            .border(1.dp, C.Line2, RoundedCornerShape(Radius.field))
            .pressable(onClick = onClick)
            .padding(horizontal = Space.lg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = C.Ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = T.button.copy(color = C.Ink, fontWeight = FontWeight.Medium), textAlign = TextAlign.Center)
    }
}

/** Pale green, for an action that isn't the page's main one. [compact]: 40dp with a smaller label, for the end of a row. [spoken]: what TalkBack says instead, e.g. whose it is. */
@Composable
fun TonalButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, compact: Boolean = false, spoken: String? = null) {
    Row(
        modifier
            .then(if (compact) Modifier.minimumInteractiveComponentSize() else Modifier)
            .heightIn(min = if (compact) 40.dp else 48.dp)
            .clip(RoundedCornerShape(Radius.field))
            .background(C.EvergreenTint)
            .pressable(onClick = onClick)
            .padding(horizontal = if (compact) 14.dp else Space.md, vertical = Space.xs),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = C.Forest, modifier = Modifier.size(if (compact) 14.dp else 16.dp))
            Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
        }
        Text(
            text, style = (if (compact) T.label else T.labelLarge).copy(color = C.Forest, fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = if (spoken != null) Modifier.clearAndSetSemantics { contentDescription = spoken } else Modifier,
        )
    }
}

/** A flat white panel on paper (lifted a step in dark mode). */
@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    padding: Dp = Space.md,
    radius: Dp = Radius.xl,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .softShadow(RoundedCornerShape(radius))
            .clip(RoundedCornerShape(radius))
            .background(C.Surface)
            .padding(padding),
    ) { content() }
}

/**
 * Cards are flat: white on warm paper, lifted surfaces in dark mode, no shadow and no
 * outline. Depth comes from the forest hero alone. Kept as a modifier so a later look can bring a
 * shadow back in one place; [elevation] is unused for now.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.softShadow(shape: androidx.compose.ui.graphics.Shape, elevation: Dp = 10.dp): Modifier = this

/**
 * The one dark card on a screen: evergreen, holding the number that matters. Text on it uses
 * [C.OnInk] and [C.OnInkMuted]; its one action is honey.
 */
@Composable
/** [star]: the honey star in the top-right corner; off where that corner holds faces or a tag. */
fun DarkCard(modifier: Modifier = Modifier, star: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Radius.xl)
    // Flat forest: no shadow; a faint mint hairline in dark mode so it reads on near-black
    val depth = if (ThemeState.dark) Modifier.border(1.dp, C.HeroBorder, shape) else Modifier
    Column(
        modifier.fillMaxWidth()
            .then(depth)
            .clip(shape)
            .background(C.HeroGradient)
            .halftone(star = star)
            .padding(horizontal = Space.lg, vertical = Space.lg),
        content = content,
    )
}

/** A label and figure side by side on the dark card ("Coming in ₹6,060"). */
@Composable
fun CardStat(label: String, value: String, modifier: Modifier = Modifier, color: Color = C.OnInk) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(label, style = T.meta.copy(color = C.OnInkMuted))
        // Amounts in the money type (small ₹ and paise), like the big figure above them
        FitMoneyString(value, T.amountSmall.copy(fontSize = 17.sp, color = color), Modifier.padding(top = 4.dp))
    }
}

/**
 * A screen's top row on the off-white page: an optional round back button, a centred title (or a
 * large left-aligned one when there is no back button), and round actions on the right.
 */
@Composable
fun CleanHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    /** False on screens whose parent already pads for the status bar. */
    statusBar: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val placed = modifier.fillMaxWidth().then(if (statusBar) Modifier.statusBarsPadding() else Modifier).padding(top = Space.xs)
    // With a back button it is the one top bar every other page has
    if (onBack != null) Box(placed) {
        TopBar(title, subtitle, onLeading = onBack, trailing = actions)
    } else Row(placed, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(title, style = T.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = T.meta)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/**
 * Segmented control: a slim stone track with the selected segment raised in white. The app's one tab
 * style; it needs no frame around it.
 *
 * One raised indicator slides (and resizes) between segments on a spring, instead of each segment
 * fading its own background. Fading two backgrounds at once left a moment where neither looked
 * selected, which read as the bar blinking. Segment positions are measured after layout, so this
 * works for equal-width ([fill]) and content-width segments alike.
 */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, fill: Boolean = false) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val bounds = remember(options.size) { mutableStateListOf<Pair<Float, Float>?>().apply { repeat(options.size) { add(null) } } }
    val x = remember { Animatable(0f) }
    val w = remember { Animatable(0f) }
    var placed by remember { mutableStateOf(false) }
    val target = bounds.getOrNull(selected)
    LaunchedEffect(selected, target) {
        val t = target ?: return@LaunchedEffect
        if (!placed) {
            x.snapTo(t.first); w.snapTo(t.second); placed = true
        } else {
            val spec = spring<Float>(dampingRatio = 0.86f, stiffness = 520f)
            launch { x.animateTo(t.first, spec) }
            launch { w.animateTo(t.second, spec) }
        }
    }
    Box(
        modifier
            .clip(RoundedCornerShape(Radius.sm))
            .background(C.Stone)
            .padding(3.dp),
    ) {
        if (placed) {
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier
                        .offset { IntOffset(x.value.roundToInt(), 0) }
                        .width(with(density) { w.value.toDp() })
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(Radius.xs))
                        .background(C.SegmentOn)
                        .border(1.dp, C.Line2, RoundedCornerShape(Radius.xs)),
                )
            }
        }
        Row(if (fill) Modifier.fillMaxWidth() else Modifier, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            options.forEachIndexed { i, label ->
                val on = i == selected
                val fg by animateColorAsState(if (on) C.Ink else C.Muted, tween(Dur.Medium), label = "segfg")
                Box(
                    (if (fill) Modifier.weight(1f) else Modifier)
                        .onPlaced { c ->
                            val b = c.positionInParent().x to c.size.width.toFloat()
                            if (bounds.getOrNull(i) != b && i < bounds.size) bounds[i] = b
                        }
                        .clip(RoundedCornerShape(Radius.xs))
                        .clickable(role = Role.Tab) { if (!on) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onSelect(i) } }
                        .semantics { this.selected = on }
                        .heightIn(min = 42.dp) // 48dp with the track
                        .padding(horizontal = Space.xs, vertical = Space.xxs),
                    contentAlignment = Alignment.Center,
                ) {
                    // Before the first measure, the selected segment draws its own background so nothing flashes.
                    if (!placed && on) {
                        Box(Modifier.matchParentSize().clip(RoundedCornerShape(Radius.xs)).background(C.SegmentOn))
                    }
                    // One line, shrinking a little if it must (v1.28): "3 months" used to wrap at large text sizes
                    FitText(label, T.labelLarge.copy(color = fg, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), textAlign = TextAlign.Center, minScale = 0.75f)
                }
            }
        }
    }
}

/**
 * A switch. With [onChange] null it only draws (the row around it handles the tap and the
 * on/off semantics); otherwise it is its own toggleable control, so TalkBack reads "on" / "off".
 */
@Composable
fun Toggle(checked: Boolean, onChange: ((Boolean) -> Unit)?, description: String) {
    val track by animateColorAsState(if (checked) C.BrandFill else C.Line2, label = "track")
    val x by animateFloatAsState(if (checked) 20f else 0f, spring(dampingRatio = 0.55f, stiffness = 500f), label = "thumb")
    val haptics = LocalHapticFeedback.current
    Box(
        Modifier
            .minimumInteractiveComponentSize()
            .size(width = 52.dp, height = 32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(track)
            .then(
                if (onChange == null) Modifier.clearAndSetSemantics { }
                else Modifier
                    .toggleable(value = checked, role = Role.Switch) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onChange(it) }
                    .semantics { contentDescription = description },
            ),
    ) {
        Box(
            Modifier
                .padding(4.dp)
                .offset(x = x.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(C.Surface),
        )
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, leading: ImageVector? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.sm))
            // The whole row is one switch for TalkBack: title, subtitle and on/off state together
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 12.dp),
    ) {
        if (leading != null) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
                Icon(leading, null, tint = C.Evergreen, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = T.labelLarge)
            Text(subtitle, style = T.meta, modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.width(Space.sm))
        Toggle(checked, null, title)
    }
}

/** A labelled text field in the white rounded style used across the app. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    trailingLabel: String? = null,
    numeric: Boolean = false,
    textStyle: TextStyle = T.heading,
    /** Words: capitalise each word as it's typed (names). Sentences: just the first letter (descriptions). */
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val outline by animateColorAsState(if (focused) C.Evergreen else C.Line2, tween(Dur.Short), label = "fieldOutline")
    // The whole field (label and box) back in view once the keyboard is fully up: scrolling on focus
    // alone happened mid-animation and could leave it under a bottom bar (I4)
    val requester = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val imeUp = androidx.compose.foundation.layout.WindowInsets.isImeVisible
    LaunchedEffect(focused, imeUp) {
        if (focused && imeUp) { kotlinx.coroutines.delay(Dur.Short.toLong()); requester.bringIntoView() }
    }
    Column(
        modifier
            .bringIntoViewRequester(requester)
            .clip(RoundedCornerShape(Radius.field))
            .background(C.Surface)
            .border(if (focused) 1.5.dp else 1.dp, outline, RoundedCornerShape(Radius.field))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The field itself says its label
            Text(label, style = T.caption.copy(color = if (focused) C.Evergreen else C.Muted), modifier = Modifier.weight(1f).clearAndSetSemantics { })
            if (trailingLabel != null) Text(trailingLabel, style = T.caption.copy(fontWeight = FontWeight.Normal))
        }
        BasicTextField(
            value = value,
            onValueChange = { v ->
                onValueChange(
                    when (capitalization) {
                        // Words = a name: capped as typed, so what you see is what's saved
                        KeyboardCapitalization.Words -> v.capWords().take(app.splitr.data.PERSON_NAME_MAX)
                        KeyboardCapitalization.Sentences -> v.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        else -> v
                    },
                )
            },
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(C.Evergreen),
            keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Decimal) else KeyboardOptions(capitalization = capitalization),
            interactionSource = source,
            modifier = Modifier.fillMaxWidth().padding(top = Space.xxs).semantics { contentDescription = label },
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder.isNotEmpty()) Text(placeholder, style = textStyle.copy(color = C.Muted, fontWeight = FontWeight.Normal))
                    inner()
                }
            },
        )
    }
}

@Composable
fun Chip(text: String, fg: Color, bg: Color, modifier: Modifier = Modifier, dotRound: Boolean? = null) {
    Row(
        modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.18f), RoundedCornerShape(Radius.md))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dotRound != null) {
            Box(Modifier.size(7.dp).clip(if (dotRound) CircleShape else RoundedCornerShape(2.dp)).background(fg))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = T.small.copy(fontWeight = FontWeight.SemiBold, color = fg), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The top bar of every page you go back from, [Space.xs] under the status bar. The title stays centred on the screen, and gets all the width the side
 * buttons leave: each side reserves the wider of the two button groups (not a fixed 104dp),
 * so at large font sizes titles keep as much room as possible.
 */
@Composable
fun TopBar(
    title: String,
    subtitle: String? = null,
    leading: ImageVector = Ic.Back,
    leadingLabel: String = str(R.string.back),
    onLeading: () -> Unit,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    androidx.compose.ui.layout.Layout(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        content = {
            CircleIconButton(leading, leadingLabel, onLeading)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
                // One line where it can be: longer names go a step smaller
                Text(
                    title, style = T.heading.copy(fontSize = when { title.length > 24 -> 15.sp; title.length > 16 -> 17.sp; else -> 19.sp }, lineHeight = 22.sp),
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(subtitle, style = T.meta, textAlign = TextAlign.Center)
                }
            }
            // 4dp between 48dp touch targets = 8dp between the 44dp circles, the same as Home and Groups
            Row(horizontalArrangement = Arrangement.spacedBy(Space.xxs), verticalAlignment = Alignment.CenterVertically, content = trailing)
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val lead = measurables[0].measure(loose)
        val trail = measurables[2].measure(loose)
        val gap = Space.xs.roundToPx()
        val side = maxOf(lead.width, trail.width) + gap
        val centreWidth = (constraints.maxWidth - 2 * side).coerceAtLeast(0)
        val centre = measurables[1].measure(loose.copy(maxWidth = centreWidth))
        val height = maxOf(lead.height, trail.height, centre.height, constraints.minHeight)
        layout(constraints.maxWidth, height) {
            lead.placeRelative(0, (height - lead.height) / 2)
            centre.placeRelative((constraints.maxWidth - centre.width) / 2, (height - centre.height) / 2)
            trail.placeRelative(constraints.maxWidth - trail.width, (height - trail.height) / 2)
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = T.heading, modifier = modifier.semantics { heading() })
}

/** Small sentence-case label for section and day headers (no caps, no tracking since 1.10). */
@Composable
fun Overline(text: String, modifier: Modifier = Modifier, color: Color = C.Muted) {
    Text(text, style = T.overline.copy(color = color), modifier = modifier, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/**
 * Rows inside one white panel, separated by inset hairlines.
 * [inset] is where the divider starts (usually after the leading icon or avatar).
 * With [separate], each row is its own card instead, 8dp apart (G4).
 */
@Composable
fun <Item> ListPanel(
    items: List<Item>,
    modifier: Modifier = Modifier,
    inset: Dp = 68.dp,
    separate: Boolean = false,
    row: @Composable (item: Item, index: Int) -> Unit,
) {
    if (separate) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            items.forEachIndexed { i, item ->
                Column(Modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.card)).clip(RoundedCornerShape(Radius.card)).background(C.Surface)) { row(item, i) }
            }
        }
        return
    }
    Column(
        modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl)).background(C.Surface),
    ) {
        items.forEachIndexed { i, item ->
            row(item, i)
            if (i < items.lastIndex) InsetDivider(inset)
        }
    }
}

/** One independently composed row in a panel whose rows belong to a lazy list. */
@Composable
fun ListPanelRow(index: Int, lastIndex: Int, separate: Boolean = false, content: @Composable () -> Unit) {
    if (separate) {
        // Its own card (G4), with the gap below it inside the lazy item
        Column(Modifier.fillMaxWidth().padding(bottom = if (index < lastIndex) Space.xs else 0.dp).clip(RoundedCornerShape(Radius.card)).background(C.Surface)) { content() }
        return
    }
    val top = if (index == 0) Radius.xl else 0.dp
    val bottom = if (index == lastIndex) Radius.xl else 0.dp
    val shape = RoundedCornerShape(top, top, bottom, bottom)
    Column(Modifier.fillMaxWidth().clip(shape).background(C.Surface)) {
        content()
        if (index < lastIndex) InsetDivider()
    }
}

@Composable
fun InsetDivider(start: Dp = 68.dp, end: Dp = 0.dp) {
    Box(Modifier.fillMaxWidth().padding(start = start, end = end).height(1.dp).background(C.Line))
}

/**
 * Selectable pill: white with a hairline; selected is #111614 with white text. 14dp corners.
 * [leading] is an optional small icon (e.g. the auto-picked sparkle).
 */
@Composable
fun SelectChip(label: String, on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, leading: ImageVector? = null, leadingTint: Color? = null) {
    // Chips: forest when chosen, stone otherwise, no shadow
    val bg by animateColorAsState(if (on) C.ChipOn else C.Stone, tween(Dur.Medium), label = "chipBg")
    val fg by animateColorAsState(if (on) C.OnChip else C.Ink, tween(Dur.Medium), label = "chipFg")
    val haptics = LocalHapticFeedback.current
    Row(
        modifier.minimumInteractiveComponentSize().height(36.dp)
            .clip(RoundedCornerShape(8.dp)).background(bg)
            .clickable(role = Role.RadioButton) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }
            .semantics { selected = on }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Icon(leading, null, tint = leadingTint ?: fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = T.label.copy(color = fg, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), maxLines = 1)
    }
}

/** Thin line icon in a circle tinted at 11% of its colour (categories, history, settle-up). */
@Composable
fun IconCircle(icon: ImageVector, color: Color, size: Dp = 40.dp, description: String? = null) {
    Box(Modifier.size(size).clip(CircleShape).background(color.copy(alpha = 0.11f)), contentAlignment = Alignment.Center) {
        Icon(icon, description, tint = color, modifier = Modifier.size(size * 0.48f))
    }
}

@Composable
fun EmptyNote(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Ic.Users,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .softShadow(RoundedCornerShape(Radius.xl))
            .clip(RoundedCornerShape(Radius.xl))
            .background(C.Surface)
            .padding(horizontal = Space.xl, vertical = Space.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (icon != null) EmptyArt(icon, Modifier.padding(bottom = 16.dp))
        Text(title, style = T.bodyStrong, textAlign = TextAlign.Center)
        Text(body, style = T.body.copy(color = C.Muted), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        if (action != null && onAction != null) {
            PrimaryButton(action, onAction, Modifier.padding(top = Space.md), compact = true)
        }
    }
}

/**
 * One-line text that shrinks (down to half size) instead of wrapping or clipping,
 * so big amounts like ₹12,34,567.89 always fit their card.
 */
@Composable
fun FitText(text: String, style: TextStyle, modifier: Modifier = Modifier, textAlign: TextAlign? = null, minScale: Float = 0.5f) {
    var factor by remember(style) { mutableFloatStateOf(1f) }
    var prevLen by remember(style) { mutableIntStateOf(text.length) }
    if (text.length < prevLen) factor = 1f
    prevLen = text.length
    Text(
        text, modifier, style = style.copy(fontSize = style.fontSize * factor), maxLines = 1, softWrap = false, textAlign = textAlign,
        onTextLayout = { r ->
            if (r.didOverflowWidth && factor > minScale) factor = (factor * 0.92f).coerceAtLeast(minScale)
        },
    )
}

/** Money in lists: serif, tabular figures. (Cards use [T.amount] at 22sp.) */
/** Serif figure for amounts in rows. Reads the theme ink so it stays visible at night. */
val AmountStyle get() = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Normal, fontSize = 16.sp, fontFeatureSettings = "tnum", color = C.Ink)

@Suppress("unused")
private val unusedCap = StrokeCap.Round

/**
 * Bottom padding for a scrolling screen: [extra] plus the system navigation bar, so the last row
 * clears the gesture bar instead of sitting under it. (Tab screens get 0 inset here, because the
 * app's own nav bar already consumed it.)
 */
@Composable
fun navBarBottom(extra: Dp = Space.xl): Dp =
    androidx.compose.foundation.layout.WindowInsets.navigationBars
        .asPaddingValues().calculateBottomPadding() + extra


/**
 * The little picture over an empty state: two thin overlapping circles (people sharing), a
 * scatter of halftone dots in the corner like the green cards, and the state's icon in a disc
 * where the circles meet. Line art in the app's evergreen, so it never shouts.
 */
@Composable
fun EmptyArt(icon: ImageVector, modifier: Modifier = Modifier) {
    val line = C.Evergreen
    val tint = C.EvergreenTint
    val dots = C.Sage
    Box(modifier.size(width = 132.dp, height = 84.dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
            val r = size.height * 0.40f
            val cy = size.height / 2
            val sw = 1.5.dp.toPx()
            val a = androidx.compose.ui.geometry.Offset(size.width / 2 - r * 0.62f, cy)
            val b = androidx.compose.ui.geometry.Offset(size.width / 2 + r * 0.62f, cy)
            drawCircle(tint, r, a)
            drawCircle(tint, r, b)
            drawCircle(line.copy(alpha = 0.45f), r, a, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            drawCircle(line.copy(alpha = 0.45f), r, b, style = androidx.compose.ui.graphics.drawscope.Stroke(sw))
            // A few halftone dots off the top-right, shrinking outwards
            val step = 7.dp.toPx()
            for (row in 0..3) for (col in 0..4) {
                val x = size.width - col * step - step / 2 - (if (row % 2 == 1) step / 2 else 0f)
                val y = row * step + step / 2
                val rr = 2.2.dp.toPx() * (1f - (row + col) / 6f)
                if (rr > 0.4f) drawCircle(dots, rr, androidx.compose.ui.geometry.Offset(x, y))
            }
        }
        Box(Modifier.size(40.dp).clip(CircleShape).background(C.Surface).border(1.5.dp, line.copy(alpha = 0.45f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = line, modifier = Modifier.size(19.dp))
        }
    }
}
