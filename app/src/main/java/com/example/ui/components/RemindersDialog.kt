package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.FarmReminderEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val reminderCategories = listOf("Vacunación", "Cosecha", "Riego", "Revisión", "Pago")
private val repeatOptions = listOf(0 to "Una vez", 7 to "7 días", 30 to "30 días", 90 to "90 días")

@Composable
fun RemindersDialog(
    reminders: List<FarmReminderEntity>,
    onSaveReminder: (FarmReminderEntity) -> Unit,
    onToggleReminder: (FarmReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (FarmReminderEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Vacunación") }
    var fechaTexto by remember { mutableStateOf("") }
    var fechaMs by remember { mutableLongStateOf(System.currentTimeMillis() + 86_400_000L) }
    var repetirDias by remember { mutableIntStateOf(0) }
    val fieldColors = agroTextFieldColors()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Alarm,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Recordatorios", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Vacunas, cosechas y revisiones automáticas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Qué recordar *") },
                    placeholder = { Text("Ej. Desparasitar lote Bovino") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reminderCategories) { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                AgroDatePickerField(
                    value = fechaTexto,
                    onDateSelected = { fechaTexto = it },
                    onDateMillisSelected = { utcMillis ->
                        val utcCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = utcMillis
                        }
                        val localCal = java.util.Calendar.getInstance().apply {
                            set(
                                utcCal.get(java.util.Calendar.YEAR),
                                utcCal.get(java.util.Calendar.MONTH),
                                utcCal.get(java.util.Calendar.DAY_OF_MONTH),
                                8, 0, 0
                            )
                            set(java.util.Calendar.MILLISECOND, 0)
                        }
                        fechaMs = localCal.timeInMillis
                    },
                    label = "Fecha del aviso *",
                    placeholder = "Selecciona en el calendario",
                    testTag = "reminder_date_input"
                )
                Text("Frecuencia", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(repeatOptions) { (days, label) ->
                        FilterChip(
                            selected = repetirDias == days,
                            onClick = { repetirDias = days },
                            label = { Text(label) }
                        )
                    }
                }
                Button(
                    onClick = {
                        if (titulo.isNotBlank() && fechaTexto.isNotBlank()) {
                            onSaveReminder(
                                FarmReminderEntity(
                                    titulo = titulo.trim(),
                                    categoria = categoria,
                                    fechaMs = fechaMs,
                                    fechaTexto = fechaTexto,
                                    repetirDias = repetirDias,
                                    activo = true
                                )
                            )
                            titulo = ""
                            fechaTexto = ""
                            repetirDias = 0
                        }
                    },
                    enabled = titulo.isNotBlank() && fechaTexto.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reminder_save_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Programar recordatorio")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                if (reminders.isEmpty()) {
                    Text(
                        text = "Sin recordatorios programados todavía.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    reminders.forEach { reminder ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reminder.titulo,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    val freq = if (reminder.repetirDias > 0) {
                                        " · Cada ${reminder.repetirDias} días"
                                    } else {
                                        " · Una vez"
                                    }
                                    val nextText = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-ES"))
                                        .format(Date(reminder.fechaMs))
                                    Text(
                                        text = "${reminder.categoria} · $nextText$freq",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Switch(
                                    checked = reminder.activo,
                                    onCheckedChange = { onToggleReminder(reminder, it) }
                                )
                                IconButton(
                                    onClick = { onDeleteReminder(reminder) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Eliminar recordatorio",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                Text("Cerrar")
            }
        }
    )
}
