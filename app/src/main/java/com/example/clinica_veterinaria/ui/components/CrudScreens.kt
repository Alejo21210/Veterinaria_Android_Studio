package com.example.clinica_veterinaria.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> EntityListScreen(
    title: String,
    isAdmin: Boolean,
    uiState: CrudUiState<T>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadNextPage: () -> Unit,
    onItemClick: (T) -> Unit,
    onAddClick: (() -> Unit)? = null,
    onBack: () -> Unit,
    itemCard: @Composable (T) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (isAdmin && onAddClick != null) {
                        IconButton(onClick = onAddClick) {
                            Icon(Icons.Default.Add, contentDescription = "Agregar")
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refrescar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                placeholder = { Text("Buscar...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                }
            )

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingIndicator()
                uiState.error != null && uiState.items.isEmpty() -> ErrorMessage(uiState.error!!, onRetry = onRefresh)
                uiState.items.isEmpty() -> EmptyState("No existen datos")
                else -> {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(uiState.items, key = { it.hashCode() }) { item ->
                            itemCard(item)
                        }
                        if (uiState.hasNextPage) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator()
                                    } else {
                                        TextButton(onClick = onLoadNextPage) {
                                            Text("Cargar mas...")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> EntityDetailScreen(
    title: String,
    item: T?,
    isLoading: Boolean,
    error: String?,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    content: @Composable (T) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (isAdmin && item != null) {
                        IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar") }
                        var showConfirm by remember { mutableStateOf(false) }
                        IconButton(onClick = { showConfirm = true }) { Icon(Icons.Default.Delete, contentDescription = "Eliminar") }
                        if (showConfirm) {
                            AlertDialog(
                                onDismissRequest = { showConfirm = false },
                                title = { Text("Confirmar") },
                                text = { Text("Eliminar este registro?") },
                                confirmButton = { TextButton(onClick = { showConfirm = false; onDelete() }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) } },
                                dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancelar") } }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                isLoading -> LoadingIndicator()
                error != null -> ErrorMessage(error, onRetry = onRetry)
                item != null -> content(item)
                else -> EmptyState("No existen datos")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntityFormScreen(
    title: String,
    isLoading: Boolean,
    error: String?,
    onSave: () -> Unit,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                },
                actions = {
                    TextButton(onClick = onSave, enabled = !isLoading) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        } else {
                            Text("Guardar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            content()
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

data class CrudUiState<T>(
    val items: List<T> = emptyList(),
    val currentItem: T? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val hasNextPage: Boolean = false,
    val currentPage: Int = 1,
    val searchQuery: String = "",
    val successMessage: String? = null
)

object CrudRepositoryFactory {
    inline fun <reified T> get(repositories: Map<Class<*>, Any>): T? =
        repositories[Class.forName(T::class.java.name)] as? T
}
