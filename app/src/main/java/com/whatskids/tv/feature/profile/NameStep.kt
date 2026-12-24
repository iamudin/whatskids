package com.whatskids.tv.feature.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

@Composable
internal fun NameStep(uiState: AddProfileUiState, viewModel: AddProfileViewModel) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(300.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_bimo),
                contentDescription = stringResource(R.string.bimo_description),
                modifier = Modifier.height(210.dp),
            )
            NamePreview(uiState.nickname)
            // Tinggi tetap supaya layar tidak bergeser ketika pesan muncul.
            Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                if (uiState.message == AddProfileMessage.NAME_REQUIRED) {
                    Text(
                        text = stringResource(R.string.add_profile_name_required),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        ) {
            LetterKeyboard(
                onLetter = viewModel::onLetter,
                onSpace = viewModel::onSpace,
                onBackspace = viewModel::onBackspace,
            )
            WkButton(
                text = stringResource(R.string.add_profile_next),
                onClick = viewModel::onNameDone,
                modifier = Modifier.testTag(AddProfileTestTags.NEXT),
            )
        }
    }
}

@Composable
private fun NamePreview(nickname: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .background(colors.surface, MaterialTheme.shapes.medium)
            .padding(horizontal = WhatsKidsDimens.SpaceMedium),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = nickname.ifEmpty { stringResource(R.string.add_profile_name_placeholder) },
            style = MaterialTheme.typography.headlineMedium,
            color = if (nickname.isEmpty()) colors.onSurfaceVariant.copy(alpha = 0.6f) else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
