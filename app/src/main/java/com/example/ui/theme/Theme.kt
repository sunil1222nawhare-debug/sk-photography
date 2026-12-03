package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighest = androidx.compose.ui.graphics.Color(0xFF2D2C35)

private val SkLuxuryColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepGoldContainer,
    onPrimaryContainer = LuminousGold,
    secondary = LuminousGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedCard,
    onSecondaryContainer = IvoryWhite,
    tertiary = BurnishedGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryWhite,
    surface = DeepCharcoal,
    onSurface = IvoryWhite,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = WarmSilver,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepCharcoal,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = ColorTokenHighest,
    outline = SubtleOutline,
    outlineVariant = GoldHairline,
    error = ErrorCrimson,
    onError = ObsidianBlack
)

val SkLuxuryShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SKPhotographyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkLuxuryColorScheme,
        typography = Typography,
        shapes = SkLuxuryShapes,
        content = content
    )
}
