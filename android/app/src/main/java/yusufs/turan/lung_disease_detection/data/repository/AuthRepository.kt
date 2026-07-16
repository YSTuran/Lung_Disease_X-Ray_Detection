package yusufs.turan.lung_disease_detection.data.repository

import kotlinx.coroutines.delay
import yusufs.turan.lung_disease_detection.data.auth.FirebaseAuthManager
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse

class AuthRepository(
    private val firebaseAuthManager: FirebaseAuthManager,
    private val apiService: LungApiService
) {

    fun hasLoggedInUser(): Boolean {
        return firebaseAuthManager.currentUser != null
    }

    suspend fun signIn(email: String, password: String): Result<AuthMeResponse> {
        return runCatching {
            firebaseAuthManager.signIn(email, password)
            loadBackendUserWithRetry()
        }
    }

    suspend fun register(email: String, password: String): Result<AuthMeResponse> {
        return runCatching {
            firebaseAuthManager.register(email, password)
            loadBackendUserWithRetry()
        }
    }

    suspend fun loadBackendUser(): Result<AuthMeResponse> {
        return runCatching {
            loadBackendUserWithRetry()
        }
    }

    fun signOut() {
        firebaseAuthManager.signOut()
    }

    private suspend fun loadBackendUserWithRetry(): AuthMeResponse {
        var lastError: Throwable? = null

        repeat(3) { attempt ->
            try {
                return apiService.getCurrentUser()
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
