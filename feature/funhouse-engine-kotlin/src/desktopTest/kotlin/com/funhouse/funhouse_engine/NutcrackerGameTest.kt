package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultNutcrackerGameSingle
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
 * Tests the Nutcracker and the Mouse King data files and plays every mission from start to end.
 */
class NutcrackerGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testNutcrackerDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("nutcrackerplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("nutcrackerobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("nutcrackergoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("nutcracker.csv"))

        assertEquals(43, places.size, "place count")
        assertEquals(68, objects.size, "object count")
        assertEquals(10, goals.size, "goal count")
        assertEquals("Nutcracker and the Mouse King", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 7, 11, 12), startPlaces, "start places")

        places.values.forEach { p ->
            assertTrue(p.name.isNotBlank(), "place ${p.num} has no name")
            assertTrue(p.descr.isNotBlank(), "place ${p.num} has no description")
            p.m.forEach { dest -> assertTrue(dest == 0 || kotlin.math.abs(dest) in places, "place ${p.num} exit to $dest") }
            if (p.status == 1) {
                val light = objects[p.obj_dep]
                assertNotNull(light, "dark place ${p.num} has no light object")
                assertTrue(light.turnable && light.moveable, "light for place ${p.num} must be get,turn")
                assertTrue(p.altdescr.isNotBlank(), "dark place ${p.num} needs an alternate description")
                // GengameKotlin.arrived() prints "You are in the <name>" unless the name starts with in/on/at.
                assertTrue(
                    p.name.startsWith("in ") || p.name.startsWith("on ") || p.name.startsWith("at "),
                    "dark place ${p.num} name must start with in/on/at"
                )
            }
            p.m.filter { it < 0 }.forEach { locked ->
                assertTrue(p.message.isNotBlank(), "place ${p.num} has a locked exit but no message")
                assertTrue(
                    objects.values.any { it.openable && it.moveable && it.locationToDrop == -locked },
                    "no object opens the locked exit from ${p.num} to ${-locked}"
                )
            }
        }
        assertEquals(6, places.values.count { it.status == 1 }, "six dark places")

        val reservedWords = setOf(
            "n", "s", "e", "w", "look", "get", "drop", "dig", "open", "close", "unlock", "read", "load", "save",
            "start", "turn", "take", "leave", "restore", "help", "inventory", "where", "enter", "quit", "north",
            "south", "east", "west", "in", "out", "up", "down", "sw", "se", "nw", "ne", "southwest", "southeast",
            "northwest", "northeast", "score", "ask", "list", "grab", "initialize", "kill", "fight", "arrest",
            "repair", "fix", "battle", "move", "go", "inside", "outside", "goal", "goals", "players", "places",
            "the", "an", "a", "on", "of", "off", "from", "to", "heavy", "golden", "iron", "plastic", "wooden",
            "small", "old", "yellow", "ancient", "name", "names", "game", "yes", "no", "am", "i", "exit",
            "vocabulary", "please"
        )
        val nicknames = objects.values.map { it.nickname.lowercase() }
        assertEquals(nicknames.size, nicknames.toSet().size, "object nicknames must be unique")
        nicknames.forEach { assertFalse(it in reservedWords, "nickname '$it' is a parser word") }
        // The help file tells the player to type these words (the parser only knows object nicknames).
        listOf("wardrobe", "key", "candle", "lantern").forEach { assertTrue(it in nicknames, "nickname '$it' is missing") }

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
        assertEquals(5, goals.count { it.finish == 1 }, "five missions end the game")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }
    }

    /** Names and words that belong to the ballet, the films and other modern versions, not to Hoffmann's book. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "sugar plum fairy", "sugar-plum fairy", "sugarplum fairy", "plum fairy", "land of sweets",
            "mother ginger", "waltz of the flowers", "snowflake", "coqueluche", "four realms", "drosselmeyer",
            "tchaikovsky", "balanchine", "disney", "barbie", "mattel", "masha", "nutcracker prince", "clara stahlbaum"
        )
        val texts = listOf(
            "nutcracker.csv", "nutcrackerplaces.csv", "nutcrackerobjects.csv", "nutcrackergoals.csv",
            "nutcracker.json", "nutcracker.md"
        ).associateWith { loadText(it) }
        texts.forEach { (file, text) ->
            val low = text.lowercase()
            forbidden.forEach { assertFalse(low.contains(it), "$file contains '$it'") }
        }
    }

    // ------------------------------------------------------------------ playing the game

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

        fun start() {
            engine.start("nutcrackersingle", isMultiplayer = false)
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

    /** From each start place to the Christmas Parlour (the hub of all walkthroughs). No item is picked up. */
    private val routeToParlour = mapOf(
        "You are in the Christmas Parlour" to emptyList(),
        "You are in Marie's Bedroom" to listOf("s", "down", "s"),
        "You are in Doctor Stahlbaum's Study" to listOf("e", "s"),
        "You are at the Front Door" to listOf("s", "s"),
    )

    /** From the Parlour into the tale, to the Palace Gate. */
    private val toTale = listOf("w", "in", "down")

    /** From the Parlour, with Godfather Drosselmeier's key, through the wardrobe to Candy Meadow. */
    private val toKingdom = listOf("n", "n", "e", "get key", "w", "s", "open wardrobe", "in", "up")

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
            currentSettings.currentGame = defaultNutcrackerGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Christmas Parlour and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToParlour.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are in the Christmas Parlour"), "route to the Parlour failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("nutcrackergoals.csv")).first { it.num == goalNum }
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
    fun testMissionMidnightBattle() = assertMission(
        1, listOf("n", "up", "e", "get sabre", "w", "n", "get shoe", "s", "down", "s", "e", "start nutcracker")
    )

    @Test
    fun testMissionHardNutAsTheTaleTellsIt() = assertMission(
        2, toTale + listOf("w", "w", "in", "get krakatuk", "out", "e", "e", "n", "start nephew")
    )

    @Test
    fun testMissionHardNutChangeTheTale() = assertMission(
        3, toTale + listOf(
            "n", "n", "up", "get lantern", "down", "s", "e", "down", "turn lantern", "get tomcat", "up", "w",
            "s", "w", "w", "in", "get krakatuk", "out", "e", "e", "n", "w", "start pirlipat"
        )
    )

    @Test
    fun testMissionFeastAtTheMarzipanCastle() = assertMission(
        4, toKingdom + listOf(
            "n", "n", "get fruit", "e", "e", "e", "e", "get bonbons", "e", "e", "n", "e", "start sisters"
        )
    )

    @Test
    fun testMissionChristmasMorning() = assertMission(
        5, listOf(
            "s", "get candle", "n", "e", "down", "turn candle", "e", "e", "down", "get crowns", "up", "w", "w", "up",
            "w", "n", "n", "start godfather"
        )
    )

    @Test
    fun testMissionMendTheNutcracker() = assertMission(
        6, listOf("n", "up", "w", "get ribbon", "e", "down", "s", "start fritz")
    )

    @Test
    fun testMissionWakeTheHussars() = assertMission(
        7, listOf("n", "up", "get drum", "e", "start hussars")
    )

    @Test
    fun testMissionOneQuietNight() = assertMission(
        8, listOf("s", "get candle", "get sugarplums", "get gingerbread", "n", "e", "down", "turn candle", "start mousedoor")
    )

    @Test
    fun testMissionSaveTheSausages() = assertMission(
        9, toTale + listOf("n", "n", "get mousetrap", "s", "e", "start queen")
    )

    @Test
    fun testMissionGingerbreadToothache() = assertMission(
        10, toKingdom + listOf("n", "n", "e", "e", "n", "get orgeat", "s", "e", "start townsfolk")
    )

    @Test
    fun testShutWayDarkPlaceMissingItemsAndAbout() {
        val transcript = play(
            listOf(
                "start fritz",                   // mend the jaw, without the ribbon
                "n", "in",                       // the wardrobe is locked
                "open wardrobe",                 // nothing carried
                "s", "e", "down",                // the Mouse Hole, with no light
                "up", "w",
                "about"
            )
        )
        assertTrue(transcript.contains("You need something soft to tie it up"), transcript)
        assertTrue(transcript.contains("The doors of the old wardrobe are locked"), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("Something squeaks near you"), transcript)
        assertTrue(transcript.contains("Nutcracker and the Mouse King\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testHardNutWithoutTheTomcatGivesAHint() {
        val transcript = play(toTale + listOf("w", "w", "in", "get krakatuk", "out", "e", "e", "n", "w", "start pirlipat"))
        assertTrue(transcript.contains("bring a good mouse-catcher too"), transcript)
        assertFalse(transcript.contains("CONGRATULATIONS"), transcript)
    }

    @Test
    fun testLongRoadGoesRound() {
        val transcript = play(toTale + listOf("w", "n", "s", "northwest", "go northeast", "w"))
        parserErrors.forEach { assertFalse(transcript.contains(it), "'$it' in transcript:\n$transcript") }
        assertEquals(5, Regex("You are on the Long Road of Fifteen Years").findAll(transcript).count(), transcript)
        assertTrue(
            transcript.substringAfterLast(">w").contains("You are at the Gate of Nuremberg"),
            "west from the road:\n$transcript"
        )
        assertFalse(transcript.contains("in the in "), transcript)
    }

    @Test
    fun testReadTheStorybookAndTheSignpost() {
        val transcript = play(
            listOf("n", "w", "get storybook", "read storybook", "e", "s") + toTale + listOf("w", "read signpost")
        )
        assertTrue(transcript.contains("Every true tale has a door in it."), transcript)
        assertTrue(transcript.contains("NUREMBERG: THIS WAY."), transcript)
    }

    @Test
    fun testMissTrutchenGivesSavedPoints() {
        val transcript = play(
            listOf(
                "s", "get candle", "n", "e", "down", "turn candle", "e", "n", "get trutchen", "s", "w",
                "up", "w", "n", "up", "n", "drop trutchen", "score"
            )
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testGoldenMortarGivesSavedPoints() {
        val transcript = play(
            toKingdom + listOf(
                "n", "n", "e", "e", "e", "e", "e", "e", "n", "get mortar", "s", "w", "w", "w", "w", "w", "w",
                "s", "s", "down", "out", "up", "n", "drop mortar", "score"
            )
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
