package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultRobinHoodGameSingle
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.utils.readAssetFile
import jni.GengameKotlin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Tests the Robin Hood data files and plays every mission from start to end.
 */
class RobinHoodGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testRobinHoodDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("robinhoodplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("robinhoodobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("robinhoodgoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("robinhood.csv"))

        assertEquals(40, places.size, "place count")
        assertEquals(73, objects.size, "object count")
        assertEquals(9, goals.size, "goal count")
        assertEquals("Robin Hood: Outlaws of Sherwood", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        startPlaces.forEach { assertTrue(it in places, "start place $it does not exist") }

        places.values.forEach { p ->
            assertTrue(p.name.isNotBlank(), "place ${p.num} has no name")
            assertTrue(p.descr.isNotBlank(), "place ${p.num} has no description")
            p.m.forEach { dest -> assertTrue(dest == 0 || kotlin.math.abs(dest) in places, "place ${p.num} exit to $dest") }
            if (p.status == 1) {
                val light = objects[p.obj_dep]
                assertNotNull(light, "dark place ${p.num} has no light object")
                assertTrue(light.turnable && light.moveable, "light for place ${p.num} must be get,turn")
                assertTrue(p.altdescr.isNotBlank(), "dark place ${p.num} needs an alternate description")
            }
            p.m.filter { it < 0 }.forEach { locked ->
                assertTrue(p.message.isNotBlank(), "place ${p.num} has a locked exit but no message")
                assertTrue(
                    objects.values.any { it.openable && it.moveable && it.locationToDrop == -locked },
                    "no object opens the locked exit from ${p.num} to ${-locked}"
                )
            }
        }

        val reservedWords = setOf(
            "n", "s", "e", "w", "look", "get", "drop", "dig", "open", "close", "unlock", "read", "load", "save",
            "start", "turn", "take", "leave", "restore", "help", "inventory", "where", "enter", "quit", "north",
            "south", "east", "west", "in", "out", "up", "down", "sw", "se", "nw", "ne", "score", "ask", "list",
            "grab", "initialize", "kill", "fight", "arrest", "repair", "fix", "battle", "move", "go", "inside",
            "outside", "goal", "goals", "players", "places", "the", "an", "a", "on", "of", "off", "from", "to",
            "heavy", "golden", "iron", "plastic", "wooden", "small", "old", "yellow", "ancient", "name", "names",
            "game", "yes", "no", "am", "i", "exit", "vocabulary", "please"
        )
        val nicknames = objects.values.map { it.nickname.lowercase() }
        assertEquals(nicknames.size, nicknames.toSet().size, "object nicknames must be unique")
        nicknames.forEach { assertFalse(it in reservedWords, "nickname '$it' is a parser word") }

        objects.values.forEach { o ->
            assertTrue(o.description.isNotBlank(), "object ${o.num} has no description")
            assertTrue(o.location in places, "object ${o.num} is in unknown place ${o.location}")
            if (o.readable) assertTrue(o.text.isNotBlank(), "readable object ${o.num} has no text")
        }

        // Every goal uses START, so the engine matches it by room: one goal per room.
        assertEquals(goals.size, goals.map { it.location }.toSet().size, "one goal per room")
        goals.forEach { g ->
            assertTrue(g.verb.contains(1) && g.verb.none { it == 3 || it == 4 }, "goal ${g.num} must use start only")
            val target = objects[g.`object`]
            assertNotNull(target, "goal ${g.num} object")
            assertTrue(target.startable && target.location == g.location, "goal ${g.num} object must be startable in room ${g.location}")
            g.depend.filter { it != 0 }.forEach { dep ->
                assertTrue(objects[dep]?.moveable == true, "goal ${g.num} depends on object $dep that cannot be carried")
            }
            assertTrue(g.descr.isNotBlank() && g.noOwnerText.isNotBlank() && g.errorText.isNotBlank(), "goal ${g.num} texts")
        }
        assertEquals(4, goals.count { it.finish == 1 }, "four missions end the game")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }
    }

    // ------------------------------------------------------------------ playing the game

    private class Session {
        val output = StringBuffer()
        val engine = GengameKotlin()
        private var promptsSeen = 0

        init {
            engine.isUnitTest = true
            engine.registerTerminalCallback(object : TerminalDataCallback {
                override fun onNewTerminalDataReceived(data: String) {
                    output.append(data)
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

        fun start() {
            engine.start("robinhoodsingle", isMultiplayer = false)
            waitFor { output.contains("Would you like instructions?") }
            assertTrue(output.contains("Would you like instructions?"), "game did not start:\n$output")
            engine.sendCommand("no")
            waitFor { prompts() > 0 }
            promptsSeen = prompts()
        }

        /** Sends one command and returns only the text that the command printed. */
        fun send(command: String): String {
            val from = output.length
            engine.sendCommand(command)
            waitFor { prompts() > promptsSeen || output.contains("Would you like to start a new game?") }
            promptsSeen = prompts()
            return output.substring(from)
        }

        fun stop() = engine.stopNetwork()
    }

    private val routeToTree = mapOf(
        "You are at the Trysting Tree" to emptyList(),
        "You are on Locksley Green" to listOf("e", "n"),
        "You are in the Market Square" to listOf("n", "n", "n", "n", "n"),
        "You are in Barnsdale Wood" to listOf("s", "s"),
    )

    private val parserErrors = listOf(
        "I don't understand the word",
        "Please be more specific",
        "What next ??",
        "Oh really ?",
        "You can't see that here",
        "Where can you see that?",
        "You cannot go in that direction",
        "You are not ready",
        "You are carrying too much",
        "I can't quite do this",
        "Command not implemented yet",
    )

    private fun <T> withTestSettings(block: () -> T): T {
        val oldSave = currentSettings.autoSave
        val oldRestore = currentSettings.autoRestore
        val oldGame = currentSettings.currentGame
        try {
            currentSettings.autoSave = false
            currentSettings.autoRestore = false
            currentSettings.currentGame = defaultRobinHoodGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Trysting Tree and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToTree.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are at the Trysting Tree"), "route to the Trysting Tree failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("robinhoodgoals.csv")).first { it.num == goalNum }
        val transcript = play(commands)
        parserErrors.forEach { assertFalse(transcript.contains(it), "mission $goalNum: '$it' in transcript:\n$transcript") }
        val gets = commands.count { it.startsWith("get ") }
        assertEquals(gets, Regex("Ok\\. You got it\\.").findAll(transcript).count(), "mission $goalNum gets:\n$transcript")
        assertTrue(
            transcript.contains(goal.descr) || transcript.contains(goal.noOwnerText),
            "mission $goalNum was not completed:\n$transcript"
        )
    }

    @Test
    fun testMissionWinTheKingsPardon() = assertMission(
        1, listOf(
            "e", "e", "e", "n", "e", "get venison", "w", "s", "w", "w", "w", "s", "s", "s", "get ale", "n", "n", "n",
            "start feast"
        )
    )

    @Test
    fun testMissionSaveWillStutely() = assertMission(
        2, listOf(
            "up", "get horn", "down", "s", "s", "s", "s", "s", "s", "e", "get keys", "get torch", "w", "open door", "down",
            "turn torch", "get knife", "up", "n", "n", "e", "start gallows"
        )
    )

    @Test
    fun testMissionWinTheGoldenArrow() = assertMission(
        3, listOf(
            "n", "n", "n", "get patch", "s", "s", "s", "e", "n", "get longbow", "s", "w", "s", "s", "s", "s", "s", "e",
            "start target"
        )
    )

    @Test
    fun testMissionPaySirRichardsDebt() = assertMission(
        4, listOf(
            "w", "get lantern", "e", "down", "turn lantern", "get purse", "up", "n", "n", "n", "w", "in", "get deed",
            "out", "e", "e", "get badge", "w", "n", "open door", "in", "start ledger"
        )
    )

    @Test
    fun testMissionMeetLittleJohn() = assertMission(5, listOf("e", "get staff", "e", "start bridge"))

    @Test
    fun testMissionBringFriarTuckIntoTheBand() = assertMission(
        6, listOf(
            "n", "n", "n", "w", "in", "e", "get sword", "w", "out", "e", "s", "s", "s", "s", "w", "nw", "get buckler",
            "se", "e", "n", "e", "e", "e", "n", "start ford"
        )
    )

    @Test
    fun testMissionStopTheUnjustWedding() = assertMission(
        7, listOf("n", "e", "get ring", "w", "s", "s", "get harp", "w", "s", "start altar")
    )

    @Test
    fun testMissionSellMeatAsAButcher() = assertMission(
        8, listOf("s", "s", "s", "s", "s", "w", "get apron", "get meat", "e", "start stall")
    )

    @Test
    fun testMissionFoolTheSheriffsWife() = assertMission(
        9, listOf(
            "s", "w", "w", "get pots", "get smock", "e", "e", "s", "s", "s", "s", "w", "get invitation", "e", "s",
            "open door", "in", "start dinner"
        )
    )

    @Test
    fun testLockedDoorsDarkPlaceAndMissingItems() {
        val transcript = play(
            listOf(
                "down", "up",                         // the outlaws' cave, without a light
                "s", "s", "s", "s", "s", "s", "in", "down", // the Sheriff's hall and the gaol, without an invitation or keys
                "n", "start stall",                    // the market stall, without an apron or meat
                "about"
            )
        )
        assertTrue(transcript.contains("You are in the Outlaws' Cave"), transcript)
        assertTrue(transcript.contains("You smell smoke and old leather."), transcript)
        assertTrue(transcript.contains("Only invited guests go into the Sheriff's hall"), transcript)
        assertTrue(transcript.contains("You need a butcher's apron and meat to sell."), transcript)
        assertFalse(transcript.contains("in the in the"), transcript)
        assertFalse(transcript.contains("at the at the"), transcript)
        assertTrue(transcript.contains("Robin Hood: Outlaws of Sherwood\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testThePilgrimsBadgeOpensTheAbbeyAndTheCryptIsDark() {
        val transcript = play(
            listOf("n", "n", "n", "n", "in", "s", "e", "get badge", "w", "n", "open door", "in", "down")
        )
        assertTrue(transcript.contains("Only pilgrims may enter St Mary's Abbey!"), transcript)
        assertTrue(transcript.contains("You are in St Mary's Abbey"), transcript)
        assertTrue(transcript.contains("You are in the Abbey Crypt"), transcript)
        assertTrue(transcript.contains("The air is cold and smells of old stone."), transcript)
    }

    @Test
    fun testTaxSilverForThePoorWidowGivesSavedPoints() {
        val transcript = play(
            listOf("s", "s", "s", "s", "get silver", "n", "n", "n", "n", "n", "e", "drop silver", "score")
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testTheSheriffsSilverPlateForTheMillGivesSavedPoints() {
        val transcript = play(
            listOf(
                "s", "s", "s", "s", "s", "w", "get invitation", "e", "s", "open door", "in", "get plate", "out", "n",
                "n", "n", "n", "n", "w", "n", "drop plate", "score"
            )
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
