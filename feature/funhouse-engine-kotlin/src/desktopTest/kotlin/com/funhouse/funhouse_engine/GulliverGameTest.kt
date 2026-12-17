package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultGulliverGameSingle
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
 * Tests the The Adventures of Gulliver data files and plays every mission from start to end.
 */
class GulliverGameTest {

    // ------------------------------------------------------------------ data files

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
    }

    @Test
    fun testGulliverDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("gulliverplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("gulliverobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("gullivergoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("gulliver.csv"))

        assertEquals(56, places.size, "place count")
        assertEquals(91, objects.size, "object count")
        assertEquals(14, goals.size, "goal count")
        assertEquals("The Adventures of Gulliver", master["title"])

        // The engine loops over objects 1..N, so the numbers must have no gaps.
        assertEquals((1..objects.size).toSet(), objects.keys, "objects must be numbered 1..N")
        assertEquals((1..places.size).toSet(), places.keys, "places must be numbered 1..N")

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(1, 2, 23, 36), startPlaces, "start places")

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
        listOf("boat", "sail", "chain", "handkerchief", "canoe", "paddle", "lantern", "candle", "officers")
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
        assertEquals(4, goals.count { it.finish == 1 }, "four missions end the game")
        assertEquals(3, places.values.sumOf { p -> p.m.count { it < 0 } }, "three shut ways")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }

        // Owner decision: "Yahoo" only inside the story text, never in a title, a place name or an object name.
        (listOf(master["title"]!!) + places.values.map { it.name } + objects.values.flatMap { listOf(it.name, it.nickname) })
            .forEach { assertFalse(it.lowercase().contains("yahoo"), "name must not contain 'yahoo': $it") }
    }

    /** Names and words that belong to films, cartoons, TV series and other later versions, not to Swift's book. */
    @Test
    fun testNoWordsFromOtherAdaptations() {
        val forbidden = listOf(
            "gabby", "prince david", "princess glory", "king little", "bombo", "hap-hap", "happy day",
            "faithful forever", "elizabeth", "gwendolyn", "flirtacia", "gary gulliver", "tag the dog", "darcy",
            "horatio", "jack black", "fleischer", "paramount", "columbia pictures", "harryhausen", "hanna-barbera",
            "ted danson", "asylum", "castle in the sky", "sheeta", "pazu", "muska", "ghibli", "levistone",
            "aetherium", "robot", "disney", "warner", "twentieth century", "20th century", "mgm", "yahoo!",
            "yahoo.com"
        )
        val texts = listOf(
            "gulliver.csv", "gulliverplaces.csv", "gulliverobjects.csv", "gullivergoals.csv",
            "gulliver.json", "gulliver.md"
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
            engine.start("gulliversingle", isMultiplayer = false)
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

    /** From each start place to the Redriff Quay (the hub of all walkthroughs). No item is picked up. */
    private val routeToQuay = mapOf(
        "You are in your House in Redriff" to listOf("s"),
        "You are on the Redriff Quay" to emptyList(),
        "You are in the Giant Cornfield" to listOf("n", "e", "e", "s", "s", "in", "up", "e"),
        "You are on the Rocky Islet" to listOf("e", "s", "s", "in", "e"),
    )

    /** From the quay to the Streets of Mildendo (first voyage). */
    private val toMildendo = listOf("se", "s", "e", "e")

    /** From the quay to the Great Hall of the Palace in Brobdingnag (second voyage). */
    private val toPalace = listOf("s", "s", "n", "n", "e", "e")

    /** From the Great Hall, through the garden and the travelling box, home to the quay. */
    private val palaceHome = listOf("s", "s", "in", "up", "e")

    /** From the quay up the chain to the Court of Laputa (third voyage). */
    private val toLaputa = listOf("sw", "s", "get handkerchief", "open chain", "up")

    /** From the Court of Laputa down to Lagado, south to Luggnagg and home to the quay. */
    private val laputaHome = listOf("down", "s", "s", "in", "e")

    /** From the quay to the Green Meadow (fourth voyage). */
    private val toMeadow = listOf("ne", "s", "e")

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
            currentSettings.currentGame = defaultGulliverGameSingle
            return block()
        } finally {
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
        }
    }

    /** Starts a new game, walks to the Redriff Quay and plays [commands]. Returns the transcript of [commands]. */
    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            val route = routeToQuay.entries.firstOrNull { opening.contains(it.key) }
            assertNotNull(route, "unexpected start place:\n$opening")
            route.value.forEach { session.send(it) }
            assertTrue(session.send("look").contains("You are on the Redriff Quay"), "route to the Redriff Quay failed")

            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>) {
        val goal = DatabaseLoader.loadGoals(loadText("gullivergoals.csv")).first { it.num == goalNum }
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
    fun testMissionBringTheTinyCowsAndSheepHome() = assertMission(
        1, toMildendo + listOf("ne", "e", "e", "get sail", "n", "get flock", "open boat", "out", "e", "e", "start keeper")
    )

    @Test
    fun testMissionGiveTheStingsAndToothToGreshamCollege() = assertMission(
        2, toPalace + listOf("up", "get stings", "down", "nw", "get tooth", "se") + palaceHome + listOf("w", "start curator")
    )

    @Test
    fun testMissionBringTheChartToTheMapSeller() = assertMission(
        3, toLaputa + listOf("n", "get chart", "s") + laputaHome + listOf("w", "n", "start mapseller")
    )

    @Test
    fun testMissionBringTheOatCakeHomeToYourHorses() = assertMission(
        4, toMeadow + listOf("n", "e", "get oatcake", "w", "s", "e", "n", "get paddle", "s", "w", "s", "open canoe", "out", "e", "n", "e", "start horses")
    )

    @Test
    fun testMissionTheEmperorsSearch() = assertMission(
        5, listOf("se", "s", "get pistols", "e", "get scimitar", "w", "n", "start officers")
    )

    @Test
    fun testMissionPutOutThePalaceFire() = assertMission(
        6, listOf("se", "s", "get hat", "e", "e", "n", "e", "start fire")
    )

    @Test
    fun testMissionCaptureTheFleetOfBlefuscu() = assertMission(
        7, toMildendo + listOf("e", "get cables", "w", "get hooks", "ne", "get spectacles", "e", "start fleet")
    )

    @Test
    fun testMissionPlayTheQueensSpinet() = assertMission(
        8, listOf("s", "s", "n", "n", "e", "get sticks", "e", "e", "start spinet")
    )

    @Test
    fun testMissionMakeACombAndAPurseForTheQueen() = assertMission(
        9, toPalace + listOf("up", "get hairs", "down", "nw", "get stubble", "se", "n", "start queen")
    )

    @Test
    fun testMissionDriveTheWaspsAwayFromTheCake() = assertMission(
        10, listOf("s", "s", "n", "n", "get needle", "e", "e", "s", "start wasps")
    )

    @Test
    fun testMissionSteerTheFlyingIsland() = assertMission(
        11, toLaputa + listOf("n", "get candle", "s", "e", "get quadrant", "w", "in", "turn candle", "start lodestone")
    )

    @Test
    fun testMissionBringTheJarOfSunbeamsBack() = assertMission(
        12, listOf("sw", "s", "e", "e", "get jar", "w", "n", "start inventor")
    )

    @Test
    fun testMissionLearnTheLanguageOfTheHouyhnhnms() = assertMission(
        13, listOf("n", "get lantern", "s", "down", "turn lantern", "get notebook", "up") + toMeadow + listOf("n", "start master")
    )

    @Test
    fun testMissionBuildTheCanoe() = assertMission(
        14, listOf("ne", "s", "get sealskins", "e", "e", "n", "get oak", "s", "w", "n", "e", "get tallow", "w", "s", "s", "start canoe")
    )

    @Test
    fun testShutWayDarkPlaceMissingItemsAndAbout() {
        val transcript = play(
            listOf("down", "up") +                        // the Hold of the Old Hulk, with no light
                listOf("sw", "s", "up", "open chain") +   // the chain is shut, and nothing is carried
                listOf("e", "n", "start inventor") +      // the inventor, without the jar
                listOf("about")
        )
        assertTrue(transcript.contains("Something squeaks and runs over your foot."), transcript)
        assertTrue(transcript.contains("they are lost in thought and do not see you"), transcript)
        assertTrue(transcript.contains("You are not ready for this action."), transcript)
        assertTrue(transcript.contains("the jar of sunbeams that I left with Lord Munodi"), transcript)
        assertTrue(transcript.contains("The Adventures of Gulliver\nVersion 1.0"), "about text:\n$transcript")
    }

    @Test
    fun testOfficersWithoutWeaponsGiveAHint() {
        val transcript = play(listOf("se", "s", "get pistols", "n", "start officers"))
        assertTrue(transcript.contains("the Emperor wants all your weapons"), transcript)
        assertFalse(transcript.contains("Now you are free to walk through the whole kingdom."), transcript)
    }

    @Test
    fun testReadTheMapTheChartAndTheWordFrame() {
        val transcript = play(
            listOf("w", "n", "read map", "s", "e") + toLaputa + listOf("n", "read chart", "s", "down", "n", "read frame")
        )
        assertTrue(transcript.contains("TERRA INCOGNITA."), transcript)
        assertTrue(transcript.contains("seven thousand eight hundred and thirty-seven yards across"), transcript)
        assertTrue(transcript.contains("THE OF RIVER SLOWLY GREEN"), transcript)
    }

    @Test
    fun testPurseGivesSavedPoints() {
        val transcript = play(toMildendo + listOf("n", "get purse", "s", "ne", "e", "e", "get sail", "n", "open boat", "out", "e", "n", "drop purse") + listOf("score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }

    @Test
    fun testDiamondGivesSavedPoints() {
        val transcript = play(listOf("sw", "s", "e", "s", "s", "get diamond", "in", "e", "n", "drop diamond") + listOf("score"))
        assertTrue(transcript.contains("You have accumulated 50 points from objects you saved."), transcript)
    }
}
