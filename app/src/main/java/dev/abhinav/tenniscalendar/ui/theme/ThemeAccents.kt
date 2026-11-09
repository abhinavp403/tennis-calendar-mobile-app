package dev.abhinav.tenniscalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.abhinav.tenniscalendar.model.Surface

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
