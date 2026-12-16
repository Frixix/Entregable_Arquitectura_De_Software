
package com.reservacanchas.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = VerdeSecundario,
    secondary = VerdePrincipal,
    tertiary = VerdeAccion,
    background = TextoPrincipal,
    surface = TextoPrincipal
)

private val LightColorScheme = lightColorScheme(
    primary = VerdePrincipal,
    secondary = VerdeSecundario,
    tertiary = VerdeAccion,
    background = FondoGeneral,
    surface = Blanco,
    onPrimary = Blanco,
    onSecondary = TextoPrincipal,
    onTertiary = Blanco,
    onBackground = TextoPrincipal,
    onSurface = TextoPrincipal
)

@Composable
fun ReservaCanchasTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
