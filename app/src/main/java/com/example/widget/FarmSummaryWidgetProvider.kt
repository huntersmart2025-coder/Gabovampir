package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AgroDatabase
import com.example.preferences.FarmPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FarmSummaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllInternal(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, FarmSummaryWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                updateAllInternal(context, manager, ids)
            }
        }

        private suspend fun updateAllInternal(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray
        ) {
            val dao = AgroDatabase.getInstance(context).agroDao()
            val currency = FarmPreferences(context).getCurrency()
            val tasks = dao.observeTasks().first()
            val supplies = dao.observeSupplies().first()
            val transactions = dao.observeTransactions().first()

            val pendingTasks = tasks.count { !it.completada }
            val lowStock = supplies.count { it.cantidad <= it.stockMinimo }
            val income = transactions.filter { it.tipo == "Ingreso" }.sumOf { it.monto }
            val expense = transactions.filter { it.tipo == "Gasto" }.sumOf { it.monto }
            val balance = income - expense

            val launchIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_farm_summary).apply {
                    setTextViewText(R.id.widget_balance, "Balance: ${currency.format(balance)}")
                    setTextViewText(
                        R.id.widget_tasks,
                        if (pendingTasks == 1) "1 labor pendiente" else "$pendingTasks labores pendientes"
                    )
                    setTextViewText(
                        R.id.widget_alerts,
                        if (lowStock == 0) "Stock al día" else "$lowStock stock bajo"
                    )
                    setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
