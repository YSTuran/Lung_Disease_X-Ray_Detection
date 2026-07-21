package yusufs.turan.lung_disease_detection.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source
import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import java.io.IOException

class PredictionRepository(
    private val apiService: LungApiService,
    private val contentResolver: ContentResolver
) {

    suspend fun predict(uri: Uri): Result<PredictionRecordResponse> {
        return runCatching {
            val metadata = readMetadata(uri)
            validateKnownFileSize(metadata.fileSize)

            val mediaType = metadata.mimeType.toMediaTypeOrNull()
            val requestBody = createStreamingRequestBody(
                uri = uri,
                mediaType = mediaType,
                fileSize = metadata.fileSize
            )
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
        var fileSize: Long? = null

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex)
                }

                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getLong(sizeIndex).takeIf { it >= 0L }
                }
            }
        }

        val mimeType = contentResolver.getType(uri) ?: DEFAULT_MIME_TYPE

        return ImageMetadata(
            fileName = sanitizeFileName(fileName, mimeType),
            mimeType = mimeType,
            fileSize = fileSize ?: readFileSizeFromDescriptor(uri)
        )
    }

    private fun readFileSizeFromDescriptor(uri: Uri): Long? {
        return try {
            contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
                descriptor.length.takeIf { it >= 0L }
            }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    private fun validateKnownFileSize(fileSize: Long?) {
        if (fileSize == 0L) {
            throw IllegalArgumentException("Secilen goruntu bos.")
        }

        if (fileSize != null && fileSize > MAX_UPLOAD_SIZE_BYTES) {
            throw IllegalArgumentException("Goruntu boyutu 10 MB sinirini asmamalidir.")
        }
    }

    private fun createStreamingRequestBody(
        uri: Uri,
        mediaType: MediaType?,
        fileSize: Long?
    ): RequestBody {
        return object : RequestBody() {
            override fun contentType(): MediaType? {
                return mediaType
            }

            override fun contentLength(): Long {
                return fileSize ?: -1L
            }

            override fun writeTo(sink: BufferedSink) {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    sink.writeAll(inputStream.source())
                } ?: throw IOException("Secilen goruntu okunamadi.")
            }
        }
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
        val mimeType: String,
        val fileSize: Long?
    )

    companion object {
        private const val MAX_UPLOAD_SIZE_BYTES = 10L * 1024L * 1024L
        private const val DEFAULT_MIME_TYPE = "image/jpeg"
    }
}
