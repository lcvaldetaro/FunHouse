package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.net.GameSocketServer
import com.funhouse.feature.funhouseenginekotlin.net.HostProbeResult
import com.funhouse.feature.funhouseenginekotlin.net.probeHostInfo
import com.funhouse.feature.funhouseenginekotlin.util.isHostPortAvailable
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.Game
import com.funhouse.shared.common.models.MultiplayerRole
import com.funhouse.shared.common.models.NetworkFailure
import com.funhouse.shared.common.models.NetworkStatus
import com.funhouse.shared.common.models.currentSettings
import java.io.File
import java.util.concurrent.atomic.AtomicReference
import jni.GengameKotlin
import kotlin.system.measureTimeMillis
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class MultiplayerHostJoinTest {

    private var savedPackageFolder: String = ""
    private var savedPlayerHandle: String = ""
    private var savedAutoSave: Boolean = false
    private var savedAutoRestore: Boolean = false
    private var savedCurrentGame: Game? = null

    @BeforeTest
    fun setUp() {
        savedPackageFolder = AppData.packageFolder
        savedPlayerHandle = currentSettings.playerHandle
        savedAutoSave = currentSettings.autoSave
        savedAutoRestore = currentSettings.autoRestore
        savedCurrentGame = currentSettings.currentGame

        val testDir = File("build/testfiles")
        if (testDir.exists()) {
            testDir.deleteRecursively()
        }
        testDir.mkdirs()

        AppData.packageFolder = "build/testfiles"
        currentSettings.playerHandle = "Tester"
        currentSettings.autoSave = false
        currentSettings.autoRestore = false
        currentSettings.currentGame = null
    }

    @AfterTest
    fun tearDown() {
        AppData.packageFolder = savedPackageFolder
        currentSettings.playerHandle = savedPlayerHandle
        currentSettings.autoSave = savedAutoSave
        currentSettings.autoRestore = savedAutoRestore
        currentSettings.currentGame = savedCurrentGame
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
    fun testHostReportsHosting() {
        val status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host = newEngine(statusOut = status)
        try {
            host.start("funhouse", MultiplayerRole.Host(8094))
            assertTrue(
                waitFor { status.get() is NetworkStatus.Hosting },
                "Expected Hosting status, got ${status.get()}"
            )
            val hosting = assertIs<NetworkStatus.Hosting>(status.get())
            assertEquals(8094, hosting.port)
            assertEquals(1, hosting.playerCount)
            assertTrue(hosting.address.isNotEmpty())
        } finally {
            host.stopNetwork()
        }
    }

    @Test
    fun testHostInfoProbe() {
        val status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host = newEngine(statusOut = status)
        try {
            host.start("funhouse", MultiplayerRole.Host(8100))
            assertTrue(waitFor { status.get() is NetworkStatus.Hosting })

            val probeResult = runBlocking { probeHostInfo("127.0.0.1", 8100) }
            val info = assertIs<HostProbeResult.Info>(probeResult).info
            assertEquals("funhouse", info.gameNickName)
            assertTrue(info.gameTitle.isNotEmpty())
            assertNotEquals("Game Collection", info.gameTitle)
            assertEquals("Tester", info.hostHandle)
            assertTrue(info.hostId.isNotEmpty())
            assertEquals(1, info.playerCount)
        } finally {
            host.stopNetwork()
        }
    }

    @Test
    fun testProbeTimesOutOnSilentHost() {
        val started = AtomicReference<String?>("pending")
        val silentServer = GameSocketServer()
        try {
            silentServer.start(
                bindAddress = "127.0.0.1",
                port = 8098,
                onStartResult = { err -> started.set(err) },
                onMessage = { _, _ -> },
                onConnect = { _ -> },
                onClose = { _ -> }
            )
            assertTrue(
                waitFor { started.get() != "pending" },
                "Silent server did not finish starting"
            )
            assertEquals(null, started.get())

            var result: HostProbeResult? = null
            val elapsed = measureTimeMillis {
                result = runBlocking { probeHostInfo("127.0.0.1", 8098, timeoutMs = 1_500) }
            }
            assertEquals(HostProbeResult.NoAnswer, result)
            assertTrue(elapsed < 3_000, "Expected probe timeout < 3000ms, got ${elapsed}ms")
        } finally {
            silentServer.stop()
        }
    }

    @Test
    fun testJoinConnects() {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host = newEngine(statusOut = hostStatus)
        val client = newEngine(statusOut = clientStatus)
        try {
            host.start("funhouse", MultiplayerRole.Host(8101))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            assertEquals("Tester", currentSettings.playerHandle)
            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8101, "Tester"))

            assertTrue(
                waitFor { clientStatus.get() is NetworkStatus.Connected },
                "Client failed to reach Connected: ${clientStatus.get()}"
            )
            assertTrue(
                waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 },
                "Host failed to report 2 players: ${hostStatus.get()}"
            )
            assertEquals(1, host.players[1]?.index)
            assertEquals(1, host.players[1]?.online)
            assertTrue(host.players.containsKey(2), "Client should get player index 2")
        } finally {
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testRejoinReusesRemotePlayer() {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host = newEngine(statusOut = hostStatus)
        val client1 = newEngine(statusOut = client1Status)
        val client2 = newEngine(statusOut = client2Status)
        try {
            host.start("funhouse", MultiplayerRole.Host(8102))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client1.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8102))
            assertTrue(waitFor { client1Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            client1.stopNetwork()
            assertTrue(
                waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 },
                "Host did not return to playerCount == 1 after client1 disconnect: ${hostStatus.get()}"
            )

            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8102))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            val remotePlayers = host.players.values.filter { it.index > 1 }
            assertEquals(1, remotePlayers.size, "Expected single remote player slot reused")
            assertEquals(2, remotePlayers.first().index)
        } finally {
            client2.stopNetwork()
            client1.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testRestoreSetsRemotePlayersOfflineAndAllowsRejoin() {
        val host1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host1Output = StringBuffer()
        val client1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)

        val host1 = newEngine(statusOut = host1Status, outputOut = host1Output)
        val client1 = newEngine(statusOut = client1Status)
        var host2: GengameKotlin? = null
        var client2: GengameKotlin? = null
        try {
            currentSettings.playerHandle = "HostOne"
            host1.start("funhouse", MultiplayerRole.Host(8099))
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })
            assertTrue(waitFor { host1Output.toString().contains("Would you like instructions?") })
            host1.sendCommand("no")
            assertTrue(waitFor { host1Output.toString().contains("You are") })

            currentSettings.playerHandle = "Guest"
            client1.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8099))
            assertTrue(waitFor { client1Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            host1.players[2]?.myPosition = 5
            host1Output.setLength(0)
            host1.sendCommand("save")
            assertTrue(
                waitFor { host1Output.toString().contains("Game saved successfully") },
                "Save output: $host1Output"
            )

            client1.stopNetwork()
            host1.stopNetwork()

            currentSettings.playerHandle = "HostOne"
            currentSettings.autoRestore = true
            host2 = newEngine(statusOut = host2Status)
            host2.start("funhouse", MultiplayerRole.Host(8099))
            assertTrue(
                waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 },
                "Restored host status: ${host2Status.get()}"
            )
            assertEquals(0, host2.players[2]?.online, "Restored remote player should start offline")
            assertEquals(5, host2.players[2]?.myPosition)

            currentSettings.playerHandle = "Guest"
            client2 = newEngine(statusOut = client2Status)
            client2.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8099))
            assertTrue(waitFor { client2Status.get() is NetworkStatus.Connected })
            assertTrue(waitFor { (host2Status.get() as? NetworkStatus.Hosting)?.playerCount == 2 })

            assertEquals(1, host2.players.values.count { it.index > 1 })
            assertEquals(1, host2.players[2]?.online)
            assertEquals(5, host2.players[2]?.myPosition)
        } finally {
            client2?.stopNetwork()
            host2?.stopNetwork()
            client1.stopNetwork()
            host1.stopNetwork()
        }
    }

    @Test
    fun testClientCommandReachesHost() {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientOutput = StringBuffer()
        val host = newEngine(statusOut = hostStatus)
        val client = newEngine(statusOut = clientStatus, outputOut = clientOutput)
        try {
            host.start("funhouse", MultiplayerRole.Host(8103))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8103))
            assertTrue(waitFor { clientStatus.get() is NetworkStatus.Connected })
            assertTrue(
                waitFor { clientOutput.toString().contains("Would you like instructions?") },
                "Client output before instructions: $clientOutput"
            )

            client.sendCommand("no")
            assertTrue(
                waitFor { clientOutput.toString().contains("You are") },
                "Client output after 'no': $clientOutput"
            )

            clientOutput.setLength(0)
            client.sendCommand("look")
            assertTrue(
                waitFor { clientOutput.toString().contains("You are") },
                "Expected room description after 'look', got: $clientOutput"
            )
        } finally {
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testJoinNoHostFailsWithoutHosting() {
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val client = newEngine(statusOut = clientStatus)
        try {
            val elapsed = measureTimeMillis {
                client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8095))
                assertTrue(
                    waitFor(timeoutMs = 7_500) { clientStatus.get() is NetworkStatus.Failed },
                    "Expected Failed status, got ${clientStatus.get()}"
                )
            }
            val failed = assertIs<NetworkStatus.Failed>(clientStatus.get())
            assertEquals(NetworkFailure.CONNECT_FAILED, failed.reason)
            assertEquals("127.0.0.1", failed.address)
            assertEquals(8095, failed.port)
            assertTrue(elapsed < 7_000, "Expected fail < 7000ms, took ${elapsed}ms")
            assertFalse(isHostPortAvailable("127.0.0.1", 8095), "Client must not fall back to hosting")
        } finally {
            client.stopNetwork()
        }
    }

    @Test
    fun testJoinWrongGame() {
        val hostStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val clientStatus = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host = newEngine(statusOut = hostStatus)
        val client = newEngine(statusOut = clientStatus)
        try {
            host.start("island", MultiplayerRole.Host(8096))
            assertTrue(waitFor { (hostStatus.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            client.start("funhouse", MultiplayerRole.Join("127.0.0.1", 8096))
            assertTrue(
                waitFor { clientStatus.get() is NetworkStatus.Failed },
                "Expected Failed(WRONG_GAME), got ${clientStatus.get()}"
            )
            val failed = assertIs<NetworkStatus.Failed>(clientStatus.get())
            assertEquals(NetworkFailure.WRONG_GAME, failed.reason)
            assertEquals("127.0.0.1", failed.address)
            assertEquals(8096, failed.port)
        } finally {
            client.stopNetwork()
            host.stopNetwork()
        }
    }

    @Test
    fun testPortInUse() {
        val host1Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host2Status = AtomicReference<NetworkStatus>(NetworkStatus.Idle)
        val host1 = newEngine(statusOut = host1Status)
        val host2 = newEngine(statusOut = host2Status)
        try {
            host1.start("funhouse", MultiplayerRole.Host(8097))
            assertTrue(waitFor { (host1Status.get() as? NetworkStatus.Hosting)?.playerCount == 1 })

            host2.start("funhouse", MultiplayerRole.Host(8097))
            assertTrue(
                waitFor { host2Status.get() is NetworkStatus.Failed },
                "Second host on port 8097 should report Failed, got ${host2Status.get()}"
            )
            val failed = assertIs<NetworkStatus.Failed>(host2Status.get())
            assertEquals(NetworkFailure.PORT_IN_USE, failed.reason)
            assertEquals(8097, failed.port)
        } finally {
            host2.stopNetwork()
            host1.stopNetwork()
        }
    }
}
