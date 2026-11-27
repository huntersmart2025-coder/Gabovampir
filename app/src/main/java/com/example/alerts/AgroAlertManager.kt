package com.example.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.AgroDashboardData
import com.example.ui.navigation.AgroRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AgroAlertSeverity {
    URGENT,
    WARNING
}

data class AgroAlertItem(
    val id: String,
    val title: String,
    val detail: String,
    val targetRoute: String,
    val severity: AgroAlertSeverity
)

class AgroAlertManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "agrogestion_alertas_sonoras"
        private const val CHANNEL_NAME = "Alertas Finca en Orden con Sonido"
        private const val PREFS_NAME = "agrogestion_alert_prefs"
        private const val KEY_SOUND_ENABLED = "sound_alerts_enabled"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureNotificationChannel()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas sonoras de riego, sanidad animal, stock bajo y labores urgentes"
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
                setSound(soundUri, audioAttributes)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun playAlertSound(urgent: Boolean = true) {
        try {
            val soundType = if (urgent) {
                RingtoneManager.TYPE_NOTIFICATION
            } else {
                RingtoneManager.TYPE_NOTIFICATION
            }
            val uri = RingtoneManager.getDefaultUri(soundType)
            val ringtone = uri?.let { RingtoneManager.getRingtone(context, it) }
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.isLooping = false
                }
                ringtone.play()
                return
            }
        } catch (_: Exception) {
            // Fall through to ToneGenerator
        }

        CoroutineScope(Dispatchers.Default).launch {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 95)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                if (urgent) {
                    delay(380)
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
                }
                delay(400)
                tone.release()
            } catch (_: Exception) {
                // Ignore audio hardware failures
            }
        }
    }

    fun triggerAlert(
        title: String,
        message: String,
        urgent: Boolean = true,
        notificationId: Int = (System.currentTimeMillis() % 100000).toInt()
    ) {
        if (isSoundEnabled()) {
            playAlertSound(urgent)
        }
        sendNotification(title, message, notificationId)
    }

    fun sendNotification(title: String, message: String, notificationId: Int = 1001) {
        if (!hasNotificationPermission()) return

        ensureNotificationChannel()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = if (isSoundEnabled()) {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        } else {
            null
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (soundUri != null) {
            builder.setSound(soundUri)
            builder.setVibrate(longArrayOf(0L, 250L, 120L, 250L))
        } else {
            builder.setSilent(true)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked mid-flight
        }
    }

    fun buildActiveAlerts(data: AgroDashboardData): List<AgroAlertItem> {
        val alerts = mutableListOf<AgroAlertItem>()

        data.plots
            .filter { it.humedadRiego == "Riego requerido" }
            .forEach { plot ->
                alerts.add(
                    AgroAlertItem(
                        id = "plot_${plot.id}",
                        title = "Riego requerido: ${plot.nombre}",
                        detail = "${plot.cultivo} (${plot.etapa}) necesita programación de riego.",
                        targetRoute = AgroRoutes.CROPS,
                        severity = AgroAlertSeverity.URGENT
                    )
                )
            }

        data.livestock
            .filter { it.estadoSalud != "Saludable" }
            .forEach { animal ->
                alerts.add(
                    AgroAlertItem(
                        id = "livestock_${animal.id}",
                        title = "${animal.estadoSalud}: ${animal.nombreOLote}",
                        detail = "${animal.cantidadCabezas} cab. (${animal.especie}) · Arete ${animal.areteId}",
                        targetRoute = AgroRoutes.LIVESTOCK,
                        severity = AgroAlertSeverity.URGENT
                    )
                )
            }

        data.supplies
            .filter { it.cantidad <= it.stockMinimo }
            .forEach { supply ->
                alerts.add(
                    AgroAlertItem(
                        id = "supply_${supply.id}",
                        title = "Stock bajo: ${supply.nombre}",
                        detail = "Quedan ${supply.cantidad} ${supply.unidad} (mínimo ${supply.stockMinimo}).",
                        targetRoute = AgroRoutes.SUPPLIES,
                        severity = AgroAlertSeverity.WARNING
                    )
                )
            }

        data.tasks
            .filter { !it.completada && it.prioridad == "Alta" }
            .forEach { task ->
                alerts.add(
                    AgroAlertItem(
                        id = "task_${task.id}",
                        title = "Labor urgente: ${task.titulo}",
                        detail = "${task.areaRelacionada} · ${task.fechaProgramada}",
                        targetRoute = AgroRoutes.DASHBOARD,
                        severity = AgroAlertSeverity.URGENT
                    )
                )
            }

        return alerts
    }
}
