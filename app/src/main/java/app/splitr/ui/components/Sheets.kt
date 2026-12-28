package app.splitr.ui.components

import android.view.View
import app.splitr.ui.theme.Radius

import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import app.splitr.ui.theme.Space
import app.splitr.R
import app.splitr.str
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.splitr.ui.theme.AppScaled
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T

/*
 * Splitr's two pop-up shapes, so every pop-up in the app looks like it belongs:
 * - SplitrSheet: a bottom sheet for choosing (a group, a friend, a category, a payer).
 * - SplitrDialog: a centred card for confirming or entering one thing (delete, rename, budget).
 * Both have an icon badge on a sage disc, a bold title, a short line of context and pill buttons.
 */

import kotlinx.coroutines.launch

/** What a dialog's main button does, which sets its colour and the icon badge. */
enum class DialogTone { Brand, Danger }

internal val LocalPrivateAppWindow = staticCompositionLocalOf<((View, Boolean) -> Unit)?> { null }

/** Dialogs and sheets have their own windows, outside the activity's content view. */
@Composable
internal fun RegisterPrivateAppWindow() {
    val track = LocalPrivateAppWindow.current ?: return
    val view = LocalView.current
    DisposableEffect(view, track) {
        val root = view.rootView
        track(root, true)
        onDispose { track(root, false) }
    }
}

/**
 * Bottom sheet with a light header (icon badge, bold title, subtitle, round close button) above
 * scrollable [content]. [footer] stays pinned below the scrolling part (for a main button).
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SplitrSheet(
    onDismiss: () -> Unit,
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = C.Evergreen,
    /** In place of [icon]: the header's own picture, such as the group's disc (v1.30). */
    lead: (@Composable () -> Unit)? = null,
    /** In place of the title row: a centred top of its own (a face, an amount) that scrolls with the rest. [title] is then only read out. */
    hero: (@Composable ColumnScope.() -> Unit)? = null,
    /** Keeps [hero] in place while the rest scrolls under it, for a preview of what's being edited. */
    pinHero: Boolean = false,
    /** Asked before a swipe, Back or a tap outside closes the sheet; false keeps it open (to confirm first). */
    canDismiss: (() -> Boolean)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    scrollContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    // A phone on its side has no room for a fixed top: it scrolls with the rest there
    val short = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 480
    val pinned = pinHero && !short
    val mayClose by androidx.compose.runtime.rememberUpdatedState(canDismiss)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val held = remember { arrayOfNulls<androidx.compose.material3.SheetState>(1) }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { to ->
        (to != androidx.compose.material3.SheetValue.Hidden || mayClose?.invoke() != false).also { ok ->
            // Refused: back up from wherever the swipe left it
            if (!ok) scope.launch { kotlinx.coroutines.delay(60); held[0]?.expand() }
        }
    })
    held[0] = state
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        // A tall sheet stops below the status bar (time, battery, network) instead of covering it
        modifier = Modifier.statusBarsPadding(),
        containerColor = C.Porcelain,
        contentColor = C.Ink,
        shape = RoundedCornerShape(topStart = Radius.hero, topEnd = Radius.hero),
        scrimColor = Color.Black.copy(alpha = 0.42f),
        // The handle is drawn in the header below
        dragHandle = null,
        // Material's own Back hides the sheet without asking [canDismiss], so such a sheet handles Back itself
        properties = androidx.compose.material3.ModalBottomSheetProperties(shouldDismissOnBackPress = canDismiss == null),
    ) {
        if (canDismiss != null) androidx.activity.compose.BackHandler {
            if (mayClose?.invoke() != false) scope.launch { state.hide() }.invokeOnCompletion { onDismiss() }
        }
        RegisterPrivateAppWindow()
        SheetBarIcons()
        // Little room above the keyboard (a phone on its side, a small one, large text): the title and the
        // button scroll too, or they'd cover the field being typed in
        val density = androidx.compose.ui.platform.LocalDensity.current
        val keyboard = with(density) { WindowInsets.imeAnimationTarget.getBottom(this).toDp() }
        val room = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp - keyboard
        val tight = scrollContent && keyboard > 0.dp && room < 340.dp * density.fontScale.coerceAtLeast(1f)
        val header: @Composable (Modifier) -> Unit = { modifier ->
            Row(modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (lead != null) {
                    lead()
                    Spacer(Modifier.width(Space.md))
                } else if (icon != null) {
                    IconBadge(icon, iconTint, 46)
                    Spacer(Modifier.width(Space.md))
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = T.titleSmall, modifier = Modifier.semantics { heading() })
                    if (subtitle != null) Text(subtitle, style = T.meta, modifier = Modifier.padding(top = 2.dp))
                }
                SheetClose(onDismiss)
            }
        }
        AppScaled { Column(Modifier.fillMaxWidth().imePadding()) {
            // Header: handle, a sage icon disc, the title in bold, and a round close button
            Box(
                Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp, bottom = 4.dp).width(40.dp).height(4.dp)
                    .clip(RoundedCornerShape(2.dp)).background(C.Line2),
            )
            if (hero == null && !tight) header(Modifier.padding(start = 20.dp, end = 12.dp))
            if (hero != null && pinned) Box(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp).semantics { paneTitle = title }, horizontalAlignment = Alignment.CenterHorizontally, content = hero)
                SheetClose(onDismiss, Modifier.align(Alignment.TopEnd).padding(end = 12.dp))
            }
            Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                Column(
                    Modifier.fillMaxWidth()
                        .then(if (scrollContent) Modifier.softVerticalScroll() else Modifier)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = if (footer == null) 28.dp else 12.dp),
                ) {
                    if (hero == null && tight) header(Modifier.padding(bottom = 12.dp))
                    if (hero != null && !pinned) Column(Modifier.fillMaxWidth().semantics { paneTitle = title }, horizontalAlignment = Alignment.CenterHorizontally, content = hero)
                    if (pinHero && !pinned) Spacer(Modifier.height(16.dp))
                    content()
                    if (footer != null && tight) Column(Modifier.fillMaxWidth().padding(top = 16.dp), content = footer)
                }
                if (hero != null && !pinned && !tight) SheetClose(onDismiss, Modifier.align(Alignment.TopEnd).padding(end = 12.dp))
            }
            if (footer != null && !tight) {
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp), content = footer)
            }
            Spacer(Modifier.navigationBarsPadding())
        } }
    }
}

/** A sheet's round close button. */
@Composable
private fun SheetClose(onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.close), onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
            Icon(Ic.Close, str(R.string.close), tint = C.Ink, modifier = Modifier.size(16.dp))
        }
    }
}

/**
 * The sheet's window picks its status-bar icons from the phone's theme, not Splitr's: with Splitr set
 * to Dark on a light phone they were black on black.
 */
@Composable
private fun SheetBarIcons() {
    val view = LocalView.current
    val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return
    val light = !app.splitr.ui.theme.ThemeState.dark
    val lightStatus = light && HeroBars.count == 0
    androidx.compose.runtime.SideEffect {
        androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = lightStatus
            isAppearanceLightNavigationBars = light
        }
    }
}

/** A dialog window drawn at Splitr's display size ([AppScaled]). Use it in place of [Dialog]. */
@Composable
fun AppDialog(onDismissRequest: () -> Unit, properties: DialogProperties = DialogProperties(), content: @Composable () -> Unit) =
    Dialog(onDismissRequest, properties) { AppScaled(content) }

/**
 * Centred card for a confirmation or a single input: icon badge, bold title, [message],
 * optional [content] (fields), then Cancel and the main action side by side.
 * [extra] is a quieter third action (e.g. "Remove member") shown as a link under the buttons.
 */
@Composable
fun SplitrDialog(
    onDismiss: () -> Unit,
    title: String,
    confirm: String,
    onConfirm: () -> Unit,
    message: String? = null,
    icon: ImageVector? = null,
    tone: DialogTone = DialogTone.Brand,
    confirmEnabled: Boolean = true,
    dismiss: String? = str(R.string.cancel),
    dismissEnabled: Boolean = true,
    extra: String? = null,
    onExtra: () -> Unit = {},
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 300f)) }
    val accent = if (tone == DialogTone.Danger) C.Ember else C.Evergreen
    AppDialog(onDismissRequest = { if (dismissEnabled) onDismiss() }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        RegisterPrivateAppWindow()
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .imePadding()
                .graphicsLayer {
                    val a = appear.value
                    alpha = a.coerceIn(0f, 1f)
                    scaleX = 0.92f + 0.08f * a; scaleY = scaleX
                    translationY = (1f - a) * 24.dp.toPx()
                }
                .softShadow(RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(C.Surface)
                .padding(24.dp),
        ) {
            if (icon != null) {
                IconBadge(icon, accent, 52)
            }
            Text(title, style = T.titleSmall.copy(lineHeight = 28.sp), modifier = Modifier.padding(top = if (icon != null) 16.dp else 0.dp))
            if (message != null) {
                Text(message, style = T.body.copy(lineHeight = 21.sp), modifier = Modifier.padding(top = 8.dp))
            }
            if (content != null) Column(Modifier.fillMaxWidth().padding(top = 16.dp), content = content)
            Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (dismiss != null) {
                    DialogButton(dismiss, filled = false, tone = tone, enabled = dismissEnabled, modifier = Modifier.weight(1f), onClick = onDismiss)
                }
                DialogButton(confirm, filled = true, tone = tone, enabled = confirmEnabled, modifier = Modifier.weight(1f), onClick = onConfirm)
            }
            if (extra != null) {
                Text(
                    extra,
                    style = T.label.copy(color = C.EmberText),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(Radius.sm))
                        .clickable(role = Role.Button, onClick = onExtra).padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun DialogButton(text: String, filled: Boolean, tone: DialogTone, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fill = if (tone == DialogTone.Danger) C.DangerFill else C.BrandFill
    val bg = when { !filled -> C.Surface; enabled -> fill; else -> C.Stone }
    val fg = when { !filled -> if (enabled) C.Ink else C.Faint; enabled -> C.OnBrand; else -> C.Faint }
    Box(
        modifier.height(52.dp).clip(RoundedCornerShape(Radius.field)).background(if (filled) bg else C.Stone)
            .pressable(onClick = onClick, enabled = enabled),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = T.button.copy(color = fg), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 12.dp))
    }
}

/** A line icon on a soft sage disc (or a light tint of its own colour): the badge on sheets and dialogs. */
@Composable
fun IconBadge(icon: ImageVector, tint: Color, size: Int, onTint: Boolean = false) {
    Box(
        // [onTint]: the badge sits on a selected (tinted) row, so it takes the surface or it would vanish into it
        Modifier.size(size.dp).clip(CircleShape).background(if (onTint) C.Surface else if (tint == C.Evergreen) C.EvergreenTint else tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.46f).dp))
    }
}

/**
 * A tappable choice inside a sheet: leading visual, title and subtitle, optional trailing
 * text, and a chevron. Used on its own (a white card) or inside a [ListPanel] ([inPanel]).
 */
@Composable
fun SheetOption(
    title: String,
    subtitle: String? = null,
    leading: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    inPanel: Boolean = false,
    selected: Boolean = false,
    /** One of a set of choices (theme, currency, payer): a tick on the chosen one and no chevron, which reads as "opens a page". */
    choice: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(Radius.lg)
    Row(
        Modifier.fillMaxWidth()
            .then(if (inPanel) Modifier else Modifier.softShadow(shape).clip(shape).background(if (selected) C.EvergreenTint else C.Surface).then(if (selected) Modifier.border(1.5.dp, C.Evergreen, shape) else Modifier))
            .then(if (inPanel && selected) Modifier.background(C.EvergreenTint) else Modifier)
            .then(if (choice) Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick) else Modifier.clickable(role = Role.Button, onClick = onClick))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong)
            if (subtitle != null) Text(subtitle, style = T.meta, modifier = Modifier.padding(top = Space.xxs))
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
        Spacer(Modifier.width(8.dp))
        if (selected) Icon(Ic.Check, if (choice) null else str(R.string.option_selected), tint = C.Evergreen, modifier = Modifier.size(18.dp))
        else if (choice) Spacer(Modifier.size(18.dp))
        else Icon(Ic.ChevronDown, null, tint = C.Faint, modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = -90f })
    }
}

/** Small section heading inside a sheet; [first] drops the space above it. */
@Composable
fun SheetSection(text: String, modifier: Modifier = Modifier, first: Boolean = false) {
    Overline(text, modifier.padding(top = if (first) 0.dp else Space.md, bottom = Space.xs).semantics { heading() })
}
