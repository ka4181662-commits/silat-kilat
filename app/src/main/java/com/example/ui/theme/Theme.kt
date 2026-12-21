package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SilatDarkColorScheme = darkColorScheme(
    primary = BaraMerapi,
    onPrimary = GadingText,
    primaryContainer = BaraMerapiDark,
    onPrimaryContainer = GadingText,
    secondary = GiokSegara,
    onSecondary = ObsidianNight,
    secondaryContainer = GiokSegaraDark,
    onSecondaryContainer = GadingText,
    tertiary = EmasKeris,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = GadingText,
    surface = TempleStone,
    onSurface = GadingText,
    surfaceVariant = TempleStoneElevated,
    onSurfaceVariant = GadingMuted,
    outline = TempleBorder,
    error = MerahDarahBright,
    onError = GadingText
)

private val SilatShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SilatKalaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SilatDarkColorScheme,
        typography = SilatTypography,
        shapes = SilatShapes,
        content = content
    )
}
