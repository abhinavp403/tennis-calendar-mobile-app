package dev.abhinav.tenniscalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.model.Tournament

/**
 * Whether the theme actually on screen is dark. Read from the color scheme rather than
 * isSystemInDarkTheme(), so the app's own Light/Dark setting wins over the system one.
 */
@Composable
@ReadOnlyComposable
fun isAppInDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** The tier accent ([TennisTokens.tierColor]) for the theme on screen. */
@Composable
@ReadOnlyComposable
fun tierAccent(level: Int): Color = TennisTokens.tierColor(level, isAppInDarkTheme())

/** The surface accent ([TennisTokens.surfaceColor]) for the theme on screen. */
@Composable
@ReadOnlyComposable
fun surfaceAccent(surface: Surface): Color = TennisTokens.surfaceColor(surface, isAppInDarkTheme())

/** The tour accent for text and icons ([TennisTokens.tourTextAccent]) for the theme on screen. */
@Composable
@ReadOnlyComposable
fun tourTextAccent(tour: Tour): Color = TennisTokens.tourTextAccent(tour, isAppInDarkTheme())

/** Colors of a tier-tinted chip or badge. */
data class TierChipColors(val fill: Color, val border: Color, val text: Color)

/**
 * Chip colors for a tier: its accent as text over a [fillAlpha] tint, with a [borderAlpha] border
 * (none by default). Exhibitions instead use the web app's own scheme: deep red fill, red border.
 */
@Composable
@ReadOnlyComposable
fun tierChipColors(level: Int, fillAlpha: Float, borderAlpha: Float = 0f): TierChipColors {
    val accent = tierAccent(level)
    return when {
        level != Tournament.EXHIBITION_LEVEL ->
            TierChipColors(accent.copy(alpha = fillAlpha), accent.copy(alpha = borderAlpha), accent)
        isAppInDarkTheme() -> TierChipColors(Color(0xFF450D1A), accent, Color(0xFFF6CFD3))
        else -> TierChipColors(Color(0xFFFDE7EA), accent, Color(0xFF9F1239))
    }
}
