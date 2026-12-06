package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZurheeLightColorScheme = lightColorScheme(
    primary = BrightElectricBlue,
    onPrimary = TextOnBlue,
    primaryContainer = ElectricCobalt,
    onPrimaryContainer = TextOnBlue,
    secondary = CyanGlow,
    onSecondary = TextOnBlue,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = ElectricCobalt,
    tertiary = RiskLow,
    onTertiary = TextOnBlue,
    background = IceCanvasTop,
    onBackground = PrimaryText,
    surface = CardFrostedSolid,
    onSurface = PrimaryText,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = SecondaryText,
    outline = GlassBorder,
    outlineVariant = GlassBorderBright,
    error = RiskHigh,
    onError = TextOnBlue
)

val ZurheeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ZurheeMedTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZurheeLightColorScheme,
        typography = ZurheeTypography,
        shapes = ZurheeShapes,
        content = content
    )
}
