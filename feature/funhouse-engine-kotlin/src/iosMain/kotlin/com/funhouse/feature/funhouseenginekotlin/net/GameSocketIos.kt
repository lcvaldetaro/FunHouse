package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO as ClientCIO
import io.ktor.client.plugins.websocket.WebSockets as ClientWebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.server.application.install
import io.ktor.server.cio.CIO as ServerCIO
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.connector
import io.ktor.server.engine.embeddedServer
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets as ServerWebSockets
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.atomicfu.atomic
import kotlinx.atomicfu.locks.reentrantLock
import kotlinx.atomicfu.locks.withLock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// iOS multiplayer over WebSockets with Ktor (Java-WebSocket, used on Android and desktop, is JVM-only).
// Same protocol as the other platforms: ws://<host>:<port>/game, one JSON NetworkMessage per text frame.
// Outgoing messages go through one channel per connection, so they keep their order.

actual class GameSocketClient actual constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    // Not named "outgoing": inside webSocket { } that name is the session's own frame channel.
    private val pending = Channel<String>(Channel.UNLIMITED)
    private var client: HttpClient? = null
    private val closedReported = atomic(false)

    actual fun connect(
        host: String,
        port: Int,
        onMessage: (message: String) -> Unit,
        onOpen: () -> Unit,
        onClose: () -> Unit
    ) {
        val reportClose = {
            if (closedReported.compareAndSet(expect = false, update = true)) {
                onClose()
            }
        }
        val httpClient = try {
            HttpClient(ClientCIO) {
                engine {
                    endpoint.connectTimeout = CONNECT_TIMEOUT_MS.toLong()
                    endpoint.connectAttempts = 1
                }
                install(ClientWebSockets) {
                    pingIntervalMillis = 10_000
                }
            }
        } catch (t: Throwable) {
            GcLog.e("GameSocketClient init failed ($host:$port): ${t.message}", t)
            reportClose()
            scope.cancel()
            return
        }
        client = httpClient
        scope.launch {
            try {
                httpClient.webSocket(host = host, port = port, path = "/game") {
                    onOpen()
                    val sender = launch {
                        for (text in pending) send(Frame.Text(text))
                    }
                    try {
                        for (frame in incoming) {
                            if (frame is Frame.Text) onMessage(frame.readText())
                        }
                    } finally {
                        sender.cancel()
                    }
                }
            } catch (e: Exception) {
                GcLog.e("GameSocketClient: connection to $host:$port failed or ended", e)
            } finally {
                pending.close()
                // Same as desktop: onClose also reports a failed connection.
                reportClose()
                httpClient.close()
                scope.cancel()
            }
        }
    }

    actual fun send(message: String) {
        pending.trySend(message)
    }

    actual fun close() {
        pending.close()
        client?.close()
        scope.cancel()
    }
}

actual class GameSocketServer actual constructor() {
    private class Session(val outgoing: Channel<String> = Channel(Channel.UNLIMITED))

    private val lock = reentrantLock()
    private val sessions = mutableMapOf<String, Session>()
    private val nextSessionId = atomic(1)
    private var server: EmbeddedServer<*, *>? = null

    actual fun start(
        bindAddress: String?,
        port: Int,
        onStartResult: (error: String?) -> Unit,
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    ) {
        val listenHost = if (!bindAddress.isNullOrBlank()) bindAddress else "0.0.0.0"
        val engine = embeddedServer(
            factory = ServerCIO,
            configure = {
                reuseAddress = true
                connector {
                    host = listenHost
                    this.port = port
                }
            }
        ) {
            install(ServerWebSockets) {
                pingPeriodMillis = 10_000
                timeoutMillis = 30_000
            }
            routing {
                webSocket("/game") {
                    val sessionId = nextSessionId.getAndIncrement().toString()
                    val session = Session()
                    lock.withLock { sessions[sessionId] = session }
                    val sender = launch {
                        for (text in session.outgoing) send(Frame.Text(text))
                        // The channel is closed by closeSession(): close the WebSocket too.
                        close(CloseReason(CloseReason.Codes.NORMAL, ""))
                    }
                    onConnect(sessionId)
                    try {
                        for (frame in incoming) {
                            if (frame is Frame.Text) onMessage(sessionId, frame.readText())
                        }
                    } catch (e: Exception) {
                        GcLog.e("GameSocketServer: session $sessionId error", e)
                    } finally {
                        sender.cancel()
                        lock.withLock { sessions.remove(sessionId) }
                        onClose(sessionId)
                    }
                }
            }
        }
        try {
            server = engine
            engine.start(wait = false)
            runBlocking { engine.engine.resolvedConnectors() }
            GcLog.d("WebSocket server started on $listenHost:$port")
            onStartResult(null)
        } catch (t: Throwable) {
            GcLog.e("GameSocketServer bind/start failed on $listenHost:$port: ${t.message}", t)
            try {
                engine.stop(gracePeriodMillis = 100, timeoutMillis = 300)
            } catch (_: Throwable) {
            }
            server = null
            onStartResult(t.message ?: "bind error")
        }
    }

    actual fun sendToSession(session: String, message: String) {
        lock.withLock { sessions[session] }?.outgoing?.trySend(message)
    }

    actual fun closeSession(session: String) {
        // Messages already queued for this session are still sent before the WebSocket closes.
        lock.withLock { sessions[session] }?.outgoing?.close()
    }

    actual fun stop() {
        server?.stop(gracePeriodMillis = 200, timeoutMillis = 1000)
        server = null
    }
}
