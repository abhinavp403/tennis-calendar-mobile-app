package dev.abhinav.tenniscalendar

import dev.abhinav.tenniscalendar.domain.PlayerDetails
import dev.abhinav.tenniscalendar.model.PlayerProfile
import dev.abhinav.tenniscalendar.model.ProfilesResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PlayerDetailsTest {

    private val today = LocalDate.of(2026, 12, 15)

    private val sinner = PlayerProfile(
        full = "Jannik Sinner",
        dob = "2001-08-16",
        heightCm = 191,
        plays = "right",
        backhand = "two-handed",
        turnedPro = 2018,
        careerHigh = 1,
        careerHighDate = "2024-06-10",
        careerTitles = 30,
        birthplace = "Innichen, Italy",
        coach = "Simone Vagnozzi & Magnus Norman",
    )

    @Test
    fun `highlights and facts in display order`() {
        val details = PlayerDetails.of(sinner, today)!!
        assertEquals(PlayerDetails.CareerHigh(1, "Jun 2024"), details.careerHigh)
        assertEquals(PlayerDetails.Plays("Right-handed", "Two-handed backhand"), details.plays)
        assertEquals(
            listOf(
                "Age" to "25",
                "Height" to "191 cm (6′3″)",
                "Turned pro" to "2018",
                "Career titles" to "30",
                "Born in" to "Innichen, Italy",
                "Coach" to "Simone Vagnozzi & Magnus Norman",
            ),
            details.facts.map { it.label to it.value },
        )
    }

    @Test
    fun `age is one less before this year's birthday`() {
        assertEquals(24, PlayerDetails.age("2001-08-16", LocalDate.of(2026, 8, 15)))
        assertEquals(25, PlayerDetails.age("2001-08-16", LocalDate.of(2026, 8, 16)))
        assertNull(PlayerDetails.age("not a date", today))
    }

    @Test
    fun `height converts to feet and inches with primes`() {
        assertEquals("176 cm (5′9″)", PlayerDetails.height(176))
        assertEquals("193 cm (6′4″)", PlayerDetails.height(193))
    }

    @Test
    fun `career high without a date, plays without a backhand`() {
        assertEquals(PlayerDetails.CareerHigh(4, null), PlayerDetails.careerHigh(4, null))
        assertNull(PlayerDetails.careerHigh(null, "2024-06-10"))
        assertEquals(PlayerDetails.Plays("Left-handed", null), PlayerDetails.plays("left", null))
        assertNull(PlayerDetails.plays(null, "two-handed"))
    }

    @Test
    fun `absent fields leave no row, and zero career titles is still shown`() {
        val details = PlayerDetails.of(PlayerProfile(dob = "2010-02-02", careerTitles = 0), today)!!
        assertEquals(listOf("Age", "Career titles"), details.facts.map { it.label })
        assertEquals("0", details.facts.last().value)
        assertNull(details.careerHigh)
        assertNull(details.plays)
    }

    @Test
    fun `missing or empty profiles show nothing`() {
        assertNull(PlayerDetails.of(null, today))
        assertNull(PlayerDetails.of(PlayerProfile(missing = true), today))
        assertNull(PlayerDetails.of(PlayerProfile(full = "Only A Name"), today))
    }

    @Test
    fun `profiles json parses leniently, keeping accents and missing entries`() {
        val json = Json { ignoreUnknownKeys = true; isLenient = true; coerceInputValues = true }
        val raw = """
            {
              "atp": {"J. Sinner": {"full": "Jannik Sinner", "wikidata": "Q54812588", "heightCm": 191,
                                    "checkedAt": "2026-12-14T15:49:22.485Z", "someNewField": [1, 2]}},
              "wta": {"I. Świątek": {"full": "Iga Świątek", "careerHigh": 1},
                      "X. Unknown": {"missing": true, "checkedAt": "2026-12-14T15:49:22.485Z"}}
            }
        """.trimIndent()
        val profiles = json.decodeFromString(ProfilesResponse.serializer(), raw)
        assertEquals(191, profiles.atp["J. Sinner"]?.heightCm)
        assertEquals("Iga Świątek", profiles.wta["I. Świątek"]?.full)
        assertEquals(true, profiles.wta["X. Unknown"]?.missing)
    }
}
