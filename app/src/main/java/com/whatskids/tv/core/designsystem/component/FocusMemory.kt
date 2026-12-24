package com.whatskids.tv.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.focus.FocusRequester

/**
 * Mengingat elemen yang terakhir fokus pada sebuah layar. Saat anak kembali dengan tombol Back,
 * fokus dipulihkan ke elemen yang sama. Setiap elemen dikenali lewat tag yang unik di layar itu.
 */
class FocusMemory internal constructor(private val lastTag: MutableState<String>) {

    private val initialTag = lastTag.value
    private var isRestored = false

    fun onFocused(tag: String) {
        lastTag.value = tag
    }

    /** Panggil di dalam elemen itu sendiri, lihat [rememberInitialFocusRequester]. */
    @Composable
    fun requesterFor(tag: String): FocusRequester = rememberInitialFocusRequester(
        requestFocus = !isRestored && tag == initialTag,
        onRequested = { isRestored = true },
    )
}

@Composable
fun rememberFocusMemory(defaultTag: String): FocusMemory {
    val lastTag = rememberSaveable { mutableStateOf(defaultTag) }
    return remember { FocusMemory(lastTag) }
}
