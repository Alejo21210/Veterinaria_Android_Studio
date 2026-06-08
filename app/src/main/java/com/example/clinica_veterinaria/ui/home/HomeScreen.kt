package com.example.clinica_veterinaria.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class MenuItem(val label: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel, onNavigate: (String) -> Unit, onLogout: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    val menuItems = listOf(
        MenuItem("Clientes", Icons.Default.People, "clientes"),
        MenuItem("Mascotas", Icons.Default.Pets, "mascotas"),
        MenuItem("Veterinarios", Icons.Default.LocalHospital, "veterinarios"),
        MenuItem("Citas", Icons.Default.CalendarMonth, "citas"),
        MenuItem("Historial Medico", Icons.Default.MedicalServices, "historial"),
        MenuItem("Facturas", Icons.Default.Receipt, "facturas"),
    )
    val adminItems = if (state.isStaff) listOf(
        MenuItem("Gestionar Tipos", Icons.Default.MiscellaneousServices, "gestionar_tipos"),
    ) else emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clinica Veterinaria") },
                actions = {
                    Text("${state.username}${if (state.isStaff) " (Admin)" else ""}",
                        style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesion")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Selecciona una entidad:",
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))

            menuItems.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEach { item ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                                .clickable { onNavigate(item.route) },
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(item.icon, contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                Text(item.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f).padding(4.dp))
                }
            }

            if (adminItems.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Admin", style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(4.dp))
                adminItems.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(4.dp)
                                    .clickable { onNavigate(item.route) },
                                elevation = CardDefaults.cardElevation(4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(item.icon, contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.height(8.dp))
                                    Text(item.label, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f).padding(4.dp))
                    }
                }
            }
        }
    }
}
