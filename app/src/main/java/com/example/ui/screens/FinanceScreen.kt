package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.components.AgroDatePickerField
import com.example.ui.components.AgroEmptyStateCard
import com.example.ui.components.AgroSearchField
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LocalFarmCurrency
import com.example.ui.components.MonthlyFinanceChartCard
import com.example.ui.components.formatAppCurrency
import com.example.ui.components.formatDecimal

private val transactionFilters = listOf("Todos", "Ingreso", "Gasto")

@Composable
fun FinanceScreen(
    transactions: List<TransactionEntity>,
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    onSaveTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var txPendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    val totalIngresos = remember(transactions) {
        transactions.filter { it.tipo == "Ingreso" }.sumOf { it.monto }
    }
    val totalGastos = remember(transactions) {
        transactions.filter { it.tipo == "Gasto" }.sumOf { it.monto }
    }
    val balance = totalIngresos - totalGastos

    val categoryBreakdown = remember(transactions, selectedType) {
        val base = if (selectedType == "Todos") transactions else transactions.filter { it.tipo == selectedType }
        base.groupBy { "${it.tipo}|${it.categoria}" }
            .map { (key, list) ->
                val parts = key.split("|", limit = 2)
                CategoryTotal(
                    tipo = parts[0],
                    categoria = parts.getOrElse(1) { "Otros" },
                    total = list.sumOf { it.monto }
                )
            }
            .sortedByDescending { it.total }
            .take(5)
    }

    val filtered = remember(transactions, selectedType, searchQuery) {
        val byType = if (selectedType == "Todos") transactions else transactions.filter { it.tipo == selectedType }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byType else byType.filter {
            it.concepto.lowercase().contains(q) ||
                it.categoria.lowercase().contains(q) ||
                it.fecha.lowercase().contains(q) ||
                it.notas.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                FinanceSummaryCard(
                    ingresos = totalIngresos,
                    gastos = totalGastos,
                    balance = balance,
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }

            if (transactions.isNotEmpty()) {
                item {
                    MonthlyFinanceChartCard(
                        transactions = transactions,
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            if (categoryBreakdown.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(
                        items = categoryBreakdown,
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    transactionFilters.forEach { filter ->
                        FilterChip(
                            selected = selectedType == filter,
                            onClick = { onTypeSelected(filter) },
                            label = {
                                Text(
                                    when (filter) {
                                        "Ingreso" -> "Ingresos"
                                        "Gasto" -> "Gastos"
                                        else -> "Todos"
                                    }
                                )
                            },
                            modifier = Modifier.testTag("finance_filter_$filter")
                        )
                    }
                }
            }

            if (transactions.isNotEmpty()) {
                item {
                    AgroSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Buscar concepto, categoría o fecha...",
                        testTag = "finance_search_input",
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    AgroEmptyStateCard(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = when {
                            transactions.isEmpty() -> "Sin movimientos registrados"
                            searchQuery.isNotBlank() -> "Sin coincidencias para \"$searchQuery\""
                            else -> "Sin movimientos de tipo $selectedType"
                        },
                        description = if (searchQuery.isNotBlank()) {
                            "Prueba buscando otro concepto o limpia el filtro."
                        } else {
                            "Registra ventas de cosecha, leche, ganado y gastos de insumos, jornales o maquinaria."
                        },
                        actionLabel = if (searchQuery.isNotBlank()) "Limpiar búsqueda" else "Registrar movimiento",
                        actionTestTag = "empty_add_transaction_button",
                        onActionClick = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else {
                                editingTransaction = null
                                showFormDialog = true
                            }
                        },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { item ->
                    TransactionRowCard(
                        transaction = item,
                        onEdit = {
                            editingTransaction = item
                            showFormDialog = true
                        },
                        onDelete = { txPendingDelete = item },
                        modifier = Modifier.widthIn(max = 760.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        FloatingActionButton(
            onClick = {
                editingTransaction = null
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_transaction"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_item))
        }
    }

    if (showFormDialog) {
        TransactionFormDialog(
            initialTransaction = editingTransaction,
            onDismiss = { showFormDialog = false },
            onSave = { tx ->
                onSaveTransaction(tx)
                showFormDialog = false
            }
        )
    }

    txPendingDelete?.let { tx ->
        ConfirmDeleteDialog(
            title = "¿Eliminar movimiento?",
            message = "Se eliminará \"${tx.concepto}\" (${tx.tipo}).",
            onConfirm = {
                onDeleteTransaction(tx)
                txPendingDelete = null
            },
            onDismiss = { txPendingDelete = null }
        )
    }
}

private data class CategoryTotal(
    val tipo: String,
    val categoria: String,
    val total: Double
)

@Composable
private fun CategoryBreakdownCard(
    items: List<CategoryTotal>,
    modifier: Modifier = Modifier
) {
    val maxTotal = (items.maxOfOrNull { it.total } ?: 1.0).coerceAtLeast(1.0)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Desglose por categoría",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            items.forEach { entry ->
                val isIncome = entry.tipo == "Ingreso"
                val ratio = (entry.total / maxTotal).toFloat().coerceIn(0.05f, 1f)
                val barColor = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${entry.categoria} · ${entry.tipo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = (if (isIncome) "+" else "-") + formatAppCurrency(entry.total),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = barColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(MaterialTheme.shapes.small),
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceSummaryCard(
    ingresos: Double,
    gastos: Double,
    balance: Double,
    modifier: Modifier = Modifier
) {
    val incomeColor = MaterialTheme.colorScheme.primary
    val expenseColor = MaterialTheme.colorScheme.error
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val totalFlow = (ingresos + gastos).coerceAtLeast(1.0)
    val incomeRatio = (ingresos / totalFlow).toFloat().coerceIn(0f, 1f)
    val currency = LocalFarmCurrency.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Balance Agropecuario",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = currency.code,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = formatAppCurrency(balance),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = if (balance >= 0) incomeColor else expenseColor
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = radius
                )
                if (ingresos > 0 || gastos > 0) {
                    val splitX = size.width * incomeRatio
                    if (splitX > 0f) {
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset.Zero,
                            size = Size(splitX, size.height),
                            cornerRadius = radius
                        )
                    }
                    if (size.width - splitX > 0f) {
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(splitX, 0f),
                            size = Size(size.width - splitX, size.height),
                            cornerRadius = radius
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Ingresos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatAppCurrency(ingresos),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = incomeColor
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Gastos",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatAppCurrency(gastos),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = expenseColor
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionRowCard(
    transaction: TransactionEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIncome = transaction.tipo == "Ingreso"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("transaction_card_${transaction.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = MaterialTheme.shapes.small,
                color = if (isIncome) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isIncome) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                        contentDescription = transaction.tipo,
                        tint = if (isIncome) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.concepto,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${transaction.categoria} · ${transaction.fecha}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (transaction.notas.isNotBlank()) {
                    Text(
                        text = transaction.notas,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = (if (isIncome) "+" else "-") + formatAppCurrency(transaction.monto),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("edit_transaction_${transaction.id}")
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
                    .testTag("delete_transaction_${transaction.id}")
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
private fun TransactionFormDialog(
    initialTransaction: TransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    var concepto by remember { mutableStateOf(initialTransaction?.concepto ?: "") }
    var tipo by remember { mutableStateOf(initialTransaction?.tipo ?: "Ingreso") }
    var categoria by remember { mutableStateOf(initialTransaction?.categoria ?: "") }
    var montoText by remember { mutableStateOf(initialTransaction?.monto?.let { formatDecimal(it) } ?: "") }
    var fecha by remember { mutableStateOf(initialTransaction?.fecha ?: "") }
    var notas by remember { mutableStateOf(initialTransaction?.notas ?: "") }
    val fieldColors = com.example.ui.components.agroTextFieldColors()
    val currency = LocalFarmCurrency.current

    val categoriasIngreso = listOf("Cosecha", "Ganado/Leche", "Otros")
    val categoriasGasto = listOf("Insumos", "Mano de Obra", "Maquinaria", "Sanidad")

    val categoriasActuales = if (tipo == "Ingreso") categoriasIngreso else categoriasGasto

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialTransaction == null) "Registrar movimiento" else "Editar movimiento",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = tipo == "Ingreso",
                        onClick = {
                            tipo = "Ingreso"
                            categoria = ""
                        },
                        label = { Text("Ingreso") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = tipo == "Gasto",
                        onClick = {
                            tipo = "Gasto"
                            categoria = ""
                        },
                        label = { Text("Gasto") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = concepto,
                    onValueChange = { concepto = it },
                    label = { Text("Concepto *") },
                    placeholder = { Text("Ej. Venta de maíz lote norte") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_concept_input")
                )
                OutlinedTextField(
                    value = montoText,
                    onValueChange = { montoText = it },
                    label = { Text("Monto (${currency.symbol}) *") },
                    placeholder = { Text("Ej. 1500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_amount_input")
                )
                AgroDatePickerField(
                    value = fecha,
                    onDateSelected = { fecha = it },
                    label = "Fecha del movimiento",
                    placeholder = "Selecciona en el calendario",
                    testTag = "tx_date_input"
                )
                Text("Categoría", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categoriasActuales.take(2).forEach { cat ->
                        FilterChip(
                            selected = categoria == cat,
                            onClick = { categoria = cat },
                            label = { Text(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (categoriasActuales.size > 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoriasActuales.drop(2).forEach { cat ->
                            FilterChip(
                                selected = categoria == cat,
                                onClick = { categoria = cat },
                                label = { Text(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notas,
                    onValueChange = { notas = it },
                    label = { Text("Notas (opcional)") },
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = montoText.trim().replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    if (concepto.isNotBlank() && amount > 0.0) {
                        onSave(
                            TransactionEntity(
                                id = initialTransaction?.id ?: 0,
                                concepto = concepto.trim(),
                                tipo = tipo,
                                categoria = categoria.ifEmpty { categoriasActuales.first() },
                                monto = amount,
                                fecha = fecha.trim().ifEmpty { "Sin fecha" },
                                notas = notas.trim(),
                                creadoEn = initialTransaction?.creadoEn ?: System.currentTimeMillis()
                            )
                        )
                    }
                },
                enabled = concepto.isNotBlank() && (montoText.trim().replace(",", ".").toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_tx_button")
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
