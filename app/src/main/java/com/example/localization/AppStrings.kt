package com.example.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLanguage
import com.example.model.BottomNavTab
import com.example.model.MatchMode

@Immutable
interface AppStrings {
    // App & Navigation
    val appTitle: String
    val cloudSyncLive: String
    val syncingArena: String
    val unableToLoadTitle: String
    val retry: String
    val signOut: String
    val navHome: String
    val navMyMatches: String
    val navWallet: String
    val openWalletCd: String
    val playerProfileCd: String

    // Auth Screen
    val authTagline: String
    val authLoginTab: String
    val authRegisterTab: String
    val authWelcomeBack: String
    val authCreateAccount: String
    val authSignInSubtitle: String
    val authRegisterSubtitle: String
    val authSignInGoogle: String
    val authRegisterGoogle: String
    val authCheckingSession: String
    val authSigningIn: String
    val authGoogleConfiguredInfo: String
    val authOAuthMissingInfo: String
    val authFirebaseDetachedInfo: String
    val authFooterSynced: String
    val authFooterDetached: String

    // Blocked Account Screen
    val blockedTitle: String
    val blockedHeadline: String
    val blockedBody: String

    // Home & Filters
    val allModes: String
    val modeSolo: String
    val modeDuo: String
    val modeSquad: String
    val freeFireSeries: String
    val bgmiSeries: String
    val freeFireTitle: String
    val bgmiTitle: String
    val openRoomsPrizeSummary: (matchCount: Int, formattedPrize: String) -> String
    val upcomingCustomMatches: String
    val completedTournamentsWinners: String
    val roomSingular: String
    val roomPlural: String
    val resultSingular: String
    val resultPlural: String
    val enableRoomAlertsTitle: String
    val enableRoomAlertsBody: String
    val later: String
    val allow: String
    val offlineEmptyLobbyTag: String
    val emptyLobbyTag: (shortTag: String) -> String
    val noTournamentsTitle: String
    val noTournamentsOfflineBody: (gameName: String) -> String
    val noTournamentsFilteredBody: (modeLabel: String, gameName: String) -> String
    val noTournamentsDefaultBody: (gameName: String) -> String
    val retryConnection: String
    val showAllModes: String
    val refreshMatches: String

    // Match Card & Countdown
    val statusLive: String
    val statusCompleted: String
    val prizePoolLabel: String
    val entryFeeLabel: String
    val perKillLabel: String
    val freeLabel: String
    val perspectiveMapFormat: (perspective: String, mapName: String) -> String
    val winnerDeclaredLabel: String
    val winnerDeclaredYouWonLabel: String
    val prizeWonLabel: String
    val liveRoomInviteActive: String
    val registeredDirectInvite: String
    val directCustomRoomInvite: String
    val matchLiveRoomInviteActive: String
    val slotNumberFormat: (slot: Int) -> String
    val registeredStayOnlineMessage: (uidDisplay: String) -> String
    val acceptInviteFromFormat: (adminName: String) -> String
    val adminUidFormat: (adminId: String) -> String
    val directInGameInviteHint: String
    val hostFormat: (hostName: String) -> String
    val roomFull: String
    val onlySpotsLeftFormat: (spotsLeft: Int) -> String
    val spotsLeftFormat: (spotsLeft: Int) -> String
    val joinMatchCta: String
    val joinedCta: String
    val endedCta: String
    val matchLiveCta: String
    val fullCta: String
    val countdownStartsIn: String
    val countdownMatchLive: String
    val countdownRoomInviteActive: String
    val countdownLiveNow: String

    // Join Match Sheet
    val joinSheetTitle: String
    val mapAndModeLabel: String
    val scheduleLabel: String
    val adminHostLabel: String
    val yourWalletLabel: String
    val joinInviteReminder: String
    val ignFieldLabel: String
    val ignPlaceholder: String
    val ignSupportingText: String
    val inGameUidFieldLabel: String
    val inGameUidSupportingText: String
    val insufficientBalanceTitle: String
    val addAmountToJoinFormat: (neededInr: Int) -> String
    val addCashButton: String
    val cancel: String
    val confirm: String
    val submit: String
    val joinFreeButton: String
    val payAndJoinButtonFormat: (feeFormatted: String) -> String

    // My Matches Screen
    val noJoinedRoomsTitle: String
    val noJoinedRoomsBody: String
    val browseTournaments: String
    val myRegisteredRoomsTitle: String
    val myRegisteredRoomsSubtitle: String
    val registeredPlayerUidFormat: (ign: String, uid: String) -> String
    val registeredPlayerIgnFormat: (ign: String) -> String
    val adminInGameNameLabel: String
    val adminInGameUidLabel: String
    val tbaByAdmin: String
    val acceptInviteFooterFormat: (adminName: String) -> String
    val prizePoolSlotFooterFormat: (prizeFormatted: String, slot: Int) -> String
    val leaveAndRefund: String
    val leaveSlot: String
    val adminUidCopiedFormat: (adminId: String) -> String

    // Wallet & Transactions
    val currentBalanceHeader: String
    val depositedLabel: String
    val winningsLabel: String
    val totalWithdrawnLabel: String
    val approvedViewHistoryFormat: (count: Int) -> String
    val addMoneyButton: String
    val withdrawButton: String
    val withdrawalHistoryButtonFormat: (count: Int) -> String
    val pendingApprovalCountFormat: (count: Int) -> String
    val pendingDepositNoticeFormat: (amountFormatted: String) -> String
    val pendingPayoutRequestsFormat: (count: Int) -> String
    val pendingPayoutTapManageFormat: (amountFormatted: String) -> String
    val depositRequestsHeader: String
    val walletDepositTitle: String
    val utrSubtitleFormat: (txnId: String, date: String) -> String
    val statusPendingApproval: String
    val statusPendingShort: String
    val statusApproved: String
    val statusPaid: String
    val statusRejected: String
    val statusExpired: String
    val withdrawalHistoryHeader: String
    val openLabel: String
    val viewAllFormat: (count: Int) -> String
    val emptyWithdrawalsWallet: String
    val recentTransactionsHeader: String
    val emptyTransactionsWallet: String
    val matchWinningsTitle: String
    val matchPrizeWinningsSubtitle: String
    val badgeDeposit: String
    val badgeWithdrawal: String
    val badgeEntry: String
    val badgeRefund: String
    val badgeBonus: String
    val badgeMatchWinnings: String

    // Add Money Sheet
    val addMoneySheetTitle: String
    val addMoneySheetSubtitleFormat: (merchantVpa: String) -> String
    val copiedUpiIdToastFormat: (merchantVpa: String) -> String
    val depositAmountLabel: String
    val depositLimitsFormat: (minInr: Int, maxFormatted: String) -> String
    val payViaUpiOptional: String
    val payViaSelectedAppFormat: (amountFormatted: String, appName: String) -> String
    val enterValidAmountLaunchUpi: String
    val utrFieldLabel: String
    val utrSupportingText: String
    val upiSuccessDetectedMsg: String
    val upiPendingMsgFormat: (rawMsg: String) -> String
    val upiCancelledMsg: String
    val depositPendingInfoNote: String
    val submitDepositRequest: String

    // Withdraw & Withdrawal History Screens
    val withdrawFundsTitle: String
    val withdrawFundsSubtitle: String
    val availableWalletBalanceHeader: String
    val minAmountFormat: (minFormatted: String) -> String
    val maxLabel: String
    val withdrawalAmountLabel: String
    val minWithdrawalErrorFormat: (minFormatted: String) -> String
    val exceedsWalletErrorFormat: (balanceFormatted: String) -> String
    val withdrawalAmountHelperFormat: (minFormatted: String) -> String
    val destinationUpiLabel: String
    val invalidUpiError: String
    val upiHelperText: String
    val requestPayoutFormat: (amountFormatted: String) -> String
    val submitWithdrawalRequest: String
    val emptyWithdrawalsNotice: String
    val upiDestinationFormat: (upi: String) -> String
    val notSpecified: String
    val requestedUpdatedFormat: (created: String, updated: String) -> String
    val requestedAtFormat: (created: String) -> String
    val updatedAtFormat: (updated: String) -> String
    val syncingTimestamp: String
    val withdrawalHistorySubtitle: String
    val totalWithdrawnApprovedHeader: String
    val approvedCountFormat: (count: Int) -> String
    val filterAll: String
    val filterPending: String
    val filterApproved: String
    val filterRejected: String
    val noWithdrawalRequestsYet: String
    val noFilteredWithdrawalsFormat: (statusLabel: String) -> String
    val withdrawalHistoryEmptyBody: String
    val requestWithdrawalCta: String

    // Profile & Settings
    val completePlayerProfileTitle: String
    val editProfileSettingsTitle: String
    val profileSubtitle: String
    val walletBalanceLabel: String
    val pendingWithdrawalSummaryFormat: (count: Int, amountFormatted: String) -> String
    val lastWithdrawalSummaryFormat: (amountFormatted: String, status: String) -> String
    val playerNameLabel: String
    val freeFireUidLabel: String
    val bgmiIdLabel: String
    val saveAndEnterArena: String
    val updateProfile: String
    val close: String
    val settingsSectionHeader: String
    val languageTitle: String
    val helpAndSupportTitle: String
    val helpAndSupportSubtitle: String
    val rulesAndFairPlayTitle: String
    val rulesAndFairPlaySubtitle: String
    val appVersionInfoTitle: String
    val appVersionInfoSubtitle: String
    val logoutTitle: String
    val logoutSubtitle: String
    val appLanguageDialogTitle: String
    val appLanguageDialogSubtitle: String
    val englishLangHint: String
    val hindiLangHint: String
    val apply: String
    val languageUpdatedToastFormat: (label: String) -> String
    val faq1Question: String
    val faq1Answer: String
    val faq2Question: String
    val faq2Answer: String
    val faq3Question: String
    val faq3Answer: String
    val supportEmailLabelFormat: (email: String) -> String
    val contactSupport: String
    val noEmailAppToastFormat: (email: String) -> String
    val rule1Title: String
    val rule1Body: String
    val rule2Title: String
    val rule2Body: String
    val rule3Title: String
    val rule3Body: String
    val iUnderstand: String
    val logoutConfirmTitle: String
    val logoutConfirmBody: String
    val confirmLogoutButton: String

    // Snackbars & Alerts
    val blockedAccountAlert: String
    val profileSyncedAlert: String
    val couldNotSaveProfileAlert: String
    val enterMinIgnAlert: String
    val enterExactUidAlert: String
    val slotConfirmedAlertFormat: (matchTitle: String) -> String
    val couldNotJoinMatchAlert: String
    val leftMatchRefundedAlert: String
    val couldNotLeaveMatchAlert: String
    val depositSubmittedAlertFormat: (amountInr: Int) -> String
    val depositFailedAlert: String
    val withdrawalSubmittedAlertFormat: (amountInr: Int, upiId: String) -> String
    val withdrawalFailedAlert: String

    fun tabLabel(tab: BottomNavTab): String = when (tab) {
        BottomNavTab.HOME -> navHome
        BottomNavTab.MY_MATCHES -> navMyMatches
        BottomNavTab.WALLET -> navWallet
    }

    fun modeLabel(mode: MatchMode): String = when (mode) {
        MatchMode.SOLO -> modeSolo
        MatchMode.DUO -> modeDuo
        MatchMode.SQUAD -> modeSquad
    }
}

object EnglishAppStrings : AppStrings {
    override val appTitle = "Esports Arena"
    override val cloudSyncLive = "CLOUD SYNC LIVE"
    override val syncingArena = "Syncing Esports Arena..."
    override val unableToLoadTitle = "Unable to load tournament data"
    override val retry = "Retry"
    override val signOut = "Sign Out"
    override val navHome = "Home"
    override val navMyMatches = "My Matches"
    override val navWallet = "Wallet"
    override val openWalletCd = "Open Wallet"
    override val playerProfileCd = "Profile"

    override val authTagline = "Free Fire & BGMI Custom Tournaments"
    override val authLoginTab = "Login"
    override val authRegisterTab = "Register"
    override val authWelcomeBack = "Welcome Back, Challenger"
    override val authCreateAccount = "Create your Arena Account"
    override val authSignInSubtitle = "Sign in with your Google account to sync your live tournament slots, room invites, and wallet."
    override val authRegisterSubtitle = "Sign up with Google to get ₹250 starter wallet credit and set up your Free Fire UID & BGMI Character ID."
    override val authSignInGoogle = "Sign in with Google"
    override val authRegisterGoogle = "Register with Google"
    override val authCheckingSession = "Checking session..."
    override val authSigningIn = "Signing in..."
    override val authGoogleConfiguredInfo = "Google Sign-In is active and pre-configured. To also allow Email/Password login, enable the Email/Password provider in Firebase Console."
    override val authOAuthMissingInfo = "Firebase project is connected, but Google Sign-In OAuth client is missing. Add your SHA-1 fingerprint and enable Google Sign-In in Firebase Console, then update google-services.json."
    override val authFirebaseDetachedInfo = "Firebase connection is currently detached. Add a new google-services.json and firebase_applet_config.xml to connect your fresh Firebase project."
    override val authFooterSynced = "Real-time Firestore sync & atomic slot transactions"
    override val authFooterDetached = "Firebase detached • Clean unconfigured build"

    override val blockedTitle = "Account Blocked"
    override val blockedHeadline = "Your account has been blocked by the Admin."
    override val blockedBody = "Match joining, deposits, and wallet withdrawals are restricted while your account is suspended. Please sign out or contact tournament support."

    override val allModes = "All Modes"
    override val modeSolo = "Solo"
    override val modeDuo = "Duo"
    override val modeSquad = "Squad"
    override val freeFireSeries = "FREE FIRE SERIES"
    override val bgmiSeries = "BGMI SERIES"
    override val freeFireTitle = "Booyah Custom Scrims"
    override val bgmiTitle = "Battlegrounds Custom Cups"
    override val openRoomsPrizeSummary: (Int, String) -> String = { matchCount, formattedPrize ->
        "$matchCount Open Rooms  •  $formattedPrize Total Prize Pool"
    }
    override val upcomingCustomMatches = "Upcoming Custom Matches"
    override val completedTournamentsWinners = "Completed Tournaments & Winners"
    override val roomSingular = "room"
    override val roomPlural = "rooms"
    override val resultSingular = "result"
    override val resultPlural = "results"
    override val enableRoomAlertsTitle = "Enable Custom Room Invite Alerts"
    override val enableRoomAlertsBody = "Get notified the moment your match goes live and the Admin sends invites."
    override val later = "Later"
    override val allow = "Allow"
    override val offlineEmptyLobbyTag = "OFFLINE • NO INTERNET"
    override val emptyLobbyTag: (String) -> String = { shortTag -> "$shortTag • EMPTY LOBBY" }
    override val noTournamentsTitle = "No Tournaments Available"
    override val noTournamentsOfflineBody: (String) -> String = { gameName ->
        "You are currently offline. Connect to Wi-Fi or mobile data and tap Retry to load live $gameName matches."
    }
    override val noTournamentsFilteredBody: (String, String) -> String = { modeLabel, gameName ->
        "There are no $modeLabel rooms live for $gameName right now. Switch mode filter to view all upcoming lobbies."
    }
    override val noTournamentsDefaultBody: (String) -> String = { gameName ->
        "There are no $gameName tournaments scheduled right now. New matches published in the Admin Panel appear here automatically."
    }
    override val retryConnection = "Retry Connection"
    override val showAllModes = "Show All Modes"
    override val refreshMatches = "Refresh Matches"

    override val statusLive = "LIVE"
    override val statusCompleted = "COMPLETED"
    override val prizePoolLabel = "PRIZE POOL"
    override val entryFeeLabel = "ENTRY FEE"
    override val perKillLabel = "PER KILL"
    override val freeLabel = "Free"
    override val perspectiveMapFormat: (String, String) -> String = { perspective, mapName ->
        "$perspective • Map: $mapName"
    }
    override val winnerDeclaredLabel = "WINNER DECLARED"
    override val winnerDeclaredYouWonLabel = "WINNER DECLARED • YOU WON!"
    override val prizeWonLabel = "PRIZE WON"
    override val liveRoomInviteActive = "LIVE • ROOM INVITE ACTIVE"
    override val registeredDirectInvite = "REGISTERED • DIRECT INVITE"
    override val directCustomRoomInvite = "DIRECT CUSTOM ROOM INVITE"
    override val matchLiveRoomInviteActive = "MATCH LIVE • ROOM INVITE ACTIVE"
    override val slotNumberFormat: (Int) -> String = { slot -> "Slot #$slot" }
    override val registeredStayOnlineMessage: (String) -> String = { uidDisplay ->
        "You are registered! Stay online in-game 10 minutes before match start. The Admin will send you a direct Custom Room Invite to your UID: $uidDisplay."
    }
    override val acceptInviteFromFormat: (String) -> String = { adminName -> "Accept invite from: $adminName" }
    override val adminUidFormat: (String) -> String = { adminId -> "Admin UID: $adminId" }
    override val directInGameInviteHint = "Direct In-Game Invite • Enter UID on join"
    override val hostFormat: (String) -> String = { hostName -> "Host: $hostName" }
    override val roomFull = "Room Full"
    override val onlySpotsLeftFormat: (Int) -> String = { spotsLeft -> "Only $spotsLeft left" }
    override val spotsLeftFormat: (Int) -> String = { spotsLeft -> "$spotsLeft spots left" }
    override val joinMatchCta = "Join Now"
    override val joinedCta = "Joined"
    override val endedCta = "Ended"
    override val matchLiveCta = "Match Live"
    override val fullCta = "Full"
    override val countdownStartsIn = "Starts In"
    override val countdownMatchLive = "Match Live"
    override val countdownRoomInviteActive = "Room Invite Active"
    override val countdownLiveNow = "LIVE NOW"

    override val joinSheetTitle = "Confirm Custom Room Slot"
    override val mapAndModeLabel = "Map & Mode"
    override val scheduleLabel = "Schedule"
    override val adminHostLabel = "Admin Host"
    override val yourWalletLabel = "Your Wallet"
    override val joinInviteReminder = "Stay online in-game 10 mins before start. The Admin will send a direct Custom Room Invite to your UID."
    override val ignFieldLabel = "Exact In-Game Name (IGN) *"
    override val ignPlaceholder = "e.g., GhostRiderOP"
    override val ignSupportingText = "Required (min 2 characters)"
    override val inGameUidFieldLabel = "In-Game UID / Character ID *"
    override val inGameUidSupportingText = "Admin sends your direct room invite to this exact UID"
    override val insufficientBalanceTitle = "Insufficient Wallet Balance"
    override val addAmountToJoinFormat: (Int) -> String = { neededInr -> "Add ₹$neededInr to join this room." }
    override val addCashButton = "Add Cash"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val submit = "Submit"
    override val joinFreeButton = "Join Free"
    override val payAndJoinButtonFormat: (String) -> String = { feeFormatted -> "Pay $feeFormatted & Join" }

    override val noJoinedRoomsTitle = "No Joined Rooms Yet"
    override val noJoinedRoomsBody = "Join a Free Fire or BGMI match from Home to reserve your slot and receive direct Custom Room Invites from the Admin."
    override val browseTournaments = "Browse Tournaments"
    override val myRegisteredRoomsTitle = "My Registered Rooms"
    override val myRegisteredRoomsSubtitle = "Stay online in-game 10 mins before match start to accept the Admin's direct Custom Room Invite."
    override val registeredPlayerUidFormat: (String, String) -> String = { ign, uid -> "Registered: $ign • UID: $uid" }
    override val registeredPlayerIgnFormat: (String) -> String = { ign -> "Registered IGN: $ign" }
    override val adminInGameNameLabel = "ADMIN IN-GAME NAME"
    override val adminInGameUidLabel = "ADMIN IN-GAME UID"
    override val tbaByAdmin = "TBA by Admin"
    override val acceptInviteFooterFormat: (String) -> String = { adminName ->
        "Accept the Custom Room Invite sent by $adminName in your game lobby."
    }
    override val prizePoolSlotFooterFormat: (String, Int) -> String = { prizeFormatted, slot ->
        "Prize Pool: $prizeFormatted • Slot #$slot"
    }
    override val leaveAndRefund = "Leave & Refund"
    override val leaveSlot = "Leave Slot"
    override val adminUidCopiedFormat: (String) -> String = { adminId -> "Admin UID $adminId copied!" }

    override val currentBalanceHeader = "CURRENT BALANCE"
    override val depositedLabel = "Deposited"
    override val winningsLabel = "Winnings"
    override val totalWithdrawnLabel = "Total Withdrawn"
    override val approvedViewHistoryFormat: (Int) -> String = { count -> "$count approved • View History" }
    override val addMoneyButton = "Add Money"
    override val withdrawButton = "Withdraw"
    override val withdrawalHistoryButtonFormat: (Int) -> String = { count -> "Withdrawal History ($count)" }
    override val pendingApprovalCountFormat: (Int) -> String = { count -> "Pending Admin Approval ($count)" }
    override val pendingDepositNoticeFormat: (String) -> String = { amountFormatted ->
        "$amountFormatted awaiting payment verification. Wallet updates automatically once approved."
    }
    override val pendingPayoutRequestsFormat: (Int) -> String = { count ->
        "$count Pending Payout ${if (count == 1) "Request" else "Requests"}"
    }
    override val pendingPayoutTapManageFormat: (String) -> String = { amountFormatted ->
        "$amountFormatted Pending Admin Approval • Tap to manage"
    }
    override val depositRequestsHeader = "Deposit Requests"
    override val walletDepositTitle = "Wallet Deposit"
    override val utrSubtitleFormat: (String, String) -> String = { txnId, date -> "UTR: $txnId • $date" }
    override val statusPendingApproval = "Pending Admin Approval"
    override val statusPendingShort = "Pending"
    override val statusApproved = "Approved"
    override val statusPaid = "Paid"
    override val statusRejected = "Rejected"
    override val statusExpired = "Expired"
    override val withdrawalHistoryHeader = "Withdrawal History"
    override val openLabel = "Open"
    override val viewAllFormat: (Int) -> String = { count -> "View All ($count)" }
    override val emptyWithdrawalsWallet = "No withdrawal requests yet. Submitted payouts are deducted immediately and tracked here until paid."
    override val recentTransactionsHeader = "Recent Transactions"
    override val emptyTransactionsWallet = "No wallet transactions yet. Deposit requests and match entries will appear here."
    override val matchWinningsTitle = "Match Winnings / Prize"
    override val matchPrizeWinningsSubtitle = "Match Prize Winnings"
    override val badgeDeposit = "DEPOSIT"
    override val badgeWithdrawal = "WITHDRAWAL"
    override val badgeEntry = "ENTRY"
    override val badgeRefund = "REFUND"
    override val badgeBonus = "BONUS"
    override val badgeMatchWinnings = "MATCH WINNINGS"

    override val addMoneySheetTitle = "Add Money to Wallet"
    override val addMoneySheetSubtitleFormat: (String) -> String = { merchantVpa ->
        "Pay to $merchantVpa & submit UTR for Admin verification"
    }
    override val copiedUpiIdToastFormat: (String) -> String = { merchantVpa -> "Copied UPI ID: $merchantVpa" }
    override val depositAmountLabel = "Deposit Amount (₹)"
    override val depositLimitsFormat: (Int, String) -> String = { minInr, maxFormatted -> "Min ₹$minInr • Max $maxFormatted" }
    override val payViaUpiOptional = "Pay via UPI App (Optional)"
    override val payViaSelectedAppFormat: (String, String) -> String = { amountFormatted, appName ->
        "Pay $amountFormatted via $appName"
    }
    override val enterValidAmountLaunchUpi = "Enter Valid Amount to Launch UPI"
    override val utrFieldLabel = "Transaction ID / UTR"
    override val utrSupportingText = "Enter the 12-digit UTR or UPI Transaction ID (min 3 characters)"
    override val upiSuccessDetectedMsg = "UPI payment detected. Confirm UTR and submit for Admin approval."
    override val upiPendingMsgFormat: (String) -> String = { rawMsg -> "$rawMsg Enter your UTR below once generated." }
    override val upiCancelledMsg = "UPI app closed. If you paid, enter your UTR / Transaction ID below."
    override val depositPendingInfoNote = "Your deposit request stays Pending Admin Approval until verified. Balance updates automatically upon approval."
    override val submitDepositRequest = "Submit Deposit Request"

    override val withdrawFundsTitle = "Withdraw Funds"
    override val withdrawFundsSubtitle = "Direct UPI payout processed by Esports Arena Admin"
    override val availableWalletBalanceHeader = "AVAILABLE WALLET BALANCE"
    override val minAmountFormat: (String) -> String = { minFormatted -> "Min $minFormatted" }
    override val maxLabel = "Max"
    override val withdrawalAmountLabel = "Withdrawal Amount (₹)"
    override val minWithdrawalErrorFormat: (String) -> String = { minFormatted -> "Minimum withdrawal amount is $minFormatted." }
    override val exceedsWalletErrorFormat: (String) -> String = { balanceFormatted -> "Exceeds available wallet balance ($balanceFormatted)." }
    override val withdrawalAmountHelperFormat: (String) -> String = { minFormatted ->
        "Minimum $minFormatted • Deducted from wallet & queued for Admin payout"
    }
    override val destinationUpiLabel = "Destination UPI ID"
    override val invalidUpiError = "Enter a valid UPI ID (e.g. username@paytm)."
    override val upiHelperText = "Enter your verified GPay, PhonePe, or Paytm UPI ID"
    override val requestPayoutFormat: (String) -> String = { amountFormatted -> "Request $amountFormatted Payout" }
    override val submitWithdrawalRequest = "Submit Withdrawal Request"
    override val emptyWithdrawalsNotice = "No withdrawal requests yet. Submitted payouts will show their Pending Admin Approval status here."
    override val upiDestinationFormat: (String) -> String = { upi -> "UPI: $upi" }
    override val notSpecified = "Not specified"
    override val requestedUpdatedFormat: (String, String) -> String = { created, updated ->
        "Requested $created • Updated $updated"
    }
    override val requestedAtFormat: (String) -> String = { created -> "Requested $created" }
    override val updatedAtFormat: (String) -> String = { updated -> "Updated $updated" }
    override val syncingTimestamp = "Syncing timestamp..."
    override val withdrawalHistorySubtitle = "Live status for your UPI withdrawal requests"
    override val totalWithdrawnApprovedHeader = "TOTAL WITHDRAWN (APPROVED)"
    override val approvedCountFormat: (Int) -> String = { count -> "$count Approved" }
    override val filterAll = "All"
    override val filterPending = "Pending"
    override val filterApproved = "Approved"
    override val filterRejected = "Rejected"
    override val noWithdrawalRequestsYet = "No Withdrawal Requests Yet"
    override val noFilteredWithdrawalsFormat: (String) -> String = { statusLabel -> "No $statusLabel requests" }
    override val withdrawalHistoryEmptyBody = "When you submit a UPI withdrawal, its live pending, approved, or rejected status appears here."
    override val requestWithdrawalCta = "Request Withdrawal"

    override val completePlayerProfileTitle = "Complete Player Profile"
    override val editProfileSettingsTitle = "Edit Esports Profile"
    override val profileSubtitle = "Save your game IDs for fast tournament check-ins."
    override val walletBalanceLabel = "Wallet Balance"
    override val pendingWithdrawalSummaryFormat: (Int, String) -> String = { count, amountFormatted ->
        "$count Pending Withdrawal ($amountFormatted) • Pending Admin Approval"
    }
    override val lastWithdrawalSummaryFormat: (String, String) -> String = { amountFormatted, status ->
        "Last Withdrawal: $amountFormatted ($status)"
    }
    override val playerNameLabel = "Player Name"
    override val freeFireUidLabel = "Free Fire UID"
    override val bgmiIdLabel = "BGMI Character ID"
    override val saveAndEnterArena = "Save & Enter Arena"
    override val updateProfile = "Update Profile"
    override val close = "Close"
    override val settingsSectionHeader = "SETTINGS"
    override val languageTitle = "Language"
    override val helpAndSupportTitle = "Help & Support"
    override val helpAndSupportSubtitle = "FAQs & Contact Support"
    override val rulesAndFairPlayTitle = "Rules & Fair Play Policy"
    override val rulesAndFairPlaySubtitle = "Anti-Cheat, Invite & Refund Rules"
    override val appVersionInfoTitle = "App Version & Info"
    override val appVersionInfoSubtitle = "Esports Arena Player App"
    override val logoutTitle = "Logout"
    override val logoutSubtitle = "Sign out of your Esports Arena account"
    override val appLanguageDialogTitle = "App Language"
    override val appLanguageDialogSubtitle = "Choose your preferred language for Esports Arena."
    override val englishLangHint = "Default tournament interface"
    override val hindiLangHint = "पसंदीदा भाषा सहेजें"
    override val apply = "Apply"
    override val languageUpdatedToastFormat: (String) -> String = { label -> "Language set to $label" }
    override val faq1Question = "How do I join a match?"
    override val faq1Answer = "Tap Join Now on any upcoming tournament, enter your exact In-Game Name (IGN) and In-Game UID, and confirm the entry fee from your wallet."
    override val faq2Question = "Wallet deposit & withdrawal timing?"
    override val faq2Answer = "Deposits submitted with a valid UPI Transaction ID / UTR are verified by the Admin. Approved withdrawals are transferred directly to your UPI ID and tracked live in Wallet History."
    override val faq3Question = "How do Custom Room invites work?"
    override val faq3Answer = "Stay online in-game 10 minutes before match start. The Admin sends a direct Custom Room Invite to your registered UID—no manual Room ID or password is needed."
    override val supportEmailLabelFormat: (String) -> String = { email -> "Support Email: $email" }
    override val contactSupport = "Contact Support"
    override val noEmailAppToastFormat: (String) -> String = { email -> "No email app found. Support email copied: $email" }
    override val rule1Title = "1. Anti-Cheat & Fair Play"
    override val rule1Body = "Hacks, mod menus, aimbots, GFX cheats, teaming in solo matches, or unauthorized emulators are strictly prohibited. Violators are permanently blocked and forfeit all prizes."
    override val rule2Title = "2. Manual Room Invite Rules"
    override val rule2Body = "Register with your real In-Game Name and UID. Be online inside the game lobby at least 10 minutes before match start and keep room invites enabled to accept the Admin's invite."
    override val rule3Title = "3. Refund Policy"
    override val rule3Body = "Leaving a joined match before start refunds your entry fee to your wallet. If an Admin cancels a tournament, 100% of your entry fee is refunded automatically. Missing a room invite after start is non-refundable."
    override val iUnderstand = "I Understand"
    override val logoutConfirmTitle = "Logout?"
    override val logoutConfirmBody = "Are you sure you want to sign out of Esports Arena? Your wallet balance and joined matches stay safely synced to your account."
    override val confirmLogoutButton = "Logout"

    override val blockedAccountAlert = "Your account has been blocked by the Admin."
    override val profileSyncedAlert = "Player profile synced to cloud!"
    override val couldNotSaveProfileAlert = "Could not save profile."
    override val enterMinIgnAlert = "Enter at least 2 characters for your In-Game Name (IGN)."
    override val enterExactUidAlert = "Enter your exact In-Game UID / Character ID."
    override val slotConfirmedAlertFormat: (String) -> String = { matchTitle ->
        "Slot confirmed for $matchTitle! Stay online 10 mins before start for your Room Invite."
    }
    override val couldNotJoinMatchAlert = "Could not join match."
    override val leftMatchRefundedAlert = "Left match. Entry fee refunded to your wallet."
    override val couldNotLeaveMatchAlert = "Could not leave match."
    override val depositSubmittedAlertFormat: (Int) -> String = { amountInr ->
        "Deposit request of ₹$amountInr submitted (Pending Admin Approval)."
    }
    override val depositFailedAlert = "Failed to submit deposit request."
    override val withdrawalSubmittedAlertFormat: (Int, String) -> String = { amountInr, upiId ->
        "Withdrawal request of ₹$amountInr submitted for $upiId"
    }
    override val withdrawalFailedAlert = "Withdrawal request failed."
}

object HindiAppStrings : AppStrings {
    override val appTitle = "ईस्पोर्ट्स एरीना"
    override val cloudSyncLive = "क्लाउड सिंक लाइव"
    override val syncingArena = "ईस्पोर्ट्स एरीना लोड हो रहा है..."
    override val unableToLoadTitle = "टूर्नामेंट डेटा लोड नहीं हो सका"
    override val retry = "पुनः प्रयास करें"
    override val signOut = "साइन आउट"
    override val navHome = "होम"
    override val navMyMatches = "मेरे मैच"
    override val navWallet = "वॉलेट"
    override val openWalletCd = "वॉलेट खोलें"
    override val playerProfileCd = "प्रोफ़ाइल"

    override val authTagline = "Free Fire और BGMI कस्टम टूर्नामेंट"
    override val authLoginTab = "लॉगिन"
    override val authRegisterTab = "रजिस्टर"
    override val authWelcomeBack = "वापसी पर स्वागत है, खिलाड़ी"
    override val authCreateAccount = "अपना एरीना अकाउंट बनाएं"
    override val authSignInSubtitle = "अपने लाइव मैच स्लॉट, रूम इनवाइट और वॉलेट सिंक करने के लिए Google से साइन इन करें।"
    override val authRegisterSubtitle = "₹250 स्टार्टर वॉलेट क्रेडिट पाने और अपनी Free Fire UID व BGMI ID सेट करने के लिए Google से जुड़ें।"
    override val authSignInGoogle = "Google से साइन इन करें"
    override val authRegisterGoogle = "Google से रजिस्टर करें"
    override val authCheckingSession = "सेशन की जांच हो रही है..."
    override val authSigningIn = "साइन इन हो रहा है..."
    override val authGoogleConfiguredInfo = "Google साइन-इन चालू और तैयार है। ईमेल/पासवर्ड लॉगिन के लिए Firebase Console में Email/Password विकल्प चालू करें।"
    override val authOAuthMissingInfo = "Firebase जुड़ा हुआ है, लेकिन Google Sign-In OAuth क्लाइंट मौजूद नहीं है। Firebase Console में SHA-1 जोड़ें और google-services.json अपडेट करें।"
    override val authFirebaseDetachedInfo = "Firebase कनेक्शन अभी जुड़ा नहीं है। नया google-services.json और firebase_applet_config.xml जोड़ें।"
    override val authFooterSynced = "रियल-टाइम Firestore सिंक और सुरक्षित स्लॉट बुकिंग"
    override val authFooterDetached = "Firebase अलग है • ऑफ़लाइन बिल्ड"

    override val blockedTitle = "अकाउंट ब्लॉक है"
    override val blockedHeadline = "एडमिन द्वारा आपका अकाउंट ब्लॉक कर दिया गया है।"
    override val blockedBody = "अकाउंट सस्पेंड रहने तक मैच जॉइन करना, पैसे जोड़ना और निकासी बंद हैं। कृपया साइन आउट करें या टूर्नामेंट सपोर्ट से संपर्क करें।"

    override val allModes = "सभी मोड"
    override val modeSolo = "सोलो"
    override val modeDuo = "डुओ"
    override val modeSquad = "स्क्वाड"
    override val freeFireSeries = "FREE FIRE सीरीज़"
    override val bgmiSeries = "BGMI सीरीज़"
    override val freeFireTitle = "बूयाह कस्टम स्क्रिम्स"
    override val bgmiTitle = "बैटलग्राउंड्स कस्टम कप"
    override val openRoomsPrizeSummary: (Int, String) -> String = { matchCount, formattedPrize ->
        "$matchCount खुले रूम  •  $formattedPrize कुल इनाम राशि"
    }
    override val upcomingCustomMatches = "आने वाले कस्टम मैच"
    override val completedTournamentsWinners = "पूरे हुए टूर्नामेंट और विजेता"
    override val roomSingular = "रूम"
    override val roomPlural = "रूम"
    override val resultSingular = "परिणाम"
    override val resultPlural = "परिणाम"
    override val enableRoomAlertsTitle = "कस्टम रूम इनवाइट अलर्ट चालू करें"
    override val enableRoomAlertsBody = "मैच लाइव होते ही और एडमिन द्वारा इनवाइट भेजने पर तुरंत सूचना पाएं।"
    override val later = "बाद में"
    override val allow = "अनुमति दें"
    override val offlineEmptyLobbyTag = "ऑफ़लाइन • इंटरनेट नहीं है"
    override val emptyLobbyTag: (String) -> String = { shortTag -> "$shortTag • खाली लॉबी" }
    override val noTournamentsTitle = "कोई टूर्नामेंट उपलब्ध नहीं"
    override val noTournamentsOfflineBody: (String) -> String = { gameName ->
        "आप अभी ऑफ़लाइन हैं। लाइव $gameName मैच देखने के लिए इंटरनेट चालू करें और पुनः प्रयास करें।"
    }
    override val noTournamentsFilteredBody: (String, String) -> String = { modeLabel, gameName ->
        "अभी $gameName के लिए कोई $modeLabel रूम उपलब्ध नहीं है। सभी रूम देखने के लिए मोड फ़िल्टर बदलें।"
    }
    override val noTournamentsDefaultBody: (String) -> String = { gameName ->
        "अभी $gameName के कोई टूर्नामेंट निर्धारित नहीं हैं। एडमिन पैनल से नए मैच जुड़ते ही यहां दिखेंगे।"
    }
    override val retryConnection = "कनेक्शन जांचें"
    override val showAllModes = "सभी मोड दिखाएं"
    override val refreshMatches = "मैच रिफ्रेश करें"

    override val statusLive = "लाइव"
    override val statusCompleted = "पूरा हुआ"
    override val prizePoolLabel = "इनाम राशि"
    override val entryFeeLabel = "एंट्री फीस"
    override val perKillLabel = "प्रति किल"
    override val freeLabel = "मुफ़्त"
    override val perspectiveMapFormat: (String, String) -> String = { perspective, mapName ->
        "$perspective • मैप: $mapName"
    }
    override val winnerDeclaredLabel = "विजेता घोषित"
    override val winnerDeclaredYouWonLabel = "विजेता घोषित • आप जीते!"
    override val prizeWonLabel = "जीता इनाम"
    override val liveRoomInviteActive = "लाइव • रूम इनवाइट चालू"
    override val registeredDirectInvite = "रजिस्टर्ड • डायरेक्ट इनवाइट"
    override val directCustomRoomInvite = "डायरेक्ट कस्टम रूम इनवाइट"
    override val matchLiveRoomInviteActive = "मैच लाइव है • रूम इनवाइट चालू"
    override val slotNumberFormat: (Int) -> String = { slot -> "स्लॉट #$slot" }
    override val registeredStayOnlineMessage: (String) -> String = { uidDisplay ->
        "आप रजिस्टर हो चुके हैं! मैच शुरू होने से 10 मिनट पहले गेम में ऑनलाइन रहें। एडमिन आपकी UID: $uidDisplay पर सीधे कस्टम रूम इनवाइट भेजेंगे।"
    }
    override val acceptInviteFromFormat: (String) -> String = { adminName -> "इनवाइट स्वीकार करें: $adminName" }
    override val adminUidFormat: (String) -> String = { adminId -> "एडमिन UID: $adminId" }
    override val directInGameInviteHint = "डायरेक्ट इन-गेम इनवाइट • जॉइन पर UID डालें"
    override val hostFormat: (String) -> String = { hostName -> "होस्ट: $hostName" }
    override val roomFull = "रूम फुल है"
    override val onlySpotsLeftFormat: (Int) -> String = { spotsLeft -> "केवल $spotsLeft बचे" }
    override val spotsLeftFormat: (Int) -> String = { spotsLeft -> "$spotsLeft स्थान बाकी" }
    override val joinMatchCta = "मैच जॉइन करें"
    override val joinedCta = "जॉइन हो चुके हैं"
    override val endedCta = "समाप्त"
    override val matchLiveCta = "मैच लाइव है"
    override val fullCta = "फुल"
    override val countdownStartsIn = "शुरू होने में"
    override val countdownMatchLive = "मैच लाइव है"
    override val countdownRoomInviteActive = "रूम इनवाइट चालू"
    override val countdownLiveNow = "अभी लाइव"

    override val joinSheetTitle = "कस्टम रूम स्लॉट कन्फर्म करें"
    override val mapAndModeLabel = "मैप और मोड"
    override val scheduleLabel = "समय"
    override val adminHostLabel = "एडमिन होस्ट"
    override val yourWalletLabel = "आपका वॉलेट"
    override val joinInviteReminder = "मैच शुरू होने से 10 मिनट पहले गेम में ऑनलाइन रहें। एडमिन आपकी UID पर सीधे कस्टम रूम इनवाइट भेजेंगे।"
    override val ignFieldLabel = "सही इन-गेम नाम (IGN) *"
    override val ignPlaceholder = "जैसे: GhostRiderOP"
    override val ignSupportingText = "अनिवार्य (कम से कम 2 अक्षर)"
    override val inGameUidFieldLabel = "इन-गेम UID / कैरेक्टर ID *"
    override val inGameUidSupportingText = "एडमिन इसी UID पर आपका डायरेक्ट रूम इनवाइट भेजेंगे"
    override val insufficientBalanceTitle = "वॉलेट में पर्याप्त बैलेंस नहीं"
    override val addAmountToJoinFormat: (Int) -> String = { neededInr -> "इस मैच के लिए ₹$neededInr जोड़ें।" }
    override val addCashButton = "पैसे जोड़ें"
    override val cancel = "रद्द करें"
    override val confirm = "पुष्टि करें"
    override val submit = "सबमिट करें"
    override val joinFreeButton = "मुफ़्त जॉइन करें"
    override val payAndJoinButtonFormat: (String) -> String = { feeFormatted -> "$feeFormatted देकर जॉइन करें" }

    override val noJoinedRoomsTitle = "अभी कोई मैच जॉइन नहीं किया"
    override val noJoinedRoomsBody = "अपना स्लॉट बुक करने और एडमिन से डायरेक्ट कस्टम रूम इनवाइट पाने के लिए होम से Free Fire या BGMI मैच जॉइन करें।"
    override val browseTournaments = "टूर्नामेंट देखें"
    override val myRegisteredRoomsTitle = "मेरे रजिस्टर्ड रूम"
    override val myRegisteredRoomsSubtitle = "मैच शुरू होने से 10 मिनट पहले गेम में ऑनलाइन रहें और एडमिन का डायरेक्ट कस्टम रूम इनवाइट स्वीकार करें।"
    override val registeredPlayerUidFormat: (String, String) -> String = { ign, uid -> "रजिस्टर्ड: $ign • UID: $uid" }
    override val registeredPlayerIgnFormat: (String) -> String = { ign -> "रजिस्टर्ड IGN: $ign" }
    override val adminInGameNameLabel = "एडमिन इन-गेम नाम"
    override val adminInGameUidLabel = "एडमिन इन-गेम UID"
    override val tbaByAdmin = "जल्द अपडेट होगा"
    override val acceptInviteFooterFormat: (String) -> String = { adminName ->
        "गेम लॉबी में $adminName द्वारा भेजा गया कस्टम रूम इनवाइट स्वीकार करें।"
    }
    override val prizePoolSlotFooterFormat: (String, Int) -> String = { prizeFormatted, slot ->
        "इनाम राशि: $prizeFormatted • स्लॉट #$slot"
    }
    override val leaveAndRefund = "छोड़ें और रिफंड पाएं"
    override val leaveSlot = "स्लॉट छोड़ें"
    override val adminUidCopiedFormat: (String) -> String = { adminId -> "एडमिन UID $adminId कॉपी हो गई!" }

    override val currentBalanceHeader = "मौजूदा बैलेंस"
    override val depositedLabel = "जमा राशि"
    override val winningsLabel = "जीती राशि"
    override val totalWithdrawnLabel = "कुल निकाली गई राशि"
    override val approvedViewHistoryFormat: (Int) -> String = { count -> "$count स्वीकृत • हिस्ट्री देखें" }
    override val addMoneyButton = "पैसे जोड़ें"
    override val withdrawButton = "पैसे निकालें"
    override val withdrawalHistoryButtonFormat: (Int) -> String = { count -> "निकासी हिस्ट्री ($count)" }
    override val pendingApprovalCountFormat: (Int) -> String = { count -> "अप्रूवल बाकी है ($count)" }
    override val pendingDepositNoticeFormat: (String) -> String = { amountFormatted ->
        "$amountFormatted पेमेंट जांच के लिए बाकी है। स्वीकृत होते ही वॉलेट बैलेंस अपने आप अपडेट होगा।"
    }
    override val pendingPayoutRequestsFormat: (Int) -> String = { count -> "$count निकासी अनुरोध बाकी हैं" }
    override val pendingPayoutTapManageFormat: (String) -> String = { amountFormatted ->
        "$amountFormatted अप्रूवल बाकी है • देखने के लिए टैप करें"
    }
    override val depositRequestsHeader = "डिपॉज़िट अनुरोध"
    override val walletDepositTitle = "वॉलेट डिपॉज़िट"
    override val utrSubtitleFormat: (String, String) -> String = { txnId, date -> "UTR: $txnId • $date" }
    override val statusPendingApproval = "अप्रूवल बाकी है"
    override val statusPendingShort = "बाकी"
    override val statusApproved = "स्वीकृत"
    override val statusPaid = "भुगतान हुआ"
    override val statusRejected = "अस्वीकृत"
    override val statusExpired = "समाप्त"
    override val withdrawalHistoryHeader = "निकासी हिस्ट्री"
    override val openLabel = "खोलें"
    override val viewAllFormat: (Int) -> String = { count -> "सभी देखें ($count)" }
    override val emptyWithdrawalsWallet = "अभी कोई निकासी अनुरोध नहीं है। सबमिट किए गए अनुरोध यहां लाइव दिखेंगे।"
    override val recentTransactionsHeader = "हाल के लेन-देन"
    override val emptyTransactionsWallet = "अभी कोई वॉलेट लेन-देन नहीं है। डिपॉज़िट और मैच एंट्री यहां दिखेंगी।"
    override val matchWinningsTitle = "मैच जीत इनाम"
    override val matchPrizeWinningsSubtitle = "टूर्नामेंट इनाम राशि"
    override val badgeDeposit = "जमा"
    override val badgeWithdrawal = "निकासी"
    override val badgeEntry = "एंट्री"
    override val badgeRefund = "रिफंड"
    override val badgeBonus = "बोनस"
    override val badgeMatchWinnings = "मैच जीत इनाम"

    override val addMoneySheetTitle = "वॉलेट में पैसे जोड़ें"
    override val addMoneySheetSubtitleFormat: (String) -> String = { merchantVpa ->
        "$merchantVpa पर भुगतान करें और एडमिन जांच के लिए UTR सबमिट करें"
    }
    override val copiedUpiIdToastFormat: (String) -> String = { merchantVpa -> "UPI ID कॉपी हो गई: $merchantVpa" }
    override val depositAmountLabel = "जमा राशि (₹)"
    override val depositLimitsFormat: (Int, String) -> String = { minInr, maxFormatted ->
        "न्यूनतम ₹$minInr • अधिकतम $maxFormatted"
    }
    override val payViaUpiOptional = "UPI ऐप से भुगतान करें (वैकल्पिक)"
    override val payViaSelectedAppFormat: (String, String) -> String = { amountFormatted, appName ->
        "$appName से $amountFormatted भुगतान करें"
    }
    override val enterValidAmountLaunchUpi = "UPI खोलने के लिए सही राशि डालें"
    override val utrFieldLabel = "ट्रांजैक्शन ID / UTR"
    override val utrSupportingText = "12-अंकों का UTR या UPI ट्रांजैक्शन ID डालें (कम से कम 3 अक्षर)"
    override val upiSuccessDetectedMsg = "UPI भुगतान मिल गया। UTR की पुष्टि करें और एडमिन अप्रूवल के लिए सबमिट करें।"
    override val upiPendingMsgFormat: (String) -> String = { rawMsg -> "$rawMsg UTR नंबर मिलते ही नीचे दर्ज करें।" }
    override val upiCancelledMsg = "UPI ऐप बंद हो गया। यदि आपने भुगतान किया है तो नीचे UTR / ट्रांजैक्शन ID डालें।"
    override val depositPendingInfoNote = "आपका डिपॉज़िट अनुरोध जांच पूरी होने तक 'अप्रूवल बाकी है' स्थिति में रहेगा। स्वीकृति पर बैलेंस अपने आप जुड़ जाएगा।"
    override val submitDepositRequest = "सबमिट करें"

    override val withdrawFundsTitle = "पैसे निकालें"
    override val withdrawFundsSubtitle = "ईस्पोर्ट्स एरीना एडमिन द्वारा डायरेक्ट UPI भुगतान"
    override val availableWalletBalanceHeader = "उपलब्ध वॉलेट बैलेंस"
    override val minAmountFormat: (String) -> String = { minFormatted -> "न्यूनतम $minFormatted" }
    override val maxLabel = "अधिकतम"
    override val withdrawalAmountLabel = "निकासी राशि (₹)"
    override val minWithdrawalErrorFormat: (String) -> String = { minFormatted -> "न्यूनतम निकासी राशि $minFormatted है।" }
    override val exceedsWalletErrorFormat: (String) -> String = { balanceFormatted ->
        "उपलब्ध वॉलेट बैलेंस ($balanceFormatted) से अधिक है।"
    }
    override val withdrawalAmountHelperFormat: (String) -> String = { minFormatted ->
        "न्यूनतम $minFormatted • वॉलेट से कटकर एडमिन भुगतान के लिए भेजा जाएगा"
    }
    override val destinationUpiLabel = "आपकी UPI ID"
    override val invalidUpiError = "सही UPI ID डालें (जैसे username@paytm)।"
    override val upiHelperText = "अपनी सही GPay, PhonePe या Paytm UPI ID दर्ज करें"
    override val requestPayoutFormat: (String) -> String = { amountFormatted -> "$amountFormatted निकालें" }
    override val submitWithdrawalRequest = "निकासी सबमिट करें"
    override val emptyWithdrawalsNotice = "अभी कोई निकासी अनुरोध नहीं है। सबमिट करने के बाद स्थिति यहां दिखेगी।"
    override val upiDestinationFormat: (String) -> String = { upi -> "UPI: $upi" }
    override val notSpecified = "उपलब्ध नहीं"
    override val requestedUpdatedFormat: (String, String) -> String = { created, updated ->
        "अनुरोध: $created • अपडेट: $updated"
    }
    override val requestedAtFormat: (String) -> String = { created -> "अनुरोध: $created" }
    override val updatedAtFormat: (String) -> String = { updated -> "अपडेट: $updated" }
    override val syncingTimestamp = "समय सिंक हो रहा है..."
    override val withdrawalHistorySubtitle = "आपके UPI निकासी अनुरोधों की लाइव स्थिति"
    override val totalWithdrawnApprovedHeader = "कुल निकाली गई राशि (स्वीकृत)"
    override val approvedCountFormat: (Int) -> String = { count -> "$count स्वीकृत" }
    override val filterAll = "सभी"
    override val filterPending = "बाकी"
    override val filterApproved = "स्वीकृत"
    override val filterRejected = "अस्वीकृत"
    override val noWithdrawalRequestsYet = "कोई निकासी अनुरोध नहीं"
    override val noFilteredWithdrawalsFormat: (String) -> String = { statusLabel -> "कोई $statusLabel अनुरोध नहीं है" }
    override val withdrawalHistoryEmptyBody = "जब आप UPI निकासी सबमिट करेंगे, तो उसकी स्वीकृति स्थिति यहां लाइव दिखेगी।"
    override val requestWithdrawalCta = "पैसे निकालें"

    override val completePlayerProfileTitle = "खिलाड़ी प्रोफ़ाइल पूरी करें"
    override val editProfileSettingsTitle = "प्रोफ़ाइल और सेटिंग्स"
    override val profileSubtitle = "तेज़ टूर्नामेंट एंट्री के लिए अपनी गेम ID सेव करें।"
    override val walletBalanceLabel = "वॉलेट बैलेंस"
    override val pendingWithdrawalSummaryFormat: (Int, String) -> String = { count, amountFormatted ->
        "$count निकासी बाकी ($amountFormatted) • अप्रूवल बाकी है"
    }
    override val lastWithdrawalSummaryFormat: (String, String) -> String = { amountFormatted, status ->
        "पिछली निकासी: $amountFormatted ($status)"
    }
    override val playerNameLabel = "खिलाड़ी का नाम"
    override val freeFireUidLabel = "फ्री फायर UID"
    override val bgmiIdLabel = "BGMI कैरेक्टर ID"
    override val saveAndEnterArena = "सेव करें और आगे बढ़ें"
    override val updateProfile = "प्रोफ़ाइल अपडेट करें"
    override val close = "बंद करें"
    override val settingsSectionHeader = "सेटिंग्स"
    override val languageTitle = "भाषा"
    override val helpAndSupportTitle = "सहायता और सपोर्ट"
    override val helpAndSupportSubtitle = "सवाल-जवाब और सपोर्ट संपर्क"
    override val rulesAndFairPlayTitle = "नियम और शर्तें"
    override val rulesAndFairPlaySubtitle = "एंटी-चीट, रूम इनवाइट और रिफंड नियम"
    override val appVersionInfoTitle = "ऐप वर्ज़न और जानकारी"
    override val appVersionInfoSubtitle = "ईस्पोर्ट्स एरीना प्लेयर ऐप"
    override val logoutTitle = "लॉगआउट"
    override val logoutSubtitle = "अपने ईस्पोर्ट्स एरीना अकाउंट से साइन आउट करें"
    override val appLanguageDialogTitle = "ऐप की भाषा"
    override val appLanguageDialogSubtitle = "ईस्पोर्ट्स एरीना के लिए अपनी पसंदीदा भाषा चुनें।"
    override val englishLangHint = "डिफ़ॉल्ट अंग्रेज़ी इंटरफ़ेस"
    override val hindiLangHint = "पसंदीदा हिंदी इंटरफ़ेस"
    override val apply = "पुष्टि करें"
    override val languageUpdatedToastFormat: (String) -> String = { label -> "भाषा बदलकर $label कर दी गई है" }
    override val faq1Question = "मैच कैसे जॉइन करें?"
    override val faq1Answer = "किसी भी आने वाले टूर्नामेंट पर 'मैच जॉइन करें' दबाएं, अपना सही इन-गेम नाम (IGN) और UID डालें, और वॉलेट से एंट्री फीस की पुष्टि करें।"
    override val faq2Question = "डिपॉज़िट और निकासी में कितना समय लगता है?"
    override val faq2Answer = "UTR / ट्रांजैक्शन ID के साथ सबमिट किया गया डिपॉज़िट एडमिन द्वारा सत्यापित किया जाता है। स्वीकृत निकासी सीधे आपकी UPI ID पर भेजी जाती है और वॉलेट हिस्ट्री में लाइव दिखती है।"
    override val faq3Question = "कस्टम रूम इनवाइट कैसे मिलता है?"
    override val faq3Answer = "मैच शुरू होने से 10 मिनट पहले गेम में ऑनलाइन रहें। एडमिन आपकी रजिस्टर्ड UID पर सीधे कस्टम रूम इनवाइट भेजेंगे—किसी रूम ID या पासवर्ड की ज़रूरत नहीं है।"
    override val supportEmailLabelFormat: (String) -> String = { email -> "सपोर्ट ईमेल: $email" }
    override val contactSupport = "सपोर्ट से संपर्क करें"
    override val noEmailAppToastFormat: (String) -> String = { email -> "कोई ईमेल ऐप नहीं मिला। सपोर्ट ईमेल कॉपी हो गया: $email" }
    override val rule1Title = "1. एंटी-चीट और फेयर प्ले नियम"
    override val rule1Body = "हैक, मॉड मेनू, एमबॉट, GFX चीट, सोलो मैच में टीमिंग या अनधिकृत एम्युलेटर का उपयोग सख्त वर्जित है। नियम तोड़ने पर अकाउंट ब्लॉक होगा और सभी इनाम रद्द होंगे।"
    override val rule2Title = "2. मैनुअल रूम इनवाइट नियम"
    override val rule2Body = "अपने असली इन-गेम नाम और UID से ही रजिस्टर करें। मैच शुरू होने से कम से कम 10 मिनट पहले गेम लॉबी में ऑनलाइन रहें और एडमिन का इनवाइट स्वीकार करने के लिए इनवाइट चालू रखें।"
    override val rule3Title = "3. रिफंड नीति"
    override val rule3Body = "मैच शुरू होने से पहले स्लॉट छोड़ने पर एंट्री फीस वॉलेट में वापस हो जाती है। यदि एडमिन टूर्नामेंट रद्द करते हैं तो 100% फीस अपने आप रिफंड होगी। मैच शुरू होने के बाद इनवाइट छूटने पर रिफंड नहीं मिलेगा।"
    override val iUnderstand = "मैं समझ गया"
    override val logoutConfirmTitle = "लॉगआउट?"
    override val logoutConfirmBody = "क्या आप वाकई ईस्पोर्ट्स एरीना से साइन आउट करना चाहते हैं? आपका वॉलेट बैलेंस और जॉइन किए गए मैच सुरक्षित रहेंगे।"
    override val confirmLogoutButton = "लॉगआउट"

    override val blockedAccountAlert = "एडमिन द्वारा आपका अकाउंट ब्लॉक कर दिया गया है।"
    override val profileSyncedAlert = "खिलाड़ी प्रोफ़ाइल क्लाउड पर सेव हो गई!"
    override val couldNotSaveProfileAlert = "प्रोफ़ाइल सेव नहीं हो सकी।"
    override val enterMinIgnAlert = "अपने इन-गेम नाम (IGN) के लिए कम से कम 2 अक्षर डालें।"
    override val enterExactUidAlert = "अपनी सही इन-गेम UID / कैरेक्टर ID डालें।"
    override val slotConfirmedAlertFormat: (String) -> String = { matchTitle ->
        "$matchTitle के लिए स्लॉट कन्फर्म हो गया! रूम इनवाइट के लिए मैच से 10 मिनट पहले ऑनलाइन रहें।"
    }
    override val couldNotJoinMatchAlert = "मैच जॉइन नहीं हो सका।"
    override val leftMatchRefundedAlert = "मैच छोड़ दिया गया। एंट्री फीस आपके वॉलेट में रिफंड हो गई है।"
    override val couldNotLeaveMatchAlert = "मैच नहीं छोड़ा जा सका।"
    override val depositSubmittedAlertFormat: (Int) -> String = { amountInr ->
        "₹$amountInr का डिपॉज़िट अनुरोध सबमिट हो गया (अप्रूवल बाकी है)।"
    }
    override val depositFailedAlert = "डिपॉज़िट अनुरोध सबमिट नहीं हो सका।"
    override val withdrawalSubmittedAlertFormat: (Int, String) -> String = { amountInr, upiId ->
        "$upiId पर ₹$amountInr की निकासी का अनुरोध सबमिट हो गया"
    }
    override val withdrawalFailedAlert = "निकासी अनुरोध विफल रहा।"
}

fun appStringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishAppStrings
    AppLanguage.HINDI -> HindiAppStrings
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishAppStrings }

object ArenaLocalization {
    val strings: AppStrings
        @Composable get() = LocalAppStrings.current

    val language: AppLanguage
        @Composable get() = LocalAppLanguage.current
}
