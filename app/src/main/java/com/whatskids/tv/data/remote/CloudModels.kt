package com.whatskids.tv.data.remote

/** Data anak yang disalin ke akun orang tua. Tidak ada nama lengkap, tanggal lahir, foto, atau rekaman. */
data class CloudChild(
    val id: String,
    val nickname: String,
    val avatarKey: String,
    val ageGroupKey: String,
    val languageKey: String,
    val updatedAt: Long,
)

/** [key] tersimpan di Firestore, jadi jangan diubah setelah rilis. */
enum class ProgressKind(val key: String) { LESSON("lesson"), VIDEO("video"), HABIT("habit") }

/** Kemajuan satu pelajaran, video, atau kebiasaan. Kolom yang tidak dipakai jenisnya bernilai nol. */
data class CloudProgress(
    val kind: ProgressKind,
    val itemKey: String,
    val epochDay: Long = 0,
    val lastIndex: Int = 0,
    val seenCount: Int = 0,
    val completions: Int = 0,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val isFavorite: Boolean = false,
    val updatedAt: Long = 0,
) {
    val id: String
        get() = if (kind == ProgressKind.HABIT) "${kind.key}_${itemKey}_$epochDay" else "${kind.key}_$itemKey"
}

/** [latestMs] adalah waktu server dari perubahan terbaru, dipakai sebagai titik mulai berikutnya. */
data class ProgressPage(val items: List<CloudProgress>, val latestMs: Long)

/**
 * Video terkurasi dari katalog. [thumbnailPath] dan [mediaPath] adalah letak berkas di Firebase
 * Storage, bukan alamat web, supaya aplikasi tidak pernah memutar isi dari tempat lain.
 */
data class CloudVideo(
    val id: String,
    val title: String,
    val ageMin: Int,
    val ageMax: Int,
    val languageKey: String,
    val thumbnailPath: String,
    val mediaPath: String,
    val isOfflineAllowed: Boolean,
    val sortOrder: Int,
    val updatedAt: Long,
)
