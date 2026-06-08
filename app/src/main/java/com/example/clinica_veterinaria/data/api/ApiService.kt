package com.example.clinica_veterinaria.data.api

import com.example.clinica_veterinaria.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/token/refresh/")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<TokenRefreshResponse>

    @GET("users/")
    suspend fun getUsers(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<UserDto>>

    @GET("users/{id}/")
    suspend fun getUser(@Path("id") id: Int): Response<UserDto>

    @GET("users/profile/")
    suspend fun getProfile(): Response<UserDto>

    @GET("clientes/")
    suspend fun getClientes(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<ClienteDto>>

    @GET("clientes/{id}/")
    suspend fun getCliente(@Path("id") id: Int): Response<ClienteDto>

    @POST("clientes/")
    suspend fun createCliente(@Body cliente: ClienteDto): Response<ClienteDto>

    @PATCH("clientes/{id}/")
    suspend fun updateCliente(@Path("id") id: Int, @Body cliente: ClienteDto): Response<ClienteDto>

    @DELETE("clientes/{id}/")
    suspend fun deleteCliente(@Path("id") id: Int): Response<Unit>

    @GET("mascotas/")
    suspend fun getMascotas(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<MascotaDto>>

    @GET("mascotas/{id}/")
    suspend fun getMascota(@Path("id") id: Int): Response<MascotaDto>

    @POST("mascotas/")
    suspend fun createMascota(@Body mascota: MascotaDto): Response<MascotaDto>

    @PATCH("mascotas/{id}/")
    suspend fun updateMascota(@Path("id") id: Int, @Body mascota: MascotaDto): Response<MascotaDto>

    @DELETE("mascotas/{id}/")
    suspend fun deleteMascota(@Path("id") id: Int): Response<Unit>

    @GET("veterinarios/")
    suspend fun getVeterinarios(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<VeterinarioDto>>

    @GET("veterinarios/{id}/")
    suspend fun getVeterinario(@Path("id") id: Int): Response<VeterinarioDto>

    @POST("veterinarios/")
    suspend fun createVeterinario(@Body vet: VeterinarioDto): Response<VeterinarioDto>

    @PATCH("veterinarios/{id}/")
    suspend fun updateVeterinario(@Path("id") id: Int, @Body vet: VeterinarioDto): Response<VeterinarioDto>

    @DELETE("veterinarios/{id}/")
    suspend fun deleteVeterinario(@Path("id") id: Int): Response<Unit>

    @GET("citas/")
    suspend fun getCitas(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<CitaDto>>

    @GET("citas/{id}/")
    suspend fun getCita(@Path("id") id: Int): Response<CitaDto>

    @POST("citas/")
    suspend fun createCita(@Body cita: CitaDto): Response<CitaDto>

    @PATCH("citas/{id}/")
    suspend fun updateCita(@Path("id") id: Int, @Body cita: CitaDto): Response<CitaDto>

    @DELETE("citas/{id}/")
    suspend fun deleteCita(@Path("id") id: Int): Response<Unit>

    @POST("citas/{id}/cambiar-estado/")
    suspend fun cambiarEstadoCita(@Path("id") id: Int, @Body estado: Map<String, String>): Response<CitaDto>

    @GET("historial/")
    suspend fun getHistorial(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<HistorialMedicoDto>>

    @GET("historial/{id}/")
    suspend fun getHistorialItem(@Path("id") id: Int): Response<HistorialMedicoDto>

    @POST("historial/")
    suspend fun createHistorial(@Body item: HistorialMedicoDto): Response<HistorialMedicoDto>

    @PATCH("historial/{id}/")
    suspend fun updateHistorial(@Path("id") id: Int, @Body item: HistorialMedicoDto): Response<HistorialMedicoDto>

    @DELETE("historial/{id}/")
    suspend fun deleteHistorial(@Path("id") id: Int): Response<Unit>

    @GET("servicios/")
    suspend fun getServicios(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<ServicioDto>>

    @GET("servicios/{id}/")
    suspend fun getServicio(@Path("id") id: Int): Response<ServicioDto>

    @POST("servicios/")
    suspend fun createServicio(@Body servicio: ServicioDto): Response<ServicioDto>

    @PATCH("servicios/{id}/")
    suspend fun updateServicio(@Path("id") id: Int, @Body servicio: ServicioDto): Response<ServicioDto>

    @DELETE("servicios/{id}/")
    suspend fun deleteServicio(@Path("id") id: Int): Response<Unit>

    @GET("facturas/")
    suspend fun getFacturas(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<PaginatedResponse<FacturaDto>>

    @GET("facturas/{id}/")
    suspend fun getFactura(@Path("id") id: Int): Response<FacturaDto>

    @POST("facturas/")
    suspend fun createFactura(@Body factura: FacturaCreateDto): Response<FacturaDto>

    @PATCH("facturas/{id}/")
    suspend fun updateFactura(@Path("id") id: Int, @Body factura: FacturaCreateDto): Response<FacturaDto>

    @DELETE("facturas/{id}/")
    suspend fun deleteFactura(@Path("id") id: Int): Response<Unit>

    @POST("facturas/{id}/marcar-pagada/")
    suspend fun marcarFacturaPagada(@Path("id") id: Int): Response<FacturaDto>

    @POST("facturas/{id}/agregar-servicio/")
    suspend fun agregarServicioFactura(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any>): Response<FacturaDto>
}
