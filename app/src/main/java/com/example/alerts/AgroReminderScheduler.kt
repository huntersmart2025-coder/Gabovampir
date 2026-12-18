package com.example.alerts

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AgroDatabase
import com.example.data.local.FarmReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AgroReminderScheduler {
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
    const val EXTRA_REMINDER_CATEGORY = "extra_reminder_category"
    const val EXTRA_REPEAT_DAYS = "extra_repeat_days"

    fun schedule(context: Context, reminder: FarmReminderEntity) {
        if (!reminder.activo || reminder.id == 0) {
            cancel(context, reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAt = maxOf(reminder.fechaMs, System.currentTimeMillis() + 60_000L)
        val pendingIntent = buildPendingIntent(context, reminder)
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Fallback safe ignore
        }
    }

    fun cancel(context: Context, reminderId: Int) {
        if (reminderId == 0) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun buildPendingIntent(context: Context, reminder: FarmReminderEntity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminder.id)
            putExtra(EXTRA_REMINDER_TITLE, reminder.titulo)
            putExtra(EXTRA_REMINDER_CATEGORY, reminder.categoria)
            putExtra(EXTRA_REPEAT_DAYS, reminder.repetirDias)
        }
        return PendingIntent.getBroadcast(
            context,
            reminder.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AgroReminderScheduler.EXTRA_REMINDER_ID, 0)
        val title = intent.getStringExtra(AgroReminderScheduler.EXTRA_REMINDER_TITLE) ?: "Recordatorio agrícola"
        val category = intent.getStringExtra(AgroReminderScheduler.EXTRA_REMINDER_CATEGORY) ?: "Revisión"
        val repeatDays = intent.getIntExtra(AgroReminderScheduler.EXTRA_REPEAT_DAYS, 0)

        AgroAlertManager(context).sendNotification(
            title = "Recordatorio · $category",
            message = title,
            notificationId = 3000 + id
        )

        if (id > 0 && repeatDays > 0) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = AgroDatabase.getInstance(context).agroDao()
                    val existing = dao.getReminderById(id)
                    if (existing != null && existing.activo) {
                        val nextMs = System.currentTimeMillis() + repeatDays.toLong() * 86_400_000L
                        val updated = existing.copy(fechaMs = nextMs)
                        dao.updateReminder(updated)
                        AgroReminderScheduler.schedule(context, updated)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
