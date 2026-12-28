package app.splitr.util

import android.system.ErrnoException
import android.system.OsConstants
import androidx.test.platform.app.InstrumentationRegistry
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FilterOutputStream
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class BackupDocumentTest {
    @Test fun fullAndroidDestinationRemovesTheIncompleteFile() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val incomplete = File.createTempFile("partial-backup", ".splitr", context.cacheDir)
        try {
            val failure = writeBackupOutput(
                open = {
                    object : FilterOutputStream(incomplete.outputStream()) {
                        override fun write(bytes: ByteArray, offset: Int, length: Int) {
                            out.write(bytes, offset, minOf(7, length))
                            throw IOException("Backup provider failed", ErrnoException("write", OsConstants.ENOSPC))
                        }
                    }
                },
                removeIncomplete = {
                    assertEquals("SPLITR1", incomplete.readText())
                    incomplete.delete()
                },
            ) { Backup.encrypt("{}", "test-only") }
            assertEquals(BackupWriteFailure(storageFull = true, removedIncompleteFile = true), failure)
            assertFalse(incomplete.exists())
        } finally {
            incomplete.delete()
        }
    }

    @Test fun providerQuotaFailureAtCloseReportsIfItCannotRemoveTheFile() = runBlocking {
        val failure = writeBackupOutput(
            open = {
                object : ByteArrayOutputStream() {
                    override fun close() { throw IOException("Disk quota exceeded") }
                }
            },
            removeIncomplete = { false },
        ) { byteArrayOf(1) }
        assertEquals(BackupWriteFailure(storageFull = true, removedIncompleteFile = false), failure)
    }

    @Test fun successfulWriteKeepsTheDocument() = runBlocking {
        val output = ByteArrayOutputStream()
        val failure = writeBackupOutput(
            open = { output },
            removeIncomplete = { error("A successful backup must never be deleted") },
        ) { byteArrayOf(1) }
        assertNull(failure)
        assertEquals(listOf(1.toByte()), output.toByteArray().toList())
    }
}
