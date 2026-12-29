package dev.abhinav.tenniscalendar

import dev.abhinav.tenniscalendar.model.RacePlayer
import dev.abhinav.tenniscalendar.model.RaceResponse
import dev.abhinav.tenniscalendar.model.RaceTour
import dev.abhinav.tenniscalendar.model.RankingPlayer
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.work.RaceAlertLogic
import dev.abhinav.tenniscalendar.work.RankingAlertLogic
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlertLogicTest {

    private fun top(vararg names: String) =
        names.mapIndexed { i, n -> RankingPlayer(i + 1, n, "X", 10_000 - i * 100) }

    private val base = top("J. Sinner", "C. Alcaraz", "A. Zverev", "T. Fritz", "N. Djokovic",
        "J. Draper", "A. de Minaur", "L. Musetti", "H. Rune", "B. Shelton", "T. Paul")

    // --- Rankings ---

    @Test
    fun `first run records the latest snapshot without notifying`() {
        val outcome = RankingAlertLogic.decide(Tour.ATP, mapOf("2026-07-13" to base), lastSeenKey = null)
        assertEquals("2026-07-13", outcome.latestKey)
        assertNull(outcome.change)
    }

    @Test
    fun `same snapshot notifies nothing`() {
        val outcome = RankingAlertLogic.decide(Tour.ATP, mapOf("2026-07-13" to base), "2026-07-13")
        assertNull(outcome.change)
    }

    @Test
    fun `new number one is reported with the previous one`() {
        val swapped = top("C. Alcaraz", "J. Sinner", "A. Zverev", "T. Fritz", "N. Djokovic",
            "J. Draper", "A. de Minaur", "L. Musetti", "H. Rune", "B. Shelton")
        val change = RankingAlertLogic.decide(
            Tour.ATP, mapOf("2026-07-13" to base, "2026-07-27" to swapped), "2026-07-13",
        ).change!!
        assertEquals("C. Alcaraz", change.newNumberOne?.name)
        assertEquals("J. Sinner", change.previousNumberOne)
        assertEquals(emptyList<RankingPlayer>(), change.enteredTop)
    }

    @Test
    fun `players entering the top 10 are reported in rank order`() {
        // T. Paul (11th) moves up to 9th, H. Rune drops out.
        val next = top("J. Sinner", "C. Alcaraz", "A. Zverev", "T. Fritz", "N. Djokovic",
            "J. Draper", "A. de Minaur", "L. Musetti", "T. Paul", "B. Shelton", "H. Rune")
        val change = RankingAlertLogic.decide(
            Tour.ATP, mapOf("2026-07-13" to base, "2026-07-27" to next), "2026-07-13",
        ).change!!
        assertNull(change.newNumberOne)
        assertEquals(listOf("T. Paul" to 9), change.enteredTop.map { it.name to it.rank })
    }

    @Test
    fun `reshuffle inside the top 10 is not notable`() {
        val reshuffled = top("J. Sinner", "A. Zverev", "C. Alcaraz", "T. Fritz", "N. Djokovic",
            "J. Draper", "A. de Minaur", "L. Musetti", "H. Rune", "B. Shelton")
        val outcome = RankingAlertLogic.decide(
            Tour.ATP, mapOf("2026-07-13" to base, "2026-07-27" to reshuffled), "2026-07-13",
        )
        assertEquals("2026-07-27", outcome.latestKey)
        assertNull(outcome.change)
    }

    @Test
    fun `compares against the last seen snapshot when several arrived at once`() {
        val mid = top("C. Alcaraz", "J. Sinner") // #1 changed and changed back in between
        val outcome = RankingAlertLogic.decide(
            Tour.ATP, mapOf("2026-07-13" to base, "2026-07-20" to mid, "2026-07-27" to base), "2026-07-13",
        )
        assertNull(outcome.change)
    }

    @Test
    fun `older feed than what was seen does nothing and keeps the seen key`() {
        val outcome = RankingAlertLogic.decide(Tour.ATP, mapOf("2026-07-13" to base), "2026-07-27")
        assertEquals("2026-07-27", outcome.latestKey)
        assertNull(outcome.change)
    }

    @Test
    fun `short base snapshot reports no top-10 entrants`() {
        val truncated = top("J. Sinner", "C. Alcaraz", "A. Zverev") // partial feed rebuild
        val outcome = RankingAlertLogic.decide(
            Tour.ATP, mapOf("2026-07-13" to truncated, "2026-07-27" to base), "2026-07-13",
        )
        assertNull(outcome.change) // #1 unchanged, and ranks 4–10 aren't "new"
    }

    // --- Race ---

    private fun race(season: Int?, vararg qualified: String, asOf: String? = null) = RaceResponse(
        atp = RaceTour(
            asOf = asOf,
            season = season,
            players = qualified.mapIndexed { i, n -> RacePlayer(rank = i + 1, name = n, qualified = true) } +
                RacePlayer(rank = 20, name = "T. Paul"),
        ),
    )

    private fun RaceAlertLogic.Outcome.names(tour: Tour = Tour.ATP) = toNotify[tour].orEmpty().map { it.name }

    @Test
    fun `first look records qualifiers silently, then only new ones notify`() {
        val first = RaceAlertLogic.decide(race(2026, "J. Sinner"), seen = emptySet())
        assertEquals(emptyList<String>(), first.names())

        val second = RaceAlertLogic.decide(race(2026, "J. Sinner", "C. Alcaraz"), first.seen)
        assertEquals(listOf("C. Alcaraz"), second.names())
        assertEquals(emptyList<String>(), RaceAlertLogic.decide(race(2026, "J. Sinner", "C. Alcaraz"), second.seen).names())
    }

    @Test
    fun `first qualifier of a season that began empty notifies`() {
        // The switch as the script writes it: the new season and no players, in one go.
        val raw = """{"atp": {"season": 2027, "asOf": "2027-01-01", "players": []}}"""
        val empty = Json { ignoreUnknownKeys = true }.decodeFromString(RaceResponse.serializer(), raw)
        val switched = RaceAlertLogic.decide(empty, seen = setOf("atp:2026:j. sinner"))
        assertEquals(emptyList<String>(), switched.names())
        assertEquals(setOf("atp:2027:"), switched.seen)

        assertEquals(listOf("J. Sinner"), RaceAlertLogic.decide(race(2027, "J. Sinner"), switched.seen).names())
    }

    @Test
    fun `season change with players already qualified sends no alerts`() {
        val seen = RaceAlertLogic.decide(race(2026, "J. Sinner"), seen = emptySet()).seen
        val next = RaceAlertLogic.decide(race(2027, "J. Sinner", "C. Alcaraz"), seen)
        assertEquals(emptyList<String>(), next.names())
        assertEquals(setOf("atp:2027:", "atp:2027:j. sinner", "atp:2027:c. alcaraz"), next.seen)
    }

    @Test
    fun `ids saved by earlier versions carry over without repeats`() {
        val outcome = RaceAlertLogic.decide(race(2026, "J. Sinner", "C. Alcaraz"), seen = setOf("atp:2026:j. sinner"))
        assertEquals(listOf("C. Alcaraz"), outcome.names())
    }

    @Test
    fun `missing season is never guessed from asOf and changes nothing`() {
        val seen = setOf("atp:2026:", "wta:2026:a. sabalenka")
        val outcome = RaceAlertLogic.decide(race(null, "J. Sinner", asOf = "2026-10-05"), seen)
        assertEquals(emptyList<String>(), outcome.names())
        assertEquals(seen, outcome.seen)
    }

    @Test
    fun `tours are tracked separately`() {
        val both = RaceResponse(
            atp = race(2027).atp,
            wta = RaceTour(season = 2026, players = listOf(RacePlayer(rank = 1, name = "A. Sabalenka", qualified = true))),
        )
        val outcome = RaceAlertLogic.decide(both, seen = setOf("atp:2026:j. sinner", "wta:2026:"))
        assertEquals(listOf("A. Sabalenka"), outcome.names(Tour.WTA))
        assertEquals(setOf("atp:2027:", "wta:2026:", "wta:2026:a. sabalenka"), outcome.seen)
        assertEquals(1, RaceAlertLogic.qualifiedCount(both, Tour.WTA))
    }
}
