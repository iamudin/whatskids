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
import com.whatskids.tv.data.local.content.gameContent
import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalLessonRepository
import com.whatskids.tv.data.repository.LocalMoveRepository
import com.whatskids.tv.data.repository.LocalStoryRepository
import com.whatskids.tv.data.repository.LocalVideoRepository
import com.whatskids.tv.data.repository.RoomArtworkRepository
import com.whatskids.tv.data.repository.RoomHabitRepository
import com.whatskids.tv.data.repository.RoomProfileRepository
import com.whatskids.tv.data.repository.RoomProgressRepository
import com.whatskids.tv.data.repository.RoomVideoHistoryRepository
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.repository.ArtworkRepository
import com.whatskids.tv.domain.repository.CatalogRepository
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.LessonRepository
import com.whatskids.tv.domain.repository.MoveRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.ProgressRepository
import com.whatskids.tv.domain.repository.StoryRepository
import com.whatskids.tv.domain.repository.VideoHistoryRepository
import com.whatskids.tv.domain.repository.VideoRepository
import com.whatskids.tv.domain.usecase.GameBuilder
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
    val narrator: Narrator
    val soundEffects: SoundEffects

    /** Untuk pekerjaan pendek yang harus selesai walaupun layarnya sudah ditutup. */
    val appScope: CoroutineScope

    suspend fun createGameBuilder(): GameBuilder

    fun createVideoPlayer(): VideoPlayer
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    internal val database: WhatsKidsDatabase by lazy { WhatsKidsDatabase.create(context) }

    override val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override val logger: Logger = AndroidLogger(isDebug = BuildConfig.DEBUG)

    override val catalogRepository: CatalogRepository by lazy { LocalCatalogRepository() }

    override val lessonRepository: LessonRepository by lazy { LocalLessonRepository() }

    override val storyRepository: StoryRepository by lazy { LocalStoryRepository() }

    override val artworkRepository: ArtworkRepository by lazy { RoomArtworkRepository(database.artworkDao()) }

    override val videoRepository: VideoRepository by lazy { LocalVideoRepository() }

    override val videoHistoryRepository: VideoHistoryRepository by lazy {
        RoomVideoHistoryRepository(database.videoProgressDao())
    }

    override val moveRepository: MoveRepository by lazy { LocalMoveRepository() }

    override val habitRepository: HabitRepository by lazy { RoomHabitRepository(database.habitCheckDao()) }

    override val profileRepository: ProfileRepository by lazy { RoomProfileRepository(database.profileDao()) }

    override val progressRepository: ProgressRepository by lazy {
        RoomProgressRepository(database.lessonProgressDao())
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
