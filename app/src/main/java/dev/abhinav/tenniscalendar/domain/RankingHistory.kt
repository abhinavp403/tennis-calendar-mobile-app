package dev.abhinav.tenniscalendar.domain

import dev.abhinav.tenniscalendar.model.RankingPlayer
import java.time.LocalDate

/**
 * A player's rank across every ranking snapshot of the season, for the profile chart. The feed only
 * lists the top [History.depth] players per snapshot, so a snapshot where the player is missing is
 * "outside the top N" (a null rank), not an error.
 */
object RankingHistory {

    data class Point(val date: LocalDate, val rank: Int?, val points: Int?)

    data class History(val points: List<Point>, val depth: Int) {
        private val ranked get() = points.filter { it.rank != null }

        /** Rank in the most recent snapshot, or null if outside the top [depth]. */
        val current: Int? get() = points.lastOrNull()?.rank

        /** Best (lowest) rank of the season and the first snapshot it was reached. */
        val best: Point? get() = ranked.minByOrNull { it.rank!! }

        val snapshotsRanked: Int get() = ranked.size
    }

    /**
     * History for [name] (abbreviated, e.g. "J. Sinner", matched accent-insensitively) across
     * [snapshots] keyed as in rankings.json. Null if the player never appears in any snapshot.
     */
    fun forPlayer(snapshots: Map<String, List<RankingPlayer>>, name: String): History? {
        val sorted = runCatching { RankingKeys.sortedSnapshots(snapshots.keys) }.getOrNull() ?: return null
        val points = sorted.map { snap ->
            val entry = NameMatch.bestMatch(snapshots[snap.key].orEmpty(), name) { it.name }
            Point(snap.date, entry?.rank, entry?.points)
        }
        if (points.none { it.rank != null }) return null
        val depth = snapshots.values.maxOfOrNull { it.size } ?: 0
        return History(points, depth)
    }
}
