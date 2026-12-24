package com.whatskids.tv.feature.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/** Tombol yang ditahan diabaikan, supaya kartu tidak berlarian melewati anak. */
internal fun Modifier.onLeftRight(onLeft: () -> Unit, onRight: () -> Unit): Modifier =
    onPreviewKeyEvent { event ->
        val action = when (event.key) {
            Key.DirectionLeft -> onLeft
            Key.DirectionRight -> onRight
            else -> return@onPreviewKeyEvent false
        }
        if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) action()
        true
    }

/** Gambar memantul kecil setiap kali isinya berganti atau dibacakan lagi. */
@Composable
internal fun Modifier.popOnChange(vararg keys: Any): Modifier {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(*keys) {
        scale.snapTo(0.8f)
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
