package com.whatskids.tv.feature.choice

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.whatskids.tv.R
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonVisual
import com.whatskids.tv.domain.model.PictureId
import com.whatskids.tv.feature.common.drawable

private const val ITEMS_PER_ROW = 5

/** Menggambar isi kartu belajar setinggi [size]. */
@Composable
internal fun LessonVisualView(
    visual: LessonVisual,
    language: LearningLanguage,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    when (visual) {
        is LessonVisual.Picture -> Image(
            painter = painterResource(visual.picture.drawable()),
            contentDescription = null,
            modifier = modifier.size(size),
        )
        is LessonVisual.Letter -> LetterVisual(visual, language, size, modifier)
        is LessonVisual.Number -> BigText(visual.value.toString(), size, modifier)
        is LessonVisual.Count -> CountGroup(visual, size, modifier)
        is LessonVisual.Silhouette -> Image(
            painter = painterResource(visual.picture.drawable()),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = modifier.size(size),
        )
        is LessonVisual.Group -> PictureGroup(visual.pictures, size, modifier)
        is LessonVisual.Sequence -> PatternSequence(visual.shown, size, modifier)
        is LessonVisual.ColorBlob -> ColorBlob(Color(visual.argb), size, modifier)
    }
}

@Composable
private fun LetterVisual(
    visual: LessonVisual.Letter,
    language: LearningLanguage,
    size: Dp,
    modifier: Modifier,
) {
    val letter = visual.letter.toString()
    if (visual.example == null) {
        BigText(letter, size, modifier)
        return
    }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BigText(letter + letter.lowercase(), size)
        visual.example[language]?.let { picture ->
            Image(
                painter = painterResource(picture.drawable()),
                contentDescription = null,
                modifier = Modifier.size(size * 0.8f),
            )
        }
    }
}

@Composable
private fun BigText(text: String, height: Dp, modifier: Modifier = Modifier) {
    val fontSize = with(LocalDensity.current) { (height * 0.72f).toSp() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSize, lineHeight = fontSize * 1.2f),
            maxLines = 1,
        )
    }
}

/** Lima benda per baris, supaya jumlahnya mudah dihitung dengan jari. */
@Composable
private fun CountGroup(visual: LessonVisual.Count, height: Dp, modifier: Modifier) {
    val itemSize = min(height / 2.2f, 88.dp)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        List(visual.value) { it }.chunked(ITEMS_PER_ROW).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { _ ->
                    Image(painterResource(visual.picture.drawable()), null, Modifier.size(itemSize))
                }
            }
        }
    }
}

@Composable
private fun PictureGroup(pictures: List<PictureId>, height: Dp, modifier: Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        pictures.forEach { Image(painterResource(it.drawable()), null, Modifier.size(height * 0.62f)) }
    }
}

@Composable
private fun PatternSequence(shown: List<PictureId>, height: Dp, modifier: Modifier) {
    val itemSize = height * 0.72f
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        shown.forEach { Image(painterResource(it.drawable()), null, Modifier.size(itemSize)) }
        Box(
            modifier = Modifier
                .size(itemSize)
                .border(4.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "?", style = MaterialTheme.typography.displaySmall)
        }
    }
}

@Composable
private fun ColorBlob(color: Color, size: Dp, modifier: Modifier) {
    Box(modifier.size(size)) {
        Image(
            painter = painterResource(R.drawable.ic_blob),
            contentDescription = null,
            colorFilter = ColorFilter.tint(color),
            modifier = Modifier.fillMaxSize(),
        )
        // Garis tepi membuat warna putih tetap terlihat di atas kartu putih.
        Image(painterResource(R.drawable.ic_blob_outline), null, Modifier.fillMaxSize())
    }
}
