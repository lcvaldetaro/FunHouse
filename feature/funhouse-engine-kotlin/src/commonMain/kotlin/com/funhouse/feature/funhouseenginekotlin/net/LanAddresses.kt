package com.funhouse.feature.funhouseenginekotlin.net

data class InterfaceAddress(
    val interfaceName: String,
    val ipv4: String,
    val osSaysWifiOrEthernet: Boolean = false,
    val displayName: String = ""
)

private val excludedInterfacePrefixes = listOf(
    "lo", "rmnet", "rev_rmnet", "ccmni", "pdp", "wwan", "radio", "clat", "v4-",
    "seth_lte", "qmi", "epdg", "ipsec", "ppp", "dummy",
    "docker", "vbox", "vmnet", "vmenet", "vnic", "bridge", "tun", "utun",
    "tap", "p2p", "aware", "awdl", "llw", "bond", "sit", "ip6tnl", "gif", "stf"
)

private val excludedCombinedSubstrings = listOf(
    "vpn", "cellular", "virtual", "vethernet", "hyper-v", "vmware", "vbox",
    "docker", "wsl", "tailscale", "wireguard", "hamachi", "bluetooth",
    "teredo", "isatap", "npcap", "loopback"
)

private val preferredInterfacePrefixes = listOf(
    "wlan", "wifi", "wl", "swlan", "ap", "eth", "en"
)

private val wifiApInterfacePrefixes = listOf(
    "wlan", "wifi", "wl", "swlan", "ap"
)

/**
 * Pure, unit-tested mobile Wi-Fi / local-LAN availability check used on Android and iOS.
 *
 * - If the OS explicitly tagged an interface as Wi-Fi or Ethernet (`osSaysWifiOrEthernet == true`,
 *   e.g. Android `ConnectivityManager` with `TRANSPORT_WIFI` or `TRANSPORT_ETHERNET`) and its IPv4
 *   is valid according to `selectLanAddresses`, returns `true`.
 * - Otherwise, when `hasAuthoritativeConnectivityManager` is `true` (Android with a live
 *   `ConnectivityManager` that reported NO active Wi-Fi/Ethernet network), accepts fallback
 *   `NetworkInterface` entries ONLY if their interface name starts with an explicit Wi-Fi / hotspot AP
 *   prefix (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`) so Android Wi-Fi Hotspot hosting still works
 *   while unrecognized OEM cellular/USB interfaces cannot produce false positives.
 * - When `hasAuthoritativeConnectivityManager` is `false` (iOS `getifaddrs`, where Wi-Fi/Ethernet
 *   interfaces are `en*`, or Android without `ConnectivityManager`), requires the interface name to
 *   start with one of `preferredInterfacePrefixes` (`wlan*`, `wifi*`, `wl*`, `swlan*`, `ap*`, `eth*`, `en*`)
 *   and pass `selectLanAddresses`.
 */
fun isMobileWifiInterfaceCandidate(
    candidates: List<InterfaceAddress>,
    hasAuthoritativeConnectivityManager: Boolean
): Boolean {
    val osVerified = candidates.filter { it.osSaysWifiOrEthernet }
    if (selectLanAddresses(osVerified).isNotEmpty()) {
        return true
    }

    val allowedPrefixes = if (hasAuthoritativeConnectivityManager) {
        wifiApInterfacePrefixes
    } else {
        preferredInterfacePrefixes
    }

    val fallbackWifiCandidates = candidates.filter { candidate ->
        val nameLower = candidate.interfaceName.trim().lowercase()
        allowedPrefixes.any { prefix -> nameLower.startsWith(prefix) }
    }
    return selectLanAddresses(fallbackWifiCandidates).isNotEmpty()
}

/**
 * Pure, unit-tested. Returns usable IPv4 addresses, best first, without mobile-data, VPN, virtual or link-local addresses.
 */
fun selectLanAddresses(candidates: List<InterfaceAddress>): List<String> {
    data class ScoredCandidate(val ipv4: String, val score: Int)

    val scored = mutableListOf<ScoredCandidate>()
    for (candidate in candidates) {
        val ip = candidate.ipv4.trim()
        if (ip.isEmpty() ||
            ip == "0.0.0.0" ||
            ip.startsWith("127.") ||
            ip.startsWith("169.254.") ||
            ip.startsWith("192.0.0.")
        ) {
            continue
        }

        val nameLower = candidate.interfaceName.trim().lowercase()
        val combinedLower = "$nameLower ${candidate.displayName.trim().lowercase()}"

        if (!candidate.osSaysWifiOrEthernet) {
            if (excludedInterfacePrefixes.any { nameLower.startsWith(it) }) continue
            if (excludedCombinedSubstrings.any { combinedLower.contains(it) }) continue
        }

        var score = 0
        if (candidate.osSaysWifiOrEthernet) score += 200
        if (nameLower == "en0") score += 100
        if (preferredInterfacePrefixes.any { nameLower.startsWith(it) }) score += 80
        if (isPrivateIpv4(ip)) score += 50
        if (ip.startsWith("192.168.")) score += 10

        scored.add(ScoredCandidate(ip, score))
    }

    return scored
        .sortedByDescending { it.score }
        .map { it.ipv4 }
        .distinct()
}

internal fun isPrivateIpv4(ip: String): Boolean {
    if (ip.startsWith("10.") || ip.startsWith("192.168.")) return true
    if (ip.startsWith("172.")) {
        val second = ip.substringAfter("172.").substringBefore('.').toIntOrNull() ?: return false
        return second in 16..31
    }
    return false
}
