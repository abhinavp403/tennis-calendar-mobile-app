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

    /** Best ranking ever; [month] ("Jun 2024") is null without a usable date. */
    data class CareerHigh(val rank: Int, val month: String?)

    /** Playing hand ("Right-handed") and, when known, the backhand ("Two-handed backhand"). */
    data class Plays(val hand: String, val backhand: String?)

    /**
     * [careerHigh] and [plays] are the highlight cards under the name; [facts] fill the details
     * grid, in display order.
     */
    data class Details(val careerHigh: CareerHigh?, val plays: Plays?, val facts: List<Fact>)

    private val MONTH_YEAR = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)

    /**
     * The facts present in [profile], or null when there's nothing to show (no entry, a `missing`
     * entry, or no usable fields). [today] is the device's local date.
     */
    fun of(profile: PlayerProfile?, today: LocalDate): Details? {
        if (profile == null || profile.missing) return null
        val careerHigh = careerHigh(profile.careerHigh, profile.careerHighDate)
        val plays = plays(profile.plays, profile.backhand)
        val facts = listOfNotNull(
            age(profile.dob, today)?.let { Fact("Age", "$it") },
            profile.heightCm?.takeIf { it > 0 }?.let { Fact("Height", height(it)) },
            profile.turnedPro?.let { Fact("Turned pro", "$it") },
            profile.careerTitles?.let { Fact("Career titles", "$it") }, // 0 is shown, not hidden
            profile.birthplace?.takeIf { it.isNotBlank() }?.let { Fact("Born in", it) },
            profile.coach?.takeIf { it.isNotBlank() }?.let { Fact("Coach", it) },
        )
        return if (careerHigh == null && plays == null && facts.isEmpty()) null else Details(careerHigh, plays, facts)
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

    fun careerHigh(rank: Int?, date: String?): CareerHigh? {
        if (rank == null) return null
        return CareerHigh(rank, date?.let { runCatching { LocalDate.parse(it).format(MONTH_YEAR) }.getOrNull() })
    }

    /** Null without a known hand, whatever the backhand. */
    fun plays(hand: String?, backhand: String?): Plays? {
        val handed = when (hand?.lowercase()) {
            "right" -> "Right-handed"
            "left" -> "Left-handed"
            else -> null
        } ?: return null
        return Plays(handed, backhand?.takeIf { it.isNotBlank() }?.let { "$it backhand".replaceFirstChar(Char::uppercase) })
    }
}
