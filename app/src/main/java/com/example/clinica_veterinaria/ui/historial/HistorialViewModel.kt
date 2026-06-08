package com.example.clinica_veterinaria.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.model.HistorialMedicoDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.HistorialRepository
import com.example.clinica_veterinaria.ui.components.CrudUiState
import com.example.clinica_veterinaria.ui.components.SelectItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistorialViewModel(
    private val repository: HistorialRepository,
    private val isAdmin: Boolean,
    private val mascotaRepository: com.example.clinica_veterinaria.data.repository.MascotaRepository = com.example.clinica_veterinaria.data.repository.MascotaRepository(),
    private val veterinarioRepository: com.example.clinica_veterinaria.data.repository.VeterinarioRepository = com.example.clinica_veterinaria.data.repository.VeterinarioRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrudUiState<HistorialMedicoDto>())
    val uiState: StateFlow<CrudUiState<HistorialMedicoDto>> = _uiState.asStateFlow()

    private val _mascotasList = MutableStateFlow<List<SelectItem>>(emptyList())
    val mascotasList: StateFlow<List<SelectItem>> = _mascotasList.asStateFlow()

    private val _veterinariosList = MutableStateFlow<List<SelectItem>>(emptyList())
    val veterinariosList: StateFlow<List<SelectItem>> = _veterinariosList.asStateFlow()

    private val _loadingMascotas = MutableStateFlow(false)
    val loadingMascotas: StateFlow<Boolean> = _loadingMascotas.asStateFlow()

    private val _loadingVeterinarios = MutableStateFlow(false)
    val loadingVeterinarios: StateFlow<Boolean> = _loadingVeterinarios.asStateFlow()

    private var searchJob: Job? = null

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

    fun saveItem(item: HistorialMedicoDto, id: Int? = null) {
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
        searchJob = viewModelScope.launch { delay(300); loadItems() }
    }

    fun loadMascotas() {
        viewModelScope.launch {
            _loadingMascotas.value = true
            when (val result = mascotaRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> _mascotasList.value = result.data.results.map {
                    SelectItem(it.id!!, "${it.nombre} (${it.clienteNombre ?: ""} - ${it.clienteCedula})")
                }
                is ApiResult.Error -> { }
            }
            _loadingMascotas.value = false
        }
    }

    fun loadVeterinarios() {
        viewModelScope.launch {
            _loadingVeterinarios.value = true
            when (val result = veterinarioRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> _veterinariosList.value = result.data.results
                    .filter { it.isActive }
                    .map { SelectItem(it.id!!, "Dr. ${it.nombre} - ${it.especialidad}") }
                is ApiResult.Error -> { }
            }
            _loadingVeterinarios.value = false
        }
    }

    fun clearSuccess() { _uiState.value = _uiState.value.copy(successMessage = null) }

    class Factory(
        private val repository: HistorialRepository,
        private val isAdmin: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HistorialViewModel(repository, isAdmin) as T
    }
}
