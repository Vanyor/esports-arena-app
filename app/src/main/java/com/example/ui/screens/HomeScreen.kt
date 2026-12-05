package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.localization.ArenaLocalization
import com.example.model.EsportsGame
import com.example.model.MatchMode
import com.example.model.TournamentMatch
import com.example.ui.components.GameSelectorTabs
import com.example.ui.components.TournamentMatchCard
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme

@Composable
fun HomeScreen(
    selectedGame: EsportsGame,
    selectedModeFilter: MatchMode?,
    matches: List<TournamentMatch>,
    freeFireCount: Int,
    bgmiCount: Int,
    onSelectGame: (EsportsGame) -> Unit,
    onSelectModeFilter: (MatchMode?) -> Unit,
    onJoinMatchClick: (TournamentMatch) -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean = true,
    onRetryClick: () -> Unit = {},
    completedMatches: List<TournamentMatch> = emptyList(),
) {
    val context = LocalContext.current
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val visibleMatches = if (isOnline) matches else emptyList()
    val visibleCompletedMatches = if (isOnline) completedMatches else emptyList()
    val totalPrizePool = visibleMatches.sumOf { it.prizePoolInr }

    var hasNotificationPermission by rememberSaveable {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasPromptedPermission by rememberSaveable { mutableStateOf(false) }
    var showDeniedBanner by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted
        showDeniedBanner = !granted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotificationPermission &&
            !hasPromptedPermission
        ) {
            hasPromptedPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isTwoColumn = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .testTag("home_match_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "game_tabs") {
                GameSelectorTabs(
                    selectedGame = selectedGame,
                    freeFireCount = freeFireCount,
                    bgmiCount = bgmiCount,
                    selectedModeFilter = selectedModeFilter,
                    onSelectGame = onSelectGame,
                    onSelectModeFilter = onSelectModeFilter,
                )
            }

            item(key = "hero_banner") {
                GameHeroBanner(
                    selectedGame = selectedGame,
                    matchCount = visibleMatches.size,
                    totalPrizePoolInr = totalPrizePool,
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !hasNotificationPermission &&
                showDeniedBanner
            ) {
                item(key = "notification_permission_banner") {
                    NotificationAlertPermissionCard(
                        onAllowClick = {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        onDismissClick = { showDeniedBanner = false },
                    )
                }
            }

            item(key = "section_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.upcomingCustomMatches,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${visibleMatches.size} ${if (visibleMatches.size == 1) strings.roomSingular else strings.roomPlural}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (!isOnline || visibleMatches.isEmpty()) {
                item(key = "no_tournaments_state") {
                    NoTournamentsAvailableCard(
                        selectedGame = selectedGame,
                        selectedModeFilter = selectedModeFilter,
                        isOnline = isOnline,
                        onShowAllModes = { onSelectModeFilter(null) },
                        onRetryClick = onRetryClick,
                    )
                }
            } else if (isTwoColumn) {
                val chunked = visibleMatches.chunked(2)
                items(
                    items = chunked,
                    key = { row -> row.joinToString("_") { it.id } },
                ) { rowMatches ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowMatches.forEach { match ->
                            TournamentMatchCard(
                                match = match,
                                onJoinClick = { onJoinMatchClick(match) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowMatches.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(
                    items = visibleMatches,
                    key = { it.id },
                ) { match ->
                    TournamentMatchCard(
                        match = match,
                        onJoinClick = { onJoinMatchClick(match) },
                    )
                }
            }

            if (visibleCompletedMatches.isNotEmpty()) {
                item(key = "completed_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.completedTournamentsWinners,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${visibleCompletedMatches.size} ${if (visibleCompletedMatches.size == 1) strings.resultSingular else strings.resultPlural}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.victoryGold,
                        )
                    }
                }

                if (isTwoColumn) {
                    val completedChunked = visibleCompletedMatches.chunked(2)
                    items(
                        items = completedChunked,
                        key = { row -> "completed_${row.joinToString("_") { it.id }}" },
                    ) { rowMatches ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowMatches.forEach { match ->
                                TournamentMatchCard(
                                    match = match,
                                    onJoinClick = { onJoinMatchClick(match) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowMatches.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(
                        items = visibleCompletedMatches,
                        key = { "completed_${it.id}" },
                    ) { match ->
                        TournamentMatchCard(
                            match = match,
                            onJoinClick = { onJoinMatchClick(match) },
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun NoTournamentsAvailableCard(
    selectedGame: EsportsGame,
    selectedModeFilter: MatchMode?,
    isOnline: Boolean,
    onShowAllModes: () -> Unit,
    onRetryClick: () -> Unit,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val gameAccent = if (selectedGame == EsportsGame.FREE_FIRE) {
        extended.freeFireAccent
    } else {
        extended.bgmiAccent
    }
    val statusAccent = if (!isOnline) MaterialTheme.colorScheme.error else gameAccent
    val borderColor = if (!isOnline) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    } else {
        extended.cardBorder
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("no_tournaments_state"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            statusAccent.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.surface,
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(statusAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (!isOnline) Icons.Filled.WifiOff else Icons.Filled.EmojiEvents,
                    contentDescription = strings.noTournamentsTitle,
                    tint = statusAccent,
                    modifier = Modifier.size(30.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = statusAccent.copy(alpha = 0.14f),
            ) {
                Text(
                    text = if (!isOnline) {
                        strings.offlineEmptyLobbyTag
                    } else {
                        strings.emptyLobbyTag(selectedGame.shortTag)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = statusAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.noTournamentsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("no_tournaments_title"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    !isOnline -> strings.noTournamentsOfflineBody(selectedGame.displayName)
                    selectedModeFilter != null -> strings.noTournamentsFilteredBody(
                        strings.modeLabel(selectedModeFilter),
                        selectedGame.displayName,
                    )
                    else -> strings.noTournamentsDefaultBody(selectedGame.displayName)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (!isOnline) {
                Button(
                    onClick = onRetryClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("retry_tournaments_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.retryConnection)
                }
            } else if (selectedModeFilter != null) {
                Button(
                    onClick = onShowAllModes,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("show_all_modes_button"),
                ) {
                    Text(strings.showAllModes)
                }
            } else {
                OutlinedButton(
                    onClick = onRetryClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_tournaments_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.refreshMatches)
                }
            }
        }
    }
}

@Composable
private fun GameHeroBanner(
    selectedGame: EsportsGame,
    matchCount: Int,
    totalPrizePoolInr: Int,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val isFreeFire = selectedGame == EsportsGame.FREE_FIRE
    val accent = if (isFreeFire) extended.freeFireAccent else extended.bgmiAccent
    val bannerDrawable = if (isFreeFire) R.drawable.img_banner_freefire else R.drawable.img_banner_bgmi
    val subtitle = if (isFreeFire) {
        "Bermuda • Purgatory • Kalahari • NexTerra"
    } else {
        "Erangel • Livik • Miramar • Sanhok"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp)),
    ) {
        Image(
            painter = painterResource(id = bannerDrawable),
            contentDescription = "${selectedGame.displayName} Tournament Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xDD141822),
                            Color(0x9E141822),
                            Color(0x36141822),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accent.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isFreeFire) strings.freeFireSeries else strings.bgmiSeries,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }

            Column {
                Text(
                    text = if (isFreeFire) strings.freeFireTitle else strings.bgmiTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.openRoomsPrizeSummary(matchCount, formatInr(totalPrizePoolInr)),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = extended.victoryGold,
                )
            }
        }
    }
}

@Composable
private fun NotificationAlertPermissionCard(
    onAllowClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, extended.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_permission_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = strings.enableRoomAlertsTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.enableRoomAlertsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.enableRoomAlertsBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(
                onClick = onDismissClick,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(strings.later)
            }
            Button(
                onClick = onAllowClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("allow_notifications_button"),
            ) {
                Text(strings.allow)
            }
        }
    }
}

