package com.abri.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Abri est volontairement mono-thème (sombre uniquement) — pas de mode clair,
// cohérent avec le reste des projets et avec la maquette validée.
private val AbriColorScheme = darkColorScheme(
    background = Bg,
    surface = Surface,
    primary = Gold,
    onPrimary = Color(0xFF1A140A),
    secondary = Teal,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = Danger,
)

@Composable
fun AbriTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Bg.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = AbriColorScheme,
        typography = AbriTypography,
        content = content
    )
}
