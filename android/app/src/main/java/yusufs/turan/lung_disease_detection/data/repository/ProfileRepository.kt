package yusufs.turan.lung_disease_detection.data.repository

import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.DeleteAccountResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ProfileResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.ProfileUpdateRequest

class ProfileRepository(
    private val apiService: LungApiService
) {

    suspend fun getProfile(): Result<ProfileResponse> {
        return runCatching {
            apiService.getProfile()
        }
    }

    suspend fun updateProfile(
        displayName: String,
        institution: String,
        title: String
    ): Result<ProfileResponse> {
        return runCatching {
            apiService.updateProfile(
                ProfileUpdateRequest(
                    display_name = displayName.trim().ifBlank { null },
                    institution = institution.trim().ifBlank { null },
                    title = title.trim().ifBlank { null }
                )
            )
        }
    }

    suspend fun deleteAccount(): Result<DeleteAccountResponse> {
        return runCatching {
            apiService.deleteAccount()
        }
    }
}
