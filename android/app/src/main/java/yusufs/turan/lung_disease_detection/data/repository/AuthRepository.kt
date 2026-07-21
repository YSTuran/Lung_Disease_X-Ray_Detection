package yusufs.turan.lung_disease_detection.data.repository

import kotlinx.coroutines.delay
import yusufs.turan.lung_disease_detection.data.auth.FirebaseAuthManager
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse

data class AuthSession(
    val backendUser: AuthMeResponse,
    val hasRequiredConsent: Boolean
)

class EmailNotVerifiedException(email: String) : IllegalStateException(
    "$email icin e-posta dogrulamasi tamamlanmamis. Gelen kutunu kontrol edip dogruladiktan sonra tekrar giris yap."
)

class AuthRepository(
    private val firebaseAuthManager: FirebaseAuthManager,
    private val apiService: LungApiService,
    private val consentRepository: ConsentRepository
) {

    fun hasLoggedInUser(): Boolean {
        return firebaseAuthManager.currentUser != null
    }

    suspend fun signIn(email: String, password: String): Result<AuthSession> {
        return runCatching {
            firebaseAuthManager.signIn(email, password)
            ensureCurrentUserEmailVerified(email)
            loadBackendSessionWithRetry()
        }
    }

    suspend fun register(email: String, password: String): Result<Unit> {
        return runCatching {
            firebaseAuthManager.register(email, password)
            try {
                firebaseAuthManager.sendVerificationEmailToCurrentUser()
            } finally {
                firebaseAuthManager.signOut()
            }
        }
    }

    suspend fun loadBackendSession(): Result<AuthSession> {
        return runCatching {
            ensureCurrentUserEmailVerified(
                firebaseAuthManager.currentUser?.email.orEmpty()
            )
            loadBackendSessionWithRetry()
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return runCatching {
            firebaseAuthManager.sendPasswordResetEmail(email)
        }
    }

    suspend fun resendVerificationEmail(email: String, password: String): Result<Unit> {
        return runCatching {
            firebaseAuthManager.signIn(email, password)
            val user = firebaseAuthManager.reloadCurrentUser()

            if (user.isEmailVerified) {
                throw IllegalStateException("E-posta zaten dogrulanmis. Giris yapabilirsin.")
            }

            firebaseAuthManager.sendVerificationEmailToCurrentUser()
        }.also {
            firebaseAuthManager.signOut()
        }
    }

    suspend fun acceptRequiredConsent(): Result<Unit> {
        return runCatching {
            consentRepository.acceptRequiredConsent()
            Unit
        }
    }

    fun signOut() {
        firebaseAuthManager.signOut()
    }

    private suspend fun ensureCurrentUserEmailVerified(fallbackEmail: String) {
        val user = firebaseAuthManager.reloadCurrentUser()

        if (!user.isEmailVerified) {
            val email = user.email ?: fallbackEmail
            try {
                firebaseAuthManager.sendVerificationEmailToCurrentUser()
                throw EmailNotVerifiedException(email)
            } finally {
                firebaseAuthManager.signOut()
            }
        }
    }

    private suspend fun loadBackendSessionWithRetry(): AuthSession {
        var lastError: Throwable? = null

        repeat(3) { attempt ->
            try {
                val backendUser = apiService.getCurrentUser()
                val hasRequiredConsent = consentRepository.hasAcceptedRequiredConsent()

                return AuthSession(
                    backendUser = backendUser,
                    hasRequiredConsent = hasRequiredConsent
                )
            } catch (throwable: Throwable) {
                lastError = throwable

                if (attempt < 2) {
                    delay(3000)
                }
            }
        }

        throw lastError ?: IllegalStateException("Backend kullanicisi alinamadi.")
    }
}
