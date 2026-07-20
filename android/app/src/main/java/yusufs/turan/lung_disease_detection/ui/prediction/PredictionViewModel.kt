package yusufs.turan.lung_disease_detection.ui.prediction

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yusufs.turan.lung_disease_detection.core.network.RetrofitClient
import yusufs.turan.lung_disease_detection.core.network.toUserFriendlyMessage
import yusufs.turan.lung_disease_detection.data.remote.dto.PredictionRecordResponse
import yusufs.turan.lung_disease_detection.data.repository.PredictionRepository

data class PredictionUiState(
    val selectedImageUri: Uri? = null,
    val isUploading: Boolean = false,
    val result: PredictionRecordResponse? = null,
    val errorMessage: String? = null
)

class PredictionViewModel(
    application: Application,
    private val predictionRepository: PredictionRepository = PredictionRepository(
        apiService = RetrofitClient.api,
        contentResolver = application.contentResolver
    )
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(PredictionUiState())
    val uiState: StateFlow<PredictionUiState> = _uiState.asStateFlow()

    fun onImageSelected(uri: Uri?) {
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                result = null,
                errorMessage = if (uri == null) "Goruntu secilmedi." else null
            )
        }
    }

    fun clearSelection() {
        _uiState.update { PredictionUiState() }
    }

    fun predictSelectedImage() {
        val uri = _uiState.value.selectedImageUri

        if (uri == null) {
            _uiState.update { it.copy(errorMessage = "Once bir rontgen goruntusu secmelisin.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUploading = true,
                    result = null,
                    errorMessage = null
                )
            }

            predictionRepository.predict(uri)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            result = result,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            errorMessage = throwable.toUserFriendlyMessage("Analiz islemi basarisiz oldu.")
                        )
                    }
                }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                )

                return PredictionViewModel(application) as T
            }
        }
    }
}
