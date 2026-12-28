package app.splitr.ui.screens

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.SecondaryButton
import app.splitr.ui.components.SelectChip
import androidx.compose.foundation.layout.heightIn
import app.splitr.ui.theme.Radius

import app.splitr.str
import app.splitr.pluralStr
import app.splitr.ui.theme.Art
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.platform.LocalDensity
import app.splitr.ui.components.FitMoneyString
import app.splitr.ui.theme.Space
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.aspectRatio
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.previewActions
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import app.splitr.ui.components.Dur
import app.splitr.ui.components.softShadow

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.AppData
import app.splitr.data.Money
import app.splitr.data.Profile
import app.splitr.data.capFirst
import app.splitr.data.plural
import app.splitr.ui.components.ArrowSLogo
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.Ic
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.SurfaceCard
import app.splitr.ui.components.ToggleRow
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Serif
import app.splitr.ui.theme.T
import app.splitr.util.Notifications
import app.splitr.util.Report
import app.splitr.util.Sharing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------- Remind

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindScreen(data: AppData, profile: Profile, groupId: Long, from: Long, to: Long, amount: Long, onClose: () -> Unit, onRemindLater: () -> Unit) {
    val context = LocalContext.current
    val group = data.group(groupId)
    val debtor = data.member(from)
    if (group == null || debtor == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    var tone by remember { mutableIntStateOf(0) }
    var addUpi by remember { mutableStateOf(profile.upi.isNotBlank()) }
    var attach by remember { mutableStateOf(true) }
    var later by remember { mutableStateOf(true) }
    val notifyPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (!granted) later = false }
    val first = debtor.name.trim().split(" ").first()
    val since = data.expensesOf(groupId).maxOfOrNull { it.createdAt }?.let { SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(it)) }
    val amt = Money.format(amount)

    val toMe = data.member(to)?.isMe == true
    val creditor = data.member(to)?.name ?: "them"
    val owes = if (toMe) str(R.string.your_share_is_x, amt) else str(R.string.you_owe_x_x, creditor, amt)
    val where = if (data.isDirect(groupId)) str(R.string.our_shared_expenses) else "*${group.name}*"
    val message = when (tone) {
        0 -> str(R.string.hey_x_hope_youre_doing_well, first, where, owes)
        1 -> str(R.string.hi_x_for_x_x_x, first, where, if (toMe) str(R.string.your_pending_balance_is_x, amt) else str(R.string.you_owe_x_x, creditor, amt), pluralStr(R.plurals.n_expenses, data.expensesOf(groupId).size))
        else -> str(R.string.hi_x_x_xfor_x_is, first, amt, if (toMe) "" else "to ${creditor} ", where, if (since != null) " since ${since}" else "")
    }
    val withUpi = toMe && addUpi && profile.upi.isNotBlank()
    val upiLine = if (withUpi) "\n\n" + Sharing.upiBlock(profile.upi, amount) else ""
    val fullText = message + upiLine + str(R.string.n_n_sent_via_splitr)

    var edited by remember(tone, addUpi) { mutableStateOf<String?>(null) }
    val sendText = (edited ?: message) + upiLine + str(R.string.n_n_sent_via_splitr)
    fun send(pkg: String?) {
        if (later) onRemindLater()
        val img = if (attach) Sharing.paymentCard(
            context, if (data.isDirect(groupId)) str(R.string.you_x, data.titleOf(group)) else group.name, first, if (toMe) profile.firstName else creditor, amount,
            upi = if (withUpi) profile.upi else null, payeeName = profile.name,
            fromColor = debtor.colorIndex, toColor = data.member(to)?.colorIndex ?: 0,
        ) else null
        Sharing.sendTo(context, pkg, sendText, img, str(R.string.remind_x, debtor.name))
    }

    Column(Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding()) {
        Column(Modifier.weight(1f).softVerticalScroll().padding(start = 20.dp, end = 20.dp, top = Space.xs, bottom = 16.dp)) {
            TopBar(str(R.string.remind_x, first), onLeading = onClose)
            // Who and how much (the canvas)
            Row(
                Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(16.dp).rise(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(debtor.name, debtor.colorIndex, size = 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (toMe) str(R.string.x_owes_you, first) else str(R.string.x_owes_x, first, creditor), style = T.bodyStrong.copy(fontSize = 14.sp))
                    Text(listOfNotNull(data.titleOf(group), since?.let { str(R.string.since_x_in_sentence, it) }).joinToString(", "), style = T.small.copy(color = C.Muted))
                    app.splitr.ui.components.MoneyFlowStrip(inbound = toMe, modifier = Modifier.padding(top = 6.dp))
                }
                MoneyText(amount, T.amountRow.copy(fontSize = 18.sp, color = C.MoneyIn))
            }

            Text(stringResource(R.string.tone), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(str(R.string.friendly), str(R.string.short_tone), str(R.string.firm)).forEachIndexed { i, label ->
                    SelectChip(label, tone == i, { tone = i })
                }
            }

            Text(stringResource(R.string.message), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
            // The message as it will arrive, in a white bubble on stone; tap to edit
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Stone).padding(16.dp)) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp, 6.dp, 2.dp, 6.dp)).background(C.Surface).padding(horizontal = 14.dp, vertical = 12.dp)) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = edited ?: message, onValueChange = { edited = it },
                        textStyle = T.body.copy(fontSize = 14.sp, lineHeight = 20.sp, color = C.Ink),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(C.Evergreen),
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = str(R.string.message) },
                    )
                    if (withUpi) Row(
                        Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(C.MoneyInTint).padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Ic.QrIcon, null, tint = C.MoneyIn, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(str(R.string.pay_x_to_x, amt, profile.upi), style = T.label.copy(color = C.MoneyIn, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(str(R.string.sent_from_splitr), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 8.dp))
                }
            }
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Ic.Edit, null, tint = C.Muted, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(6.dp))
                Text(str(R.string.you_can_edit_the_message), style = T.small.copy(color = C.Muted))
            }

            // The extras, kept below the message: UPI details, the payment card, a follow-up
            SurfaceCard(Modifier.fillMaxWidth().padding(top = 16.dp), radius = 8.dp, padding = Space.xs) {
                Column(Modifier.padding(horizontal = 12.dp)) {
                    if (toMe && profile.upi.isNotBlank()) {
                        ToggleRow(stringResource(R.string.include_upi_details), str(R.string.adds_your_upi_id_and_a), addUpi, { addUpi = it })
                        InsetDivider(0.dp)
                    } else if (toMe) {
                        Text(stringResource(R.string.tip_add_your_upi_id_in), style = T.meta.copy(lineHeight = 18.sp), modifier = Modifier.padding(vertical = 12.dp))
                        InsetDivider(0.dp)
                    }
                    ToggleRow(stringResource(R.string.attach_payment_card), if (withUpi) str(R.string.includes_a_summary_image_with_your) else str(R.string.includes_a_summary_card_with_the), attach, { attach = it })
                    InsetDivider(0.dp)
                    ToggleRow(stringResource(R.string.follow_up_in_3_days_2), str(R.string.notifies_you_on_this_phone_if), later, { on ->
                        later = on
                        if (on && !Notifications.canPost(context) && Build.VERSION.SDK_INT >= 33) {
                            notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    })
                }
            }
        }
        // Send on WhatsApp first; SMS and Copy beside each other under it (the canvas)
        Column(Modifier.navigationBarsPadding().padding(20.dp)) {
            PrimaryButton(stringResource(R.string.send_on_whatsapp), icon = Ic.SendVia, onClick = { send("com.whatsapp") })
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(stringResource(R.string.send_as_sms), { Sharing.sendSms(context, sendText); if (later) onRemindLater() }, Modifier.weight(1f))
                SecondaryButton(stringResource(R.string.copy_message), { app.splitr.ui.components.copyToClipboard(context, str(R.string.message), sendText) }, Modifier.weight(1f))
            }
        }
    }
}

// ---------------------------------------------------------------- Share report

@Composable
fun ShareReportScreen(data: AppData, groupId: Long, onClose: () -> Unit) {
    val context = LocalContext.current
    if (data.group(groupId) == null) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val r = remember(data, groupId) { Report(data, groupId) }
    var format by remember { mutableIntStateOf(0) }
    // Your UPI QR on the image, to get paid (the canvas "Include" option); needs your UPI ID in this group
    val me = data.me(groupId)
    val myUpi = me?.upi.orEmpty()
    var withQr by remember { mutableStateOf(myUpi.isNotBlank() && data.simplifiedDebts(groupId).any { it.to == me?.id }) }
    val payTo = if (withQr && myUpi.isNotBlank() && me != null) Sharing.PayTo(data.fullName(me.id).ifBlank { me.name }, myUpi) else null
    // Three formats only: a picture for chats, a PDF to print or email, a spreadsheet of every expense
    val formats = listOf(
        Triple(str(R.string.image), str(R.string.for_whatsapp), Ic.Image),
        Triple("PDF", str(R.string.to_print_or_email), Ic.Pdf),
        Triple(str(R.string.spreadsheet), str(R.string.every_expense), Ic.File),
    )

    Column(Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding()) {
        Column(Modifier.weight(1f).softVerticalScroll().padding(start = 20.dp, end = 20.dp, top = Space.xs, bottom = 16.dp)) {
            TopBar(stringResource(R.string.share_report), subtitle = r.name, onLeading = onClose)

            Box(
                // Tall enough for the card, but never taller than ~50% of the screen (landscape, short phones)
                Modifier.fillMaxWidth().padding(top = 16.dp).height(minOf(340.dp, (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.5f).dp))
                    .clip(RoundedCornerShape(8.dp)).background(C.Stone).rise(),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    format,
                    transitionSpec = { (fadeIn(tween(Dur.Long)) + scaleIn(tween(Dur.Long), initialScale = 0.94f)) togetherWith fadeOut(tween(Dur.Short)) },
                    label = "preview",
                ) { f ->
                    when (f) {
                        0 -> ImagePreview(r, payTo)
                        1 -> PdfPreview(r)
                        else -> CsvPreview(r)
                    }
                }
            }

            Text(stringResource(R.string.format), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
            Row(Modifier.fillMaxWidth().rise(80).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                formats.take(3).forEachIndexed { i, (label, sub, icon) ->
                    val on = format == i
                    val shape = RoundedCornerShape(6.dp)
                    Column(
                        Modifier.weight(1f).heightIn(min = 84.dp).clip(shape).background(if (on) C.ChipOn else C.Surface)
                            .then(if (on) Modifier else Modifier.border(1.dp, C.Line2, shape))
                            .selectable(selected = on, role = Role.RadioButton) { format = i }
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(icon, null, tint = if (on) C.OnChip else C.Ink, modifier = Modifier.size(20.dp))
                        Text(label, style = T.label.copy(color = if (on) C.OnChip else C.Ink, fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                        Text(sub, style = T.small.copy(fontSize = 11.sp, color = if (on) C.OnInkMuted else C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
            }
            if (format == 0) {
                Text(stringResource(R.string.include), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)
                        .toggleable(withQr, enabled = myUpi.isNotBlank(), role = Role.Switch) { withQr = it }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(str(R.string.your_upi_qr_to_get_paid), style = T.body.copy(fontSize = 14.sp, color = if (myUpi.isNotBlank()) C.Ink else C.Muted))
                        Text(
                            if (myUpi.isNotBlank()) myUpi else str(R.string.add_your_upi_id_in_profile_first),
                            style = T.small.copy(fontSize = 12.sp, color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    androidx.compose.material3.Switch(withQr && myUpi.isNotBlank(), null, enabled = myUpi.isNotBlank())
                }
            }
        }
        Column(Modifier.navigationBarsPadding().padding(20.dp)) {
            PrimaryButton(listOf(str(R.string.share_image), str(R.string.share_pdf), str(R.string.export_csv))[format], icon = Ic.SendVia, onClick = {
                when (format) {
                    0 -> Sharing.reportImage(context, data, groupId, payTo)?.let { Sharing.shareFile(context, it, "image/png") }
                    1 -> Sharing.reportPdf(context, data, groupId)?.let { Sharing.shareFile(context, it, "application/pdf") }
                    else -> Sharing.shareCsv(context, data, groupId)
                }
            })
        }
    }
}

/** A few rows of what the spreadsheet will look like. */
@Composable
private fun CsvPreview(r: Report) {
    val cols = listOf(str(R.string.date), str(R.string.description), str(R.string.amount_2)) + r.members.take(2).map { it.name }
    val fmt = java.text.SimpleDateFormat("d MMM", java.util.Locale.getDefault())
    Column(
        Modifier.width(300.dp).softShadow(RoundedCornerShape(Radius.md)).clip(RoundedCornerShape(Radius.md)).background(C.Surface),
    ) {
        Row(Modifier.fillMaxWidth().background(C.EvergreenTint).padding(horizontal = 8.dp, vertical = 8.dp)) {
            cols.forEachIndexed { i, h ->
                Text(h, style = T.meta.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = C.Evergreen), maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(if (i == 1) 1.6f else 1f))
            }
        }
        r.expenses.takeLast(6).reversed().forEach { e ->
            val shares = r.data.sharesOf(e.id).associate { it.memberId to it.amount }
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                val cells = listOf(fmt.format(java.util.Date(e.createdAt)), e.title, String.format(java.util.Locale.US, "%.2f", e.amount / 100.0)) +
                    r.members.take(2).map { m -> shares[m.id]?.let { String.format(java.util.Locale.US, "%.2f", it / 100.0) } ?: "" }
                cells.forEachIndexed { i, v ->
                    Text(v, style = T.meta.copy(fontSize = 10.sp, color = C.Ink, fontFeatureSettings = "tnum"), maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(if (i == 1) 1.6f else 1f))
                }
            }
        }
        Text(
            str(R.string.x_every_persons_share_balances, pluralStr(R.plurals.n_rows, r.expenses.size)),
            style = T.meta.copy(fontSize = 10.sp), modifier = Modifier.padding(8.dp),
        )
    }
}

@Composable
private fun ImagePreview(r: Report, payTo: Sharing.PayTo? = null) {
    var bitmap by remember(r, payTo?.upi) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(r, payTo?.upi) {
        bitmap = withContext(Dispatchers.Default) { Sharing.reportBitmap(r, payTo).asImageBitmap() }
    }
    Box(Modifier.fillMaxHeight().aspectRatio(0.8f).padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        bitmap?.let {
            androidx.compose.foundation.Image(
                it, contentDescription = str(R.string.share_report),
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(Radius.lg)),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            )
        }
    }
}

/** The first page of the PDF itself, so what you see is what gets shared. */
@Composable
private fun PdfPreview(r: Report) {
    val context = LocalContext.current
    var page by remember(r) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(r) { page = withContext(Dispatchers.IO) { Sharing.pdfFirstPage(context, r.data, r.groupId)?.asImageBitmap() } }
    Box(Modifier.fillMaxHeight().padding(vertical = 12.dp).aspectRatio(595f / 842f), contentAlignment = Alignment.Center) {
        page?.let {
            androidx.compose.foundation.Image(
                it, contentDescription = str(R.string.share_report),
                modifier = Modifier.fillMaxSize().softShadow(RoundedCornerShape(6.dp)).clip(RoundedCornerShape(6.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            )
        }
    }
}

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun ShareReportPreview() = SplitrTheme {
    ShareReportScreen(PreviewData.data, PreviewData.GROUP_ID, onClose = {})
}

@SplitrPreviews
@Composable
private fun RemindPreview() = SplitrTheme {
    RemindScreen(PreviewData.data, PreviewData.profile, PreviewData.GROUP_ID, from = 2, to = 1, amount = 240000, onClose = {}, onRemindLater = {})
}
