package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultAegisQuestGameSingle
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.utils.readAssetFile
import jni.GameSaveState
import jni.GengameKotlin
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AegisQuestGameTest {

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
        val testDir = File("build/testfiles/aegis_${System.nanoTime()}").apply { mkdirs() }
        try {
            currentSettings.autoSave = false
            currentSettings.autoRestore = false
            currentSettings.currentGame = defaultAegisQuestGameSingle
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

        fun start(nick: String = "aegisquestsingle") {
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
    fun testAegisDataFilesAreConsistentAndFullyReachable() {
        val places = DatabaseLoader.loadPlaces(loadText("aegisquestplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("aegisquestobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("aegisquestgoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("aegisquest.csv"))

        assertEquals(105, places.size, "place count")
        assertEquals(52, objects.size, "object count")
        assertEquals(10, goals.size, "goal count")
        assertEquals((1..105).toSet(), places.keys, "gapless places")
        assertEquals((1..52).toSet(), objects.keys, "gapless objects")

        val starts = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 16, 31, 46, 61, 76, 86, 96), starts)

        // All 105 rooms reachable from every start place
        starts.forEach { start ->
            val seen = mutableSetOf(start)
            val q = ArrayDeque<Int>()
            q.add(start)
            while (q.isNotEmpty()) {
                val u = q.removeFirst()
                places[u]!!.m.forEach { dest ->
                    val v = abs(dest)
                    if (v != 0 && seen.add(v)) q.add(v)
                }
            }
            assertEquals(105, seen.size, "all 105 rooms must be reachable from start $start")
        }

        // Prepositions on all 105 rooms, Room 72 clean
        places.values.forEach { p ->
            val low = p.name.lowercase()
            assertTrue(low.startsWith("in ") || low.startsWith("on ") || low.startsWith("at "), "place ${p.num} prep: ${p.name}")
            if (p.status == 1) {
                val light = objects[p.obj_dep]
                assertNotNull(light)
                assertTrue(light.turnable && light.moveable)
            }
            p.m.filter { it < 0 }.forEach { locked ->
                assertTrue(p.message.isNotBlank(), "locked exit on room ${p.num} needs message")
                assertTrue(
                    objects.values.any { it.openable && it.moveable && it.locationToDrop == -locked },
                    "key missing for room ${p.num} -> ${-locked}"
                )
            }
        }

        // Object 12 (decryption disk) is outside locked Room 102
        assertEquals(101, objects[12]!!.location, "disk must not be trapped inside Room 102")

        // All goals have non-blank errorText, noOwnerText, descr
        goals.forEach { g ->
            assertTrue(g.errorText.isNotBlank(), "goal ${g.num} errorText")
            assertTrue(g.noOwnerText.isNotBlank(), "goal ${g.num} noOwnerText")
            assertTrue(g.descr.isNotBlank(), "goal ${g.num} descr")
        }

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "no % specifier: $it") }
    }

    @Test
    fun testAboutAndRoom102UnlockWithDisk() = withTestSettings { testDir ->
        val objPos = MutableList(2048) { 0 }
        val objOwner = MutableList(2048) { -1 }
        val objStatus = MutableList(2048) { 0 }
        val objTaken = MutableList(2048) { 0 }
        objPos[12] = 101 // decryption disk outside Room 102
        objPos[33] = 0
        objOwner[33] = 1 // flashlight carried
        val save = GameSaveState(
            objPosition = objPos, objOwner = objOwner, objStatus = objStatus, objTaken = objTaken,
            placesStatus = mapOf(102 to 1), placesDisc = emptyMap(),
            placesM = mapOf(101 to listOf(100, 0, -102, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
            players = listOf(
                com.funhouse.feature.funhouseenginekotlin.models.PlayerInstance(
                    index = 1, use = 1, online = 1, myPosition = 101, numObjsCarried = 1, helped = 1, goal = 1, handle = "Tester"
                )
            )
        )
        val saveDir = File(AppData.gameFolder ?: testDir.absolutePath).apply { mkdirs() }
        File(saveDir, "aegisquest_single.sav.json").writeText(Json.encodeToString(save))

        val s = Session()
        try {
            s.start("aegisquestsingle")
            assertTrue(s.send("about").contains("Space Station Aegis"), "about text should name Space Station Aegis")
            assertTrue(s.send("restore").contains("Game restored successfully"))
            assertTrue(s.send("get disk").contains("Ok. You got it."))
            assertTrue(s.send("open door").contains("Done."))
            assertTrue(s.send("turn flashlight").contains("OK."))
            assertTrue(s.send("in").contains("Mainframe Hub"), "in enters unlocked Room 102")
            assertTrue(s.send("out").contains("Logic Processing"), "out returns to Room 101")
        } finally {
            s.stop()
        }
    }
}
