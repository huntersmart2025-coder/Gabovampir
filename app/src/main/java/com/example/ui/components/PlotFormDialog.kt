package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PlotEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val cropTypes = listOf(
    "Cereales y Granos",
    "Hortalizas",
    "Frutales",
    "Forrajes",
    "Café y Cacao",
    "Tubérculos",
    "Leguminosas",
    "Otro"
)

private fun cropSuggestionsForType(tipo: String): List<String> = when (tipo) {
    "Cereales y Granos" -> listOf("Maíz", "Trigo", "Arroz", "Sorgo", "Cebada")
    "Hortalizas" -> listOf("Tomate", "Cebolla", "Chile", "Lechuga", "Zanahoria")
    "Frutales" -> listOf("Aguacate", "Naranja", "Mango", "Banano", "Limón")
    "Forrajes" -> listOf("Alfalfa", "Pasto Estrella", "Avena Forrajera", "Sorgo Forrajero")
    "Café y Cacao" -> listOf("Café Arábica", "Café Robusta", "Cacao Criollo")
    "Tubérculos" -> listOf("Papa", "Yuca", "Camote")
    "Leguminosas" -> listOf("Frijol", "Soja", "Lenteja", "Garbanzo")
    "Otro" -> listOf("Caña de Azúcar", "Algodón")
    else -> emptyList()
}

private fun formatDateMillisSpanish(millis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale("es", "ES"))
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlotFormDialog(
    initialPlot: PlotEntity?,
    onDismiss: () -> Unit,
    onSave: (PlotEntity) -> Unit
) {
    var nombre by remember { mutableStateOf(initialPlot?.nombre ?: "") }
    var tipoCultivo by remember { mutableStateOf(initialPlot?.tipoCultivo ?: "") }
    var cultivo by remember { mutableStateOf(initialPlot?.cultivo ?: "") }
    var hectareasText by remember { mutableStateOf(initialPlot?.hectareas?.let { formatDecimal(it) } ?: "") }
    var etapa by remember { mutableStateOf(initialPlot?.etapa ?: "") }
    var humedad by remember { mutableStateOf(initialPlot?.humedadRiego ?: "") }
    var fechaSiembra by remember { mutableStateOf(initialPlot?.fechaSiembra ?: "") }
    var rendimientoText by remember { mutableStateOf(initialPlot?.rendimientoEstimadoTon?.let { formatDecimal(it) } ?: "") }
    var notas by remember { mutableStateOf(initialPlot?.notas ?: "") }
    var showValidationError by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val etapas = listOf("Siembra", "Crecimiento", "Floración", "Cosecha", "Descanso")
    val humedades = listOf("Óptima", "Riego requerido", "Encharcada")
    val suggestions = remember(tipoCultivo) { cropSuggestionsForType(tipoCultivo) }
    val fieldColors = agroTextFieldColors()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialPlot == null) "Registrar parcela y cultivo" else "Editar parcela",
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
                    onValueChange = {
                        nombre = it
                        showValidationError = false
                    },
                    label = { Text("Nombre de la parcela *") },
                    placeholder = { Text("Ej. Lote El Mirador") },
                    isError = showValidationError && nombre.isBlank(),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plot_name_input")
                )

                Text(
                    text = "Tipo de cultivo *",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cropTypes) { tipo ->
                        FilterChip(
                            selected = tipoCultivo == tipo,
                            onClick = {
                                tipoCultivo = tipo
                                showValidationError = false
                            },
                            label = { Text(tipo) },
                            modifier = Modifier.testTag("plot_crop_type_$tipo")
                        )
                    }
                }

                OutlinedTextField(
                    value = cultivo,
                    onValueChange = {
                        cultivo = it
                        showValidationError = false
                    },
                    label = { Text("Cultivo o variedad *") },
                    placeholder = { Text("Ej. Maíz Amarillo, Café Arábica") },
                    isError = showValidationError && cultivo.isBlank(),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plot_crop_input")
                )

                if (suggestions.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestions) { suggestedCrop ->
                            AssistChip(
                                onClick = {
                                    cultivo = suggestedCrop
                                    showValidationError = false
                                },
                                label = { Text(suggestedCrop) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fechaSiembra,
                        onValueChange = {
                            fechaSiembra = it
                            showValidationError = false
                        },
                        label = { Text("Fecha de siembra *") },
                        placeholder = { Text("Selecciona en el calendario") },
                        isError = showValidationError && fechaSiembra.isBlank(),
                        singleLine = true,
                        colors = fieldColors,
                        trailingIcon = {
                            IconButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("plot_date_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = "Seleccionar fecha de siembra"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plot_planting_date_input")
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(end = 48.dp)
                            .clickable { showDatePicker = true }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hectareasText,
                        onValueChange = {
                            hectareasText = it
                            showValidationError = false
                        },
                        label = { Text("Hectáreas *") },
                        placeholder = { Text("Ej. 5.5") },
                        isError = showValidationError && (hectareasText.replace(",", ".").toDoubleOrNull() ?: 0.0) <= 0.0,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plot_hectares_input")
                    )
                    OutlinedTextField(
                        value = rendimientoText,
                        onValueChange = { rendimientoText = it },
                        label = { Text("Meta (ton)") },
                        placeholder = { Text("Ej. 24") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plot_yield_input")
                    )
                }

                Text("Etapa del cultivo", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(etapas) { item ->
                        FilterChip(
                            selected = etapa == item,
                            onClick = { etapa = item },
                            label = { Text(item) }
                        )
                    }
                }

                Text("Estado de humedad / riego", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(humedades) { item ->
                        FilterChip(
                            selected = humedad == item,
                            onClick = { humedad = item },
                            label = { Text(item) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Observaciones agronómicas") },
                    placeholder = { Text("Escribe notas del lote") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showValidationError) {
                    Text(
                        text = "Completa nombre, tipo de cultivo, cultivo, fecha de siembra y hectáreas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedHa = hectareasText.replace(",", ".").toDoubleOrNull()
                    if (
                        nombre.isBlank() ||
                        tipoCultivo.isBlank() ||
                        cultivo.isBlank() ||
                        fechaSiembra.isBlank() ||
                        parsedHa == null ||
                        parsedHa <= 0.0
                    ) {
                        showValidationError = true
                    } else {
                        val yieldTon = rendimientoText.replace(",", ".").toDoubleOrNull() ?: 0.0
                        onSave(
                            PlotEntity(
                                id = initialPlot?.id ?: 0,
                                nombre = nombre.trim(),
                                tipoCultivo = tipoCultivo,
                                cultivo = cultivo.trim(),
                                hectareas = parsedHa,
                                etapa = etapa.ifEmpty { "Siembra" },
                                humedadRiego = humedad.ifEmpty { "Óptima" },
                                fechaSiembra = fechaSiembra.trim(),
                                rendimientoEstimadoTon = yieldTon.coerceAtLeast(0.0),
                                notas = notas.trim()
                            )
                        )
                    }
                },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_plot_button")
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

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            fechaSiembra = formatDateMillisSpanish(millis)
                            showValidationError = false
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_planting_date_button")
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
