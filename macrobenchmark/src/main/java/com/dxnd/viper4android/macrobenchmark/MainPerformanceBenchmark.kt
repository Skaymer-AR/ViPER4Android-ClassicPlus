package com.dxnd.viper4android.macrobenchmark

import android.os.SystemClock
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val APP_PACKAGE = "com.skaymer.viper4android.classicplus"
private const val WARMUP_DELAY_MS = 60_000L
private const val SCROLL_ITERATIONS = 3
private const val SWIPES_PER_DIRECTION = 4
private const val APP_VISIBLE_TIMEOUT_MS = 10_000L

private val expandedSections =
    listOf(
        listOf("Master Limiter", "Limitador maestro"),
        listOf("FET compressor", "Compresor FET"),
        listOf("FIR Equalizer", "Ecualizador FIR"),
        listOf("Reverberation", "Reverberación"),
        listOf("Dynamic System", "Sistema dinámico"),
    )

@RunWith(AndroidJUnit4::class)
class MainPerformanceBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    private val device: UiDevice
        get() = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Test
    fun coldStartup() {
        benchmarkRule.measureRepeated(
            packageName = APP_PACKAGE,
            metrics = listOf(StartupTimingMetric()),
            iterations = 5,
            startupMode = StartupMode.COLD,
            compilationMode = CompilationMode.Full(),
            setupBlock = { pressHome() },
            measureBlock = { startActivityAndWait() },
        )
    }

    @Test
    fun coldClosedListScroll() = measureColdScroll(emptyList())

    @Test
    fun coldExpandedSectionsScroll() = measureColdScroll(expandedSections)

    @Test
    fun coldFirExpandedScroll() = measureColdScroll(listOf(listOf("FIR Equalizer", "Ecualizador FIR")))

    @Test
    fun warmClosedListScrollAfterSixtySeconds() = measureWarmScroll(emptyList())

    @Test
    fun warmExpandedSectionsScrollAfterSixtySeconds() = measureWarmScroll(expandedSections)

    private fun measureColdScroll(expanded: List<List<String>>) {
        benchmarkRule.measureRepeated(
            packageName = APP_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            iterations = SCROLL_ITERATIONS,
            compilationMode = CompilationMode.Full(),
            startupMode = null,
            setupBlock = {
                device.pressHome()
                device.executeShellCommand("am force-stop $APP_PACKAGE")
                startActivityAndWait()
                waitForAppVisible()
                expanded.forEach(::openSection)
                device.waitForIdle()
            },
            measureBlock = { swipeUpAndDown() },
        )
    }

    private fun measureWarmScroll(expanded: List<List<String>>) {
        device.pressHome()
        device.executeShellCommand("am force-stop $APP_PACKAGE")
        device.pressHome()
        device.executeShellCommand(
            "am start -W -n $APP_PACKAGE/com.dxnd.viper4android.ui.MainActivity",
        )
        waitForAppVisible()
        val warmProcessId = appProcessId()
        device.pressHome()
        SystemClock.sleep(WARMUP_DELAY_MS)

        benchmarkRule.measureRepeated(
            packageName = APP_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            iterations = SCROLL_ITERATIONS,
            compilationMode = CompilationMode.Full(),
            startupMode = null,
            setupBlock = {
                device.pressHome()
                startActivityAndWait()
                waitForAppVisible()
                check(appProcessId() == warmProcessId) {
                    "El proceso se reinició: la medición caliente se convirtió en un arranque frío"
                }
                expanded.forEach(::openSection)
                device.waitForIdle()
            },
            measureBlock = { swipeUpAndDown() },
        )
    }

    private fun waitForAppVisible() {
        check(device.wait(Until.hasObject(By.pkg(APP_PACKAGE)), APP_VISIBLE_TIMEOUT_MS)) {
            "La interfaz de ViPER4Android no quedó visible después del lanzamiento"
        }
        device.waitForIdle()
    }

    private fun appProcessId(): String =
        device.executeShellCommand("pidof $APP_PACKAGE").trim().substringBefore(' ').also {
            check(it.isNotBlank()) { "No se encontró el proceso de ViPER4Android" }
        }

    private fun openSection(labels: List<String>) {
        val scrollable = UiScrollable(UiSelector().scrollable(true).instance(0))
        for (label in labels) {
            val visible = device.findObject(By.text(label))
            if (visible != null) {
                visible.click()
                device.waitForIdle()
                return
            }
        }

        for (label in labels) {
            if (scrollable.scrollTextIntoView(label)) {
                val target = device.wait(Until.findObject(By.text(label)), 3_000)
                checkNotNull(target) { "No se encontró el efecto: $label" }.click()
                device.waitForIdle()
                return
            }
        }
        error("No se encontró el efecto: ${labels.joinToString(" / ")}")
    }

    private fun swipeUpAndDown() {
        val width = device.displayWidth
        val height = device.displayHeight
        val x = width / 2
        val top = height / 4
        val bottom = height * 3 / 4
        repeat(SWIPES_PER_DIRECTION) {
            device.swipe(x, bottom, x, top, 45)
            device.swipe(x, top, x, bottom, 45)
        }
        device.waitForIdle()
    }
}
