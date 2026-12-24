package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LessonProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {

    /** Diurutkan dari yang paling baru dimainkan. */
    fun observeProgress(profileId: Long): Flow<List<LessonProgress>>

    suspend fun recordSeen(profileId: Long, topic: CatalogId, index: Int)

    suspend fun recordCompleted(profileId: Long, topic: CatalogId)
}
