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

private val MochiLightColorScheme = lightColorScheme(
    primary = StrawberryPink,
    onPrimary = Color.White,
    primaryContainer = StrawberryMilk,
    onPrimaryContainer = CocoaText,
    secondary = MintAccent,
    onSecondary = Color.White,
    secondaryContainer = MintCream,
    onSecondaryContainer = CocoaText,
    tertiary = LavenderAccent,
    onTertiary = Color.White,
    tertiaryContainer = LavenderMist,
    onTertiaryContainer = CocoaText,
    background = CreamBlossom,
    onBackground = CocoaText,
    surface = WarmVanilla,
    onSurface = CocoaText,
    surfaceVariant = StrawberryMilk,
    onSurfaceVariant = CocoaMuted,
    outline = SoftOutline,
    error = BerryRed,
    onError = Color.White
)

private val MochiDarkColorScheme = darkColorScheme(
    primary = RoseGlow,
    onPrimary = PlumNight,
    primaryContainer = Color(0xFF6B324B),
    onPrimaryContainer = CreamText,
    secondary = MintCream,
    onSecondary = PlumNight,
    secondaryContainer = Color(0xFF284B3E),
    onSecondaryContainer = CreamText,
    tertiary = LavenderMist,
    onTertiary = PlumNight,
    tertiaryContainer = Color(0xFF3E3160),
    onTertiaryContainer = CreamText,
    background = PlumNight,
    onBackground = CreamText,
    surface = PlumSurface,
    onSurface = CreamText,
    surfaceVariant = PlumCard,
    onSurfaceVariant = Color(0xFFD8BDC5),
    outline = Color(0xFF6A4A56),
    error = Color(0xFFFF8A9E),
    onError = PlumNight
)

val MochiShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MochiStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MochiDarkColorScheme else MochiLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MochiTypography,
        shapes = MochiShapes,
        content = content
    )
}
