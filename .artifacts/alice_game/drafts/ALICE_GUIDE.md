# Alice's Adventures in Wonderland Game Guide & Map

Alice's Adventures in Wonderland is an adventure for the FunHouse engine. It is based only on Lewis Carroll's books
*Alice's Adventures in Wonderland* (1865) and *Through the Looking-Glass, and What Alice Found There* (1871), which are
in the public domain. The game uses the books' characters and places: **Alice**, her sister, **Dinah** the cat and the
kittens **Kitty** and **Snowdrop**; the rabbit hole, the **White Rabbit**, the hall of doors, the pool of tears, the
**Dodo** and the Caucus-race, **Bill the Lizard**, the puppy, the **Caterpillar**, the **Pigeon**, the **Duchess**, the
Cook and the baby, the **Cheshire Cat**, the **March Hare**, the **Hatter** and the **Dormouse**, the gardeners **Two**,
**Five** and **Seven**, the **Queen** and **King of Hearts**, the croquet game, the **Gryphon**, the **Mock Turtle**,
the **Knave of Hearts** and the trial; Looking-Glass House, the live flowers, the **Red Queen**, the railway carriage,
the **Gnat**, the **Fawn**, **Tweedledum** and **Tweedledee**, the **White Queen**, the **Sheep**, **Humpty Dumpty**,
the **Lion** and the **Unicorn**, the **White Knight** and the **Red Knight**, and Queen Alice's feast. The game uses
nothing from later versions: nothing from the Disney film (no songs, no Doorknob, no "Mad Hatter" name, no blue dress),
nothing from the Tim Burton films ("Underland" and its names) and nothing from the video games.

The softer changes (agent default, open for the owner): the Caterpillar has no hookah; the Duchess's rough lullaby is
left out; the Queen shouts "Off with her head!", but nobody is ever executed; the Walrus and the Carpenter are not used.
Both endings keep the books' own waking: on the riverbank, and in the armchair with Kitty.

The player is Alice. In the multi-player version, every player is an Alice in the same world.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `alice.csv` | Master file: title, file names, description, start places `1,5,13,30` |
| `aliceplaces.csv` | 44 places |
| `aliceobjects.csv` | 80 objects |
| `alicegoals.csv` | 15 missions |
| `alice.json` | Game descriptor |
| `alice.md` | Player help |

Nicknames: `alice` (multi player) and `alicesingle` (single player). The menu label (`menuTitle`) is "Alice".
The owner makes the menu icon. Until it is mapped in `GameImageMapper.kt`, the game shows the default FunHouse icon.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/AliceGameTest.kt` checks the data files, checks that no
words from later versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **Home is the hub.** From the Riverbank (1), the meadow (2) leads `down` the rabbit hole into Wonderland, and the
  house (3-6) leads to the drawing room and its looking-glass. Every place has a way back to the Riverbank.
- **Shut ways (3):** the Long Hall of Doors (8) `e` to the Lovely Garden (21): carry the tiny key (object 15, in the
  hall) and type `open door`. The Drawing Room (5) `in` to the Looking-Glass Room (28): carry Kitty (object 10, in the
  Kitchen) and type `open mirror`. The Eighth Square (43) `in` to Queen Alice's Feast (44): carry the crown (object 77,
  on the Eighth Square) and type `open archway`. Each way opens for all players.
- **Dark places:** the Rabbit Hole (7) and the Sheep's Little Shop (36). Both need the candle (object 1, in the
  Kitchen): `turn candle`. You can walk through the dark Rabbit Hole, but you cannot see or take anything in it.
- **Two missions end the game** (1-2), one for each book: the stolen tarts go back to the Court of Justice, and Alice
  becomes Queen at the feast. The other thirteen give points.
- **Start places** are the Riverbank (1), the Drawing Room (5), the Caterpillar's Mushroom (13) and the Garden of Live
  Flowers (30). None of the routes from them to the Riverbank needs an item.

---

## Map

### Home (places 1, 2, 3, 4, 5, 6)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | On the Riverbank | n 2, e 3 | Start place |
| 2 | In the Meadow by the Hedge | s 1, down 7 |  |
| 3 | On the Garden Path | w 1, n 4 | Items: wool |
| 4 | In the Hall of the House | s 3, e 5, w 6 | Items: comfits |
| 5 | In the Drawing Room | w 4, in 28 (locked) | Start place. Mission 3 |
| 6 | In the Kitchen | e 4 | Items: candle, kitty |

### Down the Rabbit Hole (places 7, 8, 9, 10, 11, 12, 13, 14)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 7 | In the Rabbit Hole | up 2, down 8 | Dark (`candle`). Items: marmalade |
| 8 | In the Long Hall of Doors | up 7, w 9, e 21 (locked) | Items: key. Mission 4 |
| 9 | In the Pool of Tears | e 8, s 10 |  |
| 10 | On the Shore of the Caucus-Race | n 9, w 11 | Items: thimble. Mission 5 |
| 11 | In the White Rabbit's House | e 10, n 12 | Items: gloves, fan |
| 12 | In the Wood of the Giant Puppy | s 11, n 13 |  |
| 13 | At the Caterpillar's Mushroom | s 12, n 14 | Start place |
| 14 | Under the Pigeon's Tree | s 13, e 15 |  |

### The Duchess and the Tea Party (places 15, 16, 17, 18, 19, 20)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 15 | At the Duchess's Door | w 14, in 16, e 17 |  |
| 16 | In the Duchess's Kitchen | out 15 | Items: baby, butter |
| 17 | On the Path through the Wood | w 15, n 18, e 19 | Mission 6 |
| 18 | Under the Cheshire Cat's Tree | s 17 | Items: watch |
| 19 | At the March Hare's Tea Table | w 17, e 20 | Mission 7 |
| 20 | At the Tree with a Door | w 19, in 8 |  |

### The Queen's Garden and Court (places 21, 22, 23, 24, 25, 26, 27)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 21 | In the Lovely Garden | w 8, e 22, n 23 | Items: tarts, paint |
| 22 | By the White Rose Tree | w 21 | Mission 8 |
| 23 | On the Croquet Ground | s 21, n 24, e 25 | Mission 9 |
| 24 | On the Path to the Sea | s 23, n 26 | Items: paintbrush, hedgehog |
| 25 | In the Court of Justice | w 23 | Mission 1 |
| 26 | At the Gryphon's Rock | s 24, e 27 | Items: flamingo |
| 27 | On the Mock Turtle's Shore | w 26 |  |

### Looking-Glass House (places 28, 29, 30, 31)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 28 | In the Looking-Glass Room | out 5, down 29 | Items: poem |
| 29 | On the Looking-Glass Stairs | up 28, out 30 | Items: ticket |
| 30 | In the Garden of Live Flowers | in 29, n 31 | Start place |
| 31 | On the Hill above the Chessboard | s 30, e 32 |  |

### The Chessboard (places 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 32 | In the Railway Carriage | w 31, e 33 | Mission 10 |
| 33 | In the Wood Where Things Have No Names | w 32, e 34 | Items: rattle |
| 34 | In the Wood of Tweedledum and Tweedledee | w 33, e 35 | Items: shawl. Mission 11 |
| 35 | In the White Queen's Wood | w 34, in 36, e 37 | Mission 12 |
| 36 | In the Sheep's Little Shop | out 35 | Dark (`candle`). Items: hairbrush, knife |
| 37 | On the River of Rushes | w 35, e 38 |  |
| 38 | At Humpty Dumpty's Wall | w 37, e 39 | Items: cake. Mission 13 |
| 39 | In the Town of the Lion and the Unicorn | w 38, e 40 | Mission 14 |
| 40 | In the White Knight's Wood | w 39, s 41, e 42 | Mission 15 |
| 41 | In the Red Knight's Clearing | n 40 | Items: box |
| 42 | At the Last Brook | w 40, e 43 |  |
| 43 | On the Eighth Square | w 42, in 44 (locked) | Items: crown |
| 44 | At Queen Alice's Feast | out 43 | Mission 2 |

---

## Missions

| # | Mission | Room | Command | Items | Ends game | Points |
| :- | :--- | :- | :--- | :--- | :- | :- |
| 1 | bring the stolen tarts back to the court | 25 | `start king` | tarts | Yes | 400 |
| 2 | become Queen Alice at the feast | 44 | `start queens` | crown | Yes | 400 |
| 3 | wind up Kitty's ball of wool | 5 | `start armchair` | wool | No | 100 |
| 4 | find the White Rabbit's gloves and fan | 8 | `start rabbit` | gloves, fan | No | 150 |
| 5 | give prizes to everybody in the Caucus-race | 10 | `start dodo` | comfits | No | 100 |
| 6 | carry the Duchess's baby into the wood | 17 | `start clearing` | baby | No | 100 |
| 7 | mend the Hatter's watch | 19 | `start hatter` | watch, butter | No | 150 |
| 8 | paint the white roses red | 22 | `start gardeners` | paint, paintbrush | No | 150 |
| 9 | play croquet with the Queen of Hearts | 23 | `start queen` | flamingo, hedgehog | No | 150 |
| 10 | show a ticket to the Guard | 32 | `start guard` | ticket | No | 100 |
| 11 | bring Tweedledum his new rattle | 34 | `start tweedles` | rattle | No | 100 |
| 12 | help the White Queen with her shawl and her hair | 35 | `start whitequeen` | shawl, hairbrush | No | 150 |
| 13 | ask Humpty Dumpty what the poem means | 38 | `start humpty` | poem | No | 100 |
| 14 | cut the plum-cake for the Lion and the Unicorn | 39 | `start lion` | cake, knife | No | 150 |
| 15 | find the White Knight's little box | 40 | `start knight` | box | No | 100 |

**Bonus drops (+50 each):** an empty jar of orange marmalade (`marmalade`, from place 7), a silver thimble (`thimble`, from place 10), each dropped in the Hall of the House (place 4).

---

## Walkthroughs

All walkthroughs start on the Riverbank (place 1). The tests walk there first from the random start place, with no `get` on the way: from 5 `w, s, w`; from 13 `s, s, e, n, e, up, up, s`; from 30 `in, up, out, w, s, w`.

| # | Commands |
| :- | :--- |
| 1 | n, down, down, get key, open door, e, get tarts, n, e, start king |
| 2 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, e, e, e, e, e, e, get crown, open archway, in, start queens |
| 3 | e, get wool, n, e, start armchair |
| 4 | n, down, down, w, s, w, get gloves, get fan, e, n, e, start rabbit |
| 5 | e, n, get comfits, s, w, n, down, down, w, s, start dodo |
| 6 | n, down, down, w, s, w, n, n, n, e, in, get baby, out, e, start clearing |
| 7 | n, down, down, w, s, w, n, n, n, e, in, get butter, out, e, n, get watch, s, e, start hatter |
| 8 | n, down, down, get key, open door, e, get paint, n, n, get paintbrush, s, s, e, start gardeners |
| 9 | n, down, down, get key, open door, e, n, n, get hedgehog, n, get flamingo, s, s, start queen |
| 10 | e, n, w, get kitty, e, e, open mirror, in, down, get ticket, out, n, e, start guard |
| 11 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, get rattle, e, start tweedles |
| 12 | e, n, w, get candle, get kitty, e, e, open mirror, in, down, out, n, e, e, e, get shawl, e, in, turn candle, get hairbrush, out, start whitequeen |
| 13 | e, n, w, get kitty, e, e, open mirror, in, get poem, down, out, n, e, e, e, e, e, e, start humpty |
| 14 | e, n, w, get candle, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, in, turn candle, get knife, out, e, e, get cake, e, start lion |
| 15 | e, n, w, get kitty, e, e, open mirror, in, down, out, n, e, e, e, e, e, e, e, e, s, get box, n, start knight |
| Bonus: marmalade bonus | e, n, w, get candle, e, s, w, n, down, turn candle, get marmalade, up, s, e, n, drop marmalade |
| Bonus: thimble bonus | n, down, down, w, s, get thimble, n, e, up, up, s, e, n, drop thimble |
