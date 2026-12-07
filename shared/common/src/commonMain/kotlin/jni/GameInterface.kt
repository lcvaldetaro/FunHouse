package com.funhouse.shared.common.jni

import com.funhouse.shared.common.models.MultiplayerRole
import com.funhouse.shared.common.models.NetworkStatus

interface GameInterface {
    fun sendCommand(command: String): Int
    fun start()
    fun start(gameNickName: String)
    fun start(gameNickName: String, isMultiplayer: Boolean) { start(gameNickName) }
    fun start(gameNickName: String, role: MultiplayerRole) {
        start(gameNickName, role !is MultiplayerRole.SinglePlayer)
    }
    fun registerTerminalCallback(callback: TerminalDataCallback)
    fun registerNetworkStatusCallback(callback: ((NetworkStatus) -> Unit)?) {}
    fun stop() {}

    companion object {
        fun loadLibrary() {}
        fun reload() {}
        fun writeTerminalData(data: String) {}
    }
}
