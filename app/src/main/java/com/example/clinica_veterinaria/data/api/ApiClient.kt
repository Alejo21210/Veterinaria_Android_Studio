package com.example.clinica_veterinaria.data.api

import com.example.clinica_veterinaria.data.pref.TokenManager
import com.google.gson.*
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

object ApiClient {

    const val BASE_URL = "https://martinez-veterinaria.uaeftt-ute.site/api/"

    private var tokenManager: TokenManager? = null

    fun init(tokenManager: TokenManager) {
        this.tokenManager = tokenManager
    }

    private val authInterceptor = Interceptor { chain ->
        val token = runBlocking { tokenManager?.getAccessToken() }
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private class DoubleAdapter : JsonDeserializer<Double> {
        override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Double? {
            if (json.isJsonNull) return null
            if (json.isJsonPrimitive) {
                val primitive = json.asJsonPrimitive
                if (primitive.isNumber) return primitive.asDouble
                if (primitive.isString) {
                    val s = primitive.asString
                    if (s.isBlank()) return null
                    return s.toDoubleOrNull() ?: 0.0
                }
            }
            return null
        }
    }

    private val gson = GsonBuilder()
        .registerTypeAdapter(Double::class.java, DoubleAdapter())
        .create()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
