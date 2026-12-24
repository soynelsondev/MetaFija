package com.metafija.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MetaFijaDarkColorScheme = darkColorScheme(
    primary = AccentEmerald,
    onPrimary = AccentEmeraldDarkText,
    secondary = AccentSky,
    onSecondary = AccentEmeraldDarkText,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceInnerDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark,
    error = PriorityHigh,
    onError = TextPrimaryDark
)

@Composable
fun MetaFijaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MetaFijaDarkColorScheme,
        typography = Typography(),
        content = content
    )
}
