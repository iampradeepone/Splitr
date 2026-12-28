package app.splitr.util

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Encrypted backup files.
 *
 * Layout: "SPLITR1" · 16-byte salt · 12-byte IV · AES-256-GCM(gzip(JSON)).
 * The key comes from the user's password via PBKDF2-HMAC-SHA256 (150,000 rounds), so a backup
 * can't be read without the password — not even by Splitr.
 */
object Backup {
    private val MAGIC = "SPLITR1".toByteArray(Charsets.US_ASCII)
    private const val ROUNDS = 150_000

    class WrongPassword(cause: AEADBadTagException) : Exception("Wrong password", cause)
    class NotABackup : Exception("Not a Splitr backup")

    private fun key(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, ROUNDS, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    fun encrypt(json: String, password: String): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val zipped = ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(json.toByteArray(Charsets.UTF_8)) } }.toByteArray()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(password.toCharArray(), salt), GCMParameterSpec(128, iv))
        cipher.updateAAD(MAGIC)
        val body = cipher.doFinal(zipped)
        return MAGIC + salt + iv + body
    }

    /** Smallest possible backup: magic, salt, IV and the 16-byte GCM tag. */
    private val MIN_SIZE = MAGIC.size + 28 + 16

    /**
     * True when [bytes] start like a Splitr backup. Checked as soon as a file is picked, so a photo
     * or PDF is turned away before the person is asked for a password.
     */
    fun looksLikeBackup(bytes: ByteArray): Boolean =
        bytes.size >= MIN_SIZE && bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)

    /** Reads just the header of [input] and checks it. */
    fun looksLikeBackup(input: java.io.InputStream): Boolean {
        val head = ByteArray(MIN_SIZE)
        var read = 0
        while (read < head.size) {
            val n = input.read(head, read, head.size - read)
            if (n < 0) break
            read += n
        }
        return read == head.size && looksLikeBackup(head)
    }

    fun decrypt(bytes: ByteArray, password: String): String {
        // Shorter than header + GCM tag: a cut-off file, not a wrong password
        if (!looksLikeBackup(bytes)) throw NotABackup()
        val salt = bytes.copyOfRange(MAGIC.size, MAGIC.size + 16)
        val iv = bytes.copyOfRange(MAGIC.size + 16, MAGIC.size + 28)
        val body = bytes.copyOfRange(MAGIC.size + 28, bytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(password.toCharArray(), salt), GCMParameterSpec(128, iv))
        cipher.updateAAD(MAGIC)
        val zipped = try {
            cipher.doFinal(body)
        } catch (e: AEADBadTagException) {
            throw WrongPassword(e)
        }
        return GZIPInputStream(ByteArrayInputStream(zipped)).use { it.readBytes().toString(Charsets.UTF_8) }
    }

    /** gzip helpers shared with sync (smaller over Bluetooth). */
    fun gzip(text: String): ByteArray =
        ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) } }.toByteArray()

    fun gunzip(bytes: ByteArray): String = GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes().toString(Charsets.UTF_8) }
}
