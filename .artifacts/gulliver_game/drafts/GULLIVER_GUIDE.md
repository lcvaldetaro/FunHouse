# The Adventures of Gulliver Game Guide & Map

The Adventures of Gulliver is an adventure for the FunHouse engine. It is based only on the book *Gulliver's Travels* (1726)
by Jonathan Swift, which is in the public domain. The game uses the book's characters and places: **Lemuel Gulliver**,
his wife **Mary** and the children **Johnny** and **Betty**; **Lilliput** and **Blefuscu**, the **Emperor**, the officers
who search Gulliver's pockets, **Flimnap** and the rope dancers, the egg war and the fleet; **Brobdingnag**, the farmer,
**Glumdalclitch**, the **King** and the **Queen**, the Queen's dwarf, the spinet, the wasps and the travelling box;
**Laputa**, the flappers, the tailor, the great lodestone, **Lagado** and its Academy, **Lord Munodi**,
**Glubbdubdrib**, the **Struldbrugs** of **Luggnagg**; the **Houyhnhnms**, the dapple-grey master, the sorrel nag and the
Yahoos; Captain **Wilcocks** and Captain **Pedro de Mendez**. The game uses nothing from later versions: no Gabby, no
Prince David or Princess Glory, no robots or crystals from the Japanese animated film, no modern New York.

The softer changes (owner decision): the palace fire is put out with a hat of seawater; the wasps are driven away; the
Yahoos are shown gently; the canoe is made of oak and sealskins; a storm, not pirates, sets Gulliver adrift on the
third voyage; the Japan episode is left out; the ghosts of Glubbdubdrib and the Struldbrugs are short and gentle. The
word "Yahoo" is used only in the story text, never in a title, a place name, an object name or a nickname.

The player is Gulliver. In the multi-player version, every player is a Gulliver in the same world.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `gulliver.csv` | Master file: title, file names, description, start places `1,2,23,36` |
| `gulliverplaces.csv` | 56 places |
| `gulliverobjects.csv` | 91 objects |
| `gullivergoals.csv` | 14 missions |
| `gulliver.json` | Game descriptor |
| `gulliver.md` | Player help |

Nicknames: `gulliver` (multi player) and `gulliversingle` (single player). The menu label (`menuTitle`) is "Gulliver".
The owner makes the menu icon. Until it is mapped in `GameImageMapper.kt`, the game shows the default FunHouse icon.

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/GulliverGameTest.kt` checks the data files, checks that no
words from later versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **England is the hub.** From the Redriff Quay (2), four ships sail, one way only: `se` the Antelope (8, Lilliput),
  `s` the Adventure (21, Brobdingnag), `sw` the Hopewell (35, Laputa) and `ne` your own ship (47, the Houyhnhnms).
  Each land has one way home, which ends with `e` at the quay: the boat (20), the box over the sea (34), the ship from
  Luggnagg (46) and the canoe (56).
- **Shut ways (3):** the Far Beach of Blefuscu (19) `out` to the boat (20): carry the sail (object 33, in the Harbour of
  Blefuscu) and type `open boat`. The Rocky Islet (36) `up` to the Court of Laputa (37): carry the handkerchief (object
  60, on the islet) and type `open chain`. The Quiet Cove (55) `out` to the canoe (56): carry the paddle (object 89, in
  the Oak Grove) and type `open canoe`. Each way opens for all players.
- **Dark places:** the Hold of the Old Hulk (3) needs the ship's lantern (object 1, in your House): `turn lantern`. The
  Astronomers' Cave (40) needs the wax candle (object 66, in the Mathematicians' Gallery): `turn candle`.
- **Four missions end the game** (1-4), one for each voyage. Each one is in England: the proof of the voyage goes to the
  keeper of the bowling green, the Keeper of the Rarities, the map-seller or your own horses. The other ten give points.
- **Start places** are your House (1), the Quay (2), the Giant Cornfield (23) and the Rocky Islet (36). Lilliput and the
  country of the Houyhnhnms are not start places, because their ways home are shut.

---

## Map

### England (places 1, 2, 3, 4, 5, 6, 7)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In your House in Redriff | s 2, e 7 | Start place. Items: lantern |
| 2 | On the Redriff Quay | n 1, down 3, w 4, e 5, se 8, s 21, sw 35, ne 47 | Start place |
| 3 | In the Hold of the Old Hulk | up 2 | Dark (`lantern`). Items: notebook |
| 4 | In Gresham College | e 2, n 6 | Mission 2 |
| 5 | On the Bowling Green at Greenwich | w 2 | Mission 1 |
| 6 | In the Map-Seller's Shop | s 4 | Mission 3 |
| 7 | In your Stable | w 1 | Mission 4 |

### Lilliput and Blefuscu (places 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 8 | On the Deck of the Antelope | s 9 |  |
| 9 | On the Beach of Lilliput | n 10, e 11 | Items: hat, pistols |
| 10 | In the Old Temple | s 9 | Mission 5 |
| 11 | On the Road to Mildendo | w 9, e 12 | Items: scimitar |
| 12 | In the Streets of Mildendo | w 11, n 13, e 15, ne 16 | Items: hooks |
| 13 | In the Inner Court of the Palace | s 12, e 14 | Items: purse |
| 14 | At the Empress's Apartments | w 13 | Mission 6 |
| 15 | In the Rope-Dancers' Hall | w 12 | Items: cables |
| 16 | On the Northeast Coast | sw 12, e 17 | Items: spectacles |
| 17 | In the Channel | w 16, e 18 | Mission 7 |
| 18 | In the Harbour of Blefuscu | w 17, n 19 | Items: sail |
| 19 | On the Far Beach of Blefuscu | s 18, out 20 (locked) | Items: flock |
| 20 | In your Boat on the Open Sea | e 2 |  |

### Brobdingnag (places 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 21 | On the Deck of the Adventure | s 22 |  |
| 22 | On the Shore of the Giants | n 23 |  |
| 23 | In the Giant Cornfield | s 22, n 24 | Start place |
| 24 | In the Farmer's Kitchen | s 23, e 25 | Items: needle |
| 25 | At the Green Eagle Inn | w 24, e 26 | Items: sticks |
| 26 | In the Great Hall of the Palace | w 25, n 27, e 29, up 28, nw 30, s 31 |  |
| 27 | In the Queen's Chamber | s 26 | Mission 9 |
| 28 | In Glumdalclitch's Room | down 26 | Items: hairs, stings |
| 29 | In the Music Room | w 26 | Mission 8 |
| 30 | In the King's Dressing Room | se 26 | Items: stubble, tooth |
| 31 | In the Palace Garden | n 26, s 32 | Mission 10 |
| 32 | On the Seashore of Brobdingnag | n 31, in 33 |  |
| 33 | In your Travelling Box | out 32, up 34 |  |
| 34 | In the Box over the Sea | e 2 |  |

### Laputa, Balnibarbi and Luggnagg (places 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 35 | On the Deck of the Hopewell | s 36 |  |
| 36 | On the Rocky Islet | up 37 (locked), e 41 | Start place. Items: handkerchief |
| 37 | In the Court of Laputa | down 41, n 38, e 39, in 40 |  |
| 38 | In the Mathematicians' Gallery | s 37 | Items: chart, candle |
| 39 | In the Tailor's Workroom | w 37 | Items: quadrant |
| 40 | In the Astronomers' Cave | out 37 | Dark (`candle`). Mission 11 |
| 41 | In the Streets of Lagado | w 36, n 42, e 43, s 44 |  |
| 42 | In the Grand Academy of Lagado | s 41 | Mission 12 |
| 43 | On Lord Munodi's Farm | w 41 | Items: jar |
| 44 | On the Island of Glubbdubdrib | n 41, s 45 |  |
| 45 | In the Harbour of Luggnagg | n 44, in 46 | Items: diamond |
| 46 | On the Ship from Luggnagg | e 2 |  |

### The Country of the Houyhnhnms (places 47, 48, 49, 50, 51, 52, 53, 54, 55, 56)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 47 | On the Deck of Your Own Ship | s 48 |  |
| 48 | On the Lonely Beach | n 49, e 50 | Items: sealskins |
| 49 | In the Wild Wood | s 48 |  |
| 50 | In the Green Meadow | w 48, n 51, e 53, s 55 |  |
| 51 | In the Grey Houyhnhnm's House | s 50, e 52 | Mission 13 |
| 52 | In the Sorrel Nag's Stall | w 51 | Items: oatcake, tallow |
| 53 | At the Field of the Grand Assembly | w 50, n 54 |  |
| 54 | In the Oak Grove | s 53 | Items: oak, paddle |
| 55 | In the Quiet Cove | n 50, out 56 (locked) | Mission 14 |
| 56 | In the Canoe on the Sea | e 2 |  |

---

## Missions

| # | Mission | Room | Command | Items | Ends game | Points |
| :- | :--- | :- | :--- | :--- | :- | :- |
| 1 | bring the tiny cows and sheep home to England | 5 | `start keeper` | flock | Yes | 400 |
| 2 | give the wasp stings and the giant's tooth to Gresham College | 4 | `start curator` | stings, tooth | Yes | 400 |
| 3 | bring the chart of the flying island to the map-seller | 6 | `start mapseller` | chart | Yes | 400 |
| 4 | bring the last oat cake home to your horses | 7 | `start horses` | oatcake | Yes | 400 |
| 5 | give up your weapons in the Emperor's search | 10 | `start officers` | scimitar, pistols | No | 100 |
| 6 | put out the fire in the Empress's apartments | 14 | `start fire` | hat | No | 100 |
| 7 | capture the fleet of Blefuscu | 17 | `start fleet` | cables, hooks, spectacles | No | 150 |
| 8 | play a tune on the Queen's spinet | 29 | `start spinet` | sticks | No | 100 |
| 9 | make a comb and a purse for the Queen | 27 | `start queen` | stubble, hairs | No | 150 |
| 10 | drive the wasps away from the cake | 31 | `start wasps` | needle | No | 100 |
| 11 | help the astronomers steer the flying island | 40 | `start lodestone` | candle, quadrant | No | 150 |
| 12 | bring the jar of sunbeams back to the inventor | 42 | `start inventor` | jar | No | 100 |
| 13 | learn the language of the Houyhnhnms | 51 | `start master` | notebook | No | 100 |
| 14 | build the canoe | 55 | `start canoe` | oak, sealskins, tallow | No | 150 |

**Bonus drops (+50 each):** a purse of two hundred sprugs (`purse`, from place 13), a red diamond (`diamond`, from place 45), each dropped in your House in Redriff (place 1).

---

## Walkthroughs

All walkthroughs start on the Redriff Quay (place 2). The tests walk there first from the random start place, with no `get` on the way: from 1 `s`; from 23 `n, e, e, s, s, in, up, e`; from 36 `e, s, s, in, e`.

| # | Commands |
| :- | :--- |
| 1 | se, s, e, e, ne, e, e, get sail, n, get flock, open boat, out, e, e, start keeper |
| 2 | s, s, n, n, e, e, up, get stings, down, nw, get tooth, se, s, s, in, up, e, w, start curator |
| 3 | sw, s, get handkerchief, open chain, up, n, get chart, s, down, s, s, in, e, w, n, start mapseller |
| 4 | ne, s, e, n, e, get oatcake, w, s, e, n, get paddle, s, w, s, open canoe, out, e, n, e, start horses |
| 5 | se, s, get pistols, e, get scimitar, w, n, start officers |
| 6 | se, s, get hat, e, e, n, e, start fire |
| 7 | se, s, e, e, e, get cables, w, get hooks, ne, get spectacles, e, start fleet |
| 8 | s, s, n, n, e, get sticks, e, e, start spinet |
| 9 | s, s, n, n, e, e, up, get hairs, down, nw, get stubble, se, n, start queen |
| 10 | s, s, n, n, get needle, e, e, s, start wasps |
| 11 | sw, s, get handkerchief, open chain, up, n, get candle, s, e, get quadrant, w, in, turn candle, start lodestone |
| 12 | sw, s, e, e, get jar, w, n, start inventor |
| 13 | n, get lantern, s, down, turn lantern, get notebook, up, ne, s, e, n, start master |
| 14 | ne, s, get sealskins, e, e, n, get oak, s, w, n, e, get tallow, w, s, s, start canoe |
| Bonus: purse bonus | se, s, e, e, n, get purse, s, ne, e, e, get sail, n, open boat, out, e, n, drop purse |
| Bonus: diamond bonus | sw, s, e, s, s, get diamond, in, e, n, drop diamond |
