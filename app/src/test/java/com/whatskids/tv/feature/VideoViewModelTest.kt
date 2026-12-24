package com.whatskids.tv.feature

import com.whatskids.tv.data.repository.LocalVideoRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.feature.cinema.CONTROLS_TIMEOUT_MS
import com.whatskids.tv.feature.cinema.VideoSources
import com.whatskids.tv.feature.cinema.VideoUiState
import com.whatskids.tv.feature.cinema.VideoViewModel
import com.whatskids.tv.testing.FakeProfileRepository
import com.whatskids.tv.testing.FakeVideoHistoryRepository
import com.whatskids.tv.testing.FakeVideoPlayer
import com.whatskids.tv.testing.MainDispatcherRule
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.childProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VideoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val player = FakeVideoPlayer()

    @Test
    fun everyVideoCardHasAVideoWithSubtitles() = runTest {
        CatalogId.entries.filter { it.kind == CatalogKind.VIDEO }.forEach { id ->
            val video = LocalVideoRepository().getVideo(id)
            assertNotNull("$id", video)
            assertEquals(LearningLanguage.entries.toSet(), video?.subtitles?.keys)
        }
    }

    @Test
    fun watchingContinuesFromTheSavedPosition() = runTest {
        video(history(positionMs = 12_000))

        assertEquals(12_000L, player.startPositionMs)
    }

    @Test
    fun positionsNearTheEdgesStartOver() = runTest {
        video(history(positionMs = 1_000))
        assertEquals(0L, player.startPositionMs)

        video(history(positionMs = 29_000))
        assertEquals(0L, player.startPositionMs)
    }

    @Test
    fun controlsHideWhilePlayingButStayWhenPaused() = runTest {
        val viewModel = video()
        assertTrue(viewModel.watching().areControlsVisible)

        advanceTimeBy(CONTROLS_TIMEOUT_MS + 1)
        assertFalse(viewModel.watching().areControlsVisible)

        viewModel.onTogglePlay()
        advanceTimeBy(CONTROLS_TIMEOUT_MS + 1)
        assertFalse(viewModel.watching().playback.isPlaying)
        assertTrue(viewModel.watching().areControlsVisible)
    }

    @Test
    fun hidingTheScreenPausesAndSavesThePosition() = runTest {
        val history = FakeVideoHistoryRepository()
        val viewModel = video(history)
        viewModel.onSeek(10_000)

        viewModel.onHidden()

        assertFalse(player.state.value.isPlaying)
        assertEquals(10_000L, history.saved.single().positionMs)
    }

    @Test
    fun finishedVideoIsRecordedAndCanBeWatchedAgain() = runTest {
        val history = history(positionMs = 12_000)
        val viewModel = video(history)

        player.state.update { it.copy(isEnded = true, isPlaying = false, positionMs = 30_000) }

        assertEquals(VideoUiState.Finished(CatalogId.VIDEO_COUNT, "Budi"), viewModel.uiState.value)
        assertEquals(1, history.saved.single().completions)
        assertEquals(0L, history.saved.single().positionMs)

        viewModel.onWatchAgain()
        assertEquals(0L, player.startPositionMs)
        assertTrue(viewModel.watching().playback.isPlaying)
    }

    @Test
    fun favoriteAndSubtitlesCanBeSwitched() = runTest {
        val history = FakeVideoHistoryRepository()
        val viewModel = video(history)

        viewModel.onToggleFavorite()
        assertTrue(history.saved.single().isFavorite)
        assertFalse(history.saved.single().wasWatched)

        viewModel.onToggleSubtitles()
        assertEquals(LearningLanguage.INDONESIAN, player.subtitleLanguage)
        viewModel.onToggleSubtitles()
        assertNull(player.subtitleLanguage)
    }

    @Test
    fun unknownVideoShowsNotFound() = runTest {
        assertEquals(VideoUiState.NotFound, video(key = "tidak-ada").uiState.value)
    }

    private fun history(positionMs: Long) = FakeVideoHistoryRepository(
        listOf(VideoProgress(CatalogId.VIDEO_COUNT, positionMs, 30_000, isFavorite = false, completions = 0)),
    )

    private fun video(
        history: FakeVideoHistoryRepository = FakeVideoHistoryRepository(),
        key: String = "video_count",
    ) = VideoViewModel(
        profileId = 1,
        videoKey = key,
        sources = VideoSources(FakeProfileRepository(listOf(childProfile(1))), LocalVideoRepository(), history),
        player = player,
        saveScope = CoroutineScope(Dispatchers.Unconfined),
        logger = RecordingLogger(),
    )

    private fun VideoViewModel.watching() = uiState.value as VideoUiState.Watching
}
