package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ChoinkaColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = PineMidnight,
    primaryContainer = PineSurfaceHigh,
    onPrimaryContainer = SoftGold,
    secondary = CranberryRed,
    onSecondary = FrostedCream,
    secondaryContainer = CranberryContainer,
    onSecondaryContainer = FrostedCream,
    tertiary = EvergreenAccent,
    onTertiary = PineMidnight,
    background = PineMidnight,
    onBackground = FrostedCream,
    surface = PineDeep,
    onSurface = FrostedCream,
    surfaceVariant = PineCard,
    onSurfaceVariant = WarmSand,
    surfaceContainer = PineCard,
    surfaceContainerHigh = PineSurfaceHigh,
    outline = OutlinePine,
    outlineVariant = OutlinePine.copy(alpha = 0.5f)
)

private val ChoinkaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ChoinkaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChoinkaColorScheme,
        typography = ChoinkaTypography,
        shapes = ChoinkaShapes,
        content = content
    )
}
