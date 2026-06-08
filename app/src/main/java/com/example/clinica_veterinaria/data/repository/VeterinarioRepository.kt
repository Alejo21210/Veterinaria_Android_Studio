package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.PaginatedResponse
import com.example.clinica_veterinaria.data.model.VeterinarioDto

class VeterinarioRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<VeterinarioDto>> =
        apiCallPaginated { api.getVeterinarios(page, search) }

    suspend fun get(id: Int): ApiResult<VeterinarioDto> =
        apiCall { api.getVeterinario(id) }

    suspend fun create(item: VeterinarioDto): ApiResult<VeterinarioDto> =
        apiCall { api.createVeterinario(item) }

    suspend fun update(id: Int, item: VeterinarioDto): ApiResult<VeterinarioDto> =
        apiCall { api.updateVeterinario(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteVeterinario(id) }
}
