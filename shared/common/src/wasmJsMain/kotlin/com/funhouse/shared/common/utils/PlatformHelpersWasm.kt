package com.funhouse.shared.common.utils

import com.funhouse.shared.common.network.WebConnectionParams
import com.funhouse.shared.common.network.WebConnectionParser
import kotlinx.browser.window

actual fun speakText(text: String): Unit = js("""{
    if (text && text.trim() !== '') {
        if ('speechSynthesis' in window) {
            var utterance = new SpeechSynthesisUtterance(text);
            window.speechSynthesis.speak(utterance);
        }
    }
}""")

actual fun readAssetFile(fileName: String): String? {
    return AssetCache.cache[fileName]
}

actual fun saveTextToFile(fileName: String, text: String) {
    try {
        window.localStorage.setItem(fileName, text)
    } catch (e: Throwable) {
        club.gepetto.GcLog.e(e, "Failed to save '$fileName' to localStorage")
    }
}

actual fun readTextFromFile(fileName: String): String? {
    return try {
        window.localStorage.getItem(fileName)
    } catch (e: Throwable) {
        club.gepetto.GcLog.e(e, "Failed to read '$fileName' from localStorage")
        null
    }
}

actual fun installFile(name: String, overwrite: Boolean) {
    // No-op on Web target
}

actual fun loadImageBitmapFromFile(fileName: String): androidx.compose.ui.graphics.ImageBitmap? = null

actual fun stopGameThread() {
    kotlin.Thread.interruptAll()
}

private val terminalLines = mutableListOf<String>()

actual fun appendTerminalText(text: String) {
    terminalLines.addAll(text.lines().map { it.trim() }.filter { it.isNotEmpty() })
    while (terminalLines.size > 20) {
        terminalLines.removeAt(0)
    }
}

actual fun getLatestTerminalText(): String {
    return terminalLines.joinToString("\n")
}

actual fun clearTerminalText() {
    terminalLines.clear()
}

actual val isWebTarget: Boolean = true

fun isLocalWebSocketSupportedJs(): Boolean = js(
    """
    (function() {
        if (window.location.protocol !== 'https:') {
            return true;
        }
        try {
            var ws = new WebSocket('ws://127.0.0.1:9999');
            ws.close();
            return true;
        } catch (e) {
            return false;
        }
    })()
    """
)

actual val isLocalWebSocketSupported: Boolean = isLocalWebSocketSupportedJs()

actual fun getWebLaunchConnectionParams(): WebConnectionParams? = try {
    val parsed = WebConnectionParser.parseLinkParameters(
        search = window.location.search,
        hash = window.location.hash
    )
    if (parsed.ip != null || parsed.port != null) parsed else null
} catch (e: Throwable) {
    club.gepetto.GcLog.e(e, "Failed to parse web launch connection params")
    null
}



