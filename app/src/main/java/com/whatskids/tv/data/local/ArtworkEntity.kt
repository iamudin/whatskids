package com.whatskids.tv.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Ikut terhapus ketika profil anaknya dihapus. */
@Entity(
    tableName = "artworks",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("profileId")],
)
data class ArtworkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val profileId: Long,
    val templateKey: String,
    val cells: String,
    val updatedAt: Long,
)
