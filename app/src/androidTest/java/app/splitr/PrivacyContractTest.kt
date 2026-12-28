package app.splitr

import android.content.ComponentName
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import app.splitr.data.SplitrDatabase
import app.splitr.util.Notifications
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class PrivacyContractTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test
    fun manifestKeepsNotificationEntryPrivate() {
        val manager = context.packageManager
        val entry = ComponentName(context, "${context.packageName}.${MainActivity.NOTIFICATION_ENTRY}")
        assertFalse(manager.getActivityInfo(entry, 0).exported)
        assertTrue(manager.getActivityInfo(ComponentName(context, MainActivity::class.java), 0).exported)
        val scanner = ComponentName(context.packageName, "com.journeyapps.barcodescanner.CaptureActivity")
        assertFalse(manager.getActivityInfo(scanner, 0).exported)
    }

    @Test
    fun notificationPendingIntentStillOpensTheGroup() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("privacyNotificationAudit") == "true")
        val db = SplitrDatabase.create(context)
        val groupId = try {
            runBlocking { checkNotNull(db.dao().groupByUuid("performance-fixture")).id }
        } finally {
            db.close()
        }
        Notifications.openApp(context, "group/$groupId", requestCode = 1001).send()
        val device = UiDevice.getInstance(instrumentation)
        assertTrue(device.wait(Until.hasObject(By.text("History")), 10_000))
    }
}
