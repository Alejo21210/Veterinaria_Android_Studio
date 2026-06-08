package com.example.clinica_veterinaria.ui.cliente

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.ClienteDto
import com.example.clinica_veterinaria.ui.components.EntityFormScreen
import com.example.clinica_veterinaria.ui.components.EntityListScreen

@Composable
fun ClienteListScreen(viewModel: ClienteViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadItems() }

    EntityListScreen(
        title = "Clientes",
        isAdmin = isAdmin,
        uiState = state,
        searchQuery = state.searchQuery,
        onSearchChange = viewModel::onSearchChange,
        onRefresh = viewModel::loadItems,
        onLoadNextPage = viewModel::loadNextPage,
        onItemClick = { onItemClick(it.id!!) },
        onAddClick = onAdd,
        onBack = onBack
    ) { cliente ->
        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(cliente.id!!) }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("${cliente.nombre} ${cliente.apellido}".trim(), style = MaterialTheme.typography.titleSmall)
                Text("Cedula: ${cliente.cedula}", style = MaterialTheme.typography.bodySmall)
                Text("Tel: ${cliente.telefono}", style = MaterialTheme.typography.bodySmall)
                Text("Mascotas: ${cliente.numMascotas ?: 0}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ClienteDetailScreen(viewModel: ClienteViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(id) { viewModel.loadItem(id) }

    com.example.clinica_veterinaria.ui.components.EntityDetailScreen(
        title = "Cliente",
        item = state.currentItem,
        isLoading = state.isLoading,
        error = state.error,
        isAdmin = isAdmin,
        onEdit = { onEdit(id) },
        onDelete = { viewModel.deleteItem(id) },
        onBack = onBack,
        onRetry = { viewModel.loadItem(id) }
    ) { item ->
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${item.nombre} ${item.apellido}".trim(), style = MaterialTheme.typography.titleMedium)
            Text("Cedula: ${item.cedula}", style = MaterialTheme.typography.bodyMedium)
            Text("Telefono: ${item.telefono}", style = MaterialTheme.typography.bodyMedium)
            Text("Direccion: ${item.direccion}", style = MaterialTheme.typography.bodyMedium)
            Text("Mascotas: ${item.numMascotas}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun ClienteFormScreen(viewModel: ClienteViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var cedula by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }

    LaunchedEffect(id) {
        if (id != null) {
            viewModel.loadItem(id)
        }
    }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            cedula = state.currentItem!!.cedula
            nombre = state.currentItem!!.nombre
            apellido = state.currentItem!!.apellido
            telefono = state.currentItem!!.telefono
            direccion = state.currentItem!!.direccion
        }
    }
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            viewModel.clearSuccess()
            onBack()
        }
    }

    EntityFormScreen(
        title = if (id != null) "Editar Cliente" else "Nuevo Cliente",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { viewModel.saveItem(ClienteDto(cedula = cedula, nombre = nombre, apellido = apellido, telefono = telefono, direccion = direccion), id) },
        onBack = onBack
    ) {
        OutlinedTextField(value = cedula, onValueChange = { cedula = it.filter { c -> c.isDigit() }.take(10) }, label = { Text("Cedula") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = telefono, onValueChange = { telefono = it.filter { c -> c.isDigit() }.take(10) }, label = { Text("Telefono") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Direccion") }, modifier = Modifier.fillMaxWidth())
    }
}
