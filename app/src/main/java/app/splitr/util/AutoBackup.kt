package app.splitr.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.PowerManager
import android.provider.Settings
import android.net.Uri
import android.provider.DocumentsContract
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.splitr.R
import app.splitr.SplitrApp
import app.splitr.str
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * The rules of nightly backup (canvas 33), kept apart from Android so they're tested: what the
 * files are called, which ones go when there are too many, when the next night is, and whether
 * anything changed since the last copy.
 */
object BackupPlan {
    enum class Kind { Auto, Now, Before, Other }

    private const val AUTO = "Splitr-auto-"
    private const val NOW = "Splitr-now-"
    private const val BEFORE = "Splitr-before-restoring-"
    private const val STAMP = "yyyy-MM-dd-HHmm"

    /** "Splitr-auto-2026-12-19-0214.splitr": sorts by time, and says who made it. */
    fun name(kind: Kind, at: Long, zone: TimeZone = TimeZone.getDefault()): String {
        val prefix = when (kind) { Kind.Auto -> AUTO; Kind.Before -> BEFORE; else -> NOW }
        return prefix + SimpleDateFormat(STAMP, Locale.US).apply { timeZone = zone }.format(at) + ".splitr"
    }

    /** What made a file, and when, from its name; files named some other way are [Kind.Other] with no time. */
    fun parse(name: String, zone: TimeZone = TimeZone.getDefault()): Pair<Kind, Long?> {
        val kind = when {
            name.startsWith(AUTO) -> Kind.Auto
            name.startsWith(NOW) -> Kind.Now
            name.startsWith(BEFORE) -> Kind.Before
            else -> return Kind.Other to null
        }
        val stamp = name.removePrefix(AUTO).removePrefix(NOW).removePrefix(BEFORE).substringBefore(".splitr").take(STAMP.length)
        val at = runCatching { SimpleDateFormat(STAMP, Locale.US).apply { timeZone = zone; isLenient = false }.parse(stamp)?.time }.getOrNull()
        return kind to at
    }

    /** A Splitr backup by its name, made by Splitr or picked by hand. */
    fun isBackupName(name: String): Boolean = name.endsWith(".splitr", ignoreCase = true)

    /**
     * After a nightly copy: the automatic copies past the newest [keep] (pinned ones not counted),
     * oldest first. Back up now copies, "Before restoring" copies and anything else are never in it.
     */
    fun toDelete(names: List<String>, keep: Int, pinned: Set<String>): List<String> {
        val autos = names.filter { parse(it).first == Kind.Auto && it !in pinned }.sortedDescending()
        return autos.drop(keep.coerceAtLeast(1)).reversed()
    }

    /** Milliseconds from [now] to the next [hour]:00 (tonight, or tomorrow night if it's past). */
    fun delayToNext(now: Long, hour: Int = 2, zone: TimeZone = TimeZone.getDefault()): Long {
        val next = Calendar.getInstance(zone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis - now
    }

    /** The most recent [hour]:00 at or before [now]: which night a nightly run belongs to. */
    fun lastNight(now: Long, hour: Int = 2, zone: TimeZone = TimeZone.getDefault()): Long =
        Calendar.getInstance(zone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis > now) add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis

    /** A run counts as "at night" between midnight and 6 am; later ones say they waited. */
    fun ranAtNight(at: Long, zone: TimeZone = TimeZone.getDefault()): Boolean =
        Calendar.getInstance(zone).apply { timeInMillis = at }.get(Calendar.HOUR_OF_DAY) in 0..5

    /** The backup's contents without its own timestamp, hashed: the same data gives the same value. */
    fun fingerprint(backupJson: String): String {
        val o = JSONObject(backupJson).apply { remove("createdAt") }
        return MessageDigest.getInstance("SHA-256").digest(o.toString().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}

/** One Splitr file in the backup folder. */
data class BackupDoc(val uri: Uri, val name: String, val size: Long, val modified: Long) {
    val kind: BackupPlan.Kind get() = BackupPlan.parse(name).first
    /** When it was made: from the name, else the file's own date. */
    val at: Long get() = BackupPlan.parse(name).second ?: modified
}

/**
 * Nightly backup (canvas 33): into a folder picked with Android's own folder picker (no storage
 * permission; Splitr never goes online, a Drive folder's app moves the file), encrypted as every
 * backup is, with the password kept sealed by a key in the phone's secure hardware. Keeps the
 * newest few automatic copies; pinned ones, Back up now copies and "Before restoring" copies stay.
 */
object AutoBackup {
    private const val PREFS = "splitr_backup"
    /** The old repeating job (before 21 Dec 2026), cancelled wherever it's still queued. */
    private const val OLD_WORK = "nightly-backup"
    /** The catch-up job: a one-off, set again for the next night every time it runs. */
    private const val WORK = "nightly-backup-catchup"
    /** How long after 2 am the catch-up job waits, so the alarm normally goes first. */
    private const val CATCH_UP_AFTER_MS = 20 * 60 * 1000L
    const val KEEP_DEFAULT = 4
    val KEEP_CHOICES = listOf(3, 4, 5, 7)

    enum class Fail { Folder, Password, Space, Other }

    /** What happened on a night (or a Back up now), newest first in [State.log]. */
    data class LogEntry(val at: Long, val kind: String, val why: Fail? = null) {
        companion object { const val MADE = "made"; const val LATE = "late"; const val SKIPPED = "skipped"; const val FAILED = "failed" }
    }

    data class State(
        val enabled: Boolean,
        val folder: Uri?,
        val folderLabel: String,
        val keep: Int,
        val charging: Boolean,
        val hasPassword: Boolean,
        val passwordSetAt: Long,
        val pinned: Set<String>,
        val lastOkAt: Long,
        val lastOkSize: Long,
        val lastFailAt: Long,
        val fail: Fail?,
        val log: List<LogEntry>,
    ) {
        /** Folder and password both there: Back up now needs no questions. */
        val ready: Boolean get() = folder != null && hasPassword
        /** The last try failed and nothing has worked since. */
        val failing: Boolean get() = fail != null && lastFailAt > lastOkAt
    }

    sealed interface Outcome {
        data class Made(val doc: BackupDoc) : Outcome
        data object Skipped : Outcome
        data class Failed(val why: Fail) : Outcome
    }

    private val _changes = MutableStateFlow(0)
    /** Bumped on every change, so the page reads [state] again. */
    val changes: StateFlow<Int> = _changes
    private fun changed() { _changes.value++ }
    private val running = Mutex()

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun state(context: Context): State {
        val p = prefs(context)
        val failName = p.getString("fail", null)
        return State(
            enabled = p.getBoolean("enabled", false),
            folder = p.getString("folder", null)?.let(Uri::parse),
            folderLabel = p.getString("folderLabel", "").orEmpty(),
            keep = p.getInt("keep", KEEP_DEFAULT),
            charging = p.getBoolean("charging", false),
            hasPassword = p.getString("pw", null) != null,
            passwordSetAt = p.getLong("pwSetAt", 0L),
            pinned = p.getStringSet("pinned", emptySet()).orEmpty().toSet(),
            lastOkAt = p.getLong("lastOkAt", 0L),
            lastOkSize = p.getLong("lastOkSize", -1L),
            lastFailAt = p.getLong("lastFailAt", 0L),
            fail = failName?.let { n -> Fail.entries.firstOrNull { it.name == n } },
            log = runCatching {
                val a = JSONArray(p.getString("log", "[]"))
                (0 until a.length()).map { a.getJSONObject(it).let { o -> LogEntry(o.getLong("at"), o.getString("kind"), Fail.entries.firstOrNull { f -> f.name == o.optString("why") }) } }
            }.getOrDefault(emptyList()),
        )
    }

    // ---------------------------------------------------------------- settings

    /** Keeps access to the folder the person picked, across restarts, and lets go of the old one. */
    fun setFolder(context: Context, tree: Uri) {
        val resolver = context.contentResolver
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { resolver.takePersistableUriPermission(tree, flags) }
        val old = state(context).folder
        if (old != null && old != tree) runCatching { resolver.releasePersistableUriPermission(old, flags) }
        prefs(context).edit().putString("folder", tree.toString()).putString("folderLabel", folderLabel(context, tree))
            .remove("fail").apply()
        changed()
    }

    /** "Drive › Splitr backups", or just the folder's name when the app's name adds nothing. */
    private fun folderLabel(context: Context, tree: Uri): String {
        val docUri = runCatching { DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree)) }.getOrNull()
        val name = docUri?.let { u ->
            runCatching {
                context.contentResolver.query(u, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }.getOrNull()
        } ?: tree.lastPathSegment?.substringAfterLast(':').orEmpty()
        val app = runCatching {
            context.packageManager.resolveContentProvider(tree.authority ?: "", 0)?.loadLabel(context.packageManager)?.toString()
        }.getOrNull().orEmpty()
        return when {
            tree.authority == "com.android.externalstorage.documents" || app.isBlank() || app.equals(name, true) -> name
            else -> "$app › $name"
        }
    }

    fun hasAccess(context: Context): Boolean {
        val folder = state(context).folder ?: return false
        return context.contentResolver.persistedUriPermissions.any { it.uri == folder && it.isWritePermission }
    }

    fun setPassword(context: Context, password: String) {
        prefs(context).edit().putString("pw", Vault.seal(password)).putLong("pwSetAt", System.currentTimeMillis()).apply()
        changed()
    }

    /** The saved password, or null when there's none or this phone can no longer unseal it. */
    fun savedPassword(context: Context): String? = prefs(context).getString("pw", null)?.let { Vault.open(it) }

    fun setEnabled(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean("enabled", on).apply()
        if (on) schedule(context, replace = true) else unschedule(context)
        changed()
    }

    fun setKeep(context: Context, keep: Int) {
        prefs(context).edit().putInt("keep", keep).apply(); changed()
    }

    fun setCharging(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean("charging", on).apply()
        if (state(context).enabled) schedule(context, replace = true)
        changed()
    }

    fun togglePin(context: Context, name: String) {
        val now = state(context).pinned
        prefs(context).edit().putStringSet("pinned", if (name in now) now - name else now + name).apply()
        changed()
    }

    // ---------------------------------------------------------------- the folder

    /** The .splitr files in the folder, newest first; empty when there's no folder or no access. */
    suspend fun list(context: Context): List<BackupDoc> = withContext(Dispatchers.IO) {
        val tree = state(context).folder ?: return@withContext emptyList()
        runCatching {
            val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            val cols = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            )
            val out = ArrayList<BackupDoc>()
            context.contentResolver.query(children, cols, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(1) ?: continue
                    if (!BackupPlan.isBackupName(name)) continue
                    out += BackupDoc(
                        DocumentsContract.buildDocumentUriUsingTree(tree, c.getString(0)), name,
                        if (c.isNull(2)) -1L else c.getLong(2), if (c.isNull(3)) 0L else c.getLong(3),
                    )
                }
            }
            out.sortedByDescending { it.at }
        }.getOrDefault(emptyList())
    }

    /**
     * Makes one backup now. An automatic one ([BackupPlan.Kind.Auto], not [force]d) is skipped when
     * nothing changed since the last good copy, and clears out old automatic copies after.
     */
    suspend fun run(app: SplitrApp, kind: BackupPlan.Kind, force: Boolean): Outcome = running.withLock {
        withContext(Dispatchers.IO) { runNow(app, kind, force) }
    }

    private suspend fun runNow(app: SplitrApp, kind: BackupPlan.Kind, force: Boolean): Outcome {
        val s = state(app)
        val now = System.currentTimeMillis()
        val tree = s.folder
        if (tree == null || !hasAccess(app)) return failed(app, kind, Fail.Folder)
        val password = savedPassword(app) ?: return failed(app, kind, Fail.Password)
        val json = app.repository.backupJson(app.profileStore.toJson())
        val print = BackupPlan.fingerprint(json)
        if (kind == BackupPlan.Kind.Auto && !force && s.lastOkAt > 0 && print == prefs(app).getString("print", null)) {
            log(app, LogEntry(now, LogEntry.SKIPPED))
            prefs(app).edit().remove("fail").apply()
            changed()
            return Outcome.Skipped
        }
        val name = BackupPlan.name(kind, now)
        val resolver = app.contentResolver
        val doc = runCatching {
            val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            DocumentsContract.createDocument(resolver, parent, "application/octet-stream", name)
        }.getOrNull() ?: return failed(app, kind, Fail.Folder)
        var bytes = 0L
        val problem = writeBackupDocument(resolver, doc) { Backup.encrypt(json, password).also { bytes = it.size.toLong() } }
        if (problem != null) return failed(app, kind, if (problem.storageFull) Fail.Space else Fail.Other)

        prefs(app).edit().putLong("lastOkAt", now).putLong("lastOkSize", bytes).putString("print", print).remove("fail").apply()
        app.getSharedPreferences("splitr_ui", Context.MODE_PRIVATE).edit().putLong("last_backup", now).apply()
        if (kind == BackupPlan.Kind.Auto) {
            // Only the nightly job itself goes in the history; the first copy at setup doesn't
            if (!force) log(app, LogEntry(now, if (BackupPlan.ranAtNight(now)) LogEntry.MADE else LogEntry.LATE))
            val all = list(app)
            BackupPlan.toDelete(all.map { it.name }, s.keep, s.pinned).forEach { gone ->
                all.firstOrNull { it.name == gone }?.let { runCatching { DocumentsContract.deleteDocument(resolver, it.uri) } }
            }
        }
        changed()
        return Outcome.Made(BackupDoc(doc, name, bytes, now))
    }

    private fun failed(app: SplitrApp, kind: BackupPlan.Kind, why: Fail): Outcome {
        val s = state(app)
        val now = System.currentTimeMillis()
        val firstOfStreak = !s.failing
        prefs(app).edit().putLong("lastFailAt", now).putString("fail", why.name).apply()
        if (kind == BackupPlan.Kind.Auto) {
            log(app, LogEntry(now, LogEntry.FAILED, why))
            if (firstOfStreak) Notifications.backupFailed(app, message(why))
        }
        changed()
        return Outcome.Failed(why)
    }

    /** Why a backup didn't happen, in words. */
    fun message(why: Fail): String = when (why) {
        Fail.Folder -> str(R.string.backup_fail_folder)
        Fail.Password -> str(R.string.backup_fail_password)
        Fail.Space -> str(R.string.backup_fail_space)
        Fail.Other -> str(R.string.backup_fail_other)
    }

    private fun log(context: Context, e: LogEntry) {
        val list = (listOf(e) + state(context).log).take(12)
        val a = JSONArray().apply { list.forEach { put(JSONObject().put("at", it.at).put("kind", it.kind).apply { it.why?.let { w -> put("why", w.name) } }) } }
        prefs(context).edit().putString("log", a.toString()).apply()
    }

    // ---------------------------------------------------------------- the nightly job

    /*
     * Two triggers, so a night isn't missed and nothing drifts (21 Dec 2026). The repeating
     * 24-hour job this replaces was aimed at 2 am only for its first run: each later one was due
     * a day after the last actually ran, so one late night moved every night after it to the
     * morning, when the phone woke up.
     *  - An alarm at about 2 am that may go off while the phone sleeps (setAndAllowWhileIdle: no
     *    permission needed, unlike exact alarms). It runs the backup there and then, and sets
     *    the next night first.
     *  - A one-off catch-up job 20 minutes later, set again for the next night each time it runs.
     *    It covers nights the alarm couldn't (only while charging, a phone that stops apps in
     *    the background) and survives restarts by itself.
     * Whichever comes first does the night; the other finds it done and does nothing.
     */

    /** Sets up tonight's alarm and the catch-up job. [replace] resets the job (settings changed). */
    fun schedule(context: Context, replace: Boolean) {
        val s = state(context)
        val work = WorkManager.getInstance(context)
        work.cancelUniqueWork(OLD_WORK)
        if (!s.enabled) { unschedule(context); return }
        arm(context)
        work.enqueueUniqueWork(WORK, if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP, catchUpRequest(context))
    }

    private fun unschedule(context: Context) {
        alarms(context).cancel(alarmIntent(context))
        WorkManager.getInstance(context).cancelUniqueWork(WORK)
    }

    private fun catchUpRequest(context: Context) = OneTimeWorkRequestBuilder<BackupWorker>()
        .setInitialDelay(BackupPlan.delayToNext(System.currentTimeMillis()) + CATCH_UP_AFTER_MS, TimeUnit.MILLISECONDS)
        .setConstraints(Constraints.Builder().setRequiresCharging(state(context).charging).build())
        .build()

    /** The catch-up job, from inside itself: the next night's goes in after this one finishes. */
    internal fun queueNextCatchUp(context: Context) {
        if (!state(context).enabled) return
        WorkManager.getInstance(context).enqueueUniqueWork(WORK, ExistingWorkPolicy.APPEND_OR_REPLACE, catchUpRequest(context))
    }

    private fun alarms(context: Context) = context.getSystemService(AlarmManager::class.java)

    private fun alarmIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context, 0, Intent(context, NightlyBackupReceiver::class.java).setAction(NightlyBackupReceiver.NIGHT),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Sets the alarm for the next 2 am, or [inMs] from now (debug builds' test). */
    internal fun arm(context: Context, inMs: Long? = null) {
        val now = System.currentTimeMillis()
        alarms(context).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, now + (inMs ?: BackupPlan.delayToNext(now)), alarmIntent(context))
    }

    /**
     * Whether Android lets Splitr run in the background without holding it back: battery usage
     * "Unrestricted". Some phones stop apps at night unless it is (no permission needed to ask).
     */
    fun runsFreely(context: Context): Boolean =
        context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) == true

    /**
     * Splitr's own page in the phone's settings, where Battery (or App battery usage) has
     * Unrestricted. The direct "allow" prompt would need a new permission, so this is one tap more.
     */
    fun batterySettings(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

    /** A folder on the phone's own storage (Downloads and the like), not Drive, OneDrive or an SD card. */
    fun isOnThisPhone(folder: Uri): Boolean = when (folder.authority) {
        "com.android.providers.downloads.documents" -> true
        "com.android.externalstorage.documents" ->
            runCatching { DocumentsContract.getTreeDocumentId(folder).startsWith("primary:") }.getOrDefault(false)
        else -> false
    }

    /** Debug builds only: forget tonight was done and run it in a minute, through the alarm. */
    fun testTonight(context: Context) {
        prefs(context).edit().remove("night").apply()
        arm(context, inMs = 60_000L)
    }

    /**
     * Tonight's backup, from either trigger. Does nothing if tonight is already done, or if it
     * should wait for charging and the phone isn't charging (the catch-up job waits for that).
     */
    suspend fun nightly(app: SplitrApp): Outcome? = running.withLock {
        withContext(Dispatchers.IO) {
            val s = state(app)
            if (!s.enabled) return@withContext null
            val night = BackupPlan.lastNight(System.currentTimeMillis())
            if (prefs(app).getLong("night", 0L) >= night) return@withContext null
            if (s.charging && !app.getSystemService(BatteryManager::class.java).isCharging) return@withContext null
            prefs(app).edit().putLong("night", night).apply()
            runNow(app, BackupPlan.Kind.Auto, force = false)
        }
    }

    /**
     * The backup password, sealed with an AES key that lives in the phone's secure hardware
     * (Android Keystore) and can't be copied off it. Only used to write and open backups here.
     */
    private object Vault {
        private const val ALIAS = "splitr_backup_password"

        private fun key(): SecretKey {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
            return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
                init(
                    KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setKeySize(256)
                        .build(),
                )
            }.generateKey()
        }

        fun seal(password: String): String {
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, key())
            val body = c.doFinal(password.toByteArray(Charsets.UTF_8))
            return Base64.encodeToString(c.iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(body, Base64.NO_WRAP)
        }

        fun open(sealed: String): String? = runCatching {
            val (iv, body) = sealed.split(":").let { Base64.decode(it[0], Base64.NO_WRAP) to Base64.decode(it[1], Base64.NO_WRAP) }
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            String(c.doFinal(body), Charsets.UTF_8)
        }.getOrNull()
    }
}

/** The nightly run: does nothing when nightly backup is off. */
/** The catch-up job: does tonight if the alarm didn't, then queues the next night's. */
class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SplitrApp
        try {
            AutoBackup.nightly(app)
        } finally {
            AutoBackup.queueNextCatchUp(app)
            if (AutoBackup.state(app).enabled) AutoBackup.arm(app)
        }
        return Result.success()
    }
}

/**
 * The 2 am alarm, and the moments it has to be set again: a restart (alarms don't survive
 * one), an app update, and a change of clock or time zone (2 am moves).
 */
class NightlyBackupReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? SplitrApp ?: return
        if (intent.action != NIGHT) {
            AutoBackup.schedule(app, replace = false)
            return
        }
        // The next night first, so nothing that goes wrong below can lose it
        if (AutoBackup.state(app).enabled) AutoBackup.arm(app)
        val pending = goAsync()
        scope.launch {
            try { AutoBackup.nightly(app) } finally { pending.finish() }
        }
    }

    companion object {
        const val NIGHT = "app.splitr.action.NIGHTLY_BACKUP"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
