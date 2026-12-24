package com.whatskids.tv.core.media

import android.view.SurfaceView
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Video
import kotlinx.coroutines.flow.StateFlow

data class PlaybackState(
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val aspectRatio: Float = 16f / 9f,
    val subtitle: String? = null,
    val isEnded: Boolean = false,
    val hasError: Boolean = false,
)

/** Satu pemutar untuk satu layar video. Panggil [release] ketika layar ditutup. */
interface VideoPlayer {
    val state: StateFlow<PlaybackState>

    fun load(video: Video, startPositionMs: Long)
    fun play()
    fun pause()
    fun seekBy(offsetMs: Long)

    /** Null mematikan teks. */
    fun showSubtitles(language: LearningLanguage?)
    fun attach(surface: SurfaceView)
    fun detach(surface: SurfaceView)
    fun release()
}
