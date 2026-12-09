package com.gepetto.funhouse.intentprocessors

import com.funhouse.feature.funhouseenginekotlin.util.isMultiplayerWifiAvailable
import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.mp_no_wifi_message
import com.funhouse.shared.common.generated.resources.mp_no_wifi_ok
import com.funhouse.shared.common.generated.resources.mp_no_wifi_title
import com.funhouse.shared.common.models.GameType
import com.gepetto.funhouse.models.GameList
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class MultiplayerWifiCheckTest {

    private fun createSeededProcessor(): FunHouseIntentProcessor {
        val processor = FunHouseIntentProcessor(loadInitialGames = false)
        processor.onIntentCommand(
            FunHouseIntentCommand.GotoLoaded(
                gameList = GameList(gameFiles = emptyList(), games = emptyList()),
                cached = false
            ),
            null
        )
        return processor
    }

    @Test
    fun testWifiUnavailableActionFromHomeShowsDialogAndStaysOnHome() {
        val processor = createSeededProcessor()
        val seeded = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(seeded)
        assertNull(seeded.gameType)

        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.MultiplayerWifiUnavailable),
            processor.peekStateStack()
        )

        val top = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(top)
        assertTrue(top.showNoWifiDialog)
        assertNull(top.gameType)
        assertNull(processor.currentGameType)
    }

    @Test
    fun testWifiUnavailableActionFromSkillCategoryPreservesSkillCategory() {
        val processor = createSeededProcessor()
        processor.onIntentCommand(
            FunHouseIntentCommand.UpdateGameType(GameType.SKILL),
            processor.peekStateStack()
        )
        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.MultiplayerWifiUnavailable),
            processor.peekStateStack()
        )

        val top = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(top)
        assertTrue(top.showNoWifiDialog)
        assertEquals(GameType.SKILL, processor.currentGameType)
    }

    @Test
    fun testDismissNoWifiDialogClearsFlagAndPreservesCategory() {
        val processor = createSeededProcessor()
        processor.onIntentCommand(
            FunHouseIntentCommand.UpdateGameType(GameType.SKILL),
            processor.peekStateStack()
        )
        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.MultiplayerWifiUnavailable),
            processor.peekStateStack()
        )
        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.DismissNoWifiDialog),
            processor.peekStateStack()
        )

        val top = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(top)
        assertFalse(top.showNoWifiDialog)
        assertEquals(GameType.SKILL, processor.currentGameType)
    }

    @Test
    fun testBackClickedWhileNoWifiDialogOpenDismissesDialogWithoutExiting() {
        val processor = createSeededProcessor()
        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.MultiplayerWifiUnavailable),
            processor.peekStateStack()
        )
        assertTrue((processor.peekStateStack() as FunHouseState.Loaded).showNoWifiDialog)

        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.BackClicked),
            processor.peekStateStack()
        )

        val top = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(top)
        assertFalse(top.showNoWifiDialog)
    }

    @Test
    fun testUpdateGameTypeDoesNotPushState() {
        val processor = createSeededProcessor()
        val initialTop = processor.peekStateStack()
        assertNotNull(initialTop)

        processor.onIntentCommand(
            FunHouseIntentCommand.UpdateGameType(GameType.MULTIPLAYER),
            processor.peekStateStack()
        )
        assertEquals(GameType.MULTIPLAYER, processor.currentGameType)
        assertSame(initialTop, processor.peekStateStack())

        processor.onIntentCommand(
            FunHouseIntentCommand.UpdateGameType(GameType.ARCADE),
            processor.peekStateStack()
        )
        assertEquals(GameType.ARCADE, processor.currentGameType)
        assertSame(initialTop, processor.peekStateStack())
    }

    @Test
    fun testDismissWithoutDialogIsNoOp() {
        val processor = createSeededProcessor()
        val initialTop = processor.peekStateStack() as? FunHouseState.Loaded
        assertNotNull(initialTop)
        assertFalse(initialTop.showNoWifiDialog)

        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.DismissNoWifiDialog),
            processor.peekStateStack()
        )

        assertSame(initialTop, processor.peekStateStack())
    }

    @Test
    fun testDesktopIsMultiplayerWifiAvailableAlwaysTrue() {
        assertTrue(isMultiplayerWifiAvailable())
    }

    @Test
    fun testNoWifiDialogStringsLocalizedInAllSixLanguagesWithNoRawPercent() {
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
                    val title = getString(Res.string.mp_no_wifi_title)
                    val message = getString(Res.string.mp_no_wifi_message)
                    val ok = getString(Res.string.mp_no_wifi_ok)

                    listOf(title, message, ok).forEach { text ->
                        assertTrue(text.isNotBlank(), "Blank no-Wi-Fi string for locale $locale")
                        assertFalse(text.contains("%"), "Unresolved placeholder in '$text' for locale $locale")
                    }
                }
            }
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}
