package com.lishangeleta.rickandmorty.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC5ED89), onPrimary = Color(0xFF233614),
    background = Color(0xFF101B20), surface = Color(0xFF101B20),
    surfaceContainer = Color(0xFF1D2B32), surfaceVariant = Color(0xFF2B3B42),
    onBackground = Color(0xFFF0F3EB), onSurface = Color(0xFFF0F3EB),
    onSurfaceVariant = Color(0xFFB9C8CD), secondaryContainer = Color(0xFF344B2B),
)
private val LightColors = lightColorScheme(
    primary = Color(0xFF426B22), onPrimary = Color.White,
    background = Color(0xFFF7F9F2), surface = Color(0xFFF7F9F2),
    surfaceContainer = Color(0xFFECF0E6), surfaceVariant = Color(0xFFDFE6D8),
    onBackground = Color(0xFF18251B), onSurface = Color(0xFF18251B),
    onSurfaceVariant = Color(0xFF52604F), secondaryContainer = Color(0xFFD3E9BC),
)

@Composable
fun RickAndMortyCharacterSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography, content = content)
}
