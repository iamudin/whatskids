package com.whatskids.tv.feature.comingsoon

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.feature.common.visuals

private const val PARENT_MODE_PHASE = 8

/**
 * PLACEHOLDER. Satu layar bersama untuk bagian yang belum dibangun, dan layar ini mengatakannya
 * terus terang. Diganti layar asli modul demi modul mulai Phase 3.
 */
@Composable
fun ComingSoonScreen(viewModel: ComingSoonViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ComingSoonLayout(onBack = onBack) {
        when (val state = uiState) {
            ComingSoonUiState.Loading -> Unit
            ComingSoonUiState.NotFound -> WkMessage(stringResource(R.string.coming_soon_not_found))
            is ComingSoonUiState.InDevelopment -> {
                val visuals = state.item.id.visuals()
                ComingSoonContent(
                    title = stringResource(visuals.titleRes),
                    body = stringResource(R.string.coming_soon_body),
                    illustration = visuals.illustrationRes,
                    color = visuals.color,
                    phase = state.item.plannedPhase,
                )
            }
        }
    }
}

/** PLACEHOLDER Parent Mode. Belum membuka pengaturan apa pun, jadi belum membutuhkan PIN. */
@Composable
fun ParentComingSoonScreen(onBack: () -> Unit) {
    ComingSoonLayout(onBack = onBack) {
        ComingSoonContent(
            title = stringResource(R.string.home_parent_mode),
            body = stringResource(R.string.coming_soon_parent_body),
            illustration = R.drawable.ic_parent,
            color = WhatsKidsColors.Sky,
            phase = PARENT_MODE_PHASE,
        )
    }
}

@Composable
private fun ComingSoonLayout(onBack: () -> Unit, content: @Composable () -> Unit) {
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
            content()
            // Tombol selalu ada pada semua state, jadi fokus tidak pernah hilang.
            WkButton(
                text = stringResource(R.string.action_back),
                onClick = onBack,
                modifier = Modifier
                    .testTag(ComingSoonTestTags.BACK)
                    .focusRequester(rememberInitialFocusRequester()),
            )
        }
    }
}

@Composable
private fun ComingSoonContent(
    title: String,
    body: String,
    @DrawableRes illustration: Int,
    color: Color,
    phase: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge * 2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(color, MaterialTheme.shapes.extraLarge),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                modifier = Modifier.size(176.dp),
            )
        }
        Column(
            modifier = Modifier.widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceSmall),
        ) {
            Text(text = title, style = MaterialTheme.typography.displayMedium)
            Text(text = body, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.coming_soon_phase, phase),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

object ComingSoonTestTags {
    const val BACK = "coming_soon_back"
}
