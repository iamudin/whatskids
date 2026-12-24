package com.whatskids.tv.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile

/**
 * [remoteId], [accountUid], dan [pulledUntil] hanya dipakai sinkronisasi. [accountUid] kosong berarti
 * profil ini belum pernah disalin ke akun mana pun.
 */
@Entity(tableName = "child_profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val avatarKey: String,
    val ageGroupKey: String,
    val languageKey: String,
    @ColumnInfo(defaultValue = "") val remoteId: String = "",
    @ColumnInfo(defaultValue = "") val accountUid: String = "",
    @ColumnInfo(defaultValue = "0") val updatedAt: Long = 0,
    @ColumnInfo(defaultValue = "0") val pulledUntil: Long = 0,
)

/** Nilai yang tidak dikenali diganti nilai aman, supaya profil anak tidak pernah gagal dibuka. */
fun ProfileEntity.toDomain() = ChildProfile(
    id = id,
    nickname = nickname,
    avatar = Avatar.entries.find { it.key == avatarKey } ?: Avatar.CAT,
    ageGroup = AgeGroup.entries.find { it.key == ageGroupKey } ?: AgeGroup.TWO_TO_THREE,
    language = LearningLanguage.entries.find { it.key == languageKey } ?: LearningLanguage.INDONESIAN,
)

fun NewChildProfile.toEntity(updatedAt: Long) = ProfileEntity(
    nickname = nickname,
    avatarKey = avatar.key,
    ageGroupKey = ageGroup.key,
    languageKey = language.key,
    updatedAt = updatedAt,
)
