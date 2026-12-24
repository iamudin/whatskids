package com.whatskids.tv.feature.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView

/**
 * Menahan screensaver TV hanya selama [isActive], misalnya saat video berjalan. Saat dijeda, TV
 * boleh meredup seperti biasa.
 */
@Composable
internal fun KeepScreenOn(isActive: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, isActive) {
        view.keepScreenOn = isActive
        onDispose { view.keepScreenOn = false }
    }
}
