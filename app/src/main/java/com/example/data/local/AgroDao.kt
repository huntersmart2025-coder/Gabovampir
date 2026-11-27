package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
}
