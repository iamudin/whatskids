package com.whatskids.tv.feature.creative

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.component.WkButton
import com.whatskids.tv.core.designsystem.component.WkFocusSurface
import com.whatskids.tv.core.designsystem.component.WkScreen
import com.whatskids.tv.core.designsystem.component.rememberInitialFocusRequester
import com.whatskids.tv.core.designsystem.theme.WhatsKidsColors
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.PaintColor
import com.whatskids.tv.feature.common.ActivityNotFound

private val ColoringSize = DpSize(344.dp, 344.dp)
private val DrawingSize = DpSize(544.dp, 340.dp)
private val PaletteHeight = 56.dp

@Composable
fun ArtworkScreen(viewModel: ArtworkViewModel, onClose: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState) { if (uiState == ArtworkUiState.Deleted) onClose() }

    WkScreen {
        when (val state = uiState) {
            ArtworkUiState.Loading, ArtworkUiState.Deleted -> Unit
            ArtworkUiState.NotFound -> ActivityNotFound(onClose, Modifier.align(Alignment.Center))
            is ArtworkUiState.Painting -> PaintingContent(state, viewModel)
        }
    }
}

@Composable
private fun PaintingContent(state: ArtworkUiState.Painting, viewModel: ArtworkViewModel) {
    val canvasFocus = rememberInitialFocusRequester()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = WhatsKidsDimens.SafeHorizontal, vertical = WhatsKidsDimens.SafeVertical),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        val hint = when {
            state.hasSaveError -> R.string.art_save_failed
            state.isDrawing -> R.string.art_hint_drawing
            else -> R.string.art_hint_coloring
        }
        Text(text = stringResource(hint), style = MaterialTheme.typography.bodyMedium)
        PaintSurface(state, viewModel, canvasFocus)
        if (state.isConfirmingDelete) {
            DeleteQuestion(
                onCancel = {
                    canvasFocus.requestFocus()
                    viewModel.onCancelDelete()
                },
                onConfirm = viewModel::onConfirmDelete,
            )
        } else {
            // Setelah memilih warna, fokus langsung kembali ke gambar.
            Palette(
                selected = state.color,
                onColor = {
                    viewModel.onColor(it)
                    canvasFocus.requestFocus()
                },
                onDelete = viewModel::onAskDelete,
            )
        }
    }
}

@Composable
private fun PaintSurface(
    state: ArtworkUiState.Painting,
    viewModel: ArtworkViewModel,
    focusRequester: FocusRequester,
) {
    WkFocusSurface(
        onClick = viewModel::onPaint,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.small,
        focusedScale = 1f,
        modifier = Modifier
            .size(if (state.isDrawing) DrawingSize else ColoringSize)
            .testTag(ArtworkTestTags.CANVAS)
            .semantics { stateDescription = "${state.cursor}:${state.artwork.cells}" }
            .focusRequester(focusRequester)
            .onDirection(viewModel::onMove),
    ) {
        ArtworkCanvas(
            artwork = state.artwork,
            cursor = state.cursor,
            modifier = Modifier.fillMaxSize().padding(if (state.isDrawing) 6.dp else 14.dp),
        )
    }
}

/** Bila [onMove] mengembalikan false, tombol diteruskan sehingga fokus bisa pindah ke palet. */
private fun Modifier.onDirection(onMove: (PaintDirection) -> Boolean): Modifier = onPreviewKeyEvent { event ->
    val direction = when (event.key) {
        Key.DirectionLeft -> PaintDirection.LEFT
        Key.DirectionRight -> PaintDirection.RIGHT
        Key.DirectionUp -> PaintDirection.UP
        Key.DirectionDown -> PaintDirection.DOWN
        else -> return@onPreviewKeyEvent false
    }
    event.type == KeyEventType.KeyDown && onMove(direction)
}

@Composable
private fun Palette(selected: PaintColor?, onColor: (PaintColor?) -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.height(PaletteHeight),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PaintColor.entries.forEach { color ->
            PaletteButton(
                label = color.label[LearningLanguage.INDONESIAN],
                tag = ArtworkTestTags.color(color),
                background = Color(color.argb),
                icon = if (color == selected) R.drawable.ic_check else null,
                iconBackground = MaterialTheme.colorScheme.surface,
                onClick = { onColor(color) },
            )
        }
        PaletteButton(
            label = stringResource(R.string.art_eraser),
            tag = ArtworkTestTags.ERASER,
            background = if (selected == null) WhatsKidsColors.Sunny else MaterialTheme.colorScheme.surface,
            icon = R.drawable.ic_eraser,
            onClick = { onColor(null) },
        )
        PaletteButton(
            label = stringResource(R.string.art_delete),
            tag = ArtworkTestTags.DELETE,
            background = MaterialTheme.colorScheme.surface,
            icon = R.drawable.ic_trash,
            onClick = onDelete,
        )
    }
}

@Composable
private fun PaletteButton(
    label: String,
    tag: String,
    background: Color,
    icon: Int?,
    onClick: () -> Unit,
    iconBackground: Color = Color.Transparent,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = background,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = CircleShape,
        modifier = Modifier
            .size(50.dp)
            .testTag(tag)
            .semantics { contentDescription = label },
    ) {
        if (icon != null) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
                    .background(iconBackground, CircleShape)
                    .padding(3.dp),
            )
        }
    }
}

/** Fokus awal ada di "Tidak", supaya OK yang tidak sengaja tidak menghapus karya anak. */
@Composable
private fun DeleteQuestion(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Row(
        modifier = Modifier.height(PaletteHeight),
        horizontalArrangement = Arrangement.spacedBy(WhatsKidsDimens.SpaceLarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(R.string.art_delete_question), style = MaterialTheme.typography.titleLarge)
        WkButton(
            text = stringResource(R.string.art_delete_no),
            onClick = onCancel,
            modifier = Modifier
                .testTag(ArtworkTestTags.DELETE_NO)
                .focusRequester(rememberInitialFocusRequester()),
        )
        WkButton(
            text = stringResource(R.string.art_delete_yes),
            onClick = onConfirm,
            modifier = Modifier.testTag(ArtworkTestTags.DELETE_YES),
        )
    }
}

object ArtworkTestTags {
    const val CANVAS = "art_canvas"
    const val ERASER = "art_eraser"
    const val DELETE = "art_delete"
    const val DELETE_NO = "art_delete_no"
    const val DELETE_YES = "art_delete_yes"

    fun color(color: PaintColor): String = "art_color_${color.code}"
}
