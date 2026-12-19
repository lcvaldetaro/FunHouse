# Peter and the Lost Boys Game Guide & Map

Peter and the Lost Boys is an adventure for the FunHouse engine. It is based only on the books *Peter and Wendy* (1911) and
*Peter Pan in Kensington Gardens* (1906) by J. M. Barrie, which are in the public domain. The game uses the
book's names: **Tink** (never the long Disney-style name), **fairy dust**, **the Neverland**, **the crocodile**
(it has no name), **Kidd's Creek**, **Marooners' Rock**, **the Home Under the Ground** and **Nana, a Newfoundland
dog**. It uses no names, looks or songs from the 1953 Disney film or from later films, plays or books. Tiger Lily
is a brave princess of the Neverland. The game does not show her tribe and does not use any of the book's words
or pictures of her people.

The player is a London child who stayed awake on the night Peter Pan came back for his shadow. In the
multi-player version, every player is one of the children who fly to the Neverland.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `peter.csv` | Master file: title, file names, description, start places `1,10,20,28` |
| `peterplaces.csv` | 39 places |
| `peterobjects.csv` | 64 objects |
| `petergoals.csv` | 9 missions |
| `peter.json` | Game descriptor |
| `peter.md` | Player help |

Nicknames: `peter` (multi player) and `petersingle` (single player). The menu icon is the
`peter_pan_pipes` drawable.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/PeterGameTest.kt` checks the data files, checks that no
words from other adaptations are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames. Three ways are shut at the start. To
open one, carry the right item and type `open <nickname>`, where the nickname is any object in the game. The help
file uses `open window` (object 3), `open caves` (object 41) and `open ladder` (object 48). Dark place names start
with "in", "on" or "at", because for any other dark place name the engine prints "You are in the" first.

---

## Map

### No. 14 (places 1-9)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In the Night Nursery | s 2, out 2, up 13 (locked) | Start place. Items: nightlight, shadow. Mission 3 |
| 2 | On the Landing | n 1, e 4, w 5, down 3 |  |
| 3 | In the Hall | up 2, w 6, e 7, s 9, out 9 |  |
| 4 | In the Bathroom | w 2, out 2 | Mission 5 |
| 5 | In Mr. Darling's Dressing Room | e 2, out 2 | Items: clock, medicine |
| 6 | In the Drawing Room | e 3, out 3 | Items: needle |
| 7 | In the Kitchen | w 3, s 8, out 8 | Items: bone |
| 8 | In the Back Yard | n 7, in 7 | Mission 9 |
| 9 | On the Street outside No. 14 | n 3, in 3, w 10 |  |

### Kensington Gardens (places 10-12)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 10 | On the Broad Walk in Kensington Gardens | e 9, s 11 | Start place |
| 11 | On the Shore of the Serpentine | n 10, e 12 |  |
| 12 | On the Island in the Serpentine | w 11 | Items: dust |

### The flight (places 13-15)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 13 | Over the Rooftops of London | down 1, in 1, up 14 |  |
| 14 | Among the Stars | down 13, e 15 |  |
| 15 | Over the Sea | w 14, down 16 |  |

### The Neverland (places 16-27)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 16 | On the Coral Shore of the Neverland | n 17, e 28 | Items: hat |
| 17 | In the Wood | s 16, n 18, w 25, e 26, up 24 |  |
| 18 | Among the Seven Hollow Trees | s 17, w 22, e 23, down 19 |  |
| 19 | In a Hollow Tree | up 18, down 20 | Dark: nightlight |
| 20 | In the Home Under the Ground | up 19, n 21 | Start place. Items: paper, shoe, pipes |
| 21 | At Tink's Little Room | s 20 | Mission 7 |
| 22 | In the Clearing | e 18 | Items: button. Mission 4 |
| 23 | On the Mysterious River | w 18, s 27 |  |
| 24 | In the Fairy Treetops | down 17, up 15 | Items: kite |
| 25 | On the Pirates' Trail | e 17, s 32 |  |
| 26 | In the Wolf Valley | w 17 |  |
| 27 | On the Crocodile's Mud Bank | n 23 |  |

### Mermaids' Lagoon (places 28-31)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 28 | On the Shore of the Mermaids' Lagoon | w 16, e 29, down 30 (locked) | Start place |
| 29 | On Marooners' Rock | w 28, n 31 | Mission 2 |
| 30 | In the Coral Caves | up 28 | Dark: lantern. Items: knife |
| 31 | On the Neverbird's Nest | s 29 | Mission 6 |

### Kidd's Creek and the Jolly Roger (places 32-39)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 32 | At Kidd's Creek | n 25, up 33 (locked) | Items: lantern, tarpaulin |
| 33 | On the Deck of the Jolly Roger | out 32, down 37, w 35, e 36, n 34, up 39 | Mission 1 |
| 34 | On the Quarterdeck | s 33 |  |
| 35 | In Hook's Cabin | e 33, out 33 | Dark: lantern. Items: keys |
| 36 | In the Galley | w 33, out 33 | Items: bucket |
| 37 | In the Hold | up 33, e 38 | Dark: lantern |
| 38 | In the Powder Magazine | w 37 | Dark: lantern. Mission 8 |
| 39 | In the Crow's Nest | down 33 | Items: coin |
---

## Missions

| # | Mission | Place | Command | Items | Ends game | Points |
| :- | :--- | :--- | :--- | :--- | :- | :- |
| 1 | defeat Captain Hook on the Jolly Roger | 33 | `start plank` | clock, keys | Yes | 400 |
| 2 | save Tiger Lily on Marooners' Rock | 29 | `start tigerlily` | kite, knife | Yes | 350 |
| 3 | bring the children home to Mrs. Darling | 1 | `start window` | dust, paper | Yes | 400 |
| 4 | give the Lost Boys a mother | 22 | `start house` | hat, shoe | Yes | 350 |
| 5 | sew Peter's shadow back on | 4 | `start peter` | shadow, needle | No | 100 |
| 6 | save the Neverbird's eggs | 31 | `start nest` | tarpaulin | No | 100 |
| 7 | keep Tink's light from going out | 21 | `start tink` | nightlight | No | 150 |
| 8 | put out Hook's fuse before the Jolly Roger blows up | 38 | `start fuse` | bucket, lantern | No | 150 |
| 9 | make it up to Nana | 8 | `start kennel` | bone, medicine | No | 100 |

**Shut ways:** place 1 up to 13 (the nursery window) opens with the fairy dust, place 28 down to 30 (the coral
caves) with Peter's pipes and place 32 up to 33 (the rope ladder of the Jolly Roger) with Mr. Darling's alarm
clock: the pirates think that the crocodile is near.

**Dark places:** 19 (the hollow tree) needs the lit night-light. 30, 35, 37 and 38 need the lit pirate's lantern.
`turn` switches a light on and off again.

**Bonus drops (+50 each):** the acorn button (Peter's "kiss") in the Night Nursery (place 1) and the piece of eight
in Mr. Darling's Dressing Room (place 5).

---

## Walkthroughs

All walkthroughs start in the Night Nursery (place 1). The tests walk there first from the random start place,
with no `get` on the way. The flight to the Neverland (called FLY below) is:
`s, down, out, w, s, e, get dust, w, n, e, in, up, n, open window, up, up, e, down`. It ends on the Coral Shore
(place 16).

| # | Commands |
| :- | :--- |
| 1 | s, w, get clock, e, n, FLY, n, w, s, get lantern, open ladder, up, w, turn lantern, get keys, e, start plank |
| 2 | FLY, n, w, s, get lantern, n, e, n, down, down, get pipes, up, up, s, up, get kite, down, s, e, open caves, down, turn lantern, get knife, up, e, start tigerlily |
| 3 | FLY, n, n, down, down, get paper, up, up, s, up, up, w, down, down, start window |
| 4 | FLY, get hat, n, n, down, down, get shoe, up, up, w, start house |
| 5 | get shadow, s, down, w, get needle, e, up, e, start peter |
| 6 | FLY, n, w, s, get tarpaulin, n, e, s, e, e, n, start nest |
| 7 | get nightlight, FLY, n, n, down, turn nightlight, down, n, start tink |
| 8 | s, w, get clock, e, n, FLY, n, w, s, get lantern, open ladder, up, e, get bucket, w, down, turn lantern, e, start fuse |
| 9 | s, w, get medicine, e, down, e, get bone, s, start kennel |

Walkthrough 2 carries five items at the end, the maximum.
