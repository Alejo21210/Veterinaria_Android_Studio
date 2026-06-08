package com.example.clinica_veterinaria.ui.factura

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.model.FacturaCreateDto
import com.example.clinica_veterinaria.data.model.FacturaDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.ClienteRepository
import com.example.clinica_veterinaria.data.repository.FacturaRepository
import com.example.clinica_veterinaria.ui.components.CrudUiState
import com.example.clinica_veterinaria.ui.components.SelectItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FacturaViewModel(
    private val repository: FacturaRepository,
    private val isAdmin: Boolean,
    private val clienteRepository: ClienteRepository = ClienteRepository()
) : ViewModel() {

    private val _clientesList = MutableStateFlow<List<SelectItem>>(emptyList())
    val clientesList: StateFlow<List<SelectItem>> = _clientesList.asStateFlow()

    private val _loadingClientes = MutableStateFlow(false)
    val loadingClientes: StateFlow<Boolean> = _loadingClientes.asStateFlow()

    private val _uiState = MutableStateFlow(CrudUiState<FacturaDto>())
    val uiState: StateFlow<CrudUiState<FacturaDto>> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    fun agregarProducto(facturaId: Int, nombre: String, precio: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            when (val result = repository.agregarProducto(facturaId, nombre, precio)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Producto agregado")
                    loadItem(facturaId)
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, error = result.message)
            }
        }
    }

    fun loadClientes() {
        viewModelScope.launch {
            _loadingClientes.value = true
            when (val result = clienteRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> _clientesList.value = result.data.results.map {
                    val name = "${it.nombre} ${it.apellido}".trim().ifEmpty { it.username ?: "" }
                    SelectItem(it.id!!, "$name - ${it.cedula}")
                }
                is ApiResult.Error -> { /* silencio */ }
            }
            _loadingClientes.value = false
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

    fun saveItem(item: FacturaCreateDto, id: Int? = null) {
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

    fun marcarPagada(id: Int) {
        viewModelScope.launch {
            when (val result = repository.marcarPagada(id)) {
                is ApiResult.Success -> loadItem(id)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(error = result.message)
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(300); loadItems() }
    }

    fun clearSuccess() { _uiState.value = _uiState.value.copy(successMessage = null) }

    class Factory(
        private val repository: FacturaRepository,
        private val isAdmin: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FacturaViewModel(repository, isAdmin) as T
    }
}
