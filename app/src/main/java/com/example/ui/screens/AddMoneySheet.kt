package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.ArenaLocalization
import com.example.ui.components.formatInr
import com.example.ui.theme.ArenaTheme
import com.example.wallet.UpiAppOption
import com.example.wallet.UpiCallbackResult
import com.example.wallet.UpiLaunchOutcome
import com.example.wallet.UpiPaymentHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoneySheet(
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSubmitDeposit: (amountInr: Int, transactionId: String, qrCodeUrl: String?) -> Unit,
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val extended = ArenaTheme.extended
    val strings = ArenaLocalization.strings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val merchantVpa = remember(context) { context.getString(R.string.upi_merchant_vpa) }

    var amountText by remember { mutableStateOf("100") }
    var utrText by remember { mutableStateOf("") }
    var selectedUpiApp by remember { mutableStateOf(UpiAppOption.ANY_UPI) }
    var activeTxnRef by remember { mutableStateOf("") }
    var capturedUpiUri by remember { mutableStateOf<String?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessFeedback by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toIntOrNull() ?: 0
    val isAmountValid = parsedAmount in UpiPaymentHelper.MIN_DEPOSIT_INR..UpiPaymentHelper.MAX_DEPOSIT_INR
    val cleanUtr = utrText.trim()
    val isUtrValid = cleanUtr.length in 3..100

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { activityResult ->
        val callbackResult = UpiPaymentHelper.parseUpiResponse(
            data = activityResult.data,
            expectedTxnRef = activeTxnRef,
        )
        when (callbackResult) {
            is UpiCallbackResult.Success -> {
                val detectedTxnId = callbackResult.upiTxnId
                    ?: callbackResult.approvalRefNo
                    ?: callbackResult.txnRef
                utrText = detectedTxnId.take(100)
                isSuccessFeedback = true
                feedbackMessage = strings.upiSuccessDetectedMsg
            }
            is UpiCallbackResult.Pending -> {
                isSuccessFeedback = false
                feedbackMessage = strings.upiPendingMsgFormat(callbackResult.message)
            }
            is UpiCallbackResult.Failed -> {
                isSuccessFeedback = false
                feedbackMessage = callbackResult.reason
            }
            UpiCallbackResult.Cancelled -> {
                isSuccessFeedback = false
                feedbackMessage = strings.upiCancelledMsg
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = "Add Money via UPI",
                        tint = extended.emeraldSuccess,
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text(
                            text = strings.addMoneySheetTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.addMoneySheetSubtitleFormat(merchantVpa),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(merchantVpa))
                        isSuccessFeedback = true
                        feedbackMessage = strings.copiedUpiIdToastFormat(merchantVpa)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("copy_merchant_upi_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = strings.copiedUpiIdToastFormat(merchantVpa),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(50, 100, 250, 500, 1000).forEach { preset ->
                    FilterChip(
                        selected = amountText == preset.toString(),
                        onClick = {
                            amountText = preset.toString()
                            feedbackMessage = null
                        },
                        label = { Text("₹$preset") },
                        modifier = Modifier.testTag("deposit_chip_$preset"),
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(6)
                    feedbackMessage = null
                },
                label = { Text(strings.depositAmountLabel) },
                supportingText = {
                    Text(strings.depositLimitsFormat(UpiPaymentHelper.MIN_DEPOSIT_INR, formatInr(UpiPaymentHelper.MAX_DEPOSIT_INR)))
                },
                isError = amountText.isNotEmpty() && !isAmountValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_amount_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.payViaUpiOptional,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UpiAppOption.entries.forEach { option ->
                        FilterChip(
                            selected = selectedUpiApp == option,
                            onClick = {
                                selectedUpiApp = option
                                feedbackMessage = null
                            },
                            label = { Text(option.displayName) },
                            modifier = Modifier.testTag("upi_app_${option.name.lowercase()}"),
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val txnRef = UpiPaymentHelper.generateTransactionRef()
                        activeTxnRef = txnRef
                        val upiUri = UpiPaymentHelper.buildUpiPaymentUri(
                            context = context,
                            amountInr = parsedAmount,
                            txnRef = txnRef,
                        )
                        capturedUpiUri = upiUri.toString()
                        feedbackMessage = null
                        when (
                            val outcome = UpiPaymentHelper.launchUpiPayment(
                                context = context,
                                uri = upiUri,
                                amountInr = parsedAmount,
                                appOption = selectedUpiApp,
                                merchantVpa = merchantVpa,
                                launchIntent = { intent -> upiLauncher.launch(intent) },
                            )
                        ) {
                            UpiLaunchOutcome.Launched -> Unit
                            is UpiLaunchOutcome.LaunchedFallback -> {
                                isSuccessFeedback = true
                                feedbackMessage = outcome.message
                            }
                            is UpiLaunchOutcome.NoUpiAppFound -> {
                                isSuccessFeedback = false
                                feedbackMessage = outcome.message
                            }
                        }
                    },
                    enabled = isAmountValid && !isProcessing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("launch_upi_pay_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInNew,
                        contentDescription = "Open UPI App",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAmountValid) {
                            strings.payViaSelectedAppFormat(formatInr(parsedAmount), selectedUpiApp.displayName)
                        } else {
                            strings.enterValidAmountLaunchUpi
                        },
                        maxLines = 1,
                    )
                }
            }

            OutlinedTextField(
                value = utrText,
                onValueChange = { input ->
                    utrText = input.take(100)
                    feedbackMessage = null
                },
                label = { Text(strings.utrFieldLabel) },
                placeholder = { Text("e.g. 412345678901") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.ReceiptLong,
                        contentDescription = strings.utrFieldLabel,
                    )
                },
                supportingText = {
                    Text(strings.utrSupportingText)
                },
                isError = utrText.isNotEmpty() && !isUtrValid,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deposit_utr_input"),
            )

            if (feedbackMessage != null) {
                val containerColor = if (isSuccessFeedback) {
                    extended.emeraldContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                }
                val borderColor = if (isSuccessFeedback) {
                    extended.emeraldSuccess.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                }
                val iconTint = if (isSuccessFeedback) {
                    extended.emeraldSuccess
                } else {
                    MaterialTheme.colorScheme.error
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isSuccessFeedback) {
                                Icons.Filled.CheckCircle
                            } else {
                                Icons.Filled.ErrorOutline
                            },
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = feedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extended.victoryGold.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, extended.victoryGold.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.HourglassTop,
                        contentDescription = strings.statusPendingApproval,
                        tint = extended.victoryGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = strings.depositPendingInfoNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = {
                    onSubmitDeposit(parsedAmount, cleanUtr, capturedUpiUri)
                },
                enabled = isAmountValid && isUtrValid && !isProcessing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extended.emeraldSuccess,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_deposit_request_button"),
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = strings.submitDepositRequest,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.submitDepositRequest,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
