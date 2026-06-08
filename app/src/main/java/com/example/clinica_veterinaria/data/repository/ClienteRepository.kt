package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.ClienteDto
import com.example.clinica_veterinaria.data.model.PaginatedResponse

class ClienteRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<ClienteDto>> =
        apiCallPaginated { api.getClientes(page, search) }

    suspend fun get(id: Int): ApiResult<ClienteDto> =
        apiCall { api.getCliente(id) }

    suspend fun create(item: ClienteDto): ApiResult<ClienteDto> =
        apiCall { api.createCliente(item) }

    suspend fun update(id: Int, item: ClienteDto): ApiResult<ClienteDto> =
        apiCall { api.updateCliente(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteCliente(id) }
}
