package com.example.data.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.preferences.FarmCurrency
import com.example.ui.AgroDashboardData
import com.example.ui.components.formatDecimal
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FarmPdfReportGenerator {
    private const val PAGE_WIDTH = 595 // A4 width in pt
    private const val PAGE_HEIGHT = 842 // A4 height in pt
    private const val MARGIN = 36f

    private val brandDark = Color.parseColor("#145338")
    private val brandAccent = Color.parseColor("#1B6B4A")
    private val brandTint = Color.parseColor("#E8F3EE")
    private val textDark = Color.parseColor("#1A2420")
    private val textMuted = Color.parseColor("#54645D")
    private val lineColor = Color.parseColor("#DCE6E1")
    private val incomeColor = Color.parseColor("#1B6B4A")
    private val expenseColor = Color.parseColor("#B34232")

    fun writeReport(
        outputStream: OutputStream,
        data: AgroDashboardData,
        currency: FarmCurrency
    ) {
        val doc = PdfDocument()
        val state = PdfCursor(doc)

        try {
            state.startNewPage()
            drawHeader(state, currency)
            drawKpiGrid(state, data, currency)

            drawSectionTitle(state, "Finanzas y Movimientos Recientes")
            drawSummaryLine(
                state,
                "Ingresos: ${currency.format(data.totalIngresos)}",
                incomeColor
            )
            drawSummaryLine(
                state,
                "Gastos: ${currency.format(data.totalGastos)}",
                expenseColor
            )
            drawSummaryLine(
                state,
                "Balance neto: ${currency.format(data.balanceNeto)}",
                if (data.balanceNeto >= 0) incomeColor else expenseColor,
                bold = true
            )
            state.y += 6f
            if (data.transactions.isEmpty()) {
                drawMutedText(state, "Sin movimientos financieros registrados.")
            } else {
                data.transactions.take(25).forEach { tx ->
                    val sign = if (tx.tipo == "Ingreso") "+" else "-"
                    val color = if (tx.tipo == "Ingreso") incomeColor else expenseColor
                    drawRow(
                        state,
                        left = "${tx.concepto} (${tx.categoria})",
                        sub = tx.fecha,
                        right = "$sign${currency.format(tx.monto)}",
                        rightColor = color
                    )
                }
            }

            drawSectionTitle(state, "Parcelas y Cultivos (${data.plots.size})")
            if (data.plots.isEmpty()) {
                drawMutedText(state, "Sin parcelas registradas.")
            } else {
                data.plots.forEach { plot ->
                    drawRow(
                        state,
                        left = "${plot.nombre} · ${plot.cultivo}",
                        sub = "${plot.etapa} · ${plot.humedadRiego} · Siembra: ${plot.fechaSiembra}",
                        right = "${formatDecimal(plot.hectareas)} m²",
                        rightColor = brandDark
                    )
                }
            }

            drawSectionTitle(state, "Ganado y Lotes (${data.totalCabezas} cab.)")
            if (data.livestock.isEmpty()) {
                drawMutedText(state, "Sin lotes ganaderos registrados.")
            } else {
                data.livestock.forEach { animal ->
                    drawRow(
                        state,
                        left = "${animal.nombreOLote} · ${animal.especie}",
                        sub = "Arete ${animal.areteId} · ${animal.estadoSalud} · ${formatDecimal(animal.pesoPromedioKg)} kg",
                        right = "${animal.cantidadCabezas} cab.",
                        rightColor = if (animal.estadoSalud == "Saludable") brandDark else expenseColor
                    )
                }
            }

            drawSectionTitle(state, "Bodega e Insumos (${data.supplies.size})")
            if (data.supplies.isEmpty()) {
                drawMutedText(state, "Sin insumos registrados.")
            } else {
                data.supplies.forEach { supply ->
                    val low = supply.cantidad <= supply.stockMinimo
                    drawRow(
                        state,
                        left = "${supply.nombre} (${supply.categoria})",
                        sub = "Ubicación: ${supply.ubicacion} · Mínimo: ${formatDecimal(supply.stockMinimo)} ${supply.unidad}",
                        right = "${formatDecimal(supply.cantidad)} ${supply.unidad}" + if (low) " (!)" else "",
                        rightColor = if (low) expenseColor else brandDark
                    )
                }
            }

            if (data.contacts.isNotEmpty()) {
                drawSectionTitle(state, "Contactos y Cuentas Pendientes (${data.contacts.size})")
                data.contacts.forEach { contact ->
                    drawRow(
                        state,
                        left = "${contact.nombre} · ${contact.rol}",
                        sub = listOfNotNull(
                            contact.telefono.takeIf { it.isNotBlank() },
                            contact.nota.takeIf { it.isNotBlank() }
                        ).joinToString(" · ").ifEmpty { "Sin notas" },
                        right = currency.format(contact.saldoPendiente),
                        rightColor = if (contact.saldoPendiente > 0) expenseColor else textMuted
                    )
                }
            }

            state.finishCurrentPage()
            doc.writeTo(outputStream)
        } finally {
            doc.close()
        }
    }

    private fun drawHeader(state: PdfCursor, currency: FarmCurrency) {
        val canvas = state.canvas
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = brandDark }
        val rect = RectF(0f, 0f, PAGE_WIDTH.toFloat(), 96f)
        canvas.drawRect(rect, bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Finca en Orden", MARGIN, 42f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CFE8DC")
            textSize = 11f
        }
        val dateStr = SimpleDateFormat("dd 'de' MMMM yyyy · HH:mm", Locale.forLanguageTag("es-ES"))
            .format(Date())
        canvas.drawText("Reporte ejecutivo agropecuario · Generado el $dateStr", MARGIN, 64f, subPaint)
        canvas.drawText("Moneda activa: ${currency.code} (${currency.countryLabel})", MARGIN, 80f, subPaint)
        state.y = 118f
    }

    private fun drawKpiGrid(state: PdfCursor, data: AgroDashboardData, currency: FarmCurrency) {
        val canvas = state.canvas
        val gap = 10f
        val boxW = (PAGE_WIDTH - MARGIN * 2 - gap * 3) / 4f
        val boxH = 54f
        val items = listOf(
            "Superficie" to "${formatDecimal(data.totalHectareas)} m²",
            "Ganado" to "${data.totalCabezas} cab.",
            "Alertas stock" to "${data.insumosStockBajo}",
            "Balance neto" to currency.format(data.balanceNeto)
        )

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = brandTint }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 8.5f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brandDark
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        items.forEachIndexed { idx, (label, value) ->
            val left = MARGIN + idx * (boxW + gap)
            val rect = RectF(left, state.y, left + boxW, state.y + boxH)
            canvas.drawRoundRect(rect, 8f, 8f, bgPaint)
            canvas.drawText(label, left + 10f, state.y + 19f, labelPaint)
            canvas.drawText(truncate(value, 14), left + 10f, state.y + 40f, valPaint)
        }
        state.y += boxH + 18f
    }

    private fun drawSectionTitle(state: PdfCursor, title: String) {
        state.ensureSpace(48f)
        state.y += 6f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brandAccent
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        state.canvas.drawText(title, MARGIN, state.y, paint)
        state.y += 5f
        val linePaint = Paint().apply {
            color = brandAccent
            strokeWidth = 1.2f
        }
        state.canvas.drawLine(MARGIN, state.y, PAGE_WIDTH - MARGIN, state.y, linePaint)
        state.y += 14f
    }

    private fun drawSummaryLine(state: PdfCursor, text: String, color: Int, bold: Boolean = false) {
        state.ensureSpace(18f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = if (bold) 11f else 10f
            typeface = Typeface.create(
                Typeface.DEFAULT,
                if (bold) Typeface.BOLD else Typeface.NORMAL
            )
        }
        state.canvas.drawText(text, MARGIN, state.y, paint)
        state.y += 15f
    }

    private fun drawMutedText(state: PdfCursor, text: String) {
        state.ensureSpace(18f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 9.5f
        }
        state.canvas.drawText(text, MARGIN, state.y, paint)
        state.y += 16f
    }

    private fun drawRow(
        state: PdfCursor,
        left: String,
        sub: String,
        right: String,
        rightColor: Int
    ) {
        state.ensureSpace(34f)
        val canvas = state.canvas
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textDark
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 8.5f
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = rightColor
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dividerPaint = Paint().apply {
            color = lineColor
            strokeWidth = 0.6f
        }

        canvas.drawText(truncate(left, 56), MARGIN, state.y, leftPaint)
        canvas.drawText(truncate(right, 22), PAGE_WIDTH - MARGIN, state.y, rightPaint)
        state.y += 11f
        canvas.drawText(truncate(sub, 78), MARGIN, state.y, subPaint)
        state.y += 7f
        canvas.drawLine(MARGIN, state.y, PAGE_WIDTH - MARGIN, state.y, dividerPaint)
        state.y += 12f
    }

    private fun truncate(text: String, maxChars: Int): String {
        val clean = text.replace("\n", " ").trim()
        return if (clean.length > maxChars) clean.take(maxChars - 1) + "…" else clean
    }

    private class PdfCursor(private val doc: PdfDocument) {
        private var currentPage: PdfDocument.Page? = null
        private var pageNumber = 0
        var y = MARGIN
        val canvas: Canvas get() = currentPage!!.canvas

        fun startNewPage() {
            finishCurrentPage()
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            currentPage = doc.startPage(info)
            y = MARGIN + 10f
            drawFooter(pageNumber)
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 44f) {
                startNewPage()
            }
        }

        fun finishCurrentPage() {
            currentPage?.let { doc.finishPage(it) }
            currentPage = null
        }

        private fun drawFooter(number: Int) {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 8f
            }
            val rightFooter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 8f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("Finca en Orden · Documento generado localmente", MARGIN, PAGE_HEIGHT - 18f, footerPaint)
            canvas.drawText("Página $number", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 18f, rightFooter)
        }
    }
}
