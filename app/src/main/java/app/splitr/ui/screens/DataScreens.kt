package app.splitr.ui.screens

import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.widthIn
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.GroupSkeleton
import app.splitr.ui.components.shimmer
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import app.splitr.ui.components.pressable
import androidx.compose.ui.semantics.contentDescription
import app.splitr.util.Sharing
import app.splitr.ui.components.halftone
import app.splitr.ui.theme.Radius

import androidx.compose.ui.semantics.LiveRegionMode

import androidx.compose.ui.semantics.liveRegion

import androidx.compose.ui.semantics.semantics

import androidx.compose.ui.semantics.heading

import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewOps
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.str
import app.splitr.pluralStr
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.components.Notices
import app.splitr.ui.components.softShadow
import app.splitr.ui.components.navBarBottom
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Gutter
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import app.splitr.ui.components.Dur
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.splitr.AppViewModel
import app.splitr.SplitrOps
import app.splitr.data.AppData
import app.splitr.ui.Actions
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconBadge
import app.splitr.ui.components.Overline
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.QrCode
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.SurfaceCard
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.util.NearbySync
import app.splitr.util.SyncFix
import app.splitr.util.SyncUi
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The Bluetooth / Nearby permissions: runs [onReady] once they're granted. It doesn't ask by itself;
 * the page explains why first and its Allow button calls the returned ask. Third value: asked before.
 */
@Composable
private fun rememberNearbyPermission(onReady: () -> Unit): Triple<Boolean, () -> Unit, Boolean> {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestOnReady by rememberUpdatedState(onReady)
    fun granted() = NearbySync.permissions().all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
    var ok by remember { mutableStateOf(granted()) }
    var requested by rememberSaveable { mutableStateOf(false) }
    fun refresh() {
        val before = ok
        ok = granted()
        if (ok && !before) latestOnReady()
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        refresh()
    }
    val ask = {
        requested = true
        launcher.launch(NearbySync.permissions())
    }
    LaunchedEffect(Unit) { if (ok) latestOnReady() }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return Triple(ok, ask, requested)
}

/**
 * Why Splitr needs nearby devices, before Android asks: the page opens on this, and Allow brings
 * up the system prompt. Open settings appears only after an answer that wasn't yes.
 */
@Composable
private fun PermissionCard(onAllow: () -> Unit, askedBefore: Boolean) {
    val context = LocalContext.current
    SurfaceCard(Modifier.fillMaxWidth().padding(top = 16.dp), radius = 8.dp) {
        Column {
            IconBadge(Ic.SyncPhones, C.Evergreen, 44)
            Text(stringResource(R.string.find_your_friends_phone), style = T.bodyStrong, modifier = Modifier.padding(top = 14.dp))
            Text(
                stringResource(R.string.splitr_connects_directly_to_your_friends),
                style = T.bodySmall.copy(lineHeight = 19.sp), modifier = Modifier.padding(top = 8.dp),
            )
            PrimaryButton(stringResource(R.string.allow_nearby_devices), onAllow, Modifier.fillMaxWidth().padding(top = 16.dp))
            if (askedBefore) TextButton(
                onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))) },
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
            ) { Text(stringResource(R.string.open_settings), style = T.label) }
        }
    }
}

/**
 * Opens the settings for a blocked sync and retries after returning.
 */
@Composable
private fun SyncRecovery(s: SyncUi, retry: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val waitingOn = s.fix
    val latestRetry by rememberUpdatedState(retry)
    DisposableEffect(lifecycle, waitingOn) {
        var away = false // only after visiting Settings, not when the observer first catches up
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) away = true
            if (event == Lifecycle.Event.ON_RESUME && away && waitingOn == SyncFix.Permissions) { away = false; latestRetry() }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    if (waitingOn != null) {
        val label = when (waitingOn) {
            SyncFix.Permissions -> R.string.open_settings
            SyncFix.Bluetooth, SyncFix.AirplaneMode -> R.string.turn_on_bluetooth
            SyncFix.Location -> R.string.turn_on_location
        }
        val intent = when (waitingOn) {
            SyncFix.Permissions -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            SyncFix.Bluetooth, SyncFix.AirplaneMode -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            SyncFix.Location -> Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        }
        Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            PrimaryButton(stringResource(label), {
                runCatching { context.startActivity(intent) }
                    .onFailure { runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) } }
            }, icon = Ic.Sync)
            TextButton(onClick = retry) { Text(stringResource(R.string.try_again)) }
        }
    } else if (s.phase == "error" || s.phase == "done") {
        PrimaryButton(stringResource(R.string.try_again), retry, modifier, icon = Ic.Replay)
    }
}

@Composable
private fun SyncRadioNotice(s: SyncUi) {
    s.radioNotice?.let { message ->
        Text(stringResource(message), style = T.bodySmall, modifier = Modifier.padding(top = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite })
    }
}

/** Expanding rings behind the QR / searching state. */
@Composable
private fun Radar(modifier: Modifier, active: Boolean) {
    val t by rememberLoop(2400, "radar")
    Canvas(modifier) {
        if (!active) return@Canvas
        for (k in 0..2) {
            val p = (t + k / 3f) % 1f
            drawCircle(C.Evergreen.copy(alpha = 0.28f * (1f - p)), radius = size.minDimension / 2 * (0.55f + 0.45f * p), style = Stroke(2.dp.toPx()))
        }
    }
}

@Composable
private fun StatusPill(s: SyncUi) {
    val (bg, fg) = when (s.phase) {
        "done" -> C.EvergreenTint to C.Evergreen
        "error" -> C.EmberTint to C.EmberText
        else -> C.Surface to C.Ink
    }
    AnimatedContent(s.message, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "status") { msg ->
        Row(
            Modifier.semantics { liveRegion = LiveRegionMode.Polite }.clip(RoundedCornerShape(Radius.md)).background(bg).border(1.dp, C.Line, RoundedCornerShape(Radius.md)).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (s.phase == "searching" || s.phase == "connecting" || s.phase == "exchanging") {
                val pulse by rememberLoop(1200, "pill")
                Box(Modifier.size(8.dp).clip(CircleShape).background(C.Evergreen.copy(alpha = 0.4f + 0.6f * pulse)))
                Spacer(Modifier.width(8.dp))
            }
            Text(msg.ifEmpty { str(R.string.getting_ready) }, style = T.label.copy(color = fg))
        }
    }
}

// ---------------------------------------------------------------- Sync & invite (QR)

@Composable
fun SyncScreen(data: AppData, groupId: Long, vm: SplitrOps, actions: Actions) {
    val group = data.group(groupId)
    val s by vm.syncUi.collectAsStateWithLifecycle()
    val (permitted, ask, askedBefore) = rememberNearbyPermission { vm.startGroupSync(groupId) }
    DisposableEffect(Unit) { onDispose { vm.stopSync() } }
    if (group == null) {
        LaunchedEffect(Unit) { actions.back() }
        return
    }
    Column(
        Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().navigationBarsPadding()
            .softVerticalScroll().padding(start = Gutter, end = Gutter, top = Space.xs, bottom = Space.lg),
    ) {
        TopBar(stringResource(R.string.sync_invite), subtitle = data.titleOf(group), onLeading = actions::back)
        if (!permitted) {
            PermissionCard(ask, askedBefore)
            return@Column
        }
        // The code on a forest card (the canvas): "Scan to join", the group, the QR on paper, the short code
        if (s.code.isNotEmpty() || s.phase != "error") Column(
            Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(16.dp)).background(C.Night)
                .then(if (app.splitr.ui.theme.ThemeState.dark) Modifier.border(1.dp, C.HeroBorder, RoundedCornerShape(16.dp)) else Modifier)
                .halftone(star = false).padding(Space.lg).rise(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.scan_to_join), style = T.body.copy(color = C.OnInkMuted))
            Text(data.titleOf(group), style = T.titleSmall.copy(color = C.OnInk), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
            Box(Modifier.padding(top = 16.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF7F2ED)).padding(12.dp)) {
                if (s.code.isNotEmpty()) QrCode(NearbySync.qrText(s.code, group.uuid, group.name), 150.dp)
                else Box(Modifier.size(150.dp).shimmer(RoundedCornerShape(6.dp)))
            }
            if (s.code.isNotEmpty()) Text(
                s.code.chunked(3).joinToString(" "),
                style = T.label.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp, color = C.OnInk),
                modifier = Modifier.padding(top = 14.dp).clip(RoundedCornerShape(8.dp)).background(C.InkGlass).padding(horizontal = 14.dp, vertical = 8.dp)
                    .semantics { contentDescription = str(R.string.or_type_this_code) + " " + s.code },
            )
        }
        // How it works, in three numbered lines
        Column(Modifier.fillMaxWidth().padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(str(R.string.sync_step_1), str(R.string.sync_step_2), str(R.string.sync_step_3)).forEachIndexed { k, line ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
                        Text("${k + 1}", style = T.small.copy(fontWeight = FontWeight.SemiBold, color = C.Ink))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(line, style = T.meta.copy(color = C.Ink))
                }
            }
        }
        if (s.fix != null || s.phase == "error") {
            Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
                SyncRecovery(s, { vm.startGroupSync(groupId) })
            }
        }
        SyncRadioNotice(s)

        Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.phones_nearby), style = T.label.copy(color = C.Muted), modifier = Modifier.weight(1f))
            StatusPill(s)
        }
        if (s.peers.isEmpty()) {
            Text(stringResource(R.string.ask_a_group_member_to_open), style = T.meta)
        } else SurfaceCard(Modifier.fillMaxWidth(), padding = 0.dp) {
            Column {
                s.peers.forEachIndexed { i, p ->
                    if (i > 0) InsetDivider(68.dp)
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).rise(i * 60), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(p.name, i + 1, size = 38.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(str(R.string.xs_phone, p.name), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val done = p.name in s.syncedNames
                            Text(
                                if (done) str(R.string.synced_just_now) else str(R.string.ready_to_sync_x, data.titleOf(group)),
                                style = if (done) T.meta.copy(color = C.MoneyIn) else T.meta, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                        PrimaryButton(stringResource(if (p.name in s.syncedNames) R.string.sync_again else R.string.sync), { vm.connectTo(p) }, compact = true)
                    }
                }
            }
        }
        // Mint: when it last synced (or that nothing goes online)
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(6.dp)).background(C.MoneyInTint).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (s.syncedCount > 0) Ic.Check else Ic.Lock, null, tint = C.MoneyIn, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                if (s.syncedCount > 0) pluralStr(R.plurals.synced_with_n_devices, s.syncedCount) else stringResource(R.string.phone_to_phone_nothing_online),
                style = T.meta.copy(color = C.MoneyIn),
            )
        }
        val context = LocalContext.current
        SecondaryButton(
            stringResource(R.string.send_group_file_instead),
            { Sharing.shareGroupFile(context, group.name, vm.exportGroupJson(data, groupId), members = data.membersOf(groupId).size, expenses = data.expensesOf(groupId).size) },
            Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ---------------------------------------------------------------- Joining from a scanned code

@Composable
fun JoinScreen(code: String, vm: SplitrOps, actions: Actions) {
    val s by vm.syncUi.collectAsStateWithLifecycle()
    val (permitted, ask, askedBefore) = rememberNearbyPermission { vm.startJoin(code) }
    DisposableEffect(Unit) { onDispose { vm.stopSync() } }
    Column(
        Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().navigationBarsPadding().softVerticalScroll().padding(start = Gutter, end = Gutter, top = Space.xs, bottom = Space.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TopBar(stringResource(R.string.join_a_group), onLeading = actions::back)
        if (!permitted) {
            PermissionCard(ask, askedBefore)
            return@Column
        }
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            Radar(Modifier.size(300.dp), active = s.phase != "done" && s.phase != "error")
            ArrowSLogo(Modifier.size(110.dp))
        }
        Text(code.chunked(3).joinToString(" "), style = T.display.copy(fontSize = 24.sp, letterSpacing = 4.sp), modifier = Modifier.padding(top = 20.dp))
        Box(Modifier.padding(top = 16.dp)) { StatusPill(s) }
        // The group's shape while it's on its way
        if (s.phase != "done" && s.phase != "error") GroupSkeleton(Modifier.padding(top = 16.dp).widthIn(max = 420.dp))
        SyncRadioNotice(s)
        Text(
            stringResource(R.string.keep_both_phones_nearby_with_bluetooth),
            style = T.body, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp, start = 12.dp, end = 12.dp),
        )
        Spacer(Modifier.weight(1f))
        SyncRecovery(s, { vm.startJoin(code) })
        // Nobody found for a while: a way to start over or give up, not just "Still looking" (I14)
        if (s.stillLooking && s.phase == "searching" && s.fix == null) {
            Row(Modifier.fillMaxWidth().widthIn(max = 420.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SecondaryButton(stringResource(R.string.cancel), actions::back, Modifier.weight(1f))
                PrimaryButton(stringResource(R.string.try_again), { vm.stopSync(); vm.startJoin(code) }, Modifier.weight(1f), icon = Ic.Replay)
            }
        }
    }
}

// ---------------------------------------------------------------- Backup & restore

@Composable
private fun InfoPoint(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String, delay: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp).rise(delay)) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = C.Evergreen, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong)
            Text(body, style = T.bodySmall.copy(lineHeight = 19.sp), modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun IntroHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, eyebrow: String, title: String, lead: String) {
    Column(Modifier.fillMaxWidth().padding(top = 20.dp)) {
        Box(Modifier.size(64.dp).rise().clip(CircleShape).background(C.HeroGradient), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = C.BrassOnInk, modifier = Modifier.size(30.dp))
        }
        Text(eyebrow, style = T.overline, modifier = Modifier.padding(top = 20.dp).rise(40))
        Text(title, style = T.title, modifier = Modifier.padding(top = 8.dp).rise(60))
        Text(lead, style = T.body, modifier = Modifier.padding(top = 8.dp).rise(90))
    }
}

@Composable
fun GroupFileScreen(actions: Actions) {
    Column(Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding().softVerticalScroll().padding(start = 20.dp, end = 20.dp, top = Space.xs, bottom = 16.dp)) {
        TopBar(stringResource(R.string.join_a_group), onLeading = actions::back, leading = Ic.Close, leadingLabel = str(R.string.close))
        Text(stringResource(R.string.get_a_friends_group_onto_this_phone), style = T.title, modifier = Modifier.padding(top = 16.dp).rise(40))
        Text(stringResource(R.string.every_member_expense_and_payment_comes), style = T.body.copy(color = C.Muted), modifier = Modifier.padding(top = 8.dp).rise(60))
        JoinOption(Ic.Camera, str(R.string.scan_their_code), str(R.string.fastest_when_together), primary = true, onClick = actions.scanToJoin, modifier = Modifier.padding(top = 20.dp).rise(100))
        JoinOption(Ic.File, str(R.string.open_a_group_file), str(R.string.sent_over_whatsapp_email), primary = false, onClick = actions.importGroup, modifier = Modifier.padding(top = 12.dp).rise(140))
        Text(stringResource(R.string.sending_you_a_file), style = T.label.copy(color = C.Muted), modifier = Modifier.padding(top = 24.dp, bottom = 12.dp).semantics { heading() })
        SurfaceCard(Modifier.fillMaxWidth().rise(180), radius = 8.dp) {
            Column {
                listOf(R.string.join_step_1, R.string.join_step_2, R.string.join_step_3).forEachIndexed { i, res ->
                    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", style = T.small.copy(color = C.Evergreen, fontWeight = FontWeight.ExtraBold))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(res), style = T.body.copy(color = C.Ink))
                    }
                }
            }
        }
    }
}

/** One of the two ways in: a big tappable card with an icon, what it is and when to use it. */
@Composable
private fun JoinOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        // Two equal ways in (v1.30): neither looks already chosen; the quicker one gets a small tag
        modifier.fillMaxWidth().softShadow(shape).clip(shape).background(C.Surface)
            .clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = C.Evergreen, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = T.labelLarge.copy(fontWeight = FontWeight.ExtraBold), modifier = Modifier.weight(1f, fill = false))
                if (primary) Text(
                    str(R.string.fastest), style = T.labelSmall.copy(color = C.Evergreen), maxLines = 1,
                    modifier = Modifier.padding(start = 8.dp).clip(RoundedCornerShape(Radius.xs)).background(C.EvergreenTint).padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Text(body, style = T.meta, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun BackupScreen(vm: SplitrOps, actions: Actions, restoreOnly: Boolean = false) {
    // Profile's page: nightly backup, the copies, restoring (canvas 33)
    if (!restoreOnly) { BackupHome(vm, actions); return }
    var restoreFile by remember { mutableStateOf<AppViewModel.BackupFile?>(null) }
    var notABackup by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            // Check the file's header first: only a real .splitr backup gets the password prompt.
            checking = true
            vm.inspectBackup(uri) { file, problem ->
                checking = false
                if (file != null) restoreFile = file else notABackup = problem
            }
        }
    }

    run {
        Column(Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding()) {
            Column(Modifier.weight(1f).softVerticalScroll().padding(start = 20.dp, end = 20.dp, top = Space.xs, bottom = 16.dp)) {
                TopBar(stringResource(R.string.restore_backup), onLeading = actions::back)
                IntroHeader(
                    Ic.Backup, str(R.string.switching_devices), str(R.string.restore_your_splitr_data),
                    str(R.string.if_you_previously_created_an_encrypted),
                )
                SurfaceCard(Modifier.fillMaxWidth().padding(top = 20.dp).rise(140), radius = 8.dp) {
                    Column {
                        Overline(stringResource(R.string.about_splitr_backups))
                        InfoPoint(Ic.Shield, str(R.string.encrypted_splitr_file), str(R.string.created_on_your_previous_phone_under), 180)
                        InfoPoint(Ic.Users, str(R.string.complete_snapshot), str(R.string.contains_all_your_groups_1_on), 230)
                        InfoPoint(Ic.Lock, str(R.string.protected_by_your_password), str(R.string.encrypted_with_aes_256_gcm_using), 280)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp).rise(330).clip(RoundedCornerShape(Radius.md)).background(C.EvergreenTint).padding(16.dp)) {
                    Icon(Ic.Info, null, tint = C.Evergreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.new_to_splitr_go_back_and),
                        style = T.meta.copy(color = C.Evergreen),
                    )
                }
            }
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(if (checking) str(R.string.checking_file) else str(R.string.choose_backup_file), { openFile.launch(arrayOf("*/*")) }, icon = Ic.File, loading = checking)
                SecondaryButton(stringResource(R.string.back_to_welcome), actions::back, Modifier.fillMaxWidth())
            }
        }
    }

    notABackup?.let { msg ->
        SplitrDialog(
            onDismiss = { notABackup = null },
            title = str(R.string.not_a_splitr_backup),
            message = msg,
            icon = Ic.Alert, tone = DialogTone.Danger,
            confirm = str(R.string.choose_another), onConfirm = { notABackup = null; openFile.launch(arrayOf("*/*")) },
        )
    }

    restoreFile?.let { file ->
        RestoreSheet(vm, file, null, onDismiss = { restoreFile = null }, onRestored = { restoreFile = null; actions.home() })
    }
}

@Composable
internal fun PasswordField(label: String, value: String, onChange: (String) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    // A forgotten backup password can't be recovered, so what's typed can be looked at
    var shown by remember { mutableStateOf(false) }
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    val borderColor by animateColorAsState(if (focused) C.Evergreen else C.Line2, tween(Dur.Medium), label = "pwBorder")
    val labelColor by animateColorAsState(if (focused) C.Evergreen else C.Muted, tween(Dur.Medium), label = "pwLabel")
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
            .border(if (focused) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(Radius.md))
            // The whole box takes the tap, the label too
            .pointerInput(Unit) { detectTapGestures { runCatching { focus.requestFocus() } } }
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
            Text(label, style = T.caption.copy(fontWeight = FontWeight.SemiBold, color = labelColor))
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = T.bodyStrong, cursorBrush = SolidColor(C.Evergreen),
                visualTransformation = if (shown) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().padding(top = 3.dp).focusRequester(focus).onFocusChanged { focused = it.isFocused },
            )
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) { shown = !shown },
            contentAlignment = Alignment.Center,
        ) { Icon(if (shown) Ic.EyeOff else Ic.Eye, str(if (shown) R.string.hide_password else R.string.show_password), tint = C.Muted, modifier = Modifier.size(20.dp)) }
    }
}

/** 2.4 KB, 1.1 MB. */
internal fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "${bytes} B"
    bytes < 1024 * 1024 -> String.format(Locale.US, str(R.string.n_1f_kb), bytes / 1024.0)
    else -> String.format(Locale.US, str(R.string.n_1f_mb), bytes / (1024.0 * 1024.0))
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun SyncPreview() = SplitrTheme {
    SyncScreen(PreviewData.data, PreviewData.GROUP_ID, PreviewOps, previewActions())
}

@SplitrPreviews
@Composable
private fun JoinPreview() = SplitrTheme {
    JoinScreen("482913", PreviewOps, previewActions())
}

@SplitrPreviews
@Composable
private fun BackupPreview() = SplitrTheme {
    BackupScreen(PreviewOps, previewActions())
}
