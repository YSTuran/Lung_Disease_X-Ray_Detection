package yusufs.turan.lung_disease_detection.data.remote.dto

data class AuthMeResponse(
    val id: String,
    val firebase_uid: String,
    val email: String?,
    val role: String
)
