package com.funhouse.feature.funhouseenginekotlin.net

import android.content.Context
import club.gepetto.utils.GcAppInfo
import com.funhouse.shared.common.AppData

actual class DiscoveryHelper actual constructor() {
    private val nsd: NsdHelper? = (
        (AppData.applicationContext as? Context)
            ?: (GcAppInfo.application_Context as? Context)
        )?.let { NsdHelper(it) }

    private var callback: ((DiscoveredService) -> Unit)? = null

    actual var onServiceDiscovered: ((DiscoveredService) -> Unit)?
        get() = callback
        set(value) {
            callback = value
            nsd?.onServiceDiscovered = value
        }

    actual fun registerService(gameNickName: String, hostHandle: String, port: Int, bindAddress: String?) {
        nsd?.registerService(gameNickName, hostHandle, port, bindAddress)
    }

    actual fun unregisterService() {
        nsd?.unregisterService()
    }

    actual fun discoverServices(targetGameNickName: String) {
        nsd?.discoverServices(targetGameNickName)
    }

    actual fun stopDiscovery() {
        nsd?.stopDiscovery()
    }
}
