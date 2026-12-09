# Winnie's Hunny Game Guide & Map

Winnie's Hunny is an adventure for the FunHouse engine. It is based only on the books *Winnie-the-Pooh* (1926) and
*The House at Pooh Corner* (1928) by A. A. Milne. The game uses the books' names and events: **Pooh** (who lives
under the name of **Sanders**), **Piglet**, **Eeyore**, **Owl**, **Rabbit** and **Small**, **Kanga**, **Roo**,
**Tigger**, **Christopher Robin**, **the Hundred Acre Wood**, **HUNNY**, **the Expotition** and **Poohsticks**.
Heffalumps and Woozles are only imagined: the player never meets one. The game uses no names, looks or songs from the
Disney films (no Gopher, no red shirt, no songs), and it does not copy or describe the drawings of E. H. Shepard.

The player is Pooh. His honey cupboard is empty, all but one jar. Each mission helps a friend, and in each mission
text the friend says thank you with a jar of hunny. The party mission ends with a full cupboard. In the multi-player
version, every player is a Pooh in the same Forest.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `winnie.csv` | Master file: title, file names, description, start places `1,11,14,21` |
| `winnieplaces.csv` | 24 places |
| `winnieobjects.csv` | 49 objects |
| `winniegoals.csv` | 10 missions |
| `winnie.json` | Game descriptor |
| `winnie.md` | Player help |

Nicknames: `winnie` (multi player) and `winniesingle` (single player). The menu icon: see `GameImageMapper.kt`
(until the owner gives an icon, the engine shows the default `funhouse` drawable).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/WinnieGameTest.kt` checks the data files, checks that no
words from other adaptations are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames. One way is shut at the start: from the
Floody Place (3) east to Piglet's House (4). To open it, carry Christopher Robin's umbrella (object 25) and type
`open umbrella`. The game has no dark places. The Larch Spinney (7) is a loop: its exits n, s, e and w go back to
the spinney itself (the Woozle tracks); only ne goes out.

---

## Map

### Pooh's part of the Forest (places 1, 2, 3, 4, 5, 6, 7)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In Pooh's House | s 2, out 2 | Start place. Items: hunny, jar, bottle. Mission 9 |
| 2 | At Pooh's Thoughtful Spot | n 1, in 1, e 3, w 8, s 16, se 5, sw 7 |  |
| 3 | At the Floody Place | w 2, e 4 (locked) |  |
| 4 | In Piglet's House | w 3, out 3 | Mission 1 |
| 5 | At the Foot of the Bee Tree | nw 2, e 6 | Items: honeycomb. Mission 5 |
| 6 | In the Muddy Place | w 5 | Items: mud |
| 7 | In the Larch Spinney | ne 2, n 7, s 7, e 7, w 7 |  |

### The Hundred Acre Wood (places 8, 9, 10, 11, 12, 24)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 8 | In the Hundred Acre Wood | e 2, n 9, w 11, s 13 |  |
| 9 | At The Chestnuts | s 8, in 10 | Items: tail |
| 10 | In Owl's House | out 9 | Items: invitation. Mission 10 |
| 11 | At Christopher Robin's House | e 8, n 12, up 24 | Start place. Items: umbrella, balloon, note. Mission 6 |
| 12 | At the Party Table | s 11 | Mission 4 |
| 24 | At the Enchanted Place on Galleons Lap | down 11 |  |

### Rabbit's and Kanga's (places 13, 14, 15, 17)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 13 | At Rabbit's Front Door | n 8, in 14, down 14, e 15 |  |
| 14 | In Rabbit's House | out 13, up 13 | Start place. Items: string, milk. Mission 8 |
| 15 | At the Sandy Pit | w 13, s 17 | Items: beetle |
| 17 | At Kanga's House | n 15, w 16 | Items: malt |

### Eeyore's part of the Forest (places 16, 18, 19, 20)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 16 | At the Six Pine Trees | n 2, s 18, e 17 | Mission 7 |
| 18 | At Eeyore's Gloomy Place | n 16, e 19, s 20 | Items: rag |
| 19 | At the Thistly Corner | w 18, e 21 | Mission 3 |
| 20 | At Pooh Corner | n 18 |  |

### The stream (places 21, 22, 23)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 21 | On the Bank of the Stream | w 19, n 22, e 23 | Start place. Items: pole |
| 22 | On Poohsticks Bridge | s 21 | Items: fircone |
| 23 | At the North Pole | w 21 | Mission 2 |

---

## Missions

| # | Mission | Place | Command | Items | Ends game | Points |
| :- | :--- | :- | :--- | :--- | :- | :- |
| 1 | rescue Piglet from the flood | 4 | `start piglet` | bottle, umbrella | Yes | 400 |
| 2 | find the North Pole | 23 | `start roo` | pole, hunny | Yes | 400 |
| 3 | give Eeyore a happy birthday | 19 | `start eeyore` | jar, rag | Yes | 350 |
| 4 | go to Christopher Robin's party | 12 | `start table` | invitation | Yes | 350 |
| 5 | fool the bees with a blue balloon | 5 | `start bees` | balloon, mud | No | 150 |
| 6 | give Eeyore back his tail | 11 | `start hammer` | tail | No | 100 |
| 7 | catch a Heffalump at the Six Pine Trees | 16 | `start pit` | hunny | No | 150 |
| 8 | find Small for Rabbit | 14 | `start rabbit` | beetle | No | 100 |
| 9 | find a breakfast that Tiggers like | 1 | `start tigger` | malt | No | 100 |
| 10 | get Owl and Piglet out of Owl's fallen house | 10 | `start letterbox` | string | No | 150 |

**Shut way:** place 3 east to 4 (Piglet's House in the flood) opens with Christopher Robin's umbrella
(`open umbrella`). It opens for all players.

**Bonus drops (+50 each):** the honeycomb (from the Bee Tree, place 5) and the tin of condensed milk (from Rabbit's
House, place 14), each dropped in Pooh's House (place 1), in the honey cupboard.

---

## Walkthroughs

All walkthroughs start in Pooh's House (place 1). The tests walk there first from the random start place, with no
`get` on the way: from 11 `e, e, n`; from 14 `out, n, e, n`; from 21 `w, w, n, n, n`.

| # | Commands |
| :- | :--- |
| 1 | get bottle, s, w, w, get umbrella, e, e, e, open umbrella, e, start piglet |
| 2 | get hunny, s, s, s, e, e, get pole, e, start roo |
| 3 | get jar, s, s, s, get rag, e, start eeyore |
| 4 | s, w, n, in, get invitation, out, s, w, n, start table |
| 5 | s, w, w, get balloon, e, e, se, e, get mud, w, start bees |
| 6 | s, w, n, get tail, s, w, start hammer |
| 7 | get hunny, s, s, start pit |
| 8 | s, w, s, e, get beetle, w, in, start rabbit |
| 9 | s, w, s, e, s, get malt, n, w, n, e, n, start tigger |
| 10 | s, w, s, in, get string, out, n, n, in, start letterbox |
| Bonus: honeycomb | s, se, get honeycomb, nw, n, drop honeycomb |
| Bonus: condensed milk | s, w, s, in, get milk, out, n, e, n, drop milk |
