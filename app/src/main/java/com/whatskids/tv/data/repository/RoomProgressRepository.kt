package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.LessonProgressDao
import com.whatskids.tv.data.local.LessonProgressEntity
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomProgressRepository(
    private val dao: LessonProgressDao,
    private val now: () -> Long = System::currentTimeMillis,
) : ProgressRepository {

    override fun observeProgress(profileId: Long): Flow<List<LessonProgress>> =
        dao.observeByProfile(profileId).map { list -> list.mapNotNull { it.toDomain() } }

    override suspend fun recordSeen(profileId: Long, topic: CatalogId, index: Int) =
        dao.update(profileId, topic.key) {
            it.copy(lastIndex = index, seenCount = maxOf(it.seenCount, index + 1), updatedAt = now())
        }

    /** Setelah selesai, topik dimulai lagi dari kartu pertama. */
    override suspend fun recordCompleted(profileId: Long, topic: CatalogId) =
        dao.update(profileId, topic.key) {
            it.copy(lastIndex = 0, completions = it.completions + 1, updatedAt = now())
        }

    /** Topik yang sudah tidak ada di aplikasi dilewati. */
    private fun LessonProgressEntity.toDomain(): LessonProgress? =
        CatalogId.fromKey(topicKey)?.let { LessonProgress(it, lastIndex, seenCount, completions, updatedAt) }
}
