package app.splitr.ui.components

import app.splitr.ui.theme.Radius

import app.splitr.str
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.minimumInteractiveComponentSize
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import kotlinx.coroutines.delay

/*
 * UPI pieces shared by the profile and reminders:
 * - UpiBadge: the saved UPI ID as a highlighted pill with a Copy button.
 * - UpiInput: the "UPI ID for reminders" field, which always looks editable.
 */

/** name@bank, the shape every UPI app accepts. */

fun isValidUpi(value: String): Boolean = app.splitr.util.UpiLinks.isValidId(value)

/** Copies [text] and confirms it. Android 13+ shows its own clipboard confirmation, so the toast is only for older phones. */
fun copyToClipboard(context: Context, label: String, text: String, confirmation: String = "${label} copied") {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Notices.success(confirmation)
}

/**
 * The UPI ID as a badge: a small brass "UPI" tag, the ID in a compact weight (it shrinks a little
 * more for very long IDs, so the whole ID always shows), and a copy icon that turns into a tick
 * for a moment after copying. Tapping anywhere on the badge copies.
 */
@Composable
fun UpiBadge(upi: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if (copied) { delay(1600); copied = false } }
    val shape = RoundedCornerShape(6.dp)
    val edge by animateColorAsState(if (copied) C.Evergreen else C.Evergreen.copy(alpha = 0.22f), tween(Dur.Medium), label = "upiEdge")
    Row(
        modifier
            .clip(shape)
            .background(C.EvergreenTint)
            .border(1.dp, edge, shape)
            .clickable(role = Role.Button, onClickLabel = str(R.string.copy_upi_id)) {
                copyToClipboard(context, str(R.string.upi_id), upi)
                copied = true
            }
            .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.Brass).padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text(stringResource(R.string.upi), style = T.badge.copy(color = C.OnBrass))
        }
        Spacer(Modifier.width(8.dp))
        FitText(
            upi,
            style = T.label.copy(color = C.Evergreen, letterSpacing = 0.1.sp),
            modifier = Modifier.weight(1f, fill = false),
            minScale = 0.72f,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(if (copied) C.BrandFill else C.Surface)
                .border(1.dp, if (copied) C.BrandFill else C.Line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                copied,
                transitionSpec = { (scaleIn(initialScale = 0.6f) + fadeIn(tween(Dur.Short))) togetherWith (scaleOut(targetScale = 0.6f) + fadeOut(tween(Dur.Quick))) },
                label = "upiCopy",
            ) { done ->
                Icon(if (done) Ic.Check else Ic.Copy, if (done) str(R.string.copied) else str(R.string.copy_upi_id), tint = if (done) C.OnBrand else C.Evergreen, modifier = Modifier.size(13.dp))
            }
        }
    }
}

/**
 * The UPI ID input. It reads as a field in every state:
 * - an inset input well with its own outline (evergreen while typing),
 * - a pencil on the right when it holds a saved value (tap anywhere to edit),
 * - a clear button while typing, and a live "looks good / name@bank" hint underneath.
 */
@Composable
/** [forSomeoneElse]: a friend's ID, so the example isn't "yourname". */
fun UpiInput(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, autoFocus: Boolean = false, compact: Boolean = false, forSomeoneElse: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(autoFocus) { if (autoFocus) runCatching { focus.requestFocus() } }

    val valid = isValidUpi(value)
    val state = when {
        value.isBlank() -> 0
        valid -> 1
        else -> 2
    }
    val outline by animateColorAsState(
        when {
            focused -> C.Evergreen
            state == 2 -> C.Ember
            else -> C.Line2
        },
        tween(Dur.Short), label = "upiOutline",
    )
    val well = C.Surface

    Column(
        if (compact) modifier.fillMaxWidth()
        else modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.lg)).clip(RoundedCornerShape(Radius.lg)).background(C.Surface).padding(16.dp),
    ) {
        // Compact (editing a saved ID under its QR): just the field, no header or tips
        if (!compact) Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Ic.Wallet, C.Evergreen, 36)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.upi_id_for_reminders), style = T.labelLarge)
                Text(stringResource(R.string.adds_a_scan_to_pay_qr), style = T.small)
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.Track).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text(stringResource(R.string.optional), style = T.caption.copy(color = C.Graphite))
            }
        }

        // The input well: tapping anywhere on it focuses the text.
        Row(
            Modifier.padding(top = if (compact) 0.dp else 12.dp).fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(Radius.field)).background(well)
                .border(if (focused) 1.5.dp else 1.dp, outline, RoundedCornerShape(Radius.field))
                .clickable(role = Role.Button, onClickLabel = str(R.string.edit_upi_id), indication = null, interactionSource = remember { MutableInteractionSource() }) {
                    runCatching { focus.requestFocus() }
                }
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Labelled inside the box like First name and Last name (v1.30); the "@" in front is gone
            Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                Text(stringResource(R.string.upi_id), style = T.caption.copy(color = if (focused) C.Evergreen else C.Muted))
                BasicTextField(
                    value = value,
                    onValueChange = { onChange(it.replace(" ", "")) },
                    singleLine = true,
                    textStyle = T.heading,
                    cursorBrush = SolidColor(C.Evergreen),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    interactionSource = source,
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).padding(top = 2.dp),
                    decorationBox = { inner ->
                        Box {
                            if (value.isEmpty()) Text(stringResource(if (forSomeoneElse) R.string.name_okbank else R.string.yourname_okbank), style = T.heading.copy(color = C.Muted, fontWeight = FontWeight.Normal))
                            inner()
                        }
                    },
                )
            }
            // Trailing: clear while typing, a pencil when resting on a saved value
            AnimatedContent(
                when {
                    focused && value.isNotEmpty() -> 2
                    !focused && value.isNotEmpty() -> 1
                    else -> 0
                },
                transitionSpec = { fadeIn(tween(Dur.Short)) togetherWith fadeOut(tween(Dur.Quick)) },
                label = "upiTrail",
            ) { t ->
                when (t) {
                    2 -> Box(
                        Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.clear_upi_id)) { onChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(C.Track), contentAlignment = Alignment.Center) {
                            Icon(Ic.Close, str(R.string.clear), tint = C.Graphite, modifier = Modifier.size(12.dp))
                        }
                    }
                    1 -> Box(
                        Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.edit_upi_id)) { runCatching { focus.requestFocus() } },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
                            Icon(Ic.Edit, str(R.string.edit), tint = C.Evergreen, modifier = Modifier.size(15.dp))
                        }
                    }
                    else -> Spacer(Modifier.size(40.dp))
                }
            }
        }

        // Live hint
        AnimatedContent(if (compact && state != 2) -1 else state, transitionSpec = { fadeIn(tween(Dur.Short)) togetherWith fadeOut(tween(Dur.Quick)) }, label = "upiHint") { s ->
            if (s >= 0) Row(Modifier.padding(top = 8.dp, start = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                when (s) {
                    1 -> {
                        Icon(Ic.Check, null, tint = C.Evergreen, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.looks_good_friends_can_pay_you), style = T.small.copy(color = C.Evergreen))
                    }
                    2 -> {
                        Icon(Ic.Alert, null, tint = C.EmberText, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (compact) str(R.string.use_name_bank) else str(R.string.use_the_name_bank_format_e), style = T.small.copy(color = C.EmberText))
                    }
                    else -> Text(stringResource(R.string.find_it_in_gpay_phonepe_paytm), style = T.small)
                }
            }
        }
    }
}
