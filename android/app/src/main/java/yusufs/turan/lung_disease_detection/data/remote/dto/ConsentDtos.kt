package yusufs.turan.lung_disease_detection.data.remote.dto

data class ConsentCreateRequest(
    val consent_type: String,
    val consent_version: String,
    val accepted: Boolean
)

data class ConsentResponse(
    val id: String,
    val consent_type: String,
    val consent_version: String,
    val accepted: Boolean,
    val created_at: String
)
