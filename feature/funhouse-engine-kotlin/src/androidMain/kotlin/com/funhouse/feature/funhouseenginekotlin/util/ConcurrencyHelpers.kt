package com.funhouse.feature.funhouseenginekotlin.util

actual class GcConcurrentMap<K, V> actual constructor() {
    private val map = java.util.concurrent.ConcurrentHashMap<K, V>()
    actual fun put(key: K, value: V): V? = map.put(key, value)
    actual fun remove(key: K): V? = map.remove(key)
    actual operator fun get(key: K): V? = map[key]
    actual operator fun set(key: K, value: V) {
        map[key] = value
    }
    actual fun clear() = map.clear()
    actual fun containsKey(key: K): Boolean = map.containsKey(key)
    actual val values: Collection<V> get() = map.values
    actual val entries: Set<Map.Entry<K, V>> get() = map.entries
    actual fun forEach(action: (Map.Entry<K, V>) -> Unit) = map.entries.forEach(action)
    actual fun getOrPut(key: K, defaultValue: () -> V): V {
        return map.getOrPut(key, defaultValue)
    }
    actual operator fun iterator(): Iterator<Map.Entry<K, V>> {
        return map.iterator()
    }
}

actual class GcQueue<T> actual constructor() {
    private val queue = java.util.concurrent.LinkedBlockingQueue<T>()
    actual fun put(element: T) {
        queue.put(element)
    }
    actual suspend fun take(): T {
        return queue.take()
    }
    actual fun poll(): T? {
        return queue.poll()
    }
    actual fun clear() {
        queue.clear()
    }
}

actual class GcThreadLocal<T> actual constructor() {
    private val local = ThreadLocal<T>()
    actual fun get(): T? = local.get()
    actual fun set(value: T) = local.set(value)
}

actual fun <T> gcThreadLocal(initial: () -> T): GcThreadLocal<T> {
    val local = GcThreadLocal<T>()
    local.set(initial())
    return local
}

actual class GcThreadRef(val thread: java.lang.Thread) {
    actual fun interrupt() {
        thread.interrupt()
    }
}

actual fun GcThreadRef.isCurrentThread(): Boolean {
    return this.thread == Thread.currentThread()
}

actual fun gcThread(name: String, block: suspend () -> Unit): GcThreadRef {
    val t = kotlin.concurrent.thread(name = name, isDaemon = true) {
        kotlinx.coroutines.runBlocking {
            block()
        }
    }
    return GcThreadRef(t)
}

actual fun <R> gcSynchronized(lock: Any, block: () -> R): R {
    return synchronized(lock, block)
}

actual fun bindServerToLanAddressOnly(): Boolean = true

private fun collectAndroidInterfaceCandidates(): Pair<List<com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress>, Boolean> {
    val candidates = mutableListOf<com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress>()
    var cmAvailable = false
    val context = (com.funhouse.shared.common.AppData.applicationContext as? android.content.Context)
        ?: (club.gepetto.utils.GcAppInfo.application_Context as? android.content.Context)

    if (context != null) {
        try {
            val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
            if (cm != null) {
                cmAvailable = true
                for (network in cm.allNetworks) {
                    val caps = cm.getNetworkCapabilities(network) ?: continue
                    val isWifiOrEth = caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
                        caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)
                    if (isWifiOrEth) {
                        val lp = cm.getLinkProperties(network) ?: continue
                        val ifaceName = lp.interfaceName.orEmpty()
                        for (linkAddr in lp.linkAddresses) {
                            val addr = linkAddr.address
                            if (addr is java.net.Inet4Address) {
                                val ip = addr.hostAddress
                                if (!ip.isNullOrBlank()) {
                                    candidates.add(
                                        com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress(
                                            interfaceName = ifaceName,
                                            ipv4 = ip,
                                            osSaysWifiOrEthernet = true
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }
    }

    try {
        val interfaces = java.net.NetworkInterface.getNetworkInterfaces()
        if (interfaces != null) {
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (iface.isLoopback || !iface.isUp || iface.isVirtual) continue
                val ifaceName = iface.name.orEmpty()
                val dispName = iface.displayName.orEmpty()
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (addr is java.net.Inet4Address) {
                        val ip = addr.hostAddress
                        if (!ip.isNullOrBlank()) {
                            candidates.add(
                                com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress(
                                    interfaceName = ifaceName,
                                    ipv4 = ip,
                                    osSaysWifiOrEthernet = false,
                                    displayName = dispName
                                )
                            )
                        }
                    }
                }
            }
        }
    } catch (e: Exception) {
        club.gepetto.GcLog.e("Failed to get LAN IP addresses", e)
    }

    return candidates to cmAvailable
}

actual fun getLanIpv4Addresses(): List<String> =
    com.funhouse.feature.funhouseenginekotlin.net.selectLanAddresses(collectAndroidInterfaceCandidates().first)

actual fun isMultiplayerWifiAvailable(): Boolean {
    val (candidates, cmAvailable) = collectAndroidInterfaceCandidates()
    return com.funhouse.feature.funhouseenginekotlin.net.isMobileWifiInterfaceCandidate(
        candidates = candidates,
        hasAuthoritativeConnectivityManager = cmAvailable
    )
}

actual fun isHostPortAvailable(ip: String, port: Int): Boolean {
    return try {
        val socket = java.net.Socket()
        socket.connect(java.net.InetSocketAddress(ip, port), 200)
        socket.close()
        true
    } catch (e: Exception) {
        false
    }
}

actual fun scanSubnetForHosts(myIp: String, networkPort: Int, onHostDiscovered: (String) -> Unit) {
    val parts = myIp.split(".")
    if (parts.size == 4) {
        val prefix = "${parts[0]}.${parts[1]}.${parts[2]}."
        val candidates = mutableListOf<String>()
        for (i in 1..254) {
            val target = "$prefix$i"
            if (target != myIp) candidates.add(target)
        }
        val pool = java.util.concurrent.Executors.newFixedThreadPool(32)
        for (ip in candidates) {
            pool.submit {
                if (isHostPortAvailable(ip, networkPort)) {
                    onHostDiscovered(ip)
                }
            }
        }
        pool.shutdown()
        try {
            if (!pool.awaitTermination(3, java.util.concurrent.TimeUnit.SECONDS)) {
                pool.shutdownNow()
            }
        } catch (_: Exception) {
            pool.shutdownNow()
        }
    }
}

actual fun gcSleep(ms: Long) {
    try {
        Thread.sleep(ms)
    } catch (e: Exception) {
        // Ignore
    }
}

actual fun isWebPlatform(): Boolean = false

actual fun prewarmLocalNetworkPermission() {
    // Handled at startup by FunHouseActivity runtime permission request.
}

