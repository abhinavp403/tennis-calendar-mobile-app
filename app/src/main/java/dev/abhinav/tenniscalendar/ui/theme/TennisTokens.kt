package dev.abhinav.tenniscalendar.ui.theme

import androidx.compose.ui.graphics.Color
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.model.Tournament

/**
 * Tier / tour design tokens ported from the web `TournamentLogo.LEVEL_STYLES` and `App.jsx`.
 * The 1500 tier is tour-aware ("ATP Finals" / "WTA Finals").
 */
object TennisTokens {

    // Tier accent colors, tuned per theme: the light-theme variants are darker so they stay legible
    // on white chip backgrounds (the dark-theme tones washed out there).
    private val GrandSlamDark = Color(0xFFA78BFA) // 2000 & 1500 — violet
    private val MastersDark = Color(0xFFF59E0B)   // 1000 — amber
    private val FiveDark = Color(0xFF60A5FA)      // 500 — blue
    private val TwoFiftyDark = Color(0xFF9CA3AF)  // 250 — grey
    private val GrandSlamLight = Color(0xFF7C3AED)
    private val MastersLight = Color(0xFFB45309)
    private val FiveLight = Color(0xFF2563EB)
    private val TwoFiftyLight = Color(0xFF4B5563)
    private val TeamDark = Color(0xFF2DD4BF)      // team events — teal
    private val TeamLight = Color(0xFF0F766E)
    private val ExhibitionDark = Color(0xFFE14F62) // exhibitions — red, as on the web
    private val ExhibitionLight = Color(0xFFBE123C)

    // Tour accents.
    val AtpAccent = Color(0xFF0066CC)
    val WtaAccent = Color(0xFFBE398D)

    fun tierColor(level: Int, dark: Boolean = true): Color = when (level) {
        2000, 1500 -> if (dark) GrandSlamDark else GrandSlamLight
        1000 -> if (dark) MastersDark else MastersLight
        500 -> if (dark) FiveDark else FiveLight
        Tournament.TEAM_LEVEL -> if (dark) TeamDark else TeamLight
        Tournament.EXHIBITION_LEVEL -> if (dark) ExhibitionDark else ExhibitionLight
        else -> if (dark) TwoFiftyDark else TwoFiftyLight
    }

    fun tourAccent(tour: Tour): Color = if (tour == Tour.ATP) AtpAccent else WtaAccent

    /** [tourAccent] for text and icons: lifted on dark backgrounds, where the solid tones are too dim. */
    fun tourTextAccent(tour: Tour, dark: Boolean): Color = when {
        !dark -> if (tour == Tour.ATP) AtpAccent else Color(0xFFAD2A7C)
        tour == Tour.ATP -> Color(0xFF6CB8FF)
        else -> Color(0xFFFF8AD0)
    }

    /** Tennis-ball yellow, the app's highlight color. */
    val BallYellow = Color(0xFFD4F53C)

    /** Two-stop gradient for hero cards; white and [BallYellow] both read on it. */
    fun tourGradient(tour: Tour): List<Color> =
        if (tour == Tour.ATP) listOf(Color(0xFF0066CC), Color(0xFF4B2FC4))
        else listOf(Color(0xFFBE2F86), Color(0xFF6A28B8))

    fun backdropTop(tour: Tour, dark: Boolean): Color = when {
        dark -> if (tour == Tour.ATP) Color(0xFF0C4596) else Color(0xFF7A1C66)
        else -> if (tour == Tour.ATP) Color(0xFFA9D2FF) else Color(0xFFFBBFE2)
    }

    fun backdropGlow(tour: Tour, dark: Boolean): Color = when {
        dark -> if (tour == Tour.ATP) Color(0x664B2FC4) else Color(0x666A28B8)
        else -> if (tour == Tour.ATP) Color(0x55B9A8FF) else Color(0x55D3A8FF)
    }

    // Surface accent colors: clay red, grass green, hard light blue, indoor dark blue. Tuned per
    // theme like the tier colors: the dark-theme Indoor blue is lifted so it reads on dark
    // backgrounds, and the light-theme tones are deeper so they read on white.
    fun surfaceColor(surface: Surface, dark: Boolean = true): Color = when (surface) {
        Surface.CLAY -> if (dark) Color(0xFFEF4444) else Color(0xFFDC2626)
        Surface.GRASS -> if (dark) Color(0xFF22C55E) else Color(0xFF16A34A)
        Surface.HARD -> if (dark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        Surface.INDOOR_HARD -> if (dark) Color(0xFF6B8BF0) else Color(0xFF1E40AF)
    }

    /** Human label for a tier, tour-aware for the 1500 Finals. */
    fun levelLabel(level: Int, tour: Tour): String = when (level) {
        2000 -> "Grand Slam"
        1500 -> if (tour == Tour.ATP) "ATP Finals" else "WTA Finals"
        1000 -> if (tour == Tour.ATP) "Masters 1000" else "WTA 1000"
        500 -> "${tour.label} 500"
        250 -> "${tour.label} 250"
        Tournament.TEAM_LEVEL -> "Team event"
        Tournament.EXHIBITION_LEVEL -> "Exhibition"
        else -> "$level"
    }

    /**
     * 2–3 letter fallback abbreviation for a tournament with no logo asset, mirroring the web
     * fallback badge: initials of the significant words, or the first three letters of a single word.
     */
    fun abbreviation(name: String): String {
        val words = name.split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(3).uppercase()
            else -> words.take(3).joinToString("") { it.first().uppercase() }
        }
    }
}
