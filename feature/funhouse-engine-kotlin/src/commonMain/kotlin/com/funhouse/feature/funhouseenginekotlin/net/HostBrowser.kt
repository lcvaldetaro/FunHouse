package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import com.funhouse.feature.funhouseenginekotlin.util.GcThreadRef
import com.funhouse.feature.funhouseenginekotlin.util.gcSynchronized
import com.funhouse.feature.funhouseenginekotlin.util.gcThread
import com.funhouse.feature.funhouseenginekotlin.util.getLanIpv4Addresses
import com.funhouse.feature.funhouseenginekotlin.util.isHostPortAvailable
import com.funhouse.feature.funhouseenginekotlin.util.isWebPlatform
import com.funhouse.feature.funhouseenginekotlin.util.scanSubnetForHosts
import com.funhouse.shared.common.models.DEFAULT_GAME_PORT
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class DiscoveredHost(
    val address: String,
    val port: Int,
    val hostHandle: String?,
    val gameNickName: String?,
    val gameKnown: Boolean,
    val hostId: String? = null
)

class HostBrowser(
    private val gameNickName: String,
    private val port: Int = DEFAULT_GAME_PORT
) {
    private data class MdnsMeta(val hostHandle: String?, val gameNickName: String?)
    private data class StopTargets(
        val helper: DiscoveryHelper?,
        val thread: GcThreadRef?,
        val scope: CoroutineScope?
    )

    private var generation = 0
    private var discoveryHelper: DiscoveryHelper? = null
    private var scanThread: GcThreadRef? = null
    private var scope: CoroutineScope? = null

    private val probedKeys = HashSet<String>()
    private val mdnsMeta = HashMap<String, MdnsMeta>()
    private val rawHosts = HashMap<String, DiscoveredHost>()

    fun start(
        onHostsChanged: (List<DiscoveredHost>) -> Unit,
        onSearchFinished: () -> Unit
    ) {
        stop()

        if (isWebPlatform()) {
            onSearchFinished()
            return
        }

        val browserScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val helper = DiscoveryHelper()
        val gen = gcSynchronized(this) {
            probedKeys.clear()
            mdnsMeta.clear()
            rawHosts.clear()
            scope = browserScope
            discoveryHelper = helper
            ++generation
        }

        // Step 6: after 5 s, notify search finished once while mDNS continues until stop().
        browserScope.launch {
            delay(5_000)
            val stillActive = gcSynchronized(this@HostBrowser) { generation == gen }
            if (stillActive) {
                onSearchFinished()
            }
        }

        // Step 1: mDNS discovery (no extra TCP pre-check).
        helper.onServiceDiscovered = { svc ->
            onCandidate(
                gen = gen,
                address = svc.address,
                candPort = svc.port,
                mdnsHandle = svc.hostHandle,
                mdnsGame = svc.gameNickName,
                onHostsChanged = onHostsChanged
            )
        }
        try {
            helper.discoverServices(gameNickName)
        } catch (e: Exception) {
            GcLog.e("HostBrowser failed to start mDNS discovery", e)
        }

        // Steps 2 & 3: single scan gcThread for blocking TCP probes.
        val thread = gcThread(name = "HostBrowserScanThread") {
            val lanIps = getLanIpv4Addresses()
            val directIps = LinkedHashSet<String>().apply {
                add("127.0.0.1")
                add("10.0.2.2")
                addAll(lanIps)
            }

            // Step 2: check direct candidates with 200 ms TCP pre-check first.
            for (ip in directIps) {
                if (!isActiveGen(gen)) return@gcThread
                if (isHostPortAvailable(ip, port)) {
                    onCandidate(
                        gen = gen,
                        address = ip,
                        candPort = port,
                        mdnsHandle = null,
                        mdnsGame = null,
                        onHostsChanged = onHostsChanged
                    )
                }
            }

            // Step 3: scan /24 around each LAN IP (reports all open ports, skips myIp).
            for (myIp in lanIps) {
                if (!isActiveGen(gen)) return@gcThread
                scanSubnetForHosts(myIp, port) { foundIp ->
                    if (isActiveGen(gen)) {
                        onCandidate(
                            gen = gen,
                            address = foundIp,
                            candPort = port,
                            mdnsHandle = null,
                            mdnsGame = null,
                            onHostsChanged = onHostsChanged
                        )
                    }
                }
            }
        }
        val keepThread = gcSynchronized(this) {
            if (generation == gen) {
                scanThread = thread
                true
            } else {
                false
            }
        }
        if (!keepThread) {
            try {
                thread.interrupt()
            } catch (_: Exception) {
            }
        }
    }

    fun stop() {
        val targets = gcSynchronized(this) {
            generation++
            val t = StopTargets(discoveryHelper, scanThread, scope)
            discoveryHelper = null
            scanThread = null
            scope = null
            probedKeys.clear()
            mdnsMeta.clear()
            rawHosts.clear()
            t
        }
        try {
            targets.helper?.stopDiscovery()
        } catch (e: Exception) {
            GcLog.e("HostBrowser error stopping discovery", e)
        }
        try {
            targets.thread?.interrupt()
        } catch (_: Exception) {
        }
        targets.scope?.cancel()
    }

    private fun isActiveGen(gen: Int): Boolean = gcSynchronized(this) { generation == gen }

    private fun onCandidate(
        gen: Int,
        address: String,
        candPort: Int,
        mdnsHandle: String?,
        mdnsGame: String?,
        onHostsChanged: (List<DiscoveredHost>) -> Unit
    ) {
        val trimmedAddress = address.trim()
        if (trimmedAddress.isEmpty() || candPort <= 0) return
        val key = "$trimmedAddress:$candPort"

        data class CandidateState(
            val mergedSnapshot: List<DiscoveredHost>?,
            val launchScope: CoroutineScope?
        )

        val state = gcSynchronized(this) {
            if (generation != gen) {
                CandidateState(null, null)
            } else {
                var merged: List<DiscoveredHost>? = null
                if (mdnsHandle != null || mdnsGame != null) {
                    val prev = mdnsMeta[key]
                    mdnsMeta[key] = MdnsMeta(
                        hostHandle = mdnsHandle ?: prev?.hostHandle,
                        gameNickName = mdnsGame ?: prev?.gameNickName
                    )
                    val existing = rawHosts[key]
                    if (existing != null && !existing.gameKnown) {
                        val effectiveGame = mdnsGame ?: existing.gameNickName
                        if (effectiveGame != null && effectiveGame != gameNickName) {
                            rawHosts.remove(key)
                            merged = buildSortedList(rawHosts.values)
                        } else {
                            val updated = existing.copy(
                                hostHandle = existing.hostHandle ?: mdnsHandle,
                                gameNickName = existing.gameNickName ?: mdnsGame
                            )
                            if (updated != existing) {
                                rawHosts[key] = updated
                                merged = buildSortedList(rawHosts.values)
                            }
                        }
                    }
                }
                val s = if (probedKeys.add(key)) scope else null
                CandidateState(merged, s)
            }
        }

        state.mergedSnapshot?.let(onHostsChanged)
        val launchScope = state.launchScope ?: return

        launchScope.launch {
            val probeResult = probeHostInfo(trimmedAddress, candPort)
            val updatedSnapshot: List<DiscoveredHost>? = gcSynchronized(this@HostBrowser) {
                if (generation != gen) {
                    null
                } else {
                    val meta = mdnsMeta[key]
                    when (probeResult) {
                        is HostProbeResult.Info -> {
                            val info = probeResult.info
                            if (info.gameNickName == gameNickName) {
                                rawHosts[key] = DiscoveredHost(
                                    address = trimmedAddress,
                                    port = candPort,
                                    hostHandle = info.hostHandle.ifEmpty { meta?.hostHandle },
                                    gameNickName = info.gameNickName,
                                    gameKnown = true,
                                    hostId = info.hostId.ifEmpty { null }
                                )
                                buildSortedList(rawHosts.values)
                            } else {
                                null
                            }
                        }
                        HostProbeResult.NoAnswer -> {
                            val metaGame = meta?.gameNickName
                            if (metaGame == null || metaGame == gameNickName) {
                                rawHosts[key] = DiscoveredHost(
                                    address = trimmedAddress,
                                    port = candPort,
                                    hostHandle = meta?.hostHandle,
                                    gameNickName = metaGame,
                                    gameKnown = false,
                                    hostId = null
                                )
                                buildSortedList(rawHosts.values)
                            } else {
                                null
                            }
                        }
                        HostProbeResult.Unreachable -> null
                    }
                }
            }
            updatedSnapshot?.let(onHostsChanged)
        }
    }

    private fun buildSortedList(candidates: Collection<DiscoveredHost>): List<DiscoveredHost> {
        val withId = candidates.filter { it.hostId != null }
        val withoutId = candidates.filter { it.hostId == null }

        val dedupedWithId = withId
            .groupBy { it.hostId!! }
            .values
            .map { sameHostEntries ->
                sameHostEntries.sortedWith(
                    compareBy<DiscoveredHost> { addressPreferenceRank(it.address) }
                        .thenBy { it.address }
                        .thenBy { it.port }
                ).first()
            }

        return (dedupedWithId + withoutId).sortedWith(
            compareByDescending<DiscoveredHost> { it.gameKnown }
                .thenBy { it.address }
                .thenBy { it.port }
        )
    }

    private fun addressPreferenceRank(ip: String): Int {
        return when {
            isPrivateIpv4(ip) && ip != "10.0.2.2" && !ip.startsWith("127.") -> 0
            ip == "10.0.2.2" -> 1
            !ip.startsWith("127.") -> 2
            else -> 3
        }
    }
}
