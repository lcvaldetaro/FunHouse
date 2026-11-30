package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog

// Stubs: iOS multiplayer is not implemented yet (iOS plan 6.4.2, BUG-028).
// The Multiplayer category is hidden on iOS (isLocalWebSocketSupported = false).

actual class GameSocketClient actual constructor() {
    actual fun connect(
        host: String,
        port: Int,
        onMessage: (message: String) -> Unit,
        onOpen: () -> Unit,
        onClose: () -> Unit
    ) {
        GcLog.e("GameSocketClient: multiplayer is not supported on iOS yet")
        onClose() // report the failure, so a caller that waits for onOpen/onClose does not wait forever
    }

    actual fun send(message: String) {}

    actual fun close() {}
}

actual class GameSocketServer actual constructor() {
    actual fun start(
        port: Int,
        onMessage: (session: String, message: String) -> Unit,
        onConnect: (session: String) -> Unit,
        onClose: (session: String) -> Unit
    ) {
        GcLog.e("GameSocketServer: multiplayer is not supported on iOS yet")
    }

    actual fun sendToSession(session: String, message: String) {}

    actual fun closeSession(session: String) {}

    actual fun stop() {}
}
