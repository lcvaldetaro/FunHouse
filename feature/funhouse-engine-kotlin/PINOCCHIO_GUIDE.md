# Pinocchio Game Guide & Map

Pinocchio is an adventure for the FunHouse engine. It is based only on the book *Le avventure di Pinocchio*
(1883) by Carlo Collodi, which is in the public domain. The game uses the spelling **Gepetto** (one P, two Ts).
It uses no names, looks or songs from the 1940 Disney film: the Talking Cricket (not Jiminy), the Fairy with
Turquoise Hair (not the Blue Fairy), the Fox and the Cat, Fire-Eater, the Terrible Dogfish (not a whale),
the Land of Toys, Candlewick and the Little Man.

The player is a wooden puppet carved by Gepetto. In the multi-player version, every player is one of Gepetto's
runaway puppets.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `pinocchio.csv` | Master file: title, file names, description, start places `1,5,12,26` |
| `pinocchioplaces.csv` | 44 places |
| `pinocchioobjects.csv` | 67 objects |
| `pinocchiogoals.csv` | 9 missions |
| `pinocchio.json` | Game descriptor |
| `pinocchio.md` | Player help |

Nicknames: `pinocchio` (multi player) and `pinocchiosingle` (single player). The menu icon is the
`pinocchio_marionette_badge` drawable.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/PinocchioGameTest.kt` checks the data files and plays every
mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames. `open door` needs an object with the
nickname `door` somewhere in the game (here: the theatre door, object 17), because the parser only knows object nicknames.

---

## Map


### The village (places 1-11)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In Gepetto's Little Room | e 3, out 3 | Start place. Items: suit, note. Mission 9 |
| 2 | In Master Cherry's Workshop | w 3, out 3 | Items: firewood |
| 3 | On the Village Street | s 4 (locked), n 5, w 1, e 2 | Items: egg |
| 4 | In the Village School | n 3, out 3 | Mission 6 |
| 5 | On the Village Square | s 3, n 6, w 10, e 11 | Start place. Items: ticket |
| 6 | In front of the Great Marionette Theatre | s 5, n 7 (locked) |  |
| 7 | In the Great Marionette Theatre | s 6, up 8 |  |
| 8 | On the Puppet Stage | e 9, down 7 |  |
| 9 | In Fire-Eater's Kitchen | w 8 | Items: coins. Mission 5 |
| 10 | In the Old-Clothes Shop | e 5, out 5 | Items: book, coat |
| 11 | At the Town Gate | n 39, w 5, e 12 |  |

### The road, the forest and Catchfools (places 12-25)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 12 | On the Country Road | s 14, n 19, w 11, e 13, se 26 | Start place |
| 13 | In the Red Crayfish Inn | w 12, out 12 | Items: lantern, salt |
| 14 | In the Dark Forest | s 15, n 12 | Dark: lantern |
| 15 | In the Deep Forest | s 17, n 14, e 16 | Dark: lantern |
| 16 | At the Big Oak | w 15 | Dark: lantern |
| 17 | Outside the Little White House | n 15, in 18 (locked) |  |
| 18 | In the Fairy's House | out 17 |  |
| 19 | On the Road to Catchfools | s 12, n 20 | Items: pebbles |
| 20 | In the Town of Catchfools | s 19, n 21, w 23, e 22 |  |
| 21 | On the Field of Miracles | s 20 | Mission 3 |
| 22 | In the Gorilla's Courthouse | w 20, down 44 |  |
| 23 | In the Vineyard | s 24, e 20 | Items: lettuce, stone |
| 24 | In the Farmyard | n 23, e 25 | Items: collar |
| 25 | In the Henhouse | w 24, out 24 | Dark: lantern. Mission 7 |

### The sea (places 26-34)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 26 | On the Seashore | s 28, n 27, e 29, nw 12 | Start place |
| 27 | In the Straw Hut | s 26, out 26 | Items: mug |
| 28 | At Farmer Giangio's Water Wheel | n 26 | Mission 1 |
| 29 | On the Cliff | w 26, down 30 |  |
| 30 | On the Open Sea | e 31, up 29, in 35 |  |
| 31 | On the Beach of the Island of Busy Bees | n 32, w 30, e 34 | Items: jug |
| 32 | In the Village of Busy Bees | s 31, n 33 | Items: pennies |
| 33 | At the Island Fountain | s 32 | Mission 8 |
| 34 | In the Green Fisherman's Cave | w 31, out 31 | Items: pan |

### Inside the Terrible Dogfish (places 35-38)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 35 | In the Mouth of the Terrible Dogfish | s 36, out 30 | Mission 2 |
| 36 | In the Throat of the Dogfish | s 37, n 35 | Dark: candle |
| 37 | In the Stomach of the Dogfish | n 36, e 38 | Items: candle |
| 38 | In the Swallowed Merchant Ship | w 37 | Dark: candle. Items: biscuits |

### The Land of Toys (places 39-43)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 39 | At the Midnight Crossroads | s 11, n 40 |  |
| 40 | In the Land of Toys | s 39, n 42, w 43, e 41 |  |
| 41 | On Toy Street | w 40 |  |
| 42 | In the Donkey Stable | s 40 | Mission 4 |
| 43 | In the Circus Ring | e 40 | Items: oats |

### Catchfools Jail (places 44-44)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 44 | In the Catchfools Jail | up 22 |  |

---

## Missions

| # | Mission | Place | Command | Items | Ends game | Points |
| :- | :--- | :--- | :--- | :--- | :- | :- |
| 1 | become a real boy | 28 | `start wheel` | mug, pennies | Yes | 400 |
| 2 | rescue Gepetto from the Terrible Dogfish | 35 | `start tunny` | candle, biscuits | Yes | 400 |
| 3 | outwit the Fox and the Cat on the Field of Miracles | 21 | `start hole` | pebbles, salt | Yes | 350 |
| 4 | lead the donkey boys out of the Land of Toys | 42 | `start cart` | book, oats | Yes | 350 |
| 5 | save Harlequin from Fire-Eater's fire | 9 | `start fire` | firewood | No | 150 |
| 6 | go to school like a good boy | 4 | `start bell` | book, suit | No | 100 |
| 7 | guard the farmer's henhouse from the weasels | 25 | `start hatch` | stone, collar | No | 150 |
| 8 | carry the water jug for the good little woman | 33 | `start fountain` | jug | No | 100 |
| 9 | cook an egg on Gepetto's brazier | 1 | `start brazier` | egg, pan | No | 100 |

**Locked doors:** place 3 to 4 (school) opens with the spelling book, place 6 to 7 (theatre) with the ticket and
place 17 to 18 (the Fairy's house) with the lettuce leaf.

**Bonus drops (+50 each):** Gepetto's coat at Gepetto's table (place 37) and Fire-Eater's five gold coins in
Gepetto's Little Room (place 1).

---

## Walkthroughs

All walkthroughs start on the Village Square (place 5). The tests walk there first from the random start place.

| # | Commands |
| :- | :--- |
| 1 | e, e, se, n, get mug, s, e, down, e, n, get pennies, s, w, up, w, s, start wheel |
| 2 | e, e, se, e, down, in, s, s, get candle, e, turn candle, get biscuits, w, n, n, start tunny |
| 3 | e, e, e, get salt, w, n, get pebbles, n, n, start hole |
| 4 | w, get book, e, e, n, n, w, get oats, e, n, start cart |
| 5 | s, e, get firewood, w, n, get ticket, n, open door, n, up, e, start fire |
| 6 | w, get book, e, s, w, get suit, e, open door, s, start bell |
| 7 | e, e, e, get lantern, w, n, n, w, get stone, s, get collar, e, turn lantern, start hatch |
| 8 | e, e, se, e, down, e, get jug, n, n, start fountain |
| 9 | s, get egg, n, e, e, se, e, down, e, e, get pan, w, w, up, w, nw, w, w, s, w, start brazier |
