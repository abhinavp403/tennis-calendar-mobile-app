package dev.abhinav.tenniscalendar.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.abhinav.tenniscalendar.data.TennisRepository
import dev.abhinav.tenniscalendar.domain.NameMatch
import dev.abhinav.tenniscalendar.domain.PlayerCareer
import dev.abhinav.tenniscalendar.domain.PlayerDetails
import dev.abhinav.tenniscalendar.domain.PlayerStat
import dev.abhinav.tenniscalendar.domain.PlayerStats
import dev.abhinav.tenniscalendar.domain.RankingHistory
import dev.abhinav.tenniscalendar.model.PlayerProfile
import dev.abhinav.tenniscalendar.model.RankingPlayer
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.model.Tournament
import dev.abhinav.tenniscalendar.ui.common.FullScreenDialog
import dev.abhinav.tenniscalendar.ui.common.SurfacePill
import dev.abhinav.tenniscalendar.ui.common.countryFlag
import dev.abhinav.tenniscalendar.ui.theme.TennisTokens
import dev.abhinav.tenniscalendar.ui.theme.isAppInDarkTheme
import dev.abhinav.tenniscalendar.ui.theme.surfaceAccent
import dev.abhinav.tenniscalendar.ui.theme.tierAccent
import org.koin.compose.koinInject
import java.time.LocalDate

/**
 * What the profile reads from the local cache: the player's per-season record, rankings, and
 * facts from profiles.json (null when the file or the player's entry is unavailable).
 */
private class ProfileData(
    val career: PlayerCareer,
    val snapshots: Map<String, List<RankingPlayer>>,
    val profile: PlayerProfile?,
)

/**
 * A player's finals record with every season combined ("All years") and each season on its own.
 * The year chips appear once the player has results in more than one season; until then the
 * dialog looks like a single-season profile.
 */
@Composable
fun PlayerProfileDialog(player: PlayerStat, tour: Tour, onDismiss: () -> Unit) {
    // Read from the same local cache the calendar was built from.
    val repository = koinInject<TennisRepository>()
    val data by produceState<ProfileData?>(null, player.name, tour) {
        val local = runCatching { repository.loadLocal() }.getOrNull() ?: return@produceState
        // profiles.json uses the same abbreviated names; the fallback covers accent/spelling drift.
        val profiles = local.profiles.forTour(tour)
        val profile = profiles[player.name]
            ?: NameMatch.bestMatch(profiles.keys.toList(), player.name) { it }?.let(profiles::get)
        value = ProfileData(
            career = PlayerStats.career(local.tournaments.forTour(tour), player.name),
            snapshots = local.rankings.forTour(tour),
            profile = profile?.takeUnless { it.missing },
        )
    }
    val profile = data?.profile
    val details = remember(profile) { PlayerDetails.of(profile, LocalDate.now()) }

    val flag = player.country?.let { countryFlag(it) }.orEmpty()
    val name = profile?.full?.takeIf { it.isNotBlank() } ?: player.fullName
    val title = if (flag.isBlank()) name else "$flag  $name"

    // Seasons with a final or a ranked snapshot, newest first. null selection = all years.
    val seasons = remember(data) {
        val d = data ?: return@remember emptyList()
        val ranked = d.snapshots.keys.mapNotNull { it.take(4).toIntOrNull() }
            .filter { year -> RankingHistory.forPlayer(d.snapshots.inYear(year), player.name) != null }
        (d.career.bySeason.keys + ranked).distinct().sortedDescending()
    }
    var season by remember(seasons) { mutableStateOf<Int?>(null) }
    val multiSeason = seasons.size > 1

    // Until the cache is read, show what the caller passed in. Null: no finals in the selection.
    val loaded = data
    val stat: PlayerStat? = when {
        loaded == null -> player
        season == null -> loaded.career.total
        else -> loaded.career.bySeason[season]
    }
    // A single season's chart; none in the all-years view, where months from many seasons would
    // crowd one small chart.
    val history = remember(data, season, multiSeason) {
        val d = data ?: return@remember null
        when {
            season != null -> RankingHistory.forPlayer(d.snapshots.inYear(season!!), player.name)
            multiSeason -> null
            else -> RankingHistory.forPlayer(d.snapshots, player.name)
        }
    }

    FullScreenDialog(title = title, onDismiss = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            // Career highlights as pills under the name; they don't change with the season.
            if (!details?.highlights.isNullOrEmpty()) {
                HighlightPills(details!!.highlights)
                Spacer(Modifier.height(16.dp))
            }

            if (multiSeason) {
                SeasonChips(seasons, season) { season = it }
                Spacer(Modifier.height(12.dp))
            }

            if (stat == null || stat.total == 0) {
                Text(
                    when {
                        season != null -> "No finals reached in $season"
                        multiSeason -> "No finals reached yet"
                        else -> "No finals reached this season"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                PointsRow(stat)
                Spacer(Modifier.height(16.dp))
                FinalsCard(stat)
            }

            if (!details?.facts.isNullOrEmpty()) {
                DetailsCard(details!!.facts)
            }

            // All years: one row per season, tapping it opens that season.
            val bySeason = data?.career?.bySeason.orEmpty()
            if (season == null && multiSeason && bySeason.isNotEmpty()) {
                SectionHeader("By season")
                bySeason.forEach { (year, s) -> SeasonRow(year, s, tour) { season = year } }
            }

            history?.let {
                SectionHeader(if (season != null) "Ranking in $season" else "Ranking this season")
                RankingHistoryChart(it, tour)
            }

            if (stat != null && stat.surfaceFinals.isNotEmpty()) {
                SectionHeader("By surface")
                val mostFinals = stat.surfaceFinals.values.max()
                stat.surfaceFinals.entries
                    .sortedByDescending { it.value }
                    .forEach { (surface, finals) ->
                        SurfaceRow(surface, titles = stat.surfaceWins[surface] ?: 0, finals = finals, mostFinals = mostFinals)
                    }
            }

            // Newest first. In the all-years view events show their years, and an event reached at
            // the same level in several seasons shares one row.
            val tagged = season == null && multiSeason
            val titles = stat?.titles.orEmpty().sortedByDescending { it.end }
            val runnerUps = stat?.runnerUps.orEmpty().sortedByDescending { it.end }
            if (titles.isNotEmpty()) {
                SectionHeader("Titles (${titles.size})")
                titles.groupBy { it.name to it.level }.values.forEach { FinalRow(it, won = true, showYear = tagged) }
            }
            if (runnerUps.isNotEmpty()) {
                SectionHeader("Runner-up (${runnerUps.size})")
                runnerUps.groupBy { it.name to it.level }.values.forEach { FinalRow(it, won = false, showYear = tagged) }
            }
            if (details != null) {
                Spacer(Modifier.height(20.dp))
                Text(
                    "Player details: Wikipedia / Wikidata",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun Map<String, List<RankingPlayer>>.inYear(year: Int) = filterKeys { it.startsWith("$year-") }

@Composable
private fun SeasonChips(seasons: List<Int>, selected: Int?, onSelect: (Int?) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("All years") })
        seasons.forEach { year ->
            FilterChip(selected = selected == year, onClick = { onSelect(year) }, label = { Text("$year") })
        }
    }
}

/** One-line career highlights (career high, playing hand) as outlined pills. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HighlightPills(highlights: List<String>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        highlights.forEach {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

/** The points total, large, with the best surface in a tinted card beside it. */
@Composable
private fun PointsRow(stat: PlayerStat) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                stat.points.toString(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Points",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        stat.bestSurface?.let { surface ->
            val accent = MaterialTheme.colorScheme.primary
            Column(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    surface.label,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Text(
                    "Best surface",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Above this many finals the segments would be slivers, so the bar becomes proportional. */
private const val MAX_FINAL_SEGMENTS = 12

/**
 * The finals record: win rate, a bar with a segment per final (filled for a title, outlined for a
 * runner-up), and a legend with the counts.
 */
@Composable
private fun FinalsCard(stat: PlayerStat) {
    val gold = if (isAppInDarkTheme()) Color(0xFFEAB308) else Color(0xFFCA8A04)
    val ring = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "Finals",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${stat.winPercent}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "  win rate",
                style = MaterialTheme.typography.bodyMedium,
                color = muted,
            )
        }
        Spacer(Modifier.height(12.dp))
        val segment = Modifier.height(8.dp)
        val shape = RoundedCornerShape(4.dp)
        Row(
            Modifier
                .fillMaxWidth()
                .clearAndSetSemantics {
                    contentDescription = plural(stat.wins, "title") + " from " + plural(stat.total, "final")
                },
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (stat.total <= MAX_FINAL_SEGMENTS) {
                repeat(stat.total) { i ->
                    val won = i < stat.wins
                    Box(
                        segment
                            .weight(1f)
                            .clip(shape)
                            .then(if (won) Modifier.background(gold) else Modifier.border(1.5.dp, ring, shape)),
                    )
                }
            } else {
                if (stat.wins > 0) Box(segment.weight(stat.wins.toFloat()).clip(shape).background(gold))
                if (stat.runnerUp > 0) Box(segment.weight(stat.runnerUp.toFloat()).border(1.5.dp, ring, shape))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(gold))
            LegendCount(stat.wins, if (stat.wins == 1) "Title" else "Titles")
            Spacer(Modifier.width(20.dp))
            Box(Modifier.size(8.dp).border(1.5.dp, ring, RoundedCornerShape(2.dp)))
            LegendCount(stat.runnerUp, if (stat.runnerUp == 1) "Runner-up" else "Runner-ups")
            Spacer(Modifier.width(20.dp))
            LegendCount(stat.total, if (stat.total == 1) "Final" else "Finals", leadingGap = false)
        }
    }
}

@Composable
private fun LegendCount(count: Int, label: String, leadingGap: Boolean = true) {
    if (leadingGap) Spacer(Modifier.width(8.dp))
    Text("$count", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    Text(
        "  $label",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** "DETAILS": the player's facts in a two-column grid, label above value (one column if narrow). */
@Composable
private fun DetailsCard(facts: List<PlayerDetails.Fact>) {
    Spacer(Modifier.height(24.dp))
    Text(
        "DETAILS",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.sp,
    )
    Spacer(Modifier.height(10.dp))
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        val perRow = if (maxWidth < 280.dp) 1 else 2
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            facts.chunked(perRow).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { FactCell(it, Modifier.weight(1f)) }
                    // Keep the last cell in its column when the row isn't full.
                    repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun FactCell(fact: PlayerDetails.Fact, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            fact.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(fact.value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}

/** One season in the all-years view: year, the player's rank in that season's stats, the record. */
@Composable
private fun SeasonRow(year: Int, stat: PlayerStat, tour: Tour, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$year", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(14.dp))
        Text(
            plural(stat.wins, "title") + " · " + plural(stat.total, "final") + " · ${stat.points} pts",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            "#${stat.rank}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = TennisTokens.tourAccent(tour),
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Spacer(Modifier.height(20.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
}

/**
 * One surface: a chip in the surface's color, a bar for the finals reached — solid for titles,
 * faint for runner-ups — scaled to the player's busiest surface ([mostFinals]), and the counts.
 * The bar reads the same at 3 finals or 60, so it holds up as seasons add up.
 */
@Composable
private fun SurfaceRow(surface: Surface, titles: Int, finals: Int, mostFinals: Int) {
    val color = surfaceAccent(surface)
    val description = "${surface.label}: " + plural(titles, "title") + " from " + plural(finals, "final")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Min width keeps the bars aligned; the pill still grows for large font sizes.
        SurfacePill(surface, Modifier.widthIn(min = 76.dp))
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            Row(
                Modifier
                    .fillMaxWidth(finals.toFloat() / mostFinals.coerceAtLeast(1))
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(color.copy(alpha = 0.25f)),
            ) {
                if (titles > 0) {
                    Box(
                        Modifier
                            .fillMaxWidth(titles.toFloat() / finals)
                            .fillMaxHeight()
                            .background(color),
                    )
                }
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            plural(titles, "title") + " · " + plural(finals, "final"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun plural(n: Int, word: String) = "$n $word" + if (n == 1) "" else "s"

/**
 * One event in the titles / runner-up lists, covering every season the player reached that final
 * ([finals], newest first): the event name, its years in the all-years view, and a level tag.
 */
@Composable
private fun FinalRow(finals: List<Tournament>, won: Boolean, showYear: Boolean) {
    val t = finals.first()
    val years = yearRanges(finals.mapNotNull { it.season })
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            buildAnnotatedString {
                append(if (won) "🏆  " else "🥈  ")
                append(t.name)
                if (showYear && years.isNotEmpty()) {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(" · $years") }
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Tag(levelTag(t.level), tierAccent(t.level))
    }
}

/** Seasons as ranges of consecutive years, e.g. [2019, 2021, 2022, 2023] → "2019, 2021–2023". */
internal fun yearRanges(years: List<Int>): String {
    val sorted = years.distinct().sorted()
    val runs = mutableListOf<IntRange>()
    for (y in sorted) {
        val last = runs.lastOrNull()
        if (last != null && y == last.last + 1) runs[runs.lastIndex] = last.first..y else runs += y..y
    }
    return runs.joinToString(", ") { if (it.first == it.last) "${it.first}" else "${it.first}–${it.last}" }
}

/** Short level labels for the tags; the tier colours come from [tierAccent]. */
private fun levelTag(level: Int): String = when (level) {
    2000 -> "Grand Slam"
    1500 -> "Finals"
    Tournament.TEAM_LEVEL -> "Team"
    else -> "$level"
}

@Composable
private fun Tag(text: String, color: Color) {
    Text(
        text,
        color = color,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
