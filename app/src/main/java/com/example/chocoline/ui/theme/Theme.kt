package com.example.chocoline.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Chocolate,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8D5C4),
    onPrimaryContainer = ChocolateDark,
    secondary = Fresa,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9E4),
    onSecondaryContainer = Color(0xFF6B2A3D),
    tertiary = Durazno,
    onTertiary = ChocolateDark,
    tertiaryContainer = Color(0xFFFFE6B0),
    onTertiaryContainer = ChocolateDark,
    background = FondoCrema,
    onBackground = TextoCalido,
    surface = FondoCrema,
    onSurface = TextoCalido,
    surfaceVariant = SuperficieCrema,
    onSurfaceVariant = TextoSuave,
    error = CostoTerracota,
    onError = Color.White,
    outline = Color(0xFFD9C7B8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE0C3A8),
    onPrimary = ChocolateDark,
    primaryContainer = Chocolate,
    onPrimaryContainer = FondoCrema,
    secondary = Fresa,
    onSecondary = ChocolateDark,
    tertiary = Durazno,
    onTertiary = ChocolateDark,
    background = Color(0xFF241C18),
    onBackground = FondoCrema,
    surface = Color(0xFF2C221C),
    onSurface = FondoCrema,
    surfaceVariant = Color(0xFF3A2E27),
    onSurfaceVariant = Color(0xFFE8D5C4),
    error = AlertaStock,
    onError = Color.White,
)

val ChocoLineShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun ChocoLineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = ChocoLineShapes,
        content = content,
    )
}
