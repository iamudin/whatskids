package com.whatskids.tv.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme

@Composable
fun WhatsKidsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WhatsKidsColorScheme,
        shapes = WhatsKidsShapes,
        typography = WhatsKidsTypography,
        content = content,
    )
}
