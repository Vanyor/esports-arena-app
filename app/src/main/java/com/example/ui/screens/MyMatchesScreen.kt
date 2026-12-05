package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.EsportsGame
import com.example.model.TournamentMatch
import com.example.ui.components.MatchCountdownBanner
import com.example.ui.components.formatInr
import com.example.ui.components.rememberMatchCountdownMillis
import com.example.ui.theme.ArenaTheme
import java.util.Locale

@Composable
fun MyMatchesScreen(
    joinedMatches: List<TournamentMatch>,
    onLeaveMatch: (String) -> Unit,
    onCopyCredentials: (String) -> Unit,
    onBrowseMatches: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    currentUserId: String = "",
) {
    BackHandler { onBackToHome() }

    val clipboardManager = LocalClipboardManager.current
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (joinedMatches.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(72.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = "No joined matches",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.noJoinedRoomsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.noJoinedRoomsBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBrowseMatches,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("browse_matches_button"),
                ) {
                    Text(strings.browseTournaments)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("my_matches_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "header") {
                    Column {
                        Text(
                            text = strings.myRegisteredRoomsTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.myRegisteredRoomsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                items(
                    items = joinedMatches,
                    key = { it.id },
                ) { match ->
                    val countdownMillis = rememberMatchCountdownMillis(match)
                    val isEffectiveLive = !match.isCompleted && (match.isLive || (countdownMillis != null && countdownMillis <= 0L))
                    val accent = if (match.game == EsportsGame.FREE_FIRE) {
                        extended.freeFireAccent
                    } else {
                        extended.bgmiAccent
                    }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, extended.emeraldSuccess.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.18f),
                                    ) {
                                        Text(
                                            text = "${match.game.displayName} • ${match.mapName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                    val statusColor = when {
                                        isEffectiveLive -> extended.emeraldSuccess
                                        match.isCompleted -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                    val statusText = when {
                                        isEffectiveLive -> strings.statusLive
                                        match.isCompleted -> strings.statusCompleted
                                        else -> match.status.uppercase(Locale.US)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = statusColor.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = strings.scheduleLabel,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = match.dateTimeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = match.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            val displayIgn = match.registeredIgn?.takeIf { it.isNotBlank() } ?: "Player"
                            val displayUid = match.registeredInGameId?.takeIf { it.isNotBlank() }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = extended.emeraldSuccess,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (displayUid != null) {
                                        strings.registeredPlayerUidFormat(displayIgn, displayUid)
                                    } else {
                                        strings.registeredPlayerIgnFormat(displayIgn)
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = extended.emeraldSuccess,
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (match.hasWinnerDeclared) {
                                val isCurrentUserWinner = currentUserId.isNotBlank() &&
                                    match.winnerId == currentUserId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = extended.victoryGold.copy(alpha = 0.14f),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isCurrentUserWinner) {
                                            extended.emeraldSuccess.copy(alpha = 0.75f)
                                        } else {
                                            extended.victoryGold.copy(alpha = 0.65f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("my_match_winner_badge_${match.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = extended.victoryGold.copy(alpha = 0.22f),
                                                modifier = Modifier.size(40.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.EmojiEvents,
                                                        contentDescription = "Winner Declared",
                                                        tint = extended.victoryGold,
                                                        modifier = Modifier.size(22.dp),
                                                    )
                                                }
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = if (isCurrentUserWinner) {
                                                        strings.winnerDeclaredYouWonLabel
                                                    } else {
                                                        strings.winnerDeclaredLabel
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = if (isCurrentUserWinner) {
                                                        extended.emeraldSuccess
                                                    } else {
                                                        extended.victoryGold
                                                    },
                                                )
                                                Text(
                                                    text = match.displayWinnerName,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.testTag("my_match_winner_name_${match.id}"),
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = strings.prizeWonLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = formatInr(match.displayWinnerPrizeInr),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = extended.emeraldSuccess,
                                                modifier = Modifier.testTag("my_match_winner_prize_${match.id}"),
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            if (!match.isCompleted && (countdownMillis != null || isEffectiveLive)) {
                                MatchCountdownBanner(
                                    match = match,
                                    remainingMillis = countdownMillis,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            val playerUidDisplay = match.registeredInGameId?.takeIf { it.isNotBlank() }
                                ?: match.registeredIgn?.takeIf { it.isNotBlank() }
                                ?: "UID"
                            val adminName = match.adminInGameName.ifBlank { "Esports Arena Host" }
                            val adminId = match.adminInGameId
                            val hasAdminId = adminId.isNotBlank() && !adminId.equals("TBA", ignoreCase = true)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isEffectiveLive) {
                                    extended.emeraldSuccess.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    width = if (isEffectiveLive) 1.5.dp else 1.dp,
                                    color = if (isEffectiveLive) {
                                        extended.emeraldSuccess.copy(alpha = 0.7f)
                                    } else {
                                        extended.victoryGold.copy(alpha = 0.5f)
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_invite_lobby_card_${match.id}"),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.MailOutline,
                                                contentDescription = strings.directCustomRoomInvite,
                                                tint = if (isEffectiveLive) extended.emeraldSuccess else extended.victoryGold,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text(
                                                text = if (isEffectiveLive) {
                                                    strings.matchLiveRoomInviteActive
                                                } else {
                                                    strings.directCustomRoomInvite
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = if (isEffectiveLive) extended.emeraldSuccess else extended.victoryGold,
                                            )
                                        }

                                        if (hasAdminId) {
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(adminId))
                                                    onCopyCredentials(strings.adminUidCopiedFormat(adminId))
                                                },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("copy_admin_uid_button_${match.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = strings.adminInGameUidLabel,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = strings.registeredStayOnlineMessage(playerUidDisplay),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.4f)),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = strings.adminInGameNameLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = adminName,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.testTag("admin_ign_value_${match.id}"),
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (hasAdminId) {
                                                    extended.victoryGold.copy(alpha = 0.4f)
                                                } else {
                                                    extended.cardBorder
                                                },
                                            ),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = strings.adminInGameUidLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = if (hasAdminId) adminId else strings.tbaByAdmin,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = if (hasAdminId) {
                                                        extended.victoryGold
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    modifier = Modifier.testTag("admin_uid_value_${match.id}"),
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = strings.acceptInviteFooterFormat(adminName),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.prizePoolSlotFooterFormat(
                                        formatInr(match.prizePoolInr),
                                        match.slotNumber ?: match.filledSlots,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (match.isUpcoming) {
                                    OutlinedButton(
                                        onClick = { onLeaveMatch(match.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("leave_match_button_${match.id}"),
                                    ) {
                                        Text(
                                            text = if (match.entryFeeInr > 0) strings.leaveAndRefund else strings.leaveSlot,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
