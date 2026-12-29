package com.reservacanchas.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SircdColorScheme = lightColorScheme(
    primary = VerdeOscuro,
    onPrimary = Blanco,
    primaryContainer = VerdeSuave,
    onPrimaryContainer = VerdeTexto,
    secondary = VerdeLima,
    onSecondary = VerdeSidebar,
    secondaryContainer = GrisCaja,
    onSecondaryContainer = TextoPrincipal,
    tertiary = VerdeSidebar,
    onTertiary = Blanco,
    background = FondoApp,
    onBackground = TextoPrincipal,
    surface = Blanco,
    onSurface = TextoPrincipal,
    surfaceVariant = GrisCaja,
    onSurfaceVariant = TextoSecundario,
    outline = Borde,
    error = Rojo,
    onError = Blanco,
    errorContainer = RojoSuave,
    onErrorContainer = Rojo
)

@Composable
fun ReservaCanchasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SircdColorScheme,
        typography = Typography,
        content = content
    )
}