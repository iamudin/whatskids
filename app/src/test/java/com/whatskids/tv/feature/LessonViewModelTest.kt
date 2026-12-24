package com.whatskids.tv.feature

import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.QuizBuilder
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.choice.PRAISE_DURATION_MS
import com.whatskids.tv.feature.lesson.LessonSources
import com.whatskids.tv.feature.lesson.LessonUiState
import com.whatskids.tv.feature.lesson.LessonViewModel
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingEffects
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.RecordingNarrator
import com.whatskids.tv.testing.childProfile
import kotlin.random.Random
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val narrator = RecordingNarrator()
    private val effects = RecordingEffects()
    private val logger = RecordingLogger()

    @Test
    fun firstCardIsShownReadAloudAndRecorded() = runTest {
        val progress = FakeProgressRepository()
        val viewModel = lesson("colors", progress)

        assertEquals(0, viewModel.exploring().index)
        assertEquals("Merah", narrator.lastLines.single().text)
        assertEquals("colors_red", narrator.lastLines.single().clip)
        assertEquals(LessonProgress(CatalogId.COLORS, 0, 1, 0), progress.saved.single())
    }

    @Test
    fun lessonResumesAtTheLastCard() = runTest {
        val progress = FakeProgressRepository(listOf(LessonProgress(CatalogId.ANIMALS, 4, 5, 0)))

        assertEquals(4, lesson("animals", progress).exploring().index)
    }

    @Test
    fun previousStopsAtTheFirstCard() = runTest {
        val viewModel = lesson("colors")
        viewModel.onNext()
        repeat(3) { viewModel.onPrevious() }

        assertEquals(0, viewModel.exploring().index)
    }

    @Test
    fun bilingualTopicReadsBothLanguagesAndAsksInTheNewOne() = runTest {
        val viewModel = lesson("basic_language", age = AgeGroup.FOUR_TO_FIVE)
        assertEquals(listOf("Apel", "Apple"), narrator.lastLines.map { it.text })

        viewModel.skipToQuiz()

        assertEquals(LearningLanguage.ENGLISH, viewModel.quiz().language)
        assertTrue(narrator.lastLines.single().text.startsWith("Where is the"))
    }

    @Test
    fun wrongAnswerInvitesARetryWithoutEndingTheQuestion() = runTest {
        val viewModel = lesson("colors")
        viewModel.skipToQuiz()
        val round = viewModel.quiz().round
        val wrong = round.options.first { it.id != round.answerId }

        viewModel.onAnswer(wrong.id)

        val state = viewModel.quiz()
        assertEquals(1, state.number)
        assertFalse(state.isAnswered)
        assertEquals(setOf(wrong.id), state.triedIds)
        assertEquals("Coba lagi, ya!", state.feedback)
        assertEquals(listOf(SoundEffect.TRY_AGAIN), effects.played)
        assertEquals(round.prompt.id, narrator.lastLines.last().text)
    }

    @Test
    fun answeringEverythingFinishesAndRecordsCompletion() = runTest {
        val progress = FakeProgressRepository()
        val viewModel = lesson("colors", progress)
        viewModel.skipToQuiz()

        finishQuiz(viewModel)

        assertEquals(LessonUiState.Finished(CatalogId.COLORS, "Budi"), viewModel.uiState.value)
        assertEquals(SoundEffect.FINISH, effects.played.last())
        val saved = progress.saved.single()
        assertEquals(1, saved.completions)
        assertEquals(0, saved.lastIndex)

        viewModel.onPlayAgain()
        assertEquals(0, viewModel.exploring().index)
    }

    @Test
    fun repeatedOkOnTheRightAnswerCountsOnce() = runTest {
        val viewModel = lesson("colors")
        viewModel.skipToQuiz()
        val target = viewModel.quiz().round.answerId
        repeat(3) { viewModel.onAnswer(target) }

        assertEquals(1, effects.played.count { it == SoundEffect.CORRECT })
    }

    @Test
    fun failedSaveDoesNotInterruptLearning() = runTest {
        val viewModel = lesson("colors", FakeProgressRepository().apply { failWrites = true })
        viewModel.onNext()

        assertEquals(1, viewModel.exploring().index)
        assertTrue(logger.errors.isNotEmpty())
    }

    @Test
    fun missingVoiceIsReportedOnlyForTheLanguageInUse() = runTest {
        val viewModel = lesson("colors")
        narrator.reportMissing(LearningLanguage.ENGLISH)
        assertFalse(viewModel.isVoiceMissing.first())

        narrator.reportMissing(LearningLanguage.INDONESIAN)
        assertTrue(viewModel.isVoiceMissing.first { it })
    }

    @Test
    fun unknownTopicOrProfileShowsNotFound() = runTest {
        assertEquals(LessonUiState.NotFound, lesson("tidak-ada").uiState.value)
        assertEquals(LessonUiState.NotFound, lesson("games").uiState.value)
        assertEquals(LessonUiState.NotFound, lesson("colors", profileId = 9).uiState.value)
    }

    @Test
    fun hidingTheScreenStopsTheVoice() = runTest {
        lesson("colors").onHidden()

        assertTrue(narrator.isStopped)
    }

    private fun lesson(
        topicKey: String,
        progress: FakeProgressRepository = FakeProgressRepository(),
        age: AgeGroup = AgeGroup.TWO_TO_THREE,
        profileId: Long = 1,
    ) = LessonViewModel(
        profileId = profileId,
        topicKey = topicKey,
        sources = LessonSources(FakeProfileRepository(listOf(childProfile(1, age))), LocalLessonRepository(), progress),
        audio = ActivityAudio(narrator, effects),
        quizBuilder = QuizBuilder(Random(7)),
        logger = logger,
    )

    private fun LessonViewModel.exploring() = uiState.value as LessonUiState.Exploring

    private fun LessonViewModel.quiz() = (uiState.value as LessonUiState.Quiz).choice

    private fun LessonViewModel.skipToQuiz() {
        while (uiState.value is LessonUiState.Exploring) onNext()
    }

    private fun TestScope.finishQuiz(viewModel: LessonViewModel) {
        repeat(viewModel.quiz().total) {
            viewModel.onAnswer(viewModel.quiz().round.answerId)
            advanceTimeBy(PRAISE_DURATION_MS + 1)
            runCurrent()
        }
    }
}
