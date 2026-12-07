package com.funhouse.feature.funhouseenginekotlin.net

import club.gepetto.GcLog
import com.funhouse.feature.funhouseenginekotlin.util.getLanIpv4Addresses
import java.net.InetAddress
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.jmdns.JmDNS
import javax.jmdns.ServiceEvent
import javax.jmdns.ServiceInfo
import javax.jmdns.ServiceListener

actual class DiscoveryHelper actual constructor() {

    companion object {
        private const val SERVICE_TYPE = "_funhouse-game._tcp.local."
        private val executor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "FunHouseJmDns").apply { isDaemon = true }
        }
    }

    @Volatile
    actual var onServiceDiscovered: ((DiscoveredService) -> Unit)? = null

    private val regActive = AtomicBoolean(false)
    private val regGen = AtomicInteger(0)
    private var regJmdns: JmDNS? = null
    private var regService: ServiceInfo? = null

    private val discActive = AtomicBoolean(false)
    private val discGen = AtomicInteger(0)
    private var discJmdns: JmDNS? = null
    private var discListener: ServiceListener? = null

    actual fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?) {
        val gen = regGen.incrementAndGet()
        regActive.set(true)
        executor.submit {
            closeRegistrationInternal()
            if (!regActive.get() || regGen.get() != gen) return@submit
            var createdDns: JmDNS? = null
            try {
                val addr = bindAddress ?: getLanIpv4Addresses().firstOrNull()
                val dns = if (addr != null) {
                    JmDNS.create(InetAddress.getByName(addr))
                } else {
                    JmDNS.create()
                }
                createdDns = dns
                if (!regActive.get() || regGen.get() != gen) {
                    try {
                        dns.close()
                    } catch (_: Exception) {
                    }
                    return@submit
                }
                val props = hashMapOf(
                    "game" to gameNickName,
                    "handle" to hostHandle,
                    "v" to "1"
                )
                if (!addr.isNullOrBlank() && !addr.contains(":")) {
                    props["ip"] = addr
                }
                val serviceName = sanitizeMdnsServiceName(gameNickName, hostHandle)
                val info = ServiceInfo.create(SERVICE_TYPE, serviceName, port, 0, 0, props)
                dns.registerService(info)
                regJmdns = dns
                regService = info
                GcLog.d("JmDNS registered service $serviceName at ${addr ?: "default"}:$port")
            } catch (e: Exception) {
                GcLog.e("JmDNS failed to register service", e)
                try {
                    createdDns?.close()
                } catch (_: Exception) {
                }
            }
        }
    }

    actual fun unregisterService() {
        regActive.set(false)
        regGen.incrementAndGet()
        executor.submit {
            closeRegistrationInternal()
        }
    }

    private fun closeRegistrationInternal() {
        val dns = regJmdns
        regJmdns = null
        regService = null
        if (dns != null) {
            try {
                dns.unregisterAllServices()
            } catch (e: Exception) {
                GcLog.e("JmDNS unregisterAllServices error", e)
            }
            try {
                dns.close()
            } catch (e: Exception) {
                GcLog.e("JmDNS close error on unregister", e)
            }
        }
    }

    actual fun discoverServices(targetGameNickName: String) {
        val gen = discGen.incrementAndGet()
        discActive.set(true)
        executor.submit {
            closeDiscoveryInternal()
            if (!discActive.get() || discGen.get() != gen) return@submit
            var createdDns: JmDNS? = null
            try {
                val addr = getLanIpv4Addresses().firstOrNull()
                val dns = if (addr != null) {
                    JmDNS.create(InetAddress.getByName(addr))
                } else {
                    JmDNS.create()
                }
                createdDns = dns
                if (!discActive.get() || discGen.get() != gen) {
                    try {
                        dns.close()
                    } catch (_: Exception) {
                    }
                    return@submit
                }
                val listener = object : ServiceListener {
                    override fun serviceAdded(event: ServiceEvent) {
                        if (!discActive.get() || discGen.get() != gen) return
                        executor.submit {
                            if (!discActive.get() || discGen.get() != gen) return@submit
                            try {
                                dns.requestServiceInfo(event.type, event.name, 2000)
                            } catch (e: Exception) {
                                GcLog.d("JmDNS requestServiceInfo error: ${e.message}")
                            }
                        }
                    }

                    override fun serviceRemoved(event: ServiceEvent) {
                        GcLog.d("JmDNS service removed: ${event.name}")
                    }

                    override fun serviceResolved(event: ServiceEvent) {
                        if (!discActive.get() || discGen.get() != gen) return
                        reportResolvedInfo(event.info, targetGameNickName)
                    }
                }
                discJmdns = dns
                discListener = listener
                dns.addServiceListener(SERVICE_TYPE, listener)

                val existing = dns.list(SERVICE_TYPE, 1000)
                for (info in existing) {
                    if (!discActive.get() || discGen.get() != gen) break
                    reportResolvedInfo(info, targetGameNickName)
                }
            } catch (e: Exception) {
                GcLog.e("JmDNS failed to discover services", e)
                try {
                    createdDns?.close()
                } catch (_: Exception) {
                }
            }
        }
    }

    actual fun stopDiscovery() {
        discActive.set(false)
        discGen.incrementAndGet()
        executor.submit {
            closeDiscoveryInternal()
        }
    }

    private fun closeDiscoveryInternal() {
        val dns = discJmdns
        val listener = discListener
        discJmdns = null
        discListener = null
        if (dns != null) {
            if (listener != null) {
                try {
                    dns.removeServiceListener(SERVICE_TYPE, listener)
                } catch (_: Exception) {
                }
            }
            try {
                dns.close()
            } catch (e: Exception) {
                GcLog.e("JmDNS close error on stopDiscovery", e)
            }
        }
    }

    private fun reportResolvedInfo(info: ServiceInfo?, targetGameNickName: String) {
        if (info == null || info.port <= 0) return
        val txtGame = info.getPropertyString("game")?.takeIf { it.isNotBlank() }
        if (txtGame != null && txtGame != targetGameNickName) return
        if (txtGame == null && !info.name.startsWith("${targetGameNickName}_")) return

        val handle = info.getPropertyString("handle")?.takeIf { it.isNotBlank() }
            ?: info.name.substringAfter("${targetGameNickName}_", "").takeIf { it.isNotBlank() }

        val ipv4s = LinkedHashSet<String>()
        for (addr in info.inet4Addresses) {
            if (!addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                addr.hostAddress?.takeIf { !it.contains(":") }?.let { ipv4s.add(it) }
            }
        }
        for (hostAddr in info.hostAddresses) {
            if (!hostAddr.contains(":") &&
                !hostAddr.startsWith("127.") &&
                !hostAddr.startsWith("169.254.") &&
                hostAddr != "0.0.0.0"
            ) {
                ipv4s.add(hostAddr)
            }
        }
        if (ipv4s.isEmpty()) {
            info.getPropertyString("ip")?.trim()?.takeIf {
                it.isNotEmpty() && !it.contains(":") && !it.startsWith("127.") && !it.startsWith("169.254.")
            }?.let { ipv4s.add(it) }
        }

        for (ip in ipv4s) {
            GcLog.d("JmDNS resolved service ${info.name} -> $ip:${info.port} handle=$handle")
            onServiceDiscovered?.invoke(
                DiscoveredService(
                    address = ip,
                    port = info.port,
                    serviceName = info.name,
                    gameNickName = txtGame ?: targetGameNickName,
                    hostHandle = handle
                )
            )
        }
    }
}
