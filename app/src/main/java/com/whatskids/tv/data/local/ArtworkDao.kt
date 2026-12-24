package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtworkDao {

    @Query("SELECT * FROM artworks WHERE profileId = :profileId ORDER BY updatedAt DESC, id DESC")
    fun observeByProfile(profileId: Long): Flow<List<ArtworkEntity>>

    @Query("SELECT * FROM artworks WHERE id = :id")
    suspend fun find(id: Long): ArtworkEntity?

    @Insert
    suspend fun insert(artwork: ArtworkEntity): Long

    @Query("UPDATE artworks SET cells = :cells, updatedAt = :updatedAt WHERE id = :id")
    suspend fun update(id: Long, cells: String, updatedAt: Long)

    @Query("DELETE FROM artworks WHERE id = :id")
    suspend fun delete(id: Long)
}
