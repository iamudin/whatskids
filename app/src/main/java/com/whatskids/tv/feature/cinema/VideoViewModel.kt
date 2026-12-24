package com.whatskids.tv.feature.cinema

import android.view.SurfaceView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.PlaybackState
import com.whatskids.tv.core.media.VideoPlayer
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.Video
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.VideoHistoryRepository
import com.whatskids.tv.domain.repository.VideoRepository
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val SEEK_STEP_MS = 10_000L
internal const val CONTROLS_TIMEOUT_MS = 4_000L
private const val SAVE_INTERVAL_MS = 5_000L

/** Terlalu dekat dengan awal atau akhir untuk dilanjutkan. */
private const val RESUME_MARGIN_MS = 3_000L

sealed interface VideoUiState {
    data object Loading : VideoUiState
    data object NotFound : VideoUiState

    /** Videonya ada, tetapi belum diunduh dan internet tidak tersedia. */
    data object Unreachable : VideoUiState
    data class Watching(
        val video: CatalogId,
        /** Hanya terisi untuk video dari cloud. */
        val title: String? = null,
        val playback: PlaybackState = PlaybackState(),
        val isFavorite: Boolean = false,
        val hasSubtitles: Boolean = false,
        val areSubtitlesOn: Boolean = false,
        val areControlsVisible: Boolean = true,
    ) : VideoUiState

    data class Finished(val video: CatalogId, val nickname: String, val title: String? = null) : VideoUiState
}

/** Tempat data video dibaca dan disimpan. */
class VideoSources(
    val profiles: ProfileRepository,
    val videos: VideoRepository,
    val history: VideoHistoryRepository,
)

/**
 * Menjalankan satu video. Posisi disimpan setiap beberapa detik dan saat layar ditutup. Simpanan
 * terakhir memakai [saveScope], karena viewModelScope sudah berhenti ketika layar ditutup.
 */
class VideoViewModel(
    private val profileId: Long,
    private val videoKey: String,
    private val sources: VideoSources,
    private val player: VideoPlayer,
    private val saveScope: CoroutineScope,
    private val logger: Logger,
) : ViewModel() {

    private class Session(val profile: ChildProfile, val video: Video)

    private var session: Session? = null
    private var hideControls: Job? = null
    private var lastSavedMs = 0L

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState: StateFlow<VideoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { open() }
    }

    fun onTogglePlay() {
        val state = watching() ?: return
        if (state.playback.isPlaying) player.pause() else player.play()
        onInteraction()
    }

    fun onPlay() = player.play().also { onInteraction() }

    fun onPause() = player.pause().also { onInteraction() }

    fun onSeek(offsetMs: Long) = player.seekBy(offsetMs).also { onInteraction() }

    /** Menampilkan kontrol, lalu menyembunyikannya lagi bila video berjalan dan remote diam. */
    fun onInteraction() {
        updateWatching { it.copy(areControlsVisible = true) }
        hideControls?.cancel()
        hideControls = viewModelScope.launch {
            delay(CONTROLS_TIMEOUT_MS)
            updateWatching { it.copy(areControlsVisible = !it.playback.isPlaying) }
        }
    }

    fun onToggleSubtitles() {
        val session = session ?: return
        val isOn = !(watching() ?: return).areSubtitlesOn
        player.showSubtitles(if (isOn) session.profile.language else null)
        updateWatching { it.copy(areSubtitlesOn = isOn) }
    }

    fun onToggleFavorite() {
        val session = session ?: return
        val isFavorite = !(watching() ?: return).isFavorite
        updateWatching { it.copy(isFavorite = isFavorite) }
        viewModelScope.launch {
            attempt("menyimpan kesukaan") { sources.history.setFavorite(profileId, session.video.id, isFavorite) }
        }
    }

    fun onWatchAgain() {
        val session = session ?: return
        viewModelScope.launch { watch(session, startPositionMs = 0) }
    }

    fun attach(surface: SurfaceView) = player.attach(surface)

    fun detach(surface: SurfaceView) = player.detach(surface)

    /** Tombol Home atau layar mati: video berhenti dan posisinya tersimpan. */
    fun onHidden() {
        player.pause()
        savePosition()
    }

    override fun onCleared() {
        savePosition()
        player.release()
    }

    private suspend fun open() {
        val isOpened = attempt("membuka video") {
            val profile = sources.profiles.observeProfile(profileId).first()
            val video = CatalogId.fromKey(videoKey)?.let { sources.videos.getVideo(it) }
            if (profile == null || video == null) {
                _uiState.value = VideoUiState.NotFound
                return@attempt
            }
            val opened = Session(profile, video).also { session = it }
            watch(opened, resumePosition(historyOf(video.id)))
            viewModelScope.launch { followPlayback(opened) }
        }
        if (!isOpened) _uiState.value = VideoUiState.Unreachable
    }

    private suspend fun watch(session: Session, startPositionMs: Long) {
        _uiState.value = VideoUiState.Watching(
            video = session.video.id,
            title = session.video.title,
            isFavorite = historyOf(session.video.id)?.isFavorite ?: false,
            hasSubtitles = session.profile.language in session.video.subtitles,
        )
        player.load(session.video, startPositionMs)
        onInteraction()
    }

    private suspend fun historyOf(video: CatalogId): VideoProgress? =
        sources.history.observeHistory(profileId).first().find { it.video == video }

    private fun resumePosition(history: VideoProgress?): Long {
        val position = history?.positionMs ?: return 0
        return if (position in RESUME_MARGIN_MS..(history.durationMs - RESUME_MARGIN_MS)) position else 0
    }

    private suspend fun followPlayback(session: Session) {
        player.state.collect { playback ->
            if (playback.isEnded && watching() != null) {
                finish(session)
            } else {
                updateWatching { it.copy(playback = playback) }
                if (abs(playback.positionMs - lastSavedMs) >= SAVE_INTERVAL_MS) savePosition()
            }
        }
    }

    private suspend fun finish(session: Session) {
        _uiState.value = VideoUiState.Finished(session.video.id, session.profile.nickname, session.video.title)
        attempt("menyimpan video selesai") { sources.history.recordFinished(profileId, session.video.id) }
    }

    private fun savePosition() {
        val state = watching() ?: return
        if (state.playback.durationMs == 0L) return
        lastSavedMs = state.playback.positionMs
        saveScope.launch {
            attempt("menyimpan posisi video") {
                sources.history.savePosition(
                    profileId,
                    state.video,
                    state.playback.positionMs,
                    state.playback.durationMs,
                )
            }
        }
    }

    private suspend fun attempt(action: String, block: suspend () -> Unit): Boolean = try {
        block()
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (cause: Exception) {
        logger.error("Gagal $action $videoKey", cause)
        false
    }

    private fun watching() = _uiState.value as? VideoUiState.Watching

    private fun updateWatching(change: (VideoUiState.Watching) -> VideoUiState.Watching) =
        _uiState.update { if (it is VideoUiState.Watching) change(it) else it }

    companion object {
        fun factory(profileId: Long, videoKey: String, container: AppContainer): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    VideoViewModel(
                        profileId = profileId,
                        videoKey = videoKey,
                        sources = VideoSources(
                            container.profileRepository,
                            container.videoRepository,
                            container.videoHistoryRepository,
                        ),
                        player = container.createVideoPlayer(),
                        saveScope = container.appScope,
                        logger = container.logger,
                    )
                }
            }
    }
}
