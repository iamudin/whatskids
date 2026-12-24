package com.whatskids.tv.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.core.designsystem.theme.WhatsKidsDimens

/**
 * Kartu gambar besar dengan label pendek. Ukuran kartu ditentukan pemanggil lewat [modifier].
 * [progress] 0..1 menampilkan garis kemajuan di bawah label, [stars] menampilkan jumlah bintang,
 * dan [isDone] menampilkan tanda centang. [photo] menggantikan [illustration] bila ada.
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
    stars: Int = 0,
    isDone: Boolean = false,
    photo: ImageBitmap? = null,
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
            if (photo != null) {
                Image(
                    bitmap = photo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = illustrationSize * (16f / 9f), height = illustrationSize)
                        .clip(MaterialTheme.shapes.small),
                )
            } else {
                Image(
                    painter = painterResource(illustration),
                    contentDescription = null,
                    modifier = Modifier.size(illustrationSize),
                )
            }
            Text(
                text = label,
                style = labelStyle,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            progress?.let { WkProgressBar(progress = it, modifier = Modifier.fillMaxWidth(0.7f)) }
        }
        if (stars > 0) StarBadge(stars, Modifier.align(Alignment.TopEnd))
        if (isDone) {
            Image(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = stringResource(R.string.habit_done_description),
                modifier = Modifier.align(Alignment.TopStart).padding(WhatsKidsDimens.SpaceMedium).size(26.dp),
            )
        }
    }
}

@Composable
private fun StarBadge(stars: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.card_stars_description, stars)
    Row(
        modifier = modifier
            .padding(WhatsKidsDimens.SpaceSmall)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(R.drawable.ic_shape_star), null, Modifier.size(24.dp))
        Text(text = stars.toString(), style = MaterialTheme.typography.titleSmall)
    }
}
