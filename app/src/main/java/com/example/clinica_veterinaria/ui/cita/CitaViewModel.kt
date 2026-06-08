package com.example.clinica_veterinaria.ui.cita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.clinica_veterinaria.data.model.CitaDto
import com.example.clinica_veterinaria.data.model.FacturaCreateDto
import com.example.clinica_veterinaria.data.model.MascotaDto
import com.example.clinica_veterinaria.data.model.VeterinarioDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.CitaRepository
import com.example.clinica_veterinaria.data.repository.FacturaRepository
import com.example.clinica_veterinaria.data.repository.MascotaRepository
import com.example.clinica_veterinaria.data.repository.VeterinarioRepository
import com.example.clinica_veterinaria.ui.components.CrudUiState
import com.example.clinica_veterinaria.ui.components.SelectItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CitaViewModel(
    private val citaRepository: CitaRepository,
    private val isAdmin: Boolean,
    private val mascotaRepository: MascotaRepository = MascotaRepository(),
    private val veterinarioRepository: VeterinarioRepository = VeterinarioRepository(),
    private val facturaRepository: FacturaRepository = FacturaRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrudUiState<CitaDto>())
    val uiState: StateFlow<CrudUiState<CitaDto>> = _uiState.asStateFlow()

    private val _mascotasList = MutableStateFlow<List<SelectItem>>(emptyList())
    val mascotasList: StateFlow<List<SelectItem>> = _mascotasList.asStateFlow()

    private val _mascotaClienteMap = MutableStateFlow<Map<Int, Int>>(emptyMap())

    private val _veterinariosList = MutableStateFlow<List<SelectItem>>(emptyList())
    val veterinariosList: StateFlow<List<SelectItem>> = _veterinariosList.asStateFlow()

    private val _veterinariosEspecialidad = MutableStateFlow<Map<Int, String>>(emptyMap())
    val veterinariosEspecialidad: StateFlow<Map<Int, String>> = _veterinariosEspecialidad.asStateFlow()

    private val _loadingMascotas = MutableStateFlow(false)
    val loadingMascotas: StateFlow<Boolean> = _loadingMascotas.asStateFlow()

    private val _loadingVeterinarios = MutableStateFlow(false)
    val loadingVeterinarios: StateFlow<Boolean> = _loadingVeterinarios.asStateFlow()

    private val _serviciosList = MutableStateFlow<List<SelectItem>>(emptyList())
    val serviciosList: StateFlow<List<SelectItem>> = _serviciosList.asStateFlow()

    private val _loadingServicios = MutableStateFlow(false)
    val loadingServicios: StateFlow<Boolean> = _loadingServicios.asStateFlow()

    private val _serviciosNombres = MutableStateFlow<Map<Int, String>>(emptyMap())
    val serviciosNombres: StateFlow<Map<Int, String>> = _serviciosNombres.asStateFlow()

    private var searchJob: Job? = null

    fun loadItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = citaRepository.list(1, _uiState.value.searchQuery.takeIf { it.isNotBlank() })) {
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
            when (val result = citaRepository.list(nextPage, state.searchQuery.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(
                    items = _uiState.value.items + result.data.results,
                    isLoadingMore = false, hasNextPage = result.data.next != null, currentPage = nextPage
                )
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoadingMore = false, error = result.message)
            }
        }
    }

    fun loadMascotas() {
        viewModelScope.launch {
            _loadingMascotas.value = true
            when (val result = mascotaRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> {
                    val mascotas = result.data.results
                    _mascotasList.value = mascotas.map {
                        SelectItem(it.id!!, "${it.nombre} (${it.clienteNombre ?: ""} - ${it.clienteCedula})")
                    }
                    _mascotaClienteMap.value = mascotas
                        .filter { it.id != null && it.cliente != null }
                        .associate { it.id!! to it.cliente!! }
                }
                is ApiResult.Error -> { /* silencio, el dropdown mostrara vacio */ }
            }
            _loadingMascotas.value = false
        }
    }

    fun loadVeterinarios() {
        viewModelScope.launch {
            _loadingVeterinarios.value = true
            when (val result = veterinarioRepository.list(page = 1, search = null)) {
                is ApiResult.Success -> {
                    val vets = result.data.results.filter { it.isActive }
                    _veterinariosList.value = vets
                        .map { SelectItem(it.id!!, "Dr. ${it.nombre} - ${it.especialidad}") }
                    _veterinariosEspecialidad.value = vets
                        .filter { it.id != null }
                        .associate { it.id!! to it.especialidad }
                }
                is ApiResult.Error -> { /* silencio */ }
            }
            _loadingVeterinarios.value = false
        }
    }

    fun loadServicios() {
        viewModelScope.launch {
            _loadingServicios.value = true
            val repo = com.example.clinica_veterinaria.data.repository.ServicioRepository()
            when (val result = repo.list(page = 1, search = null)) {
                is ApiResult.Success -> {
                    val servs = result.data.results.filter { it.isActive }
                    _serviciosList.value = servs
                        .map { SelectItem(it.id!!, "${it.nombre} - $${it.precio}") }
                    _serviciosNombres.value = servs
                        .filter { it.id != null }
                        .associate { it.id!! to it.nombre }
                }
                is ApiResult.Error -> { /* silencio */ }
            }
            _loadingServicios.value = false
        }
    }

    fun loadItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = citaRepository.get(id)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(currentItem = result.data, isLoading = false)
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun saveItem(item: CitaDto, id: Int? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            val result = if (id != null) citaRepository.update(id, item) else citaRepository.create(item)
            when (result) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false, successMessage = "Guardado")
                    if (id == null && item.servicio != null && item.mascota != null) {
                        val clienteId = _mascotaClienteMap.value[item.mascota]
                        if (clienteId != null) {
                            val fr = facturaRepository.create(FacturaCreateDto(cliente = clienteId))
                            if (fr is ApiResult.Success) {
                                val facturaId = fr.data.id
                                if (facturaId != null) {
                                    facturaRepository.agregarServicio(facturaId, item.servicio)
                                }
                            }
                        }
                    }
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isSaving = false, error = result.message)
            }
        }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = citaRepository.delete(id)) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Eliminado")
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
            }
        }
    }

    fun cambiarEstado(id: Int, estado: String) {
        viewModelScope.launch {
            when (val result = citaRepository.cambiarEstado(id, estado)) {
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
        private val repository: CitaRepository,
        private val isAdmin: Boolean
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CitaViewModel(repository, isAdmin) as T
    }
}