package com.whatskids.tv.domain.model

/** [key] pada enum di file ini tersimpan di database, jadi jangan diubah setelah rilis. */
enum class Avatar(val key: String) {
    CAT("cat"),
    RABBIT("rabbit"),
    PANDA("panda"),
    FOX("fox"),
    FROG("frog"),
    CHICK("chick"),
}

/** Bahasa materi belajar, bukan bahasa antarmuka aplikasi. */
enum class LearningLanguage(val key: String) {
    INDONESIAN("id"),
    ENGLISH("en"),
}

/** Sengaja hanya memuat data yang dipakai aplikasi: tanpa nama lengkap, tanggal lahir, atau foto. */
data class ChildProfile(
    val id: Long,
    val nickname: String,
    val avatar: Avatar,
    val ageGroup: AgeGroup,
    val language: LearningLanguage,
)

data class NewChildProfile(
    val nickname: String,
    val avatar: Avatar,
    val ageGroup: AgeGroup,
    val language: LearningLanguage,
)

object ProfileRules {
    const val MAX_NICKNAME_LENGTH = 12

    /** Lima kartu masih muat dalam satu baris tanpa menggulir. */
    const val MAX_PROFILES = 5
}
