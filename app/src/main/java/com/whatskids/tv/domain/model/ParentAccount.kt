package com.whatskids.tv.domain.model

data class ParentAccount(val uid: String, val email: String)

enum class AccountProblem {
    WRONG_CREDENTIALS, INVALID_EMAIL, WEAK_PASSWORD, EMAIL_IN_USE, TOO_MANY_ATTEMPTS, NO_NETWORK, UNKNOWN,
}

sealed interface AccountResult {
    data object Success : AccountResult
    data class Failed(val problem: AccountProblem) : AccountResult
}
