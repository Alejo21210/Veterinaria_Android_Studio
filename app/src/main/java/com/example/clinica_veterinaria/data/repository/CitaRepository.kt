package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.CitaDto
import com.example.clinica_veterinaria.data.model.PaginatedResponse

class CitaRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<CitaDto>> =
        apiCallPaginated { api.getCitas(page, search) }

    suspend fun get(id: Int): ApiResult<CitaDto> =
        apiCall { api.getCita(id) }

    suspend fun create(item: CitaDto): ApiResult<CitaDto> =
        apiCall { api.createCita(item) }

    suspend fun update(id: Int, item: CitaDto): ApiResult<CitaDto> =
        apiCall { api.updateCita(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteCita(id) }

    suspend fun cambiarEstado(id: Int, estado: String): ApiResult<CitaDto> =
        apiCall { api.cambiarEstadoCita(id, mapOf("estado" to estado)) }
}
