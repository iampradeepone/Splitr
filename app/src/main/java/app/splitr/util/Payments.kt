package app.splitr.util

/**
 * UPI and CSV helpers in plain Kotlin (no Android types), so they're shared by every screen
 * and covered by unit tests.
 */
object UpiLinks {
    /** name@bank: 2+ letters, digits, dots, dashes or underscores; a handle that starts with a letter. */
    private val pattern = Regex("^[A-Za-z0-9._-]{2,}@[A-Za-z][A-Za-z0-9.]{1,}$")

    fun isValidId(value: String): Boolean = pattern.matches(value.trim())

    /** Rupees with exactly two decimals, computed in whole numbers so nothing is lost to rounding. */
    fun amount(paise: Long): String = "${paise / 100}.${(paise % 100).toString().padStart(2, '0')}"

    /**
     * A standard upi://pay link: any UPI app opens it with the payee and amount filled in.
     * The ID is trimmed and the note kept short (some apps reject long notes).
     */
    fun link(upi: String, payeeName: String, paise: Long, note: String): String =
        "upi://pay?pa=${encode(upi.trim())}&pn=${encode(payeeName.trim())}&am=${amount(paise)}&cu=INR&tn=${encode(note.trim().take(NOTE_MAX))}"

    const val NOTE_MAX = 50

    /**
     * Whether a UPI app reported success. Apps reply with "txnId=…&responseCode=00&Status=SUCCESS…"
     * (key case varies), or just "SUCCESS". Anything else, including "SUBMITTED" or no reply,
     * counts as not confirmed, so the person is asked instead.
     */
    /** The bank's reference from a UPI reply (ApprovalRefNo, else txnRef, else txnId), or null. */
    fun reference(response: String?): String? {
        val parts = response?.split("&").orEmpty().associate { it.substringBefore("=").trim().lowercase() to it.substringAfter("=", "").trim() }
        return listOf("approvalrefno", "txnref", "txnid").firstNotNullOfOrNull { k -> parts[k]?.takeIf { it.isNotBlank() && !it.equals("null", true) } }
    }

    /** What a UPI app reported back, for the payment status screen. */
    enum class Outcome { Success, Pending, Failed, Unknown }

    /** "Status=SUBMITTED" is a payment the bank hasn't confirmed yet; no response at all is Unknown. */
    fun outcome(response: String?): Outcome {
        val r = response?.trim().orEmpty()
        if (r.isEmpty()) return Outcome.Unknown
        if (succeeded(r)) return Outcome.Success
        val status = (if ("=" in r) r.split("&").firstOrNull { it.substringBefore("=").trim().equals("status", true) }
            ?.substringAfter("=")?.trim() else r).orEmpty()
        return when {
            status.equals("submitted", true) || status.equals("pending", true) -> Outcome.Pending
            status.equals("failure", true) || status.equals("failed", true) -> Outcome.Failed
            else -> Outcome.Unknown
        }
    }

    fun succeeded(response: String?): Boolean {
        val r = response?.trim().orEmpty()
        if (r.isEmpty()) return false
        if (r.equals("success", ignoreCase = true)) return true
        return r.split("&").any { part ->
            val key = part.substringBefore("=", "").trim()
            val value = part.substringAfter("=", "").trim()
            key.equals("status", ignoreCase = true) && value.equals("success", ignoreCase = true)
        }
    }

    /** Percent-encoding like Android's Uri.encode: letters, digits and -_.!~*'() stay as they are. */
    fun encode(s: String): String {
        val keep = "-_.!~*'()"
        val out = StringBuilder()
        for (b in s.toByteArray(Charsets.UTF_8)) {
            val c = b.toInt() and 0xff
            val ch = c.toChar()
            if (c < 0x80 && (ch.isLetterOrDigit() || ch in keep)) out.append(ch)
            else out.append('%').append("0123456789ABCDEF"[c shr 4]).append("0123456789ABCDEF"[c and 0xf])
        }
        return out.toString()
    }
}

object Csv {
    /**
     * One field, quoted when needed (RFC 4180). Text that a spreadsheet would run as a formula
     * (starting with = + - @, tab or carriage return) is prefixed with ' so it shows as text;
     * plain negative numbers are left alone.
     */
    fun cell(v: String): String {
        val risky = v.isNotEmpty() && v[0] in "=+-@\t\r" && v.toDoubleOrNull() == null
        val safe = if (risky) "'$v" else v
        return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    /** 1234.50 style: plain numbers that spreadsheets can add up. */
    fun rupees(paise: Long): String = (if (paise < 0) "-" else "") + UpiLinks.amount(kotlin.math.abs(paise))
}

/**
 * The bytes Nearby sync sends, in plain Kotlin so they can be tested: each payload is
 * [index:short][total:short][data]; index -1 carries an HMAC proof instead of a chunk.
 */
object SyncWire {
    const val CHUNK = 28_000
    const val MAX_CHUNKS = 400 // ~11 MB compressed: far beyond any real group
    const val PROOF: Short = -1

    /** Join codes: 6 characters with no look-alikes (no I, L, O, 0 or 1). */
    const val CODE_LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    const val CODE_LENGTH = 6

    /**
     * A join code from a QR code or a link, tidied (spaces dropped, upper case), or null when it
     * can't be one. It becomes part of a screen route, so nothing else may get through.
     */
    fun cleanCode(raw: String?): String? {
        val c = raw?.filterNot { it.isWhitespace() || it == '-' }?.uppercase() ?: return null
        return c.takeIf { it.length == CODE_LENGTH && it.all { ch -> ch in CODE_LETTERS } }
    }

    class Frame(val index: Short, val total: Int, val data: ByteArray)

    /** One-way tag for a group id: lets group phones find each other without revealing the id. */
    fun groupTag(uuid: String): String =
        java.security.MessageDigest.getInstance("SHA-256").digest("splitr-group:$uuid".toByteArray()).take(8).joinToString("") { "%02x".format(it) }

    /** Proof that we know [secret] for this connection's [token], bound to our [role] ("in"/"out"). */
    fun proof(secret: String, token: ByteArray, role: String): ByteArray {
        val mac = javax.crypto.Mac.getInstance("HmacSHA256")
        mac.init(javax.crypto.spec.SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        mac.update(token)
        mac.update(role.toByteArray(Charsets.UTF_8))
        return mac.doFinal()
    }

    fun proofFrame(proof: ByteArray): ByteArray =
        java.nio.ByteBuffer.allocate(4 + proof.size).putShort(PROOF).putShort(0).put(proof).array()

    /** The payloads for one gzipped snapshot (always at least one). */
    fun frames(zipped: ByteArray): List<ByteArray> {
        val count = maxOf(1, (zipped.size + CHUNK - 1) / CHUNK)
        return (0 until count).map { i ->
            val from = i * CHUNK
            val part = zipped.copyOfRange(minOf(from, zipped.size), minOf(from + CHUNK, zipped.size))
            java.nio.ByteBuffer.allocate(4 + part.size).putShort(i.toShort()).putShort(count.toShort()).put(part).array()
        }
    }

    /** Reads one payload, or null when it's too short to be one. */
    fun read(bytes: ByteArray): Frame? {
        if (bytes.size < 4) return null
        val buf = java.nio.ByteBuffer.wrap(bytes)
        val index = buf.short
        val total = buf.short.toInt()
        return Frame(index, total, ByteArray(buf.remaining()).also { buf.get(it) })
    }

    /** Collects one snapshot's chunks; [add] returns the whole snapshot once every chunk is in. */
    class Assembler {
        private var parts: Array<ByteArray?>? = null
        fun add(f: Frame): ByteArray? {
            if (f.index == PROOF || f.total !in 1..MAX_CHUNKS || f.index < 0 || f.index >= f.total) return null
            val p = parts ?: arrayOfNulls<ByteArray>(f.total).also { parts = it }
            if (p.size != f.total) return null
            p[f.index.toInt()] = f.data
            if (p.any { it == null }) return null
            parts = null
            return java.io.ByteArrayOutputStream().apply { p.filterNotNull().forEach { write(it) } }.toByteArray()
        }
    }
}
