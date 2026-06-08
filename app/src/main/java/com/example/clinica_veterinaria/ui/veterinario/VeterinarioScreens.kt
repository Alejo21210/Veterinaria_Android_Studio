package com.example.clinica_veterinaria.ui.veterinario

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.VeterinarioDto
import com.example.clinica_veterinaria.ui.components.*

@Composable
fun VeterinarioListScreen(vm: VeterinarioViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Veterinarios", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onAdd, onBack) { v ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(v.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(v.nombre, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    if (v.isActive) {
                        Text("Activo", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    } else {
                        Text("Inactivo", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(v.especialidad, style = MaterialTheme.typography.bodySmall)
                Text(v.email, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun VeterinarioDetailScreen(vm: VeterinarioViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Veterinario", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { v ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Nombre: ${v.nombre}", style = MaterialTheme.typography.bodyLarge)
            Text("Especialidad: ${v.especialidad}")
            Text("Telefono: ${v.telefono}")
            Text("Email: ${v.email}")
            Text("Horario: ${v.horarioAtencion}")
            Text("Citas: ${v.numCitas ?: 0}")
            Text("Estado: ${if (v.isActive) "Activo" else "Inactivo"}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeterinarioFormScreen(vm: VeterinarioViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var especialidad by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var horario by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }
    var expandedEspecialidad by remember { mutableStateOf(false) }
    val especialidades = listOf(
        "Medico Veterinario General",
        "Cirujano Veterinario",
        "Medico Veterinario de Urgencias",
        "Patologo Clinico Veterinario"
    )

    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            nombre = state.currentItem!!.nombre
            especialidad = state.currentItem!!.especialidad
            telefono = state.currentItem!!.telefono
            email = state.currentItem!!.email
            horario = state.currentItem!!.horarioAtencion
            isActive = state.currentItem!!.isActive
        }
    }
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            vm.clearSuccess()
            onBack()
        }
    }

    EntityFormScreen(
        title = if (id != null) "Editar Veterinario" else "Nuevo Veterinario",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { vm.saveItem(VeterinarioDto(nombre = nombre, especialidad = especialidad, telefono = telefono, email = email, horarioAtencion = horario, isActive = isActive), id) },
        onBack = onBack
    ) {
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        ExposedDropdownMenuBox(expanded = expandedEspecialidad, onExpandedChange = { expandedEspecialidad = it }) {
            OutlinedTextField(
                value = especialidad,
                onValueChange = {},
                label = { Text("Especialidad") },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                singleLine = true,
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEspecialidad) }
            )
            ExposedDropdownMenu(expanded = expandedEspecialidad, onDismissRequest = { expandedEspecialidad = false }) {
                especialidades.forEach { esp ->
                    DropdownMenuItem(
                        text = { Text(esp) },
                        onClick = { especialidad = esp; expandedEspecialidad = false }
                    )
                }
            }
        }
        OutlinedTextField(value = telefono, onValueChange = { telefono = it.filter { it.isDigit() }.take(10) }, label = { Text("Telefono") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = horario, onValueChange = { horario = it }, label = { Text("Horario de Atencion") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Activo / Disponible", modifier = Modifier.weight(1f))
            Switch(checked = isActive, onCheckedChange = { isActive = it })
        }
    }
}