package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.localization.ArenaLocalization
import com.example.model.WithdrawalRequest
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme
import com.example.wallet.UpiPaymentHelper
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WithdrawScreen(
    winningsBalanceInr: Int,
    withdrawalRequests: List<WithdrawalRequest>,
    isProcessing: Boolean,
    onSubmitWithdrawal: (amountInr: Int, upiId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    availableBalanceInr: Int = winningsBalanceInr,
    submissionSuccessNonce: Int = 0,
) {
    BackHandler { onBack() }

    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val minWithdrawal = UpiPaymentHelper.MIN_WITHDRAWAL_INR

    var amountText by rememberSaveable {
        mutableStateOf(
            if (availableBalanceInr >= minWithdrawal) minWithdrawal.toString() else ""
        )
    }
    var upiId by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(submissionSuccessNonce) {
        if (submissionSuccessNonce > 0) {
            upiId = ""
            amountText = if (availableBalanceInr >= minWithdrawal) minWithdrawal.toString() else ""
        }
    }

    val parsedAmount = amountText.toIntOrNull() ?: 0
    val amountError = when {
        amountText.isBlank() -> null
        parsedAmount < minWithdrawal -> strings.minWithdrawalErrorFormat(formatInr(minWithdrawal))
        parsedAmount > availableBalanceInr -> strings.exceedsWalletErrorFormat(formatInr(availableBalanceInr))
        else -> null
    }
    val upiError = when {
        upiId.isBlank() -> null
        !UpiPaymentHelper.isValidUpiId(upiId) -> strings.invalidUpiError
        else -> null
    }

    val canSubmit = !isProcessing &&
        parsedAmount >= minWithdrawal &&
        parsedAmount <= availableBalanceInr &&
        UpiPaymentHelper.isValidUpiId(upiId)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("withdraw_screen_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "withdraw_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("withdraw_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Wallet",
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = strings.withdrawFundsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.withdrawFundsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "winnings_balance_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        extended.victoryGold.copy(alpha = 0.18f),
                                        MaterialTheme.colorScheme.surface,
                                    )
                                )
                            )
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = strings.availableWalletBalanceHeader,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatInr(availableBalanceInr),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = extended.victoryGold,
                                modifier = Modifier.testTag("withdraw_available_balance"),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = strings.minAmountFormat(formatInr(minWithdrawal)),
                                    tint = extended.victoryGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = strings.minAmountFormat(formatInr(minWithdrawal)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "withdraw_form") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, extended.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(50, 100, 250, 500).forEach { preset ->
                                FilterChip(
                                    selected = amountText == preset.toString(),
                                    enabled = availableBalanceInr >= preset,
                                    onClick = { amountText = preset.toString() },
                                    label = { Text("₹$preset") },
                                )
                            }
                            if (availableBalanceInr >= minWithdrawal) {
                                FilterChip(
                                    selected = amountText == availableBalanceInr.toString(),
                                    onClick = { amountText = availableBalanceInr.toString() },
                                    label = { Text(strings.maxLabel) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                amountText = input.filter { it.isDigit() }.take(6)
                            },
                            label = { Text(strings.withdrawalAmountLabel) },
                            supportingText = {
                                Text(
                                    amountError ?: strings.withdrawalAmountHelperFormat(formatInr(minWithdrawal)),
                                )
                            },
                            isError = amountError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_amount_input"),
                        )

                        OutlinedTextField(
                            value = upiId,
                            onValueChange = { upiId = it.trim() },
                            label = { Text(strings.destinationUpiLabel) },
                            placeholder = { Text("username@paytm") },
                            supportingText = {
                                Text(
                                    upiError ?: strings.upiHelperText,
                                )
                            },
                            isError = upiError != null,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdraw_upi_input"),
                        )

                        Button(
                            onClick = { onSubmitWithdrawal(parsedAmount, upiId.trim()) },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extended.victoryGold,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_withdrawal_button"),
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.SouthWest,
                                    contentDescription = "Request Payout",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (parsedAmount >= minWithdrawal) {
                                        strings.requestPayoutFormat(formatInr(parsedAmount))
                                    } else {
                                        strings.submitWithdrawalRequest
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "requests_header") {
                Text(
                    text = strings.withdrawalHistoryHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (withdrawalRequests.isEmpty()) {
                item(key = "empty_withdrawals_card") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.emptyWithdrawalsNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(
                    items = withdrawalRequests,
                    key = { it.id },
                ) { request ->
                    WithdrawalRequestRow(request = request)
                }
            }
        }
    }
}

@Composable
fun WithdrawalRequestRow(request: WithdrawalRequest) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val normalizedStatus = request.status.trim().lowercase(Locale.US)
    val (statusLabel, statusColor, statusIcon) = when (normalizedStatus) {
        "approved" -> Triple(strings.statusApproved, extended.emeraldSuccess, Icons.Filled.CheckCircle)
        "completed", "paid" -> Triple(strings.statusPaid, extended.emeraldSuccess, Icons.Filled.CheckCircle)
        "rejected" -> Triple(strings.statusRejected, MaterialTheme.colorScheme.error, Icons.Filled.Cancel)
        else -> Triple(strings.statusPendingShort, extended.victoryGold, Icons.Filled.HourglassTop)
    }

    val timestampLabel = remember(request.createdAt, request.updatedAt, strings) {
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val createdText = request.createdAt?.toDate()?.let { formatter.format(it) }
        val updatedText = request.updatedAt?.toDate()?.let { formatter.format(it) }
        when {
            createdText != null && updatedText != null && updatedText != createdText ->
                strings.requestedUpdatedFormat(createdText, updatedText)
            createdText != null -> strings.requestedAtFormat(createdText)
            updatedText != null -> strings.updatedAtFormat(updatedText)
            else -> strings.syncingTimestamp
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("withdrawal_request_${request.id}"),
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusLabel,
                            tint = statusColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = strings.upiDestinationFormat(request.upiId.ifBlank { strings.notSpecified }),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = timestampLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = formatInr(request.resolvedAmountInr),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = statusColor,
            )
        }
    }
}
