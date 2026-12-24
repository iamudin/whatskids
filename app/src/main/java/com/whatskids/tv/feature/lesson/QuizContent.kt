package com.whatskids.tv.feature.lesson

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusRequester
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
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.LessonItem

@Composable
internal fun QuizContent(
    state: LessonUiState.Quiz,
    isVoiceMissing: Boolean,
    onAnswer: (String) -> Unit,
    onRepeat: () -> Unit,
) {
    LessonFrame(
        title = stringResource(R.string.lesson_quiz_title),
        position = stringResource(R.string.lesson_position, state.number, state.total),
        isVoiceMissing = isVoiceMissing,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium, Alignment.CenterVertically),
        ) {
            Question(state, onRepeat)
            // key: soal baru selalu mulai dengan fokus di pilihan pertama.
            key(state.number) { Options(state, onAnswer) }
            // Tinggi tetap supaya pilihan tidak bergeser ketika pesan muncul.
            Box(modifier = Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                state.feedback?.let { Text(text = it, style = MaterialTheme.typography.headlineMedium) }
            }
        }
    }
}

@Composable
private fun Question(state: LessonUiState.Quiz, onRepeat: () -> Unit) {
    val target = state.question.target
    val label = stringResource(R.string.lesson_repeat)
    Row(
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WkFocusSurface(
            onClick = onRepeat,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = CircleShape,
            modifier = Modifier
                .size(64.dp)
                .testTag(LessonTestTags.REPEAT)
                .semantics { contentDescription = label },
        ) {
            Image(
                painter = painterResource(R.drawable.ic_topic_sounds),
                contentDescription = null,
                modifier = Modifier.size(38.dp).align(Alignment.Center),
            )
        }
        Text(
            text = target.prompt[state.language],
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.testTag(LessonTestTags.PROMPT),
        )
    }
    target.promptVisual?.let { LessonVisualView(visual = it, language = state.language, size = 118.dp) }
}

@Composable
private fun Options(state: LessonUiState.Quiz, onAnswer: (String) -> Unit) {
    val hasPromptVisual = state.question.target.promptVisual != null
    Row(
        modifier = Modifier.padding(vertical = WhatsKidsDimens.SpaceSmall),
        horizontalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        state.question.options.forEachIndexed { index, item ->
            key(item.id) {
                Option(
                    item = item,
                    state = state,
                    isCompact = hasPromptVisual,
                    onClick = { onAnswer(item.id) },
                    modifier = Modifier
                        .testTag(LessonTestTags.option(item.id))
                        .focusRequester(rememberInitialFocusRequester(requestFocus = index == 0)),
                )
            }
        }
    }
}

/** Pilihan yang belum tepat hanya memudar: tanpa tanda silang, warna merah, atau pengurangan nilai. */
@Composable
private fun Option(
    item: LessonItem,
    state: LessonUiState.Quiz,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCorrect = state.isAnswered && item.id == state.question.target.id
    val isFaded = item.id in state.triedIds || (state.isAnswered && !isCorrect)
    WkFocusSurface(
        onClick = onClick,
        containerColor = if (isCorrect) WhatsKidsColors.Mint else MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.size(width = 228.dp, height = if (isCompact) 128.dp else 208.dp),
    ) {
        LessonVisualView(
            visual = item.optionVisual,
            language = state.language,
            size = if (isCompact) 100.dp else 160.dp,
            modifier = Modifier.align(Alignment.Center).alpha(if (isFaded) 0.3f else 1f),
        )
        if (isCorrect) {
            Image(
                painter = painterResource(R.drawable.ic_shape_star),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(44.dp),
            )
        }
    }
}
