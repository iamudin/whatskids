package com.whatskids.tv.di

import android.content.Context
import com.whatskids.tv.BuildConfig
import com.whatskids.tv.core.common.AndroidLogger
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.core.database.WhatsKidsDatabase
import com.whatskids.tv.core.media.ClipPlayer
import com.whatskids.tv.core.media.ClipSoundEffects
import com.whatskids.tv.core.media.ExoVideoPlayer
import com.whatskids.tv.core.media.Narrator
import com.whatskids.tv.core.media.SoundEffects
import com.whatskids.tv.core.media.TvNarrator
import com.whatskids.tv.core.media.VideoPlayer
import com.whatskids.tv.core.network.observeOnline
import com.whatskids.tv.data.local.content.gameContent
import com.whatskids.tv.data.remote.FirebaseAccountRepository
import com.whatskids.tv.data.remote.FirebaseServices
import com.whatskids.tv.data.remote.FirestoreCatalogCloud
import com.whatskids.tv.data.remote.FirestoreFamilyCloud
import com.whatskids.tv.data.remote.StorageCloudFiles
import com.whatskids.tv.data.repository.CombinedCatalogRepository
import com.whatskids.tv.data.repository.CombinedVideoRepository
import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.data.repository.LocalMoveRepository
import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.data.repository.LocalVideoRepository
import com.whatskids.tv.data.repository.PreferencesAppSettings
import com.whatskids.tv.data.repository.RoomArtworkRepository
import com.whatskids.tv.data.repository.RoomChildSettingsRepository
import com.whatskids.tv.data.repository.RoomHabitRepository
import com.whatskids.tv.data.repository.RoomProfileRepository
import com.whatskids.tv.data.repository.RoomProgressRepository
import com.whatskids.tv.data.repository.RoomUsageRepository
import com.whatskids.tv.data.repository.RoomVideoHistoryRepository
import com.whatskids.tv.data.repository.UnavailableAccountRepository
import com.whatskids.tv.data.security.PinHasher
import com.whatskids.tv.data.security.PreferencesLockStore
import com.whatskids.tv.data.security.SecureParentLock
import com.whatskids.tv.data.security.sealWithKeystore
import com.whatskids.tv.data.sync.CatalogSync
import com.whatskids.tv.data.sync.FamilySync
import com.whatskids.tv.data.sync.SyncCoordinator
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.repository.AccountRepository
import com.whatskids.tv.domain.repository.AppSettings
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.MoveRepository
import com.whatskids.tv.domain.repository.ParentLock
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.StoryRepository
import com.whatskids.tv.domain.repository.UsageRepository
import com.whatskids.tv.domain.repository.VideoHistoryRepository
import com.whatskids.tv.domain.repository.VideoRepository
import com.whatskids.tv.domain.usecase.GameBuilder
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Satu-satunya tempat dependency aplikasi dirakit. Kelas lain menerimanya lewat constructor. */
interface AppContainer {
    val logger: Logger
    val catalogRepository: CatalogRepository
    val lessonRepository: LessonRepository
    val storyRepository: StoryRepository
    val artworkRepository: ArtworkRepository
    val videoRepository: VideoRepository
    val videoHistoryRepository: VideoHistoryRepository
    val moveRepository: MoveRepository
    val habitRepository: HabitRepository
    val profileRepository: ProfileRepository
    val progressRepository: ProgressRepository
    val accountRepository: AccountRepository
    val childSettingsRepository: ChildSettingsRepository
    val usageRepository: UsageRepository
    val parentLock: ParentLock
    val appSettings: AppSettings
    val narrator: Narrator
    val soundEffects: SoundEffects

    /** Null bila aplikasi dibangun tanpa konfigurasi Firebase. */
    val sync: SyncCoordinator?

    /** Untuk pekerjaan pendek yang harus selesai walaupun layarnya sudah ditutup. */
    val appScope: CoroutineScope

    suspend fun createGameBuilder(): GameBuilder

    fun createVideoPlayer(): VideoPlayer
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    internal val database: WhatsKidsDatabase by lazy { WhatsKidsDatabase.create(context) }

    override val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val logger: Logger = AndroidLogger(isDebug = BuildConfig.DEBUG)

    override val catalogRepository: CatalogRepository by lazy {
        CombinedCatalogRepository(LocalCatalogRepository(), database.cloudVideoDao())
    }

    override val lessonRepository: LessonRepository by lazy { LocalLessonRepository() }

    override val storyRepository: StoryRepository by lazy { LocalStoryRepository() }

    override val artworkRepository: ArtworkRepository by lazy { RoomArtworkRepository(database.artworkDao()) }

    override val videoRepository: VideoRepository by lazy {
        val builtIn = LocalVideoRepository()
        firebase?.let { CombinedVideoRepository(builtIn, database.cloudVideoDao(), StorageCloudFiles(it.storage)) } ?: builtIn
    }

    override val videoHistoryRepository: VideoHistoryRepository by lazy {
        RoomVideoHistoryRepository(database.videoProgressDao())
    }

    override val moveRepository: MoveRepository by lazy { LocalMoveRepository() }

    override val habitRepository: HabitRepository by lazy { RoomHabitRepository(database.habitCheckDao()) }

    override val profileRepository: ProfileRepository by lazy { RoomProfileRepository(database.profileDao()) }

    override val progressRepository: ProgressRepository by lazy {
        RoomProgressRepository(database.lessonProgressDao())
    }

    override val childSettingsRepository: ChildSettingsRepository by lazy {
        RoomChildSettingsRepository(database.parentalControlsDao())
    }

    override val usageRepository: UsageRepository by lazy { RoomUsageRepository(database.parentalControlsDao()) }

    override val parentLock: ParentLock by lazy {
        SecureParentLock(PreferencesLockStore(context), PinHasher(::sealWithKeystore))
    }

    override val appSettings: AppSettings by lazy { PreferencesAppSettings(context) }

    private val firebase: FirebaseServices? by lazy { FirebaseServices.createOrNull(context) }

    private val familySync: FamilySync? by lazy {
        firebase?.let { FamilySync(database.syncDao(), FirestoreFamilyCloud(it.firestore)) }
    }

    override val accountRepository: AccountRepository by lazy {
        firebase?.let {
            FirebaseAccountRepository(
                auth = it.auth,
                logger = logger,
                eraseData = checkNotNull(familySync)::eraseAccount,
            )
        } ?: UnavailableAccountRepository()
    }

    override val sync: SyncCoordinator? by lazy {
        firebase?.let {
            SyncCoordinator(
                account = accountRepository,
                isOnline = observeOnline(context),
                family = checkNotNull(familySync),
                catalog = CatalogSync(
                    dao = database.cloudVideoDao(),
                    cloud = FirestoreCatalogCloud(it.firestore),
                    files = StorageCloudFiles(it.storage),
                    folder = File(context.filesDir, "cloud"),
                    logger = logger,
                    mayDownloadVideos = { appSettings.mayDownloadVideos.value },
                ),
                logger = logger,
            ).also { coordinator -> coordinator.start(appScope) }
        }
    }

    // Narasi dan efek memakai pemutar terpisah supaya bisa terdengar bersamaan.
    override val narrator: Narrator by lazy {
        TvNarrator(context, ClipPlayer(context, logger), appScope, logger)
    }

    override val soundEffects: SoundEffects by lazy {
        ClipSoundEffects(ClipPlayer(context, logger), appScope)
    }

    override suspend fun createGameBuilder(): GameBuilder {
        val sounds = checkNotNull(lessonRepository.getLesson(CatalogId.SOUNDS)) { "Materi suara hewan hilang" }
        return GameBuilder(gameContent, sounds)
    }

    override fun createVideoPlayer(): VideoPlayer = ExoVideoPlayer(context, logger)
}
