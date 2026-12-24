package com.whatskids.tv.domain.repository

sealed interface PinCheck {
    data object Correct : PinCheck
    data object Wrong : PinCheck

    /** Terlalu banyak percobaan. PIN yang benar pun ditolak sampai waktunya habis. */
    data class Locked(val seconds: Int) : PinCheck
}

/** Kunci Parent Mode. PIN tidak pernah tersimpan, hanya hasil hash-nya. */
interface ParentLock {
    val hasPin: Boolean

    suspend fun setPin(pin: String)

    suspend fun check(pin: String): PinCheck

    /** Sisa waktu tunggu dalam detik, atau 0. */
    fun lockedSeconds(): Int
}
