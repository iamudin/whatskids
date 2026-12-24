package com.whatskids.tv.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester

/**
 * Meminta fokus satu kali ketika elemen pertama kali tampil. Panggil di dalam elemen itu sendiri
 * (misalnya di dalam item LazyRow) supaya elemen sudah terpasang saat fokus diminta.
 */
@Composable
fun rememberInitialFocusRequester(
    requestFocus: Boolean = true,
    onRequested: () -> Unit = {},
): FocusRequester {
    val requester = remember { FocusRequester() }
    LaunchedEffect(requester) {
        if (requestFocus) {
            requester.requestFocus()
            onRequested()
        }
    }
    return requester
}
