package com.whatskids.tv.feature.games

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.feature.choice.ChoiceContent
import com.whatskids.tv.feature.common.ActivityNotFound
import com.whatskids.tv.feature.common.FinishedContent
import com.whatskids.tv.feature.common.visuals

@Composable
fun GameScreen(viewModel: GameViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVoiceMissing by viewModel.isVoiceMissing.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    WkScreen {
        when (val state = uiState) {
            GameUiState.Loading -> Unit
            GameUiState.NotFound -> ActivityNotFound(onClose, Modifier.align(Alignment.Center))
            is GameUiState.Choosing -> ChoiceContent(
                title = stringResource(state.game.visuals().titleRes),
                state = state.choice,
                isVoiceMissing = isVoiceMissing,
                onAnswer = viewModel::onAnswer,
                onRepeat = viewModel::onRepeat,
            )
            is GameUiState.Puzzling -> PuzzleContent(
                state = state.puzzle,
                isVoiceMissing = isVoiceMissing,
                onPiece = viewModel::onPiece,
            )
            is GameUiState.Finished -> FinishedContent(
                activity = state.game,
                nickname = state.nickname,
                onPlayAgain = viewModel::onPlayAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
