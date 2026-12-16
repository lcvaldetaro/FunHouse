package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultOzGameSingle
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
 * Tests The Wonderful Wizard of Oz data files and plays every mission from start to end.
 */
class OzGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testOzDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("ozplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("ozobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("ozgoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("oz.csv"))

        assertEquals(43, places.size, "place count")
        assertEquals(67, objects.size, "object count")
        assertEquals(10, goals.size, "goal count")
        assertEquals("The Wonderful Wizard of Oz", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 6, 7, 8), startPlaces, "start places")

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
        assertEquals(3, places.values.count { it.status == 1 }, "three dark places")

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
        listOf("gate", "spectacles", "path", "cap", "shoes", "lantern", "candle").forEach { assertTrue(it in nicknames, "nickname '$it' is missing") }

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
        assertEquals(3, places.values.sumOf { p -> p.m.count { it < 0 } }, "three shut ways")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }
    }

    /** Names and words that belong to the 1939 film, the musicals and other later versions, not to Baum's book. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "ruby slipper", "ruby shoe", "ruby red", "rainbow", "great and powerful", "yellow brick road",
            "no place like home", "munchkinland", "munchkin land", "flying monkey", "tin man", "elphaba", "galinda",
            "fiyero", "nessarose", "miss gulch", "professor marvel", "lollipop", "my pretty", "lions and tigers",
            "toto too", "kansas anymore", "if i only had", "different color", "dorothy gale", "green skin",
            "green-skinned", "green face", "has spoken", "garland", "metro-goldwyn", "mgm", "warner", "disney",
            "glinda, the good witch of the north", "glinda the good witch of the north", "defying gravity",
            "it was a dream", "it was only a dream", "just a dream"
        )
        val texts = listOf(
            "oz.csv", "ozplaces.csv", "ozobjects.csv", "ozgoals.csv",
            "oz.json", "oz.md"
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
            engine.start("ozsingle", isMultiplayer = false)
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

    /** From each start place to the Munchkin Field (the hub of all walkthroughs). No item is picked up. */
    private val routeToField = mapOf(
        "You are in the Farmhouse" to listOf("up", "down"),
        "You are in the Munchkin Field" to emptyList(),
        "You are in Boq's Blue House" to listOf("w"),
        "You are at the Crossroads" to listOf("e"),
    )

    /** From the Munchkin Field along the road to the Gate of the Emerald City. */
    private val toGate = listOf("w", "w", "w", "w", "w", "w", "in", "w", "w", "w")

    /** Through the gate into the Green Street. */
    private val intoCity = listOf("get spectacles", "open gate", "n")

    /** From the Green Street to the Golden Cap in the Witch's Tower Room, and back to the Green Street. */
    private val cap = listOf(
        "w", "w", "s", "get candle", "n", "w", "in", "up", "turn candle", "get cap", "down", "out", "e", "e", "e"
    )

    /** From the Green Street, past the Hammer-Heads (the Golden Cap is carried), to Glinda's Throne Room. */
    private val toGlinda = listOf("s", "s", "s", "s", "s", "s", "open path", "s", "s")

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
            currentSettings.currentGame = defaultOzGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Munchkin Field and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToField.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are in the Munchkin Field"), "route to the Munchkin Field failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("ozgoals.csv")).first { it.num == goalNum }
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
    fun testMissionGoHomeToAuntEm() = assertMission(
        1, listOf("get toto", "get shoes") + toGate + intoCity + cap + toGlinda + listOf("open shoes", "up", "start auntem")
    )

    @Test
    fun testMissionFlyHomeInTheBalloon() = assertMission(
        2, listOf("get toto") + toGate + intoCity + listOf("e", "get silk", "w", "w", "start balloon")
    )

    @Test
    fun testMissionBreakThePowerOfTheWitch() = assertMission(
        3, listOf("get shoes") + toGate + intoCity + listOf("w", "w", "w", "get bucket", "in", "start witch")
    )

    @Test
    fun testMissionFreeTheWingedMonkeys() = assertMission(
        4, toGate + intoCity + cap + toGlinda + listOf("start glinda")
    )

    @Test
    fun testMissionOilTheTinWoodman() = assertMission(
        5, listOf("w", "w", "n", "get oilcan", "s", "start woodman")
    )

    @Test
    fun testMissionCarryTheLionOutOfThePoppies() = assertMission(
        6, listOf("w", "w", "w", "w", "w", "w", "in", "w", "w", "s", "get truck", "n", "start lion")
    )

    @Test
    fun testMissionThreeWishes() = assertMission(
        7, listOf("e", "get bran", "w") + toGate + intoCity + listOf(
            "n", "e", "get heart", "w", "s", "e", "get lemonade", "w", "n", "n", "in", "start wizard"
        )
    )

    @Test
    fun testMissionUnmaskTheGreatAndTerrible() = assertMission(
        8, listOf("get toto") + toGate + intoCity + listOf("n", "n", "start head")
    )

    @Test
    fun testMissionStuffTheScarecrow() = assertMission(
        9, toGate + intoCity + listOf("w", "w", "get straw", "s", "w", "start scarecrow")
    )

    @Test
    fun testMissionMendTheChinaCow() = assertMission(
        10, toGate + intoCity + listOf(
            "n", "e", "get glue", "w", "s", "s", "s", "s", "s", "get leg", "e", "start milkmaid"
        )
    )

    @Test
    fun testShutWayDarkPlaceMissingItemsAndAbout() {
        val transcript = play(
            listOf("w", "w", "start woodman") +             // oil the Woodman, without the oil-can
                listOf("w", "w", "w", "w", "in", "w", "w", "w") + // to the Gate of the Emerald City
                listOf("n", "open gate") +                  // the gate is shut, and nothing is carried
                intoCity + listOf("w", "w", "w", "in", "down") + // the Witch's Dungeon, with no light
                listOf("about")
        )
        assertTrue(transcript.contains("Perhaps there is something in it for rusted joints."), transcript)
        assertTrue(transcript.contains("The great gate of the city is shut."), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("The Witch is afraid of the dark and never comes down here."), transcript)
        assertTrue(transcript.contains("The Wonderful Wizard of Oz\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testBalloonWithoutTotoGivesAHint() {
        val transcript = play(toGate + intoCity + listOf("e", "get silk", "w", "w", "start balloon"))
        assertTrue(transcript.contains("do not forget your little dog this time"), transcript)
        assertFalse(transcript.contains("CONGRATULATIONS"), transcript)
    }

    @Test
    fun testRaftGoesRound() {
        val transcript = play(listOf("w", "w", "w", "w", "w", "w", "in", "n", "s", "northwest", "go southwest", "w"))
        parserErrors.forEach { assertFalse(transcript.contains(it), "'$it' in transcript:\n$transcript") }
        assertEquals(5, Regex("You are on the Raft in the River").findAll(transcript).count(), transcript)
        assertTrue(
            transcript.substringAfterLast(">w").contains("You are on the Stork's Bank"),
            "west from the raft:\n$transcript"
        )
        assertFalse(transcript.contains("on the on "), transcript)
    }

    @Test
    fun testReadTheSignpostAndTheGoldenCap() {
        val transcript = play(listOf("w", "read signpost", "e") + toGate + intoCity + cap.take(10) + listOf("read cap"))
        assertTrue(transcript.contains("EMERALD CITY: WEST, ON THE ROAD OF YELLOW BRICK."), transcript)
        assertTrue(transcript.contains("Ep-pe, pep-pe, kak-ke!"), transcript)
    }

    @Test
    fun testEmeraldGivesSavedPoints() {
        val transcript = play(
            listOf("get shoes") + toGate + intoCity + listOf("get emerald") + cap + toGlinda +
                listOf("open shoes", "up", "in", "drop emerald", "score")
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testBraceletGivesSavedPoints() {
        val transcript = play(
            listOf("get shoes") + toGate + intoCity + listOf(
                "w", "w", "s", "get candle", "get bracelet", "n", "w", "in", "up", "turn candle", "get cap", "down",
                "out", "e", "e", "e"
            ) + toGlinda + listOf("open shoes", "up", "in", "drop bracelet", "score")
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
