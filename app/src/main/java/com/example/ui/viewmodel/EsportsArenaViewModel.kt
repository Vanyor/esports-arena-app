package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ArenaFirestoreRepository
import com.example.data.FirestoreStreamException
import com.example.data.InsufficientBalanceException
import com.example.localization.AppStrings
import com.example.localization.appStringsFor
import com.example.model.BottomNavTab
import com.example.model.EsportsGame
import com.example.model.MatchMode
import com.example.model.PaymentRecord
import com.example.model.TournamentMatch
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.WalletSummary
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.notifications.ArenaNotificationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArenaDashboardData(
    val userProfile: UserProfile? = null,
    val isBlocked: Boolean = false,
    val needsProfileSetup: Boolean = false,
    val isOnline: Boolean = true,
    val selectedGame: EsportsGame = EsportsGame.FREE_FIRE,
    val selectedModeFilter: MatchMode? = null,
    val activeBottomTab: BottomNavTab = BottomNavTab.HOME,
    val allMatches: List<TournamentMatch> = emptyList(),
    val filteredMatches: List<TournamentMatch> = emptyList(),
    val completedMatches: List<TournamentMatch> = emptyList(),
    val joinedMatches: List<TournamentMatch> = emptyList(),
    val freeFireMatchCount: Int = 0,
    val bgmiMatchCount: Int = 0,
    val walletSummary: WalletSummary = WalletSummary(),
    val transactions: List<WalletTransaction> = emptyList(),
    val withdrawalRequests: List<WithdrawalRequest> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val pendingJoinMatch: TournamentMatch? = null,
    val lastUsedIgn: String = "",
    val lastUsedGameId: String = "",
    val snackbarMessage: String? = null,
    val needsAddCashFromJoin: Boolean = false,
    val showProfileEditor: Boolean = false,
    val isSavingProfile: Boolean = false,
    val profileErrorMessage: String? = null,
    val isJoiningMatch: Boolean = false,
    val isProcessingWalletAction: Boolean = false,
)

private data class StreamSnapshot<T>(
    val value: T,
    val isReachable: Boolean = true,
)

private data class WalletAndNetworkSnapshot(
    val transactions: List<WalletTransaction>,
    val withdrawalRequests: List<WithdrawalRequest>,
    val payments: List<PaymentRecord>,
    val isNetworkOnline: Boolean,
)

private data class ArenaSelectionState(
    val selectedGame: EsportsGame = EsportsGame.FREE_FIRE,
    val selectedModeFilter: MatchMode? = null,
    val activeBottomTab: BottomNavTab = BottomNavTab.HOME,
    val pendingJoinMatchId: String? = null,
    val lastUsedIgn: String = "",
    val lastUsedGameId: String = "",
    val snackbarMessage: String? = null,
    val needsAddCashFromJoin: Boolean = false,
    val showProfileEditor: Boolean = false,
    val isSavingProfile: Boolean = false,
    val profileErrorMessage: String? = null,
    val isJoiningMatch: Boolean = false,
    val isProcessingWalletAction: Boolean = false,
)

class EsportsArenaViewModel(
    private val repository: ArenaFirestoreRepository,
    private val currentUserId: String,
    private val currentUserName: String,
    private val currentUserEmail: String,
    private val connectivityFlow: Flow<Boolean> = flowOf(true),
) : ViewModel() {

    private val selectionState = MutableStateFlow(
        ArenaSelectionState(lastUsedIgn = currentUserName)
    )
    private val retryAttempt = MutableStateFlow(0)
    @Volatile
    private var isUserBlocked: Boolean = false

    init {
        if (repository.isConfigured) {
            viewModelScope.launch {
                ArenaNotificationHelper.syncFcmToken(repository)
            }
        }
    }

    private fun <T> Flow<List<T>>.resilientSecondaryList(label: String): Flow<List<T>> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val streamPath = (error as? FirestoreStreamException)?.collectionPath ?: label
            val rootError = firestoreError ?: error
            Log.w(TAG, "Non-fatal Firestore error on $streamPath", rootError)
            val detail = if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                "$label sync blocked by Firestore rules ($streamPath)."
            } else {
                "$label sync issue: ${rootError.localizedMessage ?: "Unavailable"}"
            }
            selectionState.update { current ->
                if (current.snackbarMessage == null) current.copy(snackbarMessage = detail) else current
            }
            emit(emptyList())
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState<ArenaDashboardData>> = retryAttempt
        .flatMapLatest {
            val profileFlow = repository.observeUserProfile(currentUserId)
                .map { StreamSnapshot(value = it, isReachable = true) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError?.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                        emit(StreamSnapshot(value = null, isReachable = false))
                    } else {
                        throw error
                    }
                }
            val matchesFlow = repository.observeMatches(currentUserId)
                .map { StreamSnapshot(value = it, isReachable = true) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError?.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                        emit(StreamSnapshot(value = emptyList(), isReachable = false))
                    } else {
                        throw error
                    }
                }
            val joinedFlow = repository.observeJoinedMatches(currentUserId)
                .resilientSecondaryList("Joined matches")
            val transactionsFlow = repository.observeTransactions(currentUserId)
                .resilientSecondaryList("Wallet transactions")
            val withdrawalsFlow = repository.observeWithdrawalRequests(currentUserId)
                .resilientSecondaryList("Withdrawal requests")
            val paymentsFlow = repository.observePayments(currentUserId)
                .resilientSecondaryList("Payment requests")
            val walletAndNetworkFlow = combine(
                transactionsFlow,
                withdrawalsFlow,
                paymentsFlow,
                connectivityFlow,
            ) { txs, reqs, payments, networkOnline ->
                WalletAndNetworkSnapshot(
                    transactions = txs,
                    withdrawalRequests = reqs,
                    payments = payments,
                    isNetworkOnline = networkOnline,
                )
            }

            combine(
                profileFlow,
                matchesFlow,
                joinedFlow,
                walletAndNetworkFlow,
                selectionState,
            ) { profileSnap, matchesSnap, joinedRecords, walletSnap, selection ->
                val isOnline = walletSnap.isNetworkOnline && profileSnap.isReachable && matchesSnap.isReachable
                val profile = profileSnap.value
                val isBlocked = profile?.isBlocked == true
                isUserBlocked = isBlocked
                val joinedByMatchId = joinedRecords.associateBy { it.matchId }

                val matches = matchesSnap.value.map { fm ->
                    val joined = joinedByMatchId[fm.matchId]
                    TournamentMatch(
                        id = fm.matchId,
                        game = EsportsGame.fromGameType(fm.gameType),
                        title = fm.title,
                        mapName = fm.map,
                        mode = MatchMode.fromLabel(fm.mode),
                        perspective = fm.perspective,
                        dateTimeLabel = fm.dateTime,
                        entryFeeInr = fm.entryFee.toInt(),
                        prizePoolInr = fm.prizePool.toInt(),
                        perKillInr = fm.perKill.toInt(),
                        filledSlots = fm.filledSlots.toInt(),
                        totalSlots = fm.totalSlots.toInt(),
                        isJoined = joined != null,
                        registeredIgn = joined?.resolvedInGameName,
                        registeredInGameId = joined?.resolvedInGameId,
                        slotNumber = joined?.slotNumber?.toInt(),
                        adminInGameId = fm.adminInGameId,
                        adminInGameName = fm.adminInGameName,
                        status = fm.status,
                        sortOrder = fm.sortOrder.toInt(),
                        winnerId = fm.winnerId,
                        winnerName = fm.winnerName,
                        winnerPrizeInr = fm.winnerPrize.toInt(),
                        matchStartTimeMillis = fm.matchStartTime?.toDate()?.time,
                    )
                }

                val activeHomeMatches = if (isOnline) matches.filter { !it.isCompleted } else emptyList()
                val filtered = activeHomeMatches.filter { match ->
                    match.game == selection.selectedGame &&
                        (selection.selectedModeFilter == null || match.mode == selection.selectedModeFilter)
                }
                val completedFiltered = if (isOnline) {
                    matches.filter { match ->
                        match.isCompleted &&
                            match.game == selection.selectedGame &&
                            (selection.selectedModeFilter == null || match.mode == selection.selectedModeFilter)
                    }
                } else {
                    emptyList()
                }
                val joinedMatches = matches.filter { it.isJoined }
                val pendingMatch = if (isBlocked) {
                    null
                } else {
                    selection.pendingJoinMatchId?.let { id ->
                        activeHomeMatches.firstOrNull { it.id == id }
                    }
                }
                val rawDeposit = (profile?.depositedBalance ?: 0L).coerceAtLeast(0L)
                val rawWinning = (profile?.winningBalance ?: 0L).coerceAtLeast(0L)
                val authoritativeWallet = profile?.walletBalance?.coerceAtLeast(0L)
                val (resolvedDeposit, resolvedWinning) = if (
                    authoritativeWallet != null && (rawDeposit + rawWinning) != authoritativeWallet
                ) {
                    val win = minOf(rawWinning, authoritativeWallet)
                    val dep = (authoritativeWallet - win).coerceAtLeast(0L)
                    dep to win
                } else {
                    rawDeposit to rawWinning
                }
                val wallet = WalletSummary(
                    depositBalanceInr = resolvedDeposit.toInt(),
                    winningsBalanceInr = resolvedWinning.toInt(),
                )
                val needsProfileSetup = !isBlocked && isOnline && (profile == null || !profile.profileCompleted)

                ArenaDashboardData(
                    userProfile = profile,
                    isBlocked = isBlocked,
                    needsProfileSetup = needsProfileSetup,
                    isOnline = isOnline,
                    selectedGame = selection.selectedGame,
                    selectedModeFilter = selection.selectedModeFilter,
                    activeBottomTab = selection.activeBottomTab,
                    allMatches = matches,
                    filteredMatches = filtered,
                    completedMatches = completedFiltered,
                    joinedMatches = joinedMatches,
                    freeFireMatchCount = activeHomeMatches.count { it.game == EsportsGame.FREE_FIRE },
                    bgmiMatchCount = activeHomeMatches.count { it.game == EsportsGame.BGMI },
                    walletSummary = wallet,
                    transactions = walletSnap.transactions,
                    withdrawalRequests = walletSnap.withdrawalRequests,
                    payments = walletSnap.payments,
                    pendingJoinMatch = pendingMatch,
                    lastUsedIgn = selection.lastUsedIgn.ifBlank { profile?.name ?: currentUserName },
                    lastUsedGameId = selection.lastUsedGameId.ifBlank {
                        if (pendingMatch?.game == EsportsGame.BGMI) {
                            profile?.bgmiId.orEmpty()
                        } else {
                            profile?.ffUid.orEmpty()
                        }
                    },
                    snackbarMessage = selection.snackbarMessage,
                    needsAddCashFromJoin = selection.needsAddCashFromJoin,
                    showProfileEditor = !isBlocked && selection.showProfileEditor,
                    isSavingProfile = selection.isSavingProfile,
                    profileErrorMessage = selection.profileErrorMessage,
                    isJoiningMatch = selection.isJoiningMatch,
                    isProcessingWalletAction = selection.isProcessingWalletAction,
                )
            }
                .map<ArenaDashboardData, UiState<ArenaDashboardData>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    val streamPath = (error as? FirestoreStreamException)?.collectionPath ?: "Firestore"
                    Log.w(TAG, "Error observing Esports Arena state at $streamPath", rootError)
                    val friendlyMessage = when (firestoreError?.code) {
                        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                            "Permission denied on '$streamPath'. Check your Firestore Security Rules."
                        FirebaseFirestoreException.Code.NOT_FOUND ->
                            "Collection or database '$streamPath' was not found in your Firebase project."
                        else ->
                            "[$streamPath] ${rootError.localizedMessage ?: "Failed to connect to Esports Arena cloud"}"
                    }
                    emit(UiState.Error(friendlyMessage))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    fun retrySync() {
        retryAttempt.update { it + 1 }
    }

    fun selectGame(game: EsportsGame) {
        selectionState.update { it.copy(selectedGame = game) }
    }

    fun selectModeFilter(mode: MatchMode?) {
        selectionState.update { it.copy(selectedModeFilter = mode) }
    }

    fun selectBottomTab(tab: BottomNavTab) {
        selectionState.update {
            it.copy(
                activeBottomTab = tab,
                needsAddCashFromJoin = false,
            )
        }
    }

    private fun currentStrings(): AppStrings = appStringsFor(AppPreferences.languageFlow.value)

    fun openProfileEditor() {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        selectionState.update { it.copy(showProfileEditor = true, profileErrorMessage = null) }
    }

    fun dismissProfileEditor() {
        selectionState.update { it.copy(showProfileEditor = false, profileErrorMessage = null) }
    }

    fun saveUserProfile(name: String, ffUid: String, bgmiId: String) {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        selectionState.update { it.copy(isSavingProfile = true, profileErrorMessage = null) }
        viewModelScope.launch {
            val fcmToken = ArenaNotificationHelper.fetchFcmTokenOrNull()
            val result = repository.saveUserProfile(
                name = name,
                email = currentUserEmail,
                ffUid = ffUid,
                bgmiId = bgmiId,
                fcmToken = fcmToken,
            )
            result.onSuccess {
                selectionState.update {
                    it.copy(
                        isSavingProfile = false,
                        showProfileEditor = false,
                        profileErrorMessage = null,
                        lastUsedIgn = name.trim(),
                        snackbarMessage = currentStrings().profileSyncedAlert,
                    )
                }
            }.onFailure { err ->
                val errorText = err.localizedMessage ?: currentStrings().couldNotSaveProfileAlert
                selectionState.update {
                    it.copy(
                        isSavingProfile = false,
                        profileErrorMessage = errorText,
                        snackbarMessage = errorText,
                    )
                }
            }
        }
    }

    fun openJoinSheet(match: TournamentMatch) {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        if (match.isJoined) {
            selectionState.update { it.copy(activeBottomTab = BottomNavTab.MY_MATCHES) }
            return
        }
        selectionState.update {
            it.copy(
                pendingJoinMatchId = match.id,
                needsAddCashFromJoin = false,
            )
        }
    }

    fun dismissJoinSheet() {
        selectionState.update {
            it.copy(
                pendingJoinMatchId = null,
                needsAddCashFromJoin = false,
                isJoiningMatch = false,
            )
        }
    }

    fun confirmJoinMatch(inGameName: String, inGameId: String) {
        val strings = currentStrings()
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = strings.blockedAccountAlert) }
            return
        }
        val matchId = selectionState.value.pendingJoinMatchId ?: return
        val cleanName = inGameName.trim()
        val cleanId = inGameId.trim()
        if (cleanName.length < 2) {
            selectionState.update { it.copy(snackbarMessage = strings.enterMinIgnAlert) }
            return
        }
        if (cleanId.length < 2) {
            selectionState.update { it.copy(snackbarMessage = strings.enterExactUidAlert) }
            return
        }

        selectionState.update { it.copy(isJoiningMatch = true) }
        viewModelScope.launch {
            val result = repository.joinMatchTransaction(
                matchId = matchId,
                inGameName = cleanName,
                inGameId = cleanId,
            )
            result.onSuccess { matchTitle ->
                if (repository.isConfigured) {
                    ArenaNotificationHelper.subscribeToMatchTopic(matchId)
                }
                selectionState.update {
                    it.copy(
                        pendingJoinMatchId = null,
                        isJoiningMatch = false,
                        lastUsedIgn = cleanName,
                        lastUsedGameId = cleanId,
                        needsAddCashFromJoin = false,
                        snackbarMessage = currentStrings().slotConfirmedAlertFormat(matchTitle),
                    )
                }
            }.onFailure { err ->
                selectionState.update {
                    it.copy(
                        isJoiningMatch = false,
                        needsAddCashFromJoin = err is InsufficientBalanceException,
                        snackbarMessage = err.localizedMessage ?: currentStrings().couldNotJoinMatchAlert,
                    )
                }
            }
        }
    }

    fun navigateToWalletFromJoin() {
        selectionState.update {
            it.copy(
                pendingJoinMatchId = null,
                needsAddCashFromJoin = false,
                isJoiningMatch = false,
                activeBottomTab = BottomNavTab.WALLET,
            )
        }
    }

    fun leaveMatch(matchId: String) {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        viewModelScope.launch {
            repository.leaveMatchTransaction(matchId)
                .onSuccess {
                    if (repository.isConfigured) {
                        ArenaNotificationHelper.unsubscribeFromMatchTopic(matchId)
                    }
                    selectionState.update {
                        it.copy(snackbarMessage = currentStrings().leftMatchRefundedAlert)
                    }
                }
                .onFailure { err ->
                    selectionState.update {
                        it.copy(snackbarMessage = err.localizedMessage ?: currentStrings().couldNotLeaveMatchAlert)
                    }
                }
        }
    }

    fun submitDepositRequest(
        amountInr: Int,
        transactionId: String,
        qrCodeUrl: String? = null,
        onSubmitted: () -> Unit = {},
    ) {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        if (selectionState.value.isProcessingWalletAction) return
        selectionState.update { it.copy(isProcessingWalletAction = true) }
        viewModelScope.launch {
            repository.createPaymentRecord(
                transactionId = transactionId,
                amountInr = amountInr,
                qrCodeUrl = qrCodeUrl,
            )
                .onSuccess {
                    selectionState.update {
                        it.copy(
                            isProcessingWalletAction = false,
                            snackbarMessage = currentStrings().depositSubmittedAlertFormat(amountInr),
                        )
                    }
                    onSubmitted()
                }
                .onFailure { err ->
                    selectionState.update {
                        it.copy(
                            isProcessingWalletAction = false,
                            snackbarMessage = err.localizedMessage ?: currentStrings().depositFailedAlert,
                        )
                    }
                }
        }
    }

    fun withdrawWinnings(amountInr: Int, upiId: String, onSubmitted: () -> Unit = {}) {
        if (isUserBlocked) {
            selectionState.update { it.copy(snackbarMessage = currentStrings().blockedAccountAlert) }
            return
        }
        if (selectionState.value.isProcessingWalletAction) return
        selectionState.update { it.copy(isProcessingWalletAction = true) }
        viewModelScope.launch {
            repository.withdrawWinnings(amountInr, upiId)
                .onSuccess {
                    selectionState.update {
                        it.copy(
                            isProcessingWalletAction = false,
                            snackbarMessage = currentStrings().withdrawalSubmittedAlertFormat(amountInr, upiId),
                        )
                    }
                    onSubmitted()
                }
                .onFailure { err ->
                    selectionState.update {
                        it.copy(
                            isProcessingWalletAction = false,
                            snackbarMessage = err.localizedMessage ?: currentStrings().withdrawalFailedAlert,
                        )
                    }
                }
        }
    }

    fun showMessage(message: String) {
        selectionState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        selectionState.update { it.copy(snackbarMessage = null) }
    }

    private companion object {
        const val TAG = "EsportsArenaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
