package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

sealed interface HostProbeResult {
    data class Info(val info: NetworkMessage.HostInfo) : HostProbeResult
    data object NoAnswer : HostProbeResult
    data object Unreachable : HostProbeResult
}

suspend fun probeHostInfo(
    address: String,
    port: Int,
    timeoutMs: Long = 1_500
): HostProbeResult {
    val state = object {
        @Volatile
        var opened = false
    }
    val deferred = CompletableDeferred<HostProbeResult>()
    val socket = GameSocketClient()
    return try {
        withTimeoutOrNull(timeoutMs) {
            socket.connect(
                host = address,
                port = port,
                onOpen = {
                    state.opened = true
                    try {
                        socket.send(Json.encodeToString<NetworkMessage>(NetworkMessage.HostInfoRequest))
                    } catch (e: Exception) {
                        GcLog.e("HostProbe failed to send HostInfoRequest to $address:$port", e)
                        deferred.complete(HostProbeResult.NoAnswer)
                    }
                },
                onMessage = { msgText ->
                    try {
                        val msg = NetJson.decodeFromString<NetworkMessage>(msgText)
                        if (msg is NetworkMessage.HostInfo) {
                            deferred.complete(HostProbeResult.Info(msg))
                        }
                    } catch (_: Exception) {
                    }
                },
                onClose = {
                    deferred.complete(if (state.opened) HostProbeResult.NoAnswer else HostProbeResult.Unreachable)
                }
            )
            deferred.await()
        } ?: if (state.opened) HostProbeResult.NoAnswer else HostProbeResult.Unreachable
    } finally {
        try {
            socket.close()
        } catch (_: Throwable) {
        }
    }
}
