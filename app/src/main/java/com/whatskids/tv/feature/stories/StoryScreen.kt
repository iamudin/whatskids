package com.whatskids.tv.feature.stories

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkProgressBar
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.STAGE_HEIGHT
import com.whatskids.tv.domain.model.STAGE_WIDTH
import com.whatskids.tv.feature.common.ActivityFrame
import com.whatskids.tv.feature.common.ActivityNotFound
import com.whatskids.tv.feature.common.FinishedContent
import com.whatskids.tv.feature.common.onLeftRight
import com.whatskids.tv.feature.common.visuals

private val StageWidth = 546.dp

@Composable
fun StoryScreen(viewModel: StoryViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVoiceMissing by viewModel.isVoiceMissing.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    WkScreen {
        when (val state = uiState) {
            StoryUiState.Loading -> Unit
            StoryUiState.NotFound -> ActivityNotFound(onClose, Modifier.align(Alignment.Center))
            is StoryUiState.Reading -> ReadingContent(state, isVoiceMissing, viewModel)
            is StoryUiState.AskHabit -> HabitQuestion(
                habit = state.habit,
                onDone = viewModel::onHabitDone,
                onLater = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
            is StoryUiState.Finished -> FinishedContent(
                activity = state.story,
                nickname = state.nickname,
                onPlayAgain = viewModel::onReadAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

/** Ilustrasi besar di kiri, teks pendek di kanan. Kiri dan kanan pada remote membalik halaman. */
@Composable
private fun ReadingContent(
    state: StoryUiState.Reading,
    isVoiceMissing: Boolean,
    viewModel: StoryViewModel,
) {
    ActivityFrame(
        title = stringResource(state.story.visuals().titleRes),
        position = stringResource(R.string.lesson_position, state.index + 1, state.total),
        isVoiceMissing = isVoiceMissing,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WkFocusSurface(
                onClick = viewModel::onRepeat,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .size(width = StageWidth, height = StageWidth * (STAGE_HEIGHT / STAGE_WIDTH))
                    .testTag(StoryTestTags.STAGE)
                    .focusRequester(rememberInitialFocusRequester())
                    .onLeftRight(onLeft = viewModel::onPrevious, onRight = viewModel::onNext),
            ) {
                StoryStage(page = state.page, pageKey = state.index, width = StageWidth)
            }
            Column(
                modifier = Modifier.width(286.dp),
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            ) {
                Text(
                    text = state.page.text[state.language],
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.testTag(StoryTestTags.TEXT),
                )
                WkProgressBar(progress = (state.index + 1f) / state.total, modifier = Modifier.width(286.dp))
                Text(
                    text = stringResource(R.string.story_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HabitQuestion(
    habit: CatalogId,
    onDone: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visuals = habit.visuals()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
    ) {
        Image(painterResource(visuals.illustrationRes), null, Modifier.size(200.dp))
        Text(text = stringResource(visuals.titleRes), style = MaterialTheme.typography.displaySmall)
        Text(text = stringResource(R.string.habit_question), style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge)) {
            WkButton(
                text = stringResource(R.string.habit_done),
                onClick = onDone,
                modifier = Modifier
                    .testTag(StoryTestTags.HABIT_DONE)
                    .focusRequester(rememberInitialFocusRequester()),
            )
            WkButton(
                text = stringResource(R.string.habit_later),
                onClick = onLater,
                modifier = Modifier.testTag(StoryTestTags.HABIT_LATER),
            )
        }
    }
}

object StoryTestTags {
    const val STAGE = "story_stage"
    const val TEXT = "story_text"
    const val HABIT_DONE = "habit_done"
    const val HABIT_LATER = "habit_later"
}
