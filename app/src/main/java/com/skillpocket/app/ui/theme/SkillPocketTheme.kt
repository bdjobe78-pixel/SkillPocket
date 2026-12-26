package com.skillpocket.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.skillpocket.app.core.model.AppThemeMode

private val Colors = darkColorScheme(
    primary = Color(0xFFFFB84D),
    onPrimary = Color(0xFF1B0F3B),
    secondary = Color(0xFF7DF9D0),
    secondaryContainer = Color(0xFFFF5F7E),
    onSecondaryContainer = Color.White,
    // Transparent so the gradient behind every screen shows through
    background = Color.Transparent,
    onBackground = Color(0xFFF4F6FF),
    surface = Color(0xFF1B2A6B),
    onSurface = Color(0xFFF4F6FF),
    onSurfaceVariant = Color(0xFFC5CEF5),
    surfaceContainerHigh = Color(0xFF22347F),
    surfaceContainerHighest = Color(0xFF263A8C),
    outline = Color(0xFF7F92E8)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun SkillPocketTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = Colors, shapes = AppShapes) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF26378F), Color(0xFF121A4D), Color(0xFF070A22))
                    )
                )
        ) {
            content()
        }
    }
}
