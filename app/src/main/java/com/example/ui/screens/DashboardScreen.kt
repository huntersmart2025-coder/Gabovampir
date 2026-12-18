package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FarmTaskEntity
import com.example.data.local.PlotEntity
import com.example.ui.AgroDashboardData
import com.example.ui.components.AgroDatePickerField
import com.example.ui.components.AgroEmptyStateCard
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PlotFormDialog
import com.example.ui.components.SectionBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatAppCurrency
import com.example.ui.components.formatDecimal
import com.example.ui.navigation.AgroRoutes

@Composable
fun DashboardScreen(
    data: AgroDashboardData,
    onNavigate: (String) -> Unit,
    onToggleTask: (FarmTaskEntity) -> Unit,
    onSaveTask: (FarmTaskEntity) -> Unit,
    onDeleteTask: (FarmTaskEntity) -> Unit,
    onSavePlot: (PlotEntity) -> Unit,
    onLoadDemoData: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddPlotDialog by remember { mutableStateOf(false) }
    var taskPendingDelete by remember { mutableStateOf<FarmTaskEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SectionBannerCard(
                imageRes = R.drawable.img_farm_hero,
                contentDescription = stringResource(R.string.cd_farm_hero),
                title = "Panel Agropecuario",
                subtitle = "Control integral de parcelas, ganado, insumos y rentabilidad",
                badgeText = if (data.tareasPendientes > 0) "${data.tareasPendientes} labores hoy" else "Al día",
                modifier = Modifier.widthIn(max = 760.dp)
            )
        }

        if (data.isFarmEmpty) {
            item {
                AgroEmptyStateCard(
                    icon = Icons.Filled.Agriculture,
                    title = "Tu finca está lista para empezar",
                    description = "Todos los registros comienzan vacíos para que ingreses los datos reales de tus parcelas, cultivos, ganado, insumos y finanzas.",
                    actionLabel = "Registrar parcela y cultivo",
                    actionTestTag = "add_first_plot_button",
                    onActionClick = { showAddPlotDialog = true },
                    modifier = Modifier.widthIn(max = 760.dp),
                    secondaryContent = {
                        OutlinedButton(
                            onClick = { showAddTaskDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_first_task_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agregar labor de campo")
                        }
                    }
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Superficie activa",
                        value = "${formatDecimal(data.totalHectareas)} m²",
                        supportingText = "${data.plots.size} parcelas registradas",
                        icon = Icons.Filled.Eco,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_crops_card"),
                        onClick = { onNavigate(AgroRoutes.CROPS) }
                    )
                    KpiMetricCard(
                        title = "Hato ganadero",
                        value = "${data.totalCabezas}",
                        supportingText = if (data.animalesConAlerta > 0) {
                            "${data.animalesConAlerta} con atención"
                        } else {
                            "${data.livestock.size} lotes saludables"
                        },
                        icon = Icons.Filled.Pets,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_livestock_card"),
                        onClick = { onNavigate(AgroRoutes.LIVESTOCK) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Bodega e insumos",
                        value = "${data.supplies.size}",
                        supportingText = if (data.insumosStockBajo > 0) {
                            "${data.insumosStockBajo} con stock bajo"
                        } else {
                            "Inventario abastecido"
                        },
                        icon = if (data.insumosStockBajo > 0) Icons.Filled.WarningAmber else Icons.Filled.Inventory2,
                        containerColor = if (data.insumosStockBajo > 0) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        contentColor = if (data.insumosStockBajo > 0) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_supplies_card"),
                        onClick = { onNavigate(AgroRoutes.SUPPLIES) }
                    )
                    KpiMetricCard(
                        title = "Balance neto",
                        value = formatAppCurrency(data.balanceNeto),
                        supportingText = "Ingresos: ${formatAppCurrency(data.totalIngresos)}",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_finance_card"),
                        onClick = { onNavigate(AgroRoutes.FINANCE) }
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showAddPlotDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dashboard_add_plot_button")
                ) {
                    Icon(Icons.Filled.Eco, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar nueva parcela y cultivo")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val activeReminders = data.reminders.count { it.activo }
                    FilledTonalButton(
                        onClick = onOpenContacts,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_contacts_button")
                    ) {
                        Icon(Icons.Filled.Contacts, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (data.contacts.isEmpty()) "Contactos" else "Contactos (${data.contacts.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenReminders,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("dashboard_reminders_button")
                    ) {
                        Icon(Icons.Filled.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (activeReminders == 0) "Recordatorios" else "Avisos ($activeReminders)",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Agenda de labores",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Actividades agrícolas, riego y sanidad pecuaria",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showAddTaskDialog = true },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_task_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nueva labor")
                }
            }
        }

        if (data.tasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No hay labores programadas. Toca \"Nueva labor\" para planificar riegos, fertilizaciones o vacunaciones.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(data.tasks, key = { it.id }) { task ->
                TaskAgendaCard(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onDelete = { taskPendingDelete = task },
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    AnimatedVisibility(visible = showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onSave = { task ->
                onSaveTask(task)
                showAddTaskDialog = false
            }
        )
    }

    if (showAddPlotDialog) {
        PlotFormDialog(
            initialPlot = null,
            onDismiss = { showAddPlotDialog = false },
            onSave = { plot ->
                onSavePlot(plot)
                showAddPlotDialog = false
                onNavigate(AgroRoutes.CROPS)
            }
        )
    }

    taskPendingDelete?.let { task ->
        ConfirmDeleteDialog(
            title = "¿Eliminar labor?",
            message = "Se eliminará \"${task.titulo}\" de tu agenda de labores.",
            onConfirm = {
                onDeleteTask(task)
                taskPendingDelete = null
            },
            onDismiss = { taskPendingDelete = null }
        )
    }
}

@Composable
private fun TaskAgendaCard(
    task: FarmTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("task_card_${task.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (task.completada) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_task_${task.id}")
            ) {
                Icon(
                    imageVector = if (task.completada) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (task.completada) "Marcar pendiente" else "Marcar completada",
                    tint = if (task.completada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (task.completada) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = task.categoria,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (task.prioridad == "Alta" && !task.completada) {
                        StatusPill(
                            text = "Prioridad Alta",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
                Text(
                    text = "${task.areaRelacionada} · ${task.fechaProgramada}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_task_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (FarmTaskEntity) -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("") }
    val fieldColors = com.example.ui.components.agroTextFieldColors()

    val categorias = listOf("Cultivos", "Ganado", "Riego", "Mantenimiento")
    val prioridades = listOf("Alta", "Media", "Baja")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva labor de campo", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Descripción de la labor *") },
                    placeholder = { Text("Ej. Aplicar fertilizante NPK") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("Parcela, lote o corral") },
                    placeholder = { Text("Ej. Lote Norte") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_area_input")
                )
                AgroDatePickerField(
                    value = fecha,
                    onDateSelected = { fecha = it },
                    label = "Fecha programada",
                    placeholder = "Selecciona en el calendario",
                    testTag = "task_date_input"
                )
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categorias.take(2).forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categorias.drop(2).forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Text("Prioridad", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    prioridades.forEach { prio ->
                        FilterChip(
                            selected = prioridad == prio,
                            onClick = { prioridad = prio },
                            label = { Text(prio) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank()) {
                        onSave(
                            FarmTaskEntity(
                                titulo = titulo.trim(),
                                categoria = categoria.ifEmpty { "Cultivos" },
                                areaRelacionada = area.trim().ifEmpty { "Finca general" },
                                fechaProgramada = fecha.trim().ifEmpty { "Sin fecha" },
                                prioridad = prioridad.ifEmpty { "Media" }
                            )
                        )
                    }
                },
                enabled = titulo.isNotBlank(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_task_button")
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
