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

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = OnTerracottaContainerLight,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = OnSageContainerLight,
    tertiary = SoftOrangeTertiary,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextDarkPrimary,
    surface = CardLight,
    onSurface = TextDarkPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextDarkSecondary,
    outline = OutlineSoftLight,
    outlineVariant = Color(0xFFF0EAE1)
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = Color(0xFF381408),
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = Color(0xFF102814),
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = Color(0xFFF9C784),
    onTertiary = Color(0xFF422B00),
    background = DeepWarmBackground,
    onBackground = TextLightPrimary,
    surface = CardDark,
    onSurface = TextLightPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextLightSecondary,
    outline = OutlineSoftDark,
    outlineVariant = Color(0xFF363140)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GameCheckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
