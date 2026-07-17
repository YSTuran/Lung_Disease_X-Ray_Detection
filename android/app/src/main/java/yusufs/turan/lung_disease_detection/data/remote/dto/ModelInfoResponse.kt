package yusufs.turan.lung_disease_detection.data.remote.dto

data class ModelInfoResponse(
    val model_name: String,
    val model_version: String,
    val classes: List<String>,
    val input_size: InputSizeDto,
    val device: String,
    val model_file: String,
    val model_loaded: Boolean
)
