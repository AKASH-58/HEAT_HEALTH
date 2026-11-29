package com.heathealth.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HeatHealthLightColorScheme = lightColorScheme(
    primary = DarkTeal,
    onPrimary = SurfaceWhite,
    primaryContainer = PaleAqua,
    onPrimaryContainer = DeepTeal,
    secondary = Turquoise,
    onSecondary = SurfaceWhite,
    secondaryContainer = SoftGreen,
    onSecondaryContainer = DarkTeal,
    background = SoftMint,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = LightMint,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = StatusDanger,
    onError = SurfaceWhite
)

@Composable
fun HeatHealthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HeatHealthLightColorScheme,
        typography = Typography,
        content = content
    )
}
