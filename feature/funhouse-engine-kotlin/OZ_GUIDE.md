# The Wonderful Wizard of Oz Game Guide & Map

The Wonderful Wizard of Oz is an adventure for the FunHouse engine. It is based only on the book
*The Wonderful Wizard of Oz* (1900) by L. Frank Baum, which is in the public domain. The game uses the book's
characters and places: **Dorothy**, **Toto**, **Aunt Em** and **Uncle Henry**, the **silver shoes**, the **Good Witch of
the North** (who has no name in the book), **Boq**, the **Scarecrow**, the **Tin Woodman**, the **Cowardly Lion**, the
**Kalidahs**, the **Stork**, the **Queen of the Field Mice**, the **Guardian of the Gates**, the **Soldier with the
Green Whiskers**, **Jellia Jamb**, **Oz, the Great and Terrible**, the **Wicked Witch of the West** (one eye, an
umbrella, afraid of water and of the dark), the **Winkies**, the **Golden Cap** and the **Winged Monkeys**, the
**Dainty China Country**, the **Hammer-Heads**, the **Quadlings** and **Glinda**, the Good Witch of the **South**. The
game uses nothing from the 1939 film or later versions: no ruby slippers, no green-skinned witch, no songs, no
"dream" ending, nothing from *Wicked* or *The Wiz*.

The player is Dorothy. In the multi-player version, every player is a Dorothy in the same Land of Oz.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `oz.csv` | Master file: title, file names, description, start places `1,6,7,8` |
| `ozplaces.csv` | 43 places |
| `ozobjects.csv` | 67 objects |
| `ozgoals.csv` | 10 missions |
| `oz.json` | Game descriptor |
| `oz.md` | Player help |

Nicknames: `oz` (multi player) and `ozsingle` (single player). The menu label (`menuTitle`) is "OZ". The menu icon is the
`wizard_of_oz_tin_man` drawable (`wizard_of_oz_tin_man.png`, an original Tin Woodman toy figure made for the owner).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/OzGameTest.kt` checks the data files, checks that no words
from the film or other versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **The cyclone:** from the Farmhouse (1) `up` goes into the House in the Cyclone (5), and `down` from there lands in
  the Munchkin Field (6). It is one way. The only way back to Kansas is the silver shoes (below).
- **Shut ways (3):** the Gate of the Emerald City (20) `n` to the Green Street (21): carry the green spectacles
  (object 33, at the gate) and type `open gate`. The Hill of the Hammer-Heads (41) `s` to the Country of the
  Quadlings (42): carry the Golden Cap (object 51) and type `open path`. Glinda's Throne Room (43) `up` to the
  Farmyard in Kansas (2): carry the silver shoes (object 8) and type `open shoes`. Each way opens for all players.
- **Dark places:** the Cyclone Cellar (3) needs Uncle Henry's lantern (object 1, in the Farmhouse): `turn lantern`.
  The Witch's Dungeon (31) and the Witch's Tower Room (32) need the Winkie candle (object 54, in the Tinsmiths'
  Workshop): `turn candle`, once.
- **The Raft in the River (16)** is a loop: n, s, nw and sw go back to the raft itself; out goes back to the bank and
  w goes on to the Stork's Bank.
- **Two ways home:** mission 1 (the Farmyard, `start auntem`, Toto and the silver shoes) is the book's ending.
  Mission 2 (the Balloon Square, `start balloon`, Toto and the green silk) changes the tale: in the book Dorothy
  misses the balloon.
- **The Witch (mission 3)** is the softer version (owner decision): the water washes away her magic, she shrinks and
  blows away under her umbrella. She does not melt.
- **Four missions end the game** (1-4). The other six give points.

---

## Map

### Kansas (places 1, 2, 3, 4, 5)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In the Farmhouse | out 2, e 2, down 3, up 5 | Start place. Items: lantern |
| 2 | In the Farmyard | in 1, w 1, n 4 | Mission 1 |
| 3 | In the Cyclone Cellar | up 1 | Dark (`lantern`) |
| 4 | On the Grey Prairie | s 2 |  |
| 5 | In the House in the Cyclone | down 6 |  |

### The Country of the Munchkins (places 6, 7, 8, 9, 10, 11, 12)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 6 | In the Munchkin Field | w 8, e 7 | Start place. Items: shoes, toto |
| 7 | In Boq's Blue House | w 6 | Start place. Items: bran |
| 8 | At the Crossroads | e 6, n 9, w 10 | Start place |
| 9 | In the Cornfield | s 8 |  |
| 10 | In the Tin Woodman's Clearing | e 8, n 11, w 12 | Mission 5 |
| 11 | In the Woodman's Cottage | s 10 | Items: oilcan |
| 12 | In the Great Forest | e 10, w 13 |  |

### The road to the Emerald City (places 13, 14, 15, 16, 17, 18, 19)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 13 | At the Kalidahs' Ditch | e 12, w 14 |  |
| 14 | On the Tree Bridge | e 13, w 15 |  |
| 15 | On the Bank of the River | e 14, in 16 |  |
| 16 | On the Raft in the River | out 15, w 17, n 16, s 16, nw 16, sw 16 |  |
| 17 | On the Stork's Bank | e 16, w 18 |  |
| 18 | In the Deadly Poppy Field | e 17, s 19, w 20 | Mission 6 |
| 19 | In the Field Mice Meadow | n 18 | Items: truck |

### The Emerald City (places 20, 21, 22, 23, 24, 25, 26, 27)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 20 | At the Gate of the Emerald City | e 18, n 21 (locked), s 36 | Items: spectacles |
| 21 | In the Green Street | s 20, n 22, e 26, w 27 | Items: emerald |
| 22 | In the Palace Hall | s 21, e 23, n 24 |  |
| 23 | In Jellia Jamb's Sewing Room | w 22 | Items: heart, glue |
| 24 | In the Throne Room | s 22, in 25 | Mission 8 |
| 25 | Behind the Screen | out 24 | Mission 7 |
| 26 | In the Green Market | w 21 | Items: silk, lemonade |
| 27 | In the Balloon Square | e 21, w 28 | Mission 2 |

### The Country of the Winkies (places 28, 29, 30, 31, 32, 33, 34, 35)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 28 | On the Plain of the Winkies | e 27, w 29, s 33 | Items: straw |
| 29 | At the Gate of the Witch's Castle | e 28, in 30, n 35 | Items: bucket |
| 30 | In the Witch's Kitchen | out 29, down 31, up 32 | Mission 3 |
| 31 | In the Witch's Dungeon | up 30 | Dark (`candle`) |
| 32 | In the Witch's Tower Room | down 30 | Dark (`candle`). Items: cap |
| 33 | In the Tinsmiths' Workshop | n 28, w 34 | Items: candle, bracelet |
| 34 | Under the Tall Tree | e 33 | Mission 9 |
| 35 | On the Hill of the Winged Monkeys | s 29 |  |

### The road to the South (places 36, 37, 38, 39, 40, 41, 42, 43)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 36 | In the Forest of the Fighting Trees | n 20, s 37 |  |
| 37 | At the China Wall | n 36, s 38 |  |
| 38 | In the Dainty China Country | n 37, e 39, s 40 | Items: leg |
| 39 | In the China Mender's Shop | w 38 | Mission 10 |
| 40 | In the Forest of the Great Spider | n 38, s 41 |  |
| 41 | On the Hill of the Hammer-Heads | n 40, s 42 (locked) |  |
| 42 | In the Country of the Quadlings | n 41, s 43 |  |
| 43 | In Glinda's Throne Room | n 42, up 2 (locked) | Mission 4 |

---

## Missions

| # | Mission | Room | Command | Items | Ends game | Points |
| :- | :--- | :- | :--- | :--- | :- | :- |
| 1 | go home to Aunt Em | 2 | `start auntem` | toto, shoes | Yes | 450 |
| 2 | fly home in the Wizard's balloon | 27 | `start balloon` | toto, silk | Yes | 400 |
| 3 | break the power of the Wicked Witch of the West | 30 | `start witch` | bucket, shoes | Yes | 400 |
| 4 | free the Winged Monkeys | 43 | `start glinda` | cap | Yes | 400 |
| 5 | oil the Tin Woodman | 10 | `start woodman` | oilcan | No | 100 |
| 6 | carry the Lion out of the poppy field | 18 | `start lion` | truck | No | 150 |
| 7 | bring the Wizard what he needs for the three wishes | 25 | `start wizard` | bran, heart, lemonade | No | 150 |
| 8 | find out who the Great and Terrible really is | 24 | `start head` | toto | No | 100 |
| 9 | stuff the Scarecrow with new straw | 34 | `start scarecrow` | straw | No | 100 |
| 10 | mend the china cow's leg | 39 | `start milkmaid` | leg, glue | No | 150 |

**Bonus drops (+50 each):** a little green emerald (`emerald`, from place 21), a golden bracelet (`bracelet`, from place 33), each dropped in the Farmhouse in Kansas (place 1).

---

## Walkthroughs

All walkthroughs start in the Munchkin Field (place 6). The tests walk there first from the random start place, with no `get` on the way: from 1 `up, down`; from 7 `w`; from 8 `e`.

| # | Commands |
| :- | :--- |
| 1 | get toto, get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, start auntem |
| 2 | get toto, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, e, get silk, w, w, start balloon |
| 3 | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, w, get bucket, in, start witch |
| 4 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, start glinda |
| 5 | w, w, n, get oilcan, s, start woodman |
| 6 | w, w, w, w, w, w, in, w, w, s, get truck, n, start lion |
| 7 | e, get bran, w, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, e, get heart, w, s, e, get lemonade, w, n, n, in, start wizard |
| 8 | get toto, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, n, start head |
| 9 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, get straw, s, w, start scarecrow |
| 10 | w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, n, e, get glue, w, s, s, s, s, s, get leg, e, start milkmaid |
| Bonus: emerald bonus | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, get emerald, w, w, s, get candle, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, in, drop emerald |
| Bonus: bracelet bonus | get shoes, w, w, w, w, w, w, in, w, w, w, get spectacles, open gate, n, w, w, s, get candle, get bracelet, n, w, in, up, turn candle, get cap, down, out, e, e, e, s, s, s, s, s, s, open path, s, s, open shoes, up, in, drop bracelet |
