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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlotEntity
import com.example.data.local.RecordEventEntity
import com.example.ui.components.AgroEmptyStateCard
import com.example.ui.components.AgroSearchField
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LocalPhotoThumbnail
import com.example.ui.components.PlotFormDialog
import com.example.ui.components.RecordHistoryDialog
import com.example.ui.components.SectionBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatDecimal

private val cropStages = listOf("Todos", "Siembra", "Crecimiento", "Floración", "Cosecha", "Descanso")

@Composable
fun CropsScreen(
    plots: List<PlotEntity>,
    events: List<RecordEventEntity>,
    selectedStage: String,
    onStageSelected: (String) -> Unit,
    onSavePlot: (PlotEntity) -> Unit,
    onDeletePlot: (PlotEntity) -> Unit,
    onAddEvent: (RecordEventEntity) -> Unit,
    onDeleteEvent: (RecordEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingPlot by remember { mutableStateOf<PlotEntity?>(null) }
    var historyPlot by remember { mutableStateOf<PlotEntity?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var plotPendingDelete by remember { mutableStateOf<PlotEntity?>(null) }

    val filteredPlots = remember(plots, selectedStage, searchQuery) {
        val byStage = if (selectedStage == "Todos") plots else plots.filter { it.etapa == selectedStage }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byStage else byStage.filter {
            it.nombre.lowercase().contains(q) ||
                it.cultivo.lowercase().contains(q) ||
                it.tipoCultivo.lowercase().contains(q) ||
                it.notas.lowercase().contains(q)
        }
    }
    val totalHa = remember(plots) { plots.sumOf { it.hectareas } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SectionBannerCard(
                    imageRes = R.drawable.img_crops_banner,
                    contentDescription = stringResource(R.string.cd_crops_banner),
                    title = "Parcelas y Cultivos",
                    subtitle = "${plots.size} lotes activos · ${formatDecimal(totalHa)} m² totales",
                    badgeText = "Agrícola",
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
                    items(cropStages) { stage ->
                        FilterChip(
                            selected = selectedStage == stage,
                            onClick = { onStageSelected(stage) },
                            label = { Text(stage) },
                            modifier = Modifier.testTag("crop_filter_$stage")
                        )
                    }
                }
            }

            if (plots.isNotEmpty()) {
                item {
                    AgroSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Buscar parcela o cultivo...",
                        testTag = "crops_search_input",
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            if (filteredPlots.isEmpty()) {
                item {
                    AgroEmptyStateCard(
                        icon = Icons.Filled.Eco,
                        title = when {
                            plots.isEmpty() -> "Sin parcelas registradas"
                            searchQuery.isNotBlank() -> "Sin coincidencias para \"$searchQuery\""
                            else -> "No hay lotes en etapa \"$selectedStage\""
                        },
                        description = if (searchQuery.isNotBlank()) {
                            "Prueba con otro nombre de parcela, cultivo o limpia la búsqueda."
                        } else {
                            "Registra tus lotes de cultivo con tipo de cultivo, fecha de siembra, superficie en metros cuadrados y necesidad de riego."
                        },
                        actionLabel = if (searchQuery.isNotBlank()) "Limpiar búsqueda" else "Registrar parcela",
                        actionTestTag = "empty_add_plot_button",
                        onActionClick = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else {
                                editingPlot = null
                                showFormDialog = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                items(filteredPlots, key = { it.id }) { plot ->
                    PlotCard(
                        plot = plot,
                        onEdit = {
                            editingPlot = plot
                            showFormDialog = true
                        },
                        onHistory = { historyPlot = plot },
                        onDelete = { plotPendingDelete = plot },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = {
                editingPlot = null
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_plot"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showFormDialog) {
        PlotFormDialog(
            initialPlot = editingPlot,
            onDismiss = { showFormDialog = false },
            onSave = { plot ->
                onSavePlot(plot)
                showFormDialog = false
            }
        )
    }

    plotPendingDelete?.let { plot ->
        ConfirmDeleteDialog(
            title = "¿Eliminar parcela?",
            message = "Se eliminará \"${plot.nombre}\" (${plot.cultivo}) y no se podrá deshacer.",
            onConfirm = {
                onDeletePlot(plot)
                plotPendingDelete = null
            },
            onDismiss = { plotPendingDelete = null }
        )
    }
    historyPlot?.let { plot ->
        val plotEvents = remember(events, plot.id) {
            events.filter { it.ownerType == "PARCELA" && it.ownerId == plot.id }
        }
        RecordHistoryDialog(
            ownerType = "PARCELA",
            ownerId = plot.id,
            ownerTitle = "${plot.nombre} · ${plot.cultivo}",
            events = plotEvents,
            onAddEvent = onAddEvent,
            onDeleteEvent = onDeleteEvent,
            onDismiss = { historyPlot = null }
        )
    }
}

@Composable
private fun PlotCard(
    plot: PlotEntity,
    onEdit: () -> Unit,
    onHistory: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stageProgress = when (plot.etapa) {
        "Siembra" -> 0.2f
        "Crecimiento" -> 0.45f
        "Floración" -> 0.72f
        "Cosecha" -> 0.96f
        else -> 0.1f
    }

    val needsIrrigation = plot.humedadRiego == "Riego requerido"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("plot_card_${plot.id}"),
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
                photoPath = plot.fotoPath,
                contentDescription = "Foto de ${plot.nombre}"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plot.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${plot.cultivo} · ${formatDecimal(plot.hectareas)} m²",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tipo: ${plot.tipoCultivo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onHistory,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("history_plot_${plot.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "Historial de la parcela",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_plot_${plot.id}")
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
                            .testTag("delete_plot_${plot.id}")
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
                    text = "Etapa: ${plot.etapa}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                StatusPill(
                    text = plot.humedadRiego,
                    containerColor = if (needsIrrigation) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (needsIrrigation) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    }
                )
            }

            LinearProgressIndicator(
                progress = { stageProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(MaterialTheme.shapes.small),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Siembra: ${plot.fechaSiembra}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (plot.notas.isNotBlank()) {
                Text(
                    text = plot.notas,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
