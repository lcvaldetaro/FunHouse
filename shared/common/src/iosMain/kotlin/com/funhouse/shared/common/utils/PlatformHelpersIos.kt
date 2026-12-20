@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.funhouse.shared.common.utils

import androidx.compose.ui.graphics.ImageBitmap
import club.gepetto.GcLog
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.generated.resources.Res
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataWithContentsOfFile
import platform.Foundation.writeToFile

// Lazy: do not start the audio engine before the app run loop is active (same as gepetto-utils Utils.ios.kt).
private val speechSynthesizer by lazy { AVSpeechSynthesizer() }

actual fun speakText(text: String) {
    if (text.isBlank()) return
    speechSynthesizer.speakUtterance(AVSpeechUtterance(string = text))
}

private fun readFileText(fullPath: String): String? {
    val data = NSData.dataWithContentsOfFile(fullPath) ?: return null
    return NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
}

@OptIn(ExperimentalResourceApi::class)
private fun readBundledBytes(path: String): ByteArray? = runBlocking {
    try {
        Res.readBytes(path)
    } catch (e: Exception) {
        null
    }
}

// Same as desktop: read the file bundled with the app first, then the installed copy.
// Some files are read but never installed (for example dictionary.txt for Hangman). (iOS plan BUG-029)
actual fun readAssetFile(fileName: String): String? {
    readBundledBytes("files/$fileName")?.let { return it.decodeToString() }
    val folder = AppData.gameFolderFile as? java.io.File ?: return null
    return readFileText("${folder.path}/$fileName")
}

actual fun saveTextToFile(fileName: String, text: String) {
    val fullPath = "${AppData.packageFolder}/$fileName"
    val parent = fullPath.substringBeforeLast('/')
    NSFileManager.defaultManager.createDirectoryAtPath(parent, withIntermediateDirectories = true, attributes = null, error = null)
    val nsString = NSString.create(string = text)
    if (!nsString.writeToFile(fullPath, atomically = true, encoding = NSUTF8StringEncoding, error = null)) {
        GcLog.e("saveTextToFile: write failed: $fullPath")
    }
}

actual fun readTextFromFile(fileName: String): String? = readFileText("${AppData.packageFolder}/$fileName")

// Do not guess bundle paths: use the Compose Resources API (the same API the wasm entry point uses).
actual fun installFile(name: String, overwrite: Boolean) {
    val fileManager = NSFileManager.defaultManager
    val destFolder = AppData.gameFolderFile as? java.io.File ?: return
    if (!fileManager.fileExistsAtPath(destFolder.path)) destFolder.mkdirs()
    val destPath = "${destFolder.path}/$name"
    if (fileManager.fileExistsAtPath(destPath) && !overwrite) return

    val bytes = readBundledBytes("files/$name") ?: readBundledBytes("drawable/$name") ?: run {
        GcLog.e("installFile: resource not found: $name")
        return
    }
    // addressOf(0) throws on an empty array: write an empty NSData instead.
    val data = if (bytes.isEmpty()) NSData() else bytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
    }
    if (!data.writeToFile(destPath, atomically = true)) {
        GcLog.e("installFile: write failed: $destPath")
    }
}

actual fun loadImageBitmapFromFile(fileName: String): ImageBitmap? {
    val folder = AppData.gameFolderFile as? java.io.File ?: return null
    val file = java.io.File(folder, fileName)
    if (!file.exists()) return null
    val bytes = file.readBytes()
    if (bytes.isEmpty()) return null
    return try {
        bytes.decodeToImageBitmap()
    } catch (e: Exception) {
        null
    }
}

actual fun stopGameThread() {
    // Same as desktop: game classes stop their own coroutines.
}

// Same as desktop: no terminal mirror on iOS.
actual fun appendTerminalText(text: String) {}
actual fun getLatestTerminalText(): String = ""
actual fun clearTerminalText() {}

actual val isWebTarget: Boolean = false

// iOS multiplayer uses Ktor WebSockets and a subnet scan, like desktop (feature/funhouse-engine-kotlin iosMain).
// Info.plist must keep NSLocalNetworkUsageDescription, or iOS blocks connections to other devices.
actual val isLocalWebSocketSupported: Boolean = true
actual fun getWebLaunchConnectionParams(): com.funhouse.shared.common.network.WebConnectionParams? = null
