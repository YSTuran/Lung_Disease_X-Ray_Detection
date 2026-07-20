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

data class HistoryDetailUiState(
    val record: PredictionRecordResponse? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HistoryDetailViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryDetailUiState())
    val uiState: StateFlow<HistoryDetailUiState> = _uiState.asStateFlow()

    fun loadDetail(predictionId: String) {
        if (_uiState.value.isLoading) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            historyRepository.getHistoryDetail(predictionId)
                .onSuccess { record ->
                    _uiState.update {
                        it.copy(
                            record = record,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.toUserFriendlyMessage("Gecmis detayi alinamadi.")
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
                return HistoryDetailViewModel(repository) as T
            }
        }
    }
}
