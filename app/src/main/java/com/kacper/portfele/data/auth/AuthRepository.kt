package com.kacper.portfele.data.auth

import kotlinx.coroutines.flow.StateFlow

data class AuthUser(
    val uid: String,
    val email: String?
)

enum class AuthError {
    INVALID_CREDENTIALS,
    INVALID_EMAIL,
    EMAIL_TAKEN,
    WEAK_PASSWORD,
    TOO_MANY_REQUESTS,
    NO_INTERNET,
    PROVIDER_DISABLED,
    UNKNOWN
}

sealed interface AuthResult {
    data object Success : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}

/** Logowanie użytkownika. currentUser ma wartość null, gdy nikt nie jest zalogowany. */
interface AuthRepository {

    val currentUser: StateFlow<AuthUser?>

    suspend fun signIn(email: String, password: String): AuthResult

    suspend fun register(email: String, password: String): AuthResult

    suspend fun sendPasswordReset(email: String): AuthResult

    fun signOut()
}
