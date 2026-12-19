package com.funhouse.funhouse_engine

import com.funhouse.feature.funhouseenginekotlin.models.PlayerInstance
import com.funhouse.feature.funhouseenginekotlin.util.DatabaseLoader
import com.funhouse.feature.funhouseenginekotlin.utils.defaultFunhouseGame
import com.funhouse.feature.funhouseenginekotlin.utils.defaultFunhouseGameSingle
import com.funhouse.shared.common.AppData
import com.funhouse.shared.common.jni.TerminalDataCallback
import com.funhouse.shared.common.models.currentSettings
import com.funhouse.shared.common.utils.readAssetFile
import java.io.File
import java.nio.file.Files
import jni.GameSaveState
import jni.GengameKotlin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Tests the Fun House data files, walkthroughs, reported-bug regressions, and save-restore compatibility.
 */
class FunHouseGameTest {

    // ------------------------------------------------------------------ helpers

    private fun loadText(name: String): String {
        val text = readAssetFile(name)
        assertNotNull(text, "Cannot read $name from the resources")
        return text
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

        fun start() {
            engine.start("funhousesingle", isMultiplayer = false)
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
            waitFor {
                prompts() > promptsSeen ||
                    output.substring(from).contains("Would you like to start a new game?")
            }
            promptsSeen = prompts()
            return output.substring(from)
        }

        fun stop() = engine.stopNetwork()
    }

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

    private fun <T> withTestSettings(block: (File) -> T): T {
        val oldPackageFolder = AppData.packageFolder
        val oldSave = currentSettings.autoSave
        val oldRestore = currentSettings.autoRestore
        val oldGame = currentSettings.currentGame
        val baseDir = File("build/testfiles").apply { mkdirs() }
        val tempDir = Files.createTempDirectory(baseDir.toPath(), "funhouse_game_test_").toFile()
        try {
            AppData.packageFolder = tempDir.absolutePath
            currentSettings.autoSave = false
            currentSettings.autoRestore = false
            currentSettings.currentGame = defaultFunhouseGameSingle
            return block(tempDir)
        } finally {
            AppData.packageFolder = oldPackageFolder
            currentSettings.autoSave = oldSave
            currentSettings.autoRestore = oldRestore
            currentSettings.currentGame = oldGame
            tempDir.deleteRecursively()
        }
    }

    private fun play(commands: List<String>): String = withTestSettings {
        val session = Session()
        try {
            session.start()
            val opening = session.output.toString()
            assertTrue(
                opening.contains("You are at the Abandoned Ticket Booth"),
                "unexpected start place:\n$opening"
            )
            val transcript = StringBuilder()
            commands.forEach { cmd -> transcript.append(">").append(cmd).append(session.send(cmd)) }
            transcript.toString()
        } finally {
            session.stop()
        }
    }

    private fun assertMission(goalNum: Int, commands: List<String>): String {
        val goal = DatabaseLoader.loadGoals(loadText("funhousegoals.csv")).first { it.num == goalNum }
        val transcript = play(commands)
        parserErrors.forEach {
            assertFalse(transcript.contains(it), "mission $goalNum: '$it' in transcript:\n$transcript")
        }
        val gets = commands.count { it.startsWith("get ") }
        assertEquals(gets, Regex("Ok\\. You got it\\.").findAll(transcript).count(), "mission $goalNum gets:\n$transcript")
        assertTrue(
            transcript.contains(goal.descr) || transcript.contains(goal.noOwnerText),
            "mission $goalNum was not completed:\n$transcript"
        )
        return transcript
    }

    private val entry = listOf("read sign", "get ticket", "open door", "in")

    private val walkthrough = entry + listOf(
        "get lamp", "turn lamp", "east", "get key", "west",
        "west", "south", "start teller", "get coin", "north", "drop ticket",
        "east", "north", "north", "north", "get engine", "west", "down", "get can", "west", "start switch",
        "east", "drop engine", "drop can",
        "up", "east", "north", "east", "start safe", "get passkey",
        "west", "south", "south", "open door", "east", "east",
    )

    private val endingA = listOf("start gate")
    private val endingB = listOf("open gate", "east", "start turnstile")

    // ------------------------------------------------------------------ data files

    @Test
    fun testFunHouseDataFilesAreConsistent() {
        val places = DatabaseLoader.loadPlaces(loadText("funhouseplaces.csv")).associateBy { it.num }
        val objects = DatabaseLoader.loadObjects(loadText("funhouseobjects.csv")).associateBy { it.num }
        val goals = DatabaseLoader.loadGoals(loadText("funhousegoals.csv"))
        val master = DatabaseLoader.loadMaster(loadText("funhouse.csv"))
        val json = Json.parseToJsonElement(loadText("funhouse.json")).jsonObject

        assertEquals(22, places.size, "place count")
        assertEquals(19, objects.size, "object count")
        assertEquals(5, goals.size, "goal count")
        assertEquals((1..22).toSet(), places.keys, "places must be numbered 1..22")
        assertEquals((1..19).toSet(), objects.keys, "objects must be numbered 1..19")
        assertEquals((1..5).toList(), goals.map { it.num }, "goals must be numbered 1..5")
        assertEquals("Fun House adventure", master["title"])

        val startPlaces = master["start places"]!!.split(",").map { it.trim().toInt() }
        assertEquals(listOf(21), startPlaces, "master start places")
        assertEquals(
            listOf(21),
            json["startPlaces"]!!.jsonArray.map { it.jsonPrimitive.int },
            "funhouse.json startPlaces"
        )
        assertEquals(5, json["maxObjects"]!!.jsonPrimitive.int, "funhouse.json maxObjects")

        places.values.forEach { p ->
            assertTrue(p.name.isNotBlank(), "place ${p.num} has no name")
            assertTrue(
                p.name.startsWith("in ") || p.name.startsWith("on ") || p.name.startsWith("at "),
                "place ${p.num} name must start with in/on/at: ${p.name}"
            )
            assertTrue(p.descr.isNotBlank(), "place ${p.num} has no description")
            p.m.forEach { dest ->
                assertTrue(dest == 0 || kotlin.math.abs(dest) in places, "place ${p.num} exit to $dest")
            }
            val posDests = p.m.filter { it > 0 }.toSet()
            val negDests = p.m.filter { it < 0 }.map { -it }.toSet()
            assertTrue((posDests intersect negDests).isEmpty(), "place ${p.num} has both +X and -X exits")
            assertFalse(
                p.message.lowercase().contains("is locked"),
                "place ${p.num} message must remain true after unlock: ${p.message}"
            )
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
        assertEquals(1, places.values.count { it.status == 1 }, "one dark place")
        assertEquals(7, places.values.sumOf { p -> p.m.count { it < 0 } }, "seven locked exit entries")

        val expectedOriginalRooms = listOf(6, 2, 18, 10, 21, 1, 5, 21, 12, 13, 13, 17, 17, 14, 19, 19, 16, 16)
        assertEquals(
            expectedOriginalRooms,
            (1..18).map { objects[it]!!.location },
            "objects 1..18 must stay in their original starting rooms for save compatibility"
        )
        assertEquals(22, objects[19]!!.location, "object 19 (turnstile) must start in Room 22")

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
        assertTrue("passkey" in nicknames, "nickname 'passkey' is missing")
        assertTrue("turnstile" in nicknames, "nickname 'turnstile' is missing")

        objects.values.forEach { o ->
            assertTrue(o.description.isNotBlank(), "object ${o.num} has no description")
            assertTrue(o.location in places, "object ${o.num} is in unknown place ${o.location}")
            if (o.readable) assertTrue(o.text.isNotBlank(), "readable object ${o.num} has no text")
        }

        assertEquals(goals.size, goals.map { it.location }.toSet().size, "one goal per room")
        goals.forEach { g ->
            assertTrue(g.verb.contains(1) && g.verb.none { it == 3 || it == 4 }, "goal ${g.num} must use start only")
            val target = objects[g.`object`]
            assertNotNull(target, "goal ${g.num} object")
            assertTrue(
                target.startable && target.location == g.location,
                "goal ${g.num} object must be startable in room ${g.location}"
            )
            g.depend.filter { it != 0 }.forEach { dep ->
                assertTrue(objects[dep]?.moveable == true, "goal ${g.num} depends on uncarriable object $dep")
            }
            assertTrue(g.descr.isNotBlank() && g.noOwnerText.isNotBlank() && g.errorText.isNotBlank(), "goal ${g.num} texts")
            assertTrue(g.text.isBlank(), "goal ${g.num} unused text column (col 8) must be blank")
        }
        assertEquals(listOf(4, 5), goals.filter { it.finish == 1 }.map { it.num }, "goals 4 and 5 finish the game")

        (places.values.flatMap { listOf(it.name, it.descr, it.altdescr, it.message) } +
            objects.values.flatMap { listOf(it.name, it.description, it.text) } +
            goals.flatMap { listOf(it.name, it.descr, it.noOwnerText, it.errorText, it.text) })
            .forEach { assertFalse(it.contains("%"), "text must not contain a format specifier: $it") }
    }

    // ------------------------------------------------------------------ config & help markdown

    @Test
    fun testFunHouseGameConfigAndHelpMarkdown() {
        assertEquals(listOf(21), defaultFunhouseGame.startPlaces, "defaultFunhouseGame startPlaces")
        assertEquals(listOf(21), defaultFunhouseGameSingle.startPlaces, "defaultFunhouseGameSingle startPlaces")
        assertTrue(defaultFunhouseGame.about.contains("Escape if you can!"), defaultFunhouseGame.about)
        assertTrue(defaultFunhouseGameSingle.about.contains("Escape if you can!"), defaultFunhouseGameSingle.about)
        assertFalse(defaultFunhouseGame.about.contains("Escaped"), defaultFunhouseGame.about)
        assertFalse(defaultFunhouseGameSingle.about.contains("Escaped"), defaultFunhouseGameSingle.about)

        val helpMd = loadText("funhouse.md")
        assertTrue(helpMd.isNotBlank(), "funhouse.md must not be blank")
        assertFalse(helpMd.contains("%"), "funhouse.md must not contain '%'")
        listOf("\\rightarrow", "\\le", "\\ge", "$$").forEach { latex ->
            assertFalse(helpMd.contains(latex), "funhouse.md must not contain LaTeX '$latex'")
        }
        assertFalse(
            Regex("<[a-zA-Z][^>]*>").containsMatchIn(helpMd),
            "funhouse.md must not contain raw <tag> placeholders (GcMarkdown swallows them)"
        )
        listOf("turn lamp", "open door", "open gate", "passkey", "turnstile").forEach { phrase ->
            assertTrue(helpMd.contains(phrase), "funhouse.md should mention '$phrase'")
        }
        val nicknames = DatabaseLoader.loadObjects(loadText("funhouseobjects.csv"))
            .map { it.nickname.lowercase() }
            .toSet()
        listOf("sign", "lamp", "ticket", "door", "key", "passkey", "gate", "teller", "switch", "safe", "turnstile")
            .forEach { assertTrue(it in nicknames, "nickname '$it' referenced in funhouse.md is missing") }
    }

    // ------------------------------------------------------------------ walkthrough & mission tests

    @Test
    fun testMissionConsultZoltar() {
        assertMission(1, entry + listOf("west", "south", "start teller", "get coin"))
    }

    @Test
    fun testMissionStartTheGenerator() {
        assertMission(
            2,
            entry + listOf("north", "north", "north", "get engine", "west", "down", "get can", "west", "start switch")
        )
    }

    @Test
    fun testMissionOpenTheSafe() {
        assertMission(
            3,
            entry + listOf(
                "west", "south", "get coin", "north", "east",
                "north", "north", "north", "north", "east",
                "start safe", "get passkey"
            )
        )
    }

    @Test
    fun testEscapeViaStartGateInCarouselClearingAndStartNewGameRelocksDoors() {
        val goals = DatabaseLoader.loadGoals(loadText("funhousegoals.csv")).associateBy { it.num }
        val transcript = assertMission(4, walkthrough + endingA)
        assertTrue(transcript.contains("CONGRATULATIONS!!!"), "victory banner missing:\n$transcript")
        listOf(1, 2, 3).forEach { goalNum ->
            val g = goals[goalNum]!!
            assertTrue(
                transcript.contains(g.descr) || transcript.contains(g.noOwnerText),
                "goal $goalNum text missing:\n$transcript"
            )
        }

        // Verify answering "yes" to "Would you like to start a new game?" re-locks doors (Room 21 North).
        withTestSettings {
            val session = Session()
            try {
                session.start()
                (walkthrough + endingA).forEach { session.send(it) }
                val newGameOut = session.send("yes")
                assertTrue(newGameOut.contains("New game started!"), "new game banner:\n$newGameOut")
                assertTrue(
                    newGameOut.contains("You are at the Abandoned Ticket Booth"),
                    "should restart at ticket booth:\n$newGameOut"
                )
                val lockedOut = session.send("north")
                assertTrue(
                    lockedOut.contains("The Fun House entrance door to the north opens with the ticket"),
                    "entrance door should be locked again in new game:\n$lockedOut"
                )
            } finally {
                session.stop()
            }
        }
    }

    @Test
    fun testEscapeViaOpenGateAndTurnstileInRoom22() {
        val transcript = assertMission(5, walkthrough + listOf("open gate", "east", "west", "out", "start turnstile"))
        assertTrue(transcript.contains("You are at the Funhouse Exit Gate"), transcript)
        assertTrue(transcript.contains("There is an exit turnstile here."), transcript)
        assertTrue(transcript.contains("You are in the Haunted Carousel Clearing"), transcript)
        assertTrue(transcript.contains("CONGRATULATIONS!!!"), transcript)
    }

    // ------------------------------------------------------------------ reported-bug regression tests

    @Test
    fun testIronDoorSupportsInAndOutAfterOpen() = withTestSettings {
        val session = Session()
        try {
            session.start()
            (entry + listOf("east", "get key", "west", "north", "north")).forEach { session.send(it) }
            val lockedIn = session.send("in")
            assertTrue(lockedIn.contains("The iron door to the east opens with the golden key"), lockedIn)
            assertTrue(session.send("open door").contains("Done."))
            assertTrue(session.send("in").contains("You are in the Hellhound's Enclosure"))
            assertTrue(session.send("out").contains("You are in the Blood-shock Hall of Doom 1"))
            assertTrue(session.send("east").contains("You are in the Hellhound's Enclosure"))
            assertTrue(session.send("west").contains("You are in the Blood-shock Hall of Doom 1"))
        } finally {
            session.stop()
        }
    }

    @Test
    fun testAllDownExitsAndSpiralSlideWork() = withTestSettings {
        val session = Session()
        try {
            session.start()
            (entry + listOf("north", "west")).forEach { session.send(it) }
            assertTrue(session.send("down").contains("You are in the Secret Mechanical Shaft"))
            assertTrue(session.send("up").contains("You are at the Conspicuous Trap Door"))
            assertTrue(session.send("down").contains("You are in the Secret Mechanical Shaft"))
            assertTrue(session.send("up").contains("You are at the Conspicuous Trap Door"))
            session.send("east")
            session.send("north")
            assertTrue(session.send("down").contains("You are on the Spiral Giant Slide"))
            assertTrue(session.send("down").contains("You are on the Rickety Stairs to the Basement"))
        } finally {
            session.stop()
        }
    }

    @Test
    fun testTurnLampWorksBeforeAndInsideDarkRoom() = withTestSettings {
        val session = Session()
        try {
            session.start()
            (entry + listOf("get lamp")).forEach { session.send(it) }
            val turnBefore = session.send("turn lamp")
            assertTrue(turnBefore.contains("OK."), turnBefore)
            assertFalse(turnBefore.contains("I can't quite do this"), turnBefore)

            val enterLit = session.send("north")
            assertTrue(enterLit.contains("You are in the Hall of Ghostly Frivolity and Art"), enterLit)
            assertTrue(enterLit.contains("A dimly lit gallery"), enterLit)
            assertFalse(enterLit.contains("pitch dark"), enterLit)

            val turnNonTurnable = session.send("turn ticket")
            assertTrue(turnNonTurnable.contains("I can't quite do this."), turnNonTurnable)

            val turnOff = session.send("turn lamp off")
            assertTrue(turnOff.contains("This gallery is pitch dark"), turnOff)

            val turnOnAgain = session.send("turn on lamp")
            assertTrue(turnOnAgain.contains("You are in the Hall of Ghostly Frivolity and Art"), turnOnAgain)
            assertFalse(turnOnAgain.contains("pitch dark"), turnOnAgain)
        } finally {
            session.stop()
        }
    }

    @Test
    fun testReadSignMissingDependenciesAndAboutSinglePlayer() = withTestSettings {
        val session = Session()
        try {
            session.start()
            val signOut = session.send("read sign")
            assertTrue(signOut.contains("It reads"), signOut)
            assertTrue(signOut.contains("The ticket booth is boarded up."), signOut)

            listOf("get ticket", "open door", "in", "drop ticket", "west", "south").forEach { session.send(it) }
            assertTrue(session.send("get coin").contains("You are not ready."))

            listOf("north", "east", "north", "north", "north", "north", "east").forEach { session.send(it) }
            assertTrue(session.send("get passkey").contains("You are not ready."))

            val aboutOut = session.send("about")
            assertTrue(aboutOut.contains("Fun House Adventure\nVersion 2.0"), aboutOut)
            assertFalse(aboutOut.contains("Lost Island"), aboutOut)
        } finally {
            session.stop()
        }
    }

    // ------------------------------------------------------------------ save-restore & auto-save tests

    @Test
    fun testRestoreInProgressBrokenSaveAppliesExitAndObjectFixes() = withTestSettings { dir ->
        val objPosition = MutableList(2048) { 0 }
        val objOwner = MutableList(2048) { -1 }
        val objStatus = MutableList(2048) { 0 }
        val objTaken = MutableList(2048) { 0 }
        // Pre-fix starting rooms of objects 1..18. Slot 19 stays (0, -1): object 19 did not exist before the fix.
        listOf(6, 2, 18, 10, 21, 1, 5, 21, 12, 13, 13, 17, 17, 14, 19, 19, 16, 16)
            .forEachIndexed { i, room -> objPosition[i + 1] = room }
        listOf(11, 15, 18).forEach { objStatus[it] = 2 } // locked
        // The player carries the golden key (2), the lamp (6, switched ON = status 0) and the passkey (16).
        listOf(2, 6, 16).forEach { objPosition[it] = 0; objOwner[it] = 1; objTaken[it] = 1 }
        val player = PlayerInstance(
            index = 1, use = 1, online = 1, handle = "Tester",
            myPosition = 5, numObjsCarried = 3, goal = 4, helped = 1
        ).also { it.placeVisited[5] = 1 }
        // Exact pre-fix exits, from the tracked fixture at afa8357, with the iron door already unlocked (Room 5 East = +8).
        val preFixPlacesM = mapOf(
            1 to listOf(-21, 3, 12, 2, 0, 0, 0, 0, 0, 0, 0, 0),
            2 to listOf(0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            3 to listOf(1, 5, 4, 13, 0, 0, 0, 0, 0, 0, 0, 0),
            4 to listOf(0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 18, 0),
            5 to listOf(3, 6, 7, 8, 0, 0, 0, 0, 0, 0, 0, 0),
            6 to listOf(5, 9, 10, 11, 0, 0, 0, 0, 0, 0, 0, 0),
            7 to listOf(0, 0, 0, 5, 0, 0, 0, 0, 0, 0, 0, 0),
            8 to listOf(0, 0, 5, 16, 0, 0, 0, 0, 0, 0, 0, 0),
            9 to listOf(6, 0, 20, 19, 0, 0, 0, 0, 0, 15, 0, 0),
            10 to listOf(0, 0, 0, 6, 0, 0, 0, 0, 0, 0, 18, 0),
            11 to listOf(0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            12 to listOf(12, 12, 12, 1, 0, 0, 0, 0, 0, 0, 0, 0),
            13 to listOf(0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            14 to listOf(0, 0, 0, 18, 0, 0, 0, 0, 0, 0, 0, 0),
            15 to listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 0),
            16 to listOf(8, 0, 0, -22, 0, 0, 0, 0, 0, 0, 0, 0),
            17 to listOf(0, 12, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            18 to listOf(0, 0, 14, 0, 0, 0, 0, 0, 10, 4, 0, 0),
            19 to listOf(0, 0, 9, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            20 to listOf(0, 0, 0, 9, 0, 0, 0, 0, 0, 0, 0, 0),
            21 to listOf(0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
            22 to listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
        )
        val state = GameSaveState(
            objPosition = objPosition, objOwner = objOwner, objStatus = objStatus, objTaken = objTaken,
            placesStatus = (1..22).associateWith { if (it == 3) 1 else 0 },
            placesDisc = (1..22).associateWith { 0 },
            placesM = preFixPlacesM,
            players = listOf(player)
        )
        val saveFile = File(dir, "funhouse/funhouse_single.sav.json")
        saveFile.parentFile.mkdirs()
        saveFile.writeText(Json.encodeToString(state))

        val session = Session()
        val transcript = StringBuilder()
        try {
            session.start()
            val restoreOut = session.send("restore")
            transcript.append(">restore").append(restoreOut)
            assertTrue(restoreOut.contains("Game restored successfully."), restoreOut)
            assertTrue(restoreOut.contains("You are in the Blood-shock Hall of Doom 1"), restoreOut)

            val expectedSteps = listOf(
                "in" to "You are in the Hellhound's Enclosure",
                "east" to "You are in the Haunted Carousel Clearing",
                "west" to "You are in the Hellhound's Enclosure",
                "out" to "You are in the Blood-shock Hall of Doom 1",
                "south" to "You are in the Hall of Ghostly Frivolity and Art",
                "west" to "You are on the Rickety Stairs to the Basement",
                "down" to "You are in the Secret Mechanical Shaft",
                "up" to "You are at the Conspicuous Trap Door",
                "east" to "You are in the Blood-shock Hall of Doom 2",
                "south" to "You are in the Blood-shock Hall of Doom 1",
                "south" to "You are in the Hall of Ghostly Frivolity and Art",
                "south" to "You are in the Hall of Optical Illusions",
                "out" to "You are at the Abandoned Ticket Booth",
                "north" to "You are in the Hall of Optical Illusions",
                "west" to "You are in the Mirror Maze of Infinite Reflections",
                "south" to "You are in the Mystic Fortune Teller's Booth",
                "north" to "You are in the Mirror Maze of Infinite Reflections",
                "east" to "You are in the Hall of Optical Illusions",
                "north" to "You are in the Hall of Ghostly Frivolity and Art",
                "north" to "You are in the Blood-shock Hall of Doom 1",
                "east" to "You are in the Hellhound's Enclosure",
                "east" to "You are in the Haunted Carousel Clearing",
                "open gate" to "Done.",
                "out" to "There is an exit turnstile here.",
                "start turnstile" to "CONGRATULATIONS!!!",
            )
            expectedSteps.forEach { (cmd, expected) ->
                val out = session.send(cmd)
                transcript.append(">").append(cmd).append(out)
                assertTrue(out.contains(expected), "command '$cmd' expected '$expected' in:\n$out")
            }
            val fullTranscript = transcript.toString()
            parserErrors.forEach { err ->
                assertFalse(fullTranscript.contains(err), "unexpected '$err' in:\n$fullTranscript")
            }
        } finally {
            session.stop()
        }
    }

    @Test
    fun testRestoreRelocksDoorWhenRestoringSaveTakenBeforeUnlock() = withTestSettings { dir ->
        val session = Session()
        try {
            session.start()
            listOf("get ticket", "open door", "in", "east", "get key", "west", "north", "north")
                .forEach { session.send(it) }
            val saveOut = session.send("save")
            assertTrue(saveOut.contains("Game saved successfully (JSON)."), saveOut)
            assertTrue(File(dir, "funhouse/funhouse_single.sav.json").exists(), "save file must exist")

            assertTrue(session.send("open door").contains("Done."))
            assertTrue(session.send("east").contains("You are in the Hellhound's Enclosure"))
            assertTrue(session.send("west").contains("You are in the Blood-shock Hall of Doom 1"))

            val restoreOut = session.send("restore")
            assertTrue(restoreOut.contains("Game restored successfully."), restoreOut)
            assertTrue(session.send("east").contains("The iron door to the east opens with the golden key"))
            assertTrue(session.send("in").contains("The iron door to the east opens with the golden key"))
        } finally {
            session.stop()
        }
    }

    @Test
    fun testAutoSaveTwoWordCommandAndEmptyLegacySaveFallback() = withTestSettings { dir ->
        // 1. Auto-save on a 2-word command updates funhouse_single.sav.json without creating funhouse_single_ticket.sav.json
        currentSettings.autoSave = true
        val session1 = Session()
        try {
            session1.start()
            val getOut = session1.send("get ticket")
            assertTrue(getOut.contains("Ok. You got it."), getOut)
            assertTrue(
                File(dir, "funhouse/funhouse_single.sav.json").exists(),
                "auto-save must update funhouse_single.sav.json"
            )
            assertFalse(
                File(dir, "funhouse/funhouse_single_ticket.sav.json").exists(),
                "auto-save must not create funhouse_single_ticket.sav.json"
            )
        } finally {
            session1.stop()
        }

        // 2. Empty legacy .gameengsav with no JSON save must not trigger a phantom restore into Room 0
        File(dir, "funhouse/funhouse_single.sav.json").delete()
        val legacyFile = File(dir, "funhouse/funhouse.gameengsav")
        legacyFile.parentFile.mkdirs()
        legacyFile.writeText("")

        currentSettings.autoSave = false
        currentSettings.autoRestore = true
        val session2 = Session()
        try {
            session2.start()
            val opening = session2.output.toString()
            assertTrue(
                opening.contains("You are at the Abandoned Ticket Booth"),
                "empty legacy save must fall back to a new game at Room 21:\n$opening"
            )
            val restoreOut = session2.send("restore")
            assertTrue(restoreOut.contains("No saved game file found."), restoreOut)
        } finally {
            session2.stop()
        }
    }
}
