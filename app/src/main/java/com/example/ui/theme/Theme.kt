package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SoccerStrikeColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = DeepNavy,
    primaryContainer = GrassGreen,
    onPrimaryContainer = PureWhite,
    secondary = ElectricBlue,
    onSecondary = PureWhite,
    secondaryContainer = NavyCard,
    onSecondaryContainer = SkyBlue,
    tertiary = CoralOrange,
    onTertiary = PureWhite,
    tertiaryContainer = WarmYellow,
    onTertiaryContainer = DeepNavy,
    background = DeepNavy,
    onBackground = PureWhite,
    surface = NavySurface,
    onSurface = PureWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SoftSlate,
    outline = NavyBorder,
    error = DangerRed,
    onError = PureWhite
)

val SoccerStrikeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SoccerStrikeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SoccerStrikeColorScheme,
        typography = AppTypography,
        shapes = SoccerStrikeShapes,
        content = content
    )
}
