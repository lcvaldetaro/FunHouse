# Nutcracker and the Mouse King Game Guide & Map

Nutcracker and the Mouse King is an adventure for the FunHouse engine. It is based only on the book
*Nussknacker und Mausekönig* (1816) by E. T. A. Hoffmann, which is in the public domain. The game uses the names of
Hoffmann's German original: **Marie** and **Fritz** Stahlbaum, their sister **Louise**, **Godfather Drosselmeier**
(with the glass wig and the black eye patch), the **Nutcracker**, the **Mouse King** with seven heads and seven crowns,
**Dame Mouserinks**, **Princess Pirlipat**, the nut **Krakatuk**, **Christoph Zacharias Drosselmeier** of Nuremberg
and the **Doll Kingdom**. A few place names follow the 1853 English translation (Orgeat Lake, Confectionville). The game
uses nothing from the 1892 ballet or later versions: no Clara as the heroine, no Sugar Plum Fairy, no Land of Sweets,
no music, no film or illustrated edition.

The player is Marie. In the multi-player version, every player is a Marie in the same house.

Data files (in `shared/common/src/commonMain/composeResources/files`):

| File | Content |
| :--- | :--- |
| `nutcracker.csv` | Master file: title, file names, description, start places `1,7,11,12` |
| `nutcrackerplaces.csv` | 43 places |
| `nutcrackerobjects.csv` | 68 objects |
| `nutcrackergoals.csv` | 10 missions |
| `nutcracker.json` | Game descriptor |
| `nutcracker.md` | Player help |

Nicknames: `nutcracker` (multi player) and `nutcrackersingle` (single player). The menu label (`menuTitle`) is
"Nutcracker". The menu icon is the `nutcracker_soldier` drawable (`nutcracker_soldier.png`, an original design made
for the owner).

Tests: `src/desktopTest/kotlin/com/funhouse/funhouse_engine/NutcrackerGameTest.kt` checks the data files, checks that
no words from the ballet or other versions are in the game, and plays every mission below from start to end.

The game follows the design rules in [STEAMBOAT_WHISTLE_GUIDE.md](STEAMBOAT_WHISTLE_GUIDE.md): all missions use
`start`, one mission per room, objects numbered 1..N with unique nicknames.

- **Shut way:** from the Hall (5) `in` to the Old Wardrobe (30), the way to the Doll Kingdom. To open it, carry
  Godfather Drosselmeier's little brass key (object 27, from his workshop) and type `open wardrobe`. It opens for all
  players.
- **Dark places:** the five places under the floorboards (14-18) need the wax candle (object 1, from the Dining Room):
  `turn candle` once, in the first dark place. The hole under the Kitchen Hearth (23) needs the astronomer's lantern
  (object 52): `turn lantern`.
- **The Long Road of Fifteen Years (27)** is a loop: n, s, nw and ne go back to the road itself; e goes back to the
  palace and w goes on to Nuremberg.
- **Two endings of the Hard Nut:** mission 2 (the Throne Room, `start nephew`, the nut only) ends as the tale tells it.
  Mission 3 (the Nursery, `start pirlipat`, the nut and the tomcat from under the hearth) changes the tale.
- **Five missions end the game** (1-5). The other five give points.

---

## Map

### The Stahlbaum house (places 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 1 | In the Christmas Parlour | n 5, e 2, w 3, s 4 | Start place. Mission 6 |
| 2 | At the Glass Toy Cabinet | w 1, down 14 | Mission 1 |
| 3 | At the Tall Clock | e 1, in 19 |  |
| 4 | In the Dining Room | n 1, e 10 | Items: candle, sugarplums, gingerbread |
| 5 | In the Hall | s 1, up 6, w 11, n 12, in 30 (locked) |  |
| 6 | On the Stairs | down 5, n 7, e 8, w 9 | Items: drum |
| 7 | In Marie's Bedroom | s 6 | Start place. Items: shoe |
| 8 | In Fritz's Room | w 6 | Items: sabre. Mission 7 |
| 9 | In Louise's Room | e 6 | Items: ribbon |
| 10 | In the Kitchen | w 4 | Items: walnuts |
| 11 | In Doctor Stahlbaum's Study | e 5 | Start place. Items: storybook |
| 12 | At the Front Door | s 5, in 5, e 13 | Start place. Mission 5 |
| 13 | In Godfather Drosselmeier's Workshop | w 12, out 12 | Items: key |

### Under the floorboards (places 14, 15, 16, 17, 18)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 14 | In the Mouse Hole | up 2, e 15 | Dark (`candle`). Mission 8 |
| 15 | In the Mouse Tunnels | w 14, n 16, e 17 | Dark (`candle`) |
| 16 | In the Mouse Larder | s 15 | Dark (`candle`). Items: trutchen |
| 17 | At the Mouse Guards' Post | w 15, down 18 | Dark (`candle`) |
| 18 | In the Mouse King's Hall | up 17 | Dark (`candle`). Items: crowns |

### Long ago: the Tale of the Hard Nut (places 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 19 | Inside the Tall Clock | out 3, down 20 |  |
| 20 | At the Palace Gate | up 19, n 21, w 27 |  |
| 21 | In the King's Throne Room | s 20, e 22, w 24, n 25 | Mission 2 |
| 22 | In the Royal Kitchen | w 21, down 23 | Mission 9 |
| 23 | In the Hole under the Kitchen Hearth | up 22 | Dark (`lantern`). Items: tomcat |
| 24 | In Princess Pirlipat's Nursery | e 21 | Mission 3 |
| 25 | In the Court Clockmaker's Workroom | s 21, up 26 | Items: mousetrap |
| 26 | At the top of the Court Astronomer's Tower | down 25 | Items: lantern |
| 27 | On the Long Road of Fifteen Years | e 20, w 28, n 27, s 27, nw 27, ne 27 |  |
| 28 | At the Gate of Nuremberg | e 27, in 29 |  |
| 29 | In the Workshop of Christoph Zacharias Drosselmeier | out 28 | Items: krakatuk |

### The Doll Kingdom (places 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43)

| # | Place | Exits | Notes |
| :- | :--- | :--- | :--- |
| 30 | Inside the Old Wardrobe | out 5, up 31 |  |
| 31 | On Candy Meadow | down 30, n 32 |  |
| 32 | At the Almond-and-Raisin Gate | s 31, n 33 |  |
| 33 | In the Christmas Wood | s 32, e 34 | Items: fruit |
| 34 | By the Orange Brook | w 33, e 35 |  |
| 35 | On the Bank of the Lemonade River | w 34, n 36, e 37 |  |
| 36 | At Orgeat Lake | s 35 | Items: orgeat |
| 37 | In Gingerbread Town | w 35, e 38 | Mission 10 |
| 38 | In Bonbon Town | w 37, e 39 | Items: bonbons |
| 39 | On Rose Lake | w 38, e 40 |  |
| 40 | In the Market Square of Confectionville | w 39, n 41 |  |
| 41 | In the Great Hall of the Marzipan Castle | s 40, e 42, up 43 | Items: mortar |
| 42 | In the Castle Kitchen | w 41 | Mission 4 |
| 43 | At the top of the Marzipan Tower | down 41 |  |

---

## Missions

| # | Mission | Room | Command | Items | Ends game | Points |
| :- | :--- | :- | :--- | :--- | :- | :- |
| 1 | help the Nutcracker win the midnight battle | 2 | `start nutcracker` | sabre, shoe | Yes | 400 |
| 2 | crack the nut Krakatuk, as the tale tells it | 21 | `start nephew` | krakatuk | Yes | 350 |
| 3 | crack the nut Krakatuk, and change the tale | 24 | `start pirlipat` | krakatuk, tomcat | Yes | 450 |
| 4 | go to the feast at the Marzipan Castle | 42 | `start sisters` | fruit, bonbons | Yes | 400 |
| 5 | show the seven crowns on Christmas morning | 12 | `start godfather` | crowns | Yes | 400 |
| 6 | mend the Nutcracker's jaw | 1 | `start fritz` | ribbon | No | 100 |
| 7 | wake Fritz's hussars | 8 | `start hussars` | drum | No | 100 |
| 8 | buy one quiet night from the Mouse King | 14 | `start mousedoor` | sugarplums, gingerbread | No | 150 |
| 9 | save the King's sausages | 22 | `start queen` | mousetrap | No | 150 |
| 10 | cure the toothache of Gingerbread Town | 37 | `start townsfolk` | orgeat | No | 150 |

**Bonus drops (+50 each):** Miss Trutchen, the old doll (`trutchen`, from place 16), a golden mortar (`mortar`, from place 41), each dropped in Marie's Bedroom (place 7).

---

## Walkthroughs

All walkthroughs start in the Christmas Parlour (place 1). The tests walk there first from the random start place, with no `get` on the way: from 7 `s, down, s`; from 11 `e, s`; from 12 `s, s`.

| # | Commands |
| :- | :--- |
| 1 | n, up, e, get sabre, w, n, get shoe, s, down, s, e, start nutcracker |
| 2 | w, in, down, w, w, in, get krakatuk, out, e, e, n, start nephew |
| 3 | w, in, down, n, n, up, get lantern, down, s, e, down, turn lantern, get tomcat, up, w, s, w, w, in, get krakatuk, out, e, e, n, w, start pirlipat |
| 4 | n, n, e, get key, w, s, open wardrobe, in, up, n, n, get fruit, e, e, e, e, get bonbons, e, e, n, e, start sisters |
| 5 | s, get candle, n, e, down, turn candle, e, e, down, get crowns, up, w, w, up, w, n, n, start godfather |
| 6 | n, up, w, get ribbon, e, down, s, start fritz |
| 7 | n, up, get drum, e, start hussars |
| 8 | s, get candle, get sugarplums, get gingerbread, n, e, down, turn candle, start mousedoor |
| 9 | w, in, down, n, n, get mousetrap, s, e, start queen |
| 10 | n, n, e, get key, w, s, open wardrobe, in, up, n, n, e, e, n, get orgeat, s, e, start townsfolk |
| Bonus: Miss Trutchen bonus | s, get candle, n, e, down, turn candle, e, n, get trutchen, s, w, up, w, n, up, n, drop trutchen |
| Bonus: golden mortar bonus | n, n, e, get key, w, s, open wardrobe, in, up, n, n, e, e, e, e, e, e, n, get mortar, s, w, w, w, w, w, w, s, s, down, out, up, n, drop mortar |
