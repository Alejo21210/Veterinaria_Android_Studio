package com.example.clinica_veterinaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.clinica_veterinaria.data.repository.AuthRepository
import com.example.clinica_veterinaria.ui.auth.AuthViewModel
import com.example.clinica_veterinaria.ui.navigation.AppNavigation
import com.example.clinica_veterinaria.ui.theme.Clinica_VeterinariaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ClinicaApp
        setContent {
            Clinica_VeterinariaTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val authViewModel = remember {
                        AuthViewModel(AuthRepository(this@MainActivity), app.tokenManager)
                    }
                    AppNavigation(navController = navController, tokenManager = app.tokenManager, authViewModel = authViewModel)
                }
            }
        }
    }
}
