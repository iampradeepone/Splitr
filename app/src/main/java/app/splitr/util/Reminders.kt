package app.splitr.util

import app.splitr.data.pendingReminderAmount
import app.splitr.str
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import app.splitr.MainActivity
import app.splitr.R
import app.splitr.SplitrApp
import app.splitr.data.Money
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

object Notifications {
    private const val CH_REMIND = "reminders"
    private const val CH_BUDGET = "budget"
    private const val CH_REPEAT = "repeating"
    private const val CH_BACKUP = "backup"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(NotificationChannel(CH_REMIND, str(R.string.payment_reminders), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = str(R.string.nudges_you_set_to_follow_up)
        })
        nm.createNotificationChannel(NotificationChannel(CH_BUDGET, str(R.string.budget_alerts), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = str(R.string.when_a_group_gets_close_to)
        })
        nm.createNotificationChannel(NotificationChannel(CH_BACKUP, str(R.string.nightly_backup), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = str(R.string.when_a_nightly_backup_doesnt_run)
        })
        nm.createNotificationChannel(NotificationChannel(CH_REPEAT, str(R.string.repeating_expenses), NotificationManager.IMPORTANCE_LOW).apply {
            description = str(R.string.when_a_repeating_expense_is_added)
        })
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Opens Splitr at [route] (e.g. "settle/12"). Each notification gets its own request code so routes don't overwrite each other. */
    fun openApp(context: Context, route: String? = null, requestCode: Int = 0): PendingIntent = PendingIntent.getActivity(
        context, requestCode,
        Intent().setClassName(context, "${context.packageName}.${MainActivity.NOTIFICATION_ENTRY}")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply { if (route != null) putExtra(MainActivity.EXTRA_ROUTE, route) },
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /**
     * With App Lock on, a notification says only that there's something to look at: no names or
     * amounts on the lock screen or in the shade. [privateTitle]/[privateText] are used then.
     */
    private fun post(context: Context, channel: String, id: Int, title: String, text: String, route: String?, privateTitle: String, privateText: String) {
        if (!canPost(context)) return
        val locked = (context.applicationContext as? SplitrApp)?.profileStore?.profile?.value?.lock == true
        val shownTitle = if (locked) privateTitle else title
        val shownText = if (locked) privateText else text
        val public = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_splitr)
            .setColor(0xFF0A4E53.toInt())
            .setContentTitle(privateTitle)
            .setContentText(privateText)
            .build()
        val n = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_stat_splitr)
            .setColor(0xFF0A4E53.toInt())
            .setContentTitle(shownTitle)
            .setContentText(shownText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(shownText))
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(public)
            .setContentIntent(openApp(context, route, id))
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, n)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the post: nothing to do.
        }
    }

    /** Opens the group's Settle Up, where you can send another nudge. */
    fun reminder(context: Context, id: Int, title: String, text: String, groupId: Long) =
        post(context, CH_REMIND, id, title, text, "settle/${groupId}", str(R.string.payment_reminder), str(R.string.open_splitr_to_see_who_still))

    /** "Rent for January added": opens the group. */
    fun repeatAdded(context: Context, id: Int, title: String, text: String, groupId: Long) =
        post(context, CH_REPEAT, id, title, text, "group/${groupId}", str(R.string.repeating_expense_added), str(R.string.open_splitr_to_see_it))

    /** "Last night's backup didn't run": opens Backup & restore, where the fix is. */
    fun backupFailed(context: Context, why: String) =
        post(context, CH_BACKUP, 0x5B4C, str(R.string.last_nights_backup_didnt_run), why, "backup", str(R.string.last_nights_backup_didnt_run), str(R.string.open_splitr_to_fix_it))

    /** Opens the group. */
    fun budget(context: Context, id: Int, title: String, text: String, groupId: Long) =
        post(context, CH_BUDGET, id, title, text, "group/${groupId}", str(R.string.budget_alert), str(R.string.a_group_is_close_to_its))
}

/** Runs once, a few days later, and only nudges if the money is still owed. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val groupId = inputData.getLong("group", -1)
        val from = inputData.getLong("from", -1)
        val to = inputData.getLong("to", -1)
        val repo = (applicationContext as SplitrApp).repository
        val data = repo.data.first()
        val group = data.group(groupId) ?: return Result.success()
        val owed = pendingReminderAmount(data, groupId, from, to)
        if (owed <= 0) return Result.success() // already settled: stay quiet
        val debtor = data.member(from)?.name ?: str(R.string.someone)
        val creditor = data.member(to)?.let { if (it.isMe) str(R.string.you).lowercase() else it.name } ?: str(R.string.the_group)
        Notifications.reminder(
            applicationContext, ((groupId * 31 + from) * 31 + to).toInt(),
            str(R.string.x_still_owes_x, debtor, Money.format(owed)),
            str(R.string.x_x_to_x_is_unpaid, data.titleOf(group), Money.format(owed), creditor),
            groupId,
        )
        return Result.success()
    }

    companion object {
        fun schedule(context: Context, groupId: Long, from: Long, to: Long, days: Long = 3) {
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(days, TimeUnit.DAYS)
                .setInputData(workDataOf("group" to groupId, "from" to from, "to" to to))
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork("remind-${groupId}-${from}-${to}", ExistingWorkPolicy.REPLACE, request)
        }
    }
}

/**
 * Once a day (v1.31): adds the repeating expenses that have come due while the app wasn't opened,
 * and posts a note for each unless that's turned off in Profile. No network, no new permission.
 */
class RecurringWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as SplitrApp
        val added = app.repository.runRecurring()
        if (added.isEmpty() || !app.profileStore.profile.value.repeatAlerts) return Result.success()
        val data = app.repository.data.first()
        added.takeLast(5).forEach { c ->
            val group = data.group(c.expense.groupId)?.let { data.titleOf(it) }.orEmpty()
            Notifications.repeatAdded(
                applicationContext, c.expense.uuid.hashCode(),
                str(R.string.x_for_x_added, c.expense.title, RepeatText.period(c.rule.freq, c.expense.createdAt)),
                if (c.ways > 1) str(R.string.x_x_split_x_ways, group, Money.format(c.expense.amount), c.ways) else str(R.string.x_dot_x, group, Money.format(c.expense.amount)),
                c.expense.groupId,
            )
        }
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val request = androidx.work.PeriodicWorkRequestBuilder<RecurringWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("recurring", androidx.work.ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
