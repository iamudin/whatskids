package com.whatskids.tv.feature

import com.whatskids.tv.data.repository.LocalMoveRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.feature.activities.MoveUiState
import com.whatskids.tv.feature.activities.MoveViewModel
import com.whatskids.tv.feature.choice.ActivityAudio
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeProgressRepository
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingEffects
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.RecordingNarrator
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoveViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val narrator = RecordingNarrator()
    private val progress = FakeProgressRepository()

    @Test
    fun everyMoveCardHasARoutine() = runTest {
        CatalogId.entries.filter { it.kind == CatalogKind.MOVE }.forEach { id ->
            val steps = checkNotNull(LocalMoveRepository().getRoutine(id)) { "$id belum ada" }.steps
            assertTrue(steps.size >= 5)
            assertTrue(steps.all { it.poses.isNotEmpty() && it.seconds in 5..20 })
        }
    }

    @Test
    fun stepsAdvanceOnTheirOwnUntilTheRoutineIsDone() = runTest {
        val viewModel = routine()
        val firstStep = viewModel.moving()

        advanceTimeBy(firstStep.step.seconds * 1_000L + 1)
        assertEquals(1, viewModel.moving().index)
        assertEquals(viewModel.moving().step.text.id, narrator.lastLines.single().text)

        advanceTimeBy(200_000)
        assertEquals(MoveUiState.Finished(CatalogId.MOVE_FOLLOW, "Budi"), viewModel.uiState.value)
        assertEquals(1, progress.saved.single().completions)
    }

    @Test
    fun pausingStopsTheCountdown() = runTest {
        val viewModel = routine()
        advanceTimeBy(2_001)
        viewModel.onTogglePause()
        val left = viewModel.moving().secondsLeft

        advanceTimeBy(60_000)
        assertEquals(left, viewModel.moving().secondsLeft)

        viewModel.onTogglePause()
        advanceTimeBy(1_001)
        assertEquals(left - 1, viewModel.moving().secondsLeft)
    }

    @Test
    fun hidingTheScreenPausesTheRoutine() = runTest {
        val viewModel = routine()
        viewModel.onHidden()

        assertTrue(viewModel.moving().isPaused)
        assertTrue(narrator.isStopped)
    }

    @Test
    fun unknownRoutineShowsNotFound() = runTest {
        assertEquals(MoveUiState.NotFound, routine("tidak-ada").uiState.value)
    }

    private fun routine(key: String = "move_follow") = MoveViewModel(
        profileId = 1,
        routineKey = key,
        profiles = FakeProfileRepository(listOf(childProfile(1))),
        routines = LocalMoveRepository(),
        progress = progress,
        audio = ActivityAudio(narrator, RecordingEffects()),
        logger = RecordingLogger(),
    )

    private fun MoveViewModel.moving() = uiState.value as MoveUiState.Moving
}
