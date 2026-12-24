package com.whatskids.tv.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme

/**
 * Latar standar semua layar anak. Safe margin sengaja tidak dipasang di sini karena baris
 * horizontal harus bisa menggulir sampai tepi layar; gunakan WhatsKidsDimens pada isi layar.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WkScreen(
    modifier: Modifier = Modifier,
    background: Brush = Brush.verticalGradient(
        listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant),
    ),
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(background)
                .semantics { testTagsAsResourceId = true },
            content = content,
        )
    }
}
