package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.PaginatedResponse
import com.example.clinica_veterinaria.data.model.ServicioDto

class ServicioRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<ServicioDto>> =
        apiCallPaginated { api.getServicios(page, search) }

    suspend fun get(id: Int): ApiResult<ServicioDto> =
        apiCall { api.getServicio(id) }

    suspend fun create(item: ServicioDto): ApiResult<ServicioDto> =
        apiCall { api.createServicio(item) }

    suspend fun update(id: Int, item: ServicioDto): ApiResult<ServicioDto> =
        apiCall { api.updateServicio(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteServicio(id) }
}
