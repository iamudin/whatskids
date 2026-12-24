package com.whatskids.tv.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await

private val safeId = Regex("[A-Za-z0-9_-]{1,64}")

/** contents/{contentId}. Dokumen yang tidak lengkap dilewati, bukan ditebak isinya. */
class FirestoreCatalogCloud(private val firestore: FirebaseFirestore) : CatalogCloud {

    // Kedua syarat wajib ada: Security Rules menolak query yang bisa mengembalikan draf.
    override suspend fun publishedVideos(): List<CloudVideo> = firestore.collection("contents")
        .whereEqualTo("isPublished", true)
        .whereEqualTo("contentType", "video")
        .get(Source.SERVER)
        .await()
        .documents
        .mapNotNull { it.toVideo() }

    private fun DocumentSnapshot.toVideo(): CloudVideo? {
        if (!safeId.matches(id)) return null
        return CloudVideo(
            id = id,
            title = getString("title")?.takeIf { it.isNotBlank() } ?: return null,
            ageMin = getLong("ageMin")?.toInt() ?: return null,
            ageMax = getLong("ageMax")?.toInt() ?: return null,
            languageKey = getString("language") ?: return null,
            thumbnailPath = ownFile("thumbnail") ?: return null,
            mediaPath = ownFile("mediaUrl") ?: return null,
            isOfflineAllowed = getBoolean("isOffline") ?: false,
            sortOrder = getLong("sortOrder")?.toInt() ?: 0,
            updatedAt = getTimestamp("updatedAt")?.toDate()?.time ?: 0,
        )
    }

    /** Berkas harus berada di folder konten itu sendiri: contents/{contentId}/nama-berkas. */
    private fun DocumentSnapshot.ownFile(field: String): String? =
        getString(field)?.takeIf { it.startsWith("contents/$id/") && ".." !in it }
}
