package dev.abhinav.tenniscalendar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark palette.
internal val Background = Color(0xFF0A0F2B)
internal val Surface = Color(0xFF161F42)
internal val SurfaceVariant = Color(0xFF26315C)
internal val OnSurface = Color(0xFFE5E7EB)
internal val OnSurfaceMuted = Color(0xFFABB4D0)
internal val Outline = Color(0xFF465385)
internal val Violet = Color(0xFFA78BFA)

private val TennisDarkScheme = darkColorScheme(
    primary = Violet,
    onPrimary = Color(0xFF1A1030),
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF06122A),
    secondaryContainer = Color(0xFF44369A), // selected filter chips
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFBE398D),
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceMuted,
    outline = Outline,
    outlineVariant = Color(0xFF2E3A68),
    surfaceContainerLow = Color(0xFF141C3D),
    surfaceContainer = Color(0xFF1A2450),
    surfaceContainerHigh = Color(0xFF202B5A),
    surfaceContainerHighest = Color(0xFF273365),
)

private val TennisLightScheme = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color.White,
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDD3FF),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = Color(0xFFBE398D),
    background = Color(0xFFF3F6FF),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8EDFB),
    onSurfaceVariant = Color(0xFF55607A),
    outline = Color(0xFFD1D5DB),
    outlineVariant = Color(0xFFDDE3F3),
    surfaceContainerLow = Color(0xFFFAFBFF),
    surfaceContainer = Color(0xFFF1F4FF),
    surfaceContainerHigh = Color(0xFFE9EEFD),
    surfaceContainerHighest = Color(0xFFE1E8FB),
)

@Composable
fun TennisCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TennisDarkScheme else TennisLightScheme,
        typography = Typography,
        content = content,
    )
}
