package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BirthdayLightColorScheme = lightColorScheme(
    primary = RoyalAmethyst,
    onPrimary = PearlWhite,
    primaryContainer = LavenderMistSurface,
    onPrimaryContainer = DeepPlum,
    secondary = RosePink,
    onSecondary = PearlWhite,
    secondaryContainer = BlushCream,
    onSecondaryContainer = DeepRose,
    tertiary = RichGold,
    onTertiary = PlumInk,
    tertiaryContainer = ChampagneGold,
    onTertiaryContainer = DeepBronzeGold,
    background = IvoryWhite,
    onBackground = PlumInk,
    surface = PearlWhite,
    onSurface = PlumInk,
    surfaceVariant = SoftBlushSurface,
    onSurfaceVariant = MutedPlumInk,
    outline = SoftOutline
)

private val BirthdayDarkColorScheme = darkColorScheme(
    primary = LavenderPurple,
    onPrimary = VelvetNight,
    primaryContainer = DeepPlum,
    onPrimaryContainer = BlushCream,
    secondary = PastelPink,
    onSecondary = VelvetNight,
    secondaryContainer = TwilightViolet,
    onSecondaryContainer = BlushCream,
    tertiary = ChampagneGold,
    onTertiary = VelvetNight,
    tertiaryContainer = DeepBronzeGold,
    onTertiaryContainer = ChampagneGold,
    background = VelvetNight,
    onBackground = IvoryWhite,
    surface = TwilightViolet,
    onSurface = IvoryWhite,
    surfaceVariant = DeepPlum,
    onSurfaceVariant = PastelPink,
    outline = LavenderPurple
)

val BirthdayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun BirthdayMagicTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BirthdayDarkColorScheme else BirthdayLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = BirthdayTypography,
        shapes = BirthdayShapes,
        content = content
    )
}
