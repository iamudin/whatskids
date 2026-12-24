package com.whatskids.tv.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberFocusMemory
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.feature.common.CatalogRows

/** Semua jalan keluar dari Home. */
data class HomeActions(
    val onOpenItem: (CatalogItem) -> Unit,
    val onOpenSection: (CatalogId) -> Unit,
    val onSwitchProfile: () -> Unit,
    val onOpenParentMode: () -> Unit,
)

@Composable
fun HomeScreen(viewModel: HomeViewModel, actions: HomeActions) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WkScreen {
        when (val state = uiState) {
            HomeUiState.Loading -> Unit
            HomeUiState.Error -> WkMessageWithAction(
                text = stringResource(R.string.home_error),
                action = stringResource(R.string.home_choose_profile),
                onAction = actions.onSwitchProfile,
                actionTag = HomeTestTags.CHOOSE_PROFILE,
                modifier = Modifier.align(Alignment.Center),
            )
            is HomeUiState.Ready -> HomeContent(state, actions)
        }
    }
}

@Composable
private fun HomeContent(state: HomeUiState.Ready, actions: HomeActions) {
    val focus = rememberFocusMemory(defaultTag = HomeTestTags.START)
    val horizontalSafeArea = Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal)
    CatalogRows(
        rows = state.rows,
        nickname = state.profile.nickname,
        focus = focus,
        onOpenItem = actions.onOpenItem,
    ) {
        item(key = "header") {
            HomeHeader(state.profile, focus, actions, horizontalSafeArea)
        }
        item(key = "hero") {
            // Bila Belajar disembunyikan orang tua, tombol utama membuka bagian pertama yang tersisa.
            val section = state.sections.find { it == CatalogId.LEARNING } ?: state.sections.first()
            HeroBanner(section, focus, { actions.onOpenSection(section) }, horizontalSafeArea)
        }
    }
}

object HomeTestTags {
    const val START = "home_start"
    const val PROFILE = "home_profile"
    const val PARENT = "home_parent"
    const val CHOOSE_PROFILE = "home_choose_profile"
}
