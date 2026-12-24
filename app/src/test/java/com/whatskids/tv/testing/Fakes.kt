package com.whatskids.tv.testing

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun childProfile(id: Long, ageGroup: AgeGroup = AgeGroup.TWO_TO_THREE) = ChildProfile(
    id = id,
    nickname = "Budi",
    avatar = Avatar.PANDA,
    ageGroup = ageGroup,
    language = LearningLanguage.INDONESIAN,
)

class FakeProfileRepository(initial: List<ChildProfile> = emptyList()) : ProfileRepository {

    private val profiles = MutableStateFlow(initial)
    var failReads = false
    var failWrites = false
    val saved: List<ChildProfile> get() = profiles.value

    override fun observeProfiles(): Flow<List<ChildProfile>> =
        if (failReads) flow { throw IOException("rusak") } else profiles

    override fun observeProfile(id: Long): Flow<ChildProfile?> =
        observeProfiles().map { list -> list.find { it.id == id } }

    override suspend fun addProfile(profile: NewChildProfile): Long {
        if (failWrites) throw IOException("penuh")
        val id = (profiles.value.maxOfOrNull { it.id } ?: 0) + 1
        val child = ChildProfile(id, profile.nickname, profile.avatar, profile.ageGroup, profile.language)
        profiles.update { it + child }
        return id
    }
}

class FakeCatalogRepository(private val source: Flow<List<CatalogItem>>) : CatalogRepository {

    override fun observeItems(): Flow<List<CatalogItem>> = source

    override fun observeItem(id: CatalogId): Flow<CatalogItem?> =
        source.map { list -> list.find { it.id == id } }
}

class RecordingLogger : Logger {
    val errors = mutableListOf<Throwable?>()

    override fun debug(message: String) = Unit

    override fun error(message: String, cause: Throwable?) {
        errors += cause
    }
}
