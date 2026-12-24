package com.whatskids.tv.data

import com.whatskids.tv.data.local.CloudVideoDao
import com.whatskids.tv.data.local.CloudVideoEntity
import com.whatskids.tv.data.remote.CatalogCloud
import com.whatskids.tv.data.remote.CloudFiles
import com.whatskids.tv.data.remote.CloudVideo
import com.whatskids.tv.data.repository.CombinedCatalogRepository
import com.whatskids.tv.data.repository.CombinedVideoRepository
import com.whatskids.tv.data.repository.LocalCatalogRepository
import com.whatskids.tv.data.repository.LocalVideoRepository
import com.whatskids.tv.data.sync.CatalogSync
import com.whatskids.tv.domain.model.AgeGroup
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.RowKind
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.testing.RecordingLogger
import com.whatskids.tv.testing.catalogSources
import com.whatskids.tv.testing.childProfile
import java.io.File
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CatalogSyncTest {

    @get:Rule
    val temporary = TemporaryFolder()

    private val dao = FakeCloudVideoDao()
    private val files = FakeCloudFiles()
    private var published = listOf(video("kereta"))
    private var mayDownload = false

    @Test
    fun picturesAreCopiedButVideosAreStreamedByDefault() = runTest {
        sync()

        val saved = dao.all().single()
        assertTrue(File(checkNotNull(saved.thumbnailFile)).exists())
        assertNull(saved.videoFile)
        assertEquals("https://contoh/contents/kereta/video.mp4", playableUri("kereta"))
    }

    @Test
    fun videosAreDownloadedOnlyWithPermissionAndRights() = runTest {
        published = listOf(video("kereta"), video("tanpa-hak", isOfflineAllowed = false))
        mayDownload = true
        sync()

        assertTrue(checkNotNull(playableUri("kereta")).startsWith("file:"))
        assertNull(checkNotNull(dao.find("tanpa-hak")).videoFile)
    }

    @Test
    fun turningDownloadsOffRemovesTheFiles() = runTest {
        mayDownload = true
        sync()
        mayDownload = false
        sync()

        assertNull(dao.all().single().videoFile)
        assertTrue(folder().listFiles().orEmpty().none { it.extension == "mp4" })
    }

    @Test
    fun unpublishedVideosDisappearWithTheirFiles() = runTest {
        sync()
        published = emptyList()
        sync()

        assertTrue(dao.all().isEmpty())
        assertTrue(folder().listFiles().orEmpty().isEmpty())
    }

    @Test
    fun unchangedFilesAreNotDownloadedAgain() = runTest {
        sync()
        sync()
        assertEquals(1, files.downloads.size)

        published = listOf(video("kereta", updatedAt = 2))
        sync()
        assertEquals(2, files.downloads.size)
    }

    @Test
    fun failedDownloadStillListsTheVideo() = runTest {
        files.isBroken = true
        sync()

        assertNull(dao.all().single().thumbnailFile)
        assertTrue(folder().listFiles().orEmpty().isEmpty())
    }

    @Test
    fun cloudVideosFollowAgeAndLanguage() = runTest {
        published = listOf(
            video("cocok"),
            video("semua", languageKey = "all"),
            video("inggris", languageKey = "en"),
            video("besar", ageMin = 4),
        )
        sync()

        assertEquals(listOf("cocok", "semua"), picked(AgeGroup.TWO_TO_THREE, LearningLanguage.INDONESIAN))
        assertEquals(listOf("semua", "inggris"), picked(AgeGroup.TWO_TO_THREE, LearningLanguage.ENGLISH))
        assertEquals(listOf("cocok", "semua", "besar"), picked(AgeGroup.FOUR_TO_FIVE, LearningLanguage.INDONESIAN))
    }

    private suspend fun picked(age: AgeGroup, language: LearningLanguage): List<String?> {
        val catalog = CombinedCatalogRepository(LocalCatalogRepository(), dao)
        val profile = childProfile(1).copy(ageGroup = age, language = language)
        return ObserveCatalogRowsUseCase(catalogSources(catalog)).section(CatalogId.CINEMA, profile).first()
            .single { it.kind == RowKind.PICKED_VIDEO }.cards.map { it.item.id.cloudContentId }
    }

    private suspend fun playableUri(id: String): String? =
        CombinedVideoRepository(LocalVideoRepository(), dao, files).getVideo(CatalogId.cloudVideo(id))?.uri

    private fun folder() = File(temporary.root, "cloud")

    private suspend fun sync() = CatalogSync(
        dao = dao,
        cloud = object : CatalogCloud {
            override suspend fun publishedVideos() = published
        },
        files = files,
        folder = folder(),
        logger = RecordingLogger(),
        mayDownloadVideos = { mayDownload },
    ).sync()

    private fun video(
        id: String,
        ageMin: Int = 2,
        languageKey: String = "id",
        isOfflineAllowed: Boolean = true,
        updatedAt: Long = 1,
    ) = CloudVideo(
        id = id,
        title = "Judul $id",
        ageMin = ageMin,
        ageMax = 5,
        languageKey = languageKey,
        thumbnailPath = "contents/$id/gambar.jpg",
        mediaPath = "contents/$id/video.mp4",
        isOfflineAllowed = isOfflineAllowed,
        sortOrder = 0,
        updatedAt = updatedAt,
    )
}

private class FakeCloudFiles : CloudFiles {
    val downloads = mutableListOf<String>()
    var isBroken = false

    override suspend fun streamUrl(path: String) = "https://contoh/$path"

    override suspend fun download(path: String, target: File) {
        target.writeText("setengah")
        if (isBroken) throw IOException("putus")
        target.writeText(path)
        downloads += path
    }
}

private class FakeCloudVideoDao : CloudVideoDao {
    private val videos = MutableStateFlow<List<CloudVideoEntity>>(emptyList())

    override fun observeAll(): Flow<List<CloudVideoEntity>> = videos
    override suspend fun all() = videos.value
    override suspend fun find(id: String) = videos.value.find { it.id == id }

    override suspend fun upsert(videos: List<CloudVideoEntity>) {
        val changed = videos.associateBy { it.id }
        val kept = this.videos.value.map { changed[it.id] ?: it }
        this.videos.value = kept + videos.filter { new -> kept.none { it.id == new.id } }
    }

    override suspend fun deleteExcept(ids: List<String>) {
        videos.value = videos.value.filter { it.id in ids }
    }
}
