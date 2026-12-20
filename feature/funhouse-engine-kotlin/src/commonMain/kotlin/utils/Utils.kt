package com.funhouse.feature.funhouseenginekotlin.utils

import com.funhouse.shared.common.models.Direction
import jni.GengameKotlin
import com.funhouse.shared.common.models.DownloadableFile
import com.funhouse.shared.common.models.Game
import com.funhouse.shared.common.models.GameGenre
import com.funhouse.shared.common.models.defaultDirections
import com.funhouse.shared.common.models.GameType
import com.funhouse.shared.common.utils.installFile

fun installFiles() {
    try {
        // funhouse
        installFile("funhouse.json")
        installFile("funhouse.csv")
        installFile("funhouseplaces.csv")
        installFile("funhouseobjects.csv")
        installFile("funhousegoals.csv")
        installFile("funhouse.md")
        installFile("funhouseicon.png")
        installFile("funhouselicense.txt")

        // island
        installFile("island.json")
        installFile("island.csv")
        installFile("islandgoals.csv")
        installFile("islandobjects.csv")
        installFile("islandplaces.csv")
        installFile("island.md")
        installFile("island.png")
        installFile("islandlicense.txt")

        // aegisquest
        installFile("aegisquest.json")
        installFile("aegisquest.csv")
        installFile("aegisquestgoals.csv")
        installFile("aegisquestobjects.csv")
        installFile("aegisquestplaces.csv")
        installFile("aegisquest.md")
        installFile("aegisquest.png")

        // steamboat
        installFile("steamboat.json")
        installFile("steamboat.csv")
        installFile("steamboatgoals.csv")
        installFile("steamboatobjects.csv")
        installFile("steamboatplaces.csv")
        installFile("steamboat.md")

        // pinocchio
        installFile("pinocchio.json")
        installFile("pinocchio.csv")
        installFile("pinocchiogoals.csv")
        installFile("pinocchioobjects.csv")
        installFile("pinocchioplaces.csv")
        installFile("pinocchio.md")

        // peter
        installFile("peter.json")
        installFile("peter.csv")
        installFile("petergoals.csv")
        installFile("peterobjects.csv")
        installFile("peterplaces.csv")
        installFile("peter.md")

        // robinhood
        installFile("robinhood.json")
        installFile("robinhood.csv")
        installFile("robinhoodgoals.csv")
        installFile("robinhoodobjects.csv")
        installFile("robinhoodplaces.csv")
        installFile("robinhood.md")

        // winnie
        installFile("winnie.json")
        installFile("winnie.csv")
        installFile("winniegoals.csv")
        installFile("winnieobjects.csv")
        installFile("winnieplaces.csv")
        installFile("winnie.md")

        // nutcracker
        installFile("nutcracker.json")
        installFile("nutcracker.csv")
        installFile("nutcrackergoals.csv")
        installFile("nutcrackerobjects.csv")
        installFile("nutcrackerplaces.csv")
        installFile("nutcracker.md")

        // oz
        installFile("oz.json")
        installFile("oz.csv")
        installFile("ozgoals.csv")
        installFile("ozobjects.csv")
        installFile("ozplaces.csv")
        installFile("oz.md")

        // gulliver
        installFile("gulliver.json")
        installFile("gulliver.csv")
        installFile("gullivergoals.csv")
        installFile("gulliverobjects.csv")
        installFile("gulliverplaces.csv")
        installFile("gulliver.md")

        // alice
        installFile("alice.json")
        installFile("alice.csv")
        installFile("alicegoals.csv")
        installFile("aliceobjects.csv")
        installFile("aliceplaces.csv")
        installFile("alice.md")

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun getGenreForNickname(nickname: String): GameGenre {
    return when (nickname.lowercase()) {
        "aegisquest", "aegisquestsingle" -> GameGenre.SPACE
        "island", "islandsingle" -> GameGenre.ADVENTURE
        "funhouse", "funhousesingle" -> GameGenre.MISTERY
        "steamboat", "steamboatsingle" -> GameGenre.ADVENTURE
        "pinocchio", "pinocchiosingle" -> GameGenre.ADVENTURE
        "peter", "petersingle" -> GameGenre.ADVENTURE
        "robinhood", "robinhoodsingle" -> GameGenre.ADVENTURE
        "winnie", "winniesingle" -> GameGenre.ADVENTURE
        "nutcracker", "nutcrackersingle" -> GameGenre.ADVENTURE
        "oz", "ozsingle" -> GameGenre.ADVENTURE
        "gulliver", "gulliversingle" -> GameGenre.ADVENTURE
        "alice", "alicesingle" -> GameGenre.ADVENTURE
        else -> GameGenre.OTHER
    }
}

val defaultFunhouseDirections: List<Direction> =
    listOf(
        Direction("N", "north"),
        Direction("S", "south"),
        Direction("W", "west"),
        Direction("E", "east"),
        Direction("NE", "ne"),
        Direction("NW", "nw"),
        Direction("SW", "sw"),
        Direction("SE", "se"),
        Direction("Yes", "yes"),
        Direction("No", "no"),
        Direction("Up", "up"),
        Direction("Down", "down"),
        Direction("In", "in"),
        Direction("Out", "out"),
        Direction("Look", "look"),
        Direction("Inv", "inventory"),
        Direction("Save", "save"),
        Direction("Restore", "restore"),
    )

val defaultFunhouseGame = Game(
    gameName = "funhouse",
    nickName = "funhouse",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.MISTERY,
    saveFilePrefix = "funhouse",
    menuTitle = "Fun House",
    title = "Fun House Multi Player",
    greeting = "Welcome to the Fun House!",
    description = "Explore a mysterious hall of mirrors, solve puzzling riddles, avoid dangerous traps, and find your way out of this bizarre amusement park before it's too late!",
    version = "2.0",
    about = "Fun House Adventure\nEscape if you can!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(21),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("funhouse.csv"),
    placesFile = DownloadableFile("funhouseplaces.csv"),
    objectsFile = DownloadableFile("funhouseobjects.csv"),
    goalsFile = DownloadableFile("funhousegoals.csv"),
    helpFile = DownloadableFile("funhouse.md"),
    gameImage = DownloadableFile("funhouseicon.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultFunhouseGameSingle = Game(
    gameName = "funhousesingle",
    nickName = "funhousesingle",
    multiPlayer = false,
    gameGenre = GameGenre.MISTERY,
    saveFilePrefix = "funhousesingle",
    menuTitle = "Fun House",
    title = "Fun House Single Player",
    greeting = "Welcome to the Fun House!",
    description = "Explore a mysterious hall of mirrors, solve puzzling riddles, avoid dangerous traps, and find your way out of this bizarre amusement park before it's too late!",
    version = "2.0",
    about = "Fun House Adventure\nEscape if you can!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(21),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("funhouse.csv"),
    placesFile = DownloadableFile("funhouseplaces.csv"),
    objectsFile = DownloadableFile("funhouseobjects.csv"),
    goalsFile = DownloadableFile("funhousegoals.csv"),
    helpFile = DownloadableFile("funhouse.md"),
    gameImage = DownloadableFile("funhouseicon.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultIslandGame = Game(
    gameName = "island",
    nickName = "island",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "island",
    title = "Lost Island Multi Player",
    menuTitle = "Island",
    greeting = "Welcome to the Island adventure!",
    description = "Survive a plane crash on an uncharted tropical island. Navigate dense forests, uncover hidden pirate treasures, and find a way to repair and fuel the escape boat on the shore.",
    version = "2.0",
    about = "Lost Island Adventure\nFind the treasure and escape!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(1, 6, 14, 16, 19, 25),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("island.csv"),
    placesFile = DownloadableFile("islandplaces.csv"),
    objectsFile = DownloadableFile("islandobjects.csv"), // Fixed typo from native version (islandbjects.csv -> islandobjects.csv)
    goalsFile = DownloadableFile("islandgoals.csv"),
    helpFile = DownloadableFile("island.md"),
    gameImage = DownloadableFile("island.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultIslandGameSingle = Game(
    gameName = "islandsingle",
    nickName = "islandsingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "islandsingle",
    title = "Lost Island Single Player",
    menuTitle = "Island",
    greeting = "Welcome to the Island adventure!",
    description = "Survive a plane crash on an uncharted tropical island. Navigate dense forests, uncover hidden pirate treasures, and find a way to repair and fuel the escape boat on the shore.",
    version = "2.0",
    about = "Lost Island Adventure\nFind the treasure and escape!\nConverted to Kotlin in 2026.\n",
    startPlaces = listOf(1, 6, 14, 16, 19, 25),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("island.csv"),
    placesFile = DownloadableFile("islandplaces.csv"),
    objectsFile = DownloadableFile("islandobjects.csv"), // Fixed typo from native version (islandbjects.csv -> islandobjects.csv)
    goalsFile = DownloadableFile("islandgoals.csv"),
    helpFile = DownloadableFile("island.md"),
    gameImage = DownloadableFile("island.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultAegisQuestGame = Game(
    gameName = "aegisquest",
    nickName = "aegisquest",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.SPACE,
    saveFilePrefix = "aegisquest",
    title = "Space Station Aegis\nMulti Player",
    menuTitle = "Aegis Station",
    greeting = "Welcome to Space Station Aegis!",
    description = "Infiltrate the besieged Aegis Prime Space Station. Choose your faction, navigate dark decks, hack control terminals, and secure critical station modules to win the orbital war.",
    version = "1.0",
    about = "Space Station Aegis Quest\nSecure Aegis Prime Space Station!\nCreated in 2026.\n",
    startPlaces = listOf(1, 16, 31, 46, 61, 76, 86, 96),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("aegisquest.csv"),
    placesFile = DownloadableFile("aegisquestplaces.csv"),
    objectsFile = DownloadableFile("aegisquestobjects.csv"),
    goalsFile = DownloadableFile("aegisquestgoals.csv"),
    helpFile = DownloadableFile("aegisquest.md"),
    gameImage = DownloadableFile("aegisquest.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultAegisQuestGameSingle = Game(
    gameName = "aegisquestsingle",
    nickName = "aegisquestsingle",
    multiPlayer = false,
    gameGenre = GameGenre.SPACE,
    saveFilePrefix = "aegisquestsingle",
    menuTitle = "Aegis Station",
    title = "Space Station Aegis\nSingle Player",
    greeting = "Welcome to Space Station Aegis!",
    description = "Infiltrate the besieged Aegis Prime Space Station. Choose your faction, navigate dark decks, hack control terminals, and secure critical station modules to win the orbital war.",
    version = "1.0",
    about = "Space Station Aegis Quest\nSecure Aegis Prime Space Station!\nCreated in 2026.\n",
    startPlaces = listOf(1, 16, 31, 46, 61, 76, 86, 96),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("aegisquest.csv"),
    placesFile = DownloadableFile("aegisquestplaces.csv"),
    objectsFile = DownloadableFile("aegisquestobjects.csv"),
    goalsFile = DownloadableFile("aegisquestgoals.csv"),
    helpFile = DownloadableFile("aegisquest.md"),
    gameImage = DownloadableFile("aegisquest.png"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultSteamboatGame = Game(
    gameName = "steamboat",
    nickName = "steamboat",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "steamboat",
    title = "Steam Boat\nMulti Player",
    menuTitle = "Steam Boat",
    greeting = "Welcome aboard the Podunk Belle!",
    description = "All aboard the Podunk Belle! A 1928 river adventure: dodge grumpy Captain Pete, help Minnie, make music with the barnyard animals and travel between three boats on the muddy river.",
    version = "1.0",
    about = "Steam Boat\nA 1928 river adventure!\nCreated in 2026.\n",
    startPlaces = listOf(2, 5, 15, 22),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("steamboat.csv"),
    placesFile = DownloadableFile("steamboatplaces.csv"),
    objectsFile = DownloadableFile("steamboatobjects.csv"),
    goalsFile = DownloadableFile("steamboatgoals.csv"),
    helpFile = DownloadableFile("steamboat.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultSteamboatGameSingle = Game(
    gameName = "steamboatsingle",
    nickName = "steamboatsingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "steamboatsingle",
    title = "Steam Boat\nSingle Player",
    menuTitle = "Steam Boat",
    greeting = "Welcome aboard the Podunk Belle!",
    description = "All aboard the Podunk Belle! A 1928 river adventure: dodge grumpy Captain Pete, help Minnie, make music with the barnyard animals and travel between three boats on the muddy river.",
    version = "1.0",
    about = "Steam Boat\nA 1928 river adventure!\nCreated in 2026.\n",
    startPlaces = listOf(2, 5, 15, 22),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("steamboat.csv"),
    placesFile = DownloadableFile("steamboatplaces.csv"),
    objectsFile = DownloadableFile("steamboatobjects.csv"),
    goalsFile = DownloadableFile("steamboatgoals.csv"),
    helpFile = DownloadableFile("steamboat.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultPinocchioGame = Game(
    gameName = "pinocchio",
    nickName = "pinocchio",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "pinocchio",
    title = "Pinocchio\nMulti Player",
    menuTitle = "Pinocchio",
    greeting = "Welcome, little puppet! Gepetto is waiting for you.",
    description = "A wooden puppet's journey from Carlo Collodi's 1883 book: run from the Fox and the Cat, save Harlequin from Fire-Eater, escape the Land of Toys and rescue Gepetto from the Terrible Dogfish.",
    version = "1.0",
    about = "Pinocchio\nFrom the 1883 book by Carlo Collodi.\nCreated in 2026.\n",
    startPlaces = listOf(1, 5, 12, 26),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("pinocchio.csv"),
    placesFile = DownloadableFile("pinocchioplaces.csv"),
    objectsFile = DownloadableFile("pinocchioobjects.csv"),
    goalsFile = DownloadableFile("pinocchiogoals.csv"),
    helpFile = DownloadableFile("pinocchio.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultPinocchioGameSingle = Game(
    gameName = "pinocchiosingle",
    nickName = "pinocchiosingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "pinocchiosingle",
    title = "Pinocchio\nSingle Player",
    menuTitle = "Pinocchio",
    greeting = "Welcome, little puppet! Gepetto is waiting for you.",
    description = "A wooden puppet's journey from Carlo Collodi's 1883 book: run from the Fox and the Cat, save Harlequin from Fire-Eater, escape the Land of Toys and rescue Gepetto from the Terrible Dogfish.",
    version = "1.0",
    about = "Pinocchio\nFrom the 1883 book by Carlo Collodi.\nCreated in 2026.\n",
    startPlaces = listOf(1, 5, 12, 26),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("pinocchio.csv"),
    placesFile = DownloadableFile("pinocchioplaces.csv"),
    objectsFile = DownloadableFile("pinocchioobjects.csv"),
    goalsFile = DownloadableFile("pinocchiogoals.csv"),
    helpFile = DownloadableFile("pinocchio.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultPeterGame = Game(
    gameName = "peter",
    nickName = "peter",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "peter",
    title = "Peter and the Lost Boys\nMulti Player",
    menuTitle = "Peter and Lost Boys",
    greeting = "Second to the right, and straight on till morning!",
    description = "From J. M. Barrie's 1911 book: fly from a London nursery, sew on a lost shadow, save Tiger Lily, find a mother for the Lost Boys and beat Captain Hook on the Jolly Roger.",
    version = "1.0",
    about = "Peter and the Lost Boys\nFrom the 1911 book by J. M. Barrie.\nCreated in 2026.\n",
    startPlaces = listOf(1, 10, 20, 28),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("peter.csv"),
    placesFile = DownloadableFile("peterplaces.csv"),
    objectsFile = DownloadableFile("peterobjects.csv"),
    goalsFile = DownloadableFile("petergoals.csv"),
    helpFile = DownloadableFile("peter.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultPeterGameSingle = Game(
    gameName = "petersingle",
    nickName = "petersingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "petersingle",
    title = "Peter and the Lost Boys\nSingle Player",
    menuTitle = "Peter and Lost Boys",
    greeting = "Second to the right, and straight on till morning!",
    description = "From J. M. Barrie's 1911 book: fly from a London nursery, sew on a lost shadow, save Tiger Lily, find a mother for the Lost Boys and beat Captain Hook on the Jolly Roger.",
    version = "1.0",
    about = "Peter and the Lost Boys\nFrom the 1911 book by J. M. Barrie.\nCreated in 2026.\n",
    startPlaces = listOf(1, 10, 20, 28),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("peter.csv"),
    placesFile = DownloadableFile("peterplaces.csv"),
    objectsFile = DownloadableFile("peterobjects.csv"),
    goalsFile = DownloadableFile("petergoals.csv"),
    helpFile = DownloadableFile("peter.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultRobinHoodGame = Game(
    gameName = "robinhood",
    nickName = "robinhood",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "robinhood",
    title = "Robin Hood: Outlaws of Sherwood\nMulti Player",
    menuTitle = "Robin Hood",
    greeting = "Welcome to Sherwood Forest! Robin Hood waits at the Trysting Tree.",
    description = "From the old ballads and Howard Pyle's 1883 book: fight Little John on the log bridge, win the Sheriff's golden arrow, save Will Stutely from the gallows and win the King's pardon.",
    version = "1.0",
    about = "Robin Hood\nFrom the old ballads and the 1883 book by Howard Pyle.\nCreated in 2026.\n",
    startPlaces = listOf(1, 14, 21, 28),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("robinhood.csv"),
    placesFile = DownloadableFile("robinhoodplaces.csv"),
    objectsFile = DownloadableFile("robinhoodobjects.csv"),
    goalsFile = DownloadableFile("robinhoodgoals.csv"),
    helpFile = DownloadableFile("robinhood.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultRobinHoodGameSingle = Game(
    gameName = "robinhoodsingle",
    nickName = "robinhoodsingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "robinhoodsingle",
    title = "Robin Hood: Outlaws of Sherwood\nSingle Player",
    menuTitle = "Robin Hood",
    greeting = "Welcome to Sherwood Forest! Robin Hood waits at the Trysting Tree.",
    description = "From the old ballads and Howard Pyle's 1883 book: fight Little John on the log bridge, win the Sheriff's golden arrow, save Will Stutely from the gallows and win the King's pardon.",
    version = "1.0",
    about = "Robin Hood\nFrom the old ballads and the 1883 book by Howard Pyle.\nCreated in 2026.\n",
    startPlaces = listOf(1, 14, 21, 28),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("robinhood.csv"),
    placesFile = DownloadableFile("robinhoodplaces.csv"),
    objectsFile = DownloadableFile("robinhoodobjects.csv"),
    goalsFile = DownloadableFile("robinhoodgoals.csv"),
    helpFile = DownloadableFile("robinhood.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultWinnieGame = Game(
    gameName = "winnie",
    nickName = "winnie",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "winnie",
    title = "Winnie's Hunny\nMulti Player",
    menuTitle = "Winnie's Hunny",
    greeting = "Time for a little something!",
    description = "From A. A. Milne's books of 1926 and 1928: help Pooh fill his empty honey cupboard. Rescue Piglet from the flood, find the North Pole, give Eeyore a happy birthday and find out what Tiggers like.",
    version = "1.0",
    about = "Winnie's Hunny\nFrom the 1926 and 1928 books by A. A. Milne.\nCreated in 2026.\n",
    startPlaces = listOf(1, 11, 14, 21),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("winnie.csv"),
    placesFile = DownloadableFile("winnieplaces.csv"),
    objectsFile = DownloadableFile("winnieobjects.csv"),
    goalsFile = DownloadableFile("winniegoals.csv"),
    helpFile = DownloadableFile("winnie.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultWinnieGameSingle = Game(
    gameName = "winniesingle",
    nickName = "winniesingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "winniesingle",
    title = "Winnie's Hunny\nSingle Player",
    menuTitle = "Winnie's Hunny",
    greeting = "Time for a little something!",
    description = "From A. A. Milne's books of 1926 and 1928: help Pooh fill his empty honey cupboard. Rescue Piglet from the flood, find the North Pole, give Eeyore a happy birthday and find out what Tiggers like.",
    version = "1.0",
    about = "Winnie's Hunny\nFrom the 1926 and 1928 books by A. A. Milne.\nCreated in 2026.\n",
    startPlaces = listOf(1, 11, 14, 21),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("winnie.csv"),
    placesFile = DownloadableFile("winnieplaces.csv"),
    objectsFile = DownloadableFile("winnieobjects.csv"),
    goalsFile = DownloadableFile("winniegoals.csv"),
    helpFile = DownloadableFile("winnie.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultNutcrackerGame = Game(
    gameName = "nutcracker",
    nickName = "nutcracker",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "nutcracker",
    title = "Nutcracker and the Mouse King\nMulti Player",
    menuTitle = "Nut Cracker",
    greeting = "Merry Christmas! Mind the mice!",
    description = "From E. T. A. Hoffmann's book of 1816: help Marie and the Nutcracker beat the Mouse King with seven heads. Crack the nut Krakatuk, cross the Doll Kingdom and find out who the Nutcracker really is.",
    version = "1.0",
    about = "Nutcracker and the Mouse King\nFrom the 1816 book by E. T. A. Hoffmann.\nCreated in 2026.\n",
    startPlaces = listOf(1, 7, 11, 12),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("nutcracker.csv"),
    placesFile = DownloadableFile("nutcrackerplaces.csv"),
    objectsFile = DownloadableFile("nutcrackerobjects.csv"),
    goalsFile = DownloadableFile("nutcrackergoals.csv"),
    helpFile = DownloadableFile("nutcracker.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultNutcrackerGameSingle = Game(
    gameName = "nutcrackersingle",
    nickName = "nutcrackersingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "nutcrackersingle",
    title = "Nutcracker and the Mouse King\nSingle Player",
    menuTitle = "Nut Cracker",
    greeting = "Merry Christmas! Mind the mice!",
    description = "From E. T. A. Hoffmann's book of 1816: help Marie and the Nutcracker beat the Mouse King with seven heads. Crack the nut Krakatuk, cross the Doll Kingdom and find out who the Nutcracker really is.",
    version = "1.0",
    about = "Nutcracker and the Mouse King\nFrom the 1816 book by E. T. A. Hoffmann.\nCreated in 2026.\n",
    startPlaces = listOf(1, 7, 11, 12),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("nutcracker.csv"),
    placesFile = DownloadableFile("nutcrackerplaces.csv"),
    objectsFile = DownloadableFile("nutcrackerobjects.csv"),
    goalsFile = DownloadableFile("nutcrackergoals.csv"),
    helpFile = DownloadableFile("nutcracker.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultOzGame = Game(
    gameName = "oz",
    nickName = "oz",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "oz",
    title = "The Wonderful Wizard of Oz\nMulti Player",
    menuTitle = "OZ",
    greeting = "Hold on to Toto! The cyclone is coming!",
    description = "From L. Frank Baum's book of 1900: a cyclone carries Dorothy and Toto to the Land of Oz. Follow the road of yellow brick with the Scarecrow, the Tin Woodman and the Cowardly Lion, meet the great Wizard, and find a way home to Kansas.",
    version = "1.0",
    about = "The Wonderful Wizard of Oz\nFrom the 1900 book by L. Frank Baum.\nCreated in 2026.\n",
    startPlaces = listOf(1, 6, 7, 8),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("oz.csv"),
    placesFile = DownloadableFile("ozplaces.csv"),
    objectsFile = DownloadableFile("ozobjects.csv"),
    goalsFile = DownloadableFile("ozgoals.csv"),
    helpFile = DownloadableFile("oz.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultOzGameSingle = Game(
    gameName = "ozsingle",
    nickName = "ozsingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "ozsingle",
    title = "The Wonderful Wizard of Oz\nSingle Player",
    menuTitle = "OZ",
    greeting = "Hold on to Toto! The cyclone is coming!",
    description = "From L. Frank Baum's book of 1900: a cyclone carries Dorothy and Toto to the Land of Oz. Follow the road of yellow brick with the Scarecrow, the Tin Woodman and the Cowardly Lion, meet the great Wizard, and find a way home to Kansas.",
    version = "1.0",
    about = "The Wonderful Wizard of Oz\nFrom the 1900 book by L. Frank Baum.\nCreated in 2026.\n",
    startPlaces = listOf(1, 6, 7, 8),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("oz.csv"),
    placesFile = DownloadableFile("ozplaces.csv"),
    objectsFile = DownloadableFile("ozobjects.csv"),
    goalsFile = DownloadableFile("ozgoals.csv"),
    helpFile = DownloadableFile("oz.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultGulliverGame = Game(
    gameName = "gulliver",
    nickName = "gulliver",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "gulliver",
    title = "The Adventures of Gulliver\nMulti Player",
    menuTitle = "Gulliver",
    greeting = "Hoist the sails! A strange land is waiting!",
    description = "From Jonathan Swift's book of 1726: Lemuel Gulliver, a ship's surgeon, sails to Lilliput, where the people are six inches tall, to Brobdingnag, the land of the giants, to Laputa, the flying island, and to the country of the wise horses. Find your way home from each land, and bring back proof of your story.",
    version = "1.0",
    about = "The Adventures of Gulliver\nFrom the 1726 book by Jonathan Swift.\nCreated in 2026.\n",
    startPlaces = listOf(1, 2, 23, 36),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("gulliver.csv"),
    placesFile = DownloadableFile("gulliverplaces.csv"),
    objectsFile = DownloadableFile("gulliverobjects.csv"),
    goalsFile = DownloadableFile("gullivergoals.csv"),
    helpFile = DownloadableFile("gulliver.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultGulliverGameSingle = Game(
    gameName = "gulliversingle",
    nickName = "gulliversingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "gulliversingle",
    title = "The Adventures of Gulliver\nSingle Player",
    menuTitle = "Gulliver",
    greeting = "Hoist the sails! A strange land is waiting!",
    description = "From Jonathan Swift's book of 1726: Lemuel Gulliver, a ship's surgeon, sails to Lilliput, where the people are six inches tall, to Brobdingnag, the land of the giants, to Laputa, the flying island, and to the country of the wise horses. Find your way home from each land, and bring back proof of your story.",
    version = "1.0",
    about = "The Adventures of Gulliver\nFrom the 1726 book by Jonathan Swift.\nCreated in 2026.\n",
    startPlaces = listOf(1, 2, 23, 36),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("gulliver.csv"),
    placesFile = DownloadableFile("gulliverplaces.csv"),
    objectsFile = DownloadableFile("gulliverobjects.csv"),
    goalsFile = DownloadableFile("gullivergoals.csv"),
    helpFile = DownloadableFile("gulliver.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultAliceGame = Game(
    gameName = "alice",
    nickName = "alice",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "alice",
    title = "Alice's Adventures in Wonderland\nMulti Player",
    menuTitle = "Alice",
    greeting = "Curiouser and curiouser! A strange adventure is waiting!",
    description = "From Lewis Carroll's books of 1865 and 1871: Alice follows the White Rabbit down the rabbit hole into Wonderland, and on another day she steps through the looking-glass into a country that is a great game of chess. Help the strange people that you meet, bring back the stolen tarts, and become a Queen.",
    version = "1.0",
    about = "Alice's Adventures in Wonderland\nFrom the books of 1865 and 1871 by Lewis Carroll.\nCreated in 2026.\n",
    startPlaces = listOf(1, 5, 13, 30),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("alice.csv"),
    placesFile = DownloadableFile("aliceplaces.csv"),
    objectsFile = DownloadableFile("aliceobjects.csv"),
    goalsFile = DownloadableFile("alicegoals.csv"),
    helpFile = DownloadableFile("alice.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)

val defaultAliceGameSingle = Game(
    gameName = "alicesingle",
    nickName = "alicesingle",
    multiPlayer = false,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "alicesingle",
    title = "Alice's Adventures in Wonderland\nSingle Player",
    menuTitle = "Alice",
    greeting = "Curiouser and curiouser! A strange adventure is waiting!",
    description = "From Lewis Carroll's books of 1865 and 1871: Alice follows the White Rabbit down the rabbit hole into Wonderland, and on another day she steps through the looking-glass into a country that is a great game of chess. Help the strange people that you meet, bring back the stolen tarts, and become a Queen.",
    version = "1.0",
    about = "Alice's Adventures in Wonderland\nFrom the books of 1865 and 1871 by Lewis Carroll.\nCreated in 2026.\n",
    startPlaces = listOf(1, 5, 13, 30),
    maxObjects = 5,
    directions = defaultFunhouseDirections,
    directionColumns = 6,
    mainGameFile = DownloadableFile("alice.csv"),
    placesFile = DownloadableFile("aliceplaces.csv"),
    objectsFile = DownloadableFile("aliceobjects.csv"),
    goalsFile = DownloadableFile("alicegoals.csv"),
    helpFile = DownloadableFile("alice.md"),
    licenseFile = DownloadableFile("funhouselicense.txt"),
    composableTextGame = true,
    gameClass = GengameKotlin(),
    localGame = null,
)
