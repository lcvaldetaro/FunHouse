package com.funhouse.shared.common.network

import com.funhouse.shared.common.models.DEFAULT_GAME_PORT

data class WebConnectionParams(
    val ip: String? = null,
    val port: Int? = null
) {
    val hasAddress: Boolean get() = !ip.isNullOrBlank()
    fun effectivePort(fallback: Int = DEFAULT_GAME_PORT): Int = port ?: fallback
}

object WebConnectionParser {

    private data class Candidate(val ip: String, val associatedPort: Int?)

    fun parseQueryString(search: String?): WebConnectionParams {
        return parseLinkParameters(search, null)
    }

    fun parseLinkParameters(search: String?, hash: String?): WebConnectionParams {
        val cleanSearch = search?.trim()?.removePrefix("?")?.removePrefix("#") ?: ""
        val cleanHash = hash?.trim()?.removePrefix("#")?.removePrefix("?") ?: ""

        val combinedSegments = mutableListOf<String>()
        if (cleanSearch.isNotEmpty()) {
            combinedSegments.addAll(cleanSearch.split('&').filter { it.isNotEmpty() })
        }
        if (cleanHash.isNotEmpty()) {
            combinedSegments.addAll(cleanHash.split('&').filter { it.isNotEmpty() })
        }

        if (combinedSegments.isEmpty()) {
            return WebConnectionParams()
        }

        var ipCandidate: Candidate? = null
        var hostCandidate: Candidate? = null
        var serverCandidate: Candidate? = null
        var shorthandCandidate: Candidate? = null
        var explicitPort: Int? = null

        for (segment in combinedSegments) {
            if (segment.contains('=')) {
                val rawKey = segment.substringBefore('=').trim().lowercase()
                val rawValue = segment.substringAfter('=')
                val value = percentDecode(rawValue)?.trim() ?: continue

                if (value.length > 255 || value.isEmpty()) continue

                when (rawKey) {
                    "ip" -> {
                        if (ipCandidate == null) {
                            parseCandidateHostAndPort(value)?.let { ipCandidate = it }
                        }
                    }
                    "host" -> {
                        if (hostCandidate == null) {
                            parseCandidateHostAndPort(value)?.let { hostCandidate = it }
                        }
                    }
                    "server" -> {
                        if (serverCandidate == null) {
                            parseCandidateHostAndPort(value)?.let { serverCandidate = it }
                        }
                    }
                    "port" -> {
                        if (explicitPort == null) {
                            if (!rawValue.contains('+') && !rawValue.contains('-')) {
                                percentDecode(rawValue)?.let { decodedPort ->
                                    validatePort(decodedPort)?.let { explicitPort = it }
                                }
                            }
                        }
                    }
                }
            } else {
                val value = percentDecode(segment)?.trim() ?: continue
                if (value.length > 255 || value.isEmpty()) continue

                if (shorthandCandidate == null) {
                    parseCandidateHostAndPort(value)?.let { shorthandCandidate = it }
                }
            }
        }

        // Key priority: ip > host > server > shorthand
        val chosenCandidate = ipCandidate ?: hostCandidate ?: serverCandidate ?: shorthandCandidate

        return if (chosenCandidate != null) {
            val resolvedPort = explicitPort ?: chosenCandidate.associatedPort
            WebConnectionParams(ip = chosenCandidate.ip, port = resolvedPort)
        } else {
            WebConnectionParams(ip = null, port = explicitPort)
        }
    }

    private fun parseCandidateHostAndPort(value: String): Candidate? {
        if (value.startsWith("http://", ignoreCase = true) || value.startsWith("https://", ignoreCase = true)) {
            return null
        }
        val colonCount = value.count { it == ':' }
        if (colonCount > 1) {
            return null
        }

        return if (colonCount == 1) {
            val hostPart = value.substringBefore(':')
            val portPart = value.substringAfter(':')
            val validPort = validatePort(portPart) ?: return null
            val validHost = validateAndNormalizeHost(hostPart) ?: return null
            Candidate(ip = validHost, associatedPort = validPort)
        } else {
            val validHost = validateAndNormalizeHost(value) ?: return null
            Candidate(ip = validHost, associatedPort = null)
        }
    }

    private fun validateAndNormalizeHost(rawHost: String): String? {
        val host = rawHost.trim()
        if (host.isEmpty() || host.length > 255) return null
        if (host.any { it.isWhitespace() }) return null

        // 1. Check IPv4
        normalizeIpv4(host)?.let { return it }

        // 2. Check localhost
        if (host.equals("localhost", ignoreCase = true)) {
            return "localhost"
        }

        // 3. Check *.local mDNS hostname
        if (host.endsWith(".local", ignoreCase = true)) {
            val prefix = host.substring(0, host.length - 6)
            if (prefix.isEmpty()) return null
            val labels = prefix.split('.')
            for (label in labels) {
                if (label.isEmpty() || label.length > 63) return null
                if (label.startsWith('-') || label.endsWith('-')) return null
                if (!label.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '-' }) {
                    return null
                }
            }
            return host.lowercase()
        }

        return null
    }

    private fun normalizeIpv4(ip: String): String? {
        val parts = ip.split('.')
        if (parts.size != 4) return null

        val normalizedSegments = IntArray(4)
        for (i in 0 until 4) {
            val part = parts[i]
            if (part.isEmpty() || part.length > 3) return null
            if (!part.all { it in '0'..'9' }) return null
            val num = part.toIntOrNull() ?: return null
            if (num !in 0..255) return null
            normalizedSegments[i] = num
        }

        if (normalizedSegments.all { it == 0 }) {
            return null
        }

        return "${normalizedSegments[0]}.${normalizedSegments[1]}.${normalizedSegments[2]}.${normalizedSegments[3]}"
    }

    private fun validatePort(portStr: String): Int? {
        if (portStr.length !in 1..5) return null
        if (!portStr.all { it in '0'..'9' }) return null
        val port = portStr.toIntOrNull() ?: return null
        return if (port in 1..65535) port else null
    }

    /**
     * Pure Kotlin Multiplatform percent decoder.
     * Decodes '%XX' hex pairs and '+' to space.
     * Enforces strict two-hex digits per escape (rejects %-1, %zz, etc.).
     * Returns null on malformed sequences without throwing.
     */
    fun percentDecode(input: String): String? {
        val bytes = mutableListOf<Byte>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when (c) {
                '+' -> {
                    bytes.add(0x20.toByte())
                    i++
                }
                '%' -> {
                    if (i + 2 >= input.length) {
                        return null
                    }
                    val hex = input.substring(i + 1, i + 3)
                    if (!hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                        return null
                    }
                    val byteVal = hex.toIntOrNull(16) ?: return null
                    bytes.add(byteVal.toByte())
                    i += 3
                }
                else -> {
                    val charBytes = c.toString().encodeToByteArray()
                    for (b in charBytes) {
                        bytes.add(b)
                    }
                    i++
                }
            }
        }
        return try {
            bytes.toByteArray().decodeToString()
        } catch (_: Throwable) {
            null
        }
    }
}
