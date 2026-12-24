package com.whatskids.tv.data.remote

import java.io.File

/** Data keluarga di akun orang tua. Setiap pembacaan harus berasal dari server, bukan cache. */
interface FamilyCloud {
    suspend fun children(accountUid: String): List<CloudChild>
    suspend fun saveChild(accountUid: String, child: CloudChild)

    /** Menghapus anak beserta seluruh kemajuannya. */
    suspend fun deleteChild(accountUid: String, childId: String)

    suspend fun progressSince(accountUid: String, childId: String, sinceMs: Long): ProgressPage
    suspend fun saveProgress(accountUid: String, childId: String, items: List<CloudProgress>)
}

interface CatalogCloud {
    /** Hanya konten yang sudah dipublikasikan administrator. */
    suspend fun publishedVideos(): List<CloudVideo>
}

interface CloudFiles {
    suspend fun streamUrl(path: String): String
    suspend fun download(path: String, target: File)
}
