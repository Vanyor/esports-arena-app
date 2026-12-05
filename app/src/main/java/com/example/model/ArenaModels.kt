package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

enum class EsportsGame(val displayName: String, val shortTag: String) {
    FREE_FIRE(displayName = "Free Fire", shortTag = "FF MAX"),
    BGMI(displayName = "BGMI", shortTag = "BGMI");

    companion object {
        fun fromGameType(raw: String): EsportsGame {
            return entries.firstOrNull {
                it.displayName.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            } ?: FREE_FIRE
        }
    }
}

enum class MatchMode(val label: String) {
    SOLO("Solo"),
    DUO("Duo"),
    SQUAD("Squad");

    companion object {
        fun fromLabel(raw: String): MatchMode {
            return entries.firstOrNull {
                it.label.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
            } ?: SOLO
        }
    }
}

enum class BottomNavTab(val label: String) {
    HOME("Home"),
    MY_MATCHES("My Matches"),
    WALLET("Wallet"),
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val ffUid: String = "",
    val bgmiId: String = "",
    val depositedBalance: Long = 0L,
    val winningBalance: Long = 0L,
    val walletBalance: Long? = null,
    val profileCompleted: Boolean = false,
    val fcmToken: String? = null,
    @get:PropertyName("isBlocked")
    @PropertyName("isBlocked")
    val isBlocked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val totalBalanceInr: Int
        get() = (walletBalance ?: (depositedBalance + winningBalance)).toInt().coerceAtLeast(0)
}

@Keep
@IgnoreExtraProperties
data class FirestoreMatch(
    @DocumentId val matchId: String = "",
    val gameType: String = "Free Fire",
    val title: String = "",
    val map: String = "",
    val mode: String = "Solo",
    val perspective: String = "Classic",
    val dateTime: String = "",
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKill: Long = 0L,
    val totalSlots: Long = 48L,
    val filledSlots: Long = 0L,
    val status: String = "upcoming",
    val sortOrder: Long = 0L,
    val winnerId: String = "",
    val winnerName: String = "",
    val winnerPrize: Long = 0L,
    val adminInGameId: String = "",
    val adminInGameName: String = "",
    val matchStartTime: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class JoinedMatchRecord(
    @DocumentId val joinId: String = "",
    val userId: String = "",
    val matchId: String = "",
    val gameType: String = "",
    val matchTitle: String = "",
    val ign: String = "",
    val inGameName: String = "",
    val inGameId: String = "",
    val slotNumber: Long = 0L,
    val entryFeePaid: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null,
) {
    val resolvedInGameName: String get() = inGameName.ifBlank { ign }
    val resolvedInGameId: String get() = inGameId
}

data class TournamentMatch(
    val id: String,
    val game: EsportsGame,
    val title: String,
    val mapName: String,
    val mode: MatchMode,
    val perspective: String,
    val dateTimeLabel: String,
    val entryFeeInr: Int,
    val prizePoolInr: Int,
    val perKillInr: Int,
    val filledSlots: Int,
    val totalSlots: Int,
    val isJoined: Boolean = false,
    val registeredIgn: String? = null,
    val registeredInGameId: String? = null,
    val slotNumber: Int? = null,
    val adminInGameId: String = "",
    val adminInGameName: String = "",
    val status: String = "upcoming",
    val sortOrder: Int = 0,
    val winnerId: String = "",
    val winnerName: String = "",
    val winnerPrizeInr: Int = 0,
    val matchStartTimeMillis: Long? = null,
) {
    val isUpcoming: Boolean get() = status.equals("upcoming", ignoreCase = true)
    val isLive: Boolean get() = status.equals("live", ignoreCase = true)
    val isCompleted: Boolean get() = status.equals("completed", ignoreCase = true)
    val hasWinnerDeclared: Boolean get() = isCompleted && (winnerName.isNotBlank() || winnerId.isNotBlank())
    val displayWinnerName: String get() = winnerName.ifBlank { winnerId }
    val displayWinnerPrizeInr: Int get() = if (winnerPrizeInr > 0) winnerPrizeInr else prizePoolInr
    val hasAdminHostInfo: Boolean get() = adminInGameId.isNotBlank() || adminInGameName.isNotBlank()
    val isFull: Boolean get() = filledSlots >= totalSlots
    val spotsLeft: Int get() = (totalSlots - filledSlots).coerceAtLeast(0)
    val fillRatio: Float get() = if (totalSlots <= 0) 0f else (filledSlots.toFloat() / totalSlots).coerceIn(0f, 1f)
}

fun formatCountdownRemaining(remainingMillis: Long): String {
    val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return if (days > 0L) {
        String.format(java.util.Locale.US, "%dd %02dh %02dm %02ds", days, hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.US, "%02dh %02dm %02ds", hours, minutes, seconds)
    }
}

data class WalletSummary(
    val depositBalanceInr: Int = 0,
    val winningsBalanceInr: Int = 0,
) {
    val totalBalanceInr: Int get() = depositBalanceInr + winningsBalanceInr
}

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "general",
    val title: String = "",
    val subtitle: String = "",
    val referenceId: String? = null,
    val amountInr: Long = 0L,
    val credit: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val upiId: String = "",
    val amount: Long = 0L,
    val amountInr: Long = 0L,
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedAmountInr: Int
        get() = (if (amount > 0L) amount else amountInr).toInt().coerceAtLeast(0)
}

fun List<WithdrawalRequest>.totalApprovedWithdrawnInr(): Int =
    asSequence()
        .filter { it.status.trim().equals("approved", ignoreCase = true) }
        .sumOf { it.resolvedAmountInr }

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val transactionId: String = "",
    val userId: String = "",
    val amount: Long = 0L,
    val qrCodeUrl: String = "",
    val verificationStatus: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

