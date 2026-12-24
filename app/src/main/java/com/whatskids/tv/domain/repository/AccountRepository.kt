package com.whatskids.tv.domain.repository

import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.ParentAccount
import kotlinx.coroutines.flow.StateFlow

/** Akun orang tua. Aplikasi tetap berfungsi penuh di TV ini tanpa akun. */
interface AccountRepository {

    /** False bila aplikasi dibangun tanpa konfigurasi Firebase. */
    val isAvailable: Boolean

    val account: StateFlow<ParentAccount?>

    suspend fun register(email: String, password: String): AccountResult

    suspend fun signIn(email: String, password: String): AccountResult

    suspend fun sendPasswordReset(email: String): AccountResult

    /** Memastikan yang memegang remote adalah pemilik akun, misalnya sebelum mengganti PIN yang lupa. */
    suspend fun confirmPassword(password: String): AccountResult

    /** Profil anak tetap ada di TV setelah keluar. */
    fun signOut()

    /** Menghapus akun dan semua data anak di cloud. Data di TV tidak ikut terhapus. */
    suspend fun deleteAccount(password: String): AccountResult
}
