package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alerts.AgroAlertItem
import com.example.alerts.AgroAlertManager
import com.example.alerts.AgroReminderScheduler
import com.example.data.local.FarmContactEntity
import com.example.data.local.FarmReminderEntity
import com.example.data.local.FarmTaskEntity
import com.example.data.local.LivestockEntity
import com.example.data.local.PlotEntity
import com.example.data.local.RecordEventEntity
import com.example.data.local.SupplyEntity
import com.example.data.local.TransactionEntity
import com.example.data.media.FarmPhotoStorage
import com.example.data.repository.AgroRepository
import com.example.preferences.FarmCurrency
import com.example.preferences.FarmPreferences
import com.example.preferences.ThemeMode
import com.example.widget.FarmSummaryWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AgroScreenState {
    data object Loading : AgroScreenState
    data class Ready(
        val data: AgroDashboardData,
        val activeAlerts: List<AgroAlertItem>
    ) : AgroScreenState
}

data class AgroDashboardData(
    val plots: List<PlotEntity> = emptyList(),
    val livestock: List<LivestockEntity> = emptyList(),
    val tasks: List<FarmTaskEntity> = emptyList(),
    val supplies: List<SupplyEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val events: List<RecordEventEntity> = emptyList(),
    val contacts: List<FarmContactEntity> = emptyList(),
    val reminders: List<FarmReminderEntity> = emptyList()
) {
    val totalHectareas: Double get() = plots.sumOf { it.hectareas }
    val totalCabezas: Int get() = livestock.sumOf { it.cantidadCabezas }
    val animalesConAlerta: Int get() = livestock.count { it.estadoSalud != "Saludable" }
    val tareasPendientes: Int get() = tasks.count { !it.completada }
    val insumosStockBajo: Int get() = supplies.count { it.cantidad <= it.stockMinimo }
    val totalIngresos: Double get() = transactions.filter { it.tipo == "Ingreso" }.sumOf { it.monto }
    val totalGastos: Double get() = transactions.filter { it.tipo == "Gasto" }.sumOf { it.monto }
    val balanceNeto: Double get() = totalIngresos - totalGastos
    val isFarmEmpty: Boolean
        get() = plots.isEmpty() && livestock.isEmpty() && tasks.isEmpty() && supplies.isEmpty() && transactions.isEmpty()
}

class AgroViewModel(
    private val appContext: Context,
    private val repository: AgroRepository,
    private val alertManager: AgroAlertManager,
    private val farmPreferences: FarmPreferences
) : ViewModel() {

    private val _selectedPlotStage = MutableStateFlow("Todos")
    val selectedPlotStage: StateFlow<String> = _selectedPlotStage

    private val _selectedSpecies = MutableStateFlow("Todas")
    val selectedSpecies: StateFlow<String> = _selectedSpecies

    private val _selectedSupplyCategory = MutableStateFlow("Todos")
    val selectedSupplyCategory: StateFlow<String> = _selectedSupplyCategory

    private val _selectedTransactionType = MutableStateFlow("Todos")
    val selectedTransactionType: StateFlow<String> = _selectedTransactionType

    private val _soundAlertsEnabled = MutableStateFlow(alertManager.isSoundEnabled())
    val soundAlertsEnabled: StateFlow<Boolean> = _soundAlertsEnabled

    private val _themeMode = MutableStateFlow(farmPreferences.getThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode

    private val _currency = MutableStateFlow(farmPreferences.getCurrency())
    val currency: StateFlow<FarmCurrency> = _currency

    private val _appLockEnabled = MutableStateFlow(farmPreferences.isAppLockEnabled())
    val appLockEnabled: StateFlow<Boolean> = _appLockEnabled

    private val coreFlow = combine(
        repository.plots,
        repository.livestock,
        repository.tasks,
        repository.supplies,
        repository.transactions
    ) { plots, livestock, tasks, supplies, transactions ->
        AgroDashboardData(
            plots = plots,
            livestock = livestock,
            tasks = tasks,
            supplies = supplies,
            transactions = transactions
        )
    }

    private val extrasFlow = combine(
        repository.events,
        repository.contacts,
        repository.reminders
    ) { events, contacts, reminders ->
        Triple(events, contacts, reminders)
    }

    val screenState: StateFlow<AgroScreenState> = combine(coreFlow, extrasFlow) { core, extras ->
        val data = core.copy(
            events = extras.first,
            contacts = extras.second,
            reminders = extras.third
        )
        AgroScreenState.Ready(
            data = data,
            activeAlerts = alertManager.buildActiveAlerts(data)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AgroScreenState.Loading
    )

    private fun refreshWidget() {
        FarmSummaryWidgetProvider.refresh(appContext)
    }

    fun setPlotStageFilter(stage: String) {
        _selectedPlotStage.value = stage
    }

    fun setSpeciesFilter(species: String) {
        _selectedSpecies.value = species
    }

    fun setSupplyCategoryFilter(category: String) {
        _selectedSupplyCategory.value = category
    }

    fun setTransactionTypeFilter(type: String) {
        _selectedTransactionType.value = type
    }

    fun setSoundAlertsEnabled(enabled: Boolean) {
        _soundAlertsEnabled.value = enabled
        alertManager.setSoundEnabled(enabled)
        if (enabled) {
            alertManager.playAlertSound(urgent = false)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        farmPreferences.setThemeMode(mode)
    }

    fun setCurrency(currency: FarmCurrency) {
        _currency.value = currency
        farmPreferences.setCurrency(currency)
        refreshWidget()
    }

    fun setAppLockEnabled(enabled: Boolean) {
        _appLockEnabled.value = enabled
        farmPreferences.setAppLockEnabled(enabled)
    }

    fun testSoundAlert() {
        alertManager.triggerAlert(
            title = "Alerta sonora de Finca en Orden",
            message = "Las alertas de riego, sanidad animal y stock bajo emitirán sonido y notificación.",
            urgent = true,
            notificationId = 9001
        )
    }

    fun savePlot(plot: PlotEntity) {
        viewModelScope.launch {
            repository.savePlot(plot.copy(actualizadoEn = System.currentTimeMillis()))
            if (plot.humedadRiego == "Riego requerido") {
                alertManager.triggerAlert(
                    title = "Riego requerido: ${plot.nombre}",
                    message = "El cultivo ${plot.cultivo} necesita riego.",
                    urgent = true
                )
            }
        }
    }

    fun deletePlot(plot: PlotEntity) {
        viewModelScope.launch {
            FarmPhotoStorage.deletePhotoIfExists(plot.fotoPath)
            repository.deletePlot(plot)
        }
    }

    fun saveLivestock(animal: LivestockEntity) {
        viewModelScope.launch {
            repository.saveLivestock(animal.copy(actualizadoEn = System.currentTimeMillis()))
            if (animal.estadoSalud != "Saludable") {
                alertManager.triggerAlert(
                    title = "Alerta pecuaria: ${animal.nombreOLote}",
                    message = "${animal.estadoSalud} · Arete ${animal.areteId} (${animal.cantidadCabezas} cab.)",
                    urgent = true
                )
            }
        }
    }

    fun deleteLivestock(animal: LivestockEntity) {
        viewModelScope.launch {
            FarmPhotoStorage.deletePhotoIfExists(animal.fotoPath)
            repository.deleteLivestock(animal)
        }
    }

    fun saveTask(task: FarmTaskEntity) {
        viewModelScope.launch {
            repository.saveTask(task)
            refreshWidget()
            if (!task.completada && task.prioridad == "Alta") {
                alertManager.triggerAlert(
                    title = "Labor urgente programada",
                    message = "${task.titulo} · ${task.areaRelacionada} (${task.fechaProgramada})",
                    urgent = true
                )
            }
        }
    }

    fun toggleTaskCompleted(task: FarmTaskEntity) {
        viewModelScope.launch {
            repository.saveTask(task.copy(completada = !task.completada))
            refreshWidget()
        }
    }

    fun deleteTask(task: FarmTaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            refreshWidget()
        }
    }

    fun saveSupply(supply: SupplyEntity) {
        viewModelScope.launch {
            repository.saveSupply(supply.copy(actualizadoEn = System.currentTimeMillis()))
            refreshWidget()
            if (supply.cantidad <= supply.stockMinimo) {
                alertManager.triggerAlert(
                    title = "Stock bajo: ${supply.nombre}",
                    message = "Existencia actual: ${supply.cantidad} ${supply.unidad}.",
                    urgent = false
                )
            }
        }
    }

    fun adjustSupplyStock(supply: SupplyEntity, delta: Double) {
        viewModelScope.launch {
            repository.adjustSupplyQuantity(supply, delta)
            refreshWidget()
            val newQty = (supply.cantidad + delta).coerceAtLeast(0.0)
            if (delta < 0 && newQty <= supply.stockMinimo) {
                alertManager.triggerAlert(
                    title = "Stock bajo: ${supply.nombre}",
                    message = "Quedan $newQty ${supply.unidad} en ${supply.ubicacion}.",
                    urgent = false
                )
            }
        }
    }

    fun deleteSupply(supply: SupplyEntity) {
        viewModelScope.launch {
            repository.deleteSupply(supply)
            refreshWidget()
        }
    }

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.addTransaction(transaction)
            refreshWidget()
        }
    }

    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(transaction)
            refreshWidget()
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            refreshWidget()
        }
    }

    fun addRecordEvent(event: RecordEventEntity) {
        viewModelScope.launch { repository.addRecordEvent(event) }
    }

    fun deleteRecordEvent(event: RecordEventEntity) {
        viewModelScope.launch { repository.deleteRecordEvent(event) }
    }

    fun saveContact(contact: FarmContactEntity) {
        viewModelScope.launch {
            repository.saveContact(contact.copy(actualizadoEn = System.currentTimeMillis()))
        }
    }

    fun deleteContact(contact: FarmContactEntity) {
        viewModelScope.launch { repository.deleteContact(contact) }
    }

    fun saveReminder(reminder: FarmReminderEntity) {
        viewModelScope.launch {
            val savedId = repository.saveReminder(reminder).toInt()
            AgroReminderScheduler.schedule(appContext, reminder.copy(id = savedId))
        }
    }

    fun toggleReminder(reminder: FarmReminderEntity, active: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(activo = active)
            repository.saveReminder(updated)
            if (active) {
                AgroReminderScheduler.schedule(appContext, updated)
            } else {
                AgroReminderScheduler.cancel(appContext, reminder.id)
            }
        }
    }

    fun deleteReminder(reminder: FarmReminderEntity) {
        viewModelScope.launch {
            AgroReminderScheduler.cancel(appContext, reminder.id)
            repository.deleteReminder(reminder)
        }
    }

    fun restoreBackup(data: AgroDashboardData, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.restoreAllData(
                plots = data.plots,
                livestock = data.livestock,
                tasks = data.tasks,
                supplies = data.supplies,
                transactions = data.transactions,
                events = data.events,
                contacts = data.contacts,
                reminders = data.reminders
            )
            refreshWidget()
            onComplete()
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            repository.loadDemoFarmData()
            refreshWidget()
            alertManager.triggerAlert(
                title = "Finca de ejemplo cargada",
                message = "Tienes alertas activas de riego, vacunación y stock bajo en bodega.",
                urgent = true
            )
        }
    }

    class Factory(
        private val appContext: Context,
        private val repository: AgroRepository,
        private val alertManager: AgroAlertManager,
        private val farmPreferences: FarmPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AgroViewModel(appContext.applicationContext, repository, alertManager, farmPreferences) as T
        }
    }
}
