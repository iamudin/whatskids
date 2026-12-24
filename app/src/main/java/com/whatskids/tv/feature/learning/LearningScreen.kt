package com.whatskids.tv.feature.learning

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberFocusMemory
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.feature.common.CatalogRows
import com.whatskids.tv.feature.common.catalogCardTag

@Composable
fun LearningScreen(
    viewModel: LearningViewModel,
    onOpenItem: (CatalogItem) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WkScreen {
        when (val state = uiState) {
            LearningUiState.Loading -> Unit
            LearningUiState.Error -> WkMessageWithAction(
                text = stringResource(R.string.learning_error),
                action = stringResource(R.string.action_back),
                onAction = onBack,
                actionTag = LearningTestTags.BACK,
                modifier = Modifier.align(Alignment.Center),
            )
            is LearningUiState.Ready -> TopicRows(state, onOpenItem)
        }
    }
}

@Composable
private fun TopicRows(state: LearningUiState.Ready, onOpenItem: (CatalogItem) -> Unit) {
    val firstRow = state.rows.first()
    val focus = rememberFocusMemory(
        defaultTag = catalogCardTag(firstRow.kind, firstRow.cards.first().item.id),
    )
    CatalogRows(rows = state.rows, nickname = state.nickname, focus = focus, onOpenItem = onOpenItem) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.section_learning),
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal),
            )
        }
    }
}

object LearningTestTags {
    const val BACK = "learning_back"
}
