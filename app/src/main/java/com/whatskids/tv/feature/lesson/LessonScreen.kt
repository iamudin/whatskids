package com.whatskids.tv.feature.lesson

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.feature.choice.ChoiceContent
import com.whatskids.tv.feature.common.ActivityNotFound
import com.whatskids.tv.feature.common.FinishedContent

@Composable
fun LessonScreen(viewModel: LessonViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVoiceMissing by viewModel.isVoiceMissing.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    WkScreen {
        when (val state = uiState) {
            LessonUiState.Loading -> Unit
            LessonUiState.NotFound -> ActivityNotFound(onClose, Modifier.align(Alignment.Center))
            is LessonUiState.Exploring -> ExploreContent(
                state = state,
                isVoiceMissing = isVoiceMissing,
                onNext = viewModel::onNext,
                onPrevious = viewModel::onPrevious,
                onRepeat = viewModel::onRepeat,
            )
            is LessonUiState.Quiz -> ChoiceContent(
                title = stringResource(R.string.lesson_quiz_title),
                state = state.choice,
                isVoiceMissing = isVoiceMissing,
                onAnswer = viewModel::onAnswer,
                onRepeat = viewModel::onRepeat,
            )
            is LessonUiState.Finished -> FinishedContent(
                activity = state.topic,
                nickname = state.nickname,
                onPlayAgain = viewModel::onPlayAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

object LessonTestTags {
    const val CARD = "lesson_card"
}
