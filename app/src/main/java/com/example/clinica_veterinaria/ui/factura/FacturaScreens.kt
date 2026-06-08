package com.example.clinica_veterinaria.ui.factura

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.clinica_veterinaria.data.model.FacturaCreateDto
import com.example.clinica_veterinaria.data.model.FacturaDto
import com.example.clinica_veterinaria.ui.components.*

@Composable
fun FacturaListScreen(vm: FacturaViewModel, isAdmin: Boolean, onBack: () -> Unit, onItemClick: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(Unit) { vm.loadItems() }
    EntityListScreen("Facturas", isAdmin, state, state.searchQuery, vm::onSearchChange, vm::loadItems, vm::loadNextPage, { onItemClick(it.id!!) }, onBack = onBack) { f ->
        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(f.id!!) }) {
            Column(Modifier.padding(16.dp)) {
                Text("Factura #${f.id} - ${f.clienteNombre ?: ""}", style = MaterialTheme.typography.titleSmall)
                Text("Total: $${f.total ?: 0.0}  |  ${if (f.pagada) "Pagada" else "Pendiente"}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun FacturaDetailScreen(vm: FacturaViewModel, id: Int, isAdmin: Boolean, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val state by vm.uiState.collectAsState()
    var showProductoDialog by remember { mutableStateOf(false) }
    var productoNombre by remember { mutableStateOf("") }
    var productoPrecio by remember { mutableStateOf("") }

    LaunchedEffect(id) { vm.loadItem(id) }
    EntityDetailScreen("Factura", state.currentItem, state.isLoading, state.error, isAdmin, { onEdit(id) }, { vm.deleteItem(id) }, onBack, { vm.loadItem(id) }) { f ->
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Factura #${f.id}", style = MaterialTheme.typography.titleLarge)
            Text("Cliente: ${f.clienteNombre ?: ""}")
            Text("Total: $${f.total ?: 0.0}", style = MaterialTheme.typography.titleMedium)
            Text("Pagada: ${if (f.pagada) "Si" else "No"}")
            Text("Fecha: ${f.fecha ?: ""}")
            Text("Detalles:", style = MaterialTheme.typography.titleSmall)
            f.detalles?.forEach { d ->
                val nombre = d.servicio?.nombre ?: d.nombreProducto ?: "Producto"
                Text("  - $nombre x${d.cantidad} = $${d.subtotal ?: 0.0}")
            }
            if (f.detalles.isNullOrEmpty()) {
                Text("  (Sin items)", style = MaterialTheme.typography.bodySmall)
            }
            if (isAdmin && !f.pagada) {
                Spacer(Modifier.height(8.dp))
                Button(onClick = { showProductoDialog = true }) { Text("Agregar Producto") }
                Spacer(Modifier.height(4.dp))
                Button(onClick = { vm.marcarPagada(id) }) { Text("Marcar como Pagada") }
            }
        }
    }

    if (showProductoDialog) {
        AlertDialog(
            onDismissRequest = { showProductoDialog = false; productoNombre = ""; productoPrecio = "" },
            title = { Text("Agregar Producto") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = productoNombre,
                        onValueChange = { productoNombre = it },
                        label = { Text("Nombre del Producto") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = productoPrecio,
                        onValueChange = { productoPrecio = it.filter { c -> c.isDigit() || c == '.' }.let { if (it.count { x -> x == '.' } > 1) it.dropLast(1) else it } },
                        label = { Text("Precio") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        prefix = { Text("$") }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val precio = productoPrecio.toDoubleOrNull()
                        if (productoNombre.isNotBlank() && precio != null && precio > 0) {
                            vm.agregarProducto(id, productoNombre, precio)
                            showProductoDialog = false
                            productoNombre = ""
                            productoPrecio = ""
                        }
                    },
                    enabled = productoNombre.isNotBlank() && productoPrecio.toDoubleOrNull() != null && (productoPrecio.toDoubleOrNull() ?: 0.0) > 0
                ) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { showProductoDialog = false; productoNombre = ""; productoPrecio = "" }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun FacturaFormScreen(vm: FacturaViewModel, id: Int? = null, onBack: () -> Unit) {
    val state by vm.uiState.collectAsState()
    val clientes by vm.clientesList.collectAsState()
    val loadingClientes by vm.loadingClientes.collectAsState()

    var selectedClienteId by remember { mutableStateOf<Int?>(null) }
    var selectedClienteLabel by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadClientes() }
    LaunchedEffect(id) { if (id != null) vm.loadItem(id) }
    LaunchedEffect(state.currentItem) {
        if (id != null && state.currentItem != null) {
            selectedClienteId = state.currentItem!!.cliente
            selectedClienteLabel = state.currentItem!!.clienteNombre ?: state.currentItem!!.cliente?.toString() ?: ""
        }
    }
    LaunchedEffect(state.successMessage) { if (state.successMessage != null) { vm.clearSuccess(); onBack() } }

    EntityFormScreen(
        title = if (id != null) "Editar Factura" else "Nueva Factura",
        isLoading = state.isSaving,
        error = state.error,
        onSave = { vm.saveItem(FacturaCreateDto(cliente = selectedClienteId), id) },
        onBack = onBack
    ) {
        SearchableSelector(
            label = "Cliente",
            selectedLabel = selectedClienteLabel,
            items = clientes,
            isLoading = loadingClientes,
            onItemSelected = { selectedClienteId = it.id; selectedClienteLabel = it.label }
        )
    }
}
