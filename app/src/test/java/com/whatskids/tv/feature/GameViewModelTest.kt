package com.whatskids.tv.feature

import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.data.local.content.gameContent
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.usecase.GameBuilder
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.feature.choice.PRAISE_DURATION_MS
import com.whatskids.tv.feature.games.GameUiState
import com.whatskids.tv.feature.games.GameViewModel
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingEffects
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.RecordingNarrator
import com.whatskids.tv.testing.childProfile
import kotlin.random.Random
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val narrator = RecordingNarrator()
    private val effects = RecordingEffects()
    private val progress = FakeProgressRepository()

    @Test
    fun finishingAGameEarnsOneStar() = runTest {
        val viewModel = game("match_color")

        repeat(4) {
            viewModel.onAnswer((viewModel.uiState.value as GameUiState.Choosing).choice.round.answerId)
            waitForPraise()
        }

        assertEquals(GameUiState.Finished(CatalogId.MATCH_COLOR, "Budi"), viewModel.uiState.value)
        assertEquals(1, progress.saved.single().completions)
    }

    @Test
    fun soundGameSpeaksTheSoundButDoesNotShowTheAnswer() = runTest {
        val round = (game("guess_sound").uiState.value as GameUiState.Choosing).choice.round

        assertTrue(narrator.lastLines.single().text.endsWith("Suara siapa ini?"))
        assertTrue(narrator.lastLines.single().text.length > round.prompt.id.length)
    }

    @Test
    fun puzzleAcceptsOnlyTheNextPiece() = runTest {
        val viewModel = game("puzzle")

        viewModel.onPiece(2)
        assertEquals(0, viewModel.puzzle().nextSlot)
        assertEquals(setOf(2), viewModel.puzzle().triedPieces)
        assertEquals(listOf(SoundEffect.TRY_AGAIN), effects.played)

        viewModel.onPiece(0)
        assertEquals(1, viewModel.puzzle().nextSlot)
        assertTrue(viewModel.puzzle().triedPieces.isEmpty())
        assertTrue(0 !in viewModel.puzzle().remaining)
    }

    @Test
    fun completePuzzleStaysVisibleBeforeTheCelebration() = runTest {
        val viewModel = game("puzzle")
        repeat(4) { viewModel.onPiece(it) }

        assertTrue(viewModel.puzzle().isComplete)
        waitForPraise()
        assertEquals(GameUiState.Finished(CatalogId.PUZZLE, "Budi"), viewModel.uiState.value)

        viewModel.onPlayAgain()
        assertEquals(0, viewModel.puzzle().nextSlot)
    }

    @Test
    fun unknownGameOrProfileShowsNotFound() = runTest {
        assertEquals(GameUiState.NotFound, game("tidak-ada").uiState.value)
        assertEquals(GameUiState.NotFound, game("colors").uiState.value)
        assertEquals(GameUiState.NotFound, game("puzzle", profileId = 9).uiState.value)
    }

    private fun game(key: String, profileId: Long = 1) = GameViewModel(
        profileId = profileId,
        gameKey = key,
        profiles = FakeProfileRepository(listOf(childProfile(1))),
        progress = progress,
        loadBuilder = {
            GameBuilder(gameContent, checkNotNull(LocalLessonRepository().getLesson(CatalogId.SOUNDS)), Random(5))
        },
        audio = ActivityAudio(narrator, effects),
        logger = RecordingLogger(),
    )

    private fun GameViewModel.puzzle() = (uiState.value as GameUiState.Puzzling).puzzle

    private fun TestScope.waitForPraise() {
        advanceTimeBy(PRAISE_DURATION_MS + 1)
        runCurrent()
    }
}
