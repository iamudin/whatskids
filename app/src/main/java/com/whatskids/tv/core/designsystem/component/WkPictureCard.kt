package com.whatskids.tv.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/**
 * Kartu gambar besar dengan label pendek. Ukuran kartu ditentukan pemanggil lewat [modifier].
 * [progress] 0..1 menampilkan garis kemajuan di bawah label.
 */
@Composable
fun WkPictureCard(
    label: String,
    @DrawableRes illustration: Int,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    illustrationSize: Dp = 84.dp,
    labelStyle: TextStyle = MaterialTheme.typography.titleMedium,
    onFocused: () -> Unit = {},
    progress: Float? = null,
) {
    WkFocusSurface(
        onClick = onClick,
        containerColor = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        modifier = modifier,
        onFocused = onFocused,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WhatsKidsDimens.SpaceSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = WhatsKidsDimens.SpaceSmall,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                modifier = Modifier.size(illustrationSize),
            )
            Text(
                text = label,
                style = labelStyle,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            progress?.let { WkProgressBar(progress = it, modifier = Modifier.fillMaxWidth(0.7f)) }
        }
    }
}
