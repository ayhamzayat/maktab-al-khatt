package com.maktab.alkhatt.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1B5E20),
    primaryContainer = Color(0xFFA5D6A7),
    secondary = Color(0xFF0D47A1),
    secondaryContainer = Color(0xFFBBDEFB),
    tertiary = Color(0xFFE65100),
    tertiaryContainer = Color(0xFFFFCC80),
    error = Color(0xFFC62828),
    errorContainer = Color(0xFFFFCDD2),
    surface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFFF5F5F5),
    background = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onPrimaryContainer = Color(0xFF1B5E20),
    onSecondary = Color.White,
    onSecondaryContainer = Color(0xFF0D47A1),
    onTertiary = Color.White,
    onTertiaryContainer = Color(0xFFE65100),
    onError = Color.White,
    onErrorContainer = Color(0xFFC62828),
    onSurface = Color(0xFF1C1B1F),
    onSurfaceVariant = Color(0xFF49454F),
    onBackground = Color(0xFF1C1B1F),
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),
    inverseSurface = Color(0xFF313033),
    inverseOnSurface = Color(0xFFF4EFF4),
    inversePrimary = Color(0xFF81C784)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    primaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF90CAF9),
    secondaryContainer = Color(0xFF0D47A1),
    tertiary = Color(0xFFFFB74D),
    tertiaryContainer = Color(0xFFE65100),
    error = Color(0xFFEF9A9A),
    errorContainer = Color(0xFFC62828),
    surface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFF49454F),
    background = Color(0xFF1C1B1F),
    onPrimary = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF0D47A1),
    onSecondaryContainer = Color(0xFFBBDEFB),
    onTertiary = Color(0xFFE65100),
    onTertiaryContainer = Color(0xFFFFCC80),
    onError = Color(0xFFC62828),
    onErrorContainer = Color(0xFFFFCDD2),
    onSurface = Color(0xFFF4EFF4),
    onSurfaceVariant = Color(0xFFCAC4D0),
    onBackground = Color(0xFFF4EFF4),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    inverseSurface = Color(0xFFF4EFF4),
    inverseOnSurface = Color(0xFF313033),
    inversePrimary = Color(0xFF1B5E20)
)

@Composable
fun MaktabTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private val Typography = androidx.compose.material3.Typography()

/** Access to the app theme values, mirroring MaterialTheme. */
object MaktabTheme {
    val colorScheme: ColorScheme
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    val typography: androidx.compose.material3.Typography
        @Composable @ReadOnlyComposable get() = MaterialTheme.typography
    val shapes: androidx.compose.material3.Shapes
        @Composable @ReadOnlyComposable get() = MaterialTheme.shapes
}

/** Extra semantic colours used across the app. */
val ColorScheme.warning: Color get() = Color(0xFFF57C00)
val ColorScheme.onWarning: Color get() = Color.White
val ColorScheme.success: Color get() = Color(0xFF2E7D32)
val ColorScheme.onSuccess: Color get() = Color.White
val ColorScheme.info: Color get() = Color(0xFF1565C0)
val ColorScheme.onInfo: Color get() = Color.White