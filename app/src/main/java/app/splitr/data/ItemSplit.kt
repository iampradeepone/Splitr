package app.splitr.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * A bill split by items: the items, then tax (paise; [taxPct] is the percent typed, if it was one)
 * and tip, shared by each person's share of the items or, with [tipEqual], equally.
 */
data class Bill(val items: List<BillItem>, val tax: Long = 0, val taxPct: String = "", val tip: Long = 0, val tipEqual: Boolean = false) {
    val itemsTotal: Long get() = items.sumOf { it.amount }
    val total: Long get() = itemsTotal + tax + tip

    /** Each person's share, or null while an item has no price or no one on it. */
    fun shares(order: List<Long>): Map<Long, Long>? {
        if (!tipEqual) return ItemSplit.shares(items, tax + tip, order)
        val base = ItemSplit.shares(items, tax, order) ?: return null
        val rank = order.withIndex().associate { it.value to it.index }
        val people = base.keys.sortedBy { rank[it] ?: Int.MAX_VALUE }
        val tipParts = splitEqually(tip, people.size)
        return people.withIndex().associate { (i, p) -> p to base.getValue(p) + tipParts[i] }
    }

    /** Each person's tax alone, for "₹1,070 items + ₹160.50 tax". */
    fun taxOf(order: List<Long>): Map<Long, Long> {
        val items = ItemSplit.itemsOnly(items, order)
        val withTax = ItemSplit.shares(this.items, tax, order) ?: return emptyMap()
        return withTax.mapValues { (p, v) -> v - (items[p] ?: 0L) }
    }

    fun toJson(uuidOf: (Long) -> String?): JSONObject = JSONObject().put("items", ItemSplit.toJson(items, uuidOf))
        .put("tax", tax).put("taxPct", taxPct).put("tip", tip).put("tipEqual", tipEqual)

    companion object {
        /** The bill kept in an expense's splitMeta, or null if it wasn't split by items. */
        fun fromMeta(meta: String, idOf: (String) -> Long?): Bill? {
            if (meta.isBlank()) return null
            val o = runCatching { JSONObject(meta).optJSONObject("bill") }.getOrNull() ?: return null
            return fromJson(o, idOf)
        }

        fun fromJson(o: JSONObject, idOf: (String) -> Long?): Bill? {
            val items = ItemSplit.fromJson(o.optJSONArray("items"), idOf)
            if (items.isEmpty()) return null
            return Bill(items, o.optLong("tax"), o.optString("taxPct"), o.optLong("tip"), o.optBoolean("tipEqual"))
        }
    }
}

/** One line of a bill split by items (v1.31): what it was, its price in paise, and who had it. */
data class BillItem(val name: String, val amount: Long, val who: Set<Long>)

/**
 * Split by items (v1.31): each item is shared equally by whoever had it, and tax and tip follow
 * each person's share of the items. The result is a plain Exact split, so balances, settle up and
 * sync work as they always have; the items only travel along in the expense's splitMeta.
 */
object ItemSplit {
    /**
     * Each person's share in paise, or null when an item is empty (no price or no one on it).
     * [extra] (tax and tip together) is shared in proportion to each person's items, by largest
     * remainder, so the shares always add up to exactly items + extra. [order] breaks ties.
     */
    fun shares(items: List<BillItem>, extra: Long, order: List<Long>): Map<Long, Long>? {
        if (items.isEmpty() || extra < 0) return null
        if (items.any { it.amount <= 0 || it.who.isEmpty() }) return null
        val rank = order.withIndex().associate { it.value to it.index }
        val sub = LinkedHashMap<Long, Long>()
        for (item in items) {
            // Who had it, in the people's usual order, so a leftover paisa always lands the same way
            val people = item.who.sortedBy { rank[it] ?: Int.MAX_VALUE }
            splitEqually(item.amount, people.size).forEachIndexed { i, part -> sub[people[i]] = (sub[people[i]] ?: 0L) + part }
        }
        val itemsTotal = sub.values.sum()
        if (extra == 0L) return sub
        // Proportional, rounded down, then the leftover paise to the largest remainders
        val people = sub.keys.sortedBy { rank[it] ?: Int.MAX_VALUE }
        val base = HashMap<Long, Long>()
        val rem = ArrayList<Pair<Long, Long>>()
        for (p in people) {
            val num = extra.toBigInteger() * sub.getValue(p).toBigInteger()
            val q = num / itemsTotal.toBigInteger()
            base[p] = q.toLong()
            rem += p to (num - q * itemsTotal.toBigInteger()).toLong()
        }
        var left = extra - base.values.sum()
        for ((p, _) in rem.sortedWith(compareByDescending<Pair<Long, Long>> { it.second }.thenBy { rank[it.first] ?: Int.MAX_VALUE })) {
            if (left <= 0) break
            base[p] = base.getValue(p) + 1
            left--
        }
        return people.associateWith { sub.getValue(it) + base.getValue(it) }
    }

    /** Each person's share of the items alone (before tax and tip), for the "₹580 items + ₹87 tax" line. */
    fun itemsOnly(items: List<BillItem>, order: List<Long>): Map<Long, Long> = shares(items, 0, order) ?: emptyMap()

    /** The items as JSON for splitMeta, people by member uuid so they mean the same on every phone. */
    fun toJson(items: List<BillItem>, uuidOf: (Long) -> String?): JSONArray = JSONArray().apply {
        items.forEach { item ->
            put(JSONObject().put("n", item.name).put("a", item.amount).put("w", JSONArray().apply { item.who.mapNotNull(uuidOf).forEach { put(it) } }))
        }
    }

    /** Reads [toJson] back; people who are no longer in the group are dropped. */
    fun fromJson(arr: JSONArray?, idOf: (String) -> Long?): List<BillItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val w = o.optJSONArray("w")
            val who = if (w == null) emptySet() else (0 until w.length()).mapNotNull { idOf(w.optString(it)) }.toSet()
            BillItem(o.optString("n"), o.optLong("a"), who)
        }
    }
}
