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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.ArenaLocalization
import com.example.model.WithdrawalRequest
import com.example.model.totalApprovedWithdrawnInr
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme
import java.util.Locale

private enum class WithdrawalStatusFilter(val tag: String) {
    ALL("all"),
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    ;

    fun localizedLabel(strings: AppStrings): String = when (this) {
        ALL -> strings.filterAll
        PENDING -> strings.filterPending
        APPROVED -> strings.filterApproved
        REJECTED -> strings.filterRejected
    }
}

@Composable
fun WithdrawalHistoryScreen(
    withdrawalRequests: List<WithdrawalRequest>,
    isBlocked: Boolean = false,
    onRequestWithdrawal: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val language = ArenaLocalization.language
    var selectedFilter by rememberSaveable { mutableStateOf(WithdrawalStatusFilter.ALL) }

    val totalWithdrawnInr = remember(withdrawalRequests) {
        withdrawalRequests.totalApprovedWithdrawnInr()
    }
    val pendingCount = remember(withdrawalRequests) {
        withdrawalRequests.count { it.status.trim().equals("pending", ignoreCase = true) }
    }
    val approvedCount = remember(withdrawalRequests) {
        withdrawalRequests.count { it.status.trim().equals("approved", ignoreCase = true) }
    }
    val rejectedCount = remember(withdrawalRequests) {
        withdrawalRequests.count { it.status.trim().equals("rejected", ignoreCase = true) }
    }

    val filteredRequests = remember(withdrawalRequests, selectedFilter) {
        when (selectedFilter) {
            WithdrawalStatusFilter.ALL -> withdrawalRequests
            WithdrawalStatusFilter.PENDING -> withdrawalRequests.filter {
                it.status.trim().equals("pending", ignoreCase = true)
            }
            WithdrawalStatusFilter.APPROVED -> withdrawalRequests.filter {
                it.status.trim().equals("approved", ignoreCase = true)
            }
            WithdrawalStatusFilter.REJECTED -> withdrawalRequests.filter {
                it.status.trim().equals("rejected", ignoreCase = true)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("withdrawal_history_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "history_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("withdrawal_history_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Wallet",
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.withdrawalHistoryHeader,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = strings.withdrawalHistorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "history_total_withdrawn_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, extended.emeraldSuccess.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_total_withdrawn_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        extended.emeraldContainer.copy(alpha = 0.5f),
                                        MaterialTheme.colorScheme.surface,
                                    )
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = strings.totalWithdrawnApprovedHeader,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatInr(totalWithdrawnInr),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = extended.emeraldSuccess,
                                    modifier = Modifier.testTag("history_total_withdrawn_value"),
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = extended.emeraldSuccess.copy(alpha = 0.16f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = strings.approvedCountFormat(approvedCount),
                                        tint = extended.emeraldSuccess,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = strings.approvedCountFormat(approvedCount),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = extended.emeraldSuccess,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StatusCountPill(
                                label = strings.filterPending,
                                count = pendingCount,
                                color = extended.victoryGold,
                                modifier = Modifier.weight(1f),
                            )
                            StatusCountPill(
                                label = strings.filterApproved,
                                count = approvedCount,
                                color = extended.emeraldSuccess,
                                modifier = Modifier.weight(1f),
                            )
                            StatusCountPill(
                                label = strings.filterRejected,
                                count = rejectedCount,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item(key = "history_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WithdrawalStatusFilter.entries.forEach { filter ->
                        val count = when (filter) {
                            WithdrawalStatusFilter.ALL -> withdrawalRequests.size
                            WithdrawalStatusFilter.PENDING -> pendingCount
                            WithdrawalStatusFilter.APPROVED -> approvedCount
                            WithdrawalStatusFilter.REJECTED -> rejectedCount
                        }
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text("${filter.localizedLabel(strings)} ($count)") },
                            modifier = Modifier.testTag("withdrawal_filter_${filter.tag}"),
                        )
                    }
                }
            }

            if (filteredRequests.isEmpty()) {
                item(key = "history_empty_state") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extended.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdrawal_history_empty_state"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = strings.noWithdrawalRequestsYet,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = if (selectedFilter == WithdrawalStatusFilter.ALL) {
                                    strings.noWithdrawalRequestsYet
                                } else {
                                    val filterLabel = selectedFilter.localizedLabel(strings)
                                    val formattedFilter = if (language == AppLanguage.ENGLISH) {
                                        filterLabel.lowercase(Locale.US)
                                    } else {
                                        filterLabel
                                    }
                                    strings.noFilteredWithdrawalsFormat(formattedFilter)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = strings.withdrawalHistoryEmptyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (!isBlocked) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onRequestWithdrawal,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = extended.victoryGold,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("history_request_withdrawal_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SouthWest,
                                        contentDescription = strings.requestWithdrawalCta,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.requestWithdrawalCta)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = filteredRequests,
                    key = { it.id },
                ) { request ->
                    WithdrawalRequestRow(request = request)
                }
            }
        }
    }
}

@Composable
private fun StatusCountPill(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color,
            )
        }
    }
}
