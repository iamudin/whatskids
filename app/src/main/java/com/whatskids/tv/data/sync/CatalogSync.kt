package com.whatskids.tv.data.sync

import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.data.local.CloudVideoDao
import com.whatskids.tv.data.local.CloudVideoEntity
import com.whatskids.tv.data.remote.CatalogCloud
import com.whatskids.tv.data.remote.CloudFiles
import com.whatskids.tv.data.remote.CloudVideo
import java.io.File
import kotlinx.coroutines.CancellationException

/** Ruang yang selalu disisakan di TV ketika mengunduh video. */
private const val MIN_FREE_BYTES = 500L * 1024 * 1024

/**
 * Menyalin katalog cloud ke TV. Video hanya diunduh bila hak pakainya mengizinkan (isOffline) dan
 * orang tua mengaktifkannya; selain itu video diputar langsung lewat internet.
 */
class CatalogSync(
    private val dao: CloudVideoDao,
    private val cloud: CatalogCloud,
    private val files: CloudFiles,
    private val folder: File,
    private val logger: Logger,
    private val mayDownloadVideos: suspend () -> Boolean,
) {

    suspend fun sync() {
        val published = cloud.publishedVideos()
        folder.mkdirs()
        // Daftar disimpan dulu supaya langsung tampil, lalu dilengkapi dengan berkas yang diunduh.
        dao.replaceAll(published.map { it.toEntity(existing(it, IMAGE), existing(it, VIDEO)) })
        removeUnused(published)

        val downloads = mayDownloadVideos()
        published.forEach { video ->
            val image = fetch(video, video.thumbnailPath, IMAGE)
            val movie = if (downloads && video.isOfflineAllowed) fetch(video, video.mediaPath, VIDEO) else null
            dao.upsert(listOf(video.toEntity(image, movie)))
            if (movie == null) file(video, VIDEO).delete()
        }
    }

    /** Gagal mengunduh satu berkas tidak menggagalkan yang lain; dicoba lagi pada sinkronisasi berikutnya. */
    private suspend fun fetch(video: CloudVideo, path: String, extension: String): File? {
        existing(video, extension)?.let { return it }
        if (folder.usableSpace < MIN_FREE_BYTES) return null
        val partial = File(folder, "${video.id}.part")
        return try {
            files.download(path, partial)
            file(video, extension).takeIf { partial.renameTo(it) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal mengunduh $path", cause)
            null
        } finally {
            partial.delete()
        }
    }

    private fun removeUnused(published: List<CloudVideo>) {
        val used = published.flatMap { listOf(file(it, IMAGE).name, file(it, VIDEO).name) }.toSet()
        folder.listFiles().orEmpty().filter { it.name !in used }.forEach { it.delete() }
    }

    /** Waktu perubahan ikut menjadi nama, sehingga konten yang diperbarui diunduh ulang. */
    private fun file(video: CloudVideo, extension: String) =
        File(folder, "${video.id}-${video.updatedAt}.$extension")

    private fun existing(video: CloudVideo, extension: String): File? = file(video, extension).takeIf { it.exists() }

    private fun CloudVideo.toEntity(image: File?, movie: File?) = CloudVideoEntity(
        id = id,
        title = title,
        ageMin = ageMin,
        ageMax = ageMax,
        languageKey = languageKey,
        mediaPath = mediaPath,
        sortOrder = sortOrder,
        updatedAt = updatedAt,
        thumbnailFile = image?.path,
        videoFile = movie?.path,
    )

    private companion object {
        const val IMAGE = "img"
        const val VIDEO = "mp4"
    }
}
