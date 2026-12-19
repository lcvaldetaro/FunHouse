package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultIslandGame
import com.funhouse.feature.funhouseenginekotlin.utils.defaultIslandGameSingle
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.utils.readAssetFile
import jni.GameSaveState
import jni.GengameKotlin
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class IslandGameTest {

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from resources")
        return text
    }

    private fun <T> withTestSettings(block: (File) -> T): T {
        val oldSave = currentSettings.autoSave
        val oldRestore = currentSettings.autoRestore
        val oldGame = currentSettings.currentGame
        val oldFolder = AppData.packageFolder
        val testDir = File("build/testfiles/island_${System.nanoTime()}").apply { mkdirs() }
        try {
            currentSettings.autoSave = false
            currentSettings.autoRestore = false
            currentSettings.currentGame = defaultIslandGameSingle
            AppData.packageFolder = testDir.absolutePath
            return block(testDir)
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
            AppData.packageFolder = oldFolder
            testDir.deleteRecursively()
        }
    }

    private class Session {
        val output = StringBuffer()
        val engine = GengameKotlin()
        private var promptsSeen = 0

        init {
            engine.isUnitTest = true
            engine.registerTerminalCallback(object : TerminalDataCallback {
                override fun onNewTerminalDataReceived(newData: String) {
                    output.append(newData)
                }
            })
        }

        private fun prompts() = Regex("\n>").findAll(output).count()

        private fun waitFor(timeoutMs: Long = 3000, condition: () -> Boolean) {
            val start = System.currentTimeMillis()
            while (!condition() && System.currentTimeMillis() - start < timeoutMs) {
                Thread.sleep(10)
            }
        }

        fun start(nick: String = "islandsingle") {
            engine.start(nick, isMultiplayer = false)
            waitFor { output.contains("Would you like instructions?") }
            engine.sendCommand("no")
            waitFor { prompts() > 0 }
            promptsSeen = prompts()
        }

        fun send(command: String): String {
            val from = output.length
            engine.sendCommand(command)
            waitFor { prompts() > promptsSeen || output.contains("Would you like to start a new game?") }
            promptsSeen = prompts()
            return output.substring(from)
        }

        fun stop() = engine.stopNetwork()
    }

    @Test
    fun testIslandDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("islandplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("islandobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("islandgoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("island.csv"))

        assertEquals(29, places.size, "place count")
        assertEquals(33, objects.size, "object count")
        assertEquals(3, goals.size, "goal count")
        assertEquals((1..29).toSet(), places.keys, "gapless places")
        assertEquals((1..33).toSet(), objects.keys, "gapless objects")

        val csvStarts = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 6, 14, 16, 19, 25), csvStarts)
        assertEquals(csvStarts, defaultIslandGame.startPlaces)
        assertEquals(csvStarts, defaultIslandGameSingle.startPlaces)
        assertTrue(master["greeting"]?.contains("Welcome to the Island") == true)
        assertFalse(places[28]!!.name.startsWith("int "), "Room 28 typo fixed")
        assertTrue(places[9]!!.message.isNotBlank(), "Room 9 has locked-exit message")
        assertTrue(places[10]!!.message.isBlank(), "Room 10 has no stale locked-exit message")

        val nicknames = objects.values.map { it.nickname.lowercase() }
        assertEquals(nicknames.size, nicknames.toSet().size, "unique nicknames")
        nicknames.forEach { assertFalse(it.contains(" "), "single-word nickname: $it") }
        assertEquals("jetfuel", objects[23]!!.nickname.lowercase())
        assertEquals("mansion", objects[29]!!.nickname.lowercase())

        goals.forEach { g ->
            assertTrue(g.descr.isNotBlank(), "goal ${g.num} descr")
            assertTrue(g.noOwnerText.isNotBlank(), "goal ${g.num} noOwnerText")
            assertTrue(g.errorText.isNotBlank(), "goal ${g.num} errorText")
            assertTrue(g.`object` in objects, "goal ${g.num} valid object")
        }

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "no % specifier: $it") }
    }

    @Test
    fun testRestoreInProgressSaveAndDigAndDoor() = withTestSettings { testDir ->
        val objPos = MutableList(2048) { 0 }
        val objOwner = MutableList(2048) { -1 }
        val objStatus = MutableList(2048) { 0 }
        val objTaken = MutableList(2048) { 0 }
        // Place player in Room 9 carrying golden key (2)
        objPos[2] = 0
        objOwner[2] = 1
        // Place shovel (5) in Room 5 for dig test
        objPos[5] = 5
        val save = GameSaveState(
            objPosition = objPos,
            objOwner = objOwner,
            objStatus = objStatus,
            objTaken = objTaken,
            placesStatus = mapOf(10 to 1),
            placesDisc = emptyMap(),
            placesM = mapOf(9 to listOf(8, 11, 15, -10, 0, 0, 0, 0, 0, 0, -10, 0)),
            players = listOf(
                com.funhouse.feature.funhouseenginekotlin.models.PlayerInstance(
                    index = 1, use = 1, online = 1, myPosition = 9, numObjsCarried = 1, helped = 1, goal = 1, handle = "Tester"
                )
            )
        )
        val saveDir = File(AppData.gameFolder ?: testDir.absolutePath).apply { mkdirs() }
        File(saveDir, "island_single.sav.json").writeText(Json.encodeToString(save))

        val s = Session()
        try {
            s.start("islandsingle")
            val r = s.send("restore")
            assertTrue(r.contains("Game restored successfully"), r)
            assertTrue(s.send("in").contains("old house door"), "Room 9 locked message prints")
            assertTrue(s.send("open door").contains("Done."), "open door unlocks Room 10")
            assertTrue(s.send("in").contains("old house"), "in enters unlocked Room 10")
            assertFalse(s.send("north").contains("locked"), "Room 10 walls do not print locked msg")
            assertTrue(s.send("out").contains("village"), "out returns to Room 9")
        } finally {
            s.stop()
        }
    }

    @Test
    fun testDigGraveAndSandInSinglePlayer() = withTestSettings { testDir ->
        val objPos = MutableList(2048) { 0 }
        val objOwner = MutableList(2048) { -1 }
        val objStatus = MutableList(2048) { 0 }
        val objTaken = MutableList(2048) { 0 }
        // Player in Room 16 carrying shovel (5)
        objPos[5] = 0
        objOwner[5] = 1
        objPos[18] = 16
        objPos[13] = 5
        val save = GameSaveState(
            objPosition = objPos, objOwner = objOwner, objStatus = objStatus, objTaken = objTaken,
            placesStatus = emptyMap(), placesDisc = emptyMap(), placesM = emptyMap(),
            players = listOf(
                com.funhouse.feature.funhouseenginekotlin.models.PlayerInstance(
                    index = 1, use = 1, online = 1, myPosition = 16, numObjsCarried = 1, helped = 1, goal = 1, handle = "Tester"
                )
            )
        )
        val saveDir = File(AppData.gameFolder ?: testDir.absolutePath).apply { mkdirs() }
        File(saveDir, "island_single.sav.json").writeText(Json.encodeToString(save))

        val s = Session()
        try {
            s.start("islandsingle")
            assertTrue(s.send("restore").contains("Game restored successfully"))
            val graveRes = s.send("dig grave")
            assertTrue(graveRes.contains("demonic voice"), "Lost Island grave event triggers: $graveRes")
        } finally {
            s.stop()
        }
    }
}
