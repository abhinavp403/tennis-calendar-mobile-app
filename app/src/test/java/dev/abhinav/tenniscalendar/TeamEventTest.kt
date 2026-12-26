package dev.abhinav.tenniscalendar

import dev.abhinav.tenniscalendar.domain.PlayerStats
import dev.abhinav.tenniscalendar.model.Tournament
import dev.abhinav.tenniscalendar.model.TournamentsResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class TeamEventTest {

    // Same settings as the app's Json (AppModule).
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    // Shaped like the live Gist: a team event has "level": "team", country codes and no logo.
    private val feed = """
        {
          "atp": [
            {"id": "atp-bologna", "name": "Bologna Open", "level": 250, "start": "2026-11-16",
             "end": "2026-11-22", "location": "Bologna, Italy", "surface": "Indoor Hard",
             "logo": "bologna.png", "winner": "J. Sinner", "runner_up": "C. Alcaraz", "score": "6-4 6-4"},
            {"id": "atp-davis-cup-2026", "name": "Davis Cup Finals", "level": "team",
             "start": "2026-11-24", "end": "2026-11-29", "location": "Bologna, Italy",
             "surface": "Indoor Hard", "winner": "Italy", "runner_up": "Spain", "score": "2–1",
             "winner_code": "ITA", "runner_up_code": "ESP"}
          ],
          "wta": []
        }
    """.trimIndent()

    @Test
    fun `a team event parses alongside normal tournaments`() {
        val atp = json.decodeFromString(TournamentsResponse.serializer(), feed).atp
        assertEquals(2, atp.size)
        assertEquals(250, atp[0].level)
        assertFalse(atp[0].isTeamEvent)

        val davis = atp[1]
        assertTrue(davis.isTeamEvent)
        assertEquals("", davis.logo)
        assertEquals("ITA", davis.winnerCode)
        assertEquals("ESP", davis.runnerUpCode)
        assertTrue(davis.isCompleted)
    }

    @Test
    fun `the cache round trip keeps team events`() {
        val parsed = json.decodeFromString(TournamentsResponse.serializer(), feed)
        val encoded = json.encodeToString(TournamentsResponse.serializer(), parsed)
        assertTrue(encoded.contains("\"level\":\"team\""))
        assertEquals(parsed, json.decodeFromString(TournamentsResponse.serializer(), encoded))
    }

    @Test
    fun `an unknown level string reads as a team-level event instead of failing the feed`() {
        val odd = feed.replace("\"level\": 250", "\"level\": \"mystery\"")
        val atp = json.decodeFromString(TournamentsResponse.serializer(), odd).atp
        assertEquals(Tournament.TEAM_LEVEL, atp[0].level)
    }

    @Test
    fun `an exhibition has its own level, survives the cache and stays out of the leaderboard`() {
        val odd = feed.replace("\"level\": 250", "\"level\": \"exhibition\"")
        val parsed = json.decodeFromString(TournamentsResponse.serializer(), odd)
        assertTrue(parsed.atp[0].isExhibition)
        assertFalse(parsed.atp[0].isTeamEvent)

        val encoded = json.encodeToString(TournamentsResponse.serializer(), parsed)
        assertTrue(encoded.contains("\"level\":\"exhibition\""))
        assertEquals(parsed, json.decodeFromString(TournamentsResponse.serializer(), encoded))

        assertTrue(PlayerStats.leaderboard(parsed.atp, YearMonth.of(2026, 11)).isEmpty())
    }

    @Test
    fun `countries from team events stay out of the player leaderboard`() {
        val atp = json.decodeFromString(TournamentsResponse.serializer(), feed).atp
        val board = PlayerStats.leaderboard(atp, YearMonth.of(2026, 11))
        assertEquals(setOf("J. Sinner", "C. Alcaraz"), board.map { it.name }.toSet())
    }
}
