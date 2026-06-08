package com.example.clinica_veterinaria.ui.mascota

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.model.MascotaDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.MascotaRepository
import com.example.clinica_veterinaria.ui.components.CrudUiState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MascotaViewModel(
    private val repository: MascotaRepository,
    private val isAdmin: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(CrudUiState<MascotaDto>())
    val uiState: StateFlow<CrudUiState<MascotaDto>> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    fun loadItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.list(1, _uiState.value.searchQuery.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(items = result.data.results, isLoading = false, hasNextPage = result.data.next != null, currentPage = 1)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun loadNextPage() {
        val s = _uiState.value; if (s.isLoadingMore || !s.hasNextPage) return
        viewModelScope.launch {
            _uiState.value = s.copy(isLoadingMore = true)
            val np = s.currentPage + 1
            when (val r = repository.list(np, s.searchQuery.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(items = _uiState.value.items + r.data.results, isLoadingMore = false, hasNextPage = r.data.next != null, currentPage = np)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoadingMore = false, error = r.message)
            }
        }
    }

    fun loadItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.get(id)) { is ApiResult.Success -> _uiState.value = _uiState.value.copy(currentItem = r.data, isLoading = false); is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message) }
        }
    }

    fun saveItem(item: MascotaDto, id: Int? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            val r = if (id != null) repository.update(id, item) else repository.create(item)
            when (r) { is ApiResult.Success -> _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Guardado"); is ApiResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, error = r.message) }
        }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.delete(id)) { is ApiResult.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Eliminado"); is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message) }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel(); searchJob = viewModelScope.launch { delay(300); loadItems() }
    }
    fun clearSuccess() { _uiState.value = _uiState.value.copy(successMessage = null) }

    class Factory(private val repository: MascotaRepository, private val isAdmin: Boolean) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T = MascotaViewModel(repository, isAdmin) as T
    }
}
