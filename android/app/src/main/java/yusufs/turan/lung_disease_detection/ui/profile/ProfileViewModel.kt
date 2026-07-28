package yusufs.turan.lung_disease_detection.ui.profile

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
import yusufs.turan.lung_disease_detection.data.remote.dto.ProfileResponse
import yusufs.turan.lung_disease_detection.data.repository.ProfileRepository

data class ProfileUiState(
    val profile: ProfileResponse? = null,
    val displayName: String = "",
    val institution: String = "",
    val title: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val accountDeleted: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null, infoMessage = null) }
    }

    fun onInstitutionChange(value: String) {
        _uiState.update { it.copy(institution = value, errorMessage = null, infoMessage = null) }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null, infoMessage = null) }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            profileRepository.getProfile()
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            profile = profile,
                            displayName = profile.display_name.orEmpty(),
                            institution = profile.institution.orEmpty(),
                            title = profile.title.orEmpty(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.toUserFriendlyMessage("Profil bilgileri alinamadi.")
                        )
                    }
                }
        }
    }

    fun saveProfile() {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            profileRepository.updateProfile(
                displayName = state.displayName,
                institution = state.institution,
                title = state.title
            )
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            profile = profile,
                            displayName = profile.display_name.orEmpty(),
                            institution = profile.institution.orEmpty(),
                            title = profile.title.orEmpty(),
                            isSaving = false,
                            infoMessage = "Profil guncellendi."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = throwable.toUserFriendlyMessage("Profil guncellenemedi.")
                        )
                    }
                }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDeletingAccount = true,
                    errorMessage = null,
                    infoMessage = null
                )
            }

            profileRepository.deleteAccount()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            accountDeleted = true,
                            infoMessage = "Hesap ve iliskili veriler silindi."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isDeletingAccount = false,
                            errorMessage = throwable.toUserFriendlyMessage("Hesap silinemedi.")
                        )
                    }
                }
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ProfileRepository(RetrofitClient.api)
                return ProfileViewModel(repository) as T
            }
        }
    }
}
