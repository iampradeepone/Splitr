package app.splitr.ui.screens

import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.EmptyState
import app.splitr.ui.components.StarterChips
import app.splitr.ui.components.Starter
import app.splitr.ui.components.categoryStarter
import app.splitr.ui.components.ArtReceipts
import app.splitr.ui.components.ArtGroups
import app.splitr.ui.components.ArtSquare
import app.splitr.ui.components.ArtHidden
import app.splitr.ui.components.ArtChart
import app.splitr.ui.components.ArtSearch
import app.splitr.ui.components.ArtTimeline
import app.splitr.ui.components.PersonAvatar
import androidx.compose.foundation.layout.ColumnScope
import app.splitr.ui.components.MoneyFlowStrip
import app.splitr.ui.components.fadingHorizontalScroll
import app.splitr.ui.theme.Radius

import app.splitr.ui.components.Dur

import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.CleanHeader
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.softShadow
import app.splitr.ui.components.entrance
import app.splitr.ui.components.wave
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.State
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import app.splitr.str
import app.splitr.pluralStr
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.ui.theme.Space
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.AppData
import app.splitr.data.MemberEntity
import app.splitr.data.Money
import app.splitr.data.Profile
import app.splitr.data.SettlementEntity
import app.splitr.data.Transfer
import app.splitr.data.friendlyDay
import app.splitr.data.initialsOf
import app.splitr.data.plural
import app.splitr.ui.Actions
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.components.FitMoneyText
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.EmptyNote
import app.splitr.ui.components.Field
import app.splitr.ui.components.FitText
import app.splitr.ui.components.Ic
import app.splitr.ui.components.Notices
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.QrCode
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.SelectChip
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.TonalButton
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.UpiInput
import app.splitr.ui.components.isValidUpi
import app.splitr.ui.components.pressable
import app.splitr.ui.components.rememberLoop
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Serif
import app.splitr.ui.theme.T
import app.splitr.ui.theme.avatarColors
import app.splitr.util.Sharing
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val settleTimeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH)

private val TransferSaver = listSaver<Transfer?, Long>(
    save = { tr -> if (tr == null) emptyList() else listOf(tr.from, tr.to, tr.amount) },
    restore = { list -> if (list.size == 3) Transfer(list[0], list[1], list[2]) else null },
)

private val AfterPaySaver = listSaver<Pair<Transfer, Boolean>?, Long>(
    save = { pair -> if (pair == null) emptyList() else listOf(pair.first.from, pair.first.to, pair.first.amount, if (pair.second) 1L else 0L) },
    restore = { list -> if (list.size == 4) Transfer(list[0], list[1], list[2]) to (list[3] == 1L) else null },
)

@Composable
fun SettleUpScreen(
    data: AppData,
    profile: Profile,
    groupId: Long,
    actions: Actions,
    /** Records a payment and how it was made: "upi", "cash", "other" or "". */
    onRecord: (Transfer, String) -> Unit,
    onDeleteSettlement: (SettlementEntity) -> Unit = {},
    onSaveUpi: (memberId: Long, upi: String) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val group = data.group(groupId)
    if (group == null) {
        LaunchedEffect(Unit) { actions.back() }
        return
    }

    val members = data.membersOf(groupId).sortedByDescending { it.isMe }
    val raw = data.rawDebts(groupId)
    val simple = data.simplifiedDebts(groupId)
    val recorded = data.settlementsOf(groupId)
    val net = data.netBalances(groupId)
    val me = data.me(groupId)

    // Default preference is Simplified
    var simplifyOn by rememberSaveable { mutableStateOf(true) }
    var showGraphSheet by rememberSaveable { mutableStateOf(false) }

    // Dialog & Sheet States
    var qrForTransfer by rememberSaveable(stateSaver = TransferSaver) { mutableStateOf<Transfer?>(null) }
    var confirmDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    // The tapped payment, open in its sheet: record it, pay it, remind or show a QR
    var focusTransfer by rememberSaveable(stateSaver = TransferSaver) { mutableStateOf<Transfer?>(null) }

    // UPI Launcher
    var paying by rememberSaveable(stateSaver = TransferSaver) { mutableStateOf<Transfer?>(null) }
    var afterPay by rememberSaveable(stateSaver = AfterPaySaver) { mutableStateOf<Pair<Transfer, Boolean>?>(null) }
    var addingUpiForId by rememberSaveable { mutableStateOf<Long?>(null) }
    // A UPI payment the bank hasn't confirmed (true) or that failed (false)
    var upiOutcome by rememberSaveable(stateSaver = AfterPaySaver) { mutableStateOf<Pair<Transfer, Boolean>?>(null) }
    var viaUpi by rememberSaveable { mutableStateOf(false) }
    var upiRef by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { app.splitr.ui.components.Chime.prepare(context) }
    // Set once record exists below; lets the UPI result record without reordering this screen
    val recordNow = remember { arrayOf<(Transfer, String) -> Unit>({ _, _ -> }) }

    val upiLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val t = paying ?: return@rememberLauncherForActivityResult
        paying = null
        // Confirmed: record it straight away and show the status screen; pending and failed get
        // their own screens; no answer at all (many apps send none) asks you, as before
        when (val o = app.splitr.util.UpiLinks.outcome(upiResponse(result.data))) {
            app.splitr.util.UpiLinks.Outcome.Success -> { viaUpi = true; upiRef = app.splitr.util.UpiLinks.reference(upiResponse(result.data)); recordNow[0](t, "upi") }
            app.splitr.util.UpiLinks.Outcome.Unknown -> afterPay = t to false
            else -> upiOutcome = t to (o == app.splitr.util.UpiLinks.Outcome.Pending)
        }
    }

    fun payByUpi(t: Transfer) {
        val to = data.member(t.to) ?: return
        val payeeName = data.fullName(to.id).ifBlank { to.name }
        val note = str(R.string.splitr_x, data.titleOf(group))
        val intent = Intent(Intent.ACTION_VIEW, upiPayUri(to.upi, payeeName, t.amount, note))
        if (intent.resolveActivity(context.packageManager) == null) {
            Notices.error(str(R.string.no_upi_app_on_this_phone))
            return
        }
        paying = t
        runCatching {
            upiLauncher.launch(Intent.createChooser(intent, str(R.string.pay_x_with, Money.format(t.amount))))
        }.onFailure {
            paying = null
            Notices.error(str(R.string.couldnt_open_your_upi_app_pay))
        }
    }

    val list = if (simplifyOn) simple else raw
    val myId = me?.id
    val iPay = list.filter { it.from == myId }
    val iGet = list.filter { it.to == myId }
    val others = list.filter { it.from != myId && it.to != myId }
    val myNet = myId?.let { net[it] } ?: 0L
    val settledSoFar = recorded.sumOf { it.amount }
    val toGo = simple.sumOf { it.amount }

    // Every recorded payment goes through here, so each one gets its paid moment
    // The receipt after a payment, saved so a theme switch or rotation doesn't close it
    var paidMoment by rememberSaveable(stateSaver = TransferSaver) { mutableStateOf<Transfer?>(null) }
    var paidMethod by rememberSaveable { mutableStateOf("") }
    val record: (Transfer, String) -> Unit = { t, method -> onRecord(t, method); paidMethod = method; paidMoment = t }
    recordNow[0] = record

    // Filter tabs for payments: 0 = All, 1 = You Pay, 2 = You Receive, 3 = Others
    var filterTab by rememberSaveable { mutableIntStateOf(0) }
    // A tab whose list emptied (payment recorded, simplify toggled) falls back to All rather than showing nothing
    val tabAvailable = when (filterTab) { 1 -> iPay.isNotEmpty(); 2 -> iGet.isNotEmpty(); 3 -> others.isNotEmpty(); else -> true }
    LaunchedEffect(tabAvailable) { if (!tabAvailable) filterTab = 0 }
    val displayedPayments = if (!tabAvailable) list else when (filterTab) {
        1 -> iPay
        2 -> iGet
        3 -> others
        else -> list
    }

    fun shareSettlementSummary() {
        val sb = StringBuilder()
        sb.append(str(R.string.settlement_plan_x_n_n, data.titleOf(group)))
        if (simple.isEmpty()) {
            sb.append(str(R.string.everyone_in_the_group_is_completely))
        } else {
            sb.append(str(R.string.x_payments_settle_the_entire_group, simple.size))
            simple.forEach { t ->
                val fromName = data.displayName(t.from)
                val toMember = data.member(t.to)
                val toName = data.displayName(t.to)
                val upiText = if (toMember != null && isValidUpi(toMember.upi)) str(R.string.upi_x, toMember.upi) else ""
                sb.append(str(R.string.x_pays_x_xx_n, fromName, toName, Money.format(t.amount), upiText))
            }
        }
        sb.append(str(R.string.ntracked_and_simplified_with_splitr))
        Sharing.shareText(context, sb.toString(), str(R.string.share_settlement_plan))
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Porcelain),
    ) {
        val heroPart: @Composable ColumnScope.() -> Unit = {
            SettleHero(
                data = data, groupTitle = data.titleOf(group), myId = myId, myNet = myNet,
                anyDebts = raw.isNotEmpty(), noExpenses = data.expensesOf(groupId).isEmpty(), paymentsToSettle = simple.size,
                settledSoFar = settledSoFar, toGo = toGo, made = data.settlementsOf(groupId).size, left = list.size, transfers = simple,
                modifier = Modifier,
                onBack = actions::back, onShare = { shareSettlementSummary() },
            )

        }
        val paymentsPart: @Composable ColumnScope.() -> Unit = {
            if (raw.isEmpty()) {
                val noExpenses = data.expensesOf(groupId).isEmpty()
                // Receipts to start from, or the two of you all square (v1.30, board 20)
                val other = data.friendOf(groupId)?.takeIf { data.isDirect(groupId) }
                EmptyState(
                    if (noExpenses) str(R.string.nothing_to_settle_yet) else str(R.string.all_balances_settled_2),
                    if (noExpenses) str(R.string.add_an_expense_and_splitr_will)
                    else if (data.isDirect(groupId)) str(R.string.you_and_x_are_completely_settled, data.titleOf(group))
                    else str(R.string.all_balances_in_x_are_settled, group.name),
                    Modifier.padding(top = 24.dp),
                    starters = if (noExpenses) listOf(Starter(str(R.string.add_expense), Ic.Plus, C.EvergreenTint, C.Forest) { actions.addExpense(groupId) }) else emptyList(),
                ) { if (noExpenses) ArtReceipts() else ArtSquare(meFace(data), other?.let { it.name to it.colorIndex }) }
            } else {
                OpenPayments(
                    data, groupId, actions, net, members, list, myId, simplifyOn,
                    onToggle = { simplifyOn = !simplifyOn },
                    onOpen = { focusTransfer = it },
                    onAddUpi = { addingUpiForId = it.id },
                    onExplain = { showGraphSheet = true },
                    canPayUpi = { t -> t.from == myId && data.member(t.to)?.let { isValidUpi(it.upi) } == true },
                    onPayUpi = { payByUpi(it) },
                )
                // The payment just recorded, with Undo, for a few minutes after (the canvas)
                val latest = recorded.maxByOrNull { it.createdAt }
                if (latest != null && System.currentTimeMillis() - latest.createdAt < 10 * 60_000L) {
                    JustRecordedBar(data, latest, myId, Modifier.padding(top = 14.dp)) { onDeleteSettlement(latest) }
                }
            }

        }
        val recordedPart: @Composable ColumnScope.() -> Unit = {
            // ------------------------------------------------ Recorded Payments Timeline
            if (recorded.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RuleHeading(stringResource(R.string.recorded_payments), Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    MoneyText(settledSoFar, T.meta.copy(fontWeight = FontWeight.SemiBold, color = C.MoneyIn))
                }

                RecordedTimeline(data, recorded, myId) { confirmDeleteId = it.id }
            }

        }
        if (app.splitr.ui.theme.ScreenState.expanded) {
            // Tablets and unfolded foldables: where things stand on the left, the payments on the right
            Row(Modifier.weight(1f).statusBarsPadding().navigationBarsPadding(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1f).softVerticalScroll().padding(start = 20.dp, bottom = 16.dp)) {
                    heroPart()
                    recordedPart()
                    Spacer(Modifier.height(24.dp))
                }
                Column(Modifier.weight(1f).softVerticalScroll().padding(end = 20.dp, top = 72.dp, bottom = 16.dp)) {
                    paymentsPart()
                    Spacer(Modifier.height(24.dp))
                }
            }
        } else Column(
            Modifier
                .weight(1f)
                .statusBarsPadding()
                // The button below has its own room above the gesture bar; both left a gap between them
                .then(if (iGet.isEmpty()) Modifier.navigationBarsPadding() else Modifier)
                .softVerticalScroll()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        ) {
            heroPart()
            paymentsPart()
            recordedPart()
            Spacer(Modifier.height(24.dp))
        }
        // Everyone who owes you, reminded in one go: the page's main button, teal like every other (v1.30)
        if (iGet.isNotEmpty()) Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 16.dp, top = 8.dp)) {
            PrimaryButton(
                if (iGet.size == 1) str(R.string.remind_x, data.displayName(iGet[0].from)) else str(R.string.remind_everyone_who_owes_you),
                onClick = {
                    if (iGet.size == 1) iGet[0].let { t -> actions.remind(groupId, t.from, t.to, t.amount) }
                    else Sharing.shareText(context, Sharing.remindAllText(data, groupId, iGet, profile), str(R.string.remind_group))
                },
                icon = Ic.Bell,
            )
        }
    }

    // ------------------------------------------------ Bottom Sheets & Dialogs

    focusTransfer?.let { t ->
        val receiver = data.member(t.to)
        val hasUpi = receiver != null && isValidUpi(receiver.upi)
        PaymentSheet(
            data = data, t = t, meId = myId,
            onDismiss = { focusTransfer = null },
            onRecord = { amount, method -> focusTransfer = null; record(t.copy(amount = amount), method) },
            onRemind = { actions.remind(groupId, t.from, t.to, t.amount) },
            onPayUpi = if (t.from == myId && hasUpi) ({ amount -> focusTransfer = null; payByUpi(t.copy(amount = amount)) }) else null,
            onShowQr = if (t.from != myId && hasUpi) ({ focusTransfer = null; qrForTransfer = t }) else null,
            onAddUpi = if (t.from == myId && receiver != null && !hasUpi) ({ focusTransfer = null; addingUpiForId = receiver.id }) else null,
        )
    }

    // How fewest payments works (canvas A): the two counts, each balance, then the payments
    if (showGraphSheet) {
        SplitrSheet(
            onDismiss = { showGraphSheet = false },
            title = str(R.string.how_fewest_payments_works),
            subtitle = data.titleOf(group),
            icon = Ic.Sparkle,
            footer = {
                PrimaryButton(stringResource(R.string.done), onClick = { showGraphSheet = false })
            },
        ) {
            FewestSheetBody(data, members, raw, simple, net)
        }
    }

    // The paid moment, after any payment is recorded
    paidMoment?.let { t ->
        PaymentDone(
            amount = t.amount,
            groupSettled = simple.isEmpty(),
            settledForMe = (t.from == myId || t.to == myId) && myId != null && (net[myId] ?: 0L) == 0L,
            line = when {
                t.from == myId -> str(R.string.you_paid_x, data.displayName(t.to))
                t.to == myId -> str(R.string.x_paid_you, data.displayName(t.from))
                else -> str(R.string.x_paid_x, data.displayName(t.from), data.displayName(t.to))
            },
            groupTitle = data.titleOf(group), direct = data.isDirect(groupId),
            processingFirst = viaUpi,
            paidWith = if (viaUpi) data.member(t.to)?.upi?.takeIf { isValidUpi(it) }?.let { str(R.string.upi_x_id, it) } ?: str(R.string.upi)
            else when (paidMethod) { "upi" -> str(R.string.method_upi); "cash" -> str(R.string.method_cash); else -> null },
            paymentsLeft = simple.size, mineLeft = simple.any { it.from == myId || it.to == myId },
            reference = if (viaUpi) upiRef else null,
            onShare = {
                Sharing.shareText(
                    context,
                    str(R.string.receipt_text, data.displayName(t.from), Money.format(t.amount), data.nameInSentence(t.to), data.titleOf(group)) +
                        (if (viaUpi && upiRef != null) "\n" + str(R.string.reference_x, upiRef) else ""),
                    str(R.string.share_receipt),
                )
            },
        ) { paidMoment = null; viaUpi = false; upiRef = null }
    }

    upiOutcome?.let { (t, pending) ->
        PaymentOutcome(
            pending = pending,
            amount = t.amount,
            // Not paid yet (pending or failed): who it's for, not "You paid"
            line = str(R.string.payment_to_x, data.nameInSentence(t.to)),
            groupTitle = data.titleOf(group),
            primary = if (pending) str(R.string.record_it_now) else str(R.string.try_again),
            onPrimary = { upiOutcome = null; if (pending) record(t, "upi") else payByUpi(t) },
            secondary = if (pending) str(R.string.not_yet) else str(R.string.close),
            onSecondary = { upiOutcome = null },
        )
    }

    // Payee QR Code Sheet
    qrForTransfer?.let { t ->
        PayeeQrSheet(
            data = data,
            transfer = t,
            groupTitle = data.titleOf(group),
            onDismiss = { qrForTransfer = null },
            onMarkPaid = {
                record(t, "upi")
                qrForTransfer = null
            },
        )
    }

    // After-UPI confirmation check
    afterPay?.let { (t, ok) ->
        SplitrDialog(
            onDismiss = { afterPay = null },
            title = if (ok) str(R.string.payment_sent) else str(R.string.did_the_payment_go_through),
            message = if (ok) str(R.string.upi_app_confirmed_x_to_x, Money.format(t.amount), data.nameInSentence(t.to))
            else str(R.string.if_you_completed_paying_x_x, data.nameInSentence(t.to), Money.format(t.amount)),
            icon = Ic.Settle,
            confirm = str(R.string.record_payment),
            onConfirm = { record(t, "upi"); afterPay = null },
            dismiss = str(R.string.not_yet),
        )
    }

    // Add UPI Dialog
    addingUpiForId?.let(data::member)?.takeIf { it.groupId == groupId }?.let { m ->
        var upi by rememberSaveable(m.id) { mutableStateOf(m.upi) }
        SplitrDialog(
            onDismiss = { addingUpiForId = null },
            title = str(R.string.xs_upi_id, m.name),
            message = str(R.string.save_this_persons_upi_id_e),
            icon = Ic.Wallet,
            confirm = str(R.string.save),
            confirmEnabled = isValidUpi(upi),
            onConfirm = { onSaveUpi(m.id, upi.trim()); addingUpiForId = null },
        ) {
            UpiInput(upi, { upi = it }, Modifier.padding(top = 12.dp), autoFocus = true, compact = true, forSomeoneElse = true)
        }
    }

    // Delete Recorded Payment Dialog
    confirmDeleteId?.let { id -> data.settlements.firstOrNull { it.id == id } }?.let { s ->
        SplitrDialog(
            onDismiss = { confirmDeleteId = null },
            title = str(R.string.delete_payment),
            message = str(R.string.remove_the_x_settlement_from_x, Money.format(s.amount), data.nameInSentence(s.fromMember), data.nameInSentence(s.toMember)),
            icon = Ic.Trash,
            tone = DialogTone.Danger,
            confirm = str(R.string.delete),
            onConfirm = { onDeleteSettlement(s); confirmDeleteId = null },
        )
    }
}


/**
 * Settle up's top: the page header, then the one dark card: what's still to come to you (or what
 * you owe) and how many payments settle the group.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettleHero(
    data: AppData,
    groupTitle: String,
    myId: Long?,
    myNet: Long,
    anyDebts: Boolean,
    noExpenses: Boolean,
    paymentsToSettle: Int,
    settledSoFar: Long,
    toGo: Long,
    made: Int,
    /** Payments still to make in the list below: fewest payments, or every debt. */
    left: Int,
    /** The fewest-payments plan: who each side is from or to. */
    transfers: List<Transfer>,
    modifier: Modifier,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        CleanHeader(stringResource(R.string.settle_up), onBack = onBack, subtitle = groupTitle, statusBar = false) {
            if (anyDebts) CircleIconButton(Ic.Share, str(R.string.share_settlement_plan), onShare)
        }
        // Both directions side by side on one white card, progress along its foot (v1.30 canvas, option B)
        val shape = RoundedCornerShape(Radius.card)
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().clip(shape).background(C.Surface)) {
            if (anyDebts && myId != null && myNet != 0L) {
                val inNames = transfers.filter { it.to == myId }.map { data.displayName(it.from) }
                val outNames = transfers.filter { it.from == myId }.map { data.displayName(it.to) }
                Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                    SettleSide(
                        str(R.string.coming_to_you), maxOf(myNet, 0L), C.MoneyIn,
                        if (myNet > 0 && inNames.isNotEmpty()) str(R.string.from_x, nameList(inNames)) else str(R.string.nothing_due),
                        Modifier.weight(1f),
                    )
                    Box(Modifier.width(1.dp).fillMaxHeight().background(C.Line))
                    SettleSide(
                        str(R.string.you_pay_side), maxOf(-myNet, 0L), C.Ember,
                        if (myNet < 0 && outNames.isNotEmpty()) str(R.string.to_x, nameList(outNames)) else str(R.string.nothing_due),
                        Modifier.weight(1f),
                    )
                }
            } else {
                // Not in the group, square yourself, or everyone settled: one side, the group's figure
                val label = when {
                    !anyDebts -> str(R.string.all_balances_settled)
                    myId == null -> str(R.string.group_balances)
                    else -> str(R.string.youre_square_others_still_owe)
                }
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(label, style = T.meta.copy(color = C.Muted, fontWeight = FontWeight.Medium))
                    FitMoneyString(
                        if (anyDebts) Money.format(toGo) else str(R.string.all_square_2),
                        T.display.copy(fontSize = 26.sp, color = if (anyDebts) C.Ink else C.MoneyIn, fontWeight = FontWeight.Normal),
                        Modifier.padding(top = 4.dp),
                    )
                    if (!anyDebts) Text(
                        if (noExpenses) str(R.string.no_expenses_have_been_recorded_in) else str(R.string.everyone_in_x_is_completely_settled, groupTitle),
                        style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            if (anyDebts) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PaymentsProgress(made, left, C.Evergreen, C.Track, Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    Text(str(R.string.x_of_y_payments_made, made, made + left), style = T.small.copy(color = C.Muted))
                }
            }
        }
    }
}

/** One side of the Settle up card: "Coming to you ₹10,840 From Priya and Rhea". A zero reads muted. */
@Composable
private fun SettleSide(label: String, amount: Long, tone: Color, sub: String, modifier: Modifier) {
    Column(modifier.padding(16.dp)) {
        Text(label, style = T.meta.copy(color = C.Muted, fontWeight = FontWeight.Medium))
        FitMoneyString(
            Money.format(amount), T.display.copy(fontSize = 24.sp, color = if (amount > 0) tone else C.Muted, fontWeight = FontWeight.Normal),
            Modifier.padding(top = 4.dp),
        )
        Text(sub, style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 2.dp))
    }
}

/** "Priya", "Priya and Rhea", "Priya, Rhea and 2 more". */
private fun nameList(names: List<String>): String = when (names.size) {
    0 -> ""
    1 -> names[0]
    2 -> str(R.string.names_two, names[0], names[1])
    else -> str(R.string.names_more, names[0], names[1], names.size - 2)
}

/**
 * One payment as a compact row: the two faces, who pays whom with the amount under it, and the
 * one thing to do on the right (a bell to remind, then Received, Pay or Mark paid). Tapping the
 * row opens it with every action. Three debts now fit on one screen instead of filling it.
 */
@Composable
private fun PaymentRow(data: AppData, t: Transfer, myId: Long?, payUpi: Boolean, onClick: () -> Unit, onOpen: () -> Unit, onRemind: () -> Unit) {
    val to = if (t.to == myId) str(R.string.you_lower) else data.displayName(t.to)
    // "You pay Harish", not "You pays Harish"
    val line = if (t.from == myId) str(R.string.you_pay_name, to) else str(R.string.x_pays_x, data.displayName(t.from), to)
    val color = when { t.to == myId -> C.MoneyIn; t.from == myId -> C.EmberText; else -> C.Ink }
    val large = LocalDensity.current.fontScale > 1.3f
    val payer = data.member(t.from)
    Column(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = str(R.string.open_payment), onClick = onOpen)
            .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PersonAvatar(payer?.name ?: "?", payer?.colorIndex ?: 0, t.from == myId, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(line, style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                FitMoneyText(t.amount, T.amountSmall.copy(fontSize = 16.sp, color = color))
                // Your own payments get the little pay / request strip
                if (t.from == myId || t.to == myId) Row(verticalAlignment = Alignment.CenterVertically) {
                    MoneyFlowStrip(inbound = t.to == myId, modifier = Modifier.padding(top = 4.dp), width = 96.dp)
                    // Reminding is a quiet link under the amount (v1.30), so each row has one button
                    if (t.to == myId) Text(
                        str(R.string.remind), style = T.labelSmall.copy(color = C.Evergreen),
                        modifier = Modifier.padding(start = 6.dp).clip(RoundedCornerShape(Radius.xs))
                            .clickable(role = Role.Button, onClickLabel = str(R.string.remind_x, data.displayName(t.from)), onClick = onRemind)
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                    )
                }
            }
            if (!large) {
                Spacer(Modifier.width(8.dp))
                PaymentActions(data, t, myId, payUpi, onClick, onRemind)
            }
        }
        if (large) Row(Modifier.padding(top = 12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.End) { PaymentActions(data, t, myId, payUpi, onClick, onRemind) }
    }
}

/** Payer and payee as two overlapping faces, the payer in front. */
@Composable
private fun PairFaces(data: AppData, t: Transfer, myId: Long?) {
    val payer = data.member(t.from)
    val payee = data.member(t.to)
    Box(Modifier.width(60.dp).height(40.dp).clearAndSetSemantics { }) {
        Box(Modifier.offset(x = 22.dp, y = 4.dp)) { PersonAvatar(payee?.name ?: "?", payee?.colorIndex ?: 1, t.to == myId, size = 34.dp, ring = C.Surface) }
        PersonAvatar(payer?.name ?: "?", payer?.colorIndex ?: 0, t.from == myId, size = 38.dp, ring = C.Surface)
    }
}

/**
 * The row's one action, the same light green button whatever it is (v1.30): Received or Mark paid
 * with a tick, Pay or Pay by UPI without. Reminding moved to a link under the amount.
 */
@Composable
private fun PaymentActions(data: AppData, t: Transfer, myId: Long?, payUpi: Boolean, onClick: () -> Unit, onRemind: () -> Unit) {
    val shape = RoundedCornerShape(Radius.sm)
    val record = t.from != myId
    val label = when {
        t.from == myId -> if (payUpi) str(R.string.pay_by_upi) else str(R.string.pay)
        t.to == myId -> str(R.string.received)
        else -> str(R.string.mark_paid)
    }
    // Says whose payment it is: "Mark paid, Meher pays Rohan"
    val spoken = label + ", " + when {
        t.from == myId -> str(R.string.you_pay_name, data.displayName(t.to))
        t.to == myId -> str(R.string.x_pays_you_name, data.displayName(t.from))
        else -> str(R.string.x_pays_x, data.displayName(t.from), data.displayName(t.to))
    }
    Row(
        Modifier.heightIn(min = 44.dp).clip(shape).background(C.EvergreenTint)
            .pressable(onClick = onClick).padding(start = if (record) 10.dp else 12.dp, end = 12.dp, top = Space.xs, bottom = Space.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (record) {
            Icon(Ic.Check, null, tint = C.Forest, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(
            label,
            style = T.label.copy(color = C.Forest, fontWeight = FontWeight.SemiBold), maxLines = 1,
            modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
        )
    }
}

/** "1 of 4 done · ₹13,220 left" with a segment per payment, on honey. */

/** "Rhea paid you ₹3,680, today 8:55 am" on mint, with Undo. */
@Composable
private fun JustRecordedBar(data: AppData, s: SettlementEntity, myId: Long?, modifier: Modifier = Modifier, onUndo: () -> Unit) {
    val time = remember(s.createdAt) { java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(s.createdAt)) }
    val who = when {
        s.toMember == myId -> str(R.string.x_paid_you_x, data.displayName(s.fromMember), Money.format(s.amount))
        s.fromMember == myId -> str(R.string.you_paid_x_x, data.displayName(s.toMember), Money.format(s.amount))
        else -> str(R.string.x_paid_x_x, data.displayName(s.fromMember), data.displayName(s.toMember), Money.format(s.amount))
    }
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(C.MoneyInTint).padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Check, null, tint = C.MoneyIn, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Text(str(R.string.x_today_x, who, time), style = T.meta.copy(color = C.MoneyIn), modifier = Modifier.weight(1f))
        TextButton(onClick = onUndo) { Text(str(R.string.undo), style = T.label.copy(color = C.MoneyIn, fontWeight = FontWeight.SemiBold)) }
    }
}

@Composable
private fun RemindEveryoneCard(data: AppData, owing: List<Transfer>, modifier: Modifier, onRemind: () -> Unit) {
    val names = owing.map { data.displayName(it.from) }
    val total = owing.sumOf { it.amount }
    val who = when (names.size) {
        1 -> str(R.string.x_owes_you_x, names[0], Money.format(total))
        2 -> str(R.string.x_and_x_owe_you_x, names[0], names[1], Money.format(total))
        else -> str(R.string.x_and_n_others_owe_you_x, names[0], names.size - 1, Money.format(total))
    }
    Column(
        modifier
            .fillMaxWidth()
            .softShadow(RoundedCornerShape(Radius.xl))
            .clip(RoundedCornerShape(Radius.xl))
            .background(C.Surface)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                owing.take(3).forEach { t ->
                    val m = data.member(t.from)
                    PersonAvatar(m?.name ?: "?", m?.colorIndex ?: 1, m?.isMe == true, size = 32.dp, ring = C.Surface)
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(app.splitr.ui.components.inlineMoney(who), style = T.bodyStrong.copy(fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"), modifier = Modifier.weight(1f))
        }
        Text(stringResource(R.string.remind_everyone_note), style = T.bodySmall.copy(color = C.Muted), modifier = Modifier.padding(top = 12.dp))
        PrimaryButton(
            if (owing.size == 1) str(R.string.remind_x, names[0]) else str(R.string.remind_everyone),
            onRemind, Modifier.padding(top = 16.dp), icon = Ic.Bell,
        )
    }
}

/**
 * One payment, in one step (v1.32): the two faces, who pays whom and the amount once, large; how it
 * was paid; then Record payment. "Change amount" opens the field for a part payment. When you pay
 * and they have a UPI ID, paying by UPI is the main button and recording it comes second.
 */
@Composable
private fun PaymentSheet(
    data: AppData, t: Transfer, meId: Long?, onDismiss: () -> Unit,
    onRecord: (amount: Long, method: String) -> Unit, onRemind: () -> Unit,
    onPayUpi: ((amount: Long) -> Unit)? = null, onShowQr: (() -> Unit)? = null, onAddUpi: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val from = data.member(t.from)
    val to = data.member(t.to)
    val mine = t.from == meId
    val full = t.amount
    fun plain(paise: Long) = String.format(Locale.US, "%.2f", paise / 100.0).removeSuffix(".00")
    var editing by rememberSaveable { mutableStateOf(false) }
    var amountInput by rememberSaveable { mutableStateOf(plain(full)) }
    // How it was paid (v1.26): shown on the payment in Activity and in the month's story
    var method by rememberSaveable { mutableStateOf("upi") }
    val amount = if (editing) Money.parse(amountInput) ?: 0L else full
    val valid = amount in 1..full
    val recordLabel = if (editing && valid) str(R.string.record_x, Money.format(amount)) else str(R.string.record_payment)
    fun recordIt() {
        if (!valid) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onRecord(amount, method)
    }

    SplitrSheet(
        onDismiss = onDismiss,
        title = data.paysLine(t.from, t.to),
        hero = {
            Row(Modifier.clearAndSetSemantics { }, verticalAlignment = Alignment.CenterVertically) {
                PersonAvatar(from?.name ?: "?", from?.colorIndex ?: 0, from?.isMe == true, size = 60.dp)
                Icon(Ic.ArrowRight, null, tint = C.Muted, modifier = Modifier.padding(horizontal = 14.dp).size(20.dp))
                PersonAvatar(to?.name ?: "?", to?.colorIndex ?: 1, to?.isMe == true, size = 60.dp)
            }
            Text(
                data.paysLine(t.from, t.to), style = T.heading.copy(fontWeight = FontWeight.Medium), textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 14.dp).semantics { heading() },
            )
            if (!editing) {
                FitMoneyText(
                    full,
                    T.display.copy(
                        fontSize = 46.sp, letterSpacing = (-1.6).sp, fontWeight = FontWeight.Normal,
                        color = when { t.to == meId -> C.MoneyIn; mine -> C.EmberText; else -> C.Ink },
                    ),
                )
                TextButton(onClick = { editing = true }) {
                    Icon(Ic.Edit, null, tint = C.Evergreen, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(str(R.string.change_amount_short), style = T.labelLarge.copy(color = C.Evergreen))
                }
            }
        },
        footer = {
            if (onPayUpi != null) {
                PrimaryButton(str(R.string.pay_by_upi), { if (valid) onPayUpi(amount) }, enabled = valid)
                SecondaryButton(recordLabel, ::recordIt, Modifier.padding(top = 10.dp).fillMaxWidth(), icon = Ic.Check)
            } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(recordLabel, ::recordIt, Modifier.weight(1f), icon = Ic.Check, enabled = valid)
                // Only when someone else pays: you can't scan a code on your own screen
                if (onShowQr != null) Box(
                    Modifier.size(56.dp).clip(RoundedCornerShape(Radius.field)).background(C.Surface).border(1.dp, C.Line2, RoundedCornerShape(Radius.field))
                        .clickable(role = Role.Button, onClickLabel = str(R.string.show_upi_qr_code), onClick = onShowQr),
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.QrIcon, str(R.string.show_qr_code), tint = C.Ink, modifier = Modifier.size(20.dp)) }
            }
            if (!mine) TextButton(onClick = onRemind, modifier = Modifier.padding(top = 4.dp).align(Alignment.CenterHorizontally)) {
                Text(str(R.string.remind_x_instead, data.displayName(t.from)), style = T.labelLarge.copy(color = C.Evergreen), textAlign = TextAlign.Center)
            }
        },
    ) {
        if (editing) {
            Field(
                label = stringResource(R.string.amount_2), value = amountInput, onValueChange = { amountInput = it },
                modifier = Modifier.padding(top = 16.dp), placeholder = "0.00", trailingLabel = str(R.string.max_x, Money.format(full)), numeric = true,
            )
            // The disabled button keeps its verb; what's wrong is said here, under the field
            if (amountInput.isNotBlank() && !valid) Text(
                str(R.string.enter_up_to_x, Money.format(full)), style = T.small.copy(color = C.EmberText),
                modifier = Modifier.padding(top = Space.xs, start = Space.xxs),
            )
            // Quick amounts (scroll sideways when large amounts make them wide)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOfNotNull(
                    str(R.string.full_x, Money.format(full)) to full,
                    if (full >= 2) str(R.string.half_x, Money.format(full / 2)) to full / 2 else null,
                ).forEach { (label, value) -> SelectChip(label, amount == value, { amountInput = plain(value) }) }
            }
        }
        // Whoever pays needs the other's UPI ID: tap to copy it, or add it
        val upi = to?.upi?.trim().orEmpty()
        if (t.to != meId && isValidUpi(upi)) Row(
            Modifier.padding(top = 16.dp).fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.lg)).background(C.Surface)
                .clickable(role = Role.Button, onClickLabel = str(R.string.copy_upi_id)) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText(str(R.string.upi_id), upi))
                    Notices.success(str(R.string.copied_x, upi))
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(upi, style = T.meta.copy(color = C.Graphite), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.copy), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
        } else if (onAddUpi != null) TonalButton(
            str(R.string.add_xs_upi_id_for_1, data.nameInSentence(t.to)), onAddUpi, Modifier.padding(top = 16.dp).fillMaxWidth(), icon = Ic.Wallet,
        )
        Text(str(R.string.paid_how), style = T.label.copy(color = C.Muted, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("upi" to str(R.string.method_upi), "cash" to str(R.string.method_cash), "other" to str(R.string.method_other)).forEach { (key, label) ->
                SelectChip(label, method == key, { method = key })
            }
        }
    }
}

/**
 * Payee QR Code Sheet:
 * Renders the recipient's UPI QR code so friends can scan and pay on the spot.
 */
@Composable
private fun PayeeQrSheet(
    data: AppData,
    transfer: Transfer,
    groupTitle: String,
    onDismiss: () -> Unit,
    onMarkPaid: () -> Unit,
) {
    val payee = data.member(transfer.to) ?: return
    val payeeName = data.fullName(payee.id).ifBlank { payee.name }
    val upi = payee.upi.trim()
    val note = str(R.string.splitr_x, groupTitle)
    val uri = upiPayUri(upi, payeeName, transfer.amount, note)

    SplitrSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.scan_to_pay_2),
        subtitle = str(R.string.pay_x_to_x, Money.format(transfer.amount), payeeName),
        icon = Ic.QrIcon,
        footer = {
            PrimaryButton(
                text = str(R.string.mark_paid_x, Money.format(transfer.amount)),
                onClick = onMarkPaid,
                icon = Ic.Check,
            )
        },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(Radius.xl))
                    .background(Color.White)
                    .border(1.dp, C.Line, RoundedCornerShape(Radius.xl))
                    .padding(16.dp),
            ) {
                QrCode(
                    text = uri.toString(),
                    size = 200.dp,
                    description = str(R.string.qr_code_to_pay_x_to, Money.format(transfer.amount), payeeName),
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.scan_with_any_upi_app_gpay),
                style = T.labelLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                str(R.string.upi_id_x, upi),
                style = T.meta,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

/** upi://pay link with payee, amount in rupees and note. */
private fun upiPayUri(upi: String, name: String, paise: Long, note: String): Uri = Uri.parse(app.splitr.util.UpiLinks.link(upi, name, paise, note))

/** UPI apps report back as "Status=SUCCESS&…" (some as a bare "Status" extra). */
private fun upiResponse(data: Intent?): String? = data?.getStringExtra("response") ?: data?.getStringExtra("Status")

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun SettleUpPreview() = SplitrTheme {
    SettleUpScreen(PreviewData.data, PreviewData.profile, PreviewData.GROUP_ID, previewActions(), onRecord = { _, _ -> })
}

/** Payments already recorded, as a timeline; tapping one offers to delete it. */
@Composable
private fun RecordedTimeline(data: AppData, recorded: List<SettlementEntity>, myId: Long?, onDelete: (SettlementEntity) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .rise(180)
            .softShadow(RoundedCornerShape(Radius.xl))
            .clip(RoundedCornerShape(Radius.xl))
            .background(C.Surface)
            .padding(vertical = 8.dp),
    ) {
        recorded.forEachIndexed { idx, s ->
            val title = when {
                s.fromMember == myId -> str(R.string.you_paid_x, data.displayName(s.toMember))
                s.toMember == myId -> str(R.string.x_paid_you, data.displayName(s.fromMember))
                else -> str(R.string.x_paid_x, data.displayName(s.fromMember), data.displayName(s.toMember))
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clickable { onDelete(s) }
                    .padding(start = 20.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(18.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    // The thread only joins two or more payments; alone it was a stub under the dot
                    if (recorded.size > 1) Box(
                        Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .padding(top = if (idx == 0) 24.dp else 0.dp, bottom = if (idx == recorded.lastIndex) 24.dp else 0.dp)
                            .background(C.Line),
                    )
                    // A filled, ticked node: a payment that happened (a hollow ring read as an unticked radio)
                    Box(Modifier.size(18.dp).clip(CircleShape).background(C.MoneyIn), contentAlignment = Alignment.Center) {
                        Icon(Ic.Check, null, tint = C.Surface, modifier = Modifier.size(11.dp))
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                    Text(title, style = T.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${friendlyDay(s.createdAt)}, ${settleTimeFmt.format(Date(s.createdAt))}", style = T.meta, modifier = Modifier.padding(top = 2.dp))
                }
                Spacer(Modifier.width(8.dp))
                FitMoneyText(s.amount, AmountStyle.copy(color = C.MoneyIn))
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(Radius.sm))
                        .clickable(role = Role.Button, onClickLabel = str(R.string.delete_recorded_payment)) { onDelete(s) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Ic.Trash, str(R.string.delete), tint = C.Muted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

/**
 * The fewest-payments explainer (canvas A): "10 debts → 4 payments", then step 1, each person's
 * balance as a bar either side of zero, and step 2, the payments that clear those balances.
 */
@Composable
private fun FewestSheetBody(data: AppData, members: List<MemberEntity>, raw: List<Transfer>, simple: List<Transfer>, net: Map<Long, Long>) {
    val balances = remember(members, net) {
        members.mapNotNull { m -> net[m.id]?.takeIf { it != 0L }?.let { m to it } }.sortedByDescending { it.second }
    }
    val most = balances.maxOfOrNull { kotlin.math.abs(it.second) }?.coerceAtLeast(1L) ?: 1L
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            FewestCount(raw.size, pluralStr(R.plurals.debts_between_people, raw.size), C.Ink, Modifier.weight(1f).fillMaxHeight())
            Icon(Ic.ArrowRight, null, tint = C.Muted, modifier = Modifier.padding(horizontal = 8.dp).size(18.dp))
            FewestCount(simple.size, pluralStr(R.plurals.payments_to_settle_all, simple.size), C.Evergreen, Modifier.weight(1f).fillMaxHeight())
        }
        FewestStep(1, str(R.string.fewest_step_balances))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface).padding(horizontal = 14.dp, vertical = 6.dp)) {
            balances.forEach { (m, n) ->
                val owed = n > 0
                val share = (kotlin.math.abs(n).toFloat() / most).coerceIn(0.04f, 1f)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonAvatar(m.name, m.colorIndex, m.isMe, size = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(data.displayName(m.id), style = T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(64.dp))
                    // The bar: owing grows left of the line, owed grows right of it
                    Row(Modifier.weight(1f).height(10.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                            if (!owed) Box(Modifier.fillMaxWidth(share).fillMaxHeight().clip(RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp)).background(C.EmberText.copy(alpha = 0.85f)))
                        }
                        Box(Modifier.width(2.dp).fillMaxHeight().background(C.Ink.copy(alpha = 0.25f)))
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                            if (owed) Box(Modifier.fillMaxWidth(share).fillMaxHeight().clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp)).background(C.Evergreen))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        (if (owed) "+" else "−") + Money.format(kotlin.math.abs(n)),
                        style = T.label.copy(color = if (owed) C.MoneyIn else C.EmberText, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                        maxLines = 1, textAlign = TextAlign.End, modifier = Modifier.defaultMinSize(minWidth = 72.dp),
                    )
                }
            }
        }
        FewestStep(2, str(R.string.fewest_step_pay))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
            simple.forEachIndexed { i, t ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
                val payer = data.member(t.from)
                val payee = data.member(t.to)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PersonAvatar(payer?.name ?: "?", payer?.colorIndex ?: 0, payer?.isMe == true, size = 28.dp)
                    Icon(Ic.ArrowRight, null, tint = C.Faint, modifier = Modifier.padding(horizontal = 4.dp).size(14.dp))
                    PersonAvatar(payee?.name ?: "?", payee?.colorIndex ?: 1, payee?.isMe == true, size = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(data.paysLine(t.from, t.to), style = T.label.copy(color = C.Ink), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    MoneyText(t.amount, T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold))
                }
            }
        }
        Text(str(R.string.fewest_exact_balance), style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(top = 10.dp))
    }
}

/** One of the two counts at the top of the explainer: a number over what it counts. */
@Composable
private fun FewestCount(n: Int, label: String, tone: Color, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(Radius.card)).background(C.Surface).padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) {}) {
        Text(n.toString(), style = T.display.copy(fontSize = 26.sp, fontWeight = FontWeight.Normal, color = tone))
        Text(label, style = T.caption.copy(color = C.Muted))
    }
}

/** "1  Each person's balance…": a numbered step heading. */
@Composable
private fun FewestStep(n: Int, text: String) {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp).semantics(mergeDescendants = true) { heading() }, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(C.Ink), contentAlignment = Alignment.Center) {
            Text(n.toString(), style = T.caption.copy(color = C.Porcelain, fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = T.label.copy(color = C.Ink, fontWeight = FontWeight.SemiBold))
    }
}

/** What's still open: the UPI nudge, the method toggle, every payment, and the one remind-all card. */
@Composable
private fun OpenPayments(
    data: AppData, groupId: Long, actions: Actions,
    net: Map<Long, Long>, members: List<MemberEntity>, list: List<Transfer>, myId: Long?,
    simplifyOn: Boolean,
    onToggle: () -> Unit, onOpen: (Transfer) -> Unit, onAddUpi: (MemberEntity) -> Unit, onExplain: () -> Unit,
    canPayUpi: (Transfer) -> Boolean, onPayUpi: (Transfer) -> Unit,
) {
    // People who are owed but can't be paid with one tap yet: said once, under the list
    val noUpi = remember(net, members) { app.splitr.data.TripHints.owedWithoutUpi(net, members) }
    // Yours first, then everyone else's, all in one white panel (the canvas)
    val ordered = list.filter { it.from == myId || it.to == myId } + list.filter { it.from != myId && it.to != myId }
    Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            pluralStr(R.plurals.n_payments_clear_every_debt, list.size),
            style = T.label.copy(color = C.Muted), modifier = Modifier.weight(1f).semantics { heading() },
        )
        Row(
            Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClickLabel = str(R.string.switch_payment_method)) { onToggle() }.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (simplifyOn) str(R.string.fewest_payments) else str(R.string.every_debt), style = T.small.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
            Icon(Ic.ChevronDown, null, tint = C.Evergreen, modifier = Modifier.padding(start = 2.dp).size(14.dp))
        }
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
        ordered.forEachIndexed { i, t ->
            if (i > 0) Box(Modifier.padding(start = 70.dp).fillMaxWidth().height(1.dp).background(C.Line))
            PaymentRow(
                data, t, myId, payUpi = canPayUpi(t),
                onClick = { if (t.from == myId && canPayUpi(t)) onPayUpi(t) else onOpen(t) },
                onOpen = { onOpen(t) },
                onRemind = { actions.remind(groupId, t.from, t.to, t.amount) },
            )
        }
    }
    noUpi.filter { m -> ordered.any { it.to == m.id && it.from == myId } }.forEach { m -> UpiMissingNote(m.name) { onAddUpi(m) } }
    Text(stringResource(R.string.tap_a_payment_to_record), style = T.meta, modifier = Modifier.padding(top = 12.dp))
    Text(
        stringResource(R.string.how_smart_settlement_works), style = T.label.copy(color = C.Evergreen),
        modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button) { onExplain() }
            .padding(start = 4.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
    )
}

/** Someone else's payment, compact: both faces, "Hemanth → Harish", the amount; tap to record it. */
@Composable
private fun OtherPaymentRow(data: AppData, t: Transfer, noUpi: MemberEntity?, onClick: () -> Unit, onAddUpi: (MemberEntity) -> Unit) {
    val payer = data.member(t.from)
    val payee = data.member(t.to)
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = str(R.string.open_payment), onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(payer?.name ?: "?", payer?.colorIndex ?: 0, payer?.isMe == true, size = 32.dp)
        Icon(Ic.ArrowRight, null, tint = C.Faint, modifier = Modifier.padding(horizontal = 4.dp).size(14.dp))
        PersonAvatar(payee?.name ?: "?", payee?.colorIndex ?: 1, payee?.isMe == true, size = 32.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(str(R.string.x_to_x, data.displayName(t.from), data.nameInSentence(t.to)), style = T.label.copy(fontWeight = FontWeight.Bold), maxLines = 2)
            if (noUpi != null) {
                Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(str(R.string.no_upi_id_for_x, noUpi.name), style = T.small)
                    Text(
                        str(R.string.add), style = T.small.copy(color = C.Evergreen, fontWeight = FontWeight.Bold),
                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(6.dp)).clickable(role = Role.Button, onClickLabel = str(R.string.add_upi_id)) { onAddUpi(noUpi) }.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        MoneyText(t.amount, T.amountRow)
    }
}

/** "No UPI ID for Harish · Add", under a payment card of yours. */
@Composable
private fun UpiMissingNote(name: String, onAdd: () -> Unit) {
    Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(str(R.string.no_upi_id_for_x, name), style = T.small)
        Text(
            str(R.string.add), style = T.small.copy(color = C.Evergreen, fontWeight = FontWeight.Bold),
            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(6.dp)).clickable(role = Role.Button, onClickLabel = str(R.string.add_upi_id), onClick = onAdd).padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
