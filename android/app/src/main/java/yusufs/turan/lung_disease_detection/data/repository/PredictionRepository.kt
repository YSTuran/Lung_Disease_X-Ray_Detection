package yusufs.turan.lung_disease_detection.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse

class PredictionRepository(
    private val apiService: LungApiService,
    private val contentResolver: ContentResolver
) {

    suspend fun predict(uri: Uri): Result<PredictionRecordResponse> {
        return runCatching {
            val metadata = readMetadata(uri)
            val bytes = contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            } ?: throw IllegalArgumentException("Secilen goruntu okunamadi.")

            if (bytes.isEmpty()) {
                throw IllegalArgumentException("Secilen goruntu bos.")
            }

            if (bytes.size > MAX_UPLOAD_SIZE_BYTES) {
                throw IllegalArgumentException("Goruntu boyutu 10 MB sinirini asmamalidir.")
            }

            val mediaType = metadata.mimeType.toMediaTypeOrNull()
            val requestBody = bytes.toRequestBody(mediaType)
            val multipart = MultipartBody.Part.createFormData(
                name = "file",
                filename = metadata.fileName,
                body = requestBody
            )

            apiService.predictXray(multipart)
        }
    }

    private fun readMetadata(uri: Uri): ImageMetadata {
        var fileName: String? = null

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                fileName = cursor.getString(nameIndex)
            }
        }

        val mimeType = contentResolver.getType(uri) ?: DEFAULT_MIME_TYPE

        return ImageMetadata(
            fileName = sanitizeFileName(fileName, mimeType),
            mimeType = mimeType
        )
    }

    private fun sanitizeFileName(fileName: String?, mimeType: String): String {
        val cleanName = fileName
            ?.substringAfterLast('/')
            ?.substringAfterLast('\\')
            ?.takeIf { it.isNotBlank() }

        if (cleanName != null && cleanName.contains('.')) {
            return cleanName
        }

        return "xray_upload.${extensionFor(mimeType)}"
    }

    private fun extensionFor(mimeType: String): String {
        return when (mimeType.lowercase()) {
            "image/png" -> "png"
            "image/bmp" -> "bmp"
            "image/webp" -> "webp"
            else -> "jpg"
        }
    }

    private data class ImageMetadata(
        val fileName: String,
        val mimeType: String
    )

    companion object {
        private const val MAX_UPLOAD_SIZE_BYTES = 10 * 1024 * 1024
        private const val DEFAULT_MIME_TYPE = "image/jpeg"
    }
}
