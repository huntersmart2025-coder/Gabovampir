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
    outline = EarthOutline,
    outlineVariant = EarthOutlineVariant,
    error = AlertTerracotta,
    onError = Color.White,
    errorContainer = AlertTerracottaContainer,
    onErrorContainer = Color(0xFF5F140E)
)

private val AgroDarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = Color(0xFF062E14),
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = SoftSageContainer,
    secondary = DarkAmberSecondary,
    onSecondary = Color(0xFF331D00),
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = WarmWheatContainer,
    tertiary = DarkTealTertiary,
    onTertiary = Color(0xFF042731),
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = MistTealContainer,
    background = DarkLoamBackground,
    onBackground = DarkTextPrimary,
    surface = DarkPineSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkPineElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2F3A31),
    error = Color(0xFFF28B82),
    onError = Color(0xFF4A0E09),
    errorContainer = Color(0xFF6B1E17),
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
