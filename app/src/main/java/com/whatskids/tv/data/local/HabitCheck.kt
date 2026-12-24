package com.whatskids.tv.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "habit_checks",
    primaryKeys = ["profileId", "habitKey", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class HabitCheckEntity(
    val profileId: Long,
    val habitKey: String,
    val epochDay: Long,
    @ColumnInfo(defaultValue = "0") val isSynced: Boolean = false,
)

@Dao
interface HabitCheckDao {

    @Query("SELECT * FROM habit_checks WHERE profileId = :profileId ORDER BY epochDay DESC, habitKey")
    fun observeByProfile(profileId: Long): Flow<List<HabitCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(check: HabitCheckEntity)
}
