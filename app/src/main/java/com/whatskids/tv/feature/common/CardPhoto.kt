package com.whatskids.tv.feature.common

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TARGET_WIDTH_PX = 400

/** Gambar kartu yang sudah tersalin di TV, diperkecil supaya hemat memori. */
@Composable
internal fun rememberCardPhoto(path: String?): ImageBitmap? {
    val photo by produceState<ImageBitmap?>(initialValue = null, path) {
        value = path?.let { withContext(Dispatchers.IO) { decode(it) } }
    }
    return photo
}

private fun decode(path: String): ImageBitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    val options = BitmapFactory.Options().apply {
        inSampleSize = (bounds.outWidth / TARGET_WIDTH_PX).coerceAtLeast(1)
    }
    return BitmapFactory.decodeFile(path, options)?.asImageBitmap()
}
