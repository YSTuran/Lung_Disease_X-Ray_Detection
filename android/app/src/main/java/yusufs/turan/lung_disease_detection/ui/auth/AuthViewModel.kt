package yusufs.turan.lung_disease_detection.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import yusufs.turan.lung_disease_detection.core.network.toUserFriendlyMessage
import yusufs.turan.lung_disease_detection.core.network.RetrofitClient
import yusufs.turan.lung_disease_detection.data.auth.FirebaseAuthManager
import yusufs.turan.lung_disease_detection.data.remote.dto.AuthMeResponse
import yusufs.turan.lung_disease_detection.data.repository.AuthRepository
import yusufs.turan.lung_disease_detection.data.repository.ConsentRepository
import yusufs.turan.lung_disease_detection.data.repository.EmailNotVerifiedException

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val loadingMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val hasRequiredConsent: Boolean = false,
    val backendUser: AuthMeResponse? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val canResendVerificationEmail: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val hasExistingUser = authRepository.hasLoggedInUser()

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoading = hasExistingUser,
            loadingMessage = if (hasExistingUser) {
                "Oturum kontrol ediliyor. Render servisi uykudaysa bekleyebilirsin."
            } else {
                null
            }
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (hasExistingUser) {
            loadBackendSession()
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                errorMessage = null,
                successMessage = null,
                canResendVerificationEmail = false
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun toggleMode() {
        _uiState.update {
            it.copy(
                isRegisterMode = !it.isRegisterMode,
                password = "",
                confirmPassword = "",
                errorMessage = null,
                successMessage = null,
                canResendVerificationEmail = false
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        val validationError = validate(state)

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = if (state.isRegisterMode) {
                        "Kayit yapiliyor. Render servisi uykudaysa ilk istek 1-2 dakika surebilir."
                    } else {
                        "Giris yapiliyor. Render servisi uykudaysa ilk istek 1-2 dakika surebilir."
                    },
                    errorMessage = null,
                    successMessage = null,
                    canResendVerificationEmail = false
                )
            }

            if (state.isRegisterMode) {
                submitRegister(state)
            } else {
                submitSignIn(state)
            }
        }
    }

    fun sendPasswordResetEmail() {
        val email = _uiState.value.email.trim()

        if (email.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Sifre sifirlama baglantisi icin e-posta adresini yazmalisin.",
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "Sifre sifirlama e-postasi gonderiliyor.",
                    errorMessage = null,
                    successMessage = null
                )
            }

            authRepository.sendPasswordResetEmail(email)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            password = "",
                            confirmPassword = "",
                            errorMessage = null,
                            successMessage = "Sifre sifirlama baglantisi $email adresine gonderildi."
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            errorMessage = throwable.toUserFriendlyMessage("Sifre sifirlama e-postasi gonderilemedi."),
                            successMessage = null
                        )
                    }
                }
        }
    }

    fun resendVerificationEmail() {
        val state = _uiState.value
        val email = state.email.trim()

        if (email.isBlank() || state.password.length < 6) {
            _uiState.update {
                it.copy(
                    errorMessage = "Dogrulama e-postasini tekrar gondermek icin e-posta ve sifreni yazmalisin.",
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "Dogrulama e-postasi tekrar gonderiliyor.",
                    errorMessage = null,
                    successMessage = null
                )
            }

            authRepository.resendVerificationEmail(email, state.password)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            password = "",
                            confirmPassword = "",
                            errorMessage = null,
                            successMessage = "Dogrulama e-postasi $email adresine tekrar gonderildi.",
                            canResendVerificationEmail = false
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            errorMessage = throwable.toUserFriendlyMessage("Dogrulama e-postasi tekrar gonderilemedi."),
                            successMessage = null
                        )
                    }
                }
        }
    }

    fun acceptRequiredConsent() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "KVKK onayi kaydediliyor.",
                    errorMessage = null,
                    successMessage = null
                )
            }

            authRepository.acceptRequiredConsent()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            hasRequiredConsent = true,
                            errorMessage = null,
                            successMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            errorMessage = throwable.toUserFriendlyMessage("KVKK onayi kaydedilemedi."),
                            successMessage = null
                        )
                    }
                }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update {
            AuthUiState(email = it.email)
        }
    }

    private fun loadBackendSession() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "Backend kullanicisi kontrol ediliyor. Render servisi uykudaysa bekleyebilirsin.",
                    errorMessage = null,
                    successMessage = null
                )
            }

            authRepository.loadBackendSession()
                .onSuccess { session ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            isLoggedIn = true,
                            hasRequiredConsent = session.hasRequiredConsent,
                            backendUser = session.backendUser,
                            successMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadingMessage = null,
                            isLoggedIn = false,
                            hasRequiredConsent = false,
                            backendUser = null,
                            errorMessage = throwable.toUserFriendlyMessage("Backend kullanicisi alinamadi."),
                            successMessage = null,
                            canResendVerificationEmail = throwable is EmailNotVerifiedException
                        )
                    }
                }
        }
    }

    private suspend fun submitRegister(state: AuthUiState) {
        val email = state.email.trim()

        authRepository.register(email, state.password)
            .onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadingMessage = null,
                        isRegisterMode = false,
                        password = "",
                        confirmPassword = "",
                        errorMessage = null,
                        successMessage = "Dogrulama e-postasi $email adresine gonderildi. E-postani dogruladiktan sonra giris yapabilirsin.",
                        canResendVerificationEmail = false
                    )
                }
            }
            .onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadingMessage = null,
                        errorMessage = throwable.toUserFriendlyMessage("Kayit basarisiz oldu."),
                        successMessage = null,
                        canResendVerificationEmail = false
                    )
                }
            }
    }

    private suspend fun submitSignIn(state: AuthUiState) {
        authRepository.signIn(state.email.trim(), state.password)
            .onSuccess { session ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadingMessage = null,
                        isLoggedIn = true,
                        hasRequiredConsent = session.hasRequiredConsent,
                        backendUser = session.backendUser,
                        password = "",
                        confirmPassword = "",
                        errorMessage = null,
                        successMessage = null,
                        canResendVerificationEmail = false
                    )
                }
            }
            .onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadingMessage = null,
                        errorMessage = throwable.toUserFriendlyMessage("Giris basarisiz oldu."),
                        successMessage = null,
                        canResendVerificationEmail = throwable is EmailNotVerifiedException
                    )
                }
            }
    }

    private fun validate(state: AuthUiState): String? {
        if (state.email.isBlank()) {
            return "E-posta bos olamaz."
        }

        if (state.password.length < 6) {
            return "Sifre en az 6 karakter olmali."
        }

        if (state.isRegisterMode && state.password != state.confirmPassword) {
            return "Sifreler eslesmiyor."
        }

        return null
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val apiService = RetrofitClient.api
                val consentRepository = ConsentRepository(apiService)
                val repository = AuthRepository(
                    firebaseAuthManager = FirebaseAuthManager(),
                    apiService = apiService,
                    consentRepository = consentRepository
                )

                return AuthViewModel(repository) as T
            }
        }
    }
}
