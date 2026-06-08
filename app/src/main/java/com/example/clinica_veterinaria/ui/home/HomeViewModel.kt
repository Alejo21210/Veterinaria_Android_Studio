package com.example.clinica_veterinaria.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.pref.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val username: String = "",
    val isStaff: Boolean = false
)

class HomeViewModel(tokenManager: TokenManager) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            tokenManager.username.collect { name ->
                _uiState.value = _uiState.value.copy(username = name ?: "")
            }
        }
        viewModelScope.launch {
            tokenManager.isStaff.collect { staff ->
                _uiState.value = _uiState.value.copy(isStaff = staff)
            }
        }
    }

    class Factory(private val tokenManager: TokenManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(tokenManager) as T
    }
}
