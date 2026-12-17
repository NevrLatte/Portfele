package com.kacper.portfele.data.auth

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Logowanie przez Firebase Authentication (e-mail i hasło). Firebase sam pamięta sesję po restarcie. */
class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    private val _currentUser = MutableStateFlow(auth.currentUser?.toAuthUser())
    override val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser?.toAuthUser()
        }
    }

    override suspend fun signIn(email: String, password: String): AuthResult = runAuth {
        auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
    }

    override suspend fun register(email: String, password: String): AuthResult = runAuth {
        auth.createUserWithEmailAndPassword(email.trim(), password).awaitResult()
    }

    override suspend fun sendPasswordReset(email: String): AuthResult = runAuth {
        auth.sendPasswordResetEmail(email.trim()).awaitResult()
    }

    override fun signOut() {
        auth.signOut()
    }

    private suspend fun runAuth(block: suspend () -> Unit): AuthResult = try {
        block()
        AuthResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Firebase Auth error", e)
        AuthResult.Failure(e.toAuthError())
    }

    private companion object {
        const val TAG = "FirebaseAuthRepository"
    }
}

private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(uid = uid, email = email)

/** Zamienia wyjątki Firebase na nasze AuthError. */
private fun Exception.toAuthError(): AuthError = when (this) {
    is FirebaseNetworkException -> AuthError.NO_INTERNET
    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_TAKEN
    is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
    is FirebaseAuthInvalidCredentialsException ->
        if (errorCode == "ERROR_INVALID_EMAIL") AuthError.INVALID_EMAIL else AuthError.INVALID_CREDENTIALS
    is FirebaseAuthException ->
        if (errorCode == "ERROR_OPERATION_NOT_ALLOWED" || isConfigurationMissing()) {
            AuthError.PROVIDER_DISABLED
        } else {
            AuthError.UNKNOWN
        }
    else -> if (isConfigurationMissing()) AuthError.PROVIDER_DISABLED else AuthError.UNKNOWN
}

private fun Exception.isConfigurationMissing(): Boolean =
    message?.contains("CONFIGURATION_NOT_FOUND") == true

/** Czeka na wynik zadania Firebase (Task) wewnątrz korutyny, zamiast używać callbacków. */
private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            error != null -> continuation.resumeWithException(error)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resume(task.result)
        }
    }
}
