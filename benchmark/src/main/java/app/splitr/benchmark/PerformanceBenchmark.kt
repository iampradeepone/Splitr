package app.splitr.benchmark

import android.content.Intent
import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test

private const val APP = "app.splitr"
private const val GROUP = "Benchmark trip"
private const val TIMEOUT = 10_000L

private fun UiDevice.requireText(text: String): UiObject2 =
    checkNotNull(wait(Until.findObject(By.text(text)), TIMEOUT)) { "Could not see '$text'" }

private fun MacrobenchmarkScope.openGroup() {
    startActivityAndWait { intent -> intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK) }
    device.requireText(GROUP).click()
    device.requireText("Insights")
}

private fun MacrobenchmarkScope.scrollExpenses() {
    val list = checkNotNull(device.wait(Until.findObject(By.scrollable(true)), TIMEOUT))
    list.setGestureMargin(device.displayWidth / 6)
    repeat(5) { list.fling(Direction.DOWN) }
    check(device.hasObject(By.textStartsWith("Benchmark expense"))) { "No expense rows after scrolling" }
}

class PerformanceBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    @Test fun coldStartupWithoutProfile() = coldStartup(CompilationMode.None())

    @Test fun coldStartupWithProfile() = coldStartup(
        CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
    )

    private fun coldStartup(compilation: CompilationMode) = benchmark.measureRepeated(
        packageName = APP, metrics = listOf(StartupTimingMetric()),
        compilationMode = compilation, startupMode = StartupMode.COLD, iterations = 8,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        device.requireText(GROUP)
    }

    @Test fun scrollLargeGroup() = benchmark.measureRepeated(
        packageName = APP, metrics = listOf(FrameTimingMetric()), iterations = 5,
        setupBlock = {
            pressHome()
            openGroup()
        },
    ) {
        scrollExpenses()
    }

    @Test fun openYearOfInsights() = benchmark.measureRepeated(
        packageName = APP, metrics = listOf(FrameTimingMetric()), iterations = 5,
        setupBlock = {
            pressHome()
            openGroup()
        },
    ) {
        device.requireText("Insights").click()
        device.requireText("1200")
    }
}

class SplitrBaselineProfile {
    @get:Rule val profile = BaselineProfileRule()

    @Test fun capture() = profile.collect(
        packageName = APP,
        includeInStartupProfile = true,
        filterPredicate = { it.substringAfter('L').startsWith("app/splitr/") },
    ) {
        pressHome()
        startActivityAndWait()
        device.requireText(GROUP)
    }
}
