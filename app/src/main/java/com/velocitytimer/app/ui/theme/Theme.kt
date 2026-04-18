package com.velocitytimer.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary            = CyanGlow,
    onPrimary          = Black,
    secondary          = LedGreen,
    onSecondary        = Black,
    background         = Black,
    onBackground       = TextPrimary,
    surface            = SurfaceColor,
    onSurface          = TextPrimary,
    surfaceVariant     = SurfaceElevated,
    onSurfaceVariant   = TextMuted,
    outline            = CyanBorder,
    error              = LedRed,
    onError            = Black,
    primaryContainer   = CyanDim,
    onPrimaryContainer = CyanGlow,
)

@Composable
fun VelocityTimerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography  = VelocityTypography,
        content     = content
    )
}
