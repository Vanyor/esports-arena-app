package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.EsportsGame
import com.example.model.TournamentMatch
import com.example.ui.theme.ArenaTheme

@Composable
fun TournamentMatchCard(
    match: TournamentMatch,
    onJoinClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val countdownMillis = rememberMatchCountdownMillis(match)
    val isEffectiveLive = !match.isCompleted && (match.isLive || (countdownMillis != null && countdownMillis <= 0L))
    val gameAccent = if (match.game == EsportsGame.FREE_FIRE) {
        extended.freeFireAccent
    } else {
        extended.bgmiAccent
    }
    val gameContainer = if (match.game == EsportsGame.FREE_FIRE) {
        extended.freeFireContainer
    } else {
        extended.bgmiContainer
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (match.isJoined) {
                extended.emeraldSuccess.copy(alpha = 0.55f)
            } else {
                extended.cardBorder
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top badges: Game / Mode / Map + Time & Date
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
                        color = gameContainer,
                    ) {
                        Text(
                            text = "${match.game.shortTag} • ${strings.modeLabel(match.mode).uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = gameAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extended.cardSurfaceElevated,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = match.mapName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    if (isEffectiveLive) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = extended.emeraldSuccess.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = strings.statusLive,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = extended.emeraldSuccess,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else if (match.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = extended.victoryGold.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = strings.statusCompleted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = extended.victoryGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Match Schedule",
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

            Spacer(modifier = Modifier.height(12.dp))

            // Match Title + Perspective Tag
            Text(
                text = match.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = strings.perspectiveMapFormat(match.perspective, match.mapName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3-column Metric Strip: Prize Pool | Entry Fee | Per Kill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricItem(
                        label = strings.prizePoolLabel,
                        value = formatInr(match.prizePoolInr),
                        valueColor = extended.victoryGold,
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDividerLine()
                    MetricItem(
                        label = strings.entryFeeLabel,
                        value = if (match.entryFeeInr == 0) strings.freeLabel else formatInr(match.entryFeeInr),
                        valueColor = if (match.entryFeeInr == 0) {
                            extended.emeraldSuccess
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.weight(1f),
                    )
                    VerticalDividerLine()
                    MetricItem(
                        label = strings.perKillLabel,
                        value = formatInr(match.perKillInr),
                        valueColor = gameAccent,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (match.hasWinnerDeclared) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extended.victoryGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("winner_declared_badge_${match.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                modifier = Modifier.size(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = "Winner Declared",
                                        tint = extended.victoryGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = strings.winnerDeclaredLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extended.victoryGold,
                                )
                                Text(
                                    text = match.displayWinnerName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("winner_name_${match.id}"),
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
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = extended.emeraldSuccess,
                                modifier = Modifier.testTag("winner_prize_${match.id}"),
                            )
                        }
                    }
                }
            } else if (match.isJoined) {
                val playerUidDisplay = match.registeredInGameId?.takeIf { it.isNotBlank() }
                    ?: match.registeredIgn?.takeIf { it.isNotBlank() }
                    ?: "UID"
                val adminDisplayName = match.adminInGameName.ifBlank { "Esports Arena Host" }
                val adminDisplayId = match.adminInGameId.ifBlank { "TBA" }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extended.emeraldSuccess.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, extended.emeraldSuccess.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_invite_card_${match.id}"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MailOutline,
                                    contentDescription = strings.registeredDirectInvite,
                                    tint = extended.emeraldSuccess,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (isEffectiveLive) strings.liveRoomInviteActive else strings.registeredDirectInvite,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extended.emeraldSuccess,
                                )
                            }
                            match.slotNumber?.let { slot ->
                                Text(
                                    text = strings.slotNumberFormat(slot),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = extended.emeraldSuccess,
                                )
                            }
                        }

                        Text(
                            text = strings.registeredStayOnlineMessage(playerUidDisplay),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.acceptInviteFromFormat(adminDisplayName),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.adminUidFormat(adminDisplayId),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extended.victoryGold,
                                    modifier = Modifier.testTag("match_admin_uid_${match.id}"),
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extended.cardSurfaceElevated,
                    border = BorderStroke(1.dp, extended.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_invite_info_${match.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MailOutline,
                                contentDescription = strings.directInGameInviteHint,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.directInGameInviteHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (match.hasAdminHostInfo) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.hostFormat(match.adminInGameName.ifBlank { match.adminInGameId }),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = extended.victoryGold,
                            )
                        }
                    }
                }
            }

            if (!match.isCompleted && (countdownMillis != null || isEffectiveLive)) {
                Spacer(modifier = Modifier.height(10.dp))
                MatchCountdownBanner(
                    match = match,
                    remainingMillis = countdownMillis,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Slots Progress + Join CTA Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = "Slots",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${match.filledSlots}/${match.totalSlots}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = when {
                                match.isFull -> strings.roomFull
                                match.spotsLeft <= 12 -> strings.onlySpotsLeftFormat(match.spotsLeft)
                                else -> strings.spotsLeftFormat(match.spotsLeft)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (match.spotsLeft <= 12 && !match.isFull) {
                                extended.freeFireAccent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { match.fillRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (match.isJoined) extended.emeraldSuccess else gameAccent,
                        trackColor = extended.cardSurfaceElevated,
                        strokeCap = StrokeCap.Round,
                    )
                }

                when {
                    match.isJoined -> {
                        OutlinedButton(
                            onClick = onJoinClick,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, extended.emeraldSuccess),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("join_now_button_${match.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = strings.joinedCta,
                                tint = extended.emeraldSuccess,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.joinedCta,
                                style = MaterialTheme.typography.labelLarge,
                                color = extended.emeraldSuccess,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                    match.isCompleted -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("join_now_button_${match.id}"),
                        ) {
                            Text(
                                text = strings.endedCta,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                    isEffectiveLive -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("join_now_button_${match.id}"),
                        ) {
                            Text(
                                text = strings.matchLiveCta,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                    match.isFull -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("join_now_button_${match.id}"),
                        ) {
                            Text(
                                text = strings.fullCta,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                    else -> {
                        Button(
                            onClick = onJoinClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = gameAccent,
                                contentColor = if (match.game == EsportsGame.FREE_FIRE) {
                                    MaterialTheme.colorScheme.onSecondary
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("join_now_button_${match.id}"),
                        ) {
                            Text(
                                text = strings.joinMatchCta,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
    }
}

@Composable
private fun VerticalDividerLine() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(32.dp)
            .background(ArenaTheme.extended.cardBorder)
    )
}
