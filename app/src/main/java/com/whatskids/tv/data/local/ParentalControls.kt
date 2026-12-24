package com.whatskids.tv.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** [dailyLimitMinutes] 0 berarti tanpa batas. [hiddenSections] berisi key bagian, dipisah koma. */
@Entity(
    tableName = "child_settings",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ChildSettingsEntity(
    @PrimaryKey val profileId: Long,
    val dailyLimitMinutes: Int = 0,
    val hiddenSections: String = "",
)

@Entity(
    tableName = "daily_usage",
    primaryKeys = ["profileId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DailyUsageEntity(
    val profileId: Long,
    val epochDay: Long,
    val seconds: Int = 0,
    val bonusSeconds: Int = 0,
)

@Dao
interface ParentalControlsDao {

    @Query("SELECT * FROM child_settings WHERE profileId = :profileId")
    fun observeSettings(profileId: Long): Flow<ChildSettingsEntity?>

    @Query("SELECT * FROM child_settings WHERE profileId = :profileId")
    suspend fun findSettings(profileId: Long): ChildSettingsEntity?

    @Upsert
    suspend fun upsertSettings(settings: ChildSettingsEntity)

    @Transaction
    suspend fun updateSettings(profileId: Long, change: (ChildSettingsEntity) -> ChildSettingsEntity) =
        upsertSettings(change(findSettings(profileId) ?: ChildSettingsEntity(profileId)))

    @Query("SELECT * FROM daily_usage WHERE profileId = :profileId ORDER BY epochDay DESC")
    fun observeUsage(profileId: Long): Flow<List<DailyUsageEntity>>

    @Query("SELECT * FROM daily_usage WHERE profileId = :profileId AND epochDay = :epochDay")
    suspend fun findUsage(profileId: Long, epochDay: Long): DailyUsageEntity?

    @Upsert
    suspend fun upsertUsage(usage: DailyUsageEntity)

    @Transaction
    suspend fun updateUsage(profileId: Long, epochDay: Long, change: (DailyUsageEntity) -> DailyUsageEntity) =
        upsertUsage(change(findUsage(profileId, epochDay) ?: DailyUsageEntity(profileId, epochDay)))
}
