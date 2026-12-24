package com.whatskids.tv.feature.section

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkMessage
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.AppSection

/**
 * PLACEHOLDER Phase 1. Satu layar bersama untuk bagian yang belum dibangun, dan layar ini
 * mengatakannya terus terang. Diganti layar asli modul demi modul mulai Phase 3.
 */
@Composable
fun SectionScreen(
    viewModel: SectionViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SectionContent(uiState = uiState, onBack = onBack)
}

@Composable
private fun SectionContent(
    uiState: SectionUiState,
    onBack: () -> Unit,
) {
    WkScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = WhatsKidsDimens.SafeHorizontal,
                    vertical = WhatsKidsDimens.SafeVertical,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = WhatsKidsDimens.SpaceLarge * 2,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            when (uiState) {
                SectionUiState.Loading -> Unit
                SectionUiState.NotFound -> WkMessage(stringResource(R.string.section_not_found))
                is SectionUiState.InDevelopment -> InDevelopment(uiState.section)
            }
            // Tombol selalu ada pada semua state, jadi fokus tidak pernah hilang.
            WkButton(
                text = stringResource(R.string.action_back_home),
                onClick = onBack,
                modifier = Modifier
                    .testTag(SectionTestTags.BACK)
                    .focusRequester(rememberInitialFocusRequester()),
            )
        }
    }
}

@Composable
private fun InDevelopment(section: AppSection) {
    val visuals = section.id.visuals
    Row(
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(visuals.color, MaterialTheme.shapes.extraLarge),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(visuals.illustrationRes),
                contentDescription = null,
                modifier = Modifier.size(176.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall)) {
            Text(
                text = stringResource(visuals.titleRes),
                style = MaterialTheme.typography.displayLarge,
            )
            Text(
                text = stringResource(R.string.section_in_progress),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = stringResource(R.string.section_planned_phase, section.plannedPhase),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

object SectionTestTags {
    const val BACK = "section_back"
}
