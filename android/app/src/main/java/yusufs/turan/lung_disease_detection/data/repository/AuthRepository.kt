package yusufs.turan.lung_disease_detection.data.repository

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
            apiService.getCurrentUser()
        }
    }

    suspend fun register(email: String, password: String): Result<AuthMeResponse> {
        return runCatching {
            firebaseAuthManager.register(email, password)
            apiService.getCurrentUser()
        }
    }

    suspend fun loadBackendUser(): Result<AuthMeResponse> {
        return runCatching {
            apiService.getCurrentUser()
        }
    }

    fun signOut() {
        firebaseAuthManager.signOut()
    }
}
