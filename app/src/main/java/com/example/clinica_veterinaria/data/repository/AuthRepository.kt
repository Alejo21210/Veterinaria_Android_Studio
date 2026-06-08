package com.example.clinica_veterinaria.data.repository

import android.content.Context
import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.model.*
import com.google.gson.Gson
import retrofit2.Response

class AuthRepository(private val context: Context) {

    private val api = ApiClient.apiService

    suspend fun login(username: String, password: String): ApiResult<AuthResponse> = apiCall {
        api.login(LoginRequest(username, password))
    }

    suspend fun refreshToken(token: String): ApiResult<TokenRefreshResponse> = apiCall {
        api.refreshToken(RefreshRequest(token))
    }

    suspend fun getProfile(): ApiResult<UserDto> = apiCall {
        api.getProfile()
    }

    private suspend fun <T> apiCall(call: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                ApiResult.Success(response.body()!!)
            } else {
                val errorBody = response.errorBody()?.string()
                val message = parseError(errorBody, response.code())
                ApiResult.Error(message, response.code())
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Error de conexión")
        }
    }

    private fun parseError(errorBody: String?, code: Int): String {
        return when (code) {
            400 -> {
                try {
                    val errorMap = Gson().fromJson(errorBody, Map::class.java)
                    errorMap.values.joinToString("\n") { it.toString() }
                } catch (_: Exception) {
                    "Datos inválidos"
                }
            }
            401 -> "Usuario o contraseña incorrectos"
            403 -> "No tienes permisos para esta acción"
            404 -> "Recurso no encontrado"
            500 -> "Error interno del servidor"
            else -> "Error $code: ${errorBody ?: "Desconocido"}"
        }
    }
}
