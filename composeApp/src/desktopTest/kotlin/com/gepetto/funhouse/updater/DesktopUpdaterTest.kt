package com.gepetto.funhouse.updater

import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.update_available_message
import com.funhouse.shared.common.generated.resources.update_available_title
import com.funhouse.shared.common.generated.resources.update_btn_later
import com.funhouse.shared.common.generated.resources.update_btn_update
import com.funhouse.shared.common.generated.resources.update_downloading_message
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import java.io.File
import java.net.InetSocketAddress
import java.nio.file.Files
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopUpdaterTest {

    private val sampleVersionJson = """
        {
          "versionName": "2.1.68",
          "versionCodeMac": 1684,
          "versionCodeWindows": 1685,
          "urlMacIntel": "https://gepetto.club/games/funhouse-intel.dmg",
          "urlMacM1": "https://gepetto.club/games/funhouse-m1.dmg",
          "urlWindows": "https://gepetto.club/games/funhouse.msi"
        }
    """.trimIndent()

    @Test
    fun testUpdateInfoIsNewerThan() {
        val info = UpdateInfo(
            versionName = "2.1.68",
            versionCode = 1684L,
            downloadUrl = "https://gepetto.club/games/funhouse-m1.dmg"
        )
        assertTrue(info.isNewerThan(1674L))
        assertFalse(info.isNewerThan(1684L))
        assertFalse(info.isNewerThan(1694L))
    }

    @Test
    fun testParseUpdateInfoForMacM1() {
        val info = DesktopUpdater.parseUpdateInfo(
            jsonText = sampleVersionJson,
            isMac = true,
            isWindows = false,
            isMacM1 = true
        )
        assertNotNull(info)
        assertEquals("2.1.68", info.versionName)
        assertEquals(1684L, info.versionCode)
        assertEquals("https://gepetto.club/games/funhouse-m1.dmg", info.downloadUrl)
    }

    @Test
    fun testParseUpdateInfoForMacIntel() {
        val info = DesktopUpdater.parseUpdateInfo(
            jsonText = sampleVersionJson,
            isMac = true,
            isWindows = false,
            isMacM1 = false
        )
        assertNotNull(info)
        assertEquals("2.1.68", info.versionName)
        assertEquals(1684L, info.versionCode)
        assertEquals("https://gepetto.club/games/funhouse-intel.dmg", info.downloadUrl)
    }

    @Test
    fun testParseUpdateInfoForWindows() {
        val info = DesktopUpdater.parseUpdateInfo(
            jsonText = sampleVersionJson,
            isMac = false,
            isWindows = true,
            isMacM1 = false
        )
        assertNotNull(info)
        assertEquals("2.1.68", info.versionName)
        assertEquals(1685L, info.versionCode)
        assertEquals("https://gepetto.club/games/funhouse.msi", info.downloadUrl)
    }

    @Test
    fun testParseUpdateInfoInvalidOrIncompleteJson() {
        assertNull(
            DesktopUpdater.parseUpdateInfo(
                jsonText = "{ not valid json }",
                isMac = true,
                isWindows = false,
                isMacM1 = true
            )
        )
        assertNull(
            DesktopUpdater.parseUpdateInfo(
                jsonText = sampleVersionJson,
                isMac = false,
                isWindows = false,
                isMacM1 = false
            )
        )
        assertNull(
            DesktopUpdater.parseUpdateInfo(
                jsonText = """{"versionName": "", "versionCodeMac": 1684, "urlMacM1": "https://gepetto.club/games/funhouse-m1.dmg"}""",
                isMac = true,
                isWindows = false,
                isMacM1 = true
            )
        )
        assertNull(
            DesktopUpdater.parseUpdateInfo(
                jsonText = """{"versionName": "2.1.68", "versionCodeMac": 0, "urlMacM1": "https://gepetto.club/games/funhouse-m1.dmg"}""",
                isMac = true,
                isWindows = false,
                isMacM1 = true
            )
        )
        assertNull(
            DesktopUpdater.parseUpdateInfo(
                jsonText = """{"versionName": "2.1.68", "versionCodeMac": 1684, "urlMacM1": ""}""",
                isMac = true,
                isWindows = false,
                isMacM1 = true
            )
        )
    }

    @Test
    fun testResolveInstallerFileName() {
        assertEquals(
            "funhouse-m1.dmg",
            DesktopUpdater.resolveInstallerFileName("https://gepetto.club/games/funhouse-m1.dmg")
        )
        assertEquals(
            "funhouse-intel.dmg",
            DesktopUpdater.resolveInstallerFileName("https://gepetto.club/games/funhouse-intel.dmg?v=123")
        )
        assertEquals(
            "funhouse.msi",
            DesktopUpdater.resolveInstallerFileName("https://gepetto.club/games/funhouse.msi")
        )
        val expectedFallback = if (DesktopUpdater.isMac()) "funhouse.dmg" else "funhouse.msi"
        assertEquals(
            expectedFallback,
            DesktopUpdater.resolveInstallerFileName("https://gepetto.club/games/")
        )
    }

    @Test
    fun testResolveUpdateUrlSystemPropertyOverride() {
        val previous = System.getProperty(DesktopUpdater.UPDATE_URL_SYS_PROP)
        try {
            System.setProperty(DesktopUpdater.UPDATE_URL_SYS_PROP, "http://127.0.0.1:18080/version.json")
            assertEquals("http://127.0.0.1:18080/version.json", DesktopUpdater.resolveUpdateUrl())

            System.clearProperty(DesktopUpdater.UPDATE_URL_SYS_PROP)
            if (System.getenv(DesktopUpdater.UPDATE_URL_ENV_VAR).isNullOrBlank()) {
                assertEquals(DesktopUpdater.DEFAULT_UPDATE_JSON_URL, DesktopUpdater.resolveUpdateUrl())
            }
        } finally {
            if (previous == null) {
                System.clearProperty(DesktopUpdater.UPDATE_URL_SYS_PROP)
            } else {
                System.setProperty(DesktopUpdater.UPDATE_URL_SYS_PROP, previous)
            }
        }
    }

    @Test
    fun testCheckForUpdatesAndDownloadUpdateFileWithoutQuarantine() {
        val payload = "mock-funhouse-dmg-binary-payload-content".repeat(250).toByteArray()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val port = server.address.port
        val manifestJson = """
            {
              "versionName": "9.9.99",
              "versionCodeMac": 99994,
              "versionCodeWindows": 99995,
              "urlMacIntel": "http://127.0.0.1:$port/games/funhouse-intel.dmg",
              "urlMacM1": "http://127.0.0.1:$port/games/funhouse-m1.dmg",
              "urlWindows": "http://127.0.0.1:$port/games/funhouse.msi"
            }
        """.trimIndent().toByteArray()

        server.createContext("/games/version.json") { exchange ->
            exchange.sendResponseHeaders(200, manifestJson.size.toLong())
            exchange.responseBody.use { it.write(manifestJson) }
        }
        server.createContext("/games/funhouse-m1.dmg") { exchange ->
            exchange.sendResponseHeaders(200, payload.size.toLong())
            exchange.responseBody.use { it.write(payload) }
        }
        server.createContext("/games/missing.dmg") { exchange ->
            exchange.sendResponseHeaders(404, -1)
            exchange.close()
        }
        server.start()

        val tempDir = Files.createTempDirectory("funhouse_desktop_updater_test").toFile()
        try {
            val info = DesktopUpdater.checkForUpdates("http://127.0.0.1:$port/games/version.json")
            assertNotNull(info)
            assertEquals("9.9.99", info.versionName)
            assertTrue(info.versionCode > 0L)

            val progressValues = mutableListOf<Float?>()
            val downloadedFile = DesktopUpdater.downloadUpdateFile(
                downloadUrl = "http://127.0.0.1:$port/games/funhouse-m1.dmg",
                targetDir = tempDir,
                onProgress = { progressValues.add(it) }
            )

            assertNotNull(downloadedFile)
            assertTrue(downloadedFile.exists())
            assertEquals("funhouse-m1.dmg", downloadedFile.name)
            assertFalse(File(tempDir, "funhouse-m1.dmg.part").exists())
            assertTrue(payload.contentEquals(downloadedFile.readBytes()))
            assertTrue(progressValues.isNotEmpty())
            assertEquals(1f, progressValues.last())

            if (DesktopUpdater.isMac()) {
                val proc = ProcessBuilder("xattr", downloadedFile.absolutePath).start()
                val attrs = proc.inputStream.bufferedReader().use { it.readText() }
                proc.waitFor()
                assertFalse(attrs.contains("com.apple.quarantine"))
            }

            val failedDownload = DesktopUpdater.downloadUpdateFile(
                downloadUrl = "http://127.0.0.1:$port/games/missing.dmg",
                targetDir = tempDir
            )
            assertNull(failedDownload)
            assertFalse(File(tempDir, "missing.dmg").exists())
            assertFalse(File(tempDir, "missing.dmg.part").exists())
        } finally {
            server.stop(0)
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun testParseUpdateInfoWebsiteFileMatchesSchema() {
        val possibleWebsiteFiles = listOf(
            File("website/version.json"),
            File("../website/version.json"),
            File("FunHouse/website/version.json")
        )
        val websiteFile = possibleWebsiteFiles.find { it.exists() }
        assertNotNull(websiteFile, "Expected website/version.json to exist")

        val content = websiteFile.readText()
        val macM1Info = DesktopUpdater.parseUpdateInfo(content, isMac = true, isWindows = false, isMacM1 = true)
        assertNotNull(macM1Info)
        assertTrue(macM1Info.versionCode > 0L)
        assertTrue(macM1Info.downloadUrl.startsWith("https://github.com/lcvaldetaro/FunHouse/releases/download/funhouse-current/"))
        assertTrue(macM1Info.downloadUrl.endsWith("-m1.dmg"))

        val macIntelInfo = DesktopUpdater.parseUpdateInfo(content, isMac = true, isWindows = false, isMacM1 = false)
        assertNotNull(macIntelInfo)
        assertTrue(macIntelInfo.versionCode > 0L)
        assertTrue(macIntelInfo.downloadUrl.startsWith("https://github.com/lcvaldetaro/FunHouse/releases/download/funhouse-current/"))
        assertTrue(macIntelInfo.downloadUrl.endsWith("-intel.dmg"))

        val winInfo = DesktopUpdater.parseUpdateInfo(content, isMac = false, isWindows = true, isMacM1 = false)
        assertNotNull(winInfo)
        assertEquals(macM1Info.versionCode + 1L, winInfo.versionCode)
        assertTrue(winInfo.downloadUrl.startsWith("https://github.com/lcvaldetaro/FunHouse/releases/download/funhouse-current/"))
        assertTrue(winInfo.downloadUrl.endsWith(".msi"))
    }

    @Test
    fun testLocalizedUpdateStringsHaveNoRawPercentPlaceholders() {
        val originalLocale = Locale.getDefault()
        val locales = listOf(
            Locale.ENGLISH,
            Locale.GERMAN,
            Locale.forLanguageTag("es"),
            Locale.FRENCH,
            Locale.ITALIAN,
            Locale.forLanguageTag("pt")
        )
        try {
            runBlocking {
                for (locale in locales) {
                    Locale.setDefault(locale)
                    val title = getString(Res.string.update_available_title)
                    val availableMessage = getString(Res.string.update_available_message, "2.1.68")
                    val downloadingMessage = getString(Res.string.update_downloading_message, "2.1.68")
                    val btnUpdate = getString(Res.string.update_btn_update)
                    val btnLater = getString(Res.string.update_btn_later)

                    listOf(title, availableMessage, downloadingMessage, btnUpdate, btnLater).forEach { text ->
                        assertTrue(text.isNotBlank(), "Blank update string for locale $locale")
                        assertFalse(text.contains("%"), "Unresolved placeholder in '$text' for locale $locale")
                    }
                    assertTrue(availableMessage.contains("2.1.68"), "Missing version in '$availableMessage' for $locale")
                    assertTrue(downloadingMessage.contains("2.1.68"), "Missing version in '$downloadingMessage' for $locale")
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}
