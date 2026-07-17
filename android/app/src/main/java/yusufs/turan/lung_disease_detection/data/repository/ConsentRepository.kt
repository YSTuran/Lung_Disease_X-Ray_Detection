package yusufs.turan.lung_disease_detection.data.repository

import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.ConsentCreateRequest
import yusufs.turan.lung_disease_detection.data.remote.dto.ConsentResponse

class ConsentRepository(
    private val apiService: LungApiService
) {

    suspend fun hasAcceptedRequiredConsent(): Boolean {
        return apiService.getConsents().any { consent ->
            consent.consent_type == REQUIRED_CONSENT_TYPE &&
                consent.consent_version == REQUIRED_CONSENT_VERSION &&
                consent.accepted
        }
    }

    suspend fun acceptRequiredConsent(): ConsentResponse {
        return apiService.createConsent(
            ConsentCreateRequest(
                consent_type = REQUIRED_CONSENT_TYPE,
                consent_version = REQUIRED_CONSENT_VERSION,
                accepted = true
            )
        )
    }

    companion object {
        const val REQUIRED_CONSENT_TYPE = "privacy_notice"
        const val REQUIRED_CONSENT_VERSION = "v1.0"
    }
}
