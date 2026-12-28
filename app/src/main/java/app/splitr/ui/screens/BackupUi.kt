package app.splitr.ui.screens

import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.AppViewModel
import app.splitr.R
import app.splitr.SplitrOps
import app.splitr.pluralStr
import app.splitr.str
import app.splitr.ui.Actions
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.*
import app.splitr.ui.theme.*
import app.splitr.util.AutoBackup
import app.splitr.util.BackupDoc
import app.splitr.util.BackupPlan
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Backup & restore (canvas 33a, 33d): when the last copy was made and what's next, nightly backup
 * into a folder with only the newest few kept, the copies themselves (tap one to restore, pin one
 * to keep it), quiet nights explained, and a loud card with the fix when a night fails.
 */
@Composable
internal fun BackupHome(vm: SplitrOps, actions: Actions) {
    val context = LocalContext.current
    val tick by AutoBackup.changes.collectAsState()
    val st = remember(tick) { AutoBackup.state(context) }
    var docs by remember { mutableStateOf<List<BackupDoc>>(emptyList()) }
    // Read the folder again on every return to the page: files can change in other apps meanwhile
    var resumes by remember { mutableIntStateOf(0) }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { resumes++; onPauseOrDispose { } }
    LaunchedEffect(tick, st.folder, resumes) { docs = AutoBackup.list(context) }
    var legacyLast by remember(tick) { mutableLongStateOf(context.getSharedPreferences("splitr_ui", android.content.Context.MODE_PRIVATE).getLong("last_backup", 0L)) }
    val lastOk = maxOf(st.lastOkAt, legacyLast)

    var setup by rememberSaveable { mutableStateOf(false) }
    var changingPassword by rememberSaveable { mutableStateOf(false) }
    var battery by rememberSaveable { mutableStateOf(false) }
    // Read again on every return: it's changed in the phone's settings, outside Splitr
    val freeToRun = remember(resumes) { AutoBackup.runsFreely(context) }
    var wasFree by remember { mutableStateOf(freeToRun) }
    LaunchedEffect(freeToRun) {
        if (freeToRun && !wasFree) { battery = false; Notices.success(str(R.string.splitr_can_run_at_night_now)) }
        wasFree = freeToRun
    }
    var busy by remember { mutableStateOf(false) }
    var restoreFile by remember { mutableStateOf<Pair<AppViewModel.BackupFile, String?>?>(null) }
    var notABackup by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

    // Without a folder and password, Back up now works as before: a password, then where to save
    var creating by rememberSaveable { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var backupError by rememberSaveable { mutableStateOf<String?>(null) }

    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            AutoBackup.setFolder(context, uri)
            // Fixing a failed night: try straight away, so the red card goes
            if (AutoBackup.state(context).let { it.enabled && it.ready }) {
                busy = true
                vm.backupNow { err -> busy = false; if (err == null) Notices.success(str(R.string.backed_up_to_x, AutoBackup.state(context).folderLabel)) else Notices.error(err) }
            }
        }
    }
    val createFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            busy = true
            vm.writeBackup(uri, password) { err ->
                busy = false
                backupError = err
                if (err == null) {
                    Notices.success(str(R.string.backup_saved_keep_a_copy_off))
                    context.getSharedPreferences("splitr_ui", android.content.Context.MODE_PRIVATE).edit().putLong("last_backup", System.currentTimeMillis()).apply()
                    legacyLast = System.currentTimeMillis()
                    creating = false; password = ""; confirm = ""
                }
            }
        }
    }
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            checking = true
            vm.inspectBackup(uri) { file, problem ->
                checking = false
                if (file != null) restoreFile = file to null else notABackup = problem
            }
        }
    }

    fun backUpNow() {
        if (!st.ready) { creating = true; return }
        busy = true
        vm.backupNow { err -> busy = false; if (err == null) Notices.success(str(R.string.backed_up_to_x, st.folderLabel)) else Notices.error(err) }
    }

    Column(
        Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().imePadding().softVerticalScroll()
            .padding(start = Gutter, end = Gutter, top = Space.xs, bottom = navBarBottom(Space.lg)),
    ) {
        TopBar(str(R.string.backup_restore), onLeading = actions::back)

        if (st.failing) FailCard(
            st, lastOk, busy,
            onFix = {
                when (st.fail) {
                    AutoBackup.Fail.Folder -> pickFolder.launch(null)
                    AutoBackup.Fail.Password -> changingPassword = true
                    else -> backUpNow()
                }
            },
            onFile = { creating = true },
            modifier = Modifier.padding(top = 20.dp).rise(),
        ) else {
            // Debug builds only: a long press on the card sets tonight's alarm for a minute from now, to test it
            val debuggable = remember { (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0 }
            val scope = rememberCoroutineScope()
            val app = context.applicationContext as? app.splitr.SplitrApp
            StatusCard(
                st, lastOk, docs, busy, ::backUpNow,
                Modifier.padding(top = 20.dp).rise().then(
                    if (debuggable && app != null) Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = { AutoBackup.testTonight(app) })
                    } else Modifier,
                ),
            )
        }

        // Automatic backup
        SectionLabel(str(R.string.automatic_backup))
        Panel {
            SettingLine(Ic.Moon, C.EvergreenTint, C.Evergreen, str(R.string.back_up_every_night), str(R.string.about_2_am_if_anything_changed)) {
                Toggle(st.enabled, { on ->
                    when {
                        on && !st.ready -> setup = true
                        on -> { AutoBackup.setEnabled(context, true); Notices.success(str(R.string.nightly_backup_is_on)) }
                        else -> { AutoBackup.setEnabled(context, false); Notices.success(str(R.string.nightly_backup_off_copies_stay)) }
                    }
                }, str(R.string.back_up_every_night))
            }
            if (st.folder != null) {
                InsetDivider(58.dp)
                SettingLine(Ic.Folder, C.Avatars[1].first, C.Avatars[1].second, str(R.string.saved_to), st.folderLabel.ifBlank { str(R.string.your_backup_folder) }) {
                    LinkText(str(R.string.change)) { pickFolder.launch(null) }
                }
            }
            if (st.enabled) {
                InsetDivider(16.dp)
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(str(R.string.keep_the_latest), style = T.bodyStrong, modifier = Modifier.weight(1f))
                        Text(str(R.string.older_ones_are_deleted), style = T.small.copy(color = C.Muted))
                    }
                    Segmented(
                        AutoBackup.KEEP_CHOICES.map { it.toString() }, AutoBackup.KEEP_CHOICES.indexOf(st.keep).coerceAtLeast(0),
                        { AutoBackup.setKeep(context, AutoBackup.KEEP_CHOICES[it]) }, Modifier.padding(top = 10.dp), fill = true,
                    )
                }
                InsetDivider(58.dp)
                SettingLine(Ic.Bolt, C.BrassTint, C.BrassText, str(R.string.only_while_charging), str(R.string.so_it_never_drains_the_battery)) {
                    Toggle(st.charging, { AutoBackup.setCharging(context, it) }, str(R.string.only_while_charging))
                }
                InsetDivider(58.dp)
                // Some phones stop apps in the background at night unless battery use is Unrestricted
                SettingLine(
                    Ic.Moon, if (freeToRun) C.EvergreenTint else C.BrassTint, if (freeToRun) C.Evergreen else C.BrassText,
                    str(R.string.let_splitr_run_at_night),
                    if (freeToRun) str(R.string.battery_use_unrestricted) else str(R.string.some_phones_stop_apps_at_night),
                ) {
                    if (freeToRun) Icon(Ic.Check, str(R.string.allowed), tint = C.Evergreen, modifier = Modifier.padding(end = 8.dp).size(18.dp))
                    else LinkText(str(R.string.allow)) { battery = true }
                }
                InsetDivider(58.dp)
                SettingLine(Ic.Key, C.Stone, C.Ink, str(R.string.backup_password), str(R.string.saved_safely_on_this_phone)) {
                    LinkText(str(R.string.change)) { changingPassword = true }
                }
            }
        }

        // The copies in the folder; tap one to restore it
        if (st.folder != null) {
            SectionLabel(str(R.string.your_backups))
            Panel {
                if (docs.isEmpty()) Text(str(R.string.no_backups_in_this_folder_yet), style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(16.dp))
                docs.take(10).forEachIndexed { i, d ->
                    if (i > 0) InsetDivider(58.dp)
                    CopyRow(d, latest = i == 0, pinned = d.name in st.pinned, older = st.passwordSetAt > 0 && d.at < st.passwordSetAt - 60_000,
                        onPin = { AutoBackup.togglePin(context, d.name) },
                        onOpen = { restoreFile = AppViewModel.BackupFile(d.uri, d.name, d.size) to copyTitle(d) })
                }
            }
        }

        // Quiet nights and late ones, explained
        val week = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        val notes = st.log.filter { it.at > week && it.kind != AutoBackup.LogEntry.MADE }.take(3)
        if (st.enabled && notes.isNotEmpty()) {
            SectionLabel(str(R.string.recent_nights))
            Panel {
                notes.forEachIndexed { i, e ->
                    if (i > 0) InsetDivider(58.dp)
                    when (e.kind) {
                        AutoBackup.LogEntry.SKIPPED -> SettingLine(Ic.Moon, C.EvergreenTint, C.Evergreen, str(R.string.x_skipped, dayLabel(e.at)), str(R.string.nothing_had_changed_since_the_last_copy))
                        AutoBackup.LogEntry.LATE -> SettingLine(Ic.Bolt, C.BrassTint, C.BrassText, str(R.string.x_waited, dayLabel(e.at)), str(R.string.it_ran_at_x, timeLabel(e.at)))
                        else -> SettingLine(Ic.Alert, C.EmberTint, C.EmberText, str(R.string.x_didnt_run, dayLabel(e.at)), (e.why ?: st.fail)?.let { AutoBackup.message(it) } ?: str(R.string.backup_fail_other))
                    }
                }
            }
        }

        // Any other file: from Downloads, Drive or another phone
        if (st.folder != null) {
            Text(
                if (checking) str(R.string.checking_file) else str(R.string.restore_from_another_file),
                style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp).clip(RoundedCornerShape(Radius.md))
                    .clickable(role = Role.Button, enabled = !checking) { openFile.launch(arrayOf("*/*")) }.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        } else {
            SectionLabel(str(R.string.restore_from_a_backup))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)
                    .clickable(role = Role.Button, enabled = !checking) { openFile.launch(arrayOf("*/*")) }.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(C.Stone), contentAlignment = Alignment.Center) {
                    Icon(Ic.File, null, tint = C.Ink, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (checking) str(R.string.checking_file) else str(R.string.pick_a_backup_file), style = T.bodyStrong.copy(fontSize = 14.sp))
                    Text(str(R.string.a_splitr_file_from_downloads_or_drive), style = T.small.copy(color = C.Muted))
                }
                Icon(Ic.ChevronRight, null, tint = C.Faint, modifier = Modifier.size(16.dp))
            }
        }
    }

    // The password for a one-off backup file, when there's no folder set up
    if (creating) SplitrSheet(
        onDismiss = { if (!busy) { creating = false; password = ""; confirm = ""; backupError = null } },
        title = str(R.string.back_up_now), subtitle = str(R.string.choose_a_password_for_this_backup), icon = Ic.Backup,
        footer = {
            PrimaryButton(
                if (busy) str(R.string.saving) else str(R.string.save_backup_file),
                onClick = { backupError = null; createFile.launch(BackupPlan.name(BackupPlan.Kind.Now, System.currentTimeMillis())) },
                icon = Ic.Download, enabled = password.length >= 6 && password == confirm, loading = busy,
            )
            Text(str(R.string.save_it_to_downloads_then_copy), style = T.small.copy(color = C.Muted), textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
        },
    ) {
        PasswordField(str(R.string.password_minimum_6_characters), password) { password = it }
        PasswordField(str(R.string.confirm_password), confirm) { confirm = it }
        if (confirm.isNotEmpty() && password != confirm) Text(str(R.string.passwords_dont_match), style = T.meta.copy(color = C.EmberText), modifier = Modifier.padding(top = 8.dp))
        backupError?.let { Text(it, style = T.bodySmall.copy(color = C.EmberText), modifier = Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Assertive }) }
    }
    if (setup) SetupSheet(vm, st, onDismiss = { setup = false })
    if (changingPassword) PasswordSheet(onDismiss = { changingPassword = false })
    if (battery) BatterySheet(onDismiss = { battery = false })
    notABackup?.let { msg ->
        SplitrDialog(
            onDismiss = { notABackup = null }, title = str(R.string.not_a_splitr_backup), message = msg,
            icon = Ic.Alert, tone = DialogTone.Danger,
            confirm = str(R.string.choose_another), onConfirm = { notABackup = null; openFile.launch(arrayOf("*/*")) },
        )
    }
    restoreFile?.let { (file, title) ->
        RestoreSheet(vm, file, title, onDismiss = { restoreFile = null }, onRestored = { restoreFile = null; actions.home() })
    }
}

// ---------------------------------------------------------------- the top card

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun StatusCard(st: AutoBackup.State, lastOk: Long, docs: List<BackupDoc>, busy: Boolean, onBackUp: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Night)
            .then(if (ThemeState.dark) Modifier.border(1.dp, C.HeroBorder, RoundedCornerShape(8.dp)) else Modifier)
            .halftone(star = false).padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(C.InkGlass), contentAlignment = Alignment.Center) {
                Icon(if (lastOk > 0) Ic.Check else Ic.Backup, null, tint = if (lastOk > 0) C.Honey else C.OnInk, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(if (lastOk > 0) str(R.string.backed_up) else str(R.string.last_backup), style = T.meta.copy(color = C.OnInkMuted))
                Text(if (lastOk > 0) whenLabel(lastOk) else str(R.string.not_yet_on_this_phone), style = T.heading.copy(fontSize = 17.sp, color = C.OnInk))
            }
        }
        val chips = buildList {
            if (st.enabled) add(str(R.string.next_tonight_about_2_am))
            val autos = docs.count { it.kind == BackupPlan.Kind.Auto }
            if (st.folder != null && docs.isNotEmpty()) add(pluralStr(R.plurals.n_copies_kept, if (autos > 0) autos else docs.size))
            if (st.lastOkSize > 0) add(formatBytes(st.lastOkSize))
        }
        if (chips.isEmpty()) Text(str(R.string.everything_locked_with_your_password), style = T.meta.copy(color = C.OnInkMuted), modifier = Modifier.padding(top = 12.dp))
        else FlowRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEach { c ->
                Text(c, style = T.small.copy(color = C.OnInkMuted), modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.InkGlassSoft).padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
        Box(
            Modifier.padding(top = 16.dp).fillMaxWidth().height(48.dp).clip(RoundedCornerShape(6.dp)).background(C.Honey)
                .pressable(onClick = { if (!busy) onBackUp() }),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                when { busy -> str(R.string.backing_up); else -> str(R.string.back_up_now) },
                style = T.labelLarge.copy(color = C.OnBrass, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

/** A failed night (33d): what went wrong, where the last good copy is, and the fix. */
@Composable
private fun FailCard(st: AutoBackup.State, lastOk: Long, busy: Boolean, onFix: () -> Unit, onFile: () -> Unit, modifier: Modifier) {
    val nightly = st.log.firstOrNull()?.kind == AutoBackup.LogEntry.FAILED
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.EmberTint).padding(20.dp).semantics(mergeDescendants = true) {}) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(C.Surface), contentAlignment = Alignment.Center) {
                Icon(Ic.Alert, null, tint = C.EmberText, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(if (nightly) str(R.string.last_nights_backup_didnt_run) else str(R.string.your_last_backup_didnt_work), style = T.meta.copy(color = C.EmberText))
                Text(
                    when (st.fail) {
                        AutoBackup.Fail.Folder -> str(R.string.splitr_cant_reach_the_folder)
                        AutoBackup.Fail.Password -> str(R.string.the_backup_password_is_needed)
                        AutoBackup.Fail.Space -> str(R.string.the_folder_is_full)
                        else -> str(R.string.the_backup_couldnt_be_saved)
                    },
                    style = T.heading.copy(fontSize = 17.sp, color = C.Ink),
                )
            }
        }
        Text(
            listOfNotNull(
                if (st.fail == AutoBackup.Fail.Folder && st.folderLabel.isNotBlank()) str(R.string.x_was_moved_or_removed, st.folderLabel) else st.fail?.let { AutoBackup.message(it) },
                if (lastOk > 0) str(R.string.your_last_good_copy_is_from_x, whenLabel(lastOk, midSentence = true)) else str(R.string.theres_no_good_copy_yet),
            ).joinToString(" "),
            style = T.meta.copy(color = C.Ink), modifier = Modifier.padding(top = 12.dp),
        )
        PrimaryButton(
            when (st.fail) {
                AutoBackup.Fail.Folder -> str(R.string.pick_the_folder_again)
                AutoBackup.Fail.Password -> str(R.string.set_the_password)
                else -> str(R.string.try_again)
            },
            onFix, Modifier.padding(top = 14.dp), loading = busy, compact = false,
        )
        Text(
            str(R.string.back_up_to_a_file_for_now), style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp).clip(RoundedCornerShape(Radius.md))
                .clickable(role = Role.Button, onClick = onFile).padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

// ---------------------------------------------------------------- rows

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 24.dp, bottom = 10.dp).semantics { heading() })
}

@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface), content = content)
}

@Composable
private fun SettingLine(icon: ImageVector, tint: Color, ink: Color, title: String, sub: String, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(tint), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = ink, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong)
            Text(sub, style = T.small.copy(color = C.Muted))
        }
        if (trailing != null) { Spacer(Modifier.width(10.dp)); trailing() }
    }
}

@Composable
private fun LinkText(text: String, onClick: () -> Unit) {
    Text(
        text, style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
        modifier = Modifier.clip(RoundedCornerShape(Radius.sm)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
    )
}

/**
 * Let Splitr run at night: what to tap on the phone's settings page, then the page itself.
 * Battery usage "Unrestricted" is the user's own switch there; Splitr can't set it by itself
 * without a new permission.
 */
@Composable
private fun BatterySheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    SplitrSheet(
        onDismiss = onDismiss, title = str(R.string.let_splitr_run_at_night), subtitle = str(R.string.one_switch_in_your_phones_settings),
        icon = Ic.Moon,
        footer = {
            PrimaryButton(str(R.string.open_settings), onClick = {
                runCatching { context.startActivity(AutoBackup.batterySettings(context)) }
                    .onFailure { Notices.error(str(R.string.couldnt_open_settings)) }
            })
        },
    ) {
        Text(str(R.string.some_phones_stop_apps_at_night_long), style = T.body.copy(color = C.Muted))
        Step(1, str(R.string.battery_step_open), done = false)
        Step(2, str(R.string.battery_step_unrestricted), done = false)
        Step(3, str(R.string.battery_step_come_back), done = false)
        Text(
            str(R.string.splitr_wakes_once_a_night), style = T.small.copy(color = C.Muted),
            modifier = Modifier.padding(top = 14.dp),
        )
    }
}

/** "Sat 19 Dec, 2:14 am", "Before restoring", or the file's own name. */
private fun copyTitle(d: BackupDoc): String = when (d.kind) {
    BackupPlan.Kind.Before -> str(R.string.before_restoring)
    BackupPlan.Kind.Other -> d.name.removeSuffix(".splitr")
    else -> dateTimeLabel(d.at)
}

@Composable
private fun CopyRow(d: BackupDoc, latest: Boolean, pinned: Boolean, older: Boolean, onPin: () -> Unit, onOpen: () -> Unit) {
    val meta = listOfNotNull(
        when (d.kind) {
            BackupPlan.Kind.Now -> str(R.string.backed_up_by_you)
            BackupPlan.Kind.Before -> dateTimeLabel(d.at)
            else -> null
        },
        if (pinned) str(R.string.kept_never_deleted) else null,
        if (older) str(R.string.older_password) else null,
        d.size.takeIf { it > 0 }?.let { formatBytes(it) },
    ).joinToString(" · ")
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = str(R.string.restore), onClick = onOpen).padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
            Icon(Ic.File, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(copyTitle(d), style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                if (latest) Text(
                    str(R.string.latest), style = T.caption.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(start = 6.dp).clip(RoundedCornerShape(Radius.xs)).background(C.EvergreenTint).padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
            if (meta.isNotEmpty()) Text(meta, style = T.small.copy(color = C.Muted), maxLines = 2)
        }
        // Only automatic copies are ever deleted, so only they can be pinned
        if (d.kind == BackupPlan.Kind.Auto) Box(
            Modifier.size(44.dp).clip(CircleShape).toggleable(pinned, role = Role.Switch, onValueChange = { onPin() })
                .semantics { this[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription] = listOf(str(R.string.keep_this_copy)) },
            contentAlignment = Alignment.Center,
        ) { Icon(Ic.Pin, null, tint = if (pinned) C.BrassText else C.Faint, modifier = Modifier.size(18.dp)) }
        else Spacer(Modifier.width(10.dp))
    }
}

// ---------------------------------------------------------------- 33b: turning it on

@Composable
private fun SetupSheet(vm: SplitrOps, st: AutoBackup.State, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val tick by AutoBackup.changes.collectAsState()
    val now = remember(tick) { AutoBackup.state(context) }
    val saved = remember { AutoBackup.savedPassword(context) != null }
    var newPassword by rememberSaveable { mutableStateOf(!saved) }
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    var noted by rememberSaveable { mutableStateOf(false) }
    var keep by rememberSaveable { mutableIntStateOf(st.keep) }
    // Which kind of place is chosen comes from the folder itself, so it can't disagree with
    // "Picked:" (reopening the sheet, or a cancelled picker, left the wrong one or none marked)
    val onPhone = now.folder?.let(AutoBackup::isOnThisPhone)
    var busy by remember { mutableStateOf(false) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if (uri != null) AutoBackup.setFolder(context, uri) }
    val downloads = remember { runCatching { DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:Download") }.getOrNull() }

    val passwordOk = !newPassword || (password.length >= 6 && password == again && noted)
    SplitrSheet(
        onDismiss = { if (!busy) onDismiss() }, title = str(R.string.back_up_every_night), subtitle = str(R.string.three_things_once),
        icon = Ic.Moon,
        footer = {
            PrimaryButton(
                if (busy) str(R.string.backing_up) else str(R.string.turn_on_nightly_backup),
                onClick = {
                    if (newPassword) AutoBackup.setPassword(context, password)
                    AutoBackup.setKeep(context, keep)
                    AutoBackup.setEnabled(context, true)
                    busy = true
                    vm.backupNow(nightly = true) { err ->
                        busy = false
                        if (err == null) Notices.success(str(R.string.nightly_backup_on_first_copy_saved)) else Notices.error(err)
                        onDismiss()
                    }
                },
                enabled = now.folder != null && passwordOk && !busy, loading = busy,
            )
        },
    ) {
        Step(1, str(R.string.where_should_copies_go), done = now.folder != null)
        PlaceOption(str(R.string.a_folder_that_leaves_this_phone), str(R.string.drive_onedrive_or_an_sd_card), on = onPhone == false, best = true) {
            pick.launch(null)
        }
        PlaceOption(str(R.string.downloads_on_this_phone), str(R.string.easy_but_gone_if_the_phone_is), on = onPhone == true, best = false) {
            pick.launch(downloads)
        }
        if (now.folder != null) Text(str(R.string.picked_x, now.folderLabel), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 8.dp, start = 2.dp))

        Step(2, str(R.string.a_password_for_your_backups), done = !newPassword)
        if (!newPassword) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(str(R.string.using_your_saved_backup_password), style = T.meta.copy(color = C.Muted), modifier = Modifier.weight(1f))
                LinkText(str(R.string.change)) { newPassword = true }
            }
        } else {
            PasswordField(str(R.string.password_minimum_6_characters), password) { password = it }
            PasswordField(str(R.string.again), again) { again = it }
            if (again.isNotEmpty() && password != again) Text(str(R.string.passwords_dont_match), style = T.meta.copy(color = C.EmberText), modifier = Modifier.padding(top = 8.dp))
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(Radius.sm)).toggleable(noted, role = Role.Checkbox, onValueChange = { noted = it }).padding(vertical = 6.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    Modifier.padding(top = 2.dp).size(20.dp).clip(RoundedCornerShape(4.dp)).background(if (noted) C.BrandFill else C.Surface)
                        .border(1.5.dp, if (noted) C.BrandFill else C.Line2, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center,
                ) { if (noted) Icon(Ic.Check, null, tint = C.OnBrand, modifier = Modifier.size(14.dp)) }
                Spacer(Modifier.width(10.dp))
                Text(str(R.string.ive_noted_it_down), style = T.meta.copy(color = C.Muted))
            }
        }

        Step(3, str(R.string.how_many_copies_to_keep), done = false)
        Segmented(AutoBackup.KEEP_CHOICES.map { it.toString() }, AutoBackup.KEEP_CHOICES.indexOf(keep).coerceAtLeast(0), { keep = AutoBackup.KEEP_CHOICES[it] }, fill = true)
        Text(str(R.string.the_oldest_goes_when_a_new_one), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 8.dp, start = 2.dp, bottom = 8.dp))
    }
}

@Composable
private fun Step(n: Int, title: String, done: Boolean) {
    Row(Modifier.padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(C.BrandFill), contentAlignment = Alignment.Center) {
            if (done) Icon(Ic.Check, null, tint = C.OnBrand, modifier = Modifier.size(14.dp))
            else Text(n.toString(), style = T.caption.copy(color = C.OnBrand, fontWeight = FontWeight.SemiBold))
        }
        Spacer(Modifier.width(10.dp))
        Text(title, style = T.bodyStrong.copy(fontSize = 15.sp), modifier = Modifier.semantics { heading() })
    }
}

@Composable
private fun PlaceOption(title: String, sub: String, on: Boolean, best: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
            .border(1.5.dp, if (on) C.Evergreen else C.Line, RoundedCornerShape(Radius.md))
            .clickable(role = Role.RadioButton, onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(20.dp).clip(CircleShape).border(if (on) 6.dp else 1.5.dp, if (on) C.Evergreen else C.Line2, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = T.bodyStrong, modifier = Modifier.weight(1f, fill = false))
                if (best) Text(
                    str(R.string.best), style = T.caption.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(start = 6.dp).clip(RoundedCornerShape(Radius.xs)).background(C.EvergreenTint).padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
            Text(sub, style = T.small.copy(color = C.Muted))
        }
    }
}

/** A new password for the backups to come; older copies keep theirs. */
@Composable
private fun PasswordSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var password by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    SplitrSheet(
        onDismiss = onDismiss, title = str(R.string.backup_password), subtitle = str(R.string.new_backups_use_it), icon = Ic.Key,
        footer = {
            PrimaryButton(
                str(R.string.save_password),
                onClick = { AutoBackup.setPassword(context, password); Notices.success(str(R.string.backup_password_saved)); onDismiss() },
                enabled = password.length >= 6 && password == again,
            )
        },
    ) {
        PasswordField(str(R.string.password_minimum_6_characters), password) { password = it }
        PasswordField(str(R.string.again), again) { again = it }
        if (again.isNotEmpty() && password != again) Text(str(R.string.passwords_dont_match), style = T.meta.copy(color = C.EmberText), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
    }
}

// ---------------------------------------------------------------- 33c: restore, with a look first

@Composable
internal fun RestoreSheet(vm: SplitrOps, file: AppViewModel.BackupFile, copyName: String?, onDismiss: () -> Unit, onRestored: () -> Unit) {
    val context = LocalContext.current
    var opening by remember { mutableStateOf(true) }
    var peek by remember { mutableStateOf<AppViewModel.BackupPeek?>(null) }
    var askPassword by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var restoring by remember { mutableStateOf(false) }
    LaunchedEffect(file.uri) {
        vm.peekBackup(file, null) { p, err -> opening = false; peek = p; askPassword = p == null && err == null; error = err }
    }
    val safety = remember { AutoBackup.state(context).ready }

    SplitrSheet(
        onDismiss = { if (!restoring) onDismiss() },
        title = str(R.string.restore_this_backup_q),
        subtitle = when {
            peek != null -> listOfNotNull(
                peek!!.inside.createdAt.takeIf { it > 0 }?.let { str(R.string.made_x, dateTimeLabel(it)) } ?: copyName,
                if (peek!!.savedPassword) str(R.string.unlocked_with_your_saved_password) else null,
            ).joinToString("\n").ifEmpty { null }
            askPassword -> listOfNotNull(copyName, str(R.string.enter_the_password_for_this_backup)).joinToString("\n")
            else -> copyName
        },
        icon = Ic.Backup,
        footer = {
            val p = peek
            when {
                p != null -> {
                    PrimaryButton(
                        if (restoring) str(R.string.restoring) else str(R.string.restore_this_backup),
                        onClick = {
                            restoring = true
                            vm.restoreBackup(file.uri, p.password) { err ->
                                restoring = false
                                if (err == null) { Notices.success(str(R.string.backup_restored)); onRestored() } else error = err
                            }
                        },
                        container = C.DangerFill, content = C.OnBrand, loading = restoring,
                    )
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.Center) {
                        LinkText(str(R.string.just_check_it)) {
                            Notices.success(str(R.string.this_backup_opens_fine, pluralStr(R.plurals.n_groups, p.inside.groups), pluralStr(R.plurals.n_expenses, p.inside.expenses)))
                            onDismiss()
                        }
                        Spacer(Modifier.width(12.dp))
                        LinkText(str(R.string.cancel)) { if (!restoring) onDismiss() }
                    }
                }
                askPassword -> PrimaryButton(
                    str(R.string.open_backup),
                    onClick = { opening = true; error = null; vm.peekBackup(file, password) { pk, err -> opening = false; peek = pk; if (pk != null) askPassword = false; error = err } },
                    enabled = password.isNotEmpty() && !opening, loading = opening,
                )
                else -> {}
            }
        },
    ) {
        if (opening && !askPassword) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp).height(4.dp).clip(RoundedCornerShape(2.dp)), color = C.Evergreen, trackColor = C.Track)
            Text(str(R.string.opening_the_backup), style = T.small, modifier = Modifier.padding(top = Space.xs, bottom = 12.dp))
        }
        if (askPassword) PasswordField(str(R.string.backup_password), password) { password = it; error = null }
        val p = peek
        if (p != null) {
            Column(Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(Radius.md)).background(C.Surface).padding(vertical = 12.dp)) {
                Overline(str(R.string.in_this_backup), Modifier.padding(horizontal = 14.dp))
                Counts(p.inside)
                Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).height(1.dp).background(C.Line))
                Overline(str(R.string.on_this_phone_now), Modifier.padding(horizontal = 14.dp))
                Counts(p.now)
            }
            val (lostExpenses, lostPayments) = p.lost
            if (lostExpenses + lostPayments > 0) Note(Ic.Alert, C.EmberTint, C.EmberText, lostLine(lostExpenses, lostPayments))
            if (safety && p.now.groups > 0) Note(Ic.Shield, C.EvergreenTint, C.Evergreen, str(R.string.splitr_saves_a_copy_first))
            else if (p.now.groups > 0) Note(Ic.Info, C.BrassTint, C.BrassText, str(R.string.nothing_here_is_saved_first))
        }
        if (restoring) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 12.dp).height(4.dp).clip(RoundedCornerShape(2.dp)), color = C.Evergreen, trackColor = C.Track)
            Text(str(R.string.decrypting_and_restoring_keep_splitr_ope), style = T.small, modifier = Modifier.padding(top = Space.xs))
        }
        error?.let { Text(it, style = T.meta.copy(color = C.EmberText), modifier = Modifier.padding(top = 10.dp).semantics { liveRegion = LiveRegionMode.Assertive }) }
        Spacer(Modifier.height(8.dp))
    }
}

private fun lostLine(expenses: Int, payments: Int): String = when {
    payments == 0 -> pluralStr(R.plurals.n_expenses_added_since_will_go, expenses)
    expenses == 0 -> pluralStr(R.plurals.n_payments_added_since_will_go, payments)
    else -> str(R.string.x_and_x_added_since_will_go, pluralStr(R.plurals.n_expenses, expenses), pluralStr(R.plurals.n_payments, payments))
}

@Composable
private fun Counts(s: app.splitr.data.BackupSummary) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        listOf(
            s.groups to R.plurals.word_groups, s.expenses to R.plurals.word_expenses,
            s.repeats to R.plurals.word_repeats, s.payments to R.plurals.word_payments,
        ).forEach { (n, word) ->
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(n.toString(), style = T.heading.copy(fontSize = 17.sp))
                Text(pluralStr(word, n).substringAfter(' '), style = T.caption.copy(color = C.Muted))
            }
        }
    }
}

@Composable
private fun Note(icon: ImageVector, bg: Color, fg: Color, text: String) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(Radius.md)).background(bg).padding(12.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = T.meta.copy(color = fg))
    }
}

// ---------------------------------------------------------------- dates

private fun timeLabel(at: Long): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(at)).lowercase(Locale.getDefault())
private fun dayLabel(at: Long): String = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date(at))
private fun dateTimeLabel(at: Long): String = str(R.string.x_comma_x, dayLabel(at), timeLabel(at))

/** "Last night, 2:14 am", "Today, 3:05 pm", "Yesterday, 6:40 pm" or "Thu 17 Dec, 2:20 am". */
internal fun whenLabel(at: Long, now: Long = System.currentTimeMillis(), midSentence: Boolean = false): String {
    val c = Calendar.getInstance().apply { timeInMillis = at }
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val days = run {
        fun start(x: Calendar) = (x.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
        ((start(today) - start(c)) / (24L * 60 * 60 * 1000)).toInt()
    }
    val hour = c.get(Calendar.HOUR_OF_DAY)
    val time = timeLabel(at)
    fun mid(s: String) = if (midSentence) s.replaceFirstChar { it.lowercase() } else s
    return when {
        days == 0 && hour < 6 -> mid(str(R.string.last_night_x, time))
        days == 0 -> mid(str(R.string.today_x, time))
        days == 1 && hour >= 20 -> mid(str(R.string.last_night_x, time))
        days == 1 -> mid(str(R.string.yesterday_x, time))
        else -> dateTimeLabel(at)
    }
}
