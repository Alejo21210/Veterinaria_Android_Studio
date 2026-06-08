package com.example.clinica_veterinaria.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(val username: String, val password: String)
data class RefreshRequest(val refresh: String)

data class AuthResponse(
    val access: String,
    val refresh: String,
    @SerializedName("user_id") val userId: Int,
    val username: String,
    val email: String,
    @SerializedName("is_staff") val isStaff: Boolean
)

data class TokenRefreshResponse(val access: String)

data class PaginatedResponse<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)

data class UserDto(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("first_name") val firstName: String = "",
    @SerializedName("last_name") val lastName: String = "",
    @SerializedName("is_staff") val isStaff: Boolean = false,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("date_joined") val dateJoined: String? = null,
    @SerializedName("num_facturas") val numFacturas: Int = 0
)

data class ClienteDto(
    val id: Int? = null,
    val cedula: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val username: String? = null,
    val email: String? = null,
    @SerializedName("first_name") val firstName: String? = null,
    @SerializedName("last_name") val lastName: String? = null,
    val telefono: String = "",
    val direccion: String = "",
    @SerializedName("num_mascotas") val numMascotas: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class MascotaDto(
    val id: Int? = null,
    val nombre: String = "",
    val especie: String = "",
    val raza: String = "",
    @SerializedName("fecha_nacimiento") val fechaNacimiento: String? = null,
    val edad: Int? = null,
    val peso: Double? = null,
    val cliente: Int? = null,
    @SerializedName("cliente_nombre") val clienteNombre: String? = null,
    @SerializedName("cliente_cedula") val clienteCedula: String = "",
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class VeterinarioDto(
    val id: Int? = null,
    val nombre: String = "",
    val especialidad: String = "",
    val telefono: String = "",
    val email: String = "",
    @SerializedName("horario_atencion") val horarioAtencion: String = "",
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("num_citas") val numCitas: Int? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class MascotaSummary(
    val id: Int,
    val nombre: String,
    val especie: String,
    val raza: String = "",
    @SerializedName("cliente_nombre") val clienteNombre: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class CitaDto(
    val id: Int? = null,
    val mascota: Int? = null,
    @SerializedName("mascota_detalle") val mascotaDetalle: MascotaSummary? = null,
    val veterinario: Int? = null,
    @SerializedName("veterinario_detalle") val veterinarioDetalle: VeterinarioDto? = null,
    val servicio: Int? = null,
    @SerializedName("servicio_nombre") val servicioNombre: String? = null,
    @SerializedName("servicio_precio") val servicioPrecio: Double? = null,
    val fecha: String = "",
    val hora: String = "",
    val motivo: String = "",
    val estado: String = "pendiente",
    val notas: String = "",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class HistorialMedicoDto(
    val id: Int? = null,
    val mascota: Int? = null,
    @SerializedName("mascota_detalle") val mascotaDetalle: MascotaSummary? = null,
    val veterinario: Int? = null,
    @SerializedName("veterinario_nombre") val veterinarioNombre: String? = null,
    val fecha: String? = null,
    val diagnostico: String = "",
    val tratamiento: String = "",
    val observaciones: String = ""
)

data class ServicioDto(
    val id: Int? = null,
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    @SerializedName("duracion_minutos") val duracionMinutos: Int = 30,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null
)

data class DetalleFacturaDto(
    val id: Int? = null,
    val servicio: ServicioDto? = null,
    @SerializedName("servicio_id") val servicioId: Int? = null,
    val cantidad: Int = 1,
    @SerializedName("precio_unitario") val precioUnitario: Double = 0.0,
    val subtotal: Double? = null,
    @SerializedName("nombre_producto") val nombreProducto: String? = null
)

data class FacturaDto(
    val id: Int? = null,
    val cliente: Int? = null,
    @SerializedName("cliente_nombre") val clienteNombre: String? = null,
    val detalles: List<DetalleFacturaDto>? = null,
    @SerializedName("num_servicios") val numServicios: Int? = null,
    val total: Double? = null,
    val pagada: Boolean = false,
    val fecha: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class FacturaCreateDto(
    val cliente: Int? = null,
    val pagada: Boolean = false
)
