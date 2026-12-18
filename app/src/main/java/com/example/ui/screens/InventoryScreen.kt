package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SupplyEntity
import com.example.ui.components.AgroEmptyStateCard
import com.example.ui.components.AgroSearchField
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDecimal

private val supplyCategories = listOf("Todos", "Semillas", "Fertilizantes", "Alimento", "Medicamentos", "Combustible")

@Composable
fun InventoryScreen(
    supplies: List<SupplyEntity>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onAdjustStock: (SupplyEntity, Double) -> Unit,
    onSaveSupply: (SupplyEntity) -> Unit,
    onDeleteSupply: (SupplyEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingSupply by remember { mutableStateOf<SupplyEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var supplyPendingDelete by remember { mutableStateOf<SupplyEntity?>(null) }

    val filteredSupplies = remember(supplies, selectedCategory, searchQuery) {
        val byCategory = if (selectedCategory == "Todos") supplies else supplies.filter { it.categoria == selectedCategory }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byCategory else byCategory.filter {
            it.nombre.lowercase().contains(q) ||
                it.categoria.lowercase().contains(q) ||
                it.ubicacion.lowercase().contains(q)
        }
    }
    val lowStockCount = remember(supplies) { supplies.count { it.cantidad <= it.stockMinimo } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warehouse,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bodega e Insumos",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (lowStockCount > 0) {
                                    "${supplies.size} artículos · $lowStockCount con stock bajo"
                                } else {
                                    "${supplies.size} artículos con existencias óptimas"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(supplyCategories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = { Text(category) },
                            modifier = Modifier.testTag("supply_filter_$category")
                        )
                    }
                }
            }

            if (supplies.isNotEmpty()) {
                item {
                    AgroSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Buscar insumo o ubicación...",
                        testTag = "supplies_search_input",
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            if (filteredSupplies.isEmpty()) {
                item {
                    AgroEmptyStateCard(
                        icon = Icons.Filled.Inventory2,
                        title = when {
                            supplies.isEmpty() -> "Bodega sin registros"
                            searchQuery.isNotBlank() -> "Sin coincidencias para \"$searchQuery\""
                            else -> "Sin insumos en \"$selectedCategory\""
                        },
                        description = if (searchQuery.isNotBlank()) {
                            "Prueba con otro nombre o limpia la búsqueda."
                        } else {
                            "Controla semillas, fertilizantes, alimento balanceado, medicamentos veterinarios y combustible."
                        },
                        actionLabel = if (searchQuery.isNotBlank()) "Limpiar búsqueda" else "Agregar insumo",
                        actionTestTag = "empty_add_supply_button",
                        onActionClick = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else {
                                editingSupply = null
                                showFormDialog = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                items(filteredSupplies, key = { it.id }) { supply ->
                    SupplyCard(
                        supply = supply,
                        onDecrease = { onAdjustStock(supply, -1.0) },
                        onIncrease = { onAdjustStock(supply, 1.0) },
                        onEdit = {
                            editingSupply = supply
                            showFormDialog = true
                        },
                        onDelete = { supplyPendingDelete = supply },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = {
                editingSupply = null
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_supply"),
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showFormDialog) {
        SupplyFormDialog(
            initialSupply = editingSupply,
            onDismiss = { showFormDialog = false },
            onSave = { supply ->
                onSaveSupply(supply)
                showFormDialog = false
            }
        )
    }

    supplyPendingDelete?.let { supply ->
        ConfirmDeleteDialog(
            title = "¿Eliminar insumo?",
            message = "Se eliminará \"${supply.nombre}\" de tu bodega.",
            onConfirm = {
                onDeleteSupply(supply)
                supplyPendingDelete = null
            },
            onDismiss = { supplyPendingDelete = null }
        )
    }
}

@Composable
private fun SupplyCard(
    supply: SupplyEntity,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLow = supply.cantidad <= supply.stockMinimo
    val ratio = if (supply.stockMinimo > 0) {
        (supply.cantidad / (supply.stockMinimo * 2.5)).toFloat().coerceIn(0.05f, 1f)
    } else 1f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("supply_card_${supply.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = supply.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${supply.categoria} · ${supply.ubicacion}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_supply_${supply.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_edit_item),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_supply_${supply.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${formatDecimal(supply.cantidad)} ${supply.unidad}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Mínimo recomendado: ${formatDecimal(supply.stockMinimo)} ${supply.unidad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onDecrease,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("decrease_supply_${supply.id}")
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Descontar 1 ${supply.unidad}")
                    }
                    FilledTonalIconButton(
                        onClick = onIncrease,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("increase_supply_${supply.id}")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Agregar 1 ${supply.unidad}")
                    }
                }
            }

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(MaterialTheme.shapes.small),
                color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (isLow) {
                StatusPill(
                    text = "Stock bajo · Reabastecer pronto",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun SupplyFormDialog(
    initialSupply: SupplyEntity?,
    onDismiss: () -> Unit,
    onSave: (SupplyEntity) -> Unit
) {
    var nombre by remember { mutableStateOf(initialSupply?.nombre ?: "") }
    var categoria by remember { mutableStateOf(initialSupply?.categoria ?: "") }
    var cantidadText by remember { mutableStateOf(initialSupply?.cantidad?.let { formatDecimal(it) } ?: "") }
    var unidad by remember { mutableStateOf(initialSupply?.unidad ?: "") }
    var minimoText by remember { mutableStateOf(initialSupply?.stockMinimo?.let { formatDecimal(it) } ?: "") }
    var ubicacion by remember { mutableStateOf(initialSupply?.ubicacion ?: "") }
    val fieldColors = com.example.ui.components.agroTextFieldColors()

    val categorias = listOf("Semillas", "Fertilizantes", "Alimento", "Medicamentos", "Combustible")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialSupply == null) "Registrar insumo" else "Editar insumo",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre del insumo *") },
                    placeholder = { Text("Ej. Fertilizante Triple 15") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("supply_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cantidadText,
                        onValueChange = { cantidadText = it },
                        label = { Text("Cantidad") },
                        placeholder = { Text("Ej. 10") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("supply_qty_input")
                    )
                    OutlinedTextField(
                        value = unidad,
                        onValueChange = { unidad = it },
                        label = { Text("Unidad") },
                        placeholder = { Text("sacos, kg, L") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minimoText,
                        onValueChange = { minimoText = it },
                        label = { Text("Stock mínimo") },
                        placeholder = { Text("Ej. 5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ubicacion,
                        onValueChange = { ubicacion = it },
                        label = { Text("Ubicación") },
                        placeholder = { Text("Ej. Bodega A") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categorias) { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = cantidadText.trim().replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val min = minimoText.trim().replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0
                    if (nombre.isNotBlank()) {
                        onSave(
                            SupplyEntity(
                                id = initialSupply?.id ?: 0,
                                nombre = nombre.trim(),
                                categoria = categoria.ifEmpty { "Semillas" },
                                cantidad = qty,
                                unidad = unidad.trim().ifEmpty { "unidades" },
                                stockMinimo = min,
                                ubicacion = ubicacion.trim().ifEmpty { "Bodega Principal" }
                            )
                        )
                    }
                },
                enabled = nombre.isNotBlank(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_supply_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cancelar")
            }
        }
    )
}
