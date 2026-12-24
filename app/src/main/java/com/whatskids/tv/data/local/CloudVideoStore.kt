package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Salinan katalog cloud supaya tetap tampil tanpa internet. [videoFile] terisi bila videonya sudah diunduh. */
@Entity(tableName = "cloud_videos")
data class CloudVideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val ageMin: Int,
    val ageMax: Int,
    val languageKey: String,
    val mediaPath: String,
    val sortOrder: Int,
    val updatedAt: Long,
    val thumbnailFile: String?,
    val videoFile: String?,
)

@Dao
interface CloudVideoDao {

    @Query("SELECT * FROM cloud_videos ORDER BY sortOrder, title")
    fun observeAll(): Flow<List<CloudVideoEntity>>

    @Query("SELECT * FROM cloud_videos")
    suspend fun all(): List<CloudVideoEntity>

    @Query("SELECT * FROM cloud_videos WHERE id = :id")
    suspend fun find(id: String): CloudVideoEntity?

    @Upsert
    suspend fun upsert(videos: List<CloudVideoEntity>)

    @Query("DELETE FROM cloud_videos WHERE id NOT IN (:ids)")
    suspend fun deleteExcept(ids: List<String>)

    @Transaction
    suspend fun replaceAll(videos: List<CloudVideoEntity>) {
        deleteExcept(videos.map { it.id })
        upsert(videos)
    }
}
