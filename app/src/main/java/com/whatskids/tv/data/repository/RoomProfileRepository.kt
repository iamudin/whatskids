package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.ProfileDao
import com.whatskids.tv.data.local.toDomain
import com.whatskids.tv.data.local.toEntity
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Profil anak hanya tersimpan di TV ini. Sinkronisasi ke akun orang tua menyusul di Phase 7. */
class RoomProfileRepository(private val dao: ProfileDao) : ProfileRepository {

    override fun observeProfiles(): Flow<List<ChildProfile>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeProfile(id: Long): Flow<ChildProfile?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun addProfile(profile: NewChildProfile): Long = dao.insert(profile.toEntity())
}
