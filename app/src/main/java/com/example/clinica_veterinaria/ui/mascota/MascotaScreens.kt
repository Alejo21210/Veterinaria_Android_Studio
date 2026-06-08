package com.example.clinica_veterinaria.ui.mascota

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.ClienteDto
import com.example.clinica_veterinaria.data.model.MascotaDto
import com.example.clinica_veterinaria.data.repository.ApiResult
import com.example.clinica_veterinaria.data.repository.ClienteRepository
import com.example.clinica_veterinaria.ui.components.*
import java.time.LocalDate
import java.time.Period

private fun formatEdad(fechaNacimiento: String?): String {
    if (fechaNacimiento == null) return "?"
    return try {
        val period = Period.between(LocalDate.parse(fechaNacimiento), LocalDate.now())
        val meses = period.years * 12 + period.months
        if (meses >= 12) "${period.years} años"
        else if (meses > 0) "$meses meses"
        else "menos de 1 mes"
    } catch (_: Exception) { "?" }
}

@Composable
fun MascotaListScreen(vm: MascotaViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit, onAdd: () -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Mascotas", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onAdd, onBack) { m ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(m.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Text(m.nombre, style = MaterialTheme.typography.titleSmall)
                Text("${m.especie} - ${m.raza}", style = MaterialTheme.typography.bodySmall)
                Text("Cliente: ${m.clienteNombre ?: ""} (${m.clienteCedula})", style = MaterialTheme.typography.bodySmall)
                Text("Edad: ${formatEdad(m.fechaNacimiento)}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun MascotaDetailScreen(vm: MascotaViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Mascota", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { m ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Nombre: ${m.nombre}", style = MaterialTheme.typography.bodyLarge)
            Text("Especie: ${m.especie}", style = MaterialTheme.typography.bodyMedium)
            Text("Raza: ${m.raza}", style = MaterialTheme.typography.bodyMedium)
            Text("Edad: ${formatEdad(m.fechaNacimiento)}", style = MaterialTheme.typography.bodyMedium)
            Text("Peso: ${m.peso ?: "?"} kg", style = MaterialTheme.typography.bodyMedium)
            Text("Cliente: ${m.clienteNombre ?: ""} (Cedula: ${m.clienteCedula})", style = MaterialTheme.typography.bodyMedium)
            Text("Activo: ${if (m.isActive) "Si" else "No"}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MascotaFormScreen(vm: MascotaViewModel, clienteRepository: ClienteRepository, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var especie by remember { mutableStateOf("") }
    var otraEspecie by remember { mutableStateOf("") }
    var raza by remember { mutableStateOf("") }
    var edadValor by remember { mutableStateOf("") }
    var edadUnidad by remember { mutableStateOf("años") }
    var peso by remember { mutableStateOf("") }
    var clienteId by remember { mutableStateOf<Int?>(null) }
    var clienteCedula by remember { mutableStateOf("") }
    var clientes by remember { mutableStateOf<List<ClienteDto>>(emptyList()) }
    var loadingClientes by remember { mutableStateOf(true) }
    val especies = listOf("perro", "gato", "ave", "conejo", "otro")
    var expandedEspecie by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        when (val r = clienteRepository.list(page = 1, search = null)) {
            is ApiResult.Success -> { clientes = r.data.results; loadingClientes = false }
            is ApiResult.Error -> loadingClientes = false
        }
    }

    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            nombre = state.currentItem!!.nombre
            val esp = state.currentItem!!.especie
            if (esp in especies) { especie = esp } else { especie = "otro"; otraEspecie = esp }
            raza = state.currentItem!!.raza
            edadValor = state.currentItem!!.edad?.toString() ?: ""
            edadUnidad = "años"
            peso = state.currentItem!!.peso?.toString() ?: ""
            clienteId = state.currentItem!!.cliente
            clienteCedula = state.currentItem!!.clienteCedula
        }
    }
    LaunchedEffect(state.successMessage) { if (state.successMessage != null) { vm.clearSuccess(); onBack() } }

    EntityFormScreen(
        title = if (id != null) "Editar Mascota" else "Nueva Mascota",
        isLoading = state.isSaving,
        error = state.error,
        onSave = {
            val edad = edadValor.toIntOrNull()
            val fechaNac = if (edad != null) {
                if (edadUnidad == "meses") LocalDate.now().minusMonths(edad.toLong()).toString()
                else LocalDate.now().minusYears(edad.toLong()).toString()
            } else null
            val especieFinal = if (especie == "otro") otraEspecie else especie
            vm.saveItem(MascotaDto(nombre = nombre, especie = especieFinal, raza = raza, fechaNacimiento = fechaNac, peso = peso.toDoubleOrNull(), cliente = clienteId, clienteCedula = clienteCedula), id)
        },
        onBack = onBack
    ) {
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        ExposedDropdownMenuBox(expanded = expandedEspecie, onExpandedChange = { expandedEspecie = it }) {
            OutlinedTextField(
                value = especie,
                onValueChange = {},
                label = { Text("Especie") },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                singleLine = true,
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEspecie) }
            )
            ExposedDropdownMenu(expanded = expandedEspecie, onDismissRequest = { expandedEspecie = false }) {
                especies.forEach { esp ->
                    DropdownMenuItem(
                        text = { Text(esp) },
                        onClick = { especie = esp; expandedEspecie = false; if (esp != "otro") otraEspecie = "" }
                    )
                }
            }
        }
        if (especie == "otro") {
            OutlinedTextField(value = otraEspecie, onValueChange = { otraEspecie = it }, label = { Text("Otra especie") }, modifier = Modifier.fillMaxWidth())
        }
        OutlinedTextField(value = raza, onValueChange = { raza = it }, label = { Text("Raza") }, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = edadValor, onValueChange = { edadValor = it.filter { c -> c.isDigit() } }, label = { Text("Edad") }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            FilterChip(selected = edadUnidad == "años", onClick = { edadUnidad = "años" }, label = { Text("Años") })
            Spacer(Modifier.width(4.dp))
            FilterChip(selected = edadUnidad == "meses", onClick = { edadUnidad = "meses" }, label = { Text("Meses") })
        }
        OutlinedTextField(value = peso, onValueChange = { peso = it.filter { c -> c.isDigit() || c == '.' }.let { if (it.count { x -> x == '.' } > 1) it.dropLast(1) else it } }, label = { Text("Peso (kg)") }, modifier = Modifier.fillMaxWidth())
        val clientesItems = clientes.map { SelectItem(it.id ?: 0, "${it.nombre} ${it.apellido} (${it.cedula})") }
        val selectedLabel = clientes.find { it.id == clienteId }?.let { "${it.nombre} ${it.apellido} (${it.cedula})" } ?: ""
        SearchableSelector(
            label = "Cliente",
            selectedLabel = selectedLabel,
            items = clientesItems,
            isLoading = loadingClientes,
            onItemSelected = {
                val c = clientes.find { cl -> cl.id == it.id }
                if (c != null) { clienteId = c.id; clienteCedula = c.cedula }
            }
        )
    }
}
