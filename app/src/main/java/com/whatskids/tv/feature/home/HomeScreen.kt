package com.whatskids.tv.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkMessage
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.SectionId

/** Home versi fondasi. Header profil, tombol hero, dan baris konten lain menyusul di Phase 2. */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSection: (SectionId) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(uiState = uiState, onOpenSection = onOpenSection)
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onOpenSection: (SectionId) -> Unit,
) {
    WkScreen {
        when (uiState) {
            HomeUiState.Loading -> Unit
            HomeUiState.Empty ->
                WkMessage(stringResource(R.string.home_empty), Modifier.align(Alignment.Center))
            HomeUiState.Error ->
                WkMessage(stringResource(R.string.home_error), Modifier.align(Alignment.Center))
            is HomeUiState.Ready -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = WhatsKidsDimens.SafeVertical),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                HomeHeader(Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal))
                HomeGreeting(Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal))
                SectionRow(sections = uiState.sections, onOpenSection = onOpenSection)
            }
        }
    }
}

@Composable
private fun HomeHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HomeGreeting(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_bimo),
            contentDescription = stringResource(R.string.bimo_description),
            modifier = Modifier.height(190.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall)) {
            Text(
                text = stringResource(R.string.home_greeting),
                style = MaterialTheme.typography.displayMedium,
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
