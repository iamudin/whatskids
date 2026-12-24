package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonProgressDao {

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId ORDER BY updatedAt DESC, topicKey")
    fun observeByProfile(profileId: Long): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId AND topicKey = :topicKey")
    suspend fun find(profileId: Long, topicKey: String): LessonProgressEntity?

    @Upsert
    suspend fun upsert(progress: LessonProgressEntity)

    @Transaction
    suspend fun update(profileId: Long, topicKey: String, change: (LessonProgressEntity) -> LessonProgressEntity) {
        val old = find(profileId, topicKey) ?: LessonProgressEntity(profileId, topicKey)
        upsert(change(old).copy(revision = old.revision + 1))
    }
}
