# Robin Hood: Outlaws of Sherwood Game Guide & Map

Robin Hood: Outlaws of Sherwood is an adventure for the FunHouse engine. The menu title is **Robin Hood**. It is based only
on the medieval ballads (*A Gest of Robyn Hode*, *Robin Hood and the Monk*, *Robin Hood and the Potter*, *Robin Hood
and the Curtal Friar*) and on *The Merry Adventures of Robin Hood* (1883) by Howard Pyle, which are all in the public
domain. It uses nothing from a film or a TV series: no animal characters, no Azeem, no Nasir, no Herne the Hunter as
a mentor. The tone is for children: the fights are friendly contests and disguises, and nobody dies.

The player is one of Robin Hood's merry men. In the multi-player version, every player is an outlaw of the band.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `robinhood.csv` | Master file: title, file names, description, start places `1,14,21,28` |
| `robinhoodplaces.csv` | 40 places |
| `robinhoodobjects.csv` | 73 objects |
| `robinhoodgoals.csv` | 9 missions |
| `robinhood.json` | Game descriptor |
| `robinhood.md` | Player help |

Nicknames: `robinhood` (multi player) and `robinhoodsingle` (single player). The menu icon is the
`robin_hood_classic_toon` drawable.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/RobinHoodGameTest.kt` checks the data files and plays every
mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames. `open door` needs an object with the
nickname `door` somewhere in the game (here: the castle doors, object 6), because the parser only knows object nicknames.

---

## Map


### Sherwood Forest (places 1-13)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | At the Trysting Tree | n 2, e 3, w 9, s 10, up 13, down 5 | Start place. Mission 1 |
| 2 | In the King's Deer Glade | s 1, e 11, n 28 |  |
| 3 | On the Forest Path | w 1, e 4, n 12 | Items: staff. |
| 4 | On the Log Bridge | w 3, e 6 | Mission 5 |
| 5 | In the Outlaws' Cave | up 1 | Dark: needs the lantern. Items: purse. |
| 6 | In Fountain Dale | w 4, n 7 |  |
| 7 | At the Fountain Dale Ford | s 6, e 8 | Mission 6 |
| 8 | In the Friar's Hermitage | w 7 | Items: venison. |
| 9 | In the Charcoal-Burner's Hut | e 1 | Items: lantern. |
| 10 | At the Edge of Sherwood | n 1, w 14, s 40 | Items: harp. |
| 11 | In the Poor Widow's Cottage | w 2 | Items: ring. |
| 12 | In the Archery Glade | s 3 | Items: longbow. |
| 13 | Up in the Trysting Tree | down 1 | Items: horn. |

### Locksley (places 14-18)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 14 | On Locksley Green | e 10, n 15, w 16, s 17, nw 18 | Start place. |
| 15 | In Much the Miller's Mill | s 14 |  |
| 16 | On the Potter's Track | e 14, w 38 | Items: pots, smock. |
| 17 | At Emmet Priory Church | n 14 | Mission 7 |
| 18 | In the Locksley Smithy | se 14 | Items: buckler. |

### Nottingham (places 19-27)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 19 | At the Blue Boar Inn | n 40, s 20 | Items: ale. |
| 20 | At the Nottingham Town Gate | n 19, s 21, e 36 | Items: silver. |
| 21 | In the Market Square | n 20, e 22, w 23, s 24, sw 37 | Start place. Mission 8 |
| 22 | At the Archery Butts | w 21 | Mission 3 |
| 23 | On Butchers' Row | e 21 | Items: invitation, apron, meat. |
| 24 | In the Castle Yard | n 21, in 25 (locked), down 26 (locked), e 27 |  |
| 25 | In the Sheriff's Hall | out 24 | Items: plate. Mission 9 |
| 26 | In the Castle Gaol | up 24 | Dark: needs the torch. Items: knife. |
| 27 | In the Castle Guardroom | w 24 | Items: torch, keys. |

### The road north (places 28-35)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 28 | In Barnsdale Wood | s 2, n 29 | Start place. |
| 29 | On Watling Street | s 28, e 30, w 31, n 33 | Items: patch. |
| 30 | On the Sayles | w 29 | Items: badge. |
| 31 | At Sir Richard's Castle | e 29, in 32 |  |
| 32 | In Sir Richard's Hall | out 31, e 39 | Items: deed. |
| 33 | At the Abbey Gate | s 29, in 34 (locked) |  |
| 34 | In St Mary's Abbey | out 33, down 35 | Mission 4 |
| 35 | In the Abbey Crypt | up 34 | Dark: needs the lantern. |

### Around Nottingham (places 36-40)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 36 | On Gallows Hill | w 20 | Mission 2 |
| 37 | In Nottingham Church | ne 21 |  |
| 38 | In the Tinker's Camp | e 16 | Items: warrant. |
| 39 | In Sir Richard's Armoury | w 32 | Items: sword. |
| 40 | On the Nottingham Road | n 10, s 19 |  |

---

## Missions

| # | Mission | Place | Command | Items | Ends game | Points |
| :- | :--- | :--- | :--- | :--- | :- | :- |
| 1 | win the King's pardon at the greenwood feast | 1 | `start feast` | venison, ale | Yes | 400 |
| 2 | save Will Stutely from the Sheriff's gallows | 36 | `start gallows` | horn, knife | Yes | 400 |
| 3 | win the golden arrow at the Sheriff's contest | 22 | `start target` | longbow, patch | Yes | 350 |
| 4 | pay Sir Richard's debt to the greedy Abbot | 34 | `start ledger` | purse, deed | Yes | 350 |
| 5 | meet Little John at quarterstaffs on the bridge | 4 | `start bridge` | staff | No | 150 |
| 6 | bring Friar Tuck into the band | 7 | `start ford` | sword, buckler | No | 150 |
| 7 | stop the unjust wedding so Allan-a-Dale can marry Ellen | 17 | `start altar` | harp, ring | No | 150 |
| 8 | sell meat cheaply in the market, disguised as a butcher | 21 | `start stall` | apron, meat | No | 100 |
| 9 | fool the Sheriff's wife, disguised as the potter | 25 | `start dinner` | pots, smock | No | 100 |

**Locked doors:** place 24 to 25 (the Sheriff's hall) opens with the invitation, place 24 to 26 (the castle gaol)
with the jailer's keys and place 33 to 34 (St Mary's Abbey) with the pilgrim's badge.

**Dark places:** the Outlaws' Cave (5) and the Abbey Crypt (35) need the lantern. The Castle Gaol (26) needs the torch.

**Bonus drops (+50 each), "give to the poor":** the bag of tax silver in the Poor Widow's Cottage (place 11) and the
Sheriff's silver plate in Much the Miller's Mill (place 15).

---

## Walkthroughs

All walkthroughs start at the Trysting Tree (place 1). The tests walk there first from the random start place.

| # | Commands |
| :- | :--- |
| 1 | e, e, e, n, e, get venison, w, s, w, w, w, s, s, s, get ale, n, n, n, start feast |
| 2 | up, get horn, down, s, s, s, s, s, s, e, get keys, get torch, w, open door, down, turn torch, get knife, up, n, n, e, start gallows |
| 3 | n, n, n, get patch, s, s, s, e, n, get longbow, s, w, s, s, s, s, s, e, start target |
| 4 | w, get lantern, e, down, turn lantern, get purse, up, n, n, n, w, in, get deed, out, e, e, get badge, w, n, open door, in, start ledger |
| 5 | e, get staff, e, start bridge |
| 6 | n, n, n, w, in, e, get sword, w, out, e, s, s, s, s, w, nw, get buckler, se, e, n, e, e, e, n, start ford |
| 7 | n, e, get ring, w, s, s, get harp, w, s, start altar |
| 8 | s, s, s, s, s, w, get apron, get meat, e, start stall |
| 9 | s, w, w, get pots, get smock, e, e, s, s, s, s, w, get invitation, e, s, open door, in, start dinner |
