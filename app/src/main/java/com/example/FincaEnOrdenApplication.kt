package com.example

import android.app.Application
import com.example.ads.AdMobManager

/**
 * Clase Application de Finca en Orden para inicializar servicios globales
 * como el SDK de Google Mobile Ads desde el arranque en frío.
 */
class FincaEnOrdenApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AdMobManager.initializeAsync(this)
    }
}
