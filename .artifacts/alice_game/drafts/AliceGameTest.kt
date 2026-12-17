package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultAliceGameSingle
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
 * Tests the Alice's Adventures in Wonderland data files and plays every mission from start to end.
 */
class AliceGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testAliceDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("aliceplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("aliceobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("alicegoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("alice.csv"))

        assertEquals(44, places.size, "place count")
        assertEquals(80, objects.size, "object count")
        assertEquals(15, goals.size, "goal count")
        assertEquals("Alice's Adventures in Wonderland", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 5, 13, 30), startPlaces, "start places")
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
        assertEquals(2, places.values.count { it.status == 1 }, "two dark places")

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
        listOf("key", "door", "kitty", "mirror", "crown", "archway", "candle", "rabbit")
            .forEach { assertTrue(it in nicknames, "nickname '$it' is missing") }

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
        assertEquals(2, goals.count { it.finish == 1 }, "two missions end the game, one for each book")
        assertEquals(3, places.values.sumOf { p -> p.m.count { it < 0 } }, "three shut ways")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }
    }

    /** Names and words that belong to films, video games, TV series and other later versions, not to Carroll's books,
     *  and words that the softer changes leave out. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "underland", "tarrant", "hightopp", "mirana", "iracebeth", "stayne", "mallymkun", "thackery",
            "chessur", "absolem", "bayard", "muchness", "futterwacken", "oraculum", "very merry", "unbirthday",
            "i'm late", "very important date", "painting the roses red", "golden afternoon", "mad hatter",
            "doorknob", "tulgey", "madness returns", "rutledge", "vorpal blade", "borderland", "kingdom hearts",
            "pandora", "jefferson airplane", "go ask alice", "once upon a time", "syfy", "disney", "burton",
            "mcgee", "warner", "blue dress", "hookah", "kill", "beat him"
        )
        val texts = listOf(
            "alice.csv", "aliceplaces.csv", "aliceobjects.csv", "alicegoals.csv",
            "alice.json", "alice.md"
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
            engine.start("alicesingle", isMultiplayer = false)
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

    /** From each start place to the Riverbank (the hub of all walkthroughs). No item is picked up. */
    private val routeToRiverbank = mapOf(
        "You are on the Riverbank" to emptyList(),
        "You are in the Drawing Room" to listOf("w", "s", "w"),
        "You are at the Caterpillar's Mushroom" to listOf("s", "s", "e", "n", "e", "up", "up", "s"),
        "You are in the Garden of Live Flowers" to listOf("in", "up", "out", "w", "s", "w"),
    )

    /** From the riverbank down the rabbit hole to the Long Hall of Doors (in the dark: only walking). */
    private val toHall = listOf("n", "down", "down")

    /** From the hall, through the little door, into the Lovely Garden. */
    private val toGarden = toHall + listOf("get key", "open door", "e")

    /** From the riverbank to the Duchess's Door. */
    private val toDuchess = toHall + listOf("w", "s", "w", "n", "n", "n", "e")

    /** From the riverbank, with Kitty, through the looking-glass. */
    private val toGlass = listOf("e", "n", "w", "get kitty", "e", "e", "open mirror", "in")

    /** The same, with the candle too. */
    private val toGlassCandle = listOf("e", "n", "w", "get candle", "get kitty", "e", "e", "open mirror", "in")

    /** From the Looking-Glass Room to the Railway Carriage. */
    private val toTrain = listOf("down", "out", "n", "e")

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
            currentSettings.currentGame = defaultAliceGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Riverbank and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToRiverbank.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are on the Riverbank"), "route to the Riverbank failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("alicegoals.csv")).first { it.num == goalNum }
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
    fun testMissionBringTheStolenTartsBackToTheCourt() = assertMission(
        1, toGarden + listOf("get tarts", "n", "e", "start king")
    )

    @Test
    fun testMissionBecomeQueenAliceAtTheFeast() = assertMission(
        2, toGlass + toTrain + listOf("e", "e", "e", "e", "e", "e", "e", "e", "e", "get crown", "open archway", "in", "start queens")
    )

    @Test
    fun testMissionWindUpKittysBallOfWool() = assertMission(
        3, listOf("e", "get wool", "n", "e", "start armchair")
    )

    @Test
    fun testMissionFindTheWhiteRabbitsGlovesAndFan() = assertMission(
        4, toHall + listOf("w", "s", "w", "get gloves", "get fan", "e", "n", "e", "start rabbit")
    )

    @Test
    fun testMissionGivePrizesInTheCaucusRace() = assertMission(
        5, listOf("e", "n", "get comfits", "s", "w") + toHall + listOf("w", "s", "start dodo")
    )

    @Test
    fun testMissionCarryTheDuchesssBabyIntoTheWood() = assertMission(
        6, toDuchess + listOf("in", "get baby", "out", "e", "start clearing")
    )

    @Test
    fun testMissionMendTheHattersWatch() = assertMission(
        7, toDuchess + listOf("in", "get butter", "out", "e", "n", "get watch", "s", "e", "start hatter")
    )

    @Test
    fun testMissionPaintTheWhiteRosesRed() = assertMission(
        8, toGarden + listOf("get paint", "n", "n", "get paintbrush", "s", "s", "e", "start gardeners")
    )

    @Test
    fun testMissionPlayCroquetWithTheQueen() = assertMission(
        9, toGarden + listOf("n", "n", "get hedgehog", "n", "get flamingo", "s", "s", "start queen")
    )

    @Test
    fun testMissionShowATicketToTheGuard() = assertMission(
        10, toGlass + listOf("down", "get ticket", "out", "n", "e", "start guard")
    )

    @Test
    fun testMissionBringTweedledumHisRattle() = assertMission(
        11, toGlass + toTrain + listOf("e", "get rattle", "e", "start tweedles")
    )

    @Test
    fun testMissionHelpTheWhiteQueen() = assertMission(
        12, toGlassCandle + toTrain + listOf("e", "e", "e", "e", "get shawl", "w", "in", "turn candle", "get hairbrush", "out", "start whitequeen")
    )

    @Test
    fun testMissionAskHumptyDumptyAboutThePoem() = assertMission(
        13, toGlass + listOf("get poem") + toTrain + listOf("e", "e", "e", "e", "e", "start humpty")
    )

    @Test
    fun testMissionCutThePlumCake() = assertMission(
        14, toGlassCandle + toTrain + listOf("e", "e", "e", "in", "turn candle", "get knife", "out", "e", "e", "e", "e", "e", "get cake", "w", "w", "start lion")
    )

    @Test
    fun testMissionFindTheWhiteKnightsBox() = assertMission(
        15, toGlass + toTrain + listOf("e", "e", "e", "e", "e", "e", "e", "s", "get box", "n", "start knight")
    )

    @Test
    fun testShutWaysDarkPlaceMissingItemsAndAbout() {
        val transcript = play(
            listOf("e", "n", "e", "in") +                 // the looking-glass is shut
                listOf("w", "s", "w", "n", "down") +      // the Rabbit Hole, with no light
                listOf("down", "e", "open door") +        // the little door is shut, and nothing is carried
                listOf("start rabbit") +                  // the White Rabbit, without his gloves and fan
                listOf("about")
        )
        assertTrue(transcript.contains("The looking-glass is hard and cold."), transcript)
        assertTrue(transcript.contains("will she miss you tonight?"), transcript)
        assertTrue(transcript.contains("The little door is locked, and you are much too big for it."), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("fetch me a pair of gloves and a fan"), transcript)
        assertTrue(transcript.contains("Alice's Adventures in Wonderland\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testRabbitWithOnlyTheGlovesGivesAHint() {
        val transcript = play(toHall + listOf("w", "s", "w", "get gloves", "e", "n", "e", "start rabbit"))
        assertTrue(transcript.contains("fetch me a pair of gloves and a fan"), transcript)
        assertFalse(transcript.contains("He puts on the gloves with trembling paws"), transcript)
    }

    @Test
    fun testReadTheStorybookTheBottleAndThePoem() {
        val transcript = play(
            listOf("read storybook") + toHall + listOf("read bottle", "up", "up", "s") + toGlass + listOf("read poem")
        )
        assertTrue(transcript.contains("without pictures or conversations?"), transcript)
        assertTrue(transcript.contains("The paper label says DRINK ME"), transcript)
        assertTrue(transcript.contains("Did gyre and gimble in the wabe"), transcript)
    }

    @Test
    fun testMarmaladeJarGivesSavedPoints() {
        val transcript = play(listOf("e", "n", "w", "get candle", "e", "s", "w", "n", "down", "turn candle", "get marmalade", "up", "s", "e", "n", "drop marmalade") + listOf("score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testThimbleGivesSavedPoints() {
        val transcript = play(toHall + listOf("w", "s", "get thimble", "n", "e", "up", "up", "s", "e", "n", "drop thimble") + listOf("score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
