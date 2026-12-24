package com.whatskids.tv.feature.cinema

import android.view.SurfaceView
import androidx.annotation.StringRes
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.feature.common.ActivityNotFound
import com.whatskids.tv.feature.common.ActivityTestTags
import com.whatskids.tv.feature.common.FinishedContent
import com.whatskids.tv.feature.common.KeepScreenOn
import com.whatskids.tv.feature.common.visuals

@Composable
fun VideoScreen(viewModel: VideoViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    when (val state = uiState) {
        VideoUiState.Loading -> WkScreen(background = SolidColor(Color.Black)) {}
        VideoUiState.NotFound -> WkScreen { ActivityNotFound(onClose, Modifier.align(Alignment.Center)) }
        is VideoUiState.Finished -> WkScreen {
            FinishedContent(
                activity = state.video,
                title = state.title,
                nickname = state.nickname,
                onPlayAgain = viewModel::onWatchAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        VideoUiState.Unreachable -> PlayerError(R.string.player_offline, onClose)
        is VideoUiState.Watching ->
            if (state.playback.hasError) PlayerError(R.string.player_error, onClose) else WatchingContent(state, viewModel)
    }
}

@Composable
private fun PlayerError(@StringRes message: Int, onClose: () -> Unit) {
    WkScreen {
        WkMessageWithAction(
            text = stringResource(message),
            action = stringResource(R.string.action_back),
            onAction = onClose,
            actionTag = ActivityTestTags.DONE,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

/**
 * Saat kontrol tersembunyi, fokus ada di video: OK menjeda, kiri dan kanan menggeser waktu.
 * Saat kontrol tampil, fokus pindah ke tombol-tombolnya.
 */
@Composable
private fun WatchingContent(state: VideoUiState.Watching, viewModel: VideoViewModel) {
    KeepScreenOn(isActive = state.playback.isPlaying)
    val videoFocus = remember { FocusRequester() }
    LaunchedEffect(state.areControlsVisible) {
        if (!state.areControlsVisible) videoFocus.requestFocus()
    }
    WkScreen(background = SolidColor(Color.Black)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event -> handleKey(event, state.areControlsVisible, viewModel) },
        ) {
            // Fokus dipegang pembungkusnya: SurfaceView sendiri tidak terbaca oleh TalkBack.
            val videoLabel = state.title ?: stringResource(state.video.visuals().titleRes)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(VideoTestTags.VIDEO)
                    .semantics { contentDescription = videoLabel }
                    .focusRequester(videoFocus)
                    .focusable(enabled = !state.areControlsVisible),
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { context -> SurfaceView(context).also(viewModel::attach) },
                    onRelease = viewModel::detach,
                    modifier = Modifier.aspectRatio(state.playback.aspectRatio),
                )
            }
            state.playback.subtitle?.let { Subtitle(it, isRaised = state.areControlsVisible) }
            if (state.areControlsVisible) {
                PlayerControls(state, viewModel, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

/** Mengembalikan true bila tombol sudah ditangani dan tidak perlu diteruskan ke tombol di layar. */
private fun handleKey(event: KeyEvent, areControlsVisible: Boolean, viewModel: VideoViewModel): Boolean {
    val action: (() -> Unit)? = when (event.key) {
        Key.MediaPlayPause -> viewModel::onTogglePlay
        Key.MediaPlay -> viewModel::onPlay
        Key.MediaPause, Key.MediaStop -> viewModel::onPause
        Key.MediaRewind -> { { viewModel.onSeek(-SEEK_STEP_MS) } }
        Key.MediaFastForward -> { { viewModel.onSeek(SEEK_STEP_MS) } }
        Key.Back -> return false
        else -> if (areControlsVisible) null else hiddenControlsAction(event.key, viewModel)
    }
    if (event.type == KeyEventType.KeyDown) {
        if (action != null) action() else viewModel.onInteraction()
    }
    return action != null
}

private fun hiddenControlsAction(key: Key, viewModel: VideoViewModel): () -> Unit = when (key) {
    Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> viewModel::onTogglePlay
    Key.DirectionLeft -> { { viewModel.onSeek(-SEEK_STEP_MS) } }
    Key.DirectionRight -> { { viewModel.onSeek(SEEK_STEP_MS) } }
    else -> viewModel::onInteraction
}

@Composable
private fun BoxScope.Subtitle(text: String, isRaised: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = WhatsKidsColors.White,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = if (isRaised) 170.dp else WhatsKidsDimens.SafeVertical)
            .subtitleBackground()
            .testTag(VideoTestTags.SUBTITLE),
    )
}

object VideoTestTags {
    const val VIDEO = "video_surface"
    const val SUBTITLE = "video_subtitle"
    const val PLAY = "video_play"
    const val REWIND = "video_rewind"
    const val FORWARD = "video_forward"
    const val SUBTITLES = "video_subtitles"
    const val FAVORITE = "video_favorite"
}
