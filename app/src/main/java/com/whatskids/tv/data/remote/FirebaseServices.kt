package com.whatskids.tv.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.memoryCacheSettings
import com.google.firebase.storage.FirebaseStorage

/** Pintu masuk ke Firebase, hanya ada bila proyek dibangun dengan google-services.json. */
class FirebaseServices(app: FirebaseApp) {

    val auth: FirebaseAuth = FirebaseAuth.getInstance(app)

    // Penyimpanan offline sudah ditangani Room. Tanpa cache kedua, tidak ada data lama yang tertinggal.
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(app).apply {
        firestoreSettings = firestoreSettings { setLocalCacheSettings(memoryCacheSettings {}) }
    }

    val storage: FirebaseStorage = FirebaseStorage.getInstance(app)

    companion object {
        fun createOrNull(context: Context): FirebaseServices? =
            FirebaseApp.getApps(context).find { it.name == FirebaseApp.DEFAULT_APP_NAME }?.let(::FirebaseServices)
    }
}
