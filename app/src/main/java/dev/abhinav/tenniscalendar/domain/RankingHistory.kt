package dev.abhinav.tenniscalendar.domain

import dev.abhinav.tenniscalendar.model.RankingPlayer
import java.time.LocalDate
import java.time.YearMonth

/**
 * A player's rank across every ranking snapshot of the season, for the profile chart. The feed only
 * lists the top [History.depth] players per snapshot, so a snapshot where the player is missing is
 * "outside the top N" (a null rank), not an error.
 */
object RankingHistory {

    data class Point(val date: LocalDate, val rank: Int?, val points: Int?)

    data class History(val points: List<Point>, val depth: Int) {
        /** Rank in the most recent snapshot, or null if outside the top [depth]. */
        val current: Int? get() = points.lastOrNull()?.rank

        /**
         * Rank at the end of each month: the month's last snapshot, so the bi-weekly months and the
         * older monthly keys count the same (one entry per month). The current month, still in
         * progress, contributes its latest snapshot. This is what the chart plots.
         */
        val monthEnds: List<Point>
            get() = points.groupBy { YearMonth.from(it.date) }.values.map { it.last() }

        /** Best (lowest) month-end rank of the season and the first month it was reached. */
        val best: Point? get() = monthEnds.filter { it.rank != null }.minByOrNull { it.rank!! }

        /** Months the player finished inside the top [depth]. */
        val monthsRanked: Int get() = monthEnds.count { it.rank != null }

        /** Months covered by the feed so far this season. */
        val monthsTotal: Int get() = monthEnds.size
    }

    /**
     * Where a player stands in the latest snapshot. [rank] and [points] are null outside its top
     * [depth]; [previousRank] is the rank in the snapshot before, null if they weren't listed there.
     */
    data class Standing(val rank: Int?, val points: Int?, val previousRank: Int?, val depth: Int)

    /** The latest standing of [name] (matched as in [forPlayer]), or null without any snapshot. */
    fun standing(snapshots: Map<String, List<RankingPlayer>>, name: String): Standing? {
        val sorted = runCatching { RankingKeys.sortedSnapshots(snapshots.keys) }.getOrNull() ?: return null
        val latest = snapshots[sorted.lastOrNull()?.key]?.takeIf { it.isNotEmpty() } ?: return null
        val previous = sorted.getOrNull(sorted.size - 2)?.let { snapshots[it.key] }.orEmpty()
        val entry = NameMatch.bestMatch(latest, name) { it.name }
        return Standing(
            rank = entry?.rank,
            points = entry?.points,
            previousRank = NameMatch.bestMatch(previous, name) { it.name }?.rank,
            depth = latest.size,
        )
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
