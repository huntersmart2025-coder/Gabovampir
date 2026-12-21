package com.example.ui.components

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val ADMOB_BANNER_RELEASE_ID = "ca-app-pub-6116464485857945/7980640676"
private const val ADMOB_BANNER_TEST_ID = "ca-app-pub-3940256099942544/6300978111"

/**
 * Banner discreto de Google AdMob.
 * - Usa el ID oficial de prueba en compilaciones debug para evitar tráfico inválido.
 * - Usa el ID real en release para Google Play.
 * - Se oculta sin ocupar espacio cuando no hay conexión o si el anuncio no carga.
 */
@Composable
fun AdBanner(
    modifier: Modifier = Modifier
) {
    if (LocalInspectionMode.current) return

    val context = LocalContext.current
    val unitId = if (BuildConfig.DEBUG) ADMOB_BANNER_TEST_ID else ADMOB_BANNER_RELEASE_ID
    var adLoaded by remember { mutableStateOf(false) }

    val adView = remember(context, unitId) {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = unitId
                visibility = View.GONE
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        adLoaded = true
                        visibility = View.VISIBLE
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adLoaded = false
                        visibility = View.GONE
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    }

    if (adView == null) return

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView.destroy() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(MaterialTheme.colorScheme.surface)
            .testTag("admob_banner_container"),
        contentAlignment = Alignment.Center
    ) {
        if (adLoaded) {
            HorizontalDivider(
                modifier = Modifier.align(Alignment.TopCenter),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
        AndroidView(
            factory = { adView },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (adLoaded) 2.dp else 0.dp)
        )
    }
}
