package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parcelas")
data class PlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipoCultivo: String = "Cereales y Granos",
    val cultivo: String,
    val hectareas: Double,
    val etapa: String, // Siembra, Crecimiento, Floración, Cosecha, Descanso
    val humedadRiego: String, // Óptima, Riego requerido, Encharcada
    val fechaSiembra: String,
    val rendimientoEstimadoTon: Double,
    val notas: String = "",
    val fotoPath: String = "",
    val actualizadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "ganado")
data class LivestockEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val areteId: String,
    val nombreOLote: String,
    val especie: String, // Bovino, Porcino, Ovino, Caprino, Avícola, Equino
    val raza: String,
    val cantidadCabezas: Int = 1,
    val pesoPromedioKg: Double,
    val estadoSalud: String, // Saludable, Vacunación, En tratamiento
    val produccionDiaria: String = "", // Ej: "18 L leche/día"
    val ultimaRevision: String,
    val notas: String = "",
    val fotoPath: String = "",
    val actualizadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "tareas_campo")
data class FarmTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val categoria: String, // Cultivos, Ganado, Riego, Mantenimiento
    val areaRelacionada: String,
    val fechaProgramada: String,
    val prioridad: String, // Alta, Media, Baja
    val completada: Boolean = false,
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "insumos")
data class SupplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String, // Semillas, Fertilizantes, Alimento, Medicamentos, Combustible
    val cantidad: Double,
    val unidad: String, // kg, L, sacos, dosis
    val stockMinimo: Double,
    val ubicacion: String = "Bodega Principal",
    val actualizadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "transacciones")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val concepto: String,
    val tipo: String, // Ingreso, Gasto
    val categoria: String, // Cosecha, Ganado/Leche, Insumos, Mano de Obra, Maquinaria
    val monto: Double,
    val fecha: String,
    val notas: String = "",
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "bitacora_eventos")
data class RecordEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ownerType: String, // PARCELA o GANADO
    val ownerId: Int,
    val titulo: String,
    val detalle: String = "",
    val fecha: String,
    val creadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "contactos")
data class FarmContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val rol: String, // Cliente, Proveedor, Trabajador
    val telefono: String = "",
    val saldoPendiente: Double = 0.0, // >0 por cobrar / pagar o jornales acumulados
    val nota: String = "",
    val actualizadoEn: Long = System.currentTimeMillis()
)

@Entity(tableName = "recordatorios")
data class FarmReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val categoria: String, // Vacunación, Cosecha, Riego, Revisión, Pago
    val fechaMs: Long,
    val fechaTexto: String,
    val repetirDias: Int = 0, // 0 = una vez, 30, 90, etc.
    val activo: Boolean = true,
    val creadoEn: Long = System.currentTimeMillis()
)
