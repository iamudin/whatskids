package com.whatskids.tv.data.remote

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.repository.AccountRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Kata sandi hanya diteruskan ke Firebase Auth, tidak pernah disimpan atau dicatat. [eraseData]
 * menghapus data anak di cloud sebelum menjalankan penghapusan akunnya.
 */
class FirebaseAccountRepository(
    private val auth: FirebaseAuth,
    private val logger: Logger,
    private val eraseData: suspend (accountUid: String, deleteAccount: suspend () -> Unit) -> Unit,
) : AccountRepository {

    override val isAvailable = true

    private val _account = MutableStateFlow(currentAccount())
    override val account: StateFlow<ParentAccount?> = _account.asStateFlow()

    init {
        auth.addAuthStateListener { _account.value = currentAccount() }
    }

    override suspend fun register(email: String, password: String) = attempt("mendaftar") {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override suspend fun signIn(email: String, password: String) = attempt("masuk") {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun sendPasswordReset(email: String) = attempt("mengatur ulang kata sandi") {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun confirmPassword(password: String) = attempt("memeriksa kata sandi") {
        reauthenticate(password)
    }

    override fun signOut() = auth.signOut()

    override suspend fun deleteAccount(password: String) = attempt("menghapus akun") {
        val user = reauthenticate(password)
        // Data dihapus lebih dulu: setelah akun hilang, Security Rules menolak semua akses.
        eraseData(user.uid) { user.delete().await() }
    }

    private suspend fun reauthenticate(password: String): FirebaseUser {
        val user = checkNotNull(auth.currentUser) { "Belum masuk" }
        val email = checkNotNull(user.email) { "Akun tanpa email" }
        user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
        return user
    }

    private fun currentAccount(): ParentAccount? =
        auth.currentUser?.let { ParentAccount(uid = it.uid, email = it.email.orEmpty()) }

    private suspend fun attempt(action: String, block: suspend () -> Unit): AccountResult = try {
        block()
        AccountResult.Success
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (cause: Exception) {
        logger.error("Gagal $action", cause)
        AccountResult.Failed(cause.toProblem())
    }

    /** Email yang tidak terdaftar dan sandi yang salah sengaja tidak dibedakan. */
    private fun Exception.toProblem(): AccountProblem = when (this) {
        is FirebaseNetworkException -> AccountProblem.NO_NETWORK
        is FirebaseTooManyRequestsException -> AccountProblem.TOO_MANY_ATTEMPTS
        is FirebaseAuthWeakPasswordException -> AccountProblem.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AccountProblem.EMAIL_IN_USE
        is FirebaseAuthInvalidUserException -> AccountProblem.WRONG_CREDENTIALS
        is FirebaseAuthInvalidCredentialsException ->
            if (errorCode == "ERROR_INVALID_EMAIL") AccountProblem.INVALID_EMAIL else AccountProblem.WRONG_CREDENTIALS
        is FirebaseAuthException ->
            if (errorCode == "ERROR_PASSWORD_DOES_NOT_MEET_REQUIREMENTS") {
                AccountProblem.WEAK_PASSWORD
            } else {
                AccountProblem.UNKNOWN
            }
        else -> AccountProblem.UNKNOWN
    }
}
