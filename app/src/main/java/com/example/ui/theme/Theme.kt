package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MileageDarkColorScheme = darkColorScheme(
    primary = WalkPurpleAccent,
    onPrimary = TextPrimary,
    primaryContainer = WalkVioletMid,
    onPrimaryContainer = TextPrimary,
    secondary = VehicleSkyAccent,
    onSecondary = NightBg,
    secondaryContainer = VehicleBlueMid,
    onSecondaryContainer = TextPrimary,
    tertiary = WalkMagentaGlow,
    onTertiary = TextPrimary,
    background = NightBg,
    onBackground = TextPrimary,
    surface = NightSurface,
    onSurface = TextPrimary,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = NightBorder,
    error = RoseStop,
    onError = TextPrimary
)

val MileageShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MileageTrackerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MileageDarkColorScheme,
        typography = Typography,
        shapes = MileageShapes,
        content = content
    )
}
