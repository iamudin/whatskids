package com.whatskids.tv

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.parental.ParentPage
import com.whatskids.tv.feature.parental.ParentTestTags
import com.whatskids.tv.feature.parental.PinTestTags
import com.whatskids.tv.feature.profile.AddProfileTestTags
import com.whatskids.tv.feature.profile.ProfilesTestTags
import com.whatskids.tv.feature.screentime.TimeUpTestTags
import com.whatskids.tv.testing.TvApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val PIN = "2580"

@RunWith(AndroidJUnit4::class)
class ParentModeTest {

    @get:Rule
    val app = TvApp()

    private val remote = app.remote

    @Test
    fun firstPinIsCreatedAndAskedAgainEveryTime() {
        app.openHome(AgeGroup.TWO_TO_THREE)
        openParentArea()
        remote.assertText("Khusus orang tua").capture("50-soal")
        val (a, b) = Regex("\\d+").findAll(remote.textOf(PinTestTags.QUESTION)).map { it.value.toInt() }.toList()
        type((a * b).toString())
        remote.assertText("Buat PIN orang tua")
        type(PIN)
        remote.assertText("Ketik PIN sekali lagi").capture("51-ulang-pin")
        type(PIN)
        remote.assertFocused(page(ParentPage.TIME)).assertText("Hari ini: 0 menit")

        // Keluar dan masuk lagi selalu meminta PIN.
        remote.back().assertFocused(HomeTestTags.PARENT).ok().assertText("Masukkan PIN orang tua")
        type("2589")
        remote.assertText("PIN belum cocok. Coba lagi.").capture("52-pin-salah")
        type(PIN)
        remote.assertFocused(page(ParentPage.TIME))
    }

    @Test
    fun everyPageOpensAndSettingsReachTheChild() {
        openWithPin()
        remote.capture("53-waktu")
        ParentPage.entries.drop(1).forEach { page ->
            remote.down().assertFocused(page(page)).capture("54-${page.name.lowercase()}")
        }
        remote.up().assertFocused(page(ParentPage.ACCOUNT)).right().assertFocused(ParentTestTags.PRIVACY).ok()
        remote.assertFocused(ParentTestTags.CANCEL).capture("61-privasi").ok().assertFocused(page(ParentPage.ACCOUNT))
        repeat(ParentPage.ACCOUNT.ordinal - ParentPage.CONTENT.ordinal) { remote.up() }
        remote.assertFocused(page(ParentPage.CONTENT)).right()

        val games = ParentTestTags.section(CatalogId.GAMES.key)
        val row = listOf(CatalogId.LEARNING, CatalogId.GAMES, CatalogId.CINEMA).map { ParentTestTags.section(it.key) }
        app.moveInRow(row, games)
        remote.ok()
        awaitTrue("bagian disembunyikan") {
            CatalogId.GAMES in app.container.childSettingsRepository.observeSettings(app.profileId).first().hiddenSections
        }

        remote.back().assertFocused(HomeTestTags.PARENT).down().assertFocused(HomeTestTags.START).down()
        app.moveInRow(listOf(CatalogId.LEARNING, CatalogId.CINEMA).map(app::card), app.card(CatalogId.CINEMA))
    }

    @Test
    fun timeLimitEndsPlayAndParentsCanExtendIt() {
        openWithPin()
        remote.right()
        val limits = listOf(null, 15, 30).map(ParentTestTags::limit)
        app.moveInRow(limits, limits[1])
        remote.ok()
        awaitTrue("batas tersimpan") {
            app.container.childSettingsRepository.observeSettings(app.profileId).first().dailyLimitMinutes == 15
        }
        remote.back().assertFocused(HomeTestTags.PARENT)

        runBlocking { app.container.usageRepository.addSeconds(app.profileId, 15 * 60) }
        remote.assertFocused(TimeUpTestTags.PROFILES).assertText("Waktunya istirahat!").capture("55-istirahat")
        // Memilih profil yang sama tidak membuka jalan pintas.
        remote.ok().assertFocused(ProfilesTestTags.profile(app.profileId)).ok()
        remote.assertFocused(TimeUpTestTags.PROFILES)

        remote.right().assertFocused(TimeUpTestTags.PARENT).ok().assertText("Masukkan PIN orang tua")
        type(PIN)
        remote.assertFocused(page(ParentPage.TIME)).right()
        app.moveInRow(limits, limits[1])
        remote.down().assertFocused(ParentTestTags.EXTRA_TIME).capture("56-tambah-waktu").ok()
        remote.back().assertFocused(HomeTestTags.START)
    }

    @Test
    fun childCanBeEditedAndDeletedOnlyWithConfirmation() {
        openWithPin()
        openPage(ParentPage.PROFILE)
        remote.right().assertFocused(ParentTestTags.EDIT_CHILD).ok()
        remote.assertFocused(AddProfileTestTags.key('A')).assertText("Budi").back()
        remote.assertFocused(page(ParentPage.PROFILE)).right().assertFocused(ParentTestTags.EDIT_CHILD)

        remote.right().assertFocused(ParentTestTags.DELETE_CHILD).ok()
        remote.assertFocused(ParentTestTags.CANCEL).capture("57-hapus").ok()
        assertEquals(1, runBlocking { app.container.profileRepository.observeProfiles().first() }.size)

        remote.assertFocused(page(ParentPage.PROFILE)).right().right().assertFocused(ParentTestTags.DELETE_CHILD).ok()
        remote.assertFocused(ParentTestTags.CANCEL).right().assertFocused(ParentTestTags.CONFIRM).ok()
        awaitTrue("profil terhapus") { app.container.profileRepository.observeProfiles().first().isEmpty() }
    }

    @Test
    fun interfaceLanguageChangesWithoutLeavingTheParentArea() {
        openWithPin()
        openPage(ParentPage.LANGUAGE)
        val languages = LearningLanguage.entries.map { ParentTestTags.language(it.key) }
        remote.right()
        app.moveInRow(languages, languages[1])
        remote.ok().assertText("App language")
        remote.back().assertText("Hello, Budi!")
    }

    @Test
    fun addingAChildNeedsThePin() {
        runBlocking { app.container.parentLock.setPin(PIN) }
        app.openHome(AgeGroup.TWO_TO_THREE)
        remote.back().assertFocused(ProfilesTestTags.profile(app.profileId))
        remote.right().assertFocused(ProfilesTestTags.ADD).ok().assertText("Masukkan PIN orang tua")
        type(PIN)
        remote.assertFocused(AddProfileTestTags.key('A'))
    }

    private fun openWithPin() {
        runBlocking { app.container.parentLock.setPin(PIN) }
        app.openHome(AgeGroup.TWO_TO_THREE)
        openParentArea()
        type(PIN)
        remote.assertFocused(page(ParentPage.TIME))
    }

    private fun openParentArea() {
        remote.up().assertFocused(HomeTestTags.PROFILE).right().assertFocused(HomeTestTags.PARENT).ok()
        remote.assertFocused(PinTestTags.digit(5))
    }

    private fun openPage(page: ParentPage) {
        repeat(page.ordinal) { remote.down() }
        remote.assertFocused(page(page))
    }

    /** Berjalan dari angka ke angka dengan tombol arah, seperti remote tanpa tombol angka. */
    private fun type(digits: String) {
        val rows = listOf("123", "456", "789")
        fun rowOf(digit: Char) = if (digit == '0') 3 else rows.indexOfFirst { digit in it }
        fun columnOf(digit: Char) = if (digit == '0') 1 else rows[rowOf(digit)].indexOf(digit)
        var current = remote.awaitFocusIn((0..9).map(PinTestTags::digit)).last()
        for (digit in digits) {
            // Angka 0 hanya bisa dicapai dari kolom tengah.
            if (current == '0' && digit != '0') { remote.up(); current = '8' }
            val column = columnOf(digit)
            while (columnOf(current) < column) { remote.right(); current = rows[rowOf(current)][columnOf(current) + 1] }
            while (columnOf(current) > column) { remote.left(); current = rows[rowOf(current)][columnOf(current) - 1] }
            while (rowOf(current) < rowOf(digit)) {
                remote.down()
                current = if (rowOf(current) == 2) '0' else rows[rowOf(current) + 1][column]
            }
            while (rowOf(current) > rowOf(digit)) { remote.up(); current = rows[rowOf(current) - 1][column] }
            remote.assertFocused(PinTestTags.digit(digit.digitToInt())).ok()
        }
    }

    private fun page(page: ParentPage) = ParentTestTags.page(page)

    private fun awaitTrue(what: String, condition: suspend () -> Boolean) {
        repeat(100) {
            if (runBlocking { condition() }) return
            Thread.sleep(100)
        }
        assertTrue("Tidak tercapai: $what", false)
    }
}
