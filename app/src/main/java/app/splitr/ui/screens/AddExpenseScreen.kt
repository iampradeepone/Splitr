package app.splitr.ui.screens

import app.splitr.ui.components.softVerticalScroll
import app.splitr.ui.components.PersonAvatar
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import app.splitr.data.SplitResult
import app.splitr.data.Bill
import app.splitr.data.RepeatSpec
import app.splitr.data.MemberEntity
import app.splitr.ui.components.fadingHorizontalScroll
import app.splitr.ui.theme.Gutter
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Space

import androidx.compose.ui.semantics.LiveRegionMode

import androidx.compose.ui.semantics.liveRegion

import app.splitr.str
import app.splitr.pluralStr
import app.splitr.R
import androidx.compose.ui.res.stringResource
import app.splitr.ui.theme.SplitrTheme
import app.splitr.ui.PreviewData
import app.splitr.ui.SplitrPreviews
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.minimumInteractiveComponentSize
import app.splitr.ui.components.CleanHeader
import app.splitr.ui.components.rememberHaptics
import app.splitr.ui.components.DarkCard
import app.splitr.ui.components.MoneyText
import app.splitr.ui.components.RuleHeading
import app.splitr.ui.components.Dur
import app.splitr.ui.components.softShadow

import app.splitr.ui.components.Notices
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.defaultSplitJson
import app.splitr.data.parseDefaultSplit
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.CategoryGuess
import app.splitr.data.Currencies
import app.splitr.data.ExpenseEntity
import app.splitr.data.Money
import app.splitr.data.SplitMode
import app.splitr.data.capFirst
import app.splitr.data.computeSplit
import app.splitr.data.plural
import app.splitr.data.splitEqually
import app.splitr.data.sub
import app.splitr.data.trimNum
import app.splitr.ui.components.AmountStyle
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.DialogTone
import app.splitr.ui.components.SplitrDialog
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.components.Avatar
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.CircleIconButton
import app.splitr.ui.components.Field
import app.splitr.ui.components.DateTimeSheet
import app.splitr.ui.components.Ic
import app.splitr.ui.components.IconCircle
import app.splitr.ui.components.InsetDivider
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.Overline
import app.splitr.ui.components.PrimaryButton
import app.splitr.ui.components.Segmented
import app.splitr.ui.components.SelectChip
import app.splitr.ui.components.TopBar
import app.splitr.ui.components.rise
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Sans
import app.splitr.ui.theme.T
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AddExpenseScreen(
    data: AppData,
    groupId: Long,
    editing: ExpenseEntity?,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onSave: (expense: ExpenseEntity, shares: List<Pair<Long, Long>>) -> Unit,
    /** Saves the group's usual split (JSON, "" = equally). */
    onSaveDefault: (String) -> Unit = {},
    /** For a new expense opened from a hint: the title and category to start with. */
    prefillTitle: String = "",
    prefillCategory: String = "",
    /** Repeating expenses (v1.31): with this, the Repeat row shows, and a repeating save comes here instead of [onSave]. */
    onSaveRepeating: ((expense: ExpenseEntity, shares: List<Pair<Long, Long>>, spec: RepeatSpec) -> Unit)? = null,
    /** Editing a repeat's rule: its schedule, and its split (as [editing] isn't a saved expense). */
    ruleSpec: RepeatSpec? = null,
    ruleShares: List<Pair<Long, Long>>? = null,
) {
    val group = data.group(groupId)
    val members = data.membersOf(groupId)
    val personal = data.isPersonal(groupId)
    if (group == null || members.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }
    val context = LocalContext.current
    val editKey = editing?.id
    val originalShares = remember(editKey) {
        ruleShares?.map { (m, v) -> app.splitr.data.ShareEntity(expenseId = 0, memberId = m, amount = v) } ?: editing?.let { data.sharesOf(it.id) }.orEmpty()
    }
    val ruleEdit = ruleShares != null
    val savedRates = remember(group.rates) { runCatching { JSONObject(group.rates) }.getOrElse { JSONObject() } }

    var currency by rememberSaveable(editKey) { mutableStateOf(editing?.currency ?: "INR") }
    var amountText by rememberSaveable(editKey) {
        mutableStateOf(
            when {
                editing == null -> ""
                editing.currency != "INR" -> Currencies.of(editing.currency).let { c ->
                    val orig = if (editing.origAmount > 0L) editing.origAmount else editing.amount
                    if (c.decimals == 0) orig.toString() else Money.toInput(orig)
                }
                else -> Money.toInput(editing.amount)
            },
        )
    }
    var rateText by rememberSaveable(editKey) { mutableStateOf(editing?.takeIf { it.currency != "INR" }?.rate?.let { trimNum(it) } ?: "") }
    var currencyMenu by rememberSaveable { mutableStateOf(false) }
    /** The rate was filled in from this group's last expense in that currency. */
    var rateFromSaved by rememberSaveable(editKey) { mutableStateOf(false) }
    fun pickCurrency(code: String) {
        if (code == currency) return
        currency = code
        val saved = if (code == "INR") null else savedRate(savedRates, code)
        rateText = saved?.let { trimNum(it) } ?: ""
        rateFromSaved = saved != null
    }
    var title by rememberSaveable(editKey) { mutableStateOf(editing?.title ?: prefillTitle) }
    var note by rememberSaveable(editKey) { mutableStateOf(editing?.note ?: "") }
    var place by rememberSaveable(editKey) { mutableStateOf(editing?.place ?: "") }
    // The group's usual split, used to start every new expense
    val groupDefault = remember(group.defaultSplit) { parseDefaultSplit(group.defaultSplit) }
    val prefillSub = prefillCategory.takeIf { Categories.sub(it) != null }
    var category by rememberSaveable(editKey) { mutableStateOf(editing?.sub?.id ?: prefillSub ?: Categories.DEFAULT) }
    var pickingCategory by rememberSaveable { mutableStateOf(false) }
    var categoryTouched by rememberSaveable(editKey) { mutableStateOf(editing != null || prefillSub != null) }
    var autoCategory by rememberSaveable(editKey) { mutableStateOf(false) }
    var paidBy by rememberSaveable(editKey) { mutableLongStateOf(editing?.paidBy ?: data.me(groupId)?.id ?: members.first().id) }
    var payerMenu by rememberSaveable { mutableStateOf(false) }

    val payerAmounts = rememberSaveable(
        editKey,
        saver = listSaver(
            save = { m -> m.entries.flatMap { listOf(it.key.toString(), it.value) } },
            restore = { list ->
                mutableStateMapOf<Long, String>().apply {
                    list.chunked(2).forEach { if (it.size == 2) it[0].toLongOrNull()?.let { k -> put(k, it[1]) } }
                }
            },
        ),
    ) {
        mutableStateMapOf<Long, String>().apply {
            if (editing != null) {
                val parsed = runCatching {
                    val root = JSONObject(editing.splitMeta)
                    val pObj = root.optJSONObject("payers")
                    if (pObj != null && pObj.length() > 0) {
                        val membersByUuid = members.associateBy { it.uuid }
                        val map = mutableMapOf<Long, String>()
                        val keys = pObj.keys()
                        while (keys.hasNext()) {
                            val u = keys.next()
                            val m = membersByUuid[u]
                            if (m != null) {
                                val pPaise = pObj.optLong(u, 0L)
                                if (pPaise > 0L) map[m.id] = Money.toInput(pPaise)
                            }
                        }
                        map
                    } else null
                }.getOrNull()
                if (parsed != null && parsed.isNotEmpty()) {
                    putAll(parsed)
                }
            }
        }
    }
    var isMultiPayer by rememberSaveable(editKey) { mutableStateOf(payerAmounts.size > 1) }
    var mode by rememberSaveable(editKey) { mutableStateOf(SplitMode.of(editing?.splitMode ?: groupDefault?.first?.key ?: "equal")) }
    var at by rememberSaveable(editKey) { mutableLongStateOf(editing?.createdAt ?: System.currentTimeMillis()) }
    // Split by items (v1.31): the bill as JSON, people by uuid; it rides in splitMeta while the shares still match it
    val idOfUuid: (String) -> Long? = { u -> members.firstOrNull { it.uuid == u }?.id }
    val uuidOfId: (Long) -> String? = { id -> members.firstOrNull { it.id == id }?.uuid }
    var billJson by rememberSaveable(editKey) {
        mutableStateOf(editing?.let { e -> runCatching { JSONObject(e.splitMeta).optJSONObject("bill")?.toString() }.getOrNull() } ?: "")
    }
    var itemsOpen by rememberSaveable { mutableStateOf(false) }
    var repeatJson by rememberSaveable(editKey) { mutableStateOf(ruleSpec?.toJson() ?: "") }
    val repeat = remember(repeatJson) { RepeatSpec.fromJson(repeatJson) }
    var repeatOpen by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var pickingWhen by rememberSaveable { mutableStateOf(false) }
    // Canvas 34a: a new expense opens on the keypad; an edit opens on the whole form
    var padOpen by rememberSaveable(editKey) { mutableStateOf(editing == null) }
    var moreOpen by rememberSaveable(editKey) {
        mutableStateOf(!editing?.place.isNullOrBlank() || !editing?.note.isNullOrBlank() || ruleSpec != null)
    }
    val titleFocus = remember { FocusRequester() }

    val included = rememberSaveable(
        editKey,
        saver = listSaver(
            save = { m -> m.entries.flatMap { listOf(it.key, if (it.value) 1L else 0L) } },
            restore = { list ->
                mutableStateMapOf<Long, Boolean>().apply {
                    list.chunked(2).forEach { if (it.size == 2) put(it[0], it[1] == 1L) }
                }
            },
        ),
    ) {
        mutableStateMapOf<Long, Boolean>().apply {
            val inShares = originalShares.map { it.memberId }.toSet()
            val defaultUuids = groupDefault?.second?.keys.orEmpty()
            members.forEach { m ->
                val isInc = when {
                    editing != null -> inShares.isEmpty() || m.id in inShares
                    defaultUuids.isNotEmpty() -> m.uuid in defaultUuids
                    else -> true
                }
                put(m.id, isInc)
            }
        }
    }
    val inputs = rememberSaveable(
        editKey,
        saver = listSaver(
            save = { m -> m.entries.flatMap { (sm, inner) -> inner.entries.flatMap { (id, v) -> listOf(sm.key, id.toString(), v) } } },
            restore = { list ->
                mutableStateMapOf<SplitMode, SnapshotStateMap<Long, String>>().apply {
                    SplitMode.values().forEach { put(it, mutableStateMapOf()) }
                    list.chunked(3).forEach { if (it.size == 3) it[1].toLongOrNull()?.let { id -> getValue(SplitMode.of(it[0]))[id] = it[2] } }
                }
            },
        ),
    ) {
        mutableStateMapOf<SplitMode, SnapshotStateMap<Long, String>>().apply {
            SplitMode.values().forEach { put(it, mutableStateMapOf()) }
            if (editing == null && groupDefault != null) {
                val (dm, dv) = groupDefault
                members.forEach { mem -> dv[mem.uuid]?.let { getValue(dm)[mem.id] = it } }
            }
            if (editing != null) {
                val m = SplitMode.of(editing.splitMode)
                if (m == SplitMode.Exact) originalShares.forEach { getValue(SplitMode.Exact)[it.memberId] = Money.toInput(it.amount) }
                runCatching { JSONObject(editing.splitMeta).getJSONObject("values") }.getOrNull()?.let { vals ->
                    members.forEach { mem -> if (vals.has(mem.uuid)) getValue(m)[mem.id] = vals.getString(mem.uuid) }
                }
            }
        }
    }
    val focusManager = LocalFocusManager.current

    // Back and × don't throw away what was typed: compare with how the form opened
    fun draft(): Int = listOf(
        currency, amountText, rateText, title.trim(), note.trim(), place.trim(), category, paidBy, isMultiPayer, mode.key, at, billJson, repeatJson,
        payerAmounts.toMap(), included.toMap(), inputs.entries.associate { (m, v) -> m.key to v.toMap() },
    ).hashCode()
    val openedAs = rememberSaveable(editKey) { draft() }
    val changed = draft() != openedAs
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val close = { if (changed) confirmDiscard = true else onClose() }
    androidx.activity.compose.BackHandler(enabled = changed) { confirmDiscard = true }
    if (confirmDiscard) SplitrDialog(
        onDismiss = { confirmDiscard = false },
        title = str(if (editing != null) R.string.discard_changes_q else R.string.discard_this_expense_q),
        message = str(if (editing != null) R.string.discard_changes_note else R.string.discard_this_expense_note),
        icon = Ic.Trash, tone = DialogTone.Danger,
        confirm = str(R.string.discard), onConfirm = { confirmDiscard = false; onClose() },
        dismiss = str(R.string.keep_editing),
    )

    // ---- Amount in rupees
    val foreign = currency != "INR"
    val rate = Currencies.parseRate(rateText)
    val origMinor = if (foreign) Currencies.parse(currency, amountText) ?: 0L else Money.parse(amountText) ?: 0L
    // Over the app's limit counts as no amount, so the bill can't be saved with a garbage total
    val total = (if (!foreign) origMinor else if (rate == null) 0L else Currencies.toPaise(currency, origMinor, rate))
        .takeIf { it <= Money.MAX_PAISE } ?: 0L

    val chosen = members.filter { included[it.id] == true }.map { it.id }
    val values = inputs.getValue(mode)
    val split = computeSplit(mode, total, chosen, values)
    val bill = remember(billJson, members) { billJson.takeIf { it.isNotBlank() }?.let { runCatching { Bill.fromJson(JSONObject(it), idOfUuid) }.getOrNull() } }
    // Still split by items only while the amounts are exactly what the items give
    val billActive = bill != null && mode == SplitMode.Exact && split.ok && total == bill.total &&
        bill.shares(members.map { it.id }) == split.shares.filterValues { it > 0 }

    val totalPaidPaise = if (isMultiPayer) payerAmounts.values.sumOf { Money.parse(it) ?: 0L } else total
    val payerDiff = total - totalPaidPaise
    val payersValid = !isMultiPayer || (total > 0 && payerDiff == 0L && payerAmounts.values.any { (Money.parse(it) ?: 0L) > 0L })

    val valid = total > 0 && title.isNotBlank() && split.ok && (!foreign || rate != null) && payersValid
    val status = when {
        foreign && rate == null -> str(R.string.enter_exchange_rate)
        isMultiPayer && payerDiff > 0L -> str(R.string.x_left_to_pay, Money.format(payerDiff))
        isMultiPayer && payerDiff < 0L -> str(R.string.x_over_total_paid, Money.format(-payerDiff))
        // Everything adds up and only the description is missing: say so, gently, instead of the split's summary
        split.ok && title.isBlank() -> str(R.string.add_what_it_was_for_to_save)
        else -> split.status
    }
    // Back puts the keypad away first, once there's an amount to keep
    androidx.activity.compose.BackHandler(enabled = padOpen && origMinor > 0) { padOpen = false }
    /** True when the only thing stopping a save is the description: a nudge, not an error. */
    val onlyTitleMissing = total > 0 && title.isBlank() && split.ok && (!foreign || rate != null) && payersValid

    fun populateDefaults(targetMode: SplitMode, force: Boolean = false) {
        val vals = inputs.getValue(targetMode)
        if ((force || vals.values.all { it.isBlank() }) && chosen.isNotEmpty()) {
            vals.clear()
            when (targetMode) {
                SplitMode.Exact -> if (total > 0) {
                    val eq = splitEqually(total, chosen.size)
                    chosen.forEachIndexed { i, id -> vals[id] = Money.toInput(eq[i]) }
                }
                SplitMode.Percent -> {
                    val base = kotlin.math.floor(10000.0 / chosen.size) / 100.0
                    chosen.forEachIndexed { i, id ->
                        vals[id] = trimNum(if (i == chosen.lastIndex) 100.0 - base * (chosen.size - 1) else base)
                    }
                }
                SplitMode.Shares -> chosen.forEach { vals[it] = "1" }
                SplitMode.Adjust, SplitMode.Equal -> {}
            }
        }
    }

    var splitOpen by rememberSaveable { mutableStateOf(false) }
    fun switchMode(next: SplitMode) {
        populateDefaults(next, force = false)
        mode = next
    }
    // The split as it was when its sheet opened: closing the sheet any way but "Use this split" puts it back
    var splitBefore by rememberSaveable { mutableStateOf("") }
    fun splitNow(): String = JSONObject().apply {
        put("mode", mode.key)
        put("in", JSONObject().apply { included.forEach { (id, on) -> put(id.toString(), on) } })
        put("values", JSONObject().apply {
            inputs.forEach { (m, v) -> put(m.key, JSONObject().apply { v.forEach { (id, t) -> put(id.toString(), t) } }) }
        })
    }.toString()
    fun openSplit() { splitBefore = splitNow(); splitOpen = true }
    fun cancelSplit() {
        splitOpen = false
        val was = runCatching { JSONObject(splitBefore) }.getOrNull() ?: return
        mode = SplitMode.of(was.getString("mode"))
        val on = was.getJSONObject("in")
        members.forEach { included[it.id] = on.optBoolean(it.id.toString(), true) }
        val all = was.getJSONObject("values")
        inputs.forEach { (m, v) ->
            v.clear()
            all.optJSONObject(m.key)?.let { o -> o.keys().forEach { id -> v[id.toLong()] = o.getString(id) } }
        }
    }

    // ---- Split with a friend (the canvas "Split with a friend"): who paid, then one of three ways
    val friendMode = data.isDirect(groupId) && members.size == 2 && !isMultiPayer
    val meMember = members.firstOrNull { it.isMe } ?: members.first()
    // Just me has no second member: fall back to me, which friendMode never uses
    val friendMember = members.firstOrNull { it.id != meMember.id } ?: meMember
    fun otherOf(payer: Long) = if (payer == meMember.id) friendMember.id else meMember.id
    // 0 = split equally, 1 = the other one owes it all, 2 = custom amounts
    val friendChoice = when {
        mode == SplitMode.Equal && chosen.size == 2 -> 0
        mode == SplitMode.Equal && chosen == listOf(otherOf(paidBy)) -> 1
        else -> 2
    }
    fun applyFriendChoice(choice: Int, payer: Long) {
        when (choice) {
            0 -> { members.forEach { included[it.id] = true }; mode = SplitMode.Equal }
            1 -> { included[payer] = false; included[otherOf(payer)] = true; mode = SplitMode.Equal }
            else -> { openSplit(); members.forEach { included[it.id] = true }; switchMode(SplitMode.Exact) }
        }
    }
    fun setFriendPayer(payer: Long) {
        val keep = friendChoice
        paidBy = payer
        if (keep == 1) applyFriendChoice(1, payer)
    }
    /** "Kavya owes you ₹1,200" or "You owe Kavya ₹1,200" for [amount] owed to [payer]. */
    fun owesLine(payer: Long, amount: Long): String =
        if (payer == meMember.id) str(R.string.x_owes_you_x, friendMember.name, Money.format(amount))
        else str(R.string.friend_you_owe_x_x, friendMember.name, Money.format(amount))

    val landscapeWithKeyboard = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE &&
        WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var submitted by remember { mutableStateOf(false) }
    val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val saveHaptics = rememberHaptics()
    val decimals = Currencies.of(currency).decimals

    fun save() {
        if (submitted) return
        submitted = true
        saveHaptics.confirm()
        val primaryPayer = if (isMultiPayer) {
            payerAmounts.maxByOrNull { Money.parse(it.value) ?: 0L }?.key ?: paidBy
        } else paidBy

        val metaObj = runCatching {
            if (mode != SplitMode.Equal && mode != SplitMode.Exact) {
                JSONObject().put("mode", mode.key).put(
                    "values",
                    JSONObject().apply {
                        members.filter { it.id in chosen }.forEach {
                            val v = values[it.id] ?: if (mode == SplitMode.Shares) "1" else ""
                            put(it.uuid, v)
                        }
                    },
                )
            } else JSONObject().put("mode", mode.key)
        }.getOrElse { JSONObject() }

        if (billActive && bill != null) metaObj.put("bill", bill.toJson(uuidOfId))

        if (isMultiPayer) {
            val payersObj = JSONObject()
            payerAmounts.forEach { (mId, amtStr) ->
                val pPaise = Money.parse(amtStr) ?: 0L
                if (pPaise > 0L) {
                    val m = members.firstOrNull { it.id == mId }
                    if (m != null) payersObj.put(m.uuid, pPaise)
                }
            }
            metaObj.put("payers", payersObj)
        }

        val meta = if (metaObj.length() == 0 || (metaObj.length() == 1 && metaObj.optString("mode") == "equal" && !isMultiPayer)) "" else metaObj.toString()
        val base = editing ?: ExpenseEntity(groupId = groupId, title = "", amount = 0, paidBy = primaryPayer, category = category, splitMode = mode.key)
        val save: (ExpenseEntity, List<Pair<Long, Long>>) -> Unit =
            if (repeat != null && onSaveRepeating != null) { e, s -> onSaveRepeating(e, s, repeat) } else onSave
        save(
            base.copy(
                title = title.capFirst(), amount = total, paidBy = primaryPayer, category = category, splitMode = mode.key,
                createdAt = at, currency = currency, origAmount = origMinor, rate = if (foreign) rate ?: 1.0 else 1.0, splitMeta = meta,
                note = note.trim().take(500),
                place = place.trim().take(60),
            ),
            split.shares.toList(),
        )
    }

    fun onTitle(v: String) {
        title = v.take(app.splitr.data.EXPENSE_TITLE_MAX)
        if (!categoryTouched) {
            val guess = CategoryGuess.of(v)
            if (guess != null) { category = guess; autoCategory = true } else if (autoCategory) { category = Categories.DEFAULT; autoCategory = false }
        }
    }

    // The four categories this group uses most (or common ones), with the chosen one always shown
    val baseCats = remember(groupId) { quickCategories(data.expensesOf(groupId).map { it.sub.id }) }
    val quickCats = if (category == Categories.DEFAULT || category in baseCats) baseCats else listOf(category) + baseCats.dropLast(1)

    if (itemsOpen) {
        ItemSplitPage(
            title = title, total = total, members = members, initial = bill,
            onBack = { itemsOpen = false },
            onUse = { b ->
                val shares = b.shares(members.map { it.id }).orEmpty()
                billJson = b.toJson(uuidOfId).toString()
                members.forEach { included[it.id] = (shares[it.id] ?: 0L) > 0L }
                val exact = inputs.getValue(SplitMode.Exact)
                exact.clear()
                shares.forEach { (id, v) -> if (v > 0L) exact[id] = Money.toInput(v) }
                mode = SplitMode.Exact
                itemsOpen = false
                splitOpen = false
            },
            onSetAmount = { amountText = Money.toInput(it) },
        )
        return
    }

    // Canvas 34a: the keypad shows while the amount is typed, then steps aside so the form has the screen
    fun away() { focusManager.clearFocus(); padOpen = false }
    fun next() {
        padOpen = false
        if (title.isBlank()) runCatching { titleFocus.requestFocus() }
    }

    // A phone on its side: the form on the left, the button and keypad on the right. Stacked, they left no room for the amount
    val sideBySide = LocalConfiguration.current.let { it.screenHeightDp < 480 && it.screenWidthDp >= 560 }
    val form: @Composable (Modifier) -> Unit = { area ->
        Column(area.softVerticalScroll().padding(horizontal = 20.dp)) {
            if (friendMode) FriendCard(data, groupId, meMember, friendMember, Modifier.padding(top = 18.dp))
            if (padOpen) {
                // ---- The amount, large and centred, typed on the pad below
                AmountDisplay(
                    amountText, Currencies.of(currency).symbol.trim(), foreign,
                    onCurrency = { focusManager.clearFocus(); currencyMenu = true },
                    onTap = { focusManager.clearFocus() },
                    modifier = Modifier.fillMaxWidth().padding(top = 26.dp),
                )
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    CurrencyStrip(
                        current = currency, rates = savedRates,
                        onPick = { code -> pickCurrency(code) },
                        onMore = { focusManager.clearFocus(); currencyMenu = true },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            } else {
                // ---- Once typed, the amount is one line; tap it to bring the keypad back
                AmountLine(
                    amountText, Currencies.of(currency).symbol.trim(), currency, foreign,
                    onEdit = { focusManager.clearFocus(); padOpen = true },
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            androidx.compose.animation.AnimatedVisibility(foreign, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                RateCard(
                    currency = currency, rateText = rateText, onRate = { rateText = it; rateFromSaved = false },
                    origMinor = origMinor, totalPaise = total, fromSaved = rateFromSaved,
                    onBackToRupees = { pickCurrency("INR") }, modifier = Modifier.padding(top = 12.dp),
                )
            }

            // ---- What for, and when; tapping it puts the keypad away
            WhatForRow(
                title, ::onTitle, category, whenDay(at), { away(); if (!ruleEdit) pickingWhen = true },
                Modifier.padding(top = if (padOpen) 20.dp else 10.dp),
                fieldModifier = Modifier.focusRequester(titleFocus).onFocusChanged { if (it.isFocused) padOpen = false },
            )

            // Titles this group keeps using ("Tea", "Diesel"): one tap fills the title and its category
            val recents = remember(groupId, editing) { if (editing == null) app.splitr.data.TripHints.recentTitles(data.expensesOf(groupId)) else emptyList() }
            androidx.compose.animation.AnimatedVisibility(recents.isNotEmpty() && title.isBlank(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                RecentTitles(recents) { t, c -> title = t; category = c; categoryTouched = true; autoCategory = false; padOpen = false }
            }

            // ---- Category as chips, with the full list behind More
            CategoryChips(
                category, quickCats,
                onPick = { id -> category = id; categoryTouched = true; autoCategory = false; padOpen = false },
                onMore = { away(); pickingCategory = true },
                modifier = Modifier.padding(top = 14.dp),
            )
            androidx.compose.animation.AnimatedVisibility(autoCategory, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Text(
                    str(R.string.auto_categorized_as_x_tap_category, Categories.sub(category)?.name.orEmpty()),
                    style = T.meta.copy(color = C.Muted), modifier = Modifier.padding(top = 8.dp),
                )
            }

            // ---- Who's in, and who paid
            if (friendMode) {
                // Who paid, then how: equally, the other one owes it all, or custom amounts
                Segmented(
                    listOf(str(R.string.you_paid), str(R.string.x_paid, friendMember.name)),
                    if (paidBy == meMember.id) 0 else 1,
                    { padOpen = false; setFriendPayer(if (it == 0) meMember.id else friendMember.id) },
                    Modifier.fillMaxWidth().padding(top = 20.dp), fill = true,
                )
                val half = if (total > 0) splitEqually(total, 2)[1] else 0L
                val owedNow = split.shares[otherOf(paidBy)] ?: 0L
                FriendChoices(
                    listOf(
                        str(R.string.split_equally) to owesLine(paidBy, half),
                        (if (paidBy == meMember.id) str(R.string.x_owes_it_all, friendMember.name) else str(R.string.you_owe_it_all)) to owesLine(paidBy, total),
                        str(R.string.custom_amounts) to if (friendChoice == 2 && split.ok) owesLine(paidBy, owedNow) else str(R.string.type_each_share),
                    ),
                    friendChoice, { padOpen = false; applyFriendChoice(it, paidBy) },
                    Modifier.padding(top = 12.dp),
                )
            } else if (!personal) SplitSummary(
                members, chosen, split.shares, total, mode,
                heading = if (billActive) str(R.string.split_by_items) else modeTitle(mode),
                payer = if (isMultiPayer) null else members.firstOrNull { it.id == paidBy },
                payers = if (isMultiPayer) members.filter { (Money.parse(payerAmounts[it.id] ?: "") ?: 0L) > 0L } else emptyList(),
                onSplit = { away(); openSplit() },
                onPayer = { away(); payerMenu = true },
                modifier = Modifier.padding(top = 18.dp),
            )

            // ---- Who had what, while the split is by items (canvas 27d)
            if (billActive && bill != null && !personal) WhoHadWhat(bill, members, onEdit = { away(); itemsOpen = true }, Modifier.padding(top = 10.dp))

            // ---- Repeat, place and note, behind More details until one is used
            val canRepeat = onSaveRepeating != null
            MoreDetailsRow(moreOpen, canRepeat, { away(); moreOpen = !moreOpen }, Modifier.padding(top = 10.dp))
            AnimatedVisibility(moreOpen, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column {
                    // ---- Repeat (canvas 26a): off by default; new expenses and repeats being edited
                    if (canRepeat) RepeatRow(repeat, at, { away(); repeatOpen = true }, Modifier.padding(top = 8.dp), atIsNext = ruleEdit)
                    Field(
                        stringResource(R.string.place), place, { if (it.length <= 60) place = it },
                        Modifier.fillMaxWidth().padding(top = 12.dp), placeholder = str(R.string.e_g_ujjain_highway_dhaba),
                        capitalization = KeyboardCapitalization.Words,
                    )
                    Field(
                        stringResource(R.string.note), note, { if (it.length <= 500) note = it },
                        Modifier.fillMaxWidth().padding(top = 12.dp), placeholder = str(R.string.e_g_paid_in_cash_includes),
                        trailingLabel = if (note.length > 400) "${note.length}/500" else null,
                        capitalization = KeyboardCapitalization.Sentences,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    // ---- Footer: a white sheet with the button, and the number pad while the amount is typed
    val footer: @Composable (Modifier) -> Unit = { area ->
        Column(
            area.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(C.Surface)
                // Gutter, so the button and keys line up with the cards above
                .navigationBarsPadding().padding(start = Gutter, end = Gutter, top = 16.dp, bottom = 12.dp),
        ) {
            if (!valid && total > 0 && !(padOpen && onlyTitleMissing)) Text(
                status,
                style = T.label.copy(color = if (onlyTitleMissing) C.Muted else C.EmberText),
                modifier = Modifier.padding(bottom = Space.xs).semantics { liveRegion = LiveRegionMode.Polite },
            )
            if (padOpen && !valid) PrimaryButton(
                str(if (title.isBlank()) R.string.next_what_was_it_for else R.string.next),
                enabled = origMinor > 0, onClick = { next() },
            ) else PrimaryButton(
                when {
                    editing != null -> str(R.string.save_changes)
                    // "Save, Kavya owes you ₹1,200" (the canvas)
                    friendMode && valid && (split.shares[otherOf(paidBy)] ?: 0L) > 0L ->
                        str(R.string.save_x, owesLine(paidBy, split.shares[otherOf(paidBy)] ?: 0L).replaceFirstChar { it.lowercase() }.let { line ->
                            if (paidBy == meMember.id) line.replaceFirstChar { it.uppercase() } else line
                        })
                    total > 0 -> str(R.string.save_x_expense, Money.format(total))
                    else -> str(R.string.save_expense)
                },
                enabled = valid, onClick = { save() },
            )
            // Only while the amount is typed; hidden while the keyboard is up and in landscape with the keyboard
            if (padOpen && !imeOpen && !landscapeWithKeyboard) NumberPad(
                decimals > 0,
                onKey = { k -> amountText = padInput(amountText, k, decimals) },
                onClear = { amountText = "" },
                modifier = Modifier.padding(top = 10.dp),
            )
        }
    }

    Column(Modifier.fillMaxSize().background(C.Porcelain).statusBarsPadding().imePadding()) {
        AddHeader(editing != null, data.titleOf(group), close, if (editing != null) ({ confirmDelete = true }) else null, ruleEdit)
        if (sideBySide) Row(Modifier.weight(1f)) {
            form(Modifier.weight(1f).fillMaxHeight())
            footer(Modifier.weight(1f).align(Alignment.Bottom).verticalScroll(rememberScrollState()))
        } else {
            form(Modifier.weight(1f))
            footer(Modifier.fillMaxWidth())
        }
    }

    if (splitOpen && !personal) {
        val currentJson = defaultSplitJson(
            mode,
            members.filter { it.id in chosen }.associate { m -> m.uuid to (values[m.id] ?: "") },
            hasExcluded = chosen.size < members.size,
        )
        val isDefault = (groupDefault == null && mode == SplitMode.Equal && chosen.size == members.size) || currentJson == group.defaultSplit
        SplitSheet(
            title = title, total = total, members = members, included = included, values = values, mode = mode, split = split, chosen = chosen,
            onMode = { switchMode(it) },
            onSelectAll = if (chosen.size < members.size) ({
                members.forEach { included[it.id] = true }
                if (mode == SplitMode.Shares) members.forEach { if (values[it.id] == null) values[it.id] = "1" }
            }) else null,
            onReset = if (chosen.size == members.size && mode != SplitMode.Equal && values.values.any { it.isNotBlank() }) ({ populateDefaults(mode, force = true) }) else null,
            isDefault = isDefault, hasGroupDefault = groupDefault != null,
            onMakeDefault = if (split.ok || mode == SplitMode.Equal) ({
                onSaveDefault(if (mode == SplitMode.Equal) "" else currentJson)
                splitBefore = splitNow() // a saved default is a choice: closing the sheet keeps it here too
                Notices.success(str(R.string.new_expenses_in_x_will_start, group.name))
            }) else null,
            onClearDefault = { onSaveDefault("") },
            onDismiss = ::cancelSplit, onUse = { splitOpen = false },
            // Items are priced in rupees, so the way in is there for rupee bills only
            itemsTile = if (foreign) null else ({ ItemsTile(if (billActive) bill else null, onClick = { itemsOpen = true }, Modifier.padding(top = 12.dp)) }),
        )
    }

    if (repeatOpen) {
        RepeatSheet(title, total, at, repeat, onDismiss = { repeatOpen = false }) { spec ->
            repeatJson = spec?.toJson() ?: ""
            repeatOpen = false
        }
    }

    if (pickingWhen) {
        DateTimeSheet(at, onDismiss = { pickingWhen = false }) { at = it; pickingWhen = false }
    }
        if (currencyMenu) {
        CurrencyPickerSheet(current = currency, rates = savedRates, onDismiss = { currencyMenu = false }) { code ->
            pickCurrency(code)
            currencyMenu = false
        }
    }
    if (pickingCategory) {
        // The categories this group used last, newest first
        val recentCats = remember(groupId) {
            data.expensesOf(groupId).sortedByDescending { it.createdAt }.map { it.sub.id }.filter { it != Categories.DEFAULT }.distinct().take(4)
        }
        CategoryPickerDialog(category, recentCats, data.titleOf(group), onDismiss = { pickingCategory = false }) { id ->
            category = id; categoryTouched = true; autoCategory = false; pickingCategory = false
        }
    }

    if (payerMenu) {
        SplitrSheet(
            onDismiss = { payerMenu = false },
            title = str(R.string.who_paid_2),
            subtitle = if (isMultiPayer) str(R.string.enter_how_much_each_person_contributed) else str(R.string.select_the_person_who_paid_the),
            icon = if (isMultiPayer) Ic.Split else Ic.User,
        ) {
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.Center) {
                Segmented(
                    listOf(str(R.string.single_payer), str(R.string.multiple_payers)),
                    if (isMultiPayer) 1 else 0,
                    { idx ->
                        isMultiPayer = idx == 1
                        if (isMultiPayer && payerAmounts.isEmpty() && total > 0) {
                            payerAmounts[paidBy] = Money.toInput(total)
                        }
                    },
                    fill = true,
                )
            }

            if (!isMultiPayer) {
                ListPanel(members, inset = 70.dp) { m, _ ->
                    SheetOption(
                        title = if (m.isMe) str(R.string.you) else m.name,
                        leading = { PersonAvatar(m.name, m.colorIndex, m.isMe, size = 40.dp) },
                        inPanel = true, selected = m.id == paidBy, choice = true,
                    ) { paidBy = m.id; payerMenu = false }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.md))
                        .background(if (payerDiff == 0L && total > 0) C.EvergreenTint else C.Warning)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (payerDiff == 0L && total > 0) Ic.Check else Ic.Info, null, tint = if (payerDiff == 0L && total > 0) C.Evergreen else C.WarningText, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (total <= 0) str(R.string.enter_an_expense_amount_first)
                        else if (payerDiff == 0L) str(R.string.total_x_is_fully_paid, Money.format(total))
                        else if (payerDiff > 0) str(R.string.x_remaining_to_assign, Money.format(payerDiff))
                        else str(R.string.x_over_total_bill, Money.format(-payerDiff)),
                        style = T.meta.copy(color = if (payerDiff == 0L && total > 0) C.Evergreen else C.WarningText, fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = {
                        if (total > 0 && members.isNotEmpty()) {
                            val parts = splitEqually(total, members.size)
                            members.forEachIndexed { i, m -> payerAmounts[m.id] = Money.toInput(parts[i]) }
                        }
                    }) {
                        Text(stringResource(R.string.split_equally), style = T.labelSmall.copy(color = C.Evergreen))
                    }
                }

                Spacer(Modifier.height(12.dp))
                ListPanel(members, inset = 70.dp) { m, _ ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PersonAvatar(m.name, m.colorIndex, m.isMe, size = 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(if (m.isMe) str(R.string.you) else m.name, style = T.bodyStrong, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        NumberBox(payerAmounts[m.id] ?: "", { payerAmounts[m.id] = it }, prefix = "₹", label = str(R.string.x_paid_field, m.name), width = 120)
                    }
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    stringResource(R.string.done),
                    onClick = { payerMenu = false },
                    enabled = payersValid,
                )
            }
        }
    }

    if (confirmDelete && editing != null && ruleEdit) {
        SplitrDialog(
            onDismiss = { confirmDelete = false },
            title = str(R.string.stop_repeating_x_q, editing.title.capFirst()),
            message = str(R.string.stop_repeating_note),
            icon = Ic.Replay, tone = DialogTone.Danger,
            confirm = str(R.string.stop), onConfirm = { confirmDelete = false; onDelete() },
        )
    } else if (confirmDelete && editing != null) {
        SplitrDialog(
            onDismiss = { confirmDelete = false },
            title = str(R.string.delete_x, editing.title.capFirst()),
            message = str(R.string.x_will_be_removed_and_group, Money.format(editing.amount)),
            icon = Ic.Trash, tone = DialogTone.Danger,
            confirm = str(R.string.delete), onConfirm = { confirmDelete = false; onDelete() },
        )
    }
}

// ---------------------------------------------------------------- The canvas layout's parts

/** "You and Kavya": both faces, and where the two of you stand right now. */
@Composable
private fun FriendCard(data: AppData, groupId: Long, me: app.splitr.data.MemberEntity, friend: app.splitr.data.MemberEntity, modifier: Modifier = Modifier) {
    val net = data.myNet(groupId)
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(horizontal = Space.md, vertical = 12.dp)
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PersonAvatar(me.name, me.colorIndex, true, size = 40.dp)
        Icon(Ic.Exchange, null, tint = C.Muted, modifier = Modifier.padding(horizontal = 6.dp).size(18.dp))
        Avatar(friend.name, friend.colorIndex, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(str(R.string.you_and_x, friend.name), style = T.bodyStrong.copy(fontSize = 14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                when {
                    net > 0 -> str(R.string.x_owes_you_x_right_now, friend.name, Money.format(net))
                    net < 0 -> str(R.string.you_owe_x_x_right_now, friend.name, Money.format(-net))
                    else -> str(R.string.all_square_right_now)
                },
                style = T.small.copy(fontSize = 12.sp, color = C.Muted), maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Three ways to split with one friend, as radio rows in a white card; the line under each says who owes what. */
@Composable
private fun FriendChoices(options: List<Pair<String, String>>, selected: Int, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).selectableGroup()) {
        options.forEachIndexed { i, (title, line) ->
            val on = i == selected
            if (i > 0) Box(Modifier.padding(start = 16.dp).fillMaxWidth().height(1.dp).background(C.Line))
            Row(
                Modifier.fillMaxWidth().selectable(on, role = Role.RadioButton) { onPick(i) }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = T.bodyStrong.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium))
                    Text(line, style = T.small.copy(fontSize = 12.sp, color = if (on) C.MoneyIn else C.Muted))
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    Modifier.size(22.dp).clip(CircleShape).border(if (on) 7.dp else 2.dp, if (on) C.Forest else C.Line, CircleShape),
                )
            }
        }
    }
}

/** Close on the left, then "Adding to" and the group's name; Delete on the right when editing. */
@Composable
private fun AddHeader(editing: Boolean, groupTitle: String, onClose: () -> Unit, onDelete: (() -> Unit)?, rule: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = Space.xs), verticalAlignment = Alignment.CenterVertically) {
        CircleIconButton(Ic.Close, str(R.string.close), onClose)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            Text(str(if (rule) R.string.edit_repeating else if (editing) R.string.editing_in else R.string.adding_to), style = T.small.copy(color = C.Muted))
            Text(groupTitle, style = T.bodyStrong.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (onDelete != null) CircleIconButton(if (rule) Ic.Slash else Ic.Trash, str(if (rule) R.string.stop else R.string.delete_expense), onDelete)
    }
}

/**
 * The amount as the screen's headline: a muted currency sign (tap to change currency) and the
 * figure in 52sp, on a forest underline. Typed on [NumberPad]; it shrinks for long figures.
 */
@Composable
private fun AmountDisplay(text: String, symbol: String, foreign: Boolean, onCurrency: () -> Unit, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val shown = if (text.isEmpty()) "0" else groupDigits(text)
    val figure = when (shown.length) { in 0..7 -> 52.sp; 8, 9 -> 44.sp; else -> 36.sp }
    val line = C.Forest
    Box(modifier, contentAlignment = Alignment.Center) {
        Row(
            Modifier.clickable(interactionSource = null, indication = null, onClick = onTap)
                .drawBehind { drawRect(line, topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 2.dp.toPx()), size = androidx.compose.ui.geometry.Size(size.width, 2.dp.toPx())) }
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                symbol,
                style = T.display.copy(fontSize = if (symbol.length > 2) 20.sp else 28.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, color = if (foreign) C.Evergreen else C.Muted),
                modifier = Modifier.alignByBaseline().clip(RoundedCornerShape(Radius.sm))
                    .clickable(onClickLabel = str(R.string.change_currency), onClick = onCurrency).padding(horizontal = 4.dp),
            )
            Text(
                shown,
                style = T.display.copy(fontSize = figure, fontWeight = FontWeight.Normal, lineHeight = 60.sp, letterSpacing = (-1.5).sp, color = if (text.isEmpty()) C.Faint else C.Ink),
                maxLines = 1,
                modifier = Modifier.alignByBaseline().semantics {
                    contentDescription = str(R.string.amount) + " " + (if (text.isEmpty()) "0" else text)
                    liveRegion = LiveRegionMode.Polite
                },
            )
        }
    }
}

/** "Split equally", "Split by shares"…: the split card's heading. */
private fun modeTitle(mode: SplitMode): String = when (mode) {
    SplitMode.Equal -> str(R.string.split_equally)
    SplitMode.Exact -> str(R.string.split_by_exact)
    SplitMode.Percent -> str(R.string.split_by_percent)
    SplitMode.Shares -> str(R.string.split_by_shares)
    SplitMode.Adjust -> str(R.string.split_with_adjust)
}

/**
 * The white split card: the method and Change on top, then everyone as a face with their share
 * under it (tap a face to leave them out), and who paid at the bottom.
 */
@Composable
private fun SplitPeopleCard(
    data: AppData,
    members: List<MemberEntity>,
    included: Map<Long, Boolean>,
    shares: Map<Long, Long>,
    total: Long,
    mode: SplitMode,
    paidBy: Long,
    multiPayer: Boolean,
    payers: Map<Long, String>,
    heading: String,
    onChange: () -> Unit,
    onToggle: (Long) -> Unit,
    onPayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(C.Surface).padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(heading, style = T.label.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
            Text(
                str(R.string.change), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold),
                modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs))
                    .clickable(role = Role.Button, onClickLabel = str(R.string.change_how_its_split), onClick = onChange).padding(horizontal = 6.dp),
            )
        }
        val chip: @Composable (MemberEntity, Modifier) -> Unit = { m, mod ->
            val on = included[m.id] == true
            val paid = if (multiPayer) (Money.parse(payers[m.id] ?: "") ?: 0L) > 0L else m.id == paidBy
            val name = if (m.isMe) str(R.string.you) else m.name
            PersonChip(
                m.name, m.colorIndex, m.isMe, on,
                share = if (on && total > 0) shares[m.id] ?: 0L else null,
                sub = if (paid) str(R.string.x_paid_label, name) else name,
                onToggle = { onToggle(m.id) }, modifier = mod,
            )
        }
        if (members.size <= 5) {
            Row(Modifier.fillMaxWidth().padding(end = 4.dp)) { members.forEach { m -> chip(m, Modifier.weight(1f)) } }
        } else {
            Row(Modifier.fillMaxWidth().fadingHorizontalScroll()) { members.forEach { m -> chip(m, Modifier.width(68.dp)) } }
        }
        // Who paid, one tap from here
        Box(Modifier.padding(top = 4.dp).fillMaxWidth().height(1.dp).background(C.Line))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(RoundedCornerShape(Radius.xs))
                .clickable(role = Role.Button, onClickLabel = str(R.string.change_who_paid), onClick = onPayer),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val who = if (multiPayer) str(R.string.multiple_payers) else data.displayName(paidBy)
            Text(str(R.string.paid_by_x, who), style = T.meta.copy(color = C.Graphite), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            // Sized in sp, so it grows with the text beside it (C4)
            Icon(Ic.ChevronDown, null, tint = C.Muted, modifier = Modifier.size(with(LocalDensity.current) { 16.sp.toDp() }))
        }
    }
}

/** One person on the split card: face, share, and their name (or "You, paid"). */
@Composable
private fun PersonChip(name: String, colorIndex: Int, isMe: Boolean, on: Boolean, share: Long?, sub: String, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val fade by animateFloatAsState(if (on) 1f else 0.4f, tween(Dur.Short), label = "chipFade")
    Column(
        modifier.clip(RoundedCornerShape(Radius.md))
            .toggleable(on, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.graphicsLayer { alpha = fade }) { PersonAvatar(name, colorIndex, isMe, size = 38.dp) }
        Text(
            if (share != null) Money.format(share) else "—",
            style = T.caption.copy(color = if (on) C.Ink else C.Faint, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            maxLines = 1, modifier = Modifier.padding(top = 4.dp),
        )
        // Two lines when the text is large, so "You, paid" isn't cut to "You, …" (C4)
        // (only where there's a space: a single name is never broken mid-word)
        Text(sub, style = T.caption.copy(color = C.Muted, fontWeight = FontWeight.Normal), maxLines = if (' ' in sub.trim()) 2 else 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

/** "What was it for?" in one white row: the category's icon, the title, and the day (tap to change). */
@Composable
private fun WhatForRow(title: String, onTitle: (String) -> Unit, categoryId: String, day: String, onWhen: () -> Unit, modifier: Modifier = Modifier, fieldModifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    val hint = str(R.string.what_was_it_for)
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface).padding(start = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryTile(categoryId, size = 36)
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = title, onValueChange = onTitle, singleLine = true,
            textStyle = T.body.copy(fontSize = 15.sp, color = C.Ink),
            cursorBrush = SolidColor(C.Evergreen),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = androidx.compose.ui.text.input.ImeAction.Done),
            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.weight(1f).then(fieldModifier).semantics { contentDescription = hint },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (title.isEmpty()) Text(hint, style = T.body.copy(fontSize = 15.sp, color = C.Muted))
                    inner()
                }
            },
        )
        Text(
            day, style = T.meta.copy(color = C.Muted), maxLines = 1,
            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs))
                .clickable(role = Role.Button, onClickLabel = str(R.string.change_date_and_time), onClick = onWhen).padding(horizontal = 8.dp),
        )
    }
}

/**
 * The amount once it's typed (canvas 34a): one white line with the sign, the figure and the
 * currency, and Edit. Tapping it brings the keypad back.
 */
@Composable
private fun AmountLine(text: String, symbol: String, code: String, foreign: Boolean, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val shown = if (text.isEmpty()) "0" else groupDigits(text)
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface)
            .clickable(role = Role.Button, onClickLabel = str(R.string.change_amount), onClick = onEdit)
            .semantics(mergeDescendants = true) { contentDescription = str(R.string.amount) + " " + (if (text.isEmpty()) "0" else text) + " " + code }
            .padding(start = 14.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
            Text(
                symbol, maxLines = 1,
                style = T.display.copy(fontSize = 17.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, color = if (foreign) C.Evergreen else C.Muted),
                modifier = Modifier.alignByBaseline().padding(end = 3.dp),
            )
            Text(
                shown, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = T.display.copy(fontSize = 28.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.8).sp, color = if (text.isEmpty()) C.Faint else C.Ink),
                modifier = Modifier.alignByBaseline().weight(1f, fill = false),
            )
            Text(code, style = T.small.copy(color = C.Muted), maxLines = 1, modifier = Modifier.alignByBaseline().padding(start = 6.dp))
        }
        Icon(Ic.Edit, null, tint = C.Evergreen, modifier = Modifier.size(with(LocalDensity.current) { 14.sp.toDp() }))
        Spacer(Modifier.width(4.dp))
        Text(str(R.string.edit), style = T.label.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold), maxLines = 1)
    }
}

/**
 * The split in two lines (canvas 34a): how it's split and who's in, then who paid. Each opens
 * its sheet: the split sheet (people, method, items) and who paid.
 */
@Composable
private fun SplitSummary(
    members: List<MemberEntity>,
    chosen: List<Long>,
    shares: Map<Long, Long>,
    total: Long,
    mode: SplitMode,
    heading: String,
    payer: MemberEntity?,
    payers: List<MemberEntity>,
    onSplit: () -> Unit,
    onPayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inSplit = members.filter { it.id in chosen }
    val nameOf: (MemberEntity) -> String = { if (it.isMe) str(R.string.you) else it.name }
    val each = if (mode == SplitMode.Equal && total > 0 && inSplit.isNotEmpty()) {
        val amounts = inSplit.map { shares[it.id] ?: 0L }.distinct()
        if (amounts.size == 1) str(R.string.x_each, Money.format(amounts[0])) else str(R.string.about_x_each, Money.format((total + inSplit.size / 2) / inSplit.size))
    } else null
    val who = when {
        inSplit.isEmpty() -> str(R.string.nobody_in_the_split_yet)
        mode == SplitMode.Equal || total <= 0 -> inSplit.joinToString(", ", transform = nameOf)
        else -> inSplit.joinToString(", ") { nameOf(it) + " " + Money.format(shares[it.id] ?: 0L) }
    }
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(C.Surface)) {
        SummaryRow(
            leading = { IconTile(Ic.Users, C.EvergreenTint, C.Evergreen) },
            title = if (each != null) "$heading · $each" else heading, sub = who,
            clickLabel = str(R.string.change_how_its_split), onClick = onSplit,
        )
        Box(Modifier.padding(start = 54.dp).fillMaxWidth().height(1.dp).background(C.Line))
        SummaryRow(
            leading = {
                if (payer != null) PersonAvatar(payer.name, payer.colorIndex, payer.isMe, size = 36.dp)
                else IconTile(Ic.Wallet, C.BrassTint, C.BrassText)
            },
            title = if (payer != null) str(R.string.paid_by_x, nameOf(payer).let { if (payer.isMe) it.lowercase() else it })
                else str(R.string.paid_by_x_people, payers.size),
            sub = if (payer != null) str(R.string.tap_to_change_or_split_who_paid) else payers.joinToString(", ", transform = nameOf),
            clickLabel = str(R.string.change_who_paid), onClick = onPayer,
        )
    }
}

@Composable
private fun SummaryRow(leading: @Composable () -> Unit, title: String, sub: String, clickLabel: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClickLabel = clickLabel, onClick = onClick)
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyStrong, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sub.isNotEmpty()) Text(sub, style = T.meta, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(6.dp))
        Icon(Ic.ChevronRight, null, tint = C.Muted, modifier = Modifier.size(16.dp))
    }
}

/** A 36dp round tile with an icon, as on the Repeat and More details rows. */
@Composable
private fun IconTile(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, ink: Color) {
    Box(Modifier.size(36.dp).clip(CircleShape).background(tint), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(18.dp))
    }
}

/** "More details · Repeat, place, note": opens the rows that most expenses never need. */
@Composable
private fun MoreDetailsRow(open: Boolean, canRepeat: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val turn by animateFloatAsState(if (open) 180f else 0f, tween(Dur.Short), label = "moreTurn")
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface)
            .toggleable(open, role = Role.Button, onValueChange = { onToggle() })
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(Ic.TextLines, C.Stone, C.Muted)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(str(R.string.more_details), style = T.body.copy(color = C.Ink))
            Text(str(if (canRepeat) R.string.repeat_place_note else R.string.place_and_note), style = T.meta)
        }
        Icon(Ic.ChevronDown, null, tint = C.Muted, modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = turn })
    }
}

/** Titles this group keeps using, as chips that fill the title and category in one tap. */
@Composable
private fun RecentTitles(recents: List<app.splitr.data.TripHints.Recent>, onPick: (String, String) -> Unit) {
    val haptics = rememberHaptics()
    Column {
        Text(str(R.string.used_often_in_this_group), style = T.small, modifier = Modifier.padding(top = 12.dp))
        Row(Modifier.fillMaxWidth().padding(top = 8.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            recents.forEach { r ->
                val rCat = Categories.resolve(r.category, r.title).id
                Row(
                    Modifier.clip(RoundedCornerShape(Radius.xs)).background(C.EvergreenTint)
                        .clickable(role = Role.Button) { haptics.tick(); onPick(r.title, rCat) }
                        .heightIn(min = 40.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(CategoryIcons.of(rCat), null, tint = C.Evergreen, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(r.title, style = T.label.copy(color = C.Evergreen), maxLines = 1)
                    Spacer(Modifier.width(4.dp))
                    Text("×${r.count}", style = T.label.copy(color = C.Evergreen.copy(alpha = 0.65f), fontWeight = FontWeight.Medium), maxLines = 1)
                }
            }
        }
    }
}

/** "Category" and four chips (the chosen one in forest), then More for the full list. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryChips(selected: String, quick: List<String>, onPick: (String) -> Unit, onMore: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = rememberHaptics()
    Column(modifier) {
        Text(str(R.string.category), style = T.small.copy(color = C.Muted))
        FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.forEach { id ->
                val sub = Categories.sub(id) ?: return@forEach
                val on = id == selected
                CategoryChip(CategoryIcons.of(id), sub.name, on) { if (!on) { haptics.tick(); onPick(id) } }
            }
            CategoryChip(Ic.Dots, str(R.string.more), false, onMore)
        }
    }
}

@Composable
private fun CategoryChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, on: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radius.sm)
    val fg = if (on) C.OnChip else C.Ink
    Row(
        Modifier.heightIn(min = 40.dp).clip(shape).background(if (on) C.ChipOn else C.Surface)
            .then(if (on) Modifier else Modifier.border(1.dp, C.Line2, shape))
            .selectable(on, role = Role.RadioButton, onClick = onClick)
            .padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = T.label.copy(color = fg), maxLines = 1)
    }
}

/**
 * Splitr's own number pad (for amount entry): 1 to 9, a decimal point, 0 and delete. Hold
 * delete to clear. Keys are plain text on white, 54dp tall (46dp on short screens).
 */
@Composable
private fun NumberPad(decimals: Boolean, onKey: (Char) -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = rememberHaptics()
    val keyHeight = if (LocalConfiguration.current.screenHeightDp < 700) 46.dp else 54.dp
    val keys = listOf('1', '2', '3', '4', '5', '6', '7', '8', '9', if (decimals) '.' else ' ', '0', '<')
    Column(modifier.fillMaxWidth().semantics { contentDescription = str(R.string.number_pad) }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { k ->
                    if (k == ' ') Spacer(Modifier.weight(1f).height(keyHeight))
                    else PadKey(k, keyHeight, Modifier.weight(1f), onClick = { haptics.tick(); onKey(k) }, onLong = if (k == '<') ({ haptics.confirm(); onClear() }) else null)
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun PadKey(k: Char, height: androidx.compose.ui.unit.Dp, modifier: Modifier, onClick: () -> Unit, onLong: (() -> Unit)?) {
    val label = when (k) { '<' -> str(R.string.delete); '.' -> str(R.string.decimal_point); else -> k.toString() }
    Box(
        modifier.height(height).clip(RoundedCornerShape(6.dp))
            .combinedClickable(role = Role.Button, onClickLabel = label, onClick = onClick, onLongClick = onLong)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        if (k == '<') Icon(Ic.Backspace, null, tint = C.Ink, modifier = Modifier.size(24.dp))
        else Text(k.toString(), style = T.display.copy(fontSize = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, color = C.Ink))
    }
}

/**
 * "How to split ₹6,300": its own sheet. The method as a segmented control, what it means, the
 * group-default line, then everyone with their share (or the box to type it), and Use this split.
 */
@Composable
private fun SplitSheet(
    title: String,
    total: Long,
    members: List<MemberEntity>,
    included: SnapshotStateMap<Long, Boolean>,
    values: SnapshotStateMap<Long, String>,
    mode: SplitMode,
    split: SplitResult,
    chosen: List<Long>,
    onMode: (SplitMode) -> Unit,
    onSelectAll: (() -> Unit)?,
    onReset: (() -> Unit)?,
    isDefault: Boolean,
    hasGroupDefault: Boolean,
    onMakeDefault: (() -> Unit)?,
    onClearDefault: () -> Unit,
    onDismiss: () -> Unit,
    onUse: () -> Unit,
    itemsTile: (@Composable () -> Unit)? = null,
) {
    SplitrSheet(
        onDismiss = onDismiss,
        title = if (total > 0) str(R.string.how_to_split_x, Money.format(total)) else str(R.string.how_to_split),
        subtitle = title.trim().capFirst().ifBlank { null },
        icon = Ic.Split,
        footer = {
            Text(
                if (total > 0 && split.ok) str(R.string.adds_up_to_x, Money.format(split.shares.values.sum())) else split.status,
                style = T.meta.copy(color = if (total > 0 && !split.ok) C.EmberText else C.Muted, fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(bottom = Space.xs).semantics { liveRegion = LiveRegionMode.Polite },
            )
            PrimaryButton(str(R.string.use_this_split), onClick = onUse, enabled = total == 0L || split.ok)
        },
    ) {
        SplitMethodPicker(mode, onMode)
        itemsTile?.invoke()
        SplitSummary(mode, total, chosen, values, Modifier.padding(top = 12.dp, bottom = 8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (isDefault) {
                Icon(Ic.Check, null, tint = C.Evergreen, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (mode == SplitMode.Equal) str(R.string.group_default_equally) else str(R.string.group_default_split),
                    style = T.small.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f),
                )
                if (hasGroupDefault) SheetLink(str(R.string.split_equally), onClearDefault)
            } else if (onMakeDefault != null) {
                Text(str(R.string.splitting_like_this_often), style = T.small, modifier = Modifier.weight(1f))
                SheetLink(str(R.string.make_default), onMakeDefault)
            } else Spacer(Modifier.weight(1f))
            if (onSelectAll != null) SheetLink(str(R.string.select_all), onSelectAll)
            else if (onReset != null) SheetLink(str(R.string.reset), onReset)
        }
        // 8dp start + 44dp checkbox + 8dp spacer + 36dp avatar + 12dp spacer = 108dp text start
        ListPanel(members, Modifier.padding(top = 8.dp), inset = 108.dp) { m, _ ->
            val on = included[m.id] == true
            val alpha by animateFloatAsState(if (on) 1f else 0.45f, label = "row")
            val share = split.shares[m.id] ?: 0L
            Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                CheckBox(on, str(R.string.include_x, m.name)) {
                    included[m.id] = !on
                    if (!on && mode == SplitMode.Shares && values[m.id] == null) values[m.id] = "1"
                }
                Spacer(Modifier.width(8.dp))
                PersonAvatar(m.name, m.colorIndex, m.isMe, size = 36.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (m.isMe) str(R.string.you) else m.name, style = T.bodyStrong.copy(color = C.Ink.copy(alpha = alpha)),
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    if (on && mode != SplitMode.Equal && mode != SplitMode.Exact) {
                        Text(Money.format(share), style = T.meta.copy(color = C.Evergreen, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"), maxLines = 1)
                    }
                    if (on && total > 0) ShareMeter(share, total, Modifier.padding(top = 4.dp, end = 4.dp))
                }
                Spacer(Modifier.width(8.dp))
                if (!on) {
                    Text("—", style = AmountStyle.copy(color = C.Faint))
                } else when (mode) {
                    SplitMode.Equal ->
                        if (total == 0L) Text("—", style = AmountStyle.copy(color = C.Faint))
                        else MoneyText(share, AmountStyle.copy(color = C.Ink))
                    SplitMode.Exact -> NumberBox(values[m.id] ?: "", { values[m.id] = it }, prefix = "₹", label = str(R.string.x_amount_field, m.name))
                    SplitMode.Percent -> NumberBox(values[m.id] ?: "", { values[m.id] = it }, suffix = "%", label = str(R.string.x_percent_field, m.name), width = 94)
                    SplitMode.Adjust -> NumberBox(values[m.id] ?: "", { values[m.id] = it }, prefix = "₹", label = str(R.string.x_adjustment_field, m.name), width = 122, signed = true)
                    SplitMode.Shares -> ShareStepper(values[m.id] ?: "1") { values[m.id] = it }
                }
            }
        }
    }
}

@Composable
private fun SheetLink(text: String, onClick: () -> Unit) {
    Text(
        text, style = T.labelSmall.copy(color = C.Evergreen),
        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp),
    )
}

/** One key on the amount pad: a digit, '.', or '<' (delete). Keeps one point, the currency's decimals, and 10 characters. */
internal fun padInput(current: String, key: Char, decimals: Int): String = when {
    key == '<' -> current.dropLast(1)
    key == '.' -> when {
        decimals == 0 || '.' in current -> current
        current.isEmpty() -> "0."
        else -> "$current."
    }
    !key.isDigit() -> current
    else -> {
        val next = if (current == "0") key.toString() else current + key
        val dot = next.indexOf('.')
        if ((dot >= 0 && next.length - dot - 1 > decimals) || next.length > 10) current else next
    }
}

/** "180000.5" → "1,80,000.5": Indian grouping on the whole part, the typed decimals kept as they are. */
internal fun groupDigits(text: String): String {
    val whole = text.substringBefore('.')
    val rest = if ('.' in text) "." + text.substringAfter('.') else ""
    if (whole.length <= 3) return whole.ifEmpty { "0" } + rest
    val last3 = whole.takeLast(3)
    val head = whole.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
    return "$head,$last3$rest"
}

/** The day only, for the chip on the title row: Today, Yesterday, or "Wed, 26 Nov". */
private fun whenDay(at: Long): String = whenLabel(at).substringBefore(", ").let { first ->
    if (first == str(R.string.today) || first == str(R.string.yesterday)) first
    else SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(at))
}

/** Four categories to offer as chips: this group's most used, then common ones. */
internal fun quickCategories(used: List<String>): List<String> {
    val ranked = used.filter { it != Categories.DEFAULT && it != "settle_up" }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key }
    return (ranked + listOf("dining_out", "cabs_rideshare", "hotels_stays", "groceries", "movies_shows")).distinct().take(4)
}

@Composable
internal fun NumberBox(
    value: String, onChange: (String) -> Unit, label: String,
    prefix: String = "", suffix: String = "", width: Int = 112, signed: Boolean = false,
) {
    val isNeg = signed && (value.trim().startsWith("-") || value.trim().startsWith("−"))
    val cleanVal = if (signed) value.trimStart('-', '−', '+') else value

    Row(
        Modifier.width(width.dp).heightIn(min = 44.dp).clip(RoundedCornerShape(Radius.sm)).background(C.Surface)
            .border(1.dp, C.Line2, RoundedCornerShape(Radius.sm)).padding(start = if (signed) 8.dp else 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (signed) {
            Box(
                Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(Radius.xs))
                    .background(if (isNeg) C.EmberTint else C.EvergreenTint)
                    .clickable(role = Role.Button, onClickLabel = str(R.string.toggle_plus_or_minus)) {
                        onChange(if (isNeg) cleanVal else "-${cleanVal}")
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (isNeg) "−₹" else "+₹",
                    style = T.small.copy(fontWeight = FontWeight.Bold, color = if (isNeg) C.EmberText else C.Evergreen),
                )
            }
            Spacer(Modifier.width(4.dp))
        } else if (prefix.isNotEmpty()) {
            Text(prefix, style = T.meta)
        }
        BasicTextField(
            value = cleanVal,
            onValueChange = { v ->
                val stripped = v.trimStart('-', '−', '+')
                val hasNeg = v.startsWith("-") || v.startsWith("−") || isNeg
                val ok = stripped.isEmpty() || stripped.all { it.isDigit() || it == '.' }
                if (ok && stripped.count { it == '.' } <= 1 && stripped.length <= 8) {
                    onChange(if (signed && hasNeg) "-${stripped}" else stripped)
                }
            },
            singleLine = true,
            textStyle = AmountStyle.copy(textAlign = TextAlign.End, color = if (isNeg) C.EmberText else C.Ink),
            cursorBrush = SolidColor(C.Evergreen),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (cleanVal.isEmpty()) Text("0", style = AmountStyle.copy(color = C.Faint, textAlign = TextAlign.End))
                    inner()
                }
            },
        )
        if (suffix.isNotEmpty()) {
            Spacer(Modifier.width(2.dp))
            Text(suffix, style = T.meta)
        }
    }
}

/** − 1 + stepper in half-share steps (kids can be 0.5). */
@Composable
private fun ShareStepper(value: String, onChange: (String) -> Unit) {
    val v = value.toDoubleOrNull() ?: 1.0
    Row(
        Modifier.height(40.dp).clip(RoundedCornerShape(Radius.md)).background(C.Track).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton("−") { onChange(trimNum((v - 0.5).coerceAtLeast(0.0))) }
        AnimatedContent(trimNum(v), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "shares") { t ->
            Text(t, style = AmountStyle, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
        }
        StepButton("+") { onChange(trimNum(v + 0.5)) }
    }
}

@Composable
private fun StepButton(sign: String, onClick: () -> Unit) {
    Box(
        // 40dp disc in a 48dp touch target: it sits right beside the value field
        Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).background(C.Surface)
            .border(1.dp, C.Line, CircleShape)
            .clickable(role = Role.Button, onClickLabel = if (sign == "+") str(R.string.more_shares) else str(R.string.fewer_shares), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(sign, style = T.amountSmall.copy(fontFamily = Sans)) }
}

@Composable
private fun CheckBox(checked: Boolean, description: String, onToggle: () -> Unit) {
    val bg by animateColorAsState(if (checked) C.BrandFill else Color.Transparent, label = "chk")
    val pop by animateFloatAsState(if (checked) 1f else 0.6f, spring(dampingRatio = 0.45f, stiffness = 500f), label = "chkpop")
    // toggleable, so TalkBack reads "checked" / "not checked"
    Box(
        Modifier.minimumInteractiveComponentSize().size(48.dp).toggleable(value = checked, role = Role.Checkbox) { onToggle() }.semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(24.dp).clip(RoundedCornerShape(Radius.xs)).background(bg)
                .border(2.dp, if (checked) C.BrandFill else C.Muted.copy(alpha = 0.6f), RoundedCornerShape(Radius.xs)),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(Ic.Check, null, tint = C.OnBrand, modifier = Modifier.size(14.dp).scale(pop))
        }
    }
}

private fun whenLabel(at: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = at }
    val time = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Date(at))
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) && now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    now.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) && now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    val day = when {
        sameDay -> str(R.string.today)
        yesterday -> str(R.string.yesterday)
        else -> SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(at))
    }
    return "${day}, ${time}"
}

/** Shared by the category and group-type pickers so every tile in a grid is the same size. */
internal val PickerTileHeight = 92.dp

/**
 * "Choose a category" (the canvas): a search box ("rent", "petrol"), the categories this group used
 * last, a row of tabs for the main headings, and a grid of icon tiles. Under All the tiles keep
 * their headings; a tab or a search shows one flat grid. The chosen tile is forest with a honey icon.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPickerDialog(selected: String, recent: List<String>, groupName: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val columns = if (LocalDensity.current.fontScale > 1.3f) 3 else 4
    var query by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableStateOf("") } // "" = All, else a main id
    val q = query.trim()
    // A search matches names, and the words Splitr already knows ("petrol" finds Fuel)
    val found: List<Categories.Sub>? = if (q.isEmpty()) null else {
        val guess = CategoryGuess.of(q)?.let { Categories.sub(it) }
        (listOfNotNull(guess) + Categories.allSubs.filter { it.name.contains(q, ignoreCase = true) || Categories.main(it.mainId)?.name?.contains(q, ignoreCase = true) == true })
            .distinctBy { it.id }
    }
    // Nothing picked yet: the brand's green tag, like other sheets; once picked, that category's
    // disc and a "Now: Dining out" line (v1.30)
    val picked = selected != Categories.DEFAULT
    SplitrSheet(
        onDismiss = onDismiss, title = stringResource(R.string.choose_a_category),
        subtitle = if (picked) str(R.string.now_x, Categories.sub(selected)?.name ?: "") else null,
        icon = if (picked) CategoryIcons.of(selected) else CategoryIcons.Uncategorized, iconTint = if (picked) C.categoryColor(selected) else C.Evergreen,
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface).padding(horizontal = Space.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ic.Search, null, tint = C.Muted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(stringResource(R.string.search_like_rent_or_petrol), style = T.body.copy(color = C.Muted), maxLines = 1)
                    androidx.compose.foundation.text.BasicTextField(
                        query, { query = it.take(40) }, singleLine = true,
                        textStyle = T.body.copy(color = C.Ink),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(C.Evergreen),
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = str(R.string.search_categories) },
                    )
                }
                if (query.isNotEmpty()) Box(
                    Modifier.minimumInteractiveComponentSize().clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.clear)) { query = "" },
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Close, str(R.string.clear), tint = C.Muted, modifier = Modifier.size(16.dp)) }
            }
            if (found == null) {
                if (recent.isNotEmpty()) {
                    Text(str(R.string.recent_in_x, groupName), style = T.small.copy(color = C.Muted), modifier = Modifier.padding(top = 14.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recent.forEach { id -> Categories.sub(id)?.let { sub -> SelectChip(sub.name, id == selected, { onPick(id) }) } }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp).fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectChip(str(R.string.all), tab == "", { tab = "" })
                    Categories.mains.forEach { m -> SelectChip(m.short, tab == m.id, { tab = m.id }) }
                }
            }
            val sections: List<Pair<String?, List<Categories.Sub>>> = when {
                found != null -> listOf(null to found)
                tab.isEmpty() -> Categories.mains.map { it.name to it.subs }
                else -> listOf(null to Categories.main(tab)?.subs.orEmpty())
            }
            if (found != null && found.isEmpty()) Text(
                str(R.string.no_category_matches_x, q), style = T.body.copy(color = C.Muted),
                modifier = Modifier.padding(top = 24.dp),
            )
            sections.forEach { (heading, subs) ->
                if (heading != null) Text(heading, style = T.small.copy(color = C.Muted, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(top = 18.dp))
                subs.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { sub -> CategoryTile(sub, sub.id == selected, Modifier.weight(1f)) { onPick(sub.id) } }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CategoryTile(sub: Categories.Sub, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(Radius.md)).clickable(role = Role.RadioButton, onClickLabel = sub.name, onClick = onClick)
            .semantics { selected = on }.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The category's own colour disc, as in every list; the chosen one gets a tick on its corner
        Box {
            val tone = C.categoryColor(sub.id)
            Box(Modifier.size(52.dp).clip(CircleShape).background(tone.copy(alpha = 0.11f)), contentAlignment = Alignment.Center) {
                Icon(CategoryIcons.of(sub.id), null, tint = tone, modifier = Modifier.size(24.dp))
            }
            if (on) Box(
                Modifier.align(Alignment.TopEnd).offset(x = 3.dp, y = (-3).dp).size(20.dp).clip(CircleShape).background(C.Porcelain).padding(2.dp)
                    .clip(CircleShape).background(C.BrandFill),
                contentAlignment = Alignment.Center,
            ) { Icon(Ic.Check, null, tint = C.OnBrand, modifier = Modifier.size(11.dp)) }
        }
        Text(
            sub.name, style = T.small.copy(fontSize = 12.sp, color = C.Ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp),
        )
    }
}

// defaultSplitJson and parseDefaultSplit live in data/Model.kt (tested there)

// ---------------------------------------------------------------- Previews

@SplitrPreviews
@Composable
private fun AddExpensePreview() = SplitrTheme {
    AddExpenseScreen(PreviewData.data, PreviewData.GROUP_ID, editing = null, onClose = {}, onDelete = {}, onSave = { _, _ -> })
}
