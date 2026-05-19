package com.wea.dashboard.android.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    background = DashboardColors.Background,
    surface    = DashboardColors.Background,
    onBackground = DashboardColors.OnSurface,
    onSurface    = DashboardColors.OnSurface,
    primary      = Color(0xFF2F6FA6),
)

@Composable
fun DashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography  = DashboardTypography,
        content     = content,
    )
}
