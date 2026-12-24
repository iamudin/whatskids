package com.whatskids.tv

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.whatskids.tv.domain.model.SectionId
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.section.SectionTestTags
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Menekan tombol D-pad sungguhan, sama seperti remote TV. */
@RunWith(AndroidJUnit4::class)
class RemoteNavigationTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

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
        val found = device.wait(Until.hasObject(By.res(tag).focused(true)), TIMEOUT_MS)
        assertTrue("Elemen '$tag' seharusnya fokus, tetapi ${describeFocus()}", found == true)
    }

    /** Membedakan bug fokus di aplikasi dari dialog sistem emulator yang menutupi layar. */
    private fun describeFocus(): String {
        val focused = device.findObject(By.focused(true))
        return "paket di depan=${device.currentPackageName}, fokus=${focused?.resourceName ?: "tidak ada"}"
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
