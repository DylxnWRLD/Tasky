package com.example.tasky.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Esquema claro único.
 *
 * La interfaz de Tasky está diseñada sobre superficies claras (#F5F5F5 / blanco) con
 * texto oscuro. Forzar un único esquema claro evita que, con el tema oscuro del
 * sistema, los componentes de Material 3 queden con texto claro sobre las superficies
 * claras de la app (un fallo de contraste 1.4.3).
 */
private val TaskyColorScheme = lightColorScheme(
    primary = TaskyColors.Brand,
    onPrimary = TaskyColors.OnBrand,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = TaskyColors.TextSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EAF6),
    onSecondaryContainer = Color(0xFF1D1B20),
    tertiary = TaskyColors.Warning,
    onTertiary = Color.White,
    background = TaskyColors.Background,
    onBackground = TaskyColors.TextPrimary,
    surface = TaskyColors.Surface,
    onSurface = TaskyColors.TextPrimary,
    surfaceVariant = Color(0xFFE6E0E9),
    onSurfaceVariant = Color(0xFF49454F),
    outline = TaskyColors.Border,
    outlineVariant = Color(0xFF8A868C),
    error = TaskyColors.Error,
    onError = Color.White,
    errorContainer = TaskyColors.ErrorContainer,
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun TaskyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TaskyColorScheme,
        typography = Typography,
        content = content
    )
}
