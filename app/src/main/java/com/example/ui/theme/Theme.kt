package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PyronDarkColorScheme = darkColorScheme(
    primary = PyronEmber,
    onPrimary = TextPrimary,
    primaryContainer = PyronEmberContainer,
    onPrimaryContainer = PyronEmberSoft,
    secondary = SolarAmber,
    onSecondary = PyronObsidian,
    secondaryContainer = SolarAmberContainer,
    onSecondaryContainer = SolarAmber,
    tertiary = VoltCyan,
    onTertiary = PyronObsidian,
    tertiaryContainer = VoltCyanContainer,
    onTertiaryContainer = VoltCyan,
    background = PyronObsidian,
    onBackground = TextPrimary,
    surface = PyronSurface,
    onSurface = TextPrimary,
    surfaceVariant = PyronSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PyronObsidian,
    surfaceContainerLow = PyronSurface,
    surfaceContainer = PyronSurfaceElevated,
    surfaceContainerHigh = PyronSurfaceHighest,
    outline = PyronBorder,
    outlineVariant = PyronBorder,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonAlert
)

val PyronShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PyronBoostTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PyronDarkColorScheme,
        typography = PyronTypography,
        shapes = PyronShapes,
        content = content
    )
}
