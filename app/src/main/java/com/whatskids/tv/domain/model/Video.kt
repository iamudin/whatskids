package com.whatskids.tv.domain.model

/** [subtitles] berisi alamat berkas WebVTT per bahasa. [title] hanya terisi untuk video dari cloud. */
data class Video(
    val id: CatalogId,
    val uri: String,
    val subtitles: Map<LearningLanguage, String> = emptyMap(),
    val title: String? = null,
)

data class VideoProgress(
    val video: CatalogId,
    val positionMs: Long,
    val durationMs: Long,
    val isFavorite: Boolean,
    val completions: Int,
    val updatedAt: Long = 0,
) {
    val wasWatched: Boolean get() = positionMs > 0 || completions > 0

    val fraction: Float
        get() = when {
            positionMs == 0L && completions > 0 -> 1f
            durationMs <= 0 -> 0f
            else -> (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
        }
}
