package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.FacturaCreateDto
import com.example.clinica_veterinaria.data.model.FacturaDto
import com.example.clinica_veterinaria.data.model.PaginatedResponse

class FacturaRepository : BaseRepository() {
    private val api = ApiClient.apiService

    suspend fun list(page: Int = 1, search: String? = null): ApiResult<PaginatedResponse<FacturaDto>> =
        apiCallPaginated { api.getFacturas(page, search) }

    suspend fun get(id: Int): ApiResult<FacturaDto> =
        apiCall { api.getFactura(id) }

    suspend fun create(item: FacturaCreateDto): ApiResult<FacturaDto> =
        apiCall { api.createFactura(item) }

    suspend fun update(id: Int, item: FacturaCreateDto): ApiResult<FacturaDto> =
        apiCall { api.updateFactura(id, item) }

    suspend fun delete(id: Int): ApiResult<Unit> =
        apiCall { api.deleteFactura(id) }

    suspend fun marcarPagada(id: Int): ApiResult<FacturaDto> =
        apiCall { api.marcarFacturaPagada(id) }

    suspend fun agregarServicio(id: Int, servicioId: Int): ApiResult<FacturaDto> =
        apiCall { api.agregarServicioFactura(id, mapOf("servicio_id" to servicioId, "cantidad" to 1)) }

    suspend fun agregarProducto(id: Int, nombre: String, precio: Double): ApiResult<FacturaDto> =
        apiCall { api.agregarServicioFactura(id, mapOf(
            "nombre_producto" to nombre,
            "precio_unitario" to precio,
            "cantidad" to 1
        )) }
}
