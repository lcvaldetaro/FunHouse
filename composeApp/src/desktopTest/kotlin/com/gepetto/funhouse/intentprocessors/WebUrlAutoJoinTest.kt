package com.gepetto.funhouse.intentprocessors

import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.GameInterface
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.DEFAULT_GAME_PORT
import com.funhouse.shared.common.models.Game
import com.funhouse.shared.common.models.MultiplayerRole
import com.funhouse.shared.common.models.NetworkFailure
import com.funhouse.shared.common.models.NetworkStatus
import com.funhouse.shared.common.models.Settings
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.network.WebConnectionParams
import com.funhouse.shared.common.network.WebConnectionParser
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WebUrlAutoJoinTest {

    private class FakeEngine : GameInterface {
        val startedRoles = mutableListOf<MultiplayerRole>()
        var stopCount = 0
        override fun sendCommand(command: String): Int = 0
        override fun start() {}
        override fun start(gameNickName: String) {}
        override fun start(gameNickName: String, role: MultiplayerRole) {
            startedRoles += role
        }
        override fun registerTerminalCallback(callback: TerminalDataCallback) {}
        override fun stop() {
            stopCount++
        }
    }

    private fun withIsolatedSettingsDir(block: () -> Unit) {
        val savedPackageFolder = AppData.packageFolder
        val savedSettings = currentSettings
        val testDir = File("build/testfiles/web_url_autojoin")
        if (testDir.exists()) {
            testDir.deleteRecursively()
        }
        testDir.mkdirs()
        try {
            AppData.packageFolder = "build/testfiles/web_url_autojoin"
            currentSettings = Settings()
            block()
        } finally {
            AppData.packageFolder = savedPackageFolder
            currentSettings = savedSettings
            if (testDir.exists()) {
                testDir.deleteRecursively()
            }
        }
    }

    private fun newMpGame(engine: FakeEngine): Game = Game(
        nickName = "mptest",
        title = "MP Test",
        multiPlayer = true,
        composableTextGame = true,
        gameClass = engine
    )

    private fun FunHouseIntentProcessor.dispatchAction(action: FunHouseAction) {
        onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(action),
            peekStateStack()
        )
    }

    private fun FunHouseIntentProcessor.dispatchFailure(
        reason: NetworkFailure = NetworkFailure.CONNECT_FAILED,
        address: String = "192.168.1.50",
        port: Int = 8082
    ) {
        onIntentCommand(
            FunHouseIntentCommand.NetworkStatusChanged(
                activeGameSessionId,
                NetworkStatus.Failed(reason, address, port)
            ),
            peekStateStack()
        )
    }

    @Test
    fun testWebUrlIpAndPortAutoJoinsDirectly() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50&port=8082", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))

        assertEquals(listOf<MultiplayerRole>(MultiplayerRole.Join("192.168.1.50", 8082)), engine.startedRoles)
        assertIs<FunHouseState.TextGamePlay>(processor.peekStateStack())
        assertEquals("192.168.1.50", currentSettings.lastJoinAddress)
        assertEquals(8082, currentSettings.lastJoinPort)
    }

    @Test
    fun testWebUrlIpWithoutPortDefaultsToDefaultGamePort() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))

        assertEquals(listOf<MultiplayerRole>(MultiplayerRole.Join("192.168.1.50", DEFAULT_GAME_PORT)), engine.startedRoles)
        assertIs<FunHouseState.TextGamePlay>(processor.peekStateStack())
    }

    @Test
    fun testWebUrlPortOnlyPrefillsWithoutAutoJoinAndRespectsManualOverride() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?port=9000", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))

        assertTrue(engine.startedRoles.isEmpty())
        val choose = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.CHOOSE, choose.step)
        assertEquals("9000", choose.manualPort)
        assertFalse(choose.canHost)

        processor.dispatchAction(FunHouseAction.MpJoinChosen)
        val join = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.JOIN, join.step)
        assertTrue(join.manualEntryOpen)
        assertEquals("9000", join.manualPort)

        processor.dispatchAction(FunHouseAction.MpManualConnect("192.168.1.20", "8085"))
        assertEquals(listOf<MultiplayerRole>(MultiplayerRole.Join("192.168.1.20", 8085)), engine.startedRoles)

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        assertEquals(1, engine.startedRoles.size)
        val nextChoose = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.CHOOSE, nextChoose.step)
        assertEquals("192.168.1.20", nextChoose.manualAddress)
        assertEquals("8085", nextChoose.manualPort)
    }

    @Test
    fun testWebNoUrlParamsUsesSavedSettings() = withIsolatedSettingsDir {
        currentSettings.lastJoinAddress = "10.0.0.77"
        currentSettings.lastJoinPort = 8099
        currentSettings.save()

        val engine = FakeEngine()
        val mpGame = newMpGame(engine)

        for (provider in listOf<() -> WebConnectionParams?>({ null }, { WebConnectionParams() })) {
            val processor = FunHouseIntentProcessor(
                loadInitialGames = false,
                isWeb = true,
                webLaunchParamsProvider = provider,
                screenViewLogger = {}
            )

            processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))

            assertTrue(engine.startedRoles.isEmpty())
            val lobby = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
            assertEquals(LobbyStep.CHOOSE, lobby.step)
            assertEquals("10.0.0.77", lobby.manualAddress)
            assertEquals("8099", lobby.manualPort)
            assertFalse(lobby.canHost)
        }
    }

    @Test
    fun testWebPlainLaunchDoesNotAutoJoinAfterManualConnect() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { null },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        processor.dispatchAction(FunHouseAction.MpJoinChosen)
        processor.dispatchAction(FunHouseAction.MpManualConnect("192.168.1.99", "8085"))
        assertEquals(listOf<MultiplayerRole>(MultiplayerRole.Join("192.168.1.99", 8085)), engine.startedRoles)

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        assertEquals(1, engine.startedRoles.size)
        val lobby = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.CHOOSE, lobby.step)
    }

    @Test
    fun testWebAutoJoinFailureFallsBackToJoinLobbyAndSupportsRetryAndBack() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50&port=8082", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        processor.dispatchFailure(NetworkFailure.CONNECT_FAILED, "192.168.1.50", 8082)

        val failedLobby = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.JOIN, failedLobby.step)
        assertTrue(failedLobby.manualEntryOpen)
        assertEquals("192.168.1.50", failedLobby.manualAddress)
        assertEquals("8082", failedLobby.manualPort)
        assertNotNull(failedLobby.error)
        assertFalse(failedLobby.canHost)
        assertEquals(1, engine.stopCount)

        processor.dispatchAction(FunHouseAction.MpRetry)
        assertEquals(
            listOf<MultiplayerRole>(
                MultiplayerRole.Join("192.168.1.50", 8082),
                MultiplayerRole.Join("192.168.1.50", 8082)
            ),
            engine.startedRoles
        )

        processor.dispatchFailure(NetworkFailure.CONNECT_FAILED, "192.168.1.50", 8082)
        processor.dispatchAction(FunHouseAction.BackClicked)
        val choose = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.CHOOSE, choose.step)

        processor.dispatchAction(FunHouseAction.MpJoinChosen)
        val join = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.JOIN, join.step)
        assertEquals("192.168.1.50", join.manualAddress)
        assertEquals("8082", join.manualPort)
        assertEquals(2, engine.startedRoles.size)
    }

    @Test
    fun testWebUrlIpManualOverrideBeatsUrlForSession() = withIsolatedSettingsDir {
        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = true,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50&port=8082", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        processor.dispatchFailure(NetworkFailure.CONNECT_FAILED, "192.168.1.50", 8082)
        processor.dispatchAction(FunHouseAction.MpManualConnect("192.168.1.99", "8085"))

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))
        assertEquals(
            listOf<MultiplayerRole>(
                MultiplayerRole.Join("192.168.1.50", 8082),
                MultiplayerRole.Join("192.168.1.99", 8085),
                MultiplayerRole.Join("192.168.1.99", 8085)
            ),
            engine.startedRoles
        )

        processor.dispatchFailure(NetworkFailure.CONNECT_FAILED, "192.168.1.99", 8085)
        processor.dispatchAction(FunHouseAction.BackClicked)
        processor.dispatchAction(FunHouseAction.MpJoinChosen)
        val join = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.JOIN, join.step)
        assertEquals("192.168.1.99", join.manualAddress)
        assertEquals("8085", join.manualPort)
    }

    @Test
    fun testNativeTargetIgnoresWebUrlParams() = withIsolatedSettingsDir {
        currentSettings.lastJoinAddress = "10.0.0.77"
        currentSettings.lastJoinPort = 8099
        currentSettings.save()

        val engine = FakeEngine()
        val mpGame = newMpGame(engine)
        val processor = FunHouseIntentProcessor(
            loadInitialGames = false,
            isWeb = false,
            webLaunchParamsProvider = { WebConnectionParser.parseLinkParameters("?ip=192.168.1.50&port=8082", null) },
            screenViewLogger = {}
        )

        processor.dispatchAction(FunHouseAction.GameStartClicked(mpGame))

        assertTrue(engine.startedRoles.isEmpty())
        val lobby = assertIs<FunHouseState.MultiplayerLobby>(processor.peekStateStack())
        assertEquals(LobbyStep.CHOOSE, lobby.step)
        assertTrue(lobby.canHost)
        assertEquals("10.0.0.77", lobby.manualAddress)
        assertEquals("8099", lobby.manualPort)
    }
}
