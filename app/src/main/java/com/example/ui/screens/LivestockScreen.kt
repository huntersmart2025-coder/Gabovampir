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
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LivestockEntity
import com.example.data.local.RecordEventEntity
import com.example.ui.components.AgroDatePickerField
import com.example.ui.components.AgroEmptyStateCard
import com.example.ui.components.AgroSearchField
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LocalPhotoThumbnail
import com.example.ui.components.PhotoPickerField
import com.example.ui.components.RecordHistoryDialog
import com.example.ui.components.SectionBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDecimal

private val speciesFilters = listOf("Todas", "Bovino", "Porcino", "Ovino", "Caprino", "Avícola", "Equino")

@Composable
fun LivestockScreen(
    livestock: List<LivestockEntity>,
    events: List<RecordEventEntity>,
    selectedSpecies: String,
    onSpeciesSelected: (String) -> Unit,
    onSaveLivestock: (LivestockEntity) -> Unit,
    onDeleteLivestock: (LivestockEntity) -> Unit,
    onAddEvent: (RecordEventEntity) -> Unit,
    onDeleteEvent: (RecordEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingAnimal by remember { mutableStateOf<LivestockEntity?>(null) }
    var historyAnimal by remember { mutableStateOf<LivestockEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var animalPendingDelete by remember { mutableStateOf<LivestockEntity?>(null) }

    val filteredList = remember(livestock, selectedSpecies, searchQuery) {
        val bySpecies = if (selectedSpecies == "Todas") livestock else livestock.filter { it.especie == selectedSpecies }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) bySpecies else bySpecies.filter {
            it.nombreOLote.lowercase().contains(q) ||
                it.areteId.lowercase().contains(q) ||
                it.raza.lowercase().contains(q) ||
                it.especie.lowercase().contains(q) ||
                it.notas.lowercase().contains(q)
        }
    }
    val totalHeads = remember(livestock) { livestock.sumOf { it.cantidadCabezas } }
    val pendingHealth = remember(livestock) { livestock.count { it.estadoSalud != "Saludable" } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SectionBannerCard(
                    imageRes = R.drawable.img_livestock_banner,
                    contentDescription = stringResource(R.string.cd_livestock_banner),
                    title = "Control Ganadero",
                    subtitle = "$totalHeads cabezas en ${livestock.size} lotes · $pendingHealth alertas sanitarias",
                    badgeText = "Pecuaria",
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }

            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(speciesFilters) { species ->
                        FilterChip(
                            selected = selectedSpecies == species,
                            onClick = { onSpeciesSelected(species) },
                            label = { Text(species) },
                            modifier = Modifier.testTag("species_filter_$species")
                        )
                    }
                }
            }

            if (livestock.isNotEmpty()) {
                item {
                    AgroSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Buscar lote, arete o raza...",
                        testTag = "livestock_search_input",
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            if (filteredList.isEmpty()) {
                item {
                    AgroEmptyStateCard(
                        icon = Icons.Filled.Pets,
                        title = when {
                            livestock.isEmpty() -> "Sin lotes ganaderos"
                            searchQuery.isNotBlank() -> "Sin coincidencias para \"$searchQuery\""
                            else -> "Sin registros de $selectedSpecies"
                        },
                        description = if (searchQuery.isNotBlank()) {
                            "Prueba buscando otro arete, raza o limpia el filtro."
                        } else {
                            "Lleva el control de aretes, lotes, peso promedio, estado sanitario y producción diaria."
                        },
                        actionLabel = if (searchQuery.isNotBlank()) "Limpiar búsqueda" else "Registrar ganado",
                        actionTestTag = "empty_add_livestock_button",
                        onActionClick = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else {
                                editingAnimal = null
                                showFormDialog = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                items(filteredList, key = { it.id }) { item ->
                    LivestockCard(
                        animal = item,
                        onEdit = {
                            editingAnimal = item
                            showFormDialog = true
                        },
                        onHistory = { historyAnimal = item },
                        onDelete = { animalPendingDelete = item },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = {
                editingAnimal = null
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_livestock"),
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showFormDialog) {
        LivestockFormDialog(
            initialAnimal = editingAnimal,
            onDismiss = { showFormDialog = false },
            onSave = { animal ->
                onSaveLivestock(animal)
                showFormDialog = false
            }
        )
    }

    animalPendingDelete?.let { animal ->
        ConfirmDeleteDialog(
            title = "¿Eliminar registro ganadero?",
            message = "Se eliminará \"${animal.nombreOLote}\" (Arete ${animal.areteId}).",
            onConfirm = {
                onDeleteLivestock(animal)
                animalPendingDelete = null
            },
            onDismiss = { animalPendingDelete = null }
        )
    }
    historyAnimal?.let { animal ->
        val animalEvents = remember(events, animal.id) {
            events.filter { it.ownerType == "GANADO" && it.ownerId == animal.id }
        }
        RecordHistoryDialog(
            ownerType = "GANADO",
            ownerId = animal.id,
            ownerTitle = "${animal.nombreOLote} (${animal.areteId})",
            events = animalEvents,
            onAddEvent = onAddEvent,
            onDeleteEvent = onDeleteEvent,
            onDismiss = { historyAnimal = null }
        )
    }
}

@Composable
private fun LivestockCard(
    animal: LivestockEntity,
    onEdit: () -> Unit,
    onHistory: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAlert = animal.estadoSalud != "Saludable"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("livestock_card_${animal.id}"),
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
            LocalPhotoThumbnail(
                photoPath = animal.fotoPath,
                contentDescription = "Foto de ${animal.nombreOLote}"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = animal.nombreOLote,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${animal.especie} · ${animal.raza} · Arete ${animal.areteId}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onHistory,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_livestock_${animal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Historial sanitario y de peso",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_livestock_${animal.id}")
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
                            .testTag("delete_livestock_${animal.id}")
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = "${animal.cantidadCabezas} cab.",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                StatusPill(
                    text = animal.estadoSalud,
                    containerColor = if (isAlert) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    contentColor = if (isAlert) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MonitorWeight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Peso prom: ${formatDecimal(animal.pesoPromedioKg)} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (animal.produccionDiaria.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.HealthAndSafety,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = animal.produccionDiaria,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (animal.notas.isNotBlank()) {
                Text(
                    text = "${animal.notas} (Rev: ${animal.ultimaRevision})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LivestockFormDialog(
    initialAnimal: LivestockEntity?,
    onDismiss: () -> Unit,
    onSave: (LivestockEntity) -> Unit
) {
    var areteId by remember { mutableStateOf(initialAnimal?.areteId ?: "") }
    var nombreOLote by remember { mutableStateOf(initialAnimal?.nombreOLote ?: "") }
    var especie by remember { mutableStateOf(initialAnimal?.especie ?: "") }
    var raza by remember { mutableStateOf(initialAnimal?.raza ?: "") }
    var cabezasText by remember { mutableStateOf(initialAnimal?.cantidadCabezas?.toString() ?: "") }
    var pesoText by remember { mutableStateOf(initialAnimal?.pesoPromedioKg?.let { formatDecimal(it) } ?: "") }
    var estadoSalud by remember { mutableStateOf(initialAnimal?.estadoSalud ?: "") }
    var produccion by remember { mutableStateOf(initialAnimal?.produccionDiaria ?: "") }
    var ultimaRevision by remember { mutableStateOf(initialAnimal?.ultimaRevision ?: "") }
    var notas by remember { mutableStateOf(initialAnimal?.notas ?: "") }
    var fotoPath by remember { mutableStateOf(initialAnimal?.fotoPath ?: "") }
    val fieldColors = com.example.ui.components.agroTextFieldColors()

    val especies = listOf("Bovino", "Porcino", "Ovino", "Caprino", "Avícola", "Equino")
    val estados = listOf("Saludable", "Vacunación", "En tratamiento")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialAnimal == null) "Registrar ganado / lote" else "Editar registro pecuario",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nombreOLote,
                    onValueChange = { nombreOLote = it },
                    label = { Text("Nombre o lote *") },
                    placeholder = { Text("Ej. Lote Lechero Norte") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("livestock_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = areteId,
                        onValueChange = { areteId = it },
                        label = { Text("Arete / Código") },
                        placeholder = { Text("BOV-105") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("livestock_tag_input")
                    )
                    OutlinedTextField(
                        value = raza,
                        onValueChange = { raza = it },
                        label = { Text("Raza") },
                        placeholder = { Text("Holstein") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("livestock_breed_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cabezasText,
                        onValueChange = { cabezasText = it },
                        label = { Text("Cabezas") },
                        placeholder = { Text("Ej. 10") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("livestock_count_input")
                    )
                    OutlinedTextField(
                        value = pesoText,
                        onValueChange = { pesoText = it },
                        label = { Text("Peso prom (kg)") },
                        placeholder = { Text("Ej. 420") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("livestock_weight_input")
                    )
                }
                Text("Especie", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(especies) { item ->
                        FilterChip(
                            selected = especie == item,
                            onClick = { especie = item },
                            label = { Text(item) }
                        )
                    }
                }
                Text("Estado sanitario", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(estados) { item ->
                        FilterChip(
                            selected = estadoSalud == item,
                            onClick = { estadoSalud = item },
                            label = { Text(item) }
                        )
                    }
                }
                OutlinedTextField(
                    value = produccion,
                    onValueChange = { produccion = it },
                    label = { Text("Producción / ganancia diaria") },
                    placeholder = { Text("Ej. 22 L leche/día") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                AgroDatePickerField(
                    value = ultimaRevision,
                    onDateSelected = { ultimaRevision = it },
                    label = "Última revisión sanitaria",
                    placeholder = "Selecciona en el calendario",
                    testTag = "livestock_date_input"
                )
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Notas sanitarias") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickerField(
                    photoPath = fotoPath,
                    prefix = "livestock",
                    testTag = "livestock_photo_picker_button",
                    onPhotoChanged = { fotoPath = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val heads = cabezasText.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val weight = pesoText.trim().replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    if (nombreOLote.isNotBlank()) {
                        onSave(
                            LivestockEntity(
                                id = initialAnimal?.id ?: 0,
                                areteId = areteId.trim().ifEmpty { "SIN-ID" },
                                nombreOLote = nombreOLote.trim(),
                                especie = especie.ifEmpty { "Bovino" },
                                raza = raza.trim().ifEmpty { "Mestizo" },
                                cantidadCabezas = heads,
                                pesoPromedioKg = weight,
                                estadoSalud = estadoSalud.ifEmpty { "Saludable" },
                                produccionDiaria = produccion.trim(),
                                ultimaRevision = ultimaRevision.trim().ifEmpty { "Hoy" },
                                notas = notas.trim(),
                                fotoPath = fotoPath
                            )
                        )
                    }
                },
                enabled = nombreOLote.isNotBlank(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_livestock_button")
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
