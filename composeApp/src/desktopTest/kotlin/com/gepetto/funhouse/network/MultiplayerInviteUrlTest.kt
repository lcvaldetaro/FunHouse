package com.gepetto.funhouse.network

import club.gepetto.composeutils.qrcode.QrCodeEncoder
import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_close
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_message
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_title
import com.funhouse.shared.common.generated.resources.mp_qr_fab_desc
import com.funhouse.shared.common.generated.resources.mp_qr_invite_bar_text
import com.funhouse.shared.common.network.MultiplayerInviteUrl
import com.funhouse.shared.common.network.WebConnectionParser
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MultiplayerInviteUrlTest {

    @Test
    fun testBuildJoinUrlExactFormatAndNoTrailingSlash() {
        val url = MultiplayerInviteUrl.buildJoinUrl("192.168.1.50", 8082)
        assertEquals("http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082", url)
        assertFalse(url.endsWith("/"))
    }

    @Test
    fun testBuildJoinUrlTrimsAddressAndSupportsCustomPort() {
        val url = MultiplayerInviteUrl.buildJoinUrl("  10.0.0.42  ", 9090)
        assertEquals("http://gepetto.club/games/funhouse.html#ip=10.0.0.42&port=9090", url)
    }

    @Test
    fun testBuildJoinUrlRoundTripsWithWebConnectionParserAndQrCodeEncoder() {
        val samples = listOf(
            "192.168.1.50" to 8082,
            "255.255.255.255" to 65535,
            "my-macbook.local" to 8082,
        )
        for ((address, port) in samples) {
            val url = MultiplayerInviteUrl.buildJoinUrl(address, port)
            val parsed = WebConnectionParser.parseLinkParameters(
                search = null,
                hash = "#" + url.substringAfter("#"),
            )
            assertEquals(address, parsed.ip)
            assertEquals(port, parsed.port)

            // Version 5 (37x37) QR code matrix for 65..69-byte FunHouse join URLs
            val matrix = QrCodeEncoder.encode(url)
            assertEquals(37, matrix.size)
        }
    }

    @Test
    fun testIsShareableHostAddress() {
        assertTrue(MultiplayerInviteUrl.isShareableHostAddress("192.168.1.50"))
        assertTrue(MultiplayerInviteUrl.isShareableHostAddress(" 10.0.0.2 "))
        assertTrue(MultiplayerInviteUrl.isShareableHostAddress("my-macbook.local"))

        assertFalse(MultiplayerInviteUrl.isShareableHostAddress(""))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("   "))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("127.0.0.1"))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("127.1.2.3"))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("localhost"))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("LOCALHOST"))
        assertFalse(MultiplayerInviteUrl.isShareableHostAddress("0.0.0.0"))
    }

    @Test
    fun testHostQrStringsLocalizedInAllSixLanguagesWithNoRawPercent() {
        val originalLocale = Locale.getDefault()
        val locales = listOf(
            Locale.ENGLISH,
            Locale.GERMAN,
            Locale.forLanguageTag("es"),
            Locale.FRENCH,
            Locale.ITALIAN,
            Locale.forLanguageTag("pt"),
        )
        try {
            runBlocking {
                for (locale in locales) {
                    Locale.setDefault(locale)
                    val fabDesc = getString(Res.string.mp_qr_fab_desc)
                    val inviteBarText = getString(Res.string.mp_qr_invite_bar_text)
                    val title = getString(Res.string.mp_qr_dialog_title)
                    val message = getString(Res.string.mp_qr_dialog_message)
                    val close = getString(Res.string.mp_qr_dialog_close)

                    listOf(fabDesc, inviteBarText, title, message, close).forEach { text ->
                        assertTrue(text.isNotBlank(), "Blank QR string for locale $locale")
                        assertFalse(text.contains("%"), "Unresolved '%' in '$text' for locale $locale")
                    }
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}
