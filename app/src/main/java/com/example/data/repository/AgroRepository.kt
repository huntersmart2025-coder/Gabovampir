package com.example.data.repository

import com.example.data.local.AgroDao
import com.example.data.local.FarmContactEntity
import com.example.data.local.FarmReminderEntity
import com.example.data.local.FarmTaskEntity
import com.example.data.local.LivestockEntity
import com.example.data.local.PlotEntity
import com.example.data.local.RecordEventEntity
import com.example.data.local.SupplyEntity
import com.example.data.local.TransactionEntity
import kotlinx.coroutines.flow.Flow

class AgroRepository(private val dao: AgroDao) {
    val plots: Flow<List<PlotEntity>> = dao.observePlots()
    val livestock: Flow<List<LivestockEntity>> = dao.observeLivestock()
    val tasks: Flow<List<FarmTaskEntity>> = dao.observeTasks()
    val supplies: Flow<List<SupplyEntity>> = dao.observeSupplies()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val events: Flow<List<RecordEventEntity>> = dao.observeAllEvents()
    val contacts: Flow<List<FarmContactEntity>> = dao.observeContacts()
    val reminders: Flow<List<FarmReminderEntity>> = dao.observeReminders()

    suspend fun savePlot(plot: PlotEntity) {
        if (plot.id == 0) dao.insertPlot(plot) else dao.updatePlot(plot)
    }

    suspend fun deletePlot(plot: PlotEntity) {
        dao.deleteEventsForOwner("PARCELA", plot.id)
        dao.deletePlot(plot)
    }

    suspend fun saveLivestock(animal: LivestockEntity) {
        if (animal.id == 0) dao.insertLivestock(animal) else dao.updateLivestock(animal)
    }

    suspend fun deleteLivestock(animal: LivestockEntity) {
        dao.deleteEventsForOwner("GANADO", animal.id)
        dao.deleteLivestock(animal)
    }

    suspend fun saveTask(task: FarmTaskEntity) {
        if (task.id == 0) dao.insertTask(task) else dao.updateTask(task)
    }

    suspend fun deleteTask(task: FarmTaskEntity) = dao.deleteTask(task)

    suspend fun saveSupply(supply: SupplyEntity) {
        if (supply.id == 0) dao.insertSupply(supply) else dao.updateSupply(supply)
    }

    suspend fun adjustSupplyQuantity(supply: SupplyEntity, delta: Double) {
        val nextQty = (supply.cantidad + delta).coerceAtLeast(0.0)
        dao.updateSupply(
            supply.copy(
                cantidad = nextQty,
                actualizadoEn = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSupply(supply: SupplyEntity) = dao.deleteSupply(supply)

    suspend fun addTransaction(transaction: TransactionEntity) = dao.insertTransaction(transaction)

    suspend fun saveTransaction(transaction: TransactionEntity) {
        if (transaction.id == 0) dao.insertTransaction(transaction) else dao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) = dao.deleteTransaction(transaction)

    suspend fun addRecordEvent(event: RecordEventEntity) = dao.insertEvent(event)

    suspend fun deleteRecordEvent(event: RecordEventEntity) = dao.deleteEvent(event)

    suspend fun saveContact(contact: FarmContactEntity) {
        if (contact.id == 0) dao.insertContact(contact) else dao.updateContact(contact)
    }

    suspend fun deleteContact(contact: FarmContactEntity) = dao.deleteContact(contact)

    suspend fun saveReminder(reminder: FarmReminderEntity): Long {
        return if (reminder.id == 0) {
            dao.insertReminder(reminder)
        } else {
            dao.updateReminder(reminder)
            reminder.id.toLong()
        }
    }

    suspend fun deleteReminder(reminder: FarmReminderEntity) = dao.deleteReminder(reminder)

    suspend fun getReminderById(id: Int): FarmReminderEntity? = dao.getReminderById(id)

    suspend fun restoreAllData(
        plots: List<PlotEntity>,
        livestock: List<LivestockEntity>,
        tasks: List<FarmTaskEntity>,
        supplies: List<SupplyEntity>,
        transactions: List<TransactionEntity>,
        events: List<RecordEventEntity> = emptyList(),
        contacts: List<FarmContactEntity> = emptyList(),
        reminders: List<FarmReminderEntity> = emptyList()
    ) = dao.replaceAllData(plots, livestock, tasks, supplies, transactions, events, contacts, reminders)

    suspend fun loadDemoFarmData() {
        val demoPlots = listOf(
            PlotEntity(
                nombre = "Lote El Mirador",
                tipoCultivo = "Cereales y Granos",
                cultivo = "Maíz Amarillo",
                hectareas = 14.5,
                etapa = "Floración",
                humedadRiego = "Óptima",
                fechaSiembra = "12 sep 2026",
                rendimientoEstimadoTon = 82.0,
                notas = "Fertilización foliar completada sin plagas."
            ),
            PlotEntity(
                nombre = "Parcela San Isidro",
                tipoCultivo = "Café y Cacao",
                cultivo = "Café Arábica",
                hectareas = 8.0,
                etapa = "Cosecha",
                humedadRiego = "Óptima",
                fechaSiembra = "05 mar 2024",
                rendimientoEstimadoTon = 18.5,
                notas = "Recolección selectiva en sector norte."
            ),
            PlotEntity(
                nombre = "Potrero La Vega",
                tipoCultivo = "Forrajes",
                cultivo = "Alfalfa Forrajera",
                hectareas = 11.2,
                etapa = "Crecimiento",
                humedadRiego = "Riego requerido",
                fechaSiembra = "02 oct 2026",
                rendimientoEstimadoTon = 45.0,
                notas = "Programar riego por aspersión mañana temprano."
            )
        )

        val demoLivestock = listOf(
            LivestockEntity(
                areteId = "BOV-104",
                nombreOLote = "Lote Lechero Norte",
                especie = "Bovino",
                raza = "Holstein",
                cantidadCabezas = 24,
                pesoPromedioKg = 540.0,
                estadoSalud = "Saludable",
                produccionDiaria = "460 L leche/día",
                ultimaRevision = "20 Nov 2026",
                notas = "Ordeño de mañana y tarde estable."
            ),
            LivestockEntity(
                areteId = "BOV-218",
                nombreOLote = "Novillos Engorda",
                especie = "Bovino",
                raza = "Brahman",
                cantidadCabezas = 18,
                pesoPromedioKg = 415.0,
                estadoSalud = "Vacunación",
                produccionDiaria = "+1.1 kg/día",
                ultimaRevision = "14 Nov 2026",
                notas = "Pendiente refuerzo contra fiebre aftosa."
            ),
            LivestockEntity(
                areteId = "POR-032",
                nombreOLote = "Corral Ceba 2",
                especie = "Porcino",
                raza = "Duroc / Landrace",
                cantidadCabezas = 35,
                pesoPromedioKg = 78.5,
                estadoSalud = "Saludable",
                produccionDiaria = "Crecimiento fase 2",
                ultimaRevision = "22 Nov 2026",
                notas = "Buena conversión alimenticia."
            )
        )

        val demoTasks = listOf(
            FarmTaskEntity(
                titulo = "Activar riego en Potrero La Vega",
                categoria = "Riego",
                areaRelacionada = "Potrero La Vega",
                fechaProgramada = "Hoy · 06:30",
                prioridad = "Alta",
                completada = false
            ),
            FarmTaskEntity(
                titulo = "Aplicar refuerzo vacuna a Novillos Engorda",
                categoria = "Ganado",
                areaRelacionada = "BOV-218",
                fechaProgramada = "Mañana · 08:00",
                prioridad = "Alta",
                completada = false
            ),
            FarmTaskEntity(
                titulo = "Calibrar sembradora y revisar filtros de tractor",
                categoria = "Mantenimiento",
                areaRelacionada = "Taller Central",
                fechaProgramada = "26 Nov",
                prioridad = "Media",
                completada = false
            ),
            FarmTaskEntity(
                titulo = "Registro de cosecha lote café sector norte",
                categoria = "Cultivos",
                areaRelacionada = "Parcela San Isidro",
                fechaProgramada = "23 Nov",
                prioridad = "Media",
                completada = true
            )
        )

        val demoSupplies = listOf(
            SupplyEntity(
                nombre = "Urea Granulada 46%",
                categoria = "Fertilizantes",
                cantidad = 18.0,
                unidad = "sacos",
                stockMinimo = 10.0,
                ubicacion = "Bodega A"
            ),
            SupplyEntity(
                nombre = "Semilla Maíz Híbrido DK",
                categoria = "Semillas",
                cantidad = 4.0,
                unidad = "sacos",
                stockMinimo = 6.0,
                ubicacion = "Cuarto Frío"
            ),
            SupplyEntity(
                nombre = "Concentrado Lechero 18%",
                categoria = "Alimento",
                cantidad = 32.0,
                unidad = "sacos",
                stockMinimo = 15.0,
                ubicacion = "Establo Principal"
            ),
            SupplyEntity(
                nombre = "Ivermectina Veterinaria",
                categoria = "Medicamentos",
                cantidad = 3.0,
                unidad = "frascos",
                stockMinimo = 5.0,
                ubicacion = "Botiquín Pecuario"
            ),
            SupplyEntity(
                nombre = "Diésel Agrícola",
                categoria = "Combustible",
                cantidad = 420.0,
                unidad = "L",
                stockMinimo = 150.0,
                ubicacion = "Tanque Sur"
            )
        )

        val demoTransactions = listOf(
            TransactionEntity(
                concepto = "Venta de leche fresca semanal",
                tipo = "Ingreso",
                categoria = "Ganado/Leche",
                monto = 2480.0,
                fecha = "23 Nov 2026",
                notas = "3,100 L entregados a planta láctea"
            ),
            TransactionEntity(
                concepto = "Anticipo cosecha Café Arábica",
                tipo = "Ingreso",
                categoria = "Cosecha",
                monto = 4250.0,
                fecha = "19 Nov 2026",
                notas = "Primer lote pergamino seco"
            ),
            TransactionEntity(
                concepto = "Compra de concentrado y sales minerales",
                tipo = "Gasto",
                categoria = "Insumos",
                monto = 1120.0,
                fecha = "18 Nov 2026",
                notas = "Reposición mensual establo"
            ),
            TransactionEntity(
                concepto = "Jornales de recolección y poda",
                tipo = "Gasto",
                categoria = "Mano de Obra",
                monto = 890.0,
                fecha = "16 Nov 2026",
                notas = "6 trabajadores · semana 46"
            ),
            TransactionEntity(
                concepto = "Mantenimiento bomba de riego",
                tipo = "Gasto",
                categoria = "Maquinaria",
                monto = 340.0,
                fecha = "12 Nov 2026",
                notas = "Cambio de sellos y empaques"
            )
        )

        dao.insertPlots(demoPlots)
        dao.insertLivestockList(demoLivestock)
        dao.insertTasks(demoTasks)
        dao.insertSupplies(demoSupplies)
        dao.insertTransactions(demoTransactions)
    }
}
