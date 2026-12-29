package dev.abhinav.tenniscalendar.ui.calendar

import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.abhinav.tenniscalendar.R
import dev.abhinav.tenniscalendar.data.DataError
import dev.abhinav.tenniscalendar.model.Surface
import dev.abhinav.tenniscalendar.model.Tour
import dev.abhinav.tenniscalendar.model.Tournament
import dev.abhinav.tenniscalendar.notifications.NotificationLink
import dev.abhinav.tenniscalendar.ui.common.TournamentDetailSheet
import dev.abhinav.tenniscalendar.ui.race.RaceDialog
import dev.abhinav.tenniscalendar.ui.rankings.RankingsDialog
import dev.abhinav.tenniscalendar.ui.search.PlayerSearchDialog
import dev.abhinav.tenniscalendar.ui.search.TournamentSearchDialog
import dev.abhinav.tenniscalendar.ui.settings.SettingsScreen
import dev.abhinav.tenniscalendar.ui.stats.PlayerStatsDialog
import dev.abhinav.tenniscalendar.ui.summary.ChampionsWallDialog
import dev.abhinav.tenniscalendar.ui.summary.MonthSummaryDialog
import dev.abhinav.tenniscalendar.ui.theme.LocalTour
import dev.abhinav.tenniscalendar.ui.theme.TennisTokens
import dev.abhinav.tenniscalendar.ui.theme.courtBackdrop
import dev.abhinav.tenniscalendar.ui.theme.surfaceAccent
import dev.abhinav.tenniscalendar.ui.theme.tierAccent
import dev.abhinav.tenniscalendar.ui.theme.tourTextAccent
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.androidx.compose.koinViewModel

private enum class Overlay { STATS, RANKINGS, RACE, MONTH, CHAMPIONS, TOURNAMENT_SEARCH, PLAYER_SEARCH }

private val MONTH_YEAR: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = koinViewModel(),
    notificationLink: NotificationLink? = null,
    onNotificationConsumed: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalTour provides state.tour) {
        CalendarScreenContent(viewModel, state, notificationLink, onNotificationConsumed)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarScreenContent(
    viewModel: CalendarViewModel,
    state: CalendarUiState,
    notificationLink: NotificationLink?,
    onNotificationConsumed: () -> Unit,
) {
    // Overlay + picker survive config changes; the transient detail sheet is cheap to reopen.
    var overlay by rememberSaveable { mutableStateOf<Overlay?>(null) }
    var sheetTournament by remember { mutableStateOf<Tournament?>(null) }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    // A tapped notification asks to open something specific: once data is loaded, act on it, then
    // clear the request. A tournament opens its detail sheet in context; rankings and race open on
    // the alert's tour at the current month, so the newest snapshot is the one shown.
    LaunchedEffect(notificationLink, state.isLoading) {
        val link = notificationLink ?: return@LaunchedEffect
        if (state.isLoading) return@LaunchedEffect // wait until data is available
        when (link) {
            is NotificationLink.Tournament ->
                viewModel.revealTournament(link.id)?.let { sheetTournament = it }
            is NotificationLink.Rankings -> {
                viewModel.selectTour(link.tour)
                viewModel.goToToday()
                overlay = Overlay.RANKINGS
            }
            is NotificationLink.Race -> {
                viewModel.selectTour(link.tour)
                overlay = Overlay.RACE
            }
        }
        onNotificationConsumed()
    }

    // The logo ball spins whenever the tour is switched.
    val ballSpin by animateFloatAsState(
        targetValue = if (state.tour == Tour.ATP) 0f else 360f,
        animationSpec = tween(700),
        label = "ballSpin",
    )

    Scaffold(
        modifier = Modifier.courtBackdrop(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_tennis_ball),
                            contentDescription = null,
                            modifier = Modifier.size(32.dp).graphicsLayer { rotationZ = ballSpin },
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            buildAnnotatedString {
                                append("Tennis ")
                                withStyle(SpanStyle(color = tourTextAccent(state.tour))) { append("Calendar") }
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Find player") },
                                leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                                onClick = { menuOpen = false; overlay = Overlay.PLAYER_SEARCH },
                            )
                            DropdownMenuItem(
                                text = { Text("Find tournament") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                onClick = { menuOpen = false; overlay = Overlay.TOURNAMENT_SEARCH },
                            )
                            DropdownMenuItem(
                                text = { Text("Champions wall") },
                                leadingIcon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                                onClick = { menuOpen = false; overlay = Overlay.CHAMPIONS },
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Settings") },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                onClick = { menuOpen = false; showSettings = true },
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            )
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error, viewModel::load, Modifier.padding(padding))
            else -> CalendarContent(
                state = state,
                onSelectTour = viewModel::selectTour,
                onPrevMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth,
                onToday = viewModel::goToToday,
                onTournamentClick = { sheetTournament = it },
                onOpenOverlay = { overlay = it },
                onMonthPicker = { showMonthPicker = true },
                onRefresh = viewModel::refresh,
                modifier = Modifier.padding(padding),
            )
        }
    }

    sheetTournament?.let { t ->
        TournamentDetailSheet(t, state.tour) { sheetTournament = null }
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            current = state.month,
            min = state.minMonth,
            max = state.maxMonth,
            accent = tourTextAccent(state.tour),
            onSelect = { viewModel.setMonth(it); showMonthPicker = false },
            onDismiss = { showMonthPicker = false },
        )
    }

    if (showSettings) {
        SettingsScreen(onDismiss = { showSettings = false })
    }

    when (overlay) {
        Overlay.STATS -> PlayerStatsDialog(state.leaderboard, state.month.year, state.tour) { overlay = null }
        Overlay.RANKINGS -> RankingsDialog(
            rankings = state.rankings,
            tour = state.tour,
            snapshotLabel = state.rankingSnapshotLabel,
            players = state.searchLeaderboard,
            onDismiss = { overlay = null },
        )
        Overlay.RACE -> RaceDialog(
            race = viewModel.raceTour(state.tour),
            finalsLine = viewModel.raceFinalsLine(state.tour),
            tour = state.tour,
            onDismiss = { overlay = null },
        )
        Overlay.MONTH -> {
            val monthCompleted = remember(state.tour, state.month) {
                viewModel.seasonTournaments().filter {
                    it.isCompleted && runCatching { YearMonth.from(LocalDate.parse(it.end)) == state.month }.getOrDefault(false)
                }
            }
            MonthSummaryDialog(
                monthLabel = state.month.format(MONTH_YEAR),
                completed = monthCompleted,
                tour = state.tour,
                onDismiss = { overlay = null },
            )
        }
        Overlay.CHAMPIONS -> {
            val season = state.month.year
            val champions = remember(state.tour, season) {
                viewModel.seasonTournaments().filter { it.isCompleted && !it.isExhibition && it.season == season }
            }
            ChampionsWallDialog(
                completed = champions,
                season = season,
                tour = state.tour,
                onDismiss = { overlay = null },
            )
        }
        Overlay.TOURNAMENT_SEARCH -> {
            val all = remember(state.tour) { viewModel.seasonTournaments() }
            TournamentSearchDialog(
                all = all,
                season = state.month.year,
                tour = state.tour,
                onDismiss = { overlay = null },
            )
        }
        Overlay.PLAYER_SEARCH -> PlayerSearchDialog(state.searchLeaderboard, state.tour) { overlay = null }
        null -> Unit
    }
}

@Composable
private fun CalendarContent(
    state: CalendarUiState,
    onSelectTour: (Tour) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onOpenOverlay: (Overlay) -> Unit,
    onMonthPicker: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = tourTextAccent(state.tour)
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val controls: @Composable () -> Unit = {
        if (state.isOffline) OfflineBanner(onRefresh)
        Spacer(Modifier.height(8.dp))
        TourToggle(state.tour, onSelectTour)
        Spacer(Modifier.height(10.dp))
        ThisWeekCard(state.thisWeek, state.tour, onTournamentClick)
        Spacer(Modifier.height(10.dp))
        MonthNav(
            month = state.month,
            accent = accent,
            canGoPrev = state.canGoPrev,
            canGoNext = state.canGoNext,
            onPrev = onPrevMonth,
            onNext = onNextMonth,
            onToday = onToday,
            onMonthPicker = onMonthPicker,
        )
        Spacer(Modifier.height(10.dp))
        QuickActions(onOpenOverlay)
    }
    val grid: @Composable (Modifier) -> Unit = { m ->
        CalendarGrid(
            month = state.month,
            tournaments = state.monthTournaments,
            today = LocalDate.now(),
            accentColor = accent,
            onTournamentClick = onTournamentClick,
            modifier = m,
        )
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        if (landscape) {
            // Wide + short: controls in a left panel, calendar fills the rest.
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                Column(
                    Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    controls()
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.width(12.dp))
                PullableGrid(Modifier.weight(1f).fillMaxHeight()) { h ->
                    grid(Modifier.fillMaxWidth().height(h))
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
            ) {
                controls()
                Spacer(Modifier.height(12.dp))
                PullableGrid(Modifier.weight(1f).fillMaxWidth()) { h ->
                    grid(Modifier.fillMaxWidth().height(h))
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Hosts the (non-scrolling) calendar grid inside a viewport-height vertical scroll so pull-to-refresh
 * receives the drag gesture, while the grid still fills the available space exactly (zero scroll range).
 */
@Composable
private fun PullableGrid(modifier: Modifier, content: @Composable (androidx.compose.ui.unit.Dp) -> Unit) {
    BoxWithConstraints(modifier) {
        val viewportHeight = maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            content(viewportHeight)
        }
    }
}

@Composable
private fun TourToggle(tour: Tour, onSelect: (Tour) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        Tour.entries.forEachIndexed { index, t ->
            val accent = TennisTokens.tourAccent(t)
            SegmentedButton(
                selected = tour == t,
                onClick = { onSelect(t) },
                shape = SegmentedButtonDefaults.itemShape(index, Tour.entries.size),
                icon = {}, // no selected checkmark
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = accent,
                    activeContentColor = Color.White,
                    activeBorderColor = accent,
                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text(t.label, fontWeight = if (tour == t) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

/** Glanceable "This week" home card: the tournaments being played. */
@Composable
private fun ThisWeekCard(week: ThisWeek?, tour: Tour, onTournamentClick: (Tournament) -> Unit) {
    if (week == null) return
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(TennisTokens.tourGradient(tour)))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("This week", color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                week.weekLabel,
                color = HeroMuted,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(Modifier.height(8.dp))
        if (week.tournaments.isEmpty()) {
            Text(
                "No ${tour.label} tournaments on this week.",
                color = HeroMuted,
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            WeekTournamentStrip(week.tournaments, tour, onTournamentClick)
        }
    }
}

/** Muted text on the hero gradient, which is the same in both themes. */
private val HeroMuted = Color.White.copy(alpha = 0.85f)

/**
 * One tournament fills the width; several scroll past in a loop when they don't fit.
 *
 * The loop moves the chips themselves. basicMarquee only shifts where they are drawn, leaving their
 * touch targets behind, so taps would open the wrong tournament.
 */
@Composable
private fun WeekTournamentStrip(tournaments: List<Tournament>, tour: Tour, onClick: (Tournament) -> Unit) {
    if (tournaments.size == 1) {
        WeekChip(tournaments[0], tour, { onClick(tournaments[0]) }, Modifier.fillMaxWidth())
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth().clipToBounds()) {
        val loopWidth = (WEEK_CHIP_WIDTH + WEEK_CHIP_GAP) * tournaments.size
        val overflows = loopWidth - WEEK_CHIP_GAP > maxWidth
        val loopPx = with(LocalDensity.current) { loopWidth.toPx() }
        val offset = remember(tournaments) { Animatable(0f) }
        LaunchedEffect(offset, overflows, loopPx) {
            offset.snapTo(0f)
            if (!overflows) return@LaunchedEffect
            val duration = (loopWidth.value / WEEK_STRIP_DP_PER_SECOND * 1000).toInt()
            // Runs even with system animations off: it's the only way to see the later chips.
            withContext(UnscaledMotion) {
                while (true) {
                    delay(WEEK_STRIP_PAUSE)
                    offset.animateTo(loopPx, tween(duration, easing = LinearEasing))
                    offset.snapTo(0f)
                }
            }
        }
        Row(
            Modifier
                .offset { IntOffset(-offset.value.roundToInt(), 0) }
                .wrapContentWidth(Alignment.Start, unbounded = true),
            horizontalArrangement = Arrangement.spacedBy(WEEK_CHIP_GAP),
        ) {
            tournaments.forEach { WeekChip(it, tour, { onClick(it) }, Modifier.width(WEEK_CHIP_WIDTH)) }
            // A second copy follows on to close the loop; screen readers only need the first.
            if (overflows) {
                tournaments.forEach {
                    WeekChip(it, tour, { onClick(it) }, Modifier.width(WEEK_CHIP_WIDTH).clearAndSetSemantics {})
                }
            }
        }
    }
}

private val WEEK_CHIP_WIDTH = 190.dp
private val WEEK_CHIP_GAP = 8.dp
private const val WEEK_STRIP_DP_PER_SECOND = 30f
private val WEEK_STRIP_PAUSE = 1_200.milliseconds

private object UnscaledMotion : MotionDurationScale {
    override val scaleFactor = 1f
}

@Composable
private fun WeekChip(t: Tournament, tour: Tour, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tier = tierAccent(t.level)
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClickLabel = "Show details", role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(tier).border(1.5.dp, Color.White, CircleShape))
            Spacer(Modifier.width(6.dp))
            Text(
                t.name,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            "${TennisTokens.levelLabel(t.level, tour)} · ${t.surfaceEnum?.label ?: t.surface}",
            style = MaterialTheme.typography.labelSmall,
            color = HeroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            t.location.substringBefore(",").trim(),
            style = MaterialTheme.typography.labelSmall,
            color = HeroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MonthNav(
    month: YearMonth,
    accent: Color,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onMonthPicker: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev, enabled = canGoPrev) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            month.format(MONTH_YEAR),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                // Tap or long-press to jump to any month in the season.
                .combinedClickable(onClick = onMonthPicker, onLongClick = onMonthPicker)
                .padding(vertical = 6.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        TextButton(onClick = onToday) { Text("Today", color = accent, fontWeight = FontWeight.SemiBold) }
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
    }
}

@Composable
private fun MonthPickerDialog(
    current: YearMonth,
    min: YearMonth,
    max: YearMonth,
    accent: Color,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    val years = CalendarBounds.years(min, max)
    var yearIndex by remember { mutableIntStateOf(years.indexOf(current.year).coerceAtLeast(0)) }
    val selectedYear = years[yearIndex]
    val months = CalendarBounds.monthsInYear(selectedYear, min, max)
    var monthIndex by remember { mutableIntStateOf(months.indexOf(current).coerceAtLeast(0)) }
    val safeMonthIndex = monthIndex.coerceIn(0, months.lastIndex)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 12.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                // Month reel — recreated when the year changes so it re-centers.
                key(selectedYear) {
                    WheelPicker(
                        items = months.map { it.month.getDisplayName(TextStyle.FULL, LocalLocale.current.platformLocale) },
                        initialIndex = safeMonthIndex,
                        accent = accent,
                        onSettled = { monthIndex = it },
                        modifier = Modifier.weight(1.4f),
                    )
                }
                // Year reel.
                WheelPicker(
                    items = years.map { it.toString() },
                    initialIndex = yearIndex,
                    accent = accent,
                    onSettled = { yearIndex = it },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                TextButton(onClick = { onSelect(months[safeMonthIndex]) }) {
                    Text("Done", color = accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** iOS-style spinning reel: the selected value sits in the center band, neighbors peek and fade. */
@Composable
private fun WheelPicker(
    items: List<String>,
    initialIndex: Int,
    accent: Color,
    onSettled: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val itemHeight = 44.dp
    val state = rememberLazyListState()
    val fling = rememberSnapFlingBehavior(state)

    LaunchedEffect(Unit) { state.scrollToItem(initialIndex.coerceIn(0, items.lastIndex)) }

    val centerIndex by remember {
        derivedStateOf {
            val info = state.layoutInfo
            if (info.visibleItemsInfo.isEmpty()) {
                initialIndex.coerceIn(0, items.lastIndex)
            } else {
                val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                info.visibleItemsInfo.minByOrNull { kotlin.math.abs((it.offset + it.size / 2f) - mid) }!!.index
            }
        }
    }
    // Report only after a real scroll gesture settles (ignore the initial false state).
    LaunchedEffect(state) {
        var wasScrolling = false
        snapshotFlow { state.isScrollInProgress }.collect { scrolling ->
            if (wasScrolling && !scrolling) onSettled(centerIndex)
            wasScrolling = scrolling
        }
    }

    Box(
        modifier.height(itemHeight * 3),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.12f)),
        )
        LazyColumn(
            state = state,
            flingBehavior = fling,
            contentPadding = PaddingValues(vertical = itemHeight),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(items) { i, label ->
                val selected = i == centerIndex
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        modifier = Modifier.alpha(if (selected) 1f else 0.4f),
                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActions(onOpen: (Overlay) -> Unit) {
    val scroll = rememberScrollState()
    ScrollHintOnce(scroll)
    val startFade by animateFloatAsState(if (scroll.canScrollBackward) 1f else 0f, label = "startFade")
    val endFade by animateFloatAsState(if (scroll.canScrollForward) 1f else 0f, label = "endFade")
    // The chips overflow on most phones, and the last one can start exactly at the edge, so a
    // fade + chevron marks "more this way" (the chevron also scrolls there) and the left edge
    // fades once scrolled. Both only show while there's content in that direction.
    Box(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Row(
            Modifier
                .fillMaxWidth()
                .fadingEdges(startFade = { startFade }, endFade = { endFade })
                .horizontalScroll(scroll),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ActionChip("Race to Finals", Icons.Outlined.Flag, tierAccent(1000)) { onOpen(Overlay.RACE) }
            ActionChip("Player Stats", Icons.Default.Leaderboard, surfaceAccent(Surface.GRASS)) { onOpen(Overlay.STATS) }
            ActionChip("Rankings", Icons.AutoMirrored.Filled.TrendingUp, tierAccent(2000)) { onOpen(Overlay.RANKINGS) }
            ActionChip("Month Results", Icons.Default.CalendarMonth, tierAccent(Tournament.TEAM_LEVEL)) { onOpen(Overlay.MONTH) }
        }
        val scope = rememberCoroutineScope()
        AnimatedVisibility(
            visible = scroll.canScrollForward,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
        ) {
            // Taps on a chip showing through the fade still reach that chip; only the chevron at
            // the very edge scrolls the row.
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(28.dp)
                    .clickable(onClickLabel = "Show more actions") {
                        scope.launch { scroll.animateScrollTo(scroll.maxValue) }
                    },
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "More actions",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * Fades the content itself out at either edge (rather than painting a color over it), so whatever is
 * behind shows through. Each fade runs from 0 (off) to 1; the last 28dp at the end is fully clear.
 */
private fun Modifier.fadingEdges(startFade: () -> Float, endFade: () -> Float): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val startWidth = 24.dp.toPx()
        val endWidth = 56.dp.toPx()
        val startEdge = Color.Black.copy(alpha = 1f - startFade())
        val endEdge = Color.Black.copy(alpha = 1f - endFade())
        drawRect(
            Brush.horizontalGradient(listOf(startEdge, Color.Black), startX = 0f, endX = startWidth),
            blendMode = BlendMode.DstIn,
        )
        drawRect(
            Brush.horizontalGradient(
                listOf(Color.Black, endEdge, endEdge),
                startX = size.width - endWidth,
                endX = size.width,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/**
 * The first time the chips overflow after install, slide them a little and back so it's obvious
 * the row scrolls. Remembered in SharedPreferences so it never repeats.
 */
@Composable
private fun ScrollHintOnce(scroll: ScrollState) {
    val context = LocalContext.current
    val nudgePx = with(LocalDensity.current) { 72.dp.roundToPx() }
    LaunchedEffect(Unit) {
        // Prefs are read from disk on first access; keep that off the main thread.
        val prefs = withContext(Dispatchers.IO) {
            context.getSharedPreferences(UI_HINTS_PREFS, Context.MODE_PRIVATE).also {
                it.getBoolean(KEY_CHIPS_HINTED, false) // warm the in-memory copy
            }
        }
        if (prefs.getBoolean(KEY_CHIPS_HINTED, false)) return@LaunchedEffect
        // Wait for layout to report overflow; if everything fits, there's nothing to hint.
        val max = withTimeoutOrNull(3_000.milliseconds) { snapshotFlow { scroll.maxValue }.first { it > 0 } }
            ?: return@LaunchedEffect
        delay(700.milliseconds) // let the screen settle so the motion reads as a hint, not a glitch
        // Record it before animating: a swipe that interrupts the hint shouldn't make it replay on
        // every launch, and a user who already scrolled has found the row on their own.
        prefs.edit { putBoolean(KEY_CHIPS_HINTED, true) }
        if (scroll.value != 0 || scroll.isScrollInProgress) return@LaunchedEffect
        scroll.animateScrollTo(minOf(nudgePx, max), tween(450))
        delay(250.milliseconds)
        scroll.animateScrollTo(0, tween(450))
    }
}

private const val UI_HINTS_PREFS = "ui_hints"
private const val KEY_CHIPS_HINTED = "quick_actions_scroll_hinted"

@Composable
private fun ActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        shape = CircleShape,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = accent.copy(alpha = 0.18f).compositeOver(MaterialTheme.colorScheme.surface),
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(AssistChipDefaults.IconSize),
            )
        },
    )
}

@Composable
private fun OfflineBanner(onRetry: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onRetry)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            "⚠ Offline — showing cached data · tap to retry",
            style = MaterialTheme.typography.labelMedium,
            color = tierAccent(1000),
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(error: DataError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val message = when (error) {
        DataError.NO_CONNECTION_NO_CACHE -> "No connection and no cached data yet.\nConnect and retry."
        DataError.SERVER -> "The server returned an error."
        DataError.SERIALIZATION -> "Could not read the data."
        DataError.UNKNOWN -> "Something went wrong."
    }
    Column(
        modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onRetry) { Text("Retry") }
    }
}
