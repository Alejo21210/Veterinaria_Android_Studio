package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.HistorialMedicoDto
import com.example.clinica_veterinaria.data.model.PaginatedResponse

class HistorialRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<HistorialMedicoDto>> =
        apiCallPaginated { api.getHistorial(page, search) }

    suspend fun get(id: Int): ApiResult<HistorialMedicoDto> =
        apiCall { api.getHistorialItem(id) }

    suspend fun create(item: HistorialMedicoDto): ApiResult<HistorialMedicoDto> =
        apiCall { api.createHistorial(item) }

    suspend fun update(id: Int, item: HistorialMedicoDto): ApiResult<HistorialMedicoDto> =
        apiCall { api.updateHistorial(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteHistorial(id) }
}
