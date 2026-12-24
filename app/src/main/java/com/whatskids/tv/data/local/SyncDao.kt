package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

/** Profil yang sudah dihapus di TV, tetapi salinannya di akun orang tua belum. */
@Entity(tableName = "deleted_children")
data class DeletedChildEntity(@PrimaryKey val remoteId: String, val accountUid: String)

/** Pembacaan dan penulisan yang hanya dipakai sinkronisasi. */
@Dao
interface SyncDao {

    @Query("SELECT * FROM child_profiles ORDER BY id")
    suspend fun profiles(): List<ProfileEntity>

    @Insert
    suspend fun insertProfile(profile: ProfileEntity)

    @Query("UPDATE child_profiles SET remoteId = :remoteId WHERE id = :id")
    suspend fun setRemoteId(id: Long, remoteId: String)

    @Query("UPDATE child_profiles SET accountUid = :accountUid WHERE id = :id")
    suspend fun setAccount(id: Long, accountUid: String)

    @Query("UPDATE child_profiles SET pulledUntil = :pulledUntil WHERE id = :id")
    suspend fun setPulledUntil(id: Long, pulledUntil: Long)

    /** Perubahan dari cloud tidak menimpa profil yang baru saja diubah di TV ini. */
    @Query(
        "UPDATE child_profiles SET nickname = :nickname, avatarKey = :avatarKey, ageGroupKey = :ageGroupKey, " +
            "languageKey = :languageKey, updatedAt = :updatedAt WHERE id = :id AND updatedAt < :updatedAt",
    )
    suspend fun updateIfOlder(
        id: Long,
        nickname: String,
        avatarKey: String,
        ageGroupKey: String,
        languageKey: String,
        updatedAt: Long,
    )

    @Query("DELETE FROM child_profiles WHERE id = :id")
    suspend fun deleteProfile(id: Long)

    @Query("SELECT * FROM deleted_children WHERE accountUid = :accountUid")
    suspend fun deletedChildren(accountUid: String): List<DeletedChildEntity>

    @Query("DELETE FROM deleted_children WHERE remoteId = :remoteId")
    suspend fun forgetDeleted(remoteId: String)

    @Query("SELECT * FROM lesson_progress WHERE profileId = :profileId")
    suspend fun lessons(profileId: Long): List<LessonProgressEntity>

    @Query("SELECT * FROM video_progress WHERE profileId = :profileId")
    suspend fun videos(profileId: Long): List<VideoProgressEntity>

    @Query("SELECT * FROM habit_checks WHERE profileId = :profileId AND isSynced = 0")
    suspend fun unsentHabits(profileId: Long): List<HabitCheckEntity>

    @Upsert
    suspend fun upsertLesson(progress: LessonProgressEntity)

    @Upsert
    suspend fun upsertVideo(progress: VideoProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabit(check: HabitCheckEntity)

    @Query(
        "UPDATE lesson_progress SET syncedRevision = :revision WHERE profileId = :profileId AND topicKey = :key",
    )
    suspend fun markLessonSent(profileId: Long, key: String, revision: Long)

    @Query("UPDATE video_progress SET syncedRevision = :revision WHERE profileId = :profileId AND videoKey = :key")
    suspend fun markVideoSent(profileId: Long, key: String, revision: Long)

    @Query(
        "UPDATE habit_checks SET isSynced = 1 " +
            "WHERE profileId = :profileId AND habitKey = :key AND epochDay = :epochDay",
    )
    suspend fun markHabitSent(profileId: Long, key: String, epochDay: Long)

    @Transaction
    suspend fun transaction(block: suspend () -> Unit) = block()

    /**
     * Setelah akunnya dihapus, profil menjadi milik TV ini lagi dan bisa disalin ke akun lain. remoteId
     * dipertahankan, supaya penghapusan akun yang terputus tidak menghasilkan profil ganda.
     */
    @Transaction
    suspend fun releaseAccount(accountUid: String) {
        clearLessonMarks(accountUid)
        clearVideoMarks(accountUid)
        clearHabitMarks(accountUid)
        clearAccount(accountUid)
        clearDeleted(accountUid)
    }

    @Query(
        "UPDATE lesson_progress SET syncedRevision = -1 " +
            "WHERE profileId IN (SELECT id FROM child_profiles WHERE accountUid = :accountUid)",
    )
    suspend fun clearLessonMarks(accountUid: String)

    @Query(
        "UPDATE video_progress SET syncedRevision = -1 " +
            "WHERE profileId IN (SELECT id FROM child_profiles WHERE accountUid = :accountUid)",
    )
    suspend fun clearVideoMarks(accountUid: String)

    @Query(
        "UPDATE habit_checks SET isSynced = 0 " +
            "WHERE profileId IN (SELECT id FROM child_profiles WHERE accountUid = :accountUid)",
    )
    suspend fun clearHabitMarks(accountUid: String)

    @Query(
        "UPDATE child_profiles SET accountUid = '', pulledUntil = 0 WHERE accountUid = :accountUid",
    )
    suspend fun clearAccount(accountUid: String)

    @Query("DELETE FROM deleted_children WHERE accountUid = :accountUid")
    suspend fun clearDeleted(accountUid: String)
}
