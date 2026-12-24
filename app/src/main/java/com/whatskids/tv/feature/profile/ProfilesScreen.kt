package com.whatskids.tv.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessage
import com.whatskids.tv.core.designsystem.component.WkPictureCard
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberFocusMemory
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.feature.common.visuals

private val CardWidth = 156.dp
private val CardHeight = 188.dp

@Composable
fun ProfilesScreen(
    viewModel: ProfilesViewModel,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WkScreen {
        when (val state = uiState) {
            ProfilesUiState.Loading -> Unit
            ProfilesUiState.Error ->
                WkMessage(stringResource(R.string.profiles_error), Modifier.align(Alignment.Center))
            is ProfilesUiState.Ready -> Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
            ) {
                Text(
                    text = stringResource(R.string.profiles_title),
                    style = MaterialTheme.typography.displayMedium,
                )
                ProfileCards(state = state, onSelect = onSelect, onAdd = onAdd)
            }
        }
    }
}

@Composable
private fun ProfileCards(
    state: ProfilesUiState.Ready,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    val firstTag = state.profiles.firstOrNull()?.let { ProfilesTestTags.profile(it.id) } ?: ProfilesTestTags.ADD
    val focus = rememberFocusMemory(defaultTag = firstTag)
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        state.profiles.forEach { profile ->
            key(profile.id) {
                val tag = ProfilesTestTags.profile(profile.id)
                val visuals = profile.avatar.visuals()
                WkPictureCard(
                    label = profile.nickname,
                    illustration = visuals.illustrationRes,
                    color = visuals.color,
                    onClick = { onSelect(profile.id) },
                    onFocused = { focus.onFocused(tag) },
                    illustrationSize = 112.dp,
                    labelStyle = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .size(CardWidth, CardHeight)
                        .testTag(tag)
                        .focusRequester(focus.requesterFor(tag)),
                )
            }
        }
        if (state.canAdd) {
            WkPictureCard(
                label = stringResource(R.string.profiles_add),
                illustration = R.drawable.ic_add,
                color = MaterialTheme.colorScheme.surface,
                onClick = onAdd,
                onFocused = { focus.onFocused(ProfilesTestTags.ADD) },
                illustrationSize = 112.dp,
                labelStyle = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .size(CardWidth, CardHeight)
                    .testTag(ProfilesTestTags.ADD)
                    .focusRequester(focus.requesterFor(ProfilesTestTags.ADD)),
            )
        }
    }
}

object ProfilesTestTags {
    const val ADD = "profile_add"

    fun profile(id: Long): String = "profile_$id"
}
