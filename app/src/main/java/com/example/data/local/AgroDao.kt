package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgroDao {
    // Parcelas y Cultivos
    @Query("SELECT * FROM parcelas ORDER BY actualizadoEn DESC")
    fun observePlots(): Flow<List<PlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlot(plot: PlotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlots(plots: List<PlotEntity>)

    @Update
    suspend fun updatePlot(plot: PlotEntity)

    @Delete
    suspend fun deletePlot(plot: PlotEntity)

    // Ganado
    @Query("SELECT * FROM ganado ORDER BY actualizadoEn DESC")
    fun observeLivestock(): Flow<List<LivestockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLivestock(item: LivestockEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLivestockList(items: List<LivestockEntity>)

    @Update
    suspend fun updateLivestock(item: LivestockEntity)

    @Delete
    suspend fun deleteLivestock(item: LivestockEntity)

    // Tareas de campo
    @Query("SELECT * FROM tareas_campo ORDER BY completada ASC, creadoEn DESC")
    fun observeTasks(): Flow<List<FarmTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: FarmTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<FarmTaskEntity>)

    @Update
    suspend fun updateTask(task: FarmTaskEntity)

    @Delete
    suspend fun deleteTask(task: FarmTaskEntity)

    // Insumos
    @Query("SELECT * FROM insumos ORDER BY nombre ASC")
    fun observeSupplies(): Flow<List<SupplyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupply(supply: SupplyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplies(supplies: List<SupplyEntity>)

    @Update
    suspend fun updateSupply(supply: SupplyEntity)

    @Delete
    suspend fun deleteSupply(supply: SupplyEntity)

    // Finanzas
    @Query("SELECT * FROM transacciones ORDER BY creadoEn DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    // Bitácora / Historial por parcela y ganado
    @Query("SELECT * FROM bitacora_eventos ORDER BY creadoEn DESC")
    fun observeAllEvents(): Flow<List<RecordEventEntity>>

    @Query("SELECT * FROM bitacora_eventos WHERE ownerType = :ownerType AND ownerId = :ownerId ORDER BY creadoEn DESC")
    fun observeEventsForOwner(ownerType: String, ownerId: Int): Flow<List<RecordEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: RecordEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<RecordEventEntity>)

    @Delete
    suspend fun deleteEvent(event: RecordEventEntity)

    @Query("DELETE FROM bitacora_eventos WHERE ownerType = :ownerType AND ownerId = :ownerId")
    suspend fun deleteEventsForOwner(ownerType: String, ownerId: Int)

    // Contactos (clientes, proveedores, trabajadores)
    @Query("SELECT * FROM contactos ORDER BY rol ASC, nombre ASC")
    fun observeContacts(): Flow<List<FarmContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: FarmContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<FarmContactEntity>)

    @Update
    suspend fun updateContact(contact: FarmContactEntity)

    @Delete
    suspend fun deleteContact(contact: FarmContactEntity)

    // Recordatorios automáticos
    @Query("SELECT * FROM recordatorios ORDER BY activo DESC, fechaMs ASC")
    fun observeReminders(): Flow<List<FarmReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: FarmReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<FarmReminderEntity>)

    @Update
    suspend fun updateReminder(reminder: FarmReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: FarmReminderEntity)

    @Query("SELECT * FROM recordatorios WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: Int): FarmReminderEntity?

    // Respaldo y restauración completa
    @Query("DELETE FROM parcelas")
    suspend fun clearPlots()

    @Query("DELETE FROM ganado")
    suspend fun clearLivestock()

    @Query("DELETE FROM tareas_campo")
    suspend fun clearTasks()

    @Query("DELETE FROM insumos")
    suspend fun clearSupplies()

    @Query("DELETE FROM transacciones")
    suspend fun clearTransactions()

    @Query("DELETE FROM bitacora_eventos")
    suspend fun clearEvents()

    @Query("DELETE FROM contactos")
    suspend fun clearContacts()

    @Query("DELETE FROM recordatorios")
    suspend fun clearReminders()

    @Transaction
    suspend fun replaceAllData(
        plots: List<PlotEntity>,
        livestock: List<LivestockEntity>,
        tasks: List<FarmTaskEntity>,
        supplies: List<SupplyEntity>,
        transactions: List<TransactionEntity>,
        events: List<RecordEventEntity> = emptyList(),
        contacts: List<FarmContactEntity> = emptyList(),
        reminders: List<FarmReminderEntity> = emptyList()
    ) {
        clearPlots()
        clearLivestock()
        clearTasks()
        clearSupplies()
        clearTransactions()
        clearEvents()
        clearContacts()
        clearReminders()
        if (plots.isNotEmpty()) insertPlots(plots)
        if (livestock.isNotEmpty()) insertLivestockList(livestock)
        if (tasks.isNotEmpty()) insertTasks(tasks)
        if (supplies.isNotEmpty()) insertSupplies(supplies)
        if (transactions.isNotEmpty()) insertTransactions(transactions)
        if (events.isNotEmpty()) insertEvents(events)
        if (contacts.isNotEmpty()) insertContacts(contacts)
        if (reminders.isNotEmpty()) insertReminders(reminders)
    }
}
