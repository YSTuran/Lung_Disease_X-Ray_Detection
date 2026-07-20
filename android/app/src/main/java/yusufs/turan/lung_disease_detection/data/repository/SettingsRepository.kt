package yusufs.turan.lung_disease_detection.data.repository

import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.ConsentResponse

data class SettingsSnapshot(
    val consents: List<ConsentResponse>
)

class SettingsRepository(
    private val apiService: LungApiService
) {

    suspend fun loadSettings(): Result<SettingsSnapshot> {
        return runCatching {
            SettingsSnapshot(
                consents = apiService.getConsents()
            )
        }
    }
}
