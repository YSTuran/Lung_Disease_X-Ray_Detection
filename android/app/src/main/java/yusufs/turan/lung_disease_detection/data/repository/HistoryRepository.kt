package yusufs.turan.lung_disease_detection.data.repository

import yusufs.turan.lung_disease_detection.data.remote.api.LungApiService
import yusufs.turan.lung_disease_detection.data.remote.dto.DeleteHistoryResponse
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse

class HistoryRepository(
    private val apiService: LungApiService
) {

    suspend fun getHistory(): Result<List<PredictionRecordResponse>> {
        return runCatching {
            apiService.getHistory()
        }
    }

    suspend fun getHistoryDetail(predictionId: String): Result<PredictionRecordResponse> {
        return runCatching {
            apiService.getHistoryDetail(predictionId)
        }
    }

    suspend fun deleteHistory(predictionId: String): Result<DeleteHistoryResponse> {
        return runCatching {
            apiService.deleteHistory(predictionId)
        }
    }

    suspend fun deleteAllHistory(): Result<DeleteHistoryResponse> {
        return runCatching {
            apiService.deleteAllHistory()
        }
    }
}
