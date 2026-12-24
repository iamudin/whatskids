package com.whatskids.tv.core.media

import com.whatskids.tv.domain.model.LearningLanguage
import kotlinx.coroutines.flow.StateFlow

/** [clip] adalah nama rekaman tanpa ekstensi, dipakai menggantikan suara TV bila filenya ada. */
data class SpeechLine(
    val text: String,
    val language: LearningLanguage,
    val clip: String? = null,
)

interface Narrator {

    /** Bahasa yang suaranya terbukti tidak tersedia di TV ini. */
    val missingVoices: StateFlow<Set<LearningLanguage>>

    /** Membacakan [lines] berurutan dan menghentikan bacaan sebelumnya. */
    fun speak(lines: List<SpeechLine>)

    fun stop()
}
