package dev.abhinav.tenniscalendar.domain

import dev.abhinav.tenniscalendar.model.PlayerProfile
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Turns a [PlayerProfile] from profiles.json into the labelled facts the profile shows. Pure, so
 * the formatting rules (age from the date of birth, cm → feet/inches, …) are unit-tested.
 */
object PlayerDetails {

    data class Fact(val label: String, val value: String)

    /**
     * [highlights] are one-line pills under the name ("Career high No. 1 (Jun 2024)", the playing
     * hand); [facts] fill the details grid, in display order.
     */
    data class Details(val highlights: List<String>, val facts: List<Fact>)

    private val MONTH_YEAR = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)

    /**
     * The facts present in [profile], or null when there's nothing to show (no entry, a `missing`
     * entry, or no usable fields). [today] is the device's local date.
     */
    fun of(profile: PlayerProfile?, today: LocalDate): Details? {
        if (profile == null || profile.missing) return null
        val highlights = listOfNotNull(
            profile.careerHigh?.let { "Career high ${careerHigh(it, profile.careerHighDate)}" },
            plays(profile.plays, profile.backhand),
        )
        val facts = listOfNotNull(
            age(profile.dob, today)?.let { Fact("Age", "$it") },
            profile.heightCm?.takeIf { it > 0 }?.let { Fact("Height", height(it)) },
            profile.turnedPro?.let { Fact("Turned pro", "$it") },
            profile.careerTitles?.let { Fact("Career titles", "$it") }, // 0 is shown, not hidden
            profile.birthplace?.takeIf { it.isNotBlank() }?.let { Fact("Born in", it) },
            profile.coach?.takeIf { it.isNotBlank() }?.let { Fact("Coach", it) },
        )
        return if (highlights.isEmpty() && facts.isEmpty()) null else Details(highlights, facts)
    }

    /** Whole years from [dob] to [today]; one less if this year's birthday is still to come. */
    fun age(dob: String?, today: LocalDate): Int? {
        val born = dob?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
        if (born.isAfter(today)) return null
        return Period.between(born, today).years
    }

    /** e.g. 191 → "191 cm (6′3″)", using the prime characters. */
    fun height(cm: Int): String {
        val totalInches = (cm / 2.54).roundToInt()
        return "$cm cm (${totalInches / 12}′${totalInches % 12}″)"
    }

    /** "No. 1 (Jun 2024)", or just "No. 1" without a usable date. */
    fun careerHigh(rank: Int, date: String?): String {
        val month = date?.let { runCatching { LocalDate.parse(it).format(MONTH_YEAR) }.getOrNull() }
        return if (month != null) "No. $rank ($month)" else "No. $rank"
    }

    /** "Right-handed, two-handed backhand"; the backhand part only when known. */
    fun plays(hand: String?, backhand: String?): String? {
        val handed = when (hand?.lowercase()) {
            "right" -> "Right-handed"
            "left" -> "Left-handed"
            else -> null
        } ?: return null
        return if (backhand.isNullOrBlank()) handed else "$handed, $backhand backhand"
    }
}
