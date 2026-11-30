package com.funhouse.feature.funhouseenginekotlin.util

import kotlinx.atomicfu.locks.reentrantLock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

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

// Plain field: correct only while multiplayer is stubbed on iOS (one player). Real per-thread
// storage is required before iOS multiplayer is enabled (see iOS plan 6.4.1).
actual class GcThreadLocal<T> actual constructor() {
    private var value: T? = null
    actual fun get(): T? = value
    actual fun set(value: T) {
        this.value = value
    }
}

actual fun <T> gcThreadLocal(initial: () -> T): GcThreadLocal<T> =
    GcThreadLocal<T>().apply { set(initial()) }

actual class GcThreadRef(val job: Job? = null) {
    actual fun interrupt() {
        job?.cancel()
    }
}

actual fun GcThreadRef.isCurrentThread(): Boolean = true

actual fun gcThread(name: String, block: suspend () -> Unit): GcThreadRef {
    val job = CoroutineScope(Dispatchers.Default).launch {
        try {
            block()
        } catch (t: Throwable) {
            club.gepetto.GcLog.e("gcThread $name ended with an exception", t)
        }
    }
    return GcThreadRef(job)
}

// Do NOT use objc_sync_enter/exit on Kotlin objects (iOS plan BUG-017). One process-wide reentrant
// lock: coarse, but safe; the engine only locks short sections, and nested calls re-enter.
private val engineLock = reentrantLock()

actual fun <R> gcSynchronized(lock: Any, block: () -> R): R {
    engineLock.lock()
    try {
        return block()
    } finally {
        engineLock.unlock()
    }
}

actual fun getLocalIps(): List<String> = emptyList()

actual fun isHostPortAvailable(ip: String, port: Int): Boolean = false

actual fun scanSubnetForHost(myIp: String, networkPort: Int, onHostDiscovered: (String) -> Unit) {
    // No multiplayer on iOS yet.
}

actual fun gcSleep(ms: Long) {
    Thread.sleep(ms) // kotlin.Thread shim from :shared:common (chunked usleep)
}

actual fun isWebPlatform(): Boolean = false
