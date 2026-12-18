package com.example.preferences

import android.content.Context
import java.text.NumberFormat
import java.util.Locale

enum class ThemeMode(val storageKey: String, val label: String) {
    SYSTEM("SYSTEM", "Sistema"),
    LIGHT("LIGHT", "Claro"),
    DARK("DARK", "Oscuro");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

enum class FarmCurrency(
    val code: String,
    val symbol: String,
    val countryLabel: String,
    private val language: String,
    private val country: String
) {
    USD("USD", "$", "Dólares (EE. UU.)", "en", "US"),
    MXN("MXN", "$", "México", "es", "MX"),
    COP("COP", "$", "Colombia", "es", "CO"),
    PEN("PEN", "S/", "Perú", "es", "PE"),
    ARS("ARS", "$", "Argentina", "es", "AR"),
    CLP("CLP", "$", "Chile", "es", "CL"),
    EUR("EUR", "€", "España / Europa", "es", "ES"),
    GTQ("GTQ", "Q", "Guatemala", "es", "GT"),
    CRC("CRC", "₡", "Costa Rica", "es", "CR"),
    BOB("BOB", "Bs", "Bolivia", "es", "BO"),
    HNL("HNL", "L", "Honduras", "es", "HN"),
    DOP("DOP", "RD$", "Rep. Dominicana", "es", "DO"),
    UYU("UYU", "\$U", "Uruguay", "es", "UY"),
    PYG("PYG", "₲", "Paraguay", "es", "PY");

    fun format(amount: Double): String {
        val locale = Locale.forLanguageTag("$language-$country")
        val hasDecimals = amount % 1.0 != 0.0
        val formatter = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = if (hasDecimals) 2 else 0
            maximumFractionDigits = if (hasDecimals) 2 else 0
        }
        val sign = if (amount < 0) "-" else ""
        return "$sign$symbol${formatter.format(kotlin.math.abs(amount))}"
    }

    companion object {
        fun fromCode(code: String?): FarmCurrency =
            entries.firstOrNull { it.code == code } ?: USD
    }
}

class FarmPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getThemeMode(): ThemeMode = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.storageKey))

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    fun getCurrency(): FarmCurrency = FarmCurrency.fromCode(prefs.getString(KEY_CURRENCY_CODE, FarmCurrency.USD.code))

    fun setCurrency(currency: FarmCurrency) {
        prefs.edit().putString(KEY_CURRENCY_CODE, currency.code).apply()
    }

    fun isAppLockEnabled(): Boolean = prefs.getBoolean(KEY_APP_LOCK_ENABLED, false)

    fun setAppLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "finca_en_orden_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_CURRENCY_CODE = "currency_code"
        private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
    }
}
