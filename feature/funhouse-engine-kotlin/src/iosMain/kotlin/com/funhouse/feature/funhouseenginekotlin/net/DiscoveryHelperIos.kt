package com.funhouse.feature.funhouseenginekotlin.net

// Stub, same as desktop and wasm. iOS multiplayer is not implemented yet (iOS plan 6.4.2).
actual class DiscoveryHelper actual constructor() {
    actual var onHostDiscovered: ((String, Int) -> Unit)? = null
    actual fun registerService(gameNickName: String, hostNickname: String, port: Int) {}
    actual fun unregisterService() {}
    actual fun discoverServices(targetGameNickName: String) {}
    actual fun stopDiscovery() {}
}
