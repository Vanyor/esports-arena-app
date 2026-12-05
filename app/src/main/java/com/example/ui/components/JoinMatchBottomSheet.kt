package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.EsportsGame
import com.example.model.TournamentMatch
import com.example.ui.theme.ArenaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinMatchBottomSheet(
    match: TournamentMatch,
    walletBalanceInr: Int,
    initialIgn: String,
    initialInGameId: String = "",
    needsAddCash: Boolean,
    isJoining: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmJoin: (inGameName: String, inGameId: String) -> Unit,
    onGoToWallet: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var ignText by rememberSaveable(match.id) { mutableStateOf(initialIgn) }
    var inGameIdText by rememberSaveable(match.id) { mutableStateOf(initialInGameId) }
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val accent = if (match.game == EsportsGame.FREE_FIRE) extended.freeFireAccent else extended.bgmiAccent
    val hasEnoughBalance = walletBalanceInr >= match.entryFeeInr
    val countdownMillis = rememberMatchCountdownMillis(match)

    val isIgnValid = ignText.trim().length >= 2
    val isInGameIdValid = inGameIdText.trim().length >= 2
    val canConfirmJoin = isIgnValid && isInGameIdValid && hasEnoughBalance && !isJoining

    ModalBottomSheet(
        onDismissRequest = { if (!isJoining) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = strings.joinSheetTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${match.game.displayName} • ${match.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = accent,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extended.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryRow(label = strings.mapAndModeLabel, value = "${match.mapName} (${strings.modeLabel(match.mode)})")
                    SummaryRow(label = strings.scheduleLabel, value = match.dateTimeLabel)
                    if (match.hasAdminHostInfo) {
                        val hostLabel = listOfNotNull(
                            match.adminInGameName.takeIf { it.isNotBlank() },
                            match.adminInGameId.takeIf { it.isNotBlank() }?.let { "UID: $it" },
                        ).joinToString(" • ")
                        SummaryRow(label = strings.adminHostLabel, value = hostLabel)
                    }
                    SummaryRow(
                        label = strings.entryFeeLabel,
                        value = if (match.entryFeeInr == 0) strings.freeLabel else formatInr(match.entryFeeInr),
                    )
                    SummaryRow(
                        label = strings.yourWalletLabel,
                        value = formatInr(walletBalanceInr),
                        valueColor = if (hasEnoughBalance) extended.emeraldSuccess else MaterialTheme.colorScheme.error,
                    )
                }
            }

            if (!match.isCompleted && (countdownMillis != null || match.isLive)) {
                Spacer(modifier = Modifier.height(12.dp))
                MatchCountdownBanner(
                    match = match,
                    remainingMillis = countdownMillis,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MailOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = strings.joinInviteReminder,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = ignText,
                onValueChange = { if (it.length <= 30) ignText = it },
                label = { Text(strings.ignFieldLabel) },
                placeholder = { Text(strings.ignPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = strings.ignFieldLabel,
                    )
                },
                isError = ignText.isNotEmpty() && !isIgnValid,
                supportingText = { Text(strings.ignSupportingText) },
                enabled = !isJoining,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ign_input_field"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = inGameIdText,
                onValueChange = { if (it.length <= 30) inGameIdText = it },
                label = { Text(strings.inGameUidFieldLabel) },
                placeholder = {
                    Text(
                        if (match.game == EsportsGame.FREE_FIRE) "e.g., 1948273610" else "e.g., 5123498761"
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = strings.inGameUidFieldLabel,
                    )
                },
                isError = inGameIdText.isNotEmpty() && !isInGameIdValid,
                supportingText = { Text(strings.inGameUidSupportingText) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                enabled = !isJoining,
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ingame_uid_input_field"),
            )

            if (!hasEnoughBalance || needsAddCash) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.insufficientBalanceTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = strings.addAmountToJoinFormat((match.entryFeeInr - walletBalanceInr).coerceAtLeast(10)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onGoToWallet,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("sheet_add_cash_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = strings.addCashButton,
                                modifier = Modifier.padding(end = 4.dp),
                            )
                            Text(strings.addCashButton, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isJoining,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel, maxLines = 1)
                }

                Button(
                    onClick = { onConfirmJoin(ignText, inGameIdText) },
                    enabled = canConfirmJoin,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = if (match.game == EsportsGame.FREE_FIRE) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        },
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_join_button"),
                ) {
                    if (isJoining) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(
                            text = if (match.entryFeeInr == 0) {
                                strings.joinFreeButton
                            } else {
                                strings.payAndJoinButtonFormat(formatInr(match.entryFeeInr))
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
    }
}
