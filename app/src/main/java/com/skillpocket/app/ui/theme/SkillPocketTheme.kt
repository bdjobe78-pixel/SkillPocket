package com.skillpocket.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.skillpocket.app.core.model.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF3157D5),
    onPrimary = Color.White,
    secondary = Color(0xFF526581),
    background = Color(0xFFF7F8FC),
    surface = Color.White,
    onBackground = Color(0xFF172033),
    onSurface = Color(0xFF172033)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9AAEFF),
    onPrimary = Color(0xFF10245F),
    secondary = Color(0xFFB5C5E0),
    background = Color(0xFF101522),
    surface = Color(0xFF192234),
    onBackground = Color(0xFFE8ECF5),
    onSurface = Color(0xFFE8ECF5)
)

@Composable
fun SkillPocketTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
