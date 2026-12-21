package ru.zv.flowercare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF5A6B4F),
    onPrimary = Color(0xFFF7F4EC),
    primaryContainer = Color(0xFFD6DEC8),
    onPrimaryContainer = Color(0xFF2C3A24),
    secondary = Color(0xFF7D8B6E),
    onSecondary = Color(0xFFF7F4EC),
    secondaryContainer = Color(0xFFE1E7D6),
    onSecondaryContainer = Color(0xFF313E29),
    tertiary = Color(0xFF8B7A63),
    onTertiary = Color(0xFFF7F4EC),
    background = Color(0xFFEAE6DA),
    onBackground = Color(0xFF2E3329),
    surface = Color(0xFFF8F6EF),
    onSurface = Color(0xFF2E3329),
    surfaceVariant = Color(0xFFE7E3D7),
    onSurfaceVariant = Color(0xFF4A5140),
    outline = Color(0xFF8A907C),
)

@Composable
fun ЗаботаОЦветахTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}