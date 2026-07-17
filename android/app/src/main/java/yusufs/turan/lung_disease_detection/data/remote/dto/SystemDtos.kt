package yusufs.turan.lung_disease_detection.data.remote.dto

data class MessageResponse(
    val message: String
)

data class DatabaseStatusResponse(
    val configured: Boolean,
    val connected: Boolean,
    val detail: String
)

data class HealthResponse(
    val status: String,
    val model_loaded: Boolean,
    val database: DatabaseStatusResponse
)
