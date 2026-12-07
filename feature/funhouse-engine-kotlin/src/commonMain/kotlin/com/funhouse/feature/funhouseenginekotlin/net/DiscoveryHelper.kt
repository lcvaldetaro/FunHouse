package com.funhouse.feature.funhouseenginekotlin.net

data class DiscoveredService(
    val address: String,
    val port: Int,
    val serviceName: String,
    val gameNickName: String?,
    val hostHandle: String?
)

internal fun sanitizeMdnsServiceName(gameNickName: String, hostHandle: String): String {
    val cleanedHandle = buildString {
        for (ch in hostHandle) {
            if (ch.isLetterOrDigit() || ch == '-' || ch == '_') {
                append(ch)
            }
        }
    }.ifEmpty { "Host" }
    val raw = "${gameNickName}_$cleanedHandle"
    if (raw.encodeToByteArray().size <= 63) return raw
    var end = raw.length
    while (end > 0 && raw.substring(0, end).encodeToByteArray().size > 63) {
        end--
    }
    return raw.substring(0, end).ifEmpty { gameNickName.take(63) }
}

expect class DiscoveryHelper() {
    var onServiceDiscovered: ((DiscoveredService) -> Unit)?
    fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?)
    fun unregisterService()
    fun discoverServices(targetGameNickName: String)
    fun stopDiscovery()
}
