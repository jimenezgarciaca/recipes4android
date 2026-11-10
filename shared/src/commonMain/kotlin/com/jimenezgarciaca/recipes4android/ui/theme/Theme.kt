package com.jimenezgarciaca.recipes4android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Material You: colores dinámicos del sistema (Android 12+) y tipografía del sistema.
 * En versiones anteriores se usa el esquema base de Material 3.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    SystemAppearance(!darkTheme)

    MaterialExpressiveTheme(
        colorScheme = overrideColorScheme(darkTheme, dynamicColor = true)
            ?: if(darkTheme) darkColorScheme() else lightColorScheme(),
        content = { Surface(content = content) }
    )
}

@Composable
internal expect fun SystemAppearance(darkIcons: Boolean)

@Composable
internal expect fun overrideColorScheme(darkTheme: Boolean, dynamicColor: Boolean): ColorScheme?
