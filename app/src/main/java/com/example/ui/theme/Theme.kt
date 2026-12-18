package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AgroLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftSageContainer,
    onPrimaryContainer = OnSoftSage,
    secondary = HarvestAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmWheatContainer,
    onSecondaryContainer = OnWarmWheat,
    tertiary = SoilTeal,
    onTertiary = Color.White,
    tertiaryContainer = MistTealContainer,
    onTertiaryContainer = OnMistTeal,
    background = LinenBackground,
    onBackground = CharcoalSoil,
    surface = AlabasterSurface,
    onSurface = CharcoalSoil,
    surfaceVariant = OatSurfaceVariant,
    onSurfaceVariant = MutedMossText,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = EarthOutline,
    outlineVariant = EarthOutlineVariant,
    error = AlertTerracotta,
    onError = Color.White,
    errorContainer = AlertTerracottaContainer,
    onErrorContainer = Color(0xFF5F140E)
)

private val AgroDarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = Color(0xFF042613),
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = SoftSageContainer,
    secondary = DarkAmberSecondary,
    onSecondary = Color(0xFF362000),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = WarmWheatContainer,
    tertiary = DarkTealTertiary,
    onTertiary = Color(0xFF032638),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = MistTealContainer,
    background = DarkLoamBackground,
    onBackground = DarkTextPrimary,
    surface = DarkPineSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkPineElevated,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkSurfaceLowest,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkPineSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkPineElevated,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = AlertTerracottaContainer
)

val AgroShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AgroGestionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AgroDarkColorScheme else AgroLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AgroTypography,
        shapes = AgroShapes,
        content = content
    )
}
