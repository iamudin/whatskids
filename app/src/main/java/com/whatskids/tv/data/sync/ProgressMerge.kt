package com.whatskids.tv.data.sync

import com.whatskids.tv.data.local.LessonProgressEntity
import com.whatskids.tv.data.local.VideoProgressEntity
import com.whatskids.tv.data.remote.CloudProgress
import com.whatskids.tv.data.remote.ProgressKind

/**
 * Aturan bila satu kegiatan berubah di dua TV:
 * - posisi terakhir mengikuti yang paling baru dimainkan;
 * - kartu yang sudah dilihat dan bintang memakai angka terbesar, jadi tidak pernah berkurang;
 * - tanda suka mengikuti TV ini bila perubahannya belum terkirim, selain itu mengikuti cloud.
 */
internal fun merge(local: CloudProgress, remote: CloudProgress, isLocalUnsent: Boolean): CloudProgress {
    val newest = if (local.updatedAt > remote.updatedAt) local else remote
    return newest.copy(
        seenCount = maxOf(local.seenCount, remote.seenCount),
        completions = maxOf(local.completions, remote.completions),
        isFavorite = if (isLocalUnsent) local.isFavorite else remote.isFavorite,
    )
}

internal fun LessonProgressEntity.toCloud() = CloudProgress(
    kind = ProgressKind.LESSON,
    itemKey = topicKey,
    lastIndex = lastIndex,
    seenCount = seenCount,
    completions = completions,
    updatedAt = updatedAt,
)

internal fun VideoProgressEntity.toCloud() = CloudProgress(
    kind = ProgressKind.VIDEO,
    itemKey = videoKey,
    positionMs = positionMs,
    durationMs = durationMs,
    isFavorite = isFavorite,
    completions = completions,
    updatedAt = updatedAt,
)

internal fun CloudProgress.toLesson(profileId: Long, revision: Long, syncedRevision: Long) = LessonProgressEntity(
    profileId = profileId,
    topicKey = itemKey,
    lastIndex = lastIndex,
    seenCount = seenCount,
    completions = completions,
    updatedAt = updatedAt,
    revision = revision,
    syncedRevision = syncedRevision,
)

internal fun CloudProgress.toVideo(profileId: Long, revision: Long, syncedRevision: Long) = VideoProgressEntity(
    profileId = profileId,
    videoKey = itemKey,
    positionMs = positionMs,
    durationMs = durationMs,
    isFavorite = isFavorite,
    completions = completions,
    updatedAt = updatedAt,
    revision = revision,
    syncedRevision = syncedRevision,
)
