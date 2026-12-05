package com.example.wallet

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import com.example.R
import java.util.Locale
import java.util.UUID

enum class UpiAppOption(
    val displayName: String,
    val packageName: String?,
) {
    ANY_UPI("Any UPI App", null),
    GOOGLE_PAY("Google Pay", "com.google.android.apps.nbu.paisa.user"),
    PHONEPE("PhonePe", "com.phonepe.app"),
    PAYTM("Paytm", "net.one97.paytm"),
    BHIM("BHIM", "in.org.npci.upiapp"),
}

sealed interface UpiCallbackResult {
    data class Success(
        val txnRef: String,
        val upiTxnId: String?,
        val approvalRefNo: String?,
    ) : UpiCallbackResult

    data class Pending(val message: String) : UpiCallbackResult
    data class Failed(val reason: String) : UpiCallbackResult
    data object Cancelled : UpiCallbackResult
}

sealed interface UpiLaunchOutcome {
    data object Launched : UpiLaunchOutcome
    data class LaunchedFallback(val message: String) : UpiLaunchOutcome
    data class NoUpiAppFound(val message: String) : UpiLaunchOutcome
}

object UpiPaymentHelper {
    const val MIN_DEPOSIT_INR = 10
    const val MAX_DEPOSIT_INR = 50_000
    const val MIN_WITHDRAWAL_INR = 50
    const val MAX_WITHDRAWAL_INR = 100_000

    private val UPI_ID_REGEX = Regex("^[a-zA-Z0-9._\\-]{2,64}@[a-zA-Z0-9]{2,32}$")

    fun isValidUpiId(upiId: String): Boolean {
        val trimmed = upiId.trim()
        return trimmed.length in 5..100 && UPI_ID_REGEX.matches(trimmed)
    }

    fun generateTransactionRef(): String {
        val randomPart = UUID.randomUUID().toString()
            .replace("-", "")
            .take(8)
            .uppercase(Locale.US)
        return "EA${System.currentTimeMillis()}$randomPart"
    }

    fun buildUpiPaymentUri(
        context: Context,
        amountInr: Int,
        txnRef: String,
        note: String = "Esports Arena Wallet Deposit",
    ): Uri {
        val merchantVpa = context.getString(R.string.upi_merchant_vpa)
        val merchantName = context.getString(R.string.upi_merchant_name)
        val formattedAmount = String.format(Locale.US, "%d.00", amountInr)

        return Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", merchantVpa)
            .appendQueryParameter("pn", merchantName)
            .appendQueryParameter("mc", "7994")
            .appendQueryParameter("tr", txnRef)
            .appendQueryParameter("tn", note)
            .appendQueryParameter("am", formattedAmount)
            .appendQueryParameter("cu", "INR")
            .build()
    }

    fun queryUpiHandlers(
        context: Context,
        uri: Uri,
        packageName: String? = null,
    ): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            if (packageName != null) setPackage(packageName)
        }
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
    }

    fun isUpiAppInstalled(
        context: Context,
        uri: Uri,
        packageName: String? = null,
    ): Boolean = queryUpiHandlers(context, uri, packageName).isNotEmpty()

    fun buildUpiIntent(
        context: Context,
        amountInr: Int,
        txnRef: String,
        appOption: UpiAppOption,
    ): Intent {
        val uri = buildUpiPaymentUri(
            context = context,
            amountInr = amountInr,
            txnRef = txnRef,
        )
        return buildUpiIntentForUri(
            context = context,
            uri = uri,
            amountInr = amountInr,
            appOption = appOption,
        )
    }

    fun buildUpiIntentForUri(
        context: Context,
        uri: Uri,
        amountInr: Int,
        appOption: UpiAppOption,
    ): Intent {
        val baseIntent = Intent(Intent.ACTION_VIEW, uri)
        if (appOption.packageName != null) {
            return baseIntent.apply { setPackage(appOption.packageName) }
        }
        val handlers = queryUpiHandlers(context = context, uri = uri, packageName = null)
        return if (handlers.size > 1) {
            Intent.createChooser(baseIntent, "Pay ₹$amountInr via UPI")
        } else {
            baseIntent
        }
    }

    fun buildBrowserFallbackIntent(uri: Uri): Intent =
        Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }

    fun launchUpiPayment(
        context: Context,
        uri: Uri,
        amountInr: Int,
        appOption: UpiAppOption,
        merchantVpa: String,
        launchIntent: (Intent) -> Unit,
    ): UpiLaunchOutcome {
        val primaryIntent = buildUpiIntentForUri(
            context = context,
            uri = uri,
            amountInr = amountInr,
            appOption = appOption,
        )
        try {
            launchIntent(primaryIntent)
            return UpiLaunchOutcome.Launched
        } catch (_: ActivityNotFoundException) {
            // Fall through to generic UPI / browser fallback below
        } catch (_: SecurityException) {
            // Fall through to generic UPI / browser fallback below
        }

        if (appOption.packageName != null && isUpiAppInstalled(context, uri, packageName = null)) {
            val genericIntent = buildUpiIntentForUri(
                context = context,
                uri = uri,
                amountInr = amountInr,
                appOption = UpiAppOption.ANY_UPI,
            )
            try {
                launchIntent(genericIntent)
                return UpiLaunchOutcome.LaunchedFallback(
                    "${appOption.displayName} is not installed. Opened another available UPI app instead."
                )
            } catch (_: ActivityNotFoundException) {
                // Fall through to browser fallback
            } catch (_: SecurityException) {
                // Fall through to browser fallback
            }
        }

        val browserIntent = buildBrowserFallbackIntent(uri)
        if (browserIntent.resolveActivity(context.packageManager) != null) {
            try {
                launchIntent(browserIntent)
                return UpiLaunchOutcome.LaunchedFallback(
                    "No direct UPI app found. Opened payment link in browser."
                )
            } catch (_: ActivityNotFoundException) {
                // Handled cleanly below
            } catch (_: SecurityException) {
                // Handled cleanly below
            }
        }

        return UpiLaunchOutcome.NoUpiAppFound(
            "No UPI app found on this device. Please install Google Pay, PhonePe, Paytm, or BHIM, or pay ₹$amountInr to $merchantVpa and enter your UTR below."
        )
    }

    fun parseUpiResponse(
        data: Intent?,
        expectedTxnRef: String,
    ): UpiCallbackResult {
        val rawResponse = data?.getStringExtra("response")
            ?: data?.getStringExtra("Response")
            ?: return UpiCallbackResult.Cancelled

        if (rawResponse.isBlank()) {
            return UpiCallbackResult.Cancelled
        }

        val params = rawResponse.split("&")
            .mapNotNull { entry ->
                val idx = entry.indexOf('=')
                if (idx <= 0) null
                else {
                    val key = entry.substring(0, idx).trim().lowercase(Locale.US)
                    val value = Uri.decode(entry.substring(idx + 1).trim())
                    key to value
                }
            }
            .toMap()

        val status = params["status"].orEmpty().uppercase(Locale.US)
        val responseCode = params["responsecode"].orEmpty().trim()
        val txnId = params["txnid"]?.takeIf { it.isNotBlank() }
        val txnRef = params["txnref"]?.takeIf { it.isNotBlank() } ?: expectedTxnRef
        val approvalRef = params["approvalrefno"]?.takeIf { it.isNotBlank() }

        return when {
            status == "SUCCESS" && (responseCode.isEmpty() || responseCode == "00") -> {
                UpiCallbackResult.Success(
                    txnRef = txnRef,
                    upiTxnId = txnId,
                    approvalRefNo = approvalRef,
                )
            }
            status == "SUBMITTED" || status == "PENDING" -> {
                UpiCallbackResult.Pending("Payment submitted and awaiting bank confirmation.")
            }
            status == "FAILURE" || status == "FAILED" -> {
                UpiCallbackResult.Failed("UPI payment failed (code: ${responseCode.ifBlank { "unknown" }}).")
            }
            else -> UpiCallbackResult.Cancelled
        }
    }
}
