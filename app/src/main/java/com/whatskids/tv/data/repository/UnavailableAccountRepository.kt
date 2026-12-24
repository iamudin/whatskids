package com.whatskids.tv.data.repository

import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Dipakai bila aplikasi dibangun tanpa google-services.json: semua data hanya tersimpan di TV. */
class UnavailableAccountRepository : AccountRepository {

    override val isAvailable = false
    override val account: StateFlow<ParentAccount?> = MutableStateFlow(null)

    override suspend fun register(email: String, password: String): AccountResult = unavailable
    override suspend fun signIn(email: String, password: String): AccountResult = unavailable
    override suspend fun sendPasswordReset(email: String): AccountResult = unavailable
    override suspend fun confirmPassword(password: String): AccountResult = unavailable
    override fun signOut() = Unit
    override suspend fun deleteAccount(password: String): AccountResult = unavailable

    private val unavailable get() = AccountResult.Failed(AccountProblem.UNKNOWN)
}
