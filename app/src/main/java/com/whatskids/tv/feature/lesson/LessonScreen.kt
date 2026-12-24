package com.whatskids.tv.feature.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

@Composable
fun LessonScreen(viewModel: LessonViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVoiceMissing by viewModel.isVoiceMissing.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    WkScreen {
        when (val state = uiState) {
            LessonUiState.Loading -> Unit
            LessonUiState.NotFound -> WkMessageWithAction(
                text = stringResource(R.string.lesson_not_found),
                action = stringResource(R.string.action_back),
                onAction = onClose,
                actionTag = LessonTestTags.DONE,
                modifier = Modifier.align(Alignment.Center),
            )
            is LessonUiState.Exploring -> ExploreContent(
                state = state,
                isVoiceMissing = isVoiceMissing,
                onNext = viewModel::onNext,
                onPrevious = viewModel::onPrevious,
                onRepeat = viewModel::onRepeat,
            )
            is LessonUiState.Quiz -> QuizContent(
                state = state,
                isVoiceMissing = isVoiceMissing,
                onAnswer = viewModel::onAnswer,
                onRepeat = viewModel::onRepeat,
            )
            is LessonUiState.Finished -> FinishedContent(
                state = state,
                onPlayAgain = viewModel::onPlayAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

/** Kerangka bersama untuk tahap jelajah dan kuis: judul, posisi, dan info suara. */
@Composable
internal fun LessonFrame(
    title: String,
    position: String,
    isVoiceMissing: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WhatsKidsDimens.SafeHorizontal, vertical = WhatsKidsDimens.SafeVertical),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineLarge)
            if (isVoiceMissing) {
                Text(
                    text = stringResource(R.string.lesson_voice_missing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = position, style = MaterialTheme.typography.titleLarge)
        }
        content()
    }
}

object LessonTestTags {
    const val CARD = "lesson_card"
    const val PROMPT = "lesson_prompt"
    const val REPEAT = "lesson_repeat"
    const val AGAIN = "lesson_again"
    const val DONE = "lesson_done"

    fun option(itemId: String): String = "lesson_option_$itemId"
}
