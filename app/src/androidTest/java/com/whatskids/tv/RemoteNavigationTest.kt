package com.whatskids.tv

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.di.DefaultAppContainer
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.feature.comingsoon.ComingSoonTestTags
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.profile.AddProfileTestTags
import com.whatskids.tv.feature.profile.ProfilesTestTags
import com.whatskids.tv.feature.welcome.WelcomeTestTags
import com.whatskids.tv.testing.TvRemote
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteNavigationTest {

    private val container =
        ApplicationProvider.getApplicationContext<WhatsKidsApplication>().container as DefaultAppContainer
    private val remote = TvRemote()
    private var activity: ActivityScenario<MainActivity>? = null

    @Before
    fun startWithoutProfiles() = container.database.clearAllTables()

    @After
    fun closeApp() {
        activity?.close()
    }

    @Test
    fun firstRunCreatesAProfileUsingOnlyTheRemote() {
        openApp()
        remote.assertFocused(WelcomeTestTags.START).assertText("Halo, aku Bimo!").capture("1-welcome")

        remote.ok().assertFocused(AddProfileTestTags.key('A'))
        typeName("BUDI")
        remote.assertText("Budi").capture("2-nama")
        moveToNext()

        remote.ok().assertFocused(option(Avatar.CAT.key)).capture("3-avatar")
        remote.right().right().assertFocused(option(Avatar.PANDA.key))
        remote.ok().assertFocused(option(AgeGroup.TWO_TO_THREE.key)).capture("4-usia")
        remote.right().assertFocused(option(AgeGroup.FOUR_TO_FIVE.key))
        remote.ok().assertFocused(option(LearningLanguage.INDONESIAN.key)).capture("5-bahasa")

        remote.ok().assertFocused(HomeTestTags.START).assertText("Halo, Budi!").capture("6-home")
        // Setelah profil dibuat, Back menuju pemilihan profil, bukan kembali ke formulir.
        remote.back().assertText("Siapa yang mau main?").capture("7-profil")
    }

    @Test
    fun emptyNameIsExplainedAndFocusStays() {
        openApp()
        remote.assertFocused(WelcomeTestTags.START).ok().assertFocused(AddProfileTestTags.key('A'))
        moveToNext()
        remote.ok().assertText("Tulis namanya dulu, ya!").assertFocused(AddProfileTestTags.NEXT)
    }

    @Test
    fun backInTheFormReturnsToThePreviousAnswer() {
        openApp()
        remote.assertFocused(WelcomeTestTags.START).ok().assertFocused(AddProfileTestTags.key('A')).ok()
        moveToNext()
        remote.ok().assertFocused(option(Avatar.CAT.key))
        remote.right().assertFocused(option(Avatar.RABBIT.key))
        remote.ok().assertFocused(option(AgeGroup.TWO_TO_THREE.key))

        remote.back().assertFocused(option(Avatar.RABBIT.key))
        remote.back().assertFocused(AddProfileTestTags.key('A'))
        remote.back().assertFocused(WelcomeTestTags.START)
    }

    @Test
    fun profileSelectionRemembersTheLastChild() {
        val first = addProfile("Budi", AgeGroup.TWO_TO_THREE)
        val second = addProfile("Siti", AgeGroup.FOUR_TO_FIVE)
        openApp()
        remote.assertFocused(ProfilesTestTags.profile(first))
        remote.right().assertFocused(ProfilesTestTags.profile(second))
        remote.right().assertFocused(ProfilesTestTags.ADD)
        remote.left().assertFocused(ProfilesTestTags.profile(second))

        remote.ok().assertFocused(HomeTestTags.START).assertText("Halo, Siti!")
        remote.up().assertFocused(HomeTestTags.PROFILE)
        remote.ok().assertFocused(ProfilesTestTags.profile(second))
    }

    @Test
    fun everyCardOnHomeIsReachable() {
        openHome(AgeGroup.TWO_TO_THREE)
        remote.assertCircleNotClipped(HomeTestTags.PROFILE)
        val topics = listOf(
            CatalogId.COLORS, CatalogId.SHAPES, CatalogId.SOUNDS, CatalogId.ANIMALS, CatalogId.OBJECTS,
            CatalogId.BODY, CatalogId.VEHICLES, CatalogId.GUESS_SOUND,
        )
        listOf(cards(CatalogKind.SECTION), topics.map(::homeCard), cards(CatalogKind.HABIT))
            .forEachIndexed { index, row ->
                remote.down()
                visitWholeRow(row)
                remote.capture("8-home-baris-${index + 1}")
            }

        // Naik sampai atas harus menampilkan header secara utuh lagi.
        repeat(4) { remote.up() }
        remote.assertFocused(HomeTestTags.PROFILE).assertCircleNotClipped(HomeTestTags.PARENT)
    }

    @Test
    fun returningToARowKeepsItsCard() {
        openHome(AgeGroup.FOUR_TO_FIVE)
        val sections = cards(CatalogKind.SECTION)
        remote.down()
        moveToStart(sections)
        remote.right().right().assertFocused(sections[2])
        remote.up().assertFocused(HomeTestTags.START)
        remote.down().assertFocused(sections[2])
    }

    @Test
    fun backFromACardDeepInHomeReturnsToThatCard() {
        openHome(AgeGroup.FOUR_TO_FIVE)
        val habits = cards(CatalogKind.HABIT)
        remote.down().awaitFocusIn(cards(CatalogKind.SECTION))
        remote.down().awaitFocusIn(cards(CatalogKind.TOPIC))
        remote.down()
        moveToStart(habits)
        remote.right().right().right().assertFocused(habits[3])

        remote.ok().assertFocused(ComingSoonTestTags.BACK).capture("9-segera-hadir")
        remote.back().assertFocused(habits[3])
        remote.ok().assertFocused(ComingSoonTestTags.BACK)
        remote.ok().assertFocused(habits[3])
    }

    @Test
    fun parentButtonOpensOnlyThePlaceholder() {
        openHome(AgeGroup.TWO_TO_THREE)
        remote.up().assertFocused(HomeTestTags.PROFILE)
        remote.right().assertFocused(HomeTestTags.PARENT)
        remote.ok().assertFocused(ComingSoonTestTags.BACK).assertText("Hadir di Phase 8")
        remote.back().assertFocused(HomeTestTags.PARENT)
    }

    private fun openApp() {
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun openHome(ageGroup: AgeGroup) {
        val id = addProfile("Budi", ageGroup)
        openApp()
        remote.assertFocused(ProfilesTestTags.profile(id)).ok().assertFocused(HomeTestTags.START)
    }

    private fun addProfile(nickname: String, ageGroup: AgeGroup): Long = runBlocking {
        container.profileRepository.addProfile(
            NewChildProfile(nickname, Avatar.PANDA, ageGroup, LearningLanguage.INDONESIAN),
        )
    }

    private fun visitWholeRow(row: List<String>) {
        moveToStart(row)
        row.drop(1).forEach { tag -> remote.right().assertFocused(tag) }
        // Menekan kanan di ujung baris tidak boleh menghilangkan fokus.
        remote.right().assertFocused(row.last())
    }

    private fun moveToStart(row: List<String>) {
        val start = row.indexOf(remote.awaitFocusIn(row))
        for (index in start - 1 downTo 0) remote.left().assertFocused(row[index])
    }

    /** Mengetik lewat keyboard huruf, dimulai dari huruf A. Setiap baris berisi 7 tombol. */
    private fun typeName(name: String) {
        var position = 0
        name.forEach { letter ->
            val target = letter - 'A'
            repeat(target / 7 - position / 7) { remote.down() }
            repeat(position / 7 - target / 7) { remote.up() }
            repeat(target % 7 - position % 7) { remote.right() }
            repeat(position % 7 - target % 7) { remote.left() }
            remote.assertFocused(AddProfileTestTags.key(letter)).ok()
            position = target
        }
    }

    /** Tombol Lanjut berada di bawah baris terakhir keyboard. */
    private fun moveToNext() {
        repeat(4) { remote.down() }
        remote.assertFocused(AddProfileTestTags.NEXT)
    }

    private fun cards(kind: CatalogKind) = CatalogId.entries.filter { it.kind == kind }.map(::homeCard)

    private fun homeCard(id: CatalogId) = catalogCardTag(RowKind.SECTION, id)

    private fun option(key: String) = AddProfileTestTags.option(key)
}
