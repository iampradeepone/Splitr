package app.splitr.util

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.system.ErrnoException
import android.system.OsConstants
import java.io.OutputStream
import kotlinx.coroutines.CancellationException

internal data class BackupWriteFailure(val storageFull: Boolean, val removedIncompleteFile: Boolean)

/** Writes the new document created by the system file picker. */
internal suspend fun writeBackupDocument(
    resolver: ContentResolver,
    uri: Uri,
    backup: suspend () -> ByteArray,
): BackupWriteFailure? = writeBackupOutput(
    open = { resolver.openOutputStream(uri, "w") },
    removeIncomplete = { DocumentsContract.deleteDocument(resolver, uri) },
    backup = backup,
)

internal suspend fun writeBackupOutput(
    open: () -> OutputStream?,
    removeIncomplete: () -> Boolean,
    backup: suspend () -> ByteArray,
): BackupWriteFailure? = try {
    val bytes = backup()
    val stream = open() ?: error("Backup destination did not open")
    stream.use { it.write(bytes) }
    null
} catch (e: CancellationException) {
    runCatching(removeIncomplete)
    throw e
} catch (e: Exception) {
    BackupWriteFailure(e.isStorageFull(), runCatching(removeIncomplete).getOrDefault(false))
}

private val storageFullMessage = Regex(
    "ENOSPC|EDQUOT|no space left|not enough (disk )?space|insufficient (disk )?space|storage (is )?full|quota exceeded",
    RegexOption.IGNORE_CASE,
)

private fun Throwable.isStorageFull(): Boolean =
    generateSequence(this) { it.cause }
        .any { error ->
            (error is ErrnoException && error.errno in listOf(OsConstants.ENOSPC, OsConstants.EDQUOT)) ||
                storageFullMessage.containsMatchIn(error.message.orEmpty())
        }
