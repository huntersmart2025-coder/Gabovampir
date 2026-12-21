package com.example

import android.app.Application
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Clase Application de Finca en Orden.
 * Inicializa Google Mobile Ads (AdMob) en segundo plano para mantener un arranque fluido.
 */
class FincaEnOrdenApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            runCatching {
                MobileAds.initialize(this@FincaEnOrdenApplication) {}
            }
        }
    }
}
