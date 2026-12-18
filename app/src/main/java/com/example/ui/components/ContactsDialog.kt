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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.FarmContactEntity

private val contactRoles = listOf("Cliente", "Proveedor", "Trabajador")

@Composable
fun ContactsDialog(
    contacts: List<FarmContactEntity>,
    onSaveContact: (FarmContactEntity) -> Unit,
    onDeleteContact: (FarmContactEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var editingId by remember { mutableStateOf(0) }
    var nombre by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf("Cliente") }
    var telefono by remember { mutableStateOf("") }
    var saldoText by remember { mutableStateOf("") }
    var nota by remember { mutableStateOf("") }
    var filterRole by remember { mutableStateOf("Todos") }

    val fieldColors = agroTextFieldColors()
    val filtered = remember(contacts, filterRole) {
        if (filterRole == "Todos") contacts else contacts.filter { it.rol == filterRole }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Contacts,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Contactos y Jornales", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Clientes, proveedores y trabajadores",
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
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre *") },
                    placeholder = { Text("Ej. Don Pedro López") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_name_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(contactRoles) { item ->
                        FilterChip(
                            selected = rol == item,
                            onClick = { rol = item },
                            label = { Text(item) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = saldoText,
                        onValueChange = { saldoText = it },
                        label = {
                            Text(
                                when (rol) {
                                    "Cliente" -> "Por cobrar"
                                    "Proveedor" -> "Por pagar"
                                    else -> "Jornal/Saldo"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    label = { Text("Notas / días trabajados") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (nombre.isNotBlank()) {
                            val saldo = saldoText.trim().replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            onSaveContact(
                                FarmContactEntity(
                                    id = editingId,
                                    nombre = nombre.trim(),
                                    rol = rol,
                                    telefono = telefono.trim(),
                                    saldoPendiente = saldo,
                                    nota = nota.trim()
                                )
                            )
                            editingId = 0
                            nombre = ""
                            telefono = ""
                            saldoText = ""
                            nota = ""
                        }
                    },
                    enabled = nombre.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("contact_save_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (editingId == 0) "Guardar contacto" else "Actualizar contacto")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Todos") + contactRoles) { item ->
                        FilterChip(
                            selected = filterRole == item,
                            onClick = { filterRole = item },
                            label = { Text(item) }
                        )
                    }
                }

                if (filtered.isEmpty()) {
                    Text(
                        text = "Sin contactos registrados todavía.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    filtered.forEach { contact ->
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
                                        text = "${contact.nombre} · ${contact.rol}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (contact.telefono.isNotBlank()) {
                                        Text(
                                            text = "Tel: ${contact.telefono}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (contact.saldoPendiente > 0) {
                                        val prefix = when (contact.rol) {
                                            "Cliente" -> "Por cobrar: "
                                            "Proveedor" -> "Por pagar: "
                                            else -> "Saldo/Jornal: "
                                        }
                                        Text(
                                            text = prefix + formatAppCurrency(contact.saldoPendiente),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (contact.nota.isNotBlank()) {
                                        Text(
                                            text = contact.nota,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingId = contact.id
                                        nombre = contact.nombre
                                        rol = contact.rol
                                        telefono = contact.telefono
                                        saldoText = if (contact.saldoPendiente > 0) formatDecimal(contact.saldoPendiente) else ""
                                        nota = contact.nota
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar contacto", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = { onDeleteContact(contact) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Eliminar contacto", tint = MaterialTheme.colorScheme.error)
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
