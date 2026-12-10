package com.tavernroulette.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tavernroulette.app.domain.model.TablePhase
import com.tavernroulette.app.ui.components.UpdateDialog
import com.tavernroulette.app.ui.screens.GameTableScreen
import com.tavernroulette.app.ui.screens.HostTableScreen
import com.tavernroulette.app.ui.screens.HouseRulesScreen
import com.tavernroulette.app.ui.screens.JoinTableScreen
import com.tavernroulette.app.ui.screens.LeaderboardScreen
import com.tavernroulette.app.ui.screens.MainMenuScreen
import com.tavernroulette.app.ui.screens.PassAndPlaySetupScreen
import com.tavernroulette.app.ui.screens.SettingsScreen
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernTheme
import com.tavernroulette.app.updater.DownloadProgress
import com.tavernroulette.app.updater.GitHubRelease
import com.tavernroulette.app.updater.GitHubReleaseUpdater
import com.tavernroulette.app.updater.UpdateCheckResult
import com.tavernroulette.app.viewmodel.GameViewModel
import kotlinx.coroutines.launch

private object Routes {
    const val MENU = "menu"
    const val PASS_AND_PLAY = "pass_and_play"
    const val HOST_TABLE = "host_table"
    const val JOIN_TABLE = "join_table"
    const val GAME_TABLE = "game_table"
    const val LEADERBOARD = "leaderboard"
    const val HOUSE_RULES = "house_rules"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private lateinit var updater: GitHubReleaseUpdater

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        updater = GitHubReleaseUpdater(applicationContext)

        setContent {
            TavernTheme {
                val vm: GameViewModel = viewModel()
                val settings by vm.userSettings.collectAsState()
                val tableState by vm.tableState.collectAsState()
                val customDares by vm.customDares.collectAsState()
                val hostQr by vm.hostQrPayload.collectAsState()
                val isClientMode by vm.isClientMode.collectAsState()
                val networkError by vm.networkError.collectAsState()
                val peekIndex by vm.peekChamberIndex.collectAsState()
                val discoveredTables by vm.discoverNearbyTables().collectAsState(initial = emptyList())

                val strings = remember(settings.language) { TavernStrings(settings.language) }
                val layoutDir = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                var availableRelease by remember { mutableStateOf<GitHubRelease?>(null) }
                var apkUrl by remember { mutableStateOf<String?>(null) }
                var downloadFraction by remember { mutableStateOf<Float?>(null) }
                var updateError by remember { mutableStateOf<String?>(null) }

                fun triggerUpdateCheck(silentIfUpToDate: Boolean) {
                    scope.launch {
                        when (val result = updater.checkForUpdate()) {
                            is UpdateCheckResult.UpdateAvailable -> {
                                availableRelease = result.release
                                apkUrl = result.apkAsset?.browserDownloadUrl
                                updateError = null
                            }
                            is UpdateCheckResult.UpToDate -> {
                                if (!silentIfUpToDate) {
                                    Toast.makeText(this@MainActivity, strings.upToDate, Toast.LENGTH_SHORT).show()
                                }
                            }
                            is UpdateCheckResult.Error -> {
                                if (!silentIfUpToDate) {
                                    Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }

                LaunchedEffect(settings.autoCheckUpdatesOnLaunch) {
                    if (settings.autoCheckUpdatesOnLaunch) {
                        triggerUpdateCheck(silentIfUpToDate = true)
                    }
                }

                // Auto-navigate when host starts or finishes game
                LaunchedEffect(tableState.phase) {
                    val currentRoute = navController.currentDestination?.route
                    when (tableState.phase) {
                        TablePhase.READY_TO_SPIN, TablePhase.SPINNING, TablePhase.TRIGGER_ARMED, TablePhase.REVEALING -> {
                            if (currentRoute != Routes.GAME_TABLE) {
                                navController.navigate(Routes.GAME_TABLE) { launchSingleTop = true }
                            }
                        }
                        TablePhase.GAME_OVER -> {
                            if (currentRoute != Routes.LEADERBOARD) {
                                navController.navigate(Routes.LEADERBOARD) { launchSingleTop = true }
                            }
                        }
                        TablePhase.LOBBY -> Unit
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    NavHost(navController = navController, startDestination = Routes.MENU) {
                        composable(Routes.MENU) {
                            MainMenuScreen(
                                strings = strings,
                                onPassAndPlay = { navController.navigate(Routes.PASS_AND_PLAY) },
                                onHostTable = { navController.navigate(Routes.HOST_TABLE) },
                                onJoinTable = { navController.navigate(Routes.JOIN_TABLE) },
                                onHouseRules = { navController.navigate(Routes.HOUSE_RULES) },
                                onSettings = { navController.navigate(Routes.SETTINGS) },
                                onCheckUpdates = { triggerUpdateCheck(silentIfUpToDate = false) }
                            )
                        }

                        composable(Routes.PASS_AND_PLAY) {
                            PassAndPlaySetupScreen(
                                strings = strings,
                                tableState = tableState,
                                onBack = { navController.popBackStack() },
                                onSelectMode = vm::updateGameMode,
                                onAddPlayer = vm::addPlayer,
                                onRemovePlayer = vm::removePlayer,
                                onStartGame = {
                                    vm.startGame()
                                    navController.navigate(Routes.GAME_TABLE)
                                }
                            )
                        }

                        composable(Routes.HOST_TABLE) {
                            HostTableScreen(
                                strings = strings,
                                tableState = tableState,
                                qrPayload = hostQr,
                                onBack = {
                                    vm.leaveMultiplayer()
                                    navController.popBackStack()
                                },
                                onStartHost = vm::startHostingTable,
                                onStartGame = vm::startGame
                            )
                        }

                        composable(Routes.JOIN_TABLE) {
                            JoinTableScreen(
                                strings = strings,
                                discoveredTables = discoveredTables,
                                isConnected = tableState.isMultiplayer && isClientMode,
                                networkError = networkError,
                                onBack = {
                                    vm.leaveMultiplayer()
                                    navController.popBackStack()
                                },
                                onJoin = vm::joinTable
                            )
                        }

                        composable(Routes.GAME_TABLE) {
                            GameTableScreen(
                                strings = strings,
                                state = tableState,
                                peekChamberIndex = peekIndex,
                                isClientMode = isClientMode,
                                onSwipeSpin = vm::onSwipeSpin,
                                onStartTriggerHold = vm::startTriggerHold,
                                onCancelTriggerHold = vm::cancelTriggerHold,
                                onDrawChaosCard = vm::drawChaosCard,
                                onNextTurn = vm::advanceTurn,
                                onEndSession = vm::finishSession
                            )
                        }

                        composable(Routes.LEADERBOARD) {
                            LeaderboardScreen(
                                strings = strings,
                                state = tableState,
                                onBackToMenu = {
                                    vm.resetToLobby()
                                    navController.popBackStack(Routes.MENU, inclusive = false)
                                }
                            )
                        }

                        composable(Routes.HOUSE_RULES) {
                            HouseRulesScreen(
                                strings = strings,
                                houseRules = tableState.houseRules,
                                customDares = customDares,
                                onBack = { navController.popBackStack() },
                                onUpdateRules = vm::updateHouseRules,
                                onAddDare = vm::addCustomDare,
                                onDeleteDare = vm::deleteCustomDare
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                strings = strings,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onLanguageChange = vm::setLanguage,
                                onSoundChange = vm::setSoundEnabled,
                                onHapticsChange = vm::setHapticsEnabled,
                                onAutoUpdateChange = vm::setAutoCheckUpdates,
                                onCheckUpdates = { triggerUpdateCheck(silentIfUpToDate = false) }
                            )
                        }
                    }

                    availableRelease?.let { release ->
                        UpdateDialog(
                            strings = strings,
                            release = release,
                            hasApkAsset = apkUrl != null,
                            downloadFraction = downloadFraction,
                            errorMessage = updateError,
                            onDownloadAndInstall = {
                                val url = apkUrl ?: return@UpdateDialog
                                scope.launch {
                                    updater.downloadApk(url).collect { status ->
                                        when (status) {
                                            is DownloadProgress.Progress -> downloadFraction = status.fraction
                                            is DownloadProgress.Completed -> {
                                                downloadFraction = null
                                                availableRelease = null
                                                updater.installApk(status.apkFile)
                                            }
                                            is DownloadProgress.Failed -> {
                                                downloadFraction = null
                                                updateError = status.message
                                            }
                                        }
                                    }
                                }
                            },
                            onDismiss = {
                                availableRelease = null
                                downloadFraction = null
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        updater.close()
    }
}
