package com.whatskids.tv.data.local

import androidx.room.Entity
import androidx.room.ForeignKey

/** Ikut terhapus ketika profil anaknya dihapus. */
@Entity(
    tableName = "lesson_progress",
    primaryKeys = ["profileId", "topicKey"],
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class LessonProgressEntity(
    val profileId: Long,
    val topicKey: String,
    val lastIndex: Int = 0,
    val seenCount: Int = 0,
    val completions: Int = 0,
    val updatedAt: Long = 0,
)
