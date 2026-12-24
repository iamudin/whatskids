package com.whatskids.tv.testing

import android.view.SurfaceView
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.PlaybackState
import com.whatskids.tv.core.media.SoundEffect
import com.whatskids.tv.core.media.SoundEffects
import com.whatskids.tv.core.media.SpeechLine
import com.whatskids.tv.core.media.VideoPlayer
import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.Artwork
import com.whatskids.tv.domain.model.Avatar
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.model.HabitCheck
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.LessonProgress
import com.whatskids.tv.domain.model.NEW_ARTWORK_ID
import com.whatskids.tv.domain.model.NewChildProfile
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.model.Video
import com.whatskids.tv.domain.model.VideoProgress
import com.whatskids.tv.domain.repository.AccountRepository
import com.whatskids.tv.domain.repository.AppSettings
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.UsageRepository
import com.whatskids.tv.domain.repository.VideoHistoryRepository
import com.whatskids.tv.domain.usecase.CatalogSources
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

    override suspend fun updateProfile(profile: ChildProfile) = profiles.update { list ->
        list.map { if (it.id == profile.id) profile else it }
    }

    override suspend fun deleteProfile(id: Long) = profiles.update { list -> list.filter { it.id != id } }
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

class FakeVideoHistoryRepository(initial: List<VideoProgress> = emptyList()) : VideoHistoryRepository {

    private val history = MutableStateFlow(initial)
    val saved: List<VideoProgress> get() = history.value

    override fun observeHistory(profileId: Long): Flow<List<VideoProgress>> = history

    override suspend fun savePosition(profileId: Long, video: CatalogId, positionMs: Long, durationMs: Long) =
        change(video) { it.copy(positionMs = positionMs, durationMs = durationMs) }

    override suspend fun recordFinished(profileId: Long, video: CatalogId) =
        change(video) { it.copy(positionMs = 0, completions = it.completions + 1) }

    override suspend fun setFavorite(profileId: Long, video: CatalogId, isFavorite: Boolean) =
        change(video) { it.copy(isFavorite = isFavorite) }

    private fun change(video: CatalogId, edit: (VideoProgress) -> VideoProgress) = history.update { list ->
        val old = list.find { it.video == video } ?: VideoProgress(video, 0, 0, isFavorite = false, completions = 0)
        listOf(edit(old)) + (list - old)
    }
}

class FakeHabitRepository(initial: List<HabitCheck> = emptyList()) : HabitRepository {

    private val checks = MutableStateFlow(initial)
    val saved: List<HabitCheck> get() = checks.value

    override fun observeChecks(profileId: Long): Flow<List<HabitCheck>> = checks

    override suspend fun check(profileId: Long, habit: CatalogId) =
        checks.update { (it + HabitCheck(habit, today())).distinct() }

    override fun today(): Long = TODAY

    companion object {
        const val TODAY = 20_000L
    }
}

class FakeChildSettingsRepository(initial: ChildSettings = ChildSettings()) : ChildSettingsRepository {

    private val settings = MutableStateFlow(initial)
    val saved: ChildSettings get() = settings.value

    override fun observeSettings(profileId: Long): Flow<ChildSettings> = settings
    override suspend fun setDailyLimit(profileId: Long, minutes: Int?) =
        settings.update { it.copy(dailyLimitMinutes = minutes) }

    override suspend fun setHiddenSections(profileId: Long, sections: Set<CatalogId>) =
        settings.update { it.copy(hiddenSections = sections) }
}

class FakeUsageRepository(initial: List<DailyUsage> = emptyList()) : UsageRepository {

    private val days = MutableStateFlow(initial)
    var today = FakeHabitRepository.TODAY
    val saved: List<DailyUsage> get() = days.value

    override fun observeUsage(profileId: Long): Flow<List<DailyUsage>> = days
    override suspend fun addSeconds(profileId: Long, seconds: Int) = change { it.copy(seconds = it.seconds + seconds) }
    override suspend fun addBonus(profileId: Long, seconds: Int) =
        change { it.copy(bonusSeconds = it.bonusSeconds + seconds) }

    override fun today(): Long = today

    private fun change(edit: (DailyUsage) -> DailyUsage) = days.update { list ->
        val old = list.find { it.epochDay == today } ?: DailyUsage(today, 0)
        listOf(edit(old)) + (list - old)
    }
}

class FakeAppSettings : AppSettings {
    override val interfaceLanguage = MutableStateFlow(LearningLanguage.INDONESIAN)
    override val mayDownloadVideos = MutableStateFlow(false)
    override fun setInterfaceLanguage(language: LearningLanguage) {
        interfaceLanguage.value = language
    }

    override fun setMayDownloadVideos(isAllowed: Boolean) {
        mayDownloadVideos.value = isAllowed
    }
}

/** Menerima [password] saja. */
class FakeAccountRepository(private val password: String = "benar") : AccountRepository {
    override val isAvailable = true
    override val account = MutableStateFlow<ParentAccount?>(null)

    override suspend fun register(email: String, password: String) = signIn(email, password)
    override suspend fun signIn(email: String, password: String) =
        confirmPassword(password).also { if (it == AccountResult.Success) account.value = ParentAccount("1", email) }

    override suspend fun sendPasswordReset(email: String) = AccountResult.Success
    override suspend fun confirmPassword(password: String) =
        if (password == this.password) AccountResult.Success else AccountResult.Failed(AccountProblem.WRONG_CREDENTIALS)

    override fun signOut() {
        account.value = null
    }

    override suspend fun deleteAccount(password: String) =
        confirmPassword(password).also { if (it == AccountResult.Success) account.value = null }
}

class FakeVideoPlayer : VideoPlayer {
    override val state = MutableStateFlow(PlaybackState())
    var startPositionMs = -1L
    var subtitleLanguage: LearningLanguage? = null
    var isReleased = false

    override fun load(video: Video, startPositionMs: Long) {
        this.startPositionMs = startPositionMs
        state.value = PlaybackState(isPlaying = true, positionMs = startPositionMs, durationMs = 30_000)
    }

    override fun play() = state.update { it.copy(isPlaying = true) }
    override fun pause() = state.update { it.copy(isPlaying = false) }
    override fun seekBy(offsetMs: Long) = state.update {
        it.copy(positionMs = (it.positionMs + offsetMs).coerceIn(0, it.durationMs))
    }

    override fun showSubtitles(language: LearningLanguage?) {
        subtitleLanguage = language
    }

    override fun attach(surface: SurfaceView) = Unit
    override fun detach(surface: SurfaceView) = Unit
    override fun release() {
        isReleased = true
    }
}

fun catalogSources(
    catalog: CatalogRepository = LocalCatalogRepository(),
    progress: List<LessonProgress> = emptyList(),
    videos: List<VideoProgress> = emptyList(),
    habits: List<HabitCheck> = emptyList(),
    settings: ChildSettings = ChildSettings(),
) = CatalogSources(
    catalog = catalog,
    lessons = LocalLessonRepository(),
    stories = LocalStoryRepository(),
    progress = FakeProgressRepository(progress),
    videos = FakeVideoHistoryRepository(videos),
    habits = FakeHabitRepository(habits),
    settings = FakeChildSettingsRepository(settings),
)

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
