package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.ProfileDao
import com.whatskids.tv.data.local.toDomain
import com.whatskids.tv.data.local.toEntity
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Profil anak tersimpan di TV ini, dan hanya disalin ke cloud bila orang tua masuk akun. */
class RoomProfileRepository(
    private val dao: ProfileDao,
    private val now: () -> Long = System::currentTimeMillis,
) : ProfileRepository {

    override fun observeProfiles(): Flow<List<ChildProfile>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeProfile(id: Long): Flow<ChildProfile?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun addProfile(profile: NewChildProfile): Long = dao.insert(profile.toEntity(now()))

    override suspend fun updateProfile(profile: ChildProfile) = dao.update(
        id = profile.id,
        nickname = profile.nickname,
        avatarKey = profile.avatar.key,
        ageGroupKey = profile.ageGroup.key,
        languageKey = profile.language.key,
        updatedAt = now(),
    )

    override suspend fun deleteProfile(id: Long) = dao.delete(id)
}
