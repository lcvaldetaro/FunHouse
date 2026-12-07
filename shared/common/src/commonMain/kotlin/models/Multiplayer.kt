package com.funhouse.shared.common.models

const val DEFAULT_GAME_PORT = 8082

sealed interface MultiplayerRole {
    data object SinglePlayer : MultiplayerRole
    data class Host(val port: Int = DEFAULT_GAME_PORT) : MultiplayerRole
    data class Join(
        val address: String,
        val port: Int = DEFAULT_GAME_PORT,
        val hostLabel: String? = null
    ) : MultiplayerRole
}

enum class NetworkFailure {
    NO_WIFI,
    PORT_IN_USE,
    SERVER_START_FAILED,
    CONNECT_FAILED,
    WRONG_GAME,
    REJECTED
}

sealed interface NetworkStatus {
    data object Idle : NetworkStatus
    data class Hosting(val address: String, val port: Int, val playerCount: Int) : NetworkStatus
    data class Connecting(val address: String, val port: Int) : NetworkStatus
    data class Connected(val address: String, val port: Int, val hostLabel: String?) : NetworkStatus
    data class Disconnected(val address: String, val port: Int) : NetworkStatus
    data class Failed(
        val reason: NetworkFailure,
        val address: String? = null,
        val port: Int? = null,
        val detail: String = ""
    ) : NetworkStatus
}

fun isValidJoinAddress(raw: String): Boolean {
    val s = raw.trim()
    if (s.isEmpty() || s.length > 253) return false
    if (s.all { it.isDigit() || it == '.' }) {
        val parts = s.split('.')
        if (parts.size != 4) return false
        return parts.all { part ->
            val n = part.toIntOrNull()
            part.isNotEmpty() && part.length <= 3 && n != null && n in 0..255
        }
    }
    val labels = s.split('.')
    if (labels.any { it.isEmpty() || it.length > 63 }) return false
    return labels.all { label ->
        !label.startsWith('-') && !label.endsWith('-') &&
            label.all { ch -> ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '-' }
    }
}

fun isValidJoinPort(raw: String): Boolean {
    val port = raw.trim().toIntOrNull() ?: return false
    return port in 1..65535
}
