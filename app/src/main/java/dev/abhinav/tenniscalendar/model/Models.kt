package dev.abhinav.tenniscalendar.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/** The two tours. String value matches the JSON top-level keys and the ranking maps. */
enum class Tour(val key: String, val label: String) {
    ATP("atp", "ATP"),
    WTA("wta", "WTA");

    val other: Tour get() = if (this == ATP) WTA else ATP
}

/** Court surfaces present in the data. [raw] matches the JSON string exactly. */
enum class Surface(val raw: String, val label: String) {
    HARD("Hard", "Hard"),
    INDOOR_HARD("Indoor Hard", "Indoor"),
    CLAY("Clay", "Clay"),
    GRASS("Grass", "Grass");

    companion object {
        fun fromRaw(raw: String): Surface? = entries.firstOrNull { it.raw == raw }
    }
}

/**
 * One event. [level] is the tier's points (2000, 1500, 1000, 500, 250), [EXHIBITION_LEVEL] for an
 * exhibition (Six Kings Slam), or [TEAM_LEVEL] for a nations' team event (Davis Cup / Billie Jean
 * King Cup), whose finalists are countries: [winner] and [runnerUp] are country names and
 * [winnerCode] / [runnerUpCode] their IOC codes.
 */
@Serializable
data class Tournament(
    val id: String,
    val name: String,
    @Serializable(with = LevelSerializer::class) val level: Int,
    val start: String,
    val end: String,
    val location: String,
    val surface: String,
    val logo: String = "",
    val winner: String? = null,
    @SerialName("runner_up") val runnerUp: String? = null,
    val score: String? = null,
    @SerialName("winner_full") val winnerFull: String? = null,
    @SerialName("runner_up_full") val runnerUpFull: String? = null,
    @SerialName("winner_code") val winnerCode: String? = null,
    @SerialName("runner_up_code") val runnerUpCode: String? = null,
) {
    /** A tournament counts as completed once both finalists are recorded. */
    val isCompleted: Boolean get() = !winner.isNullOrBlank() && !runnerUp.isNullOrBlank()

    /** A nations' team event: its finalists are countries, not players. */
    val isTeamEvent: Boolean get() = level == TEAM_LEVEL

    /** An exhibition: played by tour players, but not an official title and worth no points. */
    val isExhibition: Boolean get() = level == EXHIBITION_LEVEL

    val surfaceEnum: Surface? get() = Surface.fromRaw(surface)

    /** The season (year) the event belongs to, taken from its end date; null if unparseable. */
    val season: Int? get() = runCatching { java.time.LocalDate.parse(end).year }.getOrNull()

    companion object {
        /** [level] of a team event (`"level": "team"` in the feed); sorts below every tier. */
        const val TEAM_LEVEL = 0

        /** [level] of an exhibition (`"level": "exhibition"` in the feed); sorts last. */
        const val EXHIBITION_LEVEL = -1
    }
}

/**
 * Reads `level` as a number, or the strings `"team"` and `"exhibition"` as [Tournament.TEAM_LEVEL]
 * and [Tournament.EXHIBITION_LEVEL]. Any other value (e.g. a tier added to the feed later) also
 * reads as a team-level 0 rather than failing the whole tournaments.json parse. Writes both back
 * as strings, matching the feed.
 */
internal object LevelSerializer : KSerializer<Int> {
    override val descriptor = PrimitiveSerialDescriptor("TournamentLevel", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Int {
        if (decoder !is JsonDecoder) return decoder.decodeInt()
        val value = decoder.decodeJsonElement().jsonPrimitive
        val text = value.content.trim()
        return value.intOrNull ?: text.toIntOrNull()
            ?: if (text.equals("exhibition", ignoreCase = true)) Tournament.EXHIBITION_LEVEL else Tournament.TEAM_LEVEL
    }

    override fun serialize(encoder: Encoder, value: Int) {
        when {
            encoder !is JsonEncoder -> encoder.encodeInt(value)
            value == Tournament.TEAM_LEVEL -> encoder.encodeJsonElement(JsonPrimitive("team"))
            value == Tournament.EXHIBITION_LEVEL -> encoder.encodeJsonElement(JsonPrimitive("exhibition"))
            else -> encoder.encodeJsonElement(JsonPrimitive(value))
        }
    }
}

@Serializable
data class TournamentsResponse(
    val atp: List<Tournament> = emptyList(),
    val wta: List<Tournament> = emptyList(),
) {
    fun forTour(tour: Tour): List<Tournament> = if (tour == Tour.ATP) atp else wta

    /** Both tours combined. */
    fun all(): List<Tournament> = atp + wta
}

@Serializable
data class RankingPlayer(
    val rank: Int,
    val name: String,
    val country: String,
    val points: Int,
    val movement: String? = null,
)

/**
 * rankings.json is `{ atp: { key -> Player[] }, wta: { key -> Player[] } }` where keys are a mix of
 * legacy `YYYY-MM` (monthly) and bi-weekly `YYYY-MM-DD` snapshots.
 */
@Serializable
data class RankingsResponse(
    val atp: Map<String, List<RankingPlayer>> = emptyMap(),
    val wta: Map<String, List<RankingPlayer>> = emptyMap(),
) {
    fun forTour(tour: Tour): Map<String, List<RankingPlayer>> = if (tour == Tour.ATP) atp else wta
}

/**
 * Player nationality, sourced from the Gist so it can be edited without code changes:
 * `{ atp: { "C. Alcaraz": "ESP", … }, wta: { … } }`, keyed by abbreviated name → IOC code.
 */
@Serializable
data class PlayersResponse(
    val atp: Map<String, String> = emptyMap(),
    val wta: Map<String, String> = emptyMap(),
) {
    fun forTour(tour: Tour): Map<String, String> = if (tour == Tour.ATP) atp else wta
}

/** One event's contribution to a player's race points. [group] is "slam" | "masters" | "other". */
@Serializable
data class RaceResult(
    val event: String = "",
    val round: String = "",
    val points: Int = 0,
    val group: String = "other",
)

/** A player in the Race to the Finals standings. Optional fields may be absent in the feed. */
@Serializable
data class RacePlayer(
    val rank: Int = 0,
    val name: String = "",
    val full: String = "",
    val country: String = "",
    val points: Int = 0,
    val tournaments: Int? = null,
    val titles: Int? = null,
    val qualified: Boolean = false,
    val results: List<RaceResult>? = null,
)

/** One tour's race snapshot: the top players (already sorted by rank) and when it was captured. */
@Serializable
data class RaceTour(
    val asOf: String? = null,
    val players: List<RacePlayer> = emptyList(),
    val season: Int? = null,
) {
    /**
     * The season these standings belong to: the feed's own [season], else the year of [asOf], else
     * [today]'s. Last year's standings stay in the feed after New Year, so today comes last.
     */
    fun seasonYear(today: java.time.LocalDate = java.time.LocalDate.now()): Int =
        season
            ?: asOf?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }?.toInt()
            ?: today.year
}

/**
 * race.json — the current-season "Race to the Finals" standings. Entirely optional: a missing file
 * or a parse failure leaves this null and the Race screen shows an empty state.
 */
@Serializable
data class RaceResponse(
    val atp: RaceTour? = null,
    val wta: RaceTour? = null,
) {
    fun forTour(tour: Tour): RaceTour? = if (tour == Tour.ATP) atp else wta
}

/**
 * One player's basic facts from profiles.json, built weekly from Wikipedia/Wikidata by a GitHub
 * Action (the app never scrapes). Every field is optional; [missing] marks a player the script
 * couldn't find, which is treated exactly like no entry.
 */
@Serializable
data class PlayerProfile(
    val full: String? = null,
    /** Date of birth, `YYYY-MM-DD`. Age is computed at display time. */
    val dob: String? = null,
    val heightCm: Int? = null,
    /** "right" | "left". */
    val plays: String? = null,
    /** "one-handed" | "two-handed". */
    val backhand: String? = null,
    val turnedPro: Int? = null,
    val careerHigh: Int? = null,
    /** `YYYY-MM-DD`. */
    val careerHighDate: String? = null,
    /** Main-tour singles titles; 0 is a real value. */
    val careerTitles: Int? = null,
    val birthplace: String? = null,
    val coach: String? = null,
    val missing: Boolean = false,
)

/**
 * profiles.json — `{ atp: { "J. Sinner": PlayerProfile, … }, wta: { … } }`, keyed by the same
 * abbreviated name as the other feeds. Optional: unavailable means no details are shown.
 */
@Serializable
data class ProfilesResponse(
    val atp: Map<String, PlayerProfile> = emptyMap(),
    val wta: Map<String, PlayerProfile> = emptyMap(),
) {
    fun forTour(tour: Tour): Map<String, PlayerProfile> = if (tour == Tour.ATP) atp else wta
}

/** The payloads bundled so the repository can hand the UI a single consistent snapshot. */
data class TennisData(
    val tournaments: TournamentsResponse,
    val rankings: RankingsResponse,
    val players: PlayersResponse = PlayersResponse(),
    val race: RaceResponse? = null,
    val profiles: ProfilesResponse = ProfilesResponse(),
)
