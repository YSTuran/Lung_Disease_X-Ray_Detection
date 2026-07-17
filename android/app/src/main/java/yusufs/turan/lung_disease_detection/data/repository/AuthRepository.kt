package yusufs.turan.lung_disease_detection.data.repository

import kotlinx.coroutines.delay
import yusufs.turan.lung_disease_detection.data.auth.FirebaseAuthManager
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse

data class AuthSession(
    val backendUser: AuthMeResponse,
    val hasRequiredConsent: Boolean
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
            loadBackendSessionWithRetry()
        }
    }

    suspend fun register(email: String, password: String): Result<AuthSession> {
        return runCatching {
            firebaseAuthManager.register(email, password)
            loadBackendSessionWithRetry()
        }
    }

    suspend fun loadBackendSession(): Result<AuthSession> {
        return runCatching {
            loadBackendSessionWithRetry()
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
