package com.shield.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.material3.*

private val LightColors = lightColorScheme(
    primary = ShieldNavy,
    secondary = ShieldGold,
    background = ShieldBackground,
    surface = ShieldSurface,
    error = ShieldError
)

@Composable
fun ShieldTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LightColors,
            typography = Typography(),
            content = content
        )
    }
}
