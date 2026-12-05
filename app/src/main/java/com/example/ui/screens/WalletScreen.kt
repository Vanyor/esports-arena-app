package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.ArenaLocalization
import com.example.model.PaymentRecord
import com.example.model.WalletSummary
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.model.totalApprovedWithdrawnInr
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    walletSummary: WalletSummary,
    transactions: List<WalletTransaction>,
    withdrawalRequests: List<WithdrawalRequest>,
    payments: List<PaymentRecord>,
    isBlocked: Boolean = false,
    isProcessingWalletAction: Boolean,
    onSubmitDeposit: (amountInr: Int, transactionId: String, qrCodeUrl: String?, onSubmitted: () -> Unit) -> Unit,
    onWithdrawWinnings: (amountInr: Int, upiId: String, onSubmitted: () -> Unit) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    var showAddMoneySheet by remember { mutableStateOf(false) }
    var showWithdrawScreen by rememberSaveable { mutableStateOf(false) }
    var showWithdrawalHistoryScreen by rememberSaveable { mutableStateOf(false) }
    var withdrawalSubmissionNonce by remember { mutableStateOf(0) }

    if (showWithdrawScreen && !isBlocked) {
        WithdrawScreen(
            winningsBalanceInr = walletSummary.winningsBalanceInr,
            availableBalanceInr = walletSummary.totalBalanceInr,
            withdrawalRequests = withdrawalRequests,
            isProcessing = isProcessingWalletAction,
            submissionSuccessNonce = withdrawalSubmissionNonce,
            onSubmitWithdrawal = { amount, upi ->
                onWithdrawWinnings(amount, upi) {
                    withdrawalSubmissionNonce++
                }
            },
            onBack = { showWithdrawScreen = false },
            modifier = modifier,
        )
        return
    }

    if (showWithdrawalHistoryScreen) {
        WithdrawalHistoryScreen(
            withdrawalRequests = withdrawalRequests,
            isBlocked = isBlocked,
            onRequestWithdrawal = {
                showWithdrawalHistoryScreen = false
                if (!isBlocked) showWithdrawScreen = true
            },
            onBack = { showWithdrawalHistoryScreen = false },
            modifier = modifier,
        )
        return
    }

    BackHandler { onBackToHome() }

    val pendingDeposits = remember(payments) {
        payments.filter { it.verificationStatus.equals("pending", ignoreCase = true) }
    }
    val pendingWithdrawals = remember(withdrawalRequests) {
        withdrawalRequests.filter { it.status.equals("pending", ignoreCase = true) }
    }
    val totalWithdrawnInr = remember(withdrawalRequests) {
        withdrawalRequests.totalApprovedWithdrawnInr()
    }
    val approvedWithdrawalCount = remember(withdrawalRequests) {
        withdrawalRequests.count { it.status.trim().equals("approved", ignoreCase = true) }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("wallet_screen_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "wallet_hero") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, extended.emeraldSuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        extended.emeraldContainer.copy(alpha = 0.55f),
                                        MaterialTheme.colorScheme.surface,
                                    )
                                )
                            )
                            .padding(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = "Arena Wallet",
                                tint = extended.emeraldSuccess,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.currentBalanceHeader,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = formatInr(walletSummary.totalBalanceInr),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = strings.depositedLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatInr(walletSummary.depositBalanceInr),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = strings.winningsLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatInr(walletSummary.winningsBalanceInr),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extended.victoryGold,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extended.emeraldSuccess.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, extended.emeraldSuccess.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showWithdrawalHistoryScreen = true }
                                .testTag("wallet_total_withdrawn_card"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strings.totalWithdrawnLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatInr(totalWithdrawnInr),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = extended.emeraldSuccess,
                                        modifier = Modifier.testTag("wallet_total_withdrawn_value"),
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = strings.approvedViewHistoryFormat(approvedWithdrawalCount),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extended.emeraldSuccess,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = strings.withdrawalHistoryHeader,
                                        tint = extended.emeraldSuccess,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = { if (!isBlocked) showAddMoneySheet = true },
                                enabled = !isBlocked,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extended.emeraldSuccess,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_add_cash_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = strings.addMoneyButton,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.addMoneyButton,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }

                            OutlinedButton(
                                onClick = { if (!isBlocked) showWithdrawScreen = true },
                                enabled = !isBlocked,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_withdraw_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SouthWest,
                                    contentDescription = strings.withdrawButton,
                                    tint = extended.victoryGold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.withdrawButton,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = extended.victoryGold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { showWithdrawalHistoryScreen = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, extended.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("wallet_withdrawal_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = strings.withdrawalHistoryHeader,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.withdrawalHistoryButtonFormat(withdrawalRequests.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (pendingDeposits.isNotEmpty()) {
                item(key = "pending_deposits_banner") {
                    val pendingSum = pendingDeposits.sumOf { it.amount.toInt() }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extended.victoryGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pending_deposits_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = "Pending Admin Approval",
                                tint = extended.victoryGold,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.pendingApprovalCountFormat(pendingDeposits.size),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = strings.pendingDepositNoticeFormat(formatInr(pendingSum)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (pendingWithdrawals.isNotEmpty()) {
                item(key = "pending_withdrawals_banner") {
                    val pendingSum = pendingWithdrawals.sumOf { it.resolvedAmountInr }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extended.victoryGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isBlocked) { showWithdrawScreen = true }
                            .testTag("pending_withdrawals_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = strings.statusPendingApproval,
                                tint = extended.victoryGold,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.pendingPayoutRequestsFormat(pendingWithdrawals.size),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = strings.pendingPayoutTapManageFormat(formatInr(pendingSum)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (payments.isNotEmpty()) {
                item(key = "deposit_requests_header") {
                    Text(
                        text = strings.depositRequestsHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                items(
                    items = payments,
                    key = { "pay_${it.id}" },
                ) { payment ->
                    PaymentRequestRow(payment = payment)
                }
            }

            item(key = "withdrawal_history_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.withdrawalHistoryHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { showWithdrawalHistoryScreen = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wallet_view_all_withdrawals_button"),
                    ) {
                        Text(
                            text = if (withdrawalRequests.isEmpty()) strings.openLabel else strings.viewAllFormat(withdrawalRequests.size),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            if (withdrawalRequests.isEmpty()) {
                item(key = "empty_withdrawals_wallet_card") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_withdrawal_history_card"),
                    ) {
                        Text(
                            text = strings.emptyWithdrawalsWallet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(
                    items = withdrawalRequests,
                    key = { "wd_${it.id}" },
                ) { request ->
                    WithdrawalRequestRow(request = request)
                }
            }

            item(key = "transactions_header") {
                Text(
                    text = strings.recentTransactionsHeader,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (transactions.isEmpty()) {
                item(key = "empty_transactions_card") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.emptyTransactionsWallet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(
                    items = transactions,
                    key = { it.id },
                ) { tx ->
                    TransactionRow(transaction = tx)
                }
            }
        }
    }

    if (showAddMoneySheet && !isBlocked) {
        AddMoneySheet(
            isProcessing = isProcessingWalletAction,
            onDismiss = { showAddMoneySheet = false },
            onSubmitDeposit = { amount, txnId, qrCodeUrl ->
                onSubmitDeposit(amount, txnId, qrCodeUrl) {
                    showAddMoneySheet = false
                }
            },
        )
    }
}

@Composable
private fun PaymentRequestRow(payment: PaymentRecord) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val statusNormalized = payment.verificationStatus.trim().lowercase(Locale.US)
    val (statusLabel, statusColor, statusIcon) = when (statusNormalized) {
        "verified" -> Triple(strings.statusApproved, extended.emeraldSuccess, Icons.Filled.CheckCircle)
        "rejected" -> Triple(strings.statusRejected, MaterialTheme.colorScheme.error, Icons.Filled.Cancel)
        "expired" -> Triple(strings.statusExpired, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Filled.Cancel)
        else -> Triple(strings.statusPendingApproval, extended.victoryGold, Icons.Filled.HourglassTop)
    }
    val formattedDate = remember(payment.createdAt) {
        val date = payment.createdAt?.toDate() ?: Date()
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(date)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payment_request_${payment.id}"),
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
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = statusLabel,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = strings.walletDepositTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.utrSubtitleFormat(payment.transactionId, formattedDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "+${formatInr(payment.amount.toInt())}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = statusColor,
            )
        }
    }
}

@Composable
private fun TransactionRow(transaction: WalletTransaction) {
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val normalizedType = transaction.type.trim().lowercase(Locale.US)
    val isPrizeWinnings = normalizedType in setOf(
        "winnings",
        "prize",
        "match_winnings",
        "match_prize",
        "reward",
        "win",
    )
    val amountColor = when {
        isPrizeWinnings -> extended.victoryGold
        transaction.credit -> extended.emeraldSuccess
        else -> MaterialTheme.colorScheme.error
    }
    val formattedDate = remember(transaction.createdAt) {
        val date = transaction.createdAt?.toDate() ?: Date()
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(date)
    }
    val amountInt = transaction.amountInr.toInt()
    val typeBadgeLabel = when (normalizedType) {
        "deposit" -> strings.badgeDeposit
        "withdrawal" -> strings.badgeWithdrawal
        "match_entry" -> strings.badgeEntry
        "match_refund" -> strings.badgeRefund
        "bonus" -> strings.badgeBonus
        "winnings", "prize", "match_winnings", "match_prize", "reward", "win" -> strings.badgeMatchWinnings
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isPrizeWinnings) extended.victoryGold.copy(alpha = 0.45f) else extended.cardBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_row_${transaction.id}"),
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
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(amountColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when {
                            isPrizeWinnings -> Icons.Filled.EmojiEvents
                            transaction.credit -> Icons.Filled.ArrowDownward
                            else -> Icons.Filled.ArrowUpward
                        },
                        contentDescription = typeBadgeLabel,
                        tint = amountColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isPrizeWinnings && transaction.title == "Transaction") {
                                strings.matchWinningsTitle
                            } else {
                                transaction.title
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (typeBadgeLabel != null) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = amountColor.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = typeBadgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = amountColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = if (transaction.subtitle.isNotBlank()) {
                            "${transaction.subtitle} • $formattedDate"
                        } else if (isPrizeWinnings) {
                            "${strings.matchPrizeWinningsSubtitle} • $formattedDate"
                        } else {
                            formattedDate
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = if (amountInt == 0) {
                    strings.freeLabel
                } else if (transaction.credit) {
                    "+${formatInr(amountInt)}"
                } else {
                    "-${formatInr(amountInt)}"
                },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = amountColor,
            )
        }
    }
}
