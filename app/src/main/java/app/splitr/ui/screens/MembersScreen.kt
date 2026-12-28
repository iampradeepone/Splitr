package app.splitr.ui.screens

import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.softEdges
import app.splitr.ui.components.PersonAvatar
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.focus.focusRequester
import app.splitr.util.Sharing
import app.splitr.ui.components.QuickLink
import app.splitr.ui.theme.Radius

import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewOps
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.str
import app.splitr.pluralStr
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.splitr.ui.components.inlineMoney
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.components.Notices
import app.splitr.ui.components.softShadow
import app.splitr.ui.components.navBarBottom
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.Gutter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.SplitrOps
import app.splitr.data.AppData
import app.splitr.data.GroupKind
import app.splitr.data.MemberEntity
import app.splitr.data.Money
import app.splitr.data.capWords
import app.splitr.data.plural
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.MemberStack
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.Field
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconBadge
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.Overline
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.SheetSection
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.UpiInput
import app.splitr.ui.components.isValidUpi
import app.splitr.ui.components.pressable
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.T

/*
 * Group management: everyone in the group, what each person paid and owes, and the tools to add
 * people (one or several at once, or from Contacts), rename them, change their colour and remove
 * anyone who isn't part of an expense or payment yet.
 */

/** Paid, share and balance for one member of a group. */
private data class MemberStats(val paid: Long, val share: Long, val net: Long, val expenses: Int)

private fun statsOf(data: AppData, groupId: Long, memberId: Long, net: Map<Long, Long>): MemberStats {
    var paid = 0L
    var share = 0L
    var count = 0
    for (e in data.expensesOf(groupId)) {
        val p = data.payersOf(e)[memberId] ?: 0L
        val s = data.sharesOf(e.id).filter { it.memberId == memberId }.sumOf { it.amount }
        paid += p
        share += s
        if (p > 0L || s > 0L) count++
    }
    return MemberStats(paid, share, net[memberId] ?: 0L, count)
}

/** Splits "Kabir, Meera and Sana" into clean, capitalised names. */
private fun parseNames(input: String): List<String> =
    input.split(Regex(",|;|\\n|\\s+and\\s+|\\s*&\\s*"))
        .map { it.trim().replace(Regex("\\s+"), " ").capWords() }
        .filter { it.isNotEmpty() }
        .map { it.take(40) }
        .distinctBy { it.lowercase() }

/** One person (the canvas): face, name, UPI ID under it (or "No UPI ID yet" with Ask for UPI). */
@Composable
private fun MemberOverview(member: MemberEntity, name: String, stats: MemberStats, onClick: () -> Unit, onAskUpi: () -> Unit) {
    val hasUpi = member.upi.isNotBlank()
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = str(R.string.manage_x, name), onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clearAndSetSemantics { }) {
            PersonAvatar(member.name, member.colorIndex, member.isMe, size = 40.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (hasUpi) member.upi else str(R.string.no_upi_id_yet),
                style = T.small.copy(color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (!hasUpi && !member.isMe) {
            TonalButton(str(R.string.ask_for_upi), onAskUpi, compact = true, spoken = str(R.string.ask_for_upi) + ", " + name)
        } else {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { Icon(Ic.Dots, null, tint = C.Muted, modifier = Modifier.size(18.dp)) }
        }
    }
}

@Composable
private fun MemberBalance(net: Long, modifier: Modifier, align: Alignment.Horizontal) {
    val color = when { net > 0 -> C.MoneyIn; net < 0 -> C.EmberText; else -> C.Muted }
    Column(modifier, horizontalAlignment = align) {
        Text(str(when { net > 0 -> R.string.gets_back; net < 0 -> R.string.owes; else -> R.string.settled }), style = T.caption.copy(color = color))
        if (net != 0L) FitMoneyText(kotlin.math.abs(net), T.amountRow.copy(color = color))
    }
}

@Composable
fun MembersScreen(data: AppData, groupId: Long, vm: SplitrOps, actions: Actions) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val group = data.group(groupId)
    if (group == null || group.kind != GroupKind.GROUP) {
        LaunchedEffect(Unit) { actions.back() }
        return
    }
    val members = data.membersOf(groupId)
    val net = data.netBalances(groupId)
    val totalSpend = data.spendOf(groupId)
    var newNames by rememberSaveable { mutableStateOf("") }
    var selectedId by rememberSaveable { mutableLongStateOf(-1L) }
    var confirmRemoveId by rememberSaveable(groupId) { mutableStateOf<Long?>(null) }

    val parsed = parseNames(newNames)
    val existing = data.rawMembersOf(groupId).map { it.name.lowercase() }.toSet()
    val duplicates = parsed.filter { it.lowercase() in existing }
    val toAdd = parsed.filter { it.lowercase() !in existing }

    fun addAll() {
        if (toAdd.isEmpty()) return
        toAdd.forEachIndexed { i, n -> vm.addMember(groupId, n, (members.size + i) % 6) }
        Notices.success(if (toAdd.size == 1) str(R.string.x_added_to_x, toAdd.first(), group.name) else str(R.string.x_people_added_to_x, toAdd.size, group.name))
        newNames = ""
        focusManager.clearFocus()
    }
    val addFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val listScope = rememberCoroutineScope()
    val pickContact = rememberContactPicker { picked ->
        val clean = picked.trim().replace(Regex("\\s+"), " ").capWords()
        newNames = if (newNames.isBlank()) clean else newNames.trimEnd().trimEnd(',') + ", " + clean
    }

    // You first, then by who's most involved
    val ordered = remember(members, net) {
        members.sortedWith(compareByDescending<MemberEntity> { it.isMe }.thenByDescending { kotlin.math.abs(net[it.id] ?: 0L) }.thenBy { it.name.lowercase() })
    }

    Box(Modifier.fillMaxSize().background(C.Porcelain)) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().imePadding().softEdges(listState), state = listState,
            contentPadding = PaddingValues(start = Gutter, end = Gutter, top = Space.xs, bottom = navBarBottom(40.dp)),
        ) {
            item {
                TopBar(stringResource(R.string.members), subtitle = "${group.name}, ${pluralStr(R.plurals.n_people, members.size)}", onLeading = actions::back)
            }
            // Three shortcuts: add someone, invite by QR, share the group file
            item {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp).rise(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    QuickLink(Ic.UsersPlus, str(R.string.add_person), { listScope.launch { listState.animateScrollToItem(4); runCatching { addFocus.requestFocus() } } }, Modifier.weight(1f))
                    QuickLink(Ic.QrIcon, str(R.string.invite_by_qr), { actions.sync(groupId) }, Modifier.weight(1f))
                    QuickLink(Ic.Share, str(R.string.share_link), {
                        Sharing.shareGroupFile(context, group.name, vm.exportGroupJson(data, groupId), members = members.size, expenses = data.expensesOf(groupId).size)
                    }, Modifier.weight(1f))
                }
            }

            // ---- Everyone
            item {
                Row(Modifier.fillMaxWidth().padding(top = Space.lg, bottom = 10.dp), verticalAlignment = Alignment.Bottom) {
                    Text(stringResource(R.string.everyone), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f).semantics { heading() })
                    Text(str(R.string.tap_a_person_for_details), style = T.small.copy(color = C.Muted))
                }
            }
            item {
                ListPanel(ordered, Modifier.rise(120), inset = 72.dp) { m, _ ->
                    MemberOverview(
                        member = m, name = if (m.isMe) str(R.string.x_you, data.fullName(m.id).ifBlank { m.name }.substringBefore(" ")) else data.fullName(m.id).ifBlank { m.name },
                        stats = statsOf(data, groupId, m.id, net),
                        onClick = { selectedId = m.id },
                        onAskUpi = { Sharing.shareText(context, str(R.string.ask_for_upi_text, m.name.substringBefore(" "), group.name), str(R.string.ask_for_upi)) },
                    )
                }
            }
            // ---- Add people
            item {
                Column(
                    Modifier.fillMaxWidth().padding(top = 16.dp).rise(160).softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl))
                        .background(C.Surface).padding(12.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Field(
                            stringResource(R.string.add_people), newNames, { newNames = it }, Modifier.weight(1f).focusRequester(addFocus),
                            placeholder = str(R.string.kabir_meera_sana), capitalization = KeyboardCapitalization.Words,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.size(56.dp).clip(RoundedCornerShape(Radius.field)).background(C.Surface).border(1.dp, C.Line2, RoundedCornerShape(Radius.field))
                                .clickable(role = Role.Button, onClickLabel = str(R.string.pick_from_contacts), onClick = pickContact),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Ic.Users, str(R.string.pick_from_contacts), tint = C.Evergreen, modifier = Modifier.size(20.dp)) }
                    }
                    AnimatedVisibility(parsed.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Column(Modifier.padding(top = 12.dp)) {
                            if (duplicates.isNotEmpty()) {
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.sm)).background(C.Warning).padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Ic.Alert, null, tint = C.WarningText, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        str(R.string.x_x_already_in_this_group, duplicates.joinToString(", "), if (duplicates.size == 1) "is" else "are"),
                                        style = T.small.copy(color = C.WarningText),
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                            PrimaryButton(
                                when (toAdd.size) {
                                    0 -> str(R.string.already_added)
                                    1 -> str(R.string.add_x, toAdd.first())
                                    else -> str(R.string.add_x_people, toAdd.size)
                                },
                                ::addAll, icon = Ic.Plus, enabled = toAdd.isNotEmpty(),
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    stringResource(R.string.they_dont_need_the_app_tap_someone),
                    style = T.small.copy(lineHeight = 17.sp), textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 12.dp, end = 12.dp),
                )
            }
        }
    }

    // ---- One member's sheet
    members.firstOrNull { it.id == selectedId }?.let { m ->
        val st = statsOf(data, groupId, m.id, net)
        val canRemove = data.canRemoveMember(groupId, m.id)
        val fullName = data.fullName(m.id).ifBlank { m.name }
        var name by rememberSaveable(m.id) { mutableStateOf(fullName) }
        var colour by rememberSaveable(m.id) { mutableIntStateOf(m.colorIndex) }
        var upi by rememberSaveable(m.id) { mutableStateOf(m.upi) }
        val upiOk = upi.isBlank() || isValidUpi(upi)
        val changed = !m.isMe && (name.trim().capWords() != fullName || colour != m.colorIndex || upi.trim() != m.upi)
        val clash = name.trim().isNotEmpty() && data.rawMembersOf(groupId).any { it.id != m.id && it.name.equals(name.trim(), ignoreCase = true) }

        // Name, UPI ID and colour wait behind one row (v1.32), so the sheet opens on the person, not a form
        // The face keeps the short name's initials, as everywhere else ("ME", not "MG" only here), until the name is changed
        val faceName = if (name.isBlank() || name.trim() == fullName) m.name else name.trim().substringBefore(" ")
        var editing by rememberSaveable(m.id) { mutableStateOf(false) }
        val sent = data.settlementsOf(groupId).sumOf { s -> when (m.id) { s.fromMember -> s.amount; s.toMember -> -s.amount; else -> 0L } }
        val askUpi = { Sharing.shareText(context, str(R.string.ask_for_upi_text, m.name.substringBefore(" "), group.name), str(R.string.ask_for_upi)) }

        val footer: (@Composable ColumnScope.() -> Unit)? = if (!editing) null else ({
            PrimaryButton(stringResource(R.string.save_changes), {
                if (name.trim().capWords() != fullName) vm.renameMember(m.id, name.trim().capWords())
                if (colour != m.colorIndex) vm.recolorMember(m.id, colour)
                if (upi.trim() != m.upi) vm.setMemberUpi(m.id, upi.trim())
                selectedId = -1L
            }, icon = Ic.Check, enabled = changed && name.isNotBlank() && !clash && upiOk)
        })
        SplitrSheet(
            onDismiss = { selectedId = -1L },
            title = if (m.isMe) str(R.string.you) else fullName,
            hero = {
                if (m.isMe) PersonAvatar(m.name, m.colorIndex, true, size = 76.dp)
                else Avatar(if (editing) faceName else m.name, if (editing) colour else m.colorIndex, size = 76.dp)
                Text(
                    if (m.isMe) str(R.string.you) else fullName, style = T.title.copy(fontSize = 22.sp), textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                )
                Text(
                    when {
                        st.net > 0 -> standing(str(R.string.gets_back_x_in_x, Money.format(st.net), group.name), Money.format(st.net), C.MoneyIn)
                        st.net < 0 -> standing(str(R.string.owes_x_in_x, Money.format(-st.net), group.name), Money.format(-st.net), C.EmberText)
                        else -> androidx.compose.ui.text.AnnotatedString(str(R.string.all_settled_in_x, group.name))
                    },
                    style = T.body.copy(fontSize = 15.sp, color = C.Muted, fontFeatureSettings = "tnum"), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp),
                )
            },
            footer = footer,
        ) {
            if (!editing) {
                val canAsk = !m.isMe && m.upi.isBlank()
                if (st.net != 0L || canAsk) Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (st.net != 0L) PrimaryButton(stringResource(R.string.settle_up), { selectedId = -1L; actions.settle(groupId) }, Modifier.weight(1f))
                    if (canAsk) SecondaryButton(str(R.string.ask_for_upi), askUpi, Modifier.weight(1f))
                }
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(Radius.xl)).background(C.Surface).padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                    maxItemsInEachRow = if (androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) 1 else 3,
                ) {
                    MiniStat(str(R.string.paid_2), Money.format(st.paid), Modifier.weight(1f))
                    MiniStat(str(R.string.share), Money.format(st.share), Modifier.weight(1f))
                    // Payments already made, which is what turns paid and share into the balance
                    if (sent != 0L) MiniStat(str(if (sent > 0) R.string.paid_back else R.string.got_back), Money.format(kotlin.math.abs(sent)), Modifier.weight(1f))
                    else MiniStat(str(R.string.expenses), "${st.expenses}", Modifier.weight(1f))
                }
                Column(Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(Radius.xl)).background(C.Surface)) {
                    if (m.isMe) MemberLink(Ic.Edit, str(R.string.edit_your_profile), str(R.string.your_name_colour_and_upi_id), { selectedId = -1L; actions.editProfile() })
                    else {
                        MemberLink(Ic.Edit, str(R.string.edit_name_upi_colour), m.upi.ifBlank { str(R.string.no_upi_id_yet) }, { editing = true })
                        InsetDivider(70.dp)
                        MemberLink(
                            Ic.UserMinus, stringResource(R.string.remove_from_group),
                            if (canRemove) str(R.string.theyre_not_in_any_expense_or) else str(R.string.part_of_x_or_a_payment, pluralStr(R.plurals.n_expenses, st.expenses)),
                            if (canRemove) ({ confirmRemoveId = m.id }) else null, danger = true,
                        )
                    }
                }
            } else {
                Field(stringResource(R.string.full_name), name, { name = it }, Modifier.fillMaxWidth().padding(top = 20.dp), placeholder = str(R.string.full_name), capitalization = KeyboardCapitalization.Words)
                if (clash) {
                    Text(stringResource(R.string.someone_in_this_group_already_has), style = T.small.copy(color = C.EmberText), modifier = Modifier.padding(top = 8.dp))
                }

                SheetSection(stringResource(R.string.upi_id))
                UpiInput(upi, { upi = it }, compact = true, forSomeoneElse = true)
                Text(
                    if (m.upi.isBlank()) str(R.string.add_it_so_anyone_who_owes, m.name) else str(R.string.shared_with_the_group_when_you),
                    style = T.small, modifier = Modifier.padding(top = 8.dp),
                )

                SheetSection(stringResource(R.string.colour))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    C.Avatars.indices.forEach { i ->
                        val on = i == colour
                        val spoken = str(R.string.colour_x, i + 1)
                        Box(
                            Modifier.size(46.dp).clip(CircleShape)
                                .border(if (on) 2.dp else 0.dp, if (on) C.Evergreen else C.Porcelain, CircleShape)
                                .selectable(on, role = Role.RadioButton) { colour = i }.clearAndSetSemantics { contentDescription = spoken; selected = on; role = Role.RadioButton; onClick { colour = i; true } }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) { Avatar(faceName, i, size = 38.dp) }
                    }
                }
            }
        }
    }

    confirmRemoveId?.let { id -> data.member(id) }?.let { m ->
        SplitrDialog(
            onDismiss = { confirmRemoveId = null },
            title = str(R.string.remove_x_3, m.name),
            message = str(R.string.x_will_be_taken_out_of, m.name, group.name),
            icon = Ic.UserMinus, tone = DialogTone.Danger,
            confirm = str(R.string.remove),
            onConfirm = {
                vm.removeMember(groupId, m.id)
                confirmRemoveId = null
                selectedId = -1L
                Notices.success(str(R.string.member_x_removed, m.name))
            },
        )
    }
}

@Composable
private fun BalancePill(net: Long) {
    val (bg, fg, text) = when {
        net > 0 -> Triple(C.MoneyInTint, C.MoneyIn, "+" + Money.format(net))
        net < 0 -> Triple(C.EmberTint, C.EmberText, "−" + Money.format(-net))
        else -> Triple(C.Track, C.Graphite, str(R.string.settled))
    }
    Box(Modifier.clip(RoundedCornerShape(Radius.sm)).background(bg).padding(horizontal = 12.dp, vertical = 4.dp)) {
        Text(text, style = AmountStyle.copy(fontSize = 13.5.sp, color = fg), maxLines = 1)
    }
}

/** [text] with its [money] in [color], a step bolder. */
private fun standing(text: String, money: String, color: androidx.compose.ui.graphics.Color) = androidx.compose.ui.text.buildAnnotatedString {
    append(text)
    val at = text.indexOf(money)
    if (at >= 0) addStyle(androidx.compose.ui.text.SpanStyle(color = color, fontWeight = FontWeight.Medium), at, at + money.length)
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) {}) {
        Text(label, style = T.small)
        FitMoneyString(value, T.amountRow.copy(fontSize = 16.sp), Modifier.padding(top = 2.dp))
    }
}

/** A row in the member's sheet: an icon disc, what it does and a line about it. Locked when [onClick] is null. */
@Composable
private fun MemberLink(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, note: String, onClick: (() -> Unit)?, danger: Boolean = false) {
    val on = onClick != null
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics(mergeDescendants = true) {})
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(if (!on) C.Stone else if (danger) C.EmberTint else C.EvergreenTint),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = if (!on) C.Muted else if (danger) C.EmberText else C.Evergreen, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong.copy(color = if (!on) C.Muted else if (danger) C.EmberText else C.Ink))
            Text(note, style = T.meta)
        }
        Spacer(Modifier.width(12.dp))
        Icon(if (on) Ic.ChevronRight else Ic.Lock, null, tint = C.Muted, modifier = Modifier.size(16.dp))
    }
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun MembersPreview() = SplitrTheme {
    MembersScreen(PreviewData.data, PreviewData.GROUP_ID, PreviewOps, previewActions())
}
