package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultPinocchioGameSingle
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
 * Tests the Pinocchio data files and plays every mission from start to end.
 */
class PinocchioGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testPinocchioDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("pinocchioplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("pinocchioobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("pinocchiogoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("pinocchio.csv"))

        assertEquals(44, places.size, "place count")
        assertEquals(67, objects.size, "object count")
        assertEquals(9, goals.size, "goal count")
        assertEquals("Pinocchio", master["title"])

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
            engine.start("pinocchiosingle", isMultiplayer = false)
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

    private val routeToSquare = mapOf(
        "You are on the Village Square" to emptyList(),
        "You are in Gepetto's Little Room" to listOf("e", "n"),
        "You are on the Country Road" to listOf("w", "w"),
        "You are on the Seashore" to listOf("nw", "w", "w"),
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
            currentSettings.currentGame = defaultPinocchioGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Village Square and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToSquare.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are on the Village Square"), "route to the Village Square failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("pinocchiogoals.csv")).first { it.num == goalNum }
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
    fun testMissionBecomeARealBoy() = assertMission(
        1, listOf(
            "e", "e", "se", "n", "get mug", "s", "e", "down", "e", "n", "get pennies", "s", "w", "up", "w", "s",
            "start wheel"
        )
    )

    @Test
    fun testMissionRescueGepetto() = assertMission(
        2, listOf(
            "e", "e", "se", "e", "down", "in", "s", "s", "get candle", "e", "turn candle", "get biscuits", "w", "n",
            "n", "start tunny"
        )
    )

    @Test
    fun testMissionOutwitTheFoxAndTheCat() = assertMission(
        3, listOf("e", "e", "e", "get salt", "w", "n", "get pebbles", "n", "n", "start hole")
    )

    @Test
    fun testMissionLeadTheDonkeyBoys() = assertMission(
        4, listOf("w", "get book", "e", "e", "n", "n", "w", "get oats", "e", "n", "start cart")
    )

    @Test
    fun testMissionSaveHarlequin() = assertMission(
        5, listOf("s", "e", "get firewood", "w", "n", "get ticket", "n", "open door", "n", "up", "e", "start fire")
    )

    @Test
    fun testMissionGoToSchool() = assertMission(
        6, listOf("w", "get book", "e", "s", "w", "get suit", "e", "open door", "s", "start bell")
    )

    @Test
    fun testMissionGuardTheHenhouse() = assertMission(
        7, listOf(
            "e", "e", "e", "get lantern", "w", "n", "n", "w", "get stone", "s", "get collar", "e", "turn lantern",
            "start hatch"
        )
    )

    @Test
    fun testMissionCarryTheWaterJug() = assertMission(
        8, listOf("e", "e", "se", "e", "down", "e", "get jug", "n", "n", "start fountain")
    )

    @Test
    fun testMissionCookAnEgg() = assertMission(
        9, listOf(
            "s", "get egg", "n", "e", "e", "se", "e", "down", "e", "e", "get pan", "w", "w", "up", "w", "nw", "w",
            "w", "s", "w", "start brazier"
        )
    )

    @Test
    fun testLockedDoorsDarkPlaceAndMissingItems() {
        val transcript = play(
            listOf(
                "n", "n",              // the theatre door, without a ticket
                "s", "s", "s",         // the school door, without a spelling book
                "w", "start brazier", "e", // the brazier, without an egg or a pan
                "n", "e", "e", "s",    // the dark forest, without a light
                "about"
            )
        )
        assertTrue(transcript.contains("The theatre door, to the north, is shut."), transcript)
        assertTrue(transcript.contains("No spelling book, no school!"), transcript)
        assertTrue(transcript.contains("You need an egg and a frying pan."), transcript)
        assertTrue(transcript.contains("You are in the Dark Forest"), transcript)
        assertTrue(transcript.contains("It is as dark as the inside of an inkpot."), transcript)
        assertFalse(transcript.contains("in the in the"), transcript)
        assertTrue(transcript.contains("Pinocchio\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testTheSnailOpensTheFairysHouseForLettuce() {
        val transcript = play(
            listOf(
                "e", "e", "n", "n", "w", "get lettuce", "e", "s", "s", "s", "s", "s",
                "in", "open door", "in", "look fairy"
            )
        )
        assertTrue(transcript.contains("Snails are never in a hurry."), transcript)
        assertTrue(transcript.contains("You are in the Fairy's House"), transcript)
        assertTrue(transcript.contains("hair as blue as turquoise"), transcript)
    }

    @Test
    fun testGepettosCoatGivesSavedPoints() {
        val transcript = play(
            listOf("w", "get coat", "e", "e", "e", "se", "e", "down", "in", "s", "s", "drop coat", "score")
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
