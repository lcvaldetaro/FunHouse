package com.gepetto.funhouse.intentprocessors

import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.models.Settings
import com.funhouse.shared.common.models.currentSettings
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class PlayerNameSettingsSyncTest {

    private fun withIsolatedSettingsDir(block: () -> Unit) {
        val savedPackageFolder = AppData.packageFolder
        val savedSettings = currentSettings
        val testDir = File("build/testfiles/settings_sync")
        if (testDir.exists()) {
            testDir.deleteRecursively()
        }
        testDir.mkdirs()
        try {
            AppData.packageFolder = "build/testfiles/settings_sync"
            currentSettings = Settings()
            block()
        } finally {
            AppData.packageFolder = savedPackageFolder
            currentSettings = savedSettings
            if (testDir.exists()) {
                testDir.deleteRecursively()
            }
        }
    }

    @Test
    fun testToggleVoiceKeepsInGameRename() = withIsolatedSettingsDir {
        val processor = FunHouseIntentProcessor(loadInitialGames = false)
        val initialVoice = currentSettings.usingVoice

        currentSettings.updatePlayerName("InGameRenamed")
        processor.onIntentCommand(
            FunHouseIntentCommand.FunHouseActionClickedCommand(FunHouseAction.ToggleVoice),
            processor.peekStateStack()
        )

        assertEquals("InGameRenamed", currentSettings.playerNickName)
        assertEquals("InGameRenamed", currentSettings.playerHandle)
        assertEquals(!initialVoice, currentSettings.usingVoice)

        val reloaded = Settings.restore()
        assertEquals("InGameRenamed", reloaded.playerNickName)
        assertEquals("InGameRenamed", reloaded.playerHandle)
        assertEquals(!initialVoice, reloaded.usingVoice)
    }

    @Test
    fun testProcessorSettingsReflectsExternalVoiceToggle() = withIsolatedSettingsDir {
        val processor = FunHouseIntentProcessor(loadInitialGames = false)
        val expected = !currentSettings.usingVoice
        currentSettings.usingVoice = expected

        assertSame(currentSettings, processor.settings)
        assertEquals(expected, processor.settings.usingVoice)
    }
}
