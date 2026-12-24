package com.whatskids.tv.feature.activities

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.BimoPose
import com.whatskids.tv.feature.common.ActivityFrame
import com.whatskids.tv.feature.common.ActivityNotFound
import com.whatskids.tv.feature.common.FinishedContent
import com.whatskids.tv.feature.common.KeepScreenOn
import com.whatskids.tv.feature.common.onLeftRight
import com.whatskids.tv.feature.common.visuals
import kotlinx.coroutines.delay

private const val POSE_DURATION_MS = 700L

@Composable
fun MoveScreen(viewModel: MoveViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isVoiceMissing by viewModel.isVoiceMissing.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onHidden() }

    WkScreen {
        when (val state = uiState) {
            MoveUiState.Loading -> Unit
            MoveUiState.NotFound -> ActivityNotFound(onClose, Modifier.align(Alignment.Center))
            is MoveUiState.Moving -> MovingContent(state, isVoiceMissing, viewModel)
            is MoveUiState.Finished -> FinishedContent(
                activity = state.routine,
                nickname = state.nickname,
                onPlayAgain = viewModel::onMoveAgain,
                onClose = onClose,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun MovingContent(state: MoveUiState.Moving, isVoiceMissing: Boolean, viewModel: MoveViewModel) {
    KeepScreenOn(isActive = !state.isPaused)
    val visuals = state.routine.visuals()
    ActivityFrame(
        title = stringResource(visuals.titleRes),
        position = stringResource(R.string.lesson_position, state.index + 1, state.total),
        isVoiceMissing = isVoiceMissing,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WkFocusSurface(
                onClick = viewModel::onTogglePause,
                containerColor = visuals.color,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = MaterialTheme.shapes.extraLarge,
                focusedScale = 1.03f,
                modifier = Modifier
                    .size(width = 480.dp, height = 380.dp)
                    .testTag(MoveTestTags.STAGE)
                    .focusRequester(rememberInitialFocusRequester())
                    .onLeftRight(onLeft = viewModel::onPrevious, onRight = viewModel::onNext),
            ) {
                DancingBimo(state, Modifier.align(Alignment.Center))
            }
            Column(
                modifier = Modifier.width(344.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            ) {
                Text(text = state.step.text[state.language], style = MaterialTheme.typography.headlineLarge)
                CountdownRing(state)
                Text(
                    text = stringResource(if (state.isPaused) R.string.move_paused else R.string.move_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Berganti pose terus-menerus, dan diam ketika dijeda. */
@Composable
private fun DancingBimo(state: MoveUiState.Moving, modifier: Modifier = Modifier) {
    val poses = state.step.poses
    var turn by remember(state.index) { mutableIntStateOf(0) }
    LaunchedEffect(state.index, state.isPaused) {
        while (!state.isPaused) {
            delay(POSE_DURATION_MS)
            turn++
        }
    }
    Image(
        painter = painterResource(poses[turn % poses.size].drawable()),
        contentDescription = stringResource(R.string.bimo_description),
        modifier = modifier.height(350.dp),
    )
}

@Composable
private fun CountdownRing(state: MoveUiState.Moving) {
    val track = MaterialTheme.colorScheme.surface
    val fill = MaterialTheme.colorScheme.primary
    val fraction = state.secondsLeft.toFloat() / state.step.seconds
    Box(modifier = Modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(116.dp)) {
            val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(track, style = stroke)
            drawArc(fill, startAngle = -90f, sweepAngle = 360f * fraction, useCenter = false, style = stroke)
        }
        Text(
            text = state.secondsLeft.toString(),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.testTag(MoveTestTags.SECONDS),
        )
    }
}

@DrawableRes
private fun BimoPose.drawable(): Int = when (this) {
    BimoPose.STAND -> R.drawable.pose_stand
    BimoPose.ARMS_UP -> R.drawable.pose_arms_up
    BimoPose.ARMS_SIDE -> R.drawable.pose_arms_side
    BimoPose.SQUAT -> R.drawable.pose_squat
    BimoPose.JUMP -> R.drawable.pose_jump
    BimoPose.MARCH_LEFT -> R.drawable.pose_march_left
    BimoPose.MARCH_RIGHT -> R.drawable.pose_march_right
    BimoPose.LEAN_LEFT -> R.drawable.pose_lean_left
    BimoPose.LEAN_RIGHT -> R.drawable.pose_lean_right
    BimoPose.CLAP -> R.drawable.pose_clap
    BimoPose.REACH_DOWN -> R.drawable.pose_reach_down
}

object MoveTestTags {
    const val STAGE = "move_stage"
    const val SECONDS = "move_seconds"
}
