package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.net.HostProbeResult
import com.funhouse.feature.funhouseenginekotlin.net.probeHostInfo
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.DEFAULT_SETTINGS_FILE
import com.funhouse.shared.common.models.MAX_PLAYER_NAME_LENGTH
import com.funhouse.shared.common.models.MultiplayerRole
import com.funhouse.shared.common.models.NetworkStatus
import com.funhouse.shared.common.models.Settings
import com.funhouse.shared.common.models.currentSettings
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import jni.GengameKotlin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class PlayerNameCommandTest {

    private fun withIsolatedTestDir(block: (File) -> Unit) {
        val savedPackageFolder = AppData.packageFolder
        val savedSettings = currentSettings
        val savedAutoSave = currentSettings.autoSave
        val savedAutoRestore = currentSettings.autoRestore
        val savedCurrentGame = currentSettings.currentGame
        val testDir = File("build/testfiles/player_name")
        if (testDir.exists()) {
            testDir.deleteRecursively()
        }
        testDir.mkdirs()
        try {
            AppData.packageFolder = "build/testfiles/player_name"
            currentSettings = Settings(autoSave = false, autoRestore = false, currentGame = null)
            block(testDir)
        } finally {
            AppData.packageFolder = savedPackageFolder
            savedSettings.autoSave = savedAutoSave
            savedSettings.autoRestore = savedAutoRestore
            savedSettings.currentGame = savedCurrentGame
            currentSettings = savedSettings
            if (testDir.exists()) {
                testDir.deleteRecursively()
            }
        }
    }

    private fun waitFor(timeoutMs: Long = 5_000, condition: () -> Boolean): Boolean {
        val start = System.currentTimeMillis()
        while (!condition()) {
            if (System.currentTimeMillis() - start > timeoutMs) {
                return false
            }
            Thread.sleep(25)
        }
        return true
    }

    private fun newEngine(
        statusOut: AtomicReference<NetworkStatus>? = null,
        outputOut: StringBuffer? = null
    ): GengameKotlin {
        val engine = GengameKotlin()
        engine.isUnitTest = true
        if (statusOut != null) {
            engine.registerNetworkStatusCallback { statusOut.set(it) }
        }
        if (outputOut != null) {
            engine.registerTerminalCallback(object : TerminalDataCallback {
                override fun onNewTerminalDataReceived(data: String) {
                    outputOut.append(data)
                }
            })
        }
        return engine
    }

    @Test
    fun testSettingsRestoreUnifiesNicknameAndHandleAndSanitizesUnknown() = withIsolatedTestDir { testDir ->
        // Case A: playerNickName set, playerHandle empty
        File(testDir, DEFAULT_SETTINGS_FILE).writeText("""{"playerNickName":"Luiz","playerHandle":""}""")
        val sA = Settings.restore()
        assertEquals("Luiz", sA.playerNickName)
        assertEquals("Luiz", sA.playerHandle)

        // Case B: playerNickName empty, playerHandle set
        File(testDir, DEFAULT_SETTINGS_FILE).writeText("""{"playerNickName":"","playerHandle":"Captain"}""")
        val sB = Settings.restore()
        assertEquals("Captain", sB.playerNickName)
        assertEquals("Captain", sB.playerHandle)

        // Case C: playerNickName is "Unknown"
        File(testDir, DEFAULT_SETTINGS_FILE).writeText("""{"playerNickName":"Unknown","playerHandle":""}""")
        val sC = Settings.restore()
        assertEquals("", sC.playerNickName)
        assertEquals("", sC.playerHandle)
        assertEquals("", currentSettings.playerNickName)
        assertEquals("", currentSettings.playerHandle)

        // Case D: unknown key ignored (D-11)
        File(testDir, DEFAULT_SETTINGS_FILE).writeText("""{"playerHandle":"Ana","futureField":1}""")
        val sD = Settings.restore()
        assertEquals("Ana", sD.playerNickName)
        assertEquals("Ana", sD.playerHandle)

        // Case E: control chars stripped, whitespace collapsed, capped at MAX_PLAYER_NAME_LENGTH
        File(testDir, DEFAULT_SETTINGS_FILE).writeText(
            """{"playerNickName":"  Captain\n  LongName1234567890  ","playerHandle":""}"""
        )
        val sE = Settings.restore()
        val expected = "Captain LongName1234567890".take(MAX_PLAYER_NAME_LENGTH).trim()
        assertEquals(expected, sE.playerNickName)
        assertEquals(expected, sE.playerHandle)
        assertTrue(sE.playerHandle.length <= MAX_PLAYER_NAME_LENGTH)
        assertFalse(sE.playerHandle.contains('\n'))
    }

    @Test
    fun testSettingsRestoreCreatesPlayerIdOnce() = withIsolatedTestDir { testDir ->
        assertEquals("", Settings().playerId)
        File(testDir, DEFAULT_SETTINGS_FILE).writeText("""{"playerHandle":"Ana"}""")
        val first = Settings.restore()
        assertTrue(
            Regex("^[0-9a-f]{16}$").matches(first.playerId),
            "Expected 16 hex digits, got '${first.playerId}'"
        )
        val savedJson = File(testDir, DEFAULT_SETTINGS_FILE).readText()
        assertTrue(savedJson.contains(first.playerId), "playerId must be persisted to disk")

        val second = Settings.restore()
        assertEquals(first.playerId, second.playerId)
    }

    @Test
    fun testSinglePlayerNameCommandPersistsToSettingsAndKeepsRoleAndDescription() = withIsolatedTestDir {
        val out = StringBuffer()
        val engine = newEngine(outputOut = out)
        try {
            currentSettings = Settings(
                autoSave = false,
                autoRestore = false,
                playerNickName = "OldName",
                playerHandle = "OldName",
                handleType = "Wizard",
                handleDescription = "A master of arcane spells and ancient lore"
            )
            currentSettings.save()

            engine.start("funhousesingle", isMultiplayer = false)
            assertTrue(waitFor { out.toString().contains("Would you like instructions?") })
            out.setLength(0)
            engine.sendCommand("no")
            assertTrue(waitFor { out.toString().contains("You are") })

            out.setLength(0)
            engine.sendCommand("name Captain Luiz")
            assertTrue(
                waitFor { out.toString().contains("Your name was changed from OldName to Captain Luiz.") },
                "Unexpected output: $out"
            )
            assertEquals(0, engine.players[1]!!.numMovements, "name command must not cost a movement")

            out.setLength(0)
            engine.sendCommand("players")
            assertTrue(waitFor { out.toString().contains("Captain Luiz") }, "players output: $out")

            val reloaded = Settings.restore()
            assertEquals("Captain Luiz", reloaded.playerNickName)
            assertEquals("Captain Luiz", reloaded.playerHandle)
            assertEquals("Wizard", reloaded.handleType)
            assertEquals("A master of arcane spells and ancient lore", reloaded.handleDescription)
        } finally {
            engine.stopNetwork()
        }
    }

    @Test
    fun testNewhandleAliasAndQuotedNamesWork() = withIsolatedTestDir {
        val out = StringBuffer()
        val engine = newEngine(outputOut = out)
        try {
            currentSettings = Settings(autoSave = false, autoRestore = false, playerHandle = "OldName", playerNickName = "OldName")
            currentSettings.save()

            engine.start("funhousesingle", isMultiplayer = false)
            assertTrue(waitFor { out.toString().contains("Would you like instructions?") })
            engine.sendCommand("no")
            assertTrue(waitFor { out.toString().contains("You are") })

            out.setLength(0)
            engine.sendCommand("newhandle \"Sir Robin\"")
            assertTrue(
                waitFor { out.toString().contains("Your name was changed from OldName to Sir Robin.") },
                "Unexpected output: $out"
            )
            val reloaded = Settings.restore()
            assertEquals("Sir Robin", reloaded.playerNickName)
            assertEquals("Sir Robin", reloaded.playerHandle)
        } finally {
            engine.stopNetwork()
        }
    }

    @Test
    fun testNameWithoutArgsPrintsCurrentNameAndUsage() = withIsolatedTestDir {
        val out = StringBuffer()
        val engine = newEngine(outputOut = out)
        try {
            currentSettings = Settings(autoSave = false, autoRestore = false, playerHandle = "Alpha", playerNickName = "Alpha")
            currentSettings.save()

            engine.start("funhousesingle", isMultiplayer = false)
            assertTrue(waitFor { out.toString().contains("Would you like instructions?") })
            engine.sendCommand("no")
            assertTrue(waitFor { out.toString().contains("You are") })

            out.setLength(0)
            engine.sendCommand("name")
            assertTrue(
                waitFor {
                    out.toString().contains("Your current name is") &&
                        out.toString().contains("Usage: name <new_name>")
                },
                "Unexpected output: $out"
            )
            val reloaded = Settings.restore()
            assertEquals("Alpha", reloaded.playerHandle)
            assertEquals("Alpha", reloaded.playerNickName)
        } finally {
            engine.stopNetwork()
        }
    }

    @Test
    fun testNameValidationRejectsTooLong() = withIsolatedTestDir {
        val out = StringBuffer()
        val engine = newEngine(outputOut = out)
        try {
            currentSettings = Settings(autoSave = false, autoRestore = false, playerHandle = "Alpha", playerNickName = "Alpha")
            currentSettings.save()

            engine.start("funhousesingle", isMultiplayer = false)
            assertTrue(waitFor { out.toString().contains("Would you like instructions?") })
            engine.sendCommand("no")
            assertTrue(waitFor { out.toString().contains("You are") })

            out.setLength(0)
            val tooLong = "A".repeat(25)
            engine.sendCommand("name $tooLong")
            assertTrue(
                waitFor { out.toString().contains("too long") && out.toString().contains("24") },
                "Unexpected output: $out"
            )
            val reloaded = Settings.restore()
            assertEquals("Alpha", reloaded.playerHandle)
            assertEquals("Alpha", reloaded.playerNickName)
        } finally {
            engine.stopNetwork()
        }
    }

    @Test
    fun testSaveAndRestorePreservesUpdatedSettingsName() = withIsolatedTestDir { testDir ->
        val out = StringBuffer()
        val engine = newEngine(outputOut = out)
        try {
            currentSettings = Settings(autoSave = true, autoRestore = false, playerHandle = "InitialName", playerNickName = "InitialName")
            currentSettings.save()

            engine.start("funhousesingle", isMultiplayer = false)
            assertTrue(waitFor { out.toString().contains("Would you like instructions?") })
            engine.sendCommand("no")
            assertTrue(waitFor { out.toString().contains("You are") })

            // Check A: post-rename autoSave writes funhouse_single.sav.json immediately
            out.setLength(0)
            engine.sendCommand("name AutoSavedName")
            assertTrue(
                waitFor { out.toString().contains("Your name was changed from InitialName to AutoSavedName.") },
                "Unexpected output: $out"
            )
            val autoSaveFile = File(testDir, "funhouse/funhouse_single.sav.json")
            assertTrue(waitFor { autoSaveFile.exists() && autoSaveFile.readText().contains("AutoSavedName") })

            // Check B: restore over a stale save slot preserves permanent settings name
            out.setLength(0)
            engine.sendCommand("save slot1")
            assertTrue(waitFor { out.toString().contains("Game saved successfully") }, "Save slot1 output: $out")
            val slot1File = File(testDir, "funhouse/funhouse_single_slot1.sav.json")
            assertTrue(slot1File.exists())
            assertTrue(slot1File.readText().contains("AutoSavedName"))

            out.setLength(0)
            engine.sendCommand("name PermanentName")
            assertTrue(
                waitFor { out.toString().contains("Your name was changed from AutoSavedName to PermanentName.") },
                "Unexpected output: $out"
            )
            assertTrue(slot1File.readText().contains("AutoSavedName"))
            assertFalse(slot1File.readText().contains("PermanentName"))

            out.setLength(0)
            engine.sendCommand("restore slot1")
            assertTrue(waitFor { out.toString().contains("Game restored successfully") }, "Restore slot1 output: $out")

            out.setLength(0)
            engine.sendCommand("players")
            assertTrue(waitFor { out.toString().contains("PermanentName") }, "players output after restore: $out")
            assertFalse(out.toString().contains("AutoSavedName"), "restore must not revert Player 1 name: $out")
        } finally {
            engine.stopNetwork()
        }
    }

    @Test
    fun testMultiplayerHostRenamePersistsToHostSettingsAndNotifiesRoom() = withIsolatedTestDir {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val hostOutput = StringBuffer()
        val clientOutput = StringBuffer()

        val hostSettings = Settings(
            playerNickName = "HostOne",
            playerHandle = "HostOne",
            handleType = "Ghost",
            handleDescription = "A spooky phantom drifting between rooms"
        ).also { it.save("host_settings.json") }
        val clientSettings = Settings(
            playerNickName = "Guest",
            playerHandle = "Guest",
            handleType = "Pirate",
            handleDescription = "A swashbuckling buccaneer seeking plunder"
        ).also { it.save("client_settings.json") }

        val host = newEngine(statusOut = hostStatus, outputOut = hostOutput).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client = newEngine(statusOut = clientStatus, outputOut = clientOutput).apply {
            settingsProvider = { clientSettings }
            settingsFileName = "client_settings.json"
        }

        try {
            host.start("funhouse", MultiplayerRole.Host(8110))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertTrue(waitFor { hostOutput.toString().contains("Would you like instructions?") })
            host.sendCommand("no")
            assertTrue(waitFor { hostOutput.toString().contains("You are") })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8110))
            assertTrue(waitFor { clientStatus.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(waitFor { clientOutput.toString().contains("Would you like instructions?") })

            host.players[2]!!.myPosition = host.players[1]!!.myPosition

            hostOutput.setLength(0)
            clientOutput.setLength(0)
            host.sendCommand("name MasterHost")
            assertTrue(
                waitFor { hostOutput.toString().contains("Your name was changed from HostOne to MasterHost.") },
                "Host output: $hostOutput"
            )
            assertTrue(
                waitFor { clientOutput.toString().contains("HostOne is now known as MasterHost.") },
                "Client output: $clientOutput"
            )

            val savedHost = Settings.restore("host_settings.json")
            assertEquals("MasterHost", savedHost.playerNickName)
            assertEquals("MasterHost", savedHost.playerHandle)
            assertEquals("Ghost", savedHost.handleType)
            assertEquals("Guest", Settings.restore("client_settings.json").playerHandle)

            val probe = runBlocking { probeHostInfo("127.0.0.1", 8110) }
            val info = assertIs<HostProbeResult.Info>(probe).info
            assertEquals("MasterHost", info.hostHandle)
        } finally {
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testMultiplayerClientRenamePersistsToClientSettingsAndAllowsRejoin() = withIsolatedTestDir {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientOutput = StringBuffer()

        val hostSettings = Settings(playerNickName = "HostOne", playerHandle = "HostOne")
            .also { it.save("host_settings.json") }
        val clientSettings = Settings(
            playerNickName = "Guest",
            playerHandle = "Guest",
            handleType = "Pirate",
            handleDescription = "A swashbuckling buccaneer seeking plunder"
        ).also { it.save("client_settings.json") }

        val host = newEngine(statusOut = hostStatus).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client = newEngine(statusOut = clientStatus, outputOut = clientOutput).apply {
            settingsProvider = { clientSettings }
            settingsFileName = "client_settings.json"
        }
        val client2 = newEngine(statusOut = client2Status)

        try {
            host.start("funhouse", MultiplayerRole.Host(8111))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8111))
            assertTrue(waitFor { clientStatus.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(waitFor { clientOutput.toString().contains("Would you like instructions?") })
            clientOutput.setLength(0)
            client.sendCommand("no")
            assertTrue(waitFor { clientOutput.toString().contains("You are") })

            host.players[2]!!.myPosition = 5
            host.players[2]!!.myPoints = 42

            clientOutput.setLength(0)
            client.sendCommand("name ExplorerMaria")
            assertTrue(
                waitFor { clientOutput.toString().contains("Your name was changed from Guest to ExplorerMaria.") },
                "Client output: $clientOutput"
            )

            val savedClient = Settings.restore("client_settings.json")
            assertEquals("ExplorerMaria", savedClient.playerNickName)
            assertEquals("ExplorerMaria", savedClient.playerHandle)
            assertEquals("Pirate", savedClient.handleType)
            assertEquals("HostOne", Settings.restore("host_settings.json").playerHandle)

            client.stopNetwork()
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            val s2 = Settings.restore("client_settings.json")
            client2.settingsProvider = { s2 }
            client2.settingsFileName = "client_settings.json"
            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8111))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            val remotePlayers = host.players.values.filter { it.index > 1 }
            assertEquals(1, remotePlayers.size)
            assertEquals(2, remotePlayers.first().index)
            assertEquals(5, remotePlayers.first().myPosition)
            assertEquals(42, remotePlayers.first().myPoints)
            assertEquals("ExplorerMaria", remotePlayers.first().handle)
        } finally {
            client2.stopNetwork()
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testMultiplayerRejectsDuplicatePlayerNameCaseInsensitive() = withIsolatedTestDir {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientOutput = StringBuffer()

        val hostSettings = Settings(playerNickName = "HostOne", playerHandle = "HostOne")
            .also { it.save("host_settings.json") }
        val clientSettings = Settings(playerNickName = "Guest", playerHandle = "Guest")
            .also { it.save("client_settings.json") }

        val host = newEngine(statusOut = hostStatus).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client = newEngine(statusOut = clientStatus, outputOut = clientOutput).apply {
            settingsProvider = { clientSettings }
            settingsFileName = "client_settings.json"
        }

        try {
            host.start("funhouse", MultiplayerRole.Host(8112))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8112))
            assertTrue(waitFor { clientStatus.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(waitFor { clientOutput.toString().contains("Would you like instructions?") })
            clientOutput.setLength(0)
            client.sendCommand("no")
            assertTrue(waitFor { clientOutput.toString().contains("You are") })

            clientOutput.setLength(0)
            client.sendCommand("name hostone")
            assertTrue(
                waitFor { clientOutput.toString().contains("already used by another player") },
                "Client output: $clientOutput"
            )
            assertEquals("Guest", host.players[2]?.handle)
            assertEquals("Guest", Settings.restore("client_settings.json").playerHandle)
        } finally {
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testRejoinAfterOfflineRenameReclaimsSlotByPlayerId() = withIsolatedTestDir {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val hostOutput = StringBuffer()
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientOutput = StringBuffer()
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)

        val hostSettings = Settings(playerNickName = "HostOne", playerHandle = "HostOne")
            .also { it.save("host_settings.json") }
        val clientSettings = Settings(playerNickName = "Guest", playerHandle = "Guest")
            .also { it.save("client_settings.json") }

        val host = newEngine(statusOut = hostStatus, outputOut = hostOutput).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client = newEngine(statusOut = clientStatus, outputOut = clientOutput).apply {
            settingsProvider = { clientSettings }
            settingsFileName = "client_settings.json"
        }
        val client2 = newEngine(statusOut = client2Status)

        try {
            host.start("funhouse", MultiplayerRole.Host(8113))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8113))
            assertTrue(waitFor { clientStatus.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(waitFor { clientOutput.toString().contains("Would you like instructions?") })

            val id = Settings.restore("client_settings.json").playerId
            assertTrue(id.isNotBlank())
            assertEquals(id, host.players[2]!!.playerId)
            host.players[2]!!.myPosition = 5
            host.players[2]!!.myPoints = 42
            host.players[1]!!.myPosition = 5

            client.stopNetwork()
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            Settings.restore("client_settings.json").updatePlayerName("Maria", "client_settings.json")
            val s2 = Settings.restore("client_settings.json")
            client2.settingsProvider = { s2 }
            client2.settingsFileName = "client_settings.json"
            hostOutput.setLength(0)

            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8113))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(
                waitFor { hostOutput.toString().contains("Guest is now known as Maria.") },
                "Host output: $hostOutput"
            )

            val remotePlayers = host.players.values.filter { it.index > 1 }
            assertEquals(1, remotePlayers.size)
            assertEquals(2, remotePlayers.first().index)
            assertEquals(42, remotePlayers.first().myPoints)
            assertEquals("Maria", remotePlayers.first().handle)
            assertEquals(id, remotePlayers.first().playerId)
        } finally {
            client2.stopNetwork()
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testLegacySlotWithoutPlayerIdAdoptsIdOnNameRejoin() = withIsolatedTestDir { testDir ->
        val host1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host1Output = StringBuffer()
        val client1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)

        val hostSettings = Settings(playerNickName = "HostOne", playerHandle = "HostOne")
            .also { it.save("host_settings.json") }
        val clientSettings = Settings(playerNickName = "Guest", playerHandle = "Guest")
            .also { it.save("client_settings.json") }

        val host1 = newEngine(statusOut = host1Status, outputOut = host1Output).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client1 = newEngine(statusOut = client1Status).apply {
            settingsProvider = { clientSettings }
            settingsFileName = "client_settings.json"
        }
        val host2 = newEngine(statusOut = host2Status).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client2 = newEngine(statusOut = client2Status)

        try {
            currentSettings.autoRestore = false
            host1.start("funhouse", MultiplayerRole.Host(8114))
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertTrue(waitFor { host1Output.toString().contains("Would you like instructions?") })
            host1.sendCommand("no")
            assertTrue(waitFor { host1Output.toString().contains("You are") })

            client1.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8114))
            assertTrue(waitFor { client1Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            host1.players[2]!!.myPosition = 5
            host1Output.setLength(0)
            host1.sendCommand("save")
            assertTrue(waitFor { host1Output.toString().contains("Game saved successfully") })

            client1.stopNetwork()
            host1.stopNetwork()

            val saveFile = File(testDir, "funhouse/funhouse_multi.sav.json")
            assertTrue(saveFile.exists())
            val stripped = saveFile.readText().replace(Regex(""",?"playerId"\s*:\s*"[^"]*"\s*,?""")) { m ->
                if (m.value.startsWith(",") && m.value.endsWith(",")) "," else ""
            }
            saveFile.writeText(stripped)

            currentSettings.autoRestore = true
            host2.start("funhouse", MultiplayerRole.Host(8114))
            assertTrue(waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertEquals("", host2.players[2]!!.playerId)
            assertEquals(0, host2.players[2]!!.online)

            val s2 = Settings.restore("client_settings.json")
            val clientId = s2.playerId
            assertTrue(clientId.isNotBlank())
            client2.settingsProvider = { s2 }
            client2.settingsFileName = "client_settings.json"
            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8114))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            assertEquals(1, host2.players.values.count { it.index > 1 })
            assertEquals(2, host2.players.values.first { it.index > 1 }.index)
            assertEquals(5, host2.players[2]!!.myPosition)
            assertEquals(clientId, host2.players[2]!!.playerId)
        } finally {
            client2.stopNetwork()
            host2.stopNetwork()
            client1.stopNetwork()
            host1.stopNetwork()
        }
    }

    @Test
    fun testLegacySlotWithoutPlayerIdMatchesCaseInsensitiveOnRejoin() = withIsolatedTestDir { testDir ->
        val host1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host1Output = StringBuffer()
        val client1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host2Output = StringBuffer()
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client2Output = StringBuffer()

        val hostSettings = Settings(playerNickName = "HostOne", playerHandle = "HostOne")
            .also { it.save("host_settings.json") }
        val legacyClientSettings = Settings(playerNickName = "goblin", playerHandle = "goblin")
            .also { it.save("legacy_client_settings.json") }
        val rejoinClientSettings = Settings(playerNickName = "Goblin", playerHandle = "Goblin")
            .also { it.save("rejoin_client_settings.json") }

        val host1 = newEngine(statusOut = host1Status, outputOut = host1Output).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client1 = newEngine(statusOut = client1Status).apply {
            settingsProvider = { legacyClientSettings }
            settingsFileName = "legacy_client_settings.json"
        }
        val host2 = newEngine(statusOut = host2Status, outputOut = host2Output).apply {
            settingsProvider = { hostSettings }
            settingsFileName = "host_settings.json"
        }
        val client2 = newEngine(statusOut = client2Status, outputOut = client2Output).apply {
            settingsProvider = { rejoinClientSettings }
            settingsFileName = "rejoin_client_settings.json"
        }

        try {
            currentSettings.autoRestore = false
            host1.start("funhouse", MultiplayerRole.Host(8115))
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertTrue(waitFor { host1Output.toString().contains("Would you like instructions?") })
            host1.sendCommand("no")
            assertTrue(waitFor { host1Output.toString().contains("You are") })

            client1.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8115))
            assertTrue(waitFor { client1Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            host1.players[2]!!.myPosition = 5
            host1Output.setLength(0)
            host1.sendCommand("save")
            assertTrue(waitFor { host1Output.toString().contains("Game saved successfully") })

            client1.stopNetwork()
            host1.stopNetwork()

            val saveFile = File(testDir, "funhouse/funhouse_multi.sav.json")
            assertTrue(saveFile.exists())
            val stripped = saveFile.readText().replace(Regex(""",?"playerId"\s*:\s*"[^"]*"\s*,?""")) { m ->
                if (m.value.startsWith(",") && m.value.endsWith(",")) "," else ""
            }
            saveFile.writeText(stripped)

            currentSettings.autoRestore = true
            host2.start("funhouse", MultiplayerRole.Host(8115))
            assertTrue(waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertEquals("goblin", host2.players[2]!!.handle)
            assertEquals("", host2.players[2]!!.playerId)
            host2.players[1]!!.myPosition = 5
            host2Output.setLength(0)

            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8115))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })
            assertTrue(waitFor { client2Output.toString().contains("Would you like instructions?") })
            client2Output.setLength(0)
            client2.sendCommand("no")
            assertTrue(waitFor { client2Output.toString().contains("You are") })

            val clientId = Settings.restore("rejoin_client_settings.json").playerId
            assertEquals(1, host2.players.values.count { it.index > 1 })
            assertEquals(2, host2.players.values.first { it.index > 1 }.index)
            assertEquals(5, host2.players[2]!!.myPosition)
            assertEquals("Goblin", host2.players[2]!!.handle)
            assertEquals(clientId, host2.players[2]!!.playerId)
            assertFalse(host2Output.toString().contains("is now known as"))

            client2Output.setLength(0)
            client2.sendCommand("name Elmo")
            assertTrue(
                waitFor { client2Output.toString().contains("Your name was changed from Goblin to Elmo.") },
                "Client2 output: $client2Output"
            )
            assertEquals(1, host2.players.values.count { it.index > 1 })
            assertEquals("Elmo", host2.players[2]!!.handle)
            assertFalse(host2.players.values.any { it.handle.equals("goblin", ignoreCase = true) })
        } finally {
            client2.stopNetwork()
            host2.stopNetwork()
            client1.stopNetwork()
            host1.stopNetwork()
        }
    }
}
