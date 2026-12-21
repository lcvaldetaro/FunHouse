package com.funhouse.funhouse_engine

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.w3c.dom.Element

class MultiplayerStringsTest {

    private val localeDirs = listOf(
        "values",
        "values-de",
        "values-es",
        "values-fr",
        "values-it",
        "values-pt"
    )

    private val expectedStringKeys = setOf(
        "mp_lobby_question",
        "mp_host_button",
        "mp_host_desc",
        "mp_join_button",
        "mp_join_desc",
        "mp_hint_same_network",
        "mp_host_web_unavailable",
        "mp_join_searching",
        "mp_join_none_found",
        "mp_join_unknown_game",
        "mp_join_unknown_host",
        "mp_join_enter_address",
        "mp_join_search_again",
        "mp_join_address_label",
        "mp_join_port_label",
        "mp_join_connect",
        "mp_invalid_address",
        "mp_invalid_port",
        "mp_error_no_wifi",
        "mp_error_port_in_use",
        "mp_error_server",
        "mp_error_connect",
        "mp_error_wrong_game",
        "mp_error_rejected",
        "mp_change_address",
        "mp_host_instead",
        "mp_subtitle_connecting",
        "mp_subtitle_connected",
        "mp_subtitle_connected_no_name",
        "mp_subtitle_disconnected",
        "mp_no_wifi_title",
        "mp_no_wifi_message",
        "mp_no_wifi_ok",
        "mp_qr_fab_desc",
        "mp_qr_invite_bar_text",
        "mp_qr_dialog_title",
        "mp_qr_dialog_message",
        "mp_qr_dialog_close"
    )

    private val specifierRegex = Regex("""%(\d+)\$[sd]""")

    private data class ParsedResources(
        val strings: Map<String, String>,
        val plurals: Map<String, Map<String, String>>
    )

    private fun parseStringsXml(localeDir: String): ParsedResources {
        val file = File("../../shared/common/src/commonMain/composeResources/$localeDir/strings.xml")
        assertTrue(file.exists(), "Missing strings.xml at ${file.path}")
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = doc.documentElement

        val strings = mutableMapOf<String, String>()
        val stringNodes = root.getElementsByTagName("string")
        for (i in 0 until stringNodes.length) {
            val el = stringNodes.item(i) as Element
            val name = el.getAttribute("name")
            if (name.startsWith("mp_") || name == "retry") {
                strings[name] = el.textContent
            }
        }

        val plurals = mutableMapOf<String, Map<String, String>>()
        val pluralNodes = root.getElementsByTagName("plurals")
        for (i in 0 until pluralNodes.length) {
            val el = pluralNodes.item(i) as Element
            val name = el.getAttribute("name")
            if (name.startsWith("mp_")) {
                val items = mutableMapOf<String, String>()
                val itemNodes = el.getElementsByTagName("item")
                for (j in 0 until itemNodes.length) {
                    val itemEl = itemNodes.item(j) as Element
                    items[itemEl.getAttribute("quantity")] = itemEl.textContent
                }
                plurals[name] = items
            }
        }

        return ParsedResources(strings, plurals)
    }

    private fun formatComposeMultiplatform(template: String, args: List<Any>): String {
        return specifierRegex.replace(template) { match ->
            val idx = match.groupValues[1].toInt() - 1
            args[idx].toString()
        }
    }

    private fun validateText(localeDir: String, keyLabel: String, text: String, expectedSpecs: Set<String>) {
        assertFalse(
            text.contains("""\'"""),
            "$localeDir/$keyLabel must not contain Android-escaped apostrophe \\': $text"
        )
        val specs = specifierRegex.findAll(text).map { it.value }.toSet()
        assertEquals(
            expectedSpecs,
            specs,
            "Specifier mismatch in $localeDir/$keyLabel"
        )
        val stripped = specifierRegex.replace(text, "")
        assertFalse(
            stripped.contains("%"),
            "Unindexed or unsupported '%' in $localeDir/$keyLabel: $text"
        )

        val maxArgIndex = specifierRegex.findAll(text)
            .map { it.groupValues[1].toInt() }
            .maxOrNull() ?: 0
        val sampleArgs = (1..maxArgIndex).map { i ->
            val spec = specs.first { it.startsWith("%$i$") }
            if (spec.endsWith("d")) 8082 else "Sample$i"
        }
        val formatted = formatComposeMultiplatform(text, sampleArgs)
        assertFalse(
            formatted.contains("%"),
            "Formatted output still contains '%' in $localeDir/$keyLabel: $formatted"
        )
    }

    @Test
    fun testMultiplayerStringsAcrossAllSixLocales() {
        val parsedByLocale = localeDirs.associateWith { parseStringsXml(it) }
        val base = parsedByLocale.getValue("values")

        assertTrue(base.strings.containsKey("retry"), "Base values/strings.xml must contain 'retry'")
        assertEquals(
            expectedStringKeys,
            base.strings.keys.filter { it.startsWith("mp_") }.toSet(),
            "Base mp_* string keys mismatch"
        )
        assertEquals(setOf("mp_subtitle_hosting"), base.plurals.keys)
        assertEquals(setOf("one", "other"), base.plurals.getValue("mp_subtitle_hosting").keys)

        for ((locale, parsed) in parsedByLocale) {
            assertTrue(parsed.strings.containsKey("retry"), "$locale/strings.xml missing 'retry'")
            assertEquals(
                expectedStringKeys,
                parsed.strings.keys.filter { it.startsWith("mp_") }.toSet(),
                "$locale mp_* string keys mismatch"
            )
            for (key in expectedStringKeys) {
                val baseSpecs = specifierRegex.findAll(base.strings.getValue(key)).map { it.value }.toSet()
                validateText(locale, key, parsed.strings.getValue(key), baseSpecs)
            }

            assertEquals(setOf("mp_subtitle_hosting"), parsed.plurals.keys, "$locale plurals keys mismatch")
            val pluralItems = parsed.plurals.getValue("mp_subtitle_hosting")
            assertEquals(setOf("one", "other"), pluralItems.keys, "$locale mp_subtitle_hosting quantities mismatch")
            val basePluralSpecs = specifierRegex
                .findAll(base.plurals.getValue("mp_subtitle_hosting").getValue("other"))
                .map { it.value }
                .toSet()
            for ((qty, itemText) in pluralItems) {
                validateText(locale, "mp_subtitle_hosting[$qty]", itemText, basePluralSpecs)
            }
        }
    }
}
