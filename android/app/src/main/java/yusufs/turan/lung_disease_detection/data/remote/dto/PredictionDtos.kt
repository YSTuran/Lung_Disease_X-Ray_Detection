package yusufs.turan.lung_disease_detection.data.remote.dto

data class PredictionRecordResponse(
    val id: String,
    val prediction: String,
    val confidence: Double,
    val probabilities: Map<String, Double>,
    val risk_level: String?,
    val low_confidence: Boolean,
    val warning: String?,
    val privacy_note: String,
    val model_name: String,
    val model_version: String,
    val model_file: String,
    val input_size: InputSizeDto,
    val inference_time_ms: Double?,
    val image_stored: Boolean,
    val original_filename_stored: Boolean,
    val saved_as: String?,
    val file_extension: String?,
    val created_at: String
)

data class DeleteHistoryResponse(
    val deleted: Boolean,
    val deleted_count: Int?,
    val id: String?
)
