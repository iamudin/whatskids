package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.VideoProgressDao
import com.whatskids.tv.data.local.VideoProgressEntity
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.repository.VideoHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomVideoHistoryRepository(
    private val dao: VideoProgressDao,
    private val now: () -> Long = System::currentTimeMillis,
) : VideoHistoryRepository {

    override fun observeHistory(profileId: Long): Flow<List<VideoProgress>> =
        dao.observeByProfile(profileId).map { list -> list.mapNotNull { it.toDomain() } }

    override suspend fun savePosition(profileId: Long, video: CatalogId, positionMs: Long, durationMs: Long) =
        dao.update(profileId, video.key) {
            it.copy(positionMs = positionMs, durationMs = durationMs, updatedAt = now())
        }

    override suspend fun recordFinished(profileId: Long, video: CatalogId) =
        dao.update(profileId, video.key) {
            it.copy(positionMs = 0, completions = it.completions + 1, updatedAt = now())
        }

    /** Menandai kesukaan bukan berarti menonton, jadi urutan riwayat tidak berubah. */
    override suspend fun setFavorite(profileId: Long, video: CatalogId, isFavorite: Boolean) =
        dao.update(profileId, video.key) { it.copy(isFavorite = isFavorite) }

    private fun VideoProgressEntity.toDomain(): VideoProgress? = CatalogId.fromKey(videoKey)?.let {
        VideoProgress(it, positionMs, durationMs, isFavorite, completions, updatedAt)
    }
}
