package com.example.clinica_veterinaria.ui.cita

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.CitaDto
import com.example.clinica_veterinaria.ui.components.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

@Composable
fun CitaListScreen(vm: CitaViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Citas", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onAdd, onBack) { c ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(c.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Text("${c.mascotaDetalle?.nombre ?: ""} - Dr. ${c.veterinarioDetalle?.nombre ?: ""}", style = MaterialTheme.typography.titleSmall)
                Text("${c.fecha} ${c.hora}", style = MaterialTheme.typography.bodySmall)
                Text("Estado: ${c.estado}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun CitaDetailScreen(vm: CitaViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Cita", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { c ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mascota: ${c.mascotaDetalle?.nombre ?: ""}", style = MaterialTheme.typography.bodyLarge)
            Text("Veterinario: ${c.veterinarioDetalle?.nombre ?: ""}")
            Text("Tipo Consulta: ${c.servicioNombre ?: c.motivo}", style = MaterialTheme.typography.bodyLarge)
            if (c.servicioPrecio != null) Text("Precio: $${c.servicioPrecio}", style = MaterialTheme.typography.bodyMedium)
            Text("Fecha: ${c.fecha} ${c.hora}")
            Text("Notas: ${c.motivo}")
            Text("Estado: ${c.estado}", style = MaterialTheme.typography.titleSmall)
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("pendiente", "confirmada", "en_curso", "completada", "cancelada").forEach { est ->
                        TextButton(onClick = { vm.cambiarEstado(id, est) }) { Text(est, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }
}

@Composable
fun CitaFormScreen(vm: CitaViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    val mascotas by vm.mascotasList.collectAsState()
    val veterinarios by vm.veterinariosList.collectAsState()
    val servicios by vm.serviciosList.collectAsState()
    val loadingMascotas by vm.loadingMascotas.collectAsState()
    val loadingVeterinarios by vm.loadingVeterinarios.collectAsState()
    val loadingServicios by vm.loadingServicios.collectAsState()
    val context = LocalContext.current

    val especialidadMap by vm.veterinariosEspecialidad.collectAsState()
    val serviciosNombres by vm.serviciosNombres.collectAsState()

    var selectedMascotaId by remember { mutableStateOf<Int?>(null) }
    var selectedMascotaLabel by remember { mutableStateOf("") }
    var selectedVetId by remember { mutableStateOf<Int?>(null) }
    var selectedVetLabel by remember { mutableStateOf("") }
    var selectedServicioId by remember { mutableStateOf<Int?>(null) }
    var selectedServicioLabel by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val serviciosPorEspecialidad = mapOf(
        "Medico Veterinario General" to listOf("Consulta General", "Vacunacion", "Desparasitacion"),
        "Cirujano Veterinario" to listOf("Cirugia"),
        "Medico Veterinario de Urgencias" to listOf("Urgencia"),
        "Patologo Clinico Veterinario" to listOf("Analisis Clinico")
    )
    val vetEspecialidad = selectedVetId?.let { especialidadMap[it] } ?: ""
    val serviciosFiltrados = if (vetEspecialidad.isBlank()) servicios else {
        val nombresPermitidos = serviciosPorEspecialidad[vetEspecialidad] ?: emptyList()
        servicios.filter { s -> serviciosNombres[s.id]?.let { it in nombresPermitidos } == true }
    }

    LaunchedEffect(Unit) {
        vm.loadMascotas()
        vm.loadVeterinarios()
        vm.loadServicios()
        if (id == null) {
            fecha = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
            hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        }
    }

    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            val item = state.currentItem!!
            selectedMascotaId = item.mascota
            selectedMascotaLabel = item.mascotaDetalle?.nombre ?: item.mascota?.toString() ?: ""
            selectedVetId = item.veterinario
            selectedVetLabel = item.veterinarioDetalle?.nombre ?: item.veterinario?.toString() ?: ""
            selectedServicioId = item.servicio
            selectedServicioLabel = item.servicioNombre ?: ""
            fecha = item.fecha
            hora = item.hora
            notas = item.notas
        }
    }
    LaunchedEffect(state.successMessage) { if (state.successMessage != null) { vm.clearSuccess(); onBack() } }

    if (showDatePicker) {
        val cal = Calendar.getInstance()
        if (fecha.isNotBlank()) {
            try {
                val p = fecha.split("-")
                cal.set(p[0].toInt(), p[1].toInt() - 1, p[2].toInt())
            } catch (_: Exception) { }
        }
        DisposableEffect(Unit) {
            val dialog = android.app.DatePickerDialog(
                context,
                { _, year, month, day ->
                    fecha = "%04d-%02d-%02d".format(year, month + 1, day)
                    hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.setOnDismissListener { showDatePicker = false }
            dialog.show()
            onDispose { if (dialog.isShowing) dialog.dismiss() }
        }
    }

    if (showTimePicker) {
        val cal = Calendar.getInstance()
        if (hora.isNotBlank()) {
            try {
                val p = hora.split(":")
                cal.set(Calendar.HOUR_OF_DAY, p[0].toInt())
                cal.set(Calendar.MINUTE, p[1].toInt())
            } catch (_: Exception) { }
        }
        DisposableEffect(Unit) {
            val dialog = android.app.TimePickerDialog(
                context,
                { _, hour, minute ->
                    hora = "%02d:%02d".format(hour, minute)
                },
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
            )
            dialog.setOnDismissListener { showTimePicker = false }
            dialog.show()
            onDispose { if (dialog.isShowing) dialog.dismiss() }
        }
    }

    EntityFormScreen(
        title = if (id != null) "Editar Cita" else "Nueva Cita",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { vm.saveItem(CitaDto(mascota = selectedMascotaId, veterinario = selectedVetId, servicio = selectedServicioId, fecha = fecha, hora = hora, motivo = selectedServicioLabel, notas = notas, estado = "pendiente"), id) },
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
            onItemSelected = { selectedVetId = it.id; selectedVetLabel = it.label; selectedServicioId = null; selectedServicioLabel = "" }
        )
        SearchableSelector(
            label = "Tipo de Consulta",
            selectedLabel = selectedServicioLabel,
            items = serviciosFiltrados,
            isLoading = loadingServicios,
            onItemSelected = { selectedServicioId = it.id; selectedServicioLabel = it.label }
        )
        Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
            OutlinedTextField(
                value = fecha,
                onValueChange = { },
                label = { Text("Fecha") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                trailingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
            )
        }
        Box(modifier = Modifier.fillMaxWidth().clickable { showTimePicker = true }) {
            OutlinedTextField(
                value = hora,
                onValueChange = { },
                label = { Text("Hora") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                trailingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) }
            )
        }
        OutlinedTextField(value = notas, onValueChange = { notas = it }, label = { Text("Notas") }, modifier = Modifier.fillMaxWidth())
    }
}