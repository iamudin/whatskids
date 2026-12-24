package com.whatskids.tv.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/**
 * Dasar semua elemen yang bisa dipilih dengan remote, supaya tanda fokus selalu sama:
 * sedikit membesar dan diberi border tebal. Warna tidak berubah saat fokus agar anak
 * tetap mengenali kartu dari warnanya.
 */
@Composable
fun WkFocusSurface(
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit = {},
    focusedScale: Float = WhatsKidsDimens.FocusScale,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.onFocusChanged { state -> if (state.isFocused) onFocused() },
        shape = ClickableSurfaceDefaults.shape(shape = shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = contentColor,
            focusedContainerColor = containerColor,
            focusedContentColor = contentColor,
            pressedContainerColor = containerColor,
            pressedContentColor = contentColor,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = focusedScale),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(
                    width = WhatsKidsDimens.FocusBorder,
                    color = MaterialTheme.colorScheme.border,
                ),
                shape = shape,
            ),
        ),
        content = content,
    )
}
