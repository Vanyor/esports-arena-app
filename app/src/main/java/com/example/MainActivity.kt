package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppPreferences
import com.example.data.ArenaFirestoreRepository
import com.example.data.FirebaseBackendConfig
import com.example.localization.ArenaLocalization
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.appStringsFor
import com.example.model.BottomNavTab
import com.example.model.UiState
import com.example.notifications.ArenaNotificationHelper
import com.example.ui.auth.performSignOut
import com.example.ui.components.ArenaTopBar
import com.example.ui.components.JoinMatchBottomSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockedAccountScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileSetupDialog
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ArenaTheme
import com.example.ui.theme.EsportsArenaTheme
import com.example.ui.viewmodel.ArenaDashboardData
import com.example.ui.viewmodel.EsportsArenaViewModel
import com.example.util.NetworkConnectivityObserver
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private var pendingNavDestination by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ArenaNotificationHelper.ensureRoomAlertsChannel(this)
        pendingNavDestination = extractNavDestination(intent)
        setContent {
            EsportsArenaTheme {
                AppContent(
                    pendingNavDestination = pendingNavDestination,
                    onNavDestinationConsumed = { pendingNavDestination = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNavDestination(intent)?.let { destination ->
            pendingNavDestination = destination
        }
    }

    private fun extractNavDestination(intent: Intent?): String? {
        val extras = intent?.extras ?: return null
        val explicit = extras.getString(ArenaNotificationHelper.EXTRA_NAV_DESTINATION)
        if (!explicit.isNullOrBlank()) return explicit
        if (extras.containsKey("google.message_id") ||
            extras.containsKey("gcm.message_id") ||
            extras.containsKey("matchId")
        ) {
            return ArenaNotificationHelper.DEST_MY_MATCHES
        }
        return null
    }
}

@Composable
fun AppContent(
    pendingNavDestination: String? = null,
    onNavDestinationConsumed: () -> Unit = {},
) {
    val context = LocalContext.current
    val selectedLanguage by AppPreferences.observeLanguage(context).collectAsStateWithLifecycle()
    val appStrings = remember(selectedLanguage) { appStringsFor(selectedLanguage) }
    val isFirebaseConfigured = remember(context) { FirebaseBackendConfig.isConfigured(context) }
    val firebaseAuth = remember(context) { FirebaseBackendConfig.authOrNull(context) }
    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth?.currentUser) }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose {}
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides selectedLanguage,
        LocalAppStrings provides appStrings,
    ) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                isFirebaseConfigured = isFirebaseConfigured,
                onAuthSuccess = { currentUser = firebaseAuth?.currentUser },
            )
        } else {
            key(user.uid) {
                AuthenticatedArenaShell(
                    currentUserId = user.uid,
                    currentUserName = user.displayName.orEmpty(),
                    currentUserEmail = user.email.orEmpty(),
                    pendingNavDestination = pendingNavDestination,
                    onNavDestinationConsumed = onNavDestinationConsumed,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedArenaShell(
    currentUserId: String,
    currentUserName: String,
    currentUserEmail: String,
    pendingNavDestination: String?,
    onNavDestinationConsumed: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: EsportsArenaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                EsportsArenaViewModel(
                    repository = ArenaFirestoreRepository(app),
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    currentUserEmail = currentUserEmail,
                    connectivityFlow = NetworkConnectivityObserver.observeIsOnline(app),
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val strings = ArenaLocalization.strings

    when (val state = uiState) {
        UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = strings.syncingArena,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = strings.unableToLoadTitle,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = strings.unableToLoadTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = viewModel::retrySync,
                            modifier = Modifier.testTag("retry_sync_button"),
                        ) {
                            Text(strings.retry)
                        }
                        OutlinedButton(
                            onClick = {
                                performSignOut(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                )
                            },
                            modifier = Modifier.testTag("error_sign_out_button"),
                        ) {
                            Text(strings.signOut)
                        }
                    }
                }
            }
        }
        is UiState.Success -> {
            EsportsArenaDashboard(
                data = state.data,
                viewModel = viewModel,
                fallbackName = currentUserName,
                fallbackEmail = currentUserEmail,
                pendingNavDestination = pendingNavDestination,
                onNavDestinationConsumed = onNavDestinationConsumed,
                onSignOut = {
                    performSignOut(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                },
            )
        }
    }
}

@Composable
private fun EsportsArenaDashboard(
    data: ArenaDashboardData,
    viewModel: EsportsArenaViewModel,
    fallbackName: String,
    fallbackEmail: String,
    pendingNavDestination: String?,
    onNavDestinationConsumed: () -> Unit,
    onSignOut: () -> Unit,
) {
    if (data.isBlocked) {
        BlockedAccountScreen(
            playerName = data.userProfile?.name?.ifBlank { fallbackName } ?: fallbackName,
            playerEmail = data.userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
            onSignOut = onSignOut,
        )
        return
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(pendingNavDestination) {
        if (pendingNavDestination == ArenaNotificationHelper.DEST_MY_MATCHES) {
            viewModel.selectBottomTab(BottomNavTab.MY_MATCHES)
            onNavDestinationConsumed()
        }
    }

    LaunchedEffect(data.snackbarMessage) {
        val message = data.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                ArenaTopBar(
                    walletBalanceInr = data.walletSummary.totalBalanceInr,
                    onWalletClick = { viewModel.selectBottomTab(BottomNavTab.WALLET) },
                    onProfileClick = viewModel::openProfileEditor,
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    ArenaBottomNavigationBar(
                        activeTab = data.activeBottomTab,
                        joinedMatchCount = data.joinedMatches.size,
                        onSelectTab = viewModel::selectBottomTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavigationRail) {
                    ArenaNavigationRail(
                        activeTab = data.activeBottomTab,
                        joinedMatchCount = data.joinedMatches.size,
                        onSelectTab = viewModel::selectBottomTab,
                    )
                }

                when (data.activeBottomTab) {
                    BottomNavTab.HOME -> {
                        HomeScreen(
                            selectedGame = data.selectedGame,
                            selectedModeFilter = data.selectedModeFilter,
                            matches = data.filteredMatches,
                            freeFireCount = data.freeFireMatchCount,
                            bgmiCount = data.bgmiMatchCount,
                            isOnline = data.isOnline,
                            onSelectGame = viewModel::selectGame,
                            onSelectModeFilter = viewModel::selectModeFilter,
                            onJoinMatchClick = viewModel::openJoinSheet,
                            onRetryClick = viewModel::retrySync,
                            completedMatches = data.completedMatches,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    BottomNavTab.MY_MATCHES -> {
                        MyMatchesScreen(
                            joinedMatches = data.joinedMatches,
                            onLeaveMatch = viewModel::leaveMatch,
                            onCopyCredentials = viewModel::showMessage,
                            onBrowseMatches = { viewModel.selectBottomTab(BottomNavTab.HOME) },
                            onBackToHome = { viewModel.selectBottomTab(BottomNavTab.HOME) },
                            currentUserId = data.userProfile?.uid.orEmpty(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    BottomNavTab.WALLET -> {
                        WalletScreen(
                            walletSummary = data.walletSummary,
                            transactions = data.transactions,
                            withdrawalRequests = data.withdrawalRequests,
                            payments = data.payments,
                            isBlocked = data.isBlocked,
                            isProcessingWalletAction = data.isProcessingWalletAction,
                            onSubmitDeposit = viewModel::submitDepositRequest,
                            onWithdrawWinnings = viewModel::withdrawWinnings,
                            onBackToHome = { viewModel.selectBottomTab(BottomNavTab.HOME) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    val pendingJoinMatch = data.pendingJoinMatch
    if (pendingJoinMatch != null) {
        JoinMatchBottomSheet(
            match = pendingJoinMatch,
            walletBalanceInr = data.walletSummary.totalBalanceInr,
            initialIgn = data.lastUsedIgn,
            initialInGameId = data.lastUsedGameId,
            needsAddCash = data.needsAddCashFromJoin,
            isJoining = data.isJoiningMatch,
            onDismiss = viewModel::dismissJoinSheet,
            onConfirmJoin = viewModel::confirmJoinMatch,
            onGoToWallet = viewModel::navigateToWalletFromJoin,
        )
    }

    if (data.needsProfileSetup || data.showProfileEditor) {
        ProfileSetupDialog(
            initialName = data.userProfile?.name?.ifBlank { fallbackName } ?: fallbackName,
            initialFfUid = data.userProfile?.ffUid.orEmpty(),
            initialBgmiId = data.userProfile?.bgmiId.orEmpty(),
            isFirstTimeSetup = data.needsProfileSetup,
            isSaving = data.isSavingProfile,
            errorMessage = data.profileErrorMessage,
            onSaveProfile = viewModel::saveUserProfile,
            onDismiss = viewModel::dismissProfileEditor,
            onSignOut = onSignOut,
            walletBalanceInr = data.walletSummary.totalBalanceInr,
            withdrawalRequests = data.withdrawalRequests,
        )
    }
}

@Composable
private fun ArenaBottomNavigationBar(
    activeTab: BottomNavTab,
    joinedMatchCount: Int,
    onSelectTab: (BottomNavTab) -> Unit,
) {
    val strings = ArenaLocalization.strings
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        joinedMatchCount = joinedMatchCount,
                    )
                },
                label = {
                    Text(
                        text = strings.tabLabel(tab),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun ArenaNavigationRail(
    activeTab: BottomNavTab,
    joinedMatchCount: Int,
    onSelectTab: (BottomNavTab) -> Unit,
) {
    val strings = ArenaLocalization.strings
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(
                        tab = tab,
                        selected = selected,
                        joinedMatchCount = joinedMatchCount,
                    )
                },
                label = {
                    Text(
                        text = strings.tabLabel(tab),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("rail_nav_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: BottomNavTab,
    selected: Boolean,
    joinedMatchCount: Int,
) {
    val strings = ArenaLocalization.strings
    val tabLabel = strings.tabLabel(tab)
    val icon = when (tab) {
        BottomNavTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        BottomNavTab.MY_MATCHES -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
        BottomNavTab.WALLET -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    }
    if (tab == BottomNavTab.MY_MATCHES && joinedMatchCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = ArenaTheme.extended.emeraldSuccess,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(joinedMatchCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tabLabel)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tabLabel)
    }
}
