package app.splitr.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.splitr.R
import app.splitr.data.Bill
import app.splitr.data.BillItem
import app.splitr.data.MemberEntity
import app.splitr.data.Money
import app.splitr.data.capFirst
import app.splitr.str
import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.Ic
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.PersonAvatar
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.TopBar
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Space
import app.splitr.ui.theme.T
import org.json.JSONArray
import org.json.JSONObject

/** An item while it's being typed: the price stays text until it's used. */
private data class ItemDraft(val name: String, val price: String, val who: Set<Long>)

private fun draftsJson(list: List<ItemDraft>): String = JSONArray().apply {
    list.forEach { d -> put(JSONObject().put("n", d.name).put("p", d.price).put("w", JSONArray().apply { d.who.sorted().forEach { put(it) } })) }
}.toString()

private val DraftsSaver = Saver<List<ItemDraft>, String>(
    save = { list -> draftsJson(list) },
    restore = { s ->
        val a = JSONArray(s)
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            val w = o.getJSONArray("w")
            ItemDraft(o.optString("n"), o.optString("p"), (0 until w.length()).map { w.getLong(it) }.toSet())
        }
    },
)

/**
 * Split by items (v1.31, canvas board 27): the dishes on the bill and who had each, then tax and
 * tip and a check that it all adds up to the amount. [onUse] gets the finished bill; the caller
 * turns it into an Exact split. [onSetAmount] sets the expense's amount to the bill's total.
 */
@Composable
internal fun ItemSplitPage(
    title: String,
    total: Long,
    members: List<MemberEntity>,
    initial: Bill?,
    onBack: () -> Unit,
    onUse: (Bill) -> Unit,
    onSetAmount: (Long) -> Unit,
) {
    val order = members.map { it.id }
    val everyone = order.toSet()
    var drafts by rememberSaveable(stateSaver = DraftsSaver) {
        mutableStateOf(
            initial?.items?.map { ItemDraft(it.name, Money.toInput(it.amount), it.who) }
                ?: listOf(ItemDraft("", "", everyone)),
        )
    }
    var step by rememberSaveable { mutableIntStateOf(0) }
    var taxText by rememberSaveable { mutableStateOf(initial?.let { if (it.taxPct.isNotBlank()) it.taxPct else if (it.tax > 0) Money.toInput(it.tax) else "" } ?: "") }
    var taxPct by rememberSaveable { mutableStateOf(initial?.taxPct?.isNotBlank() == true) }
    var tipOn by rememberSaveable { mutableStateOf((initial?.tip ?: 0L) > 0L) }
    var tipText by rememberSaveable { mutableStateOf(initial?.tip?.takeIf { it > 0 }?.let { Money.toInput(it) } ?: "") }
    var tipEqual by rememberSaveable { mutableStateOf(initial?.tipEqual ?: false) }

    val items = drafts.mapIndexed { i, d -> BillItem(d.name.trim().capFirst().ifBlank { str(R.string.item_x, i + 1) }, Money.parse(d.price) ?: 0L, d.who) }
    val itemsTotal = items.sumOf { it.amount }
    val itemsOk = items.isNotEmpty() && items.all { it.amount > 0 && it.who.isNotEmpty() }
    val tax = if (taxPct) {
        val pct = taxText.toBigDecimalOrNull()
        if (pct == null) 0L else (itemsTotal.toBigDecimal() * pct / 100.toBigDecimal()).setScale(0, java.math.RoundingMode.HALF_UP).toLong()
    } else Money.parse(taxText) ?: 0L
    val tip = if (tipOn) Money.parse(tipText) ?: 0L else 0L
    val bill = Bill(items, tax, if (taxPct) taxText.trim() else "", tip, tipEqual && tip > 0)
    // Leaving with items typed asks first, like Add expense does (the items aren't kept otherwise)
    val startedAs = rememberSaveable { draftsJson(drafts) + taxText + tipText }
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val typed = (draftsJson(drafts) + taxText + tipText) != startedAs
    val back = { if (step == 1) step = 0 else if (typed) confirmLeave = true else onBack() }
    BackHandler { back() }
    if (confirmLeave) app.splitr.ui.components.SplitrDialog(
        onDismiss = { confirmLeave = false },
        title = str(R.string.discard_these_items_q),
        message = str(R.string.discard_these_items_note),
        icon = Ic.Trash, tone = app.splitr.ui.components.DialogTone.Danger,
        confirm = str(R.string.discard), onConfirm = { confirmLeave = false; onBack() },
        dismiss = str(R.string.keep_editing),
    )

    Column(Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().imePadding()) {
        Box(Modifier.padding(horizontal = Gutter, vertical = Space.xs)) {
            TopBar(
                title = str(if (step == 0) R.string.split_by_items else R.string.tax_and_tip),
                subtitle = listOfNotNull(title.trim().capFirst().ifBlank { null }, total.takeIf { it > 0 }?.let { Money.format(it) }).joinToString(" · ").ifBlank { null },
                onLeading = back,
            )
        }
        AnimatedContent(step, Modifier.weight(1f), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "itemStep") { s ->
            Column(Modifier.fillMaxSize().softVerticalScroll().padding(horizontal = Gutter)) {
                if (s == 0) {
                    Column(Modifier.fillMaxWidth().padding(top = Space.sm).clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
                        drafts.forEachIndexed { i, d ->
                            if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
                            ItemRow(
                                index = i, draft = d, members = members, canRemove = drafts.size > 1,
                                onChange = { nd -> drafts = drafts.toMutableList().also { it[i] = nd } },
                                onRemove = { drafts = drafts.toMutableList().also { it.removeAt(i) } },
                            )
                        }
                    }
                    AddItemButton(Modifier.padding(top = Space.sm)) { drafts = drafts + ItemDraft("", "", everyone) }
                } else {
                    TaxAndTip(
                        taxText, { taxText = it }, taxPct, { taxPct = it }, tax,
                        tipOn, { tipOn = it }, tipText, { tipText = it }, tipEqual, { tipEqual = it },
                    )
                    BillCheck(bill, total, onSetAmount, Modifier.padding(top = Space.sm))
                    Text(str(R.string.each_person), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = Space.md, bottom = Space.xs))
                    EachPerson(bill, members, order)
                }
                Spacer(Modifier.height(Space.md))
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(C.Surface)
                .navigationBarsPadding().padding(start = Gutter, end = Gutter, top = 14.dp, bottom = 12.dp),
        ) {
            if (step == 0) {
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                    Text(str(R.string.items_label), style = T.meta.copy(color = C.Muted), modifier = Modifier.weight(1f))
                    Text(
                        if (total > 0) str(R.string.x_of_x_amount, Money.format(itemsTotal), Money.format(total)) else Money.format(itemsTotal),
                        style = T.label.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                    )
                }
                if (!itemsOk && drafts.any { it.price.isNotBlank() }) Text(
                    str(R.string.fill_in_each_item), style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(bottom = Space.xs),
                )
                PrimaryButton(str(R.string.next_tax_and_tip), onClick = { step = 1 }, enabled = itemsOk)
            } else {
                PrimaryButton(str(R.string.use_this_split), onClick = { onUse(bill) }, enabled = itemsOk && total > 0 && bill.total == total)
            }
        }
    }
}

/** One item: its name and price on top, then everyone's face, ticked or not. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemRow(index: Int, draft: ItemDraft, members: List<MemberEntity>, canRemove: Boolean, onChange: (ItemDraft) -> Unit, onRemove: () -> Unit) {
    val label = draft.name.trim().ifBlank { str(R.string.item_x, index + 1) }
    Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = draft.name, onValueChange = { if (it.length <= 40) onChange(draft.copy(name = it)) }, singleLine = true,
                textStyle = T.bodyStrong.copy(color = C.Ink),
                cursorBrush = SolidColor(C.Evergreen),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.weight(1f).semantics { contentDescription = str(R.string.item_name) },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (draft.name.isEmpty()) Text(str(R.string.item_x, index + 1), style = T.bodyStrong.copy(color = C.Faint))
                        inner()
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            NumberBox(draft.price, { onChange(draft.copy(price = it)) }, prefix = "₹", label = str(R.string.item_price, label), width = 112)
            if (canRemove) Box(
                Modifier.minimumInteractiveComponentSize().clip(CircleShape)
                    .clickable(role = Role.Button, onClickLabel = str(R.string.remove_item, label), onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.Close, str(R.string.remove_item, label), tint = C.Muted, modifier = Modifier.size(16.dp)) }
        }
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            // Faces keep their full 48dp targets and wrap in a big group; "₹260 each" sits at the end
            FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                members.forEach { m ->
                    val on = m.id in draft.who
                    val a by animateFloatAsState(if (on) 1f else 0.3f, label = "face")
                    val name = if (m.isMe) str(R.string.you) else m.name
                    Box(
                        Modifier.minimumInteractiveComponentSize().clip(CircleShape)
                            .toggleable(on, role = Role.Checkbox) { onChange(draft.copy(who = if (on) draft.who - m.id else draft.who + m.id)) }
                            .semantics { contentDescription = str(R.string.x_had_x, name, label) },
                        contentAlignment = Alignment.Center,
                    ) { Box(Modifier.alpha(a)) { PersonAvatar(m.name, m.colorIndex, m.isMe, size = 30.dp, ring = if (on) C.Evergreen else null) } }
                }
            }
            Spacer(Modifier.width(8.dp))
            val price = Money.parse(draft.price) ?: 0L
            val who = members.filter { it.id in draft.who }
            Text(
                when {
                    who.isEmpty() -> str(R.string.no_one_yet)
                    who.size == 1 -> if (who[0].isMe) str(R.string.just_you) else str(R.string.just_x, who[0].name)
                    price > 0 -> str(R.string.x_each, Money.format(price / who.size))
                    else -> ""
                },
                style = T.small.copy(color = if (who.isEmpty()) C.EmberText else C.Muted), maxLines = 1,
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
            Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
private fun AddItemButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val line = C.Line2
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.card))
            .drawBehind {
                drawRoundRect(
                    line, cornerRadius = CornerRadius(Radius.card.toPx()),
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Ic.Plus, null, tint = C.Evergreen, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(str(R.string.add_item), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold))
    }
}

/** Tax and service (an amount or a percent), then the tip, off until Add. */
@Composable
private fun TaxAndTip(
    taxText: String, onTax: (String) -> Unit, taxPct: Boolean, onTaxPct: (Boolean) -> Unit, tax: Long,
    tipOn: Boolean, onTipOn: (Boolean) -> Unit, tipText: String, onTip: (String) -> Unit, tipEqual: Boolean, onTipEqual: (Boolean) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(top = Space.sm).clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(Ic.Receipt)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(str(R.string.tax_and_service), style = T.bodyStrong)
                    Text(
                        if (taxPct && tax > 0) Money.format(tax) + " · " + str(R.string.shared_by_what_each_had) else str(R.string.shared_by_what_each_had),
                        style = T.meta,
                    )
                }
            }
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Segmented(listOf("₹", "%"), if (taxPct) 1 else 0, { onTaxPct(it == 1); onTax("") }, Modifier.weight(1f), fill = true)
                Spacer(Modifier.width(10.dp))
                if (taxPct) NumberBox(taxText, onTax, suffix = "%", label = str(R.string.tax_percent), width = 120)
                else NumberBox(taxText, onTax, prefix = "₹", label = str(R.string.tax_amount), width = 120)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(C.Line))
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(Ic.Plus)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(str(R.string.tip), style = T.bodyStrong)
                    if (!tipOn) Text(str(R.string.tip_none), style = T.meta)
                }
                Text(
                    str(if (tipOn) R.string.remove else R.string.add), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs))
                        .clickable(role = Role.Button) { onTipOn(!tipOn); if (tipOn) onTip("") }.padding(horizontal = 8.dp),
                )
            }
            if (tipOn) Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Segmented(listOf(str(R.string.tip_by_share), str(R.string.tip_equally)), if (tipEqual) 1 else 0, { onTipEqual(it == 1) }, Modifier.weight(1f), fill = true)
                Spacer(Modifier.width(10.dp))
                NumberBox(tipText, onTip, prefix = "₹", label = str(R.string.tip_amount), width = 120)
            }
        }
    }
}

@Composable
private fun IconTile(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(C.EvergreenTint), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = C.Evergreen, modifier = Modifier.size(18.dp))
    }
}

/** Green when items, tax and tip add up to the amount; honey, with how far off and a way to fix it, when not. */
@Composable
private fun BillCheck(bill: Bill, total: Long, onSetAmount: (Long) -> Unit, modifier: Modifier = Modifier) {
    val ok = total > 0 && bill.total == total
    val sum = when {
        bill.tip > 0 -> str(R.string.x_plus_x_plus_x_eq_x, Money.format(bill.itemsTotal), Money.format(bill.tax), Money.format(bill.tip), Money.format(bill.total))
        else -> str(R.string.x_plus_x_eq_x, Money.format(bill.itemsTotal), Money.format(bill.tax), Money.format(bill.total))
    }
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.md)).background(if (ok) C.EvergreenTint else C.Warning)
            .padding(horizontal = 14.dp, vertical = 12.dp).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(if (ok) C.Evergreen else C.WarningText), contentAlignment = Alignment.Center) {
            Icon(if (ok) Ic.Check else Ic.Info, null, tint = C.Surface, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            val tone = if (ok) C.Forest else C.WarningText
            Text(sum, style = T.label.copy(color = tone, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"))
            Text(
                when {
                    ok -> str(R.string.matches_the_bill)
                    total == 0L -> str(R.string.enter_an_expense_amount_first)
                    bill.total < total -> str(R.string.x_missing_from_bill, Money.format(total - bill.total))
                    else -> str(R.string.x_more_than_bill, Money.format(bill.total - total))
                },
                style = T.small.copy(color = tone),
            )
            if (!ok && bill.total in 1..Money.MAX_PAISE) Text(
                str(R.string.set_the_amount_to_x, Money.format(bill.total)),
                style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(Radius.xs))
                    .clickable(role = Role.Button) { onSetAmount(bill.total) }.padding(vertical = 4.dp),
            )
        }
    }
}

/** "₹1,070 items + ₹160.50 tax" under each name, their share on the right. */
@Composable
private fun EachPerson(bill: Bill, members: List<MemberEntity>, order: List<Long>) {
    val shares = bill.shares(order) ?: return
    val items = app.splitr.data.ItemSplit.itemsOnly(bill.items, order)
    val taxes = bill.taxOf(order)
    val people = members.filter { (shares[it.id] ?: 0L) > 0L }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface)) {
        people.forEachIndexed { i, m ->
            if (i > 0) Box(Modifier.fillMaxWidth().padding(start = 60.dp).height(1.dp).background(C.Line))
            val mine = items[m.id] ?: 0L
            val t = taxes[m.id] ?: 0L
            val tip = (shares[m.id] ?: 0L) - mine - t
            val line = buildList {
                add(str(R.string.x_items_lower, Money.format(mine)))
                if (t > 0) add(str(R.string.plus_x_tax, Money.format(t)))
                if (tip > 0) add(str(R.string.plus_x_tip, Money.format(tip)))
            }.joinToString(" ")
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                PersonAvatar(m.name, m.colorIndex, m.isMe, size = 34.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (m.isMe) str(R.string.you) else m.name, style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(line, style = T.meta)
                }
                Spacer(Modifier.width(8.dp))
                MoneyText(shares[m.id] ?: 0L, AmountStyleFor())
            }
        }
    }
}

@Composable
private fun AmountStyleFor() = app.splitr.ui.components.AmountStyle.copy(color = C.Ink)

/** "Butter chicken ½ · Mutton biryani": what one person had, for the expense's Who had what card. */
internal fun itemsOf(bill: Bill, memberId: Long): String = bill.items.filter { memberId in it.who }.joinToString(" · ") { item ->
    item.name + when (item.who.size) { 1 -> ""; 2 -> " ½"; 3 -> " ⅓"; 4 -> " ¼"; else -> " 1/${item.who.size}" }
}

/**
 * Who had what (canvas 27d): on the expense itself, each person with their items and share, then
 * the bill's lines and tax. Shown on Add expense while the split is by items.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WhoHadWhat(bill: Bill, members: List<MemberEntity>, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val order = members.map { it.id }
    val shares = bill.shares(order) ?: return
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface)) {
        Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(str(R.string.who_had_what), style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
            Text(
                str(R.string.edit), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button, onClick = onEdit).padding(horizontal = 6.dp),
            )
        }
        members.filter { (shares[it.id] ?: 0L) > 0L }.forEach { m ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                PersonAvatar(m.name, m.colorIndex, m.isMe, size = 30.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (m.isMe) str(R.string.you) else m.name, style = T.bodyStrong, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(itemsOf(bill, m.id), style = T.meta, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.width(8.dp))
                MoneyText(shares[m.id] ?: 0L, AmountStyleFor())
            }
        }
        Text(str(R.string.the_bill), style = T.small.copy(color = C.Muted, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp))
        bill.items.forEach { item -> BillLine(item.name, item.amount) }
        if (bill.tax > 0) BillLine(str(R.string.tax_and_service), bill.tax, strong = true)
        if (bill.tip > 0) BillLine(str(R.string.tip), bill.tip, strong = true)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun BillLine(name: String, amount: Long, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 3.dp)) {
        Text(name, style = T.small.copy(color = if (strong) C.Ink else C.Graphite, fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal), modifier = Modifier.weight(1f))
        Text(Money.format(amount), style = T.small.copy(color = if (strong) C.Ink else C.Muted, fontFeatureSettings = "tnum"))
    }
}

/** The "Split by items" way in, under the five switches in How to split it (canvas 27a). */
@Composable
internal fun ItemsTile(active: Bill?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.card)).background(C.Surface)
            .border(1.dp, if (active != null) C.Evergreen else C.Line, RoundedCornerShape(Radius.card))
            .clickable(role = Role.Button, onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(C.BrassTint), contentAlignment = Alignment.Center) {
            Icon(Ic.Receipt, null, tint = C.BrassText, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(str(R.string.split_by_items), style = T.bodyStrong)
                if (active == null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        str(R.string.new_pill), style = T.caption.copy(color = C.BrassText, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.BrassTint).padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            Text(
                if (active != null) app.splitr.pluralStr(R.plurals.edit_items_note, active.items.size) else str(R.string.split_by_items_note),
                style = T.meta,
            )
        }
        Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(16.dp))
    }
}
