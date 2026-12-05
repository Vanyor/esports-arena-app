package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.ArenaLocalization
import com.example.model.WithdrawalRequest
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme
import java.util.Locale

@Composable
fun ProfileSetupDialog(
    initialName: String,
    initialFfUid: String,
    initialBgmiId: String,
    isFirstTimeSetup: Boolean,
    isSaving: Boolean,
    errorMessage: String? = null,
    onSaveProfile: (name: String, ffUid: String, bgmiId: String) -> Unit,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit,
    walletBalanceInr: Int = 0,
    withdrawalRequests: List<WithdrawalRequest> = emptyList(),
) {
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var ffUid by rememberSaveable(initialFfUid) { mutableStateOf(initialFfUid) }
    var bgmiId by rememberSaveable(initialBgmiId) { mutableStateOf(initialBgmiId) }
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val pendingWithdrawals = remember(withdrawalRequests) {
        withdrawalRequests.filter { it.status.equals("pending", ignoreCase = true) }
    }

    Dialog(
        onDismissRequest = { if (!isFirstTimeSetup && !isSaving) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isFirstTimeSetup,
            dismissOnClickOutside = !isFirstTimeSetup,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, extended.cardBorder),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .padding(vertical = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row {
                    Icon(
                        imageVector = Icons.Filled.Badge,
                        contentDescription = strings.playerProfileCd,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isFirstTimeSetup) {
                                strings.completePlayerProfileTitle
                            } else {
                                strings.editProfileSettingsTitle
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.profileSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (!isFirstTimeSetup) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, extended.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_wallet_summary_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccountBalanceWallet,
                                        contentDescription = strings.walletBalanceLabel,
                                        tint = extended.emeraldSuccess,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = strings.walletBalanceLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = formatInr(walletBalanceInr),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extended.emeraldSuccess,
                                )
                            }

                            if (pendingWithdrawals.isNotEmpty()) {
                                val pendingTotal = pendingWithdrawals.sumOf { it.resolvedAmountInr }
                                Text(
                                    text = strings.pendingWithdrawalSummaryFormat(
                                        pendingWithdrawals.size,
                                        formatInr(pendingTotal),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.victoryGold,
                                )
                            } else if (withdrawalRequests.isNotEmpty()) {
                                val latest = withdrawalRequests.first()
                                val statusDisplay = when (latest.status.trim().lowercase(Locale.US)) {
                                    "approved" -> strings.statusApproved
                                    "paid", "completed" -> strings.statusPaid
                                    "rejected" -> strings.statusRejected
                                    else -> strings.statusPendingShort
                                }
                                Text(
                                    text = strings.lastWithdrawalSummaryFormat(
                                        formatInr(latest.resolvedAmountInr),
                                        statusDisplay,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    label = { Text(strings.playerNameLabel) },
                    placeholder = { Text("e.g., Aryan Sharma") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = strings.playerNameLabel)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )

                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { input -> if (input.length <= 20) ffUid = input.filter { it.isDigit() } },
                    label = { Text(strings.freeFireUidLabel) },
                    placeholder = { Text("e.g., 1948273610") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = strings.freeFireUidLabel,
                            tint = extended.freeFireAccent,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_ff_uid_input"),
                )

                OutlinedTextField(
                    value = bgmiId,
                    onValueChange = { input -> if (input.length <= 20) bgmiId = input.filter { it.isDigit() } },
                    label = { Text(strings.bgmiIdLabel) },
                    placeholder = { Text("e.g., 5123498761") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = strings.bgmiIdLabel,
                            tint = extended.bgmiAccent,
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_bgmi_id_input"),
                )

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_error_banner"),
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { onSaveProfile(name, ffUid, bgmiId) },
                    enabled = name.isNotBlank() && (ffUid.isNotBlank() || bgmiId.isNotBlank()) && !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_profile_button"),
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (isFirstTimeSetup) strings.saveAndEnterArena else strings.updateProfile,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                if (!isFirstTimeSetup) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("profile_close_button"),
                    ) {
                        Text(strings.close)
                    }

                    HorizontalDivider(
                        color = extended.cardBorder,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )

                    ProfileSettingsSection(
                        onRequestSignOut = onSignOut,
                        isActionDisabled = isSaving,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = onSignOut,
                            enabled = !isSaving,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_sign_out_button"),
                        ) {
                            Text(
                                text = strings.signOut,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }
}
