# Nutcracker and the Mouse King: a new FunHouse engine game (living plan)

**Status (Rev 6, 2026-12-15):** Phases 0–5 and 6.1–6.3, 6.5–6.6 are executed on top of `e5560f9`. All 6 data files
are copied (`grep -c '%'` = 0), `wiring.patch` is applied, `NutcrackerGameTest.kt` is added and all engine tests pass
(122/122 in 11 classes, 18/18 Nutcracker tests), `nutcracker_soldier.png` (`P`, 1024 × 1024) is mapped in
`GameImageMapper.kt`, `NUTCRACKER_GUIDE.md` and all Phase 5 docs and 6 `about_*.md` files are updated, and Android,
desktop, WasmJs compiles plus iOS Simulator framework link all pass. Step 6.4 (interactive desktop play) could not be
run (no desktop GUI/screenshot tool available) and is moved to Owner step 7.7. `.sav.json` files are restored, the
`Active plan:` line is removed from `.agents/AGENTS.md`, and nothing is staged or committed. Next: Phase 7 (owner
steps: web tests, read texts, Q2 trademark check, desktop playtest 7.7, iPhone check, version bump, commit).

**Icon:** `shared/common/src/commonMain/composeResources/drawable/nutcracker_soldier.png` (Q1, D9), made by another
agent for the owner and committed in `8997671`: 1024 × 1024, already 256 colours, 109 KB. Phase 4 maps it. Until then
the game shows the default FunHouse icon (§3, fact 15).
**Rights:** E. T. A. Hoffmann's book (1816) is in the public domain everywhere (§4). No release date limit.
Trademark search before release (Q2).
**Owner steps:** web tests, read the texts, trademark search, version bump, commit (Phase 7). The executing agent
tests on desktop only.

**Owner:** Luiz Valdetaro. **Rules:** `.agents/AGENTS.md` (this app) and `~/valdetaro/.agents/AGENTS.md` (workspace).

All paths in this plan are relative to the FunHouse repository root (`~/valdetaro/FunHouse`), unless they start
with `~`. Run all shell commands from `~/valdetaro/FunHouse`. The plan and its attachments are in `.artifacts/`.

---

## How to use this document

1. Read the status header, §2 (decisions), §3 (engine facts) and the end of §11 (changelog) and §12 (bug tracker).
2. Find the first box in §7 that is not ticked. Do that step. Then tick the box (`[x]`).
3. When you change this plan, add a line to §11. When you find a bug, add a row to §12, also when you fix it in
   the same step. Update the status header at the end of each session.
4. If you stop in the middle of a step, write in the status header what is done and what is not.
5. Do not commit, stage or push. The owner reads every change before a commit. Do not run plain
   `./gradlew assemble`. Use `GcLog`, not `println`. Write docs in ASD-STE100 Simplified Technical English, with no
   LaTeX.
6. If you must change the design (texts, map, objects, missions), read §10 first.

### Attachments (`.artifacts/nutcracker_game`)

All files below are verified (§8). Copy them, do not type them again.

| File | Content | Goes to |
| :--- | :--- | :--- |
| `drafts/nutcracker.csv` | Master file (9 lines) | `shared/common/src/commonMain/composeResources/files/nutcracker.csv` |
| `drafts/nutcrackerplaces.csv` | 43 places + header (20 columns) | same folder, `nutcrackerplaces.csv` |
| `drafts/nutcrackerobjects.csv` | 68 objects + header (14 columns) | same folder, `nutcrackerobjects.csv` |
| `drafts/nutcrackergoals.csv` | 10 missions + header (15 columns) | same folder, `nutcrackergoals.csv` |
| `drafts/nutcracker.json` | Game descriptor | same folder, `nutcracker.json` |
| `drafts/nutcracker.md` | Player help (English) | same folder, `nutcracker.md` |
| `drafts/NutcrackerGameTest.kt` | 18 desktop tests | `feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/NutcrackerGameTest.kt` |
| `drafts/NUTCRACKER_GUIDE.md` | Map, missions and walkthroughs for developers | `feature/funhouse-engine-kotlin/NUTCRACKER_GUIDE.md` |
| `drafts/wiring.patch` | The code changes of §6.2 for 5 files (made at `15db1d0`; applies cleanly at `e5560f9`) | apply with `git apply` |
| `tools/nutcracker_design.py` | Design model and simulator of the engine rules | stays here |
| `tools/nutcracker_content.py` | All CSV texts, CSV writer and validator | stays here |
| `tools/nutcracker_guide.py` | Writes `drafts/NUTCRACKER_GUIDE.md` from the design model | stays here |

---

## 1. Goal and scope

Add a new text adventure, **Nutcracker and the Mouse King**, to the FunHouse engine
(`feature/funhouse-engine-kotlin`, `GengameKotlin`). It is like *Pinocchio*, *Peter*, *Robin Hood* and *Winnie's Hunny*:
CSV data files, a multi-player entry (`nutcracker`) and a single-player entry (`nutcrackersingle`), help file, tests,
docs and an about-page credit in 6 languages.

The story comes only from E. T. A. Hoffmann's book *Nussknacker und Mausekönig* (1816). The 1892 ballet and all later
versions are not used. See §4 for the rights rules.

Out of scope:
- Changes to the engine gameplay logic. Only the `about` text gets a new line.
- A localized help file. All engine games have English help only (`GameHelp.kt` has no language lookup).
- Drawing the icon. Another agent made it for the owner (Q1, D9). This plan only maps it (Phase 4).
- The version bump (`versionCode` / `versionName`). The owner does it.
- Web tests. The owner does them (Phase 7).

---

## 2. Decisions

### 2.1 Owner decisions

| # | Date | Decision |
| :- | :--- | :--- |
| D1 | 2026-12-15 | A new game "in the same mold as" Steam Boat, Peter, Pinocchio and Robin Hood, based on the old book *The Nutcracker and the Mouse King*. Stay away from intellectual property problems. |
| D2 | 2026-12-15 | The plot (§5.1) was proposed first and accepted. A bigger map was asked for: "doesn't the nutcracker have more [places]?" The map has 43 places, like the other story games (39-44). |
| D3 | 2026-12-15 | The player is **Marie** (owner answer to question 1). |
| D4 | 2026-12-15 | The Hard Nut has **different endings** (owner: "couldn't we have different ends?"). Mission 2 ends as the tale tells it; mission 3 changes the tale. So five missions end the game. |
| D5 | 2026-12-15 | Title: **"Nutcracker and the Mouse King"** (the English title of the book). The first ideas, "Nutkracker" and "Nut Cracker", were dropped. |
| D6 | 2026-12-15 | The label under the icon must be short: **`menuTitle = "Nutcracker"`** (like Robin Hood: full title "Robin Hood: Outlaws of Sherwood", label "Robin Hood"). |
| D7 | 2026-12-15 | Another agent makes the icon (Q1). |
| D8 | 2026-12-15 | "Write the plan", in the same way as the Winnie's Hunny plan: a living document, detailed enough for another agent to execute it. |
| D9 | 2026-12-15 | The icon is **`nutcracker_soldier.png`** (owner: "Yes, use it"). Resource name `nutcracker_soldier`. The alternative `unused_drawables/nutcracker.png` stays where it is. |
| D10 | 2026-12-15 | Keep `.artifacts/nutcracker_game/drafts` after the work is done (owner: "drafts are good to keep"), as in `peter_game` and `winnie_game` (Q3). |

### 2.2 Design decisions (agent)

| # | Decision | Why |
| :- | :--- | :--- |
| DD1 | Names from Hoffmann's German original: Marie, Fritz, Louise, Doctor Stahlbaum, Godfather Drosselmeier, Dame Mouserinks, Princess Pirlipat, Krakatuk, Christoph Zacharias Drosselmeier, Miss Clara and Miss Trutchen (the dolls). | The book is the source (D1). "Drosselmeier" with -ier is the book's spelling; the ballet spells it "Drosselmeyer". In the book, Clara is Marie's doll, not the heroine. |
| DD2 | Some Doll Kingdom names follow the 1853 English translation by Mrs. St. Simon (public domain): Orgeat Lake, Confectionville, Bonbon Town, Gingerbread Town, Candy Meadow, the Almond-and-Raisin Gate, the Christmas Wood, the Orange Brook, the Lemonade River. "Marzipan Castle" follows the German original ("Marchpane" in 1853). | Checked against the 14 chapters on Wikisource (§4). |
| DD3 | Nicknames `nutcracker` / `nutcrackersingle`, files `nutcracker*`. The toy in the game also has the object nickname `nutcracker`. | Game nicknames (Kotlin) and object nicknames (CSV) are separate. The tests and the builds pass (§8). |
| DD4 | Four regions: the house (13 places), under the floorboards (5, all dark), long ago in the tale of the Hard Nut, reached through the Tall Clock (11), and the Doll Kingdom, reached through the old wardrobe (14). | The book has the same four parts: the Christmas Eve house, the mouse war, Drosselmeier's tale and Marie's journey. |
| DD5 | The tale is a place that Marie visits, through the clock. | In the book Drosselmeier tells the tale while Marie is ill. The gilt owl on the clock is Drosselmeier himself (book, chapter 4), so his clock is the door to his tale. |
| DD6 | Two dark areas with two lights: the wax candle (from the Dining Room) for places 14-18, the astronomer's lantern for place 23. | Uses the dark-place feature like Robin Hood and Peter. `turn candle` once is enough for the five mouse places. |
| DD7 | One shut way: the Hall (5) `in` to the Old Wardrobe (30), opened with the brass key from Godfather Drosselmeier's workshop: `open wardrobe`. | In the book the way to the Doll Kingdom goes through the wardrobe and the sleeve of the father's travelling coat. The `open` command accepts any object nickname (§3, fact 6), so `open wardrobe` works while the key is carried. The key is the game's addition. |
| DD8 | The Long Road of Fifteen Years (27) is a loop (n, s, nw, ne go back to it). | The clockmaker and the astronomer searched for fifteen years (book, chapter 9). Same joke as Winnie's Larch Spinney. |
| DD9 | Five finish missions: the midnight battle, the Hard Nut as told, the Hard Nut changed, the feast at the Marzipan Castle and Christmas morning. | D4. The Christmas-morning mission is the book's real ending (the crowns, the nephew, the proposal). |
| DD10 | The tomcat for mission 3 is in the dark hole under the hearth, not in the Nursery. | So the changed ending needs more work (lantern, tomcat, nut) than the book's ending (nut only). |
| DD11 | No get-able item is in a mission room except the sabre in Fritz's Room (mission 7). The bonus drops are in Marie's Bedroom, which has no mission. | A `get` or `drop` in a mission room runs that mission's check (§3, fact 8). The sabre stays with Fritz (book: Fritz gives it). In Fritz's Room `get sabre` prints the hussars hint, or completes mission 7 when the drum is carried. Accepted, as Winnie DD13. |
| DD12 | Start places: 1 (the Parlour), 7 (Marie's Bedroom), 11 (the Study), 12 (the Front Door). All in the house. | The story starts at home on Christmas Eve. |
| DD13 | Maximum 5 objects carried. | Same as the other story games. No walkthrough needs more than 3. |
| DD14 | Greeting: "Merry Christmas! Mind the mice!" | Short and new. |
| DD15 | Marie meets the Mouse King's demands with sugarplums and gingerbread (mission 8). | Book, chapter 10: his first demand. |
| DD16 | The sabre comes "from a retired colonel of cuirassiers". | Book, chapter 11 (1853 text). |
| DD17 | The mice are caught and carried away, not killed (mission 9). | A children's game. |

### 2.3 Open questions

| # | Question | Who | Status |
| :- | :--- | :--- | :--- |
| Q1 | File name of the menu icon. Put it in `shared/common/src/commonMain/composeResources/drawable`. Recommended: a 1024 × 1024 PNG with no text on it (like the other game icons), quantized to 256 colours in Phase 4. The icon must be an original design: no copy of the ballet's costumes or posters, the Disney film, the Sendak illustrations or any other illustrated edition (§4). | Owner (another agent makes it) | Answered 2026-12-15: **`nutcracker_soldier.png`** (D9; resource name `nutcracker_soldier`; 1024 × 1024, palette PNG, 108,865 bytes, an original toy-soldier design with no text; committed in `8997671`, not made by this plan). The alternative `unused_drawables/nutcracker.png` is not used. Phase 4 is unblocked. |
| Q2 | Trademarks. "Nutcracker" is a common word, but other companies can hold marks that contain it in class 9 (software) and class 41 (games online). Options: (a) keep the title and do a trademark search before release (USPTO, EUIPO, UK IPO) for "NUTCRACKER" and "NUTCRACKER AND THE MOUSE KING"; (b) release with no search. | Owner | Open. Recommended: (a). It does not block Phases 0-6. This plan is not legal advice. |
| Q3 | Keep `nutcracker_game/drafts` after the work is done? | Owner | Answered 2026-12-15: **Yes, keep `drafts/` and `tools/`** (D10, "drafts are good to keep"; committed in `8997671`, like `peter_game` and `winnie_game`). |

---

## 3. Engine facts and gotchas

These facts are from `GengameKotlin.kt`, `util/DatabaseLoader.kt`, the Winnie plan (`.artifacts/WINNIES_HUNNY_GAME_PLAN.md`)
and the verification run of §8. The Nutcracker data follows all of them.

1. Every mission uses the verb `start`, and each room has at most one mission. The engine gives each player one
   random mission. The other missions give the non-owner points.
2. Places and objects are numbered 1..N with no gaps. Nicknames are unique, one lower-case word, and not parser words
   (`n`, `get`, `open`, `golden`, `old`, `small`, …: see `RESERVED` in `tools/nutcracker_design.py`). The parser
   compares whole words (`equals`, no prefixes).
3. Place names include their preposition ("in the Hall"). The engine prints "You are " + name.
4. A dark place names its light object in the "Object Dependency" column, and its "Alternate Description" is the dark
   text. The light object has the verbs `get,turn` and the status `off`. `turn <light>` works only in a dark place
   whose light is that object, and only when the player carries it. It toggles: a second `turn` switches it off.
5. A dark place name must start with "in ", "on " or "at ". All Nutcracker dark places do.
6. A shut way is a negative exit number. To open it, carry an object with the verb `open` whose "Place to
   drop/open" is the target room, and type `open <nickname>`. `openDoor()` does not look at the nickname: any object
   nickname works, so `open wardrobe` works while the key is carried. It opens the way for **all players**. With
   nothing carried it prints "You are not ready for this action.".
7. `cantGo` prints the place's message for **any** blocked direction when the message is not empty. So the
   message of place 5 starts with "You can't go that way."
8. `get` or `drop` in a mission room runs that mission's check. It prints the mission's error text as a hint, or it
   completes the mission when the player carries the items.
9. A finish mission ends the game for the player who completes it, also when it is not that player's mission. Mission
   points repeat. Missions do not use up the items. The engine accepts any number of finish missions (`checkGoal`).
10. `get` of an item that is already carried prints nothing.
11. Score = myPoints + savedPoints + placePoints − movements. A `drop` in the object's drop place adds "Points
    dropping" to savedPoints.
12. The engine prints "Welcome to %s!" with the master title, "Your goal is to %s" with the mission name, and
    "You are %s" with the place name.
13. CSV rules: no `%` in any text (the engine uses printf). Quote fields that contain commas. One row per line.
14. **The engine tests rewrite two tracked files:**
    `feature/shared/common/src/commonMain/composeResources/files/funhouse/funhouse_multi.sav.json` and
    `…/funhouse_single.sav.json`. After every test run (even if a test fails; do not chain with `&&`), restore them:
    `git checkout -- feature/shared/common/src/commonMain/composeResources/files/funhouse/`.
15. If there is no icon mapping, `GameImageMapper.kt` returns `Res.drawable.funhouse` (the `else` branch). So the
    game works before Phase 4.
16. An exit to the same place is accepted. The engine prints the place again (`testLongRoadGoesRound`).
17. The full-word diagonals (`southwest`, `northeast`, …) are in the code since the Winnie work (D10 of that plan).

---

## 4. Rights and content rules

This section records the rules the design follows. It is not legal advice. The owner decides. Checked 2026-12-15.

- **The book:** E. T. A. Hoffmann, *Nussknacker und Mausekönig*, 1816. Hoffmann died in 1822. The text is in the
  public domain in every country.
- **Old translations:** the 1853 English translation by Mrs. St. Simon (Wikisource) and Alexandre Dumas's French
  adaptation (1844) are in the public domain. The game text is new; it does not copy any translation. Modern
  translations (for example 20th-century ones) are protected and are not used.
- **The ballet** (Tchaikovsky, Petipa and Ivanov, 1892) is in the public domain, but later productions and their
  choreography (for example Balanchine, 1954) are protected. To keep clear of all of them, the game uses nothing from
  the ballet: no Clara as the heroine, no Sugar Plum Fairy, no Land of Sweets, no Mother Ginger, no Waltz of the
  Flowers or Snowflakes, no Prince Coqueluche, no music.
- **Films and toys:** Disney's *The Nutcracker and the Four Realms* (2018) and its inventions (the Four Realms, Mother
  Ginger as a villain, Phillip), *Barbie in the Nutcracker* (Mattel, 2001), *The Nutcracker Prince* (1990) and the
  Sendak illustrated edition (1984) are protected. The game uses none of them.
- **Trademarks:** see Q2. The game list and the menu label say "Nutcracker", a common word.
- **Do not use** (the test `testNoWordsFromOtherAdaptations` checks these words in all six data files):
  "sugar plum fairy" (also "sugar-plum fairy", "sugarplum fairy", "plum fairy"), "land of sweets", "mother ginger",
  "waltz of the flowers", "snowflake", "coqueluche", "four realms", "drosselmeyer", "tchaikovsky", "balanchine",
  "disney", "barbie", "mattel", "masha", "nutcracker prince", "clara stahlbaum".
- **Use the book's things:** the glass wig and the black eye patch, the gilt owl on the clock, Drosselmeier's castle
  with the little moving people, Fritz's hussars, the white ribbon, Miss Clara's bed, the Mouse King with seven heads
  and seven crowns, Marie's left shoe, the glass cabinet, the sugarplums and gingerbread, the sabre, the fox-fur coat
  and the cedar stairs in the wardrobe, the sausage feast, Dame Mouserinks, the cats in the nursery, the court
  astronomer, the fifteen years, Nuremberg, Krakatuk, the seven steps backwards, the Doll Kingdom places (DD2), the
  apes in red jackets, the dolphins and swans of Rose Lake, the obelisk of Confectionville, Giant Sweet-tooth, the four
  sisters and the golden mortar, and the ending (the crowns, the nephew, "a year and a day").
- **Short pieces of old text:** only "a year and a day" and the name "Prince Fakardin" (Marie's storybook). All other
  text is new.
- **The app earns money:** it shows real ads on Android and iOS (`gcadslib`). So the game is commercial use. A public
  domain book can be used commercially.
- **Disclaimer** (about pages and the last line of `nutcracker.md`): the characters and places come from Hoffmann's
  book, which is in the public domain; the game does not use the ballet, its music, or any film or illustrated
  edition; it is not made, approved or sponsored by any ballet, film or toy company.
- Sources: [Nutcracker and Mouse-King, 1853 translation (Wikisource)](https://en.wikisource.org/wiki/Nutcracker_and_Mouse-King),
  [The Nutcracker and the Mouse King (Wikipedia)](https://en.wikipedia.org/wiki/The_Nutcracker_and_the_Mouse_King).

---

## 5. Game design

The source of the design is `tools/nutcracker_design.py` (map, objects, missions, walkthroughs) and
`tools/nutcracker_content.py` (all texts). The tables below are copies. Make them again with
`python3 -B .artifacts/nutcracker_game/tools/nutcracker_design.py --md` if you change the model.

### 5.1 Story

The player is Marie Stahlbaum, seven years old. It is Christmas Eve. Godfather Drosselmeier gave her a nutcracker, and
Fritz broke his teeth. At midnight the tall clock whirrs, the floor cracks open, and the Mouse King comes out with
seven heads and seven crowns.

- **The midnight battle (ends the game).** Marie gives the Nutcracker Fritz's little sabre and throws her left shoe at
  the Mouse King.
- **The Hard Nut, as the tale tells it (ends the game).** Through the Tall Clock, Marie goes back into Drosselmeier's
  tale. She brings the nut Krakatuk from Nuremberg. The young man cracks it, but on the seventh step he treads on Dame
  Mouserinks and becomes the Nutcracker. Marie knows his secret.
- **The Hard Nut, changed (ends the game).** Marie also brings the tomcat. Dame Mouserinks runs away, and the seventh
  step is safe. But in the morning the Nutcracker still smiles at her from the cabinet.
- **The feast at the Marzipan Castle (ends the game).** Through the wardrobe, Marie crosses the Doll Kingdom with a
  golden fruit and a box of bonbons for the Nutcracker's four sisters. She wakes up in her own bed.
- **Christmas morning (ends the game).** Marie shows Godfather Drosselmeier the seven crowns. His nephew comes from
  Nuremberg, asks her to be his queen, and after a year and a day she goes to the Doll Kingdom.
- **Mend the Nutcracker's jaw** with the white ribbon.
- **Wake Fritz's hussars** with the toy drum.
- **Buy one quiet night** from the Mouse King with sugarplums and gingerbread.
- **Save the King's sausages** with the court clockmaker's mousetrap.
- **Cure Gingerbread Town's toothache** with a flask of orgeat.

Places to visit with no mission: the Tall Clock, the Kitchen, the Study, Louise's Room, the workshop, the mouse larder
(Miss Trutchen), the astronomer's tower, the Long Road, Nuremberg, the Christmas Wood, Orgeat Lake, Rose Lake,
Confectionville and the Marzipan Tower.

### 5.2 Map (43 places)

Exits are listed as in the design model; the CSV columns are S, N, W, E, SW, SE, NW, NE, Up, Down, In, Out.

| # | Place | Exits | Points | Dark (light) |
| :- | :--- | :--- | :- | :--- |
| 1 | in the Christmas Parlour | n 5, e 2, w 3, s 4 | 5 |  |
| 2 | at the Glass Toy Cabinet | w 1, down 14 | 10 |  |
| 3 | at the Tall Clock | e 1, in 19 | 10 |  |
| 4 | in the Dining Room | n 1, e 10 | 5 |  |
| 5 | in the Hall | s 1, up 6, w 11, n 12, in 30 (locked) | 5 |  |
| 6 | on the Stairs | down 5, n 7, e 8, w 9 | 5 |  |
| 7 | in Marie's Bedroom | s 6 | 5 |  |
| 8 | in Fritz's Room | w 6 | 10 |  |
| 9 | in Louise's Room | e 6 | 10 |  |
| 10 | in the Kitchen | w 4 | 5 |  |
| 11 | in Doctor Stahlbaum's Study | e 5 | 10 |  |
| 12 | at the Front Door | s 5, in 5, e 13 | 5 |  |
| 13 | in Godfather Drosselmeier's Workshop | w 12, out 12 | 15 |  |
| 14 | in the Mouse Hole | up 2, e 15 | 15 | dark (`candle`) |
| 15 | in the Mouse Tunnels | w 14, n 16, e 17 | 10 | dark (`candle`) |
| 16 | in the Mouse Larder | s 15 | 10 | dark (`candle`) |
| 17 | at the Mouse Guards' Post | w 15, down 18 | 10 | dark (`candle`) |
| 18 | in the Mouse King's Hall | up 17 | 20 | dark (`candle`) |
| 19 | inside the Tall Clock | out 3, down 20 | 15 |  |
| 20 | at the Palace Gate | up 19, n 21, w 27 | 10 |  |
| 21 | in the King's Throne Room | s 20, e 22, w 24, n 25 | 10 |  |
| 22 | in the Royal Kitchen | w 21, down 23 | 10 |  |
| 23 | in the Hole under the Kitchen Hearth | up 22 | 20 | dark (`lantern`) |
| 24 | in Princess Pirlipat's Nursery | e 21 | 15 |  |
| 25 | in the Court Clockmaker's Workroom | s 21, up 26 | 10 |  |
| 26 | at the top of the Court Astronomer's Tower | down 25 | 15 |  |
| 27 | on the Long Road of Fifteen Years | e 20, w 28, n 27, s 27, nw 27, ne 27 | 5 |  |
| 28 | at the Gate of Nuremberg | e 27, in 29 | 10 |  |
| 29 | in the Workshop of Christoph Zacharias Drosselmeier | out 28 | 15 |  |
| 30 | inside the Old Wardrobe | out 5, up 31 | 15 |  |
| 31 | on Candy Meadow | down 30, n 32 | 10 |  |
| 32 | at the Almond-and-Raisin Gate | s 31, n 33 | 10 |  |
| 33 | in the Christmas Wood | s 32, e 34 | 10 |  |
| 34 | by the Orange Brook | w 33, e 35 | 5 |  |
| 35 | on the Bank of the Lemonade River | w 34, n 36, e 37 | 5 |  |
| 36 | at Orgeat Lake | s 35 | 10 |  |
| 37 | in Gingerbread Town | w 35, e 38 | 10 |  |
| 38 | in Bonbon Town | w 37, e 39 | 10 |  |
| 39 | on Rose Lake | w 38, e 40 | 10 |  |
| 40 | in the Market Square of Confectionville | w 39, n 41 | 10 |  |
| 41 | in the Great Hall of the Marzipan Castle | s 40, e 42, up 43 | 15 |  |
| 42 | in the Castle Kitchen | w 41 | 15 |  |
| 43 | at the top of the Marzipan Tower | down 41 | 15 |  |

Regions: the Stahlbaum house (1-13); under the floorboards (14-18); long ago, the tale of the Hard Nut (19-29); the
Doll Kingdom (30-43). `drafts/NUTCRACKER_GUIDE.md` has the map by region.

### 5.3 Objects (68)

Wt = weight (0 = cannot be taken). Pts drop = bonus for a drop in the drop place. Drop/open place = the drop
place, or the room that `open` makes reachable.

| # | Object name | Nickname | Loc | Wt | Pts drop | Drop/open place | Pts take | Status | Verbs |
| :- | :--- | :--- | :- | :- | :- | :- | :- | :--- | :--- |
| 1 | a wax candle | `candle` | 4 | 1 | 0 | 0 | 5 | off | get,turn |
| 2 | the Christmas tree | `tree` | 1 | 0 | 0 | 0 | 0 |  |  |
| 3 | Fritz | `fritz` | 1 | 0 | 0 | 0 | 0 |  | start |
| 4 | Godfather Drosselmeier's castle | `castle` | 1 | 0 | 0 | 0 | 0 |  |  |
| 5 | the Nutcracker | `nutcracker` | 2 | 0 | 0 | 0 | 0 |  | start |
| 6 | the glass toy cabinet | `cabinet` | 2 | 0 | 0 | 0 | 0 |  |  |
| 7 | Miss Clara, a new doll | `clara` | 2 | 0 | 0 | 0 | 0 |  |  |
| 8 | the tall clock | `clock` | 3 | 0 | 0 | 0 | 0 |  |  |
| 9 | a gilt owl | `owl` | 3 | 0 | 0 | 0 | 0 |  |  |
| 10 | a dish of sugarplums | `sugarplums` | 4 | 1 | 0 | 0 | 5 |  | get |
| 11 | some gingerbread men | `gingerbread` | 4 | 1 | 0 | 0 | 5 |  | get |
| 12 | the Christmas table | `table` | 4 | 0 | 0 | 0 | 0 |  |  |
| 13 | the old wardrobe | `wardrobe` | 5 | 0 | 0 | 0 | 0 |  |  |
| 14 | a toy drum | `drum` | 6 | 1 | 0 | 0 | 10 |  | get |
| 15 | Marie's left shoe | `shoe` | 7 | 1 | 0 | 0 | 10 |  | get |
| 16 | Marie's bed | `bed` | 7 | 0 | 0 | 0 | 0 |  |  |
| 17 | Fritz's hussars | `hussars` | 8 | 0 | 0 | 0 | 0 |  | start |
| 18 | a little silver sabre | `sabre` | 8 | 1 | 0 | 0 | 15 |  | get |
| 19 | a white ribbon | `ribbon` | 9 | 1 | 0 | 0 | 10 |  | get |
| 20 | a sewing basket | `basket` | 9 | 0 | 0 | 0 | 0 |  |  |
| 21 | a basket of walnuts | `walnuts` | 10 | 1 | 0 | 0 | 5 |  | get |
| 22 | the cook | `cook` | 10 | 0 | 0 | 0 | 0 |  |  |
| 23 | a storybook of fairy tales | `storybook` | 11 | 1 | 0 | 0 | 5 |  | get,read |
| 24 | a doctor's bag | `bag` | 11 | 0 | 0 | 0 | 0 |  |  |
| 25 | Godfather Drosselmeier | `godfather` | 12 | 0 | 0 | 0 | 0 |  | start |
| 26 | fresh snow | `snow` | 12 | 0 | 0 | 0 | 0 |  |  |
| 27 | a little brass key | `key` | 13 | 1 | 0 | 30 | 15 |  | get,open |
| 28 | a wall of clocks | `clocks` | 13 | 0 | 0 | 0 | 0 |  |  |
| 29 | a spare glass wig | `wig` | 13 | 0 | 0 | 0 | 0 |  |  |
| 30 | a little mousedoor in the wainscot | `mousedoor` | 14 | 0 | 0 | 0 | 0 |  | start |
| 31 | hundreds of little footprints | `footprints` | 15 | 0 | 0 | 0 | 0 |  |  |
| 32 | Miss Trutchen, the old doll | `trutchen` | 16 | 1 | 50 | 7 | 10 |  | get |
| 33 | a heap of stolen crumbs | `crumbs` | 16 | 0 | 0 | 0 | 0 |  |  |
| 34 | two mouse sentries | `sentries` | 17 | 0 | 0 | 0 | 0 |  |  |
| 35 | seven little golden crowns | `crowns` | 18 | 1 | 0 | 0 | 20 |  | get |
| 36 | a throne of nutshells | `nutshells` | 18 | 0 | 0 | 0 | 0 |  |  |
| 37 | brass wheels and gears | `gears` | 19 | 0 | 0 | 0 | 0 |  |  |
| 38 | the palace guards | `guards` | 20 | 0 | 0 | 0 | 0 |  |  |
| 39 | the King | `king` | 21 | 0 | 0 | 0 | 0 |  |  |
| 40 | the nephew, a young man who never wore boots | `nephew` | 21 | 0 | 0 | 0 | 0 |  | start |
| 41 | the Queen | `queen` | 22 | 0 | 0 | 0 | 0 |  | start |
| 42 | a long row of sausages | `sausages` | 22 | 0 | 0 | 0 | 0 |  |  |
| 43 | a big purring tomcat | `tomcat` | 23 | 1 | 0 | 0 | 15 |  | get |
| 44 | Dame Mouserinks | `mouserinks` | 23 | 0 | 0 | 0 | 0 |  |  |
| 45 | Princess Pirlipat | `pirlipat` | 24 | 0 | 0 | 0 | 0 |  | start |
| 46 | six nurses with cats on their laps | `nurses` | 24 | 0 | 0 | 0 | 0 |  |  |
| 47 | a mousetrap | `mousetrap` | 25 | 1 | 0 | 0 | 10 |  | get |
| 48 | the court clockmaker | `clockmaker` | 25 | 0 | 0 | 0 | 0 |  |  |
| 49 | the court astronomer | `astronomer` | 26 | 0 | 0 | 0 | 0 |  |  |
| 50 | a big brass telescope | `telescope` | 26 | 0 | 0 | 0 | 0 |  |  |
| 51 | a crooked signpost | `signpost` | 27 | 0 | 0 | 0 | 0 |  | read |
| 52 | the astronomer's lantern | `lantern` | 26 | 2 | 0 | 0 | 5 | off | get,turn |
| 53 | a broken wagon | `wagon` | 28 | 0 | 0 | 0 | 0 |  |  |
| 54 | Christoph Zacharias Drosselmeier, the puppetmaker | `puppetmaker` | 29 | 0 | 0 | 0 | 0 |  |  |
| 55 | the nut Krakatuk | `krakatuk` | 29 | 1 | 0 | 0 | 25 |  | get |
| 56 | Doctor Stahlbaum's fox-fur coat | `coat` | 30 | 0 | 0 | 0 | 0 |  |  |
| 57 | sparkling sugar grass | `grass` | 31 | 0 | 0 | 0 | 0 |  |  |
| 58 | six apes in red jackets | `apes` | 32 | 0 | 0 | 0 | 0 |  |  |
| 59 | a golden fruit | `fruit` | 33 | 1 | 0 | 0 | 10 |  | get |
| 60 | sugar shepherds and shepherdesses | `shepherds` | 33 | 0 | 0 | 0 | 0 |  |  |
| 61 | a flask of orgeat | `orgeat` | 36 | 1 | 0 | 0 | 10 |  | get |
| 62 | the townsfolk of Gingerbread Town | `townsfolk` | 37 | 0 | 0 | 0 | 0 |  | start |
| 63 | a box of bonbons | `bonbons` | 38 | 1 | 0 | 0 | 10 |  | get |
| 64 | a shellboat with two dolphins | `shellboat` | 39 | 0 | 0 | 0 | 0 |  |  |
| 65 | a tall sugar obelisk | `obelisk` | 40 | 0 | 0 | 0 | 0 |  |  |
| 66 | a golden mortar | `mortar` | 41 | 2 | 50 | 7 | 10 |  | get |
| 67 | the Nutcracker's four sisters | `sisters` | 42 | 0 | 0 | 0 | 0 |  | start |
| 68 | the bitten roof of the tower | `roof` | 43 | 0 | 0 | 0 | 0 |  |  |

Readable objects: the storybook (23) and the signpost (51).

### 5.4 Missions (10)

| # | Mission | Ends game | Points (owner / other) | Room | Command | Items |
| :- | :--- | :- | :--- | :- | :--- | :--- |
| 1 | help the Nutcracker win the midnight battle | Yes | 400 / 70 | 2 | `start nutcracker` | sabre (18), shoe (15) |
| 2 | crack the nut Krakatuk, as the tale tells it | Yes | 350 / 60 | 21 | `start nephew` | krakatuk (55) |
| 3 | crack the nut Krakatuk, and change the tale | Yes | 450 / 80 | 24 | `start pirlipat` | krakatuk (55), tomcat (43) |
| 4 | go to the feast at the Marzipan Castle | Yes | 400 / 70 | 42 | `start sisters` | fruit (59), bonbons (63) |
| 5 | show the seven crowns on Christmas morning | Yes | 400 / 70 | 12 | `start godfather` | crowns (35) |
| 6 | mend the Nutcracker's jaw | No | 100 / 20 | 1 | `start fritz` | ribbon (19) |
| 7 | wake Fritz's hussars | No | 100 / 20 | 8 | `start hussars` | drum (14) |
| 8 | buy one quiet night from the Mouse King | No | 150 / 30 | 14 | `start mousedoor` | sugarplums (10), gingerbread (11) |
| 9 | save the King's sausages | No | 150 / 30 | 22 | `start queen` | mousetrap (47) |
| 10 | cure the toothache of Gingerbread Town | No | 150 / 30 | 37 | `start townsfolk` | orgeat (61) |

### 5.5 Shut way

| From | To | Opened by | Command in help | Message when shut (the tests check it) |
| :- | :- | :--- | :--- | :--- |
| 5 the Hall (in) | 30 | key (27) | `open wardrobe` | "You can't go that way. The doors of the old wardrobe are locked, and there is no key in the lock. Godfather Drosselmeier mends every lock and every clock in town, so perhaps he has a key. Carry the key, then type open wardrobe." |

### 5.6 Dark places

| Places | Light | Where the light is | Command |
| :--- | :--- | :--- | :--- |
| 14, 15, 16, 17, 18 (under the floorboards) | wax candle (1) | the Dining Room (4) | `turn candle`, once |
| 23 (the hole under the Kitchen Hearth) | the astronomer's lantern (52) | the Astronomer's Tower (26) | `turn lantern` |

### 5.7 Bonus drops (+50 saved points each)

- Miss Trutchen (32, from the Mouse Larder) dropped in Marie's Bedroom (7).
- The golden mortar (66, from the Great Hall of the Marzipan Castle) dropped in Marie's Bedroom (7).

### 5.8 Walkthroughs

All walkthroughs start in the Christmas Parlour (1). The tests first walk there from the random start place:

| Start | Route to the Parlour |
| :- | :--- |
| 1 | (none) |
| 7 | s, down, s |
| 11 | e, s |
| 12 | s, s |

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

---

## 6. Files to add and change

### 6.1 New data files

Copy the six data drafts (see Attachments) to `shared/common/src/commonMain/composeResources/files`. Main values:

- `nutcracker.csv`: Title `Nutcracker and the Mouse King`, places file `nutcrackerplaces`, objects file
  `nutcrackerobjects`, goals file `nutcrackergoals`, maximum objects `5`, savefile `nutcracker`, helpfile
  `nutcracker.md`, start places `"1,7,11,12"`.
- `nutcracker.json`: a copy of `winnie.json` with the Nutcracker names, `menuTitle` "Nutcracker", the description,
  the greeting and `startPlaces` [1, 7, 11, 12].
- `nutcracker.md`: the structure of `winnie.md`: story, tips (`turn candle`, `open wardrobe`, the clock, the long road,
  the two endings, an example `start fritz`), the world, commands, multi-player and the disclaimer as the last line.

### 6.2 Code wiring (5 files)

`drafts/wiring.patch` has all these changes. From the repository root run
`git apply --check .artifacts/nutcracker_game/drafts/wiring.patch`, then
`git apply .artifacts/nutcracker_game/drafts/wiring.patch` (without `--index`, so nothing is staged). If the check
fails, make the changes by hand. Every new line goes after the matching Winnie line:

1. `feature/funhouse-engine-kotlin/src/commonMain/kotlin/utils/Utils.kt`
   - In `installFiles()`, after the `// winnie` block, add a `// nutcracker` block that calls `installFile` for
     `nutcracker.json`, `nutcracker.csv`, `nutcrackergoals.csv`, `nutcrackerobjects.csv`, `nutcrackerplaces.csv` and
     `nutcracker.md`.
   - In `getGenreForNickname`, after the Winnie line, add
     `"nutcracker", "nutcrackersingle" -> GameGenre.ADVENTURE`.
   - At the end of the file (after `defaultWinnieGameSingle`), add `defaultNutcrackerGame` and
     `defaultNutcrackerGameSingle`:

```kotlin
val defaultNutcrackerGame = Game(
    gameName = "nutcracker",
    nickName = "nutcracker",
    multiPlayer = true,
    gameType = GameType.MULTIPLAYER,
    gameGenre = GameGenre.ADVENTURE,
    saveFilePrefix = "nutcracker",
    title = "Nutcracker and the Mouse King\nMulti Player",
    menuTitle = "Nutcracker",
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
```

   `defaultNutcrackerGameSingle` is the same, but: `gameName`, `nickName` and `saveFilePrefix` = `"nutcrackersingle"`,
   `multiPlayer = false`, no `gameType` line, `title = "Nutcracker and the Mouse King\nSingle Player"`. (Copy the
   pattern of `defaultWinnieGameSingle`.)

2. `feature/funhouse-engine-kotlin/src/commonMain/kotlin/jni/GengameKotlin.kt`, in `sendCommand`'s `about` `when`
   (near line 487), after the Winnie line:
   `"nutcracker", "nutcrackersingle" -> "Nutcracker and the Mouse King\nVersion 1.0\nFrom the 1816 book by E. T. A. Hoffmann."`

3. `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/models/DefaultGameList.kt`, after
   `defaultWinnieGameSingle,`:
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultNutcrackerGame,` and
   `com.funhouse.feature.funhouseenginekotlin.utils.defaultNutcrackerGameSingle,`

4. `composeApp/src/commonMain/kotlin/com/gepetto/funhouse/intentprocessors/FunHouseIntentProcessor.kt`,
   `isThreadBasedGame` (near line 686): at the end of the engine-games condition (after `"winniesingle"`), add
   `|| game.nickName == "nutcracker" || game.nickName == "nutcrackersingle"`.

5. `composeApp/src/wasmJsMain/kotlin/main.kt`, in `fileNames`, after the Winnie files:
   `"nutcracker.csv", "nutcrackerplaces.csv", "nutcrackerobjects.csv", "nutcrackergoals.csv",` and
   `"nutcracker.json", "nutcracker.md",`

### 6.3 Icon

The file is `shared/common/src/commonMain/composeResources/drawable/nutcracker_soldier.png` (Q1, D9). Resource name
`nutcracker_soldier`. Do not move, rename or change it.

1. Check it: `python3 -c "from PIL import Image; im = Image.open('shared/common/src/commonMain/composeResources/drawable/nutcracker_soldier.png'); print(im.mode, im.size)"`
   prints `P (1024, 1024)`, and the file is about 109 KB.
2. It is already a palette PNG (mode `P`) under 300 KB, so **skip this step**. Only if the owner later gives a
   bigger file: make it smaller with 256 colours, as for Winnie. If the PNG has no transparent pixel, convert to RGB first;
   if it has transparent pixels, quantize the RGBA image and look at the edges after. Keep any backup **outside** the
   repository (for example in `/tmp`):

   ```bash
   python3 - <<'EOF'
   from PIL import Image
   p = "shared/common/src/commonMain/composeResources/drawable/<file>.png"
   im = Image.open(p)
   print(im.mode, im.size, "transparent" if im.mode == "RGBA" and im.getextrema()[3][0] < 255 else "opaque")
   if im.mode == "RGBA" and im.getextrema()[3][0] == 255:
       im = im.convert("RGB")
   im.quantize(colors=256, method=Image.Quantize.FASTOCTREE if im.mode == "RGBA" else Image.Quantize.MEDIANCUT,
               dither=Image.Dither.FLOYDSTEINBERG).save(p, optimize=True)
   EOF
   ```

   Look at the result and compare it with the original.
3. In `shared/common/src/commonMain/kotlin/com/funhouse/shared/common/utils/GameImageMapper.kt`:
   - After `import com.funhouse.shared.common.generated.resources.willies_hunny` (line 36 at `e5560f9`), add
     `import com.funhouse.shared.common.generated.resources.nutcracker_soldier`.
   - After `"winnie", "winniesingle" -> Res.drawable.willies_hunny` (line 77 at `e5560f9`), add
     `"nutcracker", "nutcrackersingle" -> Res.drawable.nutcracker_soldier`.
4. `drafts/NUTCRACKER_GUIDE.md` and `tools/nutcracker_guide.py` already name the icon (Rev 2). Nothing to do.

### 6.4 Tests

Copy `drafts/NutcrackerGameTest.kt` to
`feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/NutcrackerGameTest.kt`. §8 lists
what it checks.

### 6.5 Docs

Line numbers are verified at commit `e5560f9` (the same app/doc files as at `15db1d0`, except `.agents/TODO.txt` line 1
was ticked `[x]` in `e5560f9`). Check them again before you edit.

| File | Change |
| :--- | :--- |
| `feature/funhouse-engine-kotlin/NUTCRACKER_GUIDE.md` | New. Copy `drafts/NUTCRACKER_GUIDE.md`. |
| `.agents/AGENTS.md` line 27 | "…*Robin Hood*, and *Winnie's Hunny*." → "…*Robin Hood*, *Winnie's Hunny*, and *Nutcracker and the Mouse King*." |
| `.agents/AGENTS.md` | Phase 0 (step 0.4): after line 3 (`See .docs/HOW_IT_WORKS.md …`), add an empty line and the line `Active plan: .artifacts/NUTCRACKER_GAME_PLAN.md (new game Nutcracker and the Mouse King). It is a living document: read its status header, changelog and bug tracker before you continue the work, and update them as you go.` Phase 6 (step 6.5): remove both lines again. |
| `.agents/TODO.txt` | Keep every line of the owner (all 13 existing lines are `[x]` since `e5560f9`). At the end of the `[x]` list (line 14), add `[x] Nutcracker and the Mouse King game (plan: .artifacts/NUTCRACKER_GAME_PLAN.md)`. |
| `.docs/HOW_IT_WORKS.md` line 4 | Add "; updated <date> (Nutcracker and the Mouse King game)" to the date note (after "(Winnie's Hunny game)"). |
| `.docs/HOW_IT_WORKS.md` lines 16-17 | "41 game entries (`DefaultGameList.kt`, 40 on iOS)" → "**43** game entries (`DefaultGameList.kt`, **42** on iOS)". "eight text adventures that several players can play together" → "**nine** …". Count again before you write it. |
| `.docs/HOW_IT_WORKS.md` line 60 | "…Robin Hood, Winnie's Hunny" → "…Robin Hood, Winnie's Hunny, Nutcracker" |
| `.docs/HOW_IT_WORKS.md` line 114 | "(126 files)" → "(**132** files)" (+6). Count again before you write it: `ls shared/common/src/commonMain/composeResources/files \| wc -l`. |
| `.docs/HOW_IT_WORKS.md` line 139 | "runs Island, FunHouse, Aegis, Steam Boat, Pinocchio, Peter, Robin Hood and Winnie's Hunny in" → "runs Island, FunHouse, Aegis, Steam Boat, Pinocchio, Peter, Robin Hood, Winnie's Hunny and Nutcracker and the Mouse King in" |
| `README.md` line 30 | After `  * *Winnie's Hunny*` add `  * *Nutcracker and the Mouse King*`. |
| `about_en.md` … `about_pt.md` (`shared/common/src/commonMain/composeResources/files`) | Line 22: change "Robin Hood & Winnie's Hunny" to "Robin Hood, Winnie's Hunny & Nutcracker and the Mouse King" in all 6 files (keep each language's own words around the list). After the Winnie block (lines 51-53, before Lost Island), add the Nutcracker block below. |

Nutcracker blocks for the about pages (keep the empty line before and after; the book title stays in German):

- en:
  ```
  * **Nutcracker and the Mouse King**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, the Nutcracker and the other characters come from the book "Nussknacker und Mausekönig" (1816) by E. T. A. Hoffmann, which is in the public domain. The game does not use the ballet, its music, or any film or illustrated edition. This game is not made, approved or sponsored by any ballet, film or toy company.*
  ```
- de (heading like `**Das Spiel "Winnie's Hunny"**`):
  ```
  * **Das Spiel "Nutcracker and the Mouse King"**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, der Nussknacker und die anderen Figuren stammen aus dem Buch "Nussknacker und Mausekönig" (1816) von E. T. A. Hoffmann, das gemeinfrei ist. Das Spiel verwendet weder das Ballett noch dessen Musik noch eine Verfilmung oder illustrierte Ausgabe. Dieses Spiel wurde von keiner Ballett-, Film- oder Spielzeugfirma hergestellt, genehmigt oder gesponsert.*
  ```
- es:
  ```
  * **Nutcracker and the Mouse King**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, el Cascanueces y los demás personajes provienen del libro "Nussknacker und Mausekönig" (1816) de E. T. A. Hoffmann, que es de dominio público. El juego no usa el ballet, su música ni ninguna película o edición ilustrada. Este juego no ha sido creado, aprobado ni patrocinado por ninguna compañía de ballet, cine o juguetes.*
  ```
- fr:
  ```
  * **Nutcracker and the Mouse King**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, Casse-Noisette et les autres personnages viennent du livre "Nussknacker und Mausekönig" (1816) d'E. T. A. Hoffmann, qui est dans le domaine public. Le jeu n'utilise ni le ballet, ni sa musique, ni aucun film ou édition illustrée. Ce jeu n'est ni créé, ni approuvé, ni parrainé par une compagnie de ballet, de cinéma ou de jouets.*
  ```
- it:
  ```
  * **Nutcracker and the Mouse King**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, lo Schiaccianoci e gli altri personaggi provengono dal libro "Nussknacker und Mausekönig" (1816) di E. T. A. Hoffmann, che è di pubblico dominio. Il gioco non usa il balletto, la sua musica né alcun film o edizione illustrata. Questo gioco non è stato creato, approvato o sponsorizzato da alcuna compagnia di balletto, cinema o giocattoli.*
  ```
- pt:
  ```
  * **Nutcracker and the Mouse King**
    * Copyright © 2026 Valdetaro Consulting, LLC, DBA Gepetto Club.
    * *Marie, o Quebra-Nozes e os outros personagens vêm do livro "Nussknacker und Mausekönig" (1816) de E. T. A. Hoffmann, que está em domínio público. O jogo não usa o balé, a sua música nem nenhum filme ou edição ilustrada. Este jogo não foi criado, aprovado nem patrocinado por nenhuma companhia de balé, cinema ou brinquedos.*
  ```

Do not change `FUNHOUSEENGINE.md` (old, out of date) or `dictionary.txt`.

---

## 7. Phases

### Phase 0: Baseline
- [x] 0.1 `git status --short` in `~/valdetaro/FunHouse`. When Rev 5 was written on 2026-12-15, `HEAD` on `main` was
      commit `e5560f9` (if Rev 5 itself was committed afterwards, `HEAD` is one commit ahead touching only
      `.artifacts/NUTCRACKER_GAME_PLAN.md`). This plan, `.artifacts/nutcracker_game/`, `nutcracker_soldier.png`,
      `unused_drawables/nutcracker.png`, `.agents/GAME_IDEAS.md` and `.agents/TODO.txt` (all 13 lines `[x]`) are
      committed. If `git status --short` shows any uncommitted or untracked owner files, record and **preserve** them:
      never revert or delete them.
      Then check for code changes since `15db1d0` (the code base of the §8 verification run):
      `git diff --stat 15db1d0 HEAD -- . ':(exclude).artifacts' ':(exclude).agents/GAME_IDEAS.md' ':(exclude).agents/TODO.txt' ':(exclude)shared/common/src/commonMain/composeResources/drawable/nutcracker_soldier.png' ':(exclude)unused_drawables/nutcracker.png'`.
      At `e5560f9` (and after any plan-only commit) it prints nothing. If it lists any file of §6.2, §6.3 or §6.5, run
      `git apply --check` (§6.2) and check the line numbers and counts of §6.3 and §6.5 again before Phase 1.
- [x] 0.2 `python3 -B .artifacts/nutcracker_game/tools/nutcracker_design.py` prints
      `OK: 43 places, 68 objects, 10 goals; all routes and walkthroughs pass`.
      `python3 -B .artifacts/nutcracker_game/tools/nutcracker_content.py` prints `OK: … (5277 words)`, and
      `python3 -B .artifacts/nutcracker_game/tools/nutcracker_guide.py` prints `OK: wrote …/NUTCRACKER_GUIDE.md`.
      Neither tool may change the drafts (compare `md5 -q .artifacts/nutcracker_game/drafts/*` before and after running
      both). Make sure `tools/__pycache__` does not exist.
- [x] 0.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain` (`--rerun` forces the test
      task to run instead of skipping as `UP-TO-DATE`, without recompiling upstream modules). `--console=plain` does
      not print test counts to stdout, so verify `10 classes, 104 tests, 0 failures` from the JUnit XML files:
      `python3 -B -c "import glob,xml.etree.ElementTree as ET; xs=sorted(glob.glob('feature/funhouse-engine-kotlin/build/test-results/desktopTest/TEST-*.xml')); rs=[ET.parse(x).getroot().attrib for x in xs]; print(len(xs),'classes,',sum(int(r['tests']) for r in rs),'tests,',sum(int(r['failures'])+int(r['errors']) for r in rs),'failures')"`.
      Restore the `.sav.json` files (§3, fact 14). (Note: do not run `:composeApp:desktopTest` here;
      `DesktopUpdaterTest` has an unrelated pre-existing failure expecting `website/version.json` while the repository
      file is `website/versions.json`. Keep that out of scope.)
- [x] 0.4 Add the Active plan line to `.agents/AGENTS.md` (§6.5).

### Phase 1: Data files
- [x] 1.1 Copy the six data drafts to `shared/common/src/commonMain/composeResources/files` (§6.1):
      `cp .artifacts/nutcracker_game/drafts/nutcracker*.csv .artifacts/nutcracker_game/drafts/nutcracker.json .artifacts/nutcracker_game/drafts/nutcracker.md shared/common/src/commonMain/composeResources/files/`
- [x] 1.2 `grep -c '%' shared/common/src/commonMain/composeResources/files/nutcracker*` prints 0 for every file.

### Phase 2: Code wiring
- [x] 2.1 Apply `drafts/wiring.patch`
      (`git apply --check .artifacts/nutcracker_game/drafts/wiring.patch && git apply .artifacts/nutcracker_game/drafts/wiring.patch`),
      or make the 5 changes of §6.2 by hand.
- [x] 2.2 `git diff --stat` shows the 5 code files, plus the Phase 0.4 `.agents/AGENTS.md` line, this plan
      (`.artifacts/NUTCRACKER_GAME_PLAN.md`, because of the ticked boxes) and any baseline edits recorded in 0.1.

### Phase 3: Tests
- [x] 3.1 Copy `drafts/NutcrackerGameTest.kt` (§6.4):
      `cp .artifacts/nutcracker_game/drafts/NutcrackerGameTest.kt feature/funhouse-engine-kotlin/src/desktopTest/kotlin/com/funhouse/funhouse_engine/NutcrackerGameTest.kt`
- [x] 3.2 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --tests "com.funhouse.funhouse_engine.NutcrackerGameTest" --console=plain`:
      passes (`1 classes, 18 tests, 0 failures` in `build/test-results/desktopTest/TEST-*.xml`, using the XML check
      command from 0.3).
- [x] 3.3 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --console=plain`: passes (`11 classes, 122 tests, 0 failures`
      in `build/test-results/desktopTest/TEST-*.xml`).
- [x] 3.4 Restore the `.sav.json` files.

### Phase 4: Icon
- [x] 4.0 Owner: the icon is `nutcracker_soldier.png` in the drawable folder (Q1, D9, 2026-12-15). Leave
      `unused_drawables/` alone.
- [x] 4.1 Check the file (§6.3, step 1). No size reduction is needed (§6.3, step 2).
- [x] 4.2 Map it in `GameImageMapper.kt` (§6.3, step 3).
- [x] 4.3 `./gradlew :composeApp:compileKotlinDesktop` passes.

### Phase 5: Docs
- [x] 5.1 Add `feature/funhouse-engine-kotlin/NUTCRACKER_GUIDE.md`
      (`cp .artifacts/nutcracker_game/drafts/NUTCRACKER_GUIDE.md feature/funhouse-engine-kotlin/NUTCRACKER_GUIDE.md`).
- [x] 5.2 `.agents/AGENTS.md` line 27.
- [x] 5.3 `.docs/HOW_IT_WORKS.md` (lines 4, 16-17, 60, 114, 139). Count the games and `composeResources/files` again.
- [x] 5.4 `README.md`.
- [x] 5.5 The six `about_*.md` files (line 22 and the Nutcracker block).
- [x] 5.6 `.agents/TODO.txt` (keep every owner line; add the Nutcracker line).
- [x] 5.7 `git grep -n "Winnie's Hunny" -- '*.md' '*.txt'`: every doc line that lists the engine games also lists
      the Nutcracker game (short name `Nutcracker` on `.docs/HOW_IT_WORKS.md` line 60, matching `Robin Hood` there per
      §6.5; full title `Nutcracker and the Mouse King` everywhere else — except the Winnie guide, `winnie.md`,
      `dictionary.txt`, the Winnie about blocks and the plans in `.artifacts/`).

### Phase 6: Desktop verification (agent)
- [x] 6.1 `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain`: passes (`11 classes, 122 tests, 0 failures`
      in `build/test-results/desktopTest/TEST-*.xml`, using the XML check command from 0.3). Restore the `.sav.json`
      files (§3, fact 14).
- [x] 6.2 `./gradlew :composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` passes.
- [x] 6.3 `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` passes (Apple Silicon Mac).
- [ ] 6.4 Play on desktop. This step needs a tool that can take screenshots of the desktop and click and type in a
      window (for example a computer-use tool). Start the app in the background with `./gradlew :composeApp:run`. It
      opens a window with the title "FunHouse" (the first build can take some minutes). **If you have no such tool, do
      not guess the results:** move the checks below to the owner as step 7.7, write this in the status header and in
      §11, and continue with 6.5 and 6.6. Check:
      - "Nutcracker" shows once in the **Advent** category (single player; screen title "Adventure Games") and once
        in the **Multip** category (multi player; screen title "Multiplayer Games"), each with the
        `nutcracker_soldier` icon. The label "Nutcracker" is short and fits under the icon.
      - Single player: (if the profile has no saved handle yet, the terminal first asks `"Please enter your player handle:"`
        — enter one first) `"Welcome to Nutcracker and the Mouse King!"`, the `nutcracker.csv` intro description,
        `"Your goal is to …"`, `"Would you like instructions?"`, and (after `no`) `"You are …"` show.
      - Typing `help` shows `Available commands:`. Clicking the in-game **Help** button renders `nutcracker.md` (and its
        back arrow resumes the game). Typing `about` shows
        `"Nutcracker and the Mouse King / Version 1.0 / From the 1816 book by E. T. A. Hoffmann."`.
      - Walk to the Parlour (§5.8) and play walkthrough 6 and walkthrough 8 (with the dark Mouse Hole). `score` goes up.
      - In the Hall, try `in` without the key: the shut-way message shows.
      - Walk round the Long Road: `n`, `s`, `northwest` stay on the road, `w` goes to Nuremberg.
      - At the end of single-player checks, click the in-game **About** button (showing the `nutcracker_soldier` icon):
        it opens the game's About screen with `nutcracker_soldier`, `"Nutcracker and the Mouse King / From the 1816 book by E. T. A. Hoffmann. / Created in 2026."`,
        and `funhouselicense.txt`. (Clicking the back arrow from this screen returns to the game menu.)
      - In the main navigation, click **Info** to open the app About page and verify the Nutcracker credit shows in
        English. Check the other five languages as text:
        `grep -c "Nutcracker and the Mouse King" shared/common/src/commonMain/composeResources/files/about_*.md`
        prints 2 for each of the 6 files (line 22 and the heading).
      - Multi player: choose **Host a new game**; it starts with `"Welcome to Nutcracker and the Mouse King!"` and
        shows the `Hosting · <ip>:8082 · 1 player` subtitle under the title.
      - When you are done, close the window (or stop the Gradle task), then restore the `.sav.json` files.
- [x] 6.5 Remove the `Active plan:` line from `.agents/AGENTS.md` (§6.5). Restore the `.sav.json` files.
      `git status --short` shows only the modified and added app/doc files of §6, this plan
      (`M .artifacts/NUTCRACKER_GAME_PLAN.md`), and any baseline owner files recorded in 0.1.
      (`nutcracker_soldier.png`, `unused_drawables/nutcracker.png`, `.artifacts/nutcracker_game/` and
      `.agents/GAME_IDEAS.md` are already committed in `8997671` and `35d8626`, so they do not appear unless changed;
      keep `drafts/` per D10.) Nothing is staged (`git diff --cached --name-only` is empty).
- [x] 6.6 Update the status header and §11. Tell the owner what is ready to review.

### Phase 7: Owner steps
- [x] 7.1 Owner: give the icon file (Q1). Done 2026-12-15: `nutcracker_soldier.png` (D9, committed in `8997671`).
- [ ] 7.2 Owner: web tests (`./devserver`, then play Nutcracker in the browser).
- [ ] 7.3 Owner: read the texts (`nutcracker*.csv` and `nutcracker.md` in
      `shared/common/src/commonMain/composeResources/files` after Phase 1; before Phase 1, the same files in `drafts/`).
- [ ] 7.4 Owner: answer Q2 (trademark search before release).
- [ ] 7.5 Owner: review the diff, bump the version, commit.
- [ ] 7.6 Owner: on the iPhone, open the game once and check that the label "Nutcracker" and the icon look right.
- [ ] 7.7 Owner: only if the agent could not do 6.4 (no screen tool). Do the checks of 6.4.

---

## 8. Test plan

`NutcrackerGameTest.kt` (desktop, `kotlin.test`, uses `defaultNutcrackerGameSingle` and
`engine.start("nutcrackersingle", isMultiplayer = false)`):

| Test | Checks |
| :--- | :--- |
| `testNutcrackerDataFilesAreConsistent` | 43 places, 68 objects, 10 goals; title "Nutcracker and the Mouse King"; start places [1, 7, 11, 12]; numbers 1..N; every exit goes to a real place; six dark places, each with a get,turn light and a dark text; every shut way has a message and an object that opens it; nicknames are unique and not parser words; `wardrobe`, `key`, `candle` and `lantern` exist; one mission per room, `start` only, on a startable object in that room, with items that can be carried; five finish missions; no `%` in any text. |
| `testNoWordsFromOtherAdaptations` | None of the §4 words is in the six data files. |
| `testMission…` (10 tests) | Each walkthrough of §5.8. The test starts the game, reads the random start place, walks to the Parlour, then sends the commands. It checks: no parser error, one "Ok. You got it." per `get`, and the mission text (owner or non-owner) shows. |
| `testShutWayDarkPlaceMissingItemsAndAbout` | `start fritz` without the ribbon shows the hint; `in` from the Hall shows the shut-way message; `open wardrobe` with nothing carried shows "You are not ready for this action."; the Mouse Hole with no light shows the dark text; `about` shows "Nutcracker and the Mouse King\nVersion 1.0". |
| `testHardNutWithoutTheTomcatGivesAHint` | The nut alone in the Nursery gives the hint about a mouse-catcher, and the game does not end. |
| `testLongRoadGoesRound` | Five moves print "You are on the Long Road of Fifteen Years" five times (also `northwest` and `go northeast`); `w` arrives at the Gate of Nuremberg; no "in the in ". |
| `testReadTheStorybookAndTheSignpost` | `read storybook` and `read signpost` print their texts. |
| `testMissTrutchenGivesSavedPoints` | Bonus drop 1 adds 50 saved points. |
| `testGoldenMortarGivesSavedPoints` | Bonus drop 2 adds 50 saved points. |

Verification run 1 on 2026-12-15 (throwaway worktree at `15db1d0`, the five code changes of §6.2, the six data
drafts and `NutcrackerGameTest.kt`; no icon, no docs):
- `nutcracker_design.py` prints `OK: 43 places, 68 objects, 10 goals; all routes and walkthroughs pass`.
  `nutcracker_content.py` prints `OK: … (5277 words)`. `grep -c '%'` is 0 for all six data files.
- Nutcracker tests: 18/18. All engine tests: 122/122 in 11 classes (104 in 10 classes before). The tests changed the
  two `.sav.json` files (§3, fact 14); they were restored.
- `:composeApp:compileDebugKotlinAndroid :composeApp:compileKotlinDesktop :composeApp:compileKotlinWasmJs` and `:composeApp:linkDebugFrameworkIosSimulatorArm64` pass (1 min 48 s, Apple Silicon).
- `git apply --check .artifacts/nutcracker_game/drafts/wiring.patch` passes on the live tree at `15db1d0`.
- Not verified: 6.4 (interactive desktop play), the icon (Q1) and the docs of Phase 5. The worktree was removed.

Re-check 2 on 2026-12-15 (live tree at `35d8626`, no Gradle run):
- The `git diff --stat` of Phase 0.1 is empty: no app code changed since `15db1d0`.
- `git apply --check .artifacts/nutcracker_game/drafts/wiring.patch` passes.
- `nutcracker_design.py`, `nutcracker_content.py` and `nutcracker_guide.py` print `OK`, the drafts do not change
  (`md5`), and no `tools/__pycache__` is made. Every table row of `nutcracker_design.py --md` is in §5.
- All the places in the code that name the Winnie game are the 5 files of §6.2 plus `GameImageMapper.kt` (§6.3).
  Line numbers: `GengameKotlin.kt` 487, `FunHouseIntentProcessor.kt` 686, `GameImageMapper.kt` 36 and 77.
- §6.5 line numbers and counts are correct: 41 game entries (40 on iOS), eight multi-player adventures, 126 files in
  `composeResources/files`, the about pages (line 22, Winnie block on lines 51-53).
- The source has 104 `@Test` methods in 10 engine test classes, and the draft test file has 18.
- The 6.4 UI strings exist: `Advent`, `Multip`, `Info`, `Help`, `Host a new game`, port 8082, window title
  `FunHouse`. The Wi-Fi check (`87fc6ff`) always passes on desktop (`isMultiplayerWifiAvailable() = true`), so it does
  not block 6.4.

Re-check 3 on 2026-12-15 (live tree at `e5560f9`):
- After `35d8626`, commit `e5560f9` updated only this plan (Rev 4) and ticked line 1 (`[x]`) in `.agents/TODO.txt`.
  With `':(exclude).agents/TODO.txt'` added, the `git diff --stat` of Phase 0.1 prints nothing.
- `git apply --check .artifacts/nutcracker_game/drafts/wiring.patch` passes.
- `nutcracker_design.py`, `nutcracker_content.py` and `nutcracker_guide.py` print `OK`, match all `drafts/*` MD5
  hashes, and create no `tools/__pycache__`.
- `./gradlew :feature:funhouse-engine-kotlin:desktopTest --rerun --console=plain` passes (`10 classes, 104 tests, 0 failures`
  in `build/test-results/desktopTest/TEST-*.xml`); the two `.sav.json` files were restored.
- All §6.3 and §6.5 line numbers and counts remain exact at `e5560f9`; `strings.xml` and UI screens confirm the 6.4
  labels (`Advent`, `Multip`, `Info`, `Help`, `About`, `Host a new game`) and the first-run `playerHandle` prompt /
  in-game `AboutGameState` back-navigation behavior.

---

## 9. Risks

| Risk | What to do |
| :--- | :--- |
| A trademark that contains "Nutcracker" in class 9 or 41. | Trademark search before release (Q2). |
| The icon copies the ballet, a film or an illustrated edition by accident. | `nutcracker_soldier.png` is a plain toy nutcracker with no text (D9). The owner checks it before release. |
| A modern word from the ballet slips into a text later. | `testNoWordsFromOtherAdaptations` (§4). |
| The shut way opens for all players (engine rule). | Accepted. Same as the other engine games. |
| A finish mission ends the game also for a player who did not have it. With five finish missions, multi-player games can end sooner. | Accepted engine rule. If the owner wants longer games, change one finish mission to "n" (§10). |
| `get sabre` in Fritz's Room prints the hussars hint (DD11). | Accepted, as Winnie DD13. |
| The texts (about 5277 words) are new and the owner has not read them yet. | Phase 7.3. Change texts in `tools/nutcracker_content.py` (§10). |
| The game count in HOW_IT_WORKS changes when other games are added. | Count again in Phase 5. |
| Tests change the `.sav.json` files. | Restore them after each run (§3, fact 14). |

---

## 10. How to change the design

1. Change `tools/nutcracker_design.py` (map, objects, missions, walkthroughs) or `tools/nutcracker_content.py`
   (texts).
2. Run `python3 -B .artifacts/nutcracker_game/tools/nutcracker_design.py`. It must print `OK`. It simulates every
   walkthrough with the engine rules of §3.
3. Run `python3 -B .artifacts/nutcracker_game/tools/nutcracker_content.py`. It writes the master CSV and the three
   data CSV drafts and checks the column counts with a copy of the engine's CSV parser, `%` and the forbidden words.
   Then run `python3 -B .artifacts/nutcracker_game/tools/nutcracker_guide.py` to write the guide again. Make sure
   `tools/__pycache__` does not exist.
4. If a walkthrough, a message or a count changed, change `drafts/NutcrackerGameTest.kt`, `drafts/nutcracker.md`,
   `drafts/nutcracker.json` and the tables in §5 (`nutcracker_design.py --md`).
5. If the app files exist already (after Phase 1), copy the new drafts over them and run Phase 3 again.
6. Add a line to §11.

After Phase 6, the files in the app are the source. If someone changes them directly, the tools are out of date:
note it in §11.

---

## 11. Changelog

| Rev | Date | Change |
| :- | :--- | :--- |
| 1 | 2026-12-15 | Plan created after the owner accepted the plot, asked for more places, chose Marie, asked for different endings, chose the title and the short label, and said "write the plan" (D1-D8). The book's names and places were checked against the 1853 translation on Wikisource (DD1, DD2). Design, texts and drafts made with the tools of `nutcracker_game` (copied from the Winnie tools; the simulator now refuses get/drop/start in an unlit dark place and allows five finish missions). Verified in a throwaway worktree (§8). No app file changed. While the plan was written, the icon agent added two untracked files, `shared/common/src/commonMain/composeResources/drawable/nutcracker_soldier.png` and `unused_drawables/nutcracker.png`; this plan does not touch them (Q1). |
| 2 | 2026-12-15 | Q1 answered by the owner ("Yes, use it"): the icon is `nutcracker_soldier.png` (D9). Status header, §1, §2, Q1, §6.3 (exact import and mapping; no size reduction needed), Phase 4 (4.0 ticked), 6.4, 6.5, 7.1 (ticked) and §9 updated. `tools/nutcracker_guide.py` and `drafts/NUTCRACKER_GUIDE.md` now name the icon. |
| 3 | 2026-12-15 | Plan reviewed against `8997671` (which committed the plan, `nutcracker_game/`, `nutcracker_soldier.png` and `unused_drawables/nutcracker.png`) and owner decision D10 / Q3 ("drafts are good to keep"). Updated baseline commit and git-tracking checks (`0.1`, `6.5`, header, Q1), removed draft-deletion step `6.7` (Q3, D10), fixed `.agents/AGENTS.md` path in header, fixed broken icon sentence in `6.4`, added `.sav.json` restore reminder to `6.1` and unconditional-restore note to §3 fact 14, clarified `5.7` short-name exception on `HOW_IT_WORKS.md` line 60, and noted the unrelated pre-existing `:composeApp:desktopTest` `website/version.json` failure in `0.3`. |
| 4 | 2026-12-15 | Plan re-checked at `35d8626` (plan Rev 3 and `.agents/GAME_IDEAS.md` committed). No app code changed since `15db1d0`. Status header, 0.1 (new base `35d8626`, `GAME_IDEAS.md` is committed, code-drift check against `15db1d0` that excludes the plan's own files), 2.2 (this plan is in the diff), the `wiring.patch` row of the Attachments table, §6.3 and §6.5 (line numbers at `35d8626`) and 6.5 updated. Re-check 2 added to §8. No design, text or draft changed. |
| 5 | 2026-12-15 | Plan reviewed and synced at `e5560f9` (which committed Rev 4 and ticked line 1 in `.agents/TODO.txt`). Updated baseline to `e5560f9` (with a note for any subsequent plan-only commit) in the status header, Attachments, §6.3, §6.5 and `0.1`; excluded `.agents/TODO.txt` from `0.1`'s `git diff --stat` code-drift check; added `nutcracker_guide.py` to `0.2`'s draft MD5 check; added `--rerun` and JUnit XML test-count verification to `0.3`, `3.2`, `3.3` and `6.1` (avoiding `UP-TO-DATE` skips and missing stdout counts under `--console=plain`); noted the first-run player-handle prompt and added the in-game **About** button check at the end of single-player checks in `6.4`; added Re-check 3 to §8. |
| 6 | 2026-12-15 | Executed Phases 0–5 and 6.1–6.3, 6.5–6.6 on top of `e5560f9`: baseline verified (104/104 engine tests, tools `OK` with identical `drafts/*` MD5s); 6 data files copied (`grep -c '%'` = 0); `wiring.patch` applied cleanly; `NutcrackerGameTest.kt` added (18/18 Nutcracker tests, 122/122 total engine tests in 11 classes); `nutcracker_soldier.png` (`P`, 1024 × 1024) mapped in `GameImageMapper.kt`; `NUTCRACKER_GUIDE.md`, `.agents/AGENTS.md`, `.docs/HOW_IT_WORKS.md` (43 entries / 42 iOS / 9 multiplayer / 132 files), `README.md`, `.agents/TODO.txt` and all 6 `about_*.md` files updated; Android/Desktop/WasmJs compiles and iOS Simulator framework link passed. `.sav.json` restored and `Active plan:` line removed from `.agents/AGENTS.md`. Step 6.4 (interactive desktop play) moved to Owner step 7.7 (no desktop GUI/screenshot tool available). Nothing staged or committed. |

---

## 12. Bug tracker

| ID | Date | Phase | Symptom | Cause | Fix | Status |
| :- | :--- | :- | :--- | :--- | :--- | :--- |
| (none yet) | | | | | | |
