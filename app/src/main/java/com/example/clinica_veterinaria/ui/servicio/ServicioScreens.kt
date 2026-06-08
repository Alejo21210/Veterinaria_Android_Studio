package com.example.clinica_veterinaria.ui.servicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.ServicioDto
import com.example.clinica_veterinaria.ui.components.*

@Composable
fun ServicioListScreen(vm: ServicioViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Servicios", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onAdd, onBack) { sv ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(sv.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Text(sv.nombre, style = MaterialTheme.typography.titleSmall)
                Text("Precio: $${sv.precio}", style = MaterialTheme.typography.bodySmall)
                Text("Duracion: ${sv.duracionMinutos} min", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ServicioDetailScreen(vm: ServicioViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Servicio", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { sv ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(sv.nombre, style = MaterialTheme.typography.bodyLarge)
            Text("Precio: $${sv.precio}")
            Text("Duracion: ${sv.duracionMinutos} min")
            Text("Descripcion: ${sv.descripcion}")
            Text("Activo: ${if (sv.isActive) "Si" else "No"}")
        }
    }
}

@Composable
fun ServicioFormScreen(vm: ServicioViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var duracion by remember { mutableStateOf("30") }

    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            nombre = state.currentItem!!.nombre
            descripcion = state.currentItem!!.descripcion
            precio = state.currentItem!!.precio.toString()
            duracion = state.currentItem!!.duracionMinutos.toString()
        }
    }
    LaunchedEffect(state.successMessage) { if (state.successMessage != null) { vm.clearSuccess(); onBack() } }

    EntityFormScreen(
        title = if (id != null) "Editar Servicio" else "Nuevo Servicio",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { vm.saveItem(ServicioDto(nombre = nombre, descripcion = descripcion, precio = precio.toDoubleOrNull() ?: 0.0, duracionMinutos = duracion.toIntOrNull() ?: 30), id) },
        onBack = onBack
    ) {
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripcion") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = precio, onValueChange = { precio = it.filter { c -> c.isDigit() || c == '.' }.let { if (it.count { x -> x == '.' } > 1) it.dropLast(1) else it } }, label = { Text("Precio") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = duracion, onValueChange = { duracion = it.filter { c -> c.isDigit() } }, label = { Text("Duracion (minutos)") }, modifier = Modifier.fillMaxWidth())
    }
}
