package app.splitr

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.journeyapps.barcodescanner.BarcodeView
import leakcanary.AppWatcher
import leakcanary.LeakAssertions
import org.junit.Assume.assumeTrue
import org.junit.Test

@SdkSuppress(minSdkVersion = 29)
class PerformanceLeakTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    @Test
    fun sheetsScannerAndSyncReleaseTheirViews() {
        // This journey needs the benchmark fixture, camera and Nearby permissions, and Bluetooth.
        assumeTrue(InstrumentationRegistry.getArguments().getString("performanceLeakAudit") == "true")
        exerciseAndFinishActivity()
        LeakAssertions.assertNoLeaks()
    }

    private fun exerciseAndFinishActivity() {
        val activity = instrumentation.startActivitySync(
            Intent(instrumentation.targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        try {
            repeat(2) {
                tap("Split with a friend")
                await("Just the two of you, no group needed")
                instrumentation.runOnMainSync {
                    val sheet = checkNotNull(WindowInspector.getGlobalWindowViews().lastOrNull {
                        it !== activity.window.decorView && it.isShown
                    })
                    AppWatcher.objectWatcher.expectWeaklyReachable(sheet, "Splitr sheet window after dismissal")
                }
                device.pressBack()
                tap("Groups")
                tap("Join")
                tap("Scan their code")
                await("Point your camera at a friend’s Splitr QR code")
                instrumentation.runOnMainSync {
                    val barcode = checkNotNull(findScanner(activity.window.decorView))
                    AppWatcher.objectWatcher.expectWeaklyReachable(barcode, "Splitr scanner after its screen is closed")
                }
                device.pressBack()
                await("Scan their code")
                device.pressBack()
                tap("Benchmark trip")
                tap("Sync")
                check(device.wait(Until.hasObject(By.desc("QR code to join this group")), TIMEOUT)) { "Nearby did not enter hosting mode" }
                device.pressBack()
                device.pressBack()
                tap("Home")
            }
            LeakAssertions.assertNoLeaks()
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
            instrumentation.waitForIdleSync()
        }
    }

    private fun tap(text: String) {
        await(text)
        checkNotNull(device.findObject(By.text(text)) ?: device.findObject(By.desc(text))).click()
    }

    private fun await(text: String) {
        check(device.wait(Until.hasObject(By.text(text)), TIMEOUT / 2) ||
            device.wait(Until.hasObject(By.desc(text)), TIMEOUT / 2)) { "Could not see '$text'" }
    }

    private fun findScanner(root: View): BarcodeView? {
        if (root is BarcodeView) return root
        if (root !is ViewGroup) return null
        for (index in 0 until root.childCount) {
            findScanner(root.getChildAt(index))?.let { return it }
        }
        return null
    }

    companion object {
        private const val TIMEOUT = 10_000L
    }
}
