package com.whatskids.tv.testing

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.core.media.SoundEffects
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.NEW_ARTWORK_ID
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun childProfile(
    id: Long,
    ageGroup: AgeGroup = AgeGroup.TWO_TO_THREE,
    language: LearningLanguage = LearningLanguage.INDONESIAN,
) = ChildProfile(
    id = id,
    nickname = "Budi",
    avatar = Avatar.PANDA,
    ageGroup = ageGroup,
    language = language,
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

/** Satu anak saja. Entri terbaru selalu berada di depan. */
class FakeProgressRepository(initial: List<LessonProgress> = emptyList()) : ProgressRepository {

    private val progress = MutableStateFlow(initial)
    var failWrites = false
    val saved: List<LessonProgress> get() = progress.value

    override fun observeProgress(profileId: Long): Flow<List<LessonProgress>> = progress

    override suspend fun recordSeen(profileId: Long, topic: CatalogId, index: Int) = change(topic) {
        it.copy(lastIndex = index, seenCount = maxOf(it.seenCount, index + 1))
    }

    override suspend fun recordCompleted(profileId: Long, topic: CatalogId) = change(topic) {
        it.copy(lastIndex = 0, completions = it.completions + 1)
    }

    private fun change(topic: CatalogId, edit: (LessonProgress) -> LessonProgress) {
        if (failWrites) throw IOException("penuh")
        progress.update { list ->
            val old = list.find { it.topic == topic } ?: LessonProgress(topic, 0, 0, 0)
            listOf(edit(old)) + (list - old)
        }
    }
}

class FakeArtworkRepository : ArtworkRepository {

    private val artworks = MutableStateFlow<List<Artwork>>(emptyList())
    var failWrites = false
    val saved: List<Artwork> get() = artworks.value

    override fun observeArtworks(profileId: Long): Flow<List<Artwork>> = artworks

    override suspend fun getArtwork(id: Long): Artwork? = saved.find { it.id == id }

    override suspend fun save(profileId: Long, artwork: Artwork): Long {
        if (failWrites) throw IOException("penuh")
        val id = if (artwork.id == NEW_ARTWORK_ID) saved.size + 1L else artwork.id
        artworks.update { list -> list.filter { it.id != id } + artwork.copy(id = id) }
        return id
    }

    override suspend fun delete(id: Long) = artworks.update { list -> list.filter { it.id != id } }
}

class RecordingNarrator : Narrator {
    private val _missingVoices = MutableStateFlow<Set<LearningLanguage>>(emptySet())
    override val missingVoices = _missingVoices.asStateFlow()

    var lastLines: List<SpeechLine> = emptyList()
    var isStopped = false

    override fun speak(lines: List<SpeechLine>) {
        lastLines = lines
        isStopped = false
    }

    override fun stop() {
        isStopped = true
    }

    fun reportMissing(language: LearningLanguage) = _missingVoices.update { it + language }
}

class RecordingEffects : SoundEffects {
    val played = mutableListOf<SoundEffect>()

    override fun play(effect: SoundEffect) {
        played += effect
    }
}

class RecordingLogger : Logger {
    val errors = mutableListOf<Throwable?>()

    override fun debug(message: String) = Unit

    override fun error(message: String, cause: Throwable?) {
        errors += cause
    }
}
