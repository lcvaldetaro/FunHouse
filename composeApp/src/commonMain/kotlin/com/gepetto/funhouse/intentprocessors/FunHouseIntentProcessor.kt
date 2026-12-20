package com.gepetto.funhouse.intentprocessors

import androidx.lifecycle.viewModelScope
import club.gepetto.GcLog
import club.gepetto.circum.CircumEffect
import club.gepetto.circum.CircumIntentProcessor
import club.gepetto.composeutils.models.GcNotes
import club.gepetto.gcadslib.AnalyticsTracker
import com.funhouse.feature.funhouseenginekotlin.net.DiscoveredHost
import com.funhouse.feature.funhouseenginekotlin.net.HostBrowser
import com.funhouse.feature.funhouseenginekotlin.util.bindServerToLanAddressOnly
import com.funhouse.feature.funhouseenginekotlin.util.getLanIpv4Addresses
import com.funhouse.feature.funhouseenginekotlin.util.prewarmLocalNetworkPermission
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.GAMES_FOLDER
import com.funhouse.shared.common.R
import com.funhouse.shared.common.getString
import com.funhouse.shared.common.jni.GameInterface
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.DEFAULT_GAME_PORT
import com.funhouse.shared.common.models.Game
import com.funhouse.shared.common.models.GameType
import com.funhouse.shared.common.models.MultiplayerRole
import com.funhouse.shared.common.models.NetworkFailure
import com.funhouse.shared.common.models.NetworkStatus
import com.funhouse.shared.common.models.Settings
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.models.isValidJoinAddress
import com.funhouse.shared.common.models.isValidJoinPort
import com.funhouse.shared.common.network.WebConnectionParams
import com.funhouse.shared.common.utils.clearTerminalText
import com.funhouse.shared.common.utils.getWebLaunchConnectionParams
import com.funhouse.shared.common.utils.isWebTarget
import com.gepetto.funhouse.models.GameList
import jni.Chess
import jni.GengameKotlin
import jni.WanderKotlin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch

class FunHouseIntentProcessor(
    loadInitialGames: Boolean = true,
    private val isWeb: Boolean = isWebTarget,
    webLaunchParamsProvider: () -> WebConnectionParams? = { getWebLaunchConnectionParams() },
    private val screenViewLogger: (String) -> Unit = { AnalyticsTracker.logScreenView(it) }
) : CircumIntentProcessor<FunHouseState, FunHouseIntentCommand, CircumEffect>() {
    var textView = ""
    lateinit var currentGame: Game
    var gameList = GameList(gameFiles = emptyList(), games = emptyList())
    var cached: Boolean = false
    var currentGameType: GameType? = null
    init {
        Settings.restore()
    }

    var settings: Settings
        get() = currentSettings
        set(value) { currentSettings = value }
    var gameLibrary: GameInterface = run {
        GengameKotlin()
    }

    private var gameSessionId: Long = 0L
    private var networkStatus: NetworkStatus = NetworkStatus.Idle
    private var establishedConnectionInSession: Boolean = false
    private var lastJoinRole: MultiplayerRole.Join? = null
    private var lastJoinWasManual: Boolean = false
    private val webLaunchParams: WebConnectionParams? =
        if (isWeb) {
            webLaunchParamsProvider()
                ?.takeIf { it.ip != null || it.port != null }
                ?.also { params ->
                    GcLog.d("Web launch connection params: ip=${params.ip}, port=${params.port}")
                }
        } else {
            null
        }
    private val hasUrlAddress: Boolean get() = webLaunchParams?.hasAddress == true
    private var sessionManualJoinOverride: Pair<String, Int>? = null

    /** Test-only view of the current game session id (desktopTest is in the same module). */
    internal val activeGameSessionId: Long get() = gameSessionId
    private var hostBrowser: HostBrowser? = null

    init {
        if (loadInitialGames) {
            getGamesList()
        }
    }

    override fun onIntentCommand(intent: FunHouseIntentCommand, state: FunHouseState?) {
        when (intent) {
            is FunHouseIntentCommand.Initial -> {
                setState(FunHouseState.Initial)
            }

            is FunHouseIntentCommand.UpdateGameType -> {
                currentGameType = intent.gameType
            }

            is FunHouseIntentCommand.GotoLoaded -> {
                setState(FunHouseState.Loaded(intent.gameList, intent.cached, gameType = currentGameType))
            }

            is FunHouseIntentCommand.FunHouseActionClickedCommand -> onActionClicked(intent, state)

            is FunHouseIntentCommand.CommandEntered -> {
                if (currentGame.echo) {
                    textView = "$textView\n${intent.command}\n"
                }

                if (currentGame.composableTextGame) {
                    val engine = currentGame.gameClass ?: gameLibrary
                    engine.sendCommand(intent.command)
                    setState(
                        FunHouseState.TextGamePlay(
                            game = currentGame,
                            textView = textView,
                            usingVoice = settings.usingVoice,
                            networkStatus = networkStatus
                        )
                    )
                } else {
                    gameLibrary.sendCommand(intent.command)
                    setState(
                        FunHouseState.NativeTextGamePlay(
                            game = currentGame,
                            textView = textView,
                            usingVoice = settings.usingVoice,
                            networkStatus = networkStatus
                        )
                    )
                }
            }

            is FunHouseIntentCommand.SettingsUpdated -> {
                settings = intent.settings
                state?.let { setState(it) }
            }

            is FunHouseIntentCommand.MpHostsUpdated -> {
                if (state is FunHouseState.MultiplayerLobby && state.step == LobbyStep.JOIN) {
                    setState(state.copy(hosts = intent.hosts))
                }
            }

            is FunHouseIntentCommand.MpSearchFinished -> {
                if (state is FunHouseState.MultiplayerLobby && state.step == LobbyStep.JOIN) {
                    setState(
                        state.copy(
                            searching = false,
                            manualEntryOpen = state.manualEntryOpen || state.hosts.isEmpty()
                        )
                    )
                }
            }

            is FunHouseIntentCommand.NetworkStatusChanged -> {
                if (intent.sessionId != gameSessionId) return
                val s = intent.status
                if (s is NetworkStatus.Hosting || s is NetworkStatus.Connected) {
                    establishedConnectionInSession = true
                }

                if (s is NetworkStatus.Failed && !establishedConnectionInSession) {
                    stopActiveEngine()
                    networkStatus = NetworkStatus.Idle
                    textView = ""
                    clearTerminalText()

                    val isHostError = s.reason == NetworkFailure.NO_WIFI ||
                        s.reason == NetworkFailure.PORT_IN_USE ||
                        s.reason == NetworkFailure.SERVER_START_FAILED
                    val failedAddress = s.address ?: lastJoinRole?.address ?: currentSettings.lastJoinAddress
                    val failedPort = s.port ?: lastJoinRole?.port ?: currentSettings.lastJoinPort

                    setState(
                        FunHouseState.MultiplayerLobby(
                            game = currentGame,
                            step = if (isHostError) LobbyStep.CHOOSE else LobbyStep.JOIN,
                            searching = false,
                            manualEntryOpen = (!isHostError && lastJoinWasManual) || isWeb,
                            manualAddress = failedAddress,
                            manualPort = failedPort.toString(),
                            error = LobbyError(
                                reason = s.reason,
                                address = s.address ?: lastJoinRole?.address,
                                port = s.port ?: lastJoinRole?.port,
                                detail = s.detail
                            ),
                            canHost = !isWeb
                        )
                    )
                    return
                }

                this.networkStatus = s
                when (state) {
                    is FunHouseState.TextGamePlay -> setState(state.copy(networkStatus = s))
                    is FunHouseState.NativeTextGamePlay -> setState(state.copy(networkStatus = s))
                    else -> {}
                }
            }

            is FunHouseIntentCommand.TerminalTextReceived -> {
                if (intent.sessionId != gameSessionId) return
                textView = "$textView${intent.text}"
                when (state) {
                    is FunHouseState.TextGamePlay -> {
                        setState(state.copy(textView = textView, networkStatus = networkStatus))
                    }
                    is FunHouseState.NativeTextGamePlay -> {
                        setState(state.copy(textView = textView, networkStatus = networkStatus))
                    }
                    else -> {}
                }
            }
        }
    }

    private fun onActionClicked(intent: FunHouseIntentCommand.FunHouseActionClickedCommand, state: FunHouseState?) {
        when (val action = intent.action) {
            is FunHouseAction.HomeClicked -> {
                currentGameType = null
                setState(FunHouseState.Loaded(gameList = gameList, gameType = currentGameType, forceType = true))
            }

            is FunHouseAction.GotoUrl -> {
                setState(FunHouseState.WebPageState(action.url))
            }

            is FunHouseAction.AboutClicked -> {
                setState(FunHouseState.AboutState)
            }

            is FunHouseAction.PrivacyClicked -> {
                val fromAbout = state is FunHouseState.AboutState
                setState(FunHouseState.PrivacyState(fromAbout = fromAbout))
            }

            is FunHouseAction.NotesClicked -> {
                val game = when (state) {
                    is FunHouseState.NativeTextGamePlay -> state.game
                    is FunHouseState.TextGamePlay -> state.game
                    else -> null
                }
                if (game != null) {
                    val filename = "${game.nickName}.notes"
                    val notes = GcNotes.restore(AppData.packageFolder, filename).copy(title = "${game.title} notes")
                    setState(FunHouseState.GameNotes(game, filename, notes))
                }
            }

            is FunHouseAction.NotesExited -> {
                if (state is FunHouseState.GameNotes) {
                    val game = state.game
                    if (game.composableTextGame) {
                        setState(
                            FunHouseState.TextGamePlay(
                                game = game,
                                textView = textView,
                                usingVoice = settings.usingVoice,
                                resume = true,
                                networkStatus = networkStatus
                            )
                        )
                    } else {
                        setState(
                            FunHouseState.NativeTextGamePlay(
                                game = game,
                                textView = textView,
                                usingVoice = settings.usingVoice,
                                resume = true,
                                networkStatus = networkStatus
                            )
                        )
                    }
                }
            }

            is FunHouseAction.MultiplayerWifiUnavailable -> {
                GcLog.d("Multiplayer menu clicked while Wi-Fi is not available")
                if (state is FunHouseState.Loaded && !state.showNoWifiDialog) {
                    setState(state.copy(showNoWifiDialog = true, forceType = null))
                }
            }

            is FunHouseAction.DismissNoWifiDialog -> {
                if (state is FunHouseState.Loaded && state.showNoWifiDialog) {
                    setState(state.copy(showNoWifiDialog = false, forceType = null))
                }
            }

            is FunHouseAction.BackClicked -> {
                GcLog.d("Back clicked")
                when {
                    state is FunHouseState.PrivacyState && state.fromAbout -> {
                        setState(FunHouseState.AboutState)
                    }
                    state is FunHouseState.MultiplayerLobby -> {
                        stopHostBrowser()
                        if (state.step == LobbyStep.JOIN) {
                            setState(
                                state.copy(
                                    step = LobbyStep.CHOOSE,
                                    hosts = emptyList(),
                                    searching = false,
                                    manualEntryOpen = false,
                                    addressError = false,
                                    portError = false,
                                    error = null
                                )
                            )
                        } else {
                            setState(FunHouseState.Loaded(gameList = gameList, gameType = currentGameType))
                        }
                    }
                    else -> {
                        if (state is FunHouseState.Loaded) {
                            if (state.showNoWifiDialog) {
                                setState(state.copy(showNoWifiDialog = false, forceType = null))
                                return
                            }
                            System.exit(0)
                        }
                        if (state is FunHouseState.TextGamePlay ||
                            state is FunHouseState.NativeTextGamePlay ||
                            state is FunHouseState.ComposableGamePlay ||
                            state is FunHouseState.ActivityGamePlay
                        ) {
                            stopActiveEngine()
                            networkStatus = NetworkStatus.Idle
                        }
                        setState(FunHouseState.Loaded(gameList = gameList, gameType = currentGameType))
                    }
                }
            }

            is FunHouseAction.GameResumeClicked -> {
                currentGame = action.game
                GcLog.d("Resuming game ${currentGame.nickName}")
                val sid = gameSessionId
                if (currentGame.composableTextGame) {
                    val engine = currentGame.gameClass ?: gameLibrary
                    engine.registerTerminalCallback(buildTerminalCallback(sid))
                    setState(
                        FunHouseState.TextGamePlay(
                            game = currentGame,
                            textView = textView,
                            usingVoice = settings.usingVoice,
                            resume = true,
                            networkStatus = networkStatus
                        )
                    )
                } else {
                    gameLibrary.registerTerminalCallback(buildTerminalCallback(sid))
                    setState(
                        FunHouseState.NativeTextGamePlay(
                            game = currentGame,
                            textView = textView,
                            usingVoice = settings.usingVoice,
                            resume = true,
                            networkStatus = networkStatus
                        )
                    )
                }
            }

            is FunHouseAction.GameStartClicked -> {
                currentGame = action.game
                currentSettings.currentGame = currentGame
                GcLog.d("Starting game ${currentGame.nickName}")
                clearTerminalText()

                screenViewLogger(currentGame.nickName)

                val about = getString(R.string.game_version_template, currentGame.version, currentGame.about)

                gameLibrary = when {
                    currentGame.nickName == "chess" -> Chess()
                    currentGame.nickName.startsWith("wander") -> {
                        WanderKotlin(currentGame.library, Settings(), GAMES_FOLDER, about, currentGame.nickName, null)
                    }
                    else -> GengameKotlin()
                }

                if (currentGame.multiPlayer) {
                    stopHostBrowser()
                    prewarmLocalNetworkPermission()
                    if (isWeb) {
                        resolveAutoJoinTarget()?.let { (address, port) ->
                            joinMultiplayerDirectly(currentGame, address, port)
                            return
                        }
                    }
                    setState(
                        FunHouseState.MultiplayerLobby(
                            game = currentGame,
                            step = LobbyStep.CHOOSE,
                            manualAddress = if (isWeb) resolveInitialManualAddress() else currentSettings.lastJoinAddress,
                            manualPort = if (isWeb) resolveInitialManualPort() else currentSettings.lastJoinPort.toString(),
                            canHost = !isWeb
                        )
                    )
                    return
                }

                if (isWebTarget && isThreadBasedGame(currentGame)) {
                    textView = "\n\nThis classic game requires background thread scheduling and is not supported in the web browser. Please run the Android or Desktop version of FunHouse to play!\n\n"
                    setState(
                        FunHouseState.TextGamePlay(
                            game = currentGame,
                            textView = textView,
                            usingVoice = settings.usingVoice,
                            networkStatus = NetworkStatus.Idle
                        )
                    )
                    return
                }

                when {
                    currentGame.composableTextGame -> {
                        startTextGame(currentGame, MultiplayerRole.SinglePlayer)
                    }
                    currentGame.composableGame -> {
                        setState(FunHouseState.ComposableGamePlay(game = currentGame))
                    }
                    currentGame.activityGame -> {
                        setState(FunHouseState.ActivityGamePlay(game = currentGame))
                    }
                    else -> {
                        startTextGame(currentGame, MultiplayerRole.SinglePlayer)
                    }
                }
            }

            is FunHouseAction.MpHostChosen -> {
                stopHostBrowser()
                if (bindServerToLanAddressOnly() && getLanIpv4Addresses().isEmpty()) {
                    setState(
                        FunHouseState.MultiplayerLobby(
                            game = currentGame,
                            step = LobbyStep.CHOOSE,
                            manualAddress = currentSettings.lastJoinAddress,
                            manualPort = currentSettings.lastJoinPort.toString(),
                            error = LobbyError(reason = NetworkFailure.NO_WIFI),
                            canHost = !isWeb
                        )
                    )
                    return
                }
                startTextGame(currentGame, MultiplayerRole.Host())
            }

            is FunHouseAction.MpJoinChosen -> {
                stopHostBrowser()
                if (isWeb) {
                    setState(
                        FunHouseState.MultiplayerLobby(
                            game = currentGame,
                            step = LobbyStep.JOIN,
                            searching = false,
                            manualEntryOpen = true,
                            manualAddress = resolveInitialManualAddress(),
                            manualPort = resolveInitialManualPort(),
                            canHost = false
                        )
                    )
                } else {
                    setState(
                        FunHouseState.MultiplayerLobby(
                            game = currentGame,
                            step = LobbyStep.JOIN,
                            searching = true,
                            hosts = emptyList(),
                            manualEntryOpen = false,
                            manualAddress = currentSettings.lastJoinAddress,
                            manualPort = currentSettings.lastJoinPort.toString(),
                            canHost = true
                        )
                    )
                    startHostBrowser(currentGame.nickName)
                }
            }

            is FunHouseAction.MpHostPicked -> {
                val host = action.host
                stopHostBrowser()
                saveLastJoinAddress(host.address, host.port)
                val role = MultiplayerRole.Join(host.address, host.port, host.hostHandle)
                lastJoinRole = role
                lastJoinWasManual = false
                startTextGame(currentGame, role)
            }

            is FunHouseAction.MpManualEntryOpened -> {
                if (state is FunHouseState.MultiplayerLobby) {
                    setState(
                        state.copy(
                            manualEntryOpen = true,
                            addressError = false,
                            portError = false
                        )
                    )
                }
            }

            is FunHouseAction.MpSearchAgain -> {
                if (state is FunHouseState.MultiplayerLobby && !isWeb) {
                    stopHostBrowser()
                    setState(
                        state.copy(
                            hosts = emptyList(),
                            searching = true,
                            error = null
                        )
                    )
                    startHostBrowser(currentGame.nickName)
                }
            }

            is FunHouseAction.MpManualConnect -> {
                val addressValid = isValidJoinAddress(action.address)
                val portValid = isValidJoinPort(action.port)
                if (!addressValid || !portValid) {
                    if (state is FunHouseState.MultiplayerLobby) {
                        setState(
                            state.copy(
                                manualEntryOpen = true,
                                manualAddress = action.address,
                                manualPort = action.port,
                                addressError = !addressValid,
                                portError = !portValid
                            )
                        )
                    }
                    return
                }
                val cleanAddr = action.address.trim()
                val cleanPort = action.port.trim().toInt()
                if (isWeb && webLaunchParams != null) {
                    sessionManualJoinOverride = cleanAddr to cleanPort
                }
                stopHostBrowser()
                saveLastJoinAddress(cleanAddr, cleanPort)
                val role = MultiplayerRole.Join(cleanAddr, cleanPort)
                lastJoinRole = role
                lastJoinWasManual = true
                startTextGame(currentGame, role)
            }

            is FunHouseAction.MpRetry -> {
                lastJoinRole?.let { role ->
                    stopHostBrowser()
                    startTextGame(currentGame, role)
                }
            }

            FunHouseAction.RetryClicked -> {
                setState(FunHouseState.Loading)
                getGamesList()
            }

            is FunHouseAction.CommandEntered -> {
                sendIntentCommand(FunHouseIntentCommand.CommandEntered(action.command))
            }

            is FunHouseAction.SettingsUpdated -> {
                sendIntentCommand(FunHouseIntentCommand.SettingsUpdated(action.settings))
            }

            is FunHouseAction.GameAboutClicked -> {
                setState(FunHouseState.AboutGameState(action.game))
            }

            FunHouseAction.ToggleVoice -> {
                val newUsingVoice = !currentSettings.usingVoice
                currentSettings.usingVoice = newUsingVoice
                currentSettings.save()
                when (state) {
                    is FunHouseState.NativeTextGamePlay -> {
                        setState(state.copy(usingVoice = newUsingVoice))
                    }
                    is FunHouseState.TextGamePlay -> {
                        setState(state.copy(usingVoice = newUsingVoice))
                    }
                    else -> {}
                }
            }

            is FunHouseAction.GameHelpClicked -> {
                if (action.game.helpFile.fileName.isNotEmpty()) {
                    setState(FunHouseState.GameHelpState(action.game))
                }
            }
        }
    }

    private fun buildTerminalCallback(sessionId: Long): TerminalDataCallback {
        return TerminalDataCallback { newData ->
            try {
                Thread.sleep(currentGame.printDelay.toLong())
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return@TerminalDataCallback
            }
            sendIntentCommand(FunHouseIntentCommand.TerminalTextReceived(sessionId, newData))
        }
    }

    private fun startTextGame(game: Game, role: MultiplayerRole) {
        currentGame = game
        currentSettings.currentGame = game
        val sid = ++gameSessionId
        networkStatus = NetworkStatus.Idle
        establishedConnectionInSession = false
        textView = ""
        clearTerminalText()

        val engine = if (game.composableTextGame) (game.gameClass ?: gameLibrary) else gameLibrary
        engine.registerTerminalCallback(buildTerminalCallback(sid))
        engine.registerNetworkStatusCallback { status ->
            sendIntentCommand(FunHouseIntentCommand.NetworkStatusChanged(sid, status))
        }
        engine.start(game.nickName, role)

        if (game.composableTextGame) {
            setState(
                FunHouseState.TextGamePlay(
                    game = game,
                    textView = textView,
                    usingVoice = settings.usingVoice,
                    networkStatus = networkStatus
                )
            )
        } else {
            setState(
                FunHouseState.NativeTextGamePlay(
                    game = game,
                    textView = textView,
                    usingVoice = settings.usingVoice,
                    networkStatus = networkStatus
                )
            )
        }
    }

    private fun stopActiveEngine() {
        gameSessionId++
        try {
            if (::currentGame.isInitialized) {
                val engine = if (currentGame.composableTextGame) (currentGame.gameClass ?: gameLibrary) else gameLibrary
                engine.registerNetworkStatusCallback(null)
                engine.stop()
            } else {
                gameLibrary.registerNetworkStatusCallback(null)
                gameLibrary.stop()
            }
        } catch (e: Exception) {
            GcLog.e("Error stopping game engine", e)
        }
    }

    private fun startHostBrowser(gameNickName: String) {
        val browser = HostBrowser(gameNickName)
        hostBrowser = browser
        browser.start(
            onHostsChanged = { list ->
                sendIntentCommand(FunHouseIntentCommand.MpHostsUpdated(list))
            },
            onSearchFinished = {
                sendIntentCommand(FunHouseIntentCommand.MpSearchFinished)
            }
        )
    }

    private fun stopHostBrowser() {
        hostBrowser?.stop()
        hostBrowser = null
    }

    private fun resolveAutoJoinTarget(): Pair<String, Int>? {
        if (!isWeb || !hasUrlAddress) return null
        sessionManualJoinOverride?.let { return it }
        val params = webLaunchParams ?: return null
        val ip = params.ip ?: return null
        return ip to params.effectivePort()
    }

    private fun resolveInitialManualAddress(): String =
        sessionManualJoinOverride?.first ?: webLaunchParams?.ip ?: currentSettings.lastJoinAddress

    private fun resolveInitialManualPort(): String =
        (sessionManualJoinOverride?.second
            ?: webLaunchParams?.port
            ?: if (hasUrlAddress) DEFAULT_GAME_PORT else currentSettings.lastJoinPort).toString()

    private fun joinMultiplayerDirectly(game: Game, address: String, port: Int) {
        stopHostBrowser()
        saveLastJoinAddress(address, port)
        val role = MultiplayerRole.Join(address, port)
        lastJoinRole = role
        lastJoinWasManual = true
        GcLog.d("Auto-joining ${game.nickName} at $address:$port from web URL params")
        startTextGame(game, role)
    }

    private fun saveLastJoinAddress(address: String, port: Int) {
        currentSettings.lastJoinAddress = address
        currentSettings.lastJoinPort = port
        currentSettings.save()
    }

    private fun getGamesList() {
        val vm = this

        viewModelScope.launch(Dispatchers.IO) {
            val gameList = GameList.restore()

            if (gameList != null) {
                vm.gameList = gameList
                vm.gameList = vm.gameList.copy(games = vm.gameList.games!!.sortedBy { it.title })
                sendIntentCommand(FunHouseIntentCommand.GotoLoaded(vm.gameList, false))
            } else {
                setState(FunHouseState.Error)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopHostBrowser()
        stopActiveEngine()
    }

    private fun isThreadBasedGame(game: Game): Boolean {
        if (game.nickName == "eliza") return false
        if (game.nickName.startsWith("wander")) return false
        if (game.nickName == "chess") return false
        if (game.nickName == "adventure") return false
        if (game.nickName == "secretforest") return false
        if (game.nickName == "hangman") return false
        if (game.nickName == "castle" || game.nickName == "mansion" || game.nickName == "dinkum" || game.nickName == "wizardscastle" || game.nickName == "chimaera" || game.nickName == "spacewars" || game.nickName == "blackjack") return false
        if (game.nickName == "funhouse" || game.nickName == "funhousesingle" || game.nickName == "island" || game.nickName == "islandsingle" || game.nickName == "aegisquest" || game.nickName == "aegisquestsingle" || game.nickName == "steamboat" || game.nickName == "steamboatsingle" || game.nickName == "pinocchio" || game.nickName == "pinocchiosingle" || game.nickName == "peter" || game.nickName == "petersingle" || game.nickName == "robinhood" || game.nickName == "robinhoodsingle" || game.nickName == "winnie" || game.nickName == "winniesingle" || game.nickName == "nutcracker" || game.nickName == "nutcrackersingle" || game.nickName == "oz" || game.nickName == "ozsingle" || game.nickName == "gulliver" || game.nickName == "gulliversingle" || game.nickName == "alice" || game.nickName == "alicesingle") return false
        return game.composableTextGame || (!game.composableGame && !game.activityGame)
    }
}

enum class LobbyStep {
    CHOOSE,
    JOIN
}

data class LobbyError(
    val reason: NetworkFailure,
    val address: String? = null,
    val port: Int? = null,
    val detail: String = ""
)

sealed interface FunHouseState {
    data object Initial : FunHouseState
    data object Loading : FunHouseState
    data class Loaded(
        val gameList: GameList,
        val cached: Boolean = false,
        val gameType: GameType? = null,
        val forceType: Boolean? = null,
        val showNoWifiDialog: Boolean = false
    ) : FunHouseState
    data object Error : FunHouseState
    data class MultiplayerLobby(
        val game: Game,
        val step: LobbyStep = LobbyStep.CHOOSE,
        val hosts: List<DiscoveredHost> = emptyList(),
        val searching: Boolean = false,
        val manualEntryOpen: Boolean = false,
        val manualAddress: String = "",
        val manualPort: String = DEFAULT_GAME_PORT.toString(),
        val addressError: Boolean = false,
        val portError: Boolean = false,
        val error: LobbyError? = null,
        val canHost: Boolean = true
    ) : FunHouseState
    data class NativeTextGamePlay(
        val game: Game,
        val textView: String,
        val usingVoice: Boolean,
        val resume: Boolean = false,
        val networkStatus: NetworkStatus = NetworkStatus.Idle
    ) : FunHouseState
    data class TextGamePlay(
        val game: Game,
        val textView: String,
        val usingVoice: Boolean,
        val resume: Boolean = false,
        val networkStatus: NetworkStatus = NetworkStatus.Idle
    ) : FunHouseState
    data class ComposableGamePlay(val game: Game, val resume: Boolean = false) : FunHouseState
    data class ActivityGamePlay(val game: Game, val resume: Boolean = false) : FunHouseState
    data class GameNotes(val game: Game, val filename: String, val notes: GcNotes) : FunHouseState
    data class SettingsState(val settings: Settings) : FunHouseState
    data object AboutState : FunHouseState
    data class PrivacyState(val fromAbout: Boolean = false) : FunHouseState
    data class AboutGameState(val game: Game) : FunHouseState
    data class GameHelpState(val game: Game) : FunHouseState
    data object ExitState : FunHouseState
    data class WebPageState(val url: String) : FunHouseState
}

sealed interface FunHouseIntentCommand {
    data object Initial : FunHouseIntentCommand
    data class GotoLoaded(val gameList: GameList, val cached: Boolean) : FunHouseIntentCommand
    data class FunHouseActionClickedCommand(val action: FunHouseAction) : FunHouseIntentCommand
    data class CommandEntered(val command: String) : FunHouseIntentCommand
    data class SettingsUpdated(val settings: Settings) : FunHouseIntentCommand
    data class UpdateGameType(val gameType: GameType?) : FunHouseIntentCommand
    data class MpHostsUpdated(val hosts: List<DiscoveredHost>) : FunHouseIntentCommand
    data object MpSearchFinished : FunHouseIntentCommand
    data class NetworkStatusChanged(val sessionId: Long, val status: NetworkStatus) : FunHouseIntentCommand
    data class TerminalTextReceived(val sessionId: Long, val text: String) : FunHouseIntentCommand
}

sealed interface FunHouseAction {
    data object BackClicked : FunHouseAction
    data object RetryClicked : FunHouseAction
    data class GameStartClicked(val game: Game) : FunHouseAction
    data class GameResumeClicked(val game: Game) : FunHouseAction
    data class CommandEntered(val command: String) : FunHouseAction
    data class SettingsUpdated(val settings: Settings) : FunHouseAction
    data object ToggleVoice : FunHouseAction
    data class GameAboutClicked(val game: Game) : FunHouseAction
    data class GameHelpClicked(val game: Game) : FunHouseAction
    data object NotesClicked : FunHouseAction
    data object NotesExited : FunHouseAction
    data object AboutClicked : FunHouseAction
    data object PrivacyClicked : FunHouseAction
    data object HomeClicked : FunHouseAction
    data class GotoUrl(val url: String) : FunHouseAction
    data object MpHostChosen : FunHouseAction
    data object MpJoinChosen : FunHouseAction
    data class MpHostPicked(val host: DiscoveredHost) : FunHouseAction
    data object MpManualEntryOpened : FunHouseAction
    data class MpManualConnect(val address: String, val port: String) : FunHouseAction
    data object MpSearchAgain : FunHouseAction
    data object MpRetry : FunHouseAction
    data object MultiplayerWifiUnavailable : FunHouseAction
    data object DismissNoWifiDialog : FunHouseAction
}
