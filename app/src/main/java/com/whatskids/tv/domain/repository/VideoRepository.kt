package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Video
import com.whatskids.tv.domain.model.VideoProgress
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    suspend fun getVideo(id: CatalogId): Video?
}

interface VideoHistoryRepository {
    fun observeHistory(profileId: Long): Flow<List<VideoProgress>>

    suspend fun savePosition(profileId: Long, video: CatalogId, positionMs: Long, durationMs: Long)

    /** Video yang selesai dimulai lagi dari awal pada tontonan berikutnya. */
    suspend fun recordFinished(profileId: Long, video: CatalogId)

    suspend fun setFavorite(profileId: Long, video: CatalogId, isFavorite: Boolean)
}
