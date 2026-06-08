package com.example.clinica_veterinaria.ui.veterinario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.model.VeterinarioDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.VeterinarioRepository
import com.example.clinica_veterinaria.ui.components.CrudUiState
import com.example.clinica_veterinaria.ui.components.SelectItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VeterinarioViewModel(
    private val repository: VeterinarioRepository,
    private val isAdmin: Boolean,
    private val servicioRepository: com.example.clinica_veterinaria.data.repository.ServicioRepository = com.example.clinica_veterinaria.data.repository.ServicioRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrudUiState<VeterinarioDto>())
    val uiState: StateFlow<CrudUiState<VeterinarioDto>> = _uiState.asStateFlow()

    private val _serviciosList = MutableStateFlow<List<SelectItem>>(emptyList())
    val serviciosList: StateFlow<List<SelectItem>> = _serviciosList.asStateFlow()

    private val _loadingServicios = MutableStateFlow(false)
    val loadingServicios: StateFlow<Boolean> = _loadingServicios.asStateFlow()

    private var searchJob: Job? = null

    fun loadServicios() {
        viewModelScope.launch {
            _loadingServicios.value = true
            when (val result = servicioRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> _serviciosList.value = result.data.results
                    .filter { it.isActive }
                    .map { SelectItem(it.id!!, it.nombre) }
                is ApiResult.Error -> { }
            }
            _loadingServicios.value = false
        }
    }

    fun loadItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.list(1, _uiState.value.searchQuery.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(
                    items = result.data.results, isLoading = false,
                    hasNextPage = result.data.next != null, currentPage = 1
                )
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasNextPage) return
        viewModelScope.launch {
            _uiState.value = state.copy(isLoadingMore = true)
            val nextPage = state.currentPage + 1
            when (val result = repository.list(nextPage, state.searchQuery.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(
                    items = _uiState.value.items + result.data.results,
                    isLoadingMore = false, hasNextPage = result.data.next != null, currentPage = nextPage
                )
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoadingMore = false, error = result.message)
            }
        }
    }

    fun loadItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.get(id)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(currentItem = result.data, isLoading = false)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun saveItem(item: VeterinarioDto, id: Int? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            val result = if (id != null) repository.update(id, item) else repository.create(item)
            when (result) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Guardado")
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, error = result.message)
            }
        }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Eliminado")
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadItems()
        }
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    class Factory(
        private val repository: VeterinarioRepository,
        private val isAdmin: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            VeterinarioViewModel(repository, isAdmin) as T
    }
}
