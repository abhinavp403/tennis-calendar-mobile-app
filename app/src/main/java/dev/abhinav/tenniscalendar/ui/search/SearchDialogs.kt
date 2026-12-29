package dev.abhinav.tenniscalendar.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.abhinav.tenniscalendar.domain.NameMatch
import dev.abhinav.tenniscalendar.domain.PlayerStat
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.model.Tournament
import dev.abhinav.tenniscalendar.ui.common.FullScreenDialog
import dev.abhinav.tenniscalendar.ui.common.TournamentBadge
import dev.abhinav.tenniscalendar.ui.common.TournamentDetailSheet
import dev.abhinav.tenniscalendar.ui.common.countryFlag
import dev.abhinav.tenniscalendar.ui.common.dateRangeLabel
import dev.abhinav.tenniscalendar.ui.stats.PlayerProfileDialog
import dev.abhinav.tenniscalendar.ui.theme.TennisTokens
import dev.abhinav.tenniscalendar.ui.theme.tourTextAccent
import dev.abhinav.tenniscalendar.ui.theme.tierAccent

@Composable
fun TournamentSearchDialog(
    all: List<Tournament>,
    season: Int,
    tour: Tour,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Tournament?>(null) }
    // One season at a time, so each tournament appears once. Opens on the season on screen.
    val years = remember(all) { all.mapNotNull { it.season }.distinct().sorted() }
    var year by remember(years) { mutableIntStateOf(if (season in years) season else years.lastOrNull() ?: season) }
    val inYear = remember(all, year) { all.filter { it.season == year }.sortedBy { it.start } }
    val results = remember(query, inYear) {
        if (query.isBlank()) inYear
        else inYear.filter {
            NameMatch.fold(it.name).contains(NameMatch.fold(query)) ||
                NameMatch.fold(it.location).contains(NameMatch.fold(query))
        }
    }
    // Jump back to the top whenever the query changes so a cleared/edited search shows from the top.
    val listState = rememberLazyListState()
    LaunchedEffect(query, year) { listState.scrollToItem(0) }

    FullScreenDialog(title = "Find Tournament", subtitle = tour.label, onDismiss = onDismiss) {
        SearchField(query, "Tournament or location", tourTextAccent(tour)) { query = it }
        if (years.size > 1) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                years.forEach { y ->
                    FilterChip(
                        selected = y == year,
                        onClick = { year = y },
                        label = { Text(y.toString()) },
                    )
                }
            }
        }
        LazyColumn(Modifier.fillMaxSize(), state = listState) {
            items(results, key = { it.id }) { t ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { selected = t }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TournamentBadge(t, size = 40)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            t.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            // City only, so the dates fit on the line; search still matches the full location.
                            listOf(t.location.substringBefore(",").trim(), t.dateRangeLabel())
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        TennisTokens.levelLabel(t.level, tour),
                        style = MaterialTheme.typography.labelSmall,
                        color = tierAccent(t.level),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
    selected?.let { TournamentDetailSheet(it, tour) { selected = null } }
}

@Composable
fun PlayerSearchDialog(
    leaderboard: List<PlayerStat>,
    tour: Tour,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<PlayerStat?>(null) }
    val results = remember(query, leaderboard) {
        val matched = if (query.isBlank()) leaderboard
            else leaderboard.filter { NameMatch.matches(query, it.fullName, it.name) }
        matched.sortedBy { NameMatch.fold(it.fullName) } // alphabetical by first name
    }
    val listState = rememberLazyListState()
    LaunchedEffect(query) { listState.scrollToItem(0) }

    FullScreenDialog(title = "Find Player", subtitle = tour.label, onDismiss = onDismiss) {
        SearchField(query, "Player name", tourTextAccent(tour)) { query = it }
        LazyColumn(Modifier.fillMaxSize(), state = listState) {
            items(results, key = { "${it.rank}-${it.name}" }) { p ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { selected = p }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        p.country?.let { countryFlag(it) }.orEmpty(),
                        modifier = Modifier.width(32.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            p.fullName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "${p.wins} titles · ${p.points} pts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }

    selected?.let { PlayerProfileDialog(it, tour) { selected = null } }
}

@Composable
private fun SearchField(
    query: String,
    placeholder: String,
    accent: Color,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = accent.copy(alpha = 0.6f),
            focusedLeadingIconColor = accent,
            focusedLabelColor = accent,
            cursorColor = accent,
        ),
    )
}
