package com.whatskids.tv.feature.lesson

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkProgressBar
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.feature.choice.LessonVisualView
import com.whatskids.tv.feature.common.ActivityFrame
import com.whatskids.tv.feature.common.onLeftRight
import com.whatskids.tv.feature.common.popOnChange
import com.whatskids.tv.feature.common.visuals

/**
 * Fokus selalu berada di satu kartu besar. Kiri dan kanan mengganti isinya, OK membacakan lagi,
 * sehingga balita tidak perlu mencari tombol.
 */
@Composable
internal fun ExploreContent(
    state: LessonUiState.Exploring,
    isVoiceMissing: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRepeat: () -> Unit,
) {
    ActivityFrame(
        title = stringResource(state.topic.visuals().titleRes),
        position = stringResource(R.string.lesson_position, state.index + 1, state.total),
        isVoiceMissing = isVoiceMissing,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium, Alignment.CenterVertically),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Arrow(R.drawable.ic_arrow_left, isActive = state.index > 0)
                ItemCard(state, onNext, onPrevious, onRepeat)
                Arrow(R.drawable.ic_arrow_right, isActive = true)
            }
            WkProgressBar(
                progress = (state.index + 1f) / state.total,
                height = 12.dp,
                modifier = Modifier.width(560.dp).padding(top = WhatsKidsDimens.SpaceSmall),
            )
            Text(
                text = stringResource(R.string.lesson_repeat_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ItemCard(
    state: LessonUiState.Exploring,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRepeat: () -> Unit,
) {
    WkFocusSurface(
        onClick = onRepeat,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier
            .size(width = 560.dp, height = 316.dp)
            .testTag(LessonTestTags.CARD)
            .focusRequester(rememberInitialFocusRequester())
            .onLeftRight(onLeft = onPrevious, onRight = onNext),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            LessonVisualView(
                visual = state.item.visual,
                language = state.language,
                size = 190.dp,
                modifier = Modifier.popOnChange(state.item.id, state.repeatCount),
            )
            Text(text = state.item.title[state.language], style = MaterialTheme.typography.displaySmall)
            val caption = state.secondLanguage?.let { state.item.title[it] } ?: state.item.caption?.get(state.language)
            caption?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Arrow(@DrawableRes icon: Int, isActive: Boolean) {
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(48.dp).alpha(if (isActive) 1f else 0.2f),
    )
}
