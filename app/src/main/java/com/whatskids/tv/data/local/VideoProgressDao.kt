package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoProgressDao {

    @Query("SELECT * FROM video_progress WHERE profileId = :profileId ORDER BY updatedAt DESC, videoKey")
    fun observeByProfile(profileId: Long): Flow<List<VideoProgressEntity>>

    @Query("SELECT * FROM video_progress WHERE profileId = :profileId AND videoKey = :videoKey")
    suspend fun find(profileId: Long, videoKey: String): VideoProgressEntity?

    @Upsert
    suspend fun upsert(progress: VideoProgressEntity)

    @Transaction
    suspend fun update(profileId: Long, videoKey: String, change: (VideoProgressEntity) -> VideoProgressEntity) {
        val old = find(profileId, videoKey) ?: VideoProgressEntity(profileId, videoKey)
        upsert(change(old).copy(revision = old.revision + 1))
    }
}
