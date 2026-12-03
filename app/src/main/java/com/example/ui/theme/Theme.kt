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

private val WarriorLightColorScheme = lightColorScheme(
    primary = DeepMagenta,
    onPrimary = Color.White,
    primaryContainer = BlushPinkContainer,
    onPrimaryContainer = DeepMagentaDark,
    secondary = HotPink,
    onSecondary = Color.White,
    secondaryContainer = BlushPink,
    onSecondaryContainer = DeepMagenta,
    tertiary = ChampagneGold,
    onTertiary = VelvetBlack,
    tertiaryContainer = ChampagneGoldSoft,
    onTertiaryContainer = Espresso,
    background = WarmIvory,
    onBackground = Espresso,
    surface = WarmIvory,
    onSurface = Espresso,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = EspressoMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmIvory,
    surfaceContainer = SoftBeige,
    surfaceContainerHigh = BlushPink,
    surfaceContainerHighest = WarmSand,
    outline = RoseBorder,
    outlineVariant = WarmSand,
    error = CrisisCrimson,
    onError = Color.White,
    errorContainer = CrisisSoft,
    onErrorContainer = CrisisCrimson
)

private val WarriorDarkColorScheme = darkColorScheme(
    primary = HotPinkVibrant,
    onPrimary = VelvetBlack,
    primaryContainer = DeepMagenta,
    onPrimaryContainer = BlushPink,
    secondary = ChampagneGoldLight,
    onSecondary = VelvetBlack,
    secondaryContainer = VelvetCard,
    onSecondaryContainer = ChampagneGoldSoft,
    tertiary = ChampagneGold,
    onTertiary = VelvetBlack,
    tertiaryContainer = Color(0xFF3E2D1A),
    onTertiaryContainer = ChampagneGoldLight,
    background = VelvetBlack,
    onBackground = WarmIvory,
    surface = VelvetSurface,
    onSurface = WarmIvory,
    surfaceVariant = VelvetCard,
    onSurfaceVariant = Color(0xFFD8C2CB),
    surfaceContainerLowest = Color(0xFF120B0E),
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = VelvetCard,
    surfaceContainerHigh = Color(0xFF3B2430),
    surfaceContainerHighest = Color(0xFF472C3A),
    outline = Color(0xFF6B4757),
    outlineVariant = Color(0xFF4A2E3B),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val WarriorShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WarriorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WarriorDarkColorScheme else WarriorLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WarriorTypography,
        shapes = WarriorShapes,
        content = content
    )
}
