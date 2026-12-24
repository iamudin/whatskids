package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.Video
import com.whatskids.tv.domain.repository.VideoRepository

private const val FOLDER = "asset:///video"

/** Animasi asli WhatsKids yang ikut terpasang bersama aplikasi, jadi bisa ditonton tanpa internet. */
class LocalVideoRepository : VideoRepository {

    private val fileNames = mapOf(
        CatalogId.VIDEO_COUNT to "count",
        CatalogId.VIDEO_ALPHABET to "alphabet",
        CatalogId.VIDEO_COLORS to "colors",
        CatalogId.VIDEO_ANIMALS to "animals",
        CatalogId.VIDEO_WASH_HANDS to "wash_hands",
        CatalogId.VIDEO_BEDTIME to "bedtime",
    )

    override suspend fun getVideo(id: CatalogId): Video? = fileNames[id]?.let { name ->
        Video(
            id = id,
            uri = "$FOLDER/$name.mp4",
            subtitles = LearningLanguage.entries.associateWith { "$FOLDER/$name.${it.key}.vtt" },
        )
    }
}
