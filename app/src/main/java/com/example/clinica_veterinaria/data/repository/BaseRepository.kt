package com.example.clinica_veterinaria.data.repository

import com.example.clinica_veterinaria.data.model.PaginatedResponse
import com.google.gson.Gson
import retrofit2.Response

abstract class BaseRepository {

    protected suspend fun <T> apiCall(call: suspend () -> Response<T>): ApiResult<T> {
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

    protected suspend fun <T> apiCallPaginated(call: suspend () -> Response<PaginatedResponse<T>>): ApiResult<PaginatedResponse<T>> {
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
            400 -> try {
                val errorMap = Gson().fromJson(errorBody, Map::class.java)
                errorMap.values.joinToString("\n") { it.toString() }
            } catch (_: Exception) { "Datos inválidos" }
            401 -> "Token inválido o vencido. Inicia sesión nuevamente"
            403 -> "No tienes permisos para esta acción"
            404 -> "Recurso no encontrado"
            500 -> "Error interno del servidor"
            else -> "Error $code: ${errorBody ?: "Desconocido"}"
        }
    }
}
