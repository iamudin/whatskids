package com.whatskids.tv.data.remote

import com.google.firebase.storage.FirebaseStorage
import java.io.File
import kotlinx.coroutines.tasks.await

class StorageCloudFiles(private val storage: FirebaseStorage) : CloudFiles {

    override suspend fun streamUrl(path: String): String =
        storage.reference.child(path).downloadUrl.await().toString()

    override suspend fun download(path: String, target: File) {
        storage.reference.child(path).getFile(target).await()
    }
}
