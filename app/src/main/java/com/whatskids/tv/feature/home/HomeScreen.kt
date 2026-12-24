package com.whatskids.tv.feature.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkMessage
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberFocusMemory
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.CatalogId

/** Semua jalan keluar dari Home. */
data class HomeActions(
    val onOpenItem: (CatalogId) -> Unit,
    val onSwitchProfile: () -> Unit,
    val onOpenParentMode: () -> Unit,
)

/** Baris Continue Learning menyusul di Phase 3, setelah ada aktivitas nyata untuk dilanjutkan. */
@Composable
fun HomeScreen(viewModel: HomeViewModel, actions: HomeActions) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WkScreen {
        when (val state = uiState) {
            HomeUiState.Loading -> Unit
            HomeUiState.Error -> HomeError(
                onChooseProfile = actions.onSwitchProfile,
                modifier = Modifier.align(Alignment.Center),
            )
            is HomeUiState.Ready -> HomeContent(state, actions)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeContent(state: HomeUiState.Ready, actions: HomeActions) {
    val focus = rememberFocusMemory(defaultTag = HomeTestTags.START)
    val horizontalSafeArea = Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal)
    val density = LocalDensity.current
    val columnScroll = remember(density) { HomeScrollSpec(density) }
    val rowScroll = LocalBringIntoViewSpec.current
    CompositionLocalProvider(LocalBringIntoViewSpec provides columnScroll) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = WhatsKidsDimens.SafeVertical),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        ) {
            item(key = "header") {
                HomeHeader(state.profile, focus, actions, horizontalSafeArea)
            }
            item(key = "hero") {
                HeroBanner(
                    focus = focus,
                    onStart = { actions.onOpenItem(CatalogId.LEARNING) },
                    modifier = horizontalSafeArea,
                )
            }
            items(items = state.rows, key = { it.kind.name }) { row ->
                // Baris horizontal tetap memakai cara menggulir bawaan TV.
                CompositionLocalProvider(LocalBringIntoViewSpec provides rowScroll) {
                    HomeCatalogRow(
                        row = row,
                        nickname = state.profile.nickname,
                        focus = focus,
                        onOpenItem = actions.onOpenItem,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeError(onChooseProfile: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
    ) {
        WkMessage(stringResource(R.string.home_error))
        WkButton(
            text = stringResource(R.string.home_choose_profile),
            onClick = onChooseProfile,
            modifier = Modifier
                .testTag(HomeTestTags.CHOOSE_PROFILE)
                .focusRequester(rememberInitialFocusRequester()),
        )
    }
}

object HomeTestTags {
    const val START = "home_start"
    const val PROFILE = "home_profile"
    const val PARENT = "home_parent"
    const val CHOOSE_PROFILE = "home_choose_profile"

    fun card(id: CatalogId): String = "card_${id.key}"
}
