package com.whatskids.tv.feature.cinema

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkProgressBar
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.feature.common.visuals
import java.util.Locale

@Composable
internal fun PlayerControls(
    state: VideoUiState.Watching,
    viewModel: VideoViewModel,
    modifier: Modifier = Modifier,
) {
    val playback = state.playback
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
            .padding(
                start = WhatsKidsDimens.SafeHorizontal,
                end = WhatsKidsDimens.SafeHorizontal,
                top = 40.dp,
                bottom = WhatsKidsDimens.SafeVertical,
            ),
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = state.title ?: stringResource(state.video.visuals().titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = WhatsKidsColors.White,
            )
            val fraction = if (playback.durationMs > 0) playback.positionMs.toFloat() / playback.durationMs else 0f
            WkProgressBar(progress = fraction, modifier = Modifier.weight(1f), fillColor = WhatsKidsColors.Sunny)
            Text(
                text = "${playback.positionMs.asClock()} / ${playback.durationMs.asClock()}",
                style = MaterialTheme.typography.titleSmall,
                color = WhatsKidsColors.White,
            )
        }
        ControlButtons(state, viewModel, Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ControlButtons(state: VideoUiState.Watching, viewModel: VideoViewModel, modifier: Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ControlButton(
            label = stringResource(R.string.player_rewind),
            icon = R.drawable.ic_rewind,
            tag = VideoTestTags.REWIND,
            onClick = { viewModel.onSeek(-SEEK_STEP_MS) },
        )
        val isPlaying = state.playback.isPlaying
        ControlButton(
            label = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play),
            icon = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
            tag = VideoTestTags.PLAY,
            onClick = viewModel::onTogglePlay,
            modifier = Modifier.focusRequester(rememberInitialFocusRequester()),
            isPrimary = true,
        )
        ControlButton(
            label = stringResource(R.string.player_forward),
            icon = R.drawable.ic_forward,
            tag = VideoTestTags.FORWARD,
            onClick = { viewModel.onSeek(SEEK_STEP_MS) },
        )
        if (state.hasSubtitles) {
            ControlButton(
                label = stringResource(
                    if (state.areSubtitlesOn) R.string.player_subtitles_off else R.string.player_subtitles_on,
                ),
                icon = R.drawable.ic_subtitles,
                tag = VideoTestTags.SUBTITLES,
                onClick = viewModel::onToggleSubtitles,
                isPrimary = state.areSubtitlesOn,
            )
        }
        ControlButton(
            label = stringResource(
                if (state.isFavorite) R.string.player_favorite_remove else R.string.player_favorite_add,
            ),
            icon = if (state.isFavorite) R.drawable.ic_heart_full else R.drawable.ic_heart_outline,
            tag = VideoTestTags.FAVORITE,
            onClick = viewModel::onToggleFavorite,
        )
    }
}

@Composable
private fun ControlButton(
    label: String,
    @DrawableRes icon: Int,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = if (isPrimary) WhatsKidsColors.Sunny else WhatsKidsColors.White,
        contentColor = WhatsKidsColors.Navy,
        shape = CircleShape,
        focusedScale = 1.2f,
        modifier = modifier
            .size(60.dp)
            .testTag(tag)
            .semantics { contentDescription = label },
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(32.dp).align(Alignment.Center),
        )
    }
}

internal fun Modifier.subtitleBackground(): Modifier =
    background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
        .padding(horizontal = 18.dp, vertical = 6.dp)

private fun Long.asClock(): String {
    val seconds = this / 1_000
    return "%d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60)
}
