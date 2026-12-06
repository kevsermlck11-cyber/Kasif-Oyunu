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

private val LightAdventureColorScheme = lightColorScheme(
    primary = AdventureGreen,
    onPrimary = Color.White,
    primaryContainer = AdventureGreenContainer,
    onPrimaryContainer = Color(0xFF0B3B24),
    secondary = TreasureAmber,
    onSecondary = Color.White,
    secondaryContainer = TreasureAmberContainer,
    onSecondaryContainer = Color(0xFF4A2B00),
    tertiary = NightSkyNavy,
    onTertiary = Color.White,
    tertiaryContainer = NightSkyContainer,
    onTertiaryContainer = NightSkyDeep,
    background = ParchmentCream,
    onBackground = InkBrown,
    surface = ParchmentSurface,
    onSurface = InkBrown,
    surfaceVariant = ParchmentDeep,
    onSurfaceVariant = InkMuted,
    error = GentleCoral,
    onError = Color.White,
    errorContainer = GentleCoralContainer,
    onErrorContainer = Color(0xFF5E1118),
    outline = Color(0xFFC5B38F)
)

private val DarkAdventureColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF0A3320),
    primaryContainer = Color(0xFF1B4D35),
    onPrimaryContainer = AdventureGreenContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF422800),
    secondaryContainer = Color(0xFF5D3A00),
    onSecondaryContainer = TreasureAmberContainer,
    tertiary = DarkTertiary,
    onTertiary = NightSkyDeep,
    tertiaryContainer = NightSkyNavy,
    onTertiaryContainer = NightSkyContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCBC1AA),
    error = Color(0xFFFF8990),
    onError = Color(0xFF5E1118),
    errorContainer = Color(0xFF6B2027),
    onErrorContainer = GentleCoralContainer,
    outline = Color(0xFF58655A)
)

val AdventureShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun KasifEfeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkAdventureColorScheme else LightAdventureColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AdventureShapes,
        content = content
    )
}
