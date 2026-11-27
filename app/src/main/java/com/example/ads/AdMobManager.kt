package com.example.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Clase dedicada a inicializar y configurar el SDK de Google Mobile Ads (AdMob)
 * en segundo plano siguiendo las mejores prácticas de Google Play Store.
 */
object AdMobManager {

    private const val TAG = "AdMobManager"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initializationStarted = AtomicBoolean(false)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    /**
     * Inicializa el SDK de Google Mobile Ads una sola vez en un hilo secundario
     * para evitar bloqueos en el hilo principal durante el arranque de la app.
     */
    fun initializeAsync(context: Context) {
        if (!initializationStarted.compareAndSet(false, true)) return

        val appContext = context.applicationContext
        scope.launch {
            runCatching {
                val requestConfiguration = RequestConfiguration.Builder()
                    .setTagForChildDirectedTreatment(
                        RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED
                    )
                    .setTagForUnderAgeOfConsent(
                        RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED
                    )
                    .build()
                MobileAds.setRequestConfiguration(requestConfiguration)

                MobileAds.initialize(appContext) { initializationStatus ->
                    val adapterCount = initializationStatus.adapterStatusMap.size
                    Log.d(TAG, "Google Mobile Ads inicializado ($adapterCount adaptadores).")
                    _isInitialized.value = true
                }
            }.onFailure { error ->
                Log.e(TAG, "Error inicializando Google Mobile Ads", error)
                initializationStarted.set(false)
            }
        }
    }

    fun buildAdRequest(): AdRequest = AdRequest.Builder().build()

    fun getAdaptiveBannerSize(context: Context, maxWidthDp: Int): AdSize {
        val safeWidth = maxWidthDp.coerceAtLeast(320)
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, safeWidth)
    }
}
