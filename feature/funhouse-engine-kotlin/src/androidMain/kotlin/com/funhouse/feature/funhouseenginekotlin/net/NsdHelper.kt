package com.funhouse.feature.funhouseenginekotlin.net

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import club.gepetto.GcLog
import java.net.Inet4Address

class NsdHelper(private val context: Context) {

    private val nsdManager = context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private val resolveLock = Any()
    private val resolveQueue = ArrayDeque<NsdServiceInfo>()
    private var resolving = false
    private var currentTargetGame: String = ""

    private fun acquireMulticastLock() {
        if (multicastLock == null) {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wifiManager != null) {
                multicastLock = wifiManager.createMulticastLock("FunHouseNsdMulticastLock").apply {
                    setReferenceCounted(false)
                    try {
                        acquire()
                        GcLog.d("NSD MulticastLock acquired")
                    } catch (e: Exception) {
                        GcLog.e("Failed to acquire MulticastLock: ${e.message}")
                    }
                }
            }
        }
    }

    private fun releaseMulticastLockIfIdle() {
        if (registrationListener != null || discoveryListener != null) return
        multicastLock?.let {
            try {
                if (it.isHeld) {
                    it.release()
                    GcLog.d("NSD MulticastLock released")
                }
            } catch (e: Exception) {
                GcLog.e("Failed to release MulticastLock: ${e.message}")
            }
        }
        multicastLock = null
    }

    var onServiceDiscovered: ((DiscoveredService) -> Unit)? = null

    fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?) {
        val manager = nsdManager ?: return
        if (registrationListener != null) {
            unregisterService()
        }
        GcLog.d("NsdHelper.registerService() game=$gameNickName handle=$hostHandle port=$port ip=$bindAddress")
        acquireMulticastLock()

        val cleanServiceName = sanitizeMdnsServiceName(gameNickName, hostHandle)
        val serviceInfo = NsdServiceInfo().apply {
            serviceName = cleanServiceName
            serviceType = "_funhouse-game._tcp."
            setPort(port)
            try {
                setAttribute("game", gameNickName)
                setAttribute("handle", hostHandle)
                setAttribute("v", "1")
                if (!bindAddress.isNullOrBlank() && !bindAddress.contains(":")) {
                    setAttribute("ip", bindAddress)
                }
            } catch (e: Exception) {
                GcLog.e("Failed to set NSD TXT attributes", e)
            }
        }

        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(registeredInfo: NsdServiceInfo) {
                GcLog.d("NSD Service registered: ${registeredInfo.serviceName}")
            }

            override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                GcLog.e("NSD Registration failed: $errorCode")
            }

            override fun onServiceUnregistered(unregisteredInfo: NsdServiceInfo) {
                GcLog.d("NSD Service unregistered: ${unregisteredInfo.serviceName}")
            }

            override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                GcLog.e("NSD Unregistration failed: $errorCode")
            }
        }
        registrationListener = listener

        try {
            manager.registerService(serviceInfo, NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (e: Exception) {
            GcLog.e("Failed to register NSD service", e)
            registrationListener = null
            releaseMulticastLockIfIdle()
        }
    }

    fun unregisterService() {
        GcLog.d("NsdHelper.unregisterService() called")
        registrationListener?.let { listener ->
            try {
                nsdManager?.unregisterService(listener)
            } catch (e: Exception) {
                GcLog.e("Failed to unregister NSD service", e)
            }
            registrationListener = null
        }
        releaseMulticastLockIfIdle()
    }

    fun discoverServices(targetGameNickName: String) {
        val manager = nsdManager ?: return
        if (discoveryListener != null) {
            stopDiscovery()
        }
        GcLog.d("NsdHelper.discoverServices() targetGameNickName=$targetGameNickName")
        synchronized(resolveLock) {
            resolveQueue.clear()
            resolving = false
            currentTargetGame = targetGameNickName
        }
        acquireMulticastLock()

        val listener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                GcLog.e("NSD Discovery failed to start: $errorCode")
                try {
                    manager.stopServiceDiscovery(this)
                } catch (_: Exception) {
                }
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                GcLog.e("NSD Discovery failed to stop: $errorCode")
            }

            override fun onDiscoveryStarted(serviceType: String) {
                GcLog.d("NSD Discovery started")
            }

            override fun onDiscoveryStopped(serviceType: String) {
                GcLog.d("NSD Discovery stopped")
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                GcLog.d("NSD Service found: ${serviceInfo.serviceName}")
                val type = serviceInfo.serviceType ?: ""
                if (type.contains("_funhouse-game") && serviceInfo.serviceName.startsWith("${targetGameNickName}_")) {
                    enqueueResolve(serviceInfo)
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                GcLog.d("NSD Service lost: ${serviceInfo.serviceName}")
            }
        }
        discoveryListener = listener

        try {
            manager.discoverServices("_funhouse-game._tcp.", NsdManager.PROTOCOL_DNS_SD, listener)
        } catch (e: Exception) {
            GcLog.e("Failed to discover NSD services", e)
            discoveryListener = null
            releaseMulticastLockIfIdle()
        }
    }

    fun stopDiscovery() {
        GcLog.d("NsdHelper.stopDiscovery() called")
        synchronized(resolveLock) {
            resolveQueue.clear()
            resolving = false
        }
        discoveryListener?.let { listener ->
            try {
                nsdManager?.stopServiceDiscovery(listener)
            } catch (e: Exception) {
                GcLog.e("Failed to stop NSD discovery", e)
            }
            discoveryListener = null
        }
        releaseMulticastLockIfIdle()
    }

    private fun enqueueResolve(serviceInfo: NsdServiceInfo) {
        synchronized(resolveLock) {
            resolveQueue.addLast(serviceInfo)
        }
        resolveNext()
    }

    private fun finishCurrentResolveAndAdvance() {
        synchronized(resolveLock) {
            resolving = false
        }
        resolveNext()
    }

    private fun resolveNext() {
        val manager = nsdManager ?: return
        val next: NsdServiceInfo = synchronized(resolveLock) {
            if (resolving || discoveryListener == null) return
            val item = resolveQueue.removeFirstOrNull() ?: return
            resolving = true
            item
        }

        val resolveListener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                GcLog.e("NSD Resolve failed for ${serviceInfo.serviceName}: $errorCode")
                finishCurrentResolveAndAdvance()
            }

            override fun onServiceResolved(resolvedServiceInfo: NsdServiceInfo) {
                try {
                    handleResolvedService(resolvedServiceInfo)
                } catch (e: Exception) {
                    GcLog.e("Error handling resolved NSD service", e)
                } finally {
                    finishCurrentResolveAndAdvance()
                }
            }
        }

        try {
            manager.resolveService(next, resolveListener)
        } catch (e: Exception) {
            GcLog.e("Failed to resolve NSD service ${next.serviceName}", e)
            finishCurrentResolveAndAdvance()
        }
    }

    private fun handleResolvedService(resolvedServiceInfo: NsdServiceInfo) {
        val targetGame = synchronized(resolveLock) { currentTargetGame }
        val attrs = try {
            resolvedServiceInfo.attributes
        } catch (_: Exception) {
            emptyMap()
        }

        val resolvedIpv4 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val addrs = resolvedServiceInfo.hostAddresses
            addrs.firstOrNull { it is Inet4Address && !it.isLoopbackAddress && !it.isLinkLocalAddress }?.hostAddress
                ?: addrs.firstOrNull { it is Inet4Address }?.hostAddress
        } else {
            @Suppress("DEPRECATION")
            val host = resolvedServiceInfo.host
            (host as? Inet4Address)?.takeIf { !it.isLoopbackAddress && !it.isLinkLocalAddress }?.hostAddress
                ?: (host as? Inet4Address)?.hostAddress
        }

        val txtIp = attrs["ip"]?.decodeToString()?.trim()?.takeIf {
            it.isNotEmpty() && !it.contains(":") && !it.startsWith("fe80", ignoreCase = true)
        }

        val hostAddress = resolvedIpv4?.takeIf {
            it.isNotEmpty() && !it.contains(":") && !it.startsWith("fe80", ignoreCase = true)
        } ?: txtIp

        val hostPort = resolvedServiceInfo.port
        if (hostAddress == null || hostPort <= 0) {
            GcLog.d("NSD Service ${resolvedServiceInfo.serviceName} skipped: no usable IPv4 (port=$hostPort)")
            return
        }

        val txtGame = attrs["game"]?.decodeToString()?.takeIf { it.isNotBlank() } ?: targetGame.ifEmpty { null }
        val fallbackHandle = if (targetGame.isNotEmpty()) {
            resolvedServiceInfo.serviceName.substringAfter("${targetGame}_", "").takeIf { it.isNotBlank() }
        } else {
            null
        }
        val txtHandle = attrs["handle"]?.decodeToString()?.takeIf { it.isNotBlank() } ?: fallbackHandle

        GcLog.d("NSD Service resolved: ${resolvedServiceInfo.serviceName} -> $hostAddress:$hostPort handle=$txtHandle")
        onServiceDiscovered?.invoke(
            DiscoveredService(
                address = hostAddress,
                port = hostPort,
                serviceName = resolvedServiceInfo.serviceName,
                gameNickName = txtGame,
                hostHandle = txtHandle
            )
        )
    }
}
