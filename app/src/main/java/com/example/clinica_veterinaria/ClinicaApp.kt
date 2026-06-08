package com.example.clinica_veterinaria

import android.app.Application
import com.example.clinica_veterinaria.data.api.ApiClient
import com.example.clinica_veterinaria.data.pref.TokenManager

class ClinicaApp : Application() {
    lateinit var tokenManager: TokenManager
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(this)
        ApiClient.init(tokenManager)
    }
}
