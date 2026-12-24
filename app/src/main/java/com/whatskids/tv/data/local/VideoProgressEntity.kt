package com.whatskids.tv.data.local

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "video_progress",
    primaryKeys = ["profileId", "videoKey"],
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class VideoProgressEntity(
    val profileId: Long,
    val videoKey: String,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val isFavorite: Boolean = false,
    val completions: Int = 0,
    val updatedAt: Long = 0,
)
