package com.whatskids.tv

import android.os.Build
import android.os.SystemClock
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.section.SectionTestTags
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Menekan tombol D-pad sungguhan, sama seperti remote TV. */
@RunWith(AndroidJUnit4::class)
class RemoteNavigationTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    @Test
    fun firstCardHasInitialFocus() {
        assertFocused(card(SectionId.LEARNING))
    }

    @Test
    fun dpadReachesEveryCardAndStopsAtTheEnds() {
        assertFocused(card(SectionId.LEARNING))
        SectionId.entries.drop(1).forEach { id ->
            device.pressDPadRight()
            assertFocused(card(id))
        }
        device.pressDPadRight()
        assertFocused(card(SectionId.entries.last()))

        SectionId.entries.dropLast(1).reversed().forEach { id ->
            device.pressDPadLeft()
            assertFocused(card(id))
        }
    }

    @Test
    fun remoteBackReturnsToTheSameCard() {
        openGames()
        device.pressBack()
        assertFocused(card(SectionId.GAMES))
    }

    @Test
    fun onScreenBackButtonReturnsToTheSameCard() {
        openGames()
        device.pressDPadCenter()
        assertFocused(card(SectionId.GAMES))
    }

    private fun openGames() {
        assertFocused(card(SectionId.LEARNING))
        device.pressDPadRight()
        assertFocused(card(SectionId.GAMES))
        device.pressDPadCenter()
        assertFocused(SectionTestTags.BACK)
    }

    private fun card(id: SectionId) = HomeTestTags.sectionCard(id)

    private fun assertFocused(tag: String) {
        val selector = By.res(tag).focused(true)
        val deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        while (SystemClock.uptimeMillis() < deadline) {
            clearAccessibilityCache()
            if (device.hasObject(selector)) return
            SystemClock.sleep(POLL_MS)
        }
        fail("Elemen '$tag' seharusnya fokus, tetapi ${describeFocus()}")
    }

    /**
     * UiAutomator menyimpan salinan pohon layar yang bisa basi setelah fokus Compose berpindah.
     * Tanpa ini, test membaca fokus lama dan gagal walaupun aplikasi sudah benar.
     */
    private fun clearAccessibilityCache() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            instrumentation.uiAutomation.clearCache()
        }
    }

    /** Membedakan bug fokus di aplikasi dari dialog sistem yang menutupi layar. */
    private fun describeFocus(): String {
        val focused = runCatching { device.findObject(By.focused(true))?.resourceName }.getOrNull()
        return "paket di depan=${device.currentPackageName}, fokus=${focused ?: "tidak ada"}"
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val POLL_MS = 100L
    }
}
