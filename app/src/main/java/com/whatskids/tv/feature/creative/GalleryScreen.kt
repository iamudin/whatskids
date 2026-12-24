package com.whatskids.tv.feature.creative

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkMessageWithAction
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberFocusMemory
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.DRAWING_COLUMNS
import com.whatskids.tv.domain.model.DRAWING_ROWS
import com.whatskids.tv.feature.common.visuals

private const val COLUMNS = 4

@Composable
fun GalleryScreen(viewModel: GalleryViewModel, onOpen: (Artwork) -> Unit, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WkScreen {
        when (val state = uiState) {
            GalleryUiState.Loading -> Unit
            GalleryUiState.Empty, GalleryUiState.Error -> WkMessageWithAction(
                text = stringResource(
                    if (state == GalleryUiState.Empty) R.string.gallery_empty else R.string.browse_error,
                ),
                action = stringResource(R.string.action_back),
                onAction = onBack,
                actionTag = GalleryTestTags.BACK,
                modifier = Modifier.align(Alignment.Center),
            )
            is GalleryUiState.Ready -> ArtworkGrid(state.artworks, onOpen)
        }
    }
}

@Composable
private fun ArtworkGrid(artworks: List<Artwork>, onOpen: (Artwork) -> Unit) {
    val focus = rememberFocusMemory(defaultTag = GalleryTestTags.artwork(artworks.first().id))
    Column(Modifier.fillMaxSize().padding(top = WhatsKidsDimens.SafeVertical)) {
        Text(
            text = stringResource(R.string.studio_gallery),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(horizontal = WhatsKidsDimens.SafeHorizontal),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMNS),
            contentPadding = PaddingValues(
                horizontal = WhatsKidsDimens.SafeHorizontal,
                vertical = WhatsKidsDimens.SpaceLarge,
            ),
            horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
            verticalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        ) {
            items(items = artworks, key = { it.id }) { artwork ->
                val tag = GalleryTestTags.artwork(artwork.id)
                val name = stringResource(artwork.template.visuals().titleRes)
                WkFocusSurface(
                    onClick = { onOpen(artwork) },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = MaterialTheme.shapes.medium,
                    onFocused = { focus.onFocused(tag) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .testTag(tag)
                        .semantics { contentDescription = name }
                        .focusRequester(focus.requesterFor(tag)),
                ) {
                    ArtworkCanvas(
                        artwork = artwork,
                        cursor = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .thumbnailSize(artwork),
                    )
                }
            }
        }
    }
}

private fun Modifier.thumbnailSize(artwork: Artwork): Modifier =
    if (artwork.template == CatalogId.DRAWING) {
        size(width = 176.dp, height = 176.dp * DRAWING_ROWS / DRAWING_COLUMNS)
    } else {
        size(144.dp)
    }

object GalleryTestTags {
    const val BACK = "gallery_back"

    fun artwork(id: Long): String = "gallery_$id"
}
