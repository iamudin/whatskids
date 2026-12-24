package com.whatskids.tv

import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.whatskids.tv.di.DefaultAppContainer
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonItem
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.feature.choice.ChoiceTestTags
import com.whatskids.tv.feature.common.ActivityTestTags
import com.whatskids.tv.feature.common.catalogCardTag
import com.whatskids.tv.feature.home.HomeTestTags
import com.whatskids.tv.feature.lesson.LessonTestTags
import com.whatskids.tv.feature.profile.ProfilesTestTags
import com.whatskids.tv.testing.TvRemote
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonFlowTest {

    private val container =
        ApplicationProvider.getApplicationContext<WhatsKidsApplication>().container as DefaultAppContainer
    private val remote = TvRemote()
    private var activity: ActivityScenario<MainActivity>? = null
    private var profileId = 0L

    @Before
    fun startWithoutProfiles() = container.database.clearAllTables()

    @After
    fun closeApp() {
        activity?.close()
    }

    @Test
    fun childFinishesALessonAndHomeRemembersIt() {
        openLearning(AgeGroup.TWO_TO_THREE)
        val colors = catalogCardTag(RowKind.TOPIC, CatalogId.COLORS)
        remote.assertFocused(colors).capture("10-belajar")
        remote.ok().assertFocused(LessonTestTags.CARD).assertText("Merah").capture("11-warna")

        val items = lessonItems(CatalogId.COLORS)
        items.drop(1).forEach { remote.right().assertText(it.title.id) }
        remote.right()
        answerQuiz(items, captureAs = "12-kuis")
        remote.assertFocused(ActivityTestTags.DONE).assertText("Hebat, Budi!").capture("13-selesai")

        remote.ok().assertFocused(colors)
        remote.back().assertFocused(HomeTestTags.START)
        remote.down().down()
        remote.assertFocused(catalogCardTag(RowKind.CONTINUE, CatalogId.COLORS)).capture("14-lanjutkan")
        assertEquals(1, savedProgress().completions)
    }

    @Test
    fun unfinishedLessonContinuesFromTheSameCard() {
        openLearning(AgeGroup.FOUR_TO_FIVE)
        val letters = catalogCardTag(RowKind.TOPIC, CatalogId.LETTERS)
        remote.assertFocused(letters).ok().assertFocused(LessonTestTags.CARD).assertText("Apel").capture("15-huruf")
        remote.right().assertText("Bola")
        remote.right().assertText("Cangkir")
        remote.left().assertText("Bola")
        // Atas dan bawah tidak boleh menghilangkan fokus dari kartu.
        remote.up().down().assertFocused(LessonTestTags.CARD)

        remote.back().assertFocused(letters)
        remote.ok().assertText("Bola")
        assertEquals(1, savedProgress().lastIndex)
        assertEquals(3, savedProgress().seenCount)
    }

    @Test
    fun countingQuizShowsTheStarsToCount() {
        openLearning(AgeGroup.FOUR_TO_FIVE)
        remote.assertFocused(catalogCardTag(RowKind.TOPIC, CatalogId.LETTERS))
        remote.right().assertFocused(catalogCardTag(RowKind.TOPIC, CatalogId.NUMBERS))
        remote.ok().assertText("Satu").capture("16-angka")
        remote.back().right().assertFocused(catalogCardTag(RowKind.TOPIC, CatalogId.COUNTING))
        remote.ok()
        val items = lessonItems(CatalogId.COUNTING)
        items.forEach { remote.assertText(it.title.id).right() }
        remote.awaitAny(ChoiceTestTags.PROMPT)
        remote.capture("17-kuis-menghitung")

        // Tombol dengar lagi bisa dicapai dari pilihan jawaban, lalu kembali lagi.
        val options = items.map { ChoiceTestTags.option(it.id) }
        remote.awaitFocusIn(options)
        remote.up().assertFocused(ChoiceTestTags.REPEAT).ok()
        remote.down().awaitFocusIn(options)
    }

    /** Mencari jawaban lewat teks pertanyaan, sama seperti anak yang mendengarkannya. */
    private fun answerQuiz(items: List<LessonItem>, captureAs: String) {
        val options = items.map { ChoiceTestTags.option(it.id) }
        var answered = 0
        while (remote.awaitAny(ChoiceTestTags.PROMPT, ActivityTestTags.DONE) == ChoiceTestTags.PROMPT) {
            val prompt = remote.textOf(ChoiceTestTags.PROMPT)
            if (answered++ == 0) remote.capture(captureAs)
            val answer = ChoiceTestTags.option(items.single { it.prompt.id == prompt }.id)
            if (remote.awaitFocusIn(options) != answer) {
                // Jawaban pertama sengaja keliru: soal harus tetap terbuka.
                remote.ok().assertText("Coba lagi, ya!")
                remote.right().assertFocused(answer)
            }
            remote.ok()
            remote.awaitGone(prompt)
        }
        assertEquals(3, answered)
    }

    private fun openLearning(ageGroup: AgeGroup) {
        profileId = runBlocking {
            container.profileRepository.addProfile(
                NewChildProfile("Budi", Avatar.PANDA, ageGroup, LearningLanguage.INDONESIAN),
            )
        }
        activity = ActivityScenario.launch(MainActivity::class.java)
        remote.assertFocused(ProfilesTestTags.profile(profileId)).ok().assertFocused(HomeTestTags.START).ok()
    }

    private fun lessonItems(topic: CatalogId) =
        runBlocking { checkNotNull(container.lessonRepository.getLesson(topic)).items }

    private fun savedProgress() =
        runBlocking { container.progressRepository.observeProgress(profileId).first().single() }
}
