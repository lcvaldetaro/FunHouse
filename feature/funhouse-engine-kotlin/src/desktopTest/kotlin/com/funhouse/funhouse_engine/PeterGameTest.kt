package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultPeterGameSingle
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
 * Tests the Peter data files and plays every mission from start to end.
 */
class PeterGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testPeterDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("peterplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("peterobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("petergoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("peter.csv"))

        assertEquals(39, places.size, "place count")
        assertEquals(64, objects.size, "object count")
        assertEquals(9, goals.size, "goal count")
        assertEquals("Peter and the Lost Boys", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 10, 20, 28), startPlaces, "start places")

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
        // The "open" command needs these nicknames to exist (the parser only knows object nicknames).
        listOf("window", "ladder", "caves").forEach { assertTrue(it in nicknames, "nickname '$it' is missing") }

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

    /** Names and words that belong to the Disney film or other adaptations, or to the book's racist terms. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "tinker", "pixie", "tick-tock the", "tick tock croc", "skull rock", "hangman", "never land", "cubby",
            "redskin", "piccaninny", "squaw", "indian", "braves", "second star", "bangarang", "rufio",
            "starcatcher", "following the leader"
        )
        val texts = mapOf(
            "peter.csv" to loadText("peter.csv"),
            "peterplaces.csv" to loadText("peterplaces.csv"),
            "peterobjects.csv" to loadText("peterobjects.csv"),
            "petergoals.csv" to loadText("petergoals.csv"),
            "peter.json" to loadText("peter.json"),
            // The last line of the help file names The Walt Disney Company on purpose (the disclaimer).
            "peter.md" to loadText("peter.md").lines().filterNot { it.contains("Walt Disney Company") }.joinToString("\n"),
        )
        texts.forEach { (file, text) ->
            val low = text.lowercase()
            forbidden.forEach { assertFalse(low.contains(it), "$file contains '$it'") }
            if (file != "peter.md") assertFalse(low.contains("disney"), "$file contains 'disney'")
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
            engine.start("petersingle", isMultiplayer = false)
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

    /** From each start place to the Night Nursery (the hub of all walkthroughs). No item is picked up. */
    private val routeToNursery = mapOf(
        "You are in the Night Nursery" to emptyList(),
        "You are on the Broad Walk in Kensington Gardens" to listOf("e", "in", "up", "n"),
        "You are in the Home Under the Ground" to listOf("up", "up", "s", "up", "up", "w", "down", "down"),
        "You are on the Shore of the Mermaids' Lagoon" to listOf("w", "n", "up", "up", "w", "down", "down"),
    )

    /** From the Night Nursery to the Coral Shore of the Neverland: get the fairy dust, open the window, fly. */
    private val fly = listOf(
        "s", "down", "out", "w", "s", "e", "get dust", "w", "n", "e", "in", "up", "n", "open window",
        "up", "up", "e", "down"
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
            currentSettings.currentGame = defaultPeterGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Night Nursery and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToNursery.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are in the Night Nursery"), "route to the Night Nursery failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("petergoals.csv")).first { it.num == goalNum }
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
    fun testMissionDefeatCaptainHook() = assertMission(
        1, listOf("s", "w", "get clock", "e", "n") + fly + listOf(
            "n", "w", "s", "get lantern", "open ladder", "up", "w", "turn lantern", "get keys", "e", "start plank"
        )
    )

    @Test
    fun testMissionSaveTigerLily() = assertMission(
        2, fly + listOf(
            "n", "w", "s", "get lantern", "n", "e", "n", "down", "down", "get pipes", "up", "up", "s", "up",
            "get kite", "down", "s", "e", "open caves", "down", "turn lantern", "get knife", "up", "e",
            "start tigerlily"
        )
    )

    @Test
    fun testMissionBringTheChildrenHome() = assertMission(
        3, fly + listOf(
            "n", "n", "down", "down", "get paper", "up", "up", "s", "up", "up", "w", "down", "down", "start window"
        )
    )

    @Test
    fun testMissionGiveTheLostBoysAMother() = assertMission(
        4, fly + listOf("get hat", "n", "n", "down", "down", "get shoe", "up", "up", "w", "start house")
    )

    @Test
    fun testMissionSewOnPetersShadow() = assertMission(
        5, listOf("get shadow", "s", "down", "w", "get needle", "e", "up", "e", "start peter")
    )

    @Test
    fun testMissionSaveTheNeverbirdsEggs() = assertMission(
        6, fly + listOf("n", "w", "s", "get tarpaulin", "n", "e", "s", "e", "e", "n", "start nest")
    )

    @Test
    fun testMissionKeepTinksLightOn() = assertMission(
        7, listOf("get nightlight") + fly + listOf("n", "n", "down", "turn nightlight", "down", "n", "start tink")
    )

    @Test
    fun testMissionPutOutHooksFuse() = assertMission(
        8, listOf("s", "w", "get clock", "e", "n") + fly + listOf(
            "n", "w", "s", "get lantern", "open ladder", "up", "e", "get bucket", "w", "down", "turn lantern",
            "e", "start fuse"
        )
    )

    @Test
    fun testMissionMakeItUpToNana() = assertMission(
        9, listOf("s", "w", "get medicine", "e", "down", "e", "get bone", "s", "start kennel")
    )

    @Test
    fun testShutWaysMissingItemsAndAbout() {
        val transcript = play(
            listOf(
                "up",                                   // the window, without fairy dust
                "open window",                          // nothing carried
                "start window",                         // the return home, without its items
                "s", "down", "e", "s", "start kennel",  // Nana, without the bone and the medicine
                "about"
            )
        )
        assertTrue(transcript.contains("Nobody can fly without a little fairy dust."), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("you need fairy dust for everybody"), transcript)
        assertTrue(transcript.contains("You need the nasty medicine"), transcript)
        assertTrue(transcript.contains("Peter and the Lost Boys\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testDarkTreeAndShutCavesAndLadder() {
        val transcript = play(
            fly + listOf(
                "n", "n", "down",                    // the dark hollow tree, without a light
                "down", "up", "up", "s", "s", "e",
                "down",                              // the coral caves, without Peter's pipes
                "w", "n", "w", "s",
                "up"                                 // the Jolly Roger, without the clock
            )
        )
        assertTrue(transcript.contains("You are in a Hollow Tree"), transcript)
        assertTrue(transcript.contains("It is very dark and very narrow."), transcript)
        assertTrue(transcript.contains("the mermaids splash you with their tails"), transcript)
        assertTrue(transcript.contains("The pirates pulled up the rope ladder"), transcript)
        assertFalse(transcript.contains("in the in "), transcript)
    }

    @Test
    fun testReadTheExaminationPaper() {
        val transcript = play(fly + listOf("n", "n", "down", "down", "get paper", "read paper"))
        assertTrue(transcript.contains("What was the colour of Mother's eyes?"), transcript)
    }

    @Test
    fun testAcornButtonGivesSavedPoints() {
        val transcript = play(
            fly + listOf(
                "n", "n", "w", "get button", "e", "s", "up", "up", "w", "down", "down", "drop button", "score"
            )
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testPieceOfEightGivesSavedPoints() {
        val transcript = play(
            listOf("s", "w", "get clock", "e", "n") + fly + listOf(
                "n", "w", "s", "open ladder", "up", "up", "get coin", "down", "out", "n", "e", "up", "up", "w",
                "down", "down", "s", "w", "drop coin", "score"
            )
        )
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
