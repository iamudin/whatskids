package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.NewChildProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfiles(): Flow<List<ChildProfile>>
    fun observeProfile(id: Long): Flow<ChildProfile?>

    /** Mengembalikan id profil baru. */
    suspend fun addProfile(profile: NewChildProfile): Long

    suspend fun updateProfile(profile: ChildProfile)

    /** Ikut menghapus kemajuan, riwayat, dan karya anak itu. */
    suspend fun deleteProfile(id: Long)
}
