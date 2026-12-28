package app.splitr.ui.screens

import app.splitr.str
import app.splitr.R
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.minimumInteractiveComponentSize
import app.splitr.ui.components.Dur
import app.splitr.ui.components.softShadow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.splitr.data.Currencies
import app.splitr.data.Currency
import app.splitr.data.Money
import app.splitr.data.trimNum
import app.splitr.ui.components.Ic
import app.splitr.ui.components.ListPanel
import app.splitr.ui.components.SheetOption
import app.splitr.ui.components.SheetSection
import app.splitr.ui.components.SplitrSheet
import app.splitr.ui.theme.C
import app.splitr.ui.theme.Radius
import app.splitr.ui.theme.Serif
import app.splitr.ui.theme.T
import org.json.JSONObject

/*
 * Currency on Add Expense:
 * - CurrencyStrip: one-tap chips for ₹ and the currencies this group has used, plus "More".
 * - CurrencyPickerSheet: every currency, searchable, with this group's saved rates.
 * - RateCard: the exchange rate and the live conversion to rupees.
 */

/**
 * The short mark drawn for a currency (v1.30, in place of flag emoji): its own symbol when it's one
 * or two characters (₹, $, €, ฿, Rp, S$), a short Latin mark for a few whose own is Arabic script or letters (it was cut off on a disc this small), else
 * the code's first letter.
 */
fun currencyMark(code: String): String {
    val local = mapOf("AED" to "Dh", "SAR" to "SR", "QAR" to "QR", "CHF" to "Fr", "LKR" to "Rs", "NPR" to "Rs", "PKR" to "Rs", "MVR" to "Rf")
    local[code]?.let { return it }
    val s = Currencies.of(code).symbol.trim()
    return if (s.isNotEmpty() && s.length <= 2 && s != code.take(s.length)) s else code.take(1)
}

/** The currency's mark on a small disc: brand tint, or a light glass disc on a chosen (black) chip. */
@Composable
fun CurrencyMark(code: String, size: Int = 22, onDark: Boolean = false) {
    val mark = currencyMark(code)
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(if (onDark) C.OnChip.copy(alpha = 0.18f) else C.EvergreenTint),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            mark, maxLines = 1,
            style = T.label.copy(
                color = if (onDark) C.OnChip else C.Forest, fontWeight = FontWeight.SemiBold,
                fontSize = (size * (if (mark.length >= 3) 0.32f else if (mark.length == 2) 0.4f else 0.52f)).sp, lineHeight = (size * 0.6f).sp,
            ),
        )
    }
}

/** Places people type when searching ("bali", "dubai"), so the right currency comes up. */
// A getter, so place names are read in the current language each time
private val currencyPlaces: Map<String, String> get() = mapOf(
    "USD" to str(R.string.america_usa_united_states_new_york),
    "EUR" to str(R.string.europe_france_paris_germany_italy_rome),
    "GBP" to str(R.string.uk_england_london_scotland_britain),
    "JPY" to str(R.string.japan_tokyo_kyoto_osaka),
    "CNY" to str(R.string.china_beijing_shanghai),
    "CHF" to str(R.string.switzerland_zurich_geneva_interlaken),
    "AUD" to str(R.string.australia_sydney_melbourne),
    "NZD" to str(R.string.new_zealand_auckland_queenstown),
    "AED" to str(R.string.dubai_abu_dhabi_uae_emirates),
    "SAR" to str(R.string.saudi_mecca_riyadh_jeddah),
    "QAR" to str(R.string.qatar_doha),
    "OMR" to str(R.string.oman_muscat),
    "TRY" to str(R.string.turkey_istanbul_cappadocia),
    "EGP" to str(R.string.egypt_cairo),
    "LKR" to str(R.string.sri_lanka_colombo),
    "NPR" to str(R.string.nepal_kathmandu_pokhara),
    "BTN" to str(R.string.bhutan_thimphu_paro),
    "MVR" to str(R.string.maldives_male),
    "BDT" to str(R.string.bangladesh_dhaka),
    "KZT" to str(R.string.kazakhstan_almaty),
    "UZS" to str(R.string.uzbekistan_tashkent_samarkand),
    "GEL" to str(R.string.georgia_tbilisi),
    "AZN" to str(R.string.azerbaijan_baku),
    "AMD" to str(R.string.armenia_yerevan),
    "THB" to str(R.string.thailand_bangkok_phuket_pattaya_krabi),
    "SGD" to "singapore",
    "MYR" to str(R.string.malaysia_kuala_lumpur_langkawi),
    "IDR" to str(R.string.indonesia_bali_jakarta),
    "VND" to str(R.string.vietnam_hanoi_ho_chi_minh_da),
    "PHP" to str(R.string.philippines_manila),
    "KHR" to str(R.string.cambodia_siem_reap_angkor),
    "LAK" to "laos",
    "MMK" to "myanmar",
    "HKD" to str(R.string.hong_kong),
    "MOP" to "macau",
    "TWD" to str(R.string.taiwan_taipei),
    "KRW" to str(R.string.korea_seoul_busan),
    "ISK" to str(R.string.iceland_reykjavik),
    "CZK" to str(R.string.czech_prague),
    "HUF" to str(R.string.hungary_budapest),
    "MUR" to "mauritius",
    "SCR" to "seychelles",
    "ZAR" to str(R.string.south_africa_cape_town),
    "KES" to str(R.string.kenya_nairobi_safari),
    "TZS" to str(R.string.tanzania_zanzibar),
    "MAD" to str(R.string.morocco_marrakech),
)

/** The group's saved rate for [code], if any. */
fun savedRate(rates: JSONObject, code: String): Double? = rates.optDouble(code, 0.0).takeIf { it > 0 && !it.isNaN() }

/** ₹ first, then the currencies this group has a saved rate for, topped up with common travel currencies. */
fun quickCurrencies(rates: JSONObject, current: String): List<Currency> {
    val used = Currencies.all.map { it.code }.filter { savedRate(rates, it) != null }
    val codes = (listOf("INR") + listOfNotNull(current.takeIf { it != "INR" }) + used + listOf("USD", "EUR", "AED", "THB"))
        .distinct().take(5)
    return codes.map { Currencies.of(it) }
}

@Composable
private fun FlagDisc(code: String, size: Int = 36, on: Boolean = false) = CurrencyMark(code, size)

/** Quick currency chips under the amount, ending with "More" for the full list. */
@Composable
fun CurrencyStrip(current: String, rates: JSONObject, onPick: (String) -> Unit, onMore: () -> Unit, modifier: Modifier = Modifier) {
    val quick = remember(rates, current) { quickCurrencies(rates, current) }
    Row(
        modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        quick.forEach { c ->
            val on = c.code == current
            val bg by animateColorAsState(if (on) C.ChipOn else C.Surface, tween(Dur.Medium), label = "curBg")
            val fg by animateColorAsState(if (on) C.OnChip else C.Ink, tween(Dur.Medium), label = "curFg")
            Row(
                Modifier.minimumInteractiveComponentSize().height(38.dp).clip(RoundedCornerShape(Radius.sm)).background(bg)
                    .border(1.dp, if (on) C.ChipOn else C.Line, RoundedCornerShape(Radius.sm))
                    .clickable(role = Role.RadioButton, onClickLabel = str(R.string.pay_in_x, c.name)) { onPick(c.code) }
                    .padding(start = 8.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CurrencyMark(c.code, 22, onDark = on)
                Spacer(Modifier.width(8.dp))
                Text(c.code, style = T.label.copy(color = fg, letterSpacing = 0.4.sp))
            }
        }
        Row(
            Modifier.minimumInteractiveComponentSize().height(38.dp).clip(RoundedCornerShape(Radius.sm)).background(C.EvergreenTint)
                .clickable(role = Role.Button, onClickLabel = str(R.string.all_currencies), onClick = onMore)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Globe, null, tint = C.Evergreen, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.more), style = T.label.copy(color = C.Evergreen))
        }
    }
}

/** Every supported currency: search, "used in this group" first, saved rates on the right. */
@Composable
fun CurrencyPickerSheet(current: String, rates: JSONObject, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    fun matches(c: Currency) = q.isEmpty() || c.code.lowercase().contains(q) || c.name.lowercase().contains(q) ||
        c.symbol.trim().lowercase() == q || currencyPlaces[c.code]?.contains(q) == true
    val used = Currencies.all.filter { it.code == "INR" || savedRate(rates, it.code) != null }.filter(::matches)
    val popular = Currencies.popular.map { Currencies.of(it) }.filter { it !in used }.filter(::matches)
    val others = Currencies.all.filter { it !in used && it !in popular }.filter(::matches).sortedBy { it.name.lowercase() }

    SplitrSheet(
        onDismiss = onDismiss,
        title = stringResource(R.string.paid_in),
        subtitle = stringResource(R.string.balances_stay_in_rupees_at_your),
        icon = Ic.Globe,
    ) {
        // Search well
        val source = remember { MutableInteractionSource() }
        val focused by source.collectIsFocusedAsState()
        Row(
            Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(6.dp)).background(C.Surface)
                .border(if (focused) 1.5.dp else 1.dp, if (focused) C.Evergreen else C.Line2, RoundedCornerShape(6.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Ic.Search, null, tint = if (focused) C.Evergreen else C.Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                textStyle = T.bodyStrong, cursorBrush = SolidColor(C.Evergreen),
                interactionSource = source,
                modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                decorationBox = { inner -> Box { if (query.isEmpty()) Text(stringResource(R.string.search_currency_or_place_e_g), style = T.body.copy(color = C.Muted)); inner() } },
            )
            if (query.isNotEmpty()) {
                Box(
                    Modifier.minimumInteractiveComponentSize().size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = str(R.string.clear_search)) { query = "" },
                    contentAlignment = Alignment.Center,
                ) { Icon(Ic.Close, str(R.string.clear), tint = C.Graphite, modifier = Modifier.size(14.dp)) }
            }
        }

        if (used.isNotEmpty()) {
            SheetSection(if (used.size > 1) str(R.string.used_in_this_group) else str(R.string.home_currency))
            CurrencyRows(used, current, rates, onPick)
        }
        if (popular.isNotEmpty()) {
            SheetSection(if (q.isEmpty()) str(R.string.popular_with_travellers) else str(R.string.popular))
            CurrencyRows(popular, current, rates, onPick)
        }
        if (others.isNotEmpty()) {
            SheetSection(if (q.isEmpty()) str(R.string.all_currencies_a_z) else str(R.string.more_matches))
            CurrencyRows(others, current, rates, onPick)
        }
        if (used.isEmpty() && popular.isEmpty() && others.isEmpty()) {
            Text(
                str(R.string.no_currency_matches_x, query.trim()),
                style = T.meta, modifier = Modifier.padding(top = 20.dp),
            )
        }
    }
}

@Composable
private fun CurrencyRows(list: List<Currency>, current: String, rates: JSONObject, onPick: (String) -> Unit) {
    ListPanel(list, inset = 66.dp) { c, _ ->
        val r = savedRate(rates, c.code)
        val trailing: (@Composable () -> Unit)? = if (r != null && c.code != "INR") {
            { Text("₹${trimNum(r)}", style = T.meta.copy(fontWeight = FontWeight.SemiBold, color = C.Graphite, fontFeatureSettings = "tnum")) }
        } else null
        SheetOption(
            title = c.name.replaceFirstChar { it.uppercase() },
            subtitle = "${c.code} (${c.symbol.trim()})",
            leading = { FlagDisc(c.code, 36, on = c.code == current) },
            trailing = trailing,
            inPanel = true,
            selected = c.code == current, choice = true,
        ) { onPick(c.code) }
    }
}

/**
 * The exchange rate for a foreign expense: "1 USD = ₹ [83.20]" in a real input well, a note when
 * the rate came from this group's last expense, and the converted rupee total.
 */
@Composable
fun RateCard(
    currency: String,
    rateText: String,
    onRate: (String) -> Unit,
    origMinor: Long,
    totalPaise: Long,
    fromSaved: Boolean,
    onBackToRupees: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Currencies.of(currency)
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val missing = rateText.toDoubleOrNull()?.takeIf { it > 0 } == null
    val outline by animateColorAsState(if (focused) C.Evergreen else if (missing) C.Line2 else C.Line, tween(Dur.Short), label = "rateOutline")

    Column(
        modifier.fillMaxWidth().softShadow(RoundedCornerShape(Radius.xl)).clip(RoundedCornerShape(Radius.xl)).background(C.Surface),
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.exchange_rate), style = T.overline, modifier = Modifier.weight(1f))
            if (fromSaved) {
                Row(
                    Modifier.clip(RoundedCornerShape(4.dp)).background(C.BrassTint).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Ic.Clock, null, tint = C.BrassText, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.last_used_rate), style = T.caption.copy(fontWeight = FontWeight.SemiBold, color = C.BrassText))
                }
                Spacer(Modifier.width(4.dp))
            }
            Box(
                Modifier.clip(RoundedCornerShape(4.dp)).clickable(role = Role.Button, onClickLabel = str(R.string.pay_in_rupees_instead), onClick = onBackToRupees)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) { Text(stringResource(R.string.use), style = T.labelSmall.copy(color = C.Evergreen)) }
        }

        // 1 USD = ₹ [ rate ]
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            CurrencyMark(currency, 24)
            Spacer(Modifier.width(8.dp))
            Text("1 ${c.code}", style = T.amountSmall)
            Spacer(Modifier.width(12.dp))
            Text("=", style = T.amountSmall.copy(color = C.Muted))
            Spacer(Modifier.width(12.dp))
            Row(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(Radius.md)).background(if (focused) C.Surface else C.Porcelain)
                    .border(if (focused) 1.5.dp else 1.dp, outline, RoundedCornerShape(Radius.md)).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("₹", style = T.amountSmall.copy(color = if (missing) C.Muted else C.Evergreen))
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = rateText,
                    onValueChange = { v -> if (v.count { it == '.' } <= 1 && v.all { it.isDigit() || it == '.' } && v.length <= 9) onRate(v) },
                    textStyle = T.amountSmall.copy(color = C.Evergreen),
                    singleLine = true,
                    cursorBrush = SolidColor(C.Evergreen),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    interactionSource = source,
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner -> Box { if (rateText.isEmpty()) Text("0.00", style = T.amountSmall.copy(color = C.Faint)); inner() } },
                )
                Icon(Ic.Edit, null, tint = C.Muted, modifier = Modifier.size(14.dp))
            }
        }

        // Live conversion
        Row(
            Modifier.fillMaxWidth().background(C.EvergreenTint.copy(alpha = 0.6f)).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(C.Surface), contentAlignment = Alignment.Center) {
                Icon(Ic.Exchange, null, tint = C.Evergreen, modifier = Modifier.size(15.dp))
            }
            Spacer(Modifier.width(12.dp))
            AnimatedContent(
                Triple(origMinor, totalPaise, missing),
                transitionSpec = { fadeIn(tween(Dur.Short)) togetherWith fadeOut(tween(Dur.Quick)) },
                label = "conversion",
                modifier = Modifier.weight(1f),
            ) { (orig, total, noRate) ->
                when {
                    orig <= 0L -> Text(stringResource(R.string.enter_the_amount_above_to_see), style = T.meta.copy(color = C.Graphite))
                    noRate -> Text(stringResource(R.string.add_the_rate_you_paid_at), style = T.meta.copy(color = C.Graphite))
                    else -> Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Currencies.format(currency, orig), style = T.label.copy(color = C.Graphite), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        Text("  →  ", style = T.label.copy(color = C.Muted))
                        Text(Money.format(total), style = T.amountSmall.copy(fontFamily = Serif, color = C.Evergreen), maxLines = 1)
                    }
                }
            }
        }
    }
}
