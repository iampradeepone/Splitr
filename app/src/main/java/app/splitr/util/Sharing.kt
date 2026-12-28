package app.splitr.util

import app.splitr.str
import app.splitr.R
import app.splitr.pluralStr
import app.splitr.ui.components.CategoryIcons
import app.splitr.ui.components.GroupPresetIcons
import app.splitr.ui.components.Ic
import app.splitr.ui.components.Notices
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.graphics.PathParser
import app.splitr.data.AppData
import app.splitr.data.Categories
import app.splitr.data.Currencies
import app.splitr.data.Money
import app.splitr.data.Profile
import app.splitr.data.Transfer
import app.splitr.data.capFirst
import app.splitr.data.initialsOf
import app.splitr.data.mainCategory
import app.splitr.data.plural
import app.splitr.data.sub
import app.splitr.ui.theme.C
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Whole percentages that add up to 100: each is rounded down, then the points left over go to the
 * largest remainders. All zero when there is nothing to share out.
 */
internal fun wholePercents(amounts: List<Long>): List<Int> {
    val total = amounts.sum()
    if (total <= 0L) return amounts.map { 0 }
    val floors = amounts.map { (it * 100 / total).toInt() }
    val extra = amounts.indices.sortedByDescending { amounts[it] * 100 % total }.take((100 - floors.sum()).coerceAtLeast(0)).toSet()
    return floors.mapIndexed { i, p -> if (i in extra) p + 1 else p }
}

/** Numbers behind every report format, computed once. */
class Report(val data: AppData, val groupId: Long) {
    val group = data.group(groupId)
    val name = group?.let { data.titleOf(it) } ?: str(R.string.group)
    val expenses = data.expensesOf(groupId).sortedBy { it.createdAt }
    val members = data.membersOf(groupId)
    val total = expenses.sumOf { it.amount }
    val perPerson = if (members.isEmpty()) 0L else total / members.size
    val settle = data.simplifiedDebts(groupId)
    val raw = data.rawDebts(groupId)
    /** Spend per top-level category id ("food_drink"…), largest first. */
    val categories = expenses.groupBy { it.mainCategory.id }.mapValues { (_, l) -> l.sumOf { it.amount } }.toList().sortedByDescending { it.second }
    fun catName(id: String): String = Categories.main(id)?.name ?: str(R.string.other)
    fun catShort(id: String): String = Categories.main(id)?.short ?: str(R.string.other)
    /** Each category's part of the total, in the order of [categories]: rounded so they add up to 100. */
    val categoryPercents: List<String> = wholePercents(categories.map { it.second }).mapIndexed { i, p -> if (p == 0 && categories[i].second > 0) "<1%" else "$p%" }
    val net = data.netBalances(groupId)
    val paid = members.associate { m -> m.id to expenses.sumOf { e -> data.payersOf(e)[m.id] ?: 0L } }
    val share = members.associate { m -> m.id to expenses.sumOf { e -> data.sharesOf(e.id).filter { it.memberId == m.id }.sumOf { it.amount } } }

    /** Real names in reports (not "You"), because the reader is someone else. */
    fun nameOf(id: Long): String = data.member(id)?.name ?: str(R.string.someone).ifEmpty { "Someone" }
    fun colorOf(id: Long): Int = data.member(id)?.colorIndex ?: 0

    fun payerSummary(expense: app.splitr.data.ExpenseEntity): String {
        val payers = data.payersOf(expense)
        return when {
            payers.size <= 1 -> nameOf(expense.paidBy)
            payers.size == 2 -> {
                val names = payers.keys.map { nameOf(it) }
                "${names[0]} & ${names[1]}"
            }
            else -> "${nameOf(expense.paidBy)} + ${payers.size - 1}"
        }
    }

    /** The group, if it's a trip with its dates set: a report then says the same dates as the trip's page. */
    val dated = group?.takeIf { app.splitr.data.GroupPresets.isTrip(it) && it.tripStart > 0L && it.tripEnd >= it.tripStart }

    /** The trip's own dates, else the first expense to the last. */
    val dateRange: String
        get() {
            if (expenses.isEmpty()) return str(R.string.no_expenses_yet)
            val a = Calendar.getInstance().apply { timeInMillis = dated?.tripStart ?: expenses.first().createdAt }
            val b = Calendar.getInstance().apply { timeInMillis = dated?.tripEnd ?: expenses.last().createdAt }
            val full = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
            return when {
                a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR) -> full.format(a.time)
                a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.MONTH) == b.get(Calendar.MONTH) ->
                    "${a.get(Calendar.DAY_OF_MONTH)} – ${full.format(b.time)}"
                else -> "${if (a.get(Calendar.YEAR) == b.get(Calendar.YEAR)) SimpleDateFormat("d MMM", Locale.getDefault()).format(a.time) else full.format(a.time)} – ${full.format(b.time)}"
            }
        }
}

/** Everything that leaves the app goes through Android's own share sheet (WhatsApp, Telegram, Gmail, SMS…). */
object Sharing {

    private fun sharedDir(context: Context) = File(context.cacheDir, "shared").apply { mkdirs() }

    private fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file)

    fun shareText(context: Context, text: String, title: String = str(R.string.share_via)) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        start(context, Intent.createChooser(send, title))
    }

    /**
     * Sends [text] (and [image], if any) straight to the app [pkg] (WhatsApp, say); when that app
     * isn't installed, opens the usual share sheet instead.
     */
    fun sendTo(context: Context, pkg: String?, text: String, image: File?, title: String) {
        val direct = pkg != null && runCatching { context.packageManager.getPackageInfo(pkg, 0) }.isSuccess
        if (!direct) {
            if (image != null) shareFile(context, image, "image/png", text = text, title = title) else shareText(context, text, title)
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            setPackage(pkg)
            putExtra(Intent.EXTRA_TEXT, text)
            if (image != null) {
                val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".files", image)
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else type = "text/plain"
        }
        runCatching { context.startActivity(intent) }.onFailure {
            if (image != null) shareFile(context, image, "image/png", text = text, title = title) else shareText(context, text, title)
        }
    }

    /** Opens the messages app with [text] ready to send. */
    fun sendSms(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:")).putExtra("sms_body", text)
        runCatching { context.startActivity(intent) }.onFailure { shareText(context, text) }
    }

    fun shareFile(context: Context, file: File, mime: String, text: String? = null, title: String = str(R.string.share)) {
        val uri = uriFor(context, file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            if (text != null) putExtra(Intent.EXTRA_TEXT, text)
            clipData = ClipData.newRawUri(file.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        start(context, Intent.createChooser(send, title))
    }

    private fun start(context: Context, intent: Intent) {
        try {
            if (context !is android.app.Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Notices.error(str(R.string.no_app_can_share_this))
        }
    }

    /**
     * Sends the group as a .splitr.json file, with a message that says what the file is and
     * how to open it, so it makes sense in a chat even to someone new to Splitr.
     */
    fun shareGroupFile(context: Context, groupName: String, json: String, members: Int = 0, expenses: Int = 0) {
        val file = File(sharedDir(context), "${slug(groupName)}.splitr.json")
        file.writeText(json)
        shareFile(context, file, "application/json", text = groupFileMessage(groupName, file.name, members, expenses), title = str(R.string.send_group_file))
    }

    fun groupFileMessage(groupName: String, fileName: String, members: Int, expenses: Int): String = buildString {
        appendLine(str(R.string.x_splitr_group_file, groupName))
        val counts = listOfNotNull(
            members.takeIf { it > 0 }?.let { if (it == 1) str(R.string.n_1_member) else "${it} members" },
            expenses.takeIf { it > 0 }?.let { if (it == 1) str(R.string.n_1_expense) else "${it} expenses" },
        )
        if (counts.isNotEmpty()) appendLine(str(R.string.x_with_every_payment_so_far, counts.joinToString(" · ")))
        appendLine()
        appendLine(str(R.string.this_file_has_the_whole_group))
        appendLine()
        appendLine(str(R.string.how_to_open_it))
        appendLine(str(R.string.n_1_save_the_attached_file_x, fileName))
        appendLine(str(R.string.n_2_open_splitr_groups_tab_tap))
        appendLine(str(R.string.n_3_tap_choose_group_file_pick))
        appendLine()
        appendLine(str(R.string.already_in_the_group_importing_it))
        appendLine(str(R.string.no_splitr_yet_install_it_first))
        appendLine()
        append(str(R.string.sent_via_splitr_no_cloud_no))
    }

    /** Sends the small file that removes a deleted group from friends' phones (they're asked first). */
    fun shareDeletionNotice(context: Context, groupName: String, json: String) {
        val file = File(sharedDir(context), "${slug(groupName)}-deleted.splitr.json")
        file.writeText(json)
        val text = buildString {
            appendLine(str(R.string.x_was_deleted_in_splitr, groupName))
            appendLine()
            appendLine(str(R.string.to_remove_it_from_your_phone))
            appendLine(str(R.string.splitr_will_ask_before_removing_anything))
            appendLine()
            append(str(R.string.sent_via_splitr))
        }
        shareFile(context, file, "application/json", text = text, title = str(R.string.tell_the_group))
    }

    private fun slug(s: String) = s.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "group" }

    /** A standard UPI deep link. Any UPI app opens it with the amount filled in. */
    fun upiLink(upi: String, payeeName: String, amountPaise: Long, note: String): String = UpiLinks.link(upi, payeeName, amountPaise, note)

    // ------------------------------------------------------------ Text

    fun reportText(data: AppData, groupId: Long): String {
        val r = Report(data, groupId)
        return buildString {
            appendLine(r.name)
            appendLine(str(R.string.expense_report_x, r.dateRange))
            appendLine()
            appendLine("${str(R.string.total_spent_2)}  ${Money.format(r.total)}")
            appendLine("${pluralStr(R.plurals.n_expenses, r.expenses.size)} · ${pluralStr(R.plurals.n_people, r.members.size)}")
            if (r.members.isNotEmpty()) appendLine("${str(R.string.report_average_per_person)}  ${Money.format(r.perPerson)}")
            appendLine()
            if (r.settle.isEmpty()) appendLine(str(R.string.everyone_is_settled_up)) else {
                appendLine(str(R.string.report_suggested_payments))
                r.settle.forEach { appendLine("• ${r.nameOf(it.from)} → ${r.nameOf(it.to)}  ${Money.format(it.amount)}") }
            }
            if (r.categories.isNotEmpty()) {
                appendLine()
                appendLine(str(R.string.spending_by_category_3))
                r.categories.forEachIndexed { i, (cat, v) ->
                    appendLine("• ${r.catName(cat)}  ${Money.format(v)} (${r.categoryPercents[i]})")
                }
            }
            appendLine()
            appendLine(str(R.string.member_breakdown))
            r.members.sortedByDescending { r.paid[it.id] ?: 0 }.forEach { m ->
                appendLine("• " + str(R.string.x_paid_x_share_x, m.name, Money.format(r.paid[m.id] ?: 0), Money.format(r.share[m.id] ?: 0)).trimStart())
            }
            appendLine()
            append(str(R.string.made_with_splitr))
        }
    }

    /**
     * The UPI part of a message. Chat apps don't make upi:// links tappable, so the text shows the UPI ID
     * plainly (easy to copy into any UPI app) and the attached card carries a QR code that opens the payment.
     */
    fun upiBlock(upi: String, amountPaise: Long?): String = buildString {
        appendLine(if (amountPaise != null) str(R.string.pay_x_via_upi, Money.format(amountPaise)) else str(R.string.pay_via_upi))
        appendLine(str(R.string.upi_id_x, upi))
        append(str(R.string.copy_this_upi_id_into_gpay))
    }

    internal fun settledMemberNames(data: AppData, groupId: Long, payments: List<Transfer>): List<String> {
        val r = Report(data, groupId)
        val involved = (payments + r.settle).flatMap { listOf(it.from, it.to) }.toSet()
        return r.members.filter { it.id !in involved && (r.net[it.id] ?: 0L) == 0L }.map { it.name }
    }

    /** One message for the group chat listing every pending payment. */
    fun remindAllText(data: AppData, groupId: Long, payments: List<Transfer>, profile: Profile): String {
        val r = Report(data, groupId)
        val me = data.me(groupId)
        val allPayments = (payments + r.settle.filter { it.from == me?.id }).distinct()
        val square = settledMemberNames(data, groupId, allPayments)
        return buildString {
            appendLine(str(R.string.x_settlement_summary, r.name))
            appendLine()
            appendLine(str(R.string.hi_everyone_across_x_x_x, r.expenses.size, if (r.expenses.size == 1) "expense" else "expenses", Money.format(r.total)))
            appendLine()
            allPayments.forEachIndexed { i, t ->
                val n = if (i < 9) "${i + 1}\uFE0F\u20E3" else "•"
                appendLine("${n} ${r.nameOf(t.from)} → ${r.nameOf(t.to)}  *${Money.format(t.amount)}*")
            }
            if (square.isNotEmpty()) {
                appendLine()
                appendLine(str(R.string.x_x_already_settled_up, joinNames(square), if (square.size == 1) "is" else "are"))
            }
            val toMe = allPayments.filter { it.to == me?.id }.sumOf { it.amount }
            if (toMe > 0 && profile.upi.isNotBlank()) {
                appendLine()
                appendLine(upiBlock(profile.upi, null))
            }
            if (r.raw.size >= allPayments.size && allPayments == r.settle) {
                appendLine()
                appendLine(str(R.string.simplified_to_just_x_x_please, allPayments.size, if (allPayments.size == 1) "payment" else "payments"))
            }
            appendLine()
            append(str(R.string.sent_via_splitr_splitting_bills_not))
        }
    }

    private fun joinNames(names: List<String>): String = when (names.size) {
        0 -> ""
        1 -> names[0]
        else -> names.dropLast(1).joinToString(", ") + " and " + names.last()
    }

    /** The invite message that goes with the Splitr card. */
    /**
     * The message that goes with an invite (canvas 32a): a few lines in the sender's own voice, that
     * still make sense if the picture is dropped.
     */
    fun appInviteText(): String = str(R.string.invite_message, DOWNLOAD_URL)

    /** Where friends get the app: the release APK in the public repo (a plain link; Splitr itself never goes online). */
    const val DOWNLOAD_URL = "https://github.com/iampradeepone/Splitr/raw/main/releases/Splitr.apk"
    /** The repo's page, short enough for the invite card. */
    const val HOME_SHORT = "github.com/iampradeepone/Splitr"

    /** Invites a friend to Splitr: a card from [myName] (canvas 32a), plus the message above. */
    fun shareApp(context: Context, myName: String) {
        val img = runCatching { appCard(context, myName) }.getOrNull()
        if (img != null) shareFile(context, img, "image/png", text = appInviteText(), title = str(R.string.invite_to_splitr))
        else shareText(context, appInviteText(), str(R.string.invite_to_splitr))
    }

    /**
     * The invite card, 1080×1350 so chats show it whole: the inviter's initials in the app's seal on
     * the forest, "Splitting bills, not friendships.", three promises, and where to get the app.
     */
    private fun appCard(context: Context, myName: String): File {
        val f = Fonts()
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawForest(c, w, h)
        val mid = w / 2f
        val side = 96f
        val room = w - 2 * side
        val first = myName.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

        // Who it's from: their initials, sealed
        drawSeal(c, mid, 236f, 150f, HONEY_LINE, INK)
        c.drawCircle(mid, 236f, 74f, fill(BRASS))
        val ini = paint(f.interMedium, 54f, INK).apply { textAlign = Paint.Align.CENTER }
        c.drawText(if (first.isEmpty()) "S" else initialsOf(myName), mid, 236f - (ini.descent() + ini.ascent()) / 2, ini)
        val from = paint(f.inter, 38f, ON_INK_MUTED).apply { textAlign = Paint.Align.CENTER }
        c.drawText(fit(if (first.isEmpty()) str(R.string.invite_card_from_friend) else str(R.string.invite_card_from, first), from, room), mid, 458f, from)
        c.drawText(fit(str(R.string.invite_card_from_2), from, room), mid, 508f, from)

        // The line
        val head = paint(f.grotesk, 84f, PORCELAIN).apply { textAlign = Paint.Align.CENTER; letterSpacing = -0.03f }
        c.drawText(str(R.string.invite_card_head_1), mid, 640f, head)
        c.drawText(str(R.string.invite_card_head_2), mid, 740f, head)
        drawStarRule(c, mid - 230f, mid + 230f, 816f, ON_INK_LINE, BRASS)

        // Three promises, each with a honey line icon on a glass disc, set as one centred block
        val promises = listOf(
            R.string.invite_card_point_1 to listOf("M5 12.5L10 17L19 7"),
            R.string.invite_card_point_2 to listOf("M7 8H18L15 5", "M17 16H6L9 19"),
            R.string.invite_card_point_3 to listOf("M12 3a9 9 0 1 0 0.01 0Z", "M5.6 5.6L18.4 18.4"),
        )
        val point = paint(f.inter, 36f, PORCELAIN)
        val block = minOf(room, 92f + promises.maxOf { point.measureText(str(it.first)) })
        val x = mid - block / 2
        val icon = stroke(BRASS, 1.8f)
        var y = 908f
        promises.forEach { (text, paths) ->
            c.drawCircle(x + 32f, y, 32f, fill(GLASS))
            c.save(); c.translate(x + 32f - 18f, y - 18f); c.scale(1.5f, 1.5f)
            paths.forEach { c.drawPath(PathParser.createPathFromPathData(it), icon) }
            c.restore()
            c.drawText(fit(str(text), point, block - 92f), x + 92f, y + 13f, point)
            y += 92f
        }

        // Where to get the app, with the mark beside the name
        c.drawRect(side, 1176f, w - side, 1178f, fill(ON_INK_LINE))
        val name = paint(f.interMedium, 34f, PORCELAIN)
        val nameW = name.measureText(str(R.string.app_name))
        drawLogo(c, mid - (nameW + 62f) / 2 - 8f, 1200f, 64f)
        c.drawText(str(R.string.app_name), mid - (nameW + 62f) / 2 + 62f, 1244f, name)
        val ask = str(R.string.invite_card_get, HOME_SHORT)
        val askPaint = paint(f.inter, 30f, ON_INK_MUTED).shrinkFor(ask, room).apply { textAlign = Paint.Align.CENTER }
        c.drawText(ask, mid, 1298f, askPaint)
        return savePng(context, bmp, "splitr-invite.png")
    }

    /** Shares a trip's wrap-up as an image, the same card the app shows, made for the group's chat. */
    fun shareTripWrap(context: Context, data: AppData, groupId: Long, wrap: app.splitr.data.TripHints.Wrap) {
        val group = data.group(groupId) ?: return
        val img = runCatching { tripWrapCard(context, data, groupId, wrap) }.getOrNull()
        val text = str(R.string.wrap_share_text, group.name, Money.format(wrap.total), pluralStr(R.plurals.n_days, wrap.days))
        if (img != null) shareFile(context, img, "image/png", text = text, title = str(R.string.share_wrap_up))
        else shareText(context, text, str(R.string.share_wrap_up))
    }

    /**
     * The trip's wrap-up as a picture, laid out like the app's page: the seal with the trip's icon, the
     * total, a bar for each day, the biggest spend and day, and who paid what. Real names, never "You".
     */
    private fun tripWrapCard(context: Context, data: AppData, groupId: Long, wrap: app.splitr.data.TripHints.Wrap): File {
        val r = Report(data, groupId)
        val f = Fonts()
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawForest(c, w, h)
        val left = 88f
        val right = w - left
        val mid = w / 2f

        drawSeal(c, mid, 150f, 108f, HONEY_LINE, INK)
        c.drawCircle(mid, 150f, 53f, fill(BRASS))
        r.group?.let { g -> drawIcon(c, GroupPresetIcons.of(app.splitr.data.GroupPresets.resolve(g.icon, g.name).id), mid, 150f, 53f, INK) }

        val centred = paint(f.inter, 34f, ON_INK_MUTED).apply { textAlign = Paint.Align.CENTER }
        c.drawText(fit(str(R.string.x_wrapped, r.name), centred, right - left), mid, 314f, centred)
        drawMoney(c, Money.format(wrap.total), mid, 434f, f.inter, 124f, PORCELAIN, Paint.Align.CENTER, right - left)
        val line = str(R.string.n_days_n_people_each_a_day, pluralStr(R.plurals.n_days, wrap.days), pluralStr(R.plurals.n_people, wrap.people), Money.format(wrap.perPersonPerDay))
        c.drawText(line, mid, 490f, paint(f.inter, 31f, ON_INK_MUTED).shrinkFor(line, right - left).apply { textAlign = Paint.Align.CENTER })

        // A bar for each day, the dearest in honey with its amount on top
        val days = app.splitr.data.TripHints.days(r.expenses, tripStart = r.dated?.tripStart ?: 0L, tripEnd = r.dated?.tripEnd ?: 0L)
        val top = days.maxByOrNull { it.total }
        if (top != null && top.total > 0L) {
            val base = 738f
            val tall = 142f
            val gap = when { days.size <= 8 -> 18f; days.size <= 20 -> 7f; else -> 2f }
            val bar = (right - left - gap * (days.size - 1)) / days.size
            val dayName = paint(f.inter, 25f, ON_INK_MUTED).apply { textAlign = Paint.Align.CENTER }
            days.forEachIndexed { i, d ->
                val x = left + i * (bar + gap)
                val high = if (d.total <= 0L) 6f else tall * (d.total.toFloat() / top.total).coerceIn(0.06f, 1f)
                val round = minOf(8f, bar / 2, high / 2)
                val tint = when { d === top -> BRASS; d.total <= 0L -> 0x4DA8DDCF; else -> 0x8CA8DDCF.toInt() }
                c.drawRoundRect(RectF(x, base - high, x + bar, base), round, round, fill(tint))
                if (d === top) {
                    val amount = Money.format(Math.round(d.total / 100.0) * 100L)
                    val p = paint(f.interMedium, 28f, BRASS)
                    val tw = p.measureText(amount)
                    c.drawText(amount, (x + bar / 2 - tw / 2).coerceIn(left, right - tw), base - high - 16f, p)
                }
                if (days.size <= 8) c.drawText(SimpleDateFormat("EEE", Locale.getDefault()).format(Date(d.start)), x + bar / 2, base + 40f, dayName)
            }
            if (days.size > 8) {
                val ends = SimpleDateFormat("d MMM", Locale.getDefault())
                c.drawText(ends.format(Date(days.first().start)), left, base + 40f, paint(f.inter, 25f, ON_INK_MUTED))
                c.drawText(ends.format(Date(days.last().start)), right, base + 40f, paint(f.inter, 25f, ON_INK_MUTED).apply { textAlign = Paint.Align.RIGHT })
            }
        }

        // The two highlights
        var y = 808f
        fun highlight(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, amount: Long) {
            c.drawRect(left, y, right, y + 2f, fill(ON_INK_LINE))
            c.drawCircle(left + 36f, y + 56f, 36f, fill(GLASS))
            drawIcon(c, icon, left + 36f, y + 56f, 34f, PORCELAIN)
            val aw = drawMoney(c, Money.format(amount), right, y + 68f, f.inter, 36f, PORCELAIN, Paint.Align.RIGHT, 330f)
            c.drawText(label, left + 98f, y + 46f, paint(f.inter, 25f, ON_INK_MUTED))
            val vp = paint(f.interMedium, 32f, PORCELAIN)
            c.drawText(fit(value, vp, right - aw - 28f - left - 98f), left + 98f, y + 86f, vp)
            y += 114f
        }
        r.expenses.maxByOrNull { it.amount }?.let { highlight(CategoryIcons.of(it.sub.id), str(R.string.biggest_spend), it.title.trim(), it.amount) }
        wrap.biggestDay?.let {
            val day = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(it.start))
            highlight(Ic.Calendar, str(R.string.biggest_day), str(R.string.weekday_day_x, day, it.index), it.total)
        }
        c.drawRect(left, y, right, y + 2f, fill(ON_INK_LINE))

        // Who paid what: up to five faces, the rest counted together
        c.drawText(str(R.string.who_paid_what), left, y + 46f, paint(f.inter, 25f, ON_INK_MUTED))
        y += 60f
        val paid = r.paid.filter { it.value > 0 }.toList().sortedByDescending { it.second }
        val faces = if (paid.size > 5) paid.take(4) else paid
        val slots = faces.size + if (paid.size > 5) 1 else 0
        if (slots > 0) {
            val slot = (right - left) / slots
            fun under(name: String, amount: Long, cx: Float) {
                val np = paint(f.inter, 24f, ON_INK_MUTED).apply { textAlign = Paint.Align.CENTER }
                c.drawText(fit(name, np, slot - 12f), cx, y + 124f, np)
                drawMoney(c, Money.format(Math.round(amount / 100.0) * 100L), cx, y + 158f, f.interMedium, 27f, PORCELAIN, Paint.Align.CENTER, slot - 12f)
            }
            faces.forEachIndexed { i, (id, amount) ->
                val cx = left + slot * (i + 0.5f)
                drawAvatar(c, cx, y + 58f, 34f, r.nameOf(id), r.colorOf(id), f.interMedium, ring = GLASS)
                under(r.nameOf(id), amount, cx)
            }
            if (paid.size > 5) {
                val cx = left + slot * (faces.size + 0.5f)
                c.drawCircle(cx, y + 58f, 34f, fill(GLASS))
                val more = paint(f.interMedium, 26f, PORCELAIN).apply { textAlign = Paint.Align.CENTER }
                c.drawText("+${paid.size - 4}", cx, y + 67f, more)
                under(str(R.string.others), paid.drop(4).sumOf { it.second }, cx)
            }
        }
        c.drawText(str(R.string.made_with_splitr), mid, h - 32f, paint(f.inter, 24f, ON_INK_MUTED).apply { textAlign = Paint.Align.CENTER })
        return savePng(context, bmp, "splitr-trip-wrap.png")
    }

    /**
     * A personal payment card for one reminder, drawn as the app's paper receipt: who pays whom, how much,
     * and (when a UPI ID is given) a QR code that any UPI app scans straight into a filled-in payment.
     */
    fun paymentCard(
        context: Context, groupName: String, fromName: String, toName: String, amountPaise: Long, upi: String?, payeeName: String,
        fromColor: Int = 0, toColor: Int = 1,
    ): File? = runCatching {
        val f = Fonts()
        val w = 1080
        val paperTop = 170f
        val paperBottom = if (upi != null) 1230f else 830f
        val h = (paperBottom + 120f).toInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        drawForest(c, w, h)
        val paper = RectF(84f, paperTop, w - 84f, paperBottom)
        c.drawPath(tornPaper(paper), fill(PORCELAIN))
        val left = 148f
        val right = w - left
        val mid = w / 2f

        // The seal, stamped over the paper's top edge
        c.drawCircle(mid, paperTop, 122f, fill(PORCELAIN))
        drawSeal(c, mid, paperTop, 110f, SEAL_LINE, PORCELAIN)
        c.drawCircle(mid, paperTop, 54f, fill(INK))
        drawLogo(c, mid - 43f, paperTop - 43f, 86f)

        c.drawText(str(R.string.payment_reminder), mid, 348f, paint(f.inter, 32f, MUTED).apply { textAlign = Paint.Align.CENTER })
        drawMoney(c, Money.format(amountPaise), mid, 468f, f.inter, 118f, INK, Paint.Align.CENTER, right - left)

        // Who pays whom, face to face
        val apart = 210f
        val names = paint(f.interMedium, 32f, INK).apply { textAlign = Paint.Align.CENTER }
        listOf(Triple(fromName, fromColor, mid - apart), Triple(toName, toColor, mid + apart)).forEach { (name, color, x) ->
            drawAvatar(c, x, 566f, 44f, name, color, f.interMedium)
            c.drawText(fit(name, names, 2 * apart - 40f), x, 654f, names)
        }
        drawArrow(c, mid - 70f, mid + 70f, 566f, MONEY_IN, 4f)

        drawDashes(c, left, right, 700f, PAPER_LINE)
        val label = paint(f.inter, 29f, MUTED)
        c.drawText(str(R.string.reminder_card_for), left, 762f, label)
        val value = paint(f.interMedium, 31f, INK)
        val forWhat = fit(groupName, value, right - left - label.measureText(str(R.string.reminder_card_for)) - 40f)
        c.drawText(forWhat, right - value.measureText(forWhat), 762f, value)

        if (upi != null) {
            c.drawRect(left, 796f, right, 798f, fill(PAPER_LINE))
            val size = 344f
            val qy = 832f
            c.drawRoundRect(RectF(left, qy, left + size, qy + size), 30f, 30f, fill(Color.WHITE))
            drawQr(c, upiLink(upi, payeeName.ifBlank { toName }, amountPaise, str(R.string.splitr_x, groupName)), left + 26f, qy + 26f, size - 52f)
            val tx = left + size + 44f
            c.drawText(str(R.string.scan_to_pay_2), tx, qy + 86f, paint(f.grotesk, 42f, INK))
            drawWrapped(c, str(R.string.reminder_card_scan_note), tx, qy + 112f, right - tx, paint(f.inter, 28f, MUTED), 3)
            c.drawText(str(R.string.upi_id), tx, qy + 270f, paint(f.inter, 26f, MUTED))
            drawUpiId(c, upi, tx, qy + 312f, right - tx, paint(f.interMedium, 31f, INK))
        }
        val tag = str(R.string.sent_via_splitr_splitting_bills_not_2)
        c.drawText(tag, mid, h - 48f, paint(f.inter, 27f, ON_INK_MUTED).shrinkFor(tag, right - left).apply { textAlign = Paint.Align.CENTER })
        savePng(context, bmp, "splitr-reminder.png")
    }.getOrNull()

    // ------------------------------------------------------------ Shared drawing helpers

    /** The app's own Poppins, so a shared report looks like the app it came from; the phone's sans if it can't load. */
    private class Fonts {
        private fun font(id: Int, fallback: Typeface): Typeface =
            runCatching { app.splitr.AppText.res?.getFont(id) }.getOrNull() ?: fallback
        /** Titles and, in [groteskBold], big numbers and section headings. */
        val grotesk: Typeface = font(R.font.poppins_medium, Typeface.DEFAULT)
        val groteskBold: Typeface = font(R.font.poppins_semibold, Typeface.DEFAULT_BOLD)
        val inter: Typeface = font(R.font.poppins_regular, Typeface.DEFAULT)
        val interMedium: Typeface = font(R.font.poppins_medium, Typeface.DEFAULT)
        val interBold: Typeface = font(R.font.poppins_semibold, Typeface.DEFAULT_BOLD)
    }

    // The app's light palette (Theme.kt's C), fixed: reports look the same whatever the theme
    private val INK = 0xFF0B3C36.toInt()
    private val PORCELAIN = 0xFFF7F2ED.toInt()
    private val STONE = 0xFFEBE8E0.toInt()
    private val MUTED = 0xFF5F6467.toInt()
    private val ON_INK_MUTED = 0xFFC9D9D5.toInt()
    private val MONEY_IN = 0xFF357065.toInt()
    private val EMBER = 0xFFB8402F.toInt()
    private val BRASS = 0xFFFCE7B6.toInt()
    private val HONEY_DEEP = 0xFFE0A500.toInt()
    private val PAPER_LINE = 0xFFE0D5CB.toInt()
    private val SEAL_LINE = 0xFFCDBFB2.toInt()
    /** On the forest: the seal's honey engraving, hairlines, and discs behind icons. */
    private val HONEY_LINE = 0x6BFCE7B6
    private val ON_INK_LINE = 0x29F7F2ED
    private val GLASS = 0x1FF7F2ED

    // Category colours, for white paper
    private val catDark = mapOf(
        "food_drink" to 0xFFB0661A.toInt(), "housing_utilities" to 0xFF8A6A2F.toInt(), "travel_transport" to 0xFF2F6596.toInt(),
        "entertainment_social" to 0xFF5E7A1E.toInt(), "subscriptions_services" to 0xFF6450A8.toInt(), "general_other" to 0xFF9A3F72.toInt(),
    )

    private fun paint(tf: Typeface, size: Float, color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size; this.color = color }
    private fun fill(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

    private fun stroke(color: Int, width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = width; this.color = color; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }

    private fun savePng(context: Context, bmp: Bitmap, name: String): File {
        val file = File(sharedDir(context), name)
        try {
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally {
            bmp.recycle()
        }
        return file
    }

    /** The app's forest with its halftone: dots largest in the top-right corner, gone by the middle. */
    private fun drawForest(c: Canvas, w: Int, h: Int) {
        c.drawColor(INK)
        val dot = fill(0x12FFFFFF)
        val step = 32f
        val diag = kotlin.math.hypot(w.toFloat(), h.toFloat())
        var row = 0
        var y = 0f
        while (y < h) {
            var x = if (row % 2 == 1) step / 2 else 0f
            while (x < w + step) {
                val r = 8f * (1f - kotlin.math.hypot(w - x, y) / diag / 0.5f)
                if (r > 0.8f) c.drawCircle(x, y, r, dot)
                x += step
            }
            y += step; row++
        }
    }

    /** The app's engraved seal (SealRosette): a ring of twelve ovals round a clear disc of [paper]. */
    private fun drawSeal(c: Canvas, cx: Float, cy: Float, r: Float, engrave: Int, paper: Int) {
        val hair = stroke(engrave, r * 0.014f)
        c.drawCircle(cx, cy, r, stroke(engrave, r * 0.018f))
        val oval = RectF(cx - r * 0.9f, cy - r * 0.34f, cx + r * 0.9f, cy + r * 0.34f)
        for (k in 0 until 12) {
            c.save(); c.rotate(k * 15f, cx, cy); c.drawOval(oval, hair); c.restore()
        }
        c.drawCircle(cx, cy, r * 0.62f, fill(paper))
    }

    /** One of the app's own line icons, centred on ([cx], [cy]). */
    private fun drawIcon(c: Canvas, icon: androidx.compose.ui.graphics.vector.ImageVector, cx: Float, cy: Float, size: Float, color: Int) {
        val p = stroke(color, 1.8f)
        c.save()
        c.translate(cx - size / 2, cy - size / 2)
        c.scale(size / icon.viewportWidth, size / icon.viewportHeight)
        icon.root.forEach { node ->
            if (node is androidx.compose.ui.graphics.vector.VectorPath) {
                val path = androidx.compose.ui.graphics.vector.PathParser().addPathNodes(node.pathData).toPath().asAndroidPath()
                c.drawPath(path, if (node.fill != null) fill(color) else p)
            }
        }
        c.restore()
    }

    /**
     * An amount the way the app sets it: the ₹ and the paise smaller than the rupees (and softer when
     * large). Shrinks to [max]; returns the width drawn. [x] is the left, middle or right by [align].
     */
    private fun drawMoney(
        c: Canvas, text: String, x: Float, baseline: Float, tf: Typeface, size: Float, color: Int,
        align: Paint.Align = Paint.Align.LEFT, max: Float = Float.MAX_VALUE, large: Boolean = size >= 40f,
    ): Float {
        val signEnd = text.indexOf('₹') + 1
        val dot = text.lastIndexOf('.').takeIf { it > signEnd } ?: text.length
        val main = paint(tf, size, color).apply { fontFeatureSettings = "tnum"; if (large) letterSpacing = -0.03f }
        val minor = Paint(main).apply { textSize = size * if (large) 0.62f else 0.78f; if (large) alpha = (alpha * 0.7f).toInt() }
        val parts = listOf(text.substring(0, signEnd) to minor, text.substring(signEnd, dot) to main, text.substring(dot) to minor)
        fun width() = parts.sumOf { (t, p) -> p.measureText(t).toDouble() }.toFloat()
        if (width() > max) { val k = max / width(); main.textSize *= k; minor.textSize *= k }
        val total = width()
        var at = when (align) { Paint.Align.LEFT -> x; Paint.Align.CENTER -> x - total / 2; Paint.Align.RIGHT -> x - total }
        parts.forEach { (t, p) -> c.drawText(t, at, baseline, p); at += p.measureText(t) }
        return total
    }

    /**
     * The app's QR code: soft corners and the mark in the middle, which the error correction covers. Dots
     * that touch are joined, so it still scans after a chat app has shrunk and squeezed the picture.
     */
    private fun drawQr(c: Canvas, text: String, x: Float, y: Float, size: Float) {
        val m = com.google.zxing.qrcode.QRCodeWriter().encode(
            text, com.google.zxing.BarcodeFormat.QR_CODE, 0, 0,
            mapOf(
                com.google.zxing.EncodeHintType.ERROR_CORRECTION to com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M,
                com.google.zxing.EncodeHintType.MARGIN to 0,
            ),
        )
        val n = m.width
        val cell = size / n
        val logo = (n * 0.17f).toInt().let { if (it % 2 == n % 2) it else it + 1 }
        val from = (n - logo) / 2
        val ink = fill(INK)
        fun on(xx: Int, yy: Int): Boolean {
            if (xx >= n || yy >= n || !m.get(xx, yy)) return false
            val finder = (xx < 7 && yy < 7) || (xx >= n - 7 && yy < 7) || (xx < 7 && yy >= n - 7)
            return !finder && !(xx in from until from + logo && yy in from until from + logo)
        }
        for (yy in 0 until n) for (xx in 0 until n) if (on(xx, yy)) {
            val cx = x + (xx + 0.5f) * cell
            val cy = y + (yy + 0.5f) * cell
            val r = cell * 0.5f
            c.drawCircle(cx, cy, r, ink)
            if (on(xx + 1, yy)) c.drawRect(cx, cy - r, cx + cell, cy + r, ink)
            if (on(xx, yy + 1)) c.drawRect(cx - r, cy, cx + r, cy + cell, ink)
        }
        val ring = stroke(INK, cell)
        listOf(0f to 0f, (n - 7) * cell to 0f, 0f to (n - 7) * cell).forEach { (dx, dy) ->
            val fx = x + dx
            val fy = y + dy
            // Only the pen's own round corner: rounder ones stop stricter scanners finding the code
            c.drawRect(RectF(fx + cell / 2, fy + cell / 2, fx + cell * 6.5f, fy + cell * 6.5f), ring)
            c.drawRoundRect(RectF(fx + cell * 2, fy + cell * 2, fx + cell * 5, fy + cell * 5), cell * 0.4f, cell * 0.4f, ink)
        }
        val side = (logo - 0.6f) * cell
        val lx = x + (size - side) / 2
        val ly = y + (size - side) / 2
        c.drawRoundRect(RectF(lx, ly, lx + side, ly + side), side * 0.26f, side * 0.26f, ink)
        drawLogo(c, lx, ly, side)
    }

    /** Paper with rounded top corners and a torn bottom edge, like the app's receipt. */
    private fun tornPaper(b: RectF, corner: Float = b.width() * 0.03f): android.graphics.Path = android.graphics.Path().apply {
        val depth = b.width() * 0.022f
        val teeth = 28
        val step = b.width() / teeth
        moveTo(b.left, b.top + corner); quadTo(b.left, b.top, b.left + corner, b.top)
        lineTo(b.right - corner, b.top); quadTo(b.right, b.top, b.right, b.top + corner)
        lineTo(b.right, b.bottom - depth)
        for (k in 0 until teeth) {
            lineTo(b.right - (k + 0.5f) * step, b.bottom)
            lineTo(b.right - (k + 1) * step, b.bottom - depth)
        }
        close()
    }

    private fun drawDashes(c: Canvas, x1: Float, x2: Float, y: Float, color: Int) {
        c.drawLine(x1, y, x2, y, stroke(color, 2.5f).apply { strokeCap = Paint.Cap.BUTT; pathEffect = android.graphics.DashPathEffect(floatArrayOf(14f, 11f), 0f) })
    }

    /** The app's hairline with a star in the middle. */
    private fun drawStarRule(c: Canvas, x1: Float, x2: Float, y: Float, line: Int, star: Int, size: Float = 30f) {
        val mid = (x1 + x2) / 2
        val s = size / 2
        c.drawRect(x1, y - size / 30f, mid - size, y + size / 30f, fill(line))
        c.drawRect(mid + size, y - size / 30f, x2, y + size / 30f, fill(line))
        val q = size * 0.06f
        c.drawPath(android.graphics.Path().apply {
            moveTo(mid, y - s); quadTo(mid + q, y - q, mid + s, y); quadTo(mid + q, y + q, mid, y + s)
            quadTo(mid - q, y + q, mid - s, y); quadTo(mid - q, y - q, mid, y - s); close()
        }, fill(star))
    }

    /** A UPI ID in full, as someone may type it: smaller, then broken after the @. Returns the extra height it took. */
    private fun drawUpiId(c: Canvas, upi: String, x: Float, baseline: Float, width: Float, p: Paint): Float {
        val full = p.textSize
        p.shrinkFor(upi, width)
        if (p.textSize >= full * 0.8f || '@' !in upi) { c.drawText(upi, x, baseline, p); return 0f }
        p.textSize = full * 0.85f
        val lines = listOf(upi.substringBefore('@') + "@", upi.substringAfter('@'))
        lines.maxByOrNull { p.measureText(it) }?.let { p.shrinkFor(it, width) }
        c.drawText(lines[0], x, baseline, p)
        c.drawText(lines[1], x, baseline + full * 1.05f, p)
        return full * 1.05f
    }

    private fun drawWrapped(c: Canvas, text: String, x: Float, top: Float, width: Float, p: Paint, lines: Int) {
        val l = android.text.StaticLayout.Builder.obtain(text, 0, text.length, android.text.TextPaint(p), width.toInt())
            .setIncludePad(false).setMaxLines(lines).setEllipsize(android.text.TextUtils.TruncateAt.END).build()
        c.save(); c.translate(x, top); l.draw(c); c.restore()
    }

    private fun drawLogo(c: Canvas, x: Float, y: Float, size: Float, cutColor: Int = INK) {
        val f = size / 108f
        c.save()
        c.translate(x, y)
        c.scale(f, f)
        c.translate(5.4f, 5.4f)
        c.scale(0.9f, 0.9f)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 11f }
        val head = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL_AND_STROKE; strokeWidth = 3f; strokeJoin = Paint.Join.ROUND }
        stroke.color = BRASS; head.color = BRASS
        c.drawPath(PathParser.createPathFromPathData("M60 54H44A11 11 0 0 1 44 32H68"), stroke)
        c.drawPath(PathParser.createPathFromPathData("M66 21L82 32L66 43Z"), head)
        stroke.color = PORCELAIN; head.color = PORCELAIN
        c.drawPath(PathParser.createPathFromPathData("M54 54H64A11 11 0 0 1 64 76H40"), stroke)
        c.drawPath(PathParser.createPathFromPathData("M42 65L26 76L42 87Z"), head)
        c.drawLine(50.5f, 46f, 57.5f, 62f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cutColor; strokeWidth = 3.2f })
        c.restore()
    }

    private fun drawAvatar(c: Canvas, cx: Float, cy: Float, r: Float, name: String, colorIndex: Int, font: Typeface, ring: Int? = null) {
        // Images are light cards in both themes, so always the light (pastel) avatar palette
        val (bg, fg) = C.AvatarsLight.let { it[((colorIndex % it.size) + it.size) % it.size] }
        if (ring != null) c.drawCircle(cx, cy, r + r * 0.12f, fill(ring))
        c.drawCircle(cx, cy, r, fill(bg.toArgb()))
        val p = paint(font, r * 0.78f, fg.toArgb()).apply { textAlign = Paint.Align.CENTER }
        val text = initialsOf(name)
        c.drawText(text, cx, cy - (p.descent() + p.ascent()) / 2, p)
    }

    private fun drawArrow(c: Canvas, x1: Float, x2: Float, y: Float, color: Int, width: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = width; strokeCap = Paint.Cap.ROUND }
        c.drawLine(x1, y, x2, y, p)
        c.drawLine(x2, y, x2 - width * 3.2f, y - width * 2.6f, p)
        c.drawLine(x2, y, x2 - width * 3.2f, y + width * 2.6f, p)
    }

    private fun fit(text: String, p: Paint, max: Float): String =
        android.text.TextUtils.ellipsize(text, android.text.TextPaint(p), max, android.text.TextUtils.TruncateAt.END).toString()

    private fun Paint.shrinkFor(text: String, width: Float): Paint = apply {
        val measured = measureText(text)
        if (measured > width) textSize *= width / measured
    }

    // ------------------------------------------------------------ Image (for chats)

    /** A compact summary card for group chats. */
    fun reportImage(context: Context, data: AppData, groupId: Long, payTo: PayTo? = null): File? {
        val r = Report(data, groupId)
        if (r.group == null) return null
        return savePng(context, reportBitmap(r, payTo), "${slug(r.name)}-report.png")
    }

    /** Your UPI QR at the foot of the report image, so the people who owe you can pay from it. */
    class PayTo(val name: String, val upi: String)

    internal fun reportBitmap(r: Report, payTo: PayTo? = null): Bitmap {
        val f = Fonts()
        val categories = when {
            r.total <= 0L -> emptyList()
            r.categories.size <= 4 -> r.categories
            else -> r.categories.take(3) + ("" to r.categories.drop(3).sumOf { it.second })
        }
        val headBottom = 462f
        val settlementsY = when {
            categories.isEmpty() -> 692f
            categories.size <= 2 -> 876f
            else -> 926f
        }
        val shown = r.settle.take(4)
        val rowH = 84f
        val listEnd = when {
            shown.isEmpty() -> settlementsY + 34f
            r.settle.size > 4 -> settlementsY + 20f + shown.size * rowH + 56f
            else -> settlementsY + 20f + shown.size * rowH
        }
        // The QR block sits above the footer and pushes it down
        val qrBlock = if (payTo != null) 330f else 0f
        val footY = listEnd + 40f + qrBlock
        val height = (footY + 150f).toInt()
        val bitmap = Bitmap.createBitmap(1080, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bitmap)
        val left = 92f
        val right = 988f
        val width = right - left
        val card = RectF(36f, 36f, 1044f, height - 36f)
        val sheet = tornPaper(card, corner = 38f)
        c.drawColor(PORCELAIN)
        c.drawPath(sheet, fill(Color.WHITE))
        c.save()
        c.clipPath(sheet)
        c.drawRect(card.left, card.top, card.right, headBottom, fill(INK))
        c.restore()

        // The seal with the group's own icon, beside the total
        drawSeal(c, right - 104f, 322f, 104f, HONEY_LINE, INK)
        c.drawCircle(right - 104f, 322f, 48f, fill(BRASS))
        r.group?.let { g ->
            val icon = if (r.data.isDirect(r.groupId)) Ic.Users else GroupPresetIcons.of(app.splitr.data.GroupPresets.resolve(g.icon, g.name).id)
            drawIcon(c, icon, right - 104f, 322f, 48f, INK)
        }

        drawLogo(c, left - 8f, 77f, 56f)
        c.drawText(str(R.string.app_name), left + 58f, 115f, paint(f.interMedium, 26f, PORCELAIN))
        val datePaint = paint(f.inter, 25f, ON_INK_MUTED)
        if (r.expenses.isNotEmpty()) {
            val date = fit(r.dateRange, datePaint, 550f)
            c.drawText(date, right - datePaint.measureText(date), 115f, datePaint)
        }
        val beside = width - 232f
        val titlePaint = paint(f.grotesk, 54f, PORCELAIN).shrinkFor(r.name, beside).apply { textSize = textSize.coerceAtLeast(34f) }
        c.drawText(fit(r.name, titlePaint, beside), left, 236f, titlePaint)
        c.drawText(str(R.string.total_spent_2), left, 300f, paint(f.inter, 27f, ON_INK_MUTED))
        drawMoney(c, Money.format(r.total), left, 404f, f.inter, 108f, PORCELAIN, max = beside)

        val metrics = listOf(
            str(R.string.expenses) to r.expenses.size.toString(),
            str(R.string.people) to r.members.size.toString(),
            str(R.string.report_average_per_person) to Money.format(r.perPerson),
        )
        val starts = floatArrayOf(left, left + width * 0.28f, left + width * 0.56f, right + 24f)
        metrics.forEachIndexed { i, (label, value) ->
            val x = starts[i]
            val room = starts[i + 1] - x - 24f
            if (i > 0) c.drawRect(x - 28f, 508f, x - 26f, 588f, fill(STONE))
            drawMoney(c, value, x, 546f, f.inter, 44f, INK, max = room)
            val labelPaint = paint(f.inter, 25f, MUTED)
            c.drawText(fit(label, labelPaint, room), x, 586f, labelPaint)
        }
        c.drawRect(left, 624f, right, 626f, fill(STONE))

        val section = paint(f.grotesk, 33f, INK)
        if (categories.isNotEmpty()) {
            c.drawText(str(R.string.spending_by_category_3), left, 692f, section)
            // Rounded pieces with a sliver of paper between them; the smallest stays visible
            val gap = 5f
            val min = 12f
            val room = width - gap * (categories.size - 1)
            val raw = categories.map { maxOf(min, room * (it.second.toDouble() / r.total).toFloat()) }
            val over = raw.sum() - room
            val biggest = raw.indexOf(raw.max())
            var x = left
            categories.forEachIndexed { i, (category, _) ->
                val piece = raw[i] - if (i == biggest) over else 0f
                c.drawRoundRect(RectF(x, 720f, x + piece, 742f), 6f, 6f, fill(catDark[category] ?: MUTED))
                x += piece + gap
            }
            categories.forEachIndexed { i, (category, amount) ->
                val x0 = left + (i % 2) * (width / 2 + 24f)
                val x1 = if (i % 2 == 0) left + width / 2 - 24f else right
                val baseline = 794f + (i / 2) * 50f
                c.drawCircle(x0 + 8f, baseline - 9f, 8f, fill(catDark[category] ?: MUTED))
                val amountW = drawMoney(c, Money.format(amount), x1, baseline, f.interMedium, 27f, INK, Paint.Align.RIGHT, (x1 - x0) * .5f)
                val label = if (category.isEmpty()) str(R.string.report_other_categories) else r.catShort(category)
                val labelPaint = paint(f.inter, 26f, MUTED)
                c.drawText(fit(label, labelPaint, x1 - x0 - amountW - 40f), x0 + 28f, baseline, labelPaint)
            }
        }
        val settlementsTitle = when {
            r.expenses.isEmpty() -> str(R.string.no_expenses_yet)
            r.settle.isEmpty() -> str(R.string.everyone_is_settled_up)
            else -> str(R.string.report_suggested_payments)
        }
        c.drawText(fit(settlementsTitle, section, width), left, settlementsY, section)
        // Payer, arrow and payee each keep to their own column, whatever the names and amounts
        val payee = left + width * 0.40f
        shown.forEachIndexed { i, transfer ->
            val y = settlementsY + 20f + (i + 0.5f) * rowH
            if (i > 0) c.drawRect(left, y - rowH / 2, right, y - rowH / 2 + 2f, fill(STONE))
            val namePaint = paint(f.interMedium, 28f, INK)
            val amountW = drawMoney(c, Money.format(transfer.amount), right, y + 11f, f.interMedium, 31f, INK, Paint.Align.RIGHT, width * .28f)
            drawAvatar(c, left + 25f, y, 25f, r.nameOf(transfer.from), r.colorOf(transfer.from), f.interMedium)
            c.drawText(fit(r.nameOf(transfer.from), namePaint, payee - 76f - left - 66f), left + 66f, y + 10f, namePaint)
            drawArrow(c, payee - 62f, payee - 24f, y, MONEY_IN, 2.6f)
            drawAvatar(c, payee + 25f, y, 25f, r.nameOf(transfer.to), r.colorOf(transfer.to), f.interMedium)
            c.drawText(fit(r.nameOf(transfer.to), namePaint, right - amountW - 20f - payee - 66f), payee + 66f, y + 10f, namePaint)
        }
        if (r.settle.size > 4) {
            val morePaint = paint(f.inter, 25f, MUTED)
            c.drawText(fit(str(R.string.x_more_payments_in_the_app, r.settle.size - 4), morePaint, width), left, listEnd - 14f, morePaint)
        }

        if (payTo != null) {
            val top = listEnd + 36f
            c.drawRoundRect(RectF(left, top, right, top + 300f), 24f, 24f, fill(PORCELAIN))
            val qrSize = 256f
            val qx = left + 22f
            val qy = top + 22f
            c.drawRoundRect(RectF(qx, qy, qx + qrSize, qy + qrSize), 20f, 20f, fill(Color.WHITE))
            runCatching { drawQr(c, "upi://pay?pa=${Uri.encode(payTo.upi)}&pn=${Uri.encode(payTo.name)}&cu=INR", qx + 18f, qy + 18f, qrSize - 36f) }
            val tx = qx + qrSize + 36f
            val tw = right - 24f - tx
            c.drawText(fit(str(R.string.report_scan_to_pay_x, payTo.name), section, tw), tx, top + 124f, section)
            val idPaint = paint(f.inter, 28f, INK)
            val under = drawUpiId(c, payTo.upi, tx, top + 170f, tw, idPaint)
            val notePaint = paint(f.inter, 25f, MUTED)
            c.drawText(fit(str(R.string.report_any_upi_app), notePaint, tw), tx, top + 212f + under, notePaint)
        }
        drawStarRule(c, left, right, footY + 10f, STONE, HONEY_DEEP, size = 26f)
        c.drawText(str(R.string.made_with_splitr), (left + right) / 2, footY + 60f, paint(f.inter, 24f, MUTED).apply { textAlign = Paint.Align.CENTER })
        return bitmap
    }

    // ------------------------------------------------------------ CSV (opens in Excel, Sheets, Numbers)

    /** One field, quoted when needed (RFC 4180). Formula-looking text is prefixed so spreadsheets show it as text. */
    private fun csv(v: String): String = Csv.cell(v)

    private fun rupees(paise: Long): String = Csv.rupees(paise)

    /**
     * Every expense with each person's share in its own column, then a balances table. Amounts are
     * plain numbers (no ₹) so they can be summed; the file starts with a BOM so Excel reads ₹ and
     * names in any script correctly.
     */
    fun reportCsv(context: Context, data: AppData, groupId: Long): File? {
        val r = Report(data, groupId)
        if (r.group == null) return null
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
        val sb = StringBuilder("\uFEFF")
        fun row(vararg cells: String) { sb.append(cells.joinToString(",") { csv(it) }).append("\r\n") }

        row(
            *(listOf(str(R.string.date), str(R.string.time), str(R.string.description), str(R.string.category), str(R.string.subcategory), str(R.string.amount_inr), str(R.string.currency), str(R.string.original_amount), str(R.string.rate), str(R.string.paid_by), str(R.string.split), str(R.string.note)) +
                r.members.map { "${it.name} share" }).toTypedArray(),
        )
        r.expenses.forEach { e ->
            val payers = data.payersOf(e).entries.joinToString(" + ") { (id, amt) ->
                if (data.payersOf(e).size > 1) "${r.nameOf(id)} (${rupees(amt)})" else r.nameOf(id)
            }
            val shares = data.sharesOf(e.id).associate { it.memberId to it.amount }
            val foreign = e.currency != "INR"
            row(
                *(listOf(
                    dateFmt.format(Date(e.createdAt)), timeFmt.format(Date(e.createdAt)), e.title.capFirst(),
                    e.mainCategory.name, e.sub.name, rupees(e.amount),
                    e.currency, if (foreign) Currencies.format(e.currency, e.origAmount) else "", if (foreign) e.rate.toString() else "",
                    payers, e.splitMode.replaceFirstChar { it.uppercase() }, e.note,
                ) + r.members.map { m -> shares[m.id]?.let { rupees(it) } ?: "" }).toTypedArray(),
            )
        }
        row(*(listOf("", "", str(R.string.total), "", "", rupees(r.total)) + List(6) { "" } + r.members.map { rupees(r.share[it.id] ?: 0L) }).toTypedArray())

        sb.append("\r\n")
        row(str(R.string.balances))
        row(str(R.string.person), str(R.string.paid_inr), str(R.string.share_inr), str(R.string.net_inr), str(R.string.status))
        r.members.forEach { m ->
            val net = r.net[m.id] ?: 0L
            row(r.nameOf(m.id), rupees(r.paid[m.id] ?: 0L), rupees(r.share[m.id] ?: 0L), rupees(net),
                when { net > 0 -> str(R.string.gets_back); net < 0 -> str(R.string.owes); else -> str(R.string.settled) })
        }
        if (r.settle.isNotEmpty()) {
            sb.append("\r\n")
            row(str(R.string.to_settle_up_2))
            row(str(R.string.from), str(R.string.to), str(R.string.amount_inr))
            r.settle.forEach { t -> row(r.nameOf(t.from), r.nameOf(t.to), rupees(t.amount)) }
        }

        val file = File(sharedDir(context), "${slug(r.name)}-expenses.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun shareCsv(context: Context, data: AppData, groupId: Long) {
        val r = Report(data, groupId)
        val file = reportCsv(context, data, groupId) ?: return
        shareFile(
            context, file, "text/csv",
            text = str(R.string.x_x_as_a_spreadsheet_csv, r.name, pluralStr(R.plurals.n_expenses, r.expenses.size)),
            title = str(R.string.export_csv),
        )
    }

    // ------------------------------------------------------------ PDF (every expense)

    /**
     * A designed A4 report: summary, settle-up, balances, categories and every expense, paginated.
     * Laid out before it is drawn, so each page can say "Page 1 of 2", and set tighter when that saves a page.
     */
    fun reportPdf(context: Context, data: AppData, groupId: Long, to: File? = null): File? {
        val r = Report(data, groupId)
        if (r.group == null) return null
        fun count(squeeze: Float) = PdfDocument().let { d -> try { drawPdf(d, r, 0, squeeze) } finally { d.close() } }
        var pages = count(0f)
        var squeeze = 0f
        // Only as tight as it takes to save a page
        if (pages > 1 && count(1f) < pages) {
            pages = count(1f)
            squeeze = (1..9).map { it / 10f }.firstOrNull { count(it) <= pages } ?: 1f
        }
        val doc = PdfDocument()
        val file = to ?: File(sharedDir(context), "${slug(r.name)}-report.pdf")
        try {
            drawPdf(doc, r, pages, squeeze)
            FileOutputStream(file).use(doc::writeTo)
        } finally {
            doc.close()
        }
        return file
    }

    /** The PDF's first page as a picture, for the share screen's preview. */
    fun pdfFirstPage(context: Context, data: AppData, groupId: Long): Bitmap? = runCatching {
        val file = reportPdf(context, data, groupId, to = File.createTempFile("preview", ".pdf", context.cacheDir)) ?: return null
        try {
            android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                android.graphics.pdf.PdfRenderer(fd).use { pdf ->
                    pdf.openPage(0).use { page ->
                        Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888).also {
                            it.eraseColor(Color.WHITE)
                            page.render(it, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        }
                    }
                }
            }
        } finally {
            file.delete()
        }
    }.getOrNull()

    /** Draws the report into [doc], its spacing loose (0) to tight (1) by [squeeze], and returns how many pages it took. */
    private fun drawPdf(doc: PdfDocument, r: Report, pages: Int, squeeze: Float): Int {
        val f = Fonts()
        val pw = 595f
        val ph = 842f
        val m = 40f
        val contentW = pw - 2 * m
        val bottom = ph - 52f
        fun space(loose: Float, tight: Float) = loose + (tight - loose) * squeeze
        val gap = space(32f, 18f)
        val expenseDate = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())
        val generated = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date())
        val band = 0xFFFBF8F5.toInt()

        var pageNo = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pw.toInt(), ph.toInt(), pageNo).create())
        var y = 0f

        fun footer() {
            val cc = page.canvas
            drawStarRule(cc, m, pw - m, ph - 40f, STONE, HONEY_DEEP, size = 9f)
            val pn = str(R.string.page_x_of_x, pageNo, maxOf(pages, pageNo))
            val pp = paint(f.interMedium, 7.5f, MUTED)
            val footerPaint = paint(f.inter, 7.5f, MUTED)
            val caption = str(R.string.splitr_x_generated_x, r.name, generated)
            cc.drawText(fit(caption, footerPaint, contentW - pp.measureText(pn) - 16f), m, ph - 24f, footerPaint)
            cc.drawText(pn, pw - m - pp.measureText(pn), ph - 24f, pp)
        }
        fun newPage() {
            footer()
            doc.finishPage(page)
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pw.toInt(), ph.toInt(), pageNo).create())
            val canvas = page.canvas
            canvas.drawRect(0f, 0f, pw, 34f, fill(INK))
            drawLogo(canvas, m - 3f, 7f, 20f)
            val continuation = paint(f.interMedium, 9f, PORCELAIN)
            canvas.drawText(fit(str(R.string.x_continued, r.name), continuation, contentW - 24f), m + 21f, 20.5f, continuation)
            y = 62f
        }
        fun ensure(space: Float) { if (y + space > bottom) newPage() }
        /** [y] is the heading's baseline; what follows starts 12 below it. */
        fun section(title: String, bodySpace: Float = 30f) {
            ensure(12f + bodySpace)
            val heading = paint(f.grotesk, 13f, INK)
            page.canvas.drawText(fit(title, heading, contentW), m, y, heading)
            y += 12f
        }

        // Hero band: the name and dates, with the group's icon in the seal
        val cc0 = page.canvas
        val hero = 118f
        cc0.drawRect(0f, 0f, pw, hero, fill(INK))
        drawSeal(cc0, pw - m - 40f, hero / 2, 40f, HONEY_LINE, INK)
        cc0.drawCircle(pw - m - 40f, hero / 2, 18.5f, fill(BRASS))
        r.group?.let { g ->
            val icon = if (r.data.isDirect(r.groupId)) Ic.Users else GroupPresetIcons.of(app.splitr.data.GroupPresets.resolve(g.icon, g.name).id)
            drawIcon(cc0, icon, pw - m - 40f, hero / 2, 19f, INK)
        }
        drawLogo(cc0, m - 3f, 20f, 22f)
        cc0.drawText(str(R.string.app_name), m + 23f, 35f, paint(f.interMedium, 10f, PORCELAIN))
        val groupTitle = paint(f.grotesk, 25f, PORCELAIN).shrinkFor(r.name, contentW - 100f).apply { textSize = textSize.coerceAtLeast(16f) }
        cc0.drawText(fit(r.name, groupTitle, contentW - 100f), m, 74f, groupTitle)
        val period = paint(f.inter, 10f, ON_INK_MUTED)
        cc0.drawText(fit(str(R.string.expense_report_x, r.dateRange), period, contentW - 100f), m, 95f, period)
        y = hero + space(22f, 16f)

        // The four numbers, in one row split by hairlines
        val facts = listOf(
            str(R.string.total_spent_2) to Money.format(r.total), str(R.string.expenses) to "${r.expenses.size}",
            str(R.string.people) to "${r.members.size}", str(R.string.report_average_per_person) to Money.format(r.perPerson),
        )
        val factX = floatArrayOf(m, m + contentW * 0.36f, m + contentW * 0.53f, m + contentW * 0.70f, pw - m + 12f)
        facts.forEachIndexed { i, (label, value) ->
            val x = factX[i]
            val room = factX[i + 1] - x - 24f
            if (i > 0) cc0.drawRect(x - 13f, y + 2f, x - 12.2f, y + 36f, fill(STONE))
            val labelPaint = paint(f.inter, 8.5f, MUTED)
            cc0.drawText(fit(label, labelPaint, room + 8f), x, y + 9f, labelPaint)
            drawMoney(cc0, value, x, y + 33f, f.inter, 21f, INK, max = room + 8f, large = true)
        }
        y += 42f + gap

        // Settle up
        val settlementsTitle = if (r.settle.isEmpty()) str(R.string.everyone_is_settled_up) else str(R.string.to_settle_up_fewest_payments)
        section(settlementsTitle)
        val payH = space(24f, 19.5f)
        val payee = m + contentW * 0.40f
        r.settle.forEachIndexed { i, t ->
            if (y + payH > bottom) {
                newPage()
                section(settlementsTitle)
            }
            val cc = page.canvas
            val mid = y + payH / 2
            if (i > 0) cc.drawRect(m, y - 0.3f, pw - m, y + 0.3f, fill(STONE))
            val np = paint(f.interMedium, 9.5f, INK)
            val aw = drawMoney(cc, Money.format(t.amount), pw - m, mid + 3.6f, f.interMedium, 10.5f, INK, Paint.Align.RIGHT, contentW * .27f)
            drawAvatar(cc, m + 8f, mid, 8f, r.nameOf(t.from), r.colorOf(t.from), f.interMedium)
            cc.drawText(fit(r.nameOf(t.from), np, payee - 40f - m - 23f), m + 23f, mid + 3.4f, np)
            drawArrow(cc, payee - 32f, payee - 14f, mid, MONEY_IN, 1.1f)
            drawAvatar(cc, payee + 8f, mid, 8f, r.nameOf(t.to), r.colorOf(t.to), f.interMedium)
            cc.drawText(fit(r.nameOf(t.to), np, pw - m - aw - 12f - payee - 23f), payee + 23f, mid + 3.4f, np)
            y += payH
        }
        y += gap - if (r.settle.isEmpty()) 12f else 0f

        // Tables: a quiet header over a hairline, then banded rows
        fun headerRow(labels: List<String>, xs: FloatArray, rightAligned: Set<Int>) {
            val cc = page.canvas
            labels.forEachIndexed { i, l ->
                val p = paint(f.inter, 8f, MUTED)
                cc.drawText(l, if (i in rightAligned) xs[i] - p.measureText(l) else xs[i], y + 8f, p)
            }
            cc.drawRect(m, y + 14f, pw - m, y + 14.8f, fill(PAPER_LINE))
            y += 15f
        }

        // Balances
        val balancesTitle = str(R.string.balances)
        val cols = floatArrayOf(m, m + contentW * 0.58f, m + contentW * 0.78f, pw - m)
        fun balanceHeader() {
            section(balancesTitle, 40f)
            headerRow(listOf(str(R.string.member), str(R.string.paid_2), str(R.string.share), str(R.string.balance)), cols, setOf(1, 2, 3))
        }
        balanceHeader()
        val memH = space(20f, 17f)
        r.members.forEachIndexed { i, mem ->
            if (y + memH > bottom) {
                newPage()
                balanceHeader()
            }
            val cc = page.canvas
            val mid = y + memH / 2
            if (i % 2 == 1) cc.drawRect(m, y, pw - m, y + memH, fill(band))
            drawAvatar(cc, m + 7f, mid, 7f, mem.name, mem.colorIndex, f.interMedium)
            val memberPaint = paint(f.interMedium, 9.5f, INK)
            cc.drawText(fit(mem.name, memberPaint, contentW * 0.36f), m + 21f, mid + 3.4f, memberPaint)
            listOf(r.paid[mem.id] ?: 0L, r.share[mem.id] ?: 0L).forEachIndexed { k, v ->
                drawMoney(cc, Money.format(v), cols[k + 1], mid + 3.3f, f.inter, 9.5f, INK, Paint.Align.RIGHT, contentW * .19f)
            }
            val n = r.net[mem.id] ?: 0L
            val nt = when { n > 0 -> "+${Money.format(n)}"; n < 0 -> Money.format(n); else -> str(R.string.settled) }
            drawMoney(cc, nt, pw - m, mid + 3.3f, f.interMedium, 9.5f, when { n > 0 -> MONEY_IN; n < 0 -> EMBER; else -> MUTED }, Paint.Align.RIGHT, contentW * .2f)
            y += memH
        }
        y += gap

        // Categories with bars
        if (r.categories.isNotEmpty()) {
            val catH = space(17f, 15f)
            section(str(R.string.spending_by_category_3), r.categories.size * catH)
            val maxCat = r.categories.first().second.coerceAtLeast(1)
            val percents = r.categoryPercents
            r.categories.forEachIndexed { i, (cat, v) ->
                ensure(catH)
                val cc = page.canvas
                val mid = y + catH / 2
                val np = paint(f.inter, 9f, INK)
                cc.drawText(fit(r.catShort(cat), np, 76f), m, mid + 3.2f, np)
                val bx = m + 84f
                val bwMax = contentW - 84f - 122f
                cc.drawRoundRect(RectF(bx, mid - 3f, bx + bwMax, mid + 3f), 3f, 3f, fill(STONE))
                cc.drawRoundRect(RectF(bx, mid - 3f, bx + maxOf(6f, bwMax * v / maxCat), mid + 3f), 3f, 3f, fill(catDark[cat] ?: MUTED))
                val pp = paint(f.inter, 8.5f, MUTED)
                cc.drawText(percents[i], pw - m - pp.measureText(percents[i]), mid + 3.1f, pp)
                drawMoney(cc, Money.format(v), pw - m - 32f, mid + 3.2f, f.interMedium, 9f, INK, Paint.Align.RIGHT, 84f)
                y += catH
            }
            y += gap
        }

        // Every expense
        val expensesTitle = str(R.string.all_expenses_2)
        val ex = floatArrayOf(m, m + 106f, m + contentW * 0.52f, m + contentW * 0.66f, pw - m)
        fun expenseHeader() {
            section(expensesTitle, 40f)
            headerRow(listOf(str(R.string.when_label), str(R.string.description), str(R.string.paid_by), str(R.string.category), str(R.string.amount_2)), ex, setOf(4))
        }
        expenseHeader()
        if (r.expenses.isEmpty()) {
            page.canvas.drawText(str(R.string.no_expenses_yet), ex[0], y + 13f, paint(f.inter, 9f, MUTED))
            y += 20f
        }
        fun wrap(text: String, p: Paint, width: Float) =
            android.text.StaticLayout.Builder.obtain(text, 0, text.length, android.text.TextPaint(p), width.toInt())
                .setIncludePad(false).setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END).build()
        val pad = space(9f, 4.5f)
        r.expenses.forEachIndexed { i, e ->
            val details = wrap(e.title.capFirst(), paint(f.interMedium, 9.5f, INK), ex[2] - ex[1] - 10f)
            val categoryPaint = paint(f.inter, 8.5f, MUTED)
            val categoryRoom = ex[4] - 62f - ex[3] - 9f
            categoryPaint.shrinkFor(e.sub.name, categoryRoom).apply { textSize = textSize.coerceAtLeast(7f) }
            val category = fit(e.sub.name, categoryPaint, categoryRoom)
            val rowHeight = details.height + pad
            val totalSpace = if (i == r.expenses.lastIndex) 24f else 0f
            if (y + rowHeight + totalSpace > bottom) {
                newPage()
                expenseHeader()
            }
            val cc = page.canvas
            if (i % 2 == 1) cc.drawRect(m, y, pw - m, y + rowHeight, fill(band))
            val rowBaseline = y + pad / 2 + details.getLineBaseline(0)
            val datePaint = paint(f.inter, 8f, MUTED)
            cc.drawText(fit(expenseDate.format(Date(e.createdAt)), datePaint, ex[1] - ex[0] - 8f), ex[0], rowBaseline, datePaint)
            cc.save()
            cc.translate(ex[1], y + pad / 2)
            details.draw(cc)
            cc.restore()
            val pp = paint(f.inter, 8.5f, INK)
            cc.drawText(fit(r.payerSummary(e), pp, ex[3] - ex[2] - 8f), ex[2], rowBaseline, pp)
            cc.drawCircle(ex[3] + 2.5f, rowBaseline - 3f, 2.5f, fill(catDark[e.mainCategory.id] ?: MUTED))
            cc.drawText(category, ex[3] + 9f, rowBaseline, categoryPaint)
            drawMoney(cc, Money.format(e.amount), pw - m, rowBaseline, f.interMedium, 9.5f, INK, Paint.Align.RIGHT, 64f)
            y += rowHeight
        }
        ensure(24f)
        page.canvas.drawRect(m, y + 2f, pw - m, y + 2.8f, fill(INK))
        y += 18f
        val totalW = drawMoney(page.canvas, Money.format(r.total), pw - m, y, f.interMedium, 11f, INK, Paint.Align.RIGHT)
        val tp = paint(f.inter, 9f, MUTED)
        page.canvas.drawText(str(R.string.total), pw - m - totalW - 8f - tp.measureText(str(R.string.total)), y, tp)

        footer()
        doc.finishPage(page)
        return pageNo
    }
}
