package com.example.data.backup

import com.example.data.local.FarmContactEntity
import com.example.data.local.FarmReminderEntity
import com.example.data.local.FarmTaskEntity
import com.example.data.local.LivestockEntity
import com.example.data.local.PlotEntity
import com.example.data.local.RecordEventEntity
import com.example.data.local.SupplyEntity
import com.example.data.local.TransactionEntity
import com.example.ui.AgroDashboardData
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

object FarmBackupManager {
    private const val BACKUP_FORMAT = "finca_en_orden_backup"
    private const val BACKUP_VERSION = 2

    fun encodeJsonBackup(data: AgroDashboardData): String {
        val root = JSONObject()
        root.put("format", BACKUP_FORMAT)
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        val plotsArray = JSONArray()
        data.plots.forEach { p ->
            plotsArray.put(
                JSONObject()
                    .put("id", p.id)
                    .put("nombre", p.nombre)
                    .put("tipoCultivo", p.tipoCultivo)
                    .put("cultivo", p.cultivo)
                    .put("hectareas", p.hectareas)
                    .put("etapa", p.etapa)
                    .put("humedadRiego", p.humedadRiego)
                    .put("fechaSiembra", p.fechaSiembra)
                    .put("rendimientoEstimadoTon", p.rendimientoEstimadoTon)
                    .put("notas", p.notas)
                    .put("actualizadoEn", p.actualizadoEn)
            )
        }
        root.put("parcelas", plotsArray)

        val livestockArray = JSONArray()
        data.livestock.forEach { l ->
            livestockArray.put(
                JSONObject()
                    .put("id", l.id)
                    .put("areteId", l.areteId)
                    .put("nombreOLote", l.nombreOLote)
                    .put("especie", l.especie)
                    .put("raza", l.raza)
                    .put("cantidadCabezas", l.cantidadCabezas)
                    .put("pesoPromedioKg", l.pesoPromedioKg)
                    .put("estadoSalud", l.estadoSalud)
                    .put("produccionDiaria", l.produccionDiaria)
                    .put("ultimaRevision", l.ultimaRevision)
                    .put("notas", l.notas)
                    .put("actualizadoEn", l.actualizadoEn)
            )
        }
        root.put("ganado", livestockArray)

        val tasksArray = JSONArray()
        data.tasks.forEach { t ->
            tasksArray.put(
                JSONObject()
                    .put("titulo", t.titulo)
                    .put("categoria", t.categoria)
                    .put("areaRelacionada", t.areaRelacionada)
                    .put("fechaProgramada", t.fechaProgramada)
                    .put("prioridad", t.prioridad)
                    .put("completada", t.completada)
                    .put("creadoEn", t.creadoEn)
            )
        }
        root.put("tareas_campo", tasksArray)

        val suppliesArray = JSONArray()
        data.supplies.forEach { s ->
            suppliesArray.put(
                JSONObject()
                    .put("nombre", s.nombre)
                    .put("categoria", s.categoria)
                    .put("cantidad", s.cantidad)
                    .put("unidad", s.unidad)
                    .put("stockMinimo", s.stockMinimo)
                    .put("ubicacion", s.ubicacion)
                    .put("actualizadoEn", s.actualizadoEn)
            )
        }
        root.put("insumos", suppliesArray)

        val txArray = JSONArray()
        data.transactions.forEach { tx ->
            txArray.put(
                JSONObject()
                    .put("concepto", tx.concepto)
                    .put("tipo", tx.tipo)
                    .put("categoria", tx.categoria)
                    .put("monto", tx.monto)
                    .put("fecha", tx.fecha)
                    .put("notas", tx.notas)
                    .put("creadoEn", tx.creadoEn)
            )
        }
        root.put("transacciones", txArray)

        val eventsArray = JSONArray()
        data.events.forEach { ev ->
            eventsArray.put(
                JSONObject()
                    .put("ownerType", ev.ownerType)
                    .put("ownerId", ev.ownerId)
                    .put("titulo", ev.titulo)
                    .put("detalle", ev.detalle)
                    .put("fecha", ev.fecha)
                    .put("creadoEn", ev.creadoEn)
            )
        }
        root.put("bitacora_eventos", eventsArray)

        val contactsArray = JSONArray()
        data.contacts.forEach { c ->
            contactsArray.put(
                JSONObject()
                    .put("nombre", c.nombre)
                    .put("rol", c.rol)
                    .put("telefono", c.telefono)
                    .put("saldoPendiente", c.saldoPendiente)
                    .put("nota", c.nota)
                    .put("actualizadoEn", c.actualizadoEn)
            )
        }
        root.put("contactos", contactsArray)

        val remindersArray = JSONArray()
        data.reminders.forEach { r ->
            remindersArray.put(
                JSONObject()
                    .put("titulo", r.titulo)
                    .put("categoria", r.categoria)
                    .put("fechaMs", r.fechaMs)
                    .put("fechaTexto", r.fechaTexto)
                    .put("repetirDias", r.repetirDias)
                    .put("activo", r.activo)
                    .put("creadoEn", r.creadoEn)
            )
        }
        root.put("recordatorios", remindersArray)

        return root.toString(2)
    }

    fun decodeJsonBackup(rawJson: String): Result<AgroDashboardData> = runCatching {
        val root = JSONObject(rawJson)
        val format = root.optString("format", "")
        if (format != BACKUP_FORMAT) {
            throw IllegalArgumentException("El archivo no es una copia de seguridad válida de Finca en Orden.")
        }

        val plots = mutableListOf<PlotEntity>()
        val plotsArray = root.optJSONArray("parcelas") ?: JSONArray()
        for (i in 0 until plotsArray.length()) {
            val obj = plotsArray.getJSONObject(i)
            plots.add(
                PlotEntity(
                    id = obj.optInt("id", 0),
                    nombre = obj.optString("nombre"),
                    tipoCultivo = obj.optString("tipoCultivo", "Cereales y Granos"),
                    cultivo = obj.optString("cultivo"),
                    hectareas = obj.optDouble("hectareas", 0.0),
                    etapa = obj.optString("etapa", "Siembra"),
                    humedadRiego = obj.optString("humedadRiego", "Óptima"),
                    fechaSiembra = obj.optString("fechaSiembra"),
                    rendimientoEstimadoTon = obj.optDouble("rendimientoEstimadoTon", 0.0),
                    notas = obj.optString("notas"),
                    fotoPath = "",
                    actualizadoEn = obj.optLong("actualizadoEn", System.currentTimeMillis())
                )
            )
        }

        val livestock = mutableListOf<LivestockEntity>()
        val livestockArray = root.optJSONArray("ganado") ?: JSONArray()
        for (i in 0 until livestockArray.length()) {
            val obj = livestockArray.getJSONObject(i)
            livestock.add(
                LivestockEntity(
                    id = obj.optInt("id", 0),
                    areteId = obj.optString("areteId", "SIN-ID"),
                    nombreOLote = obj.optString("nombreOLote"),
                    especie = obj.optString("especie", "Bovino"),
                    raza = obj.optString("raza", "Mestizo"),
                    cantidadCabezas = obj.optInt("cantidadCabezas", 1).coerceAtLeast(1),
                    pesoPromedioKg = obj.optDouble("pesoPromedioKg", 0.0),
                    estadoSalud = obj.optString("estadoSalud", "Saludable"),
                    produccionDiaria = obj.optString("produccionDiaria"),
                    ultimaRevision = obj.optString("ultimaRevision", "Hoy"),
                    notas = obj.optString("notas"),
                    fotoPath = "",
                    actualizadoEn = obj.optLong("actualizadoEn", System.currentTimeMillis())
                )
            )
        }

        val tasks = mutableListOf<FarmTaskEntity>()
        val tasksArray = root.optJSONArray("tareas_campo") ?: JSONArray()
        for (i in 0 until tasksArray.length()) {
            val obj = tasksArray.getJSONObject(i)
            tasks.add(
                FarmTaskEntity(
                    id = 0,
                    titulo = obj.optString("titulo"),
                    categoria = obj.optString("categoria", "Cultivos"),
                    areaRelacionada = obj.optString("areaRelacionada", "Finca general"),
                    fechaProgramada = obj.optString("fechaProgramada", "Sin fecha"),
                    prioridad = obj.optString("prioridad", "Media"),
                    completada = obj.optBoolean("completada", false),
                    creadoEn = obj.optLong("creadoEn", System.currentTimeMillis())
                )
            )
        }

        val supplies = mutableListOf<SupplyEntity>()
        val suppliesArray = root.optJSONArray("insumos") ?: JSONArray()
        for (i in 0 until suppliesArray.length()) {
            val obj = suppliesArray.getJSONObject(i)
            supplies.add(
                SupplyEntity(
                    id = 0,
                    nombre = obj.optString("nombre"),
                    categoria = obj.optString("categoria", "Semillas"),
                    cantidad = obj.optDouble("cantidad", 0.0),
                    unidad = obj.optString("unidad", "unidades"),
                    stockMinimo = obj.optDouble("stockMinimo", 1.0),
                    ubicacion = obj.optString("ubicacion", "Bodega Principal"),
                    actualizadoEn = obj.optLong("actualizadoEn", System.currentTimeMillis())
                )
            )
        }

        val transactions = mutableListOf<TransactionEntity>()
        val txArray = root.optJSONArray("transacciones") ?: JSONArray()
        for (i in 0 until txArray.length()) {
            val obj = txArray.getJSONObject(i)
            transactions.add(
                TransactionEntity(
                    id = 0,
                    concepto = obj.optString("concepto"),
                    tipo = obj.optString("tipo", "Ingreso"),
                    categoria = obj.optString("categoria", "Otros"),
                    monto = obj.optDouble("monto", 0.0),
                    fecha = obj.optString("fecha", "Sin fecha"),
                    notas = obj.optString("notas"),
                    creadoEn = obj.optLong("creadoEn", System.currentTimeMillis())
                )
            )
        }

        val events = mutableListOf<RecordEventEntity>()
        val eventsArray = root.optJSONArray("bitacora_eventos") ?: JSONArray()
        for (i in 0 until eventsArray.length()) {
            val obj = eventsArray.getJSONObject(i)
            events.add(
                RecordEventEntity(
                    id = 0,
                    ownerType = obj.optString("ownerType", "PARCELA"),
                    ownerId = obj.optInt("ownerId", 0),
                    titulo = obj.optString("titulo"),
                    detalle = obj.optString("detalle"),
                    fecha = obj.optString("fecha", "Sin fecha"),
                    creadoEn = obj.optLong("creadoEn", System.currentTimeMillis())
                )
            )
        }

        val contacts = mutableListOf<FarmContactEntity>()
        val contactsArray = root.optJSONArray("contactos") ?: JSONArray()
        for (i in 0 until contactsArray.length()) {
            val obj = contactsArray.getJSONObject(i)
            contacts.add(
                FarmContactEntity(
                    id = 0,
                    nombre = obj.optString("nombre"),
                    rol = obj.optString("rol", "Cliente"),
                    telefono = obj.optString("telefono"),
                    saldoPendiente = obj.optDouble("saldoPendiente", 0.0),
                    nota = obj.optString("nota"),
                    actualizadoEn = obj.optLong("actualizadoEn", System.currentTimeMillis())
                )
            )
        }

        val reminders = mutableListOf<FarmReminderEntity>()
        val remindersArray = root.optJSONArray("recordatorios") ?: JSONArray()
        for (i in 0 until remindersArray.length()) {
            val obj = remindersArray.getJSONObject(i)
            reminders.add(
                FarmReminderEntity(
                    id = 0,
                    titulo = obj.optString("titulo"),
                    categoria = obj.optString("categoria", "Revisión"),
                    fechaMs = obj.optLong("fechaMs", System.currentTimeMillis()),
                    fechaTexto = obj.optString("fechaTexto", "Sin fecha"),
                    repetirDias = obj.optInt("repetirDias", 0),
                    activo = obj.optBoolean("activo", true),
                    creadoEn = obj.optLong("creadoEn", System.currentTimeMillis())
                )
            )
        }

        AgroDashboardData(
            plots = plots,
            livestock = livestock,
            tasks = tasks,
            supplies = supplies,
            transactions = transactions,
            events = events,
            contacts = contacts,
            reminders = reminders
        )
    }

    fun encodeFinanceCsv(transactions: List<TransactionEntity>, currencyCode: String): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("Tipo,Concepto,Categoría,Monto ($currencyCode),Fecha,Notas")
        var totalIngresos = 0.0
        var totalGastos = 0.0
        transactions.forEach { tx ->
            if (tx.tipo == "Ingreso") totalIngresos += tx.monto else totalGastos += tx.monto
            val amountStr = String.format(Locale.US, "%.2f", tx.monto)
            sb.appendLine(
                listOf(
                    csvEscape(tx.tipo),
                    csvEscape(tx.concepto),
                    csvEscape(tx.categoria),
                    amountStr,
                    csvEscape(tx.fecha),
                    csvEscape(tx.notas)
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("Resumen,Total Ingresos,,${String.format(Locale.US, "%.2f", totalIngresos)},,")
        sb.appendLine("Resumen,Total Gastos,,${String.format(Locale.US, "%.2f", totalGastos)},,")
        sb.appendLine("Resumen,Balance Neto,,${String.format(Locale.US, "%.2f", totalIngresos - totalGastos)},,")
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val sanitized = value.replace("\r", " ").replace("\n", " ")
        return if (sanitized.contains(',') || sanitized.contains('"') || sanitized.contains(';')) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }
}
