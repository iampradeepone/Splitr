package app.splitr.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupTest {
    private val json = """{"app":"splitr-backup","groups":[{"name":"Goa trip ₹ ✓"}]}"""

    @Test fun roundTrip() = assertEquals(json, Backup.decrypt(Backup.encrypt(json, "correct horse"), "correct horse"))
    @Test fun roundTripLargeText() {
        val big = "x".repeat(2_000_000)
        assertEquals(big, Backup.decrypt(Backup.encrypt(big, "pw"), "pw"))
    }
    @Test fun roundTripUnicodePassword() = assertEquals(json, Backup.decrypt(Backup.encrypt(json, "पासवर्ड🔐"), "पासवर्ड🔐"))
    @Test fun wrongPasswordIsReported() {
        val bytes = Backup.encrypt(json, "right")
        assertThrows(Backup.WrongPassword::class.java) { Backup.decrypt(bytes, "wrong") }
    }
    @Test fun passwordIsCaseSensitive() {
        val bytes = Backup.encrypt(json, "Secret")
        assertThrows(Backup.WrongPassword::class.java) { Backup.decrypt(bytes, "secret") }
    }
    @Test fun eachBackupIsDifferent() = assertNotEquals(Backup.encrypt(json, "pw").toList(), Backup.encrypt(json, "pw").toList())
    @Test fun ciphertextHidesTheText() {
        val bytes = Backup.encrypt(json, "pw")
        assertFalse(String(bytes, Charsets.ISO_8859_1).contains("Goa"))
    }
    @Test fun tamperedFileIsRejected() {
        val bytes = Backup.encrypt(json, "pw"); bytes[bytes.size - 5] = (bytes[bytes.size - 5] + 1).toByte()
        assertThrows(Backup.WrongPassword::class.java) { Backup.decrypt(bytes, "pw") }
    }
    @Test fun otherFileIsNotABackup() {
        assertThrows(Backup.NotABackup::class.java) { Backup.decrypt("%PDF-1.7 this is a pdf file, not a backup".toByteArray(), "pw") }
    }
    @Test fun emptyFileIsNotABackup() { assertThrows(Backup.NotABackup::class.java) { Backup.decrypt(ByteArray(0), "pw") } }

    /** A cut-off download (header but no body) is a damaged file, not a wrong password. */
    @Test fun truncatedFileIsNotABackup() {
        val bytes = Backup.encrypt(json, "pw").copyOfRange(0, 7 + 28 + 4)
        assertThrows(Backup.NotABackup::class.java) { Backup.decrypt(bytes, "pw") }
    }
    @Test fun looksLikeBackupAcceptsRealFile() = assertTrue(Backup.looksLikeBackup(Backup.encrypt(json, "pw")))
    @Test fun looksLikeBackupRejectsOthers() = assertFalse(Backup.looksLikeBackup("SPLITR".toByteArray()))
    @Test fun looksLikeBackupFromStream() = assertTrue(Backup.looksLikeBackup(Backup.encrypt(json, "pw").inputStream()))
    @Test fun looksLikeBackupShortStream() = assertFalse(Backup.looksLikeBackup("SPLITR1".toByteArray().inputStream()))
    @Test fun gzipRoundTrip() = assertEquals(json, Backup.gunzip(Backup.gzip(json)))
    @Test fun gzipShrinksRepetitiveText() = assertTrue(Backup.gzip("a".repeat(10_000)).size < 200)
}
