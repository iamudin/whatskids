package com.whatskids.tv.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.Date
import kotlinx.coroutines.tasks.await

/** Firestore menerima paling banyak 500 perubahan dalam satu batch. */
private const val BATCH_SIZE = 400

/** parents/{uid}/children/{childId}/progress/{progressId} */
class FirestoreFamilyCloud(private val firestore: FirebaseFirestore) : FamilyCloud {

    override suspend fun children(accountUid: String): List<CloudChild> =
        childrenOf(accountUid).get(Source.SERVER).await().documents.mapNotNull { it.toChild() }

    override suspend fun saveChild(accountUid: String, child: CloudChild) {
        childrenOf(accountUid).document(child.id).set(
            mapOf(
                "nickname" to child.nickname,
                "avatar" to child.avatarKey,
                "ageGroup" to child.ageGroupKey,
                "language" to child.languageKey,
                "updatedAt" to child.updatedAt,
            ),
        ).await()
    }

    override suspend fun deleteChild(accountUid: String, childId: String) {
        // Firestore tidak ikut menghapus subkoleksi, jadi kemajuan dihapus lebih dulu.
        progressOf(accountUid, childId).get(Source.SERVER).await().documents.chunked(BATCH_SIZE).forEach { page ->
            firestore.runBatch { batch -> page.forEach { batch.delete(it.reference) } }.await()
        }
        childrenOf(accountUid).document(childId).delete().await()
    }

    override suspend fun progressSince(accountUid: String, childId: String, sinceMs: Long): ProgressPage {
        val documents = progressOf(accountUid, childId)
            .whereGreaterThan("syncedAt", Timestamp(Date(sinceMs)))
            .get(Source.SERVER)
            .await()
            .documents
        return ProgressPage(
            items = documents.mapNotNull { it.toProgress() },
            latestMs = documents.mapNotNull { it.getTimestamp("syncedAt")?.toDate()?.time }.maxOrNull() ?: sinceMs,
        )
    }

    override suspend fun saveProgress(accountUid: String, childId: String, items: List<CloudProgress>) {
        val collection = progressOf(accountUid, childId)
        items.chunked(BATCH_SIZE).forEach { page ->
            firestore.runBatch { batch -> page.forEach { batch.set(collection.document(it.id), it.toFields()) } }
                .await()
        }
    }

    private fun childrenOf(accountUid: String) =
        firestore.collection("parents").document(accountUid).collection("children")

    private fun progressOf(accountUid: String, childId: String) =
        childrenOf(accountUid).document(childId).collection("progress")

    private fun CloudProgress.toFields(): Map<String, Any> = mapOf(
        "kind" to kind.key,
        "itemKey" to itemKey,
        "epochDay" to epochDay,
        "lastIndex" to lastIndex,
        "seenCount" to seenCount,
        "completions" to completions,
        "positionMs" to positionMs,
        "durationMs" to durationMs,
        "isFavorite" to isFavorite,
        "updatedAt" to updatedAt,
        "syncedAt" to FieldValue.serverTimestamp(),
    )

    private fun DocumentSnapshot.toChild(): CloudChild? {
        return CloudChild(
            id = id,
            nickname = getString("nickname") ?: return null,
            avatarKey = getString("avatar").orEmpty(),
            ageGroupKey = getString("ageGroup").orEmpty(),
            languageKey = getString("language").orEmpty(),
            updatedAt = getLong("updatedAt") ?: 0,
        )
    }

    private fun DocumentSnapshot.toProgress(): CloudProgress? {
        val kind = ProgressKind.entries.find { it.key == getString("kind") } ?: return null
        return CloudProgress(
            kind = kind,
            itemKey = getString("itemKey") ?: return null,
            epochDay = getLong("epochDay") ?: 0,
            lastIndex = getLong("lastIndex")?.toInt() ?: 0,
            seenCount = getLong("seenCount")?.toInt() ?: 0,
            completions = getLong("completions")?.toInt() ?: 0,
            positionMs = getLong("positionMs") ?: 0,
            durationMs = getLong("durationMs") ?: 0,
            isFavorite = getBoolean("isFavorite") ?: false,
            updatedAt = getLong("updatedAt") ?: 0,
        )
    }
}
