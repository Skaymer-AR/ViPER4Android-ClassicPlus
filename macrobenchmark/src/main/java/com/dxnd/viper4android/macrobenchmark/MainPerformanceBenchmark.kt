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
private const val AFTER_STARTUP_DELAY_MS = 60_000L
private const val SCROLL_ITERATIONS = 3
private const val SETTLED_SCROLL_ITERATIONS = 3
private const val SWIPES_PER_DIRECTION = 4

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
    fun closedListScrollImmediately() = measureScroll(SETTLED_SCROLL_ITERATIONS, emptyList())

    @Test
    fun expandedEffectsScrollImmediately() =
        measureScroll(
            SETTLED_SCROLL_ITERATIONS,
            listOf(
                listOf("Master Limiter", "Limitador maestro"),
                listOf("FET compressor", "Compresor FET"),
                listOf("FIR Equalizer", "Ecualizador FIR"),
                listOf("Reverberation", "Reverberación"),
                listOf("Dynamic System", "Sistema dinámico"),
            ),
        )

    @Test
    fun firExpandedScrollImmediately() =
        measureScroll(
            SETTLED_SCROLL_ITERATIONS,
            listOf(listOf("FIR Equalizer", "Ecualizador FIR")),
        )

    @Test
    fun closedListScrollAfterSixtySeconds() = measureScroll(SCROLL_ITERATIONS, emptyList(), AFTER_STARTUP_DELAY_MS)

    @Test
    fun expandedEffectsScrollAfterSixtySeconds() =
        measureScroll(
            SCROLL_ITERATIONS,
            listOf(
                listOf("Master Limiter", "Limitador maestro"),
                listOf("FET compressor", "Compresor FET"),
                listOf("FIR Equalizer", "Ecualizador FIR"),
                listOf("Reverberation", "Reverberación"),
                listOf("Dynamic System", "Sistema dinámico"),
            ),
            AFTER_STARTUP_DELAY_MS,
        )

    @Test
    fun firExpandedScrollAfterSixtySeconds() =
        measureScroll(
            SCROLL_ITERATIONS,
            listOf(listOf("FIR Equalizer", "Ecualizador FIR")),
            AFTER_STARTUP_DELAY_MS,
        )

    private fun measureScroll(
        iterations: Int,
        expandedSections: List<List<String>>,
        delayBeforeScrollMs: Long = 0L,
    ) {
        benchmarkRule.measureRepeated(
            packageName = APP_PACKAGE,
            metrics = listOf(FrameTimingMetric()),
            iterations = iterations,
            compilationMode = CompilationMode.Full(),
            startupMode = null,
            setupBlock = {
                pressHome()
                device.executeShellCommand("am force-stop $APP_PACKAGE")
                startActivityAndWait()
                device.waitForIdle()
                expandedSections.forEach(::openSection)
                if (delayBeforeScrollMs > 0) SystemClock.sleep(delayBeforeScrollMs)
            },
            measureBlock = { swipeUpAndDown() },
        )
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
