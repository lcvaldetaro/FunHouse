package com.funhouse.shared.common.network

object MultiplayerInviteUrl {
    /** Plain http on purpose: https does not answer on gepetto.club and https pages cannot open ws://. */
    const val BASE_WEB_URL = "http://gepetto.club/games/funhouse.html"

    fun buildJoinUrl(address: String, port: Int): String {
        val cleanAddress = address.trim()
        return "$BASE_WEB_URL#ip=$cleanAddress&port=$port"
    }

    /**
     * True when another device on the LAN can reach [address].
     * False for blank, loopback (`127.*`, `localhost`) and `0.0.0.0`.
     * GengameKotlin uses "127.0.0.1" when it finds no LAN IPv4 address.
     */
    fun isShareableHostAddress(address: String): Boolean {
        val a = address.trim()
        if (a.isEmpty()) return false
        if (a.equals("localhost", ignoreCase = true)) return false
        if (a.startsWith("127.")) return false
        if (a == "0.0.0.0") return false
        return true
    }
}
