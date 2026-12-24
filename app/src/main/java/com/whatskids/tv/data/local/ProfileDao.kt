package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {

    @Query("SELECT * FROM child_profiles ORDER BY id")
    fun observeAll(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM child_profiles WHERE id = :id")
    fun observeById(id: Long): Flow<ProfileEntity?>

    @Insert
    suspend fun insert(profile: ProfileEntity): Long

    @Query("SELECT * FROM child_profiles WHERE id = :id")
    suspend fun find(id: Long): ProfileEntity?

    @Query(
        "UPDATE child_profiles SET nickname = :nickname, avatarKey = :avatarKey, ageGroupKey = :ageGroupKey, " +
            "languageKey = :languageKey, updatedAt = :updatedAt WHERE id = :id",
    )
    suspend fun update(
        id: Long,
        nickname: String,
        avatarKey: String,
        ageGroupKey: String,
        languageKey: String,
        updatedAt: Long,
    )

    @Query("DELETE FROM child_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun remember(deleted: DeletedChildEntity)

    /** Bila profil sudah tersalin ke akun, penghapusannya dicatat untuk diteruskan ke cloud. */
    @Transaction
    suspend fun delete(id: Long) {
        val profile = find(id) ?: return
        if (profile.accountUid.isNotEmpty()) remember(DeletedChildEntity(profile.remoteId, profile.accountUid))
        deleteById(id)
    }
}
