package com.whatskids.tv.core.media

import android.content.Context
import android.view.SurfaceView
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.exoplayer.ExoPlayer
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Video
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val POSITION_INTERVAL_MS = 500L

/** Harus dibuat dan dipakai di main thread, sesuai aturan ExoPlayer. */
class ExoVideoPlayer(context: Context, private val logger: Logger) : VideoPlayer, Player.Listener {

    private val scope = CoroutineScope(Job() + Dispatchers.Main.immediate)
    private val player = ExoPlayer.Builder(context).build().apply {
        val movie = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        setAudioAttributes(movie, /* handleAudioFocus = */ true)
        setHandleAudioBecomingNoisy(true)
    }

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    init {
        player.addListener(this)
        scope.launch {
            while (isActive) {
                if (player.isPlaying) publishPosition()
                delay(POSITION_INTERVAL_MS)
            }
        }
    }

    override fun load(video: Video, startPositionMs: Long) {
        val subtitles = video.subtitles.map { (language, uri) ->
            MediaItem.SubtitleConfiguration.Builder(uri.toUri())
                .setMimeType(MimeTypes.TEXT_VTT)
                .setLanguage(language.key)
                .build()
        }
        val item = MediaItem.Builder().setUri(video.uri).setSubtitleConfigurations(subtitles).build()
        showSubtitles(null)
        player.setMediaItem(item, startPositionMs)
        player.prepare()
        player.play()
    }

    /** Setelah kesalahan, memutar lagi berarti mencoba memuat ulang. */
    override fun play() {
        if (player.playbackState == Player.STATE_IDLE) {
            _state.update { it.copy(hasError = false) }
            player.prepare()
        }
        player.play()
    }

    override fun pause() = player.pause()

    override fun seekBy(offsetMs: Long) {
        val duration = player.duration.takeIf { it != C.TIME_UNSET } ?: return
        player.seekTo((player.currentPosition + offsetMs).coerceIn(0, duration))
        publishPosition()
    }

    override fun showSubtitles(language: LearningLanguage?) {
        player.trackSelectionParameters = TrackSelectionParameters.Builder()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, language == null)
            .setPreferredTextLanguage(language?.key)
            .build()
        if (language == null) _state.update { it.copy(subtitle = null) }
    }

    override fun attach(surface: SurfaceView) = player.setVideoSurfaceView(surface)

    override fun detach(surface: SurfaceView) = player.clearVideoSurfaceView(surface)

    override fun release() {
        scope.cancel()
        player.removeListener(this)
        player.release()
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _state.update { it.copy(isPlaying = isPlaying) }
        publishPosition()
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        _state.update { it.copy(isEnded = playbackState == Player.STATE_ENDED) }
        publishPosition()
    }

    override fun onPlayerError(error: PlaybackException) {
        logger.error("Video gagal diputar", error)
        _state.update { it.copy(hasError = true) }
    }

    override fun onVideoSizeChanged(videoSize: VideoSize) {
        if (videoSize.height == 0) return
        val ratio = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
        _state.update { it.copy(aspectRatio = ratio) }
    }

    override fun onCues(cueGroup: CueGroup) {
        val text = cueGroup.cues.mapNotNull { it.text }.joinToString("\n").ifEmpty { null }
        _state.update { it.copy(subtitle = text) }
    }

    private fun publishPosition() = _state.update {
        it.copy(
            positionMs = player.currentPosition,
            durationMs = player.duration.takeIf { duration -> duration != C.TIME_UNSET } ?: 0,
        )
    }
}
