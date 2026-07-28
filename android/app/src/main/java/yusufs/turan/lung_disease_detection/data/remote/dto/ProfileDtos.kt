package yusufs.turan.lung_disease_detection.data.remote.dto

data class ProfileUpdateRequest(
    val display_name: String? = null,
    val institution: String? = null,
    val title: String? = null
)

data class ProfileResponse(
    val display_name: String?,
    val role: String,
    val institution: String?,
    val title: String?,
    val privacy_mode: String,
    val updated_at: String?
)

data class DeleteAccountResponse(
    val deleted: Boolean,
    val firebase_user_deleted: Boolean,
    val detail: String
)
