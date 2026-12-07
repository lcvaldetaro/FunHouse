package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import kotlinx.browser.window
import kotlinx.serialization.json.Json
import org.w3c.dom.WebSocket

actual class GameSocketClient actual constructor() {
    private var client: WebSocket? = null
    private var pingIntervalId: Int = -1
    private var connectTimeoutId: Int = -1
    private var closedReported: Boolean = false

    private fun clearTimers() {
        if (pingIntervalId != -1) {
            window.clearInterval(pingIntervalId)
            pingIntervalId = -1
        }
        if (connectTimeoutId != -1) {
            window.clearTimeout(connectTimeoutId)
            connectTimeoutId = -1
        }
    }

    actual fun connect(
        host: String,
        port: Int,
        onMessage: (message: String) -> Unit,
        onOpen: () -> Unit,
        onClose: () -> Unit
    ) {
        closedReported = false
        var opened = false
        val reportClose = {
            clearTimers()
            if (!closedReported) {
                closedReported = true
                onClose()
            }
        }

        val ws = try {
            WebSocket("ws://$host:$port/game")
        } catch (t: Throwable) {
            GcLog.e("GameSocketClient connect failed ($host:$port): ${t.message}", t)
            reportClose()
            return
        }
        client = ws

        connectTimeoutId = window.setTimeout({
            connectTimeoutId = -1
            if (!opened && !closedReported) {
                try {
                    ws.close()
                } catch (_: Throwable) {
                }
                reportClose()
            }
            null
        }, CONNECT_TIMEOUT_MS)

        ws.onopen = {
            opened = true
            clearTimers()
            onOpen()
            pingIntervalId = window.setInterval({
                try {
                    send(Json.encodeToString(NetworkMessage.serializer(), NetworkMessage.Ping))
                } catch (e: Exception) {
                    GcLog.e("Failed to send ping", e)
                }
                null
            }, 10000)
        }
        ws.onmessage = { event ->
            val data = event.data
            if (data != null) {
                val str = data.unsafeCast<kotlin.js.JsString>().toString()
                onMessage(str)
            }
        }
        ws.onclose = {
            reportClose()
        }
        ws.onerror = {
            reportClose()
        }
    }

    actual fun send(message: String) {
        client?.send(message)
    }

    actual fun close() {
        clearTimers()
        client?.close()
    }
}

actual class GameSocketServer actual constructor() {
    actual fun start(
        bindAddress: String?,
        port: Int,
        onStartResult: (error: String?) -> Unit,
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    ) {
        onStartResult("not supported")
    }

    actual fun sendToSession(session: String, message: String) {}
    actual fun closeSession(session: String) {}
    actual fun stop() {}
}
