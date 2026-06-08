package com.example.clinica_veterinaria.ui.historial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.HistorialMedicoDto
import com.example.clinica_veterinaria.ui.components.*

@Composable
fun HistorialListScreen(vm: HistorialViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Historial Medico", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onAdd, onBack) { h ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(h.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Text("${h.mascotaDetalle?.nombre ?: ""} - ${h.veterinarioNombre ?: ""}", style = MaterialTheme.typography.titleSmall)
                Text("Fecha: ${h.fecha ?: ""}", style = MaterialTheme.typography.bodySmall)
                Text("Diagnostico: ${h.diagnostico.take(80)}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun HistorialDetailScreen(vm: HistorialViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Historial Medico", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { h ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mascota: ${h.mascotaDetalle?.nombre ?: ""}", style = MaterialTheme.typography.bodyLarge)
            Text("Veterinario: ${h.veterinarioNombre ?: ""}")
            Text("Fecha: ${h.fecha ?: ""}")
            Text("Diagnostico: ${h.diagnostico}", style = MaterialTheme.typography.bodyMedium)
            Text("Tratamiento: ${h.tratamiento}", style = MaterialTheme.typography.bodyMedium)
            Text("Observaciones: ${h.observaciones}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun HistorialFormScreen(vm: HistorialViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    val mascotas by vm.mascotasList.collectAsState()
    val veterinarios by vm.veterinariosList.collectAsState()
    val loadingMascotas by vm.loadingMascotas.collectAsState()
    val loadingVeterinarios by vm.loadingVeterinarios.collectAsState()

    var selectedMascotaId by remember { mutableStateOf<Int?>(null) }
    var selectedMascotaLabel by remember { mutableStateOf("") }
    var selectedVetId by remember { mutableStateOf<Int?>(null) }
    var selectedVetLabel by remember { mutableStateOf("") }
    var diagnostico by remember { mutableStateOf("") }
    var tratamiento by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadMascotas(); vm.loadVeterinarios() }
    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            selectedMascotaId = state.currentItem!!.mascota
            selectedMascotaLabel = state.currentItem!!.mascotaDetalle?.nombre ?: state.currentItem!!.mascota?.toString() ?: ""
            selectedVetId = state.currentItem!!.veterinario
            selectedVetLabel = state.currentItem!!.veterinarioNombre ?: state.currentItem!!.veterinario?.toString() ?: ""
            diagnostico = state.currentItem!!.diagnostico
            tratamiento = state.currentItem!!.tratamiento
            observaciones = state.currentItem!!.observaciones
        }
    }
    LaunchedEffect(state.successMessage) { if (state.successMessage != null) { vm.clearSuccess(); onBack() } }

    EntityFormScreen(
        title = if (id != null) "Editar Historial" else "Nuevo Historial",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { vm.saveItem(HistorialMedicoDto(mascota = selectedMascotaId, veterinario = selectedVetId, diagnostico = diagnostico, tratamiento = tratamiento, observaciones = observaciones), id) },
        onBack = onBack
    ) {
        SearchableSelector(
            label = "Mascota",
            selectedLabel = selectedMascotaLabel,
            items = mascotas,
            isLoading = loadingMascotas,
            onItemSelected = { selectedMascotaId = it.id; selectedMascotaLabel = it.label }
        )
        SearchableSelector(
            label = "Veterinario",
            selectedLabel = selectedVetLabel,
            items = veterinarios,
            isLoading = loadingVeterinarios,
            onItemSelected = { selectedVetId = it.id; selectedVetLabel = it.label }
        )
        OutlinedTextField(value = diagnostico, onValueChange = { diagnostico = it }, label = { Text("Diagnostico") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tratamiento, onValueChange = { tratamiento = it }, label = { Text("Tratamiento") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = observaciones, onValueChange = { observaciones = it }, label = { Text("Observaciones") }, modifier = Modifier.fillMaxWidth())
    }
}
