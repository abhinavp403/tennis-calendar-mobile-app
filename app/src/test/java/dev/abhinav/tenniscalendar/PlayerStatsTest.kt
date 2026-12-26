package dev.abhinav.tenniscalendar

import dev.abhinav.tenniscalendar.domain.PlayerStats
import dev.abhinav.tenniscalendar.model.Tournament
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class PlayerStatsTest {

    private fun t(
        id: String,
        level: Int,
        end: String,
        surface: String = "Hard",
        winner: String? = null,
        runnerUp: String? = null,
        winnerFull: String? = null,
        runnerUpFull: String? = null,
    ) = Tournament(
        id = id, name = id, level = level, start = end, end = end,
        location = "X", surface = surface, logo = "$id.png",
        winner = winner, runnerUp = runnerUp, score = "6-0 6-0",
        winnerFull = winnerFull, runnerUpFull = runnerUpFull,
    )

    @Test
    fun `champion and runner-up points follow the level table`() {
        val list = listOf(
            t("gs", 2000, "2026-06-07", winner = "A. Zverev", runnerUp = "F. Cobolli",
                winnerFull = "Alexander Zverev", runnerUpFull = "Flavio Cobolli"),
        )
        val board = PlayerStats.leaderboard(list, YearMonth.of(2026, 6))
        val z = board.first { it.name == "A. Zverev" }
        val c = board.first { it.name == "F. Cobolli" }
        assertEquals(2000, z.points)
        assertEquals(1300, c.points)
        assertEquals(1, z.wins)
        assertEquals(1, c.runnerUp)
        assertEquals("Alexander Zverev", z.fullName)
    }

    @Test
    fun `a Grand Slam champion outranks a stack of 250 titles (Zverev above Cobolli)`() {
        val list = mutableListOf(
            t("gs", 2000, "2026-06-07", winner = "A. Zverev", runnerUp = "S. Someone"),
        )
        // Cobolli wins four 250s: 4 * 250 = 1000 < 2000.
        repeat(4) { i ->
            list += t("c$i", 250, "2026-0${i + 1}-10", winner = "F. Cobolli", runnerUp = "R. Rival")
        }
        val board = PlayerStats.leaderboard(list, YearMonth.of(2026, 6))
        val zRank = board.first { it.name == "A. Zverev" }.rank
        val cRank = board.first { it.name == "F. Cobolli" }.rank
        assertTrue("Zverev ($zRank) should rank above Cobolli ($cRank)", zRank < cRank)
    }

    @Test
    fun `equal points share a dense rank`() {
        val list = listOf(
            t("a", 500, "2026-01-10", winner = "P. One", runnerUp = "Z. LoserA"),
            t("b", 500, "2026-02-10", winner = "P. Two", runnerUp = "Z. LoserB"),
        )
        val board = PlayerStats.leaderboard(list, YearMonth.of(2026, 3))
        val one = board.first { it.name == "P. One" }
        val two = board.first { it.name == "P. Two" }
        assertEquals(500, one.points)
        assertEquals(500, two.points)
        assertEquals("champions with equal points share rank 1", one.rank, two.rank)
        assertEquals(1, one.rank)
    }

    @Test
    fun `cumulative is bounded by the displayed month end`() {
        val list = listOf(
            t("jan", 250, "2026-01-10", winner = "P. Jan", runnerUp = "R"),
            t("aug", 250, "2026-08-10", winner = "P. Aug", runnerUp = "R"),
        )
        val throughJune = PlayerStats.leaderboard(list, YearMonth.of(2026, 6))
        assertTrue(throughJune.any { it.name == "P. Jan" })
        assertTrue("August result excluded through June", throughJune.none { it.name == "P. Aug" })
    }

    @Test
    fun `the season leaderboard starts from zero each year`() {
        val list = listOf(
            t("a26", 2000, "2026-02-01", winner = "J. Sinner", runnerUp = "C. Alcaraz"),
            // Starts in December, ends in January: counts for the year it ends in.
            t("b27", 250, "2027-01-03", winner = "J. Sinner", runnerUp = "T. Fritz").copy(start = "2026-12-28"),
        )
        assertTrue(PlayerStats.seasonLeaderboard(list.take(1), YearMonth.of(2027, 1)).isEmpty())
        val jan = PlayerStats.seasonLeaderboard(list, YearMonth.of(2027, 1))
        assertEquals(mapOf("J. Sinner" to 250, "T. Fritz" to 165), jan.associate { it.name to it.points })
        assertEquals(2000, PlayerStats.seasonLeaderboard(list, YearMonth.of(2026, 12)).first().points)
        // Search still spans both seasons.
        assertEquals(2250, PlayerStats.leaderboard(list, YearMonth.of(2027, 1)).first().points)
    }

    @Test
    fun `career splits finals by season, newest first, with an all-seasons total`() {
        val list = listOf(
            t("a26", 250, "2026-02-01", winner = "J. Sinner", runnerUp = "C. Alcaraz"),
            t("b26", 500, "2026-09-01", winner = "C. Alcaraz", runnerUp = "J. Sinner"),
            t("a27", 250, "2027-02-01", winner = "J. Sinner", runnerUp = "T. Fritz"),
            t("c27", 1000, "2027-03-01", winner = "T. Fritz", runnerUp = "A. Rublev"),
        )
        val career = PlayerStats.career(list, "J. Sinner")
        assertEquals(listOf(2027, 2026), career.bySeason.keys.toList())
        assertEquals(1, career.bySeason.getValue(2027).wins)
        assertEquals(1, career.bySeason.getValue(2026).wins)
        assertEquals(1, career.bySeason.getValue(2026).runnerUp)
        val total = career.total!!
        assertEquals(2, total.wins)
        assertEquals(1, total.runnerUp)
        assertEquals(listOf("a26", "a27"), total.titles.map { it.id })
    }

    @Test
    fun `career leaves out seasons without a final and has no total for a player without finals`() {
        val list = listOf(
            t("a26", 250, "2026-02-01", winner = "J. Sinner", runnerUp = "C. Alcaraz"),
            t("a27", 250, "2027-02-01", winner = "T. Fritz", runnerUp = "A. Rublev"),
        )
        assertEquals(listOf(2026), PlayerStats.career(list, "J. Sinner").bySeason.keys.toList())
        val none = PlayerStats.career(list, "B. Shelton")
        assertEquals(null, none.total)
        assertTrue(none.bySeason.isEmpty())
    }
}
