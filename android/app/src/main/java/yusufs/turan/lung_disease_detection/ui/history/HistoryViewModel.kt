package yusufs.turan.lung_disease_detection.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yusufs.turan.lung_disease_detection.core.network.RetrofitClient
import yusufs.turan.lung_disease_detection.core.network.toUserFriendlyMessage
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import yusufs.turan.lung_disease_detection.data.repository.HistoryRepository

data class HistoryUiState(
    val records: List<PredictionRecordResponse> = emptyList(),
    val isLoading: Boolean = false,
    val deletingId: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class HistoryViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState(isLoading = true))
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            historyRepository.getHistory()
                .onSuccess { records ->
                    _uiState.update {
                        it.copy(
                            records = records,
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = if (records.isEmpty()) "Henuz analiz gecmisi yok." else null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.toUserFriendlyMessage("Gecmis kayitlari alinamadi.")
                        )
                    }
                }
        }
    }

    fun deleteRecord(predictionId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    deletingId = predictionId,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            historyRepository.deleteHistory(predictionId)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedRecords = state.records.filterNot { it.id == predictionId }
                        state.copy(
                            records = updatedRecords,
                            deletingId = null,
                            infoMessage = if (updatedRecords.isEmpty()) "Henuz analiz gecmisi yok." else "Kayit silindi."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            deletingId = null,
                            errorMessage = throwable.toUserFriendlyMessage("Kayit silinemedi.")
                        )
                    }
                }
        }
    }

    fun deleteAllRecords() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            historyRepository.deleteAllHistory()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            records = emptyList(),
                            isLoading = false,
                            infoMessage = "Tum analiz gecmisi silindi."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.toUserFriendlyMessage("Gecmis silinemedi.")
                        )
                    }
                }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = HistoryRepository(RetrofitClient.api)
                return HistoryViewModel(repository) as T
            }
        }
    }
}
