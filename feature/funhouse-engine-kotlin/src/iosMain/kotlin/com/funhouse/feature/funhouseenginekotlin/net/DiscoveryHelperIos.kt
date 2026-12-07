package com.funhouse.feature.funhouseenginekotlin.net

// Stub until Phase 8 (iOS Bonjour NSNetService / NSNetServiceBrowser).
actual class DiscoveryHelper actual constructor() {
    actual var onServiceDiscovered: ((DiscoveredService) -> Unit)? = null
    actual fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?) {}
    actual fun unregisterService() {}
    actual fun discoverServices(targetGameNickName: String) {}
    actual fun stopDiscovery() {}
}
