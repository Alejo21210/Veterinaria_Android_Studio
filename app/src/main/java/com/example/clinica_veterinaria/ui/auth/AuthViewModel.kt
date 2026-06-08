package com.example.clinica_veterinaria.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.pref.TokenManager
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
    val isStaff: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            tokenManager.accessToken.collect { token ->
                if (token != null) {
                    _uiState.value = _uiState.value.copy(
                        isLoggedIn = true,
                        isStaff = tokenManager.isStaff.first()
                    )
                }
            }
        }
    }

    fun onUsernameChange(value: String) { _uiState.value = _uiState.value.copy(username = value) }
    fun onPasswordChange(value: String) { _uiState.value = _uiState.value.copy(password = value) }
    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }

    fun login() {
        val state = _uiState.value
        if (state.username.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Ingresa usuario y contraseña")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = authRepository.login(state.username, state.password)) {
                is ApiResult.Success -> {
                    tokenManager.saveTokens(
                        result.data.access,
                        result.data.refresh,
                        result.data.username,
                        result.data.isStaff,
                        result.data.userId
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        isStaff = result.data.isStaff
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearSession()
            _uiState.value = LoginUiState()
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val tokenManager: TokenManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(authRepository, tokenManager) as T
    }
}
