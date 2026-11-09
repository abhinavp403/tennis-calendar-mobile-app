package dev.abhinav.tenniscalendar.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.abhinav.tenniscalendar.data.TennisRepository
import dev.abhinav.tenniscalendar.domain.PlayerStat
import dev.abhinav.tenniscalendar.domain.RankingHistory
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.ui.common.FullScreenDialog
import dev.abhinav.tenniscalendar.ui.common.SurfacePill
import dev.abhinav.tenniscalendar.ui.common.countryFlag
import dev.abhinav.tenniscalendar.ui.theme.TennisTokens
import dev.abhinav.tenniscalendar.ui.theme.surfaceAccent
import org.koin.compose.koinInject

@Composable
fun PlayerProfileDialog(player: PlayerStat, tour: Tour, onDismiss: () -> Unit) {
    val flag = player.country?.let { countryFlag(it) }.orEmpty()
    val title = if (flag.isBlank()) player.fullName else "$flag  ${player.fullName}"
    // Read from the same local cache the calendar was built from; null hides the section (e.g. a
    // player who never made the top of any snapshot).
    val repository = koinInject<TennisRepository>()
    val history by produceState<RankingHistory.History?>(null, player.name, tour) {
        value = runCatching { repository.loadLocal() }.getOrNull()
            ?.rankings?.forTour(tour)
            ?.let { RankingHistory.forPlayer(it, player.name) }
    }
    FullScreenDialog(title = title, onDismiss = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (player.total == 0) {
                Text(
                    "No finals reached this season",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Titles", player.wins.toString(), Modifier.weight(1f))
                    StatCard("Finals", player.total.toString(), Modifier.weight(1f))
                    StatCard("Finals Win %", "${player.winPercent}%", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Points", player.points.toString(), Modifier.weight(1f))
                    StatCard("Runner-up", player.runnerUp.toString(), Modifier.weight(1f))
                    StatCard(
                        "Best surface",
                        player.bestSurface?.label ?: "—",
                        Modifier.weight(1f),
                        accent = player.bestSurface != null,
                    )
                }
            }

            history?.let {
                SectionHeader("Ranking this season")
                RankingHistoryChart(it, tour)
            }

            if (player.surfaceFinals.isNotEmpty()) {
                SectionHeader("By surface")
                player.surfaceFinals.entries
                    .sortedByDescending { it.value }
                    .forEach { (surface, finals) ->
                        SurfaceRow(surface, titles = player.surfaceWins[surface] ?: 0, finals = finals)
                    }
            }

            if (player.titles.isNotEmpty()) {
                SectionHeader("Titles (${player.titles.size})")
                player.titles.forEach { ListLine("🏆  $it") }
            }
            if (player.runnerUps.isNotEmpty()) {
                SectionHeader("Runner-up (${player.runnerUps.size})")
                player.runnerUps.forEach { ListLine("🥈  $it") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Spacer(Modifier.height(20.dp))
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
}

/** Most dots drawn per row; any further finals show as "+n". */
private const val MAX_FINAL_DOTS = 8

/**
 * One surface: a chip in the surface's color, then a dot per final — filled for a title, a ring
 * for a runner-up — and the counts. The dots make the record readable at a glance.
 */
@Composable
private fun SurfaceRow(surface: Surface, titles: Int, finals: Int) {
    val color = surfaceAccent(surface)
    val description = "${surface.label}: " + plural(titles, "title") + " from " + plural(finals, "final")
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Min width keeps the dots aligned; the pill still grows for large font sizes.
        SurfacePill(surface, Modifier.widthIn(min = 76.dp))
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(minOf(finals, MAX_FINAL_DOTS)) { i ->
                val won = i < titles
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .then(
                            if (won) Modifier.background(color)
                            else Modifier.border(1.5.dp, color, CircleShape)
                        ),
                )
            }
            if (finals > MAX_FINAL_DOTS) {
                Text(
                    "+${finals - MAX_FINAL_DOTS}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            plural(titles, "title") + " · " + plural(finals, "final"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun plural(n: Int, word: String) = "$n $word" + if (n == 1) "" else "s"

@Composable
private fun ListLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
}
