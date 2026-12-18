package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MonthlyBarPoint(
    val sortKey: Int,
    val label: String,
    val ingresos: Double,
    val gastos: Double
)

private val monthNameMap = mapOf(
    "ene" to 0, "enero" to 0,
    "feb" to 1, "febrero" to 1,
    "mar" to 2, "marzo" to 2,
    "abr" to 3, "abril" to 3,
    "may" to 4, "mayo" to 4,
    "jun" to 5, "junio" to 5,
    "jul" to 6, "julio" to 6,
    "ago" to 7, "agosto" to 7,
    "sep" to 8, "sept" to 8, "septiembre" to 8,
    "oct" to 9, "octubre" to 9,
    "nov" to 10, "noviembre" to 10,
    "dic" to 11, "diciembre" to 11
)

private val monthShortLabels = listOf(
    "Ene", "Feb", "Mar", "Abr", "May", "Jun",
    "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
)

private fun parseMonthKey(tx: TransactionEntity): Pair<Int, String> {
    val clean = tx.fecha.lowercase(Locale.forLanguageTag("es-ES")).replace(".", " ").trim()
    val tokens = clean.split(Regex("[\\s/-]+")).filter { it.isNotBlank() }
    var detectedMonth: Int? = null
    var detectedYear: Int? = null

    for (token in tokens) {
        if (detectedMonth == null && monthNameMap.containsKey(token)) {
            detectedMonth = monthNameMap[token]
        } else if (token.length == 4 && token.all { it.isDigit() }) {
            detectedYear = token.toIntOrNull()
        }
    }

    if (detectedMonth != null) {
        val year = detectedYear ?: Calendar.getInstance().get(Calendar.YEAR)
        val sortKey = year * 100 + detectedMonth
        val label = "${monthShortLabels[detectedMonth]} ${year % 100}"
        return sortKey to label
    }

    // Try numeric dd/MM/yyyy fallback
    val numericDate = runCatching {
        SimpleDateFormat("dd/MM/yyyy", Locale.US).parse(tx.fecha.trim())
    }.getOrNull()
    val date = numericDate ?: Date(tx.creadoEn)
    val cal = Calendar.getInstance().apply { time = date }
    val m = cal.get(Calendar.MONTH)
    val y = cal.get(Calendar.YEAR)
    return (y * 100 + m) to "${monthShortLabels[m]} ${y % 100}"
}

@Composable
fun MonthlyFinanceChartCard(
    transactions: List<TransactionEntity>,
    modifier: Modifier = Modifier
) {
    val points = remember(transactions) {
        transactions
            .groupBy { parseMonthKey(it) }
            .map { (keyPair, list) ->
                MonthlyBarPoint(
                    sortKey = keyPair.first,
                    label = keyPair.second,
                    ingresos = list.filter { it.tipo == "Ingreso" }.sumOf { it.monto },
                    gastos = list.filter { it.tipo == "Gasto" }.sumOf { it.monto }
                )
            }
            .sortedBy { it.sortKey }
            .takeLast(6)
    }

    if (points.isEmpty()) return

    val incomeColor = MaterialTheme.colorScheme.primary
    val expenseColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val maxVal = remember(points) {
        points.maxOf { maxOf(it.ingresos, it.gastos) }.coerceAtLeast(1.0)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                Text(
                    text = "Evolución mensual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = incomeColor, label = "Ingresos")
                    LegendDot(color = expenseColor, label = "Gastos")
                }
            }

            Text(
                text = "Máximo del período: ${formatAppCurrency(maxVal)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val chartHeight = size.height - 6.dp.toPx()
                val slotWidth = size.width / points.size.toFloat()
                val barWidth = (slotWidth * 0.28f).coerceAtMost(24.dp.toPx())
                val innerGap = 4.dp.toPx()

                // Horizontal gridlines
                listOf(0f, 0.5f, 1f).forEach { fraction ->
                    val y = chartHeight - chartHeight * fraction + 2.dp.toPx()
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                points.forEachIndexed { index, point ->
                    val centerX = slotWidth * index + slotWidth / 2f
                    val incomeH = ((point.ingresos / maxVal) * chartHeight).toFloat()
                        .coerceAtLeast(if (point.ingresos > 0) 4.dp.toPx() else 0f)
                    val expenseH = ((point.gastos / maxVal) * chartHeight).toFloat()
                        .coerceAtLeast(if (point.gastos > 0) 4.dp.toPx() else 0f)

                    if (incomeH > 0f) {
                        drawRoundRect(
                            color = incomeColor,
                            topLeft = Offset(centerX - barWidth - innerGap / 2f, chartHeight - incomeH + 2.dp.toPx()),
                            size = Size(barWidth, incomeH),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                    }
                    if (expenseH > 0f) {
                        drawRoundRect(
                            color = expenseColor,
                            topLeft = Offset(centerX + innerGap / 2f, chartHeight - expenseH + 2.dp.toPx()),
                            size = Size(barWidth, expenseH),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                points.forEach { point ->
                    Text(
                        text = point.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
