package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import org.java_websocket.WebSocket
import org.java_websocket.client.WebSocketClient
import org.java_websocket.drafts.Draft_6455
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.handshake.ServerHandshake
import org.java_websocket.server.WebSocketServer
import java.net.InetSocketAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

actual class GameSocketClient actual constructor() {
    private var client: WebSocketClient? = null

    actual fun connect(
        host: String,
        port: Int,
        onMessage: (message: String) -> Unit,
        onOpen: () -> Unit,
        onClose: () -> Unit
    ) {
        val closeReported = AtomicBoolean(false)
        val reportClose = {
            if (closeReported.compareAndSet(false, true)) {
                onClose()
            }
        }
        try {
            val uri = URI("ws://$host:$port/game")
            val ws = object : WebSocketClient(uri, Draft_6455(), null, CONNECT_TIMEOUT_MS) {
                override fun onOpen(handshakedata: ServerHandshake?) {
                    onOpen()
                }

                override fun onMessage(message: String?) {
                    if (message != null) {
                        onMessage(message)
                    }
                }

                override fun onClose(code: Int, reason: String?, remote: Boolean) {
                    reportClose()
                }

                override fun onError(ex: Exception?) {
                    GcLog.e("GameSocketClient error ($host:$port): ${ex?.message}", ex)
                }
            }
            ws.connectionLostTimeout = 10
            client = ws
            ws.connect()
        } catch (t: Throwable) {
            GcLog.e("GameSocketClient connect failed ($host:$port): ${t.message}", t)
            reportClose()
        }
    }

    actual fun send(message: String) {
        client?.send(message)
    }

    actual fun close() {
        client?.close()
    }
}

actual class GameSocketServer actual constructor() {
    private var server: WebSocketServer? = null
    private val sessionsMap = ConcurrentHashMap<String, WebSocket>()

    actual fun start(
        bindAddress: String?,
        port: Int,
        onStartResult: (error: String?) -> Unit,
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    ) {
        val startReported = AtomicBoolean(false)
        val reportStart: (String?) -> Unit = { err ->
            if (startReported.compareAndSet(false, true)) {
                onStartResult(err)
            }
        }
        try {
            val address = if (!bindAddress.isNullOrBlank()) {
                InetSocketAddress(bindAddress, port)
            } else {
                InetSocketAddress(port)
            }
            val wsServer = object : WebSocketServer(address) {
                override fun onOpen(conn: WebSocket?, handshake: ClientHandshake?) {
                    if (conn != null) {
                        val sessionId = conn.hashCode().toString()
                        sessionsMap[sessionId] = conn
                        onConnect(sessionId)
                    }
                }

                override fun onClose(conn: WebSocket?, code: Int, reason: String?, remote: Boolean) {
                    if (conn != null) {
                        val sessionId = conn.hashCode().toString()
                        sessionsMap.remove(sessionId)
                        onClose(sessionId)
                    }
                }

                override fun onMessage(conn: WebSocket?, message: String?) {
                    if (conn != null && message != null) {
                        val sessionId = conn.hashCode().toString()
                        onMessage(sessionId, message)
                    }
                }

                override fun onError(conn: WebSocket?, ex: java.lang.Exception?) {
                    GcLog.e("GameSocketServer error: ${ex?.message}", ex)
                    if (conn == null) {
                        reportStart(ex?.message ?: "Server bind/start error")
                    }
                }

                override fun onStart() {
                    GcLog.d("WebSocket server started on ${bindAddress ?: "0.0.0.0"}:$port")
                    reportStart(null)
                }
            }
            wsServer.isReuseAddr = true
            wsServer.connectionLostTimeout = 10
            server = wsServer
            wsServer.start()
        } catch (t: Throwable) {
            GcLog.e("GameSocketServer start failed: ${t.message}", t)
            reportStart(t.message ?: "Server start error")
        }
    }

    actual fun sendToSession(session: String, message: String) {
        sessionsMap[session]?.send(message)
    }

    actual fun closeSession(session: String) {
        sessionsMap[session]?.close()
    }

    actual fun stop() {
        try {
            server?.stop(500)
        } catch (e: Exception) {
            GcLog.e("GameSocketServer stop error: ${e.message}", e)
        } finally {
            server = null
        }
    }
}
