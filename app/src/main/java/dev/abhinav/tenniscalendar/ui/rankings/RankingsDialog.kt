package dev.abhinav.tenniscalendar.ui.rankings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.abhinav.tenniscalendar.domain.NameMatch
import dev.abhinav.tenniscalendar.domain.PlayerStat
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.ui.calendar.RankingMovement
import dev.abhinav.tenniscalendar.ui.calendar.RankingRow
import dev.abhinav.tenniscalendar.ui.common.FullScreenDialog
import dev.abhinav.tenniscalendar.ui.common.InfoButton
import dev.abhinav.tenniscalendar.ui.common.RankingPointsExplainerDialog
import dev.abhinav.tenniscalendar.ui.common.countryFlag
import dev.abhinav.tenniscalendar.ui.stats.PlayerProfileDialog
import dev.abhinav.tenniscalendar.ui.theme.isAppInDarkTheme

private val UpGreen = Color(0xFF4ADE80)
private val DownRed = Color(0xFFF87171)

@Composable
fun RankingsDialog(
    rankings: List<RankingRow>,
    tour: Tour,
    snapshotLabel: String?,
    /** Full-season player stats, to open a tapped row's profile (same data as Player Stats). */
    players: List<PlayerStat>,
    onDismiss: () -> Unit,
) {
    var showExplainer by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<PlayerStat?>(null) }
    FullScreenDialog(
        title = "${tour.label} Rankings",
        subtitle = snapshotLabel?.let { "As of $it" } ?: "Top 20",
        onDismiss = onDismiss,
        titleTrailing = { InfoButton { showExplainer = true } },
    ) {
        LazyColumn(Modifier.fillMaxSize()) {
            items(rankings, key = { it.rank.toString() + it.name }) { row ->
                RankingItem(row) { selected = profileFor(row, players) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }

    if (showExplainer) {
        RankingPointsExplainerDialog(tour) { showExplainer = false }
    }

    selected?.let { PlayerProfileDialog(player = it, tour = tour, onDismiss = { selected = null }) }
}

/**
 * The profile for a rankings row: the player's season stats when they've reached a final, else a
 * finals-free profile (still showing their ranking chart). The row's flag fills in a missing country.
 */
private fun profileFor(row: RankingRow, players: List<PlayerStat>): PlayerStat =
    NameMatch.bestMatch(players, row.name) { it.name }
        ?.let { it.copy(country = it.country ?: row.country) }
        ?: PlayerStat.withoutFinals(row.name, row.country)

@Composable
private fun RankingItem(row: RankingRow, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "View player details", onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            row.rank.toString(),
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("${countryFlag(row.country)} ", style = MaterialTheme.typography.bodyLarge)
        Text(
            row.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        MovementLabel(row.movement, Modifier.width(44.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            row.points.toString(),
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun MovementLabel(movement: RankingMovement, modifier: Modifier = Modifier) {
    val dark = isAppInDarkTheme()
    val up = if (dark) UpGreen else Color(0xFF16A34A)
    val down = if (dark) DownRed else Color(0xFFDC2626)
    val (text, color) = when (movement) {
        is RankingMovement.Up -> "▲${movement.places}" to up
        is RankingMovement.Down -> "▼${movement.places}" to down
        RankingMovement.Same -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
        RankingMovement.New -> "NEW" to MaterialTheme.colorScheme.primary
    }
    Text(
        text,
        modifier = modifier,
        textAlign = TextAlign.End,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = color,
    )
}
