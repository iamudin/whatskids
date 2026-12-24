package com.whatskids.tv.data.repository

import com.whatskids.tv.data.local.CloudVideoDao
import com.whatskids.tv.data.remote.CloudFiles
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.Video
import com.whatskids.tv.domain.repository.VideoRepository
import java.io.File

/** Video cloud diputar dari berkas yang sudah diunduh, atau langsung dari internet bila belum ada. */
class CombinedVideoRepository(
    private val builtIn: VideoRepository,
    private val cloudVideos: CloudVideoDao,
    private val files: CloudFiles,
) : VideoRepository {

    override suspend fun getVideo(id: CatalogId): Video? {
        val cloudId = id.cloudContentId ?: return builtIn.getVideo(id)
        val video = cloudVideos.find(cloudId) ?: return null
        val downloaded = video.videoFile?.let(::File)?.takeIf { it.exists() }
        val uri = downloaded?.toURI()?.toString() ?: files.streamUrl(video.mediaPath)
        return Video(id = id, uri = uri, title = video.title)
    }
}
