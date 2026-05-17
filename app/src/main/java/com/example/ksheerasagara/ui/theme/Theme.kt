package com.example.ksheerasagara.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary          = GreenLight,
    onPrimary        = Color(0xFF003909),
    primaryContainer = GreenMid,
    onPrimaryContainer = OnDark,
    secondary        = TealAccent,
    onSecondary      = Color(0xFF002018),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = TealLight,
    tertiary         = ExpenseOrange,
    background       = BackgroundDark,
    onBackground     = OnDark,
    surface          = SurfaceDark,
    onSurface        = OnDark,
    surfaceVariant   = CardDark,
    onSurfaceVariant = OnDarkSecondary,
    outline          = Divider,
    error            = LossRed,
    onError          = Color(0xFF690000),
)

@Composable
fun KsheeraSagaraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = KsheeraTypography,
        content     = content
    )
}