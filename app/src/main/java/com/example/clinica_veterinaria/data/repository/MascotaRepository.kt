package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.MascotaDto
import com.example.clinica_veterinaria.data.model.PaginatedResponse

class MascotaRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<MascotaDto>> =
        apiCallPaginated { api.getMascotas(page, search) }

    suspend fun get(id: Int): ApiResult<MascotaDto> =
        apiCall { api.getMascota(id) }

    suspend fun create(item: MascotaDto): ApiResult<MascotaDto> =
        apiCall { api.createMascota(item) }

    suspend fun update(id: Int, item: MascotaDto): ApiResult<MascotaDto> =
        apiCall { api.updateMascota(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteMascota(id) }
}
