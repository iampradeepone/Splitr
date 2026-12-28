package app.splitr.ui.screens

import app.splitr.ui.theme.Space
import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.FlatHero
import app.splitr.ui.components.PaperIconButton
import app.splitr.ui.components.GlassIconButton
import app.splitr.ui.components.PageFooter
import app.splitr.ui.components.FooterLock
import androidx.compose.foundation.layout.windowInsetsTopHeight
import android.app.KeyguardManager
import androidx.compose.ui.platform.LocalContext
import app.splitr.ui.components.Notices
import app.splitr.ui.theme.Radius

import app.splitr.ui.components.Dur

import app.splitr.ui.components.softShadow
import app.splitr.ui.components.rememberHaptics
import app.splitr.ui.components.navBarSpace
import app.splitr.ui.components.halftone
import androidx.compose.foundation.layout.RowScope
import app.splitr.str
import app.splitr.ui.theme.Art
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.SplitrPreviews
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.minimumInteractiveComponentSize
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.Profile
import app.splitr.data.initialsOf
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.Field
import app.splitr.ui.components.Ic
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.Overline
import app.splitr.ui.components.PixelAvatar
import app.splitr.ui.components.UpiBadge
import app.splitr.ui.components.UpiInput
import app.splitr.ui.components.isValidUpi
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.PrivacyCard
import app.splitr.ui.components.QrCode
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.IconBadge
import app.splitr.ui.components.SplitrSheet
import app.splitr.pluralStr
import app.splitr.ui.components.Toggle
import app.splitr.ui.components.newAvatarSeed
import app.splitr.ui.components.nudge
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T
import app.splitr.ui.theme.avatarColors
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/** Rotating dashed rings, a soft glow and the logo — shared by Welcome and About. */
@Composable
fun OrbitStage(modifier: Modifier = Modifier, ringA: Dp = 300.dp, ringB: Dp = 210.dp, content: @Composable () -> Unit) {
    val spin by rememberLoop(48_000, "ringA")
    val spinB by rememberLoop(64_000, "ringB")
    val glow by rememberLoop(8_000, "glow")
    Box(modifier, contentAlignment = Alignment.Center) {
        val g = 0.6f + 0.4f * ((sin(glow * 2 * PI) + 1) / 2).toFloat()
        Box(
            Modifier.size(ringA).graphicsLayer { alpha = g; scaleX = 0.95f + 0.12f * g; scaleY = scaleX }
                .background(Brush.radialGradient(listOf(Art.EvergreenGlow, Art.EvergreenGlowClear)), CircleShape),
        )
        Canvas(Modifier.size(ringA)) {
            rotate(spin * 360f) {
                drawCircle(C.Line2, radius = size.minDimension / 2 - 1f, style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))))
                drawCircle(C.Evergreen, radius = 10f, center = Offset(size.width / 2, 5f))
            }
        }
        Canvas(Modifier.size(ringB)) {
            rotate(-spinB * 360f) {
                drawCircle(C.Line, radius = size.minDimension / 2 - 1f, style = Stroke(2f))
                drawCircle(C.Ember, radius = 8f, center = Offset(4f, size.height / 2))
            }
        }
        content()
    }
}

@Composable
private fun FloatChip(initials: String, color: Int, text: String, fg: Color, modifier: Modifier, t: Float, phase: Float) {
    val y = sin(((t + phase) % 1f) * 2 * PI).toFloat() * 6f
    Row(
        modifier.offset(y = y.dp).softShadow(RoundedCornerShape(Radius.md)).clip(RoundedCornerShape(Radius.md)).background(C.Surface)
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(initials, color, size = 30.dp, label = initials)
        Spacer(Modifier.width(8.dp))
        Text(text, style = T.labelSmall.copy(color = fg))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: Profile,
    setup: Boolean,
    asTab: Boolean,
    onBack: () -> Unit,
    onTheme: (String) -> Unit,
    onBackup: () -> Unit,
    onInvite: () -> Unit,
    /** Display size inside Splitr: one of [app.splitr.ui.theme.DisplaySizes]. */
    onDisplaySize: (Float) -> Unit = {},
    /** Whether the example groups are in the app right now. */
    hasSample: Boolean = false,
    /** True adds the example groups, false takes them out. */
    onSampleData: (Boolean) -> Unit = {},
    /** Opens About from the footer; null hides the link. */
    onAbout: (() -> Unit)? = null,
    /** Groups this phone has synced with another phone; with [onSync], shows "Sync between phones". */
    sharedGroups: Int = 0,
    onSync: (() -> Unit)? = null,
    /** Your numbers for the card on the hero's edge; null hides it (setup). */
    stats: ProfileStats? = null,
    /** Saves App lock and Block screenshots as soon as they're switched, like Appearance. Null (setup) keeps them for Continue. */
    onPrivacy: ((lock: Boolean, noShots: Boolean) -> Unit)? = null,
    /** A note when a repeating expense is added in the background (v1.31); null hides the row (setup). */
    onRepeatAlerts: ((Boolean) -> Unit)? = null,
    onSave: (Profile) -> Unit,
) {
    var confirmingSampleRemoval by rememberSaveable { mutableStateOf(false) }
    var showingQr by rememberSaveable { mutableStateOf(false) }
    val lockHaptics = rememberHaptics()
    val context = LocalContext.current
    val keyguard = context.getSystemService(KeyguardManager::class.java)
    var first by rememberSaveable { mutableStateOf(profile.first.ifBlank { profile.name.trim().substringBefore(" ") }) }
    var last by rememberSaveable { mutableStateOf(profile.last.ifBlank { profile.name.trim().substringAfter(" ", "") }) }
    var upi by rememberSaveable { mutableStateOf(profile.upi) }
    var color by rememberSaveable { mutableIntStateOf(profile.colorIndex) }
    var lock by rememberSaveable { mutableStateOf(profile.lock) }
    var noShots by rememberSaveable { mutableStateOf(profile.noShots) }
    // Initials are the default look; pixel art is opt-in (and kept once chosen).
    var pixel by rememberSaveable { mutableStateOf(profile.avatarSeed != 0L) }
    var seed by rememberSaveable { mutableLongStateOf(if (profile.avatarSeed != 0L) profile.avatarSeed else newAvatarSeed()) }
    // Setup edits on the page, its card right above the fields. After that it's a sheet, and the page shows what's saved
    var editOpen by rememberSaveable { mutableStateOf(false) }
    val spin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val fullName = "${first.trim()} ${last.trim()}".trim()
    // Set when "Add UPI ID" opened the editor, so the UPI field takes focus.
    var editingUpi by rememberSaveable { mutableStateOf(false) }
    // Flat on the paper (v1.30): Profile matches Home and the group page, and nothing scrolls under the clock
    val edge = !setup
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().background(C.Porcelain).systemBarsPadding().imePadding()) {
        // Opened on its own (setup): Back stays fixed at the top while the page scrolls under it (I4)
        if (!edge && !asTab) CircleIconButton(Ic.Back, str(R.string.back), onBack, Modifier.padding(start = 20.dp, top = 16.dp, bottom = 4.dp))
        Column(Modifier.weight(1f).softVerticalScroll(scroll).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = navBarSpace(16.dp))) {
            val shownUpi = if (!setup) profile.upi else if (isValidUpi(upi)) upi.trim() else ""
            if (edge) {
                // ---- A teal "You", then you in the centre, then the pay card (the v1.30 canvas: A with B's centre)
                FlatHero(bottom = 0.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!asTab) {
                            PaperIconButton(Ic.Back, str(R.string.back), onBack)
                            Spacer(Modifier.width(12.dp))
                        }
                        Text(
                            str(R.string.you),
                            // The same title as the Groups and Insights tabs (v1.30); teal is kept for money and group names
                            style = T.title,
                            modifier = Modifier.weight(1f).semantics { heading() },
                        )
                        Box(
                            Modifier.minimumInteractiveComponentSize().height(40.dp).clip(RoundedCornerShape(Radius.sm)).background(C.Surface)
                                .clickable(role = Role.Button) { editingUpi = false; editOpen = true }.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(str(R.string.edit_profile), style = T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold)) }
                    }
                    ProfileIdentity(
                        {
                            Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.edit_profile)) { editingUpi = false; editOpen = true }) {
                                ProfileFace(profile.name, profile.colorIndex, profile.avatarSeed, 76.dp)
                            }
                        },
                        profile.name, stats, Modifier.padding(top = 16.dp).rise(),
                    )
                }
                PayCard(
                    upi = shownUpi, fullName = profile.name,
                    onAddUpi = { editingUpi = true; editOpen = true },
                    onShowQr = { showingQr = true },
                    modifier = Modifier.padding(top = 20.dp).rise(60),
                )
            } else {
                ProfileHeader(Modifier.rise())

                // ---- The pass: you, and how people pay you
                PassCard(
                    // On the dark card a paper ring keeps any colour visible, the default forest too (v1.30)
                    avatar = {
                        Box(Modifier.border(2.5.dp, C.Porcelain, CircleShape).padding(2.5.dp)) { ProfileFace(fullName, color, if (pixel) seed else 0L, 48.dp, onGlass = true) }
                    },
                    upi = shownUpi,
                    payName = first.trim().ifBlank { str(R.string.you) },
                    fullName = fullName,
                    onAddUpi = { editingUpi = true },
                    modifier = Modifier.padding(top = 16.dp).rise(60),
                )
            }
            if (setup) SettingsCard(Modifier.padding(top = 12.dp)) {
                EditProfileFields(
                    pixel = pixel, onPixel = { pixel = it },
                    color = color, onColor = { color = it },
                    spin = spin.value,
                    onShuffle = { seed = newAvatarSeed(); scope.launch { spin.snapTo(0f); spin.animateTo(1f, tween(Dur.Emphasis)) } },
                    first = first, onFirst = { first = it }, last = last, onLast = { last = it },
                    upi = upi, onUpi = { upi = it }, hadUpi = profile.upi.isNotBlank(), focusUpi = editingUpi,
                    modifier = Modifier.padding(16.dp),
                )
            }

            // ---- Security
            ProfileSection(str(R.string.privacy), Modifier.rise(120))
            SettingsCard {
                SettingRow(
                    Ic.Fingerprint, str(R.string.app_lock), str(R.string.fingerprint_or_pin_to_open), tone = SettingTone.Privacy,
                    modifier = Modifier.toggleable(value = lock, role = Role.Switch, onValueChange = { enabled ->
                        if (enabled && keyguard?.isDeviceSecure != true) {
                            Notices.error(str(R.string.app_lock_needs_screen_lock))
                        } else {
                            // Fingerprint or PIN first, both ways; cancelling leaves the switch as it was
                            confirmIt(context, str(if (enabled) R.string.to_turn_on_app_lock else R.string.to_turn_off_app_lock)) {
                                lock = enabled
                                lockHaptics.toggle(enabled)
                                onPrivacy?.invoke(enabled, noShots)
                            }
                        }
                    }),
                ) { Spacer(Modifier.width(12.dp)); Toggle(lock, null, str(R.string.app_lock)) }
                InsetDivider(70.dp)
                SettingRow(
                    Ic.Shield, str(R.string.block_screenshots), str(R.string.block_screenshots_note), tone = SettingTone.Privacy,
                    modifier = Modifier.toggleable(value = noShots, role = Role.Switch, onValueChange = { on ->
                        confirmIt(context, str(if (on) R.string.to_block_screenshots else R.string.to_allow_screenshots)) {
                            noShots = on; lockHaptics.toggle(on); onPrivacy?.invoke(lock, on)
                        }
                    }),
                ) { Spacer(Modifier.width(12.dp)); Toggle(noShots, null, str(R.string.block_screenshots)) }
            }

            // ---- Display
            ProfileSection(str(R.string.display), Modifier.rise(140))
            SettingsCard {
                val modes = listOf("system", "light", "dark")
                val modeIndex = modes.indexOf(profile.theme).coerceAtLeast(0)
                val modeNames = listOf(str(R.string.following_your_phone), str(R.string.light), str(R.string.dark))
                // Inline three-way switch (v1.30): one tap, no sheet. The line under the title says what it's set to.
                Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                    SettingRow(Ic.Moon, str(R.string.appearance), modeNames[modeIndex], tone = SettingTone.Display)
                    Segmented(
                        listOf(str(R.string.theme_phone), str(R.string.light), str(R.string.dark)), modeIndex,
                        { if (it != modeIndex) onTheme(modes[it]) },
                        Modifier.padding(horizontal = 16.dp).fillMaxWidth(), fill = true,
                    )
                }
            }

            // ---- Notifications (v1.31)
            if (onRepeatAlerts != null) {
                ProfileSection(str(R.string.notifications), Modifier.rise(150))
                SettingsCard {
                    SettingRow(
                        Ic.Replay, str(R.string.repeating_expenses), str(R.string.tell_me_when_one_is_added),
                        modifier = Modifier.toggleable(value = profile.repeatAlerts, role = Role.Switch, onValueChange = { on ->
                            lockHaptics.toggle(on); onRepeatAlerts(on)
                        }),
                    ) { Spacer(Modifier.width(12.dp)); Toggle(profile.repeatAlerts, null, str(R.string.repeating_expenses)) }
                }
            }

            // ---- Your data
            ProfileSection(str(R.string.your_data), Modifier.rise(160))
            // The example groups are in: say so plainly, with the one way out, above the rows
            if (!setup && hasSample) app.splitr.ui.components.HintCard(
                Ic.Sparkle, str(R.string.youre_looking_at_sample_data), str(R.string.remove_sample_data_note),
                str(R.string.remove_sample_data), { confirmingSampleRemoval = true },
                Modifier.padding(bottom = 12.dp), tone = app.splitr.ui.components.HintTone.Honey,
            )
            if (confirmingSampleRemoval) app.splitr.ui.components.SplitrDialog(
                onDismiss = { confirmingSampleRemoval = false },
                title = str(R.string.remove_sample_data_q),
                message = str(R.string.remove_sample_data_confirm),
                icon = Ic.Trash, tone = app.splitr.ui.components.DialogTone.Danger,
                confirm = str(R.string.remove), onConfirm = { confirmingSampleRemoval = false; onSampleData(false) },
            )
            val backupContext = LocalContext.current
            // Nothing to back up yet (no groups or friends): no nudge on day one (I12)
            val hasData = stats?.let { it.groups + it.friends > 0 } == true
            val backupDue = !setup && hasData && backupOverdue(backupContext)
            SettingsCard {
                SettingRow(
                    Ic.Backup,
                    if (setup) str(R.string.restore_from_a_backup) else str(R.string.backup_restore),
                    if (setup) str(R.string.moving_from_another_device) else lastBackupLine(backupContext),
                    Modifier.clickable(role = Role.Button, onClick = onBackup), tone = SettingTone.Data,
                ) {
                    // Never backed up, or not for a week: a honey nudge in place of the chevron
                    if (backupDue) { Spacer(Modifier.width(12.dp)); StatusTag(str(R.string.back_up_now), nudge = true) }
                    else Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
                }
                if (!setup && onSync != null) {
                    InsetDivider(70.dp)
                    SettingRow(
                        Ic.SyncPhones, str(R.string.sync_between_phones),
                        if (sharedGroups > 0) pluralStr(R.plurals.n_groups_shared, sharedGroups) else str(R.string.share_a_group_with_a_friends_phone),
                        Modifier.clickable(role = Role.Button, onClick = onSync), tone = SettingTone.Data,
                    ) { Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp)) }
                }
                if (!setup) {
                    InsetDivider(70.dp)
                    SettingRow(Ic.Share, str(R.string.invite_friends), str(R.string.invite_friends_note), Modifier.clickable(role = Role.Button, onClick = onInvite), tone = SettingTone.Data) {
                        Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp))
                    }
                    // Removing lives in the hint above; adding is a plain row
                    if (!hasSample) {
                        InsetDivider(70.dp)
                        SettingRow(
                            Ic.Sparkle, str(R.string.try_sample_data), str(R.string.adds_three_example_groups),
                            Modifier.clickable(role = Role.Button) { onSampleData(true) }, tone = SettingTone.Data,
                        ) { Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(18.dp)) }
                    }
                }
            }

            // About, a quiet line rather than a card of its own; the footer closes the page (v1.32)
            if (!setup && onAbout != null) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val version = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty() }
                Row(
                    Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp).clip(RoundedCornerShape(Radius.sm)).clickable(role = Role.Button, onClick = onAbout)
                        .minimumInteractiveComponentSize().padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Info, null, tint = C.Muted, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(str(R.string.about_splitr), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
                    Text("  ·  " + str(R.string.version_x, version), style = T.meta)
                }
            }
            // The sign-off (v1.29): a lock that clicks shut, and where your money lives
            if (edge) app.splitr.ui.components.FooterGap(scroll)
            if (edge) PageFooter(
                lines = listOf(str(R.string.footer_profile_1)),
                small = str(R.string.footer_profile_small),
                pictureCount = 1,
            ) { clock -> FooterLock(clock) }
            Spacer(Modifier.height(16.dp))
        }
        if (showingQr && isValidUpi(profile.upi)) QrSheet(profile.upi, fullName, onDismiss = { showingQr = false })
        if (editOpen) EditProfileSheet(profile, focusUpi = editingUpi, onDismiss = { editOpen = false }, onSave = { editOpen = false; onSave(it) })
        if (setup) {
            val firstClean = first.trim()
            val needsName = firstClean.isEmpty()
            Box(Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = if (needsName) 8.dp else navBarSpace(20.dp))) {
                PrimaryButton(
                    if (needsName) str(R.string.continue_label) else str(R.string.continue_as_x, firstClean),
                    onClick = {
                        if (lock && !profile.lock && keyguard?.isDeviceSecure != true) {
                            Notices.error(str(R.string.app_lock_needs_screen_lock))
                            return@PrimaryButton
                        }
                        onSave(
                            profile.copy(
                                name = fullName, first = firstClean, last = last.trim(), upi = upi.trim(),
                                colorIndex = color, lock = lock, noShots = noShots, avatarSeed = if (pixel) seed else 0L,
                            ),
                        )
                    },
                    enabled = !needsName,
                )
            }
            // Say why Continue is greyed out (I8)
            if (needsName) Text(
                str(R.string.add_your_name_to_continue), style = T.meta, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = navBarSpace(16.dp)),
            )
        }
    }
}

/** Your face: pixel art when there's a [seed], else initials on your colour. A change pops in. */
@Composable
private fun ProfileFace(name: String, color: Int, seed: Long, size: Dp, onGlass: Boolean = false) {
    AnimatedContent(
        targetState = seed to color,
        transitionSpec = { (scaleIn(spring(dampingRatio = 0.55f, stiffness = 320f), initialScale = 0.7f) + fadeIn()) togetherWith (scaleOut(targetScale = 0.85f) + fadeOut()) },
        label = "profileFace",
    ) { (s0, c0) ->
        val (swatch, ink) = avatarColors(c0)
        when {
            s0 != 0L -> Box(Modifier.size(size).clip(CircleShape)) { PixelAvatar(s0, c0, size) }
            // Before a name on setup's dark card: a faint glass disc with a person outline, not a lone "?"
            name.isBlank() && onGlass -> Box(Modifier.size(size).clip(CircleShape).background(C.InkGlass), contentAlignment = Alignment.Center) {
                Icon(Ic.User, null, tint = C.OnInkMuted, modifier = Modifier.size(22.dp))
            }
            else -> Box(Modifier.size(size).clip(CircleShape).background(swatch), contentAlignment = Alignment.Center) {
                Text(initialsOf(name.ifBlank { "?" }), style = T.amount.copy(fontSize = (size.value * 0.32f).sp, fontWeight = FontWeight.SemiBold, color = ink))
            }
        }
    }
}

/**
 * Edit profile: your face and name stay at the top and change as you edit, the fields scroll under
 * them. Nothing on the page changes until Save; closing with edits asks first.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSheet(profile: Profile, focusUpi: Boolean, onDismiss: () -> Unit, onSave: (Profile) -> Unit) {
    val savedFirst = profile.first.ifBlank { profile.name.trim().substringBefore(" ") }
    val savedLast = profile.last.ifBlank { profile.name.trim().substringAfter(" ", "") }
    var first by rememberSaveable { mutableStateOf(savedFirst) }
    var last by rememberSaveable { mutableStateOf(savedLast) }
    var upi by rememberSaveable { mutableStateOf(profile.upi) }
    var color by rememberSaveable { mutableIntStateOf(profile.colorIndex) }
    var pixel by rememberSaveable { mutableStateOf(profile.avatarSeed != 0L) }
    var seed by rememberSaveable { mutableLongStateOf(if (profile.avatarSeed != 0L) profile.avatarSeed else newAvatarSeed()) }
    val spin = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val shownSeed = if (pixel) seed else 0L
    val fullName = "${first.trim()} ${last.trim()}".trim()
    val changed = first.trim() != savedFirst.trim() || last.trim() != savedLast.trim() || upi.trim() != profile.upi ||
        color != profile.colorIndex || shownSeed != profile.avatarSeed
    val upiOk = upi.isBlank() || isValidUpi(upi)

    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    // The sheet slides away after Save: no question then
    var saved by remember { mutableStateOf(false) }
    val close = { if (changed && !saved) confirmDiscard = true else onDismiss() }
    if (confirmDiscard) app.splitr.ui.components.SplitrDialog(
        onDismiss = { confirmDiscard = false },
        title = str(R.string.discard_changes_q), message = str(R.string.discard_profile_changes_note),
        icon = Ic.Trash, tone = app.splitr.ui.components.DialogTone.Danger,
        confirm = str(R.string.discard), onConfirm = { confirmDiscard = false; onDismiss() },
        dismiss = str(R.string.keep_editing),
    )

    SplitrSheet(
        onDismiss = close, title = str(R.string.edit_profile),
        canDismiss = { if (changed && !saved) { confirmDiscard = true; false } else true },
        pinHero = true,
        hero = {
            // Smaller while typing, so the fields keep their room above the keyboard
            val typing = androidx.compose.foundation.layout.WindowInsets.isImeVisible
            val face by androidx.compose.animation.core.animateDpAsState(if (typing) 56.dp else 88.dp, tween(Dur.Medium), label = "face")
            Box(Modifier.border(3.dp, C.Surface, CircleShape).padding(3.dp)) { ProfileFace(fullName, color, shownSeed, face) }
            Text(
                fullName.ifBlank { str(R.string.your_name) },
                style = T.title.copy(fontSize = 22.sp, lineHeight = 28.sp, color = if (fullName.isBlank()) C.Muted else C.Ink),
                textAlign = TextAlign.Center, maxLines = if (typing) 1 else 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp),
            )
        },
        footer = {
            PrimaryButton(
                str(R.string.save_changes),
                onClick = {
                    saved = true
                    onSave(profile.copy(name = fullName, first = first.trim(), last = last.trim(), upi = upi.trim(), colorIndex = color, avatarSeed = shownSeed))
                },
                enabled = changed && first.isNotBlank() && upiOk,
            )
        },
    ) {
        EditProfileFields(
            pixel = pixel, onPixel = { pixel = it }, color = color, onColor = { color = it },
            spin = spin.value,
            onShuffle = { seed = newAvatarSeed(); scope.launch { spin.snapTo(0f); spin.animateTo(1f, tween(Dur.Emphasis)) } },
            first = first, onFirst = { first = it }, last = last, onLast = { last = it },
            upi = upi, onUpi = { upi = it }, hadUpi = profile.upi.isNotBlank(), focusUpi = focusUpi,
        )
    }
}

/** Setup's title and what it's for. */
@Composable
private fun ProfileHeader(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(str(R.string.set_up_your_profile), style = T.title)
        Text(str(R.string.set_your_display_name_avatar_and), style = T.body.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
    }
}

/**
 * The pass (the canvas): a flat forest card with your face, name and UPI ID on the left, Copy UPI
 * ID under them, and the QR on a paper tile on the right. Without a UPI ID it asks for one.
 */
@Composable
private fun PassCard(
    avatar: @Composable () -> Unit,
    upi: String,
    payName: String,
    fullName: String,
    onAddUpi: () -> Unit,
    modifier: Modifier = Modifier,
    edge: Boolean = false,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val shape = RoundedCornerShape(8.dp)
    Column(modifier.fillMaxWidth()) {
        Row(
            // On the edge hero the pass needs no card of its own
            if (edge) Modifier.fillMaxWidth() else Modifier.fillMaxWidth().clip(shape).background(C.Night)
                .then(if (app.splitr.ui.theme.ThemeState.dark) Modifier.border(1.dp, C.HeroBorder, shape) else Modifier)
                .halftone(star = false).padding(Space.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                avatar()
                Text(
                    fullName.ifBlank { str(R.string.your_name) }, style = T.heading.copy(fontSize = 18.sp, color = if (fullName.isBlank()) C.OnInkMuted else C.OnInk),
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 12.dp),
                )
                if (isValidUpi(upi)) {
                    // The whole ID, shrinking to fit (v1.28) rather than "…@okhdfcba…"
                    app.splitr.ui.components.FitText(upi, T.meta.copy(color = C.OnInkMuted), minScale = 0.7f)
                    Row(
                        Modifier.padding(top = 12.dp).height(36.dp).clip(RoundedCornerShape(4.dp)).background(C.InkGlass)
                            .clickable(role = Role.Button) { app.splitr.ui.components.copyToClipboard(context, str(R.string.upi_id), upi) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Ic.Copy, null, tint = C.OnInk, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(str(R.string.copy_upi_id), style = T.label.copy(color = C.OnInk, fontWeight = FontWeight.Medium))
                    }
                } else {
                    Text(str(R.string.add_upi_so_friends_pay_you), style = T.small.copy(color = C.OnInkMuted), modifier = Modifier.padding(top = 2.dp))
                    Row(
                        Modifier.padding(top = 12.dp).height(36.dp).clip(RoundedCornerShape(4.dp)).background(C.Honey)
                            .clickable(role = Role.Button, onClick = onAddUpi).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Ic.QrIcon, null, tint = C.OnBrass, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(str(R.string.add_upi_id), style = T.label.copy(color = C.OnBrass, fontWeight = FontWeight.SemiBold))
                    }
                }
            }
            if (isValidUpi(upi)) {
                Spacer(Modifier.width(12.dp))
                val link = "upi://pay?pa=${Uri.encode(upi)}&pn=${Uri.encode(fullName.ifBlank { str(R.string.app_name) })}&cu=INR"
                Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF7F2ED)).padding(10.dp)) {
                    QrCode(link, 96.dp, description = str(R.string.your_upi_payment_qr_code_for, upi))
                }
            }
        }
        if (isValidUpi(upi)) Text(
            str(R.string.friends_scan_this_to_pay_you), style = T.small.copy(color = if (edge) C.OnInkMuted else C.Muted),
            modifier = Modifier.padding(top = if (edge) 16.dp else 10.dp, start = if (edge) 0.dp else 4.dp),
        )
    }
}

/** Everything there is to edit, on setup's card and in [EditProfileSheet]: avatar style and colour, first and last name, and the UPI ID. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileFields(
    pixel: Boolean, onPixel: (Boolean) -> Unit,
    color: Int, onColor: (Int) -> Unit,
    spin: Float, onShuffle: () -> Unit,
    first: String, onFirst: (String) -> Unit, last: String, onLast: (String) -> Unit,
    upi: String, onUpi: (String) -> Unit, hadUpi: Boolean, focusUpi: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Full width like every other switch in the app (v1.30)
            Segmented(listOf(str(R.string.initials), str(R.string.pixel_art)), if (pixel) 1 else 0, { onPixel(it == 1) }, Modifier.fillMaxWidth(), fill = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Pixel art has its own palettes, so the dots show those: the colour you tap is the one you get
                val swatches = if (pixel) app.splitr.ui.theme.Art.PixelPalettes.map { it.first to it.second } else C.Avatars
                swatches.forEachIndexed { i, (sw, ink) ->
                    val on = i == color
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(48.dp).clip(CircleShape).selectable(selected = on, role = Role.RadioButton) { onColor(i) }.semantics { contentDescription = str(R.string.colour_x, i + 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(if (on) 30.dp else 28.dp).clip(CircleShape)
                                .border(if (on) 2.dp else 1.dp, if (on) C.Evergreen else C.Line2, CircleShape)
                                .padding(if (on) 3.dp else 0.dp).clip(CircleShape).background(sw),
                            contentAlignment = Alignment.Center,
                        ) { if (on) Icon(Ic.Check, null, tint = ink, modifier = Modifier.size(13.dp)) }
                    }
                }
            }
        }
        if (pixel) {
            Row(
                Modifier.padding(top = 12.dp).clip(RoundedCornerShape(Radius.sm))
                    .clickable(role = Role.Button, onClickLabel = str(R.string.shuffle_avatar), onClick = onShuffle).padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ic.Dice, null, tint = C.Evergreen, modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = spin * 360f })
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.shuffle_pixel_avatar), style = T.label.copy(color = C.Evergreen))
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Field(stringResource(R.string.first_name), first, onFirst, Modifier.weight(1f), placeholder = str(R.string.your_first_name), capitalization = KeyboardCapitalization.Words)
            Field(stringResource(R.string.last_name), last, onLast, Modifier.weight(1f), placeholder = str(R.string.optional), capitalization = KeyboardCapitalization.Words)
        }
        UpiInput(upi, onUpi, Modifier.padding(top = 12.dp), autoFocus = focusUpi, compact = true)
        if (hadUpi && !isValidUpi(upi)) Text(
            if (upi.isBlank()) str(R.string.save_to_remove_your_upi_id) else str(R.string.finish_the_id_name_bank_to),
            style = T.meta.copy(color = C.WarningText), modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** A small label above a settings card ("Security", "Display"). */
@Composable
private fun ProfileSection(text: String, modifier: Modifier = Modifier) {
    Text(
        text, style = T.label.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
        modifier = modifier.padding(top = 24.dp, bottom = 10.dp).semantics { heading() },
    )
}

/** One white settings card; rows inside are split by inset dividers. */
@Composable
private fun SettingsCard(modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Column(modifier.fillMaxWidth().clip(shape).background(C.Surface), content = content)
}

/** Icon tile, title and a one-line note, with whatever control belongs at the end. */
@Composable
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    /** The section's colour for the icon tile, so Privacy, Display and Your data read apart. */
    tone: SettingTone = SettingTone.Neutral,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        SettingIcon(icon, tone)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong.copy(fontSize = 14.sp))
            Text(subtitle, style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
        }
        trailing()
    }
}

/** Each settings section's tile colour: tint behind, ink on the icon. */
private enum class SettingTone { Neutral, Privacy, Display, Data }

@Composable
private fun SettingIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, tone: SettingTone = SettingTone.Neutral) {
    // One look for every settings row (v1.30): the brand's soft disc, the same family as the group and
    // category discs; honey stays for the nudges, so they still stand out. Neutral rows stay stone.
    val (bg, ink) = if (tone == SettingTone.Neutral) C.Stone to C.Ink else C.EvergreenTint to C.Evergreen
    Box(Modifier.size(40.dp).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(18.dp))
    }
}

/** A small rounded tag at the end of a row: a honey nudge ("Back up now"), or a quiet brand-tint note. */
@Composable
private fun StatusTag(text: String, nudge: Boolean = false) {
    Text(
        text,
        style = T.labelSmall.copy(color = if (nudge) C.BrassText else C.Evergreen),
        maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(if (nudge) C.BrassTint else C.EvergreenTint)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** What the card on Profile's hero edge shows. [since] is when your first group was made, or null. */
data class ProfileStats(val groups: Int, val friends: Int, val settled: Long, val since: Long?)

/** Your face, ringed in white, your name and one line of numbers, centred on the paper. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileIdentity(avatar: @Composable () -> Unit, fullName: String, stats: ProfileStats?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.border(3.dp, C.Surface, CircleShape).padding(3.dp)) { avatar() }
        Text(
            fullName.ifBlank { str(R.string.your_name) },
            style = T.title.copy(fontSize = 22.sp, lineHeight = 28.sp, color = if (fullName.isBlank()) C.Muted else C.Ink),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 12.dp),
        )
        if (stats != null) {
            val value = T.label.copy(color = C.Ink, fontWeight = FontWeight.Normal)
            val label = T.small.copy(color = C.Muted)
            val spaces = stats.groups + stats.friends
            val since = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(stats.since ?: System.currentTimeMillis()))
            // "3 spaces · ₹900 settled · on Splitr since Oct 2026", wrapping whole items with large text
            FlowRow(
                Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                StatItem { Text(spaces.toString(), style = value); Text(pluralStr(R.plurals.profile_stat_spaces, spaces), style = label) }
                StatDot(label)
                StatItem { app.splitr.ui.components.MoneyText(stats.settled, value); Text(str(R.string.settled_lower), style = label) }
                StatDot(label)
                StatItem { Text(str(R.string.on_splitr_since), style = label); Text(since, style = value) }
            }
        }
    }
}

/** The "·" between two numbers; hidden from screen readers. */
@Composable
private fun StatDot(style: androidx.compose.ui.text.TextStyle) {
    Text("·", style = style, modifier = Modifier.clearAndSetSemantics {})
}

@Composable
private fun StatItem(content: @Composable () -> Unit) {
    Row(
        Modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

/**
 * How friends pay you (v1.30): a white card with your QR large enough to scan off the page (a tap
 * opens it full size), the UPI ID, and Copy and Share. Without an ID, one honey button to add it.
 */
@Composable
private fun PayCard(upi: String, fullName: String, onAddUpi: () -> Unit, onShowQr: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hasUpi = isValidUpi(upi)
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(str(R.string.scan_to_pay_me), style = T.heading, modifier = Modifier.weight(1f).semantics { heading() })
            if (hasUpi) Text(str(R.string.any_upi_app), style = T.small.copy(color = C.Muted))
        }
        if (hasUpi) {
            val link = "upi://pay?pa=${Uri.encode(upi)}&pn=${Uri.encode(fullName.ifBlank { str(R.string.app_name) })}&cu=INR"
            Box(
                Modifier.padding(top = 14.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(Radius.card)).background(C.Porcelain)
                    .clickable(role = Role.Button, onClickLabel = str(R.string.show_qr_full_size), onClick = onShowQr).padding(10.dp),
            ) { QrCode(link, 184.dp, description = str(R.string.your_upi_payment_qr_code_for, upi)) }
            app.splitr.ui.components.FitText(
                upi, style = T.label.copy(color = C.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp), minScale = 0.72f,
            )
            Text(
                str(R.string.friends_scan_this_to_pay_you), style = T.small.copy(color = C.Muted),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    str(R.string.copy_upi_id), { app.splitr.ui.components.copyToClipboard(context, str(R.string.upi_id), upi) },
                    Modifier.weight(1f), icon = Ic.Copy,
                )
                PrimaryButton(
                    str(R.string.share), { app.splitr.util.Sharing.shareText(context, str(R.string.pay_me_on_upi, upi, link)) },
                    Modifier.weight(1f), icon = Ic.Share,
                )
            }
        } else {
            Text(str(R.string.add_upi_so_friends_pay_you), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 4.dp))
            TonalButton(str(R.string.add_upi_id), onAddUpi, Modifier.padding(top = 14.dp), icon = Ic.QrIcon)
        }
    }
}

/** Your QR at full size, on paper, for a friend's camera across the table. */
@Composable
private fun QrSheet(upi: String, fullName: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    SplitrSheet(onDismiss = onDismiss, title = str(R.string.scan_to_pay), subtitle = str(R.string.friends_scan_this_to_pay_you), icon = Ic.QrIcon) {
        val link = "upi://pay?pa=${Uri.encode(upi)}&pn=${Uri.encode(fullName.ifBlank { str(R.string.app_name) })}&cu=INR"
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface).padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                QrCode(link, 232.dp, description = str(R.string.your_upi_payment_qr_code_for, upi))
                if (fullName.isNotBlank()) Text(fullName, style = T.heading, modifier = Modifier.padding(top = 14.dp))
                Text(upi, style = T.meta, modifier = Modifier.padding(top = 2.dp))
            }
            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SecondaryButton(
                    str(R.string.copy_upi_id), { app.splitr.ui.components.copyToClipboard(context, str(R.string.upi_id), upi) },
                    Modifier.weight(1f), icon = Ic.Copy,
                )
                PrimaryButton(
                    str(R.string.share), { app.splitr.util.Sharing.shareText(context, str(R.string.pay_me_on_upi, upi, link)) },
                    Modifier.weight(1f), icon = Ic.Share,
                )
            }
            Text(
                str(R.string.qr_brightness_tip), style = T.small.copy(color = C.Muted),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

/** A small outlined button at the end of a row ("Add", "Remove"). */
@Composable
private fun PillButton(text: String, danger: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radius.sm)
    Box(
        Modifier.minimumInteractiveComponentSize().height(34.dp).clip(shape).border(1.5.dp, C.Line2, shape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.label.copy(color = if (danger) C.EmberText else C.Evergreen, fontWeight = FontWeight.Bold)) }
}

/** "Invite friends" pill at the top right: opens the share sheet with the Splitr card. */
@Composable
private fun InviteButton(onClick: () -> Unit) {
    Row(
        Modifier.minimumInteractiveComponentSize().height(40.dp).clip(RoundedCornerShape(Radius.sm)).background(C.EvergreenTint)
            .clickable(role = Role.Button, onClickLabel = str(R.string.invite_friends_to_splitr), onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Share, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.invite_friends), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.Bold))
    }
}

// ---------------------------------------------------------------- Previews

/** No backup on this phone yet, or the last one is over a week old. */
private fun backupOverdue(context: android.content.Context): Boolean {
    val auto = app.splitr.util.AutoBackup.state(context)
    if (auto.failing) return true
    if (auto.enabled) return false
    val at = context.getSharedPreferences("splitr_ui", android.content.Context.MODE_PRIVATE).getLong("last_backup", 0L)
    return at <= 0L || System.currentTimeMillis() - at > 7L * 24 * 60 * 60 * 1000
}

/** "Last backup 2 days ago", or that there's none yet on this phone. */
private fun lastBackupLine(context: android.content.Context): String {
    val at = context.getSharedPreferences("splitr_ui", android.content.Context.MODE_PRIVATE).getLong("last_backup", 0L)
    val auto = app.splitr.util.AutoBackup.state(context)
    // A failed night says so, with the last good copy (canvas 33d)
    if (auto.failing) return if (at > 0) str(R.string.needs_you_last_good_copy_x, whenLabel(at, midSentence = true)) else str(R.string.needs_you_no_backup_yet)
    if (auto.enabled && at > 0) return str(R.string.backed_up_x_nightly, whenLabel(at, midSentence = true))
    if (at <= 0L) return str(R.string.not_backed_up_yet)
    val ago = android.text.format.DateUtils.getRelativeTimeSpanString(at, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS).toString()
    return str(R.string.last_backup_x, ago.replaceFirstChar { it.lowercase() })
}

/** Runs [then] once the person confirms it's them (see MainActivity.confirmIdentity); straight away in previews. */
private fun confirmIt(context: android.content.Context, reason: String, then: () -> Unit) {
    var c: android.content.Context? = context
    while (c is android.content.ContextWrapper && c !is app.splitr.MainActivity) c = c.baseContext
    (c as? app.splitr.MainActivity)?.confirmIdentity(reason, then) ?: then()
}
