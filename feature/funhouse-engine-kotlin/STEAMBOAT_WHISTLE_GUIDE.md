# Steamboat Whistle Game Guide & Map

Steamboat Whistle is a 1928 river adventure for the FunHouse engine. The player is a deckhand mouse on the
paddle steamer **Podunk Belle**. Captain **Pete** and **Minnie** come from the public-domain 1928 cartoon
"Steamboat Willie". The game does not use the names "Mickey Mouse" or "Steamboat Willie" for the player or the title.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `steamboat.csv` | Master file: title, file names, description, start places `2,5,15,22` |
| `steamboatplaces.csv` | 44 places |
| `steamboatobjects.csv` | 43 objects |
| `steamboatgoals.csv` | 9 missions |
| `steamboat.json` | Game descriptor |
| `steamboat.md` | Player help |

Nicknames: `steamboat` (multi player) and `steamboatsingle` (single player). The menu icon is the existing
`steamboat_willie` drawable (also used by the slot machine).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/SteamboatGameTest.kt` checks the data files and plays every
mission below from start to end.

---

## Design rules (engine limits)

* **All missions use `start`.** The engine matches a goal by room for `start` goals and by object number for
  `get`/`drop` goals, and it uses the type of the player's *own* goal to choose. Mixed goal types can trigger the wrong
  goal. With `start` only, every goal is matched by room.
* **One mission per room.** The engine uses the first goal whose room matches.
* A `get` or `drop` in a mission room also checks that mission. If the player carries the needed items, the mission
  completes; if not, the mission's error text shows as a hint.
* Mission points repeat if the player starts the same object again (engine behavior for all games).
* Objects are numbered 1..43 with no gaps (the engine loops over `1..objects.size`). Nicknames are unique and are not
  parser words.
* Place names carry their preposition ("in the Galley"), so the engine prints "You are in the Galley".
* Dark places name a light object in the "Object Dependency" column. `turn` works only in such a place.
* A locked exit is a negative number. The player opens it with `open door` while carrying the object whose
  "Place to drop/open" is the locked room.
* Pete, Minnie and the animals are fixed objects: the engine has no moving or talking characters.

---

## Map

### Podunk Belle (paddle steamer, places 1-21)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | Pilot House | down 2 | Ship's wheel (mission 3), Captain Pete |
| 2 | Texas Deck | up 1, n 3, e 4 (locked), s 5, down 6 | Cabin door. Start place |
| 3 | Whistle Platform | s 2 | Steam whistle (mission 5) |
| 4 | Captain Pete's Cabin | w 2 | Opened by the brass key. Cap, logbook |
| 5 | Crew Quarters | n 2 | Lantern. Start place |
| 6 | Grand Saloon | up 2, n 7, s 8, w 9, e 10, down 11 | |
| 7 | Forward Promenade | s 6, down 12 | |
| 8 | Staterooms | n 6 | Minnie's ukulele |
| 9 | Purser's Office | e 6 | Showboat ticket |
| 10 | Ladies' Parlor | w 6 | Piano roll |
| 11 | Main Deck, midships | up 6, n 12, s 14, e 15, down 17 | |
| 12 | Foredeck | s 11, up 7, down 13, w 22 | Cargo crane (mission 1) |
| 13 | Cargo Hold | up 12 | **Dark** (lantern). Mailbag |
| 14 | Animal Pens | n 11, s 21 | Goat (mission 2), cat |
| 15 | Galley | w 11, s 16 | Stove (mission 7), parrot, brass key. Start place |
| 16 | Pantry | n 15 | **Dark** (lantern). Potatoes |
| 17 | Boiler Room | up 11, s 18, e 19 | **Dark** (lantern). Furnace (mission 8) |
| 18 | Engine Room | n 17, s 20 | Oil can |
| 19 | Coal Bunker | w 17 | **Dark** (lantern). Coal, Pete's gold watch |
| 20 | Paddle-Wheel Housing | n 18, up 21 | |
| 21 | Fantail | n 14, down 20, in 34 | Ducks. Rowboat |

### Podunk Landing (places 22-27)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 22 | Podunk Landing | e 12, w 23, s 24, n 28 | Sign. Start place |
| 23 | Main Street | e 22, n 25, s 26, w 27 | |
| 24 | Riverbank Path | n 22 | Minnie, Minnie's note |
| 25 | General Store | s 23 | Bellows, belly sling |
| 26 | Post and Telegraph Office | n 23 | Telegraph (mission 9). Drop the mailbag here: 50 points |
| 27 | Feed and Seed Shed | e 23 | Hay |

### Ol' Mudcat (cattle barge, places 28-33)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 28 | Barge deck | s 22, n 29, e 30, w 33, up 31, down 32 | |
| 29 | Cow Stall | s 28 | Winch (mission 6), skinny cow |
| 30 | Pig Pen | w 28 | Nickel, piglets |
| 31 | Hay Loft | down 28 | Sheet music |
| 32 | Barge Hold | up 28 | **Dark** (lantern). Cargo hook |
| 33 | Bargeman's Shack | e 28 | Phonograph crank, paring knife |

### The river (places 34-37)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 34 | Rowboat | out 21, up 21, s 35 | |
| 35 | Midstream | n 34, s 36 | |
| 36 | Sandbar | n 35, s 37 | |
| 37 | Catfish Bend Dock | n 36, e 38 (locked) | River chart, poster. The ticket opens the gangway |

### Calliope Queen (showboat, places 38-44)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 38 | Showboat Gangway | w 37, n 39 | |
| 39 | Theatre Hall | s 38, n 41, e 40 | |
| 40 | Box Office | w 39 | Candle |
| 41 | Stage | s 39, n 42 | |
| 42 | Backstage Wings | s 41, e 43, up 44 (locked) | **Dark** (candle). The stage pass opens the ladder |
| 43 | Dressing Room | w 42 | Stage pass |
| 44 | Calliope Deck | down 42 | Steam calliope (mission 4) |

---

## Missions

The engine gives each player one mission at random. Missions 1-4 end the game.

| # | Mission | Place | Command | Carry | Ends game | Points (owner / other player) |
| :- | :--- | :--- | :--- | :--- | :- | :- |
| 1 | Hoist Minnie aboard | Foredeck (12) | `start crane` | cargo hook (13), oil can (14) | Yes | 350 / 60 |
| 2 | Barnyard Jamboree | Animal Pens (14) | `start goat` | sheet music (17), crank (18) | Yes | 400 / 70 |
| 3 | Captain for a day | Pilot House (1) | `start wheel` | Pete's cap (3), river chart (5) | Yes | 350 / 60 |
| 4 | Showboat star | Calliope Deck (44) | `start calliope` | ukulele (10), piano roll (11) | Yes | 400 / 70 |
| 5 | Blow the whistle | Whistle Platform (3) | `start whistle` | oil can (14) | No | 100 / 20 |
| 6 | Load the skinny cow | Cow Stall (29) | `start winch` | hay (28), belly sling (29) | No | 150 / 30 |
| 7 | Peel the potatoes | Galley (15) | `start stove` | potatoes (21), paring knife (22) | No | 100 / 20 |
| 8 | Stoke the boilers | Boiler Room (17) | `start furnace` | coal (24), bellows (25) | No | 150 / 30 |
| 9 | Telegraph Minnie's message | Post Office (26) | `start telegraph` | Minnie's note (32), nickel (33) | No | 100 / 20 |

Bonus points: drop **Pete's gold watch** (42) in Pete's cabin (4), and drop the **mailbag** (43) in the post office (26).
Each gives 50 saved points.

## Walkthroughs (from the Texas Deck, place 2)

1. **Hoist Minnie:** `s`, `get lantern`, `n`, `down`, `down`, `down`, `s`, `get oilcan`, `n`, `up`, `n`, `w`, `n`,
   `down`, `turn lantern`, `get hook`, `up`, `s`, `e`, `start crane`.
2. **Barnyard Jamboree:** `down`, `down`, `n`, `w`, `n`, `up`, `get music`, `down`, `w`, `get crank`, `e`, `s`, `e`,
   `s`, `s`, `start goat`.
3. **Captain for a day:** `down`, `down`, `e`, `get key`, `w`, `up`, `up`, `open door`, `e`, `get cap`, `w`, `down`,
   `down`, `s`, `s`, `in`, `s`, `s`, `s`, `get chart`, `n`, `n`, `n`, `out`, `n`, `n`, `up`, `up`, `up`, `start wheel`.
4. **Showboat star:** `down`, `w`, `get ticket`, `e`, `s`, `get ukulele`, `n`, `e`, `get roll`, `w`, `down`, `s`, `s`,
   `in`, `s`, `s`, `s`, `open door`, `e`, `n`, `e`, `get candle`, `w`, `n`, `n`, `turn candle`, `e`, `get pass`, `w`,
   `open door`, `up`, `start calliope`. (This route fills all 5 carrying places.)
5. **Blow the whistle:** `down`, `down`, `down`, `s`, `get oilcan`, `n`, `up`, `up`, `up`, `n`, `start whistle`.
6. **Load the cow:** `down`, `down`, `n`, `w`, `w`, `w`, `get hay`, `e`, `n`, `get sling`, `s`, `e`, `n`, `n`,
   `start winch`.
7. **Peel the potatoes:** `down`, `down`, `n`, `w`, `n`, `w`, `get knife`, `e`, `s`, `e`, `s`, `e`, `s`,
   `get potatoes`, `n`, `start stove`.
8. **Stoke the boilers:** `down`, `down`, `n`, `w`, `w`, `n`, `get bellows`, `s`, `e`, `e`, `s`, `down`, `e`,
   `get coal`, `w`, `start furnace`.
9. **Telegraph Minnie:** `down`, `down`, `n`, `w`, `s`, `get note`, `n`, `n`, `e`, `get nickel`, `w`, `s`, `w`, `s`,
   `start telegraph`.

From the other start places, first go to the Texas Deck: from the Crew Quarters `n`; from the Galley `w`, `up`, `up`;
from Podunk Landing `e`, `s`, `up`, `up`.

## Changing the game

Every row must have the correct number of columns (places 20, objects 14, goals 15): the loader skips shorter rows
and reads longer rows from the wrong columns. Quote text that contains commas, keep each row on one line, and do not
use `%`. After a change, run `SteamboatGameTest`.
