package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultWinnieGameSingle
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
 * Tests the Winnie's Hunny data files and plays every mission from start to end.
 */
class WinnieGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testWinnieDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("winnieplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("winnieobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("winniegoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("winnie.csv"))

        assertEquals(24, places.size, "place count")
        assertEquals(49, objects.size, "object count")
        assertEquals(10, goals.size, "goal count")
        assertEquals("Winnie's Hunny", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 11, 14, 21), startPlaces, "start places")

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
        // The "open" command needs these nicknames to exist (the parser only knows object nicknames).
        listOf("umbrella").forEach { assertTrue(it in nicknames, "nickname '$it' is missing") }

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

    /** Names, words and looks that belong to the Disney films and other adaptations, not to Milne's books. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "gopher", "lumpy", "kessie", "darby", "buster", "rumbly", "tumbly", "think, think", "think think",
            "heffalumps and woozles", "wonderful thing about tiggers", "t-i-double", "hoo-hoo", "red shirt",
            "red jumper", "blood and honey", "winnie the pooh"
        )
        val texts = mapOf(
            "winnie.csv" to loadText("winnie.csv"),
            "winnieplaces.csv" to loadText("winnieplaces.csv"),
            "winnieobjects.csv" to loadText("winnieobjects.csv"),
            "winniegoals.csv" to loadText("winniegoals.csv"),
            "winnie.json" to loadText("winnie.json"),
            // The last line of the help file names The Walt Disney Company on purpose (the disclaimer).
            "winnie.md" to loadText("winnie.md").lines().filterNot { it.contains("Walt Disney Company") }.joinToString("\n"),
        )
        texts.forEach { (file, text) ->
            val low = text.lowercase()
            forbidden.forEach { assertFalse(low.contains(it), "$file contains '$it'") }
            assertFalse(low.contains("disney"), "$file contains 'disney'")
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
            engine.start("winniesingle", isMultiplayer = false)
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

    /** From each start place to Pooh's House (the hub of all walkthroughs). No item is picked up. */
    private val routeToHouse = mapOf(
        "You are in Pooh's House" to emptyList(),
        "You are at Christopher Robin's House" to listOf("e", "e", "n"),
        "You are in Rabbit's House" to listOf("out", "n", "e", "n"),
        "You are on the Bank of the Stream" to listOf("w", "w", "n", "n", "n"),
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
            currentSettings.currentGame = defaultWinnieGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to Pooh's House and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToHouse.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are in Pooh's House"), "route to Pooh's House failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("winniegoals.csv")).first { it.num == goalNum }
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
    fun testMissionRescuePiglet() = assertMission(
        1, listOf("get bottle", "s", "w", "w", "get umbrella", "e", "e", "e", "open umbrella", "e", "start piglet")
    )

    @Test
    fun testMissionFindTheNorthPole() = assertMission(
        2, listOf("get hunny", "s", "s", "s", "e", "e", "get pole", "e", "start roo")
    )

    @Test
    fun testMissionEeyoresBirthday() = assertMission(
        3, listOf("get jar", "s", "s", "s", "get rag", "e", "start eeyore")
    )

    @Test
    fun testMissionGoToTheParty() = assertMission(
        4, listOf("s", "w", "n", "in", "get invitation", "out", "s", "w", "n", "start table")
    )

    @Test
    fun testMissionFoolTheBees() = assertMission(
        5, listOf("s", "w", "w", "get balloon", "e", "e", "se", "e", "get mud", "w", "start bees")
    )

    @Test
    fun testMissionEeyoresTail() = assertMission(
        6, listOf("s", "w", "n", "get tail", "s", "w", "start hammer")
    )

    @Test
    fun testMissionHeffalumpTrap() = assertMission(
        7, listOf("get hunny", "s", "s", "start pit")
    )

    @Test
    fun testMissionFindSmall() = assertMission(
        8, listOf("s", "w", "s", "e", "get beetle", "w", "in", "start rabbit")
    )

    @Test
    fun testMissionTiggersBreakfast() = assertMission(
        9, listOf("s", "w", "s", "e", "s", "get malt", "n", "w", "n", "e", "n", "start tigger")
    )

    @Test
    fun testMissionOwlsFallenHouse() = assertMission(
        10, listOf("s", "w", "s", "in", "get string", "out", "n", "n", "in", "start letterbox")
    )

    @Test
    fun testShutWayMissingItemsAndAbout() {
        val transcript = play(
            listOf(
                "start tigger",                  // Tigger's breakfast, without the malt
                "s", "e", "e",                   // the flood, without the umbrella
                "open umbrella",                 // nothing carried
                "w", "s", "start pit",           // the Heffalump trap, without honey
                "about"
            )
        )
        assertTrue(transcript.contains("Tiggers do not like any of them"), transcript)
        assertTrue(transcript.contains("The water is much too deep for a bear of your size"), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("a trap needs bait"), transcript)
        assertTrue(transcript.contains("Winnie's Hunny\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testLarchSpinneyGoesRound() {
        val transcript = play(listOf("s", "southwest", "n", "e", "s", "w", "northeast", "southeast", "go northwest"))
        parserErrors.forEach { assertFalse(transcript.contains(it), "'$it' in transcript:\n$transcript") }
        assertEquals(5, Regex("You are in the Larch Spinney").findAll(transcript).count(), transcript)
        // Each diagonal word must arrive at the correct place: check only the text that each command printed.
        assertTrue(
            transcript.substringAfterLast(">northeast").substringBefore(">southeast").contains("You are at Pooh's Thoughtful Spot"),
            "northeast:\n$transcript"
        )
        assertTrue(
            transcript.substringAfterLast(">southeast").substringBefore(">go northwest").contains("You are at the Foot of the Bee Tree"),
            "southeast:\n$transcript"
        )
        assertTrue(
            transcript.substringAfterLast(">go northwest").contains("You are at Pooh's Thoughtful Spot"),
            "go northwest:\n$transcript"
        )
        assertFalse(transcript.contains("in the in "), transcript)
        assertFalse(transcript.contains("You cannot go in that direction"), transcript)
    }

    @Test
    fun testReadTheBottleAndTheNote() {
        val transcript = play(listOf("get bottle", "read bottle", "s", "w", "w", "get note", "read note"))
        assertTrue(transcript.contains("HELP! PIGLET (ME)"), transcript)
        assertTrue(transcript.contains("BISY BACKSON"), transcript)
    }

    @Test
    fun testHoneycombGivesSavedPoints() {
        val transcript = play(listOf("s", "se", "get honeycomb", "nw", "n", "drop honeycomb", "score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testCondensedMilkGivesSavedPoints() {
        val transcript = play(listOf("s", "w", "s", "in", "get milk", "out", "n", "e", "n", "drop milk", "score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
