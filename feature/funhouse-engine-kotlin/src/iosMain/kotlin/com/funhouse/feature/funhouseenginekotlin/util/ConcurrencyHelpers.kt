@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.funhouse.feature.funhouseenginekotlin.util

import club.gepetto.GcLog
import io.ktor.network.selector.SelectorManager
import io.ktor.network.sockets.aSocket
import kotlinx.atomicfu.atomic
import kotlinx.atomicfu.locks.reentrantLock
import kotlinx.atomicfu.locks.withLock
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.allocArray
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toLong
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import platform.Foundation.NSThread
import platform.darwin.freeifaddrs
import platform.darwin.getifaddrs
import platform.darwin.ifaddrs
import platform.darwin.inet_ntop
import platform.posix.AF_INET
import platform.posix.IFF_LOOPBACK
import platform.posix.IFF_UP
import platform.posix.INET_ADDRSTRLEN
import platform.posix.pthread_self
import platform.posix.sockaddr_in

// One process-wide reentrant lock (do NOT use objc_sync_enter/exit on Kotlin objects, iOS plan BUG-017).
// The engine runs every game command under gcSynchronized(this), so one lock behaves like desktop.
private val engineLock = reentrantLock()

actual fun <R> gcSynchronized(lock: Any, block: () -> R): R = engineLock.withLock(block)

actual class GcConcurrentMap<K, V> actual constructor() {
    private val map = mutableMapOf<K, V>()
    actual fun put(key: K, value: V): V? = gcSynchronized(this) { map.put(key, value) }
    actual fun remove(key: K): V? = gcSynchronized(this) { map.remove(key) }
    actual operator fun get(key: K): V? = gcSynchronized(this) { map[key] }
    actual operator fun set(key: K, value: V) {
        gcSynchronized(this) { map[key] = value }
    }
    actual fun clear() = gcSynchronized(this) { map.clear() }
    actual fun containsKey(key: K): Boolean = gcSynchronized(this) { map.containsKey(key) }
    actual val values: Collection<V> get() = gcSynchronized(this) { map.values.toList() }
    actual val entries: Set<Map.Entry<K, V>> get() = gcSynchronized(this) { map.entries.toSet() }
    actual fun forEach(action: (Map.Entry<K, V>) -> Unit) = gcSynchronized(this) { map.entries.toList() }.forEach(action)
    actual fun getOrPut(key: K, defaultValue: () -> V): V = gcSynchronized(this) { map.getOrPut(key, defaultValue) }
    actual operator fun iterator(): Iterator<Map.Entry<K, V>> = gcSynchronized(this) { map.toMap().entries.iterator() }
}

actual class GcQueue<T> actual constructor() {
    private val channel = Channel<T>(Channel.UNLIMITED)
    actual fun put(element: T) {
        channel.trySend(element)
    }
    actual suspend fun take(): T = channel.receive()
    actual fun poll(): T? = channel.tryReceive().getOrNull()
    actual fun clear() {
        while (true) {
            val result = channel.tryReceive()
            if (result.isFailure || result.isClosed) break
        }
    }
}

// Per-thread value, like java.lang.ThreadLocal: each player thread keeps its own active player index.
actual class GcThreadLocal<T> actual constructor() {
    private val lock = reentrantLock()
    private val values = mutableMapOf<ULong, T>()
    private fun threadKey(): ULong = pthread_self().toLong().toULong()
    actual fun get(): T? = lock.withLock { values[threadKey()] }
    actual fun set(value: T) {
        lock.withLock { values[threadKey()] = value }
    }
}

actual fun <T> gcThreadLocal(initial: () -> T): GcThreadLocal<T> =
    GcThreadLocal<T>().apply { set(initial()) }

// A real thread per gcThread call, like desktop: the block runs in runBlocking on its own NSThread,
// so GcThreadLocal and isCurrentThread() work. interrupt() cancels the coroutine, which ends a
// blocked GcQueue.take() (desktop: Thread.interrupt()).
actual class GcThreadRef internal constructor() {
    internal var thread: NSThread? = null
    private val job = atomic<Job?>(null)
    private val interrupted = atomic(false)

    internal fun attach(j: Job) {
        job.value = j
        if (interrupted.value) j.cancel()
    }

    actual fun interrupt() {
        interrupted.value = true
        job.value?.cancel()
    }
}

actual fun GcThreadRef.isCurrentThread(): Boolean {
    val t = thread ?: return false
    return NSThread.currentThread.isEqual(t)
}

actual fun gcThread(name: String, block: suspend () -> Unit): GcThreadRef {
    val ref = GcThreadRef()
    val t = NSThread(block = {
        try {
            runBlocking {
                coroutineContext[Job]?.let { ref.attach(it) }
                block()
            }
        } catch (t: Throwable) {
            GcLog.d("gcThread $name ended: ${t.message}")
        }
    })
    t.name = name
    t.stackSize = 8uL * 1024uL * 1024uL // the classic engines recurse; the 512 KB default is small
    ref.thread = t
    t.start()
    return ref
}

actual fun bindServerToLanAddressOnly(): Boolean = true

private fun collectIosInterfaceCandidates(): List<com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress> {
    val candidates = mutableListOf<com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress>()
    memScoped {
        val list = alloc<CPointerVar<ifaddrs>>()
        if (getifaddrs(list.ptr) != 0) return emptyList()
        try {
            var current = list.value
            while (current != null) {
                val ifa = current.pointed
                val addr = ifa.ifa_addr
                val flags = ifa.ifa_flags.toInt()
                if (addr != null && addr.pointed.sa_family.toInt() == AF_INET &&
                    (flags and IFF_UP) != 0 && (flags and IFF_LOOPBACK) == 0
                ) {
                    val ifaceName = ifa.ifa_name?.toKString().orEmpty()
                    val buffer = allocArray<ByteVar>(INET_ADDRSTRLEN)
                    val sin = addr.reinterpret<sockaddr_in>()
                    if (inet_ntop(AF_INET, sin.pointed.sin_addr.ptr, buffer, INET_ADDRSTRLEN.toUInt()) != null) {
                        candidates.add(
                            com.funhouse.feature.funhouseenginekotlin.net.InterfaceAddress(
                                interfaceName = ifaceName,
                                ipv4 = buffer.toKString()
                            )
                        )
                    }
                }
                current = ifa.ifa_next
            }
        } finally {
            freeifaddrs(list.value)
        }
    }
    return candidates
}

// LAN (Wi-Fi/Ethernet) IPv4 addresses of the active, non-loopback interfaces, filtered via selectLanAddresses.
actual fun getLanIpv4Addresses(): List<String> =
    com.funhouse.feature.funhouseenginekotlin.net.selectLanAddresses(collectIosInterfaceCandidates())

actual fun isMultiplayerWifiAvailable(): Boolean =
    com.funhouse.feature.funhouseenginekotlin.net.isMobileWifiInterfaceCandidate(
        candidates = collectIosInterfaceCandidates(),
        hasAuthoritativeConnectivityManager = false
    )

private suspend fun canConnect(selector: SelectorManager, ip: String, port: Int, timeoutMs: Long): Boolean =
    try {
        withTimeout(timeoutMs) {
            aSocket(selector).tcp().connect(ip, port).close()
        }
        true
    } catch (e: Throwable) {
        false
    }

// Same 200 ms limit as desktop.
actual fun isHostPortAvailable(ip: String, port: Int): Boolean = runBlocking {
    val selector = SelectorManager(Dispatchers.Default)
    try {
        canConnect(selector, ip, port, 200)
    } finally {
        selector.close()
    }
}

// Probe the /24 subnet with up to 32 connections at a time, report every host that accepts
// a connection, and return within 3 seconds.
actual fun scanSubnetForHosts(myIp: String, networkPort: Int, onHostDiscovered: (String) -> Unit) {
    val parts = myIp.split(".")
    if (parts.size != 4) return
    val prefix = "${parts[0]}.${parts[1]}.${parts[2]}."
    val candidates = (1..254).map { "$prefix$it" }.filter { it != myIp }
    runBlocking {
        val selector = SelectorManager(Dispatchers.Default)
        try {
            withTimeoutOrNull(3_000) {
                coroutineScope {
                    val permits = Semaphore(32)
                    for (ip in candidates) {
                        launch(Dispatchers.Default) {
                            permits.withPermit {
                                if (canConnect(selector, ip, networkPort, 200)) {
                                    onHostDiscovered(ip)
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            selector.close()
        }
    }
}

actual fun gcSleep(ms: Long) {
    Thread.sleep(ms) // kotlin.Thread shim from :shared:common (chunked usleep)
}

actual fun isWebPlatform(): Boolean = false

private val localNetworkPrewarmed = atomic(false)

/**
 * Triggers the iOS Local Network permission dialog once when entering the multiplayer lobby,
 * before the user taps Join and starts the 3-second subnet scan.
 */
actual fun prewarmLocalNetworkPermission() {
    if (!localNetworkPrewarmed.compareAndSet(expect = false, update = true)) return
    CoroutineScope(Dispatchers.Default).launch {
        val lanIp = getLanIpv4Addresses().firstOrNull()
        val probeIp = lanIp?.substringBeforeLast('.')?.let { "$it.1" } ?: "224.0.0.251"
        val selector = SelectorManager(Dispatchers.Default)
        try {
            withTimeoutOrNull(200) {
                aSocket(selector).tcp().connect(probeIp, 8082).close()
            }
        } catch (_: Throwable) {
        } finally {
            selector.close()
        }
    }
}
